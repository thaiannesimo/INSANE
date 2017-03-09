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
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * A class representing the topology of the boundary of 
 * the problem domain.
 * @author Lapo Gori
 * @since Mar 8, 2017
 *
 */
public class BoundaryTopology {
  
  /**
   * The data structure of the boundary.
   */
  private HalfEdgeDataStructure halfEdgeDataStr;

  /**
   * Returns the data structure of the boundary.
   * @return the data structure of the boundary
   */
  public HalfEdgeDataStructure getHalfEdgeDataStr() {
    return halfEdgeDataStr;
  }

  /**
   * Set the data structure of the boundary.
   * @param halfEdgeDataStr the data structure to set
   */
  public void setHalfEdgeDataStr(HalfEdgeDataStructure halfEdgeDataStr) {
    this.halfEdgeDataStr = halfEdgeDataStr;
  }
  
  /**
   * Check if the provided segment intersect the boundary.
   * @param sg a segment
   * @return true if the segment intersect the boundary, false otherwise
   */
  public boolean checkIntersection(Segment sg) {
    //TODO
    return false;
  }

}
