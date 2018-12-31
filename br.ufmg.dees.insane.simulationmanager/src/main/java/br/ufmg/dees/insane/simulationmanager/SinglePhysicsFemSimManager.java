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

import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import datamanager.DataManager;
import datamanager.GeneralDataManager;
import setuper.FemSetuper;
import setuper.Setuper;
import simulationManagerMessages.SolutionOutputMessage;

/**
 * Simulation manager for singly physics/scale FEM analysis.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since October 2017
 * @modified June 2018
 */
public class FemSimulationManager extends SimulationManager {


  //Local references
  protected Solution solution;
  protected Setuper setuper;
  protected DataManager dataManager;

  //Public keys
  public static final String SOLUTION = "SOLUTION";
  public static final String SETUPER = "SETUPER";
  public static final String DATA_MANAGER = "DATA_MANAGER";
  
  
  public static String getClassName() {
    return "FemSimulationManager";
  }

  /**
   * Constructor.
   */
  public FemSimulationManager() {
    super();
    this.initSetupers();
    this.initDataManagers();
  }
  
  protected void initSetupers() {
    //Instantiate the setuper
    this.setuper = new FemSetuper(this);
    this.addSetuper(SETUPER, setuper);
  }
  
  protected void initDataManagers() {
    //Instantiate the data manager
    this.dataManager = new GeneralDataManager();
    this.addDataManager(DATA_MANAGER, dataManager);
  }

  @Override
  public void solve() {
    setuper.setUp();
    this.solveCombinations();
  }

  /**
   * Auxiliary method for looping through the combinations solving each one.
   */
  protected void solveCombinations() {
    Iterator<CombinationSet> combSetsListIterator = dataManager.getConditions()
        .getCombinationsSetsList().iterator();
    while (combSetsListIterator.hasNext()) {
      CombinationSet activeCombSet = combSetsListIterator.next();
      solveforBcsCombinationsSet(activeCombSet);
      if (combSetsListIterator.hasNext()) {
        setuper.resetToDefaultValues();
      }
    }
  }

  /**
   * Solves the model for a specific set of boundary conditions .
   * @param bcSet The Boundary conditions set.
   */
  protected void solveforBcsCombinationsSet(CombinationSet combSet) {
    String bcSetId = combSet.getBoundaryConditionSetId();
    String initialConditionId = combSet.getInitialConditionSetId();      
    BoundaryConditionsSet bcSet = dataManager.getConditions().getBoundaryConditionSet(bcSetId);
    String stateVarBcId = bcSet.getStateVarBcId();
    String dualVarBcId = bcSet.getDualVarBcId();

    setuper.applyBoundaryConditions(stateVarBcId, dualVarBcId);
    try {
      solution.getAssembler().numberEquations();
      setuper.applyInitialCondition(initialConditionId);
      solution.execute();
      generateOutput(
          dataManager.getModel(),
          solution,
          dataManager.getModel().getLoadCombination(dualVarBcId));
    } catch (Exception e) {
      e.printStackTrace();
    }

  }
  
  public DataManager getDataManager() {
    return dataManager;
  }

  public void setDataManager(GeneralDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(DATA_MANAGER, dataManager);
  }

  public Solution getSolution() {
    return solution;
  }

  public void setSolution(Solution solution) {
    this.solution = solution;
    super.addSolution(SOLUTION, solution);
  }

  @Override
  public void generateOutput(Model currentModel, Solution currentSolution, LoadCombination currentLc) {
    this.setChanged();
    this.notifyObservers(new SolutionOutputMessage(currentModel, currentSolution, currentLc));    
  }

  @Override
  public Model getCurrentModel() {
    return this.dataManager.getModel();
  }

  @Override
  public Conditions getCurrentConditions() {
    return this.dataManager.getConditions();
  }

  @Override
  public Solution getCurrentSolution() {
    return this.solution;
  }  
  
  
  

}
