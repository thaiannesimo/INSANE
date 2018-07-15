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
import br.ufmg.dees.insane.simulationmanager.CompatibilitySimulationManager;
import br.ufmg.dees.insane.simulationmanager.FemSimulationManager;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.simulationmanager.ThermoMechanicalSimulationManager;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

public class ThermoMechanicalSetuper extends FemSetuper {

  @Override
  public void setUp(SimulationManager simulationManager) {
    ThermoMechanicalSimulationManager sm = (ThermoMechanicalSimulationManager)simulationManager;
    Model model = sm.getDataManager().getModel();         
    model.setProblemDriver(sm.getMechanicalProblemDriver());
    //Set information on elements:
    Iterator<Element> elemIterator = model.getElementsList().iterator();
    Element aux;
    while (elemIterator.hasNext()) {
      aux = elemIterator.next();
      aux.setProblemDriver(sm.getMechanicalProblemDriver());      
      aux.setGlobalAnalysisModel(sm.getMechanicalGlobalAnalysisModel());
      this.setPhysicsOnAnalysisModels(model);
      this.setPhysicsOnConstitutiveModels(model);
      this.setPhysicsOnMaterials(model);
      aux.resetDegenerationsList();
    }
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
        ((ThermoMechanicalAm) aux).setActivePhysics(ThermoMechanicalAm.MECHANICAL);               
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
        .setActivePhysics(LinearThermoMechanicalConstModel.MECHANICAL);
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
        .setActivePhysics(LinearThermoMechanicalIsotropicMaterial.MECHANICAL);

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
          if (restraints.getSize() < ndof) {
            restraints.addPointValue(false);
            restraints.setPointValueAsBoolean(i, false);
          } else {
            restraints.setPointValueAsBoolean(i, false);
          }
          
        }
      }

      //Reset the prescribed state variable to its default values; 
      PointValues preStateVar = node.getNodeValues(Node.PRE_STATE_VARIABLE);
      if (preStateVar != null) {
        for (int i = 0; i < ndof; i++) {
          if (preStateVar.getSize() < ndof) {
            preStateVar.addPointValue(0.0);
            preStateVar.setPointValueAsDouble(i, 0.0);
          } else {
            preStateVar.setPointValueAsDouble(i, 0.0);
          }          
        }        
      }
      
      //Reset the derived state variable to its default values; 
      PointValues derivedStateVar = node.getNodeValues(Node.DERIVED_STATE_VARIABLE);
      if (derivedStateVar != null) {
        for (int i = 0; i < ndof; i++) {
          if (derivedStateVar.getSize() < ndof) {
            derivedStateVar.addPointValue(0.0);
            derivedStateVar.setPointValueAsDouble(i, 0.0);
          } else {
            derivedStateVar.setPointValueAsDouble(i, 0.0);
          }          
        }        
      }
      
      //Reset the derived state variable to its default values; 
      PointValues dualVar = node.getNodeValues(Node.DUAL_VARIABLE);
      if (dualVar != null) {
        for (int i = 0; i < ndof; i++) {
          if (dualVar.getSize() < ndof) {
            dualVar.addPointValue(0.0);
            dualVar.setPointValueAsDouble(i, 0.0);
          } else {
            dualVar.setPointValueAsDouble(i, 0.0);
          }          
        }        
      }
      
      //Reset the derived state variable to its default values; 
      PointValues equations = node.getNodeValues(Node.EQUATIONS);
      if (equations != null) {
        for (int i = 0; i < ndof; i++) {
          if (equations.getSize() < ndof) {
            equations.addPointValue(0);
            equations.setPointValueAsDouble(i, 0);
          } else {
            equations.setPointValueAsDouble(i, 0);
          }          
        }        
      }
      
      
      //Reset the second derived state variable to its default values; 
      PointValues secDerStateVar = node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE);
      if (secDerStateVar != null) {
        for (int i = 0; i < ndof; i++) {
          if (secDerStateVar.getSize() < ndof) {
            secDerStateVar.addPointValue(0.0);
            secDerStateVar.setPointValueAsDouble(i, 0.0);
          } else {
            secDerStateVar.setPointValueAsDouble(i, 0.0);
          }          
        }        
      }
      
      //Reset the unknown dual variable to its default values; 
      PointValues unknowDualVar = node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE);
      if (unknowDualVar != null) {
        for (int i = 0; i < ndof; i++) {
          if (unknowDualVar.getSize() < ndof) {
            unknowDualVar.addPointValue(0.0);
            unknowDualVar.setPointValueAsDouble(i, 0.0);
          } else {
            unknowDualVar.setPointValueAsDouble(i, 0.0);
          }          
        }        
      }
      
      
      //Reset the state variable to its default values; 
      PointValues stateVar = node.getNodeValues(Node.STATE_VARIABLE);
      if (stateVar != null) {
        for (int i = 0; i < ndof; i++) {
          if (stateVar.getSize() < ndof) {
            stateVar.addPointValue(0.0);
            stateVar.setPointValueAsDouble(i, 0.0);
          } else {
            stateVar.setPointValueAsDouble(i, 0.0);
          }          
        }        
      }
    }
  }
}
