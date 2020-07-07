package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * This class represents an staggered assembler for a phase-field model.
 * @author Hugo Mouro Leao
 * @since July, 2020
 *
 */
public class PhaseFieldFemAssembler extends FemAssembler {


  private static final long serialVersionUID = 1L;

  private int sizeOfXufi;
  private int sizeOfXpfi;
  
  /**
   * Method used to get the size of nodal phase-field unknown vector referring to phase-field values for the staggered solver.
   * @return int that represents the size of the vector.
   */
  public int getSizeOfXufi() {
    return sizeOfXufi;
  }

  /**
   * Modify the size of nodal phase-field unknown vector referring to phase-field values for the staggered solver.
   * @param sizeOfXufi New vector size.
   */
  public void setSizeOfXufi(int sizeOfXufi) {
    this.sizeOfXufi = sizeOfXufi;
  }

  /**
   * Method used to get the size of nodal phase-field prescribed vector referring to phase-field values for the staggered solver.
   * @return int that represents the size of the vector.
   */
  public int getSizeOfXpfi() {
    return sizeOfXpfi;
  }

  /**
   * Modify the size of nodal phase-field unknown vector referring to phase-field values for the staggered solver.
   * @param sizeOfXpfi New vector size.
   */
  public void setSizeOfXpfi(int sizeOfXpfi) {
    this.sizeOfXpfi = sizeOfXpfi;
  }

  public PhaseFieldFemAssembler() {
    super();
  }

  @Override
  public void numberEquations() {
    this.initEquations();

    Node node;
    ArrayList<Node> listNodes = this.getModel().getNodesList();
    // Loop over the nodes of the model
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      // Loop over the dofs of each node
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        // Unconstrained dof
        if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
          /*
           * Check if the dof is slave. If so, it is not numbered. Its number is
           * assigned outside the first loop over the nodes, when all the other
           * dofs have already been defined.
           */
          // TODO slave dofs are assumed to be externally unconstrained
          if (!node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF) || node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i).equals("false")) { // No master-slave
            if ((node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i)).equals("PF")) {
              this.setSizeOfXufi(this.getSizeOfXufi() + 1);
              node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXufi());
              this.setSizeOfX(this.getSizeOfX() + 1);
            } else {
              this.setSizeOfXu(this.getSizeOfXu() + 1);
              node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
              this.setSizeOfX(this.getSizeOfX() + 1);
            }
          }
          // Constrained dof
        } else {
          if ((node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i)).equals("PF")) {
            this.setSizeOfXpfi(this.getSizeOfXpfi() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXpfi());
            this.setSizeOfX(this.getSizeOfX() + 1);
          } else {
            this.setSizeOfXp(this.getSizeOfXp() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
            this.setSizeOfX(this.getSizeOfX() + 1);
          }
        }
      }
    }

    /*
     * Slave dofs numbering. To each slave dof, the number of the correspondent
     * master dof is assigned
     */
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      // Loop over the dofs of the selected node
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) == 0 && node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)) {
          String masterLabel = node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i);
          int masterEq = this.getModel().getNode(masterLabel).getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, masterEq);
        }
      }
    }
  }
  
  @Override
  protected int[] getElementEquations(Element e) {
    int numberOfNodes = e.getIncidence().size();
    int[] equations = new int[e.getNumberOfDegreesOfFreedom() - numberOfNodes];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      int nDof = node.getDofLables().getSize();
      int position = 0;
      for (int j = 0; j < nDof; j++) {
        if (!(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(j)).equals("PF")) {
          if (nDof == this.getModel().getGlobalAnalysisModel().getNumberOfDof(1)) {
            equations[position + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));;
          } else {
            equations[position + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
          }
          position += 1;
        }
      }
      i += nDof - 1;
    }
    return equations;
  }
  
  protected int[] getPFElementEquations(Element e) {
    int numberOfNodes = e.getIncidence().size();
    int[] equations = new int[numberOfNodes];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      int nDof = node.getDofLables().getSize();
      for (int j = 0; j < nDof; j++) {
        if ((node.getNodeValues(Node.DOF_LABELS).getStringPointValue(j)).equals("PF")) {
          if (nDof == this.getModel().getGlobalAnalysisModel().getNumberOfDof(1)) {
            equations[i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));;
          } else {
            equations[i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
          }
        }
      }
      i += 1;
    }
    return equations;
  }
  
  @Override
  public IVector getXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    int k;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (!(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i).equals("PF"))) {
              k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
            if (k > 0) {
              aux.setElement(k - 1, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
            }
          }
        }
      }
    }
    return (aux);
  }
  
  /**
   * Method to get the unknown nodal phase-field vector.
   * @return Vector Xufi
   */
  public IVector getXufi() {
    IVector aux = new IVector(this.getSizeOfXufi());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    int k;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if ((node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i).equals("PF"))) {
              k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
            if (k > 0) {
              aux.setElement(k - 1, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
            }
          }
        }
      }
    }
    return (aux);
  }
  
  @Override
  public IVector getXp() {
    IVector aux = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (!(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i).equals("PF"))) {
          int k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (k < 0) {
            if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
              aux.setElement(-k - 1, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
            } else {
              aux.setElement(-k - 1, 0.0);
            }
          }
        }
      }
    }
    return (aux);
  }
  
  /**
   * Method to get the prescribed nodal phase-field vector.
   * @return Vector Xufi
   */
  public IVector getXpfi() {
    IVector aux = new IVector(this.getSizeOfXpfi());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if ((node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i).equals("PF"))) {
          int k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (k < 0) {
            if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
              aux.setElement(-k - 1, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
            } else {
              aux.setElement(-k - 1, 0.0);
            }
          }
        }
      }
    }
    return (aux);
  }
  
  @Override
  public void initEquations() {
    this.setSizeOfXufi(0);
    this.setSizeOfXpfi(0);
    super.initEquations();
  }

  

  

}
