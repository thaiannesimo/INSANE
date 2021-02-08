package br.ufmg.dees.insane.assembler;

/**
 * This class represents a staggered assembler for a phase-field fem model with discrete crack.
 * @author Livia Ramos
 * @since February, 2021
 *
 */
public class FemAssemblerContinuousDiscontinuousApproachSparse extends FemAssemblerSparse {


  private static final long serialVersionUID = 1L;
  
  /**
   * Constructs the assembler.
   */
  public FemAssemblerContinuousDiscontinuousApproachSparse() {
  }

  @Override
  public void update() throws Exception {
    super.update();
    this.numberEquations();
    this.setSparseDs();
  }
  
}
