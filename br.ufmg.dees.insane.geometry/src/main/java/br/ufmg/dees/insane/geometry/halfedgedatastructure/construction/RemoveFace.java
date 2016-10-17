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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;

/**
 * This class remove a face.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 15 out 2008
 */
public class RemoveFace {

  private HalfEdgeDataStructure dataStructure;

  /**
   * This class constructor.
   * 
   * @param dataStructure the half-edge data structure
   */
  public RemoveFace(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;

  }

  /**
   * Removes a face the planar subdivision by its id.
   * 
   * @param faceId the id of the face
   */
  public void removeFace(String faceId) {
    this.dataStructure.removeFace(faceId);
  }
}
