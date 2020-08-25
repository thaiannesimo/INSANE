package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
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
   * This method is used to get the reducced B matrix related with phase-field degrees of freedom.
   * @param shape a matrix containing the shape functions and their derivatives
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the internal variables operator matrix
   */
  public IMatrix getMeshfreeReduccedAdditionalInternalVariablesOperator(IMatrix shape, IMatrix coords);
  
  /**
   * Returns the matrix representing the additional internal variables operator 
   * according to the analysis model (the matrix B). This method receives 
   * as input a matrix containing the shape functions and their derivatives, 
   * and a matrix containing cartesian nodal coordinates.
   * @param shape a matrix containing the shape functions 
   * @param dg a matrix containing the derivatives
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the internal variables operator matrix
   */
  public IMatrix getMeshfreeAdditionalInternalVariablesOperator(IMatrix shape, IMatrix dg, IMatrix coords);
  
  public String[] getAdditionalInternalVariablesLabels();
  
  public String[] getAdditionalDualInternalVariablesLabels();
  
  public int getNumberOfAdditionalInternalVariables();
  
  public StringPointValues getAdditionalDofLabels();
    

}
