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

public class NodalStateVariableInitialCondition extends StateVariableInitialCondition {

  
  /** The label of this State Variable Initial Condition. */
  private String label;
  
  private StringPointValues entitiesList;
  
  private DoublePointValues values;
  
  public NodalStateVariableInitialCondition() {
    this.entitiesList = new StringPointValues();
    this.values = new DoublePointValues();
  }
  
  public String getLabel() {
    return label;
  }
  
  public void setLabel(String label) {
    this.label = label;
  }
  
  public StringPointValues getEntitiesList() {
    return entitiesList;
  }
  
  public void setEntitiesList(StringPointValues entitiesList) {
    this.entitiesList = entitiesList;
  }
  
  public DoublePointValues getValues() {
    return values;
  }

  public void setValues(DoublePointValues values) {
    this.values = values;
  }



  
  
}
