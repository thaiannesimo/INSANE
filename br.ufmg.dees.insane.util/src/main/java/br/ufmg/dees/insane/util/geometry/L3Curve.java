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
 * The L3Curve class.
 * @author gabriel
 * 
 */
public class L3Curve extends Curve implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  private IPoint3d p1;
  private IPoint3d p2;
  private IPoint3d p3;

  /**
   * The default constructor.
   */
  public L3Curve() {
  }

  /**
   * This constructor receives four points.
   * 
   * @param p1
   *          point 1
   * @param p2
   *          point 2
   * @param p3
   *          point 3
   */
  public L3Curve(IPoint3d p1, IPoint3d p2, IPoint3d p3) {
    this.p1 = p1;
    this.p2 = p2;
    this.p3 = p3;
  }

  /**
   * This constructor receives three points.
   * 
   * @param discrete
   *          The array of four points in the curve.
   */
  public L3Curve(IPoint3d[] discrete) {
    this.p1 = discrete[0];
    this.p3 = discrete[2];
  }

  /**
   * Returns the initial point of the curve.
   * 
   * @return the initial point of the curve
   */
  public IPoint3d getPIni() {
    return p1;
  }

  /**
   * Returns the end point of the curve.
   * 
   * @return the end point of the curve
   */
  public IPoint3d getPEnd() {
    return p3;
  }

  /**
   * Returns the second point of the curve.
   * 
   * @return the second point of the curve
   */
  public IPoint3d getP2() {
    return p2;
  }

  @Override
  public void setNParts(int np) {
    super.setNParts(np);
    this.discrete();
  }

  /**
   * Discretizes this curve.
   */
  public void discrete() {

    IPoint3d[] mapping = new IPoint3d[this.getNParts() + 1];

    for (int count = 0; count <= this.getNParts(); count++) {

      double t = (double) count / this.getNParts();
      double n1 = (t - 1.0 / 2.0) * (t - 1.0) * 2.0;
      double n2 = (t) * (t - 1.0) * 4.0 * (-1.0);
      double n3 = (t) * (t - 1.0 / 2.0) * 2.0;

      double nx = p1.getX() * n1 + p2.getX() * n2 + p3.getX() * n3;
      double ny = p1.getY() * n1 + p2.getY() * n2 + p3.getY() * n3;
      double nz = p1.getZ() * n1 + p2.getZ() * n2 + p3.getZ() * n3;

      mapping[count] = new IPoint3d(nx, ny, nz);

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
    double n1 = (t - 1.0 / 2.0) * (t - 1.0) * 2.0;
    double n2 = (t) * (t - 1.0) * 4.0 * (-1.0);
    double n3 = (t) * (t - 1.0 / 2.0) * 2.0;
    double nx = p1.getX() * n1 + p2.getX() * n2 + p3.getX() * n3;
    double ny = p1.getY() * n1 + p2.getY() * n2 + p3.getY() * n3;
    double nz = p1.getZ() * n1 + p2.getZ() * n2 + p3.getZ() * n3;
    IPoint3d[] mapping = new IPoint3d[1];
    mapping[0] = new IPoint3d(nx, ny, nz);
    this.setDiscrete(mapping);
    return this.getDiscrete()[0];
  }

  /**
   * Sets the PIni.
   * @param ini the p1 to set
   */
  public void setPIni(IPoint3d ini) {
    p1 = ini;
  }

  /**
   * Sets the p2.
   * @param p2 the p2 to set
   */
  public void setP2(IPoint3d p2) {
    this.p2 = p2;
  }

  /**
   * Sets the p3.
   * @param end the p3 to set
   */
  public void setPEnd(IPoint3d end) {
    p3 = end;
  }

  /**
   *  Inverts the curve.
   */
  public void invert() {
    IPoint3d aux = (IPoint3d) p1.clone();
    p1 = (IPoint3d) p3.clone();
    p3 = (IPoint3d) aux;
  }

  @Override
  public boolean isSimilar(Curve curve) {
    boolean isSimilar;
    if (curve instanceof L3Curve) {
      L3Curve curveAux = (L3Curve) curve;
      isSimilar = (this.getPIni().isTheSame(curveAux.getPIni()) && this.getPEnd().isTheSame(curveAux.getPEnd())
          && this.getP2().isTheSame(curveAux.getP2()))
          || (this.getPIni().isTheSame(curveAux.getPEnd()) && this.getPEnd().isTheSame(curveAux.getPIni())
              && this.getP2().isTheSame(curveAux.getP2()));
    } else {
      isSimilar = false;
    }

    return isSimilar;
  }

}
