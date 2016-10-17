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
 * A class representing a polynomial basis function in 3D space.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since May 2008, last modified June 2012
 *
 */

public class Poly3d extends Polynomial {

  /**
   * Constructor for a polynomial in 3D space.
   * 
   * @param order The polynomial's order (1=linear, 2=quadratic, ...)
   */
  public Poly3d(int order) {
    setDegree(order);
    setNumberOfMonomials();
    setNumberOfBasisFunctions((order + 1) * (order + 2) * (order + 3) / 6);
    System.out.println(" *** Polynomial basis: Polynomial 3D degree = " + order + " # of basis functions = "
        + getNumberOfBasisFunctions());
  }

  /** {@inheritDoc} */
  public IVector computeBasis(IPoint3d xq) {
    int m = getNumberOfBasisFunctions();
    int nm = getNumberOfMonomials();
    int n = getDegree();
    double x = xq.getX();
    double y = xq.getY();
    double z = xq.getZ();
    IVector p = new IVector(m);

    int l = 0;
    for (int i = 0; i < nm; i++) {
      for (int j = 0; j < nm; j++) {
        for (int k = 0; k < nm; k++) {
          if ((i + j + k) <= n) {
            p.setElement(l, Math.pow(x, k) * Math.pow(y, j) * Math.pow(z, i));
            l++;
          }
        }
      }
    }

    return p;
  }

  /** {@inheritDoc} */
  public IMatrix computeBasisFirstDerivative(IPoint3d xq) {
    int m = getNumberOfBasisFunctions();
    int nm = getNumberOfMonomials();
    int n = getDegree();
    double x = xq.getX();
    double y = xq.getY();
    double z = xq.getZ();
    IMatrix dp = new IMatrix(m, 3);

    // dp/dx
    int l = 0;
    for (int i = 0; i < nm; i++) {
      for (int j = 0; j < nm; j++) {
        for (int k = 0; k < nm; k++) {
          if ((i + j + k) <= n) {
            if (k == 0) {
              dp.setElement(l, 0, 0.0);
            } else {
              dp.setElement(l, 0, (k * Math.pow(x, (k - 1))) * Math.pow(y, j) * Math.pow(z, i));
            }
            l++;
          }
        }
      }
    }

    // dp/dy
    l = 0;
    for (int i = 0; i < nm; i++) {
      for (int j = 0; j < nm; j++) {
        for (int k = 0; k < nm; k++) {
          if ((i + j + k) <= n) {
            if (j == 0) {
              dp.setElement(l, 1, 0.0);
            } else {
              dp.setElement(l, 1, Math.pow(x, k) * (j * Math.pow(y, (j - 1))) * Math.pow(z, i));
            }
            l++;
          }
        }
      }
    }

    // dp/dz
    l = 0;
    for (int i = 0; i < nm; i++) {
      for (int j = 0; j < nm; j++) {
        for (int k = 0; k < nm; k++) {
          if ((i + j + k) <= n) {
            if (i == 0) {
              dp.setElement(l, 2, 0.0);
            } else {
              dp.setElement(l, 2, Math.pow(x, k) * Math.pow(y, j) * (i * Math.pow(z, (i - 1))));
            }
            l++;
          }
        }
      }
    }

    return dp;
  }

}
