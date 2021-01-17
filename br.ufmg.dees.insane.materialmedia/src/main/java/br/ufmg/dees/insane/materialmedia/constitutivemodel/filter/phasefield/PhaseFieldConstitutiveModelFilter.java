package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.phasefield;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/** This class represents a unified constitutive phase-field model filter
 * @author Livia Ramos
 * @since 18/09/2020
 */
public abstract class PhaseFieldConstitutiveModelFilter implements Serializable{

	private static final long serialVersionUID = 1L;	
	 
	  /** The strain tensor. */
	  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
	  
	  /** The stress tensor. */
	  public static final String STRESS_TENSOR = "STRESS_TENSOR";
	  
	  public static final String STRAINS = "STRAINS";
	  
	  public static final String TR_STRAINS = "TR_STRAINS";
	  
	  public static final String ACTIVE_TR_STRAINS = "ACTIVE_TR_STRAINS";
	  
	  public static final String COUPLED_INTEGRITY = "COUPLED_INTEGRITY";
	  
	  public static final String PHI = "PHI";
	    
	  public static final String Y_MAX = "Y_MAX";
	  
	  public static final String Y = "Y";
	  
	  public static final String PHI_X = "PHI_X";
	  
	  public static final String PHI_Y = "PHI_Y";
	  
	  public static final String PSI_0 = "PSI_0";
	  
	  public static final String PSI0_POSITIVE = "PSI0_POSITIVE";
	  
	  public static final String PSI0_NEGATIVE = "PSI0_NEGATIVE";
	  
	  public static final String P_POSITIVE = "P_POSITIVE";
	  
	  public static final String P_NEGATIVE = "P_NEGATIVE";
	  
	  public static final double ZERO = 0.000000001;
	  
	  /**
	   * init.
	   * @param previous The previous constitutives variables.
	   * @param cv The constitutives variables.
	   * @param am The analysis model.
	   * @param mat The material model.
	   */
	  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
	    throw new UnsupportedOperationException("This is not a valid operation!");
	  }
	  
	  /**
	   * update.
	   * @param previous The previous constitutives variables.
	   * @param cv The constitutives variables.
	   */
	  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
	    throw new UnsupportedOperationException("This is not a valid operation!");
	  }
	  
	  /**
	   * The phase-field constitutive tangent matrix for staggered solver, used in phase-field.
	   * @param am AnalysisModel.
	   * @param mat PhaseFieldGeneralMaterial.
	   * @param cv A hashmap with constitutive model values.
	   * @return Tangent phase-field constitutive matrix.
	   * @throws Exception
	   */
	  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	    throw new UnsupportedOperationException("This is not a valid operation!");
	  }
	  
	  /**
	   * The phase-field constitutive secant matrix for staggered solver, used in phase-field.
	   * @param am AnalysisModel.
	   * @param mat PhaseFieldGeneralMaterial.
	   * @param cv A hashmap with constitutive model values.
	   * @return Secant phase-field constitutive matrix.
	   * @throws Exception
	   */
	  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	    throw new UnsupportedOperationException("This is not a valid operation!");
	  }
	  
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
	  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	    throw new UnsupportedOperationException("This is not a valid operation!");
	  }

	  public void historicalPfVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception{
	    throw new UnsupportedOperationException("This is not a valid operation!");
	  }

}
