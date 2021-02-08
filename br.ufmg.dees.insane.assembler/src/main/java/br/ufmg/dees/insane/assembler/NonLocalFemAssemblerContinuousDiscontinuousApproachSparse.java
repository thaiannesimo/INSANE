package br.ufmg.dees.insane.assembler;

/**
 * This class represents a non local staggered assembler for a phase-field fem model with discrete crack.
 * @author Livia Ramos
 * @since February, 2021
 *
 */
public class NonLocalFemAssemblerContinuousDiscontinuousApproachSparse extends NonLocalFemAssemblerSparce {


  private static final long serialVersionUID = 1L;
  
  /**
   * Constructs the assembler.
   */
  public NonLocalFemAssemblerContinuousDiscontinuousApproachSparse() {
  }

  @Override
  public void update() throws Exception {
    super.update();
    this.numberEquations();
    this.setSparseDs();
  }

}
