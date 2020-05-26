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
  
  public static final String Y_0 = "Y_0";
  
  public static final String PSI_0 = "PSI_0";
  
  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
  
  public static final double ZERO = 0.00000000001;
  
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
    double l0 = mat.getMaterialValues(PhaseFieldMaterial.LENTH_SCALE);
    GeometricCrackFunction alpha = ((PhaseFieldMaterial) mat).getAlpha();
    double c0 = alpha.getC0();
    c.setElement(4, 4, 2 * l0 * gc / c0);
    c.setElement(5, 5, 2 * l0 * gc / c0);
    
    IVector dYde = this.mountCs(am, mat, cv).mul((IVector) cv.get(PhaseFieldIsotropicConstitutiveModel.STRAINS));
    IVector dsdphi = this.mountCs(am, mat, cv).mul((IVector) cv.get(PhaseFieldIsotropicConstitutiveModel.STRAINS));
    
    double yBarra = (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.PSI_0);
    
    c.setElement(3, 3, g.getSecondDerivative(phi) * yBarra + alpha.getSecondDerivative(phi) * gc / (c0 * l0)); 
    
    dsdphi.scale(g.getFirstDerivative(phi));
    dYde.scale(g.getFirstDerivative(phi));

    c.setElement(3, 0, dYde.getElement(0));
    c.setElement(3, 1, dYde.getElement(1));
    c.setElement(3, 2, dYde.getElement(2));
    
    c.setElement(0, 3, dsdphi.getElement(0));
    c.setElement(1, 3, dsdphi.getElement(1));
    c.setElement(2, 3, dsdphi.getElement(2));
    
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
    double psi0 = (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.PSI_0);
    double c0 = ((PhaseFieldMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldMaterial.LENTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldMaterial) mat).getAlpha();
    dSl.setElement(3, 3, g.getFirstDerivative(phi) * psi0 + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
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
    double mi = (Double) mat.getMaterialValues(Material.SHEAR_MODULUS);
    psi0 = psi0 + mi * ei2;
    cv.put(PhaseFieldIsotropicConstitutiveModel.PSI_0, psi0);
    
    //Computing historical variable
    EnergeticDegradationFunction g = ((PhaseFieldMaterial) mat).getG();
    double ycur = -g.getFirstDerivative(fi) * psi0;
    double ymax = (Double)previous.get(PhaseFieldIsotropicConstitutiveModel.Y_MAX);
    if (ycur > ymax) {
      cv.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, ycur);
    } else {
      cv.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, ymax);
    }
   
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
    EnergeticDegradationFunction g = ((PhaseFieldMaterial) mat).getG();
    double fi = (Double) cv.get(PHI);
    double psi0 = (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.PSI_0);
    double ycur = -g.getFirstDerivative(fi) * psi0;
    double gc = (Double) mat.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY);
    double deltaPhi = (Double) cv.get(DELTA_PHI);
    double f = ycur - gc * deltaPhi;
    
    double ymaxcur = (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.Y_MAX);
    double ymaxprev = (Double) previous.get(PhaseFieldIsotropicConstitutiveModel.Y_MAX);
    double yp = ymaxcur - ymaxprev;
    double fp = f - (Double) previous.get(PhaseFieldIsotropicConstitutiveModel.LOADING_FUNCTION);
    double y0 = (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.Y_0);
    
    
    if (f <= 0.0 && Math.abs(yp) <= 0.0 && fp >= 0.0 && Math.abs(ycur - y0) < ZERO) {
      // Elastic behavior
      fi = 0.0;
    } else if (Math.abs(f) < ZERO && yp >= 0.0 && Math.abs(fp) < ZERO) {
      // Loading with crack opening
      if (fi < (Double) previous.get(PhaseFieldIsotropicConstitutiveModel.PHI)) {
        fi = (Double) previous.get(PhaseFieldIsotropicConstitutiveModel.PHI);
      }
      if (fi > 1) {
        fi = 1;
      }
    } else if (f <= 0.0 && Math.abs(yp) < ZERO && fp < 0.0) {
      // Unloading
      fi = (Double) previous.get(PhaseFieldIsotropicConstitutiveModel.PHI);
    } else if (f <= 0.0 && Math.abs(yp) < ZERO && fp > 0.0 && Math.abs(ycur - y0) > ZERO)  {
      // Reloading
      fi = (Double) previous.get(PhaseFieldIsotropicConstitutiveModel.PHI);
    } else {
      System.out.println("Tilt");
    }
    
    cv.put(PhaseFieldIsotropicConstitutiveModel.LOADING_FUNCTION, f);
    cv.put(PhaseFieldIsotropicConstitutiveModel.PHI, fi);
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
    double gc = mat.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY);
    double y0 = gc * (Double) cv.get(PhaseFieldIsotropicConstitutiveModel.DELTA_PHI);
    previous.put(PhaseFieldIsotropicConstitutiveModel.Y_0, y0);
    previous.put(PhaseFieldIsotropicConstitutiveModel.Y, 0.0);
    previous.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, 0.0);
    previous.put(PhaseFieldIsotropicConstitutiveModel.PSI_0, 0.0);
    previous.put(PhaseFieldIsotropicConstitutiveModel.LOADING_FUNCTION, 0.0);
    
    cv.put(PhaseFieldIsotropicConstitutiveModel.STRAINS, new IVector(6));
    cv.put(PhaseFieldIsotropicConstitutiveModel.PHI, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.DELTA_PHI, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.G_PHI, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.Y_0, y0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.Y, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.PSI_0, 0.0);
    cv.put(PhaseFieldIsotropicConstitutiveModel.LOADING_FUNCTION, 0.0);

  }
  
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(PhaseFieldIsotropicConstitutiveModel.STRAINS, cv.get(PhaseFieldIsotropicConstitutiveModel.STRAINS));
    previous.put(PhaseFieldIsotropicConstitutiveModel.Y_MAX, cv.get(PhaseFieldIsotropicConstitutiveModel.Y_MAX));
    previous.put(PhaseFieldIsotropicConstitutiveModel.PHI, cv.get(PhaseFieldIsotropicConstitutiveModel.PHI));
    previous.put(PhaseFieldIsotropicConstitutiveModel.G_PHI, cv.get(PhaseFieldIsotropicConstitutiveModel.G_PHI));
    previous.put(PhaseFieldIsotropicConstitutiveModel.PSI_0, cv.get(PhaseFieldIsotropicConstitutiveModel.PSI_0));
    previous.put(PhaseFieldIsotropicConstitutiveModel.LOADING_FUNCTION, cv.get(PhaseFieldIsotropicConstitutiveModel.LOADING_FUNCTION));
    previous.put(PhaseFieldIsotropicConstitutiveModel.Y, cv.get(PhaseFieldIsotropicConstitutiveModel.Y));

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
