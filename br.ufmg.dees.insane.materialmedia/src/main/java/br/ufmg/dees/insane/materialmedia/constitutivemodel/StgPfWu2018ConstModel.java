package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * This class represents a phase-field constitutive model proposed by Wu (2018) for staggered solver.
 * Article: A length scale insensitive phase-field damage model for brittle fracture. Jian-Ying Wu, Vinh Phu Nguyen.
 * Journal of the Mechanics and Physics of Solids 119 (2018) 20–42
 * @author Hugo Mouro Leão
 * @since October, 2020
 *
 */
public class StgPfWu2018ConstModel extends PhaseFieldStaggeredConstitutiveModel {
  
  public static final String PSI_0 = "PSI_0";
  
  public static final String STRESS = "STRESS";
  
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
    
    //Initializing variables
    IVector stress = (IVector) cv.get(StgPfWu2018ConstModel.STRESS);
    IMatrix stressMatrix = am.getDualInternalVariablesTensor(stress, mat.getPs());
    Tensor stressTensor = new Tensor(2);
    stressTensor.setTensor(stressMatrix);
    
    //Getting the first major principal value
    double major = 0.0;
    for (int i = 0; i < 3; i++) {
      double currentValue = stressTensor.getElement(i + 1, i + 1);
      if (currentValue > major) {
        major = currentValue;
      }
    }
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double psi0 = major * major / (2 * elasticity);

    cv.put(StgPfWu2018ConstModel.PSI_0, psi0);
    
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
    cv.put(StgPfWu2018ConstModel.STRESS, s);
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
    double ymax = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX); 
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
  }
  
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(3));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    previous.put(StgPfWu2018ConstModel.PSI_0, 0.0);
    
    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(3));
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    cv.put(StgPfWu2018ConstModel.PSI_0, 0.0);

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
    previous.put(StgPfWu2018ConstModel.PSI_0, cv.get(StgPfWu2018ConstModel.PSI_0));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, cv.get(PhaseFieldStaggeredConstitutiveModel.Y));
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
