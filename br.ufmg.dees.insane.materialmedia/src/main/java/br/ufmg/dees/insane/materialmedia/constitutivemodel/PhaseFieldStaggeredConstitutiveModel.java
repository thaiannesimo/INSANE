package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * This interface implements the methods necessary in a phase-field constitutive model for staggered solver.
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public abstract class PhaseFieldStaggeredConstitutiveModel extends ConstitutiveModel implements PhaseFieldConstitutiveModel{
  
  public static final String STRAINS = "STRAINS";
  
  public static final String PHI = "PHI";
    
  public static final String Y_MAX = "Y_MAX";
  
  public static final String Y = "Y";
  
  public static final String PHI_X = "PHI_X";
  
  public static final String PHI_Y = "PHI_Y";
  
  public static final String STRESS = "STRESS";
  public static final String DW_DPHI = "DW_DPHI";
  public static final String DW_DNABLAPHI = "DW_DNABLAPHI";
  public static final String KAPPA = "KAPPA";
  public static final String KAPPA_0 = "KAPPA_0";
  public static final String CRACK_DRIVING_FORCE = "CRACK_DRIVING_FORCE";
  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
  public static final String LOADING_STATE = "LOADING_STATE";
  public static final String SHAO = "SHAO";
  public static final String AVERAGE_SHAO = "AVERAGE_SHAO";
  public static final String YP = "YP";
  
  public static boolean historicSolver;
    
  @Override
  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(3,3);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double y = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    c.setElement(0, 0, g.getSecondDerivative(phi) * y + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc /alpha.getC0());
    c.setElement(2, 2, 2 * l0 * gc /alpha.getC0());
    return c;
  }
  
  @Override
  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception{
    IMatrix c = new IMatrix(3,3);
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double y = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y); 
    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    c.setElement(0, 0, g.getFirstDerivative(phi) * y + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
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
    
    double y = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y); 
    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double dwdphi = g.getFirstDerivative(phi) * y + alpha.getFirstDerivative(phi) * gc / (c0 * l0);
    
    IVector dwdnablaphi = new IVector(2);
    dwdnablaphi.setElement(0, phix);
    dwdnablaphi.setElement(1, phiy);
    dwdnablaphi.scale(2 * gc * l0 / c0);
    
    cv.put(PhaseFieldStaggeredConstitutiveModel.DW_DPHI, dwdphi);
    cv.put(PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI, dwdnablaphi);
    
    double shao = (1 - phi) * (1 - phi) * y;
    cv.put(PhaseFieldStaggeredConstitutiveModel.SHAO, shao);
    
    double yprev = (double)previous.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
    double ycur = (double)cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
    double yp = ycur - yprev;
    cv.put(PhaseFieldStaggeredConstitutiveModel.YP, yp);

  }
  
  /**
   * Get the active crack driving force of the phase-field constitutive model
   * @param cv The map with the constitutive variables
   * @return barY Active Crack Driving Force
   */
  public double getActiveCrackDrivingForce(HashMap<Object, Object> cv) {
    if (PhaseFieldStaggeredConstitutiveModel.historicSolver) {
      return (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
    } else {
      return (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y);
    }
  }
  
  /**
   * Set the effective crack driving force used in the constitutive model
   * @param cv The map with the constitutive variables
   */
  public void setEffectiveCrackDrivingForce(HashMap<Object, Object> cv) {
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, this.getActiveCrackDrivingForce(cv));
  }
  
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(3));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.SHAO, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.AVERAGE_SHAO, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.YP, 1.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.DW_DPHI, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI, new IVector(2));

    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(3));
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.DW_DPHI, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI, new IVector(2));
    cv.put(PhaseFieldStaggeredConstitutiveModel.SHAO, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.AVERAGE_SHAO, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.YP, 1.0);

  }
  
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, cv.get(PhaseFieldStaggeredConstitutiveModel.STRAINS));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_X));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_Y));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, cv.get(PhaseFieldStaggeredConstitutiveModel.Y));
    previous.put(PhaseFieldStaggeredConstitutiveModel.SHAO, cv.get(PhaseFieldStaggeredConstitutiveModel.SHAO));
    previous.put(PhaseFieldStaggeredConstitutiveModel.AVERAGE_SHAO, cv.get(PhaseFieldStaggeredConstitutiveModel.AVERAGE_SHAO));
    previous.put(PhaseFieldStaggeredConstitutiveModel.YP, cv.get(PhaseFieldStaggeredConstitutiveModel.YP));

  }
  
}
