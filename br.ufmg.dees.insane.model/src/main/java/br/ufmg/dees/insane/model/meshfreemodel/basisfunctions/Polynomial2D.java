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
 * A class representing a set of two-dimensional polynomial basis functions.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class Polynomial2D extends PolynomialBasisFunctions {

  @Override
  public IVector getBasisFunctions(IPoint3d point) {

    //Initialization of the vector of basis functions
    IVector f = new IVector(this.getnBasisFunctions());

    //The coordinates of the point
    double x = point.getX();
    double y = point.getY();

    //The number of monomials, given by order +1
    int nM = this.getOrder() + 1;

    /*
     * Setting the vector. The basis functions are ordered as:
     * 1, x, x², x³, ..., y, xy, x²y, x³y, ...
     */
    int k = 0;
    for (int i = 0; i < nM; i++) {
      for (int j = 0; j < nM; j++) {
        if ((i + j) <= this.getOrder()) {
          f.setElement(k, Math.pow(x, j) * Math.pow(y, i));
          k++;
        }
      }
    }
    return f;
  }

  @Override
  public IMatrix getDerivedBasisFunctions(IPoint3d point) {

    //Initialization of the first derivatives matrix
    IMatrix df = new IMatrix(this.getnBasisFunctions(), 2);
    
    //The coordinates of the point
    double x = point.getX();
    double y = point.getY();

    //The number of monomials, given by order +1
    int nM = this.getOrder() + 1;

    /*
     * Setting the matrix of basis functions first derivatives. The components are 
     * ordered as:
     * 0      0
     * 1      0 
     * 2x     0 
     * 3x²    0
     * .      .
     * .      .
     * .      .
     * 0      1
     * y      x
     * 2xy    x²
     * 3x²y   x³
     */
    
    // dp/dx
    int k = 0;
    for (int i = 0; i < nM; i++) {
      for (int j = 0; j < nM; j++) {
        if ((i + j) <= this.getOrder()) {
          if (j == 0) {
            df.setElement(k, 0, 0.0);
          } else {
            df.setElement(k, 0, (j * Math.pow(x, (j - 1))) * Math.pow(y, i));
          }
          k++;
        }
      }
    }

    // dp/dy
    k = 0;
    for (int i = 0; i < nM; i++) {
      for (int j = 0; j < nM; j++) {
        if ((i + j) <= this.getOrder()) {
          if (i == 0) {
            df.setElement(k, 1, 0.0);
          } else {
            df.setElement(k, 1, Math.pow(x, j) * (i * Math.pow(y, (i - 1))));
          }
          k++;
        }
      }
    }
    
    return df;
  }

  @Override
  protected int computeNumberOfBasisFunctions(int order) {
    return (int) (0.5 * (order + 1) * (order + 2));
  }

  @Override
  protected int computePolynomialOrder(int nBasisFunctions) {

    //The number of basis functions
    int nB = this.getnBasisFunctions();

    //The polynomial order
    int p;

    /*
     * Setting the polynomial order. Only a number of 1, 3 and 6 basis 
     * functions is accounted for. Three basis functions should correspond 
     * to a PIM method with T3 selection scheme, while 6 basis functions 
     * should refer to a T6 selection scheme.
     */
    switch (nB) {
    case 1:
      p = 0;
      break;
    case 3:
      p = 1;
      break;
    case 6:
      p = 2;
      break;
    default:
      throw new UnsupportedOperationException("Operation not supported");
    }
    return p;
  }




}
