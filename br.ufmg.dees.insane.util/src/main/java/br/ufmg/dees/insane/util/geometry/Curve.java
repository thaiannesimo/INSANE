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

import javax.naming.OperationNotSupportedException;

/**
 * A class representing a curve.
 *
 */
public class Curve implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  private IPoint3d[] discrete;
  private int nParts = 1;
  private IPoint3d control;

  /**
   * Returns the control.
   * @return the control
   */
  public IPoint3d getControl() {
    return control;
  }

  /**
   * Sets the control.
   * @param control the control to set
   */
  public void setControl(IPoint3d control) {
    this.control = control;
  }

  /**
   * The default constructor.
   */
  public Curve() {
  }

  /**
   * Sets the number of parts to discrete this curve.
   * 
   * @param np
   *          number of parts
   */
  public void setNParts(int np) {
    this.nParts = np;
  }

  /**
   * It returns the number of parts to discrete this curve.
   * 
   * @return number of parts
   */
  public int getNParts() {
    return nParts;
  }

  /**
   * Sets the discrete of this curve.
   * 
   * @param discret
   *          an array of IPoint3d.
   */
  public void setDiscrete(IPoint3d[] discret) {
    this.discrete = new IPoint3d[this.getNParts() + 1];
    this.discrete = discret;
  }

  /**
   * Returns an array of IPoint3d with the discrete points of this curve.
   * 
   * @return an array of IPoint3d with the discrete points of this curve
   */
  public IPoint3d[] getDiscrete() {
    return discrete;
  }

  /**
   * Returns a point in the curve given the parameter 0 <= t >= 1.
   * 
   * @param t
   *          the parameterized variable.
   * @return an array of IPoint3d with the discrete points of this curve
   */
  public IPoint3d getPoint(double t) {
    return discrete[0];
  }

  /**
   * Returns a point in the curve given the parameter 0 <= t <= 1.
   * 
   * @param n
   *          The number of divisions
   * @param d1
   *          The reference in the first node.
   * @param dn
   *          The reference in the last node.
   */
  public void setVariableDiscrete(int n, double d1, double dn) {
    double nD = (double) n;
    IPoint3d[] mapping = new IPoint3d[n + 1];

    // double s = 1.0;

    // for (int i = 0; i <= n; i++) {

    // double r1 = d1 * u;
    // double rn = dn * (u - 1.0) + 1.0;
    // if (r1 < 0.0) {
    // r1 = 0.0;
    // }
    // if (r1 > 1.0) {
    // r1 = 1.0;
    // }
    // if (rn < 0.0) {
    // rn = 0.0;
    // }
    // if (rn > 1.0) {
    // rn = 1.0;
    // }
    // double t = r1 * Math.pow((1.0 - u), s) + rn * Math.pow(u, s);

    // double iD = (double) i;

    // double u = iD / nD;
    // double a = d1 + dn - 2.0;
    // double b = 3.0 - dn - 2 * d1;
    // double c = d1;
    //
    // double t = a * Math.pow(u, 3.0) + b * Math.pow(u, 2.0) + c * u;
    // mapping[i] = this.getPoint(t);
    // }
    //

    double l1 = 2.0 / (nD * (1 + dn / d1));
    double dl = (2.0 / (nD * (nD - 1.0))) * ((dn - d1) / (dn + d1));
    double t = 0.0;
    System.out.println(t);
    mapping[0] = this.getPoint(t);
    t = l1;
    System.out.println(t);
    mapping[1] = this.getPoint(t);
    for (int i = 2; i < n; i++) {
      double iD = (double) i - 1;
      t += l1 + iD * dl;
      System.out.println(t);
      mapping[i] = this.getPoint(t);
    }
    t = 1.0;
    System.out.println(t);
    mapping[n] = this.getPoint(t);

    setDiscrete(mapping);
  }

  /**
   * Returns if this curve is similar to the given curve.
   * @param curve curve
   * @return true or false
   */
  public boolean isSimilar(Curve curve) {
    return true;
  }
  
  /**
   * Verifies if the informed point lies on this curve.
   * @param point the point
   * @return true if the point lies on the curve, false otherwise
   */
  public boolean isPointOnCurve(IPoint3d point) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public Object clone() {
    try {
      Curve newCurve = (Curve) super.clone();
      return newCurve;
    } catch (CloneNotSupportedException e) {
      throw new Error("Clonning ERROR - This should never happen!");
    }
  }

}
