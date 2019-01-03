package datamanager;

import java.util.ArrayList;
import java.util.Iterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.conditions.MultiphysicsSet;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.initialconditions.StateVariableInitialCondition;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

public abstract class ThermoMechanicalDataManager extends DataManager {
  
  protected Assembler thermalAssembler;
  protected Assembler mechanicalAssembler;  
  protected Model thermalModel;  
  protected Model mechanicalModel;
  protected Conditions conditions;
  
  public static final String CONDITIONS = "CONDITIONS";

  
  public Conditions getConditions() {
    return conditions;
  }

  public void setConditions(Conditions conditions) {
    this.conditions = conditions;
    super.addCondition(CONDITIONS, conditions);
  }
  
  /**
   * Returns the thermal model.
   * @return the thermal model
   */
  public Model getThermalModel() {
    return this.thermalModel;
  }
  
  /**
   * Sets the thermal model.
   * @param model the thermal model to be set on this data manager
   */  
  public abstract void setThermalModel(Model model);
  
  /**
   * Returns the mechanical model.
   * @return the mechanical model
   */
  public Model getMechanicalModel() {
    return this.mechanicalModel;
  }

  /**
   * Sets the mechanical model.
   * @param model the mechanical model to be set on this data manager
   */
  public abstract void setMechanicalModel(Model model);
  
  /**
   * Returns the thermal assembler.
   * @return the thermal assembler.
   */
  public Assembler getThermalAssembler() {
    return this.thermalAssembler;
  }
  
  
  /**
   * Sets the thermal assembler.
   * @param assembler the thermal assembler to be set on this data manager
   */ 
  public abstract void setThermalAssembler(Assembler assembler);


  /**
   * Returns the mechanical assembler.
   * @return the mechanical assembler
   */
  public Assembler getMechanicalAssembler() {
    return this.mechanicalAssembler;
  }
  
  /**
   * Sets the mechanical assembler.
   * @param assembler the mechanical assembler to be set on this data manager
   */  
  public abstract void setMechanicalAssembler(Assembler assembler);
 
  /**
   * Fill the key TEMPERATURE at each Node with the values
   * calculated during the thermal analysis.
   * This method presumes that the discretization is identical for both models.
   */
//  public void fillTemperatureOnNodes(Model thermalModel, Model mechanicalModel) {
//    //Auxiliary fields
//    DoublePointValues auxTemperature;    
//    Element auxElementInThermalModel; 
//    ElementNode auxNodeInThermalModel;    
//    Element auxElementInMechanicalModel;
//    ElementNode auxNodeInMechanicalModel;
//    ArrayList<ElementNode> thermalAuxElementIncidence;
//    ArrayList<ElementNode> mechanicalAuxElementIncidence;
//    
//    //Get the lists
//    ArrayList<Element> thermalModelElementList = thermalModel.getElementsList();
//    ArrayList<Element> mechanicalModelElementList = mechanicalModel.getElementsList();
//    
//    //Transfer the temperature from one element list to the other
//    for (int i = 0; i < thermalModelElementList.size() ; i++) {
//      //For each element in each list:
//      auxElementInThermalModel = thermalModelElementList.get(i);
//      auxElementInMechanicalModel = mechanicalModelElementList.get(i);
//      //Get the incidences
//      thermalAuxElementIncidence = auxElementInThermalModel.getIncidence();
//      mechanicalAuxElementIncidence = auxElementInMechanicalModel.getIncidence();
//      for (int j = 0; i < thermalAuxElementIncidence.size() ; i++) {
//      //For each node in each element:
//        auxNodeInThermalModel = thermalAuxElementIncidence.get(j);
//        auxNodeInMechanicalModel = mechanicalAuxElementIncidence.get(j);
//        //Get the temperature from the thermal analysis
//        auxTemperature = (DoublePointValues)(auxNodeInThermalModel.getNode().getNodeValues(ElementNode.STATE_VARIABLE));
//        //Set the temperature in the mechanical model
//        auxNodeInMechanicalModel.getElementNodeValues().put(ElementNode.TEMPERATURE, auxTemperature);        
//      }
//    }
//  }
  
  /**
   * This method sets the TEMPERATURE and the INITAL_TEMPERATURE on the
   * mechanical model before a mechanical solution begins in a thermo-mechanical problem.
   */  
  public void setInitialTemperaturesOnMechanicalModel(MultiphysicsSet activeMultiphysicsBcSet) {
    //Auxiliary field
    StateVariableInitialCondition auxIc;
    
    //Get the thermal boundary condition set label from the multiphysics set
    String thermalSetId = activeMultiphysicsBcSet.getThermalSetId();   
    
    //Get the thermal conditions set (boundary conditions + initial conditions)
    CombinationSet thermalCombSet = conditions.getCombinationSet(thermalSetId);
    
    //Get the thermal initial condition Id
    String thermalInitialConditionSetId = thermalCombSet.getInitialConditionSetId();
    
    //Get the thermal initial condition set
    InitialConditionSet ics = conditions.getInitialConditionSet(thermalInitialConditionSetId);
    
    //Iterate over the list of StateVariableInitialConditions in the thermal initial condition set 
    Iterator<StateVariableInitialCondition> icList = ics.getInitialConditions().iterator();       
    while(icList.hasNext()) {
      //Get the next StateVariableInitialCondition object
      auxIc = icList.next();
      //Get the initial temperature
      double initialTemperature = auxIc.getValues().getDoublePointValue(0);
      //Get the labels of the nodes subjected to this initial condition
      StringPointValues spv = auxIc.getEntitiesList();
      //For each node, set the initial temperature:
      for (int i=0; i < spv.getSize() ; i++) {
        String nodeId = spv.getPointValue(i);
        DoublePointValues dpvInitialTemp = new DoublePointValues();
        dpvInitialTemp.addPointValue(initialTemperature);
        mechanicalModel.getNode(nodeId).getNodeValues().put(Node.INITIAL_TEMPERATURE, dpvInitialTemp);
        mechanicalModel.getNode(nodeId).getNodeValues().put(Node.TEMPERATURE, dpvInitialTemp);
      }      
    }
    

  }
  
  /**
   * This method sets the TEMPERATURE on the mechanical model just afet
   * a new temperature distribution is obtained in a thermo-mechanical problem.
   */  
  public void setCurrentTemperaturesOnMechanicalModel() {
    ArrayList<Node> thermalModelNodesList = thermalModel.getNodesList();
    ArrayList<Node> mechanicalModelNodesList = mechanicalModel.getNodesList();
    
    for(int i=0; i<thermalModelNodesList.size(); i++) {
      Node auxNode = thermalModelNodesList.get(i);
      double temperature;
      boolean isTemperaturePrescribed;
      if (auxNode.getNodeValues().containsKey(Node.RESTRAINTS)) {
        isTemperaturePrescribed = auxNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(0);
      } else {
        isTemperaturePrescribed = false;
      }
      if (isTemperaturePrescribed) {
        temperature = auxNode.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(0);
      } else {
        temperature = auxNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
      }
      DoublePointValues dpvTemp = new DoublePointValues();
      dpvTemp.addPointValue(temperature);
      mechanicalModelNodesList.get(i).getNodeValues().put(Node.TEMPERATURE, dpvTemp);
    }
  }


  /**
   * Generates the constant temperature variation load case.
   * @param loading The constant temperature variation loading.
   * @return The load case
   */
  public LoadCase generateConstantTempVarLoadCase(FemLoading loading) {
    //Get the automatic generated label
    String loadingLabel = loading.getLabel();
    //Create a new load case containing the temperature variation loading
    ScalarFunction scalarfunction = new ConstantFunction();
    scalarfunction.setLabel("ConstantAux");
    scalarfunction.setAmplitude(1.0);
    this.getMechanicalModel().add(scalarfunction);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(loadingLabel);
    lcase.setIsIncremental(false);      
    lcase.setScalarFunction(scalarfunction);    
    return lcase;
  }

  /**
   * Generates the constant temperature variation load case.
   * @param loading The constant temperature variation loading.
   * @return The load case
   */
  public LoadCase generateProportionalTempVarLoadCase(FemLoading loading) {
    //Get the automatic generated label
    String loadingLabel = loading.getLabel();
    //Create a new load case containing the temperature variation loading
    ScalarFunction scalarfunction = new ConstantFunction();
    scalarfunction.setLabel("ConstantAux");
    scalarfunction.setAmplitude(1.0);
    this.getMechanicalModel().add(scalarfunction);
    LoadCase lcase = new LoadCase();      
    lcase.setLabel(loadingLabel);
    lcase.setIsIncremental(true);      
    lcase.setScalarFunction(scalarfunction);
    return lcase;
  }
  
  public void addTempVarLoadCaseToLoadCombination(Model thermalModel, Model mechanicalModel, String mechanicalBcSetId, LoadCase lcase) {
  //Add the load case to the load combination
    BoundaryConditionsSet activeMechanicalBcSet = conditions
        .getBoundaryConditionSet(mechanicalBcSetId);

    String dualVarBcCombinationId = activeMechanicalBcSet.getDualVarBcId();
    LoadCombination lc = mechanicalModel.getLoadCombination(dualVarBcCombinationId);

    //Add the temperature variation on the load combination
    lc.add(lcase);
  }
  
  public FemLoading generateConstantTempVarLoading(Model thermalModel, Model mechanicalModel) {
    //The auxiliary loading
    FemLoading loading = new FemLoading();

    //Auxiliary fields
    Element auxElement;
    ElementNode auxMechanicalElementNode;
    Node auxMechanicalNode;
    Iterator<ElementNode> incidenceIterator;
    int elementGeometricDominion;

    //Create an element load for each element
    Iterator<Element> elementListIterator = mechanicalModel.getElementsList().iterator();  
    while (elementListIterator.hasNext()) {
      auxElement = elementListIterator.next();
      elementGeometricDominion = auxElement.getAnalysisModel().getDominion();
      ElementLoad elementLoad = null;
      switch (elementGeometricDominion) {
      case(1): elementLoad = new ElementLineTemperatureVariationLoad();
      break;
      case(2): elementLoad = new ElementAreaTemperatureVariationLoad(); 
      break;
      case(3): elementLoad = new ElementVolumeTemperatureVariationLoad(); 
      break;
      default: break;
      }      
      //Fill the element load
      incidenceIterator = auxElement.getIncidence().iterator(); 
      while (incidenceIterator.hasNext()) {
        auxMechanicalElementNode = incidenceIterator.next();
        auxMechanicalNode = auxMechanicalElementNode.getNode();     
        PointLoad ptLoad = new PointLoad();
        ptLoad.setCoord(auxMechanicalNode.getPoint());
        DoublePointValues dpv = new DoublePointValues();
        
        double actualTemp = auxMechanicalNode.getNodeValues(Node.TEMPERATURE).getDoublePointValue(0);
        double previousTemp = auxMechanicalNode.getNodeValues(Node.INITIAL_TEMPERATURE).getDoublePointValue(0);
        
        double temperatureVariation = actualTemp - previousTemp;
        dpv.addPointValue(temperatureVariation);
        dpv.setPoint(auxMechanicalNode.getPoint());
        ptLoad.setLoad(dpv);
        elementLoad.add(ptLoad);
      }
      elementLoad.initShape();

      switch (elementGeometricDominion) {
      case(1): loading.addLineTempVarLoad(auxElement, elementLoad);
      break;
      case(2): loading.addAreaTempVarLoad(auxElement, elementLoad);
      break;
      case(3): loading.addVolumeTempVarLoad(auxElement, elementLoad);
      break;
      default: break;
      }  
    }
    
    //Check if the default label is available, otherwise try a new label.
    //The numbers of trials were limited to 999 to prevent overflow.
    String refLabel = "constTempVarLd";
    String ldLabel = new String(refLabel);
    int i = 1;
    while (mechanicalModel.getLoading(ldLabel) != null && i < 999) {
      ldLabel = new String(refLabel + i);
      i++;
    }    
    //If no free label could be found, return null to indicate that the load couldn't be created.
    if (i == 999) {
      return null;
    }

    //Set the label.
    loading.setLabel(ldLabel);
    mechanicalModel.getLoadingList().add(loading);
    
    return loading;
  }
 
  
  
  public FemLoading generateProportionalTempVarLoading(Model thermalModel, Model mechanicalModel) {
    //The auxiliary loading
    FemLoading loading = new FemLoading();

    //Auxiliary fields
    Element auxElement;   
    Node auxThermalNode;
    ElementNode auxMechanicalElementNode;
    Node auxMechanicalNode;
    Iterator<ElementNode> incidenceIterator;
    int elementGeometricDominion;

    //Create an element load for each element
    Iterator<Element> elementListIterator = mechanicalModel.getElementsList().iterator();  
    while (elementListIterator.hasNext()) {
      auxElement = elementListIterator.next();
      elementGeometricDominion = auxElement.getAnalysisModel().getDominion();
      ElementLoad elementLoad = null;
      switch (elementGeometricDominion) {
      case(1): elementLoad = new ElementLineTemperatureVariationLoad();
      break;
      case(2): elementLoad = new ElementAreaTemperatureVariationLoad(); 
      break;
      case(3): elementLoad = new ElementVolumeTemperatureVariationLoad(); 
      break;
      default: break;
      }      
      //Fill the element load
      incidenceIterator = auxElement.getIncidence().iterator(); 
      while (incidenceIterator.hasNext()) {
        auxMechanicalElementNode = incidenceIterator.next();
        auxMechanicalNode = auxMechanicalElementNode.getNode();
      //get the corresponding node in the thermal model
        auxThermalNode = thermalModel.getNode(auxMechanicalNode.getLabel());        
        PointLoad ptLoad = new PointLoad();
        ptLoad.setCoord(auxMechanicalNode.getPoint());
        DoublePointValues dpv = new DoublePointValues();
        double actualTemp;
        boolean isTemperaturePrescribed;
        if (auxThermalNode.getNodeValues().containsKey(Node.RESTRAINTS)) {
          isTemperaturePrescribed = auxThermalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(0);
        } else {
          isTemperaturePrescribed = false;
        }
        if (isTemperaturePrescribed) {
          actualTemp = auxThermalNode.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(0);
        } else {
          actualTemp = auxThermalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
        }
        double previousTemp = auxMechanicalNode.getNodeValues(Node.TEMPERATURE).getDoublePointValue(0);
        
        double temperatureVariation = actualTemp - previousTemp;
        dpv.addPointValue(temperatureVariation);
        dpv.setPoint(auxMechanicalNode.getPoint());
        ptLoad.setLoad(dpv);
        elementLoad.add(ptLoad);
      }
      elementLoad.initShape();

      switch (elementGeometricDominion) {
      case(1): loading.addLineTempVarLoad(auxElement, elementLoad);
      break;
      case(2): loading.addAreaTempVarLoad(auxElement, elementLoad);
      break;
      case(3): loading.addVolumeTempVarLoad(auxElement, elementLoad);
      break;
      default: break;
      }  
    }
    
    //Check if the default label is available, otherwise try a new label.
    //The numbers of trials were limited to 999 to prevent overflow.
    String refLabel = "propTempVarLd";
    String ldLabel = new String(refLabel);
    int i = 1;
    while (mechanicalModel.getLoading(ldLabel) != null && i < 999) {
      ldLabel = new String(refLabel + i);
      i++;
    }    
    //If no free label could be found, return null to indicate that the load couldn't be created.
    if (i == 999) {
      return null;
    }

    //Set the label.
    loading.setLabel(ldLabel);
    mechanicalModel.getLoadingList().add(loading);
    
    return loading;
  }


  public void removeTemperatureVariationLoading(String loadingLabel) {
    ArrayList<FemLoading> loadingList = this.getMechanicalModel().getLoadingList();
    int index = -1;
    for (int i = 0; i < loadingList.size(); i++) {
      if (loadingList.get(i).getLabel().equalsIgnoreCase(loadingLabel)) {
        index = i;
      }
    }
    if (index >= 0) {
      loadingList.remove(index);
    }
  }
  
  
  /**
   * Removes the automatically created temperature variation load from the
   *     mechanical load combination.
   * @param tempVarLcLabel The temperature variation load to be removed.
   * @param mechanicalBcSetId The load combination from which the
   *     temperature variation load will be removed.
   */
  public void removeTempVarLoadFromLoadComb(Model model, String tempVarLcLabel, String mechanicalBcSetId) {
    BoundaryConditionsSet activeMechanicalBcSet = conditions
        .getBoundaryConditionSet(mechanicalBcSetId);

    String dualVarBcCombinationId = activeMechanicalBcSet.getDualVarBcId();
    LoadCombination lc = model.getLoadCombination(dualVarBcCombinationId);

    ArrayList<LoadCase> lcasesList =  lc.getLoadCasesList();
    for (int i = 0; i < lcasesList.size(); i++) {
      LoadCase lcaseAux = lcasesList.get(i);
      if (lcaseAux.getLabel().equalsIgnoreCase(tempVarLcLabel)) {
        lcasesList.remove(i);
        break;
      }
    }
  }


}
