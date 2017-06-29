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

package br.ufmg.dees.insane.model.physicalModel;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;

/**
 * A class representing a generic physical model, composed by 
 * a geometry and a set of attributes.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PhysicalModel {
  
  /**
   * The half-edge data structure representing the geometry 
   * of this physical model.
   */
  private HalfEdgeDataStructure heds;

  /**
   * 
   */
  public PhysicalModel() {
    // TODO Auto-generated constructor stub
  }

  /**
   * Returns the half-edge data structure representing the 
   * geometry of this physical model.
   * @return the half-edge data structure representing the geometry of this physical model
   */
  public HalfEdgeDataStructure getHeds() {
    return heds;
  }

  /**
   * Set the half-edge data structure representing the geometry of this physical model
   * @param heds the half-edge data structure to set
   */
  public void setHeds(HalfEdgeDataStructure heds) {
    this.heds = heds;
  }

}
