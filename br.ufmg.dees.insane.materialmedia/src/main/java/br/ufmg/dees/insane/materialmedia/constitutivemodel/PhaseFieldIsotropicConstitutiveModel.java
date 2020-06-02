package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlanePhaseField;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

public class PhaseFieldIsotropicConstitutiveModel extends ConstitutiveModel {
  
  public static final String STRAINS = "STRAINS";
  
  public static final String PHI = "PHI";
  
  public static final String DELTA_PHI = "DELTA_PHI";
  
  public static final String G_PHI = "G_PHI";
  
  public static final String Y_MAX = "Y_MAX";
  
  public static final String Y = "Y";
  
  public static final String PSI_0 = "PSI_0";
  
  public static final double ZERO = 0.00000000001;
  
  //Matriz secante fazendo g = 1
  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    //cv.put(PhaseFieldIsotropicConstitutiveModel.PHI, 0.0);
    //IMatrix c = mountCs(am, mat, cv);
    return null;
  }
  
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    IMatrix aux = am.getDualInternalVariablesOperator(mat.getPs());
    IMatrix c = new IMatrix(6, 6);
    for (int i = 0; i < aux.getNumRow(); i++) {
      for (int j = 0; j < aux.getNumCol(); j++) {
        c.setElement(i, j, aux.getElement(i, j));
      }
    }
    
    EnergeticDegradationFunction g = ((PhaseFieldMaterial) mat).getG();
    double phi = (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.PHI);
    c.scale(g.getFunctionValue(phi));
        
    double gc = mat.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldMaterial.LENGTH_SCALE);
    GeometricCrackFunction alpha = ((PhaseFieldMaterial) mat).getAlpha();
    double c0 = alpha.getC0();
    c.setElement(4, 4, 2 * l0 * gc / c0);
    c.setElement(5, 5, 2 * l0 * gc / c0);
    
    IVector auxStrains = new IVector(3);
    auxStrains.setElement(0, ((IVector) cv.get(PhaseFieldIsotropicConstitutiveModel.STRAINS)).getElement(0));
    auxStrains.setElement(1, ((IVector) cv.get(PhaseFieldIsotropicConstitutiveModel.STRAINS)).getElement(1));
    auxStrains.setElement(2, ((IVector) cv.get(PhaseFieldIsotropicConstitutiveModel.STRAINS)).getElement(2));
    IVector dYde = aux.mul(auxStrains);

    double ymax = (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.Y_MAX);
    
    c.setElement(3, 3, g.getSecondDerivative(phi) * ymax + alpha.getSecondDerivative(phi) * gc / (c0 * l0)); 
    
    dYde.scale(g.getFirstDerivative(phi));

    c.setElement(3, 0, dYde.getElement(0));
    c.setElement(3, 1, dYde.getElement(1));
    c.setElement(3, 2, dYde.getElement(2));
    
    //dsdphi in therms below (symetric)
    c.setElement(0, 3, dYde.getElement(0));
    c.setElement(1, 3, dYde.getElement(1));
    c.setElement(2, 3, dYde.getElement(2));
    
    return c;
  }
  
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    // Local secant matrix
    double phi = (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.PHI); 
    IMatrix aux = am.getDualInternalVariablesOperator(mat.getPs());
    IMatrix dSl = new IMatrix(6,6);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        dSl.setElement(i, j, aux.getElement(i, j));
      }
    }
    EnergeticDegradationFunction g = ((PhaseFieldMaterial) mat).getG();
    dSl.scale(g.getFunctionValue(phi));
    double ymax = (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.Y_MAX);
    double c0 = ((PhaseFieldMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldMaterial) mat).getAlpha();
    dSl.setElement(3, 3, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    dSl.setElement(4, 4, 2 * l0 * gc / c0);
    dSl.setElement(5, 5, 2 * l0 * gc / c0);
    return dSl;
  }
  
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    //Computing variables
    cv.put(PhaseFieldIsotropicConstitutiveModel.STRAINS, e);
    double fi = e.getElement(3);
    cv.put(PhaseFieldIsotropicConstitutiveModel.PHI, fi);
    double gFi = ((PhaseFieldMaterial)mat).getG().getFunctionValue(fi);
    cv.put(PhaseFieldIsotropicConstitutiveModel.G_PHI, gFi);
    //Calculating psi0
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
    cv.put(PhaseFieldIsotropicConstitutiveModel.PSI_0, psi0);
    
    //Computing historical variable
    double ycur = psi0;
    double ymax = (Double)previous.get(PhaseFieldIsotropicConstitutiveModel.Y_MAX);
    if (ycur > ymax) {
      cv.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, ycur);
    } else {
      cv.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, ymax);
    }
       
    IMatrix dCs = mountCs(am, mat, cv);
    IVector eaux = new IVector(e.getSize());
    eaux.set(e);
    eaux.setElement(3, 1.0);
    IVector res = dCs.mul(eaux);
    return res;
  }
  
  /**
   * The method computes the unload law.
   * @param eigenvalues strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    
  }
  


  @Override
  public String getLabel() {
    return "PhaseFieldIsotropicConstitutiveModel";
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(PhaseFieldIsotropicConstitutiveModel.STRAINS, new IVector(6));
    previous.put(PhaseFieldIsotropicConstitutiveModel.PHI, 0.0);
    previous.put(PhaseFieldIsotropicConstitutiveModel.DELTA_PHI, 0.0);
    previous.put(PhaseFieldIsotropicConstitutiveModel.G_PHI, 0.0);
    previous.put(PhaseFieldIsotropicConstitutiveModel.Y, 0.0);
    previous.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, 0.0);
    previous.put(PhaseFieldIsotropicConstitutiveModel.PSI_0, 0.0);
    
    cv.put(PhaseFieldIsotropicConstitutiveModel.STRAINS, new IVector(6));
    cv.put(PhaseFieldIsotropicConstitutiveModel.PHI, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.DELTA_PHI, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.G_PHI, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.Y, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.PSI_0, 0.0);

  }
  
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(PhaseFieldIsotropicConstitutiveModel.STRAINS, cv.get(PhaseFieldIsotropicConstitutiveModel.STRAINS));
    previous.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, cv.get(PhaseFieldIsotropicConstitutiveModel.Y_MAX));
    previous.put(PhaseFieldIsotropicConstitutiveModel.PHI, cv.get(PhaseFieldIsotropicConstitutiveModel.PHI));
    previous.put(PhaseFieldIsotropicConstitutiveModel.G_PHI, cv.get(PhaseFieldIsotropicConstitutiveModel.G_PHI));
    previous.put(PhaseFieldIsotropicConstitutiveModel.PSI_0, cv.get(PhaseFieldIsotropicConstitutiveModel.PSI_0));
    previous.put(PhaseFieldIsotropicConstitutiveModel.Y, cv.get(PhaseFieldIsotropicConstitutiveModel.Y));

  }

  @Override
  public int getNumberOfVariables() {
    return 7;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 7;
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
  
  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }
  
  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof PhaseFieldMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }
  
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlanePhaseField) {
      return true;
    }
    return true;
  }

}
