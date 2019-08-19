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

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a set of three-dimensional polynomial basis functions.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class Polynomial3D extends PolynomialBasisFunctions {

  @Override
  protected int computeNumberOfBasisFunctions(int order) {
    return (order + 1) * (order + 2) * (order + 3) / 6;
  }

  @Override
  protected int computePolynomialOrder(int nBasisFunctions) {

    //The number of basis functions
    int nB = this.getnBasisFunctions();

    //The polynomial order
    int p;

    //Setting the polynomial order
    //TODO
    switch (nB) {
    case 4:
      p = 1;
      break;
    default:
      throw new UnsupportedOperationException("Operation not supported");
    }

    return p;

  }

  @Override
  public IVector getBasisFunctions(IPoint3d point) {

    //Initialization of the vector of basis functions
    IVector f = new IVector(this.getnBasisFunctions());

    //The coordinates of the point
    double x = point.getX();
    double y = point.getY();
    double z = point.getZ();

    //The number of monomials, given by order +1
    int nM = this.getOrder() + 1;

    //Setting the vector
    int l = 0;
    for (int i = 0; i < nM; i++) {
      for (int j = 0; j < nM; j++) {
        for (int k = 0; k < nM; k++) {
          if ((i + j + k) <= this.getOrder()) {
            f.setElement(l, Math.pow(x, k) * Math.pow(y, j) * Math.pow(z, i));
            l++;
          }
        }
      }
    }

    return f;

  }

  @Override
  public IMatrix getDerivedBasisFunctions(IPoint3d point) {

    //Initialization of the vector of basis functions
    IMatrix df = new IMatrix(this.getnBasisFunctions(), 3);

    //The coordinates of the point
    double x = point.getX();
    double y = point.getY();
    double z = point.getZ();

    //The number of monomials, given by order +1
    int nM = this.getOrder() + 1;

    //Setting the vector
    // dp/dx
    int l = 0;
    for (int i = 0; i < nM; i++) {
      for (int j = 0; j < nM; j++) {
        for (int k = 0; k < nM; k++) {
          if ((i + j + k) <= this.getOrder()) {
            if (k == 0) {
              df.setElement(l, 0, 0.0);
            } else {
              df.setElement(l, 0, (k * Math.pow(x, (k - 1))) * Math.pow(y, j) * Math.pow(z, i));
            }
            l++;
          }
        }
      }
    }

    // dp/dy
    l = 0;
    for (int i = 0; i < nM; i++) {
      for (int j = 0; j < nM; j++) {
        for (int k = 0; k < nM; k++) {
          if ((i + j + k) <= this.getOrder()) {
            if (j == 0) {
              df.setElement(l, 1, 0.0);
            } else {
              df.setElement(l, 1, Math.pow(x, k) * (j * Math.pow(y, (j - 1))) * Math.pow(z, i));
            }
            l++;
          }
        }
      }
    }

    // dp/dz
    l = 0;
    for (int i = 0; i < nM; i++) {
      for (int j = 0; j < nM; j++) {
        for (int k = 0; k < nM; k++) {
          if ((i + j + k) <= this.getOrder()) {
            if (i == 0) {
              df.setElement(l, 2, 0.0);
            } else {
              df.setElement(l, 2, Math.pow(x, k) * Math.pow(y, j) * (i * Math.pow(z, (i - 1))));
            }
            l++;
          }
        }
      }
    }

    return df;
  }

}
