package setuper;

import java.util.Iterator;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryCondition;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCase;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;

public abstract class Setuper {
  
  
  
  public void applyBoundaryConditions(SimulationManager sm, String stateVarBcId, String dualVarBcId) {
    this.applyStateVarBoundaryCondition(sm, stateVarBcId);
    this.applyDualVarBoundaryCondition(sm, dualVarBcId);    
  }
  
  
  
  /**
   * Auxiliary method to apply the current state variable boundary condition.
   */
  private void applyStateVarBoundaryCondition(SimulationManager sm, String stateVarBcId) {    
    //Check for compatibility with older versions of Insane
    //where the restraints were directly applied to the nodes.
    if (! sm.getConditions().getStateVarBcs().isEmpty()) {
      StateVariableBoundaryConditionCombination svbcc = 
          sm.getConditions().getStateVarBcCombination(stateVarBcId);
      Iterator<StateVariableBoundaryConditionCase> cases = 
          svbcc.getStateVariableBoundaryConditionCases().iterator();
      StateVariableBoundaryConditionCase bcCase;
      while (cases.hasNext()) {
        //Apply the boundary conditions into the model
        bcCase = cases.next();
        StateVariableBoundaryCondition stateVarBc = bcCase.getStateVariableBoundaryCondition();
        BooleanPointValues affectedDofs = stateVarBc.getAffectedDofs();
        DoublePointValues prescribedValues = stateVarBc.getPrescribedValues();
        Iterator<String> nodeListIterator = stateVarBc.getEntitiesList()
            .getStringPointValue().iterator();
        while (nodeListIterator.hasNext()) {
          Node auxNode = sm.getModel().getNode(nodeListIterator.next());
          //check whether the node has been previously initialized.
          if (auxNode.getNodeValues().containsKey(Node.RESTRAINTS)
              && auxNode.getNodeValues().containsKey(Node.PRE_STATE_VARIABLE)) {

            BooleanPointValues rest = (BooleanPointValues)auxNode
                .getNodeValues(Node.RESTRAINTS);           
            DoublePointValues preValues = (DoublePointValues)auxNode
                .getNodeValues(Node.PRE_STATE_VARIABLE);
            //check whether the actual restraint contains any dof restrained          
            boolean containsRestrainedDof = false;
            for (int i = 0; i < rest.getSize(); i++) {
              if (rest.getBooleanPointValue(i) == true) {
                containsRestrainedDof = true;
              }
            }
            if (containsRestrainedDof == false) {
              auxNode.setNodeValues(Node.RESTRAINTS, affectedDofs);
              auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, prescribedValues);
            } else { //Manage the conflict           
              if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(
                  StateVariableBoundaryConditionCombination.REPLACE_STRATEGY)) {
                auxNode.setNodeValues(Node.RESTRAINTS, affectedDofs);
                auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, prescribedValues);
              }
              if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(
                  StateVariableBoundaryConditionCombination.COMBINE_STRATEGY)) {
                BooleanPointValues combined = stateVarBc.combineConditions(rest);
                auxNode.setNodeValues(Node.RESTRAINTS, combined);
                //Redefines the prescribed values based on the latest bc
                for (int i = 0 ; i < combined.getSize() ; i++) {
                  if (combined.getBooleanPointValue(i) == true) {
                    preValues.setPointValueAsDouble(i, prescribedValues.getDoublePointValue(i));
                  }
                }
                auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, preValues);
              } //End of solution of conflict by combine strategy
            } //End of conflict management
          } else {          
            auxNode.setNodeValues(Node.RESTRAINTS, affectedDofs);
            auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, prescribedValues);
          }          
        } // End of node list iterator
      } //End of cases to be combined
    } //End of the checking of list emptiness
    // applying penalty method (only in GFemModel)
    //Apply GFEM restraintCombination
    if ((sm.getModel() instanceof GFemModel)
        && (!((GFemModel) sm.getModel()).getRestraintCombinationsList().isEmpty())) {
      Iterator<ValueCombination> ite = ((GFemModel) sm.getModel()).getRestraintCombinationsList().iterator();
      ValueCombination restraintCombination = ite.next();
      sm.getSolution().setRestraintCombination(restraintCombination);
    }
  }
  
  
  /**
   * Auxiliary method to apply the current dual variable boundary condition.
   */
  private void applyDualVarBoundaryCondition(SimulationManager sm, String dualVarBcId) {
    LoadCombination lc = sm.getModel().getLoadCombination(dualVarBcId);
    sm.getSolution().setLoadCombination(lc);
  }
  
  
  /**
   * Resets the information into the nodes to an empty state.
   */
  public void resetValues(SimulationManager sm) {
   try {
      Iterator<Node> nodeIterator = sm.getModel().getNodesList().iterator();
      while (nodeIterator.hasNext()) {
        Node node = nodeIterator.next();
        node.assignInitialState();
        node.setNodeValues(Node.RESTRAINTS, this.getEmptyRestraints(sm));
        node.setNodeValues(Node.PRE_STATE_VARIABLE, this.getEmptyPrescribedValues(sm));
        node.setNodeValues(Node.DOF_LABELS, sm.getModel().getGlobalAnalysisModel().getDofLabels());
      }
    } catch(NullPointerException e) {      
    }
  }
  
  /**
   * Auxiliary method for mounting a BooleanPointValues representing
   * the restraints on a node on its initial state (free).
   * @return A new vector whose size is given by the number of degrees
   *     of freedom of the node.
   */
  private BooleanPointValues getEmptyRestraints(SimulationManager sm) {
    BooleanPointValues bpv = new BooleanPointValues();
    int numberOfDof = sm.getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom();
    for (int i = 0; i < numberOfDof; i++) {
      bpv.addPointValue(false);
    }          
    return bpv;
  }

  /**
   * Auxiliary method for mounting a DoublePointValues representing
   * the prescribed values on a node state variable on its initial state (free).
   * @return A new vector whose size is given by the number of degrees
   *     of freedom of the node.
   */
  private DoublePointValues getEmptyPrescribedValues(SimulationManager sm) {
    DoublePointValues dpv = new DoublePointValues();
    int numberOfDof = sm.getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom();
    for (int i = 0 ;i < numberOfDof; i++) {
      dpv.addPointValue(0.0);    
    }      
    return dpv;
  }  

}
