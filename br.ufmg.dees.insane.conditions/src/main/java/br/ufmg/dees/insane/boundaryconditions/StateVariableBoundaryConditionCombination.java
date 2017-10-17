package br.ufmg.dees.insane.boundaryconditions;

import java.util.ArrayList;
import java.util.Iterator;

public class StateVariableBoundaryConditionCombination {
  
  private static final String COMBINE_STRATEGY = "COMBINE";
  
  private static final String REPLACE_STRATEGY = "REPLACE";
  
  private static final String IGNORE_LAST_STRATEGY = "REPLACE";
  
  private String confictSolutionStrategy;

  /** The label of this State Variable Boundary Condition Combination. */
  private String label;
  
  private ArrayList<StateVariableBoundaryCondition> stateVariableBcCombination;
  
  public Iterator<StateVariableBoundaryCondition> getStateVariableBcCombList() {
    return this.stateVariableBcCombination.iterator();
  }
  
  
  
}
