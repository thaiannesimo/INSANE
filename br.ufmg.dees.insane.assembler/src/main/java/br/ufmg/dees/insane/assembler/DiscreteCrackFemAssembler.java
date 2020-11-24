package br.ufmg.dees.insane.assembler;

/**
 * This class represents a staggered assembler for a phase-field fem model with discrete crack.
 * @author Livia Ramos
 * @since November, 2020
 *
 */
public class DiscreteCrackFemAssembler extends PhaseFieldFemAssembler implements PhaseFieldAssembler {


  private static final long serialVersionUID = 1L;

  /**
   * Constructs the assembler.
   */
  public DiscreteCrackFemAssembler() {
  }
  
  @Override
  public void update() throws Exception {
    super.update();
    this.numberEquations();
  }
  

}
