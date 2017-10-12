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

package br.ufmg.dees.insane.geometry.geometrictransformations;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;

/**
 * This class is used to apply a geometric transformation over the elements.
 * 
 * @author Samuel Penna, Roque Pitangueira.
 * @since august 2005
 */
public class GeneralTransform extends GeoTransform implements Serializable {

  private static final long serialVersionUID = 1L;
  private IMatrix matrix;

  /**
   * The Constructor method for this class.
   */
  public GeneralTransform() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param matrix The transformation matrix
   */
  public GeneralTransform(IMatrix matrix) {
    this.matrix = matrix;
  }

  /**
   * The method return the getMatrix.
   * 
   * @return the matrix
   */
  public IMatrix getMatrix() {
    return matrix;
  }

  /**
   * The method sets the IMatrix.
   * 
   * @param matrix the matrix to set
   */
  public void setMatrix(IMatrix matrix) {
    this.matrix = matrix;
  }

} // end of this class
