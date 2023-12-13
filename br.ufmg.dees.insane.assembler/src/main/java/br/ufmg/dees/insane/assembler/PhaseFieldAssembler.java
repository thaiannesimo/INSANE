package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class represents an staggered assembler for a phase-field fem model.
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public interface PhaseFieldAssembler {
  
  /**
   * Mounts the incremental phase field stiffness matrix for a staggered solver.
   * @return Phase-field incremental Cuu.
   * @throws Exception
   */
  public IMatrix getPfIncrementalCuu() throws Exception;
  
  /**
   * Method to get the unknown nodal phase-field vector.
   * @return Vector Xufi
   */
  public IVector getXufi();
  
  /**
   * This method mounts the phase-field residual referring to non restricted degrees of freedom (Positive equations).
   * @return Vector with phase-field residual.
   * @throws Exception
   */
  public IVector getPfFp() throws Exception;
  
  /**
   * Sets the specified Phase-Field State Variables to their Nodes.
   * 
   * <p>The data in input vector must be stored in the same order of equations.<br>
   * Ex.: Xu[0] is related to equation 1.
   * @param xu A IVector containing the state variables.
   */
  public void setXufi(IVector xufi);
  
  /**
   * This method organizes the PressureLoad that is used in phase field model with pressure load in the
   * fracture domain. The nodal pressure load values for each element are calculated in the specific 
   * problem driver for that problem
   * @return Vector with pressure load.
   * @throws Exception
   */
  public IVector getPressureLoad() throws Exception; 
  
  public IVector getSelfWeight() throws Exception; 

}
