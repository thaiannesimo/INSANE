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

package br.ufmg.dees.insane.geometry.halfedgedatastructure.construction;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Curve;

/**
 * This class constructs an Edge.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 15 out 2008
 */
public class ConstructEdge {

  private HalfEdgeDataStructure dataStructure;
  private Edge edge;

  /**
   * This class constructor.
   * 
   * @param dataStructure the half-edge data structure
   */
  public ConstructEdge(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /**
   * Adds an edge into the planar subdivision.
   * 
   * @param v1 the first vertex
   * @param v2 the second vertex
   */
  public void addEdge(Vertex v1, Vertex v2) {
    this.edge = new Edge(v1, v2);
    int lastEdgeId = 0;
    try {
      lastEdgeId = Integer.parseInt(this.dataStructure.getEdgesList().getLast().getId());
    } catch (Exception e) {
    }
    this.edge.setId((lastEdgeId + 1) + "");
    this.edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
    this.edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
    this.dataStructure.getEdgesList().add(edge);
  }

  /**
   * Adds an edge into the planar subdivision.
   * 
   * @param v1 the first vertex
   * @param v2 the second vertex
   * @param id the id of the vertex
   */
  public void addEdge(Vertex v1, Vertex v2, String id) {
    this.edge = new Edge(v1, v2);
    this.edge.setId(id);
    this.edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
    this.edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
    this.dataStructure.getEdgesList().add(edge);
  }

  /**
   * Adds an edge into the planar subdivision.
   * 
   * @param v1 the first vertex
   * @param v2 the second vertex
   * @param curve the shape curve
   */
  public void addEdge(Vertex v1, Vertex v2, Curve curve) {
    this.edge = new Edge(v1, v2);
    int lastEdgeId = 0;
    try {
      lastEdgeId = Integer.parseInt(this.dataStructure.getEdgesList().getLast().getId());
    } catch (Exception e) {
    }
    this.edge.setId((lastEdgeId + 1) + "");
    edge.setShapeCurve(curve);
    edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
    edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
    this.dataStructure.getEdgesList().add(edge);
  }

  /**
   * Adds an edge into the planar subdivision.
   * 
   * @param v1 the first vertex
   * @param v2 the second vertex
   * @param curve the shape curve
   * @param id the id of the vertex
   */
  public void addEdge(Vertex v1, Vertex v2, Curve curve, String id) {
    this.edge = new Edge(v1, v2);
    this.edge.setId(id);
    edge.setShapeCurve(curve);
    edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
    edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
    this.dataStructure.getEdgesList().add(edge);
  }

  // /**
  // * Adds an edge into the planar subdivision.
  // * @param v1 the first vertex
  // * @param v2 the second vertex
  // * @param center the central vertex
  // * @param curve the shape curve
  // */
  // public void addEdge(Vertex v1, Vertex v2, Vertex center, Curve curve) {
  // this.edge = new Edge(v1, v2);
  // int lastEdgeId = 0;
  // try {
  // lastEdgeId =
  // Integer.parseInt(this.dataStructure.getEdgesList().getLast().getId());
  // } catch (Exception e) {
  // this.edge.setId((lastEdgeId + 1) + "");
  // }
  // edge.setCenter(center);
  // edge.setShapeCurve(curve);
  // edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
  // edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
  // this.dataStructure.getEdgesList().add(edge);
  // }

  /**
   * Adds an edge into the planar subdivision.
   * 
   * @param v1 the first vertex
   * @param v2 the second vertex
   * @param center the central vertex
   * @param curve the shape curve
   */
  public void addEdge(Vertex v1, Vertex v2, Vertex center, Curve curve) {
    this.edge = new Edge(v1, v2);
    int lastEdgeId = 0;
    try {
      lastEdgeId = Integer.parseInt(this.dataStructure.getEdgesList().getLast().getId());
    } catch (Exception e) {
    }
    this.edge.setId((lastEdgeId + 1) + "");
    edge.setCenter(center);
    edge.setShapeCurve(curve);
    edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
    edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
    this.dataStructure.getEdgesList().add(edge);
  }

  /**
   * Adds an edge into the planar subdivision.
   * 
   * @param v1 the first vertex
   * @param v2 the second vertex
   * @param center the central vertex
   * @param curve the shape curve
   * @param id the edge's id
   */
  public void addEdge(Vertex v1, Vertex v2, Vertex center, Curve curve, String id) {
    this.edge = new Edge(v1, v2);
    edge.setId(id);
    edge.setCenter(center);
    edge.setShapeCurve(curve);
    edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
    edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
    this.dataStructure.getEdgesList().add(edge);
  }

  /**
   * Adds an edge into the planar subdivision.
   * 
   * @param v1 the first vertex
   * @param v2 the second vertex
   * @param control1 the first control vertex
   * @param control2 the second control vertex
   * @param curve the shape curve
   */
  public void addEdge(Vertex v1, Vertex v2, Vertex control1, Vertex control2, Curve curve) {
    this.edge = new Edge(v1, v2);
    int lastEdgeId = 0;
    try {
      lastEdgeId = Integer.parseInt(this.dataStructure.getEdgesList().getLast().getId());
    } catch (Exception e) {
    }
    this.edge.setId((lastEdgeId + 1) + "");
    this.edge.setControl1(control1);
    this.edge.setControl2(control2);
    edge.setShapeCurve(curve);
    edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
    edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
    this.dataStructure.getEdgesList().add(edge);
  }

  /**
   * Adds an edge into the planar subdivision.
   * 
   * @param v1 the first vertex
   * @param v2 the second vertex
   * @param control1 the first control vertex
   * @param control2 the second control vertex
   * @param curve the shape curve
   * @param id the curve`s id
   */
  public void addEdge(Vertex v1, Vertex v2, Vertex control1, Vertex control2, Curve curve, String id) {
    this.edge = new Edge(v1, v2);
    this.edge.setId(id);
    this.edge.setControl1(control1);
    this.edge.setControl2(control2);
    edge.setShapeCurve(curve);
    edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
    edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
    this.dataStructure.getEdgesList().add(edge);
  }

  /**
   * @return the edge
   */
  public Edge getEdge() {
    return edge;
  }

  /**
   * @param edge the edge
   */
  public void setEdge(Edge edge) {
    this.edge = edge;
  }

}
