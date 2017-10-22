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

import br.ufmg.dees.insane.util.linearalgebra.IVector;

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

}
