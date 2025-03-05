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

import java.util.HashMap;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssemblerSparse;
import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.simulationmanager.datamanager.DataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.Setuper;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import simulationManagerMessages.SolutionOutputMessage;

/**
 * Manage the simulation by controlling the solution process.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since October 2017
 * @modified June 2018
 */
public abstract class SimulationManager extends Observable implements Observer {

  protected HashMap<String, Solution> solutions;
  protected HashMap<String, DataManager> dataManagers;
  protected HashMap<String, Setuper> setupers;
  
  public static String getClassName() {
    return "SimulationManager";
  }


  /**
   * Constructor.
   */
  public SimulationManager() {
    this.solutions = new HashMap<String, Solution>();
    this.dataManagers = new HashMap<String, DataManager>();
    this.setupers = new HashMap<String, Setuper>();
  }

  /**
   * Start the solution process.
   */
  public void solve() {
    this.setUp();
    this.solveCombinations();
  }  
  
  /**
   * Create the output file by asking the persistence to generate it.
   * @param model The model analyzed;
   * @param solution The solution class employed for solving the problem;
   * @param loadCombination The load combination relative to the output being generated.
   */
  public void generateOutput(Model model, Solution solution, LoadCombination loadCombination) {
    this.setChanged();
    notifyObservers(new SolutionOutputMessage(model, solution, loadCombination));
  }

  /* Begin of Solutions' list of auxiliary methods */  
  public void addSolution(String key, Solution s) {
    this.solutions.put(key,s);
  }

  public Solution getSolution(String key) {
    return solutions.get(key);
  }
  /* End of Solutions' list of auxiliary methods */

  
  /* Begin of DataManagers' list of auxiliary methods */  
  public void addDataManager(String key, DataManager dm) {
    this.dataManagers.put(key,dm);
  }

  public DataManager getDataManager(String key) {
    return dataManagers.get(key);
  }
  /* End of DataManagers' list of auxiliary methods */    

  /* Begin of Setupers' list of auxiliary methods */  
  public void addSetuper(String key, Setuper s) {
    this.setupers.put(key,s);
  }

  public Setuper getSetuper(String key) {
    return setupers.get(key);
  }
  /* End of Setupers' list of auxiliary methods */    

  protected abstract void solveCombinations();
  
  protected abstract void setUp();
  
  /**
   * The method is a factory of the INSANE Simulation Manager.
   * @param s an string Identifying an Simulation Manager.
   * @return a instance of an specified Simulation Manager.
   */
  public static SimulationManager createInstance(String s) {
    if (s.equals(CompatibilitySimulationManager.class.getSimpleName())) {
      return new CompatibilitySimulationManager();    
    }     
    if (s.equals(SinglePhysicsSimulationManager.class.getSimpleName())) {    
      return new SinglePhysicsSimulationManager(); 
    }
    if (s.equals(MultiscaleSimulationManager.class.getSimpleName())) {
      return new MultiscaleSimulationManager();
    }
    if (s.equals(MultiscaleSimulationManagerOnlyMicroPF.class.getSimpleName())) {
        return new MultiscaleSimulationManagerOnlyMicroPF();
//    }
//    if (s.equals(TimeDepThermoMecSimManager.class.getSimpleName())) {    
//      return new TimeDepThermoMecSimManager();    
//    } 
//    if (s.equals(SteadyStateThermoMecSimManager.class.getSimpleName())) {    
//      return new SteadyStateThermoMecSimManager();    
    } else {    
      return null;
    }
  }
  
  /**
   * Performs the desired operations every time the simulation manager
   * is notified. This method should be overloaded when necessary in
   * the child classes.
   */
  public void update(Observable o, Object arg) {
  }
  
  /**
   * Applies the boundary conditions on the model
   * @param model The model where the boundary conditions will be applied
   * @param bcSet The boundary conditions set
   * @param setuper The setuper that will perform this configuration step
   */
  private void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, BoundaryConditionsSet bcSet, Setuper setuper) {
    String stateVarBcId = bcSet.getStateVarBcId();
    String dualVarBcId = bcSet.getDualVarBcId();
    setuper.applyBoundaryConditions(model, solution, conditions, stateVarBcId, dualVarBcId);
  }
  
  /**
   * Applies the initial conditions on the model
   * @param model The model where the initial conditions will be applied
   * @param initialCondSet The initial conditions set
   * @param setuper The setuper that will perform this configuration step
   */
  private void applyInitialCondition(Model model, InitialConditionSet initialCondSet, Setuper setuper) {
    setuper.applyInitialCondition(model, initialCondSet);
  }
  
  /**
   * Solves a set of initial and boundary conditions
   * @param combSet The set of initial and boundary conditions to be solved
   * @param setuper The setuper associated with the problem to be solved
   * @param model The model to be analyzed
   * @param solution The solution class that will perform the calculations.
   * @throws Exception 
   */
  protected void solveBoundaryAndInitialConditionsSet(CombinationSet combSet, Setuper setuper, Model model, Solution solution, Conditions conditions) throws Exception {
        
    //Get the boundary conditions set from the active CombinationSet
    String bcSetId = combSet.getBoundaryConditionSetId();
    BoundaryConditionsSet bcSet = this.getBoundaryConditionsSet(bcSetId);
    
    //Apply the boundary conditions
    this.applyBoundaryConditions(model, solution, conditions, bcSet, setuper);
    
    //Get the initial condition set from the active CombinationSet      
    String initialConditionId = combSet.getInitialConditionSetId();
    InitialConditionSet initialConditionSet = this.getInitialConditionSet(initialConditionId);

    //Apply the initial condition
    this.applyInitialCondition(model, initialConditionSet, setuper);
    
    //Solve the set
    //try {
      solution.getAssembler().numberEquations();

      if(solution.getAssembler() instanceof FemAssemblerSparse) {
        ((FemAssemblerSparse)solution.getAssembler()).setSparseDs();
      }
      if(solution.getAssembler() instanceof PhaseFieldFemAssemblerSparse) {
        ((PhaseFieldFemAssemblerSparse)solution.getAssembler()).setSparseDs();
        ((PhaseFieldFemAssemblerSparse)solution.getAssembler()).setSparseDsPf();
      }
      solution.execute();      
    //} catch (Exception e) {
    //  e.printStackTrace();
    //}
  }
  
  /**
   * Gets the Boundary Condition Set (loads + restraints) given the label of the set
   * @param bcSetId The label of the set
   * @return The boundary condition set
   */
  protected abstract BoundaryConditionsSet getBoundaryConditionsSet(String bcSetId);
  
  /**
   * Gets the Initial Condition Set given the label of the set
   * @param initialConditionId The label of the set
   * @return The initial condition set
   */
  protected abstract InitialConditionSet getInitialConditionSet(String initialConditionId);

}
