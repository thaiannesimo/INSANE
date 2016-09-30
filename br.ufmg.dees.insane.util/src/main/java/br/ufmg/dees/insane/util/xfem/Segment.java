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

package br.ufmg.dees.insane.util.xfem;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author Kelson Wolff
 * 
 */
public class Segment implements java.io.Serializable {

  private static final long serialVersionUID = 1L;
  private static final double TOLERANCE = 0.000000000001;

  /**
   * The first point of this segment.
   */
  private IPoint3d firstPoint;

  /**
   * The second point of this segment.
   */
  private IPoint3d secondPoint;

  /**
   * The vector of orientation associated with this Segment.
   */
  private IPoint3d vector;

  /**
   * The numeric limit used for tolerance computation.
   */
  private final double epsilon = 1.0e-6;

  /**
   * The constructor of this Line with parameters.
   * 
   * @param firstPoint
   *          The first point of this Segment.
   * @param secondPoint
   *          The second point of this Segment.
   */
  public Segment(IPoint3d firstPoint, IPoint3d secondPoint) {
    this.firstPoint = firstPoint;
    this.secondPoint = secondPoint;
    double x = this.secondPoint.getX() - this.firstPoint.getX();
    double y = this.secondPoint.getY() - this.firstPoint.getY();
    double z = this.secondPoint.getZ() - this.firstPoint.getZ();
    this.vector = new IPoint3d(x, y, z);
  }

  /**
   * The constructor of this Segment without parameters.
   */
  public Segment() {
    this.firstPoint = new IPoint3d(0.0, 0.0, 0.0);
    this.secondPoint = new IPoint3d(0.0, 0.0, 0.0);
    this.vector = new IPoint3d(0.0, 0.0, 0.0);
  }

  /**
   * @return Returns the firstPoint.
   */
  public IPoint3d getFirstPoint() {
    return firstPoint;
  }

  /**
   * @param firstPoint
   *          The firstPoint to set.
   */
  public void setFirstPoint(IPoint3d firstPoint) {
    this.firstPoint = firstPoint;
  }

  /**
   * @return Returns the secondPoint.
   */
  public IPoint3d getSecondPoint() {
    return secondPoint;
  }

  /**
   * @param secondPoint
   *          The secondPoint to set.
   */
  public void setSecondPoint(IPoint3d secondPoint) {
    this.secondPoint = secondPoint;
  }

  /**
   * @return Returns the vector.
   */
  public IPoint3d getVector() {
    return vector;
  }

  /**
   * @param vector
   *          The vector to set.
   */
  public void setVector(IPoint3d vector) {
    this.vector = vector;
  }

  /**
   * Returns True if there is intersection between provided Line l and this
   * Segment or False if there isn't intersection.
   * 
   * @param l
   *          The provided Line for test intersection with this Segment.
   * @return True if there is intersection between provided Line l and this
   *         Segment or False if there isn't intersection.
   */
  public boolean intersects(Line l) {
    double t = 0;
    double t0 = 0;

    double vecx = this.getVector().getX();
    double vecy = this.getVector().getY();
    double lvx = l.getVector().getX();
    double lvy = l.getVector().getY();
    double lox = l.getOrigin().getX();
    double loy = l.getOrigin().getY();
    double fx = this.getFirstPoint().getX();
    double fy = this.getFirstPoint().getY();

    if (vecx * lvy - vecy * lvx == 0) {
      return false;
    } else {
      if (vecx != 0 && vecy != 0) {
        if (lvy != 0 && lvx != 0) {
          t = (loy + (fx - lox) / lvx * lvy) / (vecy + vecx / lvx * lvy);
        } else if (lvy == 0) {
          t = (loy - fy) / vecy;
        } else if (lvx == 0) {
          t = (lox - fx) / vecx;
        }
      } else if (vecx == 0) {
        t0 = (fx - lox) / lvx;
        t = (loy + t0 * loy - fy) / vecy;
      } else if (vecy == 0) {
        t0 = (fy - loy) / lvy;
        t = (lox + t0 * lvx - fx) / vecx;
      }
      return (t > 0 && t < 1);
    }
  }

  /**
   * Returns True if there is intersection between provided Segment s and this
   * Segment or False if there isn't intersection.
   * 
   * @param s
   *          The provided Segment for test intersection with this Segment.
   * @return True if there is intersection between provided Segment s and this
   *         Segment or False if there isn't intersection.
   */
  public boolean intersects(Segment s) {
    if ((this.getVector().getX() * s.getVector().getY()) - (s.getVector().getX() * this.getVector().getY()) == 0) {
      return false;
    } else {
      IMatrix m = new IMatrix(2, 2);
      IVector v = new IVector(2);

      m.setElement(0, 0, this.getVector().getX());
      m.setElement(0, 1, -s.getVector().getX());
      m.setElement(1, 0, this.getVector().getY());
      m.setElement(1, 1, -s.getVector().getY());
      v.setElement(0, s.getFirstPoint().getX() - this.getFirstPoint().getX());
      v.setElement(1, s.getFirstPoint().getY() - this.getFirstPoint().getY());

      IMatrix cho = new IMatrix(2, 2);
      IVector perm = new IVector(2);
      m.lud(cho, perm);
      IVector fac = new IVector(2);
      fac.ludBackSolve(cho, v, perm);
      // IVector fac = m.inverse().mul(v);

      boolean res = false;
      if (((fac.getElement(0) < 1 && fac.getElement(0) > 0) && (fac.getElement(1) < 1 && fac.getElement(1) > 0))) {
        res = true;
      } else {
        res = false;
      }

      return res;
    }
  }

  /**
   * Returns True if the provided point p is on this Segment or False if it
   * isn't.
   * 
   * @param p
   *          The provided point for positioning test with this Segment.
   * @return True if the provided point p is on this Segment or False if it
   *         isn't.
   */
  public boolean on(IPoint3d p) {
    boolean result = false;
    if (this.getVector().getX() == 0 && this.getVector().getY() == 0) {
      result = false;
    }
    if (!(this.isAligned(p, this.getFirstPoint(), this.getSecondPoint()))) {
      result = false;
    } else if (Math.abs(this.getVector().getX()) > Math.abs(this.getVector().getY())) {
      double t = (p.getX() - this.getFirstPoint().getX()) / this.getVector().getX();
      result = (((t > (-this.epsilon)) && (t < (1.0 + this.epsilon))));
    } else {
      double t = (p.getY() - this.getFirstPoint().getY()) / this.getVector().getY();
      result = (((t > (-this.epsilon)) && (t < (1.0 + this.epsilon))));
    }
    return result;
  }

  /**
   * Returns the intersection point between provided Line l and this Segment if
   * exists intersection between them.
   * 
   * @param l
   *          The provided Line that intersects this Segment.
   * @return The intersection point between provided Line l and this Segment if
   *         exists intersection between them.
   */
  public IPoint3d intersection(Line l) {
    IMatrix m = new IMatrix(2, 2);
    IVector v = new IVector(2);

    m.setElement(0, 0, this.getVector().getX());
    m.setElement(0, 1, -l.getVector().getX());
    m.setElement(1, 0, this.getVector().getY());
    m.setElement(1, 1, -l.getVector().getY());

    v.setElement(0, l.getOrigin().getX() - this.getFirstPoint().getX());
    v.setElement(1, l.getOrigin().getY() - this.getFirstPoint().getY());

    IMatrix cho = new IMatrix(2, 2);
    IVector perm = new IVector(2);
    m.lud(cho, perm);
    IVector fac = new IVector(2);
    fac.ludBackSolve(cho, v, perm);
    // IVector fac = (m.inverse()).mul(v);

    double x = this.getFirstPoint().getX() + this.getVector().getX() * fac.getElement(0);
    double y = this.getFirstPoint().getY() + this.getVector().getY() * fac.getElement(0);
    IPoint3d intersection = new IPoint3d(x, y);

    return intersection;
  }

  /**
   * Returns the intersection point between provided Segment s and this Segment
   * if exists intersection between them.
   * 
   * @param s
   *          The provided Segment that intersects this Segment.
   * @return The intersection point between provided Segment s and this Segment
   *         if exists intersection between them.
   */
  public IPoint3d intersection(Segment s) {
    if (this.intersects(s)) {
      IMatrix m = new IMatrix(2, 2);
      IVector v = new IVector(2);

      m.setElement(0, 0, this.getVector().getX());
      m.setElement(0, 1, -s.getVector().getX());
      m.setElement(1, 0, this.getVector().getY());
      m.setElement(1, 1, -s.getVector().getY());
      v.setElement(0, s.getFirstPoint().getX() - this.getFirstPoint().getX());
      v.setElement(1, s.getFirstPoint().getY() - this.getFirstPoint().getY());

      IMatrix cho = new IMatrix(2, 2);
      IVector perm = new IVector(2);
      m.lud(cho, perm);
      IVector fac = new IVector(2);
      fac.ludBackSolve(cho, v, perm);
      // IVector fac = m.inverse().mul(v);

      double x = this.getFirstPoint().getX() + fac.getElement(0) * this.getVector().getX();
      double y = this.getFirstPoint().getY() + fac.getElement(0) * this.getVector().getY();
      IPoint3d iPoint = new IPoint3d(x, y);
      return iPoint;
    } else {
      // rps System.out.println("There is no intersection between segments!!!");
      return null;
    }
  }

  /**
   * Returns True if the provided IPoint3d test is aligned with segment formed
   * by IPoint3d p0 and IPoint3d p1 and False if it isn't.
   * 
   * @param test
   *          The provided point for alignment test.
   * @param p0
   *          The first point of provided segment.
   * @param p1
   *          The second point of provided segment.
   * @return True if the provided IPoint3d test is aligned with segment formed
   *         by IPoint3d p0 and IPoint3d p1 and False if it isn't.
   */
  public boolean isAligned(IPoint3d test, IPoint3d p0, IPoint3d p1) {
    boolean res = false;
    if (((Math.abs(((p1.getX() - test.getX()) * (p0.getY() - test.getY()))
        - ((p0.getX() - test.getX()) * (p1.getY() - test.getY()))) < this.epsilon))) {
      res = true;
    } else {
      res = false;
    }
    return res;
  }

  /**
   * Returns True if the input segment in on this segment, false otherwise.
   * 
   * @param s
   *          The segment to be tested.
   * @return Whether the input segment is on this segment.
   */
  public boolean isOn(Segment s) {
    boolean result;
    result = isAligned(s.getFirstPoint(), this.getFirstPoint(), this.getSecondPoint());
    result = result && isAligned(s.getSecondPoint(), this.getFirstPoint(), this.getSecondPoint());
    return result;
  }

  /**
   * Returns true if this Segment is coincidental with provided Segment s and
   * false if it isn't.
   * 
   * @param s
   *          The provided Segment for coincidence test with this Segment.
   * @return True if this Segment is coincidental with provided Segment s and
   *         false if it isn't.
   */
  public boolean isCoincidental(Segment s) {
    double tFX = this.getFirstPoint().getX();
    double tFY = this.getFirstPoint().getY();
    double tSX = this.getSecondPoint().getX();
    double tSY = this.getSecondPoint().getY();
    double sFX = s.getFirstPoint().getX();
    double sFY = s.getFirstPoint().getY();
    double sSX = s.getSecondPoint().getX();
    double sSY = s.getSecondPoint().getY();

    boolean res = false;
    if (((((tFX == sFX && tFY == sFY) && (tSX == sSX && tSY == sSY))
        || ((tFX == sSX && tFY == sSY) && (tSX == sFX && tSY == sFY))))) {
      res = true;
    } else {
      res = false;
    }

    return res;
  }

  /**
   * Gets the unitary vector of this Segment.
   * 
   * @return The unitary vector of this Segment.
   */
  public IVector getUnitaryVector() {
    double norm = this.firstPoint.distance(this.secondPoint);
    IPoint3d uVector = new IPoint3d(this.vector.getX() / norm, this.vector.getY() / norm, this.vector.getZ() / norm);
    IVector unitaryVector = uVector.toVector();
    return unitaryVector;
  }

  /**
   * Gets the perpendicular unitary vector to this Segment, pointing to the
   * right, taking the first point to the second point convention.
   * 
   * @return The perpendicular unitary vector to this Segment, pointing to the
   *         right.
   */
  public IVector getPerpendicularRightUnitaryVector() {
    IVector perpendicularUnitaryVector = new IVector(2);
    double zero = 1.0e-10;
    double teta = 0.0;
    double dx = this.getVector().getX();
    double dy = this.getVector().getY();
    if (dy == 0.0) {
      if (dx < 0.0) {
        teta = Math.PI / 2.0;
      } else {
        teta = -Math.PI / 2.0;
      }
    } else {
      if (dx == 0 && dy < 0) {
        teta = Math.PI;
      } else {
        if (dx < 0 && dy < 0) {
          teta = Math.PI - Math.atan(dx / dy);
        } else if (dx > 0 && dy < 0) {
          teta = Math.PI + Math.atan(-dx / dy);
        } else {
          teta = Math.atan(-dx / dy);
        }
      }
    }

    double x = Math.cos(teta);
    double y = Math.sin(teta);

    if (Math.abs(x) < zero) {
      x = 0.0;
    }
    if (Math.abs(y) < zero) {
      y = 0.0;
    }

    perpendicularUnitaryVector.setElement(0, x);
    perpendicularUnitaryVector.setElement(1, y);
    return perpendicularUnitaryVector;
  }

  /**
   * Boolean test whether three points a, b, c form a counter-clockwise (CCW)
   * circuit. Alternatively, check whether point c is to left of the line
   * defined by (a,b). Reference: Computational Geometry in C by J. O'Rourke
   * 1993 (pp. 31)
   * 
   * @param a
   *          the points to be tested.
   * @param b
   *          the points to be tested.
   * @param c
   *          the points to be tested.
   * @return true if strictly ccw.
   */
  public boolean left(IPoint3d a, IPoint3d b, IPoint3d c) {
    return (this.area2(a, b, c) > 0);
  }

  /**
   * Boolean test whether segment ab and point c form a counter-clockwise (CCW)
   * circuit. Alternatively, check whether point c is to left of the line
   * defined by (a,b). Reference: Computational Geometry in C by J. O'Rourke
   * 1993 (pp. 31)
   * 
   * @param ab
   *          a segment
   * @param c
   *          the point to be tested.
   * @return true if strictly ccw.
   */
  public boolean left(Segment ab, IPoint3d c) {
    return this.left(ab.getFirstPoint(), ab.getSecondPoint(), c);
  }

  /**
   * Boolean test whether this segment and point c form a counter-clockwise
   * (CCW) circuit. Alternatively, check whether point c is to left of the line
   * defined by (a,b). Reference: Computational Geometry in C by J. O'Rourke
   * 1993 (pp. 31)
   * 
   * @param c
   *          the point to be tested.
   * @return true if strictly ccw.
   */
  public boolean left(IPoint3d c) {
    return this.left(this, c);
  }

  /**
   * Boolean test whether three points a, b, c form a counter-clockwise (CCW)
   * circuit. Alternatively, check whether point c is to left of the line
   * defined by (a,b). Reference: Computational Geometry in C by J. O'Rourke
   * 1993 (pp. 31) WARNING: floating-point arithmetic could be a headache here.
   * 
   * @param a
   *          the points to be tested.
   * @param b
   *          the points to be tested.
   * @param c
   *          the points to be tested.
   * @return true if ccw or c is on ab.
   */
  public boolean leftOn(IPoint3d a, IPoint3d b, IPoint3d c) {
    return this.area2(a, b, c) >= 0;
  }

  /**
   * Boolean test whether segment ab and point c form a counter-clockwise (CCW)
   * circuit. Alternatively, check whether point c is to left of the line
   * defined by (a,b). Reference: Computational Geometry in C by J. O'Rourke
   * 1993 (pp. 31) WARNING: floating-point arithmetic could be a headache here.
   * 
   * @param ab
   *          a segment
   * @param c
   *          the point to be tested.
   * @return true if ccw or c is on ab.
   */
  public boolean leftOn(Segment ab, IPoint3d c) {
    return this.leftOn(ab.getFirstPoint(), ab.getSecondPoint(), c);
  }

  /**
   * Boolean test whether this segment and point c form a counter-clockwise
   * (CCW) circuit. Alternatively, check whether point c is to left of the line
   * defined by (a,b). Reference: Computational Geometry in C by J. O'Rourke
   * 1993 (pp. 31) WARNING: floating-point arithmetic could be a headache here.
   * 
   * @param c
   *          the point to be tested.
   * @return true if ccw or c is on ab.
   */
  public boolean leftOn(IPoint3d c) {
    return this.leftOn(this, c);
  }

  /**
   * Boolean test whether three points a, b, c are collinear. Reference:
   * Computational Geometry in C by J. O'Rourke 1993 (pp. 31) WARNING:
   * floating-point arithmetic could be a headache here.
   * 
   * @param a
   *          the points to be tested.
   * @param b
   *          the points to be tested.
   * @param c
   *          the points to be tested.
   * @return true if c is on ab.
   */
  public boolean collinear(IPoint3d a, IPoint3d b, IPoint3d c) {
    return Math.abs(this.area2(a, b, c)) < TOLERANCE;
  }

  /**
   * Boolean test whether the points of segment ab and point c are collinear.
   * Reference: Computational Geometry in C by J. O'Rourke 1993 (pp. 31)
   * WARNING: floating-point arithmetic could be a headache here.
   * 
   * @param ab
   *          a segment
   * @param c
   *          the point to be tested.
   * @return true if c is on ab.
   */
  public boolean collinear(Segment ab, IPoint3d c) {
    return this.collinear(ab.getFirstPoint(), ab.getSecondPoint(), c);
  }

  /**
   * Boolean test whether the points of this segment ab and point c are
   * collinear. Reference: Computational Geometry in C by J. O'Rourke 1993 (pp.
   * 31) WARNING: floating-point arithmetic could be a headache here.
   * 
   * @param c
   *          the point to be tested.
   * @return true if c is on this segment.
   */
  public boolean collinear(IPoint3d c) {
    return this.collinear(this, c);
  }

  /**
   * Returns twice the signed area of the triangle (a,b,c). Reference:
   * Computational Geometry in C by J. O'Rourke 1993 (pp. 26) WARNING:
   * floating-point arithmetic could be a headache here.
   * 
   * @param a
   *          the points to be tested.
   * @param b
   *          the points to be tested.
   * @param c
   *          the points to be tested.
   * @return Twice the area of triangle (a,b,c). Positive if (a,b,c) is ccw
   *         oriented; Negative if (a,b,c) is cw oriented.
   */
  public double area2(IPoint3d a, IPoint3d b, IPoint3d c) {
    double det = a.getX() * b.getY() - a.getY() * b.getX();
    det += a.getY() * c.getX() - a.getX() * c.getY();
    det += b.getX() * c.getY() - c.getX() * b.getY();
    return det;
  }

  /**
   * Returns the segment length.
   * 
   * @return length
   */
  public double getLength() {
    double length = 0.0;
    double x1 = this.getFirstPoint().getX();
    double x2 = this.getSecondPoint().getX();
    double y1 = this.getFirstPoint().getY();
    double y2 = this.getSecondPoint().getY();

    length = Math.sqrt(Math.pow((x1 - x2), 2) + Math.pow((y1 - y2), 2));

    return length;
  }

  /**
   * Returns twice the signed area of the triangle (ab,c). Reference:
   * Computational Geometry in C by J. O'Rourke 1993 (pp. 26) WARNING:
   * floating-point arithmetic could be a headache here.
   * 
   * @param ab
   *          a segment
   * @param c
   *          the third point
   * @return Twice the area of triangle (a,b,c). Positive if (a,b,c) is ccw
   *         oriented; Negative if (a,b,c) is cw oriented.
   */
  public double area2(Segment ab, IPoint3d c) {
    return this.area2(ab.getFirstPoint(), ab.getSecondPoint(), c);
  }

  /**
   * Returns twice the signed area of the triangle (ab,c). Reference:
   * Computational Geometry in C by J. O'Rourke 1993 (pp. 26) WARNING:
   * floating-point arithmetic could be a headache here.
   * 
   * @param c
   *          the third point
   * @return Twice the area of triangle (a,b,c). Positive if (a,b,c) is ccw
   *         oriented; Negative if (a,b,c) is cw oriented.
   */
  public double area2(IPoint3d c) {
    return this.area2(this, c);
  }

  /**
   * Returns true iff ab properly intesects cd: they share a point interior to
   * both segments. The so called properness of the intersection is ensured by
   * using strict leftness. Reference: Computational Geometry in C by J.
   * O'Rourke 1993 (pp. 32)
   * 
   * @param a
   *          the initial point of ab segment.
   * @param b
   *          the final points of ab segment.
   * @param c
   *          the initial point of cd segment.
   * @param d
   *          the final points of cd segment.
   * @return true iff ab properly intesects cd
   */
  public boolean properIntersection(IPoint3d a, IPoint3d b, IPoint3d c, IPoint3d d) {
    // Eliminate improper cases
    if (collinear(a, b, c) || collinear(a, b, d) || collinear(c, d, a) || collinear(c, d, b)) {
      return false;
    } else {
      return (xor(left(a, b, c), left(a, b, d)) && xor(left(c, d, a), left(c, d, b)));
    }
  }

  /**
   * Returns true iff ab properly intesects cd: they share a point interior to
   * both segments. The so called properness of the intersection is ensured by
   * using strict leftness. Reference: Computational Geometry in C by J.
   * O'Rourke 1993 (pp. 32)
   * 
   * @param ab
   *          segment
   * @param cd
   *          segment
   * @return true iff ab properly intesects cd
   */
  public boolean properIntersection(Segment ab, Segment cd) {
    return properIntersection(ab.getFirstPoint(), ab.getSecondPoint(), cd.getFirstPoint(), cd.getSecondPoint());
  }

  /**
   * Returns true iff this segment properly intesects segment cd: they share a
   * point interior to both segments. The so called properness of the
   * intersection is ensured by using strict leftness. Reference: Computational
   * Geometry in C by J. O'Rourke 1993 (pp. 32)
   * 
   * @param cd
   *          segment
   * @return true iff this segment properly intesects segment cd.
   */
  public boolean properIntersection(Segment cd) {
    return properIntersection(this.getFirstPoint(), this.getSecondPoint(), cd.getFirstPoint(), cd.getSecondPoint());
  }

  /**
   * Exclusive or: true iff exactly one argument is true. The arguments are
   * negated to ensure that they are 0/1 values. Reference: Computational
   * Geometry in C by J. O'Rourke 1993 (pp. 49)
   * 
   * @param x
   *          first boolean argument
   * @param y
   *          second boolean argument
   * @return true iff exactly one argument is true
   */
  public boolean xor(boolean x, boolean y) {
    return (!x ^ !y);
  }

  /**
   * Returns true iff (a,b,c) are collinear and point c lies on the closed
   * segment (ab). Reference: Computational Geometry in C by J. O'Rourke 1993
   * (pp. 34)
   * 
   * @param a
   *          the points to be tested.
   * @param b
   *          the points to be tested.
   * @param c
   *          the points to be tested.
   * @return true iff (a,b,c) are collinear and point c lies on the closed
   *         segment (ab).
   */
  public boolean between(IPoint3d a, IPoint3d b, IPoint3d c) {
    if (!collinear(a, b, c)) {
      return false;
    }

    if (a.getX() != b.getX()) {
      return ((a.getX() <= c.getX()) && (c.getX() <= b.getX()) || (a.getX() >= c.getX()) && (c.getX() >= b.getX()));
    } else {
      return ((a.getY() <= c.getY()) && (c.getY() <= b.getY()) || (a.getY() >= c.getY()) && (c.getY() >= b.getY()));
    }
    // if ab is not vrtical, check betweenness
  }

  /**
   * Returns true iff (ab,c) are collinear and point c lies on the closed
   * segment (ab). Reference: Computational Geometry in C by J. O'Rourke 1993
   * (pp. 34)
   * 
   * @param ab
   *          segment ab
   * @param c
   *          point c
   * @return true iff (a,b,c) are collinear and point c lies on the closed
   *         segment (ab).
   */
  public boolean between(Segment ab, IPoint3d c) {
    return between(ab.getFirstPoint(), ab.getSecondPoint(), c);
  }

  /**
   * Returns true iff (ab,c) are collinear and point c lies on this closed
   * segment (ab). Reference: Computational Geometry in C by J. O'Rourke 1993
   * (pp. 34)
   * 
   * @param c
   *          point c
   * @return true iff (a,b,c) are collinear and point c lies on the closed
   *         segment (ab).
   */
  public boolean between(IPoint3d c) {
    return between(this, c);
  }

  /**
   * Returns true iff segments ab and cd intersect, properly or improperly.
   * Reference: Computational Geometry in C by J. O'Rourke 1993 (pp. 35)
   * 
   * @param a
   *          the initial point of ab segment.
   * @param b
   *          the final points of ab segment.
   * @param c
   *          the initial point of cd segment.
   * @param d
   *          the final points of cd segment.
   * 
   * @return true iff segments ab and cd intersect, properly or improperly
   */
  public boolean intersect(IPoint3d a, IPoint3d b, IPoint3d c, IPoint3d d) {
    if (properIntersection(a, b, c, d)) {
      return true;
    }

    if (between(a, b, c) || between(a, b, d) || between(c, d, a) || between(c, d, b)) {
      return true;
    }

    return false;
  }

  /**
   * Returns true iff segments ab and cd intersect, properly or improperly.
   * Reference: Computational Geometry in C by J. O'Rourke 1993 (pp. 35)
   * 
   * @param ab
   *          segment ab
   * @param c
   *          points c
   * @param d
   *          points d
   * @return true iff segments ab and cd intersect, properly or improperly
   */
  public boolean intersect(Segment ab, IPoint3d c, IPoint3d d) {
    return intersect(ab.getFirstPoint(), ab.getSecondPoint(), c, d);
  }

  /**
   * Returns true iff segments ab and cd intersect, properly or improperly.
   * Reference: Computational Geometry in C by J. O'Rourke 1993 (pp. 35)
   * 
   * @param ab
   *          segment ab
   * @param cd
   *          segment cd
   * @return true iff segments ab and cd intersect, properly or improperly
   */
  public boolean intersect(Segment ab, Segment cd) {
    return intersect(ab.getFirstPoint(), ab.getSecondPoint(), cd.getFirstPoint(), cd.getSecondPoint());
  }

  /**
   * Returns true iff this segment and segment cd intersect, properly or
   * improperly. Reference: Computational Geometry in C by J. O'Rourke 1993 (pp.
   * 35)
   * 
   * @param cd
   *          segment cd
   * @return true iff segments ab and cd intersect, properly or improperly
   */
  public boolean intersect(Segment cd) {
    return intersect(this, cd);
  }

}
