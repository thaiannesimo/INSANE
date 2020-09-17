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
 * A class representing a Bond analysis model in 1D.
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012,last modified July 2012
 */

public class ContactPointLine extends ContactAnalysisModel {

  private static final long serialVersionUID = 1L;

  @Override
  public int getNdf() {
    return 1;
  }

  @Override
  public int getNumberOfDof(int n) {
    int dof = n * this.getNdf();
    return dof;
  }

  @Override
  public String getLabel() {
    return "ContactPointLine";
  }

  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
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
  public boolean containsDofLabel(String d) {
    boolean b = false;
    if (d.trim().equals("Dx")) {
      b = true;
    }
    return b;
  }

  @Override
  public int getDofIndex(String s, int nDof) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else {
      return -1;
    }
  }

  @Override
  public int getDominion() {
    return 1;
  }

  /**
   * Returns Transformation Matrix.
   * @param angle angle
   * @return Transformation Matrix
   */
  public IMatrix getTransformationMatrix(IMatrix angle) {
    IMatrix t = new IMatrix(2, 2);
    t.setIdentity();
    return t;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix t = new IMatrix(2, 2);
    t.setIdentity();
    return t;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(1, 2);
    b.setElement(0, 0, -1);
    b.setElement(0, 1, 1);
    return b;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Sxx" };
    return dLabels;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_exx" };
    return dLabels;
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 1;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 1;
  }

  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    return 1.0;
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    return s;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(1, 1);
    d.setElement(0, 0, e.getElement(0, 0));
    return d;
  }
  
}