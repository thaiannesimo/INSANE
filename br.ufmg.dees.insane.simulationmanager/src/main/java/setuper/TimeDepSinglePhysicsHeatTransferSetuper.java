package setuper;

import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.simulationmanager.TimeDependentHeatTransferSimulationManager;
import br.ufmg.dees.insane.solution.TimeDependentHeatTransfer;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;

public class TimeDepSinglePhysicsHeatTransferSetuper extends FemSetuper {
  
  public TimeDepSinglePhysicsHeatTransferSetuper(SimulationManager simulationManager) {
    super(simulationManager);
  }
  
  public void applyBoundaryConditions(String stateVarBcId, String dualVarBcId) {
    TimeDependentHeatTransferSimulationManager sm = (TimeDependentHeatTransferSimulationManager)simulationManager;
    super.applyBoundaryConditions(stateVarBcId, dualVarBcId);
    //Set the current state variable boundary condition combination
    StateVariableBoundaryConditionCombination stateVarBcCombination = sm.getCurrentConditions().getStateVarBcCombination(stateVarBcId);
    ((TimeDependentHeatTransfer)(sm.getCurrentSolution())).setStateVarBcCombination(stateVarBcCombination);    
  }
}
