package br.ufmg.dees.insane.assembler;

import java.util.ListIterator;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;

/**
 * This class represents a staggered assembler for a phase-field fem model with discrete crack.
 * @author Livia Ramos
 * @since November, 2020
 *
 */
public class DiscreteCrackFemAssemblerSparse extends PhaseFieldFemAssemblerSparse implements PhaseFieldAssembler {


  private static final long serialVersionUID = 1L;
  
  /**
   * Constructs the assembler.
   */
  public DiscreteCrackFemAssemblerSparse() {
  }

  @Override
  public void update() throws Exception {
    super.update();
    this.numberEquations();
    this.setSparseDs();
  } 

}
