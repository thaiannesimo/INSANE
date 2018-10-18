package setuper;

import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ThermoMechanicalAm;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearThermoMechanicalConstModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.ThermoMechanicalMaterial;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.simulationmanager.ThermoMechanicalSimulationManager;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

public class ThermalSetuper extends FemSetuper {

  @Override
  public void setUp(SimulationManager simulationManager) {
    
    ThermoMechanicalSimulationManager sm = (ThermoMechanicalSimulationManager)simulationManager;
    
    //Set the problemDriver and the globalAnalysisModel on the model
    Model model = sm.getDataManager().getModel();         
    model.setProblemDriver(sm.getThermalProblemDriver());
    model.setGlobalAnalysisModel(sm.getThermalGlobalAnalysisModel());
    
    this.setPhysicsOnAnalysisModels(model);
    this.setPhysicsOnConstitutiveModels(model);
    this.setPhysicsOnMaterials(model);
    
    //Reset the model to the current physics
    model.init();
  }
  
  /**
   * Auxiliary method to set the physics into the multiphysics analysis models.
   */
  private void setPhysicsOnAnalysisModels(Model model) {
    AnalysisModel aux;
    Iterator<AnalysisModel> analysisModelsListIerator = model.getAnalysisModelsList().iterator();
    while (analysisModelsListIerator.hasNext()) {
      aux = analysisModelsListIerator.next();
      if (aux instanceof ThermoMechanicalAm) {
        ((ThermoMechanicalAm) aux).setActivePhysics(ThermoMechanicalAm.THERMAL);               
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
      if (aux instanceof LinearThermoMechanicalConstModel) {
        ((LinearThermoMechanicalConstModel) aux)
        .setActivePhysics(LinearThermoMechanicalConstModel.THERMAL);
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
      if (aux instanceof ThermoMechanicalMaterial) {
        ((ThermoMechanicalMaterial) aux)
        .setActivePhysics(ThermoMechanicalMaterial.THERMAL);

      }
    }
  }

  @Override
  public void resetToDefaultValues(SimulationManager sm) {
    Model model = ((ThermoMechanicalSimulationManager)sm).getDataManager().getModel();
    Iterator<Node> nodeIterator = model.getNodesList().iterator();        
    while (nodeIterator.hasNext()) {

      Node node = nodeIterator.next();
      node.assignInitialState();
      node.setNodeValues(Node.DOF_LABELS, model.getGlobalAnalysisModel().getDofLabels());
      int ndof = node.getNumberOfDegreesOfFreedom();
      
      BooleanPointValues restraints = new BooleanPointValues();
      DoublePointValues preStateVar = new DoublePointValues();
      DoublePointValues dualVar = new DoublePointValues();
      DoublePointValues equations = new DoublePointValues();
      DoublePointValues secDerStateVar = new DoublePointValues();
      
      for (int i = 0; i < ndof ; i++ ) {
        restraints.addPointValue(false);
        preStateVar.addPointValue(0.0);
        dualVar.addPointValue(0.0);
        equations.addPointValue(0.0);
        secDerStateVar.addPointValue(0.0);
      }
      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preStateVar);
      node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
      node.setNodeValues(Node.EQUATIONS, equations);
      node.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, secDerStateVar);
    }
  }

}
