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
 * A class representing a Bond analysis model in 3D.
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since September 2012,last modified August 2012
 */

public class ContactPointSolid extends ContactAnalysisModel {

  private static final long serialVersionUID = 1L;

  @Override
  public int getNdf() {
    return 3;
  }

  @Override
  public int getNumberOfDof(int n) {
    int dof = n * this.getNdf();
    return dof;
  }

  @Override
  public String getLabel() {
    return "ContactPointSolid";
  }

  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");
    return spv;
  }

  @Override
  public ArrayList<StringPointValues> getDofLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDofLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  @Override
  public boolean containsDofLabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("Dz")) {
      b = true;
    }
    return b;
  }

  @Override
  public int getDofIndex(String s, int nDof) {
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

  @Override
  public int getDominion() {
    return 3;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix t = new IMatrix(6, 6);
    t.setIdentity();
    return t;
  }

  /**
   * Returns Transformation Matrix.
   * @param angles angles
   * @return Transformation Matrix
   */
  public IMatrix getTransformationMatrix(IMatrix angles) {

    IMatrix t = new IMatrix(3, 3);
    t.setZero();

    double l = Math.cos(angles.getElement(0, 0));
    double m = Math.cos(angles.getElement(0, 0));
    double n = Math.cos(angles.getElement(0, 0));
    double d = Math.sqrt(Math.pow(l, 2) + Math.pow(m, 2));

    if (n != 1 && n != -1) {
      t.setElement(0, 0, l);
      t.setElement(0, 1, m);
      t.setElement(0, 2, n);

      t.setElement(1, 0, -m / d);
      t.setElement(1, 1, l / d);
      t.setElement(1, 2, 0);

      t.setElement(2, 0, l * n / d);
      t.setElement(2, 1, m * n / d);
      t.setElement(2, 2, d);

      t.setElement(3, 3, l);
      t.setElement(3, 4, m);
      t.setElement(3, 5, n);

      t.setElement(4, 3, -m / d);
      t.setElement(4, 4, l / d);
      t.setElement(4, 5, 0);

      t.setElement(5, 3, l * n / d);
      t.setElement(5, 4, m * n / d);
      t.setElement(5, 5, d);

    }

    if (l == 0 && m == 0) {
      if (n == 1) {
        t.setElement(0, 2, 1);
        t.setElement(1, 1, 1);
        t.setElement(2, 0, -1);
      } else {
        t.setElement(0, 2, -1);
        t.setElement(1, 1, 1);
        t.setElement(2, 0, 1);
      }

    }

    return t;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(3, 6);
    b.setZero();
    b.setElement(0, 0, -1);
    b.setElement(0, 3, 1);
    b.setElement(1, 1, -1);
    b.setElement(1, 4, 1);
    b.setElement(2, 2, -1);
    b.setElement(2, 5, 1);

    return b;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Szz" };
    return dLabels;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_ezz" };
    return dLabels;
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 3;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 3;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);
    d.setElement(0, 0, e.getElement(0, 0));
    d.setElement(1, 1, e.getElement(1, 1));
    d.setElement(2, 2, e.getElement(2, 2));
    return d;
  }

  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    return 1.0;
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    return s;
  }

}