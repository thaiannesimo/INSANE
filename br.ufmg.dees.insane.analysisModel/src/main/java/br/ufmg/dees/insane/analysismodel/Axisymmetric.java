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
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing an axisymmetric analysis model.
 * 
 * @author Flavio Fonseca, Marco Brugiolo, Marcelo Lucas, Roque Pitangueira,
 *         Ramon Silva, Jamile Fuina, Tatiana Ribeiro, Samuel Penna
 * @since September 2004, last modified June 2008
 */
public class Axisymmetric extends Plane implements Serializable {

  private static final long serialVersionUID = 1L;
  private static final double ZERO = 1.0e-10;

  /**
   * Constructs an Axisymmetric analysis model.
   */
  public Axisymmetric() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "Axisymmetric";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix c = new IMatrix(4, 4);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);
    double ez = e.getElement(2, 2);

    double gxy = e.getElement(3, 3);

    // all non-zero elastic constants are set
    c.setElement(0, 0, 1.0 / ex);
    c.setElement(0, 1, -vyx / ey);
    c.setElement(0, 2, -vzx / ez);

    c.setElement(1, 0, -vxy / ex);
    c.setElement(1, 1, 1.0 / ey);
    c.setElement(1, 2, -vzy / ez);

    c.setElement(2, 0, -vxz / ex);
    c.setElement(2, 1, -vyz / ey);
    c.setElement(2, 2, 1.0 / ey);

    c.setElement(3, 3, 1.0 / gxy);

    return c;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getComplianceTensor(IMatrix e) {
    Tensor c = new Tensor(4);
    c.setZero();

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);
    double ez = e.getElement(2, 2);

    double gxy = e.getElement(3, 3);

    // all non-zero elastic constants are set
    c.setElement(0, 0, 1.0 / ex);
    c.setElement(1, 1, -vyx / ey);
    c.setElement(2, 2, -vzx / ez);

    c.setElement(3, 3, -vxy / ex);
    c.setElement(4, 4, 1.0 / ey);
    c.setElement(5, 5, -vzy / ez);

    c.setElement(6, 6, -vxz / ex);
    c.setElement(7, 7, -vyz / ey);
    c.setElement(8, 8, 1.0 / ey);

    c.setElement(0, 4, 1.0 / gxy);
    c.setElement(1, 3, 1.0 / gxy);
    c.setElement(4, 0, 1.0 / gxy);
    c.setElement(3, 1, 1.0 / gxy);

    return c;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = n.getSize();
    IMatrix invertJacobian;
    IMatrix dG = new IMatrix(2, nNos);
    IMatrix b = new IMatrix(4, (2 * nNos));
    IVector x = new IVector(nNos);
    x.zero();

    invertJacobian = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(invertJacobian, d);

    c.getColumn(0, x); // nodal x-coordinates
    double r = x.dot(n); // radius at the integration point

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (2 * i), dG.getElement(0, i)); // du/dr
      b.setElement(1, ((2 * i) + 1), dG.getElement(1, i)); // dv/dy
      // u/r -> hoop strain
      if (r < ZERO) {
        b.setElement(2, (2 * i), b.getElement(0, (2 * i)));
      } else {
        b.setElement(2, (2 * i), (n.getElement(i)) / r);
      }
      b.setElement(3, (2 * i), dG.getElement(1, i)); // du/dy
      b.setElement(3, ((2 * i) + 1), dG.getElement(0, i)); // dv/dr
    }

    return (b);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(4, 4);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);
    double ez = e.getElement(2, 2);

    double gxy = e.getElement(3, 3);

    double ax = 1.0 - vyz * vzy;
    double ay = vxy + vxz * vzy;
    double az = vxz + vyz * vxy;

    double bx = vyx + vyz * vzx;
    double by = 1.0 - vxz * vzx;
    double bz = vyz + vxz * vyx;

    double cx = vzx + vyx * vzy;
    double cy = vzy + vxy * vzx;
    double cz = 1.0 - vxy * vyx;

    double k = 1.0 / (ax * by - ay * bx);

    d.setElement(0, 0, ax * ex);
    d.setElement(0, 1, ay * ex);
    d.setElement(0, 2, az * ex);
    d.setElement(0, 3, 0.0);
    d.setElement(1, 0, bx * ey);
    d.setElement(1, 1, by * ey);
    d.setElement(1, 2, bz * ey);
    d.setElement(1, 3, 0.0);
    d.setElement(2, 0, cx * ez);
    d.setElement(2, 1, cy * ez);
    d.setElement(2, 2, cz * ez);
    d.setElement(2, 3, 0.0);
    d.setElement(3, 0, 0.0);
    d.setElement(3, 1, 0.0);
    d.setElement(3, 2, 0.0);
    d.setElement(3, 3, gxy / k);

    d.setScale(k);

    return (d);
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
    double ez = e.getElement(2, 2);

    double gxy = e.getElement(3, 3);

    double ax = 1.0 - vyz * vzy;
    double ay = vxy + vxz * vzy;
    double az = vxz + vyz * vxy;

    double bx = vyx + vyz * vzx;
    double by = 1.0 - vxz * vzx;
    double bz = vyz + vxz * vyx;

    double cx = vzx + vyx * vzy;
    double cy = vzy + vxy * vzx;
    double cz = 1.0 - vxy * vyx;

    double k = 1.0 / (ax * by - ay * bx);

    s.setElement(0, 0, k * ax * ex);
    s.setElement(1, 1, k * ay * ex);
    s.setElement(2, 2, k * az * ex);

    s.setElement(3, 3, k * bx * ey);
    s.setElement(4, 4, k * by * ey);
    s.setElement(5, 5, k * bz * ey);

    s.setElement(6, 6, k * cx * ez);
    s.setElement(7, 7, k * cy * ez);
    s.setElement(8, 8, k * cz * ez);

    s.setElement(0, 4, gxy);
    s.setElement(1, 3, gxy);
    s.setElement(0, 4, gxy);
    s.setElement(3, 1, gxy);

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix s = new IMatrix(4, 4);

    s.setElement(0, 0, tensor.getElement(0, 0));
    s.setElement(0, 1, tensor.getElement(1, 1));
    s.setElement(0, 2, tensor.getElement(2, 2));
    s.setElement(0, 3, tensor.getElement(0, 1));

    s.setElement(1, 0, tensor.getElement(3, 3));
    s.setElement(1, 1, tensor.getElement(4, 4));
    s.setElement(1, 2, tensor.getElement(5, 5));
    s.setElement(1, 3, tensor.getElement(3, 4));

    s.setElement(2, 0, tensor.getElement(6, 6));
    s.setElement(2, 1, tensor.getElement(7, 7));
    s.setElement(2, 2, tensor.getElement(8, 8));
    s.setElement(2, 3, tensor.getElement(6, 7));

    s.setElement(3, 0, tensor.getElement(0, 3));
    s.setElement(3, 1, tensor.getElement(1, 4));
    s.setElement(3, 2, tensor.getElement(2, 5));
    s.setElement(3, 3, tensor.getElement(0, 4));

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor expandToTensor(IMatrix a) {
    Tensor s = new Tensor(4);

    s.setElement(0, 0, a.getElement(0, 0));
    s.setElement(1, 1, a.getElement(0, 1));
    s.setElement(2, 2, a.getElement(0, 2));
    s.setElement(0, 1, a.getElement(0, 3));

    s.setElement(3, 3, a.getElement(1, 0));
    s.setElement(4, 4, a.getElement(1, 1));
    s.setElement(5, 5, a.getElement(1, 2));
    s.setElement(3, 4, a.getElement(1, 3));

    s.setElement(6, 6, a.getElement(2, 0));
    s.setElement(7, 7, a.getElement(2, 1));
    s.setElement(8, 8, a.getElement(2, 2));
    s.setElement(6, 7, a.getElement(2, 3));

    s.setElement(0, 3, a.getElement(3, 0));
    s.setElement(1, 4, a.getElement(3, 1));
    s.setElement(2, 5, a.getElement(3, 2));
    s.setElement(0, 4, a.getElement(3, 3));

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

    // [ l1 m1 n1 ] eigenvector 1
    // eigenVectors = [ l2 m2 n2 ] eigenvector 2
    // [ l3 m3 n3 ] eigenvector 3

    // transfomation = [ l1*l1 m1*m1 n1*n1 l1*m1 ]
    // [ l2*l2 m2*m2 n2*n2 l2*m2 ]
    // [ l3*l3 m3*m3 n3*n3 l3*m3 ]
    // [ 2*l1*l2 2*m1*m2 2*n1*n2 l1*m2+l2*m1 ]

    IMatrix te = new IMatrix(4, 4);

    te.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
    te.setElement(0, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
    te.setElement(0, 2, eigenVectors.getElement(0, 2) * eigenVectors.getElement(0, 2));
    te.setElement(0, 3, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));

    te.setElement(1, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
    te.setElement(1, 1, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
    te.setElement(1, 2, eigenVectors.getElement(1, 2) * eigenVectors.getElement(1, 2));
    te.setElement(1, 3, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));

    te.setElement(2, 0, eigenVectors.getElement(2, 0) * eigenVectors.getElement(2, 0));
    te.setElement(2, 1, eigenVectors.getElement(2, 1) * eigenVectors.getElement(2, 1));
    te.setElement(2, 2, eigenVectors.getElement(2, 2) * eigenVectors.getElement(2, 2));
    te.setElement(2, 3, eigenVectors.getElement(2, 0) * eigenVectors.getElement(2, 1));

    te.setElement(3, 0, 2.0 * eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
    te.setElement(3, 1, 2.0 * eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
    te.setElement(3, 2, 2.0 * eigenVectors.getElement(0, 2) * eigenVectors.getElement(1, 2));
    te.setElement(3, 3, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1)
        + eigenVectors.getElement(1, 0) * eigenVectors.getElement(0, 1));

    return te;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // Sigma_rr, Sigma_yy, Sigma_theta_theta, Sigma_ry
    String[] dLabels = { "Stress_Srr", "Stress_Syy", "Stress_Stt", "Stress_Sry" };
    // String[] dLabels = { "\u03c3xx", "\u03c3yy", "\u03c3\u03b8\u03b8",
    // "\u03c3xy" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // Epsilon_rr, Epsilon_yy, Epsilon_theta_theta, 2*Epsilon_ry
    String[] dLabels = { "Strain_err", "Strain_eyy", "Strain_ett", "Strain_2ery" };
    // String[] dLabels = { "\u03b5xx", "\u03b5yy", "\u03b5\u03b8\u03b8",
    // "2\u03b5xy" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    int nNos = n.getSize();
    IVector x = new IVector(nNos);
    x.zero();
    cN.getColumn(0, x); // nodal x-coordinates
    double r = x.dot(n); // radius at the integration point
    // r acts like the element's thickness for dVe=(1 rad)*r dx dy
    return (r);
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    return spv;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<StringPointValues> getDOFLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDOFLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  /** {@inheritDoc} */
  @Override
  public int getDOFindex(String s, int nDOF) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
    return getActiveInternalVariablesTensor(a);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
    return getActiveDualInternalVariablesTensor(a);
  }

  /** {@inheritDoc} */
  @Override
  public IVector expandVector(IVector a) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(2));
    vector.setElement(3, a.getElement(3));
    vector.setElement(4, 0.0);
    vector.setElement(5, 0.0);
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(2, 2, a.getElement(2));
    tensor.setElement(0, 1, a.getElement(3) / 2.0);
    tensor.setElement(1, 0, a.getElement(3) / 2.0);
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(4);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(2, 2));
    vec.setElement(3, a.getElement(0, 1) * 2.0);
    return vec;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(2, 2, a.getElement(2));
    tensor.setElement(0, 1, a.getElement(3));
    tensor.setElement(1, 0, a.getElement(3));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(4);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(2, 2));
    vec.setElement(3, a.getElement(0, 1));
    return vec;
  }

  /** {@inheritDoc} */
  @Override
  public IVector reducedVector(IVector a) {
    IVector vector = new IVector(4);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(2));
    vector.setElement(3, a.getElement(3));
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
  public IVector getDeviatoricDualInternalVariable(IVector s) {
    IVector deviatoric = new IVector(4);
    double p = (s.getElement(0) + s.getElement(1) + s.getElement(2)) / 3.0;
    deviatoric.setElement(0, s.getElement(0) - p);
    deviatoric.setElement(1, s.getElement(1) - p);
    deviatoric.setElement(2, s.getElement(2) - p);
    deviatoric.setElement(3, s.getElement(3));
    return deviatoric;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getDeviatoricInternalVariables(IVector e, IMatrix b) {
    IVector deviatoric = new IVector(4);
    double p = (e.getElement(0) + e.getElement(1) + e.getElement(2)) / 3.0;
    deviatoric.setElement(0, e.getElement(0) - p);
    deviatoric.setElement(1, e.getElement(1) - p);
    deviatoric.setElement(2, e.getElement(2) - p);
    deviatoric.setElement(3, e.getElement(3));
    return deviatoric;
  }

  /**
   * Returns the Lame's First Parameter for Axisymmetric.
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
    double s0 = dev.getElement(0);
    double s1 = dev.getElement(1);
    double s2 = dev.getElement(2);
    double s3 = dev.getElement(3);
    return (-s0 * s1 - s0 * s2 - s1 * s2 + s3 * s3);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdJ2dSIG(IVector s) {
    IVector derivate = new IVector(4);
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);

    derivate.setElement(0, (2.0 * s0 - s1 - s2) / 3.0);
    derivate.setElement(1, (2.0 * s1 - s0 - s2) / 3.0);
    derivate.setElement(2, (2.0 * s2 - s0 - s1) / 3.0);
    derivate.setElement(3, (2.0 * s3));
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public double getJ3(IVector s) {
    IVector dev = this.getDeviatoricDualInternalVariable(s);
    double s0 = dev.getElement(0);
    double s1 = dev.getElement(1);
    double s2 = dev.getElement(2);
    double s3 = dev.getElement(3);
    return (s0 * s1 * s2 - s2 * s3 * s3);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdJ3dSIG(IVector s) {
    IVector derivate = new IVector(4);
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);

    double dJ3dsx = (4.0 * s1 * s2 + 2.0 * s0 * (s0 - s1 - s2) - s1 * s1 - s2 * s2 + 3.0 * s3 * s3)
        / 9.0;
    double dJ3dsy = (4.0 * s0 * s2 + 2.0 * s1 * (s1 - s0 - s2) - s0 * s0 - s2 * s2 + 3.0 * s3 * s3)
        / 9.0;
    double dJ3dsz = (4.0 * s0 * s1 + 2.0 * s2 * (s2 - s0 - s1) - s0 * s0 - s1 * s1 - 6.0 * s3 * s3)
        / 9.0;
    double dJ3dsxy = (s3 * (s0 + s1 - 2.0 * s2)) * 2.0 / 3.0;

    derivate.setElement(0, dJ3dsx);
    derivate.setElement(1, dJ3dsy);
    derivate.setElement(2, dJ3dsz);
    derivate.setElement(3, dJ3dsxy);
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public double getI1(IVector s) {
    return (s.getElement(0) + s.getElement(1) + s.getElement(2));
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdI1dSIG(IVector s) {
    IVector derivate = new IVector(3);
    derivate.setElement(0, 1.0);
    derivate.setElement(1, 1.0);
    derivate.setElement(2, 1.0);
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public double getI2(IVector s) {
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);
    return (-s0 * s1 - s0 * s2 - s1 * s2 + s3 * s3);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdI2dSIG(IVector s) {
    IVector derivate = new IVector(4);
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);

    derivate.setElement(0, -(s1 + s2));
    derivate.setElement(1, -(s0 + s2));
    derivate.setElement(2, -(s0 + s1));
    derivate.setElement(3, 2.0 * s3);
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public double getI3(IVector s) {
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);
    return (s0 * s1 * s2 - s2 * s3 * s3);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdI3dSIG(IVector s) {
    IVector derivate = new IVector(4);
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);

    derivate.setElement(0, s1 * s2);
    derivate.setElement(1, s0 * s2);
    derivate.setElement(2, s0 * s1 - s3 * s3);
    derivate.setElement(3, -2.0 * s2 * s3);
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 4;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 4;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n,
      IMatrix c) {
    int nNos = n.getSize();
    IMatrix invertJacobian;
    IMatrix dG = new IMatrix(2, nNos);
    IMatrix b = new IMatrix(5, (2 * nNos));
    IVector x = new IVector(nNos);
    x.zero();

    invertJacobian = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(invertJacobian, d);

    c.getColumn(0, x); // nodal x-coordinates
    double r = x.dot(n); // radius at the integration point

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (2 * i), dG.getElement(0, i)); // du/dr
      b.setElement(1, (2 * i), dG.getElement(1, i)); // dv/dy
      // u/r -> hoop strain
      if (r < ZERO) {
        b.setElement(2, (2 * i), b.getElement(0, (2 * i)));
      } else {
        b.setElement(2, (2 * i), (n.getElement(i)) / r);
      }
      b.setElement(3, ((2 * i) + 1), dG.getElement(0, i)); // dv/dr
      b.setElement(4, ((2 * i) + 1), dG.getElement(1, i)); // du/dy

    }

    return (b);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      IMatrix u) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(4, (2 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);

    IMatrix l = new IMatrix(2, 2);
    l.mul(dG, u);
    l.transpose();

    IVector x = new IVector(nNos);
    IVector deltaX = new IVector(nNos);
    x.zero();
    deltaX.zero();
    c.getColumn(0, x); // nodal x-coordinates
    u.getColumn(0, deltaX); // nodal x-displacements
    double r = x.dot(n); // radius at the integration point
    double l33Up = deltaX.dot(n);
    double l33 = l33Up / r;

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(0, 2 * i + 1, dG.getElement(0, i) * l.getElement(1, 0));
      b.setElement(1, 2 * i, dG.getElement(1, i) * l.getElement(0, 1));
      b.setElement(1, 2 * i + 1, dG.getElement(1, i) * l.getElement(1, 1));

      // u/r -> hoop strain
      if (r < ZERO) {
        b.setElement(2, 2 * i, l33 * b.getElement(0, (2 * i)));
      } else {
        b.setElement(2, 2 * i, l33 * (n.getElement(i)) / r);
      }

      b.setElement(3, 2 * i,
          dG.getElement(0, i) * l.getElement(0, 1) + dG.getElement(1, i) * l.getElement(0, 0));
      b.setElement(3, 2 * i + 1,
          dG.getElement(0, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(1, 0));
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(5, 5);
    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(0, 1, a.getElement(3));
    mat.setElement(1, 1, a.getElement(1));
    mat.setElement(1, 0, a.getElement(3));
    mat.setElement(2, 2, a.getElement(2));
    mat.setElement(3, 2, a.getElement(0));
    mat.setElement(3, 3, a.getElement(3));
    mat.setElement(4, 3, a.getElement(1));
    mat.setElement(4, 2, a.getElement(3));
    return mat;
  }

  /** {@inheritDoc} */
  public BooleanPointValues getTemperatureAffectedInternalVariables() {
    BooleanPointValues temperatureAffectedInternalVariables = new BooleanPointValues();
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(true);
    return temperatureAffectedInternalVariables;

  }
}
