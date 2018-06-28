package setuper;

import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ThermoStructuralAm;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearThermoStructConstModel;
import br.ufmg.dees.insane.materialmedia.material.LinearThermoStructuralIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.simulationmanager.ThermoMechanicalSimulationManager;

public class ThermalSetuper extends Setuper {

  @Override
  public void setUp(SimulationManager simulationManager) {
    ThermoMechanicalSimulationManager sm = (ThermoMechanicalSimulationManager)simulationManager;
    Model model = sm.getDataManager().getModel();
    model.setProblemDriver(sm.getThermalProblemDriver());
    //Set information on elements:
    Iterator<Element> elemIterator = model.getElementsList().iterator();
    Element aux;
    while(elemIterator.hasNext()) {
      aux = elemIterator.next();
      aux.setProblemDriver(sm.getThermalProblemDriver());      
      aux.setGlobalAnalysisModel(sm.getThermalGlobalAnalysisModel());
      this.setPhysicsOnAnalysisModels(model);
      this.setPhysicsOnConstitutiveModels(model);
      this.setPhysicsOnMaterials(model);
    }
  }

  @Override
  public void applyBoundaryConditions(SimulationManager sm, String stateVarBcId, String dualVarBcId) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void applyInitialCondition(SimulationManager sm, String initialCondId) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void reset(SimulationManager sm) {
    // TODO Auto-generated method stub
    
  }
  
  /**
   * Auxiliary method to set the physics into the multiphysics analysis models.
   */
  private void setPhysicsOnAnalysisModels(Model model) {
    AnalysisModel aux;
    Iterator<AnalysisModel> analysisModelsListIerator = model.getAnalysisModelsList().iterator();
    while (analysisModelsListIerator.hasNext()) {
      aux = analysisModelsListIerator.next();
      if (aux instanceof ThermoStructuralAm) {
        ((ThermoStructuralAm) aux).setActivePhysics(ThermoStructuralAm.THERMAL);               
      }
    }
  }
  
  /**
   * Auxiliary method to set the physics into the multiphysics constitutive models.
   */
  private void setPhysicsOnConstitutiveModels(Model model) {
    ConstitutiveModel aux;
    Iterator<ConstitutiveModel> constModelListIerator = 
        model.getConstitutiveModelsList().iterator();
    while (constModelListIerator.hasNext()) {
      aux = constModelListIerator.next();
      if (aux instanceof LinearThermoStructConstModel) {
        ((LinearThermoStructConstModel) aux)
        .setActivePhysics(LinearThermoStructConstModel.THERMAL);
      }
    }
  }
  
  /**
   * Auxiliary method to set the physics into the multi-physics materials.
   * @param key The physics to be set.
   */
  private void setPhysicsOnMaterials(Model model) {
    Material aux;
    Iterator<Material> materialListIerator = model.getMaterialsList().iterator();
    while (materialListIerator.hasNext()) {
      aux = materialListIerator.next();
      if (aux instanceof LinearThermoStructuralIsotropicMaterial) {
        ((LinearThermoStructuralIsotropicMaterial) aux)
        .setActivePhysics(LinearThermoStructuralIsotropicMaterial.THERMAL);

      }
    }
  }


}
