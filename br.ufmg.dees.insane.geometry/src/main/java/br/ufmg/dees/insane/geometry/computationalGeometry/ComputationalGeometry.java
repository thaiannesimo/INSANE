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
package br.ufmg.dees.insane.geometry.computationalGeometry;

import java.awt.Point;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertice;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class for computational geometry.
 * @author Samuel Silva Penna
 * @since 17/10/2006
 */
public final class ComputationalGeometry {

	/**
	 * The method sort by coordinate x the set of vertices passed as parameters.
	 * @param vertices The vertices
	 * @return sort The vertices list sorted
	 */
	public static ArrayList<Vertice> sortBySelectionX(ArrayList<Vertice> vertices) {
		ArrayList<Vertice> sort = new ArrayList<Vertice>();
		ArrayList<Vertice> auxList = vertices;
		Vertice v = vertices.get(0);
		Iterator<Vertice> it = vertices.iterator();
		while (it.hasNext()) {
			v = it.next();
			Iterator<Vertice> itInt = auxList.iterator();
			while (itInt.hasNext()) {
				Vertice cur = itInt.next();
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
	 * @param vertices The vertices
	 * @return sort The vertices list sorted
	 */
	public static ArrayList<Vertice> sortBySelectionY(ArrayList<Vertice> vertices) {
		ArrayList<Vertice> sort = new ArrayList<Vertice>();
		ArrayList<Vertice> auxList = vertices;
		Vertice v = vertices.get(0);
		Iterator<Vertice> it = vertices.iterator();
		while (it.hasNext()) {
			v = it.next();
			Iterator<Vertice> itInt = auxList.iterator();
			while (itInt.hasNext()) {
				Vertice cur = itInt.next();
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
	 * @param ov The reference vertex.
	 * @param vertices The vertices
	 * @return sort The vertices list sorted.
	 */
	public static ArrayList<Vertice> polarSort(Vertice ov, ArrayList<Vertice> vertices) {
		ArrayList<Vertice> sort = new ArrayList<Vertice>();
		// ArrayList<Vertex> auxList = vertices;
		Iterator<Vertice> it = vertices.iterator();
		while (it.hasNext()) {
			if (vertices.size() != 1) {
				Vertice v = ComputationalGeometry.getMinAngle(ov, ComputationalGeometry.relativeAngles(ov, vertices));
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
	 * The method computes the relatives angles formed by three vertices (h and ov are reference vertices and the third vertex is in the ArrayList). The method run through the list computing the relative angle and put them into a HashMap that the key is the vertex and the value is the angle.
	 * @param ov The reference vertex.
	 * @param vertices The vertices list.
	 * @return A hash map that contains the vertices and the relative angle
	 */
	public static HashMap<Vertice, Double> relativeAngles(Vertice ov, ArrayList<Vertice> vertices) {
		HashMap<Vertice, Double> relativeAngles = new HashMap<Vertice, Double>();
		Vertice h = new Vertice("H", new IPoint3d(ov.getCoords().getX() + 1, ov.getCoords().getY()));
		for (int i = 0; i < vertices.size(); i++) {
			if (!ov.equals(vertices.get(i))) {
				Vertice v = vertices.get(i);
				relativeAngles.put(vertices.get(i), angle(h, ov, v));
			}
		}
		return relativeAngles;
	}

	/**
	 * The method return the vertex associated with the min angle.
	 * @param ov The reference vertex
	 * @param map The map that contains a vertex as key and an angle as value.
	 * @return The vertex associated with the min angle.
	 */
	public static Vertice getMinAngle(Vertice ov, HashMap<Vertice, Double> map) {
		Vertice v = new Vertice();

		double angleCur = map.get(map.keySet().toArray()[0]);
		Vertice vCur = (Vertice) map.keySet().toArray()[0];
		for (int i = 0; i < map.size(); i++) {
			if (vCur != (Vertice) map.keySet().toArray()[i]) {
				if (angleCur > map.get(map.keySet().toArray()[i])) {
					angleCur = map.get(map.keySet().toArray()[i]);
					vCur = (Vertice) map.keySet().toArray()[i];
				} else if (angleCur == map.get(map.keySet().toArray()[i])) {
					if (ov.getCoords().distanceSquared(vCur.getCoords()) > ov.getCoords().distanceSquared(((Vertice) map.keySet().toArray()[i]).getCoords())) {
						continue;
					} else {
						angleCur = map.get(map.keySet().toArray()[i]);
						vCur = (Vertice) map.keySet().toArray()[i];
					}
				}
			}
		}
		v = vCur;
		return v;
	}

	/**
	 * The method sort an array of double by insertion.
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
	 * The method return the relative angle between two vectors passed by parameters.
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
	 * The method return the formed by three vertices.
	 * @param vrt1 The first vertex.
	 * @param vrt2 The second vertex.
	 * @param vrt3 The third vertex.
	 * @return The angle in degrees.
	 */
	public static double angle(Vertice vrt1, Vertice vrt2, Vertice vrt3) {
		double[] vector1 = { (vrt1.getCoords().getX() - vrt2.getCoords().getX()), (vrt1.getCoords().getY() - vrt2.getCoords().getY()) };
		IVector v1 = new IVector(vector1);
		double[] vector2 = { (vrt3.getCoords().getX() - vrt2.getCoords().getX()), (vrt3.getCoords().getY() - vrt2.getCoords().getY()) };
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
	 * @param vrt1 The first vertex.
	 * @param vrt2 The second vertex.
	 * @param vrt3 The third vertex.
	 * @return the pseudo angle in rad.
	 */
	public static double pseudoAngle(Vertice vrt1, Vertice vrt2, Vertice vrt3) {
		double[] vector1 = { (vrt1.getCoords().getX() - vrt2.getCoords().getX()), (vrt1.getCoords().getY() - vrt2.getCoords().getY()) };
		IVector v1 = new IVector(vector1);
		double[] vector2 = { (vrt3.getCoords().getX() - vrt2.getCoords().getX()), (vrt3.getCoords().getY() - vrt2.getCoords().getY()) };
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
	 * @param vertices The set of vertices
	 * @return vertex The vertex of Barycentre .
	 */
	public static Vertice barycentre(ArrayList<Vertice> vertices) {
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

		Vertice o = new Vertice("o", new IPoint3d(x / dem, y / dem, z / dem));
		return o;
	}

	/**
	 * The method return the Barycentre of a set of vertices.
	 * @param points The set of vertices
	 * @return vertex The vertex of Barycentre .
	 */
	public static Vertice barycentre2(ArrayList<IPoint3d> points) {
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

		Vertice o = new Vertice("o", new IPoint3d(x / dem, y / dem, z / dem));
		return o;
	}
	
	/**
	 * The method return the barycenter of a set of vertices.
	 * @param vertices The set of vertices
	 * @return vertex The vertex of barycenter .
	 */
	public static Vertice barycentre(LinkedList<Vertice> vertices) {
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
		Vertice o = new Vertice("o", new IPoint3d(x / vertices.size(), y / vertices.size(), z / vertices.size()));
		return o;
	}

	/**
	 * The method is incorrect and need conference.
	 * @param vertices the vertices
	 * @return the vertex of a convex hull
	 */
	public static ArrayList<Vertice> convexHullJarvis(ArrayList<Vertice> vertices) {
		ArrayList<Vertice> convex = new ArrayList<Vertice>();
		// ArrayList verticesList = vertices;
		ArrayList<Vertice> sortY = sortBySelectionY(vertices);
		Vertice o = sortY.get(0);
		convex.add(o);

		// ArrayList angles = new ArrayList();
		Vertice vHull = new Vertice();
		for (int i = 1; i < sortY.size() - 1; i++) {
			Vertice next = sortY.get(i);
			vHull = next;
			double angle = angle(new Vertice("H", new IPoint3d(o.getCoords().getX() + 1, o.getCoords().getY())), o, next);

			for (int j = 0; j < sortY.size(); j++) {
				if (!convex.contains(next) && sortY.get(j) != next) {
					if (angle >= angle(new Vertice("H", new IPoint3d(o.getCoords().getX() + 1, o.getCoords().getY())), o, sortY.get(j))) {
						angle = angle(new Vertice("H", new IPoint3d(o.getCoords().getX() + 1, o.getCoords().getY())), o, sortY.get(j));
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
	 * @param points the points
	 * @return the vertex of a convex hull
	 */
	public static ArrayList<Vertice> convexHullGraham(ArrayList<Vertice> points) {
		points = sortBySelectionY(points);
		Vertice first = points.get(0);
		points = polarSort(first, points);
		if (points.size() >= 3) {
			ArrayList<Vertice> c = new ArrayList<Vertice>();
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
			return new ArrayList<Vertice>();
		}
	}

	/**
	 * The method return the result of a cross product between two vector p1p2 and p2p3 composed by three vertices p1, p2 and p3.
	 * @param p1 The vertex p1.
	 * @param p2 The vertex p2.
	 * @param p3 The vertex p3.
	 * @return cross product The result of the cross product.
	 */
	public static double crossProduct(Vertice p1, Vertice p2, Vertice p3) {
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
		return m.determinantLU();
	}

	/**
	 * The method return the result of a cross product between two vector p1p2 and p2p3 composed by three vertices p1, p2 and p3.
	 * @param p1 The vertex p1.
	 * @param p2 The vertex p2.
	 * @param p3 The vertex p3.
	 * @return cross product The result of the cross product.
	 */
	public static double[] crossProductSpace(Vertice p1, Vertice p2, Vertice p3) {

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
	 * @param v1 the first vertex.
	 * @param v2 the second vertex.
	 * @param v3 the third vertex
	 * @return An array with the components of the normal. 
	 */
	public static double[] crossProductSpaceNormalized(Vertice v1, Vertice v2, Vertice v3) {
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
	 * This method returns the cross product on the plane formed by the vectors v1v2 and v2v3.
	 * @param v1 The vertex v1.
	 * @param v2 The vertex v2.
	 * @param v3 The vertex v3.
	 * @return cross product The result of the cross product.
	 */
	public static double crossProductAtVectorPlane(Vertice v1, Vertice v2, Vertice v3) {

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
		return m.determinantLU();
	}

	/**
	 * Test if a point is in a polygon.
	 * @param xp x coordinates of polygon
	 * @param yp y coordinates of polygon
	 * @param x x coordinate of point
	 * @param y y coordinate of point
	 * @return true or false
	 */
	public boolean pointInPolygon(double[] xp, double[] yp, double x, double y) {
		int i, j;
		boolean c = false;
		for (i = 0, j = xp.length - 2; i < xp.length - 1; j = i++) {

			if ((((yp[i] <= y) && (y < yp[j])) || ((yp[j] <= y) && (y < yp[i]))) && (x < (xp[j] - xp[i]) * (y - yp[i]) / (yp[j] - yp[i]) + xp[i])) {
				c = !c;
			}
		}
		return c;
	}
	
	/**
	 * Returns a boolean according if the point is in or out of the polygon.
	 * @param p The point to be analyzed
	 * @param shape The polygon that may contain the poing
	 * @return A boolean according if the point is in or out of the polygon
	 * 
	 * Stolen from http://wwwisg.cs.uni-magdeburg.de/graphik/algdat/dateien/winter/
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
	 * @param x x
	 * @param y y
	 * @param xa xa
	 * @param ya ya
	 * @param xe xe
	 * @param ye ye
	 * @return true or false
	 * 
	 * Stolen from http://wwwisg.cs.uni-magdeburg.de/graphik/algdat/dateien/winter/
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

} // end of this class
