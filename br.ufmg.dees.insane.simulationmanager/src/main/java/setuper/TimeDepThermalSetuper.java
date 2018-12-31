package setuper;

import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.TimeDependentHeatTransfer;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;

public class TimeDepThermalSetuper extends SharedModelSteadyStateTermoMecSetuper {
  
  private static final long serialVersionUID = 1L;

  public TimeDepThermalSetuper() {
    super();
  }

  public void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, String stateVarBcId, String dualVarBcId) {
    super.applyBoundaryConditions(model, solution, conditions, stateVarBcId, dualVarBcId);
    //Set the current state variable boundary condition combination
    StateVariableBoundaryConditionCombination stateVarBcCombination = conditions.getStateVarBcCombination(stateVarBcId);
    ((TimeDependentHeatTransfer)solution).setStateVarBcCombination(stateVarBcCombination);    
  }
}
