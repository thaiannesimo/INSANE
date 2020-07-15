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

public class StgPFIsotropicConstModel extends ConstitutiveModel {
  
 public static final String STRAINS = "STRAINS";
  
  public static final String PHI = "PHI";
    
  public static final String Y_MAX = "Y_MAX";
  
  public static final String Y = "Y";
  
  public static final String PSI_0 = "PSI_0";
  
  public static final String PHI_X = "PHI_X";
  
  public static final String PHI_Y = "PHI_Y";
  
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    IMatrix c = am.getDualInternalVariablesOperator(mat.getPs());
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(StgPFIsotropicConstModel.PHI);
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
    cv.put(StgPFIsotropicConstModel.STRAINS, e);
    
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
    cv.put(StgPFIsotropicConstModel.PSI_0, psi0);
    
    //Computing historical variable
    double ycur = psi0;
    double ymax = (Double)previous.get(StgPFIsotropicConstModel.Y_MAX);
    if (ycur > ymax) {
      cv.put(StgPFIsotropicConstModel.Y_MAX, ycur);
    } else {
      cv.put(StgPFIsotropicConstModel.Y_MAX, ymax);
    }
    IMatrix cs = this.mountCs(am, mat, cv);
    IVector s = cs.mul(e);
    return s;
  }
  
  /**
   * The phase-field constitutive tangent matrix for staggered solver, used in phase-field.
   * @param am AnalysisModel.
   * @param mat PhaseFieldGeneralMaterial.
   * @param cv A hashmap with constitutive model values.
   * @return Tangent phase-field constitutive matrix.
   * @throws Exception
   */
  public IMatrix mountPFCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(3,3);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double phi = (Double) cv.get(StgPFIsotropicConstModel.PHI);
    double ymax = (Double) cv.get(StgPFIsotropicConstModel.Y_MAX);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    c.setElement(0, 0, g.getSecondDerivative(phi) * ymax + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc /alpha.getC0());
    c.setElement(2, 2, 2 * l0 * gc /alpha.getC0());
    return c;
  }
  
  /**
   * The phase-field constitutive secant matrix for staggered solver, used in phase-field.
   * @param am AnalysisModel.
   * @param mat PhaseFieldGeneralMaterial.
   * @param cv A hashmap with constitutive model values.
   * @return Secant phase-field constitutive matrix.
   * @throws Exception
   */
  public IMatrix mountPFCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(3,3);
    double phi = (Double) cv.get(StgPFIsotropicConstModel.PHI);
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
  
  /**
   * Mounts the matrix of the dual internal variable for the phase-field internal variable.
   * 
   * @param e A vector representing the material point internal variable.
   * @param am The analysis model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @param previous A HashMap with constitutive variables that must be stored.
   * @return The matrix of the dual internal variable for the informed internal
   *         variable.
   * @throws Exception
   */
  public IVector mountPFDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    cv.put(StgPFIsotropicConstModel.PHI, phi);
    cv.put(StgPFIsotropicConstModel.PHI_X, phix);
    cv.put(StgPFIsotropicConstModel.PHI_Y, phiy);
    IVector s = new IVector(3);
    double ymax = (Double) cv.get(MonPFIsotropicConstModel.Y_MAX);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    s.setElement(0, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    s.setElement(1, 2 * gc * l0 * phix / alpha.getC0());
    s.setElement(1, 2 * gc * l0 * phiy / alpha.getC0());
    return s;
  }
  
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(StgPFIsotropicConstModel.STRAINS, new IVector(3));
    previous.put(StgPFIsotropicConstModel.PHI, 0.0);
    previous.put(StgPFIsotropicConstModel.PHI_X, 0.0);
    previous.put(StgPFIsotropicConstModel.PHI_Y, 0.0);
    previous.put(StgPFIsotropicConstModel.Y, 0.0);
    previous.put(StgPFIsotropicConstModel.Y_MAX, 0.0);
    previous.put(StgPFIsotropicConstModel.PSI_0, 0.0);
    
    cv.put(StgPFIsotropicConstModel.STRAINS, new IVector(3));
    cv.put(StgPFIsotropicConstModel.PHI, 0.0);
    cv.put(StgPFIsotropicConstModel.PHI_X, 0.0);
    cv.put(StgPFIsotropicConstModel.PHI_Y, 0.0);
    cv.put(StgPFIsotropicConstModel.Y, 0.0);
    cv.put(StgPFIsotropicConstModel.Y_MAX, 0.0);
    cv.put(StgPFIsotropicConstModel.PSI_0, 0.0);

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
    previous.put(StgPFIsotropicConstModel.STRAINS, cv.get(StgPFIsotropicConstModel.STRAINS));
    previous.put(StgPFIsotropicConstModel.Y_MAX, cv.get(StgPFIsotropicConstModel.Y_MAX));
    previous.put(StgPFIsotropicConstModel.PHI, cv.get(StgPFIsotropicConstModel.PHI));
    previous.put(StgPFIsotropicConstModel.PHI_X, cv.get(StgPFIsotropicConstModel.PHI_X));
    previous.put(StgPFIsotropicConstModel.PHI_Y, cv.get(StgPFIsotropicConstModel.PHI_Y));
    previous.put(StgPFIsotropicConstModel.PSI_0, cv.get(StgPFIsotropicConstModel.PSI_0));
    previous.put(StgPFIsotropicConstModel.Y, cv.get(StgPFIsotropicConstModel.Y));
  }

  @Override
  public int getNumberOfVariables() {
    return 7;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 7;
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
