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
 * A class representing a cubic curve.
 *
 */
public class CubicCurve extends Curve implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  private IPoint3d pIni;
  private IPoint3d pEnd;
  private IPoint3d ctrl1;
  private IPoint3d ctrl2;

  /**
   * The default constructor.
   */
  public CubicCurve() {
  }

  /**
   * This constructor receives four points.
   * 
   * @param p1
   *          point 1
   * @param ctrl1
   *          control point 1
   * @param ctrl2
   *          control point 2
   * @param p2
   *          point 2
   */
  public CubicCurve(IPoint3d p1, IPoint3d ctrl1, IPoint3d ctrl2, IPoint3d p2) {
    this.pIni = p1;
    this.ctrl1 = ctrl1;
    this.ctrl2 = ctrl2;
    this.pEnd = p2;
    this.setControl(ctrl1);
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
   * Returns the first control point of the curve.
   * 
   * @return the first control point of the curve
   */
  public IPoint3d getControlPoint1() {
    return ctrl1;
  }

  /**
   * Returns the second control point of the curve.
   * 
   * @return the second control point of the curve
   */
  public IPoint3d getControlPoint2() {
    return ctrl2;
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
    double nx, ny, t;
    double p1x, p1y, p2x, p2y, ctrl1x, ctrl1y, ctrl2x, ctrl2y;
    p1x = pIni.getX();
    p1y = pIni.getY();
    p2x = pEnd.getX();
    p2y = pEnd.getY();
    ctrl1x = ctrl1.getX();
    ctrl1y = ctrl1.getY();
    ctrl2x = ctrl2.getX();
    ctrl2y = ctrl2.getY();
    IPoint3d[] mapping = new IPoint3d[this.getNParts() + 1];
    for (int count = 0; count <= this.getNParts(); count++) {
      t = (double) count / this.getNParts();
      nx = -p1x * Math.pow(t, 3) + 3 * p1x * Math.pow(t, 2) + p1x + p2x * Math.pow(t, 3) + 3 * Math.pow(t, 3) * ctrl1x
          - 6 * Math.pow(t, 2) * ctrl1x - 3 * t * p1x + 3 * t * ctrl1x - 3 * Math.pow(t, 3) * ctrl2x
          + 3 * Math.pow(t, 2) * ctrl2x;
      ny = -p1y * Math.pow(t, 3) + 3 * p1y * Math.pow(t, 2) + p1y + p2y * Math.pow(t, 3) + 3 * Math.pow(t, 3) * ctrl1y
          - 6 * Math.pow(t, 2) * ctrl1y - 3 * t * p1y + 3 * t * ctrl1y - 3 * Math.pow(t, 3) * ctrl2y
          + 3 * Math.pow(t, 2) * ctrl2y;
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
    double nx, ny;
    double p1x, p1y, p2x, p2y, ctrl1x, ctrl1y, ctrl2x, ctrl2y;
    p1x = pIni.getX();
    p1y = pIni.getY();
    p2x = pEnd.getX();
    p2y = pEnd.getY();
    ctrl1x = ctrl1.getX();
    ctrl1y = ctrl1.getY();
    ctrl2x = ctrl2.getX();
    ctrl2y = ctrl2.getY();
    nx = -p1x * Math.pow(t, 3) + 3 * p1x * Math.pow(t, 2) + p1x + p2x * Math.pow(t, 3) + 3 * Math.pow(t, 3) * ctrl1x
        - 6 * Math.pow(t, 2) * ctrl1x - 3 * t * p1x + 3 * t * ctrl1x - 3 * Math.pow(t, 3) * ctrl2x
        + 3 * Math.pow(t, 2) * ctrl2x;
    ny = -p1y * Math.pow(t, 3) + 3 * p1y * Math.pow(t, 2) + p1y + p2y * Math.pow(t, 3) + 3 * Math.pow(t, 3) * ctrl1y
        - 6 * Math.pow(t, 2) * ctrl1y - 3 * t * p1y + 3 * t * ctrl1y - 3 * Math.pow(t, 3) * ctrl2y
        + 3 * Math.pow(t, 2) * ctrl2y;
    IPoint3d[] mapping = new IPoint3d[1];
    mapping[0] = new IPoint3d(nx, ny, pIni.getZ());
    this.setDiscrete(mapping);
    return this.getDiscrete()[0];
  }

  /**
   * Return the ctrl1.
   * 
   * @return the ctrl1
   */
  public IPoint3d getCtrl1() {
    return ctrl1;
  }

  /**
   * @param ctrl1
   *          the ctrl1 to set
   */
  public void setCtrl1(IPoint3d ctrl1) {
    this.ctrl1 = ctrl1;
  }

  /**
   * Return the ctrl2.
   * 
   * @return the ctrl2
   */
  public IPoint3d getCtrl2() {
    return ctrl2;
  }

  /**
   * @param ctrl2
   *          the ctrl2 to set
   */
  public void setCtrl2(IPoint3d ctrl2) {
    this.ctrl2 = ctrl2;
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
    IPoint3d aux1 = (IPoint3d) pEnd.clone();
    pEnd = (IPoint3d) pIni.clone();
    pIni = aux1;
    IPoint3d aux2 = (IPoint3d) ctrl2.clone();
    ctrl2 = (IPoint3d) ctrl1.clone();
    ctrl1 = aux2;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isSimilar(Curve curve) {
    boolean isSimilar;
    if (curve instanceof CubicCurve) {
      CubicCurve curveAux = (CubicCurve) curve;
      isSimilar = (this.getPIni().isTheSame(curveAux.getPIni()) && this.getPEnd().isTheSame(curveAux.getPEnd())
          && this.getCtrl1().isTheSame(curveAux.getCtrl1()) && this.getCtrl2().isTheSame(curveAux.getCtrl2()))
          || (this.getPIni().isTheSame(curveAux.getPEnd()) && this.getPEnd().isTheSame(curveAux.getPIni())
              && this.getCtrl1().isTheSame(curveAux.getCtrl2()) && this.getCtrl2().isTheSame(curveAux.getCtrl1()));
    } else {
      isSimilar = false;
    }

    return isSimilar;
  }

}
