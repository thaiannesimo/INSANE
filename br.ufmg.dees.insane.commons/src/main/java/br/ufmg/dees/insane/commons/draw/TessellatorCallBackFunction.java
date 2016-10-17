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

package br.ufmg.dees.insane.commons.draw;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.glu.GLUtessellatorCallback;

/**
 * Tessellator callback implemenation with all the callback routines. You could
 * use GLUtesselatorCallBackAdapter instead.
 * 
 * @author Carlos Belem, Samuel Silva Penna
 * @since 10/04/2009.
 * 
 */
public class TessellatorCallBackFunction implements GLUtessellatorCallback {

  private GL2 gl;

  /**
   * @param gl the graphic library.
   */
  public TessellatorCallBackFunction(GL2 gl) {
    this.gl = gl;
  }

  /** {@inheritDoc} */
  public void begin(int type) {
    gl.glBegin(type);
  }

  /** {@inheritDoc} */
  public void end() {
    gl.glEnd();
  }

  /**
   * @param vertexData vertexData.
   */
  public void vertex(Object vertexData) {
    double[] pointer;
    if (vertexData instanceof double[]) {
      pointer = (double[]) vertexData;
      if (pointer.length == 6) {
        gl.glColor3dv(pointer, 3);
      }
      gl.glVertex3dv(pointer, 0);

    }
  }

  /**
   * @param vertexData vertexData
   * @param polygonData polygonData
   */
  public void vertexData(Object vertexData, Object polygonData) {

  }

  /**
   * CombineCallback is used to create a new vertex when edges intersect.
   * coordinate location is trivial to calculate, but weight[4] may be used to
   * average color, normal, or texture coordinate data. In this program, color
   * is weighted.
   * 
   * @param coords coords
   * @param data Object[] data
   * @param weight weight
   * @param outData Object[] outData
   */
  public void combine(double[] coords, Object[] data, float[] weight, Object[] outData) {
    double[] vertex = new double[6];

    vertex[0] = coords[0];
    vertex[1] = coords[1];
    vertex[2] = coords[2];

    for (int i = 3; i < 6; i++) {
      vertex[i] = weight[0] * ((double[]) data[0])[i] + weight[1] * ((double[]) data[1])[i]
          + weight[2] * ((double[]) data[2])[i] + weight[3] * ((double[]) data[3])[i];
    }
    outData[0] = vertex;

  }

  /**
   * @param coords coords
   * @param data Object[] data
   * @param weight weight
   * @param outData Object[] outData
   * @param polygonData the polygonData
   */
  public void combineData(double[] coords, Object[] data, float[] weight, Object[] outData, Object polygonData) {

  }

  /**
   * @param errnum the number of the error
   */
  public void error(int errnum) {

  }

  /**
   * @param type type
   * @param polygonData polygonData
   */
  public void beginData(int type, Object polygonData) {

  }

  /**
   * @param polygonData polygonData
   */
  public void endData(Object polygonData) {
  }

  /**
   * @param boundaryEdge the boundary edge
   */
  public void edgeFlag(boolean boundaryEdge) {
  }

  /**
   * @param boundaryEdge the boundary edge
   * @param polygonData polygonData
   */
  public void edgeFlagData(boolean boundaryEdge, Object polygonData) {
  }

  /**
   * @param errnum the number of the error
   * @param polygonData polygonData
   */
  public void errorData(int errnum, Object polygonData) {
  }

}
