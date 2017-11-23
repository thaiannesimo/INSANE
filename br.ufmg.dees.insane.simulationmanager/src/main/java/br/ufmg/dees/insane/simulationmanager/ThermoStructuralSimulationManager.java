/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.simulationmanager;

import java.util.ArrayList;
import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ThermoStructuralAm;
import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.conditions.MultiphysicsBcSet;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearThermoStructConstModel;
import br.ufmg.dees.insane.materialmedia.material.LinearThermoStructuralIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

/**
 * A class representing a thermo-structural Simulation Manager.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since November 2017
 */
public class ThermoStructuralSimulationManager  extends SimulationManager { 

  private AnalysisModel mainAnalysisModel;
  private AnalysisModel thermalAnalysisModel;
  private AnalysisModel structuralAnalysisModel;
  private ProblemDriver thermalProblemDriver;
  private ProblemDriver structuralProblemDriver;
  
  //Keys to change the active properties
  public static boolean THERMAL = true;
  public static boolean STRUCTURAL = false;
  
  private boolean activePhysics;
  
  /**
   * Check whether the thermal is the active physics.
   * @return The verification whether the thermal is the active physics.
   */
  public boolean isActivePhysicsTermal() {
    if (activePhysics == THERMAL) {
      return true;
    } else {
      return false;
    }
  }
  
  @Override
  public void solve() {    
    init();
    loopThroughCombinationsAndSolve();
  }
  
  @Override
  protected void loopThroughCombinationsAndSolve() {    
    //Loop through the multiphysics combinations:
    MultiphysicsBcSet activeMultiphysicsBcSet;
    Iterator<MultiphysicsBcSet> multiphysicsBcSetIterator = conditions
        .getBoundaryConditionsSetsList(Conditions.multiphysicsBcs).iterator();        
    while (multiphysicsBcSetIterator.hasNext()) {
      //Get the current multiphysics set
      activeMultiphysicsBcSet = multiphysicsBcSetIterator.next();
      
      //Set the physics to heat-transfer:
      setPhysics(THERMAL);
      
      //Solve the thermal problem:
      String thermalBcSetId = activeMultiphysicsBcSet.getThermalBcSetId();
      BoundaryConditionsSet activeThermalBcSet = conditions.getBoundaryconditionSet(thermalBcSetId);
      solveforBcsCombinationsSet(activeThermalBcSet);      
      
      //Create the temperature variation loads for the thermo-structural analysis:
      FemLoading loading = createElementTempVariationLoads();
      loading.setLabel("autoNamedTempVarLoad");
      model.getLoadingList().add(loading);
      
      //Create a load case containing the temperature variation loading
      ScalarFunction scalarfunction = new ConstantFunction();
      scalarfunction.setAmplitude(1.0);
      LoadCase lcase = new LoadCase();      
      lcase.setLabel(loading.getLabel());
      lcase.setIsIncremental(false);      
      lcase.setScalarFunction(scalarfunction);
           
      //Set the physics to structural
      setPhysics(STRUCTURAL);      
      resetNodes();
      resetModel();
     
                              
      //Add this loading case to the current structural load combination
      String structBcSetId = activeMultiphysicsBcSet.getStructuralBcSetId();
      BoundaryConditionsSet activeStructuralBcSet = conditions
          .getBoundaryconditionSet(structBcSetId);
      String dualVarBcCombinationId = activeStructuralBcSet.getDualVarBcId();
      LoadCombination lc = model.getLoadCombination(dualVarBcCombinationId);
      
      //Add the temperature variation to the combination
      lc.add(lcase);
      
      //Solve the thermo-mechanical problem:
      solveforBcsCombinationsSet(activeStructuralBcSet);
      
      //Remove the temperature variation from the loading combination
      ArrayList<LoadCase> lcasesList =  lc.getLoadCasesList();
      for (int i = 0; i < lcasesList.size() ; i++) {
        LoadCase lcaseAux = lcasesList.get(i);
        if (lcaseAux.getLabel().equalsIgnoreCase("autoNamedTempVarLoad")) {
          lcasesList.remove(i);
          break;
        }
      }
      
      //Remove the temperature variation from the model loadings list
      ArrayList<FemLoading> loadingList =  model.getLoadingList();
      for (int i = 0; i < loadingList.size() ; i++) {
        FemLoading loadingAux = loadingList.get(i);
        if (loadingAux.getLabel().equalsIgnoreCase("autoNamedTempVarLoad")) {
          loadingList.remove(i);
          break;
        }
      }      
      
      
      //model.getLoadingList().remove(loading);
      
      //Reset for the next set
      if (multiphysicsBcSetIterator.hasNext()) {
        setPhysics(THERMAL);
        resetNodes();
        resetModel();
      }
      
    } //multiphysicsBcSetIterator end
  }
  
  /**
   * Auxiliary method for creating the instances of
   * temperature variation loads.
   * @return A FemLoading containing the instances of TemperatureVariationLoad.
   */
  private FemLoading createElementTempVariationLoads() {
    //Loop through the elements
    FemLoading loading = new FemLoading();
    Element auxElement;   
    ElementNode auxNode;
    Node node;
    Iterator<ElementNode> incidenceIterator;
    int elementGeometricDominion;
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
      //Fill the element load with its values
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
    return loading;
  }
  
  /**
   * Set the active physics. Use one of the static variables of this class as the parameter.
   * @param activePhysics The physics to be activated. 
   */
  private void setPhysics(boolean key) {
    if (key == THERMAL) {
      this.activePhysics = THERMAL;
      model.setProblemDriver(thermalProblemDriver);
      setProblemDriverOnElements(thermalProblemDriver);
      setGlobalAnalysisModelOnElements(thermalAnalysisModel);
    } else {
      this.activePhysics = STRUCTURAL;
      model.setProblemDriver(structuralProblemDriver);
      setProblemDriverOnElements(structuralProblemDriver);
      setGlobalAnalysisModelOnElements(structuralAnalysisModel);
    }
    setPhysicsOnMaterials(key);
    setPhysicsOnConstitutiveModels(key);
    setPhysicsOnAnalysisModels(key);
  }
  
  private void setGlobalAnalysisModelOnElements(AnalysisModel am) {
    Iterator<Element> elemIterator = model.getElementsList().iterator();
    Element aux;
    while (elemIterator.hasNext()) {
      aux = elemIterator.next();
      aux.setGlobalAnalysisModel(am);
    }
  }
  
  /**
   * Auxiliary method to set the ProblemDriver into the elements.
   * @param pd The Problem Driver to be set.
   */
  private void setProblemDriverOnElements(ProblemDriver pd) {
    Iterator<Element> elemIterator = model.getElementsList().iterator();
    Element aux;
    while (elemIterator.hasNext()) {
      aux = elemIterator.next();
      aux.setProblemDriver(pd);
    }
  }
  
  /**
   * Auxiliary method to set the physics into the multi-physics analysis models.
   * @param key The physics to be set.
   */
  private void setPhysicsOnAnalysisModels(boolean key) {
    AnalysisModel aux;
    Iterator<AnalysisModel> analysisModelsListIerator = model.getAnalysisModelsList().iterator();
    while (analysisModelsListIerator.hasNext()) {
      aux = analysisModelsListIerator.next();
      if (aux instanceof ThermoStructuralAm) {
        if (key == THERMAL) {
          ((ThermoStructuralAm) aux).setActivePhysics(ThermoStructuralAm.THERMAL);
        } else {
          ((ThermoStructuralAm) aux).setActivePhysics(ThermoStructuralAm.STRUCTURAL);
        }                
      }
    }
  }
  
  /**
   * Auxiliary method to set the physics into the multi-physics constitutive models.
   * @param key The physics to be set.
   */
  private void setPhysicsOnConstitutiveModels(boolean key) {
    ConstitutiveModel aux;
    Iterator<ConstitutiveModel> constModelListIerator = 
        model.getConstitutiveModelsList().iterator();
    while (constModelListIerator.hasNext()) {
      aux = constModelListIerator.next();
      if (aux instanceof LinearThermoStructConstModel) {
        if (key == THERMAL) {
          ((LinearThermoStructConstModel) aux)
          .setActivePhysics(LinearThermoStructConstModel.THERMAL);
        } else {
          ((LinearThermoStructConstModel) aux)
          .setActivePhysics(LinearThermoStructConstModel.STRUCTURAL);
        }
      }
    }
  }

  /**
   * Auxiliary method to set the physics into the multi-physics materials.
   * @param key The physics to be set.
   */
  private void setPhysicsOnMaterials(boolean key) {
    Material aux;
    Iterator<Material> materialListIerator = model.getMaterialsList().iterator();
    while (materialListIerator.hasNext()) {
      aux = materialListIerator.next();
      if (aux instanceof LinearThermoStructuralIsotropicMaterial) {
        if (key == THERMAL) {
          ((LinearThermoStructuralIsotropicMaterial) aux)
          .setActivePhysics(LinearThermoStructuralIsotropicMaterial.THERMAL);
        } else {
          ((LinearThermoStructuralIsotropicMaterial) aux)
          .setActivePhysics(LinearThermoStructuralIsotropicMaterial.STRUCTURAL);
        }
      }
    }
  }
  
  


  @Override
  protected void mountIndependentVector() {
    // TODO Auto-generated method stub
    
  }

  @Override
  protected void applyStateVariableBoundaryCondition() {
    // TODO Auto-generated method stub
    
  }

  @Override
  protected void applyDualVariableBoundaryConditions() {
    // TODO Auto-generated method stub
    
  }

  @Override
  protected void startSolution() {
    // TODO Auto-generated method stub
    
  }

  public AnalysisModel getMainAnalysisModel() {
    return mainAnalysisModel;
  }

  public void setMainAnalysisModel(AnalysisModel mainAnalysisModel) {
    this.mainAnalysisModel = mainAnalysisModel;
  }

  public AnalysisModel getThermalAnalysisModel() {
    return thermalAnalysisModel;
  }

  public void setThermalAnalysisModel(AnalysisModel thermalAnalysisModel) {
    this.thermalAnalysisModel = thermalAnalysisModel;
  }

  public AnalysisModel getStructuralAnalysisModel() {
    return structuralAnalysisModel;
  }

  public void setStructuralAnalysisModel(AnalysisModel structuralAnalysisModel) {
    this.structuralAnalysisModel = structuralAnalysisModel;
  }

  public ProblemDriver getThermalProblemDriver() {
    return thermalProblemDriver;
  }

  public void setThermalProblemDriver(ProblemDriver thermalProblemDriver) {
    this.thermalProblemDriver = thermalProblemDriver;
  }

  public ProblemDriver getStructuralProblemDriver() {
    return structuralProblemDriver;
  }

  public void setStructuralProblemDriver(ProblemDriver structuralProblemDriver) {
    this.structuralProblemDriver = structuralProblemDriver;
  }
 
}
