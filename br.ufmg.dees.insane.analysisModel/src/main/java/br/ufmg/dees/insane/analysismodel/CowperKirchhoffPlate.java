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
 * A class representing analysis model referring to the triagular plate-bending element conforming
 * of three nodes developed by Cowper, Kosko, Lindberg and Olson, called Cowper triangle.
 * 
 * @author Samir Silva
 * @since 08/11/2006
 */
public class CowperKirchhoffPlate extends KirchhoffPlate implements Serializable {

  private static final long serialVersionUID = 1L;
  private double a = 0.0;
  private double b = 0.0;
  private double c = 0.0;

  /**
   * Constructs a new CowperKirchhoffPlate.
   */
  public CowperKirchhoffPlate() {
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "CowperKirchhoffPlate";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix n = new IMatrix(3, 9);
    if (n1.getSize() == 18) {
      n.setElement(0, 0, n1.getElement(0));
      n.setElement(1, 1, n1.getElement(0));
      n.setElement(2, 2, n1.getElement(0));
      n.setElement(0, 3, n1.getElement(6));
      n.setElement(1, 4, n1.getElement(6));
      n.setElement(2, 5, n1.getElement(6));
      n.setElement(0, 6, n1.getElement(12));
      n.setElement(1, 7, n1.getElement(12));
      n.setElement(2, 8, n1.getElement(12));
    } else {
      n.setElement(0, 0, n1.getElement(0));
      n.setElement(1, 1, n1.getElement(0));
      n.setElement(2, 2, n1.getElement(0));
      n.setElement(0, 3, n1.getElement(1));
      n.setElement(1, 4, n1.getElement(1));
      n.setElement(2, 5, n1.getElement(1));
      n.setElement(0, 6, n1.getElement(2));
      n.setElement(1, 7, n1.getElement(2));
      n.setElement(2, 8, n1.getElement(2));
    }
    return n;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(18, 18);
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
    spv.addPointValue("Wxx");
    spv.addPointValue("Wxy");
    spv.addPointValue("Wyy");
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
    } else if (s.trim().equals("Wxx")) {
      return 3;
    } else if (s.trim().equals("Wxy")) {
      return 4;
    } else if (s.trim().equals("Wyy")) {
      return 5;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dz") || s.trim().equals("Rx") || s.trim().equals("Ry")
        || s.trim().equals("Wxx") || s.trim().equals("Wxy") || s.trim().equals("Wyy")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 6 * n;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStiffnessMatrix(IMatrix cN, double[] properties) {
    int numberOfDegreesOfFreedom = this.getDOFLabels(1).get(0).getSize() * cN.getNumRow();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    double x1 = cN.getElement(0, 0);
    double x2 = cN.getElement(1, 0);
    double x3 = cN.getElement(2, 0);

    double y1 = cN.getElement(0, 1);
    double y2 = cN.getElement(1, 1);
    double y3 = cN.getElement(2, 1);

    double r = Math.sqrt(Math.pow((x2 - x1), 2) + Math.pow((y2 - y1), 2));

    this.a = ((x2 - x3) * (x2 - x1) + (y2 - y3) * (y2 - y1)) / r;
    this.b = ((x3 - x1) * (x2 - x1) + (y3 - y1) * (y2 - y1)) / r;
    this.c = ((x2 - x1) * (y3 - y1) - (x3 - x1) * (y2 - y1)) / r;

    double t = properties[0];
    double elast = properties[1];
    double v = properties[2];

    double d = (elast * t * t * t) / (12 * (1 - v * v));

    IMatrix t1 = this.t();
    IMatrix r1 = this.r(x1, x2, y1, y2);
    IMatrix k = this.k(v);

    IMatrix t2r = new IMatrix(20, 18);
    t2r.setZero();
    t2r.mul(this.t2(t1), r1);

    IMatrix k1 = new IMatrix(t2r.getNumCol(), k.getNumCol());
    k1.mulTransposeLeft(t2r, k);

    finalStiffnessMatrix.mul(k1, t2r);
    finalStiffnessMatrix.setScale(d);

    return (finalStiffnessMatrix);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMassMatrix(IMatrix cN, double[] properties) {
    int numberOfDegreesOfFreedom = this.getDOFLabels(1).get(0).getSize() * cN.getNumRow();
    IMatrix massMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    double x1 = cN.getElement(0, 0);
    double x2 = cN.getElement(1, 0);
    double x3 = cN.getElement(2, 0);

    double y1 = cN.getElement(0, 1);
    double y2 = cN.getElement(1, 1);
    double y3 = cN.getElement(2, 1);

    double r = Math.sqrt(Math.pow((x2 - x1), 2) + Math.pow((y2 - y1), 2));

    this.a = ((x2 - x3) * (x2 - x1) + (y2 - y3) * (y2 - y1)) / r;
    this.b = ((x3 - x1) * (x2 - x1) + (y3 - y1) * (y2 - y1)) / r;
    this.c = ((x2 - x1) * (y3 - y1) - (x3 - x1) * (y2 - y1)) / r;

    double t = properties[0];
    double d = properties[3];

    IMatrix t1 = this.t();
    IMatrix r1 = this.r(x1, x2, y1, y2);

    IMatrix m1 = new IMatrix(20, 20);
    int[] m = this.m();
    int[] n = this.n();

    for (int i = 0; i > 20; i++) {
      for (int j = 0; j > 20; j++) {
        m1.setElement(i, j, this.f(m[i] + m[j], n[i] + n[j]));
      }
    }

    IMatrix t2r = new IMatrix(20, 18);
    t2r.mul(this.t2(t1), r1);

    IMatrix m2 = new IMatrix(t2r.getNumCol(), m1.getNumCol());
    m2.mulTransposeLeft(t2r, m1);

    massMatrix.mul(m2, t2r);
    massMatrix.setScale(d * t);

    return (massMatrix);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDampingMatrix(IMatrix cN, double[] properties) {
    int numberOfDegreesOfFreedom = this.getDOFLabels(1).get(0).getSize();
    IMatrix dampMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    double x1 = cN.getElement(0, 0);
    double x2 = cN.getElement(1, 0);
    double x3 = cN.getElement(2, 0);

    double y1 = cN.getElement(0, 1);
    double y2 = cN.getElement(1, 1);
    double y3 = cN.getElement(2, 1);

    double r = Math.sqrt(Math.pow((x2 - x1), 2) + Math.pow((y2 - y1), 2));

    this.a = ((x2 - x3) * (x2 - x1) + (y2 - y3) * (y2 - y1)) / r;
    this.b = ((x3 - x1) * (x2 - x1) + (y3 - y1) * (y2 - y1)) / r;
    this.c = ((x2 - x1) * (y3 - y1) - (x3 - x1) * (y2 - y1)) / r;

    double t = properties[0];
    double d = properties[4];

    IMatrix t1 = this.t();
    IMatrix r1 = this.r(x1, x2, y1, y2);

    IMatrix m1 = new IMatrix(20, 20);
    int[] m = this.m();
    int[] n = this.n();

    for (int i = 0; i > 20; i++) {
      for (int j = 0; j > 20; j++) {
        m1.setElement(i, j, this.f(m[i] + m[j], n[i] + n[j]));
      }
    }

    IMatrix t2r = new IMatrix(20, 18);
    t2r.mul(this.t2(t1), r1);

    IMatrix m2 = new IMatrix(t2r.getNumCol(), m1.getNumCol());
    m2.mulTransposeLeft(t2r, m1);

    dampMatrix.mul(m2, t2r);
    dampMatrix.setScale(d * t);

    return (dampMatrix);
  }

  /**
   * 
   * @return m
   */
  private int[] m() {
    int[] m = new int[20];
    m[0] = 0;
    m[1] = 1;
    m[2] = 0;
    m[3] = 2;
    m[4] = 1;
    m[5] = 0;
    m[6] = 3;
    m[7] = 2;
    m[8] = 1;
    m[9] = 0;
    m[10] = 4;
    m[11] = 3;
    m[12] = 2;
    m[13] = 1;
    m[14] = 0;
    m[15] = 5;
    m[16] = 3;
    m[17] = 2;
    m[18] = 1;
    m[19] = 0;

    return m;
  }

  /**
   * 
   * @return n
   */
  private int[] n() {
    int[] n = new int[20];
    n[0] = 0;
    n[1] = 0;
    n[2] = 1;
    n[3] = 0;
    n[4] = 1;
    n[5] = 2;
    n[6] = 0;
    n[7] = 1;
    n[8] = 2;
    n[9] = 3;
    n[10] = 0;
    n[11] = 1;
    n[12] = 2;
    n[13] = 3;
    n[14] = 4;
    n[15] = 0;
    n[16] = 2;
    n[17] = 3;
    n[18] = 4;
    n[19] = 5;

    return n;
  }

  /**
   * 
   * @param m m
   * @param n n
   * @return f
   */
  private double f(int m, int n) {
    double f = 0.0;
    f = (Math.pow(this.c, (n + 1)) * (Math.pow(this.a, (m + 1)) - (Math.pow((-this.b), (m + 1))))
        * this.factorial(m) * this.factorial(n)) / this.factorial((m + n + 2));
    return f;
  }

  /**
   * 
   * @param v v
   * @return k
   */
  private IMatrix k(double v) {
    IMatrix k = new IMatrix(20, 20);
    int[] m = this.m();
    int[] n = this.n();

    for (int i = 0; i < 20; i++) {
      for (int j = 0; j < 20; j++) {
        double kij = 0.0;
        double k1 = 0.0;
        double k2 = 0.0;
        double k3 = 0.0;
        double k4 = 0.0;
        int mi = m[i];
        int mj = m[j];
        int ni = n[i];
        int nj = n[j];

        if (mi < 2 || mj < 2) {
          k1 = 0;
        } else {
          k1 = mi * mj * (mi - 1) * (mj - 1) * this.f(mi + mj - 4, ni + nj);
        }
        if (ni < 2 || nj < 2) {
          k2 = 0;
        } else {
          k2 = ni * nj * (ni - 1) * (nj - 1) * this.f(mi + mj, ni + nj - 4);
        }
        k3 = 2 * (1 - v) * mi * mj * ni * nj + v * mi * nj * (mi - 1) * (nj - 1)
            + v * mj * ni * (mj - 1) * (ni - 1);
        if (k3 == 0) {
          k4 = 0;
        } else {
          k4 = this.f(mi + mj - 2, ni + nj - 2);
        }
        kij = k1 + k2 + (k3 * k4);

        k.setElement(i, j, kij);
      }
    }

    return k;
  }

  /**
   * 
   * @return t
   */
  private IMatrix t() {
    IMatrix t = new IMatrix(20, 20);

    t.setElement(0, 0, 1);
    t.setElement(0, 1, -this.b);
    t.setElement(0, 3, Math.pow(this.b, 2));
    t.setElement(0, 6, -Math.pow(this.b, 3));
    t.setElement(0, 10, Math.pow(this.b, 4));
    t.setElement(0, 15, -Math.pow(this.b, 5));

    t.setElement(1, 1, 1);
    t.setElement(1, 3, -2 * this.b);
    t.setElement(1, 6, 3 * Math.pow(this.b, 2));
    t.setElement(1, 10, -4 * Math.pow(this.b, 3));
    t.setElement(1, 15, 5 * Math.pow(this.b, 4));

    t.setElement(2, 2, 1);
    t.setElement(2, 4, -this.b);
    t.setElement(2, 7, Math.pow(this.b, 2));
    t.setElement(2, 11, -Math.pow(this.b, 3));

    t.setElement(3, 3, 2);
    t.setElement(3, 6, -6 * this.b);
    t.setElement(3, 10, 12 * Math.pow(this.b, 2));
    t.setElement(3, 15, -20 * Math.pow(this.b, 3));

    t.setElement(4, 4, 1);
    t.setElement(4, 7, -2 * this.b);
    t.setElement(4, 11, 3 * Math.pow(this.b, 2));

    t.setElement(5, 5, 2);
    t.setElement(5, 8, -2 * this.b);
    t.setElement(5, 12, 2 * Math.pow(this.b, 2));
    t.setElement(5, 16, -2 * Math.pow(this.b, 3));

    t.setElement(6, 0, 1);
    t.setElement(6, 1, a);
    t.setElement(6, 3, Math.pow(this.a, 2));
    t.setElement(6, 6, Math.pow(this.a, 3));
    t.setElement(6, 10, Math.pow(this.a, 4));
    t.setElement(6, 15, Math.pow(this.a, 5));

    t.setElement(7, 1, 1);
    t.setElement(7, 3, 2 * this.a);
    t.setElement(7, 6, 3 * Math.pow(this.a, 2));
    t.setElement(7, 10, 4 * Math.pow(this.a, 3));
    t.setElement(7, 15, 5 * Math.pow(this.a, 4));

    t.setElement(8, 2, 1);
    t.setElement(8, 4, this.a);
    t.setElement(8, 7, Math.pow(this.a, 2));
    t.setElement(8, 11, Math.pow(this.a, 3));

    t.setElement(9, 3, 2);
    t.setElement(9, 6, 6 * this.a);
    t.setElement(9, 10, 12 * Math.pow(this.a, 2));
    t.setElement(9, 15, 20 * Math.pow(this.a, 3));

    t.setElement(10, 4, 1);
    t.setElement(10, 7, 2 * this.a);
    t.setElement(10, 11, 3 * Math.pow(this.a, 2));

    t.setElement(11, 5, 2);
    t.setElement(11, 8, 2 * this.a);
    t.setElement(11, 12, 2 * Math.pow(this.a, 2));
    t.setElement(11, 16, 2 * Math.pow(this.a, 3));

    t.setElement(12, 0, 1);
    t.setElement(12, 2, this.c);
    t.setElement(12, 5, Math.pow(this.c, 2));
    t.setElement(12, 9, Math.pow(this.c, 3));
    t.setElement(12, 14, Math.pow(this.c, 4));
    t.setElement(12, 19, Math.pow(this.c, 5));

    t.setElement(13, 1, 1);
    t.setElement(13, 4, this.c);
    t.setElement(13, 8, Math.pow(this.c, 2));
    t.setElement(13, 13, Math.pow(this.c, 3));
    t.setElement(13, 18, Math.pow(this.c, 4));

    t.setElement(14, 2, 1);
    t.setElement(14, 5, 2 * this.c);
    t.setElement(14, 9, 3 * Math.pow(this.c, 2));
    t.setElement(14, 14, 4 * Math.pow(this.c, 3));
    t.setElement(14, 19, 5 * Math.pow(this.c, 4));

    t.setElement(15, 3, 2);
    t.setElement(15, 7, 2 * this.c);
    t.setElement(15, 12, 2 * Math.pow(this.c, 2));
    t.setElement(15, 17, 2 * Math.pow(this.c, 3));

    t.setElement(16, 4, 1);
    t.setElement(16, 8, 2 * this.c);
    t.setElement(16, 13, 3 * Math.pow(this.c, 2));
    t.setElement(16, 18, 4 * Math.pow(this.c, 3));

    t.setElement(17, 5, 2);
    t.setElement(17, 9, 6 * this.c);
    t.setElement(17, 14, 12 * Math.pow(this.c, 2));
    t.setElement(17, 19, 20 * Math.pow(this.c, 3));

    t.setElement(18, 15, 5 * Math.pow(this.a, 4) * this.c);
    t.setElement(18, 16,
        (3 * Math.pow(this.a, 2) * Math.pow(this.c, 3) - 2 * Math.pow(this.a, 4) * this.c));
    t.setElement(18, 17,
        (-2 * this.a * Math.pow(this.c, 4) + 3 * Math.pow(this.a, 3) * Math.pow(this.c, 2)));
    t.setElement(18, 18, (Math.pow(this.c, 5) - 4 * Math.pow(this.a, 2) * Math.pow(this.c, 3)));
    t.setElement(18, 19, 5 * this.a * Math.pow(this.c, 4));

    t.setElement(19, 15, 5 * Math.pow(this.b, 4) * this.c);
    t.setElement(19, 16,
        (3 * Math.pow(this.b, 2) * Math.pow(this.c, 3) - 2 * Math.pow(this.b, 4) * this.c));
    t.setElement(19, 17,
        (2 * this.b * Math.pow(this.c, 4) - 3 * Math.pow(this.b, 3) * Math.pow(this.c, 2)));
    t.setElement(19, 18, (Math.pow(this.c, 5) - 4 * Math.pow(this.b, 2) * Math.pow(this.c, 3)));
    t.setElement(19, 19, -5 * this.b * Math.pow(this.c, 4));

    return t;
  }

  /**
   * 
   * @param x1 x1
   * @param x2 x2
   * @param y1 y1
   * @param y2 y2
   * @return r
   */
  private IMatrix r(double x1, double x2, double y1, double y2) {
    IMatrix r1 = new IMatrix(18, 18);

    double r = Math.sqrt(Math.pow((x2 - x1), 2) + Math.pow((y2 - y1), 2));
    double cos = (x2 - x1) / r;
    double sen = (y2 - y1) / r;

    r1.setElement(0, 0, 1);
    r1.setElement(1, 1, cos);
    r1.setElement(1, 2, sen);
    r1.setElement(2, 1, -sen);
    r1.setElement(2, 2, cos);
    r1.setElement(3, 3, Math.pow(cos, 2));
    r1.setElement(3, 4, 2 * sen * cos);
    r1.setElement(3, 5, Math.pow(sen, 2));
    r1.setElement(4, 3, -sen * cos);
    r1.setElement(4, 4, (Math.pow(cos, 2) - Math.pow(sen, 2)));
    r1.setElement(4, 5, sen * cos);
    r1.setElement(5, 3, Math.pow(sen, 2));
    r1.setElement(5, 4, -2 * sen * cos);
    r1.setElement(5, 5, Math.pow(cos, 2));

    r1.setElement(6, 6, 1);
    r1.setElement(7, 7, cos);
    r1.setElement(7, 8, sen);
    r1.setElement(8, 7, -sen);
    r1.setElement(8, 8, cos);
    r1.setElement(9, 9, Math.pow(cos, 2));
    r1.setElement(9, 10, 2 * sen * cos);
    r1.setElement(9, 11, Math.pow(sen, 2));
    r1.setElement(10, 9, -sen * cos);
    r1.setElement(10, 10, (Math.pow(cos, 2) - Math.pow(sen, 2)));
    r1.setElement(10, 11, sen * cos);
    r1.setElement(11, 9, Math.pow(sen, 2));
    r1.setElement(11, 10, -2 * sen * cos);
    r1.setElement(11, 11, Math.pow(cos, 2));

    r1.setElement(12, 12, 1);
    r1.setElement(13, 13, cos);
    r1.setElement(13, 14, sen);
    r1.setElement(14, 13, -sen);
    r1.setElement(14, 14, cos);
    r1.setElement(15, 15, Math.pow(cos, 2));
    r1.setElement(15, 16, 2 * sen * cos);
    r1.setElement(15, 17, Math.pow(sen, 2));
    r1.setElement(16, 15, -sen * cos);
    r1.setElement(16, 16, (Math.pow(cos, 2) - Math.pow(sen, 2)));
    r1.setElement(16, 17, sen * cos);
    r1.setElement(17, 15, Math.pow(sen, 2));
    r1.setElement(17, 16, -2 * sen * cos);
    r1.setElement(17, 17, Math.pow(cos, 2));

    return r1;
  }

  /**
   * 
   * @param t IMatrix
   * @return t2
   */
  private IMatrix t2(IMatrix t) {
    IMatrix t2 = new IMatrix(20, 18);

    IMatrix invT = t.pseudoInverse();

    for (int i = 0; i < 20; i++) {
      for (int j = 0; j < 18; j++) {
        t2.setElement(i, j, invT.getElement(i, j));
      }
    }

    return t2;
  }

  /**
   * 
   * @param num number
   * @return factorial
   */
  private int factorial(int num) {
    int f = 0;
    int cont = num - 1;
    f = num;
    for (int i = 0; i < cont; i++) {
      num = num - 1;
      f = f * num;
    }
    if (num == 0 || num < 0) {
      f = 1;
    }

    return f;
  }

}
