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

package datamanager;

import java.util.HashMap;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.model.Model;

/**
 * Manage the data related to the simulation.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since October 2017
 * @modified June 2018
 */
public abstract class DataManager {

  protected HashMap<String, Assembler> assemblers;
  protected HashMap<String, Model> models;
  protected HashMap<String, Conditions> conditions;
  
  
  public DataManager() {
    this.assemblers = new HashMap<String, Assembler>();
    this.models = new HashMap<String, Model>();
    this.conditions = new HashMap<String, Conditions>();
  }
  
  public abstract Assembler getAssembler();
  
  public abstract void setAssembler(Assembler assembler);
  
  /* Begin of Assemblers' list auxiliary methods */  
  public void addAssembler(String key, Assembler a) {
    this.assemblers.put(key,a);
  }

  public Assembler getAssembler(String key) {
    return assemblers.get(key);
  }
  /* End of Assemblers' list auxiliary methods */  


  /* Begin of Models' list auxiliary methods */  
  public void addModel(String key, Model m) {
    this.models.put(key,m);
  }

  public Model getModel(String key) {
    return models.get(key);
  }
  
  public abstract Model getModel();
 
  
  public abstract void setModel(Model model);
  
  /* End of Models' list auxiliary methods */
  
  /* Begin of Conditions' list auxiliary methods */  
  public void addCondition(String key, Conditions c) {
    this.conditions.put(key,c);
  }

  public Conditions getConditions(String key) {
    return conditions.get(key);
  }
  
  public abstract Conditions getConditions();
  
  public abstract void setConditions(Conditions conditions);
  /* End of Conditions' list auxiliary methods */
  
  
  
  

}
