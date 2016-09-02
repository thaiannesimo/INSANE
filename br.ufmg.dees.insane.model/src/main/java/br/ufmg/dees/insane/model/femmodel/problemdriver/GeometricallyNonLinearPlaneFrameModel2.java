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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.FrameElement;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * Problem driver for geometrically non-linear analysis of frame elements.
 * 
 * @author Jonatas Medeiros, Roque Pitangueira
 * @since May 2010, last modified January 2011
 */
public class GeometricallyNonLinearPlaneFrameModel2 extends GeometricallyNonLinearPlaneFrame {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public String getLabel() {
    return "GeometricallyNonLinearPlaneFrameModel2";
  }

  /** {@inheritDoc} */
  public IMatrix getIncrementalC(Element e) {
    IMatrix k = new IMatrix(6, 6);
    k.add(this.getKt1FromE2(e), this.getKt2FromE2(e));
    k.add(this.getKt3FromE2(e));
    return k;
  }

  /** {@inheritDoc} */
  public IVector getF(Element e) {
    IVector f = new IVector(6);
    f.zero();
    f.set(this.getFFromE2(e));
    return f;
  }

  /**
   * @param e element
   * @return l
   */
  private double getL0X(Element e) {
    IMatrix coordGlobal = e.getCartesianNodalCoordsMatrix();
    double l = (coordGlobal.getElement(1, 0) - coordGlobal.getElement(0, 0));
    return l;
  }

  /**
   * @param e element
   * @return l
   */
  private double getL0Y(Element e) {
    IMatrix coordGlobal = e.getCartesianNodalCoordsMatrix();
    double l = (coordGlobal.getElement(1, 1) - coordGlobal.getElement(0, 1));
    return l;
  }

  /**
   * @param e element
   * @return l
   */
  private double getL0(Element e) {
    double lOX = this.getL0X(e);
    double lOY = this.getL0Y(e);
    double l = Math.pow((lOX * lOX) + (lOY * lOY), 0.5);
    return l;
  }

  /**
   * @param e element
   * @return l
   */
  private double getL(Element e) {
    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double auxL1 = Math
        .pow(this.getL0X(e) + displacement.getElement(1, 0) - displacement.getElement(0, 0), 2);
    double auxL2 = Math
        .pow(this.getL0Y(e) + displacement.getElement(1, 1) - displacement.getElement(0, 1), 2);
    double l = Math.pow(auxL1 + auxL2, 0.5);
    return l;
  }

  /**
   * @param e element
   * @return alfa
   */
  private double getAlfa(Element e) {
    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double lX = this.getL0X(e) + displacement.getElement(1, 0) - displacement.getElement(0, 0);
    double lY = this.getL0Y(e) + displacement.getElement(1, 1) - displacement.getElement(0, 1);
    double l = Math.pow((lX * lX) + (lY * lY), 0.5);
    double a = Math.acos(lX / l);
    if (l == 0.0) {
      a = 0.0;
    }
    if (lX > 0.0) {
      if (lY * lX < 0.0) {
        a = -a;
      }
    } else if (lX < 0.0) {
      if (lY * lX > 0.0) {
        a = -a;
      }
    } else if (lX == 0.0) {
      if (lY <= 0.0) {
        a = (-Math.PI) / 2.0;
      }
    }
    return a;
  }

  /**
   * @param e element
   * @return alfa
   */
  private double getAlfaZero(Element e) {
    double l0X = this.getL0X(e);
    double l0Y = this.getL0Y(e);
    double l = Math.pow((l0X * l0X) + (l0Y * l0Y), 0.5);
    double a = Math.acos(l0X / l);
    if (l == 0.0) {
      a = 0.0;
    }
    if (l0X > 0.0) {
      if (l0Y * l0X < 0.0) {
        a = -a;
      }
    } else if (l0X < 0.0) {
      if (l0Y * l0X > 0.0) {
        a = -a;
      }
    } else if (l0X == 0.0) {
      if (l0Y <= 0.0) {
        a = (-Math.PI) / 2.0;
      }
    }
    return a;
  }

  /**
   * @param e element
   * @return matrix
   */
  private IMatrix getTransfomationMatrix(Element e) {
    FrameElement e1 = (FrameElement) e;
    double alfa = this.getAlfa(e1);
    double s = Math.sin(alfa);
    double c = Math.cos(alfa);

    IMatrix t = new IMatrix(6, 6);

    t.setElement(0, 0, c);
    t.setElement(0, 1, s);
    t.setElement(1, 0, -s);
    t.setElement(1, 1, c);

    t.setElement(2, 2, 1.0);

    t.setElement(3, 3, c);
    t.setElement(3, 4, s);
    t.setElement(4, 3, -s);
    t.setElement(4, 4, c);

    t.setElement(5, 5, 1.0);

    return t;
  }

  /**
   * @param e element
   * @return matrix
   */
  public IMatrix getKt1FromE2(Element e) {
    FrameElement e1 = (FrameElement) e;

    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double l = this.getL(e);
    double elasticity = e1.getPropertiesArray()[1];
    double i = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double lo = this.getL0(e1);
    double lo2 = lo * lo;

    double alfa = this.getAlfa(e1);
    double alfaZero = this.getAlfaZero(e1);

    double s = Math.sin(alfa);
    double c = Math.cos(alfa);

    double fiz1 = displacement.getElement(0, 2);
    double fiz2 = displacement.getElement(1, 2);

    double tetaZ1 = fiz1 - (alfa - alfaZero);
    double tetaZ12 = tetaZ1 * tetaZ1;
    double tetaZ2 = fiz2 - (alfa - alfaZero);
    double tetaZ22 = tetaZ2 * tetaZ2;
    double escalar = (elasticity) / lo; // deducao Tese

    IMatrix kAux1 = new IMatrix(3, 3);

    kAux1.setElement(0, 0, a);
    kAux1.setElement(0, 1, ((a * lo) / 30) * (4 * tetaZ1 - tetaZ2));
    kAux1.setElement(0, 2, ((a * lo) / 30) * (4 * tetaZ2 - tetaZ1));

    kAux1.setElement(1, 0, ((a * lo) / 30) * (4 * tetaZ1 - tetaZ2));
    kAux1.setElement(1, 1,
        4 * i + ((a * lo2) / (900)) * (16 * tetaZ12 - 8 * tetaZ1 * tetaZ2 + tetaZ22));
    kAux1.setElement(1, 2,
        2 * i + ((a * lo2) / (900)) * (4 * tetaZ1 - tetaZ2) * (4 * tetaZ2 - tetaZ1));

    kAux1.setElement(2, 0, ((a * lo) / 30) * (4 * tetaZ2 - tetaZ1));
    kAux1.setElement(2, 1,
        2 * i + ((a * lo2) / (900)) * (4 * tetaZ1 - tetaZ2) * (4 * tetaZ2 - tetaZ1));
    kAux1.setElement(2, 2,
        4 * i + ((a * lo2) / (900)) * (16 * tetaZ22 - 8 * tetaZ1 * tetaZ2 + tetaZ12));

    kAux1.scale(escalar);

    IMatrix t = new IMatrix(3, 6);

    t.setElement(0, 0, -c);
    t.setElement(0, 1, -s);
    t.setElement(0, 2, 0.0);
    t.setElement(0, 3, c);
    t.setElement(0, 4, s);
    t.setElement(0, 5, 0.0);

    t.setElement(1, 0, -s / l);
    t.setElement(1, 1, c / l);
    t.setElement(1, 2, 1.0);
    t.setElement(1, 3, s / l);
    t.setElement(1, 4, -c / l);
    t.setElement(1, 5, 0.0);

    t.setElement(2, 0, -s / l);
    t.setElement(2, 1, c / l);
    t.setElement(2, 2, 0);
    t.setElement(2, 3, s / l);
    t.setElement(2, 4, -c / l);
    t.setElement(2, 5, 1.0);

    IMatrix tTranspose = new IMatrix(t);
    tTranspose.transpose();

    IMatrix kT1 = new IMatrix(6, 3);
    kT1.mul(tTranspose, kAux1);
    kT1.mul(t);

    return kT1;
  }

  /**
   * @param e element
   * @return matrix
   */
  public IMatrix getKt2FromE2(Element e) {
    FrameElement e1 = (FrameElement) e;

    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double l = this.getL(e);
    double elasticity = e1.getPropertiesArray()[1];
    double a = e1.getPropertiesArray()[7];
    double lo = this.getL0(e1);

    double alfa = this.getAlfa(e1);
    double alfaZero = this.getAlfaZero(e1);

    double s = Math.sin(alfa);
    double c = Math.cos(alfa);

    double fiz1 = displacement.getElement(0, 2);
    double fiz2 = displacement.getElement(1, 2);

    double tetaZ1 = fiz1 - (alfa - alfaZero);
    double tetaZ12 = tetaZ1 * tetaZ1;
    double tetaZ2 = fiz2 - (alfa - alfaZero);
    double tetaZ22 = tetaZ2 * tetaZ2;

    double u2 = l - lo;
    double n = elasticity * a
        * ((u2 / lo) + ((tetaZ12) / 15) + ((tetaZ22) / 15) - ((tetaZ1 * tetaZ2) / 30)); // dedu���ao
                                                                                        // Jonatas

    IMatrix kAux1 = new IMatrix(3, 3);

    kAux1.setElement(0, 0, 0.0);
    kAux1.setElement(0, 1, 0.0);
    kAux1.setElement(0, 2, 0.0);

    kAux1.setElement(1, 0, 0.0);
    kAux1.setElement(1, 1, (2 * lo * n) / (15));
    kAux1.setElement(1, 2, -(lo * n) / (30));

    kAux1.setElement(2, 0, 0.0);
    kAux1.setElement(2, 1, -(lo * n) / (30));
    kAux1.setElement(2, 2, (2 * lo * n) / (15));

    IMatrix t = new IMatrix(3, 6);

    t.setElement(0, 0, -c);
    t.setElement(0, 1, -s);
    t.setElement(0, 2, 0.0);
    t.setElement(0, 3, c);
    t.setElement(0, 4, s);
    t.setElement(0, 5, 0.0);

    t.setElement(1, 0, -s / l);
    t.setElement(1, 1, c / l);
    t.setElement(1, 2, 1.0);
    t.setElement(1, 3, s / l);
    t.setElement(1, 4, -c / l);
    t.setElement(1, 5, 0.0);

    t.setElement(2, 0, -s / l);
    t.setElement(2, 1, c / l);
    t.setElement(2, 2, 0);
    t.setElement(2, 3, s / l);
    t.setElement(2, 4, -c / l);
    t.setElement(2, 5, 1.0);

    IMatrix tTranspose = new IMatrix(t);
    tTranspose.transpose();

    IMatrix kT2 = new IMatrix(6, 3);
    kT2.mul(tTranspose, kAux1);
    kT2.mul(t);

    return kT2;
  }

  /**
   * @param e element
   * @return matrix
   */
  public IMatrix getKt3FromE2(Element e) {
    FrameElement e1 = (FrameElement) e;

    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double l = this.getL(e);
    double elasticity = e1.getPropertiesArray()[1];
    double i = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double lo = this.getL0(e1);
    double lo2 = lo * lo;

    double alfa = this.getAlfa(e1);
    double alfaZero = this.getAlfaZero(e1);

    double s = Math.sin(alfa);
    double c = Math.cos(alfa);

    double fiz1 = displacement.getElement(0, 2);
    double fiz2 = displacement.getElement(1, 2);

    double tetaZ1 = fiz1 - (alfa - alfaZero);
    double tetaZ12 = tetaZ1 * tetaZ1;
    double tetaZ13 = tetaZ1 * tetaZ1 * tetaZ1;
    double tetaZ2 = fiz2 - (alfa - alfaZero);
    double tetaZ22 = tetaZ2 * tetaZ2;
    double tetaZ23 = tetaZ2 * tetaZ2 * tetaZ2;

    double u2 = l - lo;

    double fc1 = (elasticity * a
        * (2 * lo * tetaZ12 - lo * tetaZ1 * tetaZ2 + 2 * lo * tetaZ22 + 30 * u2)) / (30 * lo);
    double fc2 = (elasticity * (8 * a * lo2 * tetaZ13 - 6 * a * lo2 * tetaZ12 * tetaZ2
        + 9 * a * lo2 * tetaZ1 * tetaZ22 - 2 * a * lo2 * tetaZ23 + 120 * a * u2 * lo * tetaZ1
        - 30 * a * u2 * lo * tetaZ2 + 3600 * i * tetaZ1 + 1800 * i * tetaZ2)) / (900 * lo);
    double fc3 = (elasticity * (9 * a * lo2 * tetaZ12 * tetaZ2 - 2 * a * lo2 * tetaZ13
        - 6 * a * lo2 * tetaZ1 * tetaZ22 + 8 * a * lo2 * tetaZ23 - 30 * a * u2 * lo * tetaZ1
        + 120 * a * u2 * lo * tetaZ2 + 1800 * i * tetaZ1 + 3600 * i * tetaZ2)) / (900 * lo);

    IMatrix r = new IMatrix(6, 1);
    r.setElement(0, 0, -c);
    r.setElement(1, 0, -s);
    r.setElement(2, 0, 0.0);
    r.setElement(3, 0, c);
    r.setElement(4, 0, s);
    r.setElement(5, 0, 0.0);

    IMatrix z = new IMatrix(6, 1);
    z.setElement(0, 0, s);
    z.setElement(1, 0, -c);
    z.setElement(2, 0, 0.0);
    z.setElement(3, 0, -s);
    z.setElement(4, 0, c);
    z.setElement(5, 0, 0.0);

    IMatrix rTranspose = new IMatrix(r);
    rTranspose.transpose();

    IMatrix zTranspose = new IMatrix(z);
    zTranspose.transpose();

    IMatrix aux1 = new IMatrix(6, 6);
    aux1.mul(z, zTranspose);
    aux1.scale(fc1 / l);

    IMatrix aux2 = new IMatrix(6, 6);
    aux2.mul(r, zTranspose);

    IMatrix aux3 = new IMatrix(6, 6);
    aux3.mul(z, rTranspose);
    aux3.add(aux2);
    aux3.scale((fc2 + fc3) / (l * l));

    IMatrix kT3 = new IMatrix(6, 6);
    kT3.add(aux1, aux3);

    return kT3;
  }

  /**
   * @param e element
   * @return vector
   */
  private IVector getFFromE2(Element e) {
    FrameElement e1 = (FrameElement) e;

    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double l = this.getL(e);
    double elasticity = e1.getPropertiesArray()[1];
    double i = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double lo = this.getL0(e1);
    double lo2 = lo * lo;

    double alfa = this.getAlfa(e1);
    double alfaZero = this.getAlfaZero(e1);
    double fiz1 = displacement.getElement(0, 2);
    double fiz2 = displacement.getElement(1, 2);

    double tetaZ1 = fiz1 - (alfa - alfaZero);
    double tetaZ12 = tetaZ1 * tetaZ1;
    double tetaZ13 = tetaZ1 * tetaZ1 * tetaZ1;
    double tetaZ2 = fiz2 - (alfa - alfaZero);
    double tetaZ22 = tetaZ2 * tetaZ2;
    double tetaZ23 = tetaZ2 * tetaZ2 * tetaZ2;

    double u2 = l - lo;

    double fc1 = (elasticity * a
        * (2 * lo * tetaZ12 - lo * tetaZ1 * tetaZ2 + 2 * lo * tetaZ22 + 30 * u2)) / (30 * lo);
    double fc2 = (elasticity * (8 * a * lo2 * tetaZ13 - 6 * a * lo2 * tetaZ12 * tetaZ2
        + 9 * a * lo2 * tetaZ1 * tetaZ22 - 2 * a * lo2 * tetaZ23 + 120 * a * u2 * lo * tetaZ1
        - 30 * a * u2 * lo * tetaZ2 + 3600 * i * tetaZ1 + 1800 * i * tetaZ2)) / (900 * lo);
    double fc3 = (elasticity * (9 * a * lo2 * tetaZ12 * tetaZ2 - 2 * a * lo2 * tetaZ13
        - 6 * a * lo2 * tetaZ1 * tetaZ22 + 8 * a * lo2 * tetaZ23 - 30 * a * u2 * lo * tetaZ1
        + 120 * a * u2 * lo * tetaZ2 + 1800 * i * tetaZ1 + 3600 * i * tetaZ2)) / (900 * lo);

    IVector fLocal = new IVector(6);
    fLocal.zero();

    fLocal.setElement(0, -fc1);
    fLocal.setElement(1, (fc2 / l) + fc3 / l);
    fLocal.setElement(2, fc2);
    fLocal.setElement(3, fc1);
    fLocal.setElement(4, (-fc2 / l) - fc3 / l);
    fLocal.setElement(5, fc3);

    IMatrix tTranspose = new IMatrix(this.getTransfomationMatrix(e1));
    tTranspose.transpose();

    IVector f = new IVector(6);
    f.zero();
    f.mul(tTranspose, fLocal);

    e1.setActionsAtExtremities(f);
    e1.setActionsAtExtremitiesPreviousIteration();

    return f;
  }

}