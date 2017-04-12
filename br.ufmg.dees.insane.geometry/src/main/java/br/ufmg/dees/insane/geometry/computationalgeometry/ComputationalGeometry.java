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
package br.ufmg.dees.insane.geometry.computationalgeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.awt.Point;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
/**
 * A class for computational geometry.
 * 
 * @author Samuel Silva Penna, Leandro Lopes da Silva
 * @since 17/10/2006
 */
public final class ComputationalGeometry {
  /**
   * The method sort by coordinate x the set of vertices passed as parameters.
   * 
   * @param vertices The vertices
   * @return sort The vertices list sorted
   */
  public static ArrayList<Vertex> sortBySelectionX(ArrayList<Vertex> vertices) {
    ArrayList<Vertex> sort = new ArrayList<Vertex>();
    ArrayList<Vertex> auxList = vertices;
    Vertex v = vertices.get(0);
    Iterator<Vertex> it = vertices.iterator();
    while (it.hasNext()) {
      v = it.next();
      Iterator<Vertex> itInt = auxList.iterator();
      while (itInt.hasNext()) {
        Vertex cur = itInt.next();
        if (v.getCoords().getX() > cur.getCoords().getX()) {
          v = cur;
        } else if (v.getCoords().getX() == cur.getCoords().getX()) {
          if (v.getCoords().getY() > cur.getCoords().getY()) {
            v = cur;
          }
        }
      }
      auxList.remove(v);
      it = auxList.listIterator();
      sort.add(v);
    }
    return sort;
  }
  /**
   * The method sort by coordinates y the set of vertices passed as parameters.
   * 
   * @param vertices The vertices
   * @return sort The vertices list sorted
   */
  public static ArrayList<Vertex> sortBySelectionY(ArrayList<Vertex> vertices) {
    ArrayList<Vertex> sort = new ArrayList<Vertex>();
    ArrayList<Vertex> auxList = vertices;
    Vertex v = vertices.get(0);
    Iterator<Vertex> it = vertices.iterator();
    while (it.hasNext()) {
      v = it.next();
      Iterator<Vertex> itInt = auxList.iterator();
      while (itInt.hasNext()) {
        Vertex cur = itInt.next();
        if (v.getCoords().getY() > cur.getCoords().getY()) {
          v = cur;
        } else if (v.getCoords().getY() == cur.getCoords().getY()) {
          if (v.getCoords().getX() < cur.getCoords().getX()) {
            v = cur;
          }
        }
      }
      auxList.remove(v);
      it = auxList.listIterator();
      sort.add(v);
    }
    return sort;
  }
  /**
   * The method sort by coordinates y the set of vertices passed as parameters.
   * 
   * @param ov The reference vertex.
   * @param vertices The vertices
   * @return sort The vertices list sorted.
   */
  public static ArrayList<Vertex> polarSort(Vertex ov, ArrayList<Vertex> vertices) {
    ArrayList<Vertex> sort = new ArrayList<Vertex>();
    Iterator<Vertex> it = vertices.iterator();
    while (it.hasNext()) {
      if (vertices.size() != 1) {
        Vertex v = ComputationalGeometry.getMinAngle(ov, ComputationalGeometry.relativeAngles(ov, vertices));
        sort.add(v);
        vertices.remove(v);
        it = vertices.iterator();
      } else {
        break;
      }
    }
    return sort;
  }
  /**
   * The method computes the relatives angles formed by three vertices (h and ov
   * are reference vertices and the third vertex is in the ArrayList). The
   * method run through the list computing the relative angle and put them into
   * a HashMap that the key is the vertex and the value is the angle.
   * 
   * @param ov The reference vertex.
   * @param vertices The vertices list.
   * @return A hash map that contains the vertices and the relative angle
   */
  public static HashMap<Vertex, Double> relativeAngles(Vertex ov, ArrayList<Vertex> vertices) {
    HashMap<Vertex, Double> relativeAngles = new HashMap<Vertex, Double>();
    Vertex h = new Vertex("H", new IPoint3d(ov.getCoords().getX() + 1, ov.getCoords().getY()));
    for (int i = 0; i < vertices.size(); i++) {
      if (!ov.equals(vertices.get(i))) {
        Vertex v = vertices.get(i);
        relativeAngles.put(vertices.get(i), angle(h, ov, v));
      }
    }
    return relativeAngles;
  }
  /**
   * The method return the vertex associated with the min angle.
   * 
   * @param ov The reference vertex
   * @param map The map that contains a vertex as key and an angle as value.
   * @return The vertex associated with the min angle.
   */
  public static Vertex getMinAngle(Vertex ov, HashMap<Vertex, Double> map) {
    Vertex v = new Vertex();
    double angleCur = map.get(map.keySet().toArray()[0]);
    Vertex vCur = (Vertex) map.keySet().toArray()[0];
    for (int i = 0; i < map.size(); i++) {
      if (vCur != (Vertex) map.keySet().toArray()[i]) {
        if (angleCur > map.get(map.keySet().toArray()[i])) {
          angleCur = map.get(map.keySet().toArray()[i]);
          vCur = (Vertex) map.keySet().toArray()[i];
        } else if (angleCur == map.get(map.keySet().toArray()[i])) {
          if (ov.getCoords().distanceSquared(vCur.getCoords()) > ov.getCoords()
              .distanceSquared(((Vertex) map.keySet().toArray()[i]).getCoords())) {
            continue;
          } else {
            angleCur = map.get(map.keySet().toArray()[i]);
            vCur = (Vertex) map.keySet().toArray()[i];
          }
        }
      }
    }
    v = vCur;
    return v;
  }
  /**
   * The method sort an array of double by insertion.
   * 
   * @param arrElements The array of double
   * @return The array sorted.
   */
  public static double[] sortByInsertion(double[] arrElements) {
    double key;
    int i;
    for (int j = 1; j < arrElements.length; j++) {
      key = arrElements[j];
      // Para ordem decrescente coloque arrElements[i]<key
      for (i = j - 1; i >= 0 && arrElements[i] > key; i--) {
        arrElements[i + 1] = arrElements[i];
      }
      arrElements[i + 1] = key;
    }
    return arrElements;
  }
  /**
   * The method return the relative angle between two vectors passed by
   * parameters.
   * 
   * @param v1 First vector.
   * @param v2 Second vector
   * @return angle The relative angle between two vectors.
   */
  public static double angle(IVector v1, IVector v2) {
    if (v2.getElement(1) >= 0) {
      double dot = v1.dot(v2);
      double normV1 = v1.norm();
      double normV2 = v2.norm();
      double angle = Math.toDegrees(Math.acos(dot / (normV1 * normV2)));
      return angle;
    } else {
      double dot = v1.dot(v2);
      double normV1 = v1.norm();
      double normV2 = v2.norm();
      double angle = Math.toDegrees(Math.acos(dot / (normV1 * normV2)));
      return 360 - angle;
    }
  }
  /**
   * The method return the angle formed by three vertices.
   * 
   * @param vrt1 The first vertex.
   * @param vrt2 The second vertex.
   * @param vrt3 The third vertex.
   * @return The angle in degrees.
   */
  public static double angle(Vertex vrt1, Vertex vrt2, Vertex vrt3) {
    double[] vector1 = { (vrt1.getCoords().getX() - vrt2.getCoords().getX()),
        (vrt1.getCoords().getY() - vrt2.getCoords().getY()) };
    IVector v1 = new IVector(vector1);
    double[] vector2 = { (vrt3.getCoords().getX() - vrt2.getCoords().getX()),
        (vrt3.getCoords().getY() - vrt2.getCoords().getY()) };
    IVector v2 = new IVector(vector2);
    if (v2.getElement(1) >= 0) {
      double dot = v1.dot(v2);
      double normV1 = v1.norm();
      double normV2 = v2.norm();
      double angle = Math.toDegrees(Math.acos(dot / (normV1 * normV2)));
      return angle;
    } else {
      double dot = v1.dot(v2);
      double normV1 = v1.norm();
      double normV2 = v2.norm();
      double angle = Math.toDegrees(Math.acos(dot / (normV1 * normV2)));
      return 360 - angle;
    }
  }
  /**
   * The method return the pseudoAngle between two vectors passed by parameters.
   * 
   * @param v1 First vector.
   * @param v2 Second vector
   * @return pseudoAngle The pseudoAngle between two vectors in rad.
   */
  public static double pseudoAngle(IVector v1, IVector v2) {
    if (v2.getElement(1) >= 0) {
      double dot = v1.dot(v2);
      double normV1 = v1.norm();
      double normV2 = v2.norm();
      double pseudoAngle = 1 - (dot / (normV1 * normV2));
      return pseudoAngle;
    } else {
      double dot = v1.dot(v2);
      double normV1 = v1.norm();
      double normV2 = v2.norm();
      double pseudoAngle = 1 - (dot / (normV1 * normV2));
      return 4 - pseudoAngle;
    }
  }
  /**
   * The method computes the pseudo angle.
   * 
   * @param vrt1 The first vertex.
   * @param vrt2 The second vertex.
   * @param vrt3 The third vertex.
   * @return the pseudo angle in rad.
   */
  public static double pseudoAngle(Vertex vrt1, Vertex vrt2, Vertex vrt3) {
    double[] vector1 = { (vrt1.getCoords().getX() - vrt2.getCoords().getX()),
        (vrt1.getCoords().getY() - vrt2.getCoords().getY()) };
    IVector v1 = new IVector(vector1);
    double[] vector2 = { (vrt3.getCoords().getX() - vrt2.getCoords().getX()),
        (vrt3.getCoords().getY() - vrt2.getCoords().getY()) };
    IVector v2 = new IVector(vector2);
    if (v2.getElement(1) >= 0) {
      double dot = v1.dot(v2);
      double normV1 = v1.norm();
      double normV2 = v2.norm();
      double pseudoAngle = 1 - (dot / (normV1 * normV2));
      return pseudoAngle;
    } else {
      double dot = v1.dot(v2);
      double normV1 = v1.norm();
      double normV2 = v2.norm();
      double pseudoAngle = 1 - (dot / (normV1 * normV2));
      return 4 - pseudoAngle;
    }
  }
  /**
   * The method return the Barycentre of a set of vertices.
   * 
   * @param vertices The set of vertices
   * @return vertex The vertex of Barycentre .
   */
  public static Vertex barycentre(ArrayList<Vertex> vertices) {
    double x = 0.0;
    double y = 0.0;
    double z = 0.0;
    for (int i = 0; i < vertices.size(); i++) {
      x += (vertices.get(i)).getCoords().getX();
      y += (vertices.get(i)).getCoords().getY();
      z += (vertices.get(i)).getCoords().getZ();
    }
    double dem = 1.0;
    if (vertices.size() > 0) {
      dem = vertices.size();
    }
    Vertex o = new Vertex("o", new IPoint3d(x / dem, y / dem, z / dem));
    return o;
  }
  /**
   * The method return the barycenter of a set of vertices.
   * 
   * @param vertices The set of vertices
   * @return vertex The vertex of barycenter .
   */
  public static Vertex barycentre(LinkedList<Vertex> vertices) {
    double x = 0.0;
    double y = 0.0;
    double z = 0.0;
    for (int i = 0; i < vertices.size(); i++) {
      x += (vertices.get(i)).getCoords().getX();
    }
    for (int i = 0; i < vertices.size(); i++) {
      y += (vertices.get(i)).getCoords().getY();
    }
    for (int i = 0; i < vertices.size(); i++) {
      z += (vertices.get(i)).getCoords().getZ();
    }
    Vertex o = new Vertex("o", new IPoint3d(x / vertices.size(), y / vertices.size(), z / vertices.size()));
    return o;
  }
  
  /**
   * The method return the Barycentre of a set of vertices.
   * 
   * @param points The set of vertices
   * @return vertex The vertex of Barycentre .
   */
  public static Vertex barycentre2(ArrayList<IPoint3d> points) {
    double x = 0.0;
    double y = 0.0;
    double z = 0.0;
    for (int i = 0; i < points.size(); i++) {
      x += (points.get(i)).getX();
      y += (points.get(i)).getY();
      z += (points.get(i)).getZ();
    }
    double dem = 1.0;
    if (points.size() > 0) {
      dem = points.size();
    }
    Vertex o = new Vertex("o", new IPoint3d(x / dem, y / dem, z / dem));
    return o;
  }
  /**
   * The method is incorrect and need conference.
   * 
   * @param vertices the vertices
   * @return the vertex of a convex hull
   */
  public static ArrayList<Vertex> convexHullJarvis(ArrayList<Vertex> vertices) {
    ArrayList<Vertex> convex = new ArrayList<Vertex>();
    // ArrayList verticesList = vertices;
    ArrayList<Vertex> sortY = sortBySelectionY(vertices);
    Vertex o = sortY.get(0);
    convex.add(o);
    // ArrayList angles = new ArrayList();
    Vertex vHull = new Vertex();
    for (int i = 1; i < sortY.size() - 1; i++) {
      Vertex next = sortY.get(i);
      vHull = next;
      double angle = angle(new Vertex("H", new IPoint3d(o.getCoords().getX() + 1, o.getCoords().getY())), o, next);
      for (int j = 0; j < sortY.size(); j++) {
        if (!convex.contains(next) && sortY.get(j) != next) {
          if (angle >= angle(new Vertex("H", new IPoint3d(o.getCoords().getX() + 1, o.getCoords().getY())), o,
              sortY.get(j))) {
            angle = angle(new Vertex("H", new IPoint3d(o.getCoords().getX() + 1, o.getCoords().getY())), o,
                sortY.get(j));
            vHull = sortY.get(j);
          }
        }
      }
      convex.add(vHull);
      o = vHull;
    }
    return convex;
  }
  /**
   * The method is incorrect and need conference.
   * 
   * @param points the points
   * @return the vertex of a convex hull
   */
  public static ArrayList<Vertex> convexHullGraham(ArrayList<Vertex> points) {
    points = sortBySelectionY(points);
    Vertex first = points.get(0);
    points = polarSort(first, points);
    if (points.size() >= 3) {
      ArrayList<Vertex> c = new ArrayList<Vertex>();
      c.add(points.get(0));
      c.add(points.get(1));
      int qm = 0;
      int qn = 1;
      int k = 2;
      for (; k < points.size(); k++) {
        double result = crossProduct(c.get(qm), c.get(qn), points.get(k));
        while (result <= 0) {
          if (qm != 0) {
            c.remove(qn);
            qn--;
            qm--;
            result = crossProduct(c.get(qm), c.get(qn), points.get(k));
          } else {
            break;
          }
        }
        c.add(points.get(k));
        qm = qn;
        qn++;
      }
      double result = crossProduct(c.get(qm), c.get(qn), points.get(0));
      while (result <= 0) {
        if (qm != 0) {
          c.remove(qn);
          qn--;
          qm--;
          result = crossProduct(c.get(qm), c.get(qn), points.get(0));
        } else {
          break;
        }
      }
      c.add(0, first);
      return c;
    } else {
      return new ArrayList<Vertex>();
    }
  }
  /**
   * The method return the result of a cross product between two vector p1p2 and
   * p2p3 composed by three vertices p1, p2 and p3.
   * 
   * @param p1 The vertex p1.
   * @param p2 The vertex p2.
   * @param p3 The vertex p3.
   * @return cross product The result of the cross product.
   */
  public static double crossProduct(Vertex p1, Vertex p2, Vertex p3) {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, p1.getCoords().getX());
    m.setElement(0, 1, p1.getCoords().getY());
    m.setElement(0, 2, 1);
    m.setElement(1, 0, p2.getCoords().getX());
    m.setElement(1, 1, p2.getCoords().getY());
    m.setElement(1, 2, 1);
    m.setElement(2, 0, p3.getCoords().getX());
    m.setElement(2, 1, p3.getCoords().getY());
    m.setElement(2, 2, 1);
    return m.determinantLu();
  }
  /**
   * The method return the result of a cross product between two vector p1p2 and
   * p2p3 composed by three vertices p1, p2 and p3.
   * 
   * @param p1 The vertex p1.
   * @param p2 The vertex p2.
   * @param p3 The vertex p3.
   * @return cross product The result of the cross product.
   */
  public static double[] crossProductSpace(Vertex p1, Vertex p2, Vertex p3) {
    double[] u = new double[3];
    u[0] = p2.getCoords().getX() - p1.getCoords().getX();
    u[1] = p2.getCoords().getY() - p1.getCoords().getY();
    u[2] = p2.getCoords().getZ() - p1.getCoords().getZ();
    double[] v = new double[3];
    v[0] = p3.getCoords().getX() - p1.getCoords().getX();
    v[1] = p3.getCoords().getY() - p1.getCoords().getY();
    v[2] = p3.getCoords().getZ() - p1.getCoords().getZ();
    double i = u[1] * v[2] - u[2] * v[1];
    double j = u[2] * v[0] - u[0] * v[2];
    double k = u[0] * v[1] - u[1] * v[0];
    double[] res = new double[3];
    res[0] = i;
    res[1] = j;
    res[2] = k;
    return res;
  }
  /**
   * Cross product to normal's face generation.
   * 
   * @param v1 the first vertex.
   * @param v2 the second vertex.
   * @param v3 the third vertex
   * @return An array with the components of the normal.
   */
  public static double[] crossProductSpaceNormalized(Vertex v1, Vertex v2, Vertex v3) {
    double[] vec1 = new double[3];
    vec1[0] = v2.getCoords().getX() - v1.getCoords().getX();
    vec1[1] = v2.getCoords().getY() - v1.getCoords().getY();
    vec1[2] = v2.getCoords().getZ() - v1.getCoords().getZ();
    double[] vec2 = new double[3];
    vec2[0] = v3.getCoords().getX() - v2.getCoords().getX();
    vec2[1] = v3.getCoords().getY() - v2.getCoords().getY();
    vec2[2] = v3.getCoords().getZ() - v2.getCoords().getZ();
    double[] vec3 = new double[3];
    vec3[0] = vec1[1] * vec2[2] - vec2[1] * vec1[2];
    vec3[1] = -(vec1[0] * vec2[2] - vec2[0] * vec1[2]);
    vec3[2] = vec1[0] * vec2[1] - vec2[0] * vec1[1];
    double norma = Math.sqrt(Math.pow(vec3[0], 2) + Math.pow(vec3[1], 2) + Math.pow(vec3[2], 2));
    vec3[0] = vec3[0] / norma;
    vec3[1] = vec3[1] / norma;
    vec3[2] = vec3[2] / norma;
    return vec3;
  }
  /**
   * Cross product to normal's face generation.
   * 
   * @param v1 the first vertex.
   * @param v2 the second vertex.
   * @param v3 the third vertex
   * @return An array with the components of the normal.
   */
  public static double[] crossProductSpaceNormalized(IPoint3d v1, IPoint3d v2, IPoint3d v3) {
    double[] vec1 = new double[3];
    vec1[0] = v2.getX() - v1.getX();
    vec1[1] = v2.getY() - v1.getY();
    vec1[2] = v2.getZ() - v1.getZ();
    double[] vec2 = new double[3];
    vec2[0] = v3.getX() - v2.getX();
    vec2[1] = v3.getY() - v2.getY();
    vec2[2] = v3.getZ() - v2.getZ();
    double[] vec3 = new double[3];
    vec3[0] = vec1[1] * vec2[2] - vec2[1] * vec1[2];
    vec3[1] = -(vec1[0] * vec2[2] - vec2[0] * vec1[2]);
    vec3[2] = vec1[0] * vec2[1] - vec2[0] * vec1[1];
    double norma = Math.sqrt(Math.pow(vec3[0], 2) + Math.pow(vec3[1], 2) + Math.pow(vec3[2], 2));
    vec3[0] = vec3[0] / norma;
    vec3[1] = vec3[1] / norma;
    vec3[2] = vec3[2] / norma;
    return vec3;
  }
  /**
   * Returns the cross product on the plane formed by the vectors
   * v1v2 and v2v3.
   * 
   * @param v1 The vertex v1.
   * @param v2 The vertex v2.
   * @param v3 The vertex v3.
   * @return cross product The result of the cross product.
   */
  public static double crossProductAtVectorPlane(Vertex v1, Vertex v2, Vertex v3) {
    IPoint3d p1 = v1.getCoords();
    IPoint3d p2 = v2.getCoords();
    IPoint3d p3 = v3.getCoords();
    double deltaX = Math.abs(v3.getCoords().getX() - v1.getCoords().getX());
    double deltaY = Math.abs(v3.getCoords().getY() - v1.getCoords().getY());
    double deltaZ = Math.abs(v3.getCoords().getZ() - v1.getCoords().getZ());
    if (deltaZ == 0) { // XY plane
      p1 = new IPoint3d(v1.getCoords().getX(), v1.getCoords().getY(), 0);
      p2 = new IPoint3d(v2.getCoords().getX(), v2.getCoords().getY(), 0);
      p3 = new IPoint3d(v3.getCoords().getX(), v3.getCoords().getY(), 0);
    } else if (deltaY == 0) { // XZ plane
      p1 = new IPoint3d(v1.getCoords().getX(), -v1.getCoords().getZ(), 0);
      p2 = new IPoint3d(v2.getCoords().getX(), -v2.getCoords().getZ(), 0);
      p3 = new IPoint3d(v3.getCoords().getX(), -v3.getCoords().getZ(), 0);
    } else if (deltaX == 0) { // YZ plane
      p1 = new IPoint3d(v1.getCoords().getY(), v1.getCoords().getZ(), 0);
      p2 = new IPoint3d(v2.getCoords().getY(), v2.getCoords().getZ(), 0);
      p3 = new IPoint3d(v3.getCoords().getY(), v3.getCoords().getZ(), 0);
    }
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, p1.getX());
    m.setElement(0, 1, p1.getY());
    m.setElement(0, 2, 1);
    m.setElement(1, 0, p2.getX());
    m.setElement(1, 1, p2.getY());
    m.setElement(1, 2, 1);
    m.setElement(2, 0, p3.getX());
    m.setElement(2, 1, p3.getY());
    m.setElement(2, 2, 1);
    return m.determinantLu();
  }
  /**
   * Test if a point is in a polygon.
   * 
   * @param xp x coordinates of polygon
   * @param yp y coordinates of polygon
   * @param x x coordinate of point
   * @param y y coordinate of point
   * @return true or false
   */
  public boolean pointInPolygon(double[] xp, double[] yp, double x, double y) {
    int i;
    int j;
    boolean c = false;
    for (i = 0, j = xp.length - 2; i < xp.length - 1; j = i++) {
      if ((((yp[i] <= y) && (y < yp[j])) || ((yp[j] <= y) && (y < yp[i])))
          && (x < (xp[j] - xp[i]) * (y - yp[i]) / (yp[j] - yp[i]) + xp[i])) {
        c = !c;
      }
    }
    return c;
  }
  /**
   * Returns a boolean according if the point is in or out of the polygon.
   * 
   * @param p The point to be analyzed
   * @param shape The polygon that may contain the point
   * @return A boolean according if the point is in or out of the polygon
   * 
   *         Stolen from
   *         http://wwwisg.cs.uni-magdeburg.de/graphik/algdat/dateien/winter/
   */
  public static boolean pointInPolygon(Point p, Polygon shape) {
    int number = 0;
    int i = shape.npoints - 1; // "previously" Index
    int j; // "actual" Index
    for (j = 0; j < shape.npoints; j++) {
      if (steigungs(p.x, p.y, shape.xpoints[i], shape.ypoints[i], shape.xpoints[j], shape.ypoints[j])) {
        ++number;
      }
      i = j;
    }
    return (number % 2) == 1; // liegt drin wenn ungerade Anzahl von Schnitten
  }
  /**
   * The method...
   * 
   * @param x x
   * @param y y
   * @param xa xa
   * @param ya ya
   * @param xe xe
   * @param ye ye
   * @return true or false
   * 
   *         Stolen from
   *         http://wwwisg.cs.uni-magdeburg.de/graphik/algdat/dateien/winter/
   */
  private static boolean steigungs(int x, int y, int xa, int ya, int xe, int ye) {
    double schnittX;
    xa -= x;
    ya -= y;
    xe -= x;
    ye -= y;
    if ((ye > 0 && ya <= 0) || (ye <= 0 && ya > 0)) {
      schnittX = (xe * ya - xa * ye) / (double) (ya - ye);
      return schnittX > 0;
    }
    return false;
  }
  /**
   * Return true if the given point is on the straight line.
   * 
   * @param point The point to check.
   * @param pInitial The initial point of the straight line
   * @param pFinal The final point of the straight line
   * @return true if the point is on the straight line, false otherwise.
   *         Developed by Leandro Lopes
   */
  public static boolean isPointOnStraightLine(IPoint3d point, IPoint3d pInitial, IPoint3d pFinal) {
    // Checks whether the "pInitial" and "pFinal" form a line.
    if (pFinal.getX() == pInitial.getX() && pFinal.getY() == pInitial.getY() && pFinal.getZ() == pInitial.getZ()) {
      return false;
    } else {
      double[] v1 = { pFinal.getX() - pInitial.getX(), pFinal.getY() - pInitial.getY(),
          pFinal.getZ() - pInitial.getZ() };
      double[] v2 = { point.getX() - pInitial.getX(), point.getY() - pInitial.getY(), point.getZ() - pInitial.getZ() };
      double tolerance = 1.0e-6;
      // Checks whether the straight line formed by "pInitial" and "pFinal"
      // belongs to one of the planes formed by basis vectors and, if so,
      // whether the "point" is outside of this plane.
      if ((Math.abs(v1[0]) < tolerance && Math.abs(v2[0]) > tolerance)
          || (Math.abs(v1[1]) < tolerance && Math.abs(v2[1]) > tolerance)
          || (Math.abs(v1[2]) < tolerance && Math.abs(v2[2]) > tolerance)) {
        return false;
      } else {
        ArrayList<Double> coeficientes = new ArrayList<Double>();
        for (int i = 0; i < 3; i++) {
          if (Math.abs(v1[i]) > tolerance) {
            coeficientes.add(v2[i] / v1[i]);
          }
        }
        // Checks whether the "point" is aligned with straight line formed by
        // "pInitial" and "pFinal"
        for (int i = 1; i < coeficientes.size(); i++) {
          if (Math.abs(coeficientes.get(0) - coeficientes.get(i)) > tolerance) {
            return false;
          }
        }
        // Checks whether the "point" is contained in the closed interval
        // defined by "pInitial" and "pFinal"
        if (coeficientes.get(0) < (-tolerance) || coeficientes.get(0) > (1 + tolerance)) {
          return false;
        }
        return true;
      }
    }
  }
  /**
   * Return true if the given point is contained inside the boundary of the
   * given polygon.
   * 
   * @param point The point to check.
   * @param vertices The polygon to check.
   * @return true if the point is inside the boundary, false otherwise. Adapted
   *         from the class IPoint3d.
   */
  public static boolean isPointInPolygon(IPoint3d point, List<? extends IPoint3d> vertices) {
    int verticesNum = vertices.size();
    if (verticesNum < 3) {
      return false;
    }
    IPoint3d pInitial;
    IPoint3d pFinal;
    for (int i = 0; i < vertices.size(); i++) {
      pInitial = vertices.get(i);
      if ((i + 1) != vertices.size()) {
        pFinal = vertices.get(i + 1);
      } else {
        pFinal = vertices.get(0);
      }
      if (isPointOnStraightLine(point, pInitial, pFinal)) {
        return false;
      }
    }
    double px = point.getX();
    double py = point.getY();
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
   * Return true if the given point is contained inside or on the boundary of
   * the given polygon.
   * 
   * @param point The point to check.
   * @param vertices The polygon to check.
   * @return true if the point is inside or on the boundary, false otherwise.
   *         Developed by Leandro Lopes
   */
  public static boolean isPointInOrOnPolygon(IPoint3d point, List<? extends IPoint3d> vertices) {
    if (isPointInPolygon(point, vertices)) {
      return true;
    }
    IPoint3d pInitial;
    IPoint3d pFinal;
    for (int i = 0; i < vertices.size(); i++) {
      pInitial = vertices.get(i);
      if ((i + 1) != vertices.size()) {
        pFinal = vertices.get(i + 1);
      } else {
        pFinal = vertices.get(0);
      }
      if (isPointOnStraightLine(point, pInitial, pFinal)) {
        return true;
      }
    }
    return false;
  }
  /**
   * Returns True if there is intersection between the straight line defined by
   * pInitialL1 and pFinalL1 and the straight line defined by pInitialL2 and
   * pFinalL2 or False if there isn't intersection. Note1: Applicable to
   * straight lines in the xy plane. Note2: If a line only touches the other
   * there is no intersection and the return is false.
   * 
   * @param pInitialL1 The initial point of the straight line L1
   * @param pFinalL1 The final point of the straight line L1
   * @param pInitialL2 The initial point of the straight line L2
   * @param pFinalL2 The final point of the straight line L2
   * @return True if there is intersection between the straight line defined by
   *         pInitialL1 and pFinalL1 and the straight line defined by pInitialL2
   *         and pFinalL2 or False if there isn't intersection. Included by
   *         Leandro Lopes - Extracted from "Introducao a Geometria
   *         Computacional" (Luiz Henrique de Figueiredo and Paulo Cezar Pinto
   *         Carvalho)
   */
  public static boolean intersects(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2, IPoint3d pFinalL2) {
    if (isPointOnStraightLine(pInitialL1, pInitialL2, pFinalL2)
        || isPointOnStraightLine(pFinalL1, pInitialL2, pFinalL2)) {
      return false;
    }
    IPoint3d ab = new IPoint3d(pFinalL1.getX() - pInitialL1.getX(), pFinalL1.getY() - pInitialL1.getY(),
        pFinalL1.getZ() - pInitialL1.getZ());
    IPoint3d ac = new IPoint3d(pInitialL2.getX() - pInitialL1.getX(), pInitialL2.getY() - pInitialL1.getY(),
        pInitialL2.getZ() - pInitialL1.getZ());
    IPoint3d ad = new IPoint3d(pFinalL2.getX() - pInitialL1.getX(), pFinalL2.getY() - pInitialL1.getY(),
        pFinalL2.getZ() - pInitialL1.getZ());
    IPoint3d cd = new IPoint3d(pFinalL2.getX() - pInitialL2.getX(), pFinalL2.getY() - pInitialL2.getY(),
        pFinalL2.getZ() - pInitialL2.getZ());
    IPoint3d ca = new IPoint3d(pInitialL1.getX() - pInitialL2.getX(), pInitialL1.getY() - pInitialL2.getY(),
        pInitialL1.getZ() - pInitialL2.getZ());
    IPoint3d cb = new IPoint3d(pFinalL1.getX() - pInitialL2.getX(), pFinalL1.getY() - pInitialL2.getY(),
        pFinalL1.getZ() - pInitialL2.getZ());
    double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();
    double abxad = ab.getX() * ad.getY() - ab.getY() * ad.getX();
    double cdxca = cd.getX() * ca.getY() - cd.getY() * ca.getX();
    double cdxcb = cd.getX() * cb.getY() - cd.getY() * cb.getX();
    if (abxac * abxad < 0 && cdxca * cdxcb < 0) {
      return true;
    }
    return false;
  }
  /**
   * Returns the intersection point between the straight line defined by
   * pInitialL1 and pFinalL1 and the straight line defined by pInitialL2 and
   * pFinalL2 if exists intersection between them. Note: Applicable to straight
   * lines in the xy plane.
   * 
   * @param pInitialL1 The initial point of the straight line L1
   * @param pFinalL1 The final point of the straight line L1
   * @param pInitialL2 The initial point of the straight line L2
   * @param pFinalL2 The final point of the straight line L2
   * @return The intersection point between the straight line defined by
   *         pInitialL1 and pFinalL1 and the straight line defined by pInitialL2
   *         and pFinalL2 if exists intersection between them. Adapted from the
   *         class Segment.
   */
  public static IPoint3d intersection(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2, IPoint3d pFinalL2) {
    if (intersects(pInitialL1, pFinalL1, pInitialL2, pFinalL2)) {
      IPoint3d vectorL1 = new IPoint3d(pFinalL1.getX() - pInitialL1.getX(), pFinalL1.getY() - pInitialL1.getY(),
          pFinalL1.getZ() - pInitialL1.getZ());
      IPoint3d vectorL2 = new IPoint3d(pFinalL2.getX() - pInitialL2.getX(), pFinalL2.getY() - pInitialL2.getY(),
          pFinalL2.getZ() - pInitialL2.getZ());
      IMatrix m = new IMatrix(2, 2);
      m.setElement(0, 0, vectorL1.getX());
      m.setElement(0, 1, -vectorL2.getX());
      m.setElement(1, 0, vectorL1.getY());
      m.setElement(1, 1, -vectorL2.getY());
      
      IVector v = new IVector(2);
      v.setElement(0, pInitialL2.getX() - pInitialL1.getX());
      v.setElement(1, pInitialL2.getY() - pInitialL1.getY());
      IMatrix cho = new IMatrix(2, 2);
      IVector perm = new IVector(2);
      m.lud(cho, perm);
      IVector fac = new IVector(2);
      fac.ludBackSolve(cho, v, perm);
      double x = pInitialL1.getX() + fac.getElement(0) * vectorL1.getX();
      double y = pInitialL1.getY() + fac.getElement(0) * vectorL1.getY();
      IPoint3d iPoint = new IPoint3d(x, y);
      return iPoint;
    } else {
      return null;
    }
  }
  /**
   * Returns the intersection point between the straight line defined by
   * pInitialL1 and pFinalL1 and the straight line defined by pInitialL2 and
   * pFinalL2, including intersection in the extension, if exists intersection
   * between them. Note: Applicable to straight lines in the xy plane.
   * 
   * @param pInitialL1 The initial point of the straight line L1
   * @param pFinalL1 The final point of the straight line L1
   * @param pInitialL2 The initial point of the straight line L2
   * @param pFinalL2 The final point of the straight line L2
   * @return The intersection point between the straight line defined by
   *         pInitialL1 and pFinalL1 and the straight line defined by pInitialL2
   *         and pFinalL2, including intersection in the extension, if exists
   *         intersection between them. Adapted from the class Segment.
   */
  public static IPoint3d intersectionIncludingExtension(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2,
      IPoint3d pFinalL2) {
    IPoint3d vectorL1 = new IPoint3d(pFinalL1.getX() - pInitialL1.getX(), pFinalL1.getY() - pInitialL1.getY(),
        pFinalL1.getZ() - pInitialL1.getZ());
    IPoint3d vectorL2 = new IPoint3d(pFinalL2.getX() - pInitialL2.getX(), pFinalL2.getY() - pInitialL2.getY(),
        pFinalL2.getZ() - pInitialL2.getZ());
    IMatrix m = new IMatrix(2, 2);
    IVector v = new IVector(2);
    m.setElement(0, 0, vectorL1.getX());
    m.setElement(0, 1, -vectorL2.getX());
    m.setElement(1, 0, vectorL1.getY());
    m.setElement(1, 1, -vectorL2.getY());
    if (Math.abs(m.getElement(0, 0) * m.getElement(1, 1) - m.getElement(1, 0) * m.getElement(0, 1)) > 1.0e-6) {
      v.setElement(0, pInitialL2.getX() - pInitialL1.getX());
      v.setElement(1, pInitialL2.getY() - pInitialL1.getY());
      IMatrix cho = new IMatrix(2, 2);
      IVector perm = new IVector(2);
      m.lud(cho, perm);
      IVector fac = new IVector(2);
      fac.ludBackSolve(cho, v, perm);
      double x = pInitialL1.getX() + fac.getElement(0) * vectorL1.getX();
      double y = pInitialL1.getY() + fac.getElement(0) * vectorL1.getY();
      IPoint3d iPoint = new IPoint3d(x, y);
      return iPoint;
    } else {
      return null;
    }
  }
  
  public static boolean isTwoLineParallel(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2, IPoint3d pFinalL2) {
    double x1 = pInitialL1.getX(), x2 = pFinalL1.getX(), x3 = pInitialL2.getX(), x4 = pFinalL2.getX();
    double y1 = pInitialL1.getX(), y2 = pFinalL1.getX(), y3 = pInitialL2.getX(), y4 = pFinalL2.getX();
    
    double d = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);
    if (d == 0) {
      return true;
    }
    
    return false;
  }
  
  /**
   * Returns the intersection point between the straight line defined by pInitialL1 and pFinalL1 and the straight line defined by pInitialL2 and pFinalL2, 
   * including if one of the points is on the other line.
   * Note: Applicable to straight lines in the xy plane.
   * @param pInitialL1 The initial point of the straight line L1
   * @param pFinalL1 The final point of the straight line L1
   * @param pInitialL2 The initial point of the straight line L2
   * @param pFinalL2 The final point of the straight line L2
   * @return The intersection point between the straight line defined by pInitialL1 and pFinalL1 and the straight line defined by pInitialL2 and pFinalL2, 
   */
  public static IPoint3d intersectionOnEdge(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2, IPoint3d pFinalL2) {
    double x1 = pInitialL1.getX(), x2 = pFinalL1.getX(), x3 = pInitialL2.getX(), x4 = pFinalL2.getX();
    double y1 = pInitialL1.getY(), y2 = pFinalL1.getY(), y3 = pInitialL2.getY(), y4 = pFinalL2.getY();
    
    double d = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);
    if (d == 0) {
      return null;
    }
    
//    double xi = ((x3 - x4) * (x1*y2 - y1*x2) - (x1 - x2) * (x3*y4 - y3*x4)) / d;
//    double yi = ((y3 - y4) * (x1*y2 - y1*x2) - (y1 - y2) * (x3*y4 - y3*x4)) / d;
//    
////    if ((xi >= 0.0d) && (xi <= 1.0d) && (yi >= 0.0d) && (yi <= 1.0d)) {
//      return (new IPoint3d(xi, yi));
//    }
//    
//    return null;
    
    double det1And2 = det(x1, y1, x2, y2);
    double det3And4 = det(x3, y3, x4, y4);
    double x1LessX2 = x1 - x2;
    double y1LessY2 = y1 - y2;
    double x3LessX4 = x3 - x4;
    double y3LessY4 = y3 - y4;
    double det1Less2And3Less4 = det(x1LessX2, y1LessY2, x3LessX4, y3LessY4);
    
    double x = (det(det1And2, x1LessX2, det3And4, x3LessX4) /
                det1Less2And3Less4);
    double y = (det(det1And2, y1LessY2, det3And4, y3LessY4) /
                det1Less2And3Less4);
    
    return new IPoint3d(x, y);
  }
  
  protected static double det(double a, double b, double c, double d) {
    return a * d - b * c;
  }
  
  /**
   * Returns the intersection point between the straight line defined by pInitialL1 and pFinalL1 and the straight line defined by pInitialL2 and pFinalL2, 
   * including if one of the points is on the other line.
   * Note: Applicable to straight lines in the xy plane.
   * @param pInitialL1 The initial point of the straight line L1
   * @param pFinalL1 The final point of the straight line L1
   * @param pInitialL2 The initial point of the straight line L2
   * @param pFinalL2 The final point of the straight line L2
   * @return The intersection point between the straight line defined by pInitialL1 and pFinalL1 and the straight line defined by pInitialL2 and pFinalL2, 
   */
  public static boolean intersectionEdge(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2, IPoint3d pFinalL2) {
    double x1 = pInitialL1.getX(), x2 = pFinalL1.getX(), x3 = pInitialL2.getX(), x4 = pFinalL2.getX();
    double y1 = pInitialL1.getY(), y2 = pFinalL1.getY(), y3 = pInitialL2.getY(), y4 = pFinalL2.getY();
    
    double denom = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);
    if (denom == 0.0f) {
      return false;
    }
    
    double xi = ((x3 - x4) * (x1*y2 - y1*x2) - (x1 - x2) * (x3*y4 - y3*x4)) / denom;
    double yi = ((y3 - y4) * (x1*y2 - y1*x2) - (y1 - y2) * (x3*y4 - y3*x4)) / denom;

    return ((xi >= 0.0d) && (xi <= 1.0d) && (yi >= 0.0d) && (yi <= 1.0d));
  }
  
  // Following code are stolen from: http://www.geeksforgeeks.org/check-if-two-given-line-segments-intersect/
  /**
   * Given three colinear points p, q, r, the function checks if point q lies on line segment 'pr'
   * @param p
   * @param q
   * @param r
   * @return boolean
   */
//  public static boolean isOnSegment(IPoint3d p, IPoint3d q, IPoint3d r) {
//      if (q.getX() <= Math.max(p.getX(), r.getX()) && q.getX() >= Math.min(p.getX(), r.getX()) &&
//          q.getY() <= Math.max(p.getY(), r.getY()) && q.getY() >= Math.min(p.getY(), r.getY())) {
//        return true;
//      }
//      return false;
//  }
  
  /**
   * To find orientation of ordered triplet (p, q, r). The function returns following values
   * 0 --> p, q and r are colinear
   * 1 --> Clockwise
   * 2 --> Counterclockwise
   * @param p
   * @param q
   * @param r
   * @return orientation angle
   * Borrowed from https://github.com/genekogan/ofxPointInPolyline/blob/master/src/ofxPointInPolyline.cpp
   */
  public static int orientation(IPoint3d p, IPoint3d q, IPoint3d r) {
//     int val = (int) ((q.getY() - p.getY()) * (r.getX() - q.getX()) - (q.getX() - p.getX()) * (r.getY() - q.getY()));
     double val = Math.signum((q.getX() - p.getX()) * (r.getY() - p.getY()) - (q.getY() - p.getY()) * (r.getX() - p.getX()));
      if (val == 0){
        return 0;  // colinear
      } else if (val > 0) {
        return 1; //clockwise
      } else {
        return 2; //counterclock wise
      }
  }
  
  /**
   * The main function that returns true if line segment 'p1q1' and 'p2q2' intersect.
   * @param p1
   * @param q1
   * @param p2
   * @param q2
   * @return boolean
   */ 
  public static boolean intersects1(IPoint3d p1, IPoint3d q1, IPoint3d p2, IPoint3d q2) {
      // Find the four orientations needed for general and special cases
      int o1 = orientation(p1, q1, p2);
      int o2 = orientation(p1, q1, q2);
      int o3 = orientation(p2, q2, p1);
      int o4 = orientation(p2, q2, q1);
   
      // General case
      if (o1 != o2 && o3 != o4) {
          return true;
      }
   
      // Special Cases
      // p1, q1 and p2 are colinear and p2 lies on segment p1q1
      if (o1 == 0 && isPointOnStraightLine(p2, p1, q1)) {
        return true;
      }
   
      // p1, q1 and q2 are colinear and q2 lies on segment p1q1
      if (o2 == 0 && isPointOnStraightLine(q2, p1, q1)) {
        return true;
      }
   
      // p2, q2 and p1 are colinear and p1 lies on segment p2q2
      if (o3 == 0 && isPointOnStraightLine(p1, p2, q2)) {
        return true;
      }
   
       // p2, q2 and q1 are colinear and q1 lies on segment p2q2
      if (o4 == 0 && isPointOnStraightLine(q1, p2, q2)) {
        return true;
      }
   
      return false; // Doesn't fall in any of the above cases
  }
  
  public static boolean linesIntersect(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2, IPoint3d pFinalL2) {
    double x1 = pInitialL1.getX(), x2 = pFinalL1.getX(), x3 = pInitialL2.getX(), x4 = pFinalL2.getX();
    double y1 = pInitialL1.getY(), y2 = pFinalL1.getY(), y3 = pInitialL2.getY(), y4 = pFinalL2.getY();
        // Return false if either of the lines have zero length
        if (x1 == x2 && y1 == y2 ||
              x3 == x4 && y3 == y4){
           return false;
        }
        // Fastest method, based on Franklin Antonio's "Faster Line Segment Intersection" topic "in Graphics Gems III" book (http://www.graphicsgems.org/)
        double ax = x2-x1;
        double ay = y2-y1;
        double bx = x3-x4;
        double by = y3-y4;
        double cx = x1-x3;
        double cy = y1-y3;

        double alphaNumerator = by*cx - bx*cy;
        double commonDenominator = ay*bx - ax*by;
        if (commonDenominator > 0){
           if (alphaNumerator < 0 || alphaNumerator > commonDenominator){
              return false;
           }
        }else if (commonDenominator < 0){
           if (alphaNumerator > 0 || alphaNumerator < commonDenominator){
              return false;
           }
        }
        double betaNumerator = ax*cy - ay*cx;
        if (commonDenominator > 0){
           if (betaNumerator < 0 || betaNumerator > commonDenominator){
              return false;
           }
        }else if (commonDenominator < 0){
           if (betaNumerator > 0 || betaNumerator < commonDenominator){
              return false;
           }
        }
        if (commonDenominator == 0){
           // This code wasn't in Franklin Antonio's method. It was added by Keith Woodward.
           // The lines are parallel.
           // Check if they're collinear.
           double y3LessY1 = y3-y1;
           double collinearityTestForP3 = x1*(y2-y3) + x2*(y3LessY1) + x3*(y1-y2);   // see http://mathworld.wolfram.com/Collinear.html
           // If p3 is collinear with p1 and p2 then p4 will also be collinear, since p1-p2 is parallel with p3-p4
           if (collinearityTestForP3 == 0){
              // The lines are collinear. Now check if they overlap.
              if (x1 >= x3 && x1 <= x4 || x1 <= x3 && x1 >= x4 ||
                    x2 >= x3 && x2 <= x4 || x2 <= x3 && x2 >= x4 ||
                    x3 >= x1 && x3 <= x2 || x3 <= x1 && x3 >= x2){
                 if (y1 >= y3 && y1 <= y4 || y1 <= y3 && y1 >= y4 ||
                       y2 >= y3 && y2 <= y4 || y2 <= y3 && y2 >= y4 ||
                       y3 >= y1 && y3 <= y2 || y3 <= y1 && y3 >= y2){
                    return true;
                 }
              }
           }
           return false;
        }
        return true;
     }
  
  /**
   * compute the distance from AB to P.
   * @param pointA
   * @param pointB
   * @param pointP
   * @param isSegment
   * @return the distance
   * borrowed from http://www.ahristov.com/tutorial/geometry-games/point-line-distance.html
   */
  public static double PointToLineDistance(IPoint3d pointA, IPoint3d pointB, IPoint3d pointP) {
    double normalLength = Math.sqrt((pointB.getX() - pointA.getX()) * (pointB.getX() - pointA.getX()) + 
        (pointB.getY() - pointA.getY()) * (pointB.getY() - pointA.getY()));
      return Math.abs((pointP.getX()-pointA.getX())*(pointB.getY()-pointA.getY())-(pointP.getY()-pointA.getY())*(pointB.getX()-pointA.getX()))/normalLength;
  }
  
  /**
   * calculate line equation between two points.
   * @param pointA
   * @param pointB
   * @return slope, and b, y-intercept of the line
   */
  public static ArrayList<Double> getLineEquation(IPoint3d pointA, IPoint3d pointB) {
    ArrayList<Double> lineEqParameters = new ArrayList<Double>();
    double slope = (pointB.getY() - pointA.getY()) / (pointB.getX() - pointA.getX());
    double b = pointB.getY() - slope * pointB.getX();
    
    lineEqParameters.add(slope);
    lineEqParameters.add(b);
    return lineEqParameters;
  }
  
  /**
   * check if a point p is on the left side, right side or on the line. It's based on cross product of two vectors.
   * 0: over the line,  1:  left side,   2: right side
   * @param pointA
   * @param pointB
   * @param pointP
   * @return int
   */
  public static int isLeftRightOrOverLine(IPoint3d pointA, IPoint3d pointB, IPoint3d pointP) {
      int ans = 0;
      if(((pointB.getX() - pointA.getX()) * (pointP.getY() - pointA.getY()) - (pointB.getY() - pointA.getY())*(pointP.getX() - pointA.getX())) > 0)
        ans = 1;
      if(((pointB.getX() - pointA.getX()) * (pointP.getY() - pointA.getY()) - (pointB.getY() - pointA.getY())*(pointP.getX() - pointA.getX())) < 0)
        ans = 2;
      if(((pointB.getX() - pointA.getX()) * (pointP.getY() - pointA.getY()) - (pointB.getY() - pointA.getY())*(pointP.getX() - pointA.getX())) == 0)
        ans = 0;
      
    return ans;
  }
  
  /**
   * check if a point p is below, on or above of a line or not.
   * 0: over the line, 1: below the line,  2: above the line
   * @param pointA
   * @param pointB
   * @param pointP
   * @return int
   */
  public static int isBelowOrAboveLine(IPoint3d pointA, IPoint3d pointB, IPoint3d pointP) {
    int isBelow = 0;
    ArrayList<Double> lineEqParameters = getLineEquation(pointA, pointB);
    if(pointP.getY() > (lineEqParameters.get(0) * pointP.getX() + lineEqParameters.get(1)))
      isBelow = 1;
    
    if(pointP.getY() < (lineEqParameters.get(0) * pointP.getX() + lineEqParameters.get(1)))
      isBelow = 2;
    
    if(pointP.getY() == (lineEqParameters.get(0) * pointP.getX() + lineEqParameters.get(1)))
      isBelow = 0;
    
    return isBelow;
  }
  
  /**
   * Returns intersection point of a circle with a line.
   * @param pointA
   * @param pointB
   * @param center circle center
   * @param radius
   * @return IPoint3d intersection
   * @see http://stackoverflow.com/questions/13053061/circle-line-intersection-points
   */
  public static IPoint3d getCircleLineIntersectionPoint(IPoint3d pointA, IPoint3d pointB, IPoint3d center, double radius) {
  double baX = pointB.getX() - pointA.getX();
  double baY = pointB.getY() - pointA.getY();
  double caX = center.getX() - pointA.getX();
  double caY = center.getY() - pointA.getY();

  double a = baX * baX + baY * baY;
  double bBy2 = baX * caX + baY * caY;
  double c = caX * caX + caY * caY - radius * radius;

  double pBy2 = bBy2 / a;
  double q = c / a;

  double disc = pBy2 * pBy2 - q;
  // if disc == 0 ... dealt with later
  double tmpSqrt = Math.sqrt(disc);
  double abScalingFactor1 = -pBy2 + tmpSqrt;
//  double abScalingFactor2 = -pBy2 - tmpSqrt;

  IPoint3d p1 = new IPoint3d(pointA.getX() - baX * abScalingFactor1, pointA.getY()
          - baY * abScalingFactor1);
//  if (disc == 0) { // abScalingFactor1 == abScalingFactor2
      return p1;
//  }
//  IPoint3d p2 = new IPoint3d(pointA.getX() - baX * abScalingFactor2, pointA.getY()
//          - baY * abScalingFactor2);
//  return Arrays.asList(p1, p2);
}
  
} // end of this class
