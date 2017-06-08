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

package br.ufmg.dees.insane.model.meshfreemodel.basisfunctions;


/**
 * A class representing a set of polynomial basis functions.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public abstract class PolynomialBasisFunctions extends BasisFunctions {
  
  /**
   * The maximum order of this polynomial basis. 
   */
  private int order;
  
  /**
   * The number of elements that compose the set of functions.
   */
  private int nBasisFunctions;

  /**
   * Returns the maximum order of the polynomial terms of this basis.
   * @return the maximum order of the polynomial terms of this basis
   */
  public int getOrder() {
    return order;
  }

  /**
   * Set the maximum order of the polynomial terms of this basis.
   * @param order the maximum order of the polynomial terms to set
   */
  public void setOrder(int order) {
    this.order = order;
    this.nBasisFunctions = this.computeNumberOfBasisFunctions(order);
  }

  /**
   * Returns the number of basis functions.
   * @return the the number of basis functions
   */
  public int getnBasisFunctions() {
    return nBasisFunctions;
  }

  /**
   * Set the number of basis functions.
   * @param nBasisFunctions the number of basis functions to set
   */
  public void setnBasisFunctions(int nBasisFunctions) {
    this.nBasisFunctions = nBasisFunctions;
    this.order = this.computePolynomialOrder(nBasisFunctions);
  }
  
  /**
   * Compute the number of basis functions for the informed polynomial 
   * order.
   * @param order the polynomial order
   * @return the computed number of basis functions
   */
  protected abstract int computeNumberOfBasisFunctions(int order);
  
  /**
   * Compute the polynomial order for the informed number of 
   * basis functions. Only a number of basis functions such that 
   * the polynomial order is complete is accepted.
   * @param nBasisFunctions the number of basis functions
   * @return the computer order
   */
  protected abstract int computePolynomialOrder(int nBasisFunctions);



}
