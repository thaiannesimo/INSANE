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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import datamanager.GeneralDataManager;
import setuper.CompatibilitySetuper;
import simulationManagerMessages.SolutionOutputMessage;

/**
 * Compatibility Simulation Manager automatically filled to allow the analysis of
 * files written before the introduction of the Simulation Manager in the numerical core.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since June 2018
 */
public class CompatibilitySimulationManager extends SimulationManager {


  //Local fields
  private Solution solution;
  private CompatibilitySetuper setuper;
  private GeneralDataManager dataManager;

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
    this.dataManager = new GeneralDataManager();
    super.addDataManager(DATA_MANAGER, dataManager);
  }

  /* Begin of DataManager's auxiliary methods */
  public GeneralDataManager getDataManager() {
    return dataManager;
  }

  public void setDataManager(GeneralDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(DATA_MANAGER, dataManager);
  }
  /* End of DataManager's auxiliary methods */

  /* Begin of Solution's auxiliary methods */
  public Solution getSolution() {
    return solution;
  }

  public void setSolution(Solution solution) {
    this.solution = solution;
    super.addSolution(SOLUTION,solution);
  }  
  /* End of Solution's auxiliary methods */

  /**
   * Solve the problem for its load combinations.
   */
  public void solve() {    
    setuper.setUp(this);
    this.solveLoadCombinations();
  }

  /**
   * Solve the problem for each load combination.
   */
  protected void solveLoadCombinations() {
    ArrayList<LoadCombination> lcs = dataManager.getModel().getLoadCombinationsList();
    for (int i = 0; i < lcs.size(); i++) {
      LoadCombination lc = lcs.get(i);
      setuper.applyBoundaryConditions(this, null, lc.getLabel());
      try {        
        solution.execute();
        generateOutput(dataManager.getModel(),solution,lc);
      } catch (Exception e) {
        e.printStackTrace();
      }

    }
  }

  @Override
  public void generateOutput(
      Model currentModel,
      Solution currentSolution,
      LoadCombination currentLc) {
    this.setChanged();
    notifyObservers(new SolutionOutputMessage(currentModel, currentSolution, currentLc));    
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
