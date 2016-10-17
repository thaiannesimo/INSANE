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

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a tensorial polynomial basis function in 2D space.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since May 2008, last modified December 2011
 *
 */

public class LegendreSerendipity2d extends Polynomial {

  /**
   * Constructor for a polynomial in 2D space.
   * 
   * @param order The polynomial's order (1=linear, 2=quadratic, ...)
   */
  public LegendreSerendipity2d(int order) {
    setDegree(order);
    setNumberOfMonomials();
    // setNumberOfBasisFunctions(getNumberOfMonomials() *
    // getNumberOfMonomials());
    setNumberOfBasisFunctions(getNumberOfMonomials() * (getNumberOfMonomials() + 1) / 2);
    System.out.println(" *** Polynomial basis: Legendre Serendipity 2D degree = " + order + " # of basis functions = "
        + getNumberOfBasisFunctions());
  }

  /** {@inheritDoc} */
  public IVector computeBasis(IPoint3d xq) {
    int m = getNumberOfBasisFunctions();
    // int nm = getNumberOfMonomials();
    // int n = getDegree();
    double x = xq.getX();
    double y = xq.getY();
    IVector p = new IVector(m);

    if (getDegree() == 1) {
      p.setElement(0, 1.0);
      p.setElement(1, x);
      p.setElement(2, y);
    } else if (getDegree() == 2) {
      double a = (3 * x * x - 1) / 2;
      double b = (3 * y * y - 1) / 2;
      p.setElement(0, 1.0);
      p.setElement(1, x);
      p.setElement(2, a);
      p.setElement(3, y);
      p.setElement(4, x * y);
      p.setElement(5, b);
    }

    // System.out.println("Lagrange 2D order = " + getDegree());
    // for (int i = 0; i < getNumberOfBasisFunctions(); i++) {
    // System.out.println("[" + k + "] = x^" + j + " . y^" + i);
    // }

    return p;
  }

  /** {@inheritDoc} */
  public IMatrix computeBasisFirstDerivative(IPoint3d xq) {
    int m = getNumberOfBasisFunctions();
    // int nm = getNumberOfMonomials();
    // int n = getDegree();
    double x = xq.getX();
    double y = xq.getY();
    IMatrix dp = new IMatrix(m, 2);

    // System.out.println("Lagrange 2D order = " + getDegree() + " (dp/dx)");
    // dp/dx
    if (getDegree() == 1) {
      dp.setElement(0, 0, 0.0);
      dp.setElement(1, 0, 1.0);
      dp.setElement(2, 0, 0.0);
    } else if (getDegree() == 2) {
      double a = 3 * x;
      double b = 0;
      dp.setElement(0, 0, 0.0);
      dp.setElement(1, 0, 1.0);
      dp.setElement(2, 0, a);
      dp.setElement(3, 0, 0);
      dp.setElement(4, 0, y);
      dp.setElement(5, 0, b);
    }

    // System.out.println("Lagrange 2D order = " + getDegree() + " (dp/dy)");
    // dp/dy
    if (getDegree() == 1) {
      dp.setElement(0, 1, 0.0);
      dp.setElement(1, 1, 0.0);
      dp.setElement(2, 1, 1.0);
    } else if (getDegree() == 2) {
      double a = 0;
      double b = 3 * y;
      dp.setElement(0, 1, 0.0);
      dp.setElement(1, 1, 0.0);
      dp.setElement(2, 1, a);
      dp.setElement(3, 1, 1.0);
      dp.setElement(4, 1, x);
      dp.setElement(5, 1, b);
    }

    return dp;
  }

}
