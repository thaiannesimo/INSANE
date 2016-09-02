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
 * A class representing analysis model referring to the rectangular plate-bending element
 * nonconforming of four node developed by Melosh, Zienkiewicz and Cheung, called MZC.
 * 
 * @author Samir Silva
 * @since 26/07/2006
 */
public class MZCKirchhoffPlate extends KirchhoffPlate implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new MZCKirchhoffPlate.
   */
  public MZCKirchhoffPlate() {
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(3, n.getSize());
    for (int i = 0; i < n.getSize(); i++) {
      b.setElement(0, i, -d2.getElement(0, i));
      b.setElement(1, i, -d2.getElement(1, i));
      b.setElement(2, i, -2.0 * d2.getElement(2, i));
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      IMatrix u) {
    IMatrix b = new IMatrix(3, n.getSize());
    for (int i = 0; i < n.getSize(); i++) {
      b.setElement(0, i, -d2.getElement(0, i));
      b.setElement(1, i, -d2.getElement(1, i));
      b.setElement(2, i, -2 * d2.getElement(2, i));
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "MZCKirchhoffPlate";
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
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dz") || s.trim().equals("Rx") || s.trim().equals("Rz")) {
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
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix n = new IMatrix(3, 12);
    for (int i = 0; i < 4; i++) {
      n.setElement(0, i * 3, n1.getElement(i));
      n.setElement(1, (i * 3) + 1, n1.getElement(i));
      n.setElement(2, (i * 3) + 2, n1.getElement(i));
    }
    return n;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStiffnessMatrix(IMatrix cN, double[] properties) {
    int numberOfDegreesOfFreedom = this.getDOFLabels(1).get(0).getSize() * cN.getNumRow();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    double a1 = (Math.abs(cN.getElement(1, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(3, 0) - cN.getElement(2, 0))) / 4;
    double a2 = (Math.abs(cN.getElement(1, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(3, 1) - cN.getElement(2, 1))) / 4;
    double b1 = (Math.abs(cN.getElement(3, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(2, 1) - cN.getElement(1, 1))) / 4;
    double b2 = (Math.abs(cN.getElement(3, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(2, 0) - cN.getElement(1, 0))) / 4;

    double a = this.getCte(a1, a2);
    double b = this.getCte(b1, b2);

    double t = properties[0];
    double elast = properties[1];
    double v = properties[2];

    double d = elast * t * t * t / (12 * (1 - (v * v)));

    IMatrix k1 = this.getK1(a, b);
    IMatrix k2 = this.getK2(a, b);
    IMatrix k3 = this.getK3(a, b, v);
    IMatrix k4 = this.getK4(a, b, v);

    for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
      for (int j = 0; j < numberOfDegreesOfFreedom; j++) {
        finalStiffnessMatrix.setElement(i, j, (k1.getElement(i, j) + k2.getElement(i, j)
            + k3.getElement(i, j) + k4.getElement(i, j)));
      }
    }

    finalStiffnessMatrix.setScale(d);
    return (finalStiffnessMatrix);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMassMatrix(IMatrix cN, double[] properties) {
    double a1 = (Math.abs(cN.getElement(1, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(3, 0) - cN.getElement(2, 0))) / 4;
    double a2 = (Math.abs(cN.getElement(1, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(3, 1) - cN.getElement(2, 1))) / 4;
    double b1 = (Math.abs(cN.getElement(3, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(2, 1) - cN.getElement(1, 1))) / 4;
    double b2 = (Math.abs(cN.getElement(3, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(2, 0) - cN.getElement(1, 0))) / 4;

    double a = this.getCte(a1, a2);
    double b = this.getCte(b1, b2);

    double t = properties[0];
    double d = properties[3];

    double c = d * t * a * b / 3150.0;

    IMatrix m = new IMatrix(12, 12);

    m.setElement(0, 0, 1727);
    m.setElement(1, 0, 461 * b);
    m.setElement(1, 1, 160 * b * b);
    m.setElement(2, 0, -461 * a);
    m.setElement(2, 1, -126 * a * b);
    m.setElement(2, 2, 160 * a * a);
    m.setElement(3, 0, 613);
    m.setElement(3, 1, 199 * b);
    m.setElement(3, 2, -274 * a);
    m.setElement(3, 3, 1727);
    m.setElement(4, 0, 199 * b);
    m.setElement(4, 1, 80 * b * b);
    m.setElement(4, 2, -84 * a * b);
    m.setElement(4, 3, 461 * b);
    m.setElement(4, 4, 160 * b * b);
    m.setElement(5, 0, 274 * a);
    m.setElement(5, 1, 84 * a * b);
    m.setElement(5, 2, -120 * a * a);
    m.setElement(5, 3, 461 * a);
    m.setElement(5, 4, 126 * a * b);
    m.setElement(5, 5, 160 * a * a);
    m.setElement(6, 0, 197);
    m.setElement(6, 1, 116 * b);
    m.setElement(6, 2, -116 * a);
    m.setElement(6, 3, 613);
    m.setElement(6, 4, 274 * b);
    m.setElement(6, 5, 199 * a);
    m.setElement(6, 6, 1727);
    m.setElement(7, 0, -116 * b);
    m.setElement(7, 1, -60 * b * b);
    m.setElement(7, 2, 56 * a * b);
    m.setElement(7, 3, -274 * b);
    m.setElement(7, 4, -120 * b * b);
    m.setElement(7, 5, -84 * a * b);
    m.setElement(7, 6, -461 * b);
    m.setElement(7, 7, 160 * b * b);
    m.setElement(8, 0, 116 * a);
    m.setElement(8, 1, 56 * a * b);
    m.setElement(8, 2, -60 * a * a);
    m.setElement(8, 3, 199 * a);
    m.setElement(8, 4, 84 * a * b);
    m.setElement(8, 5, 80 * a * a);
    m.setElement(8, 6, 461 * a);
    m.setElement(8, 7, -126 * a * b);
    m.setElement(8, 8, 160 * a * a);
    m.setElement(9, 0, 613);
    m.setElement(9, 1, 274 * b);
    m.setElement(9, 2, -199 * a);
    m.setElement(9, 3, 197);
    m.setElement(9, 4, 116 * b);
    m.setElement(9, 5, 116 * a);
    m.setElement(9, 6, 613);
    m.setElement(9, 7, -199 * b);
    m.setElement(9, 8, 274 * a);
    m.setElement(9, 9, 1727);
    m.setElement(10, 0, -274 * b);
    m.setElement(10, 1, -120 * b * b);
    m.setElement(10, 2, 84 * a * b);
    m.setElement(10, 3, -116 * b);
    m.setElement(10, 4, -60 * b * b);
    m.setElement(10, 5, -56 * a * b);
    m.setElement(10, 6, -199 * b);
    m.setElement(10, 7, 80 * b * b);
    m.setElement(10, 8, -84 * a * b);
    m.setElement(10, 9, -461 * b);
    m.setElement(10, 10, 160 * b * b);
    m.setElement(11, 0, -199 * a);
    m.setElement(11, 1, -84 * a * b);
    m.setElement(11, 2, 80 * a * a);
    m.setElement(11, 3, -116 * a);
    m.setElement(11, 4, -56 * a * b);
    m.setElement(11, 5, -60 * a * a);
    m.setElement(11, 6, -274 * a);
    m.setElement(11, 7, 84 * a * b);
    m.setElement(11, 8, -120 * a * a);
    m.setElement(11, 9, -461 * a);
    m.setElement(11, 10, 126 * a * b);
    m.setElement(11, 11, 160 * a * a);

    for (int i = 0; i < 12; i++) {
      for (int j = 0; j < 12; j++) {
        m.setElement(i, j, (m.getElement(j, i)));
      }
    }

    m.setScale(c);
    return m;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDampingMatrix(IMatrix cN, double[] properties) {
    double a1 = (Math.abs(cN.getElement(1, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(3, 0) - cN.getElement(2, 0))) / 4;
    double a2 = (Math.abs(cN.getElement(1, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(3, 1) - cN.getElement(2, 1))) / 4;
    double b1 = (Math.abs(cN.getElement(3, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(2, 1) - cN.getElement(1, 1))) / 4;
    double b2 = (Math.abs(cN.getElement(3, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(2, 0) - cN.getElement(1, 0))) / 4;

    double a = this.getCte(a1, a2);
    double b = this.getCte(b1, b2);

    double t = properties[0];
    double d = properties[4];

    double c = d * t * a * b / 3150.0;

    IMatrix m = new IMatrix(12, 12);

    m.setElement(0, 0, 1727);
    m.setElement(1, 0, 461 * b);
    m.setElement(1, 1, 160 * b * b);
    m.setElement(2, 0, -461 * a);
    m.setElement(2, 1, -126 * a * b);
    m.setElement(2, 2, 160 * a * a);
    m.setElement(3, 0, 613);
    m.setElement(3, 1, 199 * b);
    m.setElement(3, 2, -274 * a);
    m.setElement(3, 3, 1727);
    m.setElement(4, 0, 199 * b);
    m.setElement(4, 1, 80 * b * b);
    m.setElement(4, 2, -84 * a * b);
    m.setElement(4, 3, 461 * b);
    m.setElement(4, 4, 160 * b * b);
    m.setElement(5, 0, 274 * a);
    m.setElement(5, 1, 84 * a * b);
    m.setElement(5, 2, -120 * a * a);
    m.setElement(5, 3, 461 * a);
    m.setElement(5, 4, 126 * a * b);
    m.setElement(5, 5, 160 * a * a);
    m.setElement(6, 0, 197);
    m.setElement(6, 1, 116 * b);
    m.setElement(6, 2, -116 * a);
    m.setElement(6, 3, 613);
    m.setElement(6, 4, 274 * b);
    m.setElement(6, 5, 199 * a);
    m.setElement(6, 6, 1727);
    m.setElement(7, 0, -116 * b);
    m.setElement(7, 1, -60 * b * b);
    m.setElement(7, 2, 56 * a * b);
    m.setElement(7, 3, -274 * b);
    m.setElement(7, 4, -120 * b * b);
    m.setElement(7, 5, -84 * a * b);
    m.setElement(7, 6, -461 * b);
    m.setElement(7, 7, 160 * b * b);
    m.setElement(8, 0, 116 * a);
    m.setElement(8, 1, 56 * a * b);
    m.setElement(8, 2, -60 * a * a);
    m.setElement(8, 3, 199 * a);
    m.setElement(8, 4, 84 * a * b);
    m.setElement(8, 5, 80 * a * a);
    m.setElement(8, 6, 461 * a);
    m.setElement(8, 7, -126 * a * b);
    m.setElement(8, 8, 160 * a * a);
    m.setElement(9, 0, 613);
    m.setElement(9, 1, 274 * b);
    m.setElement(9, 2, -199 * a);
    m.setElement(9, 3, 197);
    m.setElement(9, 4, 116 * b);
    m.setElement(9, 5, 116 * a);
    m.setElement(9, 6, 613);
    m.setElement(9, 7, -199 * b);
    m.setElement(9, 8, 274 * a);
    m.setElement(9, 9, 1727);
    m.setElement(10, 0, -274 * b);
    m.setElement(10, 1, -120 * b * b);
    m.setElement(10, 2, 84 * a * b);
    m.setElement(10, 3, -116 * b);
    m.setElement(10, 4, -60 * b * b);
    m.setElement(10, 5, -56 * a * b);
    m.setElement(10, 6, -199 * b);
    m.setElement(10, 7, 80 * b * b);
    m.setElement(10, 8, -84 * a * b);
    m.setElement(10, 9, -461 * b);
    m.setElement(10, 10, 160 * b * b);
    m.setElement(11, 0, -199 * a);
    m.setElement(11, 1, -84 * a * b);
    m.setElement(11, 2, 80 * a * a);
    m.setElement(11, 3, -116 * a);
    m.setElement(11, 4, -56 * a * b);
    m.setElement(11, 5, -60 * a * a);
    m.setElement(11, 6, -274 * a);
    m.setElement(11, 7, 84 * a * b);
    m.setElement(11, 8, -120 * a * a);
    m.setElement(11, 9, -461 * a);
    m.setElement(11, 10, 126 * a * b);
    m.setElement(11, 11, 160 * a * a);

    for (int i = 0; i < 12; i++) {
      for (int j = 0; j < 12; j++) {
        m.setElement(i, j, (m.getElement(j, i)));
      }
    }

    m.setScale(c);
    return m;
  }

  /**
   * Mounts the K1 matrix of the final stiffness matrix.
   * 
   * @param a half of the length of the side of the element in direction x.
   * @param b half of the length of the side of the element in direction y.
   * @return k1 matrix.
   */
  private IMatrix getK1(double a, double b) {
    IMatrix k1 = new IMatrix(12, 12);
    double cte = b / (6 * a * a * a);

    k1.setElement(0, 0, 6);
    k1.setElement(0, 1, 6 * a);
    k1.setElement(0, 3, -6);
    k1.setElement(0, 4, 6 * a);
    k1.setElement(0, 6, -3);
    k1.setElement(0, 7, 3 * a);
    k1.setElement(0, 9, 3);
    k1.setElement(0, 10, 3 * a);
    k1.setElement(1, 0, 6 * a);
    k1.setElement(1, 1, 8 * a * a);
    k1.setElement(1, 3, -6 * a);
    k1.setElement(1, 4, 4 * a * a);
    k1.setElement(1, 6, -3 * a);
    k1.setElement(1, 7, 2 * a * a);
    k1.setElement(1, 9, 3 * a);
    k1.setElement(1, 10, 0);
    k1.setElement(3, 0, -6);
    k1.setElement(3, 1, -6 * a);
    k1.setElement(3, 3, 6);
    k1.setElement(3, 4, -6 * a);
    k1.setElement(3, 6, 3);
    k1.setElement(3, 7, -3 * a);
    k1.setElement(3, 9, -3);
    k1.setElement(3, 10, -3 * a);
    k1.setElement(4, 0, 6 * a);
    k1.setElement(4, 1, 4 * a * a);
    k1.setElement(4, 3, -6 * a);
    k1.setElement(4, 4, 8 * a * a);
    k1.setElement(4, 6, -3 * a);
    k1.setElement(4, 7, 4 * a * a);
    k1.setElement(4, 9, 3 * a);
    k1.setElement(4, 10, 2 * a * a);
    k1.setElement(6, 0, -3);
    k1.setElement(6, 1, -3 * a);
    k1.setElement(6, 3, 3);
    k1.setElement(6, 4, -3 * a);
    k1.setElement(6, 6, 6);
    k1.setElement(6, 7, -6 * a);
    k1.setElement(6, 9, -6);
    k1.setElement(6, 10, -6 * a);
    k1.setElement(7, 0, 3 * a);
    k1.setElement(7, 1, 2 * a * a);
    k1.setElement(7, 3, -3 * a);
    k1.setElement(7, 4, 4 * a * a);
    k1.setElement(7, 6, -6 * a);
    k1.setElement(7, 7, 8 * a * a);
    k1.setElement(7, 9, 6 * a);
    k1.setElement(7, 10, 4 * a * a);
    k1.setElement(9, 0, 3);
    k1.setElement(9, 1, 3 * a);
    k1.setElement(9, 3, -3);
    k1.setElement(9, 4, 3 * a);
    k1.setElement(9, 6, -6);
    k1.setElement(9, 7, 6 * a);
    k1.setElement(9, 9, 6);
    k1.setElement(9, 10, 6 * a);
    k1.setElement(10, 0, 3 * a);
    k1.setElement(10, 1, 0);
    k1.setElement(10, 3, -3 * a);
    k1.setElement(10, 4, 2 * a * a);
    k1.setElement(10, 6, -6 * a);
    k1.setElement(10, 7, 4 * a * a);
    k1.setElement(10, 9, 6 * a);
    k1.setElement(10, 10, 8 * a * a);
    k1.setElement(11, 2, 4 * a * a);
    k1.setElement(2, 11, 4 * a * a);

    k1.setScale(cte);

    return k1;
  }

  /**
   * Mounts the K2 matrix of the final stiffness matrix.
   * 
   * @param a half of the length of the side of the element in direction x.
   * @param b half of the length of the side of the element in direction y.
   * @return k2 matrix.
   */
  private IMatrix getK2(double a, double b) {
    IMatrix k2 = new IMatrix(12, 12);
    double cte = a / (6 * b * b * b);

    k2.setElement(0, 0, 6);
    k2.setElement(0, 2, 6 * b);
    k2.setElement(0, 3, 3);
    k2.setElement(0, 5, 3 * b);
    k2.setElement(0, 6, -3);
    k2.setElement(0, 8, 3 * b);
    k2.setElement(0, 9, -6);
    k2.setElement(0, 11, 6 * b);
    k2.setElement(2, 0, 6 * b);
    k2.setElement(2, 2, 8 * b * b);
    k2.setElement(2, 3, 3 * b);
    k2.setElement(2, 5, 4 * b * b);
    k2.setElement(2, 6, -3 * b);
    k2.setElement(2, 8, 2 * b * b);
    k2.setElement(2, 9, -6 * b);
    k2.setElement(2, 11, 0);
    k2.setElement(3, 0, 3);
    k2.setElement(3, 2, 3 * b);
    k2.setElement(3, 3, 6);
    k2.setElement(3, 5, 6 * b);
    k2.setElement(3, 6, -6);
    k2.setElement(3, 8, 6 * b);
    k2.setElement(3, 9, -3);
    k2.setElement(3, 11, 3 * b);
    k2.setElement(5, 0, 3 * b);
    k2.setElement(5, 2, 4 * b * b);
    k2.setElement(5, 3, 6 * b);
    k2.setElement(5, 5, 8 * b * b);
    k2.setElement(5, 6, -6 * b);
    k2.setElement(5, 8, 4 * b * b);
    k2.setElement(5, 9, -3 * b);
    k2.setElement(5, 11, 2 * b * b);
    k2.setElement(6, 0, -3);
    k2.setElement(6, 2, -3 * b);
    k2.setElement(6, 3, -6);
    k2.setElement(6, 5, -6 * b);
    k2.setElement(6, 6, 6);
    k2.setElement(6, 8, -6 * b);
    k2.setElement(6, 9, 3);
    k2.setElement(6, 11, -3 * b);
    k2.setElement(8, 0, 3 * b);
    k2.setElement(8, 2, 2 * b * b);
    k2.setElement(8, 3, 6 * b);
    k2.setElement(8, 5, 4 * b * b);
    k2.setElement(8, 6, -6 * b);
    k2.setElement(8, 8, 8 * b * b);
    k2.setElement(8, 9, -3 * b);
    k2.setElement(8, 11, 4 * b * b);
    k2.setElement(9, 0, -6);
    k2.setElement(9, 2, -6 * b);
    k2.setElement(9, 3, -3);
    k2.setElement(9, 5, -3 * b);
    k2.setElement(9, 6, 3);
    k2.setElement(9, 8, -3 * b);
    k2.setElement(9, 9, 6);
    k2.setElement(9, 11, -6 * b);
    k2.setElement(10, 1, 4 * b * b);
    k2.setElement(1, 10, 4 * b * b);
    k2.setElement(11, 0, 6 * b);
    k2.setElement(11, 2, 0);
    k2.setElement(11, 3, 3 * b);
    k2.setElement(11, 5, 2 * b * b);
    k2.setElement(11, 6, -3 * b);
    k2.setElement(11, 8, 4 * b * b);
    k2.setElement(11, 9, -6 * b);
    k2.setElement(11, 11, 8 * b * b);

    k2.setScale(cte);

    return k2;
  }

  /**
   * Mounts the K3 matrix of the final stiffness matrix.
   * 
   * @param a half of the length of the side of the element in direction x.
   * @param b half of the length of the side of the element in direction y.
   * @param v v
   * @return k3 matrix.
   */
  private IMatrix getK3(double a, double b, double v) {
    IMatrix k3 = new IMatrix(12, 12);
    double cte = v / (2 * a * b);

    k3.setElement(0, 0, 1);
    k3.setElement(0, 1, a);
    k3.setElement(0, 2, b);
    k3.setElement(0, 3, -1);
    k3.setElement(0, 5, -b);
    k3.setElement(0, 6, 1);
    k3.setElement(0, 9, -1);
    k3.setElement(0, 10, -a);
    k3.setElement(1, 0, a);
    k3.setElement(1, 2, 2 * a * b);
    k3.setElement(1, 9, -a);
    k3.setElement(2, 0, b);
    k3.setElement(2, 1, 2 * a * b);
    k3.setElement(2, 3, -b);
    k3.setElement(3, 0, -1);
    k3.setElement(3, 2, -b);
    k3.setElement(3, 3, 1);
    k3.setElement(3, 4, -a);
    k3.setElement(3, 5, b);
    k3.setElement(3, 6, -1);
    k3.setElement(3, 7, a);
    k3.setElement(3, 9, 1);
    k3.setElement(4, 3, -a);
    k3.setElement(4, 5, -2 * a * b);
    k3.setElement(4, 6, a);
    k3.setElement(5, 0, -b);
    k3.setElement(5, 3, b);
    k3.setElement(5, 4, -2 * a * b);
    k3.setElement(6, 0, 1);
    k3.setElement(6, 3, -1);
    k3.setElement(6, 4, a);
    k3.setElement(6, 6, 1);
    k3.setElement(6, 7, -a);
    k3.setElement(6, 8, -b);
    k3.setElement(6, 9, -1);
    k3.setElement(6, 11, b);
    k3.setElement(7, 3, a);
    k3.setElement(7, 6, -a);
    k3.setElement(7, 8, 2 * a * b);
    k3.setElement(8, 6, -b);
    k3.setElement(8, 7, 2 * a * b);
    k3.setElement(8, 9, b);
    k3.setElement(9, 0, -1);
    k3.setElement(9, 1, -a);
    k3.setElement(9, 3, 1);
    k3.setElement(9, 6, -1);
    k3.setElement(9, 8, b);
    k3.setElement(9, 9, 1);
    k3.setElement(9, 10, a);
    k3.setElement(9, 11, -b);
    k3.setElement(10, 0, -a);
    k3.setElement(10, 9, a);
    k3.setElement(10, 11, -2 * a * b);
    k3.setElement(11, 6, b);
    k3.setElement(11, 9, -b);
    k3.setElement(11, 10, -2 * a * b);

    k3.setScale(cte);

    return k3;
  }

  /**
   * Mounts the K4 matrix of the final stiffness matrix.
   * 
   * @param a half of the length of the side of the element in direction x.
   * @param b half of the length of the side of the element in direction y.
   * @param v v
   * @return k4 matrix.
   */
  private IMatrix getK4(double a, double b, double v) {
    IMatrix k4 = new IMatrix(12, 12);
    double cte = (1 - v) / (30 * a * b);

    k4.setElement(0, 0, 21);
    k4.setElement(0, 1, 3 * a);
    k4.setElement(0, 2, 3 * b);
    k4.setElement(0, 3, -21);
    k4.setElement(0, 4, 3 * a);
    k4.setElement(0, 5, -3 * b);
    k4.setElement(0, 6, 21);
    k4.setElement(0, 7, -3 * a);
    k4.setElement(0, 8, -3 * b);
    k4.setElement(0, 9, -21);
    k4.setElement(0, 10, -3 * a);
    k4.setElement(0, 11, 3 * b);
    k4.setElement(1, 0, 3 * a);
    k4.setElement(1, 1, 8 * a * a);
    k4.setElement(1, 3, -3 * a);
    k4.setElement(1, 4, -2 * a * a);
    k4.setElement(1, 6, 3 * a);
    k4.setElement(1, 7, 2 * a * a);
    k4.setElement(1, 9, -3 * a);
    k4.setElement(1, 10, -8 * b * b);
    k4.setElement(2, 0, 3 * b);
    k4.setElement(2, 2, 8 * b * b);
    k4.setElement(2, 3, -3 * b);
    k4.setElement(2, 5, -8 * b * b);
    k4.setElement(2, 6, 3 * b);
    k4.setElement(2, 8, 2 * b * b);
    k4.setElement(2, 9, -3 * b);
    k4.setElement(2, 11, -2 * a * a);
    k4.setElement(3, 0, -21);
    k4.setElement(3, 1, -3 * a);
    k4.setElement(3, 2, -3 * b);
    k4.setElement(3, 3, 21);
    k4.setElement(3, 4, -3 * a);
    k4.setElement(3, 5, 3 * b);
    k4.setElement(3, 6, -21);
    k4.setElement(3, 7, 3 * a);
    k4.setElement(3, 8, 3 * b);
    k4.setElement(3, 9, 21);
    k4.setElement(3, 10, 3 * a);
    k4.setElement(3, 11, -3 * b);
    k4.setElement(4, 0, 3 * a);
    k4.setElement(4, 1, -2 * a * a);
    k4.setElement(4, 3, -3 * a);
    k4.setElement(4, 4, 8 * a * a);
    k4.setElement(4, 6, 3 * a);
    k4.setElement(4, 7, -8 * a * a);
    k4.setElement(4, 9, -3 * a);
    k4.setElement(4, 10, 2 * a * a);
    k4.setElement(5, 0, -3 * b);
    k4.setElement(5, 2, -8 * b * b);
    k4.setElement(5, 3, 3 * b);
    k4.setElement(5, 5, 8 * b * b);
    k4.setElement(5, 6, -3 * b);
    k4.setElement(5, 8, -2 * b * b);
    k4.setElement(5, 9, 3 * b);
    k4.setElement(5, 11, 2 * b * b);
    k4.setElement(6, 0, 21);
    k4.setElement(6, 1, 3 * a);
    k4.setElement(6, 2, 3 * b);
    k4.setElement(6, 3, -21);
    k4.setElement(6, 4, 3 * a);
    k4.setElement(6, 5, -3 * b);
    k4.setElement(6, 6, 21);
    k4.setElement(6, 7, -3 * a);
    k4.setElement(6, 8, -3 * b);
    k4.setElement(6, 9, -21);
    k4.setElement(6, 10, -3 * a);
    k4.setElement(6, 11, 3 * b);
    k4.setElement(7, 0, -3 * a);
    k4.setElement(7, 1, 2 * a * a);
    k4.setElement(7, 3, 3 * a);
    k4.setElement(7, 4, -8 * a * a);
    k4.setElement(7, 6, -3 * a);
    k4.setElement(7, 7, 8 * a * a);
    k4.setElement(7, 9, 3 * a);
    k4.setElement(7, 10, -2 * a * a);
    k4.setElement(8, 0, -3 * b);
    k4.setElement(8, 2, 2 * b * b);
    k4.setElement(8, 3, 3 * b);
    k4.setElement(8, 5, -2 * b * b);
    k4.setElement(8, 6, -3 * b);
    k4.setElement(8, 8, 8 * b * b);
    k4.setElement(8, 9, 3 * b);
    k4.setElement(8, 11, -8 * b * b);
    k4.setElement(9, 0, -21);
    k4.setElement(9, 1, -3 * a);
    k4.setElement(9, 2, -3 * b);
    k4.setElement(9, 3, 21);
    k4.setElement(9, 4, -3 * a);
    k4.setElement(9, 5, 3 * b);
    k4.setElement(9, 6, -21);
    k4.setElement(9, 7, 3 * a);
    k4.setElement(9, 8, 3 * b);
    k4.setElement(9, 9, 21);
    k4.setElement(9, 10, 3 * a);
    k4.setElement(9, 11, -3 * b);
    k4.setElement(10, 0, -3 * a);
    k4.setElement(10, 1, -8 * b * b);
    k4.setElement(10, 3, 3 * a);
    k4.setElement(10, 4, 2 * a * a);
    k4.setElement(10, 6, -3 * a);
    k4.setElement(10, 7, -2 * a * a);
    k4.setElement(10, 9, 3 * a);
    k4.setElement(10, 10, 8 * a * a);
    k4.setElement(11, 0, 3 * b);
    k4.setElement(11, 2, -2 * a * a);
    k4.setElement(11, 3, -3 * b);
    k4.setElement(11, 5, 2 * b * b);
    k4.setElement(11, 6, 3 * b);
    k4.setElement(11, 8, -8 * b * b);
    k4.setElement(11, 9, -3 * b);
    k4.setElement(11, 11, 8 * b * b);

    k4.setScale(cte);

    return k4;
  }

  /**
   * 
   * @param x x
   * @param y y
   * @return cte
   */
  private double getCte(double x, double y) {
    if (x > y) {
      return x;
    } else {
      return y;
    }
  }

}
