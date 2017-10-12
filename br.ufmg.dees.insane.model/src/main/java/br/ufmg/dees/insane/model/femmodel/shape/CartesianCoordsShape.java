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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a shape in cartesian coordinates.
 *
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2003, last modified August 2007
 */

public abstract class CartesianCoordsShape extends Shape {

  /**
   * Returns the IVector containing the values of shape function evalueted in
   * provided points.
   * 
   * @param pt An IPoint3d containing the cartesian coordinates in which the
   *          shape function will be evaluated.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The IVector containing the values of shape function evaluated in
   *         provided points.
   */
  public abstract IVector getShapeFunction(IPoint3d pt, IMatrix cN);

  /**
   * Returns the IMatrix containing the values of shape function derived and
   * evalueted in provided points.
   * 
   * @param pt An IPoint3d containing the cartesian coordinates in which the
   *          shape function will be evaluated.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The IMatrix containing the values of shape function derived in and
   *         evaluated in provided points.
   */
  public abstract IMatrix getDerivedShapeFunction(IPoint3d pt, IMatrix cN);

  /**
   * Returns the IMatrix containing the values of shape function derived twice
   * and evalueted in provided points.
   * 
   * @param pt An IPoint3d containing the cartesian coordinates in which the
   *          shape function will be evaluated.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The IMatrix containing the values of shape function derived twice
   *         in and evaluated in provided points.
   */
  public abstract IMatrix getSecondDerivedShapeFunction(IPoint3d pt, IMatrix cN);

  /**
   * Returns the IMatrix containing the values of shape function derived three
   * times and evalueted in provided points.
   * 
   * @param pt An IPoint3d containing the cartesian coordinates in which the
   *          shape function will be evaluated.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The IMatrix containing the values of shape function derived three
   *         times in and evalueted in provided points.
   */
  public abstract IMatrix getThirdDerivedShapeFunction(IPoint3d pt, IMatrix cN);

  /**
   * Returns the integrated shape function for this type of Shape, evaluated for
   * the specified length and limits of integration.
   * 
   * @return The integrated shape function for this type of Shape, evaluated for
   *         the specified length and limits of integration.
   * @param a An IPoint3d containing the cartesian coordinates of the initial
   *          limit of integration.
   * @param b An IPoint3d containing the cartesian coordinates of the final
   *          limit of integration.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   */
  public abstract IVector getIntegratedShapeFunction(IPoint3d a, IPoint3d b, IMatrix cN);

  /**
   * Returns the integrated shape function multiplied by x for this type of
   * Shape, evaluated for the specified length and limits of integration.
   * 
   * @return The integrated shape function multiplied by x for this type of
   *         Shape, evaluated for the specified length and limits of
   *         integration.
   * @param a An IPoint3d containing the cartesian coordinates of the initial
   *          limit of integration.
   * @param b An IPoint3d containing the cartesian coordinates of the final
   *          limit of integration.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   */
  public abstract IVector getIntegratedShapeFunctionTimesX(IPoint3d a, IPoint3d b, IMatrix cN);

}
