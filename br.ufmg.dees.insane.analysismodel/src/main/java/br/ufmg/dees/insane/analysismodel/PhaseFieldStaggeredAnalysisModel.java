package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * This interface implements the methods necessary in a phase-field analysis model for staggered solver.
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public interface PhaseFieldStaggeredAnalysisModel {
  
  /**
   * This method is used to get the B matrix related with phase-field degrees of freedom.
   * @param d The matrix containing local derivates of shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The B matrix
   */
  public IMatrix getAdditionalInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c);
  
  /**
   * This method is used to get the reducced B matrix related with phase-field degrees of freedom.
   * @param d The matrix containing local derivates of shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The reducced B matrix
   */
  public IMatrix getReduccedAdditionalInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c);

  /**
   * This method is used to get the transformation matrix related to the ReduccedAdditionalInternalVariablesOperator.
   * @param d The matrix containing local derivates of shape functions.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The transformation matrix
   */
  public IMatrix getAdditionalTransformationMatrix(IMatrix d, IMatrix c);
  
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
  
  public StringPointValues getAdditionalDofLabels();
  

}
