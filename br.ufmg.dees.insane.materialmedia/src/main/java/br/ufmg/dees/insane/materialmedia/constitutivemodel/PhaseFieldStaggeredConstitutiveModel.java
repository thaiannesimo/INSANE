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
public abstract class PhaseFieldStaggeredConstitutiveModel extends ConstitutiveModel {
  
  public static final String STRAINS = "STRAINS";
  
  public static final String PHI = "PHI";
    
  public static final String Y_MAX = "Y_MAX";
  
  public static final String Y = "Y";
  
  public static final String PSI_0 = "PSI_0";
  
  public static final String PHI_X = "PHI_X";
  
  public static final String PHI_Y = "PHI_Y";
  
  public static boolean isDisplacement;
  
  /**
   * The phase-field constitutive tangent matrix for staggered solver, used in phase-field.
   * @param am AnalysisModel.
   * @param mat PhaseFieldGeneralMaterial.
   * @param cv A hashmap with constitutive model values.
   * @return Tangent phase-field constitutive matrix.
   * @throws Exception
   */
  public abstract IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception;
  
  /**
   * The phase-field constitutive secant matrix for staggered solver, used in phase-field.
   * @param am AnalysisModel.
   * @param mat PhaseFieldGeneralMaterial.
   * @param cv A hashmap with constitutive model values.
   * @return Secant phase-field constitutive matrix.
   * @throws Exception
   */
  public abstract IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception;
  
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
  public abstract IVector mountPfDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception;
  
  
  
}
