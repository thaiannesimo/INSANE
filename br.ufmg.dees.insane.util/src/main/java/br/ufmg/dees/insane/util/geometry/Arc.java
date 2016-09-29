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

import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;

/**
 * A class representing an arc.
 */
public class Arc extends Curve implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  private IPoint3d center;
  private IPoint3d start;
  private IPoint3d end;
  private IPoint3d aux;
  private IPoint3d[] auxiliarPoints;
  private double angStart;
  private double angArc;
  private boolean invert = false;

  /**
   * The default constructor.
   */
  public Arc() {
  }

  /**
   * The constructor that receives four points.
   * 
   * @param center
   *          the center of the arc.
   * @param start
   *          the start point.
   * @param end
   *          the end point.
   * @param aux
   *          an auxiliar point.
   */
  public Arc(IPoint3d center, IPoint3d start, IPoint3d end, IPoint3d aux) {
    this.center = center;
    this.start = start;
    this.end = end;
    this.aux = aux;
    this.makeAuxiliarPoints();
  }

  /**
   * Returns the center of the arc.
   * 
   * @return the center of the arc
   */
  public IPoint3d getCenter() {
    return center;
  }

  /**
   * Sets the center of the arc.
   * 
   * @param center
   *          the center of the arc
   */
  public void setCenter(IPoint3d center) {
    this.center = center;
  }

  /**
   * It returns the end point of the arc.
   * 
   * @return the end point of the arc
   */
  public IPoint3d getEnd() {
    return end;
  }

  /**
   * Sets the end point of the arc.
   * 
   * @param end
   *          the end point of the arc
   */
  public void setEnd(IPoint3d end) {
    this.end = end;
  }

  /**
   * It returns the start point of the arc.
   * 
   * @return the start point of the arc
   */
  public IPoint3d getStart() {
    return start;
  }

  /**
   * Sets the start point of the arc.
   * 
   * @param start
   *          the start point of the arc
   */
  public void setStart(IPoint3d start) {
    this.start = start;
  }

  /**
   * Returns the auxiliar point of the arc.
   * 
   * @return the auxiliar point of the arc
   */
  public IPoint3d getAuxiliarPoint() {
    return aux;
  }

  /**
   * Sets the auxiliar point of the arc.
   * 
   * @param aux
   *          the auxiliar point of the arc
   */
  public void setAuxiliarPoint(IPoint3d aux) {
    this.aux = aux;
  }

  /**
   * Returns the radius of the arc.
   * 
   * @return the radius of the arc
   */
  public double getRadius() {
    double r = this.center.distance(this.start);
    return r;
  }

  /**
   * Returns an array of IPoint3d with the points that mapping the arc.
   * 
   * @return an array of IPoint3d with the points that mapping the arc
   */
  public IPoint3d[] getAuxiliarPoints() {
    return this.auxiliarPoints;
  }

  /**
   * Sets an array of IPoint3d with the points that mapping the arc.
   * 
   * @param auxPoints
   *          an array of IPoint3d with the points that mapping the arc
   */
  public void setAuxiliarPoints(IPoint3d[] auxPoints) {
    this.auxiliarPoints = auxPoints;
  }

  /**
   * Returns the angle between the start and the end points of the arc.
   * 
   * @return the angle between the start and the end points of the arc
   */
  public double getAngArc() {
    return angArc;
  }

  /**
   * Sets the angle between the start and the end points of the arc.
   * 
   * @param angArc
   *          the angle between the start and the end points of the arc
   */
  public void setAngArc(double angArc) {
    this.angArc = angArc;
  }

  /**
   * Returns the start angle of the arc relative to the X axis.
   * 
   * @return the start angle of the arc relative to the X axis
   */
  public double getAngStart() {
    return angStart;
  }

  /**
   * Sets the start angle of the arc relative to the X axis.
   * 
   * @param angStart
   *          the start angle of the arc relative to the X axis
   */
  public void setAngStart(double angStart) {
    this.angStart = angStart;
  }

  /** {@inheritDoc} */
  @Override
  public void setNParts(int np) {
    super.setNParts(np);
    this.discrete();
  }

  /**
   * Makes an array of 3d points to mapping the arc.
   */
  public void makeAuxiliarPoints() {
    double[] vector0 = new double[2];
    vector0[0] = aux.getX() - center.getX();
    vector0[1] = aux.getY() - center.getY();
    IVector iv0 = new IVector(vector0);

    double[] vector1 = new double[2];
    vector1[0] = end.getX() - center.getX();
    vector1[1] = end.getY() - center.getY();
    IVector iv1 = new IVector(vector1);

    double[] vector2 = new double[2];
    vector2[0] = start.getX() - center.getX();
    vector2[1] = start.getY() - center.getY();
    IVector iv2 = new IVector(vector2);

    angStart = getAngleBetweenVectors(iv2, iv0);
    angArc = getAngleBetweenVectors(iv1, iv2);

    if (start.getY() <= center.getY()) {
      angStart = 360 - angStart;
    }

    if (angStart == 360.0) {
      angStart = 0.0;
    }

    double angleIncr = 5.0;
    if (angArc < 5.0) {
      angArc = 5.0;
    }
    int np = (int) Math.round(angArc / angleIncr);
    double x, y, angle;
    double z = this.start.getZ();
    double r = this.getRadius();

    this.auxiliarPoints = new IPoint3d[np];

    for (int i = 0; i < np; i++) {
      angle = angStart + (angleIncr * (i + 1));
      x = (r * Math.cos(angle * Math.PI / 180)) + this.getCenter().getX();
      y = (r * Math.sin(angle * Math.PI / 180)) + this.getCenter().getY();
      auxiliarPoints[i] = new IPoint3d(x, y, z);
    }

    if (np >= 1) {
      this.setEnd(auxiliarPoints[np - 1]);
    }
  }

  /**
   * Discretizes this curve.
   */
  private void discrete() {
    double angleIncr = angArc / this.getNParts();
    double x = 0;
    double y = 0;
    double angle;
    double z = this.start.getZ();
    double r = this.getRadius();

    IPoint3d[] mapping = new IPoint3d[this.getNParts() + 1];

    for (int i = 0; i <= this.getNParts(); i++) {
      angle = angStart + (angleIncr * i);
      x = (r * Math.cos(angle * Math.PI / 180)) + this.getCenter().getX();
      y = (r * Math.sin(angle * Math.PI / 180)) + this.getCenter().getY();
      mapping[i] = new IPoint3d(x, y, z);
    } // for

    if (invert) {
      Collections.reverse(Arrays.asList(mapping));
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
    double angleIncr = angArc;
    double x = 0;
    double y = 0;
    double angle;
    double z = this.start.getZ();
    double r = this.getRadius();
    angle = angStart + angleIncr * (t);
    x = (r * Math.cos(angle * Math.PI / 180)) + this.getCenter().getX();
    y = (r * Math.sin(angle * Math.PI / 180)) + this.getCenter().getY();
    IPoint3d[] mapping = new IPoint3d[1];
    mapping[0] = new IPoint3d(x, y, z);
    this.setDiscrete(mapping);
    return this.getDiscrete()[0];
  }

  /**
   * Returns the angle between two vectors.
   * 
   * @param v1
   *          First vector
   * @param v2
   *          Second vector
   * @return the angle between two vectors
   */
  private double getAngleBetweenVectors(IVector v1, IVector v2) {
    double dot = v1.dot(v2);
    double normV1 = v1.norm();
    double normV2 = v2.norm();
    double angle = Math.toDegrees(Math.acos(dot / (normV1 * normV2)));
    return angle;
  }

  /**
   * A method that inverts the curve.
   */
  public void invert() {
    invert = !invert;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isSimilar(Curve curve) {
    boolean isSimilar;
    if (curve instanceof Arc) {
      Arc curveAux = (Arc) curve;
      isSimilar = (this.getStart().isTheSame(curveAux.getStart()) && this.getEnd().isTheSame(curveAux.getEnd())
          && this.getCenter().isTheSame(curveAux.getCenter()))
          || (this.getStart().isTheSame(curveAux.getEnd()) && this.getEnd().isTheSame(curveAux.getStart())
              && this.getCenter().isTheSame(curveAux.getCenter()));
    } else {
      isSimilar = false;
    }

    return isSimilar;
  }

}