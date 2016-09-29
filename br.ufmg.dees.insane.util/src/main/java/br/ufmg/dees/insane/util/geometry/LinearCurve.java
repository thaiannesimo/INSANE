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
public class LinearCurve extends Curve implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  private IPoint3d pIni;
  private IPoint3d pEnd;

  /**
   * The default constructor.
   */
  public LinearCurve() {
  }

  /**
   * This constructor receives four points.
   * 
   * @param p1
   *          point 1
   * @param p2
   *          point 2
   */
  public LinearCurve(IPoint3d p1, IPoint3d p2) {
    this.pIni = p1;
    this.pEnd = p2;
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
    double nx, ny, t1, t2;
    double p1x, p1y, p2x, p2y;
    p1x = pIni.getX();
    p1y = pIni.getY();
    p2x = pEnd.getX();
    p2y = pEnd.getY();
    IPoint3d[] mapping = new IPoint3d[this.getNParts() + 1];
    for (int count = 0; count <= this.getNParts(); count++) {
      t1 = (double) count / this.getNParts();
      t2 = 1.0 - t1;
      nx = t1 * p2x + t2 * p1x;
      ny = t1 * p2y + t2 * p1y;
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
    double nx, ny, t1, t2;
    double p1x, p1y, p2x, p2y;
    t1 = t;
    t2 = 1.0 - t;
    p1x = pIni.getX();
    p1y = pIni.getY();
    p2x = pEnd.getX();
    p2y = pEnd.getY();
    nx = t1 * p2x + t2 * p1x;
    ny = t1 * p2y + t2 * p1y;
    IPoint3d[] mapping = new IPoint3d[1];
    mapping[0] = new IPoint3d(nx, ny, pIni.getZ());
    this.setDiscrete(mapping);
    return this.getDiscrete()[0];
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

}
