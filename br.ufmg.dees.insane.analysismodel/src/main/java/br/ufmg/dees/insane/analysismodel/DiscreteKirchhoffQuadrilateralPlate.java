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
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a shell.
 * 
 * @author Flavio Ajeje, Roque Pitangueira
 * @since 15/03/2009
 */
public class DiscreteKirchhoffQuadrilateralPlate extends KirchhoffPlate implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {

    double x1 = c.getElement(0, 0);
    double x2 = c.getElement(1, 0);
    double x3 = c.getElement(2, 0);
    double x4 = c.getElement(3, 0);
    double y1 = c.getElement(0, 1);
    double y2 = c.getElement(1, 1);
    double y3 = c.getElement(2, 1);
    double y4 = c.getElement(3, 1);
    double x12 = x1 - x2;
    double x23 = x2 - x3;
    double x34 = x3 - x4;
    double x41 = x4 - x1;
    double y12 = y1 - y2;
    double y23 = y2 - y3;
    double y34 = y3 - y4;
    double y41 = y4 - y1;
    double l12 = Math.sqrt(x12 * x12 + y12 * y12);
    double l23 = Math.sqrt(x23 * x23 + y23 * y23);
    double l34 = Math.sqrt(x34 * x34 + y34 * y34);
    double l41 = Math.sqrt(x41 * x41 + y41 * y41);
    double a5 = -x12 / (l12 * l12);
    double a6 = -x23 / (l23 * l23);
    double a7 = -x34 / (l34 * l34);
    double a8 = -x41 / (l41 * l41);
    double b5 = 0.75 * x12 * y12 / (l12 * l12);
    double b6 = 0.75 * x23 * y23 / (l23 * l23);
    double b7 = 0.75 * x34 * y34 / (l34 * l34);
    double b8 = 0.75 * x41 * y41 / (l41 * l41);
    double c5 = (0.25 * Math.pow(x12, 2) - 0.5 * Math.pow(y12, 2)) / (l12 * l12);
    double c6 = (0.25 * Math.pow(x23, 2) - 0.5 * Math.pow(y23, 2)) / (l23 * l23);
    double c7 = (0.25 * Math.pow(x34, 2) - 0.5 * Math.pow(y34, 2)) / (l34 * l34);
    double c8 = (0.25 * Math.pow(x41, 2) - 0.5 * Math.pow(y41, 2)) / (l41 * l41);
    double d5 = -y12 / (l12 * l12);
    double d6 = -y23 / (l23 * l23);
    double d7 = -y34 / (l34 * l34);
    double d8 = -y41 / (l41 * l41);
    double e5 = (-0.5 * Math.pow(x12, 2) + 0.25 * Math.pow(y12, 2)) / (l12 * l12);
    double e6 = (-0.5 * Math.pow(x23, 2) + 0.25 * Math.pow(y23, 2)) / (l23 * l23);
    double e7 = (-0.5 * Math.pow(x34, 2) + 0.25 * Math.pow(y34, 2)) / (l34 * l34);
    double e8 = (-0.5 * Math.pow(x41, 2) + 0.25 * Math.pow(y41, 2)) / (l41 * l41);

    double n1qsi = d.getElement(0, 0);
    double n2qsi = d.getElement(0, 2);
    double n3qsi = d.getElement(0, 4);
    double n4qsi = d.getElement(0, 6);
    double n5qsi = d.getElement(0, 1);
    double n6qsi = d.getElement(0, 3);
    double n7qsi = d.getElement(0, 5);
    double n8qsi = d.getElement(0, 7);
    double n1eta = d.getElement(1, 0);
    double n2eta = d.getElement(1, 2);
    double n3eta = d.getElement(1, 4);
    double n4eta = d.getElement(1, 6);
    double n5eta = d.getElement(1, 1);
    double n6eta = d.getElement(1, 3);
    double n7eta = d.getElement(1, 5);
    double n8eta = d.getElement(1, 7);

    IMatrix j = this.getJacobianMatrix(d, c);
    double detJ = j.getElement(0, 0) * j.getElement(1, 1) - j.getElement(1, 0) * j.getElement(0, 1);
    double j11 = j.getElement(1, 1) / detJ;
    double j12 = -j.getElement(0, 1) / detJ;
    double j21 = -j.getElement(1, 0) / detJ;
    double j22 = j.getElement(0, 0) / detJ;

    double h1xqsi = 1.5 * (a5 * n5qsi - a8 * n8qsi);
    double h2xqsi = b5 * n5qsi + b8 * n8qsi;
    double h3xqsi = n1qsi - c5 * n5qsi - c8 * n8qsi;
    double h4xqsi = 1.5 * (a6 * n6qsi - a5 * n5qsi);
    double h5xqsi = b6 * n6qsi + b5 * n5qsi;
    double h6xqsi = n2qsi - c6 * n6qsi - c5 * n5qsi;
    double h7xqsi = 1.5 * (a7 * n7qsi - a6 * n6qsi);
    double h8xqsi = b7 * n7qsi + b6 * n6qsi;
    double h9xqsi = n3qsi - c7 * n7qsi - c6 * n6qsi;
    double h10xqsi = 1.5 * (a8 * n8qsi - a7 * n7qsi);
    double h11xqsi = b8 * n8qsi + b7 * n7qsi;
    double h12xqsi = n4qsi - c8 * n8qsi - c7 * n7qsi;

    double h1xeta = 1.5 * (a5 * n5eta - a8 * n8eta);
    double h2xeta = b5 * n5eta + b8 * n8eta;
    double h3xeta = n1eta - c5 * n5eta - c8 * n8eta;
    double h4xeta = 1.5 * (a6 * n6eta - a5 * n5eta);
    double h5xeta = b6 * n6eta + b5 * n5eta;
    double h6xeta = n2eta - c6 * n6eta - c5 * n5eta;
    double h7xeta = 1.5 * (a7 * n7eta - a6 * n6eta);
    double h8xeta = b7 * n7eta + b6 * n6eta;
    double h9xeta = n3eta - c7 * n7eta - c6 * n6eta;
    double h10xeta = 1.5 * (a8 * n8eta - a7 * n7eta);
    double h11xeta = b8 * n8eta + b7 * n7eta;
    double h12xeta = n4eta - c8 * n8eta - c7 * n7eta;

    double h1yqsi = 1.5 * (d5 * n5qsi - d8 * n8qsi);
    double h2yqsi = -n1qsi + e5 * n5qsi + e8 * n8qsi;
    double h3yqsi = -b5 * n5qsi - b8 * n8qsi;
    double h4yqsi = 1.5 * (d6 * n6qsi - d5 * n5qsi);
    double h5yqsi = -n2qsi + e6 * n6qsi + e5 * n5qsi;
    double h6yqsi = -b6 * n6qsi - b5 * n5qsi;
    double h7yqsi = 1.5 * (d7 * n7qsi - d6 * n6qsi);
    double h8yqsi = -n3qsi + e7 * n7qsi + e6 * n6qsi;
    double h9yqsi = -b7 * n7qsi - b6 * n6qsi;
    double h10yqsi = 1.5 * (d8 * n8qsi - d7 * n7qsi);
    double h11yqsi = -n4qsi + e8 * n8qsi + e7 * n7qsi;
    double h12yqsi = -b8 * n8qsi - b7 * n7qsi;

    double h1yeta = 1.5 * (d5 * n5eta - d8 * n8eta);
    double h2yeta = -n1eta + e5 * n5eta + e8 * n8eta;
    double h3yeta = -b5 * n5eta - b8 * n8eta;
    double h4yeta = 1.5 * (d6 * n6eta - d5 * n5eta);
    double h5yeta = -n2eta + e6 * n6eta + e5 * n5eta;
    double h6yeta = -b6 * n6eta - b5 * n5eta;
    double h7yeta = 1.5 * (d7 * n7eta - d6 * n6eta);
    double h8yeta = -n3eta + e7 * n7eta + e6 * n6eta;
    double h9yeta = -b7 * n7eta - b6 * n6eta;
    double h10yeta = 1.5 * (d8 * n8eta - d7 * n7eta);
    double h11yeta = -n4eta + e8 * n8eta + e7 * n7eta;
    double h12yeta = -b8 * n8eta - b7 * n7eta;

    IMatrix b = new IMatrix(3, 12);
    b.setElement(0, 0, j11 * h1xqsi + j12 * h1xeta);
    b.setElement(0, 2, j11 * h2xqsi + j12 * h2xeta);
    b.setElement(0, 1, j11 * h3xqsi + j12 * h3xeta);
    b.setElement(0, 3, j11 * h4xqsi + j12 * h4xeta);
    b.setElement(0, 5, j11 * h5xqsi + j12 * h5xeta);
    b.setElement(0, 4, j11 * h6xqsi + j12 * h6xeta);
    b.setElement(0, 6, j11 * h7xqsi + j12 * h7xeta);
    b.setElement(0, 8, j11 * h8xqsi + j12 * h8xeta);
    b.setElement(0, 7, j11 * h9xqsi + j12 * h9xeta);
    b.setElement(0, 9, j11 * h10xqsi + j12 * h10xeta);
    b.setElement(0, 11, j11 * h11xqsi + j12 * h11xeta);
    b.setElement(0, 10, j11 * h12xqsi + j12 * h12xeta);

    b.setElement(1, 0, j21 * h1yqsi + j22 * h1yeta);
    b.setElement(1, 2, j21 * h2yqsi + j22 * h2yeta);
    b.setElement(1, 1, j21 * h3yqsi + j22 * h3yeta);
    b.setElement(1, 3, j21 * h4yqsi + j22 * h4yeta);
    b.setElement(1, 5, j21 * h5yqsi + j22 * h5yeta);
    b.setElement(1, 4, j21 * h6yqsi + j22 * h6yeta);
    b.setElement(1, 6, j21 * h7yqsi + j22 * h7yeta);
    b.setElement(1, 8, j21 * h8yqsi + j22 * h8yeta);
    b.setElement(1, 7, j21 * h9yqsi + j22 * h9yeta);
    b.setElement(1, 9, j21 * h10yqsi + j22 * h10yeta);
    b.setElement(1, 11, j21 * h11yqsi + j22 * h11yeta);
    b.setElement(1, 10, j21 * h12yqsi + j22 * h12yeta);

    b.setElement(2, 0, j11 * h1yqsi + j12 * h1yeta + j21 * h1xqsi + j22 * h1xeta);
    b.setElement(2, 2, j11 * h2yqsi + j12 * h2yeta + j21 * h2xqsi + j22 * h2xeta);
    b.setElement(2, 1, j11 * h3yqsi + j12 * h3yeta + j21 * h3xqsi + j22 * h3xeta);
    b.setElement(2, 3, j11 * h4yqsi + j12 * h4yeta + j21 * h4xqsi + j22 * h4xeta);
    b.setElement(2, 5, j11 * h5yqsi + j12 * h5yeta + j21 * h5xqsi + j22 * h5xeta);
    b.setElement(2, 4, j11 * h6yqsi + j12 * h6yeta + j21 * h6xqsi + j22 * h6xeta);
    b.setElement(2, 6, j11 * h7yqsi + j12 * h7yeta + j21 * h7xqsi + j22 * h7xeta);
    b.setElement(2, 8, j11 * h8yqsi + j12 * h8yeta + j21 * h8xqsi + j22 * h8xeta);
    b.setElement(2, 7, j11 * h9yqsi + j12 * h9yeta + j21 * h9xqsi + j22 * h9xeta);
    b.setElement(2, 9, j11 * h10yqsi + j12 * h10yeta + j21 * h10xqsi + j22 * h10xeta);
    b.setElement(2, 11, j11 * h11yqsi + j12 * h11yeta + j21 * h11xqsi + j22 * h11xeta);
    b.setElement(2, 10, j11 * h12yqsi + j12 * h12yeta + j21 * h12xqsi + j22 * h12xeta);

    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(3, 12);
    int cont = 0;
    for (int i = 0; i < 7; i = i + 2) {
      matrixN.setElement(0, i + cont, n.getElement(i));
      matrixN.setElement(1, i + 1 + cont, n.getElement(i));
      matrixN.setElement(2, i + 2 + cont, n.getElement(i));
      cont = cont + 1;
    }
    return matrixN;
  }

  /** {@inheritDoc} */
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {

    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    IMatrix cNmod = new IMatrix(8, 2);
    cNmod.setElement(0, 0, cN.getElement(0, 0));
    cNmod.setElement(0, 1, cN.getElement(0, 1));
    cNmod.setElement(1, 0, (cN.getElement(1, 0) + cN.getElement(0, 0)) / 2.0);
    cNmod.setElement(1, 1, (cN.getElement(1, 1) + cN.getElement(0, 1)) / 2.0);
    cNmod.setElement(2, 0, cN.getElement(1, 0));
    cNmod.setElement(2, 1, cN.getElement(1, 1));
    cNmod.setElement(3, 0, (cN.getElement(2, 0) + cN.getElement(1, 0)) / 2.0);
    cNmod.setElement(3, 1, (cN.getElement(2, 1) + cN.getElement(1, 1)) / 2.0);
    cNmod.setElement(4, 0, cN.getElement(2, 0));
    cNmod.setElement(4, 1, cN.getElement(2, 1));
    cNmod.setElement(5, 0, (cN.getElement(3, 0) + cN.getElement(2, 0)) / 2.0);
    cNmod.setElement(5, 1, (cN.getElement(3, 1) + cN.getElement(2, 1)) / 2.0);
    cNmod.setElement(6, 0, cN.getElement(3, 0));
    cNmod.setElement(6, 1, cN.getElement(3, 1));
    cNmod.setElement(7, 0, (cN.getElement(3, 0) + cN.getElement(0, 0)) / 2.0);
    cNmod.setElement(7, 1, (cN.getElement(3, 1) + cN.getElement(0, 1)) / 2.0);

    jacobian.mul(dl, cNmod);
    double detJ = jacobian.determinantLU();
    return detJ;
  }

  /**
   * Returns the jacobian matrix according to analysis model type.
   * 
   * @param dl The matrix containing local derivates of shape functions.
   * @param cN The matrix containing the nodal coordinates in cartesian system.
   * @return The jacobian matrix according to analysis model type.
   */
  private IMatrix getJacobianMatrix(IMatrix dl, IMatrix cN) {

    IMatrix jac = new IMatrix(this.getDominion(), this.getDominion());
    IMatrix cNmod = new IMatrix(8, 2);
    cNmod.setElement(0, 0, cN.getElement(0, 0));
    cNmod.setElement(0, 1, cN.getElement(0, 1));
    cNmod.setElement(1, 0, (cN.getElement(1, 0) + cN.getElement(0, 0)) / 2.0);
    cNmod.setElement(1, 1, (cN.getElement(1, 1) + cN.getElement(0, 1)) / 2.0);
    cNmod.setElement(2, 0, cN.getElement(1, 0));
    cNmod.setElement(2, 1, cN.getElement(1, 1));
    cNmod.setElement(3, 0, (cN.getElement(2, 0) + cN.getElement(1, 0)) / 2.0);
    cNmod.setElement(3, 1, (cN.getElement(2, 1) + cN.getElement(1, 1)) / 2.0);
    cNmod.setElement(4, 0, cN.getElement(2, 0));
    cNmod.setElement(4, 1, cN.getElement(2, 1));
    cNmod.setElement(5, 0, (cN.getElement(3, 0) + cN.getElement(2, 0)) / 2.0);
    cNmod.setElement(5, 1, (cN.getElement(3, 1) + cN.getElement(2, 1)) / 2.0);
    cNmod.setElement(6, 0, cN.getElement(3, 0));
    cNmod.setElement(6, 1, cN.getElement(3, 1));
    cNmod.setElement(7, 0, (cN.getElement(3, 0) + cN.getElement(0, 0)) / 2.0);
    cNmod.setElement(7, 1, (cN.getElement(3, 1) + cN.getElement(0, 1)) / 2.0);

    jac.mul(dl, cNmod);
    return jac;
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
  public String getLabel() {
    return "DiscreteKirchhoffQuadrilateralPlate";
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 3 * n;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(12, 12);
    transf.setIdentity();
    return transf;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDampingMatrix(IMatrix cn, double[] properties) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMassMatrix(IMatrix cn, double[] properties) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStiffnessMatrix(IMatrix cn, double[] properties) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix n = new IMatrix(3, 12);
    for (int i = 0; i < 4; i++) {
      n.setElement(0, i * 3, n1.getElement(i));
      n.setElement(1, (i * 3) + 1, n1.getElement(i));
      n.setElement(2, (i * 3) + 2, n1.getElement(i));
    }
    return n;
  }

}
