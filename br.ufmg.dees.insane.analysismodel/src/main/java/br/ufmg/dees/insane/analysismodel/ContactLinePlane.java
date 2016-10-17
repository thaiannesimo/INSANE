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

import java.util.ArrayList;

/**
 * A class representing a Line Contact analysis model with 2 DFO.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since September 2012,last modified August 2012
 */

public class ContactLinePlane extends ContactAnalysisModel {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public int getNdf() {
    return 2;
  }

  /** {@inheritDoc} */
  public int getNumberOfDOF(int n) {
    return n * this.getNdf();
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "ContactLinePlane";
  }

  /** {@inheritDoc} */
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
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
    if (d.trim().equals("Dx") || d.trim().equals("Dy")) {
      b = true;
    }
    return b;
  }

  /**
   * {@inheritDoc}
   */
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
  public int getDominion() {
    return 2;
  }

  /** {@inheritDoc} */
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {

    IMatrix dL = new IMatrix(1, (int) (dl.getNumCol() * 0.5));
    for (int i = 0; i < dL.getNumCol(); i++) {

      dL.setElement(0, i, dl.getElement(0, i));
    }

    IMatrix cNodais = new IMatrix((int) (cN.getNumRow() * 0.5), 2);

    for (int i = 0; i < cNodais.getNumRow(); i++) {
      cNodais.setElement(i, 0, cN.getElement(i, 0));
      cNodais.setElement(i, 1, cN.getElement(i, 1));
    }

    IMatrix t = new IMatrix(2 * cN.getNumRow(), 2 * cN.getNumRow());

    IVector cosines = new IVector(this.getDominion());
    IVector layerCoor = cNodais.toVectorByColumn();
    IMatrix aux = dL;

    IMatrix derivedShape = new IMatrix(this.getDominion(), layerCoor.getSize());
    derivedShape.add(aux, 0, 0);
    derivedShape.add(aux, 1, cNodais.getNumRow());
    if (this.getDominion() > 2) {
      derivedShape.add(aux, 2, cNodais.getNumRow() * 2);
    }
    cosines = derivedShape.mul(layerCoor);

    double scale = Math
        .sqrt(cosines.getElement(0) * cosines.getElement(0) + cosines.getElement(1) * cosines.getElement(1));

    cosines.scale(1 / scale);

    double sin = cosines.getElement(1);
    double cos = cosines.getElement(0);

    // One node transformation matrix
    IMatrix r = new IMatrix(2, 2);
    r.setElement(0, 0, cos);
    r.setElement(0, 1, sin);
    r.setElement(1, 0, -sin);
    r.setElement(1, 1, cos);

    for (int i = 0; i < cN.getNumRow(); i++) {
      r.copySubMatrix(0, 0, 2, 2, 2 * i, 2 * i, t);
    }

    return t;

  }

  /** {@inheritDoc} */
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {

    IMatrix matrixN = getStateVariablesOperator(d, n, c);

    IMatrix a = new IMatrix(2, 4);
    a.setZero();
    a.setElement(0, 0, -1);
    a.setElement(0, 2, 1);

    a.setElement(1, 1, -1);
    a.setElement(1, 3, 1);

    IMatrix b = new IMatrix(2, this.getNumberOfDOF(c.getNumRow()));
    b.setZero();
    b.mul(a, matrixN);
    return b;
  }

  /** {@inheritDoc} */
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {

    IMatrix dL = new IMatrix(1, (int) (dl.getNumCol() * 0.5));
    for (int i = 0; i < dL.getNumCol(); i++) {

      dL.setElement(0, i, dl.getElement(0, i));
    }

    IMatrix cNodais = new IMatrix((int) (cN.getNumRow() * 0.5), 2);

    for (int i = 0; i < cNodais.getNumRow(); i++) {
      cNodais.setElement(i, 0, cN.getElement(i, 0));
      cNodais.setElement(i, 1, cN.getElement(i, 1));
    }

    IMatrix jacobian = new IMatrix(dL.getNumRow(), cNodais.getNumCol());
    jacobian.mul(dL, cNodais);
    double j = 0;
    for (int i = 0; i < jacobian.getNumCol(); i++) {
      j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
    }

    return Math.sqrt(j);

  }

  /** {@inheritDoc} */
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return gps.getArea();
  }

  /** {@inheritDoc} */
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Sxx", "Stress_Syy" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_exx", "Strain_eyy" };
    return dLabels;
  }

  /** {@inheritDoc} */
  public int getNumberOfInternalVariables() {
    return 2;
  }

  /** {@inheritDoc} */
  public int getNumberOfDualInternalVariables() {
    return 2;
  }

  /** {@inheritDoc} */
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(2, 2);
    d.setElement(0, 0, e.getElement(0, 0));
    d.setElement(1, 1, e.getElement(1, 1));
    return d;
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

  /** {@inheritDoc} */
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {

    IMatrix matrixN = new IMatrix(4, this.getNumberOfDOF(n.getSize()));
    matrixN.setZero();

    IMatrix l = new IMatrix(2, n.getSize());
    l.setZero();
    for (int i = 0; i < l.getNumRow(); i++) {
      int inter2 = 0;
      int inter = i;
      for (int j = inter; j < (int) (l.getNumCol()); j = j + 2) {
        l.setElement(i, j, n.getElement(inter2));
        inter2++;
      }
    }

    IMatrix m = new IMatrix(2, n.getSize());
    m.setZero();
    for (int i = 0; i < l.getNumRow(); i++) {
      int inter2 = (int) (n.getSize() * 0.5);
      int inter = i;
      for (int j = inter; j < (int) (l.getNumCol()); j = j + 2) {
        m.setElement(i, j, n.getElement(inter2));
        inter2++;
      }
    }

    matrixN.add(l, 0, 0);
    matrixN.add(m, 2, (int) (this.getNumberOfDOF(n.getSize()) * 0.5));

    return matrixN;
  }

}
