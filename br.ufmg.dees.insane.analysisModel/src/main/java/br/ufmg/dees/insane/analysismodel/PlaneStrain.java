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
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.io.Serializable;

/**
 * A class representing PlaneStrain.
 * 
 * @author Samuel Silva Penna
 * @since 15/10/2015
 */
public class PlaneStrain extends Plane implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Plane Strain Analysis Model.
   */
  public PlaneStrain() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "PlaneStrain";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix cpl = new IMatrix(3, 3);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);

    double gxy = e.getElement(3, 3);

    double a = 1.0 - vyz * vzy;
    double b = vxy - vxz * vzy;
    double c = vyx - vyz * vzx;
    double d = 1.0 - vxz * vzx;

    cpl.setElement(0, 0, d / ex);
    cpl.setElement(0, 1, -b / ey);
    cpl.setElement(0, 2, 0.0);

    cpl.setElement(1, 0, -c / ex);
    cpl.setElement(1, 1, a / ey);
    cpl.setElement(1, 2, 0.0);

    cpl.setElement(2, 2, 1.0 / gxy);

    return cpl;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getComplianceTensor(IMatrix e) {
    Tensor cpl = new Tensor(4);
    cpl.setZero();

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);

    double gxy = e.getElement(3, 3);

    double a = 1.0 - vyz * vzy;
    double b = vxy - vxz * vzy;
    double c = vyx - vyz * vzx;
    double d = 1.0 - vxz * vzx;

    // all non-zero elastic constants are set
    cpl.setElement(0, 0, d / ex);
    cpl.setElement(1, 1, -b / ey);

    cpl.setElement(3, 3, c / ex);
    cpl.setElement(4, 4, a / ey);

    cpl.setElement(0, 4, 1.0 / gxy);
    cpl.setElement(1, 3, 1.0 / gxy);
    cpl.setElement(4, 0, 1.0 / gxy);
    cpl.setElement(3, 1, 1.0 / gxy);

    return cpl;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix ds = new IMatrix(3, 3);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);

    double gxy = e.getElement(3, 3);

    double a = 1.0 - vyz * vzy;
    double b = vxy - vxz * vzy;
    double c = vyx - vyz * vzx;
    double d = 1.0 - vxz * vzx;

    double k = 1.0 / (a * d - b * c);

    ds.setElement(0, 0, a * ex);
    ds.setElement(0, 1, b * ex);
    ds.setElement(0, 2, 0.0);

    ds.setElement(1, 0, c * ey);
    ds.setElement(1, 1, d * ey);
    ds.setElement(1, 2, 0.0);

    ds.setElement(2, 0, 0.0);
    ds.setElement(2, 1, 0.0);
    ds.setElement(2, 2, gxy / k);

    ds.setScale(k);

    return ds;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    Tensor s = new Tensor(4);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);

    double gxy = e.getElement(3, 3);

    double a = 1.0 - vyz * vzy;
    double b = vxy - vxz * vzy;
    double c = vyx - vyz * vzx;
    double d = 1.0 - vxz * vzx;

    double k = 1.0 / (a * d - b * c);

    s.setElement(0, 0, k * a * ex);
    s.setElement(1, 1, k * b * ex);

    s.setElement(3, 3, k * c * ey);
    s.setElement(4, 4, k * d * ey);

    s.setElement(0, 4, gxy / k);
    s.setElement(1, 3, gxy / k);
    s.setElement(4, 0, gxy / k);
    s.setElement(3, 1, gxy / k);

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStrainTransformationMatrix(double angle) {

    // [ c*c s*s s*c ]
    // eigenvectors = [ s*s c*c -s*c ]
    // [ -2*s*c 2*s*c c*c-s*s ]

    double c = Math.cos(angle);
    double s = Math.sin(angle);

    if (Math.abs(c) < Plane.ZERO) {
      c = 0.0;
    }
    if (Math.abs(s) < Plane.ZERO) {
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
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

    // [ l1 m1 n1 ] eigenvector 1
    // eigenVectors = [ l2 m2 n2 ] eigenvector 2
    // [ l3 m3 n3 ] eigenvector 3

    // [ l1*l1 m1*m1 l1*m1 ]
    // transformation = [ l2*l2 m2*m2 l2*m2 ]
    // [ 2*l1*l2 2*m1*m2 l1*m2+l2*m1 ]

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

    s.setElement(1, 0, tensor.getElement(3, 3));
    s.setElement(1, 1, tensor.getElement(4, 4));

    s.setElement(2, 2, tensor.getElement(0, 4));

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor expandToTensor(IMatrix a) {
    Tensor s = new Tensor(4);

    s.setElement(0, 0, a.getElement(0, 0));
    s.setElement(1, 1, a.getElement(0, 1));
    s.setElement(0, 1, a.getElement(0, 2));
    s.setElement(2, 2, a.getElement(0, 3));

    s.setElement(3, 3, a.getElement(1, 0));
    s.setElement(4, 4, a.getElement(1, 1));
    s.setElement(3, 4, a.getElement(1, 2));
    s.setElement(5, 5, a.getElement(1, 3));

    s.setElement(0, 3, a.getElement(2, 0));
    s.setElement(1, 4, a.getElement(2, 1));
    s.setElement(0, 4, a.getElement(2, 2));
    s.setElement(2, 5, a.getElement(2, 3));

    s.setElement(6, 6, a.getElement(3, 0));
    s.setElement(7, 7, a.getElement(3, 1));
    s.setElement(6, 7, a.getElement(3, 2));
    s.setElement(8, 8, a.getElement(3, 3));

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
    return getActiveInternalVariablesTensor(a);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2));

    double ex = b.getElement(0, 0);
    double vxz = b.getElement(0, 2);
    double ey = b.getElement(1, 1);
    double vyz = b.getElement(1, 2);
    double ez = b.getElement(2, 2);
    double sz = ez * ((vxz / ex) * a.getElement(0) + (vyz / ey) * a.getElement(1));
    tensor.setElement(2, 2, sz);

    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector expandVector(IVector a) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(3, a.getElement(2));
    vector.setElement(2, a.getElement(3));
    return vector;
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
  public IVector reducedVector(IVector a) {
    IVector vector = new IVector(3);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(3));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(2, a.getElement(2, 2));
    vector.setElement(3, a.getElement(0, 1) * 2.0);
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(2, a.getElement(2, 2));
    vector.setElement(3, a.getElement(0, 1));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix expandMatrix(IMatrix a) {
    IMatrix tensor = new IMatrix(6, 6);
    tensor.setElement(0, 0, a.getElement(0, 0));
    tensor.setElement(0, 1, a.getElement(0, 1));
    tensor.setElement(0, 3, a.getElement(0, 2));
    tensor.setElement(0, 2, a.getElement(0, 3));
    tensor.setElement(1, 0, a.getElement(1, 0));
    tensor.setElement(1, 1, a.getElement(1, 1));
    tensor.setElement(1, 3, a.getElement(1, 2));
    tensor.setElement(1, 2, a.getElement(1, 3));
    tensor.setElement(3, 0, a.getElement(2, 0));
    tensor.setElement(3, 1, a.getElement(2, 1));
    tensor.setElement(3, 3, a.getElement(2, 2));
    tensor.setElement(3, 2, a.getElement(2, 3));
    tensor.setElement(2, 0, a.getElement(3, 0));
    tensor.setElement(2, 1, a.getElement(3, 1));
    tensor.setElement(2, 3, a.getElement(3, 2));
    tensor.setElement(2, 2, a.getElement(3, 3));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reducedMatrix(IMatrix a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0, 0));
    tensor.setElement(0, 1, a.getElement(0, 1));
    tensor.setElement(1, 0, a.getElement(1, 0));
    tensor.setElement(1, 1, a.getElement(1, 1));
    tensor.setElement(0, 2, a.getElement(0, 3));
    tensor.setElement(1, 2, a.getElement(1, 3));
    tensor.setElement(2, 0, a.getElement(3, 0));
    tensor.setElement(2, 1, a.getElement(3, 1));
    tensor.setElement(2, 2, a.getElement(3, 3));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
    IMatrix tensor = new IMatrix(6, 6);
    tensor.setElement(0, 0, a.getElement(0, 0));
    tensor.setElement(0, 1, a.getElement(0, 1));
    tensor.setElement(1, 0, a.getElement(1, 0));
    tensor.setElement(1, 1, a.getElement(1, 1));
    tensor.setElement(0, 2, a.getElement(0, 3));
    tensor.setElement(1, 2, a.getElement(1, 3));
    tensor.setElement(3, 3, a.getElement(2, 2));
    tensor.setElement(2, 0, a.getElement(3, 0));
    tensor.setElement(2, 1, a.getElement(3, 1));
    tensor.setElement(2, 2, a.getElement(3, 3));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0, 0));
    tensor.setElement(0, 1, a.getElement(0, 1));
    tensor.setElement(1, 0, a.getElement(1, 0));
    tensor.setElement(1, 1, a.getElement(1, 1));
    tensor.setElement(2, 2, a.getElement(3, 3));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getDeviatoricDualInternalVariable(IVector s) {
    IVector deviatoric = new IVector(3);
    double p = (s.getElement(0) + s.getElement(1) + s.getElement(3)) / 3.0;
    deviatoric.setElement(0, s.getElement(0) - p);
    deviatoric.setElement(1, s.getElement(1) - p);
    deviatoric.setElement(2, s.getElement(2));
    return deviatoric;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getDeviatoricInternalVariables(IVector e, IMatrix b) {
    IVector deviatoric = new IVector(3);
    double p = (e.getElement(0) + e.getElement(1)) / 3.0;
    deviatoric.setElement(0, e.getElement(0) - p);
    deviatoric.setElement(1, e.getElement(1) - p);
    deviatoric.setElement(2, e.getElement(2));
    return deviatoric;
  }

  /**
   * Returns the Lame's First Parameter for EPD.
   * 
   * @param e elastic modulus
   * @param v Poisson
   * @return Lame's First Parameter
   */
  public double getLamesFirstParameter(double e, double v) {
    double k = (v * e) / ((1.0 + v) * (1.0 - 2.0 * v));
    return k;
  }

  /** {@inheritDoc} */
  @Override
  public double getJ2(IVector s) {
    IVector dev = this.getDeviatoricDualInternalVariable(s);
    double j2 = (dev.getElement(0) * dev.getElement(0) + dev.getElement(1) * dev.getElement(1)
        + dev.getElement(3) * dev.getElement(3)) / 2.0 + dev.getElement(2) * dev.getElement(2);
    return j2;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdJ2dSIG(IVector s) {
    IVector derivate = new IVector(3);
    derivate.setElement(0, (2.0 * s.getElement(0) - s.getElement(1)) / 3.0);
    derivate.setElement(1, (2.0 * s.getElement(1) - s.getElement(0)) / 3.0);
    derivate.setElement(2, (2.0 * s.getElement(2)));
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public double getJ3(IVector s) {
    IVector dev = this.getDeviatoricDualInternalVariable(s);
    double j3 = dev.getElement(0) * dev.getElement(1) * dev.getElement(2)
        - dev.getElement(3) * dev.getElement(3) * dev.getElement(2);
    return j3;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdJ3dSIG(IVector s) {
    IVector derivate = new IVector(3);
    double dJ3dsx = ((1.0 / 9.0) * (-2.0 * s.getElement(0) * s.getElement(1)
        - s.getElement(1) * s.getElement(1) + 2.0 * s.getElement(0) * s.getElement(0)))
        + ((1.0 / 3.0) * (s.getElement(2) * s.getElement(2)));
    double dJ3dsy = ((1.0 / 9.0) * (-2.0 * s.getElement(0) * s.getElement(1)
        - s.getElement(0) * s.getElement(0) + 2.0 * s.getElement(1) * s.getElement(1)))
        + ((1.0 / 3.0) * (s.getElement(2) * s.getElement(2)));
    double dJ3dsxy = ((2.0 / 3.0) * s.getElement(2) * (s.getElement(0) + s.getElement(1)));
    derivate.setElement(0, dJ3dsx);
    derivate.setElement(1, dJ3dsy);
    derivate.setElement(2, dJ3dsxy);
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public double getI1(IVector s) {
    return (s.getElement(0) + s.getElement(1));
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdI1dSIG(IVector s) {
    IVector derivate = new IVector(2);
    derivate.setElement(0, 1.0);
    derivate.setElement(1, 1.0);
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public double getI2(IVector s) {
    return (s.getElement(0) * s.getElement(1) - s.getElement(2) * s.getElement(2));
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdI2dSIG(IVector s) {
    IVector derivate = new IVector(3);
    derivate.setElement(0, s.getElement(1));
    derivate.setElement(1, s.getElement(0));
    derivate.setElement(2, -2.0 * s.getElement(2));
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public double getI3(IVector s) {
    return 0.0;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdI3dSIG(IVector s) {
    return null;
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
  public String[] getInternalVariablesLabels() {
    // EPSILONxx, EPSILONyy, GAMMAxy
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_exy" };
    // String[] dLabels = { "\u03b5xx", "\u03b5yy", "\u03b3xy"
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx, SIGMAyy, TAUxy, SIGMAzz
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Sxy", "Stress_Szz" };
    // String[] dLabels = { "\u03c3xx", "\u03c3yy", "\u03c4xy", "\u03c3zz"
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(3, (2 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (2 * i), dG.getElement(0, i));
      b.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
      b.setElement(2, (2 * i), dG.getElement(1, i));
      b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      IMatrix u) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(3, (2 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);

    IMatrix l = new IMatrix(2, 2);
    l.mul(dG, u);
    l.transpose();

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(0, 2 * i + 1, dG.getElement(0, i) * l.getElement(1, 0));
      b.setElement(1, 2 * i, dG.getElement(1, i) * l.getElement(0, 1));
      b.setElement(1, 2 * i + 1, dG.getElement(1, i) * l.getElement(1, 1));
      b.setElement(2, 2 * i,
          dG.getElement(0, i) * l.getElement(0, 1) + dG.getElement(1, i) * l.getElement(0, 0));
      b.setElement(2, 2 * i + 1,
          dG.getElement(0, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(1, 0));
    }
    return b;
  }

  /** {@inheritDoc} */
  public BooleanPointValues getTemperatureAffectedInternalVariables() {
    BooleanPointValues temperatureAffectedInternalVariables = new BooleanPointValues();
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(false);
    return temperatureAffectedInternalVariables;
  }

}