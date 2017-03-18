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

package br.ufmg.dees.insane.model.meshfreemodel.topology;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;

/**
 * A class representing the nodal distribution strategy for a 
 * meshfree model.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public abstract class NodalDistribution {
  
  /**
   * The original data structure of the model, on which the 
   * nodal generation will be performed.
   */
  private HalfEdgeDataStructure originalHalfEdgeDataStructure;
  
  /**
   * The new data structure after the triangulation.
   */
  private HalfEdgeDataStructure newHalfEdgeDataStructure;
  
  
  public NodalDistribution() {
    // TODO Auto-generated constructor stub
  }
  
  public NodalDistribution(HalfEdgeDataStructure dataStructure) {
    this.originalHalfEdgeDataStructure = dataStructure;
  }
  
  /**
   * Returns the original data structure of the model.
   * @return the original data structure of the model
   */
  public HalfEdgeDataStructure getOriginalHalfEdgeDataStructure() {
    return originalHalfEdgeDataStructure;
  }

  /**
   * Set the original data structure of the model.
   * @param originalHalfEdgeDataStructure the data structure to set
   */
  public void setOriginalHalfEdgeDataStructure(HalfEdgeDataStructure originalHalfEdgeDataStructure) {
    this.originalHalfEdgeDataStructure = originalHalfEdgeDataStructure;
  }

  /**
   * Returns the new data structure of the model.
   * @return the new data structure of the model.
   */
  public HalfEdgeDataStructure getNewHalfEdgeDataStructure() {
    return newHalfEdgeDataStructure;
  }

  /**
   * Set the new data structure of the model.
   * @param newHalfEdgeDataStructure the new data structure to set
   */
  public void setNewHalfEdgeDataStructure(HalfEdgeDataStructure newHalfEdgeDataStructure) {
    this.newHalfEdgeDataStructure = newHalfEdgeDataStructure;
  }

  /**
   * Generates the field nodes of the domain.
   */
  public abstract void generateNodes();

}
