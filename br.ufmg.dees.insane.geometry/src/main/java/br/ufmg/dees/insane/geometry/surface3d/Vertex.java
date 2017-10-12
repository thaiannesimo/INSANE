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

import java.util.ArrayList;
import java.util.List;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that defines a Vertex for a 3D surface geometry.
 * @author Kelson Wolff & Roque Pitangueira
 * @since October, 2017
 */
public class Vertex {
  
  /**
   * The label of this Vertex.
   */
  private int label;

  /**
   * The coordinates of this Vertex.
   */
  private IPoint3d coords;
  
  /**
   * The list of facets that share this Vertex.
   */
  private List<Facet> facetsIbelongTo;
  
  /**
   * The surface that owns this Vertex.
   */
  private Surface3d mySurface;
  
  /**
   * The boolean flag that indicates if this Vertex is on the tip border of the 3D surface.
   */
  private boolean isTipVertex;
  
  /**
   * The boolean flag that indicates if this Vertex is on the tail border of the 3D surface.
   */
  private boolean isTailVertex;
  
  /**
   * The surface (or surfaces) normal vector.
   */
  private IVector normalVector;
  
  /**
   * The curve tangent vector.
   */
  private IVector tangentVector;
  
  /**
   * The conormal vector associated to the normal and tangent vectors.
   */
  private IVector conormalVector;
  
  /**
   * The default constructor of the Vertex class.
   */
  public Vertex() {
    this.coords = new IPoint3d();
    this.facetsIbelongTo = new ArrayList<Facet>();
    this.isTipVertex = false;
    this.isTailVertex = false;
    this.normalVector = new IVector(3);
    this.tangentVector = new IVector(3);
    this.conormalVector = new IVector(3);
  }

  /**
   * Returns the label of this Vertex.
   * @return the label
   */
  public int getLabel() {
    return label;
  }

  /**
   * Sets the label of this Vertex.
   * @param label the label to set
   */
  public void setLabel(int label) {
    this.label = label;
  }

  /**
   * Returns the coordinates of this Vertex.
   * @return the coords
   */
  public IPoint3d getCoords() {
    return coords;
  }

  /**
   * Sets the coordinates of this Vertex.
   * @param coords the coords to set
   */
  public void setCoords(IPoint3d coords) {
    this.coords = coords;
  }

  /**
   * Returns the facets that share this Vertex.
   * @return the facetsIbelongTo
   */
  public List<Facet> getFacetsIbelongTo() {
    return facetsIbelongTo;
  }

  /**
   * Sets the facets that share this Vertex.
   * @param facetsIbelongTo the facetsIbelongTo to set
   */
  public void setFacetsIbelongTo(List<Facet> facetsIbelongTo) {
    this.facetsIbelongTo = facetsIbelongTo;
  }
  
  /**
   * Returns the surface that owns this Vertex.
   * @return the mySurface
   */
  public Surface3d getMySurface() {
    return mySurface;
  }

  /**
   * Sets the surface that owns this Vertex.
   * @param mySurface the mySurface to set
   */
  public void setMySurface(Surface3d mySurface) {
    this.mySurface = mySurface;
  }

  /**
   * Adds a facet to the facets list that share this Vertex.
   * @param facet The facet to add.
   */
  public void addFacetIbelongTo(Facet facet) {
    this.facetsIbelongTo.add(facet);
  }

  /**
   * Returns true if this Vertex is on the tip border of the 3D surface and false if it isn't.
   * @return the isTipVertex
   */
  public boolean isTipVertex() {
    return isTipVertex;
  }

  /**
   * Sets true if this Vertex is on the tip border of the 3D surface and false if it isn't.
   * @param isTipVertex the isTipVertex to set
   */
  public void setTipVertex(boolean isTipVertex) {
    this.isTipVertex = isTipVertex;
  }

  /**
   * Returns true if this Vertex is on the tail border of the 3D surface and false if it isn't.
   * @return the isTailVertex
   */
  public boolean isTailVertex() {
    return isTailVertex;
  }

  /**
   * Sets true if this Vertex is on the tail border of the 3D surface and false if it isn't.
   * @param isTailVertex the isTailVertex to set
   */
  public void setTailVertex(boolean isTailVertex) {
    this.isTailVertex = isTailVertex;
  }

  /**
   * Returns the surface normal vector.
   * @return the normalVector
   */
  public IVector getNormalVector() {
    return normalVector;
  }

  /**
   * Sets the surface normal vector.
   * @param normalVector the normalVector to set
   */
  public void setNormalVector(IVector normalVector) {
    this.normalVector = normalVector;
  }

  /**
   * Return the curve tangent vector.
   * @return the tangentVector
   */
  public IVector getTangentVector() {
    return tangentVector;
  }

  /**
   * Sets the curve tangent vector.
   * @param tangentVector the tangentVector to set
   */
  public void setTangentVector(IVector tangentVector) {
    this.tangentVector = tangentVector;
  }

  /**
   * Returns the conormal vector associated to the normal and tangent vectors.
   * @return the conormalVector
   */
  public IVector getConormalVector() {
    return conormalVector;
  }

  /**
   * Sets the conormal vector associated to the normal and tangent vectors.
   * @param conormalVector the conormalVector to set
   */
  public void setConormalVector(IVector conormalVector) {
    this.conormalVector = conormalVector;
  }

}
