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

package br.ufmg.dees.insane.commons.view;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;

/**
 * A class which defines some common methods to the Insane internal interfaces.
 * 
 * @author Flavio Fonseca
 * @since April 2007
 */
public abstract class InsaneInternalInterface extends InternalInterface {

  private static final long serialVersionUID = 1L;

  private String path = System.getProperty("user.home");
  private String modelName = "Model";

  @Override
  public void updateOwner() {
    super.updateOwner();

    InsaneInterface owner = ((InsaneInterface) this.getOwner());
    owner.getStatusBar().setModuleButtons(this.getModule());
    owner.getStatusBar().setStateButtons();
  }

  /**
   * Returns a constant which indicates to which module this InternalInterface
   * belongs. These constants are defined in
   * br.ufmg.dees.insane.commons.InsaneConstants
   * 
   * @return The constant relative to the module of this InternalInterface
   * @see br.ufmg.dees.insane.commons.InsaneConstants
   */
  public abstract int getModule();

  /**
   * Returns the path.
   * @return the path
   */
  public String getPath() {
    return path;
  }

  /**
   * Sets the path.
   * @param path the path to set
   */
  public void setPath(String path) {
    this.path = path;
  }

  /**
   * Returns the modelName.
   * @return the modelName
   */
  public String getModelName() {
    return modelName;
  }

  /**
   * Sets the modelName.
   * @param modelName the modelName to set
   */
  public void setModelName(String modelName) {
    this.modelName = modelName;
  }

  /**
   * setModel.
   * @param model half edge data structure.
   */
  public abstract void setModel(HalfEdgeDataStructure model);

  /**
   * Sets coord.
   * @param x coord x
   * @param y coord y
   * @param z coord z
   */
  public void setCoord(String x, String y, String z) {
    InsaneInterface owner = ((InsaneInterface) this.getOwner());
    owner.setCoord("X= " + x, " |  Y= " + y, " |  Z= " + z);
  }

}