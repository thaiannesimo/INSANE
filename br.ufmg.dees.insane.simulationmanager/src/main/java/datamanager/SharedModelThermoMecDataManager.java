package datamanager;

import java.util.ArrayList;
import java.util.Iterator;

import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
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
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

public class ThermoMechanicalDataManager extends GeneralDataManager {
  
  public ThermoMechanicalDataManager() {
    super();
  }
  
  /**
   * Fill the key TEMPERATURE at each ElementNode with the values
   * calculated during the thermal analysis.
   */
  public void fillTemperatureOnElementNodes() {
    //Auxiliary fields
    Element auxElement;   
    ElementNode auxNode;
    Iterator<ElementNode> incidenceIterator;
    Iterator<Element> elementListIterator = model.getElementsList().iterator();    
    while (elementListIterator.hasNext()) {
      auxElement = elementListIterator.next();
      incidenceIterator = auxElement.getIncidence().iterator(); 
      while (incidenceIterator.hasNext()) {
        auxNode = incidenceIterator.next();
        auxNode.getElementNodeValues().put(ElementNode.TEMPERATURE, (DoublePointValues)(auxNode.getNode().getNodeValues(ElementNode.STATE_VARIABLE)));
      }   
    }
  }


  /**
   * Generates the temperature variation loads and add it to the
   * current mechanical load combination.
   * @param mechanicalBcSetId The current load combination.
   * @return A String containing the label of the auxiliary
   *     load created and added to the mechanical Load Combination.
   */
  public LoadCase generateTempVarLoadCase(FemLoading loading) {
    //Get the automatic generated label
    String loadingLabel = loading.getLabel();
    //Create a new load case containing the temperature variation loading
    ScalarFunction scalarfunction = new ConstantFunction();
    scalarfunction.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();      
    lcase.setLabel(loadingLabel);
    lcase.setIsIncremental(false);      
    lcase.setScalarFunction(scalarfunction);    
    return lcase;
  }
  
  public void addTempVarLoadCaseToLoadCombination(String mechanicalBcSetId, LoadCase lcase) {
  //Add the load case to the load combination
    BoundaryConditionsSet activeMechanicalBcSet = conditions
        .getBoundaryConditionSet(mechanicalBcSetId);

    String dualVarBcCombinationId = activeMechanicalBcSet.getDualVarBcId();
    LoadCombination lc = model.getLoadCombination(dualVarBcCombinationId);

    //Add the temperature variation to the load combination
    lc.add(lcase);
  }
  
  public FemLoading generateTempVarLoading() {
    //The auxiliary loading
    FemLoading loading = new FemLoading();

    //Auxiliary fields
    Element auxElement;   
    ElementNode auxNode;
    Node node;
    Iterator<ElementNode> incidenceIterator;
    int elementGeometricDominion;

    //Create an element load for each element
    Iterator<Element> elementListIterator = model.getElementsList().iterator();    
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
        auxNode = incidenceIterator.next();
        node = auxNode.getNode();
        PointLoad ptLoad = new PointLoad();
        ptLoad.setCoord(auxNode.getPoint());
        DoublePointValues dpv = new DoublePointValues();        
        PointValues nodeValues = node.getNodeValues(ElementNode.STATE_VARIABLE);              
        double temperatureVariation = nodeValues.getDoublePointValue().get(0);
        dpv.addPointValue(temperatureVariation);
        dpv.setPoint(node.getPoint());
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
    String refLabel = "tempVarLd";
    String ldLabel = new String(refLabel);
    int i = 1;
    while (model.getLoading(ldLabel) != null && i < 999) {
      ldLabel = new String(refLabel + i);
      i++;
    }    
    //If no free label could be found, return null to indicate that the load couldn't be created.
    if (i == 999) {
      return null;
    }

    //Set the label.
    loading.setLabel(ldLabel);
    model.getLoadingList().add(loading);
    
    return loading;
  }


  /**
   * Removes the automatically created temperature variation load from the
   *     mechanical load combination.
   * @param tempVarLcLabel The temperature variation load to be removed.
   * @param mechanicalBcSetId The load combination from which the
   *     temperature variation load will be removed.
   */
  public void removeTempVarLoadFromLoadComb(String tempVarLcLabel, String mechanicalBcSetId) {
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
