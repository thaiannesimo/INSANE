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

package br.ufmg.dees.insane.geometry.halfedgedatastructure;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

/**
 * This class represents a vertex of a half-edge data structure.
 * 
 * @author Samuel Penna, Roque Pitangueira, Carlos Belem.
 * @since august 2005
 * @version 30/12/2008
 */
public class Vertex implements Serializable {

  private static final long serialVersionUID = 1L;

  private String id;
  private IPoint3d coords;
  private HashMap<String, Object> values;
  private ArrayList<String> keys;
  private boolean isCtrlVertex = false;
  private boolean isNotMovable = false;
  private ArrayList<String> facesId;
  private static final double TOLERANCE = 0.000000000001;

  /**
   * Default Constructor.
   */
  public Vertex() {
    this.values = new HashMap<String, Object>();
    this.keys = new ArrayList<String>();
    this.facesId = new ArrayList<String>();
  }

  /**
   * The constructor of this class.
   * 
   * @param id The vertex identification.
   * @param coords The coordinates of this vertex.
   */
  public Vertex(String id, Object coords) {
    this.id = id;
    this.values = new HashMap<String, Object>();
    this.keys = new ArrayList<String>();
    this.coords = (IPoint3d) coords;
  }
  
  /**
   * The constructor of this class.
   * @param id The vertex identification.
   * @param point a point
   */
  public Vertex(String id, IPoint3d point) {
    this.id = id;
    this.values = new HashMap<String, Object>();
    this.keys = new ArrayList<String>();
    this.coords =  point;
  }

  /**
   * Returns a value of this vertex.
   * 
   * @param key The key of the value.
   * @return The vertex value.
   */
  public Object getValue(String key) {
    return this.values.get(key);
  }

  /**
   * The method set a value at a key of the vertex values.
   * 
   * @param key The key of the value.
   * @param value The value.
   */
  public void setValue(String key, Object value) {
    if (!this.keys.contains(key)) {
      this.keys.add(key);
    }
    this.values.put(key, value);
  }

  /**
   * getId.
   * @return Returns the id.
   */
  public String getId() {
    return id;
  }

  /**
   * setId.
   * @param id The id to set.
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Returns true if the node has the point values for the key.
   * 
   * @param key The key of the point values.
   * @return True if the node has the point values for the key.
   */
  public boolean valuesContainsKey(String key) {
    return this.values.containsKey(key);
  }

  /**
   * The method return the values.
   * 
   * @return Returns The values.
   */
  public HashMap<String, Object> getValues() {
    return this.values;
  }

  /**
   * The method return the coords.
   * 
   * @return Returns The coords.
   */
  public IPoint3d getCoords() {
    return coords;
  }

  /**
   * The method set the field coords from the parameter coords.
   * 
   * @param coords The coords to set.
   */
  public void setCoords(IPoint3d coords) {
    this.coords = coords;
  }

  /**
   * The method set the field coords from the parameter coords.
   * 
   * @param coords The coords to set.
   */
  public void setCoords(double[] coords) {
    this.coords = new IPoint3d(coords);
  }

  /**
   * Returns the keys of this vertex.
   * 
   * @return The keys of this vertex.
   */
  public ArrayList<String> getKeys() {
    return keys;
  }

  /**
   * setKeys.
   * @param keys The keys to set.
   */
  public void setKeys(ArrayList<String> keys) {
    this.keys = keys;
  }

  /**
   * setValues.
   * @param values The values of this vertex.
   */
  public void setValues(HashMap<String, Object> values) {
    this.values = values;
  }

  /**
   * Return the isCtrlVertex.
   * 
   * @return the isCtrlVertex
   */
  public boolean isCtrlVertex() {
    return isCtrlVertex;
  }

  /**
   * Sets CtrlVertex.
   * @param isCtrlVertex the isCtrlVertex to set
   */
  public void setCtrlVertex(boolean isCtrlVertex) {
    this.isCtrlVertex = isCtrlVertex;
  }

  /**
   * Return the isNotMovable.
   * 
   * @return the isNotMovable
   */
  public boolean isNotMovable() {
    return isNotMovable;
  }

  /**
   * Sets NotMovable.
   * @param isNotMovable the isNotMovable to set
   */
  public void setNotMovable(boolean isNotMovable) {
    this.isNotMovable = isNotMovable;
  }

  /**
   * Returns the ArrayList of String.
   * 
   * @return the facesId the ArrayList of String.
   */
  public ArrayList<String> getFacesId() {
    return facesId;
  }

  /**
   * Set the ArrayList of String to facesID.
   * 
   * @param facesId the facesID to set
   */
  public void setFacesId(ArrayList<String> facesId) {
    this.facesId = facesId;
  }

  /**
   * Analyzes if two edges (connected by a common vertex) form a convex or a non
   * convex corner, following the counterclockwise definition (Node A, Node B
   * then Node C). If the counterclockwise deflection is positive, the corner is
   * convex. Otherwise, it is non convex.
   * 
   * @param edgeI The first edge following the counterclockwise definition
   * @param edgeF The second edge following the counterclockwise definition
   * @return True if the corner is non convex. False otherwise.
   */
  public static boolean isNonConvexCorner(Edge edgeI, Edge edgeF) {
    boolean result = false;
    Vertex verticeA = new Vertex();
    Vertex verticeB = new Vertex();
    Vertex verticeC = new Vertex();

    if (edgeF.getVStart().getId().equalsIgnoreCase(edgeI.getVStart().getId())) {
      verticeA = edgeI.getVEnd();
      verticeB = edgeF.getVStart();
      verticeC = edgeF.getVEnd();
    }
    if (edgeF.getVStart().getId().equalsIgnoreCase(edgeI.getVEnd().getId())) {
      verticeA = edgeI.getVStart();
      verticeB = edgeF.getVStart();
      verticeC = edgeF.getVEnd();
    }
    if (edgeF.getVEnd().getId().equalsIgnoreCase(edgeI.getVEnd().getId())) {
      verticeA = edgeI.getVStart();
      verticeB = edgeF.getVEnd();
      verticeC = edgeF.getVStart();
    }
    if (edgeF.getVEnd().getId().equalsIgnoreCase(edgeI.getVStart().getId())) {
      verticeA = edgeI.getVEnd();
      verticeB = edgeF.getVEnd();
      verticeC = edgeF.getVStart();
    }

    double dx = (verticeB.getCoords().getX() - verticeA.getCoords().getX());
    double dy = (verticeB.getCoords().getY() - verticeA.getCoords().getY());

    double angle = Math.acos(dx / Math.sqrt(dx * dx + dy * dy));

    if (dy < 0) {
      angle = 2 * Math.PI - angle;
    }

    dx = (verticeC.getCoords().getX() - verticeB.getCoords().getX());
    dy = (verticeC.getCoords().getY() - verticeB.getCoords().getY());

    dy = -1 * Math.sin(angle) * dx + Math.cos(angle) * dy;

    if (Math.abs(dy) <= TOLERANCE) {
      dy = 0.0;
    }

    if (dy < 0.0) {
      result = true;
    }
    return result;
  }

  /**
   * Analyzes if this vertex is inside a closed polygonal. It doesn't matter if
   * the polygonal is counter or clockwise, but the vertices of the polygonal
   * must be in sequence and forming a closed polygonal. It doesn't matter if
   * the polygonal is convex or non convex, but if there is a hole into the
   * polygonal this method must be reviewed. By Breno Faria.
   * 
   * @param polygonal The sequenced closed polygonal.
   * @return true if the vertex is inside the polygonal. False otherwise.
   */
  public boolean isInside(List<Edge> polygonal) {
    boolean isInside = true;
    double totalAngle = 0.0;
    double teta = 0.0;
    for (int i = 0; i < polygonal.size(); ++i) {
      double x1 = polygonal.get(i).getVStart().getCoords().getX() - this.getCoords().getX();
      double y1 = polygonal.get(i).getVStart().getCoords().getY() - this.getCoords().getY();
      double x2 = polygonal.get(i).getVEnd().getCoords().getX() - this.getCoords().getX();
      double y2 = polygonal.get(i).getVEnd().getCoords().getY() - this.getCoords().getY();

      if ((x1 * x1 + y1 * y1) * (x2 * x2 + y2 * y2) == 0) {
        teta = 0.0;
      } else {
        teta = Math.acos((x1 * x2 + y1 * y2) / (Math.sqrt(x1 * x1 + y1 * y1) * Math.sqrt(x2 * x2 + y2 * y2)));
        if ((x1 * y2) - (x2 * y1) < 0) {
          teta = (-1) * teta;
        }
      }

      totalAngle = totalAngle + teta;
    }

    totalAngle = Math.abs(totalAngle);

    if (Math.abs(totalAngle - 2 * Math.PI) > TOLERANCE) {
      isInside = false;
    }

    return isInside;
  }

  /**
   * Analyzes if this vertex is inside a closed polygonal. It doesn't matter if
   * the polygonal is counter or clockwise, but the vertices of the polygonal
   * must be in sequence and forming a closed polygonal. It doesn't matter if
   * the polygonal is convex or non convex, but if there is a hole into the
   * polygonal this method must be reviewed. By Breno Faria.
   * 
   * @param polygonal The sequenced closed polygonal.
   * @param tol tolerance
   * @return true if the vertex is inside the polygonal. False otherwise.
   */
  public boolean isInsidePoints(List<Vertex> polygonal, double tol) {
    boolean isInside = true;
    double totalAngle = 0.0;
    double teta = 0.0;
    for (int i = 0; i < polygonal.size(); ++i) {
      double x1;
      double y1;
      double x2;
      double y2;
      if (i != (polygonal.size() - 1)) {
        x1 = polygonal.get(i).getCoords().getX() - this.getCoords().getX();
        y1 = polygonal.get(i).getCoords().getY() - this.getCoords().getY();
        x2 = polygonal.get(i + 1).getCoords().getX() - this.getCoords().getX();
        y2 = polygonal.get(i + 1).getCoords().getY() - this.getCoords().getY();
      } else {
        x1 = polygonal.get(i).getCoords().getX() - this.getCoords().getX();
        y1 = polygonal.get(i).getCoords().getY() - this.getCoords().getY();
        x2 = polygonal.get(0).getCoords().getX() - this.getCoords().getX();
        y2 = polygonal.get(0).getCoords().getY() - this.getCoords().getY();
      }

      if ((x1 * x1 + y1 * y1) * (x2 * x2 + y2 * y2) == 0) {
        teta = 0.0;
      } else {
        teta = Math.acos((x1 * x2 + y1 * y2) / (Math.sqrt(x1 * x1 + y1 * y1) * Math.sqrt(x2 * x2 + y2 * y2)));
        if ((x1 * y2) - (x2 * y1) < 0) {
          teta = (-1) * teta;
        }
      }

      totalAngle = totalAngle + teta;
    }

    totalAngle = Math.abs(totalAngle);

    if (Math.abs(totalAngle - 2 * Math.PI) > tol) {
      isInside = false;
    }

    return isInside;
  }
  
  /**
   * A method that evaluates if a point belong to the informed face. 
   * The condition is evaluated with the "winding number method". The 
   * code is adapted from "http://geomalgorithms.com":
   * 
   * <p>Copyright 2000 softSurfer, 2012 Dan Sunday
   * This code may be freely used and modified for any purpose providing 
   * that this copyright notice is included with it. SoftSurfer makes no 
   * warranty for this code, and cannot be held liable for any real or 
   * imagined damage resulting from its use. Users of this code must verify 
   * correctness for their application.
   * 
   * <p>This version works only for 2D cases in the plane X-Y. //TODO
   * @param face a face
   * @return true if the vertex is inside the face
   */
  public Boolean isInsideWn(Face face) {
    
    //The winding number
    int wn = 0;
    
    //The point of this vertex
    IPoint3d point = this.getCoords();
    
    //The points for testing
    IPoint3d p0;
    IPoint3d p1;

    //Cycle over the loops of the face
    ListIterator<Loop> loops = face.getLoopList().listIterator();
    Loop loop;
    
    while (loops.hasNext()) {
      
      loop = loops.next();
      
      //Cycle over the half-edges of the loop
      ListIterator<HalfEdge> halfEdges = loop.getHalfEdgeList().listIterator();
      HalfEdge halfEdge;
      
      while (halfEdges.hasNext()) {
        halfEdge = halfEdges.next();
        
        //The points of this half-edge
        p0 = halfEdge.getVertex().getCoords();
        HalfEdge auxRight = halfEdge.getEdge().getRightHalfEdge();
        HalfEdge auxLeft = halfEdge.getEdge().getLeftHalfEdge();
        if (auxRight.getVertex().isTheSame(halfEdge.getVertex())) {
          p1 = auxLeft.getVertex().getCoords();
        } else {
          p1 = auxRight.getVertex().getCoords();
        }
        
        if (p0.getY() <= point.getY()) {
          if (p1.getY() > point.getY()) { //upward crossing
            if (Vertex.isLeft(p0, p1, point)) {
              wn++;
            }
          }
        } else {
          if (p1.getY() <= point.getY()) { //downward crossing
            if (!Vertex.isLeft(p0, p1, point)) {
              wn--;
            }
          }
        }
        
      }
    }
    
    if (wn == 0) {
      return false;
    }
    
    return true;
  }
  
  /**
   * Tests if the vertex p2 is left or right of the line passing from 
   * p0 and p1 (in that order).
   * @param p0 the first point of the line
   * @param p1 the second point of the line
   * @param p2 the point to test
   * @return true if p2 is on the left of p0-p1
   */
  public static boolean isLeft(IPoint3d p0, IPoint3d p1, IPoint3d p2) {
    
    double orientedArea = (p1.getX() - p0.getX()) * (p2.getY() - p0.getY()) 
        - (p2.getX() - p0.getX()) * (p1.getY() - p0.getY());
    
    if (orientedArea > 0) {
      return true;
    }
    
    return false;
    
  }
  
  /**
   * Test if this vertex is left or right to the line passing from 
   * p0 and p1 (in that order).
   * @param p0 the first point of the line
   * @param p1 the second point of the line
   * @return true if this vertex is on the left of p0-p1
   */
  public boolean isLeft(IPoint3d p0, IPoint3d p1) {
    
    IPoint3d p2 = this.getCoords();
    return Vertex.isLeft(p0, p1, p2);
  }

  // Mudanca do original.
  /**
   * Verifies if two vertices have the same coordinates (with a 1e-12
   * tolerance).
   * 
   * @param v The vertex to be compared with the one that calls the method.
   * @return true if the coordinates of the two vertices are the same. False
   *         otherwise.
   */
  public boolean isTheSame(Vertex v) {

    boolean isTheSame = false;
    double dx = this.getCoords().getX() - v.getCoords().getX();
    double dy = this.getCoords().getY() - v.getCoords().getY();
    double dz = this.getCoords().getZ() - v.getCoords().getZ();

    if (Math.abs(dx) < 0.000000000001 && Math.abs(dy) < 0.000000000001 && Math.abs(dz) < 0.000000000001) {
      isTheSame = true;
    } else {
      isTheSame = false;
    }

    return isTheSame;
  }

  /**
   * The method receives a vertex and calculates the distance between this
   * vertex and the vertex object that calls this method.
   * 
   * @param vertex The vertex with respect to which the distance is calculated
   * @return dist The calculated distance
   */

  public double distanceTo(Vertex vertex) {

    IPoint3d p1 = this.getCoords();
    IPoint3d p2 = vertex.getCoords();

    double distX = Math.sqrt((p1.getX() - p2.getX()) * (p1.getX() - p2.getX()));
    double distY = Math.sqrt((p1.getY() - p2.getY()) * (p1.getY() - p2.getY()));
    double distZ = Math.sqrt((p1.getZ() - p2.getZ()) * (p1.getZ() - p2.getZ()));
    double dist = Math.sqrt(distX * distX + distY * distY + distZ * distZ);

    return dist;
  }

  
}
