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

package br.ufmg.dees.insane.geometry.surface3d;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;

/**
 * A class that defines a planar facet for a 3D surface geometry.
 * @author Kelson Wolff & Roque Pitangueira
 * @since October, 2017
 */
public class Facet {
  
  /**
   * The label of this facet.
   */
  private int label;
  
  /**
   * The edges belonging to this facet.
   */
  private List<FacetEdge> myEdges;
  
  /**
   * The vertices belonging to this facet.
   */
  private List<Vertex> myVertices;
  
  /**
   * The normal vector of this planar facet.
   */
  private IVector normalVector;
  
  /**
   * The list of facet neighbors of this facet.
   */
  private List<Facet> myNeighbors;
  
  /**
   * The default constructor of the Facet class.
   */
  public Facet() {
    this.myEdges = new ArrayList<FacetEdge>();
    this.normalVector = new IVector(3);
    this.myNeighbors = new ArrayList<Facet>();
    this.myVertices = new ArrayList<Vertex>();
  }

  /**
   * Returns the label of this facet.
   * @return the label
   */
  public int getLabel() {
    return label;
  }

  /**
   * Sets the label of this facet.
   * @param label the label to set
   */
  public void setLabel(int label) {
    this.label = label;
  }

  /**
   * Returns the edges belonging to this facet.
   * @return the myEdges
   */
  public List<FacetEdge> getMyEdges() {
    return myEdges;
  }

  /**
   * Sets the edges belonging to this facet.
   * @param myEdges the myEdges to set
   */
  public void setMyEdges(List<FacetEdge> myEdges) {
    this.myEdges = myEdges;
  }

  /**
   * Returns the vertices belonging to this facet.
   * @return the myVertices
   */
  public List<Vertex> getMyVertices() {
    return myVertices;
  }

  /**
   * Sets the vertices belonging to this facet.
   * @param myVertices the myVertices to set
   */
  public void setMyVertices(List<Vertex> myVertices) {
    this.myVertices = myVertices;
  }
  
  /**
   * Adds a vertex to the vertices list belonging to this facet.
   * @param vertex The vertex to add.
   */
  public void addVertex(Vertex vertex) {
    if (!vertex.getFacetsIbelongTo().contains(this)) {
      vertex.getFacetsIbelongTo().add(this);
    }
    this.myVertices.add(vertex);
  }

  /**
   * Adds an edge to the list of edges belonging to this facet.
   * @param edge the edge to add.
   */
  public void addEdge(FacetEdge edge) {
    this.myEdges.add(edge);
  }

  /**
   * Returns the normal vector of this planar facet.
   * @return the normalVector
   */
  public IVector getNormalVector() {
    if (this.normalVector.isZero(0.000000000001)) {
      this.computeNormalVector();
    }
    return normalVector;
  }

  /**
   * Sets the normal vector of this planar facet.
   * @param normalVector the normalVector to set
   */
  public void setNormalVector(IVector normalVector) {
    this.normalVector = normalVector;
  }

  /**
   * Returns the list of facet neighbors of this facet.
   * @return the myNeighbors
   */
  public List<Facet> getMyNeighbors() {
    if (this.myNeighbors.isEmpty()) {
      List<Facet> myNeighbors = new ArrayList<Facet>();
      ListIterator<Vertex> myVertices = this.getMyVertices().listIterator();
      while (myVertices.hasNext()) {
        Vertex actualVertex = (Vertex) myVertices.next();
        myNeighbors.addAll(((Vertex) actualVertex).getFacetsIbelongTo());
      }
      // eliminates the repeated objects inside myNeighbors List
      Collection<Facet> neighbors = new HashSet<Facet>(myNeighbors);
      // eliminates the receiver element
      neighbors.remove(this);
      this.setMyNeighbors(new ArrayList<Facet>(neighbors));
    }
    
    return this.myNeighbors;
  }

  /**
   * Sets the list of facet neighbors of this facet.
   * @param myNeighbors the myNeighbors to set
   */
  public void setMyNeighbors(List<Facet> myNeighbors) {
    this.myNeighbors = myNeighbors;
  }
  
  /**
   * Adds a facet neighbor to the list of facet neighbors of this facet.
   * @param neighbor The facet neighbor to add.
   */
  public void addNeighbor(Facet neighbor) {
    this.myNeighbors.add(neighbor);
  }
  
  /**
   * Returns the area of this facet. This method is implemented only for plane triangular facets which vertices are
   * defined in the CCW orientation.
   * @return The area of this facet.
   */
  public double getMyArea() {
    double area = 0;
    if (this.getMyEdges().size() == 3) {
      IVector u = this.getFirstVector();
      IVector v = this.getSecondVector();
      v.negate();
      IVector crossProduct = u.cross(v);
      area = 0.5 * (crossProduct.norm());
    } else {
      System.out.println("The facet has to be a triangle");
    }
    return area;
  }
  
  
  /**
   * Returns the centroid of this facet. This method is implemented only for plane facets.
   * @return The centroid of this facet.
   */
  public IPoint3d getMyCentroid() {
    int n = this.getMyVertices().size();
    ListIterator<Vertex> vertices = this.getMyVertices().listIterator();
    double x = 0;
    double y = 0;
    double z = 0;
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      x = x + vertex.getCoords().getX();
      y = y + vertex.getCoords().getY();
      z = z + vertex.getCoords().getZ();
    }
    IPoint3d centroid = new IPoint3d(x / n, y / n, z / n);
    
    return centroid;
  }
  
  /**
   * Computes the normal vector of this facet. This method is implemented only for plane triangular facets which vertices are
   * defined in the CCW orientation.
   */
  public void computeNormalVector() {
    if (this.getMyEdges().size() == 3) {
      IVector u = this.getFirstVector();
      IVector v = this.getSecondVector();
      IVector crossProduct = u.cross(v);
      double norm = crossProduct.norm();
      IVector normal = crossProduct.scaleVector(1.0 / norm);
      this.setNormalVector(normal);
    } else {
      System.out.println("The facet has to be a triangle");
    }
  }
  
  /**
   * Returns the first edge of this facet as a vector. This method is implemented only for plane triangular facets which vertices are
   * defined in the CCW orientation.
   * @return the first edge of this facet as a vector.
   */
  private IVector getFirstVector() {
    FacetEdge edge = this.getMyEdges().get(0);
    Vertex a = edge.getMyVertices().get(0);
    Vertex b = edge.getMyVertices().get(1);
    double x = b.getCoords().getX() - a.getCoords().getX();
    double y = b.getCoords().getY() - a.getCoords().getY();
    double z = b.getCoords().getZ() - a.getCoords().getZ();
    IVector firstVector = new IVector(3);
    firstVector.setElement(0, x);
    firstVector.setElement(1, y);
    firstVector.setElement(2, z);
    
    return firstVector;
  }
  
  /**
   * Returns the second edge of this facet as a vector. This method is implemented only for plane triangular facets which vertices are
   * defined in the CCW orientation.
   * @return the second edge of this facet as a vector.
   */
  private IVector getSecondVector() {
    FacetEdge edge = this.getMyEdges().get(1);
    Vertex b = edge.getMyVertices().get(0);
    Vertex c = edge.getMyVertices().get(1);
    double x = c.getCoords().getX() - b.getCoords().getX();
    double y = c.getCoords().getY() - b.getCoords().getY();
    double z = c.getCoords().getZ() - b.getCoords().getZ();
    IVector secondVector = new IVector(3);
    secondVector.setElement(0, x);
    secondVector.setElement(1, y);
    secondVector.setElement(2, z);
    
    return secondVector;
  }
  
  /**
   * Returns true if the provided point lies inside this facet's plane triangle and false otherwise.
   * @param point The provided point
   * @return True if the provided point lies inside this facet's plane triangle and false otherwise.
   */
  public boolean pointLiesInsideMe(double[] point) {
    
    IVector queryPoint = new IVector(3);
    queryPoint.set(point);
    
    // u=P2−P1
    IVector u = this.getMyVertices().get(1).getCoords().toVector().sub2(this.getMyVertices().get(0).getCoords().toVector());
    // v=P3−P1
    IVector v = this.getMyVertices().get(2).getCoords().toVector().sub2(this.getMyVertices().get(0).getCoords().toVector());
    // n=u×v
    IVector n = u.cross(v);
    // w=P−P1
    IVector w = queryPoint.sub2(this.getMyVertices().get(0).getCoords().toVector());
    // Barycentric coordinates of the projection P′of P onto T:
    // γ=[(u×w)⋅n]/n²
    IVector uCrossW = u.cross(w);
    double gamma = uCrossW.dot(n) / n.dot(n);
    // β=[(w×v)⋅n]/n²
    IVector wCrossv = w.cross(v);
    double beta = wCrossv.dot(n) / n.dot(n);
    double alpha = 1 - gamma - beta;
    
    float alphA = (float) alpha;
    float betA = (float) beta;
    float gammA = (float) gamma;
    // The point P′ lies inside T if:
    boolean inFacet = ((0 <= alphA) && (alphA <= 1) 
        && (0 <= betA)  && (betA  <= 1) 
        && (0 <= gammA) && (gammA <= 1));
    
    double tolerance = 1.0e-04;
    
    //Verifies if the point is on facet plane
    IVector vectorA = new IVector(3);
    vectorA.set(point);
    
    IVector vectorB = this.getMyCentroid().toVector();
    IVector vectorC = this.getNormalVector();
    
    IVector vectorAb = vectorA.sub2(vectorB);
    double dotProduct = vectorAb.dot(vectorC);
    boolean pointIsOnPlane = Math.abs(dotProduct) <= tolerance;

    boolean result = false;
    
    // Check if point is inside triangle and on triangle's plane
    if (inFacet && pointIsOnPlane) {
      result = true;
    } else {
      ListIterator<FacetEdge> myEdges = this.getMyEdges().listIterator();
      boolean stop = false;
      while (myEdges.hasNext() && !stop) {
        FacetEdge edge = myEdges.next();
        if (edge.pointLiesInsideMe(point)) {
          result = true;
          stop = true;
        }
      }
    }
    return result;
  }
  
  
  

}
