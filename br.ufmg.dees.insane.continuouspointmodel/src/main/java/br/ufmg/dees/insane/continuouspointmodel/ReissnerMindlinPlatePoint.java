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

package br.ufmg.dees.insane.continuouspointmodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;

/**
 * A class representing an ReissnerMindlinPlatePoint analysis model.
 * 
 * @author Samir Silva, Samuel Penna, Roque Pitangueira
 * @since 19/09/2006, last modified may 2013
 */
public class ReissnerMindlinPlatePoint extends ContinuousPointModel implements Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix l = new IMatrix(5, 5);
    l.setElement(0, 0, c.getElement(2, 0));
    l.setElement(1, 1, c.getElement(2, 0));
    l.setElement(2, 2, c.getElement(2, 0));
    l.setElement(3, 3, 1);
    l.setElement(4, 4, 1);
    return l;
  }

  @Override
  public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
    return e;
  }

  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix c = new IMatrix(5, 5);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);

    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

    c.setElement(0, 0, 1.0 / ex);
    c.setElement(0, 1, -vyx / ey);
    c.setElement(1, 0, -vxy / ex);
    c.setElement(1, 1, 1.0 / ey);
    c.setElement(2, 2, 1.0 / gxy);

    c.setElement(3, 3, (6 / (gxz * 5)));
    c.setElement(4, 4, (6 / (gyz * 5)));

    return c;
  }

  @Override
  public IMatrix getDualInternalVariableOperator(IMatrix e) {
    IMatrix d = new IMatrix(5, 5);
    double ex = e.getElement(0, 0);
    double ey = e.getElement(1, 1);
    double vxy = e.getElement(0, 1);
    double vyx = e.getElement(1, 0);
    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);
    double k = (1 / (1 - (vxy * vyx)));

    d.setElement(0, 0, (k * ex));
    d.setElement(0, 1, (k * vxy * ex));
    d.setElement(1, 0, (k * vyx * ex));
    d.setElement(1, 1, (k * ey));
    d.setElement(2, 2, (k * (1 - (vyx * vxy)) * gxy));

    d.setElement(3, 3, (5 * gxz / 6));
    d.setElement(4, 4, (5 * gyz / 6));
    return (d);
  }
  
  @Override
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    Tensor s = new Tensor(4);

    double ex = e.getElement(0, 0);
    double ey = e.getElement(1, 1);
    double vxy = e.getElement(0, 1);
    double vyx = e.getElement(1, 0);
    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);
    double k = (1 / (1 - (vxy * vyx)));

    s.setElement(0, 0, k * ex);
    s.setElement(1, 1, k * vxy * ex);
    s.setElement(3, 3, k * vyx * ey);
    s.setElement(4, 4, k * ey);
    s.setElement(0, 4, (k * (1.0 - (vxy * vyx)) * gxy));
    s.setElement(1, 3, (k * (1.0 - (vxy * vyx)) * gxy));
    s.setElement(4, 0, (k * (1.0 - (vxy * vyx)) * gxy));
    s.setElement(3, 1, (k * (1.0 - (vxy * vyx)) * gxy));
    s.setElement(0, 8, (5 * gxz / 6));
    s.setElement(2, 6, (5 * gxz / 6));
    s.setElement(6, 2, (5 * gxz / 6));
    s.setElement(8, 0, (5 * gxz / 6));
    s.setElement(4, 8, (5 * gyz / 6));
    s.setElement(5, 7, (5 * gyz / 6));
    s.setElement(7, 5, (5 * gyz / 6));
    s.setElement(8, 4, (5 * gyz / 6));
    return s; 
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 5;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 5;
  }

  @Override
  public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
    return toTensor(a);
  }

  @Override
  public String[] getInternalVariablesLabels() {
    // EPSILONxx, EPSILONyy, EPSILONxy, GAMAxz, GAMAyz
    String[] dLabels = { "εxx", "εyy", "εxy", "γxz", "γyz" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx, SIGMAyy, TAUxy, TAUxz, TAUyz
    String[] dLabels = { "σxx", "σyy", "τxy", "τxz", "τyz" };
    return dLabels;
  }

  @Override
  public IVector expandVector(IVector a) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(2));
    vector.setElement(3, a.getElement(3));
    vector.setElement(4, a.getElement(4));
    return vector;
  }

  @Override
  public IMatrix toTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(0, 2, a.getElement(3));
    tensor.setElement(1, 0, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 2, a.getElement(4));
    tensor.setElement(2, 0, a.getElement(3));
    tensor.setElement(2, 1, a.getElement(4));
    return tensor;
  }

  @Override
  public IVector reducedVector(IVector a) {
    IVector vector = new IVector(5);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(2));
    vector.setElement(3, a.getElement(3));
    vector.setElement(4, a.getElement(4));
    return vector;
  }

  @Override
  public IVector toVector(IMatrix a) {
    IVector vector = new IVector(5);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(2, a.getElement(0, 1));
    vector.setElement(3, a.getElement(0, 2));
    vector.setElement(4, a.getElement(1, 2));
    return vector;
  }

  @Override
  public String getLabel() {
    return "ReissnerMindlinPlatePoint";
  }

  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2) / 2.0);
    tensor.setElement(0, 2, a.getElement(3) / 2.0);
    tensor.setElement(2, 0, a.getElement(3) / 2.0);
    tensor.setElement(1, 2, a.getElement(4) / 2.0);
    tensor.setElement(2, 1, a.getElement(4) / 2.0);
    return tensor;
  }
  
  @Override
  public IMatrix getActiveGradDeformationTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, 1.0 + a.getElement(0));
    tensor.setElement(0, 1, a.getElement(1));
    tensor.setElement(0, 2, a.getElement(6));
    tensor.setElement(1, 0, a.getElement(2));
    tensor.setElement(1, 1, 1.0 + a.getElement(3));
    tensor.setElement(1, 2, a.getElement(7));
    tensor.setElement(2, 0, a.getElement(4));
    tensor.setElement(2, 1, a.getElement(5));
    tensor.setElement(2, 2, 1.0 + a.getElement(5));
    return tensor;
  }

  @Override
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

    // [ l1 m1 n1 ] eigenvector 1
    // eigenVectors = [ l2 m2 n2 ] eigenvector 2
    // [ l3 m3 n3 ] eigenvector 3

    // [ l1*l1 m1*m1 l1*m1 0 0 ]
    // transfomation = [ l2*l2 m2*m2 l2*m2 0 0 ]
    // [ 2*l1*l2 2*m1*m2 l1*m2+l2*m1 0 0 ]
    // [ 0 0 0 1 0 ]
    // [ 0 0 0 0 1 ]

    IMatrix te = new IMatrix(5, 5);
    te.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
    te.setElement(0, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
    te.setElement(0, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));

    te.setElement(1, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
    te.setElement(1, 1, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
    te.setElement(1, 2, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));

    te.setElement(2, 0, 2.0 * eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
    te.setElement(2, 1, 2.0 * eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
    te.setElement(2, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1)
        + eigenVectors.getElement(1, 0) * eigenVectors.getElement(0, 1));

    te.setElement(3, 3, 1.0);
    te.setElement(4, 4, 1.0);

    return te;
  }

  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix s = new IMatrix(5, 5);

    s.setElement(0, 0, tensor.getElement(0, 0));
    s.setElement(0, 1, tensor.getElement(1, 1));
    s.setElement(0, 2, tensor.getElement(0, 1));
    s.setElement(0, 3, tensor.getElement(0, 2));
    s.setElement(0, 4, tensor.getElement(1, 2));

    s.setElement(1, 0, tensor.getElement(3, 3));
    s.setElement(1, 1, tensor.getElement(4, 4));
    s.setElement(1, 2, tensor.getElement(3, 4));
    s.setElement(1, 3, tensor.getElement(3, 5));
    s.setElement(1, 4, tensor.getElement(4, 5));

    s.setElement(2, 0, tensor.getElement(0, 3));
    s.setElement(2, 1, tensor.getElement(1, 4));
    s.setElement(2, 2, tensor.getElement(0, 4));
    s.setElement(2, 3, tensor.getElement(0, 5));
    s.setElement(2, 4, tensor.getElement(1, 5));

    s.setElement(3, 0, tensor.getElement(0, 6));
    s.setElement(3, 1, tensor.getElement(1, 7));
    s.setElement(3, 2, tensor.getElement(0, 7));
    s.setElement(3, 3, tensor.getElement(0, 8));
    s.setElement(3, 4, tensor.getElement(1, 8));

    s.setElement(4, 0, tensor.getElement(3, 6));
    s.setElement(4, 1, tensor.getElement(4, 7));
    s.setElement(4, 2, tensor.getElement(3, 7));
    s.setElement(4, 3, tensor.getElement(3, 8));
    s.setElement(4, 4, tensor.getElement(4, 8));

    return s;
  }

}
