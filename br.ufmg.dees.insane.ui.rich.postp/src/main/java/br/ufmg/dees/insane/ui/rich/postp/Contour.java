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

package br.ufmg.dees.insane.ui.rich.postp;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;

/**
 * The class represents a contour.
 * 
 * @author Samuel Silva Penna
 * @since November 2006
 */
public class Contour {

  /** List of IPoint3d of this contours. */
  private LinkedList<IPoint3d> contoursVertices;
  /** Level of this contours. */
  private int level;

  private boolean isLine;

  /**
   * Return the boolean.
   * 
   * @return the isLine the boolean.
   */
  public boolean isLine() {
    return isLine;
  }

  /**
   * Set the boolean to isLine.
   * 
   * @param isLine the isLine to set
   */
  public void setLine(boolean isLine) {
    this.isLine = isLine;
  }

  /**
   * The constructor of this class.
   * 
   * @param level The specified level.
   */
  public Contour(int level) {
    this.level = level;
    this.contoursVertices = new LinkedList<IPoint3d>();
  }

  /**
   * getContoursVertices.
   * @return The vertices of the contour.
   */
  public LinkedList<IPoint3d> getContoursVertices() {
    return contoursVertices;
  }

  /**
   * setContoursVertices.
   * @param contoursVertices The vertices to be set.
   */
  public void setContoursVertices(LinkedList<IPoint3d> contoursVertices) {
    this.contoursVertices = contoursVertices;
  }

  /**
   * getLevel.
   * @return The level of the range.
   */
  public int getLevel() {
    return level;
  }

  /**
   * setLevel.
   * @param level The level to be set.
   */
  public void setLevel(int level) {
    this.level = level;
  }

}
