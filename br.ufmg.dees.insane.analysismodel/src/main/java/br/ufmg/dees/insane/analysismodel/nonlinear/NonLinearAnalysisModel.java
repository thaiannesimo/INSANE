package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public abstract class NonLinearAnalysisModel extends AnalysisModel {
  
  private static final long serialVersionUID = 1L;

  /**
   * Returns the Internal Variable operator matrix related to analysis model type.
   * @param d The matrix containing derivates of the shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions.
   * @param c The matrix containing nodal coordinates.
   * @param u The vector containing the nodal state variables
   * @return The matrix representing the transformation between internal
   *         variable and state variable (usually indicated as B)
   */
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Returns the Non-Linear Internal Variable Operator matrix related to analysis model type (Ex: matrix B).
   * @param d The matrix containing local derivates of shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The matrix representing the transformation between internal variable and state variable (B)
   */
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Modifies matrix of the Non-Linear Internal Variable Operator for the analysis model type.
   * @param e The matrix representing the transformation between internal variable and state variable (B).
   * @param p The matrix of material properties.
   * @return The matrix B modified.
   */
  public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the dual internal variables matrix for a point used in non-linear analysis.
   * @param a The IVector containing dual internal variables in the point.
   * @return The dual internal variables matrix for a point used in non-linear analysis.
   */
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the Almansi Internal Variables.
   * @param d The matrix containing derivates of the shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions.
   * @param c The matrix containing nodal coordinates.
   * @param u The vector containing the nodal state variables
   * @return the Almansi Internal Variables
   */
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the Almansi Internal Variables.
   * @param d The matrix containing derivates of the shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions.
   * @param c The matrix containing nodal coordinates.
   * @param u The vector containing the nodal state variables
   * @return the Almansi Internal Variables
   */
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    throw new UnsupportedOperationException("Operation not supported");
  }

}
