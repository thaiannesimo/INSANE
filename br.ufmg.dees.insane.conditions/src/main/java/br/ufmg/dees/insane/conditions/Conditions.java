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

package br.ufmg.dees.insane.conditions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryCondition;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;

public class Conditions {  
  
  public static String singlePhysicsBcs = "SINGLE_PHYSICS";
  public static String multiphysicsBcs = "MULTI_PHYSICS";    
  
  private ArrayList<StateVariableBoundaryCondition> stateVarBcs;
  private ArrayList<InitialConditionSet> stateVarIcs;
  private ArrayList<StateVariableBoundaryConditionCombination> stateVarBcCombinations;
  private HashMap<String,ArrayList> boundaryConditionsSetsList;
  private ArrayList<CombinationSet> combinationsSets;
  
  /**
   * The constructor.
   */
  public Conditions() {
    stateVarBcs = new ArrayList<StateVariableBoundaryCondition>();
    stateVarIcs = new ArrayList<InitialConditionSet>();
    stateVarBcCombinations = new ArrayList<StateVariableBoundaryConditionCombination>();
    combinationsSets = new ArrayList<CombinationSet>();
    boundaryConditionsSetsList = new HashMap<String,ArrayList>();
    boundaryConditionsSetsList.put(singlePhysicsBcs, new ArrayList<BoundaryConditionsSet>());
    boundaryConditionsSetsList.put(multiphysicsBcs, new ArrayList<MultiphysicsBcSet>());
  }
  

  /**
   * Add a boundary condition on the state variable into the list.
   */
  public void addStateVarBc(StateVariableBoundaryCondition stateVarBc) {
    stateVarBcs.add(stateVarBc);
  }
  
  /**
   * Add a combination of boundary conditions on the state variable into the list o combinations.
   */
  public void addStateVarBcCombination(StateVariableBoundaryConditionCombination stateVarBcComb) {
    stateVarBcCombinations.add(stateVarBcComb);
  }  
 
  /**
   * Get the list of boundary conditions on the state variable.
   */
  public ArrayList<StateVariableBoundaryCondition> getStateVarBcs() {
    return stateVarBcs;
  }

  /**
   * Set the list of boundary conditions on the state variable.
   */
  public void setStateVarBcs(ArrayList<StateVariableBoundaryCondition> stateVarBcs) {
    this.stateVarBcs = stateVarBcs;
  }

  /**
   * Get the list of combinations of boundary conditions on the state variable.
   */
  public ArrayList<StateVariableBoundaryConditionCombination> getStateVarBcCombinations() {
    return stateVarBcCombinations;
  }
  
  
  /**
   * Get the single-physics combination by the Id (or label).
   */
  public StateVariableBoundaryConditionCombination getStateVarBcCombination(String id) {
    StateVariableBoundaryConditionCombination aux;
    Iterator<StateVariableBoundaryConditionCombination> iter = stateVarBcCombinations.iterator();
    while (iter.hasNext()) {
      aux = iter.next();
      if (aux.getLabel().equals(id)) {
        return aux;
      }        
    }
    return null;
  }
  
  /**
   * Return a set of boundary conditions. A set of boundary conditions contains:
   * - One reference to a combination of boundary conditions on the state variable;
   * - One reference to a combination of boundary conditions on the dual variable.
   */
  public BoundaryConditionsSet getBoundaryconditionSet(String id) {
    BoundaryConditionsSet aux;
    Iterator<BoundaryConditionsSet> iter = boundaryConditionsSetsList
        .get(singlePhysicsBcs).iterator();
    while (iter.hasNext()) {
      aux = iter.next();
      if (aux.getLabel().equals(id)) {
        return aux;
      }        
    }
    return null;
  }
  
  /**
   * Set the list of combinations of boundary conditions on the state variable.
   */
  public void setStateVarBcCombinations(
      ArrayList<StateVariableBoundaryConditionCombination> stateVarBcCombinations) {
    this.stateVarBcCombinations = stateVarBcCombinations;
  }

  /**
   * Get the list of sets of boundary conditions. A set of boundary conditions contains:
   * - One reference to a combination of boundary conditions on the state variable;
   * - One reference to a combination of boundary conditions on the dual variable.
   */
  public ArrayList getBoundaryConditionsSetsList(String key) {
    return boundaryConditionsSetsList.get(key);
  }  

  /**
   * Add a set of boundary conditions to the list. A set of boundary conditions contains:
   * - One reference to a combination of boundary conditions on the state variable;
   * - One reference to a combination of boundary conditions on the dual variable.
   */
  public void addBoundaryConditionsSet(BoundaryConditionsSet bcSet) {
    boundaryConditionsSetsList.get(singlePhysicsBcs).add(bcSet);
  }
  
  
  /**
   * Add a thermo-structural set of boundary conditions to the list.
   * A thermo-structural set contains:
   * - One reference to a thermal set of boundary conditions;
   * - One reference to a structural set of boundary conditions.
   */
  public void addMultiphysicsBcSet(MultiphysicsBcSet multiphysicsBcSet) {
    boundaryConditionsSetsList.get(multiphysicsBcs).add(multiphysicsBcSet);
  }

  public void addInitialConditionsSet(InitialConditionSet icSet) {
    stateVarIcs.add(icSet);
    
  }
  
  /**
   * Get the state variable intitial condition set
   */
  public InitialConditionSet getInitialConditionSet(String id) {
    InitialConditionSet aux;
    Iterator<InitialConditionSet> iter = stateVarIcs.iterator();
    while (iter.hasNext()) {
      aux = iter.next();
      if (aux.getLabel().equals(id)) {
        return aux;
      }        
    }
    return null;
  }

  
  /**
   * Add a boundary+initial conditions set on the state variable into the list.
   */
  public void addCombinationSet(CombinationSet combinationSet) {
    combinationsSets.add(combinationSet);
  }
  
  
  /**
   * Get the combination set
   */
  public CombinationSet getCombination(String id) {
    CombinationSet aux;
    Iterator<CombinationSet> iter = combinationsSets.iterator();
    while (iter.hasNext()) {
      aux = iter.next();
      if (aux.getLabel().equals(id)) {
        return aux;
      }        
    }
    return null;
  }
  
  public ArrayList<CombinationSet> getCombinationsSetsList() {
    return this.combinationsSets;
  }
  
}
