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

package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

/**
 * A class representing a quadratic curve.
 *
 */
public class QuadraticCurve extends Curve implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  private IPoint3d pIni;
  private IPoint3d pEnd;
  private IPoint3d ctrl;

  /**
   * The default constructor.
   */
  public QuadraticCurve() {
  }

  /**
   * This constructor receives three points.
   * 
   * @param p1
   *          point 1
   * @param ctrl
   *          control point
   * @param p2
   *          point 2
   */
  public QuadraticCurve(IPoint3d p1, IPoint3d ctrl, IPoint3d p2) {
    this.pIni = p1;
    this.ctrl = ctrl;
    this.pEnd = p2;
    this.setControlPoint(ctrl);
  }

  /**
   * Returns the initial point of the curve.
   * 
   * @return the initial point of the curve
   */
  public IPoint3d getPIni() {
    return pIni;
  }

  /**
   * Returns the end point of the curve.
   * 
   * @return the end point of the curve
   */
  public IPoint3d getPEnd() {
    return pEnd;
  }

  /**
   * Returns the control point of the curve.
   * 
   * @return the control point of the curve
   */
  public IPoint3d getControlPoint() {
    return ctrl;
  }

  /** {@inheritDoc} */
  @Override
  public void setNParts(int np) {
    super.setNParts(np);
    this.discrete();
  }

  /**
   * Discretizes this curve.
   */
  public void discrete() {
    double nx, ny, t, n;
    double p1x, p1y, p2x, p2y, ctrlx, ctrly;
    p1x = pIni.getX();
    p1y = pIni.getY();
    p2x = pEnd.getX();
    p2y = pEnd.getY();
    ctrlx = ctrl.getX();
    ctrly = ctrl.getY();
    IPoint3d[] mapping = new IPoint3d[this.getNParts() + 1];
    for (int count = 0; count <= this.getNParts(); count++) {
      t = (double) count / this.getNParts();
      n = 2;
      nx = -p1x * Math.pow(t, 2) + p1x + Math.pow(t, 2) * p2x - n * Math.pow(t, 2) * (ctrlx - p1x)
          + n * t * (ctrlx - p1x);
      ny = -p1y * Math.pow(t, 2) + p1y + Math.pow(t, 2) * p2y - n * Math.pow(t, 2) * (ctrly - p1y)
          + n * t * (ctrly - p1y);
      mapping[count] = new IPoint3d(nx, ny, pIni.getZ());
    }
    this.setDiscrete(mapping);
  }

  /**
   * Returns a point in the curve given the parameter 0 <= t <= 1.
   * 
   * @param t
   *          the parameterized variable.
   * @return an array of IPoint3d with the discrete points of this curve
   */
  public IPoint3d getPoint(double t) {
    double nx, ny, n;
    double p1x, p1y, p2x, p2y, ctrlx, ctrly;
    n = 2.0;
    p1x = pIni.getX();
    p1y = pIni.getY();
    p2x = pEnd.getX();
    p2y = pEnd.getY();
    ctrlx = ctrl.getX();
    ctrly = ctrl.getY();
    nx = -p1x * Math.pow(t, 2) + p1x + Math.pow(t, 2) * p2x - n * Math.pow(t, 2) * (ctrlx - p1x)
        + n * t * (ctrlx - p1x);
    ny = -p1y * Math.pow(t, 2) + p1y + Math.pow(t, 2) * p2y - n * Math.pow(t, 2) * (ctrly - p1y)
        + n * t * (ctrly - p1y);
    IPoint3d[] mapping = new IPoint3d[1];
    mapping[0] = new IPoint3d(nx, ny, pIni.getZ());
    this.setDiscrete(mapping);
    return this.getDiscrete()[0];
  }

  /**
   * @param ctrl
   *          the ctrl to set
   */
  public void setControlPoint(IPoint3d ctrl) {
    this.ctrl = ctrl;
  }

  /**
   * @param ini
   *          the pIni to set
   */
  public void setPIni(IPoint3d ini) {
    pIni = ini;
  }

  /**
   * @param end
   *          the pEnd to set
   */
  public void setPEnd(IPoint3d end) {
    pEnd = end;
  }

  /**
   * A method that inverts the curve.
   */
  public void invert() {
    IPoint3d aux = (IPoint3d) pIni.clone();
    pIni = (IPoint3d) pEnd.clone();
    pEnd = (IPoint3d) aux;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isSimilar(Curve curve) {
    boolean isSimilar;
    if (curve instanceof QuadraticCurve) {
      QuadraticCurve curveAux = (QuadraticCurve) curve;
      isSimilar = (this.getPIni().isTheSame(curveAux.getPIni()) && this.getPEnd().isTheSame(curveAux.getPEnd())
          && this.getControlPoint().isTheSame(curveAux.getControlPoint()))
          || (this.getPIni().isTheSame(curveAux.getPEnd()) && this.getPEnd().isTheSame(curveAux.getPIni())
              && this.getControlPoint().isTheSame(curveAux.getControlPoint()));
    } else {
      isSimilar = false;
    }

    return isSimilar;
  }

}
