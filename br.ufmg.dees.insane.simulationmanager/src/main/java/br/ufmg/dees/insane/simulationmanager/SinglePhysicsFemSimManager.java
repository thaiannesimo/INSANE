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

import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.solution.Solution;
import datamanager.SinglePhysicsDataManager;
import setuper.Setuper;
import setuper.SinglePhysicsFemSetuper;

/**
 * Simulation manager for singly physics/scale FEM analysis.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since October 2017
 * @modified June 2018
 */
public final class SinglePhysicsFemSimManager extends FemSimulationManager {
  
  //Auxiliary variables
  private int fileSeq, filePrintInterval;

  //Local references
  private Solution solution;
  private SinglePhysicsFemSetuper setuper;
  private SinglePhysicsDataManager dataManager;

  //Public keys
  public static final String SOLUTION = "SOLUTION";
  public static final String SETUPER = "SETUPER";
  public static final String DATA_MANAGER = "DATA_MANAGER";
  
  
  public static String getClassName() {
    return "SinglePhysicsFemSimManager";
  }

  /**
   * Constructor.
   */
  public SinglePhysicsFemSimManager() {
    super();
    this.initDataManager();
    fileSeq = 0;
    filePrintInterval = 1000;
  }
  
  /**
   * Set the setuper on this simulation manager object
   * @param setuper
   */
  public void setSetuper(Setuper setuper) {
    this.setuper = (SinglePhysicsFemSetuper)setuper;
    this.addSetuper(SETUPER, setuper);
  }
  
  /**
   * Get the setuper on this simulation manager object
   * @param setuper
   */
  public SinglePhysicsFemSetuper getSetuper() {
    return this.setuper;
  }  
  
  /**
   * Instantiate a default data manager for singly physics problems.
   */
  protected void initDataManager() {
    //Instantiate the data manager
    this.dataManager = new SinglePhysicsDataManager();
    this.addDataManager(DATA_MANAGER, dataManager);
  }

//  @Override
//  public void solve() {
//    //Register itself to hear the events dispatched by the solution object
//    //this.solution.addObserver(this);
//    //Call the solve method implemented on the superclass
//    super.solve();
//  }

  /**
   * Auxiliary method for looping over the combinations, solving each one.
   */
  protected void solveCombinations() {
    //Get the combinations sets
    Iterator<CombinationSet> combSetsListIterator = dataManager.getConditions()
        .getCombinationsSetsList().iterator();
    //Loop over the combinations sets
    while (combSetsListIterator.hasNext()) {
      //For each combination set (BC + IC):
      CombinationSet activeCombSet = combSetsListIterator.next();      
            
      //Solve the set
      try {
        this.solveBoundaryAndInitialConditionsSet(activeCombSet, setuper, dataManager.getModel(), solution, dataManager.getConditions());
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      
      //Reset the model for the next combination set, if necessary
      if (combSetsListIterator.hasNext()) {
        setuper.resetToDefaultValues(dataManager.getModel());
      }
    }
  }
  
  public SinglePhysicsDataManager getDataManager() {
    return dataManager;
  }

  public void setDataManager(SinglePhysicsDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(DATA_MANAGER, dataManager);
  }

  public Solution getSolution() {
    return solution;
  }

  public void setSolution(Solution solution) {
    this.solution = solution;
    super.addSolution(SOLUTION, solution);
    this.solution.addObserver(this);
    //this.dataManager.getModel().addObserver(this);
  }

  @Override
  public void update(Observable o, Object arg) {
    if (fileSeq % filePrintInterval == 0) {
      generateOutput(
          dataManager.getModel(),
          solution,
          solution.getLoadCombination());
      fileSeq++;
    } else {
      fileSeq++;
    }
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
  protected void setUp() {
    this.setuper.setUpAssembler(dataManager.getModel(), solution);
    this.dataManager.setAssembler(solution.getAssembler());
  }


  

}
