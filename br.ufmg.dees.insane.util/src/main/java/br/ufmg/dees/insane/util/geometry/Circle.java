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
import java.util.ArrayList;

/**
 * A class representing a circle.
 *
 */
public class Circle extends Curve implements Serializable {

  private static final long serialVersionUID = 1L;
  private IPoint3d pCenter;
  private IPoint3d pStart;
  private IPoint3d[] auxiliarPoints;
  private int drawPlane = 1;
  
  private double radius;

  /** The default constructor. */
  public Circle() {
  }

  /**
   * Constructor.
   * @param center central point
   * @param pStart start point
   */
  public Circle(IPoint3d center, IPoint3d pStart) {
    this.pCenter = center;
    this.pStart = pStart;
    this.makeAuxiliarPoints();
  }
  
  /**
   * Alternative to instantiate the Circle, using the center and the radius.
   *  
   * @param center The circle center.
   * @param radius The circle radius.
   */
  public Circle(IPoint3d center, double radius) {
    this.pCenter = center;
    this.radius = radius;
    pStart = new IPoint3d();
    this.pStart.setX(this.pCenter.getX() - this.radius);
    this.pStart.setY(this.pCenter.getY());
    this.pStart.setZ(this.pCenter.getZ());
    this.makeAuxiliarPoints();
  }

  /**
   * Constructor.
   * @param center central point
   * @param pStart start point
   * @param dp dp
   */
  public Circle(IPoint3d center, IPoint3d pStart, int dp) {
    this.pCenter = center;
    this.pStart = pStart;
    this.drawPlane = dp;
    this.makeAuxiliarPoints();
  }
  
  


  /**
   * Returns the center.
   * @return the center
   */
  public IPoint3d getCenter() {
    return pCenter;
  }

  /**
   * Sets the center.
   * @param center the center to set
   */
  public void setCenter(IPoint3d center) {
    this.pCenter = center;
  }

  /**
   * Returns the radius.
   * @return the radius
   */
  public double getRadius() {
    double r = this.pCenter.distance(this.pStart);
    return r;
  }
  
  /** Alternative method to get the radius if the Circle was instantiated with
   * the information of radius and pCenter.
   * 
   * @return the radius
   */
  public double getRadius2() {
    return this.radius;
  }

  /**
   * Returns the pStart.
   * @return the pStart
   */
  public IPoint3d getPStart() {
    return pStart;
  }
  
  /**
   * Sets the pStart.
   * @param start the pStart to set
   */
  public void setPStart(IPoint3d start) {
    pStart = start;
  }
   
  @Override
  public void setNParts(int np) {
    super.setNParts(np);
    this.discrete();
  }

  /** Makes an array of 3d points to mapping the circle. */
  public void makeAuxiliarPoints() {
    IPoint3d aux = new IPoint3d(pCenter.getX() + 5.0, pCenter.getY(), pCenter.getZ());

    double[] vector0 = new double[2];
    vector0[0] = aux.getX() - pCenter.getX();
    vector0[1] = aux.getY() - pCenter.getY();
    IVector iv0 = new IVector(vector0);

    double[] vector2 = new double[2];
    vector2[0] = pStart.getX() - pCenter.getX();
    vector2[1] = pStart.getY() - pCenter.getY();
    IVector iv2 = new IVector(vector2);

    double angStart = getAngleBetweenVectors(iv2, iv0);

    double diferY = pStart.getY() - pCenter.getY();
    if (diferY < 0) {
      angStart = 360 - angStart;
    }

    double angleIncr = 5.0;
    int np = (int) (360.0 / angleIncr);
    double x = 0;
    double y = 0;
    double z = 0;
    double c1;
    double c2;
    double angle;

    this.auxiliarPoints = new IPoint3d[np];

    if (this.getRadius() > 0) {
      for (int i = 0; i < np; i++) {
        angle = angStart + (angleIncr * (i + 1));
        c1 = this.getRadius() * Math.cos(angle * Math.PI / 180);
        c2 = this.getRadius() * Math.sin(angle * Math.PI / 180);

        switch (drawPlane) {
          case 1: // draw plane = XY
            x = c1 + pCenter.getX();
            y = c2 + pCenter.getY();
            z = pCenter.getZ();
            break;
  
          case 2: // draw plane = XZ
            x = c1 + pCenter.getX();
            y = pCenter.getY();
            z = c2 + pCenter.getZ();
            break;
  
          case 3: // draw plane = YZ
            x = pCenter.getX();
            y = c2 + pCenter.getY();
            z = c1 + pCenter.getZ();
            break;
  
          default:
            break;
        }
        auxiliarPoints[i] = new IPoint3d(x, y, z);
      } // for
    } // if
  }

  /** 
   * Makes an array of 3d points to mapping the circle.
   * @param axis axis.
   */
  public void makeAuxiliarPoints(int axis) {
    IPoint3d aux = new IPoint3d();
    
    switch (axis) {
      case (1): // axis X
        aux = new IPoint3d(pCenter.getX() + 5.0, pCenter.getY(), +pCenter.getZ());
        drawPlane = 1;
        break;
      case (2): // axis Y
        aux = new IPoint3d(pCenter.getX(), pCenter.getY() + 5.0, +pCenter.getZ());
        drawPlane = 2;
        break;
      case (3): // axis Z
        aux = new IPoint3d(pCenter.getX(), pCenter.getY(), +pCenter.getZ() + 5.0);
        drawPlane = 3;
        break;
      default:
        break;
    }

    aux = new IPoint3d(pCenter.getX() + 5.0, pCenter.getY(), +pCenter.getZ());

    double[] vector0 = new double[2];
    vector0[0] = aux.getX() - pCenter.getX();
    vector0[1] = aux.getY() - pCenter.getY();
    IVector iv0 = new IVector(vector0);

    double[] vector2 = new double[2];
    vector2[0] = pStart.getX() - pCenter.getX();
    vector2[1] = pStart.getY() - pCenter.getY();
    IVector iv2 = new IVector(vector2);

    double angStart = getAngleBetweenVectors(iv2, iv0);

    double diferY = pStart.getY() - pCenter.getY();
    if (diferY < 0) {
      angStart = 360 - angStart;
    }

    double angleIncr = 5.0;
    int np = (int) (360.0 / angleIncr);
    double x = 0;
    double y = 0;
    double z = 0;
    double c1;
    double c2;
    double angle;

    this.auxiliarPoints = new IPoint3d[np];

    if (this.getRadius() > 0) {
      for (int i = 0; i < np; i++) {
        angle = angStart + (angleIncr * (i + 1));
        c1 = this.getRadius() * Math.cos(angle * Math.PI / 180);
        c2 = this.getRadius() * Math.sin(angle * Math.PI / 180);

        switch (drawPlane) {
          case 3: // draw plane = XY
            x = c1 + pCenter.getX();
            y = c2 + pCenter.getY();
            z = pCenter.getZ();
            break;
  
          case 2: // draw plane = XZ
            x = c1 + pCenter.getX();
            y = pCenter.getY();
            z = c2 + pCenter.getZ();
            break;
  
          case 1: // draw plane = YZ
            x = pCenter.getX();
            y = c2 + pCenter.getY();
            z = c1 + pCenter.getZ();
            break;
  
          default:
            break;
        }
        auxiliarPoints[i] = new IPoint3d(x, y, z);
      } // for
    } // if
  }

  /**
   * Discretize this curve.
   */
  private void discrete() {
    double angleIncr = 360.0 / this.getNParts();
    double x = 0;
    double y = 0;
    double z = 0;
    double c1;
    double c2;
    double angle;

    IPoint3d[] mapping = new IPoint3d[this.getNParts()];

    if (this.getRadius() > 0) {
      for (int i = 0; i < this.getNParts(); i++) {
        angle = angleIncr * i;
        c1 = this.getRadius() * Math.cos(angle * Math.PI / 180);
        c2 = this.getRadius() * Math.sin(angle * Math.PI / 180);

        switch (drawPlane) {
          case 1: // draw plane = XY
            x = c1 + pCenter.getX();
            y = c2 + pCenter.getY();
            z = pCenter.getZ();
            break;
  
          case 2: // draw plane = XZ
            x = c1 + pCenter.getX();
            y = pCenter.getY();
            z = c2 + pCenter.getZ();
            break;
  
          case 3: // draw plane = YZ
            x = pCenter.getX();
            y = c2 + pCenter.getY();
            z = c1 + pCenter.getZ();
            break;
  
          default:
            break;

        }
        mapping[i] = new IPoint3d(x, y, z);
      } // for
    } // if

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

    double angleIncr = 360.0;
    double x = 0;
    double y = 0;
    double z = 0;
    double c1;
    double c2;
    double angle;

    angle = angleIncr * t;
    c1 = this.getRadius() * Math.cos(angle * Math.PI / 180);
    c2 = this.getRadius() * Math.sin(angle * Math.PI / 180);

    switch (drawPlane) {
      case 1: // draw plane = XY
        x = c1 + pCenter.getX();
        y = c2 + pCenter.getY();
        z = pCenter.getZ();
        break;
  
      case 2: // draw plane = XZ
        x = c1 + pCenter.getX();
        y = pCenter.getY();
        z = c2 + pCenter.getZ();
        break;
  
      case 3: // draw plane = YZ
        x = pCenter.getX();
        y = c2 + pCenter.getY();
        z = c1 + pCenter.getZ();
        break;
  
      default:
        break;
    }

    IPoint3d[] mapping = new IPoint3d[1];
    mapping[0] = new IPoint3d(x, y, z);
    this.setDiscrete(mapping);
    return this.getDiscrete()[0];
  }

  /**
   * Returns the angle between two vectors.
   * 
   * @param v1
   *          first vector
   * @param v2
   *          second vector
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
   * Returns the auxiliarPoints variable.
   * 
   * @return the auxiliarPoints variable
   */
  public IPoint3d[] getAuxiliarPoints() {
    return this.auxiliarPoints;
  }

  /**
   * Sets the auxiliarPoints variable.
   * 
   * @param auxPoints
   *          auxiliar points
   */
  public void setAuxiliarPoints(IPoint3d[] auxPoints) {
    this.auxiliarPoints = auxPoints;
  }

  /**
   * Returns the drawPlane.
   * @return the drawPlane
   */
  public int getDrawPlane() {
    return drawPlane;
  }

  /**
   * Sets the drawPlane.
   * @param drawPlane the drawPlane to set
   */
  public void setDrawPlane(int drawPlane) {
    this.drawPlane = drawPlane;
  }
  
  /**
   * Divide this Circle in numberDiv points.
   * 
   * @author Marcella Andrade e Humberto Monteiro
   * 
   * @param numberDiv number of divisions to discretize the circle perimeter. 
   * @return An ArrayList filled with IPoint3d points in the circle boundary.
   */
  public ArrayList<IPoint3d> divideCircle(int numberDiv) {
    ArrayList<IPoint3d> extraPoints = new ArrayList<IPoint3d>(numberDiv);
    double angle = 0;
    for (int i = 0; i < numberDiv; i++) {
      double coordX = Math.cos(angle) * this.getRadius() + this.pCenter.getX();
      double coordY = Math.sin(angle) * this.getRadius() + this.pCenter.getY();
      IPoint3d point = new IPoint3d(coordX, coordY, 0.0);
      extraPoints.add(i, point);
      angle += 2 * Math.PI / numberDiv;
    }
    return  extraPoints;
  }

  /**
   * Divide a Circle in nDiv points.
   * 
   * @author Marcella 
   * 
   * @param numberDiv number of divisions to slice a circle. 
   * @return an ArrayList filled with IPoint3d points in a circle.
   */
  public ArrayList<IPoint3d> divideCircle(int numberDiv) {
    ArrayList<IPoint3d> extraPoints = new ArrayList<IPoint3d>(numberDiv);
    double angle = 0;
    for (int i = 0; i < numberDiv; i++) {
      double coordX = Math.cos(angle) * this.getRadius() + this.pCenter.getX();
      double coordY = Math.sin(angle) * this.getRadius() + this.pCenter.getY();
      IPoint3d point = new IPoint3d(coordX, coordY, 0.0);
      System.out.println("Angle: " + angle * 180 / Math.PI);
      System.out.println("Circle points: " + coordX + "; " + coordY);
      extraPoints.add(i, point);
      angle += 2 * Math.PI / numberDiv;
    }
    return  extraPoints;
  }
}
