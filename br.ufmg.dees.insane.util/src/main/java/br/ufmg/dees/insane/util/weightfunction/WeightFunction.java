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

package br.ufmg.dees.insane.util.weightfunction;

import java.io.Serializable;

/**
 * A class representing a weight function for use with the Moving Least Squares
 * in Mesh Free methods.
 * 
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified May 2008
 */
public abstract class WeightFunction implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The label of this function. */
  private String label;

  /**
   * Gets the label of this function.
   * 
   * @return the label of this function
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of this function.
   * 
   * @param aux
   *          the set label.
   */
  public void setLabel(String aux) {
    label = aux;
  }

  /** The scaling parameter of this weight function. */
  private double alpha = 1.0;

  /**
   * Gets alpha, the scaling parameter.
   * 
   * @return alpha the scaling parameter.
   */

  public double getAlpha() {
    return alpha;
  }

  /**
   * Sets alpha, the scaling parameter.
   * 
   * @param alpha
   *          the scaling parameter.
   */

  public void setAlpha(double alpha) {
    this.alpha = alpha;
  }

  /** The scaling parameter of this weight function. */
  private double beta = 1.0;

  /**
   * Gets alpha, the shape parameter.
   * 
   * @return alpha the shape parameter.
   */

  public double getBeta() {
    return beta;
  }

  /**
   * Sets beta, the shape parameter.
   * 
   * @param betaR
   *          the ray parameter.
   */

  public void setBeta(double betaR) {
    this.beta = betaR;
  }

  /**
   * Calculates the weight function value at the given point r.
   * 
   * @param r
   *          r=abs(x-xI)/ds, where ds = alpha * dmax.
   * @return the value w(r)
   */
  public abstract double getValue(double r);

  /**
   * Calculates the first derivative at the given point r.
   * 
   * @param r
   *          r=abs(x-xI)/ds, where ds = alpha * dmax.
   * @return the value of dwdr(r)
   */
  public abstract double getFirstDerivativeValue(double r);
}
