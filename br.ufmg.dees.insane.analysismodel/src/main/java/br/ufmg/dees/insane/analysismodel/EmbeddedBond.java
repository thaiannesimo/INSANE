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
 * A class representing a Line Contact analysis model with 3 DFO.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since September 2012,last modified August 2012
 */

public class EmbeddedBond extends AnalysisModel {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public int getNdf() {
    return 1;
  }

  /** {@inheritDoc} */
  public int getNumberOfDOF(int n) {
    return n * this.getNdf();
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "EmbeddedBond";
  }

  /** {@inheritDoc} */
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("w");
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
    if (d.trim().equals("w")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  public int getDOFindex(String s, int nDOF) {
    if (s.trim().equals("w")) {
      return 2;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  public int getDominion() {
    return 1;
  }

  /** {@inheritDoc} */
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {

    IMatrix prov = new IMatrix(this.getNumberOfDOF(cN.getNumRow()),
        this.getNumberOfDOF(cN.getNumRow()));
    prov.setIdentity();
    return prov;
  }

  /** {@inheritDoc} */
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {

    IMatrix bB = new IMatrix(1, d.getNumCol());
    IMatrix derivedShapeFunction = d;
    bB.add(derivedShapeFunction);
    return bB;

  }

  /** {@inheritDoc} */
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return gps.getArea();
  }

  /** {@inheritDoc} */
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_tauxx" };
    return dLabels;
  }

  /** {@inheritDoc} */
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "wxx" };
    return dLabels;
  }

  /** {@inheritDoc} */
  public int getNumberOfInternalVariables() {
    return 1;
  }

  /** {@inheritDoc} */
  public int getNumberOfDualInternalVariables() {
    return 1;
  }

  /** {@inheritDoc} */
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(1, 1);
    d.setElement(0, 0, e.getElement(0, 0));
    return d;
  }

  /** {@inheritDoc} */
  public IMatrix getTransformationMatrix(IMatrix angle) {
    return null;
  }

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

    matrixN.add(l, 0, 0);
    matrixN.add(l, 2, (int) (this.getNumberOfDOF(n.getSize()) * 0.5));

    return matrixN;

  }

  /** {@inheritDoc} */
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix geoOp = new IMatrix(3, n1.getSize() * 3);
    for (int i = 0; i < (n1.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        geoOp.setElement(j, (3 * i) + j, n1.getElement(i));
      }
    }
    geoOp.scale(0.5);
    return geoOp;
  }

  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    // TODO Auto-generated method stub
    return e;
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    return s;
  };

}
