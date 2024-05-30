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

package br.ufmg.dees.insane.statevarboundaryconditions;

import java.util.ArrayList;
import java.util.Iterator;

public class StateVariableBoundaryConditionCombination {
  
  public static final String COMBINE_STRATEGY = "COMBINE_STRATEGY";
  
  public static final String REPLACE_STRATEGY = "REPLACE_STRATEGY";
  
  public static final String IGNORE_LAST_STRATEGY = "INGNORE_STRATEGY";
  
  private String confictSolutionStrategy;

  /** The label of this State Variable Boundary Condition Combination. */
  private String label;
  
  private ArrayList<StateVariableBoundaryConditionCase> stateVariableBoundaryConditionCases;
  
  
  public StateVariableBoundaryConditionCombination() {
    this.stateVariableBoundaryConditionCases = new ArrayList<StateVariableBoundaryConditionCase>();
  }
  
  public Iterator<StateVariableBoundaryConditionCase> getStateVariableBcCombList() {
    return stateVariableBoundaryConditionCases.iterator();
  }

  public String getConfictSolutionStrategy() {
    return confictSolutionStrategy;
  }

  public void setConfictSolutionStrategy(String confictSolutionStrategy) {
    this.confictSolutionStrategy = confictSolutionStrategy;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public ArrayList<StateVariableBoundaryConditionCase> getStateVariableBoundaryConditionCases() {
    return stateVariableBoundaryConditionCases;
  }
  
  public void add(StateVariableBoundaryConditionCase bcCase){
    this.stateVariableBoundaryConditionCases.add(bcCase);
  }

  public void setStateVariableBoundaryConditionCases(
      ArrayList<StateVariableBoundaryConditionCase> stateVariableBoundaryConditionCases) {
    this.stateVariableBoundaryConditionCases = stateVariableBoundaryConditionCases;
  }
 
  
  
}
