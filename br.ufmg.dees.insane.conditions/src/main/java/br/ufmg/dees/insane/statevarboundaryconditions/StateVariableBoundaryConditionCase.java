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

import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

public class StateVariableBoundaryConditionCase {
  
  private String label;
  private StateVariableBoundaryCondition stateVariableBoundaryCondition;
  private boolean isIncremental;
  private ScalarFunction function;
  
  /**
   * The constructor of this class.
   * 
   * @param label label.
   */
  public StateVariableBoundaryConditionCase(String label) {
    this.label = label;
  }

  /**
   * The constructor of this class.
   */
  public StateVariableBoundaryConditionCase() {
  }

  /**
   * @return Returns the factor.
   */
  public ScalarFunction getScalarFunction() {
    return function;
  }

  /**
   * @param function The function to set.
   */
  public void setScalarFunction(ScalarFunction function) {
    this.function = function;
  }

  /**
   * @return Returns the isIncremental.
   */
  public boolean isIncremental() {
    return isIncremental;
  }

  /**
   * @param isIncremental The isIncremental to set.
   */
  public void setIsIncremental(boolean isIncremental) {
    this.isIncremental = isIncremental;
  }

  /**
   * @return Returns the label.
   */
  public String getLabel() {
    return label;
  }

  /**
   * @param label The label to set.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the value of the scalar function in the time given.
   * 
   * @param time The time in which the function will be evaluated.
   * @return The value of the scalar function in the time given.
   */
  public double getValue(double time) {
    return function.getValue(time);
  }

  /**
   * Returns the state variable boundary condition.
   * @return the state variable boundary condition
   */
  public StateVariableBoundaryCondition getStateVariableBoundaryCondition() {
    return stateVariableBoundaryCondition;
  }

  /**
   * Sets the state variable boundary condition.
   * @param state variable boundary condition the state variable boundary condition to set
   */
  public void setStateVariableBoundaryCondition(StateVariableBoundaryCondition stateVariableBoundaryCondition) {
    this.stateVariableBoundaryCondition = stateVariableBoundaryCondition;
  }
  

  
  
}
