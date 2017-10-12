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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;

import java.util.LinkedList;

/**
 * This class remove a hole and create a face.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 11 mai 2009
 */
public class RemoveHoleCreateFace {

  private HalfEdgeDataStructure dataStructure;

  /**
   * This class constructor.
   * 
   * @param dataStructure the half-edge data structure
   */
  public RemoveHoleCreateFace(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /**
   * Kills the hole and its loop, recreating the old face.
   * 
   * @param face the original face with the hole
   * @param loop the hole's loop
   * @return the original face without the hole
   */
  public Face removeHole(Face face, Loop loop) {
    RemoveVertex opKv = new RemoveVertex(dataStructure);
    RemoveEdge opKe = new RemoveEdge(dataStructure);

    LinkedList<Vertex> contourVList = dataStructure.getVertexFromLoop(face.getLoopList().get(0));
    LinkedList<Vertex> holeVList = dataStructure.getVertexFromLoop(loop);

    for (int i = 0; i < contourVList.size(); i++) {
      System.out.println("Contour Vertex (" + (i + 1) + "):" + contourVList.get(i).getId());
    }
    for (int i = 0; i < holeVList.size(); i++) {
      System.out.println("Hole Vertex (" + (i + 1) + "):" + holeVList.get(i).getId());
    }

    for (int i = 0; i < face.getLoopList().size(); i++) {
      if (face.getLoopList().get(i).equals(loop)) {
        for (int j = 0; j < face.getLoopList().get(i).getHalfEdgeList().size(); j++) {
          Edge e = face.getLoopList().get(i).getHalfEdgeList().get(j).getEdge();
          opKe.removeEdgeOnly(e.getId());
          Vertex v = face.getLoopList().get(i).getHalfEdgeList().get(j).getVertex();
          opKv.removeVertexOnly(v.getId());
        }
        face.getLoopList().remove(i);
      }
    }

    return face;

  }

  /**
   * Return the dataStructure.
   * 
   * @return the dataStructure
   */
  public HalfEdgeDataStructure getDataStructure() {
    return dataStructure;
  }

}
