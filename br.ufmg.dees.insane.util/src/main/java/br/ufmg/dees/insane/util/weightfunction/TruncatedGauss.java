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

/**
 * A class representing a Gauss weight function for use with the Moving Least
 * Squares in Mesh Free methods.
 * 
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified August 2011
 */
public class TruncatedGauss extends WeightFunction implements java.io.Serializable {

  private static final long serialVersionUID = 1L;
  private static final double ALPHA = 1.0 / 3.0;

  /**
   * Constructor.
   */
  public TruncatedGauss() {
    setBeta(ALPHA);
  }

  /**
   * Constructor.
   * 
   * @param betaR
   *          ray
   */
  public TruncatedGauss(double betaR) {
    if (betaR != 0) {
      this.setBeta(betaR);
    } else {
      this.setBeta(ALPHA);
    }
  }

  /** {@inheritDoc} */
  @Override
  public double getValue(double r) {
    if (r >= 1.0) {
      return 0;
    } else {
      double a = Math.exp(-Math.pow(r / getBeta(), 2));
      double b = Math.exp(-Math.pow(1.0 / getBeta(), 2));
      return ((a - b) / (1.0 - b));
    }
  }

  /** {@inheritDoc} */
  @Override
  public double getFirstDerivativeValue(double r) {
    if (r >= 1.0) {
      return 0;
    } else {
      double a = Math.exp(-Math.pow(r / getBeta(), 2));
      double b = Math.exp(-Math.pow(1.0 / getBeta(), 2));
      return (-2.0 * r * a / (getBeta() * getBeta() * (1.0 - b)));
    }
  }
}
