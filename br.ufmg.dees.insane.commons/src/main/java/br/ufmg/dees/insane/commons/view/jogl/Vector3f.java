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
 * This class represents a float vector necessary to operates rotations in jogl.
 * 
 * @author Samuel Silva Penna
 * @since October 2008.
 *
 *        Adapted from: Created by IntelliJ IDEA. User: pepijn Date: Aug 7, 2005
 *        Time: 6:01:31 PM To change this template use File | Settings | File
 *        Templates.
 */
class Vector3f {

  private float x;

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

  /**
   * Return the float.
   * 
   * @return the z the float.
   */
  public float getZ() {
    return z;
  }

  /**
   * Set the float to z.
   * 
   * @param z the z to set
   */
  public void setZ(float z) {
    this.z = z;
  }

  private float y;
  private float z;

  /**
   * Cross product between 2 vectors.
   * 
   * @param result the result.
   * @param v1 the first vector.
   * @param v2 the second vector.
   */
  public static void cross(Vector3f result, Vector3f v1, Vector3f v2) {
    result.x = (v1.y * v2.z) - (v1.z * v2.y);
    result.y = (v1.z * v2.x) - (v1.x * v2.z);
    result.z = (v1.x * v2.y) - (v1.y * v2.x);
  }

  /**
   * Dot product between 2 vectors.
   * 
   * @param v1 the first vector.
   * @param v2 the second vector.
   * @return the result.
   */
  public static float dot(Vector3f v1, Vector3f v2) {
    return (v1.x * v2.x) + (v1.y * v2.y) + (v1.z + v2.z);
  }

  /**
   * Returns the length of this vector.
   * @return the length of this vector
   */
  public float length() {
    float l = (float) Math.sqrt(x * x + y * y + z * z);
    return l;
  }
  
}