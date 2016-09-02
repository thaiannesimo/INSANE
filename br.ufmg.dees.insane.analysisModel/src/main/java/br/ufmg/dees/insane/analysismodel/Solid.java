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
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a solid analysis model of a ParametricElement.
 * 
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca, Ramon Silva, Jamile Fuina, Samuel Penna
 * @since September 2004, last modified June 2008
 */
public class Solid extends AnalysisModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Solid analysis model.
   */
  public Solid() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "Solid";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix invertJacobian;
    IMatrix dG = new IMatrix(3, d.getNumCol());
    IMatrix b = new IMatrix(6, (3 * nNos));

    invertJacobian = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(invertJacobian, d);

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (3 * i), dG.getElement(0, i)); // du/dx
      b.setElement(1, ((3 * i) + 1), dG.getElement(1, i)); // dv/dy
      b.setElement(2, ((3 * i) + 2), dG.getElement(2, i)); // dw/dz
      b.setElement(3, (3 * i), dG.getElement(1, i)); // du/dy
      b.setElement(3, ((3 * i) + 1), dG.getElement(0, i)); // dv/dx
      b.setElement(4, (3 * i), dG.getElement(2, i)); // du/dz
      b.setElement(4, ((3 * i) + 2), dG.getElement(0, i)); // dw/dx
      b.setElement(5, ((3 * i) + 1), dG.getElement(2, i)); // dv/dz
      b.setElement(5, ((3 * i) + 2), dG.getElement(1, i)); // dw/dy
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      IMatrix u) {

    int nNos = d.getNumCol();
    IMatrix invertJacobian;
    IMatrix dG = new IMatrix(3, d.getNumCol());
    IMatrix b = new IMatrix(6, (3 * nNos));

    invertJacobian = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(invertJacobian, d);

    IMatrix l = new IMatrix(3, 3);
    l.mul(dG, u);
    l.transpose();

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(1, 2 * i, dG.getElement(1, i) * l.getElement(0, 1));
      b.setElement(2, 2 * i, dG.getElement(2, i) * l.getElement(0, 2));
      b.setElement(3, 2 * i,
          dG.getElement(1, i) * l.getElement(0, 0) + dG.getElement(0, i) * l.getElement(0, 1));
      b.setElement(4, 2 * i,
          dG.getElement(2, i) * l.getElement(0, 0) + dG.getElement(0, i) * l.getElement(0, 2));
      b.setElement(5, 2 * i,
          dG.getElement(2, i) * l.getElement(0, 1) + dG.getElement(1, i) * l.getElement(0, 2));
      b.setElement(0, (2 * i) + 1, dG.getElement(0, i) * l.getElement(1, 0));
      b.setElement(1, (2 * i) + 1, dG.getElement(1, i) * l.getElement(1, 1));
      b.setElement(2, (2 * i) + 1, dG.getElement(2, i) * l.getElement(1, 2));
      b.setElement(3, (2 * i) + 1,
          dG.getElement(1, i) * l.getElement(1, 0) + dG.getElement(0, i) * l.getElement(1, 1));
      b.setElement(4, (2 * i) + 1,
          dG.getElement(2, i) * l.getElement(1, 0) + dG.getElement(0, i) * l.getElement(1, 2));
      b.setElement(5, (2 * i) + 1,
          dG.getElement(2, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(1, 2));
      b.setElement(0, (2 * i) + 2, dG.getElement(0, i) * l.getElement(2, 0));
      b.setElement(1, (2 * i) + 2, dG.getElement(1, i) * l.getElement(2, 1));
      b.setElement(2, (2 * i) + 2, dG.getElement(2, i) * l.getElement(2, 2));
      b.setElement(3, (2 * i) + 2,
          dG.getElement(1, i) * l.getElement(2, 0) + dG.getElement(0, i) * l.getElement(2, 1));
      b.setElement(4, (2 * i) + 2,
          dG.getElement(2, i) * l.getElement(2, 0) + dG.getElement(0, i) * l.getElement(2, 2));
      b.setElement(5, (2 * i) + 2,
          dG.getElement(2, i) * l.getElement(2, 1) + dG.getElement(1, i) * l.getElement(2, 2));
    }

    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix c = new IMatrix(6, 6);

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
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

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
    c.setElement(4, 4, 1.0 / gxz);
    c.setElement(5, 5, 1.0 / gyz);

    return c;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getComplianceTensor(IMatrix e) {
    Tensor c = new Tensor(4);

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
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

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

    c.setElement(0, 8, 1.0 / gxz);
    c.setElement(2, 6, 1.0 / gxz);
    c.setElement(8, 0, 1.0 / gxz);
    c.setElement(6, 2, 1.0 / gxz);

    c.setElement(4, 8, 1.0 / gyz);
    c.setElement(5, 7, 1.0 / gyz);
    c.setElement(8, 4, 1.0 / gyz);
    c.setElement(7, 5, 1.0 / gyz);

    return c;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(6, 6);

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
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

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

    // all non-zero elastic constants are set
    d.setElement(0, 0, ax * ex);
    d.setElement(0, 1, ay * ex);
    d.setElement(0, 2, az * ex);

    d.setElement(1, 0, bx * ey);
    d.setElement(1, 1, by * ey);
    d.setElement(1, 2, bz * ey);

    d.setElement(2, 0, cx * ez);
    d.setElement(2, 1, cy * ez);
    d.setElement(2, 2, cz * ez);

    d.setElement(3, 3, gxy / k);
    d.setElement(4, 4, gxz / k);
    d.setElement(5, 5, gyz / k);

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
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

    double delta = (1.0 - vxy * vyx - vyz * vzy - vzx * vxz - 2 * vxy * vyz * vzx) / (ex * ey * ez);

    s.setElement(0, 0, (1 - vyz * vzy) / (ey * ez * delta));
    s.setElement(1, 1, (vyx + -vzx * vyz) / (ey * ez * delta));
    s.setElement(2, 2, (vzx + -vyx * vzy) / (ey * ez * delta));

    s.setElement(3, 3, (vxy + vxz * vzy) / (ez * ex * delta));
    s.setElement(4, 4, (1 - vzx * vxz) / (ez * ex * delta));
    s.setElement(5, 5, (vzy + vzx * vxy) / (ez * ex * delta));

    s.setElement(6, 6, (vxz + vxy * vyz) / (ex * ey * delta));
    s.setElement(7, 7, (vyz + vxz * vyx) / (ex * ey * delta));
    s.setElement(8, 8, (1 - vxy * vyx) / (ex * ey * delta));

    s.setElement(0, 4, gxy);
    s.setElement(1, 3, gxy);
    s.setElement(4, 0, gxy);
    s.setElement(3, 1, gxy);

    s.setElement(0, 8, gxz);
    s.setElement(2, 6, gxz);
    s.setElement(8, 0, gxz);
    s.setElement(6, 2, gxz);

    s.setElement(4, 8, gyz);
    s.setElement(5, 7, gyz);
    s.setElement(8, 4, gyz);
    s.setElement(7, 5, gyz);

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix s = new IMatrix(6, 6);

    s.setElement(0, 0, tensor.getElement(0, 0));
    s.setElement(0, 1, tensor.getElement(1, 1));
    s.setElement(0, 2, tensor.getElement(2, 2));
    s.setElement(0, 3, tensor.getElement(0, 1));
    s.setElement(0, 4, tensor.getElement(0, 2));
    s.setElement(0, 5, tensor.getElement(1, 2));

    s.setElement(1, 0, tensor.getElement(3, 3));
    s.setElement(1, 1, tensor.getElement(4, 4));
    s.setElement(1, 2, tensor.getElement(5, 5));
    s.setElement(1, 3, tensor.getElement(3, 4));
    s.setElement(1, 4, tensor.getElement(3, 5));
    s.setElement(1, 5, tensor.getElement(4, 5));

    s.setElement(2, 0, tensor.getElement(6, 6));
    s.setElement(2, 1, tensor.getElement(7, 7));
    s.setElement(2, 2, tensor.getElement(8, 8));
    s.setElement(2, 3, tensor.getElement(6, 7));
    s.setElement(2, 4, tensor.getElement(6, 8));
    s.setElement(2, 5, tensor.getElement(7, 8));

    s.setElement(3, 0, tensor.getElement(0, 3));
    s.setElement(3, 1, tensor.getElement(1, 4));
    s.setElement(3, 2, tensor.getElement(2, 5));
    s.setElement(3, 3, tensor.getElement(0, 4));
    s.setElement(3, 4, tensor.getElement(0, 5));
    s.setElement(3, 5, tensor.getElement(1, 5));

    s.setElement(4, 0, tensor.getElement(0, 6));
    s.setElement(4, 1, tensor.getElement(1, 7));
    s.setElement(4, 2, tensor.getElement(2, 8));
    s.setElement(4, 3, tensor.getElement(0, 7));
    s.setElement(4, 4, tensor.getElement(0, 8));
    s.setElement(4, 5, tensor.getElement(1, 8));

    s.setElement(5, 0, tensor.getElement(3, 6));
    s.setElement(5, 1, tensor.getElement(4, 7));
    s.setElement(5, 2, tensor.getElement(5, 8));
    s.setElement(5, 3, tensor.getElement(3, 7));
    s.setElement(5, 4, tensor.getElement(3, 8));
    s.setElement(5, 5, tensor.getElement(4, 8));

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
    s.setElement(0, 2, a.getElement(0, 4));
    s.setElement(1, 2, a.getElement(0, 5));

    s.setElement(3, 3, a.getElement(1, 0));
    s.setElement(4, 4, a.getElement(1, 1));
    s.setElement(5, 5, a.getElement(1, 2));
    s.setElement(3, 4, a.getElement(1, 3));
    s.setElement(3, 5, a.getElement(1, 4));
    s.setElement(4, 5, a.getElement(1, 5));

    s.setElement(6, 6, a.getElement(2, 0));
    s.setElement(7, 7, a.getElement(2, 1));
    s.setElement(8, 8, a.getElement(2, 2));
    s.setElement(6, 7, a.getElement(2, 3));
    s.setElement(6, 8, a.getElement(2, 4));
    s.setElement(7, 8, a.getElement(2, 5));

    s.setElement(0, 3, a.getElement(3, 0));
    s.setElement(1, 4, a.getElement(3, 1));
    s.setElement(2, 5, a.getElement(3, 2));
    s.setElement(0, 4, a.getElement(3, 3));
    s.setElement(0, 5, a.getElement(3, 4));
    s.setElement(1, 5, a.getElement(3, 5));

    s.setElement(0, 6, a.getElement(4, 0));
    s.setElement(1, 7, a.getElement(4, 1));
    s.setElement(2, 8, a.getElement(4, 2));
    s.setElement(0, 7, a.getElement(4, 3));
    s.setElement(0, 8, a.getElement(4, 4));
    s.setElement(1, 8, a.getElement(4, 5));

    s.setElement(3, 6, a.getElement(5, 0));
    s.setElement(4, 7, a.getElement(5, 1));
    s.setElement(5, 8, a.getElement(5, 2));
    s.setElement(3, 7, a.getElement(5, 3));
    s.setElement(3, 8, a.getElement(5, 4));
    s.setElement(4, 8, a.getElement(5, 5));

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(3, (3 * (n.getSize())));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        matrixN.setElement(j, (3 * i) + j, (n.getElement(i)));
      }
    }
    return matrixN;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 6;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 6;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // "sigmaXX", "sigmaYY", "sigmaZZ", "tauXY", "tauXZ", "tauYZ"
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Szz", "Stress_Sxy", "Stress_Sxz",
        "Stress_Syz" };
    // String[] dLabels = {"\u03c3xx", "\u03c3yy", "\u03c3zz", "\u03c3xy", "\u03c3xz", "\u03c3yz"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // "epsilonXX", "epsilonYY", "epsilonZZ", "gammaXY", "gammaXZ", "gammaYZ"
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_ezz", "Strain_2exy", "Strain_2exz",
        "Strain_2eyz" };
    // String[] dLabels = {"\u03b5xx", "\u03b5yy", "\u03b5zz", "2\u03b5xy", "2\u03b5xz",
    // "2\u03b5yz"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    return jacobian.determinantLU();
  }

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates.
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    return jacobian;
  }

  /**
   * Return the inverse of jacobian matrix.
   * 
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  protected IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(3, 3);

    b.setElement(0, 0, (((a.getElement(1, 1)) * (a.getElement(2, 2)))
        - ((a.getElement(1, 2)) * (a.getElement(2, 1)))));
    b.setElement(0, 1, (-1) * (((a.getElement(1, 0)) * (a.getElement(2, 2)))
        - ((a.getElement(1, 2)) * (a.getElement(2, 0)))));
    b.setElement(0, 2, (((a.getElement(1, 0)) * (a.getElement(2, 1)))
        - ((a.getElement(1, 1)) * (a.getElement(2, 0)))));
    b.setElement(1, 0, (-1) * (((a.getElement(0, 1)) * (a.getElement(2, 2)))
        - ((a.getElement(0, 2)) * (a.getElement(2, 1)))));
    b.setElement(1, 1, (((a.getElement(0, 0)) * (a.getElement(2, 2)))
        - ((a.getElement(0, 2)) * (a.getElement(2, 0)))));
    b.setElement(1, 2, (-1) * (((a.getElement(0, 0)) * (a.getElement(2, 1)))
        - ((a.getElement(0, 1)) * (a.getElement(2, 0)))));
    b.setElement(2, 0, (((a.getElement(0, 1)) * (a.getElement(1, 2)))
        - ((a.getElement(0, 2)) * (a.getElement(1, 1)))));
    b.setElement(2, 1, (-1) * (((a.getElement(0, 0)) * (a.getElement(1, 2)))
        - ((a.getElement(0, 2)) * (a.getElement(1, 0)))));
    b.setElement(2, 2, (((a.getElement(0, 0)) * (a.getElement(1, 1)))
        - ((a.getElement(0, 1)) * (a.getElement(1, 0)))));

    b.transpose();
    b.setScale((1.0 / (a.determinantLU())));

    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getGeometricOperator(IVector n) {
    IMatrix matrixN = new IMatrix(3, (3 * (n.getSize())));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        matrixN.setElement(j, ((3 * i) + j), (n.getElement(i)));
      }
    }
    return matrixN;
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
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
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

    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(6);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(2, 2));
    vec.setElement(3, a.getElement(0, 1) * 2.0);
    vec.setElement(4, a.getElement(0, 2) * 2.0);
    vec.setElement(5, a.getElement(1, 2) * 2.0);
    return vec;
  }

  /** {@inheritDoc} */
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

  /** {@inheritDoc} */
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(6);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(2, 2));
    vec.setElement(3, a.getElement(0, 1));
    vec.setElement(4, a.getElement(0, 2));
    vec.setElement(5, a.getElement(1, 2));
    return vec;
  }

  /** {@inheritDoc} */
  @Override
  public IVector reducedVector(IVector a) {
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(2, a.getElement(2, 2));
    vector.setElement(3, a.getElement(0, 1) * 2.0);
    vector.setElement(4, a.getElement(0, 2) * 2.0);
    vector.setElement(5, a.getElement(1, 2) * 2.0);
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
    vector.setElement(4, a.getElement(0, 2));
    vector.setElement(5, a.getElement(1, 2));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return 1.0;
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
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

    // [ l1 m1 n1 ] eigenvector 1
    // eigenVectors = [ l2 m2 n2 ] eigenvector 2
    // [ l3 m3 n3 ] eigenvector 3

    // transfomation = [ l1*l1 m1*m1 n1*n1 l1*m1 l1*n1 m1*n1 ]
    // [ l2*l2 m2*m2 n2*n2 l2*m2 l2*n2 m2*n2 ]
    // [ l3*l3 m3*m3 n3*n3 l3*m3 l3*n3 m3*n3 ]
    // [ 2*l1*l2 2*m1*m2 2*n1*n2 l1*m2+l2*m1 n1*l2+n2*l1 m1*n2+m2*n1 ]
    // [ 2*l3*l1 2*m3*m1 2*n3*n1 l3*m1+l1*m3 n3*l1+n1*l3 m3*n1+m1*n3 ]
    // [ 2*l2*l3 2*m2*m3 2*n2*n3 l2*m3+l3*m2 n2*l3+n3*l2 m2*n3+m3*n2 ]

    IMatrix te = new IMatrix(6, 6);
    te.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
    te.setElement(0, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
    te.setElement(0, 2, eigenVectors.getElement(0, 2) * eigenVectors.getElement(0, 2));
    te.setElement(0, 3, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));
    te.setElement(0, 4, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 2));
    te.setElement(0, 5, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 2));

    te.setElement(1, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
    te.setElement(1, 1, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
    te.setElement(1, 2, eigenVectors.getElement(1, 2) * eigenVectors.getElement(1, 2));
    te.setElement(1, 3, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));
    te.setElement(1, 4, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 2));
    te.setElement(1, 5, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 2));

    te.setElement(2, 0, eigenVectors.getElement(2, 0) * eigenVectors.getElement(2, 0));
    te.setElement(2, 1, eigenVectors.getElement(2, 1) * eigenVectors.getElement(2, 1));
    te.setElement(2, 2, eigenVectors.getElement(2, 2) * eigenVectors.getElement(2, 2));
    te.setElement(2, 3, eigenVectors.getElement(2, 0) * eigenVectors.getElement(2, 1));
    te.setElement(2, 4, eigenVectors.getElement(2, 0) * eigenVectors.getElement(2, 2));
    te.setElement(2, 5, eigenVectors.getElement(2, 1) * eigenVectors.getElement(2, 2));

    te.setElement(3, 0, 2.0 * eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
    te.setElement(3, 1, 2.0 * eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
    te.setElement(3, 2, 2.0 * eigenVectors.getElement(0, 2) * eigenVectors.getElement(1, 2));
    te.setElement(3, 3, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1)
        + eigenVectors.getElement(1, 0) * eigenVectors.getElement(0, 1));
    te.setElement(3, 4, eigenVectors.getElement(0, 2) * eigenVectors.getElement(1, 0)
        + eigenVectors.getElement(1, 2) * eigenVectors.getElement(0, 0));
    te.setElement(3, 5, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 2)
        + eigenVectors.getElement(1, 1) * eigenVectors.getElement(0, 2));

    te.setElement(4, 0, 2.0 * eigenVectors.getElement(2, 0) * eigenVectors.getElement(0, 0));
    te.setElement(4, 1, 2.0 * eigenVectors.getElement(2, 1) * eigenVectors.getElement(0, 1));
    te.setElement(4, 2, 2.0 * eigenVectors.getElement(2, 2) * eigenVectors.getElement(0, 2));
    te.setElement(4, 3, eigenVectors.getElement(2, 0) * eigenVectors.getElement(0, 1)
        + eigenVectors.getElement(0, 0) * eigenVectors.getElement(2, 1));
    te.setElement(4, 4, eigenVectors.getElement(2, 2) * eigenVectors.getElement(0, 0)
        + eigenVectors.getElement(0, 2) * eigenVectors.getElement(2, 0));
    te.setElement(4, 5, eigenVectors.getElement(2, 1) * eigenVectors.getElement(0, 2)
        + eigenVectors.getElement(0, 1) * eigenVectors.getElement(2, 2));

    te.setElement(5, 0, 2.0 * eigenVectors.getElement(1, 0) * eigenVectors.getElement(2, 0));
    te.setElement(5, 1, 2.0 * eigenVectors.getElement(1, 1) * eigenVectors.getElement(2, 1));
    te.setElement(5, 2, 2.0 * eigenVectors.getElement(1, 2) * eigenVectors.getElement(2, 2));
    te.setElement(5, 3, eigenVectors.getElement(1, 0) * eigenVectors.getElement(2, 1)
        + eigenVectors.getElement(2, 0) * eigenVectors.getElement(1, 1));
    te.setElement(5, 4, eigenVectors.getElement(1, 2) * eigenVectors.getElement(2, 0)
        + eigenVectors.getElement(2, 2) * eigenVectors.getElement(1, 0));
    te.setElement(5, 5, eigenVectors.getElement(1, 1) * eigenVectors.getElement(2, 2)
        + eigenVectors.getElement(2, 1) * eigenVectors.getElement(1, 2));

    return te;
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
  public IVector getDeviatoricDualInternalVariable(IVector s) {
    IVector deviatoric = new IVector(6);
    double p = (s.getElement(0) + s.getElement(1) + s.getElement(2)) / 3.0;
    deviatoric.setElement(0, s.getElement(0) - p);
    deviatoric.setElement(1, s.getElement(1) - p);
    deviatoric.setElement(2, s.getElement(2) - p);
    deviatoric.setElement(3, s.getElement(3));
    deviatoric.setElement(4, s.getElement(4));
    deviatoric.setElement(5, s.getElement(5));
    return deviatoric;
  }

  /**
   * @param e e
   * @param b b
   * @return deviatoric internal variable
   */
  public IVector getDeviatoricInternalVariable(IVector e, IMatrix b) {
    IVector deviatoric = new IVector(4);
    double p = (e.getElement(0) + e.getElement(1) + e.getElement(2)) / 3.0;
    deviatoric.setElement(0, e.getElement(0) - p);
    deviatoric.setElement(1, e.getElement(1) - p);
    deviatoric.setElement(2, e.getElement(2) - p);
    deviatoric.setElement(3, e.getElement(3));
    deviatoric.setElement(4, e.getElement(4));
    deviatoric.setElement(5, e.getElement(5));
    return deviatoric;
  }

  /**
   * Returns the Lame's First Parameter for Solid.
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
    double s4 = dev.getElement(4);
    double s5 = dev.getElement(5);
    return (-(s1 * s2 - s5 * s5) - (s0 * s2 - s4 * s4) - (s0 * s1 - s3 * s3));
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdJ2dSIG(IVector s) {
    IVector derivate = new IVector(6);
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);
    double s4 = s.getElement(4);
    double s5 = s.getElement(5);

    derivate.setElement(0, (2.0 * s0 - s1 - s2) / 3.0);
    derivate.setElement(1, (2.0 * s1 - s0 - s2) / 3.0);
    derivate.setElement(2, (2.0 * s2 - s0 - s1) / 3.0);
    derivate.setElement(3, (2.0 * s3));
    derivate.setElement(4, (2.0 * s4));
    derivate.setElement(5, (2.0 * s5));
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
    double s4 = dev.getElement(4);
    double s5 = dev.getElement(5);
    return (s0 * (s1 * s2 - s5 * s5) - s3 * (s3 * s2 - s5 * s4) + s4 * (s3 * s5 - s1 * s4));
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdJ3dSIG(IVector s) {
    IVector derivate = new IVector(6);
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);
    double s4 = s.getElement(4);
    double s5 = s.getElement(5);

    double dJ3dsx = (4.0 * s1 * s2 + 2.0 * s0 * (s0 - s1 - s2) - s1 * s1 - s2 * s2
        + 3.0 * (s3 * s3 + s4 * s4 - 2.0 * s5 * s5)) / 9.0;
    double dJ3dsy = (4.0 * s0 * s2 + 2.0 * s1 * (s1 - s0 - s2) - s0 * s0 - s2 * s2
        + 3.0 * (s3 * s3 + s5 * s5 - 2.0 * s4 * s4)) / 9.0;
    double dJ3dsz = (4.0 * s0 * s1 + 2.0 * s2 * (s2 - s0 - s1) - s0 * s0 - s1 * s1
        + 3.0 * (s4 * s4 + s5 * s5 - 2.0 * s3 * s3)) / 9.0;
    double dJ3dsxy = (s3 * (s0 + s1 - 2.0 * s2) + 3.0 * s4 * s5) * 2.0 / 3.0;
    double dJ3dsxz = (s4 * (s0 + s2 - 2.0 * s1) + 3.0 * s3 * s5) * 2.0 / 3.0;
    double dJ3dsyz = (s5 * (s1 + s2 - 2.0 * s0) + 3.0 * s3 * s4) * 2.0 / 3.0;

    derivate.setElement(0, dJ3dsx);
    derivate.setElement(1, dJ3dsy);
    derivate.setElement(2, dJ3dsz);
    derivate.setElement(3, dJ3dsxy);
    derivate.setElement(4, dJ3dsxz);
    derivate.setElement(5, dJ3dsyz);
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
    double s4 = s.getElement(4);
    double s5 = s.getElement(5);
    return ((s1 * s2 - s5 * s5) + (s0 * s2 - s4 * s4) + (s0 * s1 - s3 * s3));
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdI2dSIG(IVector s) {
    IVector derivate = new IVector(6);
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);
    double s4 = s.getElement(4);
    double s5 = s.getElement(5);

    derivate.setElement(0, (s1 + s2));
    derivate.setElement(1, (s0 + s2));
    derivate.setElement(2, (s0 + s1));
    derivate.setElement(3, -2.0 * s3);
    derivate.setElement(4, -2.0 * s4);
    derivate.setElement(5, -2.0 * s5);
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public double getI3(IVector s) {
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);
    double s4 = s.getElement(4);
    double s5 = s.getElement(5);
    return (s0 * (s1 * s2 - s5 * s5) - s3 * (s3 * s2 - s5 * s4) + s4 * (s3 * s5 - s1 * s4));
  }

  /** {@inheritDoc} */
  @Override
  public IVector getdI3dSIG(IVector s) {
    IVector derivate = new IVector(6);
    double s0 = s.getElement(0);
    double s1 = s.getElement(1);
    double s2 = s.getElement(2);
    double s3 = s.getElement(3);
    double s4 = s.getElement(4);
    double s5 = s.getElement(5);

    derivate.setElement(0, s1 * s2 - s5 * s5);
    derivate.setElement(1, s0 * s2 - s4 * s4);
    derivate.setElement(2, s0 * s1 - s3 * s3);
    derivate.setElement(3, 2.0 * (s4 * s5 - s2 * s3));
    derivate.setElement(4, 2.0 * (s3 * s5 - s1 * s4));
    derivate.setElement(5, 2.0 * (s3 * s4 - s0 * s5));
    return derivate;
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");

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
    } else if (s.trim().equals("Dz")) {
      return 2;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("Dz")) {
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
  public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix expandMatrix(IMatrix a) {
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reducedMatrix(IMatrix a) {
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n,
      IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix invertJacobian;
    IMatrix dG = new IMatrix(3, d.getNumCol());
    IMatrix b = new IMatrix(9, (3 * nNos));
    IMatrix bTilde = new IMatrix(3, 3 * nNos - 2);

    invertJacobian = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(invertJacobian, d);

    for (int i = 0; i < nNos; i++) {
      bTilde.setElement(0, 3 * i, dG.getElement(0, i)); // du/dx
      bTilde.setElement(1, 3 * i, dG.getElement(1, i)); // dv/dy
      bTilde.setElement(2, 3 * i, dG.getElement(2, i)); // dw/dz
    }

    bTilde.copySubMatrix(0, 0, 3, 3 * nNos - 2, 0, 0, b);
    bTilde.copySubMatrix(0, 0, 3, 3 * nNos - 2, 3, 1, b);
    bTilde.copySubMatrix(0, 0, 3, 3 * nNos - 2, 6, 2, b);

    return b;

  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {

    IMatrix mat = new IMatrix(9, 9);
    IMatrix matTilde = new IMatrix(3, 3);

    matTilde.setElement(0, 0, a.getElement(0));
    matTilde.setElement(0, 1, a.getElement(3));
    matTilde.setElement(0, 2, a.getElement(4));
    matTilde.setElement(1, 0, a.getElement(3));
    matTilde.setElement(1, 1, a.getElement(1));
    matTilde.setElement(1, 2, a.getElement(5));
    matTilde.setElement(2, 0, a.getElement(4));
    matTilde.setElement(2, 1, a.getElement(5));
    matTilde.setElement(2, 2, a.getElement(2));

    matTilde.copySubMatrix(0, 0, 3, 3, 0, 0, mat);
    matTilde.copySubMatrix(0, 0, 3, 3, 3, 3, mat);
    matTilde.copySubMatrix(0, 0, 3, 3, 6, 6, mat);

    return mat;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      IMatrix u) {
    IMatrix ucn = new IMatrix(c.getNumRow(), c.getNumCol());
    ucn.add(c, u);
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    IMatrix t = this.getTransformationMatrix(d, ucn);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, ucn);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, ucn, u);
    this.modifyInternalVariablesOperator(matrixB1, null);

    IVector displ2 = t.mul(displ);
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ2);
    IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ2);
    nonLinearIntVar.scale(-0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;

  }

  /** {@inheritDoc} */
  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    IMatrix t = this.getTransformationMatrix(d, c);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, c);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, c, u);
    this.modifyInternalVariablesOperator(matrixB1, null);

    IVector displ2 = t.mul(displ);
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ2);
    IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ2);
    nonLinearIntVar.scale(0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;

  }

  /** {@inheritDoc} */
  @Override
  public IVector getPrincipalDualInternalVariables(IVector s) {
    double a = -this.getI1(s);
    double b = this.getI2(s);
    double c = -this.getI3(s);
    LinearEquationSystems sel = new LinearEquationSystems();
    IVector principalStress = sel.cardanMethod(a, b, c);
    return principalStress;
  }

  /** {@inheritDoc} */
  public BooleanPointValues getTemperatureAffectedInternalVariables() {
    BooleanPointValues temperatureAffectedInternalVariables = new BooleanPointValues();
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(false);
    temperatureAffectedInternalVariables.addPointValue(false);
    temperatureAffectedInternalVariables.addPointValue(false);
    return temperatureAffectedInternalVariables;
  }
}
