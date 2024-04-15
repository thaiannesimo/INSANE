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

package br.ufmg.dees.insane.simulationmanager.datamanager;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.model.Model;

/**
 * Manage the data related to the simulation. Basic implementation of the superclass.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since October 2017
 * @modified June 2018
 */
public final class SinglePhysicsDataManager extends DataManager {

  protected Assembler assembler;
  protected Model model;
  protected Conditions conditions;
  
  //Public keys
  public static final String ASSEMBLER = "ASSEMBLER"; 
  public static final String MODEL = "MODEL";
  public static final String CONDITIONS = "CONDITIONS";
  
  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
    super.addModel(MODEL, model);
  }
  
  public Conditions getConditions() {
    return conditions;
  }

  public void setConditions(Conditions conditions) {
    this.conditions = conditions;
    super.addCondition(CONDITIONS, conditions);
  }
  
  public Assembler getAssembler() {
    return this.assembler;
  }

  public void setAssembler(Assembler assembler) {
    this.assembler = assembler;
    super.addAssembler(ASSEMBLER, assembler);
  }
}
