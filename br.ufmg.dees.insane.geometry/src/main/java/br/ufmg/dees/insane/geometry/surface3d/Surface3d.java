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

/**
 * A class that defines a 3D surface geometry. A 3D surface is defined by a set of planar facets. 
 * A facet is defined by a set of straight facet edges and a straight facet edge is defined by a set of vertices.
 * This class deals only with triangular facets, composed by 3 vertices in a CCW (counterclockwise) orientation. 
 * @author Kelson Wolff & Roque Pitangueira
 * @since October, 2017
 *
 */
public class Surface3d {
  /**
   * The label of this 3D surface.
   */
  private String label;
  
  /**
   * The list of planar facets that belongs to this 3D surface.
   */
  private List<Facet> myFacets;
  
  /**
   * The list of vertices that belongs to this 3D surface.
   */
  private List<Vertex> myVertices;
  
  /**
   * The list of straight facet edges that belongs to the tip of this 3D surface.
   */
  private List<FacetEdge> myTip;

  /**
   * The default constructor of the Surface3d class.
   */
  public Surface3d() {
    this.myFacets = new ArrayList<Facet>();
    this.myVertices = new ArrayList<Vertex>();
    this.myTip = new ArrayList<FacetEdge>();
  }

  /**
   * Returns the label of this 3D surface.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of this 3D surface.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns list of planar facets that belongs to this 3D surface.
   * @return the myFacets
   */
  public List<Facet> getMyFacets() {
    return myFacets;
  }

  /**
   * Sets the list of planar facets that belongs to this 3D surface.
   * @param myFacets the myFacets to set
   */
  public void setMyFacets(List<Facet> myFacets) {
    this.myFacets = myFacets;
  }
  
  /**
   * Adds a facet to the list of planar facets that belongs to this 3D surface.
   * @param facet The facet to add.
   */
  public void addFacet(Facet facet) {
    this.myFacets.add(facet);
  }

  /**
   * Returns the list of vertices that belongs to this 3D surface.
   * @return the myVertices
   */
  public List<Vertex> getMyVertices() {
    return myVertices;
  }

  /**
   * Sets the list of vertices that belongs to this 3D surface.
   * @param myVertices the myVertices to set
   */
  public void setMyVertices(List<Vertex> myVertices) {
    this.myVertices = myVertices;
  }
  
  /**
   * Adds a vertex to the list of vertices that belongs to this 3D surface.
   * @param vertex The vertex to add.
   */
  public void addVertex(Vertex vertex) {
    this.myVertices.add(vertex);
  }

  /**
   * Returns the list of straight facet edges that belongs to the tip of this 3D surface.
   * @return the myTip
   */
  public List<FacetEdge> getMyTip() {
    return myTip;
  }

  /**
   * Sets the list of straight facet edges that belongs to the tip of this 3D surface.
   * @param myTip the myTip to set
   */
  public void setMyTip(List<FacetEdge> myTip) {
    this.myTip = myTip;
  }
  
  /**
   * Adds a facet edge to the list of straight facet edges that belongs to the tip of this 3D surface.
   * @param edge The facet edge to add.
   */
  public void addFacetEdgeToMyTip(FacetEdge edge) {
    this.myTip.add(edge);
  }
  
  
}
