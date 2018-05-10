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
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import setuper.Setuper;

/**
 * Manage the solution of the referred model.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since October 2017
 */
public abstract class SimulationManager {

  
  protected ArrayList<TestDataManager> dataManagers;
  protected ArrayList<Solution> solutions;
  protected ArrayList<Assembler> assemblers;
  protected Conditions conditions;
  protected ArrayList<Setuper> setupers;
  protected CombinationSet activeCombSet;
  
  /**
   * Constructor.
   */
  public SimulationManager() {
    this.solutions = new ArrayList<Solution>();
    this.assemblers = new ArrayList<Assembler>();
    this.setupers = new ArrayList<Setuper>();    
  }
  
  public abstract void solve();
  public abstract void setModel(Model model);
  public abstract void setConditions(Conditions conditions);
  public abstract boolean isAutoFilled();
  
  
  
  public void addSolution(Solution s) {
    this.solutions.add(s);
  }
  
  public void addAssembler(Assembler a) {
    this.assemblers.add(a);
  }
  
  public void addSetuper(Setuper s) {
    this.setupers.add(s);
  }      
      
  
  public void addDataManager(TestDataManager d) {
    this.dataManagers.add(d);
  }  
    
  public ArrayList<TestDataManager> getDataManagers() {
    return dataManagers;
  }

  public ArrayList<Solution> getSolutions() {
    return solutions;
  }

  public void setSolutions(ArrayList<Solution> solutions) {
    this.solutions = solutions;
  }

  public ArrayList<Assembler> getAssemblers() {
    return assemblers;
  }

  public Conditions getConditions() {
    return conditions;
  }


  public ArrayList<Setuper> getSetupers() {
    return setupers;
  }


  public CombinationSet getActiveCombSet() {
    return activeCombSet;
  }

  public void setActiveCombSet(CombinationSet activeCombSet) {
    this.activeCombSet = activeCombSet;
  }

  /**
   * The method is a factory of the INSANE Simulation Manager
   * @param s an string Identifying an Simulation Manager.
   * @return a instance of an specified Simulation Manager.
   */
  public static SimulationManager createInstance(String s) {
    return new CompatibilitySimulationManager();
  }
  
  

}
