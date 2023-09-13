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

import java.awt.Point;
import java.awt.geom.Point2D;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * A 3 element point that is represented by double precision floating point
 * x,y,z coordinates.
 * 
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since May 2004
 * @version 06/09/2007
 */
public class IPoint3d implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  /** The x coordinate. */
  private double x = 0;

  /** The y coordinate. */
  private double y = 0;

  /** The z coordinate. */
  private double z = 0;

  /** Constructs and initializes a IPoint3d to (0,0,0). */
  public IPoint3d() {
    x = 0;
    y = 0;
    z = 0;
  }

  /**
   * Constructs and initializes a IPoint3d to (0,0,0).
   * 
   * @param p
   *          the base Point2D
   */
  public IPoint3d(Point2D p) {
    x = p.getX();
    y = p.getY();
    z = 0;
  }

  /**
   * Constructs and initializes a IPoint3d to (0,0,0).
   * 
   * @param p
   *          the base Point
   */
  public IPoint3d(Point p) {
    x = p.getX();
    y = p.getY();
    z = 0;
  }

  /**
   * Constructs and initializes a IPoint3d from the array of length 3.
   * 
   * @param p
   *          the array of length 3 containing xyz in order
   */
  public IPoint3d(double[] p) {
    x = p[0];
    y = p[1];
    if (p.length > 2) {
      z = p[2];
    }
  }

  /**
   * Constructs and initializes a IPoint3d from the specified xyz coordinates.
   * 
   * @param x
   *          the x coordinate
   * @param y
   *          the y coordinate
   * @param z
   *          the z coordinate
   */
  public IPoint3d(double x, double y, double z) {
    this.x = x;
    this.y = y;
    this.z = z;
  }

  /**
   * Constructs and initializes a IPoint3d from the specified xy coordinates.
   * 
   * @param x
   *          the x coordinate
   * @param y
   *          the y coordinate
   */
  public IPoint3d(double x, double y) {
    this.x = x;
    this.y = y;
    this.z = 0;
  }

  /**
   * Constructs and initializes a IPoint3d from the specified x coordinates.
   * 
   * @param x
   *          the x coordinate
   */
  public IPoint3d(double x) {
    this.x = x;
    this.y = 0;
    this.z = 0;
  }

  /**
   * Constructs and initializes a IPoint3d from the specified IPoint3d.
   * 
   * @param p1
   *          the IPoint3d containing the initialization x y z data
   */
  public IPoint3d(IPoint3d p1) {
    this.x = p1.x;
    this.y = p1.y;
    this.z = p1.z;
  }
  
  /**
   * Constructs and initializes a IPoint3d from the specified IVector.
   * 
   * @param vector
   *          the IVector containing the initialization x y z data
   */
  public IPoint3d(IVector vector) {
    this.x = vector.getElement(0);
    this.y = vector.getElement(1);
    this.z = vector.getElement(2);
  }
  
  /**
   * Constructs and initializes a IPoint3d from an ArrayList of Doubles
   * 
   * @param pointCoords
   *          the ArrayList containing the initialization x y z data
   */
  
  public IPoint3d(ArrayList<Double> pointCoords) {
    this.x = pointCoords.get(0);
    this.y = pointCoords.get(1);
    this.z = pointCoords.get(2);
  }

  /**
   * Returns the coord x of this point.
   * 
   * @return The coord x of this point.
   */
  public double getX() {

    return x;

  }

  /**
   * Returns the coord y of this point.
   * 
   * @return The coord y of this point.
   */
  public double getY() {

    return y;

  }

  /**
   * Returns the coord z of this point.
   * 
   * @return The coord z of this point.
   */
  public double getZ() {

    return z;

  }

  /**
   * Returns the coords of this point.
   * 
   * @return The coords x, y, z of this point.
   */
  public double[] getCoords() {
    double[] coords = { this.getX(), this.getY(), this.getZ() };
    return coords;
  }

  /**
   * Returns the coords of this point.
   * 
   * @return The coords x, y, z of this point.
   */
  public IVector toVector() {
    return new IVector(this.getCoords());
  }

  /**
   * Returns the distance between this point and point p1.
   * 
   * @param p1
   *          the other point
   * @return the distance
   */
  public final double distance(IPoint3d p1) {
    double x2 = Math.pow(this.x - p1.x, 2);
    double y2 = Math.pow(this.y - p1.y, 2);
    double z2 = Math.pow(this.z - p1.z, 2);
    double sum = x2 + y2 + z2;
    return Math.sqrt(sum);
  }

  /**
   * Returns the square of the distance between this point and point p1.
   * 
   * @param p1
   *          the other point
   * @return the square of the distance
   */
  public final double distanceSquared(IPoint3d p1) {
    double x2 = Math.pow(this.x - p1.x, 2);
    double y2 = Math.pow(this.y - p1.y, 2);
    double z2 = Math.pow(this.z - p1.z, 2);
    double sum = x2 + y2 + z2;
    return sum;
  }

  @Override
  public final boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if ((obj == null) || (obj.getClass() != this.getClass())) {
      return false;
    }
    IPoint3d p = (IPoint3d) obj;
    return (this.getX() == p.getX() && this.getY() == p.getY() && this.getZ() == p.getZ());
  }

//  @Override
//  public int hashCode() {
//    int hash = 7;
//    hash = 31 * hash + (int) this.getX();
//    hash = 31 * hash + (int) this.getY();
//    hash = 31 * hash + (int) this.getZ();
//    return hash;
//  }

  @Override
  public Object clone() {
    try {
      IPoint3d newP3d = (IPoint3d) super.clone();
      return newP3d;
    } catch (CloneNotSupportedException e) {
      throw new Error("Clonning ERROR - This should never happen!");
    }
  }

  /**
   * Sets the scale.
   * @param s scale
   */
  public void scale(double s) {
    this.x = this.x * s;
    this.y = this.y * s;
    this.z = this.z * s;
  }

  /**
   * Sets the X coord.
   * @param x the x to set
   */
  public void setX(double x) {
    this.x = x;
  }

  /**
   * Sets the Y coord.
   * @param y the y to set
   */
  public void setY(double y) {
    this.y = y;
  }

  /**
   * Sets the Z coord.
   * @param z the z to set
   */
  public void setZ(double z) {
    this.z = z;
  }

  /**
   * Returns a double with the distance between the two points and evaluates the
   * direction cosines of the vector defined with this point, as an initial
   * point, to point p1, as the ending point, saving its values in
   * rDirectionCos.
   * 
   * @param p1
   *          The ending point.
   * @param rDirectionCos
   *          The direction cosines.
   * @return dR The distance.
   */

  public double computeRadiusAndDirectionData(IPoint3d p1, IVector rDirectionCos) {

    double dR = this.distance(p1);

    if (dR < 1E-5) {
      System.out.print(
          "Integration point extremely close to Node or at the same coordinates. If results are obtained, check convergence. ");
    }

    for (int i = 0; i < rDirectionCos.getSize(); i++) {
      rDirectionCos.setElement(i, (1 / dR) * (p1.getCoords()[i] - this.getCoords()[i]));
    }

    return dR;
  }

  /**
   * Analyzes if this vertex is inside a closed polygonal. It doesn't matter if
   * the polygonal is counter or clockwise, but the vertices of the polygonal
   * must be in sequence and forming a closed polygonal. It doesn't matter if
   * the polygonal is convex or non convex, but if there is a hole into the
   * polygonal this method must be reviewed. This method adopts an inner
   * tolerance to handle numerical flutuations. This tolerance was initially set
   * to 1e-12. By Breno Faria.
   * 
   * @param vertices
   *          The sequenced vertices which form a closed polygonal. The first
   *          and the last points must not be the same.
   * @return true if the vertex is inside the polygonal. False otherwise.
   */
  public boolean isInside(List<IPoint3d> vertices) {
    boolean isInside = true;
    double totalAngle = 0.0;
    double teta = 0.0;
    double tolerance = 0.000000000001;
    for (int i = 0; i < vertices.size(); ++i) {
      IPoint3d p1 = vertices.get(i);
      IPoint3d p2 = new IPoint3d();
      if (i == vertices.size() - 1) {
        p2 = vertices.get(0);
      } else {
        p2 = vertices.get(i + 1);
      }
      double x1 = p1.getX() - this.getX();
      double y1 = p1.getY() - this.getY();
      double x2 = p2.getX() - this.getX();
      double y2 = p2.getY() - this.getY();

      if ((x1 * x1 + y1 * y1) * (x2 * x2 + y2 * y2) == 0) {
        teta = 0.0;
      } else {
        teta = Math.acos((x1 * x2 + y1 * y2) / (Math.sqrt(x1 * x1 + y1 * y1) * Math.sqrt(x2 * x2 + y2 * y2)));
      }

      totalAngle = totalAngle + teta;
    }

    if (Math.abs(totalAngle - 2 * Math.PI) > tolerance) {
      isInside = false;
    }

    return isInside;
  }

  /**
   * Return true if the given point is contained inside the boundary. See:
   * http://www.ecse.rpi.edu/Homepages/wrf/Research/Short_Notes/pnpoly.html
   * 
   * @param vertices
   *          The polygon to check.
   * @return true if the point is inside the boundary, false otherwise.
   */
  public boolean isPointInPolygon3(List<IPoint3d> vertices) {
    int i;
    int j;
    boolean result = false;
    for (i = 0, j = vertices.size() - 1; i < vertices.size(); j = i++) {
      if ((vertices.get(i).y > this.y) != (vertices.get(j).y > this.y)
          && (this.x < (vertices.get(j).x - vertices.get(i).x) * (this.y - vertices.get(i).y)
              / (vertices.get(j).y - vertices.get(i).y) + vertices.get(i).x)) {
        result = !result;
      }
    }
    return result;
  }

  /**
   * Return true if the given point is contained inside the boundary. See:
   * http://www.ecse.rpi.edu/Homepages/wrf/Research/Short_Notes/pnpoly.html
   * 
   * @param vertices
   *          The polygon to check.
   * @return true if the point is inside the boundary, false otherwise.
   */
  public boolean isPointInPolygon(List<IPoint3d> vertices) {

    int verticesNum = vertices.size();

    if (verticesNum < 3) {
      return false;
    }
    double px = this.getX();
    double py = this.getY();
    boolean oddNodes = false;
    double x2 = vertices.get(verticesNum - 1).getX();
    double y2 = vertices.get(verticesNum - 1).getY();
    double x1;
    double y1;
    for (int i = 0; i < verticesNum; x2 = x1, y2 = y1, ++i) {
      x1 = vertices.get(i).getX();
      y1 = vertices.get(i).getY();
      if (((y1 < py) && (y2 >= py)) || (y1 >= py) && (y2 < py)) {
        if ((py - y1) / (y2 - y1) * (x2 - x1) < (px - x1)) {
          oddNodes = !oddNodes;
        }
      }

    }
    return oddNodes;
  }

  /**
   * Returns true if the given point is contained inside the boundary. See:
   * http://geomalgorithms.com/a03-_inclusion.html
   * 
   * @param poly
   *          The polygon to check.
   * @return true if the point is inside the boundary, false otherwise.
   */
  public boolean isPointInPolygon2(List<IPoint3d> poly) {
    int n = poly.size();

    poly.add(new IPoint3d(poly.get(0).getX(), poly.get(0).getY()));

    int wn = 0;

    for (int i = 0; i < n; i++) {
      if (poly.get(i).getX() <= this.getX()) {
        if (poly.get(i + 1).getX() > this.getX()) {
          if (this.isLeft(poly.get(i), poly.get(i + 1)) > 0) {
            ++wn;
          }
        }
      } else {
        if (poly.get(i + 1).getX() <= this.getX()) {
          if (this.isLeft(poly.get(i), poly.get(i + 1)) < 0) {
            --wn;
          }
        }
      }
    }
    return (wn != 0);
  }

  /**
   * Tests if a point is Left|On|Right of an infinite line. See:
   * http://geomalgorithms.com/a03-_inclusion.html
   * 
   * @param p0
   *          The first point of the line.
   * @param p1
   *          The second point of the line.
   * @return 1 for left of the line through P0 and P1, -1 for right of the line,
   *         or 0 for on the line.
   */
  private int isLeft(IPoint3d p0, IPoint3d p1) {
    double calc = ((p1.getY() - p0.getY()) * (this.getX() - p0.getX())
        - (this.getY() - p0.getY()) * (p1.getX() - p0.getX()));
    if (calc > 0) {
      return 1;
    } else if (calc < 0) {
      return -1;
    } else {
      return 0;
    }
  }

  /**
   * Verifies if two IPoint3d have the same coordinates (with a 1e-12
   * tolerance).
   * 
   * @param p
   *          The IPoint3d to be compared with the one that calls the method.
   * @return true if the coordinates of the two IPoint3d are the same. False
   *         otherwise.
   * 
   *         Adapted from the class Vertex.
   */
  public boolean isTheSame(IPoint3d p) {
    boolean isTheSame;
    double dx = this.getX() - p.getX();
    double dy = this.getY() - p.getY();
    double dz = this.getZ() - p.getZ();

    if (Math.abs(dx) < 0.000000000001 && Math.abs(dy) < 0.000000000001 && Math.abs(dz) < 0.000000000001) {
      isTheSame = true;
    } else {
      isTheSame = false;
    }

    return isTheSame;
  }

}
