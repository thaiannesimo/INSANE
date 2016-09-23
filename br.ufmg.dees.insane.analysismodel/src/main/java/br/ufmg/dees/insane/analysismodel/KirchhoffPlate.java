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

/**
 * A class representing analysis model referring to the elements of Kirchhoff Plate.
 * 
 * @author Samir Silva, Jamile Fuina
 * @since 30/05/2006, last modified June 2008
 */
public abstract class KirchhoffPlate extends Plate {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a KirchhoffPlate AnalysisModel.
   */
  public KirchhoffPlate() {
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(3, n.getSize());
    for (int i = 0; i < n.getSize(); i++) {
      b.setElement(0, i, d2.getElement(0, i));
      b.setElement(1, i, d2.getElement(1, i));
      b.setElement(2, i, 2.0 * d2.getElement(2, i));
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      IMatrix u) {
    IMatrix b = new IMatrix(3, n.getSize());
    for (int i = 0; i < n.getSize(); i++) {
      b.setElement(0, i, d2.getElement(0, i));
      b.setElement(1, i, d2.getElement(1, i));
      b.setElement(2, i, 2 * d2.getElement(2, i));
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(1, n.getSize());
    for (int i = 0; i < n.getSize(); i++) {
      matrixN.setElement(0, i, n.getElement(i));
    }
    return matrixN;
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return (gps.getThickness());
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public int getGeometricDominion() {
    return 3;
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
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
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
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    double t = gps.getThickness();
    double cf = t * t / 12;
    e.setScale(cf);
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    double t = gps.getThickness();
    double cf = t * t / 12;
    s.scale(cf);
    return s;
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
    return getActiveInternalVariablesTensor(a);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
    return getActiveDualInternalVariablesTensor(a);
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "GeneralizedStrains_kxx", "GeneralizedStrains_kyy",
        "GeneralizedStrains_2kxy" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "GeneralizedStress_Mxx", "GeneralizedStress_Myy",
        "GeneralizedStress_Mxy" };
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
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2) / 2.0);
    tensor.setElement(1, 0, a.getElement(2) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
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
    tensor.setElement(1, 0, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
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
    vector.setElement(2, a.getElement(2));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(3, a.getElement(0, 1) * 2.0);
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(3, a.getElement(0, 1));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    double detJ = jacobian.determinantLU();
    return detJ;
  }

  /**
   * Returns the mass matrix.
   * 
   * @param cN the cartesian nodal coords matrix.
   * @param properties an array containing the properties.
   * @return the mass matrix
   */
  public abstract IMatrix getMassMatrix(IMatrix cN, double[] properties);

  /**
   * Returns the damping matrix.
   * 
   * @param cN the cartesian nodal coords matrix.
   * @param properties an array containing the properties.
   * @return the damping matrix
   */
  public abstract IMatrix getDampingMatrix(IMatrix cN, double[] properties);

  /**
   * Returns the stiffness matrix.
   * 
   * @param cN the cartesian nodal coords matrix.
   * @param properties an array containing the properties.
   * @return the stiffness matrix
   */
  public abstract IMatrix getStiffnessMatrix(IMatrix cN, double[] properties);

  /**
   * Returns the centroid of the element.
   * 
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return the centroid of the element.
   */
  public IVector getCentroid(IMatrix cN) {
    IVector c = new IVector(2);
    double n = cN.getNumRow();

    double x = (cN.getElement(0, 0) + cN.getElement(1, 0)) / 2;
    double y = (cN.getElement(0, 1) + cN.getElement(1, 1)) / 2;

    double xAF = 0.0;
    double yAF = 0.0;
    double af = 0.0;

    for (int i = 0; i < (n - 1); i++) {
      double a = 0.0;
      double xo = 0.0;
      double yo = 0.0;
      double x1 = 0.0;
      double y1 = 0.0;
      double x2 = 0.0;
      double y2 = 0.0;

      x1 = cN.getElement((i + 1), 0);
      y1 = cN.getElement((i + 1), 1);
      if (i == (n - 2)) {
        x2 = cN.getElement(0, 0);
        y2 = cN.getElement(0, 1);
      } else {
        x2 = cN.getElement((i + 2), 0);
        y2 = cN.getElement((i + 2), 1);
      }

      a = 0.5 * (x * y1 + y * x2 + y2 * x1 - y1 * x2 - y * x1 - x * y2);
      xo = (x + x1 + x2) / 3;
      yo = (y + y1 + y2) / 3;

      xAF = xAF + (xo * a);
      yAF = yAF + (yo * a);
      af = af + a;
    }

    c.setElement(0, (xAF / af));
    c.setElement(1, (yAF / af));

    return c;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getLocalCartesianNodalCoordsMatrix(IMatrix cn) {
    int nNos = cn.getNumRow();
    IMatrix r = this.getRotationMatrix(cn);
    IMatrix localCoords = new IMatrix(nNos, 2);
    for (int i = 0; i < nNos; i++) {
      IVector gc = new IVector(3);
      cn.getRow(i, gc);
      IVector lc = new IVector(3);
      lc.mul(r, gc);
      localCoords.setElement(i, 0, lc.getElement(0));
      localCoords.setElement(i, 1, lc.getElement(1));
    }
    return localCoords;
  }

  /**
   * Returns the rotation matrix for a frame in the space.
   * 
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  private IMatrix getRotationMatrix(IMatrix cN) {
    int i = 0;
    int j = 1;
    int m = cN.getNumRow() - 1;
    double xi = cN.getElement(i, 0);
    double yi = cN.getElement(i, 1);
    double zi = cN.getElement(i, 2);
    double xj = cN.getElement(j, 0);
    double yj = cN.getElement(j, 1);
    double zj = cN.getElement(j, 2);
    double xm = cN.getElement(m, 0);
    double ym = cN.getElement(m, 1);
    double zm = cN.getElement(m, 2);

    // Calculates the direction cosines of the z local axis
    double xim = xm - xi;
    double yim = ym - yi;
    double zim = zm - zi;
    double xij = xj - xi;
    double yij = yj - yi;
    double zij = zj - zi;
    double lzx = yij * zim - zij * yim;
    double lzy = xim * zij - zim * xij;
    double lzz = xij * yim - yij * xim;
    double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
    lzx = lzx / dz;
    lzy = lzy / dz;
    lzz = lzz / dz;

    double lxx = 0.0;
    double lxy = 0.0;
    double lxz = 0.0;
    double lyx = 0.0;
    double lyy = 0.0;
    double lyz = 0.0;

    // Calculates the direction cosines of the x local axis
    if (lzx == 0.0 && lzy == 0) {
      lxx = 1.0;
      lxy = 0.0;
      lxz = 0.0;
    } else {
      lxx = -1.0 / Math.sqrt(1.0 + (lzx / lzy) * (lzx / lzy));
      lxy = 1.0 / Math.sqrt(1.0 + (lzy / lzx) * (lzy / lzx));
      lxz = 0.0;
    }

    // Calculates the direction cosines of the y local axis
    if (lzx == 0.0 && lzy == 0) {
      lyx = 0.0;
      lyy = 1.0;
      lyz = 0.0;
    } else {
      lyx = -lxy * lzz;
      lyy = lzz * lxx;
      lyz = lzx * lxy - lzy * lxx;
      double dy = Math.sqrt(lyx * lyx + lyy * lyy + lyz * lyz);
      lyx = lyx / dy;
      lyy = lyy / dy;
      lyz = lyz / dy;
    }

    IMatrix l = new IMatrix(3, 3);
    l.setElement(0, 0, lxx);
    l.setElement(0, 1, lxy);
    l.setElement(0, 2, lxz);
    l.setElement(1, 0, lyx);
    l.setElement(1, 1, lyy);
    l.setElement(1, 2, lyz);
    l.setElement(2, 0, lzx);
    l.setElement(2, 1, lzy);
    l.setElement(2, 2, lzz);

    return l;
  }
}
