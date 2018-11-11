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

package br.ufmg.dees.insane.geometry.meshboundary;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;

/**
 * A class to represent a hole in a plane region.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna
 * @since February, 2015.
 */
public class Hole {

  private LinkedList<IPoint3d> boundaryNodes = new LinkedList<IPoint3d>();

  /**
   * The default constructor.
   * 
   * @param boundaryNodes The boundaryNodes to be set.
   */
  public Hole(LinkedList<IPoint3d> boundaryNodes) {
    super();
    this.boundaryNodes = boundaryNodes;
  }

  /**
   * Returns boundaryNodes.
   * @return boundaryNodes
   */
  public LinkedList<IPoint3d> getBoundaryNodes() {
    return boundaryNodes;
  }

  /**
   * Sets boundaryNodes.
   * @param boundaryNodes The boundaryNodes to be set
   */
  public void setBoundaryNodes(LinkedList<IPoint3d> boundaryNodes) {
    this.boundaryNodes = boundaryNodes;
  }

  /**
   * A method to check if a point is outside the boundary of the hole.
   * 
   * @param p The point to be checked.
   * @return true if the point is acceptable, false otherwise.
   */
  public boolean checkHole(IPoint3d p) {
    return !p.isPointInPolygon(boundaryNodes);
  }
}