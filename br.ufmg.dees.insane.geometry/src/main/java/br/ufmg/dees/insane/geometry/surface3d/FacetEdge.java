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
import java.util.List;
import java.util.ListIterator;

/**
 * A class that defines a straight facet edge for a 3D surface geometry.
 * @author Kelson Wolff & Roque Pitangueira
 * @since October, 2017
 */
public class FacetEdge {
  
  /**
   * The vertices belonging to this straight facet edge.
   */
  private List<Vertex> myVertices;
  
  /**
   * The boolean flag that indicates if this straight facet edge is on the tip border of the 3D surface.
   */
  private boolean isTipFacetEdge;
  
  /**
   * The boolean flag that indicates if this straight facet edge is on the boundary of the 3D surface.
   */
  private boolean isBoundaryFacetEdge;

  /**
   * The default constructor of the FacetEdge class.
   */
  public FacetEdge() {
    this.myVertices = new ArrayList<Vertex>();
    this.isTipFacetEdge = false;
  }

  /**
   * Returns the vertices belonging to this straight facet edge.
   * @return the myVertices
   */
  public List<Vertex> getMyVertices() {
    return myVertices;
  }

  /**
   * Sets the vertices belonging to this straight facet edge.
   * @param myVertices the myVertices to set
   */
  public void setMyVertices(List<Vertex> myVertices) {
    this.myVertices = myVertices;
  }
  
  /**
   * Adds a vertex to the list of vertices belonging to this straight facet edge.
   * @param vertex The vertex to add.
   */
  public void addVertex(Vertex vertex) {
    this.myVertices.add(vertex);
  }

  /**
   * Returns true if this straight facet edge is on the tip border of the 3D surface and false if it isn't.
   * @return the isTipFacetEdge
   */
  public boolean isTipFacetEdge() {
    return isTipFacetEdge;
  }

  /**
   * Sets true if this straight facet edge is on the tip border of the 3D surface and false if it isn't.
   * @param isTipFacetEdge the isTipFacetEdge to set
   */
  public void setTipFacetEdge(boolean isTipFacetEdge) {
    this.isTipFacetEdge = isTipFacetEdge;
  }
  
  /**
   * Returns true if this straight facet edge is on the boundary of the 3D surface and false if it isn't.
   * @return the isBoundaryFacetEdge
   */
  public boolean isBoundaryFacetEdge() {
    return isBoundaryFacetEdge;
  }

  /**
   * Sets true if this straight facet edge is on the boundary of the 3D surface and false if it isn't.
   * @param isBoundaryFacetEdge the isBoundaryFacetEdge to set
   */
  public void setBoundaryFacetEdge(boolean isBoundaryFacetEdge) {
    this.isBoundaryFacetEdge = isBoundaryFacetEdge;
  }

  /**
   * Returns the vector computed by the 2 vertices of this facet edge.
   * @return The vector computed by the 2 vertices of this facet edge.
   */
  public IVector toVector() {
    Vertex v0 = this.getMyVertices().get(0);
    double x0 = v0.getCoords().getX();
    double y0 = v0.getCoords().getY();
    double z0 = v0.getCoords().getZ();
    Vertex v1 = this.getMyVertices().get(1);
    double x1 = v1.getCoords().getX();
    double y1 = v1.getCoords().getY();
    double z1 = v1.getCoords().getZ();
   
    IVector vector = new IVector(3);
    vector.setElement(0, x1 - x0);
    vector.setElement(1, y1 - y0);
    vector.setElement(2, z1 - z0);
    
    return vector;
  }
  
  /**
   * Returns the midpoint between the vertices of this facet edge.
   * @return The midpoint between the vertices of this facet edge.
   */
  public IPoint3d getMyMidPoint() {
    double x = (myVertices.get(0).getCoords().getX() + myVertices.get(1).getCoords().getX()) / 2;
    double y = (myVertices.get(0).getCoords().getY() + myVertices.get(1).getCoords().getY()) / 2;
    double z = (myVertices.get(0).getCoords().getZ() + myVertices.get(1).getCoords().getZ()) / 2;
    IPoint3d midPoint = new IPoint3d(x, y, z);
    return midPoint;
  }
  
  /**
   * Returns the required number of points located on this facet edge alignment. This method gets the vertices of this facet edge
   * and finds several aligned points between them, as much points as the required number of points (nPoints).
   * @param nPoints The required number of points to be created on this facet edge between the vertices.
   * @return The required number of points located on this facet edge alignment.
   */
  public List<IPoint3d> getAlignedPointsOnMe(int nPoints) {
    List<IPoint3d> alignedPoints = new ArrayList<IPoint3d>();
    IPoint3d p0 = myVertices.get(0).getCoords();
    IPoint3d p1 = myVertices.get(1).getCoords();
    double distanceP0ToP1 = p0.distance(p1);
    IVector u = this.getMyNormalizedVector();
    double distBetweenAlignedPoints = this.getMyLength() / (nPoints - 1);
    alignedPoints.add(p0);
    for (int i = 1; i < nPoints; i++) {
      double l = distBetweenAlignedPoints * i;
      IVector vi = new IVector(3);
      vi.set(u.scaleVector(l)); 
      IVector pi = p0.toVector().add2(vi);
      IPoint3d p = new IPoint3d(pi.getElement(0), pi.getElement(1), pi.getElement(2));
      double distanceP0ToP = p0.distance(p);
      double distancePToP1 = p.distance(p1);
      if (distanceP0ToP + distancePToP1 != distanceP0ToP1) { 
        pi = p1.toVector().add2(vi);
        p = new IPoint3d(pi.getElement(0), pi.getElement(1), pi.getElement(2));
      }
      alignedPoints.add(p);
    }
    return alignedPoints;
  }
  
  /**
   * Returns the length of this facet edge.
   * @return The length of this facet edge.
   */
  public double getMyLength() {
    IPoint3d v0 = myVertices.get(0).getCoords();
    IPoint3d v1 = myVertices.get(1).getCoords();
    double myLength = v0.distance(v1);
    return myLength;
  }
  
  /**
   * Returns the normalized vector at this facet edge direction computed from the initial to final vertex.
   * @return The normalized vector at this facet edge direction computed from the initial to final vertex.
   */
  public IVector getMyNormalizedVector() {
    IPoint3d p0 = myVertices.get(0).getCoords();
    IPoint3d p1 = myVertices.get(1).getCoords();
    IVector u = p1.toVector().sub2(p0.toVector());
    double vectorLength = p0.distance(p1);
    u.scale(1.0 / vectorLength);
    return u;
  }
  
  /**
   * Returns true if the provided point lies inside this facet's edge line and false otherwise.
   * This method verifies if the vertices of this facet edge and the provided point are collinear.
   * @param point The provided point
   * @return True if the provided point lies inside this facet's edge line and false otherwise.
   */
  public boolean pointLiesInsideMe(double[] point) {
    IVector vectorA = this.getMyVertices().get(0).getCoords().toVector();
    IVector vectorB = this.getMyVertices().get(1).getCoords().toVector();
    IVector vectorC = new IVector(3);
    vectorC.set(point);
    
    IVector vectorAb = vectorB.sub2(vectorA);
    IVector vectorAc = vectorC.sub2(vectorA);
    
    double tolerance = 1.0e-4;
    //Verifies if the provided point is aligned with this facet edge
    IVector crossProduct = vectorAb.cross(vectorAc);
    boolean isAligned = Math.abs(crossProduct.norm()) <= tolerance;
    
    boolean result = false;
    if (isAligned) {
      IPoint3d vtx0 = this.getMyVertices().get(0).getCoords();
      IPoint3d vtx1 = this.getMyVertices().get(1).getCoords();
      List<IPoint3d> listOfPoints = new ArrayList<IPoint3d>();
      listOfPoints.add(vtx0);
      listOfPoints.add(vtx1);
      IPoint3d centroid = this.getCentroidOfPointsCloud(listOfPoints);
      double limit = vtx0.distance(vtx1) / 2;
      double dist = centroid.distance(new IPoint3d(point));
      //Verifies if the provided point lies between the vertices belonging to this facet edge
      if (dist <= limit) {
        result = true;
      }
    }
    
    return result;
  }
  
  /**
   * Returns the centroid of the provided list of points.
   * @param listOfPoints the provided list of points
   * @return the centroid of the provided list of points
   */
  public IPoint3d getCentroidOfPointsCloud(List<IPoint3d> listOfPoints) {
    double x = 0;
    double y = 0;
    double z = 0;
    ListIterator<IPoint3d> points = listOfPoints.listIterator();
    while (points.hasNext()) {
      IPoint3d point = points.next();
      x = x + point.getX();
      y = y + point.getY();
      z = z + point.getZ();
    }
    double xm = x / ((double) listOfPoints.size());
    double ym = y / ((double) listOfPoints.size());
    double zm = z / ((double) listOfPoints.size());
    IPoint3d centroid = new IPoint3d(xm, ym, zm);
    
    return centroid;
  }

}
