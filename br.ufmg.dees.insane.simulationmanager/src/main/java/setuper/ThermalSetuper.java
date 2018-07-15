package setuper;

import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ThermoMechanicalAm;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearThermoMechanicalConstModel;
import br.ufmg.dees.insane.materialmedia.material.LinearThermoMechanicalIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.simulationmanager.ThermoMechanicalSimulationManager;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

public class ThermalSetuper extends FemSetuper {

  @Override
  public void setUp(SimulationManager simulationManager) {
    ThermoMechanicalSimulationManager sm = (ThermoMechanicalSimulationManager)simulationManager;
    Model model = sm.getDataManager().getModel();
    //Solution solution = sm.getThermalSolution();    
    //Assembler assembler = initAssembler(model, solution);
    //solution.setAssembler(assembler);    
    model.setProblemDriver(sm.getThermalProblemDriver());
    //Set information on elements:
    Iterator<Element> elemIterator = model.getElementsList().iterator();
    Element aux;
    while (elemIterator.hasNext()) {
      aux = elemIterator.next();
      aux.setProblemDriver(sm.getThermalProblemDriver());      
      aux.setGlobalAnalysisModel(sm.getThermalGlobalAnalysisModel());
      this.setPhysicsOnAnalysisModels(model);
      this.setPhysicsOnConstitutiveModels(model);
      this.setPhysicsOnMaterials(model);
    }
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
      if (aux instanceof LinearThermoMechanicalIsotropicMaterial) {
        ((LinearThermoMechanicalIsotropicMaterial) aux)
        .setActivePhysics(LinearThermoMechanicalIsotropicMaterial.THERMAL);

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
      //Reset the restraints to its default values
      PointValues restraints = node.getNodeValues(Node.RESTRAINTS);
      if (restraints != null) {
        for (int i = 0; i < ndof; i++) {
          restraints.setPointValueAsBoolean(i, false);
        }
      }

      //Reset the prescribed state variable to its default values; 
      PointValues preStateVar = node.getNodeValues(Node.PRE_STATE_VARIABLE);
      if (preStateVar != null) {
        for (int i = 0; i < ndof; i++) {
          preStateVar.setPointValueAsDouble(i, 0.0);
        }        
      }
    }
  }

}
