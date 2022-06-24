package br.ufmg.dees.insane.assembler;

/**
 * This class represents a staggered assembler for a phase-field fem model with discrete crack.
 * @author Livia Ramos
 * @since February, 2021
 *
 */
public class FemAssemblerContinuousDiscontinuousApproach extends FemAssembler {


  private static final long serialVersionUID = 1L;

  /**
   * Constructs the assembler.
   */
  public FemAssemblerContinuousDiscontinuousApproach() {
  }
  
  @Override
  public void update() throws Exception {
    super.update();
    this.numberEquations();
  }
  
}
