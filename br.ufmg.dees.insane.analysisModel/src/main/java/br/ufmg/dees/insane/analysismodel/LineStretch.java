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
 * A class representing a unidimensional line analysis model for microstretch continuum.
 * 
 * @author Jamile Fuina
 * @since 18/06/2008
 */
public class LineStretch extends Micromorphic {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a unidimensional line analysis model for microstretch continuum.
   */
  public LineStretch() {
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "LineStretch";
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("MS");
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
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("MS")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public int getDOFindex(String s, int nDOF) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("MS")) {
      return 1;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 2 * n;
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 1;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
    IMatrix t = new IMatrix(this.getNumberOfDOF(cn.getNumRow()),
        this.getNumberOfDOF(cn.getNumRow()));
    t.setIdentity();
    return t;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(1, d.getNumCol());
    IMatrix b = new IMatrix(3, (2 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (2 * i), dG.getElement(0, i));
      b.setElement(1, ((2 * i) + 1), n.getElement(i));
      b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);
    double g = e.getElement(3, 3);
    double elast = e.getElement(0, 0);
    double ni = e.getElement(0, 1);
    double h = e.getElement(3, 4);
    double c = e.getElement(3, 5);
    double aux = (c * c * (1.0 + ni) * (1.0 - 2.0 * ni) + elast * h * (1.0 - ni))
        / ((1.0 + ni) * (1.0 - 2.0 * ni) * h);
    d.setElement(0, 0, aux);
    d.setElement(0, 1, c);
    d.setElement(1, 0, c);
    d.setElement(1, 1, h);
    d.setElement(2, 2, 2.0 * g);
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    double la = p.getElement(4, 5);
    int nNos = (e.getNumCol()) / 2;
    for (int i = 0; i < nNos; i++) {
      e.setElement(2, ((2 * i) + 1), la * (e.getElement(2, ((2 * i) + 1))));
    }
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
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(2, 2 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 2; j++) {
        matrixN.setElement(j, (2 * i) + j, n.getElement(i));
      }
    }
    return matrixN;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // GAMMAxx, PHI, PHIx*La
    String[] dLabels = { "Strain_gxx", "Strain_fi", "Strain_fi x La" };
    // String[] dLabels = {"\u03b3xx", "\u03c6", "\u03c6xLa"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx, PSI, LAMBDAx/La
    String[] dLabels = { "Stress_Sxx", "Stress_Ps", "Stress_Lbx/La" };
    // String[] dLabels = {"\u03c3xx", "\u03c8", "\u03bbx/La"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol());
    jacobian.mul(dl, cN);
    double j = 0;
    for (int i = 0; i < jacobian.getNumCol(); i++) {
      j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
    }
    return Math.sqrt(j);
  }

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates.
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol());
    jacobian.mul(dl, cN);
    return jacobian;
  }

  /**
   * Returns the inverse of jacobian matrix.
   * 
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  protected IMatrix invertJacobian(IMatrix a) {
    double inv = 1.0 / a.getElement(0, 0);
    IMatrix b = new IMatrix(1, 1);
    b.setElement(0, 0, inv);
    return (b);
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
    return 1.0;
  }

  /** {@inheritDoc} */
  @Override
  public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
    double[] angles = { 0, 0, 0 };
    return angles;
  }

}
