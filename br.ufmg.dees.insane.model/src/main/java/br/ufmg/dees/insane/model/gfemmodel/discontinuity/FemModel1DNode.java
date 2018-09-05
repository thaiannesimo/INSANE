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

package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import br.ufmg.dees.insane.geometry.surface3d.Vertex;

/**
 * A class representing a one dimensional finite element node for surface discontinuity crack tip computations.
 * This class represents a FEM element node for 1D beam with flexural stiffness D on an elastic foundation of stiffness ks and is
 * used for crack propagation computations for an instance of class FemModel1DSurfaceDiscontinuityTip.
 * @author Kelson Wolff & Roque Pitangueira
 * @since April 2018
 */
public class FemModel1DNode {
  
  /**
   * The label of this node.
   */
  private int label;
  
  /**
   * The vertex containing the geometric information of this node.
   */
  private Vertex vertex;

  /**
   * The default constructor of the class FemModel1DNode.
   */
  public FemModel1DNode() {
    super();
    // TODO Auto-generated constructor stub
  }

  /**
   * Returns the label of this node.
   * @return the label
   */
  public int getLabel() {
    return label;
  }

  /**
   * Sets the label of this node.
   * @param label the label to set
   */
  public void setLabel(int label) {
    this.label = label;
  }

  /**
   * Returns the vertex containing the geometric information of this node.
   * @return the vertex
   */
  public Vertex getVertex() {
    return vertex;
  }

  /**
   * Sets the vertex containing the geometric information of this node.
   * @param vertex the vertex to set
   */
  public void setVertex(Vertex vertex) {
    this.vertex = vertex;
  }

  /* (non-Javadoc)
   * @see java.lang.Object#toString()
   */
  @Override
  public String toString() {
    return "FemModel1DNode [label=" + label + ", vertex=" + vertex + "]";
  }
}
