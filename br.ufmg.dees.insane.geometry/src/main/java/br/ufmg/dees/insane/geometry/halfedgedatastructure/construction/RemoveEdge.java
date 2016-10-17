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
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import java.util.ArrayList;

/**
 * This class remove an edge.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 15 out 2008
 */
public class RemoveEdge {

  private HalfEdgeDataStructure dataStructure;
  private ArrayList<Face> facesList = new ArrayList<Face>();
  private Edge edge;
  private Face face;

  /**
   * This class constructor.
   * 
   * @param dataStructure the half-edge data structure
   */
  public RemoveEdge(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;

  }

  /**
   * Removes an edge of the planar subdivision by its id.
   * 
   * @param edgeId the id of the edge
   */
  public void removeEdge(String edgeId) {
    // picking the edge
    for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
      if ((dataStructure.getEdgesList().get(i).getId().trim()).equals(edgeId)) {
        edge = dataStructure.getEdgesList().get(i);

        RemoveVertex opKV = new RemoveVertex(dataStructure);

        // deleting the control points associated with this edge
        Curve curve = edge.getShapeCurve();
        if (curve instanceof Circle) {
          opKV.removeVertexOnly(edge.getCenter().getId());
        } else if (curve instanceof Arc) {

          // CONSERTAR DELETAR 2 CURVA
          opKV.removeVertexOnly(edge.getCenter().getId());
        } else if (curve instanceof QuadraticCurve) {
          opKV.removeVertexOnly(edge.getControl1().getId());
        } else if (curve instanceof CubicCurve) {
          opKV.removeVertexOnly(edge.getControl1().getId());
          opKV.removeVertexOnly(edge.getControl2().getId());
        }

        // deleting the faces that contain this edge
        facesList = dataStructure.getFacesWithTheEdge(edge);
        for (int j = 0; j < facesList.size(); j++) {
          RemoveFace opKF = new RemoveFace(dataStructure);
          face = facesList.get(j);
          opKF.removeFace(face.getId());
        }

        // deleting this edge
        if (edge != null) {
          dataStructure.getEdgesList().remove(edge);
        }
      }
    }
  }

  /**
   * Removes only the edge by its id.
   * 
   * @param edgeId the id of the edge
   */
  public void removeEdgeOnly(String edgeId) {
    for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
      if ((dataStructure.getEdgesList().get(i).getId().trim()).equals(edgeId)) {
        edge = dataStructure.getEdgesList().get(i);
        // RemoveVertex opKV = new RemoveVertex(dataStructure);
        // Curve curve = edge.getShapeCurve();
        // if (curve instanceof Circle) {
        // opKV.
        // removeVertex(
        // dataStructure.
        // getEdge(edgeId).
        // getCenter().
        // getId());
        // } else if (curve instanceof Arc) {
        // opKV.removeVertex(dataStructure.getEdge(edgeId).getCenter().getId());
        // } else if (curve instanceof QuadraticCurve) {
        // opKV.removeVertex(dataStructure.getEdge(edgeId).getControl1().getId());
        // } else if (curve instanceof CubicCurve) {
        // opKV.removeVertex(dataStructure.getEdge(edgeId).getControl1().getId());
        // opKV.removeVertex(dataStructure.getEdge(edgeId).getControl2().getId());
        // }
        dataStructure.getEdgesList().remove(edge);
      }
    }
  }

}
