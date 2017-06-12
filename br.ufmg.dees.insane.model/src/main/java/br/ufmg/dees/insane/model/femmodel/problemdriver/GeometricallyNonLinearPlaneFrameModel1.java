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
 * @author Jonatas Medeiros, Roque Pitangueira
 * @since May 2010, last modified January 2011
 */
public class GeometricallyNonLinearPlaneFrameModel1 extends GeometricallyNonLinearPlaneFrame {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "GeometricallyNonLinearPlaneFrameModel1";
  }

  /**
   * getIncrementalC.
   * @param e element
   * @return matrix c
   */
  public IMatrix getIncrementalC(Element e) {
    IMatrix k = new IMatrix(6, 6);
    k.add(this.getKeFromE1(e), this.getKgFromE1(e));
    return k;
  }

  /**
   * getF.
   * @param e element
   * @return f
   */
  public IVector getF(Element e) {
    IVector f = new IVector(6);
    f.zero();
    f.set(this.getFFromE1(e));
    return f;
  }

  /**
   * getL0X.
   * @param e element
   * @return l
   */
  private double getL0X(Element e) {
    IMatrix coordGlobal = e.getCartesianNodalCoordsMatrix();
    double l = (coordGlobal.getElement(1, 0) - coordGlobal.getElement(0, 0));
    return l;
  }

  /**
   * getL0Y.
   * @param e element
   * @return l
   */
  private double getL0Y(Element e) {
    IMatrix coordGlobal = e.getCartesianNodalCoordsMatrix();
    double l = (coordGlobal.getElement(1, 1) - coordGlobal.getElement(0, 1));
    return l;
  }

  /**
   * getL0.
   * @param e element
   * @return l
   */
  private double getL0(Element e) {
    double l0x = this.getL0X(e);
    double l0y = this.getL0Y(e);
    double l = Math.pow((l0x * l0x) + (l0y * l0y), 0.5);
    return l;

  }

  /**
   * getL.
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
   * getAlfa.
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
   * getAlfaZero.
   * @param e element
   * @return alpha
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
   * getTransfomationMatrix.
   * @param e element
   * @return vector f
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
   * getKEFromE1.
   * @param e element
   * @return vector f
   */
  public IMatrix getKeFromE1(Element e) {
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
   * getKgFromE1.
   * @param e element
   * @return matrix
   */
  public IMatrix getKgFromE1(Element e) {
    FrameElement e1 = (FrameElement) e;

    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double l = this.getL(e);
    double lo = this.getL0(e1);
    double alfa = this.getAlfa(e1);
    double alfaZero = this.getAlfaZero(e1);
    double s = Math.sin(alfa);
    double c = Math.cos(alfa);
    double fiz1 = displacement.getElement(0, 2);
    double fiz2 = displacement.getElement(1, 2);

    double tetaz1 = fiz1 - (alfa - alfaZero);
    double tetaz2 = fiz2 - (alfa - alfaZero);

    double u2 = l - lo;

    double elasticity = e1.getPropertiesArray()[1];
    double iz = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double ea = elasticity * a;
    double ei = elasticity * iz;
    double s2 = s * s;
    double c2 = c * c;
    double l2 = l * l;

    IMatrix k = new IMatrix(6, 6);

    k.setElement(0, 0, ((ea * s2 * u2) / (l * lo)) - ((12 * ei * c * s * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(0, 1, ((6 * ei * (c2 - s2) * (tetaz1 + tetaz2)) / (l2 * lo)) - ((ea * c * s * u2) / (l * lo)));
    k.setElement(0, 2, 0.0);
    k.setElement(0, 3, ((12 * ei * c * s * (tetaz1 + tetaz2)) / (l2 * lo)) - ((ea * s2 * u2) / (l * lo)));
    k.setElement(0, 4, ((ea * c * s * u2) / (l * lo)) - ((6 * ei * (c2 - s2) * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(0, 5, 0.0);

    k.setElement(1, 0, ((6 * ei * (c2 - s2) * (tetaz1 + tetaz2)) / (l2 * lo)) - ((ea * c * s * u2) / (l * lo)));
    k.setElement(1, 1, ((ea * c2 * u2) / (l * lo)) + ((12 * ei * c * s * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(1, 2, 0.0);
    k.setElement(1, 3, ((ea * c * s * u2) / (l * lo)) - ((6 * ei * (c2 - s2) * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(1, 4, (-(ea * c2 * u2) / (l * lo)) - ((12 * ei * c * s * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(1, 5, 0.0);

    k.setElement(2, 0, 0.0);
    k.setElement(2, 1, 0.0);
    k.setElement(2, 2, 0.0);
    k.setElement(2, 3, 0.0);
    k.setElement(2, 4, 0.0);
    k.setElement(2, 5, 0.0);

    k.setElement(3, 0, ((12 * ei * c * s * (tetaz1 + tetaz2)) / (l2 * lo)) - ((ea * s2 * u2) / (l * lo)));
    k.setElement(3, 1, ((ea * c * s * u2) / (l * lo)) - ((6 * ei * (c2 - s2) * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(3, 2, 0.0);
    k.setElement(3, 3, ((ea * s2 * u2) / (l * lo)) - ((12 * ei * c * s * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(3, 4, ((6 * ei * (c2 - s2) * (tetaz1 + tetaz2)) / (l2 * lo)) - ((ea * c * s * u2) / (l * lo)));
    k.setElement(3, 5, 0.0);

    k.setElement(4, 0, ((ea * c * s * u2) / (l * lo)) - ((6 * ei * (c2 - s2) * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(4, 1, (-(ea * c2 * u2) / (l * lo)) - ((12 * ei * c * s * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(4, 2, 0.0);
    k.setElement(4, 3, ((6 * ei * (c2 - s2) * (tetaz1 + tetaz2)) / (l2 * lo)) - ((ea * c * s * u2) / (l * lo)));
    k.setElement(4, 4, ((ea * c2 * u2) / (l * lo)) + ((12 * ei * c * s * (tetaz1 + tetaz2)) / (l2 * lo)));
    k.setElement(4, 5, 0.0);

    k.setElement(5, 0, 0.0);
    k.setElement(5, 1, 0.0);
    k.setElement(5, 2, 0.0);
    k.setElement(5, 3, 0.0);
    k.setElement(5, 4, 0.0);
    k.setElement(5, 5, 0.0);

    return k;
  }

  /**
   * getFFromE1.
   * @param e element
   * @return vector f
   */
  private IVector getFFromE1(Element e) {
    FrameElement e1 = (FrameElement) e;

    IMatrix displacement = e.getCartesianNodalDisplacementsMatrix();
    double l = this.getL(e);
    double lo = this.getL0(e1);
    double alfa = this.getAlfa(e1);
    double alfaZero = this.getAlfaZero(e1);
    double fiz1 = displacement.getElement(0, 2);
    double fiz2 = displacement.getElement(1, 2);

    double tetaz1 = fiz1 - (alfa - alfaZero);
    double tetaz2 = fiz2 - (alfa - alfaZero);

    double u2 = l - lo;

    double elasticity = e1.getPropertiesArray()[1];
    double iz = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double ei = elasticity * iz;
    double ea = elasticity * a;

    IVector fLocal = new IVector(6);
    fLocal.zero();

    fLocal.setElement(0, -(ea * u2) / lo);
    fLocal.setElement(1, (6 * ei * (tetaz1 + tetaz2)) / (l * lo));
    fLocal.setElement(2, (2 * ei * (2 * tetaz1 + tetaz2)) / lo);
    fLocal.setElement(3, (ea * u2) / lo);
    fLocal.setElement(4, -(6 * ei * (tetaz1 + tetaz2)) / (l * lo));
    fLocal.setElement(5, (2 * ei * (tetaz1 + 2 * tetaz2)) / lo);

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