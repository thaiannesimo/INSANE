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

import java.io.Serializable;
import java.util.LinkedList;

/**
 * This class represents an half-edge of a half-edge data structure.
 * 
 * @author Samuel Penna, Roque Pitangueira.
 * @since august 2005
 */
public class HalfEdge implements Serializable {

  private static final long serialVersionUID = 1L;

  private String id;
  private Edge edge;
  private Vertex vertex;
  private Loop loop;
  private LinkedList<Vertex> internalVertices = new LinkedList<Vertex>();

  /**
   * The constructor of this class.
   */
  public HalfEdge() {
    
  }

  /**
   * The constructor of this class.
   * 
   * @param vertex The vertex of this halfedge.
   * @param loop The loop of this halfedge.
   * @param edge The edge.
   */
  public HalfEdge(Vertex vertex, Loop loop, Edge edge) {
    this.vertex = vertex;
    this.loop = loop;
    this.edge = edge;
    this.id = vertex.getId();
  }

  /**
   * The constructor of this class.
   * 
   * @param vertex The vertex of this halfedge.
   * @param edge The edge.
   */
  public HalfEdge(Vertex vertex, Edge edge) {
    this.vertex = vertex;
    this.edge = edge;
    this.id = vertex.getId();
  }

  /**
   * getEdge.
   * @return Returns the edge.
   */
  public Edge getEdge() {
    return edge;
  }

  /**
   * setEdge.
   * @param edge The edge to set.
   */
  public void setEdge(Edge edge) {
    this.edge = edge;
  }

  /**
   * getVertex.
   * @return Returns the vertex.
   */
  public Vertex getVertex() {
    return vertex;
  }

  /**
   * setVertex.
   * @param vertex The vertex to set.
   */
  public void setVertex(Vertex vertex) {
    this.vertex = vertex;
  }

  /**
   * getLoop.
   * @return Returns the loop.
   */
  public Loop getLoop() {
    return loop;
  }

  /**
   * setLoop.
   * @param loop The loop to set.
   */
  public void setLoop(Loop loop) {
    this.loop = loop;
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
   * Returns the internalVertices.
   * @return the internalVertices
   */
  public LinkedList<Vertex> getInternalVertices() {
    return internalVertices;
  }
  
  /**
   * Check if this half-edge belongs to an outer edge.
   * @return true if the h-e belongs to an outer edge
   */
  public boolean isOuter() {
    
    //The condition
    boolean isOuter = false;
    
    if (this.edge.getRightHalfEdge() == null) {
      return true;
    } else if (this.edge.getRightHalfEdge().getLoop() == null) {
      return true;
    } else if (this.edge.getRightHalfEdge().getLoop().getFace() == null) {
      return true;
    }
    
    if (this.edge.getLeftHalfEdge() == null) {
      return true;
    } else if (this.edge.getLeftHalfEdge().getLoop() == null) {
      return true;
    } else if (this.edge.getLeftHalfEdge().getLoop().getFace() == null) {
      return true;
    }
    
    if(this.edge.getLeftHalfEdge().getLoop().getFace().equals(this.edge.getRightHalfEdge().getLoop().getFace())) {
      return true;
    }
    
    return isOuter;
    
  }
}
