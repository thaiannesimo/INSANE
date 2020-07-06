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

package br.ufmg.dees.insane.model.meshfreemodel.supportdomain;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;

import java.util.ListIterator;

/**
 * A class representing a T4-scheme for support node selection. This 
 * class should be used in combination with plane PIM models. 
 * @author Samir Silva Saliba
 * @since June 2020
 */

public class T4Scheme extends SupportNodesStrategy {

  @Override
  public void findSupportDomain(SupportDomain sd, HalfEdgeDataStructure domainTopology) {
    /*
     * The method first verifies if there is a face of the topological 
     * structure associated to this integration point. If the point 
     * knows the face label, the support domain is created using the 
     * vertices of that face and the three adidtional vertices of the 
     * adjacent faces. If not, the method search in the topological 
     * structure the face where the point lies on.
     */

    //The degeneration of this support domain
    Degeneration dg = sd.getDegeneration();

    //Initialization of the face
    Face face = null;
    Edge edge = null;

    //Boolean for the condition of point inside the face
    boolean isInsideFace = false;
    boolean isInsideEdge = false;
    
    //Search for the face associated to this integration point
    if (dg.getMeshFreeValues().containsKey(Degeneration.FACE_ID)) {
      face = domainTopology.getFace((String) dg.getMeshFreeValues().get(Degeneration.FACE_ID));
      // Loop over the edges of the face
      ListIterator<Loop> loops = face.getLoopList().listIterator();
      while (loops.hasNext() && !isInsideEdge) {
        ListIterator<HalfEdge> halfEdges = loops.next().getHalfEdgeList().listIterator();
        while (halfEdges.hasNext() && !isInsideEdge) {
          edge = halfEdges.next().getEdge();
          //Check if the degeneration lies on the edge
          isInsideEdge = edge.isPointOnEdge(dg.getRepresentation().getCartesianCoords());
        }
      }
      
      if (!isInsideEdge) {
        isInsideFace = true;
      }
    } else {
      Vertex aux = new Vertex();
      aux.setCoords(dg.getRepresentation().getCartesianCoords());

      //Loop over the faces of the topological structure
      ListIterator<Face> faces = domainTopology.getFacesList().listIterator();
      while (faces.hasNext() && !isInsideFace) {
        face = faces.next();
        isInsideFace = aux.isInsideWn(face);
      }
    }
    /*
     * If a face is found use its vertices as support nodes of the degeneration, otherwise 
     * check if the degeneration lies on an edge. It also use as support nodes the three 
     * additional vertices of the adjacent faces.
     */
    if (isInsideFace) {
      System.out.println("T4 Scheme should be applied only with cell based smoothed point interpolation method");
      throw new UnsupportedOperationException("T4 Scheme should be applied only with cell based smoothed point interpolation method");
    } else {
      /*
       * If an edge is found use the vertices belonging to the faces that contain such 
       * edge to form the support domain, otherwise check if the degeneration lies on a 
       * vertex.
       */
      if (isInsideEdge) {
        isInsideEdge = false;
        // If the edge is in a border, the support domain is only the two vertex
        if (edge.isOuter()) {
          //Cycle over the loops
          ListIterator<Loop> loops = face.getLoopList().listIterator();
          while (loops.hasNext()) {
            //Cycle over the half-edges of each loop
            ListIterator<HalfEdge> halfEdges = loops.next().getHalfEdgeList().listIterator();
            while (halfEdges.hasNext()) {
              sd.addNode((MeshfreeNode) halfEdges.next().getVertex().getValue(MeshfreeModel.NODE));
            }
          }
        } else {
          Face faceLeft = edge.getLeftHalfEdge().getLoop().getFace();
          Face faceRight = edge.getRightHalfEdge().getLoop().getFace();
          
          sd.addNode((MeshfreeNode) edge.getVStart().getValue(MeshfreeModel.NODE)); 
          sd.addNode((MeshfreeNode) edge.getVEnd().getValue(MeshfreeModel.NODE));
          
          for (Vertex vLeft : faceLeft.getVertices()) {
            if(!vLeft.equals(edge.getVStart()) && !vLeft.equals(edge.getVEnd())) {
              sd.addNode((MeshfreeNode) vLeft.getValue(MeshfreeModel.NODE)); 
            }
          }
          
          for (Vertex vRight : faceRight.getVertices()) {
            if(!vRight.equals(edge.getVStart()) && !vRight.equals(edge.getVEnd())) {
              sd.addNode((MeshfreeNode) vRight.getValue(MeshfreeModel.NODE)); 
            }
          }
          
        }
      } else {
        System.out.println("T4 Scheme should be applied only with cell based smoothed point interpolation method");
        throw new UnsupportedOperationException("T4 Scheme should be applied only with cell based smoothed point interpolation method");
      }
    } //End if condition on boolean isInsideFace
  } //End of method findSupportDomain
  
}
