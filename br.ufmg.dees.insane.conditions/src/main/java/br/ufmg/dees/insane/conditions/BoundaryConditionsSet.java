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

/**
 * A class representing a boundary condition set.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since November 2017
 */
public class BoundaryConditionsSet {  
  String label;
  String stateVarBcId;
  String dualVarBcId;
  
  /**
   * The empty constructor.
   */
  public BoundaryConditionsSet() {
    super();
  }
  
  /**
   * The complete constructor.
   * @param label The label of this Boundary Condition Set.
   * @param stateVarBcId The identification of the state variable Boundary Condition combination.
   * @param dualVarBcId The identification of the dual variable Boundary Condition combination.
   */
  public BoundaryConditionsSet(String label, String stateVarBcId, String dualVarBcId) {
    super();
    this.label = label;
    this.stateVarBcId = stateVarBcId;
    this.dualVarBcId = dualVarBcId;
  }
  
  /**
   * Get the label of this Boundary Condition Set.
   * @return The label of this Boundary Condition Set.
   */
  public String getLabel() {
    return label;
  }
  
  /**
   * Set the label of this Boundary Condition Set.
   * @param label The label of this Boundary Condition Set.
   */
  public void setLabel(String label) {
    this.label = label;
  }
  
  /**
   * Get the identification of the combination on the state variable.
   * @return The identification of the combination on the state variable.
   */
  public String getStateVarBcId() {
    return stateVarBcId;
  }
  
  /**
   * Set the identification of the combination on the state variable.
   * @param stateVarBcId The identification of the state variable boundary condition combination.
   */
  public void setStateVarBcId(String stateVarBcId) {
    this.stateVarBcId = stateVarBcId;
  }
  
  /**
   * Get the identification of the combination on the dual variable.
   * @return The identification of the combination on the dual variable.
   */
  public String getDualVarBcId() {
    return dualVarBcId;
  }
  
  /**
   * Set the identification of the combination on the dual variable.
   * @param dualVarBcId The identification of the dual variable boundary condition combination.
   */
  public void setDualVarBcId(String dualVarBcId) {
    this.dualVarBcId = dualVarBcId;
  } 
  
  
}
