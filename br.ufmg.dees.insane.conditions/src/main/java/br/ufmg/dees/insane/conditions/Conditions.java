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

import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryCondition;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;

public class Conditions {  
  
  private ArrayList<StateVariableBoundaryCondition> stateVarBcs;
  private ArrayList<StateVariableBoundaryConditionCombination> stateVarBcCombinations;
  private ArrayList<BoundaryConditionsSet> boundaryConditionsSetsList;
  
  public Conditions() {
    stateVarBcs = new ArrayList<StateVariableBoundaryCondition>();
    stateVarBcCombinations = new ArrayList<StateVariableBoundaryConditionCombination>();
    boundaryConditionsSetsList = new ArrayList<BoundaryConditionsSet>();
  }
  
  public void addStateVarBc(StateVariableBoundaryCondition stateVarBc) {
    stateVarBcs.add(stateVarBc);
  }
  
  public void addStateVarBcCombination(StateVariableBoundaryConditionCombination stateVarBcComb) {
    stateVarBcCombinations.add(stateVarBcComb);
  }  
 
  public ArrayList<StateVariableBoundaryCondition> getStateVarBcs() {
    return stateVarBcs;
  }

  public void setStateVarBcs(ArrayList<StateVariableBoundaryCondition> stateVarBcs) {
    this.stateVarBcs = stateVarBcs;
  }

  public ArrayList<StateVariableBoundaryConditionCombination> getStateVarBcCombinations() {
    return stateVarBcCombinations;
  }
  
  public StateVariableBoundaryConditionCombination getStateVarBcCombination(String id) {
    return stateVarBcCombinations.get(Integer.parseInt(id) - 1);
  }

  public void setStateVarBcCombinations(ArrayList<StateVariableBoundaryConditionCombination> stateVarBcCombinations) {
    this.stateVarBcCombinations = stateVarBcCombinations;
  }

  public ArrayList<BoundaryConditionsSet> getBoundaryConditionsSetsList() {
    return boundaryConditionsSetsList;
  }

  public void addBoundaryConditionsSet(BoundaryConditionsSet bcSet) {
    boundaryConditionsSetsList.add(bcSet);
  }
  
  
  
}
