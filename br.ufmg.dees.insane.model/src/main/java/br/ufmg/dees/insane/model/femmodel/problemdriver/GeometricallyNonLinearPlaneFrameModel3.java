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
 * @author Jonatas.
 * 
 */
public class GeometricallyNonLinearPlaneFrameModel3 extends GeometricallyNonLinearPlaneFrame {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "GeometricallyNonLinearPlaneFrameModel1";
  }

  /** {@inheritDoc} */
  public IMatrix getIncrementalC(Element e) {
    IMatrix k = new IMatrix(6, 6);
    k.add(this.getKEFromE1(e), this.getKt2FromE2(e));
    return k;
  }

  /** {@inheritDoc} */
  public IVector getF(Element e) {
    IVector f = new IVector(6);
    f.zero();
    f.set(this.getFFromE3(e));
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
    double auxL1 = Math.pow(this.getL0X(e) + displacement.getElement(1, 0) - displacement.getElement(0, 0), 2);
    double auxL2 = Math.pow(this.getL0Y(e) + displacement.getElement(1, 1) - displacement.getElement(0, 1), 2);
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
   * @return l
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
    double n = elasticity * a * ((u2 / lo) + ((tetaZ12) / 15) + ((tetaZ22) / 15) - ((tetaZ1 * tetaZ2) / 30)); // dedu�ao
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
  public IMatrix getKEFromE1(Element e) {
    FrameElement e1 = (FrameElement) e;

    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double l = this.getL(e);
    double s = (this.getL0Y(e) + displacement.getElement(1, 1) - displacement.getElement(0, 1)) / l;
    double c = (this.getL0X(e) + displacement.getElement(1, 0) - displacement.getElement(0, 0)) / l;

    double elasticity = e1.getPropertiesArray()[1];
    double i = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double lo = this.getL0(e1);
    double c2 = c * c;
    double s2 = s * s;
    double al2 = a * l * l;
    double al = a * l;
    double escalar = (elasticity * a) / lo;

    IMatrix k = new IMatrix(6, 6);

    k.setElement(0, 0, (c2) + ((12 * i * s2) / al2));
    k.setElement(0, 1, (c * s) - ((12 * i * c * s) / al2));
    k.setElement(0, 2, -((6 * i * s) / al));
    k.setElement(0, 3, -(c2) - ((12 * i * s2) / al2));
    k.setElement(0, 4, -(c * s) + ((12 * i * c * s) / al2));
    k.setElement(0, 5, -((6 * i * s) / al));

    k.setElement(1, 0, (c * s) - ((12 * i * c * s) / al2));
    k.setElement(1, 1, (s2) + ((12 * i * c2) / al2));
    k.setElement(1, 2, ((6 * i * c) / al));
    k.setElement(1, 3, -(c * s) + ((12 * i * c * s) / al2));
    k.setElement(1, 4, -(s2) - ((12 * i * c2) / al2));
    k.setElement(1, 5, ((6 * i * c) / al));

    k.setElement(2, 0, -((6 * i * s) / al));
    k.setElement(2, 1, ((6 * i * c) / al));
    k.setElement(2, 2, ((4 * i) / a));
    k.setElement(2, 3, ((6 * i * s) / al));
    k.setElement(2, 4, -((6 * i * c) / al));
    k.setElement(2, 5, ((2 * i) / a));

    k.setElement(3, 0, -(c2) - ((12 * i * s2) / al2));
    k.setElement(3, 1, -(c * s) + ((12 * i * c * s) / al2));
    k.setElement(3, 2, ((6 * i * s) / al));
    k.setElement(3, 3, (c2) + ((12 * i * s2) / al2));
    k.setElement(3, 4, (c * s) - ((12 * i * c * s) / al2));
    k.setElement(3, 5, ((6 * i * s) / al));

    k.setElement(4, 0, -(c * s) + ((12 * i * c * s) / al2));
    k.setElement(4, 1, -(s2) - ((12 * i * c2) / al2));
    k.setElement(4, 2, -((6 * i * c) / al));
    k.setElement(4, 3, (c * s) - ((12 * i * c * s) / al2));
    k.setElement(4, 4, (s2) + ((12 * i * c2) / al2));
    k.setElement(4, 5, -((6 * i * c) / al));

    k.setElement(5, 0, -((6 * i * s) / al));
    k.setElement(5, 1, ((6 * i * c) / al));
    k.setElement(5, 2, ((2 * i) / a));
    k.setElement(5, 3, ((6 * i * s) / al));
    k.setElement(5, 4, -((6 * i * c) / al));
    k.setElement(5, 5, ((4 * i) / a));

    k.scale(escalar);
    return k;
  }

  /**
   * @param e element
   * @return vector
   */
  private IVector getFFromE3(Element e) {
    FrameElement e1 = (FrameElement) e;

    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double l = this.getL(e);
    double elasticity = e1.getPropertiesArray()[1];
    double i = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double lo = this.getL0(e1);

    double alfa = this.getAlfa(e1);
    double alfaZero = this.getAlfaZero(e1);
    double fiz1 = displacement.getElement(0, 2);
    double fiz2 = displacement.getElement(1, 2);

    double tetaZ1 = fiz1 - (alfa - alfaZero);
    double tetaZ12 = tetaZ1 * tetaZ1;
    double tetaZ2 = fiz2 - (alfa - alfaZero);
    double tetaZ22 = tetaZ2 * tetaZ2;

    double u2 = l - lo;

    double s = 0.0;
    double c = 1.0;
    double c2 = c * c;
    double s2 = s * s;
    double al2 = a * l * l;
    double al = a * l;
    double escalar = (elasticity * a) / lo;

    IMatrix kEFromE1 = new IMatrix(6, 6);

    kEFromE1.setElement(0, 0, (c2) + ((12 * i * s2) / al2));
    kEFromE1.setElement(0, 1, (c * s) - ((12 * i * c * s) / al2));
    kEFromE1.setElement(0, 2, -((6 * i * s) / al));
    kEFromE1.setElement(0, 3, -(c2) - ((12 * i * s2) / al2));
    kEFromE1.setElement(0, 4, -(c * s) + ((12 * i * c * s) / al2));
    kEFromE1.setElement(0, 5, -((6 * i * s) / al));

    kEFromE1.setElement(1, 0, (c * s) - ((12 * i * c * s) / al2));
    kEFromE1.setElement(1, 1, (s2) + ((12 * i * c2) / al2));
    kEFromE1.setElement(1, 2, ((6 * i * c) / al));
    kEFromE1.setElement(1, 3, -(c * s) + ((12 * i * c * s) / al2));
    kEFromE1.setElement(1, 4, -(s2) - ((12 * i * c2) / al2));
    kEFromE1.setElement(1, 5, ((6 * i * c) / al));

    kEFromE1.setElement(2, 0, -((6 * i * s) / al));
    kEFromE1.setElement(2, 1, ((6 * i * c) / al));
    kEFromE1.setElement(2, 2, ((4 * i) / a));
    kEFromE1.setElement(2, 3, ((6 * i * s) / al));
    kEFromE1.setElement(2, 4, -((6 * i * c) / al));
    kEFromE1.setElement(2, 5, ((2 * i) / a));

    kEFromE1.setElement(3, 0, -(c2) - ((12 * i * s2) / al2));
    kEFromE1.setElement(3, 1, -(c * s) + ((12 * i * c * s) / al2));
    kEFromE1.setElement(3, 2, ((6 * i * s) / al));
    kEFromE1.setElement(3, 3, (c2) + ((12 * i * s2) / al2));
    kEFromE1.setElement(3, 4, (c * s) - ((12 * i * c * s) / al2));
    kEFromE1.setElement(3, 5, ((6 * i * s) / al));

    kEFromE1.setElement(4, 0, -(c * s) + ((12 * i * c * s) / al2));
    kEFromE1.setElement(4, 1, -(s2) - ((12 * i * c2) / al2));
    kEFromE1.setElement(4, 2, -((6 * i * c) / al));
    kEFromE1.setElement(4, 3, (c * s) - ((12 * i * c * s) / al2));
    kEFromE1.setElement(4, 4, (s2) + ((12 * i * c2) / al2));
    kEFromE1.setElement(4, 5, -((6 * i * c) / al));

    kEFromE1.setElement(5, 0, -((6 * i * s) / al));
    kEFromE1.setElement(5, 1, ((6 * i * c) / al));
    kEFromE1.setElement(5, 2, ((2 * i) / a));
    kEFromE1.setElement(5, 3, ((6 * i * s) / al));
    kEFromE1.setElement(5, 4, -((6 * i * c) / al));
    kEFromE1.setElement(5, 5, ((4 * i) / a));

    kEFromE1.scale(escalar);

    double n = elasticity * a * ((u2 / lo) + ((tetaZ12) / 15) + ((tetaZ22) / 15) - ((tetaZ1 * tetaZ2) / 30)); // dedu�ao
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

    IMatrix tT = new IMatrix(t);
    tT.transpose();

    IMatrix kT2 = new IMatrix(6, 3);
    kT2.mul(tT, kAux1);
    kT2.mul(t);

    IMatrix k = new IMatrix(6, 6);
    k.add(kEFromE1, kT2);

    IVector dC = new IVector(6);
    dC.zero();

    dC.setElement(0, 0.0);
    dC.setElement(1, 0.0);
    dC.setElement(2, tetaZ1);
    dC.setElement(3, u2);
    dC.setElement(4, 0.0);
    dC.setElement(5, tetaZ2);

    IVector fLocal = new IVector(6);
    fLocal.zero();
    fLocal = k.mul(dC);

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