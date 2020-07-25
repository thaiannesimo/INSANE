package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * This class represents an isotropic phase-field constitutive model for staggered solver.
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public class StgPfIsotropicConstModel extends PhaseFieldStaggeredConstitutiveModel {
  
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    IMatrix c = am.getDualInternalVariablesOperator(mat.getPs());
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    c.scale(g.getFunctionValue(phi));
    return c;
  }
  
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = this.mountCt(am, mat, cv);
    return c;
  }
  
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, e);
    
    //Calculating psi0 = ycur
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
    IMatrix values = r3.getD();
    double tr = values.getElement(0, 0) + values.getElement(1, 1) + values.getElement(2, 2);
    double psi0 = 0.5 * lambda * tr * tr;
    double ei2 = values.getElement(0, 0) * values.getElement(0, 0) + values.getElement(1, 1) * values.getElement(1, 1) + values.getElement(2, 2) * values.getElement(2, 2);
    double mi = (Double) mat.getShearModulus();
    psi0 = psi0 + mi * ei2;
    cv.put(PhaseFieldStaggeredConstitutiveModel.PSI_0, psi0);
    
    //Computing historical variable
    double ycur = psi0;
    double ymax = (Double)previous.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
    if (ycur > ymax) {
      cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, ycur);
      ymax = ycur;
    } else {
      cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, ymax);
    }
    
    //For a historical based solver
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, ymax);
    
    IMatrix cs = this.mountCs(am, mat, cv);
    IVector s = cs.mul(e);
    return s;
  }
  
  @Override
  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(3,3);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double ymax = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    c.setElement(0, 0, g.getSecondDerivative(phi) * ymax + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc /alpha.getC0());
    c.setElement(2, 2, 2 * l0 * gc /alpha.getC0());
    return c;
  }
  
  @Override
  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(3,3);
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double ymax = (Double) cv.get(MonPFIsotropicConstModel.Y_MAX);
    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    c.setElement(0, 0, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc / c0);
    c.setElement(2, 2, 2 * l0 * gc / c0);
    
    return c;
  }
  
  @Override
  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, phi);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, phix);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, phiy);
    IVector strains = new IVector(3);
    strains.setElement(0, phi);
    strains.setElement(0, phix);
    strains.setElement(0, phiy);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PFSTRAINS, strains);
    
    
    IVector stress = new IVector(3);
    double ymax = (Double) cv.get(MonPFIsotropicConstModel.Y_MAX);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    stress.setElement(0, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    stress.setElement(1, 2 * gc * l0 * phix / alpha.getC0());
    stress.setElement(1, 2 * gc * l0 * phiy / alpha.getC0());
    cv.put(PhaseFieldStaggeredConstitutiveModel.PFSTRESS, stress);
  }
  
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(3));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PSI_0, 0.0);
    IVector auxVector = new IVector(3);
    auxVector.zero();
    previous.put(PhaseFieldStaggeredConstitutiveModel.PFSTRESS, auxVector);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PFSTRAINS, auxVector);
    
    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(3));
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PSI_0, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PFSTRESS, auxVector);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PFSTRAINS, auxVector);

  }
  
  
  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof PhaseFieldGeneralMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, cv.get(PhaseFieldStaggeredConstitutiveModel.STRAINS));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_X));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_Y));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PSI_0, cv.get(PhaseFieldStaggeredConstitutiveModel.PSI_0));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, cv.get(PhaseFieldStaggeredConstitutiveModel.Y));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PFSTRESS, cv.get(PhaseFieldStaggeredConstitutiveModel.PFSTRESS));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PFSTRAINS, cv.get(PhaseFieldStaggeredConstitutiveModel.PFSTRAINS));
  }

  @Override
  public int getNumberOfVariables() {
    return 9;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 9;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlaneStressPhaseFieldStaggeredSolver) {
      return true;
    }
    return true;
  }
  
  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }
  
  /**
   * Checks the AnalysisModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
   * @param am The AnalysisModel to check.
   * @param mat The Material to check.
   * @throws Exception An Exception can be thrown
   */
  public void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    }
  }

}
