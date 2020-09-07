/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.geometry.computationalgeometry;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.Rectangle2D;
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
   * @param vertices
   *          The vertices
   * @return sort The vertices list sorted
   */
  public static ArrayList<Vertex> sortBySelectionX(ArrayList<Vertex> vertices) {
    ArrayList<Vertex> sort = new ArrayList<Vertex>();
    /*
     * TODO metodo incorreto. Modifica o objeto original 'vertices' (.remove()) correto seria:
     * ArrayList<Vertex> auxList = new ArrayList<Vertex>(vertices)
     */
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
   * @param vertices
   *          The vertices
   * @return sort The vertices list sorted
   */
  public static ArrayList<Vertex> sortBySelectionY(ArrayList<Vertex> vertices) {
    ArrayList<Vertex> sort = new ArrayList<Vertex>();
    /*
     * TODO metodo modifica o objeto original 'vertices' (.remove()) melhor seria: ArrayList<Vertex>
     * auxList = new ArrayList<Vertex>(vertices)
     */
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
   * @param ov
   *          The reference vertex.
   * @param vertices
   *          The vertices
   * @return sort The vertices list sorted.
   */
  public static ArrayList<Vertex> polarSort(Vertex ov, ArrayList<Vertex> vertices) {
    ArrayList<Vertex> sort = new ArrayList<Vertex>();
    // ArrayList<Vertex> auxList = vertices;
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
   * The method computes the relatives angles formed by three vertices (h and ov are reference
   * vertices and the third vertex is in the ArrayList). The method run through the list computing
   * the relative angle and put them into a HashMap that the key is the vertex and the value is the
   * angle.
   * 
   * @param ov
   *          The reference vertex.
   * @param vertices
   *          The vertices list.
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
   * @param ov
   *          The reference vertex
   * @param map
   *          The map that contains a vertex as key and an angle as value.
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
   * @param arrElements
   *          The array of double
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
   * The method return the relative angle between two vectors passed by parameters.
   * 
   * @param v1
   *          First vector.
   * @param v2
   *          Second vector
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
   * @param vrt1
   *          The first vertex.
   * @param vrt2
   *          The second vertex.
   * @param vrt3
   *          The third vertex.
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
   * @param v1
   *          First vector.
   * @param v2
   *          Second vector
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
   * @param vrt1
   *          The first vertex.
   * @param vrt2
   *          The second vertex.
   * @param vrt3
   *          The third vertex.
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
   * @param vertices
   *          The set of vertices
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
   * @param points
   *          The set of vertices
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
   * @param vertices
   *          the vertices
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
   * @param points
   *          the points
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
   * The method return the result of a cross product between two vector p1p2 and p2p3 composed by
   * three vertices p1, p2 and p3.
   * 
   * @param p1
   *          The vertex p1.
   * @param p2
   *          The vertex p2.
   * @param p3
   *          The vertex p3.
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
   * The method return the result of a cross product between two vector p1p2 and p2p3 composed by
   * three vertices p1, p2 and p3.
   * 
   * @param p1
   *          The vertex p1.
   * @param p2
   *          The vertex p2.
   * @param p3
   *          The vertex p3.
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
   * @param v1
   *          the first vertex.
   * @param v2
   *          the second vertex.
   * @param v3
   *          the third vertex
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
   * @param v1
   *          the first vertex.
   * @param v2
   *          the second vertex.
   * @param v3
   *          the third vertex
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
   * Returns the cross product on the plane formed by the vectors v1v2 and v2v3.
   * 
   * @param v1
   *          The vertex v1.
   * @param v2
   *          The vertex v2.
   * @param v3
   *          The vertex v3.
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
   * @param xp
   *          x coordinates of polygon
   * @param yp
   *          y coordinates of polygon
   * @param x
   *          x coordinate of point
   * @param y
   *          y coordinate of point
   * @return true or false
   */
  public boolean pointInPolygon(double[] xp, double[] yp, double x, double y) {
    int i, j;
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
   * @param p
   *          The point to be analyzed
   * @param shape
   *          The polygon that may contain the point
   * @return A boolean according if the point is in or out of the polygon
   * 
   *         Stolen from http://wwwisg.cs.uni-magdeburg.de/graphik/algdat/dateien/winter/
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
   * @param y
   *          y
   * @param xa
   *          xa
   * @param ya
   *          ya
   * @param xe
   *          xe
   * @param ye
   *          ye
   * @return true or false
   * 
   *         Stolen from http://wwwisg.cs.uni-magdeburg.de/graphik/algdat/dateien/winter/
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
   * @return true if the point is on the straight line, false otherwise. Developed by Leandro Lopes
   */
  public static boolean isPointOnStraightLine(IPoint3d point, IPoint3d pInitial, IPoint3d pFinal) {
    // Checks whether the "pInitial" and "pFinal" form a line.
    if (pFinal.getX() == pInitial.getX() && pFinal.getY() == pInitial.getY() && pFinal.getZ() == pInitial.getZ()) {
      return false;
    } else {
      double[] v1 = { pFinal.getX() - pInitial.getX(), pFinal.getY() - pInitial.getY(),
          pFinal.getZ() - pInitial.getZ() };
      double[] v2 = { point.getX() - pInitial.getX(), point.getY() - pInitial.getY(), point.getZ() - pInitial.getZ() };

      double tolerance = 2.0e-6;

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
   * Return true if the given point is contained inside the boundary of the given polygon.
   *
   * @param point The point to check.
   * @param vertices The polygon to check.
   * @return true if the point is inside the boundary, false otherwise. Adapted from the class
   *         IPoint3d.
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
    double x1, y1;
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
   * Return true if the given point is contained inside or on the boundary of the given polygon.
   * 
   * @param point The point to check.
   * @param vertices The polygon to check.
   * @return true if the point is inside or on the boundary, false otherwise. Developed by Leandro
   *         Lopes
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
   * Return true if the given point is contained inside the boundary. See:
   * http://www.ecse.rpi.edu/Homepages/wrf/Research/Short_Notes/pnpoly.html
   * 
   * @param vertices
   *          The polygon to check.
   * @return true if the point is inside the boundary, false otherwise.
   */
  public static boolean isPointInPolygon(List<IPoint3d> vertices, IPoint3d point) {
    int verticesNum = vertices.size();
    if (verticesNum < 3) {
      return false;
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
   * Return true if the given point is contained inside the boundary. See:
   * http://www.ecse.rpi.edu/Homepages/wrf/Research/Short_Notes/pnpoly.html
   * 
   * @param vertices
   *          The polygon to check.
   * @return true if the point is inside the boundary, false otherwise.
   */
  public static boolean isPointInPolygon(List<Vertex> vertices, Vertex vertex) {
    int verticesNum = vertices.size();
    if (verticesNum < 3) {
      return false;
    }
    double px = vertex.getCoords().getX();
    double py = vertex.getCoords().getY();
    boolean oddNodes = false;
    double x2 = vertices.get(verticesNum - 1).getCoords().getX();
    double y2 = vertices.get(verticesNum - 1).getCoords().getY();
    double x1;
    double y1;
    for (int i = 0; i < verticesNum; x2 = x1, y2 = y1, ++i) {
      x1 = vertices.get(i).getCoords().getX();
      y1 = vertices.get(i).getCoords().getY();
      if (((y1 < py) && (y2 >= py)) || (y1 >= py) && (y2 < py)) {
        if ((py - y1) / (y2 - y1) * (x2 - x1) < (px - x1)) {
          oddNodes = !oddNodes;
        }
      }
    }
    return oddNodes;
  }
  
  // BRUNA BEGIN
  /**
   * Return true if the given point is contained on the boundary of
   * the given polygon.
   * 
   * @param point
   *          The point to check.
   * @param vertices
   *          The polygon to check.
   * @return true if the point on the boundary, false otherwise.
   *         Adapted from *isPointInOrOnPolygon* Developed by Leandro Lopes
   */
  public static boolean isPointOnPolygon(IPoint3d point, List<? extends IPoint3d> vertices) {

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
  // BRUNA END

  /**
   * Returns True if there is intersection between the straight line defined by pInitialL1 and
   * pFinalL1 and the straight line defined by pInitialL2 and pFinalL2 or False if there isn't
   * intersection. Note1: Applicable to straight lines in the xy plane. Note2: If a line only
   * touches the other there is no intersection and the return is false.
   * 
   * @param pInitialL1 The initial point of the straight line L1
   * @param pFinalL1 The final point of the straight line L1
   * @param pInitialL2 The initial point of the straight line L2
   * @param pFinalL2 The final point of the straight line L2
   * @return True if there is intersection between the straight line defined by pInitialL1 and
   *         pFinalL1 and the straight line defined by pInitialL2 and pFinalL2 or False if there
   *         isn't intersection. Included by Leandro Lopes - Extracted from "Introducao a Geometria
   *         Computacional" (Luiz Henrique de Figueiredo and Paulo Cezar Pinto Carvalho)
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
   * Returns the intersection point between the straight line defined by pInitialL1 and pFinalL1 and
   * the straight line defined by pInitialL2 and pFinalL2 if exists intersection between them. Note:
   * Applicable to straight lines in the xy plane.
   * 
   * @param pInitialL1 The initial point of the straight line L1
   * @param pFinalL1 The final point of the straight line L1
   * @param pInitialL2 The initial point of the straight line L2
   * @param pFinalL2 The final point of the straight line L2
   * @return The intersection point between the straight line defined by pInitialL1 and pFinalL1 and
   *         the straight line defined by pInitialL2 and pFinalL2 if exists intersection between
   *         them. Adapted from the class Segment.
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
   * Returns the intersection point between the straight line defined by pInitialL1 and pFinalL1 and
   * the straight line defined by pInitialL2 and pFinalL2, including intersection in the extension,
   * if exists intersection between them. Note: Applicable to straight lines in the xy plane.
   * 
   * @param pInitialL1 The initial point of the straight line L1
   * @param pFinalL1 The final point of the straight line L1
   * @param pInitialL2 The initial point of the straight line L2
   * @param pFinalL2 The final point of the straight line L2
   * @return The intersection point between the straight line defined by pInitialL1 and pFinalL1 and
   *         the straight line defined by pInitialL2 and pFinalL2, including intersection in the
   *         extension, if exists intersection between them. Adapted from the class Segment.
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
  
  /**
   * Returns the intersection point between the straight line defined by a point and an angle
   * and the straight line defined by pInitialL2 and pFinalL2, including intersection in the extension, 
   * if exists intersection between them. Note: Applicable to straight lines in the xy plane.
   * 
   * Adapted from method above, modified by Bruna Caroline
   * 
   * @param pInitialL1
   *          The initial point of the straight line L1
   * @param pFinalL1
   *          The final point of the straight line L1
   * @param pInitialL2
   *          The initial point of the straight line L2
   * @param pFinalL2
   *          The final point of the straight line L2
   * @return The intersection point between the straight line defined by
   *         pInitialL1 and pFinalL1 and the straight line defined by pInitialL2
   *         and pFinalL2, including intersection in the extension, if exists
   *         intersection between them. Adapted from the class Segment.
   */
  public static IPoint3d intersectionIncludingExtension(IPoint3d pInitialL1, double theta, IPoint3d pInitialL2,
      IPoint3d pFinalL2) {
    
    double a = Math.tan(theta);
    double b = pInitialL1.getY() - a * pInitialL1.getX();
    
    // arbitrary point contained on the straight line with equation y = ax + b
    double x2 = 2 * pInitialL1.getX();
    double y2 = a * x2 + b;
    
    IPoint3d pFinalL1 = new IPoint3d(x2, y2, 0);
    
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

  /**
   * Verifies if the line made by the points pInitialL1 and pFinalL1 is part
   * of/belongs to the line made by pInitialL2 e pFinalL2. Note: Applicable to
   * straight lines in the xy plane.
   * 
   * @see https://math.stackexchange.com/questions/1858274/how-to-determine-if-two-lines-are-parallel-almost-parallel
   * 
   * @param pInitialL1
   *          The initial point of the straight line L1
   * @param pFinalL1
   *          The final point of the straight line L1
   * @param pInitialL2
   *          The initial point of the straight line L2
   * @param pFinalL2
   *          The final point of the straight line L2
   * @return True if the line 1 is part of/belongs to line 2 and false if it
   *         doesn't. Developed by Thaianne Oliveira
   */

  public static boolean isSegmentOnStraightLine(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2,
      IPoint3d pFinalL2) {
    boolean isSegmentOnStraightLine = false;
    double tolerance = 2.0E-6;
    if (ComputationalGeometry.isPointOnStraightLine(pInitialL1, pInitialL2, pFinalL2)
        && ComputationalGeometry.isPointOnStraightLine(pFinalL1, pInitialL2, pFinalL2)) {
      isSegmentOnStraightLine = true;
    } else if (ComputationalGeometry.isPointOnStraightLine(pInitialL1, pInitialL2, pFinalL2)) {

      // Verifying if the lines are paralallel/almost paralallel (if they are,
      // their cross product is zero)

      IPoint3d v1 = new IPoint3d(pFinalL1.getX() - pInitialL1.getX(), pFinalL1.getY() - pInitialL1.getY(),
          pFinalL1.getZ() - pInitialL1.getZ());
      IPoint3d v2 = new IPoint3d(pFinalL2.getX() - pInitialL2.getX(), pFinalL2.getY() - pInitialL2.getY(),
          pFinalL2.getZ() - pInitialL2.getZ());
      double v1xv2 = v1.getX() * v2.getY() - v1.getY() * v2.getX();
      if (Math.abs(v1xv2) <= 1.0E-10 && !((Math.abs(pInitialL1.getX() - pInitialL2.getX()) <= tolerance
          && Math.abs(pInitialL1.getY() - pInitialL2.getY()) <= tolerance
          && Math.abs(pInitialL1.getZ() - pInitialL2.getZ()) <= tolerance)
          || (Math.abs(pInitialL1.getX() - pFinalL2.getX()) <= tolerance
              && Math.abs(pInitialL1.getY() - pFinalL2.getY()) <= tolerance
              && Math.abs(pInitialL1.getZ() - pFinalL2.getZ()) <= tolerance))) {
        isSegmentOnStraightLine = true;
      }
    } else if (ComputationalGeometry.isPointOnStraightLine(pFinalL1, pInitialL2, pFinalL2)) {

      // Verifying if the lines are paralallel/almost paralallel (if they are,
      // their cross product is zero)

      IPoint3d v1 = new IPoint3d(pFinalL1.getX() - pInitialL1.getX(), pFinalL1.getY() - pInitialL1.getY(),
          pFinalL1.getZ() - pInitialL1.getZ());
      IPoint3d v2 = new IPoint3d(pFinalL2.getX() - pInitialL2.getX(), pFinalL2.getY() - pInitialL2.getY(),
          pFinalL2.getZ() - pInitialL2.getZ());
      double v1xv2 = v1.getX() * v2.getY() - v1.getY() * v2.getX();
      if (Math.abs(v1xv2) <= 1.0E-10 && !((Math.abs(pFinalL1.getX() - pInitialL2.getX()) <= tolerance
          && Math.abs(pFinalL1.getY() - pInitialL2.getY()) <= tolerance
          && Math.abs(pFinalL1.getZ() - pInitialL2.getZ()) <= tolerance)
          || (Math.abs(pFinalL1.getX() - pFinalL2.getX()) <= tolerance
              && Math.abs(pFinalL1.getY() - pFinalL2.getY()) <= tolerance
              && Math.abs(pFinalL1.getZ() - pFinalL2.getZ()) <= tolerance))) {
        isSegmentOnStraightLine = true;
      }

    }
    return isSegmentOnStraightLine;

  }

  /**
   * Verifies if two lines are parallel
   * 
   * @param pInitialL1
   *          initial point of line 1
   * @param pFinalL1
   *          final point of line 1
   * @param pInitialL2
   *          initial point of line 2
   * @param pFinalL2
   *          final point of line 2
   * @return true if the lines are parallel and false if they're not. Developed
   *         by Malekan (as the following two methods).
   */

  public static boolean areTwoLineParallel(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2,
      IPoint3d pFinalL2) {
    double x1 = pInitialL1.getX(), x2 = pFinalL1.getX(), x3 = pInitialL2.getX(), x4 = pFinalL2.getX();
    double y1 = pInitialL1.getX(), y2 = pFinalL1.getX(), y3 = pInitialL2.getX(), y4 = pFinalL2.getX();

    double d = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);
    if (d == 0) {
      return true;
    }

    return false;
  }

  /**
   * compute the distance from AB to P.
   * 
   * @param pointA
   * @param pointB
   * @param pointP
   * @param isSegment
   * @return the distance borrowed from
   *         http://www.ahristov.com/tutorial/geometry-games/point-line-distance.html
   */
  public static double pointToLineDistance(IPoint3d pointA, IPoint3d pointB, IPoint3d pointP) {
    double normalLength = Math.sqrt((pointB.getX() - pointA.getX()) * (pointB.getX() - pointA.getX())
        + (pointB.getY() - pointA.getY()) * (pointB.getY() - pointA.getY()));
    return Math.abs((pointP.getX() - pointA.getX()) * (pointB.getY() - pointA.getY())
        - (pointP.getY() - pointA.getY()) * (pointB.getX() - pointA.getX())) / normalLength;
  }
  
  /** Returns TRUE if a point is above a reference line or FALSE otherwise,
   * considering a two dimensional space. Adapted from class IPoint3d.
   * @param p Point to be checked
   * @param ref Reference line
   * @return true or false
   * 
   * @author Bruna Caroline
   */
  public static boolean isPointLeft(IPoint3d p, IPoint3d firstPLine, IPoint3d secondPLine) {
    double calc = ((secondPLine.getX() - firstPLine.getX()) * (p.getY() - firstPLine.getY())
        - (p.getX() - firstPLine.getX()) * (secondPLine.getY() - firstPLine.getY()));
    if (calc < 0) {
      return true;
    }   
    return false;
  }
  
  /** Returns the area of a convex polygon. 
   * @param vertexList List of vertices ordered in a clock-wise or anti clock-wise
   * manner
   * @param n Number of edges
   * @return Polygon area
   */
  public static double getPolygonArea(List<? extends IPoint3d> vertexList, int n) {
    double areaAux = 0.0;
    double [] coordsX = new double[vertexList.size()];
    double [] coordsY = new double[vertexList.size()];
    
    for (int i=0; i<vertexList.size(); i++) {
      coordsX[i] = vertexList.get(i).getX();
      coordsY[i] = vertexList.get(i).getY();
    }
    
    int j = n-1;
    for(int k=0; k<n; k++) {
      areaAux += (coordsX[j] + coordsX[k]) * (coordsY[j] - coordsY[k]);
      j = k;
    }
    double area = Math.abs(areaAux/2);
    
    return area;
  }

  /**
   * Returns the orthogonal projection of a point on a line.
   * 
   * @author Humberto Monteiro
   * 
   * @param linePoint1 First point of the line.
   * @param linePoint2 Second point of the line.
   * @param externalPoint The external point which one would project on the line.
   * @return The projection of the external point on the line.
   */
  public static IPoint3d getProjectionPoint(IPoint3d linePoint1, IPoint3d linePoint2, IPoint3d externalPoint) {
    IVector p1 = new IVector(linePoint1);
    IVector p2 = new IVector(linePoint2);
    IVector p3 = new IVector(externalPoint);

    IVector p1p2 = p2.sub2(p1);
    IVector p1p3 = p3.sub2(p1);

    double dot1 = p1p2.dot(p1p3);
    double dot2 = p1p2.dot(p1p2);
    IVector proj = p1p2.scale2(dot1 / dot2);

    IVector p4 = p1.add2(proj);

    IPoint3d pp = new IPoint3d(p4);

    return pp;
  }

  /**
   * Checks whether a circle (represented by its center and radius) is completely inside a polygon.
   * The distances between the circle and the polygon edges are limited by a factor which sets some
   * minimal distance within those geometric entities.
   * 
   * @author Humberto Monteiro
   * 
   * @param center The circle center.
   * @param radius The circle radio.
   * @param polygon List of boundary edges of the polygon.
   * @param minDistLimiter Factor which acts as a limiter of minimum distance.
   * @return <code>true</code> if the circle is completely inside or <code>false</code> otherwise.
   */
  public static boolean checkCircleInsidePolygon(IPoint3d center, double radius, ArrayList<Edge> polygon,
      double minDistLimiter) {
    boolean isInside = false;
    // If the center is inside the polygon, perform other checks
    if (isPointInPolygonByRayCast(polygon, center)) {
      for (int i = 0; i < polygon.size(); i++) {
        Edge boundaryEdge = polygon.get(i);
        IPoint3d linePoint1 = boundaryEdge.getVStart().getCoords();
        IPoint3d linePoint2 = boundaryEdge.getVEnd().getCoords();
        IPoint3d projectionPoint = getProjectionPoint(linePoint1, linePoint2, center);
        double distance = center.distance(projectionPoint);
        if (distance > (1 + minDistLimiter) * radius) {
          isInside = true;
        } else {
          isInside = false;
          break;
        }
      }
    }
    return isInside;
  }

  /**
   * Checks whether a circle (2) (represented by its center and radius) overlaps another circle (1).
   * The distance between the two circles is limited by a factor which sets some minimal distance
   * within them.
   * 
   * @author Humberto Monteiro
   * 
   * @param center1 The first circle center.
   * @param radius1 The first circle radius.
   * @param center2 The second circle center.
   * @param radius2 The second circle radius.
   * @param minDistLimiter Factor which acts as a limiter of minimum distance between the two
   *        circles.
   * @return <code>true</code> if they overlap or <code>false</code> otherwise.
   */
  public static boolean checkCircleOverlapCircle(IPoint3d center1, double radius1, IPoint3d center2, double radius2,
      double minDistLimiter) {
    boolean overlap = false;
    double distance = center1.distance(center2);
    // double minRadius = Math.min(radius1, radius2);
    // double maxRadius = Math.max(radius1, radius2);
    // if (distance <= maxRadius + (1 + minDistLimiter) * minRadius) {
    // overlap = true;
    // }
    if (distance <= radius1 + (1 + minDistLimiter) * radius2) {
      overlap = true;
    }
    return overlap;
  }

  /**
   * Returns the AABB (axis aligned bounding box) of a polygon, i.e., the minimum and maximum X and
   * Y coordinates of the polygon. 2D Only (XY).
   * 
   * <p>(Sorts the vertices by X and Y coords. and returns the extremes of the list)
   * 
   * @author Humberto Monteiro
   * 
   * @param polygon List containing the boundary vertices of a polygon.
   * @return List containing the extremum coords (Xmin, Xmax, Ymin, Ymax) of the boundary.
   */
  public static double[] getAxisAlignedBoundingBox(ArrayList<Vertex> polygon) {

    // Creating two auxiliary list because sorting methods modify the original object
    // TODO 'fix' the sorting methods
    ArrayList<Vertex> auxX = new ArrayList<Vertex>(polygon);
    ArrayList<Vertex> auxY = new ArrayList<Vertex>(polygon);

    // Sort by X
    ArrayList<Vertex> sortedBoundaryByX = sortBySelectionX(auxX);

    // Sort by Y
    ArrayList<Vertex> sortedBoundaryByY = sortBySelectionY(auxY);

    // Min. and max. X coord.
    double minX = sortedBoundaryByX.get(0).getCoords().toVector().getElement(0);
    double maxX = sortedBoundaryByX.get(sortedBoundaryByX.size() - 1).getCoords().toVector().getElement(0);

    // Min. and max. Y coord.
    double minY = sortedBoundaryByY.get(0).getCoords().toVector().getElement(1);
    double maxY = sortedBoundaryByY.get(sortedBoundaryByY.size() - 1).getCoords().toVector().getElement(1);

    // List containing the extreme coordinates
    double[] extremeVertices = { minX, maxX, minY, maxY };

    return extremeVertices;
  }

  /**
   * Tests if the line segment from (initialPoint1) to (finalPoint1) intersects the line segment
   * from (initialPoint2) to (finalPoint2). 2D Only (XY).
   * 
   * <p>ADAPTED FROM: Achin Kumar
   * 
   * <p>http://vinsol.com/blog/2016/08/04/ray-casting-algorithm/
   * 
   * <p>https://github.com/Infernus666/RayCast-android
   * 
   * @author Humberto Monteiro
   * 
   * @param initialPoint1 the coordinates of the beginning of the first specified line segment
   * @param finalPoint1 the coordinates of the end of the first specified line segment
   * @param initialPoint2 the coordinates of the beginning of the second specified line segment
   * @param finalPoint2 the coordinates of the end of the second specified line segment
   * @return <code>true</code> if the first specified line segment and the second specified line
   *         segment intersect each other; <code>false</code> otherwise.
   */
  public static boolean intersects2(IPoint3d initialPoint1, IPoint3d finalPoint1, IPoint3d initialPoint2,
      IPoint3d finalPoint2) {

    // Checking where each colinear point lies with respect to the other line
    int checkLine1AndInitPoint2 = getRelativePosition(initialPoint1, finalPoint1, initialPoint2);
    int checkLine1AndFinalPoint2 = getRelativePosition(initialPoint1, finalPoint1, finalPoint2);
    int checkLine2AndInitPoint1 = getRelativePosition(initialPoint2, finalPoint2, initialPoint1);
    int checkLine2AndFinalPoint1 = getRelativePosition(initialPoint2, finalPoint2, finalPoint1);

    /*
     * If the relative position indicators of two colinear points have different signs (i.e. the
     * initial point and the final point are on different sides of the other line); then its line
     * crosses the other one
     */
    boolean intersect = ((checkLine1AndInitPoint2 * checkLine1AndFinalPoint2) <= 0)
        && ((checkLine2AndInitPoint1 * checkLine2AndFinalPoint1 <= 0));

    return intersect;
  }

  /**
   * Returns an indicator of where the specified point (PX,PY) lies with respect to the line segment
   * from (X1,Y1) to (X2,Y2). The return value can be either 1, -1, or 0 and indicates in which
   * direction the specified line must pivot around its first endpoint, (X1,Y1), in order to point
   * at the specified point (PX,PY). 2D Only.
   * 
   * <p>A return value of 1 indicates that the line segment must turn in the direction that takes
   * the positive X axis towards the negative Y axis. In the default coordinate system used by Java
   * 2D, this direction is counterclockwise.
   * 
   * <p>A return value of -1 indicates that the line segment must turn in the direction that takes
   * the positive X axis towards the positive Y axis. In the default coordinate system, this
   * direction is clockwise.
   *
   * <p>A return value of 0 indicates that the point lies exactly on the line segment. Note that an
   * indicator value of 0 is rare and not useful for determining colinearity because of floating
   * point rounding issues.
   *
   * <p>If the point is colinear with the line segment, but not between the endpoints, then the
   * value will be -1 if the point lies "beyond (X1,Y1)" or 1 if the point lies "beyond (X2,Y2)".
   * 
   * <p>ADAPTED FROM: Achin Kumar
   * 
   * <p>http://vinsol.com/blog/2016/08/04/ray-casting-algorithm/
   * 
   * <p>https://github.com/Infernus666/RayCast-android
   * 
   * @author Humberto Monteiro
   * 
   * @param linePoint1 the coordinates of the beginning of the specified line segment
   * @param linePoint2 the coordinates of the end of the specified line segment
   * @param point the coordinates of the specified point to be compared with the specified line
   *        segment
   * @return an integer that indicates the position of the third specified coordinates with respect
   *         to the line segment formed by the first two specified coordinates.
   */
  public static int getRelativePosition(IPoint3d linePoint1, IPoint3d linePoint2, IPoint3d point) {
    double x1 = linePoint1.getX();
    double y1 = linePoint1.getY();
    double x2 = linePoint2.getX() - x1;
    double y2 = linePoint2.getY() - y1;
    double px = point.getX() - x1;
    double py = point.getY() - y1;

    double check = px * y2 - py * x2;

    if (check == 0.0) {
      /*
       * The point is colinear, classify based on which side of the segment the point falls on. We
       * can calculate a relative value using the projection of PX,PY onto the segment - a negative
       * value indicates the point projects outside of the segment in the direction of the
       * particular endpoint used as the origin for the projection.
       */
      check = px * x2 + py * y2;
      if (check > 0.0) {
        /*
         * Reverse the projection to be relative to the original X2,Y2 X2 and Y2 are simply negated.
         * PX and PY need to have (X2 - X1) or (Y2 - Y1) subtracted from them (based on the original
         * values) Since we really want to get a positive answer when the point is "beyond (X2,Y2)",
         * then we want to calculate the inverse anyway - thus we leave X2 & Y2 negated.
         */
        px -= x2;
        py -= y2;
        check = px * x2 + py * y2;
        if (check < 0.0) {
          check = 0.0;
        }
      }
    }
    return (check < 0) ? -1 : ((check > 0) ? 1 : 0);
  }

  /**
   * Assuming that the passed edges form a closed polygon, this method tells whether the given point
   * lies inside or outside the polygon using the Ray Casting Method. 2D only (XY).
   * 
   * <p>ADAPTED FROM: Achin Kumar
   * 
   * <p>http://vinsol.com/blog/2016/08/04/ray-casting-algorithm/
   * 
   * <p>https://github.com/Infernus666/RayCast-android
   * 
   * @author Humberto Monteiro
   *
   * @param polygon List with the polygon edges.
   * @param point The point which one would like to check
   * @return <code>true</code> if the point is inside the polygon. <code>false</code> otherwise.
   */
  public static boolean isPointInPolygonByRayCast(ArrayList<Edge> polygon, IPoint3d point) {

    // Shooting a horizontal ray from the given point to +infinity
    IPoint3d pointInInfinity = new IPoint3d(Double.MAX_VALUE, point.getY());
    int intersectionCount = 0;

    // Picking an edge and checking the intersection between the ray and the edge.
    for (Edge edge : polygon) {
      IPoint3d initialPoint1 = edge.getVStart().getCoords();
      IPoint3d finalPoint1 = edge.getVEnd().getCoords();

      if (intersects2(initialPoint1, finalPoint1, point, pointInInfinity)) {
        intersectionCount++;
      }
    }

    // System.out.println("Intersections: " + intersectionCount);

    /*
     * If intersectionCount is even the point is outside the polygon; if it is odd, the point lies
     * inside the polygon.
     */
    return (intersectionCount % 2 != 0);
  }

  /**
   * Assuming that the passed edges form a closed polygon, this method tells whether the given point
   * lies inside or outside the polygon using the Ray Casting Method. 2D only (XY).
   * 
   * <p>ADAPTED FROM: Achin Kumar
   * 
   * <p>http://vinsol.com/blog/2016/08/04/ray-casting-algorithm/
   * 
   * <p>https://github.com/Infernus666/RayCast-android
   * 
   * @author Humberto Monteiro
   *
   * @param polygon List with the polygon vertices in IPoint3d.
   * @param point The point which one would like to check
   * @return <code>true</code> if the point is inside the polygon. <code>false</code> otherwise.
   */
  public static boolean isPointInPolygonByRayCast2(ArrayList<IPoint3d> polygon, IPoint3d point) {

    // Shooting a horizontal ray from the given point to +infinity
    IPoint3d pointInInfinity = new IPoint3d(Double.MAX_VALUE, point.getY());
    int intersectionCount = 0;

    // Picking an edge and checking the intersection between the ray and the edge.
    for (int i = 0; i < polygon.size(); i++) {
      int nextIndex = i + 1;
      IPoint3d initialPoint1 = polygon.get(i);
      IPoint3d finalPoint1 = polygon.get((nextIndex % polygon.size()));

      if (intersects2(initialPoint1, finalPoint1, point, pointInInfinity)) {
        intersectionCount++;
      }
    }

    // System.out.println("Intersections: " + intersectionCount);

    /*
     * If intersectionCount is even the point is outside the polygon; if it is odd, the point lies
     * inside the polygon.
     */
    return (intersectionCount % 2 != 0);
  }

  // TODO CHANGE isPointInPolygonByRayCast with the fail treatment
  // TODO PUT isPointInPolygonByRayCast in isPointInOrOnPolygonByRayCast
  /**
   * Assuming that the passed edges form a closed polygon, this method tells whether the given point
   * lies inside the polygon, outside the polygon or on a polygon edge using the Ray Casting Method
   * and a "Point on a line" method. 2D only (XY).
   * 
   * @see #isPointInPolygonByRayCast(ArrayList, IPoint3d)
   * @see #isPointOnStraightLine(IPoint3d, IPoint3d, IPoint3d)
   * 
   * @author Humberto Monteiro
   *
   * @param polygon List with the polygon edges.
   * @param point The point which one would like to check.
   * @return <code>true</code> if the point is in or on the polygon. <code>false</code> otherwise.
   */
  public static boolean isPointInOrOnPolygonByRayCast(ArrayList<Edge> polygon, IPoint3d point) {

    // Checking if point is on an edge of the polygon
    for (Edge edge : polygon) {
      IPoint3d initialPoint1 = edge.getVStart().getCoords();
      IPoint3d finalPoint1 = edge.getVEnd().getCoords();
      // boolean isOn = isPointOnStraightLine(point, initialPoint1, finalPoint1);
      if (isPointOnStraightLine(point, initialPoint1, finalPoint1)) {
        return true;
      }
    }

    // TODO CHANGE THIS PART (CALL isPointInPolygonByRayCast)

    // Shooting a horizontal ray from the given point to +infinity
    IPoint3d pointInInfinity = new IPoint3d(Double.MAX_VALUE, point.getY());
    int intersectionCount = 0;

    // Picking an edge and checking the intersection between the ray and the edge.
    for (Edge edge : polygon) {
      IPoint3d initialPoint1 = edge.getVStart().getCoords();
      IPoint3d finalPoint1 = edge.getVEnd().getCoords();

      /*
       * If Ycoord. of 'point' is the same of some 'polygon' vertex Ycoord., the method potentially
       * fails. So 'point' is slightly moved (on y) to perform the check.
       */
      IPoint3d newPoint = new IPoint3d(point);
      if (point.getY() == initialPoint1.getY() || point.getY() == finalPoint1.getY()) {
        double delta = 1.0e-6;
        newPoint.setY(point.getY() - delta);
      }

      // Checking the intersection between the ray and the edge
      if (intersects2(initialPoint1, finalPoint1, newPoint, pointInInfinity)) {
        intersectionCount++;
      }
    }

    // System.out.println("Intersections: " + intersectionCount);

    /*
     * If intersectionCount is even (including 0) the point is outside the polygon; if it is odd,
     * the point lies inside the polygon.
     */
    return (intersectionCount % 2 != 0);
  }

  /**
   * Assuming that the passed edges form a closed polygon, this method tells whether the given point
   * lies inside the polygon, outside the polygon or on a polygon edge using the Ray Casting Method
   * and a "Point on a line" method. 2D only (XY).
   * 
   * @see #isPointInPolygonByRayCast2(ArrayList, IPoint3d)
   * @see #isPointOnStraightLine(IPoint3d, IPoint3d, IPoint3d)
   * 
   * @author Humberto Monteiro
   *
   * @param polygon List with the polygon vertices in IPoint3d.
   * @param point The point which one would like to check
   * @return <code>true</code> if the point is in or on the polygon. <code>false</code> otherwise.
   */
  public static boolean isPointInOrOnPolygonByRayCast2(ArrayList<IPoint3d> polygon, IPoint3d point) {

    // Checking if point is on an edge of the polygon
    for (int i = 0; i < polygon.size(); i++) {
      int nextIndex = i + 1;
      IPoint3d initialPoint1 = polygon.get(i);
      IPoint3d finalPoint1 = polygon.get((nextIndex % polygon.size()));
      // boolean isOn = isPointOnStraightLine(point, initialPoint1, finalPoint1);
      if (isPointOnStraightLine(point, initialPoint1, finalPoint1)) {
        return true;
      }
    }

    // TODO CHANGE THIS PART (CALL isPointInPolygonByRayCast)

    // Shooting a horizontal ray from the given point to +infinity
    IPoint3d pointInInfinity = new IPoint3d(Double.MAX_VALUE, point.getY());
    int intersectionCount = 0;

    // Picking an edge and checking the intersection between the ray and the edge.
    for (int i = 0; i < polygon.size(); i++) {
      int nextIndex = i + 1;
      IPoint3d initialPoint1 = polygon.get(i);
      IPoint3d finalPoint1 = polygon.get((nextIndex % polygon.size()));

      /*
       * If Ycoord. of 'point' is the same of some 'polygon' vertex Ycoord., the method potentially
       * fails. So 'point' is slightly moved (on y) to perform the check.
       */
      IPoint3d newPoint = new IPoint3d(point);
      if (point.getY() == initialPoint1.getY() || point.getY() == finalPoint1.getY()) {
        double delta = 1.0e-6;
        newPoint.setY(point.getY() - delta);
      }

      // Checking the intersection between the ray and the edge
      if (intersects2(initialPoint1, finalPoint1, newPoint, pointInInfinity)) {
        intersectionCount++;
      }
    }

    // System.out.println("Intersections: " + intersectionCount);

    /*
     * If intersectionCount is even (including 0) the point is outside the polygon; if it is odd,
     * the point lies inside the polygon.
     */
    return (intersectionCount % 2 != 0);
  }

  /**
   * Checks whether a given point is inside or on the boundary of a circle or not.
   * 
   * @author Humberto Monteiro
   * 
   * @param point The investigated point.
   * @param center The center of the circle.
   * @param radius The radius of the circle.
   * @return <code>true</code> if the point is inside the circle. <code>false</code> otherwise.
   */
  public static boolean isPointInOrOnCircle(IPoint3d point, IPoint3d center, double radius) {
    boolean isInside = false;
    double distance = point.distance(center);
    if (distance <= radius) {
      isInside = true;
    }
    return isInside;
  }

  /**
   * Checks whether a given point is inside a circle or not.
   * 
   * @author Humberto Monteiro
   * 
   * @param point The investigated point.
   * @param center The center of the circle.
   * @param radius The radius of the circle.
   * @return <code>true</code> if the point is inside the circle. <code>false</code> otherwise.
   */
  public static boolean isPointInCircle(IPoint3d point, IPoint3d center, double radius) {
    boolean isInside = false;
    double distance = point.distance(center);
    if (distance < radius) {
      isInside = true;
    }
    return isInside;
  }

  /**
   * Returns the area of a generic polygon. Will find the area of any polygon, given the coordinates
   * of each vertex. This will work for triangles, regular and irregular polygons, convex or concave
   * polygons. This method will produce the wrong answer for self-intersecting polygons, where one
   * side crosses over another.
   * 
   * <p>(This method is equivalent to IPolygon.getArea()).
   * 
   * <p>ADAPTED FROM: http://www.mathopenref.com/coordpolygonarea.html
   * 
   * @author Humberto Monteiro
   * 
   * @param polygon An ordered list containing the vertices of a polygon.
   * @return The area of this polygon.
   * @see IPolygon
   */
  public static double getPolygonArea(ArrayList<IPoint3d> polygon) {
    int numPoints = polygon.size();
    double cumulativeArea = 0.0;
    for (int i = 0; i < numPoints; i++) {
      int nextIndex = i + 1;
      cumulativeArea += polygon.get(i).getX() * polygon.get(nextIndex % numPoints).getY()
          - polygon.get(nextIndex % numPoints).getX() * polygon.get(i).getY();
    }

    double area = Math.abs(cumulativeArea) / 2.0;

    return area;
  }

  /**
   * Computes the convex hull of a set of points by the Quick Hull method. It finds the smallest
   * convex set containing the input points, or more informally, it finds those 'border' points
   * that, when united, form a convex polygon that includes all other points, with a reasonable
   * expected running time of O(n log n).
   * 
   * <p>ADPATED FROM: Alexander Hrishov
   * 
   * <p>http://www.ahristov.com/tutorial/geometry-games/convex-hull.html
   * 
   * @author Humberto Monteiro
   * 
   * @param inputPoints A set of points.
   * @return A list with the convex hull points in cw order.
   */
  @SuppressWarnings("all")
  public static ArrayList<IPoint3d> quickHull(ArrayList<IPoint3d> inputPoints) {

    /*
     * Anonymous Method-Inner Class Accessory class with some auxiliary methods used to compute the
     * convex hull.
     */
    class QuickHullAccessories {

      private double distance(IPoint3d pointA, IPoint3d pointB, IPoint3d pointC) {
        double deltaX = pointB.getX() - pointA.getX();
        double deltaY = pointB.getY() - pointA.getY();
        double num = deltaX * (pointA.getY() - pointC.getY()) - deltaY * (pointA.getX() - pointC.getX());
        if (num < 0) {
          num = -num;
        }
        return num;
      }

      private void hullSet(IPoint3d pointA, IPoint3d pointB, ArrayList<IPoint3d> set, ArrayList<IPoint3d> hull) {
        int insertPosition = hull.indexOf(pointB);
        if (set.size() == 0) {
          return;
        }
        if (set.size() == 1) {
          IPoint3d pt = set.get(0);
          set.remove(pt);
          hull.add(insertPosition, pt);
          return;
        }
        double dist = Double.MIN_VALUE;
        int furthestPoint = -1;
        for (int i = 0; i < set.size(); i++) {
          IPoint3d pt = set.get(i);
          double distance = distance(pointA, pointB, pt);
          if (distance > dist) {
            dist = distance;
            furthestPoint = i;
          }
        }
        IPoint3d pt = set.get(furthestPoint);
        set.remove(furthestPoint);
        hull.add(insertPosition, pt);

        // Determine who's to the left of AP
        ArrayList<IPoint3d> leftSetAtoP = new ArrayList<IPoint3d>();
        for (int i = 0; i < set.size(); i++) {
          IPoint3d pointM = set.get(i);
          if (pointLocation(pointA, pt, pointM) == 1) {
            leftSetAtoP.add(pointM);
          }
        }

        // Determine who's to the left of PB
        ArrayList<IPoint3d> leftSetPtoB = new ArrayList<IPoint3d>();
        for (int i = 0; i < set.size(); i++) {
          IPoint3d pointM = set.get(i);
          if (pointLocation(pt, pointB, pointM) == 1) {
            leftSetPtoB.add(pointM);
          }
        }
        hullSet(pointA, pt, leftSetAtoP, hull);
        hullSet(pt, pointB, leftSetPtoB, hull);

      }

      private int pointLocation(IPoint3d pointA, IPoint3d pointB, IPoint3d pointP) {
        double cp1 = (pointB.getX() - pointA.getX()) * (pointP.getY() - pointA.getY())
            - (pointB.getY() - pointA.getY()) * (pointP.getX() - pointA.getX());
        return (cp1 > 0) ? 1 : -1;
      }

    } // end QuichHullAccessories

    /*
     * Core of this quickHull method
     */

    ArrayList<IPoint3d> convexHull = new ArrayList<IPoint3d>();
    QuickHullAccessories qha = new QuickHullAccessories();
    // Cloning the inputPoints so the remove() method does not affect the inputed object
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>(inputPoints);

    if (points.size() < 3) {
      return (ArrayList) points.clone();
    }

    // Finding the extreme points
    int minPoint = -1;
    int maxPoint = -1;
    double minX = Integer.MAX_VALUE;
    double maxX = Integer.MIN_VALUE;
    for (int i = 0; i < points.size(); i++) {
      if (points.get(i).getX() < minX) {
        minX = points.get(i).getX();
        minPoint = i;
      }
      if (points.get(i).getX() > maxX) {
        maxX = points.get(i).getX();
        maxPoint = i;
      }
    }

    IPoint3d pointA = points.get(minPoint);
    IPoint3d pointB = points.get(maxPoint);
    convexHull.add(pointA);
    convexHull.add(pointB);
    points.remove(pointA);
    points.remove(pointB);

    ArrayList<IPoint3d> leftSet = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> rightSet = new ArrayList<IPoint3d>();

    for (int i = 0; i < points.size(); i++) {
      IPoint3d pt = points.get(i);
      if (qha.pointLocation(pointA, pointB, pt) == -1) {
        leftSet.add(pt);
      } else {
        rightSet.add(pt);
      }
    }

    qha.hullSet(pointA, pointB, rightSet, convexHull);
    qha.hullSet(pointB, pointA, leftSet, convexHull);

    return convexHull;
  }

  /**
   * This method computes the minimum bounding box (MBB), also known as oriented bounding box (OBB),
   * surrounding a convex hull. This type of box has one of its sides aligned with one of the sides
   * of the hull, at least. 2D only (XY).
   * 
   * <p>ADAPTED FROM: Florian Bruggisser
   * 
   * <p>https://github.com/cansik/LongLiveTheSquare
   * 
   * <p>------------------------------------------------
   * 
   * <p>MIT License
   * 
   * <p>Copyright (c) 2016 Florian Bruggisser
   * 
   * <p>Permission is hereby granted, free of charge, to any person obtaining a copy of this
   * software and associated documentation files (the "Software"), to deal in the Software without
   * restriction, including without limitation the rights to use, copy, modify, merge, publish,
   * distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the
   * Software is furnished to do so, subject to the following conditions: The above copyright notice
   * and this permission notice shall be included in all copies or substantial portions of the
   * Software.
   * 
   * <p>THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
   * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
   * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR
   * ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
   * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
   * SOFTWARE.
   * 
   * @author Humberto Monteiro
   * 
   * @param hullPoints A list containing the points of a convex hull.
   * @return A list containing the corner points of the minimum box (ccw order).
   */
  public static ArrayList<IPoint3d> getMinimumBoundingBox(ArrayList<IPoint3d> hullPoints) {

    /*
     * Anonymous Method-Inner Class Accessory class with some auxiliary methods used to compute the
     * minimum bounding box.
     */
    class MinimunBoundingBoxAccessories {

      public double angleToAxisX(IPoint3d pt1, IPoint3d pt2) {
        double deltaX = pt1.getX() - pt2.getX();
        double deltaY = pt1.getY() - pt2.getY();
        double atan = Math.atan2(deltaY, deltaX);

        return (Math.PI - atan);
      }

      public IPoint3d rotateToAxisX(IPoint3d vec, double angle) {
        double newX = vec.getX() * Math.cos(angle) - vec.getY() * Math.sin(angle);
        double newY = vec.getX() * Math.sin(angle) + vec.getY() * Math.cos(angle);

        return new IPoint3d(newX, newY);
      }
    }

    /*
     * Core of getMinimumBoundingBox method
     */

    ArrayList<IPoint3d> minBoxList = new ArrayList<IPoint3d>();
    Rectangle2D minBox = null;
    double minAngle = 0.0;
    MinimunBoundingBoxAccessories mbba = new MinimunBoundingBoxAccessories();

    // For each edge of the convex hull
    for (int i = 0; i < hullPoints.size(); i++) {
      int nextIndex = i + 1;

      IPoint3d current = hullPoints.get(i);
      IPoint3d next = hullPoints.get(nextIndex % hullPoints.size());

      // min, max points
      double top = Double.MIN_VALUE;
      double bottom = Double.MAX_VALUE;
      double left = Double.MAX_VALUE;
      double right = Double.MIN_VALUE;

      // Get angle of segment to x axis
      double angle = mbba.angleToAxisX(current, next);

      // Rotate every point and get min and max values for each direction
      for (IPoint3d pt : hullPoints) {
        IPoint3d rotatedPoint = mbba.rotateToAxisX(pt, angle);

        top = Math.max(top, rotatedPoint.getY());
        bottom = Math.min(bottom, rotatedPoint.getY());
        left = Math.min(left, rotatedPoint.getX());
        right = Math.max(right, rotatedPoint.getX());
      }

      // Create axis aligned bounding box
      ArrayList<IPoint3d> boxList = new ArrayList<IPoint3d>();
      boxList.add(new IPoint3d(left, bottom));
      boxList.add(new IPoint3d(right, bottom));
      boxList.add(new IPoint3d(right, top));
      boxList.add(new IPoint3d(left, top));
      // to compute, store and compare the area information more easily, using the Rectangle2D
      Rectangle2D box = new Rectangle2D.Double(left, top, top - bottom, right - left);

      if (minBox == null || (minBox.getWidth() * minBox.getHeight()) > (box.getWidth() * box.getHeight())) {
        minBox = box;
        minBoxList = boxList;
        minAngle = angle;
      }
    }

    // Rotate axis aligned box back
    ArrayList<IPoint3d> minimumBoundBox = new ArrayList<IPoint3d>();
    for (IPoint3d pt : minBoxList) {
      IPoint3d newPt = mbba.rotateToAxisX(pt, -minAngle);
      minimumBoundBox.add(newPt);
    }

    return minimumBoundBox;
  }

  /**
   * Returns the closest point to 'inputPoint' on the segment 'linePoint1-to-linePoint2'. 2D only
   * (XY).
   * 
   * <p>ADAPTED FROM:
   * 
   * @author Humberto Monteiro
   * 
   * @param linePoint1 Initial point of the line.
   * @param linePoint2 Final point of the line.
   * @param inputPoint A generic point.
   * @return The closest point to inputPoint which lies on the segment linePoint1-to-linePoint2.
   */
  public static IPoint3d getClosestPointOnSegment(IPoint3d linePoint1, IPoint3d linePoint2, IPoint3d inputPoint) {

    double sx1 = linePoint1.getX();
    double sy1 = linePoint1.getY();
    double sx2 = linePoint2.getX();
    double sy2 = linePoint2.getY();
    double px = inputPoint.getX();
    double py = inputPoint.getY();

    double deltaX = sx2 - sx1;
    double deltaY = sy2 - sy1;

    if ((deltaX == 0) && (deltaY == 0)) {
      throw new IllegalArgumentException("Segment start equals segment end");
    }

    double u = ((px - sx1) * deltaX + (py - sy1) * deltaY) / (deltaX * deltaX + deltaY * deltaY);

    final IPoint3d closestPoint;
    if (u < 0) {
      closestPoint = new IPoint3d(sx1, sy1);
    } else if (u > 1) {
      closestPoint = new IPoint3d(sx2, sy2);
    } else {
      closestPoint = new IPoint3d((sx1 + u * deltaX), (sy1 + u * deltaY));
    }

    return closestPoint;
  }

  /**
   * Checks whether a polygon is inside another one or not. The distance between the two polygons is
   * limited by a tolerance which sets some minimal distance within them.
   * 
   * <p>The method computes the distance from each vertex of a polygon to each side of the enclosing
   * one, and checks if the smaller distance is greater than a minimum distance. This value is equal
   * to (1 + minDistLimiter)*characteristicDimension, where minDistLimiter is a input parameter, and
   * characteristicDimension is taken as a average radius of a circumscribed circle used to generate
   * the polygon.
   * 
   * @author Humberto Monteiro
   * 
   * @param polygon A list of points representing the polygon.
   * @param boundary A set of edges representing the boundary of the other (enclosing) polygon.
   * @param minDistLimiter Factor which acts as a limiter of minimum distance between the two
   *        polygons.
   * @param characteristicDimension The characteristic dimensions of the polygon.
   * @return <code>true</code> if 'polygon' is inside 'boundary' or <code>false</code> otherwise.
   */
  public static boolean checkPolygonInsidePolygon(ArrayList<IPoint3d> polygon, ArrayList<Edge> boundary,
      double minDistLimiter, double characteristicDimension) {

    double tolerance = (1 + minDistLimiter) * characteristicDimension / 2;

    boolean isInside = false;

    pLoop: for (IPoint3d pt : polygon) {
      isInside = false;

      /*
       * First, check if any point of 'polygon' is outside the 'boundary'; if it is, break and
       * return false
       */
      boolean ptInside = isPointInPolygonByRayCast(boundary, pt);

      /*
       * If the point is inside, check the distance between each 'polygon' point and the boundary
       * edges
       */
      double minDistance = Integer.MAX_VALUE;
      if (ptInside) {
        for (Edge edge : boundary) {
          IPoint3d edgePt1 = edge.getVStart().getCoords();
          IPoint3d edgePt2 = edge.getVEnd().getCoords();
          IPoint3d closestPoint = getProjectionPoint(edgePt1, edgePt2, pt);
          double distance = pt.distance(closestPoint);

          if (distance < minDistance) {
            minDistance = distance;
            isInside = true;

            if (minDistance <= tolerance) {
              isInside = false;
              break pLoop;

            } // end if minDistance

          } // end if distance

        } // end for each edge

      } else {
        break;

      } // end if ptInside

    } // end for each pt

    return isInside;
  }

  /**
   * Checks whether two polygons overlap or not. The distance between them is limited by a factor
   * which sets some minimal distance.
   * 
   * <p>The method computes the distance from each vertex of 'polygon2' to each side of 'polygon1',
   * and checks if the smaller distance is greater than a minimum distance. Before this, verifies
   * whether there are no points of one polygon inside the other one. The minimum distance value is
   * equal to (1 + minDistLimiter)*characteristicDimension, where minDistLimiter is a input
   * parameter, and characteristicDimension is taken as a average radius of a circumscribed circle
   * used to generate the polygon.
   * 
   * <p>*NOTE*: TODO TO BE IMPROVED - as stated above, the method do not check the intersection
   * between two edges, but the distance from a vertex to an edge. It would be better to check the
   * intersection, but for the original application of the method, this was not a problem. *
   * 
   * @author Humberto Monteiro
   * 
   * @param poly1 The list of vertices of the first polygon.
   * @param poly2 The list of vertices of the second polygon.
   * @param minDistLimiter Factor which acts as a limiter of minimum distance between the two
   *        polygons.
   * @param minCharactDim The minimum characteristic dimensions within the two polygons.
   * @return <code>true</code> if they overlap or <code>false</code> otherwise.
   */
  public static boolean checkPolygonOverlapPolygon(ArrayList<IPoint3d> poly1, ArrayList<IPoint3d> poly2,
      double minDistLimiter, double minCharactDim) {

    double tolerance = (1 + minDistLimiter) * minCharactDim / 2;

    // Transforming 'poly1' to ArrayList<Edge> to use in the check
    ArrayList<Vertex> polyVert1 = new ArrayList<Vertex>();
    ArrayList<Edge> polyEdges1 = new ArrayList<Edge>();

    // IPoint3d to Vertex
    for (int i = 0; i < poly1.size(); i++) {
      Vertex v = new Vertex(("" + i), poly1.get(i));
      polyVert1.add(i, v);
    }

    // Creating edges
    for (int i = 0; i < polyVert1.size(); i++) {
      int nextIndex = i + 1;
      Vertex current = polyVert1.get(i);
      Vertex next = polyVert1.get((nextIndex % polyVert1.size()));
      Edge e = new Edge(current, next);
      polyEdges1.add(e);
    }

    // Transforming 'poly2' to ArrayList<Edge> to use in the check
    ArrayList<Vertex> polyVert2 = new ArrayList<Vertex>();
    ArrayList<Edge> polyEdges2 = new ArrayList<Edge>();

    // IPoint3d to Vertex
    for (int i = 0; i < poly2.size(); i++) {
      Vertex v = new Vertex(("" + i), poly2.get(i));
      polyVert2.add(i, v);
    }

    // Creating edges
    for (int i = 0; i < polyVert2.size(); i++) {
      int nextIndex = i + 1;
      Vertex current = polyVert2.get(i);
      Vertex next = polyVert2.get((nextIndex % polyVert2.size()));
      Edge e = new Edge(current, next);
      polyEdges2.add(e);
    }

    boolean overlap = true;
    boolean pt1Inside2 = false;

    // Checking if any point of 'poly1' is inside 'poly2'
    // (this was enough for me, as long as the polygons weren't too distorted - HM)
    for (IPoint3d pt1 : poly1) {
      pt1Inside2 = isPointInPolygonByRayCast(polyEdges2, pt1);
      if (pt1Inside2) {
        return pt1Inside2;
      }
    }

    // TODO CHANGE TO EDGE INTERSECTION
    // boolean intersect = false;
    // // Checking if there are intersections between 'poly1' and 'poly2' edges
    // for (int i = 0; i < poly1.size(); i++) {
    // int nextIndex1 = i + 1;
    // IPoint3d curr1 = poly1.get(i);
    // IPoint3d next1 = poly1.get(nextIndex1 % poly1.size());
    // for (int j = 0; j < poly2.size(); j++) {
    // int nextIndex2 = j + 1;
    // IPoint3d curr2 = poly1.get(i);
    // IPoint3d next2 = poly1.get(nextIndex2 % poly2.size());
    // intersect = intersects2(curr1, next1, curr2, next2);
    // if (intersect) {
    // return intersect;
    // }
    // }
    // }

    /*
     * If 'poly1' points aren't inside 'poly2', check whether 'poly2' points are inside 'poly1'. If
     * 'poly2' points aren't inside 'poly1', then check the minimum distance criterion.
     */
    if (!pt1Inside2) {

      p2Loop: for (IPoint3d pt2 : poly2) {
        overlap = true;

        /*
         * First, check if any point of 'poly2' is inside 'poly1'; if so, break and return true
         */
        boolean pt2Inside1 = isPointInPolygonByRayCast(polyEdges1, pt2);

        /*
         * Then, if not, check the distance between each point of 'poly2' and 'poly1' edges
         */
        double minDistance = Integer.MAX_VALUE;
        if (!pt2Inside1) {
          for (Edge edge : polyEdges1) {
            IPoint3d edgeStart = edge.getVStart().getCoords();
            IPoint3d edgeEnd = edge.getVEnd().getCoords();
            IPoint3d closestPoint = getClosestPointOnSegment(edgeStart, edgeEnd, pt2);
            double distance = pt2.distance(closestPoint);

            if (distance < minDistance) {
              minDistance = distance;
              overlap = false;

              if (minDistance <= tolerance) {
                overlap = true;
                break p2Loop;

              } // end if minDistance

            } // end if distance

          } // end for each edge

        } else {
          break;

        } // end if ptInside

      } // end for each pt

    } // end if pt1Inside2

    return overlap;
  }

  public static boolean isTwoLineParallel(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2,
      IPoint3d pFinalL2) {
    double x1 = pInitialL1.getX(), x2 = pFinalL1.getX(), x3 = pInitialL2.getX(), x4 = pFinalL2.getX();
    double y1 = pInitialL1.getX(), y2 = pFinalL1.getX(), y3 = pInitialL2.getX(), y4 = pFinalL2.getX();

    double d = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);
    if (d == 0) {
      return true;
    }

    return false;
  }

  /**
   * compute the distance from AB to P.
   * 
   * @param pointA
   * @param pointB
   * @param pointP
   * @param isSegment
   * @return the distance borrowed from
   *         http://www.ahristov.com/tutorial/geometry-games/point-line-distance.html
   */
  public static double PointToLineDistance(IPoint3d pointA, IPoint3d pointB, IPoint3d pointP) {
    double normalLength = Math.sqrt((pointB.getX() - pointA.getX()) * (pointB.getX() - pointA.getX())
        + (pointB.getY() - pointA.getY()) * (pointB.getY() - pointA.getY()));
    return Math.abs((pointP.getX() - pointA.getX()) * (pointB.getY() - pointA.getY())
        - (pointP.getY() - pointA.getY()) * (pointB.getX() - pointA.getX())) / normalLength;
  }

  /**
   * To find orientation of ordered triplet (p, q, r). The function returns following values 0 -->
   * p, q and r are colinear 1 --> Clockwise 2 --> Counterclockwise
   * 
   * @param p
   * @param q
   * @param r
   * @return orientation angle Borrowed from
   *         https://github.com/genekogan/ofxPointInPolyline/blob/master/src/ofxPointInPolyline.cpp
   */
  public static int orientation(IPoint3d p, IPoint3d q, IPoint3d r) {
    // int val = (int) ((q.getY() - p.getY()) * (r.getX() - q.getX()) - (q.getX() - p.getX()) *
    // (r.getY() - q.getY()));
    double val = Math
        .signum((q.getX() - p.getX()) * (r.getY() - p.getY()) - (q.getY() - p.getY()) * (r.getX() - p.getX()));
    if (val == 0) {
      return 0; // colinear
    } else if (val > 0) {
      return 1; // clockwise
    } else {
      return 2; // counterclock wise
    }
  }

  /**
   * intersec2d.
   * @param pInitialL1 pInitialL1
   * @param pFinalL1 pFinalL1
   * @param pInitialL2 pInitialL2
   * @param pFinalL2 pFinalL2
   * @return IPoint3d
   */
  public static IPoint3d intersec2d(IPoint3d pInitialL1, IPoint3d pFinalL1, IPoint3d pInitialL2, IPoint3d pFinalL2) {
    if (intersects(pInitialL1, pFinalL1, pInitialL2, pFinalL2)) {

      double x1i = pInitialL1.getX();
      double y1i = pInitialL1.getY();
      double x1f = pFinalL1.getX();
      double y1f = pFinalL1.getY();
      double x2i = pInitialL2.getX();
      double y2i = pInitialL2.getY();
      double x2f = pFinalL2.getX();
      double y2f = pFinalL2.getY();

      double a1 = (y1f - y1i) / (x1f - x1i);
      double b1 = (x1f * y1i - x1i * y1f) / (x1f - x1i);
      double a2 = (y2f - y2i) / (x2f - x2i);
      double b2 = (x2f * y2i - x2i * y2f) / (x2f - x2i);

      double x = (b2 - b1) / (a1 - a2);
      double y = (a1 * x) + b1;

      IPoint3d iPoint = new IPoint3d(x, y);

      return iPoint;
    } else {
      return null;
    }

  }  
  
  /**
   * Returns the area of a polygon.
   * @param points list of vertices of a polygon
   * @return area 
   */
  public static double polygonArea(ArrayList<IPoint3d> points) {
    points.add(points.get(0));
    double sum = 0.0;
    for (int i = 0; i < points.size() - 1; ++i) {
      sum += (points.get(i).getX() * points.get(i + 1).getY()) - (points.get(i + 1).getX() * points.get(i).getY());
    }
    double area = Math.abs(sum / 2);
    return area;
  }
  
} // end of this class