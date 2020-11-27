package br.ufmg.dees.insane.assembler;

/**
 * This class represents a non local staggered assembler for a phase-field fem model with discrete crack.
 * @author Livia Ramos
 * @since November, 2020
 *
 */
public class NonLocalDiscreteCrackFemAssemblerSparse extends NonLocalPhaseFieldFemAssemblerSparse implements PhaseFieldAssembler {


  private static final long serialVersionUID = 1L;
  
  /**
   * Constructs the assembler.
   */
  public NonLocalDiscreteCrackFemAssemblerSparse() {
  }

  @Override
  public void update() throws Exception {
    super.update();
    this.numberEquations();
    this.setSparseDs();
  }
  

}
