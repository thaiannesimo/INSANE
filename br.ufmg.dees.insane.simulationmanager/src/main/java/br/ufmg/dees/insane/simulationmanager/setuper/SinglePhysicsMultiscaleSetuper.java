package br.ufmg.dees.insane.simulationmanager.setuper;

import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.simulationmanager.datamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;

public class SinglePhysicsMultiscaleSetuper extends SinglePhysicsSetuper {

  @Override
  protected void applyStateVarBoundaryCondition(Model model, StateVariableBoundaryConditionCombination svbcc, double time) {
    // TODO Auto-generated method stub

  }

  @Override
  public void resetToDefaultValues(Model model) {
    // TODO Auto-generated method stub

  }

  @Override
  public void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, String stateVarBcId, String dualVarBcId) {
    // TODO Auto-generated method stub

  }

  @Override
  public void applyInitialCondition(Model model, InitialConditionSet ics) {
    // TODO Auto-generated method stub

  }

  public void downscale() {
    // TODO Auto-generated method stub

  }

  public static void setMicroscaleModels(MultiscaleDataManager dataManager, Model microModel) throws Exception {

    Model macroModel = dataManager.getModel();

    for (Element element : macroModel.getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        String key = dg.getLabel();
        dataManager.setMicroscaleModel(key, microModel);
      }
    }

  }

}
