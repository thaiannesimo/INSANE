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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;

/**
 * A class representing a Line Contact analysis model with 3 DFO.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012
 */

public class ContactLineSolid extends ContactAnalysisModel {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public int getNdf() {
    return 3;
  }

  /** {@inheritDoc} */
  public int getNumberOfDOF(int n) {
    return n * this.getNdf();
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "ContactLineSolid";
  }

  /** {@inheritDoc} */
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");
    return spv;
  }

  /** {@inheritDoc} */
  public ArrayList<StringPointValues> getDOFLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDOFLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  /** {@inheritDoc} */
  public boolean containsDOFlabel(String d) {
    boolean b = false;
    if (d.trim().equals("Dx") || d.trim().equals("Dy") || d.trim().equals("Dz")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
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
  public int getDominion() {
    return 3;
  }

  /** {@inheritDoc} */
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {

    IMatrix tn = new IMatrix(3, 3);
    tn.setZero();

    IMatrix t = new IMatrix(cN.getNumRow() * 3, cN.getNumRow() * 3);
    tn.setZero();

    int aux = (int) (cN.getNumRow() * 0.5);
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(aux, 0), cN.getElement(aux, 1),
        cN.getElement(aux, 2));

    double c = point1.distance(point2);
    double l = ((cN.getElement(aux, 0) - cN.getElement(0, 0)) / c);
    double m = ((cN.getElement(aux, 1) - cN.getElement(0, 1)) / c);
    double n = ((cN.getElement(aux, 2) - cN.getElement(0, 2)) / c);
    double d = Math.sqrt(Math.pow(l, 2) + Math.pow(m, 2));

    if (n != 1 && n != -1) {
      tn.setElement(0, 0, l);
      tn.setElement(0, 1, m);
      tn.setElement(0, 2, n);

      tn.setElement(1, 0, -m / d);
      tn.setElement(1, 1, l / d);
      tn.setElement(1, 2, 0);

      tn.setElement(2, 0, -l * n / d);
      tn.setElement(2, 1, -m * n / d);
      tn.setElement(2, 2, d);

    }

    if (l == 0 && m == 0) {
      if (n == 1) {
        tn.setElement(0, 2, 1);
        tn.setElement(1, 1, 1);
        tn.setElement(2, 0, -1);
      } else {
        tn.setElement(0, 2, -1);
        tn.setElement(1, 1, 1);
        tn.setElement(2, 0, 1);
      }

    }

    int index = 0;
    for (int i = 0; i < cN.getNumRow(); i++) {
      t.add(tn, index, index);
      index = index + 3;
    }

    return t;
  }

  /** {@inheritDoc} */
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {

    IMatrix matrixN = getStateVariablesOperator(d, n, c);

    IMatrix a = new IMatrix(3, 6);
    a.setZero();
    a.setElement(0, 0, -1);
    a.setElement(0, 3, 1);

    a.setElement(1, 1, -1);
    a.setElement(1, 4, 1);

    a.setElement(2, 2, -1);
    a.setElement(2, 5, 1);

    IMatrix b = new IMatrix(3, this.getNumberOfDOF(c.getNumRow()));
    b.setZero();
    b.mul(a, matrixN);

    return b;

  }

  /** {@inheritDoc} */
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {

    int aux = (int) (cN.getNumRow() * 0.5);
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(aux, 0), cN.getElement(aux, 1),
        cN.getElement(aux, 2));

    double l = point1.distance(point2);

    double j = 0.5 * l;
    return j;
  }

  /** {@inheritDoc} */
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return gps.getArea();
  }

  /** {@inheritDoc} */
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Szz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_ezz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  public int getNumberOfInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  public int getNumberOfDualInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);
    d.setElement(0, 0, e.getElement(0, 0));
    d.setElement(1, 1, e.getElement(1, 1));
    d.setElement(2, 2, e.getElement(2, 2));
    return d;
  }

  /** {@inheritDoc} */
  public IMatrix getTransformationMatrix(IMatrix angle) {
    return null;
  }

  /** {@inheritDoc} */
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {

    IMatrix matrixN = new IMatrix(6, this.getNumberOfDOF(n.getSize()));
    matrixN.setZero();

    IMatrix l = new IMatrix(3, n.getSize() * 3 / 2);
    l.setZero();
    for (int i = 0; i < l.getNumRow(); i++) {
      int inter2 = 0;
      int inter = i;
      for (int j = inter; j < (int) (l.getNumCol()); j = j + 3) {
        l.setElement(i, j, n.getElement(inter2));
        inter2++;
      }
    }

    IMatrix m = new IMatrix(3, n.getSize() * 3 / 2);
    m.setZero();
    for (int i = 0; i < l.getNumRow(); i++) {
      int inter2 = (int) (n.getSize() * 0.5);
      int inter = i;
      for (int j = inter; j < (int) (l.getNumCol()); j = j + 3) {
        m.setElement(i, j, n.getElement(inter2));
        inter2++;
      }
    }

    matrixN.add(l, 0, 0);
    int index = (int) (this.getNumberOfDOF(n.getSize()) * 0.5);
    matrixN.add(m, 3, index);
    return matrixN;
  }

  /** {@inheritDoc} */
  public IMatrix getGeometricOperator(IVector n1) {

    IMatrix geoOp = new IMatrix(3, 3 * n1.getSize());
    for (int i = 0; i < (n1.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        geoOp.setElement(j, (3 * i) + j, n1.getElement(i));
      }
    }
    geoOp.scale(0.5);
    return geoOp;
  };
}
