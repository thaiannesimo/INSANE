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
 * A class representing a set of one-dimensional polynomial 
 * basis functions.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class Polynomial1D extends PolynomialBasisFunctions {

  @Override
  protected int computeNumberOfBasisFunctions(int order) {
    return order + 1;
  }

  @Override
  protected int computePolynomialOrder(int nBasisFunctions) {
    return nBasisFunctions - 1;
  }

  @Override
  public IVector getBasisFunctions(IPoint3d point) {
    
    //Initialization of the vector of basis functions
    IVector f = new IVector(this.getnBasisFunctions());
    
    //Coordinate of the point
    double x = point.getX();
    
    //Setting the vector
    for (int i = 0; i < this.getnBasisFunctions(); i++) {
      f.setElement(i, Math.pow(x, i));
    }
    
    return f;
  }

  @Override
  public IMatrix getDerivedBasisFunctions(IPoint3d point) {
    
    //Setting the matrix of basis functions first derivatives
    IMatrix df = new IMatrix(this.getnBasisFunctions(), 1);
    
    //Coordinate of the point
    double x = point.getX();
    
    //Setting the matrix, starting from the second line
    for (int i = 1; i < this.getnBasisFunctions(); i++) {
      df.setElement(i, 0, i * Math.pow(x, (i - 1)));
    }
    
    return df;
    
  }

}
