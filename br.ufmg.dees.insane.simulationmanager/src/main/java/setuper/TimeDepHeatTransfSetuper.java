package setuper;

import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.solution.TimeDependentHeatTransfer;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;

public class TimeDepHeatTransfSetuper extends FemSetuper {
  
  public void applyBoundaryConditions(SimulationManager sm, String stateVarBcId, String dualVarBcId) {
    super.applyBoundaryConditions(sm, stateVarBcId, dualVarBcId);
    //Set the current state variable boundary condition combination
    StateVariableBoundaryConditionCombination stateVarBcCombination = sm.getCurrentConditions().getStateVarBcCombination(stateVarBcId);
    ((TimeDependentHeatTransfer)(sm.getCurrentSolution())).setStateVarBcCombination(stateVarBcCombination);    
  }
}
