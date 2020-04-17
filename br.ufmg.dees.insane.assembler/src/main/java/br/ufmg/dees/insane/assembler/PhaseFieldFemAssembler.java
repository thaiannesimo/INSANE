package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ArrayList;

public class PhaseFieldFemAssembler extends FemAssembler {


  private static final long serialVersionUID = 1L;
  
  private int lastDispPositiveEquation;
  private int lastDispNegativeEquations;
  
  
  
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
      int gl = node.getNumberOfDegreesOfFreedom();
      // Loop over the dofs of each node
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom() - 1; i++) {
        
        // Unconstrained dof
        if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
          /*
           * Check if the dof is slave. If so, it is not numbered. Its number is
           * assigned outside the first loop over the nodes, when all the other
           * dofs have already been defined.
           */
          // TODO slave dofs are assumed to be externally unconstrained
          if (!node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF) || node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i).equals("false")) { // No master-slave
            this.setSizeOfXu(this.getSizeOfXu() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
            this.setSizeOfX(this.getSizeOfX() + 1);
          }
          // Constrained dof
        } else {
          this.setSizeOfXp(this.getSizeOfXp() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
          this.setSizeOfX(this.getSizeOfX() + 1);
        }
      }
    }
    
    //Stores in the class variables the last number of displacements negative and positive equations
    this.setLastDispNegativeEquations(-this.getSizeOfXp());
    this.setLastDispPositiveEquations(this.getSizeOfXu());
    
    //Number the phase-field equation
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      int position = node.getNumberOfDegreesOfFreedom() - 1; 
      if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(position)) {
        this.setSizeOfXu(this.getSizeOfXu() + 1);
        node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(position, this.getSizeOfXu());
        this.setSizeOfX(this.getSizeOfX() + 1);
      } else {
        this.setSizeOfXp(this.getSizeOfXp() + 1);
        node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(position, -this.getSizeOfXp());
        this.setSizeOfX(this.getSizeOfX() + 1);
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

  /**
   * Method that returns the last displacement positive equation.
   * @return integer that represents the number of displacements positive equations.
   */
  public int getNumOfDispPositiveEquations() {
    return lastDispPositiveEquation;
  }

  /**
   * Set the number of the last displacement positive equation.
   * @param lastDispPositiveEquations integer that represents the number of the last displacement positive equation.
   */
  public void setLastDispPositiveEquations(int lastDispPositiveEquations) {
    this.lastDispPositiveEquation = lastDispPositiveEquations;
  }

  /**
   * Method that returns the number of displacements negative equation.
   * @return integer that represents the number of the last displacement positive equation.
   */
  public int getLastDispNegativeEquations() {
    return lastDispNegativeEquations;
  }

  /**
   * Set the number of the last displacements negative equation.
   * @param numLastNegativeEquations integer that represents the number of the last displacement negative equation.
   */
  public void setLastDispNegativeEquations(int numLastNegativeEquations) {
    this.lastDispNegativeEquations = numLastNegativeEquations;
  }

  

}
