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
   * The conormal vector of this planar facet.
   */
  private IVector conormalVector;
  
  /**
   * The tangent vector of this planar facet.
   */
  private IVector tangentVector;
  
  /**
   * The list of facet neighbors of this facet.
   */
  private List<Facet> myNeighbors;
  
  /**
   * The boolean flag that indicates if this facet is on the boundary of the 3D surface.
   */
  private boolean isBoundaryFacet;
  
  /**
   * The surface 3D that owns this facet.
   */
  private Surface3d mySurface3d;
  
  /**
   * The default constructor of the Facet class.
   */
  public Facet() {
    this.myEdges = new ArrayList<FacetEdge>();
    this.normalVector = new IVector(3);
    this.conormalVector = new IVector(3);
    this.tangentVector = new IVector(3);
    this.myNeighbors = new ArrayList<Facet>();
    this.myVertices = new ArrayList<Vertex>();
    this.isBoundaryFacet = false;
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
    if (Math.abs(this.normalVector.norm()) <=  0.000000000001) {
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
   * Returns the conormal vector of this planar facet.
   * @return the conormalVector
   */
  public IVector getConormalVector() {
    return conormalVector;
  }

  /**
   * Sets the conormal vector of this planar facet.
   * @param conormalVector the conormalVector to set
   */
  public void setConormalVector(IVector conormalVector) {
    this.conormalVector = conormalVector;
  }

  /**
   * Returns the tangent vector of this planar facet.
   * @return the tangentVector
   */
  public IVector getTangentVector() {
    return tangentVector;
  }

  /**
   * Sets the tangent vector of this planar facet.
   * @param tangentVector the tangentlVector to set
   */
  public void setTangentlVector(IVector tangentVector) {
    this.tangentVector = tangentVector;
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
   * Returns true if this facet is on the boundary of the 3D surface and false if it isn't.
   * @return the isBoundaryFacet
   */
  public boolean isBoundaryFacet() {
    return isBoundaryFacet;
  }

  /**
   * sets true if this facet is on the boundary of the 3D surface and false if it isn't.
   * @param isBoundaryFacet the isBoundaryFacet to set
   */
  public void setBoundaryFacet(boolean isBoundaryFacet) {
    this.isBoundaryFacet = isBoundaryFacet;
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
      //v.negate();
      IVector crossProduct = u.cross(v);
      area = Math.abs(0.5 * (crossProduct.norm()));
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
      if (this.mySurface3d != null) {
        IVector globalNormal = this.mySurface3d.getGlobalSurfaceNormalVector();
        if (globalNormal != null && normal.dot(globalNormal) < 0) {
          normal.negate();
        }
      }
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
  public boolean pointLiesInsideMeOnPlane(double[] point) {
    IVector p = new IVector(3);
    p.set(point);
    IVector a = this.getMyVertices().get(0).getCoords().toVector();
    IVector b = this.getMyVertices().get(1).getCoords().toVector();
    IVector c = this.getMyVertices().get(2).getCoords().toVector();
    boolean result = false;
    if (sameSideAndOnPlane(p,a,b,c) && sameSideAndOnPlane(p,b,a,c) && sameSideAndOnPlane(p,c,a,b)) {
      result = true;
    }
    return result;
  }
  
  private boolean sameSideAndOnPlane(IVector p1, IVector p2, IVector a, IVector b) {
    IVector ba = b.sub2(a);
    IVector p1a = p1.sub2(a);
    IVector p2a = p2.sub2(a);
    IVector cp1 = ba.cross(p1a);
    IVector cp2 = ba.cross(p2a);
    
    double tolerance = 1.0e-04;
    boolean result = false;
    // same side test
    if (cp1.dot(cp2) >= 0) {
      IVector p1p2 = p1.sub2(p2);
      double test = Math.abs(p1p2.dot(this.getNormalVector()));
      // on plane test: test if the provided point is on the triangle's plane
      if (test <= tolerance) {
        result = true;
      }
    } 
    return result;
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
  
  
  /**
   * Returns the shorter distance between the provided point and this Facet.
   * @param point the provided point
   * @return the shorter distance between the provided point and this Facet
   */
  public double distanceFromMe(double[] point) {
    IVector p = new IVector(point);
    IVector q = new IVector(this.getMyCentroid().getCoords());
    IVector pq = q.sub2(p);
    IVector n = this.getNormalVector();
    double distance = Math.abs(pq.dot(n)) / n.norm();
    return distance;
  }
  
  /**
   * Returns the major value of the x coordinate measured from the vertices of this facet.
   * @return the major value of the x coordinate measured from the vertices of this facet.
   */
  public double getMyMaxCoordX() {
    double xMax = Double.NEGATIVE_INFINITY;
    ListIterator<Vertex> vertices = this.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      if (vertex.getCoords().getX() > xMax) {
        xMax = vertex.getCoords().getX();
      }
    }
    return xMax;
  }
  
  /**
   * Returns the minor value of the x coordinate measured from the vertices of this facet.
   * @return the minor value of the x coordinate measured from the vertices of this facet.
   */
  public double getMyMinCoordX() {
    double xMin = Double.POSITIVE_INFINITY;
    ListIterator<Vertex> vertices = this.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      if (vertex.getCoords().getX() < xMin) {
        xMin = vertex.getCoords().getX();
      }
    }
    return xMin;
  }
  
  /**
   * Returns the major value of the y coordinate measured from the vertices of this facet.
   * @return the major value of the y coordinate measured from the vertices of this facet.
   */
  public double getMyMaxCoordY() {
    double yMax = Double.NEGATIVE_INFINITY;
    ListIterator<Vertex> vertices = this.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      if (vertex.getCoords().getY() > yMax) {
        yMax = vertex.getCoords().getY();
      }
    }
    return yMax;
  }
  
  /**
   * Returns the minor value of the y coordinate measured from the vertices of this facet.
   * @return the minor value of the y coordinate measured from the vertices of this facet.
   */
  public double getMyMinCoordY() {
    double yMin = Double.POSITIVE_INFINITY;
    ListIterator<Vertex> vertices = this.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      if (vertex.getCoords().getY() < yMin) {
        yMin = vertex.getCoords().getY();
      }
    }
    return yMin;
  }
  
  /**
   * Returns the major value of the z coordinate measured from the vertices of this facet.
   * @return the major value of the z coordinate measured from the vertices of this facet.
   */
  public double getMyMaxCoordZ() {
    double zMax = Double.NEGATIVE_INFINITY;
    ListIterator<Vertex> vertices = this.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      if (vertex.getCoords().getZ() > zMax) {
        zMax = vertex.getCoords().getZ();
      }
    }
    return zMax;
  }
  
  /**
   * Returns the minor value of the z coordinate measured from the vertices of this facet.
   * @return the minor value of the z coordinate measured from the vertices of this facet.
   */
  public double getMyMinCoordZ() {
    double zMin = Double.POSITIVE_INFINITY;
    ListIterator<Vertex> vertices = this.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      if (vertex.getCoords().getZ() < zMin) {
        zMin = vertex.getCoords().getZ();
      }
    }
    return zMin;
  }
  
  /**
   * Returns true if the provided point has coordinates between 
   * the coordinates of the vertices that belongs to this facet and false if it hasn't.
   * @param point The provided point
   * @param tolerance the tolerance
   * @return true if the provided point has coordinates between the coordinates of the vertices that belongs to this facet and false if it hasn't.
   */
  public boolean pointHasCoordsBetweenMyCoords(double[] point, double tolerance) {
    boolean result = false;
    double xMin = this.getMyMinCoordX();
    double xMax = this.getMyMaxCoordX();
    double yMin = this.getMyMinCoordY();
    double yMax = this.getMyMaxCoordY();
    double zMin = this.getMyMinCoordZ();
    double zMax = this.getMyMaxCoordZ();
    double x = point[0];
    double y = point[1];
    double z = point[2];
    if ((xMin - tolerance) <= x && x <= (xMax + tolerance)
        && (yMin - tolerance) <= y && y <= (yMax + tolerance)
        && (zMin - tolerance) <= z && z <= (zMax + tolerance)) {
      result = true;
    }
    return result;
  }
  
  /**
   * Computes the parameter used for mesh shape-quality measurement. It computes
   * the triangular facet quality with respect to the equilateral simplex. The equilateral triangle 
   * quality is the reference and its parameter equals 1.
   * @return the parameter used for mesh shape-quality measurement.
   */
  public double getMyMeshShapeQualityParameter() {
    double l0 = this.getMyEdges().get(0).getMyLength();
    double l1 = this.getMyEdges().get(1).getMyLength();
    double l2 = this.getMyEdges().get(2).getMyLength();
    double area = this.getMyArea();
    double shapeQualityParameter = 4.0 * Math.sqrt(3) * area / (Math.pow(l0, 2.0) + Math.pow(l1, 2.0) + Math.pow(l2, 2.0));
    return shapeQualityParameter;
  }
  
  /**
   * Computes the normal, conormal and tangent vectors of this facet.
   */
  /*public void computeMyLocalVectors() {
    // normal vector
    IVector normal = this.getNormalVector();
    Vertex tipVertex = this.getMyVertices().get(0);
    ListIterator<Vertex> vertices = this.getMyVertices().listIterator();
    boolean foundTipVertex = false;
    while (vertices.hasNext() && !foundTipVertex) {
      Vertex vertex = vertices.next();
      if (vertex.isTipVertex()) {
        tipVertex = vertex;
        foundTipVertex = true;
      }
    }
    IVector normalVertex = tipVertex.getNormalVector();
    if (normal.dot(normalVertex) < 0) {
      normal.negate();
      this.setNormalVector(normal);
    }
    
    // conormal vector
    IVector u = tipVertex.getConormalVector();
    IVector n = this.getNormalVector();
    double un = u.dot(n);
    double nn = Math.pow(n.norm(), 2.0);
    IVector aux = new IVector(n);
    aux.scale(un / nn);
    IVector conormal = u.sub2(aux);
    this.setConormalVector(conormal);
    
    // tangent vector
    IVector tangent = normal.cross(conormal);
    this.setTangentlVector(tangent);
  }*/
  
  /**
   * Computes the normal and tangent vectors of this facet when the global conormal vector is provided.
   */
  public void computeMyLocalVectors() {
    // normal vector
    IVector normal = this.getNormalVector();
    
    // conormal vector computed by the projection of the provided global conormal vector over the facet surface
    IVector u = this.getMySurface3d().getGlobalSurfaceConormalVector();
    IVector n = this.getNormalVector();
    double un = u.dot(n);
    double nn = Math.pow(n.norm(), 2.0);
    IVector aux = new IVector(n);
    aux.scale(un / nn);
    IVector conormal = u.sub2(aux);
    IVector globalConormal = this.mySurface3d.getGlobalSurfaceConormalVector();
    if (globalConormal != null && conormal.dot(globalConormal) < 0) {
      conormal.negate();
    }
    this.setConormalVector(conormal);
    
    // tangent vector
    IVector tangent = conormal.cross(normal);
    this.setTangentlVector(tangent);
  }

  /**
   * Return the surface 3D that owns this facet.
   * @return the mySurface3d
   */
  public Surface3d getMySurface3d() {
    return mySurface3d;
  }

  /**
   * Set the surface 3D that owns this facet.
   * @param mySurface3d the mySurface3d to set
   */
  public void setMySurface3d(Surface3d mySurface3d) {
    this.mySurface3d = mySurface3d;
  }

}
