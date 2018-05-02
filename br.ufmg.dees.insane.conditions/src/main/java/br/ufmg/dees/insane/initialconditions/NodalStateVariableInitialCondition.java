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

package br.ufmg.dees.insane.initialconditions;

import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing a nodal State Variable Initial Condition.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since January 2018
 */
public class NodalStateVariableInitialCondition extends StateVariableInitialCondition {

 
  private String label;
  private StringPointValues entitiesList;
  private DoublePointValues values;
  
  /**
   * Class empty constructor.
   */
  public NodalStateVariableInitialCondition() {
    this.entitiesList = new StringPointValues();
    this.values = new DoublePointValues();
  }
  
  /**
   * Informs the label.
   * @return The label of this State Variable Initial Condition.
   */
  public String getLabel() {
    return label;
  }
  
  /**
   * Set the label.
   */
  public void setLabel(String label) {
    this.label = label;
  }
  
  @Override
  public StringPointValues getEntitiesList() {
    return entitiesList;
  }
  

  /**
   * Set the entities list.
   * @param entitiesList A StringPointValues containing a list of nodes whose Initial Condition value is the same.
   */
  public void setEntitiesList(StringPointValues entitiesList) {
    this.entitiesList = entitiesList;
  }
  
  @Override
  public DoublePointValues getValues() {
    return values;
  }
  
  /**
   * Set the State Variable Initial Condition Values
   * @param values A DoublePointValues containing a the values of the State Variable Initial Condition.
   */
  public void setValues(DoublePointValues values) {
    this.values = values;
  }



  
  
}
