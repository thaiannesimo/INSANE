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

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing a line analysis model.
 * 
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca, Jamile Fuina
 * @since September 2004, last modified June 2008
 */
public abstract class Line extends AnalysisModel {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Line analysis model.
   */
  public Line() {
  }

  /**
   * Returns the number of degrees of freedom for this analysis model.
   * 
   * @return The number of degrees of freedom for this analysis model.
   */
  protected abstract int getNdf();

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(1, 1);
    d.setElement(0, 0, e.getElement(0, 0));
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix c = new IMatrix(1, 1);
    double ex = e.getElement(0, 0);
    c.setElement(0, 0, 1.0 / ex);
    return c;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    Tensor d = new Tensor(4);
    d.setValue(1, 1, 1, 1, e.getElement(0, 0));
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    e.setElement(0, 0, e.getElement(0, 0) * gps.getArea());
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    s.setElement(0, s.getElement(0) * gps.getArea());
    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(this.getNdf(), this.getNdf() * n.getSize());
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < (this.getNdf()); j++) {
        matrixN.setElement(j, ((this.getNdf()) * i) + j, n.getElement(i));
      }
    }
    return matrixN;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 1;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 1;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx
    String[] dLabels = { "Stress_Sxx" };
    // String[] dLabels = {"\u03c3xx"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // EPSILONxx
    String[] dLabels = { "Strain_exx" };
    // String[] dLabels = {"\u03b5xx"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    r.setIdentity();
    return r;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    return r;
  }

  /** {@inheritDoc} */
  @Override
  public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
    double[] angles = { 0, 0, 0 };
    return angles;
  }

  /** {@inheritDoc} */
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol());
    jacobian.mul(dl, cN);
    double j = 0;
    for (int i = 0; i < jacobian.getNumCol(); i++) {
      j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
    }
    return Math.sqrt(j);
  }

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates.
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol());
    jacobian.mul(dl, cN);
    return jacobian;
  }

  /**
   * Returns the inverse of jacobian matrix.
   * 
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  protected IMatrix invertJacobian(IMatrix a) {
    double inv = 1 / a.getElement(0, 0);
    IMatrix b = new IMatrix(1, 1);
    b.setElement(0, 0, inv);
    return (b);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix geoOp = new IMatrix(3, 3 * n1.getSize());
    for (int i = 0; i < (n1.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        geoOp.setElement(j, (3 * i) + j, n1.getElement(i));
      }
    }
    return geoOp;
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
    return 1.0;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getDeviatoricDualInternalVariable(IVector s) {
    IVector deviatoric = new IVector(3);
    double p = s.getElement(0) / 3.0;
    deviatoric.setElement(0, s.getElement(0) - p);
    deviatoric.setElement(1, -p);
    deviatoric.setElement(2, -p);
    return deviatoric;
  }

  /** {@inheritDoc} */
  @Override
  public double getJ2(IVector s) {
    IVector dev = this.getDeviatoricDualInternalVariable(s);
    double j2 = (dev.getElement(0) * dev.getElement(0) + dev.getElement(1) * dev.getElement(1)
        + dev.getElement(2) * dev.getElement(2)) / 2.0;
    return j2;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdJ2dSIG(IVector s) {
    IVector derivate = new IVector(1);
    derivate.setElement(0, (2.0 * s.getElement(0)) / 3.0);
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reducedMatrix(IMatrix a) {
    IMatrix tensor = new IMatrix(1, 1);
    tensor.setElement(0, 0, a.getElement(0, 0));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(1);
    vec.setElement(0, a.getElement(0, 0));
    return vec;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(1);
    vec.setElement(0, a.getElement(0, 0));
    return vec;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix s = new IMatrix(1, 1);
    s.setElement(0, 0, tensor.getElement(0, 0));
    return s;
  }

}
