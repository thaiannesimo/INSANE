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

package br.ufmg.dees.insane.model.meshfreemodel.node;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing a node of a meshfree model.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class MeshfreeNode extends Node {

  private static final long serialVersionUID = 1L;
  public static final String INFLUENCE_DOMAIN = "INFLUENCE_DOMAIN";
  
  /** 
   * The DOF Labels. 
   */
  private StringPointValues dofLabels;
  
  /**
   * The vertex associated to this node.
   * Should be kept this information?
   */
  private Vertex vertex;
  
  private int vertexIndexIn3dTriangulation;
  
  /**
   * Construct a meshfree node.
   */
  public MeshfreeNode() {
    super();
    // TODO Auto-generated constructor stub
  }

  /**
   * Construct a meshfree node starting from its 
   * point.
   * @param p the point of the meshfree node
   */
  public MeshfreeNode(IPoint3d p) {
    super(p);
    // TODO Auto-generated constructor stub
  }
  
  /**
   * Constructs a meshfree node from the 
   * vertex associated to it.
   * @param ver the vertex associated to the node
   */
  public MeshfreeNode(Vertex ver) {
    super(ver.getCoords());
    this.vertex = ver;
  }

  /**
   * Returns the dofs labels of this node.
   * @return the dofs labels of this node
   */
  public StringPointValues getDofLabels() {
    return dofLabels;
  }

  /**
   * Set the dofs labels of this meshfree node.
   * @param dofLabels the dofs labels to set
   */
  public void setDofLabels(StringPointValues dofLabels) {
    this.dofLabels = dofLabels;
  }

  /**
   * Returns the vertex associated to this node.
   * @return the vertex associated to this node
   */
  public Vertex getVertex() {
    return vertex;
  }

  /**
   * Set the vertex associated to this node.
   * @param vertex the vertex to set
   */
  public void setVertex(Vertex vertex) {
    this.vertex = vertex;
  }

/**
 * @return the vertexIndexIn3dTriangulation
 */
public int getVertexIndexIn3dTriangulation() {
	return vertexIndexIn3dTriangulation;
}

/**
 * @param vertexIndexIn3dTriangulation the vertexIndexIn3dTriangulation to set
 */
public void setVertexIndexIn3dTriangulation(int vertexIndexIn3dTriangulation) {
	this.vertexIndexIn3dTriangulation = vertexIndexIn3dTriangulation;
}
  
  
  
  

}
