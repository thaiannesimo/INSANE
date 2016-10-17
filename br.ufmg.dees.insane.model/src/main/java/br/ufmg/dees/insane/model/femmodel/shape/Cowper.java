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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;

/**
 * A class representing shape referring to the triangular plate-bending element
 * conforming of three nodes developed by Cowper, Kosko, Lindberg and Olson,
 * called Cowper triangle.
 * 
 * @author Samir Silva
 * @since 08/11/2006
 */
public class Cowper extends NCSTriangular implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a1 = g[0];
    double a2 = g[1];
    double a3 = 1 - g[0] - g[1];

    double x1 = cN.getElement(0, 0);
    double x2 = cN.getElement(1, 0);
    double x3 = cN.getElement(2, 0);

    double y1 = cN.getElement(0, 1);
    double y2 = cN.getElement(1, 1);
    double y3 = cN.getElement(2, 1);

    double r = Math.sqrt(Math.pow((x2 - x1), 2) + Math.pow((y2 - y1), 2));

    double a = ((x2 - x3) * (x2 - x1) + (y2 - y3) * (y2 - y1)) / r;
    double b = ((x3 - x1) * (x2 - x1) + (y3 - y1) * (y2 - y1)) / r;
    double c = ((x2 - x1) * (y3 - y1) - (x3 - x1) * (y2 - y1)) / r;

    double e = -b * a1 + a * a2;
    double n = c * a3;

    IMatrix t2 = this.t2(this.t(a, b, c));
    IMatrix r1 = this.r(x1, x2, y1, y2);
    IMatrix fi = this.fi(e, n);

    IMatrix aux = new IMatrix(1, 18);
    aux.mul(fi, t2);
    IMatrix n1 = new IMatrix(1, 18);
    n1.mul(aux, r1);

    return (this.reduceTensor(n1));
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    // Utilizado as 1as. derivadas do elemento T3.

    // Derivadas do elemento parametrico de 3 nos (T3)
    IMatrix dl = new IMatrix(2, 3);

    // derivadas em relacao a xi_1 (a = xi_1 e b = xi_2)
    double dl0 = (1);
    double dl1 = (0);
    double dl2 = (-1);
    // derivadas em relacao a xi_2 (a = xi_1 e b = xi_2)
    double dl3 = (0);
    double dl4 = (1);
    double dl5 = (-1);

    // derivadas em relacao a xi_1 na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    // derivadas em relacao a xi_2 na linha 1 da IMatrix
    dl.setElement(1, 0, dl3);
    dl.setElement(1, 1, dl4);
    dl.setElement(1, 2, dl5);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
    double a1 = g[0];
    double a2 = g[1];
    double a3 = 1 - g[0] - g[1];

    double x1 = cN.getElement(0, 0);
    double x2 = cN.getElement(1, 0);
    double x3 = cN.getElement(2, 0);

    double y1 = cN.getElement(0, 1);
    double y2 = cN.getElement(1, 1);
    double y3 = cN.getElement(2, 1);

    double r = Math.sqrt(Math.pow((x2 - x1), 2) + Math.pow((y2 - y1), 2));

    double a = ((x2 - x3) * (x2 - x1) + (y2 - y3) * (y2 - y1)) / r;
    double b = ((x3 - x1) * (x2 - x1) + (y3 - y1) * (y2 - y1)) / r;
    double c = ((x2 - x1) * (y3 - y1) - (x3 - x1) * (y2 - y1)) / r;

    double e = -b * a1 + a * a2;
    double n = c * a3;

    IMatrix dll = new IMatrix(3, 18);

    IMatrix fiee = this.fiee(e, n);
    IMatrix finn = this.finn(e, n);
    IMatrix fien = this.fien(e, n);

    IMatrix auxee = new IMatrix(1, 18);
    IMatrix auxnn = new IMatrix(1, 18);
    IMatrix auxen = new IMatrix(1, 18);

    IMatrix wee = new IMatrix(1, 18);
    IMatrix wnn = new IMatrix(1, 18);
    IMatrix wen = new IMatrix(1, 18);

    IMatrix t2 = this.t2(this.t(a, b, c));
    IMatrix r1 = this.r(x1, x2, y1, y2);

    auxee.mul(fiee, t2);
    auxnn.mul(finn, t2);
    auxen.mul(fien, t2);

    wee.mul(auxee, r1);
    wnn.mul(auxnn, r1);
    wen.mul(auxen, r1);

    for (int i = 0; i < 18; i++) {
      dll.setElement(0, i, wee.getElement(0, i));
      dll.setElement(1, i, wnn.getElement(0, i));
      dll.setElement(2, i, wen.getElement(0, i));
    }

    return (dll);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(2, 3);

    // coordenadas naturais de xi_1
    natCoords.setElement(0, 0, 1);
    natCoords.setElement(0, 1, 0);
    natCoords.setElement(0, 2, 0);

    // coordenadas naturais de xi_2
    natCoords.setElement(1, 0, 0);
    natCoords.setElement(1, 1, 1);
    natCoords.setElement(1, 2, 0);

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "Cowper";
  }

  /**
   * 
   * @param a a
   * @param b b
   * @param c c
   * @return t
   */
  private IMatrix t(double a, double b, double c) {
    IMatrix t = new IMatrix(20, 20);

    t.setElement(0, 0, 1);
    t.setElement(0, 1, -b);
    t.setElement(0, 3, Math.pow(b, 2));
    t.setElement(0, 6, -Math.pow(b, 3));
    t.setElement(0, 10, Math.pow(b, 4));
    t.setElement(0, 15, -Math.pow(b, 5));

    t.setElement(1, 1, 1);
    t.setElement(1, 3, -2 * b);
    t.setElement(1, 6, 3 * Math.pow(b, 2));
    t.setElement(1, 10, -4 * Math.pow(b, 3));
    t.setElement(1, 15, 5 * Math.pow(b, 4));

    t.setElement(2, 2, 1);
    t.setElement(2, 4, -b);
    t.setElement(2, 7, Math.pow(b, 2));
    t.setElement(2, 11, -Math.pow(b, 3));

    t.setElement(3, 3, 2);
    t.setElement(3, 6, -6 * b);
    t.setElement(3, 10, 12 * Math.pow(b, 2));
    t.setElement(3, 15, -20 * Math.pow(b, 3));

    t.setElement(4, 4, 1);
    t.setElement(4, 7, -2 * b);
    t.setElement(4, 11, 3 * Math.pow(b, 2));

    t.setElement(5, 5, 2);
    t.setElement(5, 8, -2 * b);
    t.setElement(5, 12, 2 * Math.pow(b, 2));
    t.setElement(5, 16, -2 * Math.pow(b, 3));

    t.setElement(6, 0, 1);
    t.setElement(6, 1, a);
    t.setElement(6, 3, Math.pow(a, 2));
    t.setElement(6, 6, Math.pow(a, 3));
    t.setElement(6, 10, Math.pow(a, 4));
    t.setElement(6, 15, Math.pow(a, 5));

    t.setElement(7, 1, 1);
    t.setElement(7, 3, 2 * a);
    t.setElement(7, 6, 3 * Math.pow(a, 2));
    t.setElement(7, 10, 4 * Math.pow(a, 3));
    t.setElement(7, 15, 5 * Math.pow(a, 4));

    t.setElement(8, 2, 1);
    t.setElement(8, 4, a);
    t.setElement(8, 7, Math.pow(a, 2));
    t.setElement(8, 11, Math.pow(a, 3));

    t.setElement(9, 3, 2);
    t.setElement(9, 6, 6 * a);
    t.setElement(9, 10, 12 * Math.pow(a, 2));
    t.setElement(9, 15, 20 * Math.pow(a, 3));

    t.setElement(10, 4, 1);
    t.setElement(10, 7, 2 * a);
    t.setElement(10, 11, 3 * Math.pow(a, 2));

    t.setElement(11, 5, 2);
    t.setElement(11, 8, 2 * a);
    t.setElement(11, 12, 2 * Math.pow(a, 2));
    t.setElement(11, 16, 2 * Math.pow(a, 3));

    t.setElement(12, 0, 1);
    t.setElement(12, 2, c);
    t.setElement(12, 5, Math.pow(c, 2));
    t.setElement(12, 9, Math.pow(c, 3));
    t.setElement(12, 14, Math.pow(c, 4));
    t.setElement(12, 19, Math.pow(c, 5));

    t.setElement(13, 1, 1);
    t.setElement(13, 4, c);
    t.setElement(13, 8, Math.pow(c, 2));
    t.setElement(13, 13, Math.pow(c, 3));
    t.setElement(13, 18, Math.pow(c, 4));

    t.setElement(14, 2, 1);
    t.setElement(14, 5, 2 * c);
    t.setElement(14, 9, 3 * Math.pow(c, 2));
    t.setElement(14, 14, 4 * Math.pow(c, 3));
    t.setElement(14, 19, 5 * Math.pow(c, 4));

    t.setElement(15, 3, 2);
    t.setElement(15, 7, 2 * c);
    t.setElement(15, 12, 2 * Math.pow(c, 2));
    t.setElement(15, 17, 2 * Math.pow(c, 3));

    t.setElement(16, 4, 1);
    t.setElement(16, 8, 2 * c);
    t.setElement(16, 13, 3 * Math.pow(c, 2));
    t.setElement(16, 18, 4 * Math.pow(c, 3));

    t.setElement(17, 5, 2);
    t.setElement(17, 9, 6 * c);
    t.setElement(17, 14, 12 * Math.pow(c, 2));
    t.setElement(17, 19, 20 * Math.pow(c, 3));

    t.setElement(18, 15, 5 * Math.pow(a, 4) * c);
    t.setElement(18, 16, (3 * Math.pow(a, 2) * Math.pow(c, 3) - 2 * Math.pow(a, 4) * c));
    t.setElement(18, 17, (-2 * a * Math.pow(c, 4) + 3 * Math.pow(a, 3) * Math.pow(c, 2)));
    t.setElement(18, 18, (Math.pow(c, 5) - 4 * Math.pow(a, 2) * Math.pow(c, 3)));
    t.setElement(18, 19, 5 * a * Math.pow(c, 4));

    t.setElement(19, 15, 5 * Math.pow(b, 4) * c);
    t.setElement(19, 16, (3 * Math.pow(b, 2) * Math.pow(c, 3) - 2 * Math.pow(b, 4) * c));
    t.setElement(19, 17, (2 * b * Math.pow(c, 4) - 3 * Math.pow(b, 3) * Math.pow(c, 2)));
    t.setElement(19, 18, (Math.pow(c, 5) - 4 * Math.pow(b, 2) * Math.pow(c, 3)));
    t.setElement(19, 19, -5 * b * Math.pow(c, 4));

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
   * @param t t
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
   * @param e e
   * @param n n
   * @return fi
   */
  private IMatrix fi(double e, double n) {
    IMatrix fi = new IMatrix(1, 20);

    fi.setElement(0, 0, 1);
    fi.setElement(0, 1, e);
    fi.setElement(0, 2, n);
    fi.setElement(0, 3, e * e);
    fi.setElement(0, 4, e * n);
    fi.setElement(0, 5, n * n);
    fi.setElement(0, 6, e * e * e);
    fi.setElement(0, 7, e * e * n);
    fi.setElement(0, 8, e * n * n);
    fi.setElement(0, 9, n * n * n);
    fi.setElement(0, 10, e * e * e * e);
    fi.setElement(0, 11, e * e * e * n);
    fi.setElement(0, 12, e * e * n * n);
    fi.setElement(0, 13, e * n * n * n);
    fi.setElement(0, 14, n * n * n * n);
    fi.setElement(0, 15, e * e * e * e * e);
    fi.setElement(0, 16, e * e * e * n * n);
    fi.setElement(0, 17, e * e * n * n * n);
    fi.setElement(0, 18, e * n * n * n * n);
    fi.setElement(0, 19, n * n * n * n * n);

    return fi;
  }

  /**
   * 
   * @param e e
   * @param n n
   * @return fiee
   */
  private IMatrix fiee(double e, double n) {
    IMatrix fi = new IMatrix(1, 20);

    fi.setElement(0, 3, 2);
    fi.setElement(0, 6, 6 * e);
    fi.setElement(0, 7, 2 * n);
    fi.setElement(0, 10, 12 * e * e);
    fi.setElement(0, 11, 6 * e * n);
    fi.setElement(0, 12, 2 * n * n);
    fi.setElement(0, 15, 20 * e * e * e);
    fi.setElement(0, 16, 6 * e * n * n);
    fi.setElement(0, 17, 2 * n * n * n);

    return fi;
  }

  /**
   * 
   * @param e e
   * @param n n
   * @return finn
   */
  private IMatrix finn(double e, double n) {
    IMatrix fi = new IMatrix(1, 20);

    fi.setElement(0, 5, 2);
    fi.setElement(0, 8, 2 * e);
    fi.setElement(0, 9, 6 * n);
    fi.setElement(0, 12, 2 * e * e);
    fi.setElement(0, 13, 6 * e * n);
    fi.setElement(0, 14, 12 * n * n);
    fi.setElement(0, 16, 2 * e * e * e);
    fi.setElement(0, 17, 6 * e * e * n);
    fi.setElement(0, 18, 12 * e * n * n);
    fi.setElement(0, 19, 20 * n * n * n);

    return fi;
  }

  /**
   * 
   * @param e e
   * @param n n
   * @return fien
   */
  private IMatrix fien(double e, double n) {
    IMatrix fi = new IMatrix(1, 20);

    fi.setElement(0, 4, 1);
    fi.setElement(0, 7, 2 * e);
    fi.setElement(0, 8, 2 * n);
    fi.setElement(0, 11, 3 * e * e);
    fi.setElement(0, 12, 4 * e * n);
    fi.setElement(0, 13, 3 * n * n);
    fi.setElement(0, 16, 6 * e * e * n);
    fi.setElement(0, 17, 6 * e * n * n);
    fi.setElement(0, 18, 4 * n * n * n);

    return fi;
  }

  /**
   * 
   * @param a a
   * @return reduced tensor
   */
  private IVector reduceTensor(IMatrix a) {
    IVector vector = new IVector(18);
    for (int i = 0; i < 18; i++) {
      vector.setElement(i, a.getElement(0, i));
    }
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new L2();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new T3();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new T3();
  }

  /** {@inheritDoc} */
  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 6 };
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public int getIntegrationOrder() {
    return 6;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfNodes() {
    return 3;
  }

}
