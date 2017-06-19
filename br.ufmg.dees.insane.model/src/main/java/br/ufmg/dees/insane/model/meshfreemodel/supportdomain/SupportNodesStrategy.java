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

package br.ufmg.dees.insane.model.meshfreemodel.supportdomain;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;

/**
 * A class representing a selection strategy for the support nodes.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public abstract class SupportNodesStrategy {
  
  /**
   * The model associated to this support nodes searching strategy.
   */
  private Model model;
  
  /**
   * Set the support domains of this model, using a 
   * proper searching strategy.
   */
  public abstract void setSupportDomains(MeshfreeModel model);
  
  /**
   * Find the support domain of the informed degeneration.
   * @param dg a degeneration
   */
  public abstract void findSupportDomain(Degeneration dg);
  
  /**
   * Returns the model of this support nodes searching strategy.
   * @return the model of this support nodes searching strategy
   */
  public Model getModel() {
    return model;
  }

  /**
   * Set the model of this support nodes searching strategy.
   * @param model the model to set
   */
  public void setModel(Model model) {
    this.model = model;
  }

  /**
   * Creates an instance of this class according to the informed string.
   * @param st the string defining the subclass
   * @return the subclass associated to the informed label
   */
  public static SupportNodesStrategy createInstance(String st) {
    return null;
  }

}
