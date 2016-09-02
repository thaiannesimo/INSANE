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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing Plane.
 * 
 * @author Jamile Fuina
 * @since 05/05/2005
 */
public abstract class Plate extends AnalysisModel {

  private static final long serialVersionUID = 1L;

  protected static final double ZERO = 0.000000001;

  /**
   * Constructs a Plate Analysis Model.
   */
  public Plate() {
  }

  /**
   * Returns the rotation matrix of an edge in a frame in the space.
   * 
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The rotation matrix of an edge for the type of AnalysisModel.
   */
  public IMatrix getEdgeRotationMatrix(IMatrix cN) {
    // Calculating element length, cos and sin
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
    double l = point1.distance(point2);
    double sin = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
    double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

    // "Default" transformation matrix
    IMatrix t = new IMatrix(3, 3);
    t.setElement(0, 0, cos);
    t.setElement(0, 1, sin);
    t.setElement(1, 0, -sin);
    t.setElement(1, 1, cos);
    t.setElement(2, 2, 1.0);
    return t;
  }
}
