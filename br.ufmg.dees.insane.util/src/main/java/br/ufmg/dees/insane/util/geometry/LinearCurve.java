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

  @Override
  public void setNParts(int np) {
    super.setNParts(np);
    this.discrete();
  }

  /**
   * Discretizes this curve.
   */
  public void discrete() {
    double p1x = pIni.getX();
    double p1y = pIni.getY();
    double p2x = pEnd.getX();
    double p2y = pEnd.getY();
    IPoint3d[] mapping = new IPoint3d[this.getNParts() + 1];
    for (int count = 0; count <= this.getNParts(); count++) {
      double t1 = (double) count / this.getNParts();
      double t2 = 1.0 - t1;
      double nx = t1 * p2x + t2 * p1x;
      double ny = t1 * p2y + t2 * p1y;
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
    double t1 = t;
    double t2 = 1.0 - t;
    double p1x = pIni.getX();
    double p1y = pIni.getY();
    double p2x = pEnd.getX();
    double p2y = pEnd.getY();
    double nx = t1 * p2x + t2 * p1x;
    double ny = t1 * p2y + t2 * p1y;
    IPoint3d[] mapping = new IPoint3d[1];
    mapping[0] = new IPoint3d(nx, ny, pIni.getZ());
    this.setDiscrete(mapping);
    return this.getDiscrete()[0];
  }

  /**
   * Sets the PIni.
   * @param ini the pIni to set
   */
  public void setPIni(IPoint3d ini) {
    pIni = ini;
  }

  /**
   * Sets the pEnd.
   * @param end the pEnd to set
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

  @Override
  public boolean isPointOnCurve(IPoint3d point) {
    
    double x = point.getX();
    double y = point.getY();
    double z = point.getZ();
    
    double x1 = this.pIni.getX();
    double y1 = this.pIni.getY();
    double z1 = this.pIni.getZ();
    
    double x2 = this.pEnd.getX();
    double y2 = this.pEnd.getY();
    double z2 = this.pEnd.getZ();
    
    double length = this.pIni.distance(pEnd);
//    double length2 = this.pIni.distance(point);
    
    //TODO How to set this tolerance?
    double toll = 0.0000001;
    
    boolean isInside = false;
    
    if (z != 0 || z1 != 0 || z2 != 0) {
      throw new UnsupportedOperationException("The method isPointOnCurve is available only in the plane (x,y)");
    } else {
      double cross = (y - y1) * (x2 - x1) - (x - x1) * (y2 - y1);
      if (cross < toll && cross > -toll) {
        if (x >= Math.min(x1, x2) && x <= Math.max(x1, x2)) {
          if (y >= Math.min(y1, y2) && y <= Math.max(y1, y2)) {
            isInside = true;
          }
        }
      }
    }
    
    return isInside;
    
  }
  
}
