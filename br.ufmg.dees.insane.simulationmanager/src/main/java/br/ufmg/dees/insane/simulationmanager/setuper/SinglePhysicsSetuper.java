package br.ufmg.dees.insane.simulationmanager.setuper;

import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;

public abstract class SinglePhysicsSetuper extends Setuper {

  private static final long serialVersionUID = 1L;

  protected void applyStateVarBoundaryCondition(Model model, StateVariableBoundaryConditionCombination svbcc) {
    this.applyStateVarBoundaryCondition(model, svbcc, 0.0);
  }

  protected abstract void applyStateVarBoundaryCondition(Model model, StateVariableBoundaryConditionCombination svbcc, double time);
  
  @Override
  public abstract void resetToDefaultValues(Model model);

  @Override
  public abstract void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, String stateVarBcId, String dualVarBcId);


  @Override
  public abstract void applyInitialCondition(Model model, InitialConditionSet ics);
  
  public static SinglePhysicsSetuper createInstance(String name) {
    if (SinglePhysicsFemSetuper.class.getSimpleName().equalsIgnoreCase(name)) {
      return new SinglePhysicsFemSetuper();
    } else if (SinglePhysicsMultiscaleSetuper.class.getSimpleName().equalsIgnoreCase(name)){
      return new SinglePhysicsMultiscaleSetuper();
//    } else if (SharedModelSteadyStateTermoMecSetuper.class.getSimpleName().equalsIgnoreCase(name)) {
//      return new SharedModelSteadyStateTermoMecSetuper();
//    } else if (TimeDepThermalSetuper.class.getSimpleName().equalsIgnoreCase(name)) {
//      return new TimeDepThermalSetuper();
    } else {
      return null;
    }
  }


}
