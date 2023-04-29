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

import br.ufmg.dees.insane.geometry.geometrictransformations.GeneralTransform;
import br.ufmg.dees.insane.geometry.geometrictransformations.GeoTransform;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;

/**
 * A class representing the state of the model.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since April 2005
 */
public class GeometricTransformation implements Serializable {

  private static final long serialVersionUID = 1L;
  private GeoTransform transformations;
  private final IMatrix matrix;

  /**
   * The class constructor.
   */
  public GeometricTransformation() {
    transformations = new GeneralTransform();
    this.matrix = new IMatrix(4, 4);
    this.matrix.setIdentity();
  }

  /**
   * Adds transformation.
   * 
   * @param transform transform
   */
  public void addTransformation(GeoTransform transform) {
    matrix.mul(transform.getMatrix());
  }

  /**
   * Clears transformation.
   */
  public void clearTransformation() {
    this.matrix.setIdentity();
  }

  /**
   * Gets matrix.
   * 
   * @return matrix
   */
  public IMatrix getMatrix() {
    return matrix;
  }

  /**
   * Gets inverse matrix.
   * 
   * @return inverse matrix
   */
  public IMatrix getInverseMatrix() {
    return matrix.inverse();
  }

  /**
   * Get transformations.
   * 
   * @return transformations
   */
  public GeoTransform getTransformations() {
    return transformations;
  }

  /**
   * Sets transformations.
   * 
   * @param transformations transformations
   */
  public void setTransformations(GeoTransform transformations) {
    this.transformations = transformations;
  }

}
