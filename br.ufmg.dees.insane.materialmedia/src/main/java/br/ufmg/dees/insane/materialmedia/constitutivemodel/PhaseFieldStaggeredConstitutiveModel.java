package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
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
  
  public static final String PSI_0 = "PSI_0";
  
  public static final String PHI_X = "PHI_X";
  
  public static final String PHI_Y = "PHI_Y";
  
  @Override
  public abstract IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception;
  
  @Override
  public abstract IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception;
  
  @Override
  public abstract IVector mountPfDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception;
  
  
  
}
