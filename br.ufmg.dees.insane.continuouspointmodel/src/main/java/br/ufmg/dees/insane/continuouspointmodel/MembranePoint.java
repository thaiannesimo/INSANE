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
 * @author Samuel Penna, Roque Pitangueira
 * @since 13/05/2013
 */
public class MembranePoint extends ContinuousPointModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a KirchhoffPlate AnalysisModel.
   */
  public MembranePoint() {

  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix l = new IMatrix(3, 3);
    l.setElement(0, 0, 1.0);
    l.setElement(1, 1, 1.0);
    l.setElement(2, 2, 1.0);
    return l;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix c = new IMatrix(3, 3);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);

    double gxy = e.getElement(3, 3);

    c.setElement(0, 0, 1.0 / ex);
    c.setElement(0, 1, -vyx / ey);
    c.setElement(1, 0, -vxy / ex);
    c.setElement(1, 1, 1.0 / ey);
    c.setElement(2, 2, 1.0 / gxy);

    return c;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariableOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);
    double ex = e.getElement(0, 0);
    double ey = e.getElement(1, 1);
    double vxy = e.getElement(0, 1);
    double vyx = e.getElement(1, 0);
    double gxy = e.getElement(3, 3);
    double k = (1 / (1 - (vxy * vyx)));

    d.setElement(0, 0, (k * ex));
    d.setElement(0, 1, (k * vxy * ex));
    d.setElement(1, 0, (k * vyx * ex));
    d.setElement(1, 1, (k * ey));
    d.setElement(2, 2, (k * (1 - (vyx * vxy)) * gxy));
    return (d);
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    Tensor s = new Tensor(4);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double gxy = e.getElement(3, 3);

    double k = 1.0 / (1.0 - vxy * vyx);
    s.setElement(0, 0, k * ex);
    s.setElement(1, 1, k * vxy * ex);
    s.setElement(3, 3, k * vyx * ey);
    s.setElement(4, 4, k * ey);
    s.setElement(0, 4, gxy);
    s.setElement(1, 3, gxy);
    s.setElement(4, 0, gxy);
    s.setElement(3, 1, gxy);
    return s;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getComplianceTensor(IMatrix e) {
    Tensor c = new Tensor(4);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);

    double gxy = e.getElement(3, 3);

    c.setElement(0, 0, 1.0 / ex);
    c.setElement(1, 1, -vyx / ey);
    c.setElement(3, 3, -vxy / ex);
    c.setElement(4, 4, 1.0 / ey);
    c.setElement(0, 4, 1.0 / gxy);
    c.setElement(1, 3, 1.0 / gxy);
    c.setElement(3, 1, 1.0 / gxy);
    c.setElement(4, 0, 1.0 / gxy);

    return c;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMaterialDirectionMatrix(double angle) {

    // .................[ c*c s*s s*c ]
    // transformation = [ s*s c*c -s*c ]
    // .................[ -2*s*c 2*s*c c*c-s*s ]

    double c = Math.cos(angle);
    double s = Math.sin(angle);

    if (Math.abs(c) < ContinuousPointModel.ZERO) {
      c = 0.0;
    }
    if (Math.abs(s) < ContinuousPointModel.ZERO) {
      s = 0.0;
    }

    IMatrix te = new IMatrix(3, 3);
    te.setElement(0, 0, c * c);
    te.setElement(0, 1, s * s);
    te.setElement(0, 2, s * c);

    te.setElement(1, 0, s * s);
    te.setElement(1, 1, c * c);
    te.setElement(1, 2, -s * c);

    te.setElement(2, 0, -2 * c * s);
    te.setElement(2, 1, 2 * c * s);
    te.setElement(2, 2, c * c - s * s);

    return te;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
    return toTensor(a);
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // EPSILONxx, EPSILONyy, GAMAxy
    String[] dLabels = { "\u03b5xx", "\u03b5yy", "\u03b3xy" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx, SIGMAyy, TAUxy
    String[] dLabels = { "\u03c3xx", "\u03c3yy", "\u03c4xy" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public IVector expandVector(IVector a) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(2));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix toTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(1, 0, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector reducedVector(IVector a) {
    IVector vector = new IVector(3);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(2));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IVector toVector(IMatrix a) {
    IVector vector = new IVector(3);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(2, a.getElement(0, 1));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "MembranePoint";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2) / 2.0);
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(3);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1) * 2.0);
    return vec;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(3);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1));
    return vec;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

    // ................[ l1 m1 n1 ] eigenvector 1
    // eigenVectors = [ l2 m2 n2 ] eigenvector 2
    // ................[ l3 m3 n3 ] eigenvector 3

    // .................[ l1*l1 m1*m1 l1*m1 ]
    // transfomation = [ l2*l2 m2*m2 l2*m2 ]
    // .................[ 2*l1*l2 2*m1*m2 l1*m2+l2*m1 ]

    IMatrix te = new IMatrix(3, 3);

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

    return te;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix s = new IMatrix(3, 3);

    s.setElement(0, 0, tensor.getElement(0, 0));
    s.setElement(0, 1, tensor.getElement(1, 1));
    s.setElement(0, 2, tensor.getElement(0, 1));

    s.setElement(1, 0, tensor.getElement(3, 3));
    s.setElement(1, 1, tensor.getElement(4, 4));
    s.setElement(1, 2, tensor.getElement(3, 4));

    s.setElement(2, 0, tensor.getElement(0, 3));
    s.setElement(2, 1, tensor.getElement(1, 4));
    s.setElement(2, 2, tensor.getElement(0, 4));

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
    return e;
  }

}
