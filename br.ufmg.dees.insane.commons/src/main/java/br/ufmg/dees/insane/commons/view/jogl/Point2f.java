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

package br.ufmg.dees.insane.commons.view.jogl;

/**
 * This class represents a float 2d point necessary to operates rotations in
 * jogl.
 * 
 * @author Samuel Silva Penna
 * @since October 2008.
 *
 *        Adapted from: Created by IntelliJ IDEA. User: pepijn Date: Aug 7, 2005
 *        Time: 6:01:31 PM To change this template use File | Settings | File
 *        Templates.
 */
class Point2f {

  private float x;
  private float y;

  /**
   * The constructor of this class.
   * 
   * @param x the x coord.
   * @param y the y coord.
   */
  public Point2f(float x, float y) {
    this.x = x;
    this.y = y;
  }

  /**
   * Return the float.
   * 
   * @return the x the float.
   */
  public float getX() {
    return x;
  }

  /**
   * Set the float to x.
   * 
   * @param x the x to set
   */
  public void setX(float x) {
    this.x = x;
  }

  /**
   * Return the float.
   * 
   * @return the y the float.
   */
  public float getY() {
    return y;
  }

  /**
   * Set the float to y.
   * 
   * @param y the y to set
   */
  public void setY(float y) {
    this.y = y;
  }
}
