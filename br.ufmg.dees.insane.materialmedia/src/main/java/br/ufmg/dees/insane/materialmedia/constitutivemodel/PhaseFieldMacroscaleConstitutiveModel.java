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
 * This class represent the constitutive models for a Phase-Field macroscale analysis.
 * @author Hugo Mouro Leão
 * @since June, 2024
 *
 */
public class PhaseFieldMacroscaleConstitutiveModel extends PhaseFieldStaggeredConstitutiveModel{
  
  public static final String CONSTITUTIVE_MATRIX = "CONSTITUTIVE_MATRIX";
  public static final String PF_CONSTITUTIVE_MATRIX = "PF_CONSTITUTIVE_MATRIX";
  public static final String STRESS = "STRESS";
  public static final String DW_DPHI = "DW_DPHI";
  public static final String DW_DNABLAPHI = "DW_DNABLAPHI";
  
  public static final String Q_NORM = "Q_NORM";
  public static final String GAMA_NORM = "GAMA_NORM";
  public static final String DW_DNABLAPHI_NORM = "DW_DNABLAPHI_NORM";
  
  public static final String PHI_HOMOG = "PHI_HOMOG";
  
  public String getLabel() {
    return this.getClass().getSimpleName();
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
  public void check(Material mat) throws MaterialNotValid {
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

  @Override
  public boolean isCombinable(AnalysisModel a) {
    // TODO Auto-generated method stub
    return false;
  }
  
  
}
