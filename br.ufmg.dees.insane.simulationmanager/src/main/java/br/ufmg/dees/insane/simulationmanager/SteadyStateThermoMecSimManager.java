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

import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.MultiphysicsSet;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.ThermoMechanicalSolution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import datamanager.SharedModelThermoMecDataManager;
import setuper.SharedModelSteadyStateTermoMecSetuper;
import simulationManagerMessages.SolutionOutputMessage;

/**
 * A class representing a simulation manager intended for the solution of
 * thermomechanical problems in the steady state regime
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since December 2018
 */
public class SteadyStateThermoMecSimManager extends ThermoMechanicalSimulationManager {

  private ThermoMechanicalSolution solution;
  private SharedModelSteadyStateTermoMecSetuper setuper;
  private Model model;
  private SharedModelThermalObserver sharedModelThermalObserver;
  private SharedModelMechanicalObserver sharedModelMechanicalObserver;
  
  public static final String DATA_MANAGER = "DATA_MANAGER";
  public static final String SETUPER = "SETUPER";
  
  private boolean activePhysics;
  private static final boolean THERMAL = true;
  private static final boolean MECHANICAL = false;
  

  /**
   * The constructor.
   */
  public SteadyStateThermoMecSimManager() {
    super();
    this.initSetupers();
    this.initDataManager();
    sharedModelThermalObserver = new SharedModelThermalObserver();
    sharedModelMechanicalObserver = new SharedModelMechanicalObserver();
  }
  

  public void setSolution(ThermoMechanicalSolution solution) {
    this.solution = solution;
    super.setSolution(solution);
  }

  /**
   * Return this class name as a String
   * @return the name of this class
   */
  public static String getClassName() {
    return "SteadyStateThermoMecSimManager";
  }

  /**
   * Initi the defaut setuper for this simulation manager
   */
  protected void initSetupers() {
    //Instantiate the setuper
    this.setuper = new SharedModelSteadyStateTermoMecSetuper();
    this.addSetuper(SETUPER, setuper);
  }

  /**
   * Initi the defaut data manager for this simulation manager
   */
  protected void initDataManager() {
    //Instantiate the data manager
    this.dataManager = new SharedModelThermoMecDataManager();
    super.addDataManager(DATA_MANAGER, dataManager);
    //this.model = dataManager.getModel(SharedModelThermoMecDataManager.MODEL);    
  }
  
  @Override
  protected void setUp() {
    this.model = dataManager.getModel(SharedModelThermoMecDataManager.MODEL);
    setuper.setUpAssembler(model, solution);
    //Begin the solution by the thermal analysis
    this.activePhysics = THERMAL;
    dataManager.setThermalAssembler(thermalSolution.getAssembler());
    dataManager.setMechanicalAssembler(mechanicalSolution.getAssembler());
  }
  
  @Override
  protected void removeAuxiliaryTempVarLoadCase(String tempVarLoadCaseLabel, String mechanicalBcSetId) {
    //Remove the automatically created temperature variation load
    ((SharedModelThermoMecDataManager)dataManager).removeTempVarLoadFromLoadComb(model, tempVarLoadCaseLabel, mechanicalBcSetId);
  }
  
  /**
   * Auxiliary method to change the behavior to thermal
   */
  private void setEnvironmentToThermal() {
    //Set physics key to thermal
    this.activePhysics = THERMAL;
    ((SharedModelSteadyStateTermoMecSetuper)setuper).setActivePhysics(SharedModelSteadyStateTermoMecSetuper.THERMAL, model, solution);
  }
  
  /**
   * Auxiliary method to change the behavior to mechanical
   */
  private void setEnvironmentToMechanical() {
  //Set physics key to mechanical
    this.activePhysics = MECHANICAL;

    //Set the environment to mechanical
    ((SharedModelSteadyStateTermoMecSetuper)setuper).setActivePhysics(SharedModelSteadyStateTermoMecSetuper.MECHANICAL, model, solution);
  }
  
  @Override
  protected void solveThermalProblem(MultiphysicsSet activeMultiphysicsBcSet) {    
    //Get the thermal boundary condition set label from the multiphysics set
    String thermalSetId = activeMultiphysicsBcSet.getThermalSetId();   
    
    //Get the thermal conditions set (boundary conditions + initial conditions)
    CombinationSet thermalCombSet = dataManager.getConditions().getCombinationSet(thermalSetId);
    
    this.activePhysics = THERMAL;
    
    //Solve the thermal set
    try {
      this.solveBoundaryAndInitialConditionsSet(thermalCombSet, setuper, model, solution, dataManager.getConditions());
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
  
  @Override
  protected String solveMechanicalProblem(MultiphysicsSet activeMultiphysicsBcSet) {
    //Set the thermal observer
    this.dataManager.getThermalModel().addObserver(sharedModelThermalObserver);
    
    //Reset the keys on the dual physics classes
    this.setEnvironmentToMechanical();
    
    //Get the mechanical combinations set label from the active multiphysics set
    String mechanicalCombSetId = activeMultiphysicsBcSet.getMechanicalSetId();
    
    //Get the mechanical combinations set (boundary + initial conditions)
    CombinationSet mechanicalCombinationSet = dataManager.getConditions().getCombinationSet(mechanicalCombSetId);
    
    //Reset the model before applying the initial and boundary conditions
    ((SharedModelSteadyStateTermoMecSetuper)setuper).resetToDefaultValues(model);
    
    this.activePhysics = MECHANICAL;
    
    //solve the mechanical set
    try {
      this.solveBoundaryAndInitialConditionsSet(mechanicalCombinationSet, setuper, model, solution, dataManager.getConditions());
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    
    //Return the string of the mechanical set solved to aid in
    //the removal of the auxiliary load case created to contain
    //the temperature variation loading
    return mechanicalCombSetId;
  } 


  /**
   * Auxiliary method to inform the active physics
   * @return A boolean indicating if the active physics is thermal or not.
   */
  public boolean isActivePhysicsThermal() {
    return activePhysics;
  }

  /**
   * Get the data manager
   * @return the data manager
   */
  public SharedModelThermoMecDataManager getDataManager() {
    return (SharedModelThermoMecDataManager)dataManager;
  }

  /**
   * Set the data manager on this simulation manager.
   * @param dataManager the data manager to be set on this simulation manager.
   */
  public void setDataManager(SharedModelThermoMecDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(DATA_MANAGER, dataManager);
  }
  
  public ThermoMechanicalSolution getSolution() {
    return this.solution;
  }  

  @Override
  protected BoundaryConditionsSet getBoundaryConditionsSet(String bcSetId) {
    return this.dataManager.getConditions().getBoundaryConditionSet(bcSetId);
  }
  
  @Override
  protected InitialConditionSet getInitialConditionSet(String initialConditionId) {
    return this.dataManager.getConditions().getInitialConditionSet(initialConditionId);
  }

  @Override
  protected void performThermoMechanicalSolution(MultiphysicsSet activeMultiphysicsBcSet) {

    // Start the thermomechanical by the thermal analysis.
    // The mechanical solution will be called automatically after the thermal analysis
    // by the thermal solution observer.
    this.solveThermalProblem(activeMultiphysicsBcSet);
  }

  @Override
  protected void resetEnvironment() {
   this.setEnvironmentToThermal();
   setuper.resetToDefaultValues(model);
  }

  @Override
  protected void generateThermalOutputFile(Model thermalModel, Solution thermalSolution, LoadCombination thermaLc) {
    this.setChanged();
    SolutionOutputMessage solutionOutMes = new SolutionOutputMessage(thermalModel, thermalSolution, thermaLc);    
    solutionOutMes.setOutputFileTypeString("-THERMAL-LOAD_COMBINATION-");
    this.notifyObservers(solutionOutMes);  
  }

  @Override
  protected void generateMechanicalOutputFile(Model mechanicalModel, Solution mechanicalSolution, LoadCombination mechanicalLc) {
    this.setChanged();
    SolutionOutputMessage solutionOutMes = new SolutionOutputMessage(mechanicalModel, mechanicalSolution, mechanicalLc);    
    solutionOutMes.setOutputFileTypeString("-MECHANICAL-LOAD_COMBINATION-");
    this.notifyObservers(solutionOutMes); 
  }
  
  /**
   * Set the thermal observer on the thermal object
   * dispatching the update method
   * @param thermalObserver The observer of the thermal analysis
   */
  protected void setThermalObserver(Observer thermalObserver) {
    //Set the inner thermal observer
    this.dataManager.getThermalModel().addObserver(sharedModelThermalObserver);
    
    //Set the outer thermal observer
    this.sharedModelThermalObserver.addObserver(thermalObserver);    
  }
  
  /**
   * Set the mechanical observer on the mechanical object
   * dispatching the update method
   * @param mechanicalObserver The observer of the mechanical analysis
   */
  protected void setMechanicalObserver(Observer mechanicalObserver) {
    //Set the inner mechanical observer
    this.dataManager.getMechanicalModel().addObserver(sharedModelMechanicalObserver);
    
  //Set the outer mechanical observer
    this.sharedModelMechanicalObserver.addObserver(mechanicalObserver);    
  }
  
  /**
   * Inner class to observe the shared model object and notify
   * the correct observer.
   * @author Guilherme Botelho
   *
   */
  private class SharedModelThermalObserver extends Observable implements Observer {

    @Override
    public void update(Observable o, Object arg) {
      if(activePhysics == THERMAL) {
        this.setChanged();
        this.hasChanged();
        this.notifyObservers(arg);
      }
    } 
  }
  
  /**
   * Inner class to observe the shared model object and notify
   * the correct observer.
   * @author Guilherme Botelho
   *
   */
  private class SharedModelMechanicalObserver extends Observable implements Observer {

    @Override
    public void update(Observable o, Object arg) {
      if(activePhysics == MECHANICAL) {
        this.setChanged();
        this.hasChanged();
        this.notifyObservers(arg);
      }
    }
  }
}
