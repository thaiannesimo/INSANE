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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import datamanager.DataManager;
import setuper.Setuper;
import simulationManagerMessages.SolutionOutputMessage;

/**
 * Manage the simulation by controlling the solution process.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since October 2017
 * @modified June 2018
 */
public abstract class SimulationManager extends Observable {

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
  public abstract void solve();  
  
  /**
   * Create the output file by asking the persistence to generate it.
   * @param currentModel The model analyzed;
   * @param currentSolution The solution class employed for solving the problem;
   * @param currentLc The load combination relative to the output being generated.
   */
  public abstract void generateOutput(
      Model currentModel,
      Solution currentSolution,
      LoadCombination currentLc);

  public abstract Model getCurrentModel();
  
  public abstract Conditions getCurrentConditions();
  
  public abstract Solution getCurrentSolution();

  /* Begin of Solutions' list auxiliary methods */  
  public void addSolution(String key, Solution s) {
    this.solutions.put(key,s);
  }

  public Solution getSolution(String key) {
    return solutions.get(key);
  }
  /* End of Solutions' list auxiliary methods */

  
  /* Begin of DataManagers' list auxiliary methods */  
  public void addDataManager(String key, DataManager dm) {
    this.dataManagers.put(key,dm);
  }

  public DataManager getDataManager(String key) {
    return dataManagers.get(key);
  }
  /* End of DataManagers' list auxiliary methods */    

  /* Begin of Setupers' list auxiliary methods */  
  public void addSetuper(String key, Setuper s) {
    this.setupers.put(key,s);
  }

  public Setuper getSetuper(String key) {
    return setupers.get(key);
  }
  /* End of Setupers' list auxiliary methods */    

  /**
   * The method is a factory of the INSANE Simulation Manager.
   * @param s an string Identifying an Simulation Manager.
   * @return a instance of an specified Simulation Manager.
   */
  public static SimulationManager createInstance(String s) {
    if (s.equals(CompatibilitySimulationManager.class.getSimpleName())) {
      return new CompatibilitySimulationManager();    
    }     
    if (s.equals(FemSimulationManager.class.getSimpleName())) {    
      return new FemSimulationManager();    
    }
    if (s.equals(TimeDependentHeatTransferSimulationManager.class.getSimpleName())) {    
      return new TimeDependentHeatTransferSimulationManager();    
    } 
    if (s.equals(ThermoMechanicalSimulationManager.class.getSimpleName())) {    
      return new ThermoMechanicalSimulationManager();    
    } else {    
      return null;
    }
  }

}
