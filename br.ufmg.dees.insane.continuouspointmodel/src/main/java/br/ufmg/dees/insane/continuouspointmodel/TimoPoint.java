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
 * A class representing TimoPoint.
 * 
 * @author Marcos Fonseca
 * @since 31/05/2005, last modified October 2007
 */
public class TimoPoint extends ContinuousPointModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Timo Point Analysis Model.
   */
  public TimoPoint() {
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix l = new IMatrix(3, 6);
    l.setElement(0, 0, 1);
    l.setElement(1, 1, 1);
    l.setElement(2, 2, 1);
    l.setElement(0, 4, c.getElement(2, 0));
    l.setElement(0, 5, -c.getElement(1, 0));
    l.setElement(1, 3, -c.getElement(2, 0));
    l.setElement(2, 3, c.getElement(1, 0));
    return l;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
    double shearFactor = m.getElement(3, 4);
    e.setElement(1, 1, shearFactor * e.getElement(1, 1));
    e.setElement(2, 2, shearFactor * e.getElement(2, 2));
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariableOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);
    d.setElement(0, 0, e.getElement(0, 0));
    d.setElement(1, 1, e.getElement(3, 3));
    d.setElement(2, 2, e.getElement(4, 4));
    return d;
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
    IMatrix epsilonTensor = new IMatrix(3, 3);
    epsilonTensor.setElement(0, 0, a.getElement(0));
    epsilonTensor.setElement(0, 1, a.getElement(1));
    epsilonTensor.setElement(0, 2, a.getElement(2));
    epsilonTensor.setElement(1, 0, a.getElement(1));
    epsilonTensor.setElement(2, 0, a.getElement(2));
    return epsilonTensor;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // EPSILONxx, GAMAxy, GAMAxz
    String[] dLabels = { "\uu03b5xx", "\u03b3xy", "\u03b3xz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx, TAUxy, TAUxz
    String[] tLabels = { "\u03c3xx", "\u03c4xy", "\u03c4xz" };
    return tLabels;
  }

  /** {@inheritDoc} */
  @Override
  public IVector expandVector(IVector a) {
    IVector vector = new IVector(6);
    vector.zero();
    vector.setElement(0, a.getElement(0));
    vector.setElement(3, a.getElement(1));
    vector.setElement(4, a.getElement(2));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix toTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(1));
    tensor.setElement(0, 2, a.getElement(2));
    tensor.setElement(1, 0, a.getElement(1));
    tensor.setElement(2, 0, a.getElement(2));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector reducedVector(IVector a) {
    IVector vector = new IVector(3);
    vector.zero();
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(3));
    vector.setElement(2, a.getElement(4));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IVector toVector(IMatrix a) {
    IVector vector = new IVector(3);
    vector.zero();
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(0, 1));
    vector.setElement(2, a.getElement(0, 2));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "TimoshenkoPoint";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix r = new IMatrix(3, 3);
    r.setElement(0, 0, tensor.getElement(0, 0));
    r.setElement(1, 1, tensor.getElement(0, 4));
    r.setElement(2, 2, tensor.getElement(0, 8));
    return r;
  }

}
