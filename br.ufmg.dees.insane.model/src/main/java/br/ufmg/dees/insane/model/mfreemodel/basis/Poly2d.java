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
 * A class representing a polynomial basis function in 2D space.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since May 2008, last modified June 2008
 *
 */

public class Poly2d extends Polynomial {

  /**
   * Constructor for a polynomial in 2D space.
   * 
   * @param order The polynomial's order (1=linear, 2=quadratic, ...)
   */
  public Poly2d(int order) {
    setDegree(order);
    setNumberOfMonomials();
    setNumberOfBasisFunctions(getNumberOfMonomials() * (getNumberOfMonomials() + 1) / 2);
    System.out.println(" *** Polynomial basis: Polynomial 2D degree = " + order + " # of basis functions = "
        + getNumberOfBasisFunctions());
  }

  @Override
  public IVector computeBasis(IPoint3d xq) {
    int m = getNumberOfBasisFunctions();
    int nm = getNumberOfMonomials();
    int n = getDegree();
    double x = xq.getX();
    double y = xq.getY();
    IVector p = new IVector(m);

    int k = 0;
    for (int i = 0; i < nm; i++) {
      for (int j = 0; j < nm; j++) {
        if ((i + j) <= n) {
          p.setElement(k, Math.pow(x, j) * Math.pow(y, i));
        //  System.out.println("[" + k + "] = x^" + j + " . y^" + i);
          k++;
        }
      }
    }

    // if (getDegree() == 1) {
    // p.setElement(0, 1);
    // p.setElement(1, x);
    // p.setElement(2, y);
    // } else if (getDegree() == 2) {
    // p.setElement(0, 1);
    // p.setElement(1, x);
    // p.setElement(2, x * x);
    // p.setElement(3, y);
    // p.setElement(4, x * y);
    // p.setElement(5, y * y);
    // }

    return p;
  }

  @Override
  public IMatrix computeBasisFirstDerivative(IPoint3d xq) {
    int m = getNumberOfBasisFunctions();
    int nm = getNumberOfMonomials();
    int n = getDegree();
    double x = xq.getX();
    double y = xq.getY();
    IMatrix dp = new IMatrix(m, 2);

    // dp/dx
    int k = 0;
    for (int i = 0; i < nm; i++) {
      for (int j = 0; j < nm; j++) {
        if ((i + j) <= n) {
          // if ((x == 0) && (j == 0)) {
          if (j == 0) {
            dp.setElement(k, 0, 0.0);
          } else {
            dp.setElement(k, 0, (j * Math.pow(x, (j - 1))) * Math.pow(y, i));
          }
          k++;
        }
      }
    }

    // dp/dy
    k = 0;
    for (int i = 0; i < nm; i++) {
      for (int j = 0; j < nm; j++) {
        if ((i + j) <= n) {
          // if ((y == 0) && (i == 0)) {
          if (i == 0) {
            dp.setElement(k, 1, 0.0);
          } else {
            dp.setElement(k, 1, Math.pow(x, j) * (i * Math.pow(y, (i - 1))));
          }
          k++;
        }
      }
    }

    // // dp/dx
    // if (getDegree() == 1) {
    // dp.setElement(0, 0, 0);
    // dp.setElement(1, 0, 1);
    // dp.setElement(2, 0, 0);
    // } else if (getDegree() == 2) {
    // dp.setElement(0, 0, 0);
    // dp.setElement(1, 0, 1);
    // dp.setElement(2, 0, 2 * x);
    // dp.setElement(3, 0, 0);
    // dp.setElement(4, 0, y);
    // dp.setElement(5, 0, 0);
    // }
    //
    // // dp/dy
    // if (getDegree() == 1) {
    // dp.setElement(0, 1, 0);
    // dp.setElement(1, 1, 0);
    // dp.setElement(2, 1, 1);
    // } else if (getDegree() == 2) {
    // dp.setElement(0, 1, 0);
    // dp.setElement(1, 1, 0);
    // dp.setElement(2, 1, 0);
    // dp.setElement(3, 1, 1);
    // dp.setElement(4, 1, x);
    // dp.setElement(5, 1, 2 * y);
    // }

    return dp;
  }

}
