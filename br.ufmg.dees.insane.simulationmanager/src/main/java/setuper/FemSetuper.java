package setuper;

import java.util.Iterator;

import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.initialconditions.NodalStateVariableInitialCondition;
import br.ufmg.dees.insane.initialconditions.StateVariableInitialCondition;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryCondition;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCase;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public abstract class FemSetuper extends Setuper {
  
  private static final long serialVersionUID = 1L;
  
  
  protected void applyStateVarBoundaryCondition(
      Model model,
      StateVariableBoundaryConditionCombination svbcc) {
    this.applyStateVarBoundaryCondition(model, svbcc, 0.0);
  }
  
  protected void applyStateVarBoundaryCondition(
      Model model,
      StateVariableBoundaryConditionCombination svbcc, double time) {
    Iterator<StateVariableBoundaryConditionCase> cases = 
        svbcc.getStateVariableBoundaryConditionCases().iterator();
    StateVariableBoundaryConditionCase bcCase;
    while (cases.hasNext()) {
      //Apply the boundary conditions
      bcCase = cases.next();
      StateVariableBoundaryCondition stateVarBc = bcCase.getStateVariableBoundaryCondition();
      BooleanPointValues affectedDofs = stateVarBc.getAffectedDofs();
      DoublePointValues prescribedValues = new DoublePointValues(stateVarBc.getPrescribedValues());
      prescribedValues.scale(bcCase.getValue(time));
      Iterator<String> nodeListIterator = stateVarBc.getEntitiesList()
          .getStringPointValue().iterator();
      while (nodeListIterator.hasNext()) {
        Node auxNode = model.getNode(nodeListIterator.next());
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
              for (int i = 0; i < combined.getSize(); i++) {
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
  }
  
  @Override
  public void applyBoundaryConditions(
      Model model,
      Solution solution,
      Conditions conditions,
      String stateVarBcId,
      String dualVarBcId) {
    //apply the state var boundary condition
    this.applyStateVarBoundaryCondition(model, conditions.getStateVarBcCombination(stateVarBcId));
    //apply the dual var boundary condition
    this.applyDualVarBoundaryCondition(model, solution, dualVarBcId);
  }
  
  /**
   * Auxiliary method to apply the current dual variable boundary condition.
   */
  protected void applyDualVarBoundaryCondition(Model model, Solution solution,
      String dualVarBcId) {
    LoadCombination lc = model.getLoadCombination(dualVarBcId);    
    solution.setLoadCombination(lc);
  }
  
  public void applyInitialCondition(Model model, InitialConditionSet ics) {
    if (ics != null) {
      //Iterate the list
      Iterator<StateVariableInitialCondition> stateVarIcsIteraor = ics.getInitialConditions().iterator();
      //Apply the initial condition on each entity into the list
      while (stateVarIcsIteraor.hasNext()) {
        //Get the curent initial condition object
        NodalStateVariableInitialCondition initialCond = (NodalStateVariableInitialCondition)(stateVarIcsIteraor.next());
        //Get the entities list: nodes that have the same initial values
        StringPointValues entities = initialCond.getEntitiesList();
        //Get the initial values for the state variable
        DoublePointValues dpv = initialCond.getValues();
        for (int i=0 ; i < entities.getSize() ; i++) {
          //Get one of the entities into the list, in this case one node
          Node node = model.getNode(entities.getStringPointValue(i));
          //Set the initial values
          node.setNodeValues(Node.STATE_VARIABLE, new DoublePointValues(dpv));
        }
      }
    }
  }
  
  public static FemSetuper createInstance(String name) {
    if (SinglePhysicsFemSetuper.class.getSimpleName().equalsIgnoreCase(name)) {
      return new SinglePhysicsFemSetuper();
    } else if (SharedModelSteadyStateTermoMecSetuper.class.getSimpleName().equalsIgnoreCase(name)) {
      return new SharedModelSteadyStateTermoMecSetuper();
    } else if (TimeDepThermalSetuper.class.getSimpleName().equalsIgnoreCase(name)) {
      return new TimeDepThermalSetuper();
    } else {
      return null;
    }
  }

}
