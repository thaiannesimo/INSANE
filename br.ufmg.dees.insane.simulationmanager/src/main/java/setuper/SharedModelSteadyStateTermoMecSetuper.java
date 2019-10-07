package setuper;

import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ThermoMechanicalAm;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ThermoMechanicalCm;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.ThermoMechanicalMaterial;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ThermoMechanicalPd;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.ThermoMechanicalSolution;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

public class SharedModelSteadyStateTermoMecSetuper extends SinglePhysicsFemSetuper {

  private static final long serialVersionUID = 1L;
  
  private boolean activePhysics;

  //Keys to change the active behavior
  public static boolean THERMAL = true;
  public static boolean MECHANICAL = false;

  /**
   * Inform the user the active physics as a String.
   * @return The active physics.
   */
  public String getActivePhysics() {
    if (activePhysics == THERMAL) {
      return "THERMAL";
    } else {
      return "MECHANICAL";
    }
  }
  
  public SharedModelSteadyStateTermoMecSetuper() {
    super();
  }

  /**
   * Set the active physics. Use one of the static variables of this class as the parameter.
   * @param activePhysics The physics to be activated. 
   */
  public void setActivePhysics(boolean activePhysics, Model model, Solution solution) {
    //Update the active physics key
    this.activePhysics = activePhysics;   
       
    //Set the physics on the problemDriver and the globalAnalysisModel on the model
    ((ThermoMechanicalPd)model.getProblemDriver()).setActivePhysics(activePhysics);
    ((ThermoMechanicalAm)model.getGlobalAnalysisModel()).setActivePhysics(activePhysics);
    
    
    ((ThermoMechanicalSolution)solution).setActivePhysics(activePhysics);
    this.setPhysicsOnAnalysisModels(model);
    this.setPhysicsOnConstitutiveModels(model);
    this.setPhysicsOnMaterials(model);

    //Setup the model to the current physics
    this.setupModelToCurrentPhysics((FemModel)model);
  }
  
  private void setupModelToCurrentPhysics(FemModel model) {
    model.initKeys();
    Iterator<Node> nodeListIterator = model.getNodesList().iterator();
    Node aux;
    while(nodeListIterator.hasNext()) {
      aux = nodeListIterator.next();
      aux.clearDofLables();      
    }
    Iterator<Element> elementListIterator = model.getElementsList().iterator();
    Element auxElement;
    while (elementListIterator.hasNext()) {
      auxElement = elementListIterator.next();
      auxElement.setDofLabels();
      auxElement.setElementGlobalIndexes();
      auxElement.init();
    }
  }
  
  
  public void setUpAssembler(Model model, Solution solution) { 
    
    //get the solution for each physics
    Solution thermalSolution = ((ThermoMechanicalSolution)solution).getThermalSolution();
    Solution mechanicalSolution = ((ThermoMechanicalSolution)solution).getMechanicalSolution();
    
    //Set the active physics key
    this.activePhysics = MECHANICAL;
    
    //Set the physics on the problemDriver and the globalAnalysisModel on the model
    //the same model is shared between the thermal and the mechanical analyzes
    ((ThermoMechanicalPd)model.getProblemDriver()).setActivePhysics(activePhysics);
    ((ThermoMechanicalAm)model.getGlobalAnalysisModel()).setActivePhysics(activePhysics);

    //Set the physics on the multiphysics entities
    ((ThermoMechanicalSolution)solution).setActivePhysics(activePhysics);
    this.setPhysicsOnAnalysisModels(model);
    this.setPhysicsOnConstitutiveModels(model);
    this.setPhysicsOnMaterials(model);
    
    //init the assembler using the mechanical solution class
    super.setUpAssembler(model, mechanicalSolution); //alteracao nesse linha de this para super. O objetivo é chamar o método da superclasse Setuper!!!
    //conferir se é necessário criar a referência ao modelo  no objeto de assembler criado!!
    
    //Set the active physics key
    this.activePhysics = THERMAL;

    //Set the physics on the problemDriver and the globalAnalysisModel on the model
    ((ThermoMechanicalPd)model.getProblemDriver()).setActivePhysics(activePhysics);
    ((ThermoMechanicalAm)model.getGlobalAnalysisModel()).setActivePhysics(activePhysics);

    ((ThermoMechanicalSolution)solution).setActivePhysics(activePhysics);
    this.setPhysicsOnAnalysisModels(model);
    this.setPhysicsOnConstitutiveModels(model);
    this.setPhysicsOnMaterials(model);

    //Once the same assembler is shared by both solution classes, set
    //it on the thermal solution:
    thermalSolution.setAssembler(mechanicalSolution.getAssembler());    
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
        ((ThermoMechanicalAm) aux).setActivePhysics(activePhysics);               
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
      if (aux instanceof ThermoMechanicalCm) {
        ((ThermoMechanicalCm) aux).setActivePhysics(activePhysics);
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
        ((ThermoMechanicalMaterial) aux).setActivePhysics(activePhysics);

      }
    }
  }

  @Override
  public void resetToDefaultValues(Model model) {
    
    if (activePhysics == THERMAL) {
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
      //Otherwise, reset for a mechanical analysis
    } else {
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
}
