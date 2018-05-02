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
 * A class representing a set of boundary and initial conditions.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since November 2017
 */
public class CombinationSet {
  
  String label;
  String boundaryConditionSetId;
  String initialConditionSetId;
  
 

  
  public CombinationSet(String combSetLabel) {
    super();
    this.label = combSetLabel;
  }
  
  /**
   * The complete constructor.
   * @param label The label of this Boundary Condition Set.
   * @param stateVarBcId The identification of the state variable Boundary Condition combination.
   * @param dualVarBcId The identification of the dual variable Boundary Condition combination.
   */
  public CombinationSet(String label, String boundaryConditionSetId, String initialConditionSetId) {
    super();
    this.label = label;
    this.boundaryConditionSetId = boundaryConditionSetId;
    this.initialConditionSetId = initialConditionSetId;
  }

  /**
   * @return the label
   */
  public String getLabel() {
    return label;
  }


  /**
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }


  /**
   * @return the boundaryConditionSetId
   */
  public String getBoundaryConditionSetId() {
    return boundaryConditionSetId;
  }


  /**
   * @param boundaryConditionSetId the boundaryConditionSetId to set
   */
  public void setBoundaryConditionSetId(String boundaryConditionSetId) {
    this.boundaryConditionSetId = boundaryConditionSetId;
  }


  /**
   * @return the initialConditionSetId
   */
  public String getInitialConditionSetId() {
    return initialConditionSetId;
  }


  /**
   * @param initialConditionSetId the initialConditionSetId to set
   */
  public void setInitialConditionSetId(String initialConditionSetId) {
    this.initialConditionSetId = initialConditionSetId;
  }
  
  
  

}
