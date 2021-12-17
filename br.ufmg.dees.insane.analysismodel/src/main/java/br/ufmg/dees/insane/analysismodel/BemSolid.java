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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A abstract class for BemSolid analysis models.
 * @author Filipe Emanuel.
 * @since December 2012.
 */
public abstract class BemSolid extends BemAnalysisModel {

  private static final long serialVersionUID = 1L;

  @Override
  public int getDominion() {
    return 3;
  }

  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {

    switch (dl.getNumRow()) {

      case 1:

        if (cN.getNumRow() == 1) {

          return 1.0;

        } else {

          IMatrix jacobian1D = new IMatrix(dl.getNumRow(), cN.getNumCol());
          jacobian1D.mul(dl, cN);
          double j = 0;
          for (int i = 0; i < jacobian1D.getNumCol(); i++) {
            j += jacobian1D.getElement(0, i) * jacobian1D.getElement(0, i);
          }
          return Math.sqrt(j);

        }

      case 2:

        IMatrix tangentVectors = dl.mul2(cN);
        IVector vNormal = new IVector(3);
        IVector tg1 = new IVector(3);
        tangentVectors.getRow(0, tg1);
        IVector tg2 = new IVector(3);
        tangentVectors.getRow(1, tg2);
        vNormal.cross(tg1, tg2);
        return vNormal.norm();

      case 3:

        IMatrix jacobian3D = dl.mul2(cN);
        double detJ = jacobian3D.determinantLu();
        return detJ;

      default:
        throw new UnsupportedOperationException("Operation not supported");

    }

  }
  
  
  /**
   * From AnalysisModel.java: Get the mGrad matrix which represents a gradient vector v.
   * @param v An IVector: the gradient of an scalar function.
   * @return The mGrad matrix.
   */
  @Override
  public IMatrix getGradientVectorAsMatrix(IVector v) {

    double v1 = v.getElement(0);
    double v2 = v.getElement(1);
    double v3 = v.getElement(2);
    
    IMatrix mSymGrad = new IMatrix(6, 3);  
    mSymGrad.setZero();
    
    mSymGrad.setElement(0, 0, v1);
    mSymGrad.setElement(1, 1, v2);
    mSymGrad.setElement(2, 2, v3);
    mSymGrad.setElement(3, 0, v2);
    mSymGrad.setElement(3, 1, v1);
    mSymGrad.setElement(4, 0, v3);
    mSymGrad.setElement(4, 2, v1);
    mSymGrad.setElement(5, 1, v3);
    mSymGrad.setElement(5, 2, v2);
   
    return mSymGrad;

  }
  
  @Override
  public IMatrix getSymmetricPartOfAGradientVectorAsMatrix(IVector v) {

    double v1 = v.getElement(0);
    double v2 = v.getElement(1);
    double v3 = v.getElement(2);

    IMatrix mSymGrad = new IMatrix(6, 3);
    
    mSymGrad.setElement(0, 0, v1);
    mSymGrad.setElement(1, 1, v2);
    mSymGrad.setElement(2, 2, v3);
    mSymGrad.setElement(3, 0, 0.5 * v2);
    mSymGrad.setElement(3, 1, 0.5 * v1);    
    mSymGrad.setElement(4, 0, 0.5 * v3);
    mSymGrad.setElement(4, 2, 0.5 * v1);
    mSymGrad.setElement(5, 1, 0.5 * v3);
    mSymGrad.setElement(5, 2, 0.5 * v2);
    
    return mSymGrad;

  }
    
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(6);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(2, 2));
    vec.setElement(3, a.getElement(0, 1));
    vec.setElement(4, a.getElement(0, 2));
    vec.setElement(5, a.getElement(1, 2));
    return vec;
  }

  @Override
  public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(3));
    tensor.setElement(0, 2, a.getElement(4));
    tensor.setElement(1, 0, a.getElement(3));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 2, a.getElement(5));
    tensor.setElement(2, 0, a.getElement(4));
    tensor.setElement(2, 1, a.getElement(5));
    tensor.setElement(2, 2, a.getElement(2));
    return tensor;
  }
  
  
  @Override
  public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
    // same of getActiveInternalVariableTensor. IMatrix b is not used here, but for plane stress
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(3) / 2.0);
    tensor.setElement(0, 2, a.getElement(4) / 2.0);
    tensor.setElement(1, 0, a.getElement(3) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 2, a.getElement(5) / 2.0);
    tensor.setElement(2, 0, a.getElement(4) / 2.0);
    tensor.setElement(2, 1, a.getElement(5) / 2.0);
    tensor.setElement(2, 2, a.getElement(2));
//    tensor.setElement(0, 0, a.getElement(0));  //tentativa 15dez21
//    tensor.setElement(0, 1, a.getElement(3));
//    tensor.setElement(0, 2, a.getElement(4));
//    tensor.setElement(1, 0, a.getElement(3));
//    tensor.setElement(1, 1, a.getElement(1));
//    tensor.setElement(1, 2, a.getElement(5));
//    tensor.setElement(2, 0, a.getElement(4));
//    tensor.setElement(2, 1, a.getElement(5));
//    tensor.setElement(2, 2, a.getElement(2));
    return tensor;
  }
  
  
    
}