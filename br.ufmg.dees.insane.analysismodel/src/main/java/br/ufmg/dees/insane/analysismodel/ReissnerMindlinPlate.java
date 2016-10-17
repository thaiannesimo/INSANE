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
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing analysis model referring to the elements of
 * Reissner-Mindlin Plate.
 * 
 * @author Samir Silva, Jamile Fuina
 * @since 18/05/2006, last modified June 2008
 */
public class ReissnerMindlinPlate extends Plate implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a ReissnerMindlinPlate AnalysisModel.
   */
  public ReissnerMindlinPlate() {
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "ReissnerMindlinPlate";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(5, (3 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    int j = 0;
    int k = 0;
    for (int i = 0; i < nNos; i++) {
      j++;
      b.setElement(0, j, dG.getElement(0, i));
      b.setElement(1, (j + 1), dG.getElement(1, i));
      b.setElement(2, j, dG.getElement(1, i));
      b.setElement(2, (j + 1), dG.getElement(0, i));
      b.setElement(3, k, -dG.getElement(0, i));
      b.setElement(3, j, n.getElement(i));
      b.setElement(4, k, -dG.getElement(1, i));
      b.setElement(4, (j + 1), n.getElement(i));
      j = j + 2;
      k = k + 3;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(5, (3 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    int j = 0;
    int k = 0;
    for (int i = 0; i < nNos; i++) {
      j++;
      b.setElement(0, j, dG.getElement(0, i));
      b.setElement(1, (j + 1), dG.getElement(1, i));
      b.setElement(2, j, dG.getElement(1, i));
      b.setElement(2, (j + 1), dG.getElement(0, i));
      b.setElement(3, k, -dG.getElement(0, i));
      b.setElement(3, j, n.getElement(i));
      b.setElement(4, k, -dG.getElement(1, i));
      b.setElement(4, (j + 1), n.getElement(i));
      j = j + 2;
      k = k + 3;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    int nNos = n.getSize();
    IMatrix matrixN = new IMatrix(3, (3 * nNos));
    for (int i = 0; i < nNos; i++) {
      for (int j = 0; j < 3; j++) {
        matrixN.setElement(j, (3 * i) + j, (n.getElement(i)));
      }
    }
    return matrixN;
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return gps.getThickness();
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
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix n = new IMatrix(3, 3 * n1.getSize());
    for (int i = 0; i < n1.getSize(); i++) {
      n.setElement(0, (i * 3), n1.getElement(i));
      n.setElement(1, ((i * 3) + 1), n1.getElement(i));
      n.setElement(2, ((i * 3) + 2), n1.getElement(i));
    }
    return n;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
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
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    double t = gps.getThickness();
    double cf = t * t / 12;
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        e.setElement(i, j, e.getElement(i, j) * cf);
      }
    }
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    double t = gps.getThickness();
    double cf = t * t * t / 12;
    for (int i = 0; i < 3; i++) {
      s.setElement(i, s.getElement(i) * cf);
    }
    return s;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 5;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 5;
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
    String[] dLabels = { "GeneralizedStrains_kxx", "GeneralizedStrains_kyy", "GeneralizedStrains_2kxy",
        "GeneralizedStrains_gxz", "GeneralizedStrains_gyz" };
    // String[] dLabels = {"\u03c7xx", "\u03c7yy", "2\u03c7xy", "\u03b3xz",
    // "\u03b3yz"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "GeneralizedStress_Mxx", "GeneralizedStress_Myy", "GeneralizedStress_Mxy",
        "GeneralizedStress_Qxz", "GeneralizedStress_Qyz" };
    return dLabels;
  }

  /** {@inheritDoc} */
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

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2) / 2.0);
    tensor.setElement(0, 2, a.getElement(3));
    tensor.setElement(1, 0, a.getElement(2) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 2, a.getElement(4));
    tensor.setElement(2, 0, a.getElement(3));
    tensor.setElement(2, 1, a.getElement(4));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(5);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1) * 2.0);
    vec.setElement(3, a.getElement(0, 2));
    vec.setElement(4, a.getElement(1, 2));
    return vec;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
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

  /** {@inheritDoc} */
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(5);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1));
    vec.setElement(3, a.getElement(0, 2));
    vec.setElement(4, a.getElement(1, 2));
    return vec;
  }

  /** {@inheritDoc} */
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

  /** {@inheritDoc} */
  @Override
  public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(2, a.getElement(0, 1) * 2.0);
    vector.setElement(3, a.getElement(0, 2));
    vector.setElement(4, a.getElement(1, 2));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(2, a.getElement(0, 1));
    vector.setElement(3, a.getElement(0, 2));
    vector.setElement(4, a.getElement(1, 2));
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

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(dl.getNumCol() * 3, dl.getNumCol() * 3);
    transf.setIdentity();
    return transf;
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

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates.
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  private IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    return jacobian;
  }

  /**
   * Returns the inverse of jacobian matrix.
   * 
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  public IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(2, 2);
    b.setElement(0, 0, a.getElement(1, 1));
    b.setElement(0, 1, ((-1) * (a.getElement(1, 0))));
    b.setElement(1, 0, ((-1) * (a.getElement(0, 1))));
    b.setElement(1, 1, a.getElement(0, 0));
    b.transpose();
    b.setScale(1 / a.determinantLU());
    return (b);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dz");
    spv.addPointValue("Rx");
    spv.addPointValue("Ry");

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
    if (s.trim().equals("Dz")) {
      return 0;
    } else if (s.trim().equals("Rx")) {
      return 1;
    } else if (s.trim().equals("Ry")) {
      return 2;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dz") || s.trim().equals("Rx") || s.trim().equals("Ry")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 3 * n;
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
