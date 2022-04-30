package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * This interface implements the methods necessary in a phase-field analysis model for staggered solver for Meshfree.
 * @author Larissa Novelli
 * @since August, 2020
 *
 */
public interface PhaseFieldStaggeredAnalysisModelMeshfree {
  
  /**
   * Returns the vector representing the shape functions.
   * @param shape a matrix containing the shape functions
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the internal variables operator matrix
   */
  public IVector getMeshfreeShapeFunctions(IMatrix shape, IMatrix coords) ;
  
  /**
   * Returns the vector representing the shape functions.
   * @param shape a matrix containing the shape functions
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the internal variables operator matrix
   */
  public IVector getSmoothedMeshfreeShapeFunctions(IMatrix shape, IMatrix coords) ;
  
  
  /**
   * Returns the matrix representing the additional internal variables operator 
   * according to the analysis model (the matrix B). This method receives 
   * as input a matrix containing the shape functions and their derivatives, 
   * and a matrix containing cartesian nodal coordinates.
   * @param shape a matrix containing the shape functions and their derivatives
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the internal variables operator matrix
   */
  public IMatrix getMeshfreeAdditionalInternalVariablesOperator(IMatrix shape, IMatrix coords);
  
  /**
   * Returns the matrix representing the additional internal variables operator 
   * according to the analysis model (the matrix B). This method receives 
   * as input a matrix containing the shape functions and their derivatives, 
   * and a matrix containing cartesian nodal coordinates.
   * @param shape a matrix containing the shape functions 
   * @param dg a matrix containing the derivatives of the shape functions
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the internal variables operator matrix
   */
  public IMatrix getSmoothedMeshfreeAdditionalInternalVariablesOperator(IMatrix shape, IMatrix dg, IMatrix coords);
  
  /**
   * This method is used to get the reducced B matrix related with phase-field degrees of freedom.
   * @param shape a matrix containing the shape functions and their derivatives
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the internal variables operator matrix
   */
  public IMatrix getMeshfreeReduccedAdditionalInternalVariablesOperator(IMatrix shape, IMatrix coords);
  
  /**
   * This method is used to get the reducced B matrix related with phase-field degrees of freedom.
   * @param dg a matrix containing the derivatives of the shape functions
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the internal variables operator matrix
   */
  public IMatrix getSmoothedMeshfreeReduccedAdditionalInternalVariablesOperator(IMatrix dg, IMatrix coords);
  
  /**
   * This method returns the additional internal variables labels of the phase-field model.
   * @return array of strings
   */
  public String[] getAdditionalInternalVariablesLabels();
  
  /**
   * This method returns the additional dual internal variables labels of the phase-field model.
   * @return array of strings
   */
  public String[] getAdditionalDualInternalVariablesLabels();
  
  /**
   * This method returns the additional number of internal variables of the phase-field model.
   * @return integer
   */
  public int getNumberOfAdditionalInternalVariables();
  
  /**
   * This method returns the additional dof labels of the phase-field model.
   * @return integer
   */
  public StringPointValues getAdditionalDofLabels();
  
  /**
   * This method mounts the (D) Matrix used in Voigt notation from the constitutive fourth-order tensor (cijkl).
   * sigma = D epsilon
   * @param tensor The constitutive tensor.
   * @return Matrix D
   */
  public IMatrix reduceToVoigtMatrix(Tensor tensor);
  
  /**
   * This method mounts the complete strain tensor.
   * @param a Strains vector, in Voigt notation.
   * @param b Constitutive tensor.
   * @return The complete strain tensor.
   */
  public IMatrix getInternalVariablesTensor(IVector a, Tensor b);    

}
