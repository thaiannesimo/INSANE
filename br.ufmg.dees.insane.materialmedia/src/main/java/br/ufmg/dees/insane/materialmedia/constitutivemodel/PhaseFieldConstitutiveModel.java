package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * 
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public interface PhaseFieldConstitutiveModel {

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
   * Updates the dual internal variables for phase-field.
   * 
   * @param e A vector representing the material point internal variable.
   * @param am The analysis model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @param previous A HashMap with constitutive variables that must be stored.
   * @throws Exception
   */
  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception;
  
  
  
}
