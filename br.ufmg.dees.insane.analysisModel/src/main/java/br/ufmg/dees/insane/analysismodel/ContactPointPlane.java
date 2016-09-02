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
 * A class representing a Bond analysis model in 2D.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since September 2012,last modified August 2012
 */

public class ContactPointPlane extends ContactAnalysisModel {

  private static final long serialVersionUID = 1L;
  private double orientation2 = 0;

  /** {@inheritDoc} */
  public int getNdf() {
    return 2;
  }

  /**
   * @return the orientation
   */
  public double getOrientation() {
    return orientation2;
  }

  /**
   * @param orientation the orientation to set
   */
  public void setOrientation(double orientation) {
    this.orientation2 = orientation;
  }

  /** {@inheritDoc} */
  public int getNumberOfDOF(int n) {
    int dof = n * this.getNdf();
    return dof;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "ContactPointPlane";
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
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy")) {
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
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  public int getDominion() {
    return 2;
  }

  /** {@inheritDoc} */
  public IMatrix getTransformationMatrix(double orientation, IMatrix cn) {

    IMatrix t = new IMatrix(2 * cn.getNumRow(), 2 * cn.getNumRow());
    double sin = Math.sin(Math.toRadians(orientation));
    double cos = Math.cos(Math.toRadians(orientation));

    // One node transformation matrix
    IMatrix r = new IMatrix(2, 2);
    r.setElement(0, 0, cos);
    r.setElement(0, 1, sin);
    r.setElement(1, 0, -sin);
    r.setElement(1, 1, cos);

    for (int i = 0; i < cn.getNumRow(); i++) {
      r.copySubMatrix(0, 0, 2, 2, 2 * i, 2 * i, t);
    }

    return t;
  }

  /** {@inheritDoc} */
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /** {@inheritDoc} */
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(2, 4);
    b.setZero();
    b.setElement(0, 0, -1);
    b.setElement(0, 2, 1);
    b.setElement(1, 1, -1);
    b.setElement(1, 3, 1);

    return b;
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
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    return 0.5;
  }

  /** {@inheritDoc} */
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    return s.scale2(gps.getArea());
  }

  /** {@inheritDoc} */
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    IMatrix b = e.scale2(gps.getArea());
    return b;
  }

  /** {@inheritDoc} */
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(2, 2);
    d.setElement(0, 0, e.getElement(0, 0));
    d.setElement(1, 1, e.getElement(1, 1));
    return d;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix t = new IMatrix(2 * cN.getNumRow(), 2 * cN.getNumRow());
    t.setIdentity();
    return t;
  }
}
