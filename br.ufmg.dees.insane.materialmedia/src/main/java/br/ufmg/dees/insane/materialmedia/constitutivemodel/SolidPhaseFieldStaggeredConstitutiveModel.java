package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * This interface implements the methods necessary in a phase-field constitutive model for staggered solver for a 3D problem.
 * @author Hugo Mouro Leão, Leilane Rodel Souza Gomes
 * @since January, 2022
 */

public class SolidPhaseFieldStaggeredConstitutiveModel extends PhaseFieldStaggeredConstitutiveModel {
  
  public static final String PHI_Z = "PHI_Z";
  
  @Override
  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(4,4);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double y = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    c.setElement(0, 0, g.getSecondDerivative(phi) * y + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc /alpha.getC0());
    c.setElement(2, 2, 2 * l0 * gc /alpha.getC0());
    c.setElement(3, 3, 2 * l0 * gc /alpha.getC0());
    return c;
  }
  
  @Override
  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception{
    IMatrix c = new IMatrix(4,4);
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
    c.setElement(3, 3, 2 * l0 * gc / c0);
    return c; 
  }
  
  @Override
  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    double phiz = e.getElement(3);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, phi);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, phix);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, phiy);
    cv.put(SolidPhaseFieldStaggeredConstitutiveModel.PHI_Z, phiz);
  }
  

  
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(4));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    previous.put(SolidPhaseFieldStaggeredConstitutiveModel.PHI_Z, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    
    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(4));
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    cv.put(SolidPhaseFieldStaggeredConstitutiveModel.PHI_Z, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
  }//inicializando
  
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, cv.get(PhaseFieldStaggeredConstitutiveModel.STRAINS));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_X));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_Y));
    previous.put(SolidPhaseFieldStaggeredConstitutiveModel.PHI_Z, cv.get(SolidPhaseFieldStaggeredConstitutiveModel.PHI_Z));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, cv.get(PhaseFieldStaggeredConstitutiveModel.Y));
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    
  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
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
  public boolean isCombinable(AnalysisModel a) {
    return true;
  }
  
}