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
 * A class representing a Modified Quartic Spline weight function for use with
 * the Moving Least Squares in Mesh Free methods.
 * 
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified June 2012
 */

public class ModifiedQuarticSpline extends WeightFunction implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public double getValue(double r) {
    if (r < 1.0) {
      return (2.0 / 3.0 - 9.0 / 2.0 * Math.pow(r, 2) + 19.0 / 3.0 * Math.pow(r, 3)
          - 5.0 / 2.0 * Math.pow(r, 4));
    } else {
      return 0.0;
    }
  }

  /** {@inheritDoc} */
  @Override
  public double getFirstDerivativeValue(double r) {
    if (r < 1.0) {
      return (-9.0 * r + 19.0 * Math.pow(r, 2) - 10.0 * Math.pow(r, 3));
    } else {
      return 0.0;
    }
  }

}
