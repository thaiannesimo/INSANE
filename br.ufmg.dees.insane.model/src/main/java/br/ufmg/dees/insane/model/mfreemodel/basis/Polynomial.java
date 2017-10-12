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

package br.ufmg.dees.insane.model.mfreemodel.basis;

/**
 * A class representing a polynomial basis function.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since May 2008, last modified June 2008
 *
 */

public abstract class Polynomial extends BasisFunction {

  /** The number of monomials for this shape. **/
  private int nm;

  /** The number of basis functions for this shape. **/
  private int nbf;

  /** The degree of the approximation for this shape. **/
  private int degree;

  /**
   * Get the degree of approximation for this shape.
   * 
   * @return The degree of the approximation.
   */
  public int getDegree() {
    return degree;
  }

  /**
   * Set the degree of the approximation for this shape. It also sets internal
   * parameters, such as the number of monomials (nm) corresponding to a 1D, and
   * the number of basis functions (nbf) for this shape.
   * 
   * @param order The order of the approximation (1=linear, 2=quadratic, ...)
   */
  public void setDegree(int order) {
    degree = order;
  }

  /**
   * Get the number of monomials for this shape.
   * 
   * @return Returns the number of monomials.
   */
  public int getNumberOfMonomials() {
    return nm;
  }

  /**
   * Set the number of monomials for this shape according to the degree of the
   * approximation.
   */
  public void setNumberOfMonomials() {
    nm = getDegree() + 1;
  }

  /**
   * Get the number of basis functions for this shape according to the degree of
   * approximation.
   * 
   * @return nbf The number of basis functions for this shape.
   */
  public int getNumberOfBasisFunctions() {
    return nbf;
  }

  /**
   * Set the number of basis functions for this shape according to the degree of
   * approximation.
   * 
   * @param n The number of basis functions to be set.
   */
  public void setNumberOfBasisFunctions(int n) {
    nbf = n;
  }

}
