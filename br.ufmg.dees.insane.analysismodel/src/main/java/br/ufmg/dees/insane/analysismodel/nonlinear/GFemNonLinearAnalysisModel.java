package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A interface representing a GFem NonLinear Analysis Model.
 * @author Danilo Bento Oliveira, Samuel Silva Penna
 * @since 09/07/2020 
 */
public interface GFemNonLinearAnalysisModel extends GFemAnalysisModel {
 
  /**
   * Returns the Non-Linear Internal Variable Operator matrix related to
   * analysis model type (Ex: matrix Bl).
   * @param dG IMatrix
   * @param d2 IMatrix
   * @param n IMatrix
   * @param c IMatrix
   * @param u IMatrix
   * @return IMatrix
   */  
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c, IMatrix u);
  
  /**
  * Returns the Non-Linear Internal Variable Operator matrix related to
  * analysis model type (Ex: matrix BNl).
  * 
  * @param dG The matrix containing local derivates of shape functions.
  * @param d2 The matrix containing local second derivates of shape functions.
  * @param n The vector containing shape functions in natural coordinates.
  * @param c The matrix containing nodal coordinates in cartesian system.
  * @return The matrix representing the transformation between internal
  *         variable and state variable (B)
  */
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c);
 
 
  /**
  * Returns the dual internal variables matrix for a point used in non-linear
  * analysis.
  * 
  * @param a The IVector containing dual internal variables in the point.
  * @return The dual internal variables matrix for a point used in non-linear
  *         analysis.
  */
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a);
  
  /**
   * Returns the Almansi Internal Variables.
   * 
   * @param d The matrix containing derivates of the shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions.
   * @param c The matrix containing nodal coordinates.
   * @param u The vector containing the nodal state variables
   * @return the Almansi Internal Variables
   */
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u);


  /**
   * Returns the Almansi Internal Variables.
   *  
   * @param d The matrix containing derivates of the shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions.
   * @param c The matrix containing nodal coordinates.
   * @param u The vector containing the nodal state variables
   * @return the Almansi Internal Variables
   */
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u);

}
