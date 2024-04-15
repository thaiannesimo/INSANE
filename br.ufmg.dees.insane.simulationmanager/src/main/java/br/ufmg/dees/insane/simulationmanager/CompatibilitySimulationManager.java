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
import java.util.Observable;

import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.simulationmanager.datamanager.SinglePhysicsDataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.CompatibilitySetuper;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;

/**
 * Compatibility Simulation Manager automatically filled to allow the analysis of
 * files written before the introduction of the Simulation Manager in the numerical core.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since June 2018
 */
public final class CompatibilitySimulationManager extends SimulationManager {


  //Local fields
  private Solution solution;
  private CompatibilitySetuper setuper;
  private SinglePhysicsDataManager dataManager;
  private LoadCombination lc;

  //Public keys
  public static final String SOLUTION = "SOLUTION";
  public static final String SETUPER = "SETUPER";
  public static final String DATA_MANAGER = "DATA_MANAGER";

  /**
   * Build a CompatibilitySimulationManager instantiating
   * automatically a CompatibilitySetuper.
   */
  public CompatibilitySimulationManager() {
    super();

    //Instantiate the compatibility setuper
    this.setuper = new CompatibilitySetuper();
    super.addSetuper(SETUPER, setuper);
    //Instantiate the data manager
    this.dataManager = new SinglePhysicsDataManager();
    super.addDataManager(DATA_MANAGER, dataManager);
  }

  public void setSolution(Solution solution) {
    this.solution = solution;
    this.dataManager.getModel().addObserver(this);
    //this.solution.addObserver(this);
    super.addSolution(SOLUTION,solution);
    
  }  
  /* End of Solution's auxiliary methods */


  /**
   * Solve the problem for each load combination.
   */
  protected void solveCombinations() {
    ArrayList<LoadCombination> lcs = dataManager.getModel().getLoadCombinationsList();
    for (int i = 0; i < lcs.size(); i++) {
      lc = lcs.get(i);
      setuper.applyBoundaryConditions(dataManager.getModel(), solution , null, null, lc.getLabel());
      try {        
        solution.execute();        
      } catch (Exception e) {
        e.printStackTrace();
      }

    }
  }

  @Override
  protected void setUp() {
    setuper.setUpAssembler(dataManager.getModel(), solution);    
  }
  
  public SinglePhysicsDataManager getDataManager() {
    return this.dataManager;
  }
  
  @Override
  public void update(Observable o, Object arg) {
    generateOutput(dataManager.getModel(),solution,lc);
  }

  @Override
  protected BoundaryConditionsSet getBoundaryConditionsSet(String bcSetId) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected InitialConditionSet getInitialConditionSet(String initialConditionId) {
    // TODO Auto-generated method stub
    return null;
  }

}
