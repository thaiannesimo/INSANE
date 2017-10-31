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

package br.ufmg.dees.insane.model.femmodel.restraints;

import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

/**
 * A class representing a generic nodal restraint.<br>
 * @author Guilherme Botelho, Roque Pitangueira,
 * @since November 2017
 */
public class NodalRestraint {

  BooleanPointValues restraints;
  DoublePointValues restrainedValues;
  
  public NodalRestraint() {
    restraints = new BooleanPointValues();
    restrainedValues = new DoublePointValues();
  }

  public BooleanPointValues getRestraints() {
    return restraints;
  }

  public void setRestraints(BooleanPointValues restraints) {
    this.restraints = restraints;
  }

  public DoublePointValues getRestrainedValues() {
    return restrainedValues;
  }

  public void setRestrainedValues(DoublePointValues restrainedValues) {
    this.restrainedValues = restrainedValues;
  }

  
  
}
