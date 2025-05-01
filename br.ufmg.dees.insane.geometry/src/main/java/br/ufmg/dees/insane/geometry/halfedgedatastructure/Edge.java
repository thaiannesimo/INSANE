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

import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.LinearCurve;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;


/**
 * This class represents an edge of a half-edge data structure.
 * 
 * @author Samuel Penna, Roque Pitangueira.
 * @since august 2005
 */
public class Edge implements Serializable, Comparable<Edge> {

  private static final long serialVersionUID = 1L;

  private String id;
  private HalfEdge rightHalfEdge;
  private HalfEdge leftHalfEdge;
  private Vertex vStart;
  private Vertex vEnd;
  private Vertex control1;
  private Vertex control2;
  private Vertex center;
  private Curve shapeCurve = null;
  private HashMap<String, Object> values;
  private boolean isOuterEdge = false;
  private boolean isTransitionEdge = false;

  /**
   * The constructor default.
   */
  public Edge() {
    this.values = new HashMap<String, Object>();
  }

  /**
   * The constructor of this class.
   * 
   * @param v1 The first vertex.
   * @param v2 The second vertex.
   */
  public Edge(Vertex v1, Vertex v2) {
    this.values = new HashMap<String, Object>();
    this.vStart = v1;
    this.vEnd = v2;
    this.leftHalfEdge = new HalfEdge(v1, this);
    this.rightHalfEdge = new HalfEdge(v2, this);
    this.id = vStart.getId() + "-" + vEnd.getId();
  }

  /**
   * The constructor of this class.
   * 
   * @param v1 The first vertex.
   * @param v2 The second vertex.
   * @param iD The vertex id.
   */
  public Edge(String iD, Vertex v1, Vertex v2) {
    this.values = new HashMap<String, Object>();
    this.vStart = v1;
    this.vEnd = v2;
    this.leftHalfEdge = new HalfEdge(v1, this);
    this.rightHalfEdge = new HalfEdge(v2, this);
    this.id = iD;
  }

  /**
   * getLeftHalfEdge.
   * 
   * @return Returns the leftHalfEdge.
   */
  public HalfEdge getLeftHalfEdge() {
    return leftHalfEdge;
  }

  /**
   * setLeftHalfEdge.
   * 
   * @param leftHalfEdge The leftHalfEdge to set.
   */
  public void setLeftHalfEdge(HalfEdge leftHalfEdge) {
    this.leftHalfEdge = leftHalfEdge;
  }

  /**
   * getRightHalfEdge.
   * 
   * @return Returns the rightHalfEdge.
   */
  public HalfEdge getRightHalfEdge() {
    return rightHalfEdge;
  }

  /**
   * setRightHalfEdge.
   * 
   * @param rightHalfEdge The rightHalfEdge to set.
   */
  public void setRightHalfEdge(HalfEdge rightHalfEdge) {
    this.rightHalfEdge = rightHalfEdge;
  }

  /**
   * getVEnd.
   * 
   * @return Returns the vEnd.
   */
  public Vertex getVEnd() {
    return vEnd;
  }

  /**
   * setVEnd.
   * 
   * @param end The vEnd to set.
   */
  public void setVEnd(Vertex end) {
    vEnd = end;
  }

  /**
   * getVStart.
   * 
   * @return Returns the vStart.
   */
  public Vertex getVStart() {
    return vStart;
  }

  /**
   * setVStart.
   * 
   * @param start The vStart to set.
   */
  public void setVStart(Vertex start) {
    vStart = start;
  }

  /**
   * getCenter.
   * 
   * @return Returns the center of control.
   */
  public Vertex getCenter() {
    return center;
  }

  /**
   * setCenter.
   * 
   * @param v The center to set.
   */
  public void setCenter(Vertex v) {
    center = v;
  }

  /**
   * getControl1.
   * 
   * @return Returns the vertex of control.
   */
  public Vertex getControl1() {
    return control1;
  }

  /**
   * setControl1.
   * 
   * @param control The control to set.
   */
  public void setControl1(Vertex control) {
    control1 = control;
  }

  /**
   * getControl2.
   * 
   * @return Returns the vertex of control 2.
   */
  public Vertex getControl2() {
    return control2;
  }

  /**
   * setControl2.
   * 
   * @param control The vertex of control 2 to set.
   */
  public void setControl2(Vertex control) {
    control2 = control;
  }

  /**
   * getId.
   * 
   * @return Returns the id.
   */
  public String getId() {
    return id;
  }

  /**
   * setId.
   * 
   * @param id The id to set.
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Returns the shapeCurve.
   * 
   * @return the shapeCurve
   */
  public Curve getShapeCurve() {
    return shapeCurve;
  }

  /**
   * Sets the shapeCurve.
   * 
   * @param shapeCurve the shapeCurve to set
   */
  public void setShapeCurve(Curve shapeCurve) {
    this.shapeCurve = shapeCurve;
  }

  /**
   * Returns the values.
   * 
   * @return the values
   */
  public HashMap<String, Object> getValues() {
    return values;
  }

  /**
   * Returns a value.
   * 
   * @param key The key of the value.
   * @return The vertex value.
   */
  public Object getValue(String key) {
    return this.values.get(key);
  }

  /**
   * Sets the values.
   * 
   * @param values the values to set
   */
  public void setValues(HashMap<String, Object> values) {
    this.values = values;
  }

  /**
   * The method set a value at a key of the edge values.
   * 
   * @param key The key of the value.
   * @param value The value.
   */
  public void setValue(String key, Object value) {
    this.values.put(key, value);
  }

  /**
   * Returns the get.
   * 
   * @return the isOuterEdge
   */
  public boolean isOuterEdge() {
    return isOuterEdge;
  }

  /**
   * Sets the isOuterEdge.
   * 
   * @param isOuterEdge the isOuterEdge to set
   */
  public void setOuterEdge(boolean isOuterEdge) {
    this.isOuterEdge = isOuterEdge;
  }

  /**
   * The method to get the edge length.
   * 
   * @return the length
   */
  public double getLength() {
    double dx = this.getVStart().getCoords().getX() - this.getVEnd().getCoords().getX();
    double dy = this.getVStart().getCoords().getY() - this.getVEnd().getCoords().getY();
    double dz = this.getVStart().getCoords().getZ() - this.getVEnd().getCoords().getZ();
    return Math.sqrt(dx * dx + dy * dy + dz * dz);
  }
  
  /**
   * Returns the mid point of this vertex.
   * 
   * @return the mid point of this vertex
   */
  public Vertex getMidPoint() {
    
    Vertex vertex = null;
    
    if (this.shapeCurve instanceof LinearCurve || this.shapeCurve == null) {
      IPoint3d point = new IPoint3d((this.vStart.getCoords().getX() + this.vEnd.getCoords().getX()) / 2.0, 
          (this.vStart.getCoords().getY() + this.vEnd.getCoords().getY()) / 2.0, 
          (this.vStart.getCoords().getZ() + this.vEnd.getCoords().getZ()) / 2.0);
      vertex = new Vertex("", point);
    } else {
      throw new UnsupportedOperationException("Operation not supported for non-linear edges");
    }
    
    return vertex;
  }
  
  /**
   * Check if the informed point lies on this edge.
   * @param point the point
   * @return true if the point lies on the edge, false otherwise
   */
  public boolean isPointOnEdge(IPoint3d point) {
    
    if (this.shapeCurve != null) {
      return this.shapeCurve.isPointOnCurve(point);
    } else {
      this.shapeCurve = new LinearCurve(this.vStart.getCoords(), this.vEnd.getCoords());
      return this.shapeCurve.isPointOnCurve(point);
    }
    
  }

  /**
   * A method to turn the Edges comparable, just to be possible a TreeSet of
   * Edges.
   * 
   * @param edge The Edge to be compared with this.
   * @return 1
   */
  public int compareTo(Edge edge) {
    if (this.getId().equals(edge.getId())) {
      return 0;
    }
    return 1;
  }

  /**
   * A method to analyze if two edges are similar.
   * 
   * @param edge The edge to be compared to this.
   * @return true if both edges have the same vertices. False otherwise.
   */
  public boolean isSimilarTo(Edge edge) {
    boolean isSimilar = (this.getVStart().isTheSame(edge.getVStart()) && this.getVEnd().isTheSame(edge.getVEnd()))
        || (this.getVStart().isTheSame(edge.getVEnd()) && this.getVEnd().isTheSame(edge.getVStart()));

    return isSimilar;
  }  
  
  /**
   * Check if this edge lies on the domain boundary.
   * @return true if this edge lies on the domain boundary
   */
  public boolean isOuter() {
    //The condition
    boolean isOuter = false;
    
    if (this.getRightHalfEdge() == null) {
      return true;
    } else if (this.getRightHalfEdge().getLoop() == null) {
      return true;
    } else if (this.getRightHalfEdge().getLoop().getFace() == null) {
      return true;
    }
    
    if (this.getLeftHalfEdge() == null) {
      return true;
    } else if (this.getLeftHalfEdge().getLoop() == null) {
      return true;
    } else if (this.getLeftHalfEdge().getLoop().getFace() == null) {
      return true;
    }
    
    if(this.getLeftHalfEdge().getLoop().getFace().equals(this.getRightHalfEdge().getLoop().getFace())) {
      return true;
    }
    
    return isOuter;
  }
  
  /**
   * intersec.
   * @param edge edge
   * @return IPoint3d
   */
  public IPoint3d intersec(Edge edge) {

    double x1i = this.getVStart().getCoords().getX();
    double y1i = this.getVStart().getCoords().getY();

    double x1f = this.getVEnd().getCoords().getX();
    double y1f = this.getVEnd().getCoords().getY();
    double z1f = this.getVEnd().getCoords().getZ();

    double a1 = (y1f - y1i) / (x1f - x1i);
    double b1 = y1f - (a1 * x1f);

    double x2i = edge.getVStart().getCoords().getX();
    double y2i = edge.getVStart().getCoords().getY();

    double x2f = edge.getVEnd().getCoords().getX();
    double y2f = edge.getVEnd().getCoords().getY();

    double a2 = (y2f - y2i) / (x2f - x2i);
    double b2 = y2f - (a2 * x2f);

    /*
     * Temos duas retas com as equações: y = a1 * x + b1 y = a2 * x + b2 Como
     * queremos verificar a intersecção, fazemos y(reta1) = y(reta2) onde
     * teremos: a1 * x + b1 = a2 * x + b2 Isolando o valor de x temos: x = ( b2
     * - b1 ) / (a1 - a2) Se a1 == a2 teremos um erro (divisão por zero), o que
     * indica que as retas são paralelas (não têm intersecção). Utilizaremos o
     * valor de x em alguma das equações acima: y = a1 * x + b1
     */

    IPoint3d intersec = new IPoint3d();

    double x = (b2 - b1) / (a2 - a1);
    double y = (a1 * x) + b1;
    intersec.setX(x);
    intersec.setY(y);
    intersec.setZ(z1f);

    return intersec;
  }
  
  /**
   * Return the two half edges of this edge.
   * 
   * @return heList The list with the half edges.
   */
  public ArrayList<HalfEdge> getHalfEdgesList() {
    ArrayList<HalfEdge> heList = new ArrayList<>();
    heList.add(this.leftHalfEdge);
    heList.add(this.rightHalfEdge);
    return heList;
  }

  /**
   * Inform if edge is a boundary between two domains.
   * @return boolean is transition edge
   */
  public boolean isTransitionEdge() {
    return isTransitionEdge;
  }

  /**
   * Set edge as boundary between two domains.
   * @param isTransitionEdge 
   */
  public void setTransitionEdge(boolean isTransitionEdge) {
    this.isTransitionEdge = isTransitionEdge;
  }
  
  /**
   * Checks if edges are adjacent and return a common vertex. 
   * @param e edge to be checked
   * @return common vertex
   */
  public Vertex isAdjacentEdge(Edge e) {
    if (this.getVStart().isTheSame(e.getVStart())) {
      return this.getVStart();
    } else if (this.getVStart().isTheSame(e.getVEnd())) {
      return this.getVStart();
    } else if (this.getVEnd().isTheSame(e.getVStart())) {
      return this.getVEnd();
    } else if (this.getVEnd().isTheSame(e.getVEnd())) {
      return this.getVEnd();
    } else {
      return null;
    }
  }
  
  
  /**
   * Returns the vertices of this edge.
   * 
   * @return edgeVertices List containing the start and end vertices
   *         of the edge.
   */
  public ArrayList<Vertex> getVerticesList() {
    ArrayList<Vertex> edgeVertices = new ArrayList<Vertex>();
    edgeVertices.add(this.getVStart());
    edgeVertices.add(this.getVEnd());
    
    return edgeVertices;
  }

 }

