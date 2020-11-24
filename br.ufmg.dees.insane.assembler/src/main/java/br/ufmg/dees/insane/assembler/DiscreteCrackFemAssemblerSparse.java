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
  }
  
  /*protected int[] getElementEquations(Element e) {
	    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
	    ElementNode node;
	    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
	    int i = 0;
	    while (nodes.hasNext()) {
	      node = nodes.next();
	      int nDof = node.getNodeValues(Node.DOF_LABELS).getSize();
	      for (int j = 0; j < nDof; j++) {
	        if (nDof == this.getModel().getGlobalAnalysisModel().getNumberOfDof(1)) {
	          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
	        } else {
	          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
	        }
	      }
	      i += nDof;
	    }
	    return equations;
	  }*/
  

}
