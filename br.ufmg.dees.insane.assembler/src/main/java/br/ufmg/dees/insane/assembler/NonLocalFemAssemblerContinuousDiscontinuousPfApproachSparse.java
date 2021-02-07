package br.ufmg.dees.insane.assembler;

import java.util.ListIterator;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

/**
 * This class represents a non local staggered assembler for a phase-field fem model with discrete crack.
 * @author Livia Ramos
 * @since November, 2020
 *
 */
public class NonLocalFemAssemblerContinuousDiscontinuousPfApproachSparse extends NonLocalPhaseFieldFemAssemblerSparse implements PhaseFieldAssembler {


  private static final long serialVersionUID = 1L;
  
  /**
   * Constructs the assembler.
   */
  public NonLocalFemAssemblerContinuousDiscontinuousPfApproachSparse() {
  }

  @Override
  public void update() throws Exception {
    super.update();
    this.updateEquationsPF();
    this.numberEquations();
    this.setSparseDs();
    this.setSparseDsPf();
  }
  
  /**
 * This methods is responsible to update the numbering of phase-field nodal equations.
 */
public void updateEquationsPF() {
	this.setSizeOfXufi(0);
	this.setSizeOfXpfi(0);
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      IntPointValues ipv = new IntPointValues();
      ipv.addPointValue(0);
      node.setNodeValues(Node.ADDITIONAL_EQUATIONS, ipv);
    }
  }

}
