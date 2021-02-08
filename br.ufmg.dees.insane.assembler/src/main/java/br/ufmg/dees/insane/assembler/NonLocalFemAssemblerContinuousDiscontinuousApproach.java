package br.ufmg.dees.insane.assembler;

/**
 * This class represents a non local staggered assembler for a phase-field fem model with discrete crack.
 * @author Livia Ramos
 * @since February, 2021
 *
 */
public class NonLocalFemAssemblerContinuousDiscontinuousApproach extends NonLocalFemAssembler {


  private static final long serialVersionUID = 1L;

  /**
   * Constructs the assembler.
   */
  public NonLocalFemAssemblerContinuousDiscontinuousApproach() {
  }
  
  @Override
  public void update() throws Exception {
    super.update();
    this.numberEquations();
  }
  
}
