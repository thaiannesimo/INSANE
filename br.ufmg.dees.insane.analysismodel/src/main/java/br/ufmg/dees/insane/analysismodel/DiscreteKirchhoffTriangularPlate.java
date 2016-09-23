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
public class DiscreteKirchhoffTriangularPlate extends KirchhoffPlate implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {

    double x1 = c.getElement(0, 0);
    double x2 = c.getElement(1, 0);
    double x3 = c.getElement(2, 0);
    double y1 = c.getElement(0, 1);
    double y2 = c.getElement(1, 1);
    double y3 = c.getElement(2, 1);
    double x12 = x1 - x2;
    double x23 = x2 - x3;
    double x31 = x3 - x1;
    double y12 = y1 - y2;
    double y23 = y2 - y3;
    double y31 = y3 - y1;
    double l12 = Math.sqrt(x12 * x12 + y12 * y12);
    double l23 = Math.sqrt(x23 * x23 + y23 * y23);
    double l31 = Math.sqrt(x31 * x31 + y31 * y31);
    double a4 = -x23 / (l23 * l23);
    double a5 = -x31 / (l31 * l31);
    double a6 = -x12 / (l12 * l12);
    double b4 = 0.75 * x23 * y23 / (l23 * l23);
    double b5 = 0.75 * x31 * y31 / (l31 * l31);
    double b6 = 0.75 * x12 * y12 / (l12 * l12);
    double c4 = (0.25 * x23 * x23 - 0.5 * y23 * y23) / (l23 * l23);
    double c5 = (0.25 * x31 * x31 - 0.5 * y31 * y31) / (l31 * l31);
    double c6 = (0.25 * x12 * x12 - 0.5 * y12 * y12) / (l12 * l12);
    double d4 = -y23 / (l23 * l23);
    double d5 = -y31 / (l31 * l31);
    double d6 = -y12 / (l12 * l12);
    double e4 = (-0.5 * x23 * x23 + 0.25 * y23 * y23) / (l23 * l23);
    double e5 = (-0.5 * x31 * x31 + 0.25 * y31 * y31) / (l31 * l31);
    double e6 = (-0.5 * x12 * x12 + 0.25 * y12 * y12) / (l12 * l12);

    double n1qsi = d.getElement(0, 0);
    double n2qsi = d.getElement(0, 2);
    double n3qsi = d.getElement(0, 4);
    double n4qsi = d.getElement(0, 3);
    double n5qsi = d.getElement(0, 5);
    double n6qsi = d.getElement(0, 1);
    double n1eta = d.getElement(1, 0);
    double n2eta = d.getElement(1, 2);
    double n3eta = d.getElement(1, 4);
    double n4eta = d.getElement(1, 3);
    double n5eta = d.getElement(1, 5);
    double n6eta = d.getElement(1, 1);

    double h1xqsi = 1.5 * (a6 * n6qsi - a5 * n5qsi);
    double h2xqsi = b5 * n5qsi + b6 * n6qsi;
    double h3xqsi = n1qsi - c5 * n5qsi - c6 * n6qsi;
    double h4xqsi = 1.5 * (a4 * n4qsi - a6 * n6qsi);
    double h5xqsi = b6 * n6qsi + b4 * n4qsi;
    double h6xqsi = n2qsi - c6 * n6qsi - c4 * n4qsi;
    double h7xqsi = 1.5 * (a5 * n5qsi - a4 * n4qsi);
    double h8xqsi = b4 * n4qsi + b5 * n5qsi;
    double h9xqsi = n3qsi - c4 * n4qsi - c5 * n5qsi;

    double h1xeta = 1.5 * (a6 * n6eta - a5 * n5eta);
    double h2xeta = b5 * n5eta + b6 * n6eta;
    double h3xeta = n1eta - c5 * n5eta - c6 * n6eta;
    double h4xeta = 1.5 * (a4 * n4eta - a6 * n6eta);
    double h5xeta = b6 * n6eta + b4 * n4eta;
    double h6xeta = n2eta - c6 * n6eta - c4 * n4eta;
    double h7xeta = 1.5 * (a5 * n5eta - a4 * n4eta);
    double h8xeta = b4 * n4eta + b5 * n5eta;
    double h9xeta = n3eta - c4 * n4eta - c5 * n5eta;

    double h1yqsi = 1.5 * (d6 * n6qsi - d5 * n5qsi);
    double h2yqsi = -n1qsi + e5 * n5qsi + e6 * n6qsi;
    double h3yqsi = -b5 * n5qsi - b6 * n6qsi;
    double h4yqsi = 1.5 * (d4 * n4qsi - d6 * n6qsi);
    double h5yqsi = -n2qsi + e6 * n6qsi + e4 * n4qsi;
    double h6yqsi = -b6 * n6qsi - b4 * n4qsi;
    double h7yqsi = 1.5 * (d5 * n5qsi - d4 * n4qsi);
    double h8yqsi = -n3qsi + e4 * n4qsi + e5 * n5qsi;
    double h9yqsi = -b4 * n4qsi - b5 * n5qsi;

    double h1yeta = 1.5 * (d6 * n6eta - d5 * n5eta);
    double h2yeta = -n1eta + e5 * n5eta + e6 * n6eta;
    double h3yeta = -b5 * n5eta - b6 * n6eta;
    double h4yeta = 1.5 * (d4 * n4eta - d6 * n6eta);
    double h5yeta = -n2eta + e6 * n6eta + e4 * n4eta;
    double h6yeta = -b6 * n6eta - b4 * n4eta;
    double h7yeta = 1.5 * (d5 * n5eta - d4 * n4eta);
    double h8yeta = -n3eta + e4 * n4eta + e5 * n5eta;
    double h9yeta = -b4 * n4eta - b5 * n5eta;

    IMatrix b = new IMatrix(3, 9);
    b.setElement(0, 0, y31 * h1xqsi + y12 * h1xeta);
    b.setElement(0, 2, y31 * h2xqsi + y12 * h2xeta);
    b.setElement(0, 1, y31 * h3xqsi + y12 * h3xeta);
    b.setElement(0, 3, y31 * h4xqsi + y12 * h4xeta);
    b.setElement(0, 5, y31 * h5xqsi + y12 * h5xeta);
    b.setElement(0, 4, y31 * h6xqsi + y12 * h6xeta);
    b.setElement(0, 6, y31 * h7xqsi + y12 * h7xeta);
    b.setElement(0, 8, y31 * h8xqsi + y12 * h8xeta);
    b.setElement(0, 7, y31 * h9xqsi + y12 * h9xeta);

    b.setElement(1, 0, -x31 * h1yqsi - x12 * h1yeta);
    b.setElement(1, 2, -x31 * h2yqsi - x12 * h2yeta);
    b.setElement(1, 1, -x31 * h3yqsi - x12 * h3yeta);
    b.setElement(1, 3, -x31 * h4yqsi - x12 * h4yeta);
    b.setElement(1, 5, -x31 * h5yqsi - x12 * h5yeta);
    b.setElement(1, 4, -x31 * h6yqsi - x12 * h6yeta);
    b.setElement(1, 6, -x31 * h7yqsi - x12 * h7yeta);
    b.setElement(1, 8, -x31 * h8yqsi - x12 * h8yeta);
    b.setElement(1, 7, -x31 * h9yqsi - x12 * h9yeta);

    b.setElement(2, 0, -x31 * h1xqsi - x12 * h1xeta + y31 * h1yqsi + y12 * h1yeta);
    b.setElement(2, 2, -x31 * h2xqsi - x12 * h2xeta + y31 * h2yqsi + y12 * h2yeta);
    b.setElement(2, 1, -x31 * h3xqsi - x12 * h3xeta + y31 * h3yqsi + y12 * h3yeta);
    b.setElement(2, 3, -x31 * h4xqsi - x12 * h4xeta + y31 * h4yqsi + y12 * h4yeta);
    b.setElement(2, 5, -x31 * h5xqsi - x12 * h5xeta + y31 * h5yqsi + y12 * h5yeta);
    b.setElement(2, 4, -x31 * h6xqsi - x12 * h6xeta + y31 * h6yqsi + y12 * h6yeta);
    b.setElement(2, 6, -x31 * h7xqsi - x12 * h7xeta + y31 * h7yqsi + y12 * h7yeta);
    b.setElement(2, 8, -x31 * h8xqsi - x12 * h8xeta + y31 * h8yqsi + y12 * h8yeta);
    b.setElement(2, 7, -x31 * h9xqsi - x12 * h9xeta + y31 * h9yqsi + y12 * h9yeta);

    b.scale(1.0 / (x31 * y12 - x12 * y31));

    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(3, 9);
    int cont = 0;
    for (int i = 0; i < 5; i = i + 2) {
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
    IMatrix cNmod = new IMatrix(6, 2);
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
    cNmod.setElement(5, 0, (cN.getElement(2, 0) + cN.getElement(0, 0)) / 2.0);
    cNmod.setElement(5, 1, (cN.getElement(2, 1) + cN.getElement(0, 1)) / 2.0);
    jacobian.mul(dl, cNmod);
    double detJ = jacobian.determinantLU();
    return detJ;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDampingMatrix(IMatrix cn, double[] properties) {
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMassMatrix(IMatrix cn, double[] properties) {
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStiffnessMatrix(IMatrix cn, double[] properties) {
    return null;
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
    return "DiscreteKirchhoffTriangularPlate";
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 3 * n;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(9, 9);
    transf.setIdentity();
    return transf;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix n = new IMatrix(3, 9);
    for (int i = 0; i < 3; i++) {
      n.setElement(0, i * 3, n1.getElement(i));
      n.setElement(1, (i * 3) + 1, n1.getElement(i));
      n.setElement(2, (i * 3) + 2, n1.getElement(i));
    }
    return n;
  }

}
