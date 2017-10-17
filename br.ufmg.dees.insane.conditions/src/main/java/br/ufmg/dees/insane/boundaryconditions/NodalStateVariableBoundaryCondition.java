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

package br.ufmg.dees.insane.boundaryconditions;

import java.util.HashMap;

public class NodalStateVariableBoundaryCondition extends StateVariableBoundaryCondition {

  /** The label of this State Variable Boundary Condition. */
  private String label;
  
  /** The values of this state variable boundary condition.
   *  The String identifies the entity label and the Object is a
   *  boolean vector describing the boundary condition. 
   * */
  private HashMap<String, Object> boundaryValues;

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public HashMap<String, Object> getBoundaryValues() {
    return boundaryValues;
  }

  public void setBoundaryValues(HashMap<String, Object> boundaryValues) {
    this.boundaryValues = boundaryValues;
  }
}
