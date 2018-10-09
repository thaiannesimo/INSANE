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

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a shape in cartesian coordinates.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2003, last modified August 2007
 */
public abstract class NaturalCoordsShape extends Shape {

  /**
   * Returns the natural coordinates of the points to exact integration of this shape function times itself.
   * @return The matrix with the natural coordinates per column.
   */
  public abstract IMatrix getIntegrationPointsNaturalCoords();

  /**
   * Returns the natural coordinates of the points to exact integration of this shape function times itself (allowing a
   * different number of integration order).
   * @param integrationOrder order of integration
   * @return The matrix with the natural coordinates per column.
   */
  public abstract IMatrix getIntegrationPointsNaturalCoords(int integrationOrder);

  /**
   * Returns the weights of the points to exact integration of this shape function times itself.
   * @return The vector with the weights per column.
   */
  public abstract IVector getIntegrationPointsWeights();

  /**
   * Returns the weights of the points to exact integration of this shape function times itself (allowing a different
   * number of integration order).
   * @param integrationOrder order of integration
   * @return The vector with the weights per column.
   */
  public abstract IVector getIntegrationPointsWeights(int integrationOrder);
  
  
  /**
   * Returns the maximum degree of the interpolating polynomials.
   * @return The maximum degree of the interpolating polynomials.
   */
  public abstract int getMaxPolynomialOrder();

}