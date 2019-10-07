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

import java.util.Iterator;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.conditions.MultiphysicsSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.ThermoMechanicalSolution;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import datamanager.ThermoMechanicalDataManager;

/**
 * A class representing a simulation manager intended for the solution of
 * thermomechanical problems
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since December 2018
 */
public abstract class ThermoMechanicalSimulationManager extends FemSimulationManager {

  private ThermalSolutionObserver thermalSolutionObserver;
  private MechanicalSolutionObserver mechanicalSolutionObserver;
  protected ThermoMechanicalDataManager dataManager;

  protected Solution thermalSolution;
  protected Solution mechanicalSolution;
  protected MultiphysicsSet activeMultiphysicsBcSet;
  private FemLoading constTempVarLoading;
  private FemLoading propTempVarLoading;
  private boolean continueAnalysis;
  private final int filesWritingInterval = 1000;
  private int ThermalFileCont;
  private int MecFileCont;
  private boolean skipMechanicalSolution;
  
  public static final String THERMO_MECHANICAL_SOLUTION = "THERMO_MECHANICAL_SOLUTION";

  public ThermoMechanicalSimulationManager() {
    this.thermalSolutionObserver = new ThermalSolutionObserver();
    this.mechanicalSolutionObserver = new MechanicalSolutionObserver();
    this.continueAnalysis = true; //reset this variable for the next combination
    this.ThermalFileCont = 0;
    this.MecFileCont = 0;
    this.skipMechanicalSolution = false;
  }
  
  /**
   * Set the solution object on this simulation manager.
   * The solution class should have the multiphysics behavior.
   * @param solution An instance of ThermoMechanicalSolution
   */
  public void setSolution(ThermoMechanicalSolution solution) {
    this.thermalSolution = solution.getThermalSolution();
    this.mechanicalSolution = solution.getMechanicalSolution();
    this.addSolution(THERMO_MECHANICAL_SOLUTION, solution);
  }
  
  /**
   * Set the thermal observer on the thermal object
   * dispatching the update method
   * @param thermalObserver The observer of the thermal analysis
   */
  protected void setThermalObserver(Observer thermalObserver) {
    this.thermalSolution.addObserver(thermalObserver);    
  }
  
  /**
   * Set the mechanical observer on the mechanical object
   * dispatching the update method
   * @param mechanicalObserver The observer of the mechanical analysis
   */
  protected void setMechanicalObserver(Observer mechanicalObserver) {
    this.mechanicalSolution.addObserver(mechanicalObserver);
  }  

  @Override
  protected void solveCombinations() {

    //Register the observers of the solution objects:
    setThermalObserver(this.thermalSolutionObserver);
    setMechanicalObserver(this.mechanicalSolutionObserver);

    Iterator<MultiphysicsSet> multiphysicsBcSetIterator = dataManager.getConditions()
        .getBoundaryConditionsSetsList(Conditions.multiphysicsBcs).iterator();        

    while (multiphysicsBcSetIterator.hasNext()) {
      //Get the current multiphysics set
      activeMultiphysicsBcSet = multiphysicsBcSetIterator.next();
      
      //Set the initial temperatures on the mechanical model
      this.setInitialTemperaturesOnMechanicalModel();

      //Begin the thermomechanical solution by solving the thermal problem.
      //At the end the thermal solution the observer will be notified and
      //the mechanical solution will be automatically called.
      this.performThermoMechanicalSolution(activeMultiphysicsBcSet);      

      //Reset the environment if there are more multiphysics combinations to solve
      if (multiphysicsBcSetIterator.hasNext()) {        
        //reset the environment
        this.resetEnvironment();
      }  
    } //end of multiphysics combinations loop
  }

  /**
   * Begins the thermo-mechanical solution process.
   * @param activeMultiphysicsBcSet The active multiphysics combination to be solved
   */
  protected abstract void performThermoMechanicalSolution(MultiphysicsSet activeMultiphysicsBcSet);


  /**
   * Resets the environment to begin the solution of a new multiphysics combination.
   */
  protected abstract void resetEnvironment();

  /**
   * Solves the thermal problem in this multiphysics solution.
   * @param activeMultiphysicsBcSet The active multiphysics combination to be solved
   */
  protected abstract void solveThermalProblem(MultiphysicsSet activeMultiphysicsBcSet);

  /**
   * Solves the mechanical problem in this multiphysics solution.
   * @param activeMultiphysicsBcSet The active multiphysics combination to be solved
   */
  protected abstract String solveMechanicalProblem(MultiphysicsSet activeMultiphysicsBcSet);

  /**
   * Generates the output file relative to the thermal analysis in this multiphysics analysis.
   * @param thermalModel The thermal model
   * @param thermalSolution The thermal solution
   * @param thermaLc The thermal load combination
   */
  protected abstract void generateThermalOutputFile(Model thermalModel, Solution thermalSolution, LoadCombination thermaLc);

  /**
   * Generates the output file relative to the mechanical analysis in this multiphysics analysis.
   * @param thermalModel The mechanical model
   * @param thermalSolution The mechanical solution
   * @param thermaLc The mechanical load combination
   */
  protected abstract void generateMechanicalOutputFile(Model mechanicalModel, Solution mechanicalSolution, LoadCombination mechanicalLc);

  /**
   * Calculates the temperature variation loading in this thermomechanical analysis
   * @param thermalModel The thermal model where the temperature variation can be obtained
   * @param mechanicalModel The mechanical model where the temperature variation will be applied
   * @return A FemLoading containing the temperature variation loadings
   */
  //protected abstract FemLoading calculateTemperatureVariationLoading(Model thermalModel, Model mechanicalModel);

  /**
   * Applies the temperature variation on the mechanical model in this thermomechanical analysis.
   * @param loading The temperature variation loading to be applied
   * @param dataManager The thermomechanical data manager
   * @param currentMecBcId The label of the mechanical load combination that will receive the temp. var. loading.
   */
  //protected abstract void applyTemperatureVariationOnMechanicalModel(FemLoading loading, ThermoMechanicalDataManager dataManager, String curentMecBcId);

  /**
   * Removes the temperature variation loading from the mechanical load combination
   * This step is essential to prevent this loading to be summed with itself when there are more than one multiphysics combinations.
   * @param tempVarLoadCaseLabel The label of the load case that contains the temperature variation loading
   * @param mechanicalBcSetId The label of the boundary conditions set that contains the temperature variation loading
   */
  protected abstract void removeAuxiliaryTempVarLoadCase(String tempVarLoadCaseLabel, String mechanicalBcSetId);

  
  /** Sets the initial temperatues on mechanical model */
  protected void setInitialTemperaturesOnMechanicalModel() {
    this.dataManager.setInitialTemperaturesOnMechanicalModel(activeMultiphysicsBcSet);
  }

  /** Sets the current temperatues on mechanical model */
  protected void setCurrentTemperaturesOnMechanicalModel() {
    this.dataManager.setCurrentTemperaturesOnMechanicalModel();
  }
  
  private void addConstantTempVarLoading() {
    //Calculate the constant temperature variation loading
    constTempVarLoading = dataManager.generateConstantTempVarLoading(dataManager.getThermalModel(), dataManager.getMechanicalModel());    
    //Create a load case containing the temperature variation loads
    LoadCase lcase = dataManager.generateConstantTempVarLoadCase(constTempVarLoading);
    //Add the load case to the current mechanical load combination
    dataManager.addTempVarLoadCaseToLoadCombination(dataManager.getThermalModel(), dataManager.getMechanicalModel(), activeMultiphysicsBcSet.getMechanicalSetId(), lcase);    
  }

  private void addProportionalTempVarLoading() {
    //Calculate the constant temperature variation loading
    propTempVarLoading = dataManager.generateProportionalTempVarLoading(dataManager.getThermalModel(), dataManager.getMechanicalModel());
    //Create a load case containing the temperature variation loads
    LoadCase lcase = dataManager.generateProportionalTempVarLoadCase(propTempVarLoading);
    //Add the load case to the current mechanical load combination
    dataManager.addTempVarLoadCaseToLoadCombination(dataManager.getThermalModel(), dataManager.getMechanicalModel(), activeMultiphysicsBcSet.getMechanicalSetId(), lcase);    
  }
  
  /**
   * Removes a temperature variation loading from the mechanical
   * model's loading list.
   * @param loadingLabel The label of the temperature variation loading.
   */
  private void removeTemperatureVariationLoading(String loadingLabel) {
    dataManager.removeTemperatureVariationLoading(loadingLabel);
  }

  /**
   * Inner class to observe the mechanical solution object and perform
   * the desired actions every time the mechanical solution
   * notifies the observer.
   * @author gg_bo
   *
   */
  private class ThermalSolutionObserver implements Observer {

    /**
     * This method is called every time the thermal solution object notify its observers.
     * When notified, this observer generates the thermal output file, calculates the
     * temperature variation loading, apply the thermal loading on the mechanical model,
     * applies the temperatures on the mechanical model (for temperature-dependent analyzes)
     * and solves the mechanical problem. 
     */
    public void update(Observable o, Object arg) {
                
      if( (ThermalFileCont % filesWritingInterval == 0) ) {
        System.out.println("writing file " + ThermalFileCont + " from the thermal analysis");
        //Generate the thermal output file
        generateThermalOutputFile(dataManager.getThermalModel(), thermalSolution, thermalSolution.getLoadCombination());
        ThermalFileCont++;
        skipMechanicalSolution = false;
      } else {
        System.out.println("skipping file " + ThermalFileCont + " from the thermal analysis");
        ThermalFileCont++;
        skipMechanicalSolution = true;
      }
      
      
      if (continueAnalysis) {
        //Add the temperature variation relative to the initial temperatures
        addConstantTempVarLoading();
        
        //Add the temperature variation relative to the previous values
        addProportionalTempVarLoading();
        
        //Set the recently calculated temperatures on the mechanical model
        setCurrentTemperaturesOnMechanicalModel();
              
        //Solve the mechanical problem
        if (! skipMechanicalSolution) {
          solveMechanicalProblem(activeMultiphysicsBcSet);          
        } else {
          System.out.println("mechanical solution skipped");
          MecFileCont++;
        }       
        
        //Remove the auxiliary constant temperature variation loading
        removeAuxiliaryTempVarLoadCase(constTempVarLoading.getLabel(), activeMultiphysicsBcSet.getMechanicalSetId());
        
        //Remove the auxiliary proportional temperature variation loading
        removeAuxiliaryTempVarLoadCase(propTempVarLoading.getLabel(), activeMultiphysicsBcSet.getMechanicalSetId());
        
        //Remove the constant temperature variation loading from the mechanical model loading list
        removeTemperatureVariationLoading(constTempVarLoading.getLabel());
        
        //Remove the proportional temperature variation loading from the mechanical model loading list
        removeTemperatureVariationLoading(propTempVarLoading.getLabel());        
      }     
    }

  }

  /**
   * Inner class to observe the mechanical solution object and perform
   * the desired actions every time the mechanical solution
   * notifies the observer.
   * @author gg_bo
   *
   */
  private class MechanicalSolutionObserver implements Observer {

    @Override
    public void update(Observable o, Object arg) {
      
      if( (MecFileCont % filesWritingInterval == 0) ) {
        //Generate the mechanical output file
        System.out.println("writing file " + MecFileCont + " from the mechanical analysis");
        generateMechanicalOutputFile(dataManager.getMechanicalModel(), mechanicalSolution, mechanicalSolution.getLoadCombination());   
        MecFileCont++;
      } else {
        System.out.println("skipping file " + MecFileCont + " from the mechanical analysis");
        MecFileCont++;
      }

      //In the case of a non-linear mechanical solution, check if it converged
      if (o instanceof StaticEquilibriumPath) {
        continueAnalysis = ((StaticEquilibriumPath) o).getStep().getConvergence();
      }
    }        
  }
}
