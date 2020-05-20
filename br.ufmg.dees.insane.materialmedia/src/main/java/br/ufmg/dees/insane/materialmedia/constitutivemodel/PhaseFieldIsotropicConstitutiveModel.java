package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlanePhaseField;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

public class PhaseFieldIsotropicConstitutiveModel extends ConstitutiveModel {

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";
  
  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";
  
  public static final String STRAINS = "STRAINS";
  
  public static final String STRESS_EIGENVECTORS = "STRESS_EIGENVECTORS";
  
  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";
  
  public static final String STRESS = "STRESS";
  
  public static final String CRACK_DRIVING_FORCE = "CRACK_DRIVING_FORCE";
  
  public static final String MAX_CRACK_DRIVING_FORCE = "MAX_CRACK_DRIVING_FORCE";
  
  public static final String PHI = "PHI";
  
  public static final String DELTA_PHI = "DELTA_PHI";
  
  public static final String G_PHI = "G_PHI";
  
  public static final String Y_MAX = "Y_MAX";
  
  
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
        
    double gc = mat.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldMaterial.LENTH_SCALE);
    GeometricCrackFunction alpha = ((PhaseFieldMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldMaterial) mat).getG();
    double c0 = alpha.getC0();
    c.setElement(4, 4, 2 * l0 * gc / c0);
    c.setElement(5, 5, 2 * l0 * gc / c0);
    
    double phi = (Double) cv.get(PHI);
    IVector dYde = this.mountCs(am, mat, cv).mul((IVector) cv.get(STRAINS));
    IVector dsdphi = this.mountCs(am, mat, cv).mul((IVector) cv.get(STRAINS));
    double yBarra = IVector.mul(dYde, dsdphi);
    
    c.setElement(3, 3, g.getSecondDerivative(phi) * yBarra + alpha.getSecondDerivative(phi) * gc / (c0 * l0)); 
    
    dsdphi.scale(g.getFirstDerivative(phi));
    dYde.scale(g.getFunctionValue(phi));

    c.setElement(3, 0, dYde.getElement(0));
    c.setElement(3, 1, dYde.getElement(1));
    c.setElement(3, 2, dYde.getElement(2));
    
    c.setElement(0, 3, dYde.getElement(0));
    c.setElement(1, 3, dYde.getElement(1));
    c.setElement(2, 3, dYde.getElement(2));
    
    return c;
  }
  
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    // Local secant matrix
    double phi = (Double) cv.get(PHI); 
    IMatrix dSl = am.getDualInternalVariablesOperator(mat.getPs());
    dSl.scale(((PhaseFieldMaterial) mat).getG().getFunctionValue(phi));
    return dSl;
  }
  
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    cv.put(PhaseFieldIsotropicConstitutiveModel.STRAINS, e);
    
    double fi =0.0;//deverá ser calculado
    cv.put(PhaseFieldIsotropicConstitutiveModel.PHI, fi);
    
    double gFi = ((PhaseFieldMaterial)mat).getG().getFunctionValue(fi);
    cv.put(PhaseFieldIsotropicConstitutiveModel.G_PHI, fi);
        
    //Calcular todas as variaveis do processo
    
    
    //Calcular as variaveis historicas
    double ycur = 0.0;
    double ymax = (Double)previous.get("Y_MAX");
    if(ycur>ymax) {
      ymax = ycur;
    }
    cv.put("Y_MAX",ymax);
    //ver SIDamge para maiores detalhes
    
    
    unLoadLaw(e, am, mat, cv, previous);
    
    
    
    
    IMatrix dCs = mountCs(am, mat, cv);
    IVector res = dCs.mul(e);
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
    double curY = (Double) cv.get(CRACK_DRIVING_FORCE);
    double gc = (Double) mat.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY);
    double deltaPhi = (Double) cv.get(DELTA_PHI);
    double f = curY - gc * deltaPhi;
    
    //??????????????????????????????????????
    
  }
  


  @Override
  public String getLabel() {
    return "PhaseFieldIsotropicConstitutiveModel";
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    
    //Ver init do SIDamage
    
  }
  
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public int getNumberOfVariables() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    // TODO Auto-generated method stub
    return 0;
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
