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
 * A class representing a T6/3-scheme for support node selection. This 
 * class should be used in combination with plane PIM models. 
 * @author Lapo Gori
 * @since september 2017
 * TODO 
 */
public class T6_3Scheme extends SupportNodesStrategy {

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

    //Boolean for the condition of point inside the face
    boolean isInsideFace = false;

    //Search for the face associated to this integration point
    if (dg.getMeshFreeValues().containsKey(Degeneration.FACE)) {
//      face = domainTopology.getFace((String) dg.getMeshFreeValues().get(Degeneration.FACE_ID));
    	face = (Face) dg.getMeshFreeValues().get(Degeneration.FACE);
      isInsideFace = true;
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

      /*
       * Boolean variable that indicates if am half-edge is on the boundary. If 
       * one of the half-edges of the face is on the bounday, only three nodes 
       * are considered fo this face.
       */
      boolean isOuter = false;

      //Search for the first three nodes
      //Cycle over the loops
      ListIterator<Loop> loops = face.getLoopList().listIterator();
      while (loops.hasNext()) {
        //Cycle over the half-edges of each loop
        ListIterator<HalfEdge> halfEdges = loops.next().getHalfEdgeList().listIterator();
        while (halfEdges.hasNext()) {
          //The current half-edge
          HalfEdge halfEdge = halfEdges.next();
          sd.addNode((MeshfreeNode) halfEdge.getVertex().getValue(MeshfreeModel.NODE));

          if (halfEdge.isOuter()) {
            isOuter = true;
          }

        }
      }

      if (!isOuter) {
        //Search for the additional nodes
        loops = face.getLoopList().listIterator();
        while (loops.hasNext()) {
          //Cycle over the half-edges of each loop
          ListIterator<HalfEdge> halfEdges = loops.next().getHalfEdgeList().listIterator();
          while (halfEdges.hasNext()) {

            //The current half-edge
            HalfEdge halfEdge = halfEdges.next();

            //Get the corresponding edge
            Edge edge = halfEdge.getEdge();

            Face newFace = null;

            //Get the face associated to this edge that is not the current face
            ListIterator<Face> edgeFaces = domainTopology.getFaces(edge).listIterator();
            while (edgeFaces.hasNext()) {
              newFace = edgeFaces.next();
              if (!(newFace == face)) {
                break;
              } else {
                newFace = null;
              }
            }

            //Get the node of the new face
            ListIterator<Loop> newLoops = newFace.getLoopList().listIterator();
            while (newLoops.hasNext()) {
              //Cycle over the half-edges of each loop
              ListIterator<HalfEdge> newHalfEdges = newLoops.next().getHalfEdgeList().listIterator();
              while (newHalfEdges.hasNext()) {
                //The current half-edge
                HalfEdge newHalfEdge = newHalfEdges.next();
                if (!(sd.getNodesList().contains((MeshfreeNode) newHalfEdge.getVertex().getValue(MeshfreeModel.NODE)))) {
                  sd.addNode((MeshfreeNode) newHalfEdge.getVertex().getValue(MeshfreeModel.NODE));
                }
              }
            } //End cycle on the new loops
          } //End cycle on the face half-edges
        } //End cycle on the face loops
      }

    } else {

      boolean isInsideEdge = false;
      //Loop over the edges of the topological structure
      ListIterator<Edge> edges = domainTopology.getEdgesList().listIterator();
      Edge edge = null;
      while (edges.hasNext() && !isInsideEdge) {
        edge = edges.next();
        //Check if the degeneration lies on the edge
        isInsideEdge = edge.isPointOnEdge(dg.getRepresentation().getCartesianCoords());
      } //End if condition on face ID

      /*
       * If an edge is found use the vertices belonging to the faces that contain such 
       * edge to form the support domain, otherwise check if the degeneration lies on a 
       * vertex.
       */
      if (isInsideEdge) {
        //Iteration over the list of faces containing this edge
        ListIterator<Face> edgeFaces = domainTopology.getFaces(edge).listIterator();
        Face edgeFace;
        while (edgeFaces.hasNext()) {
          edgeFace = edgeFaces.next();
          //Cycle over the loops of this face
          ListIterator<Loop> loops = edgeFace.getLoopList().listIterator();
          while (loops.hasNext()) {
            //Cycle over the half-edges of each loop
            ListIterator<HalfEdge> halfEdges = loops.next().getHalfEdgeList().listIterator();
            while (halfEdges.hasNext()) {
              sd.addNode((MeshfreeNode) halfEdges.next().getVertex().getValue(MeshfreeModel.NODE));
            }
          }
        }
      } else {

        boolean isOnVertex = false;
        //Loop over the vertices of the topological structure
        ListIterator<Vertex> vertices = domainTopology.getVerticesList().listIterator();
        Vertex vertex = null;
        while (vertices.hasNext() && !isOnVertex) {
          vertex = vertices.next();
          //Check if the degeneration and this vertex coincide
          isOnVertex = dg.getRepresentation().getCartesianCoords().isTheSame(vertex.getCoords());
        }

        /*
         * If a vertex is found use that vertex and the vertices belonging to the faces 
         * that share the vertex to form the support domain.
         */
        if (isOnVertex) {
          //Adding this vertex to the support domain
          sd.addNode((MeshfreeNode) vertex.getValue(MeshfreeModel.NODE));
          //Read the edges that contain this vertex
          ListIterator<Edge> vertexEdges = domainTopology.getEdges(vertex).listIterator();
          Edge vertexEdge;
          while (vertexEdges.hasNext()) {
            vertexEdge = vertexEdges.next();
            //Reading the vertices of this edge
            Vertex v1 = vertexEdge.getVStart();
            Vertex v2 = vertexEdge.getVEnd();
            //Adding the proper edge to the support domain
            if (v1.isTheSame(vertex)) {
              sd.addNode((MeshfreeNode) v2.getValue(MeshfreeModel.NODE));
            } else {
              sd.addNode((MeshfreeNode) v1.getValue(MeshfreeModel.NODE));
            }
          } 
        } else {
          System.out.println("The degeneration doesn't belong to the geometrical model");
          throw new UnsupportedOperationException("The degeneration doesn't belong to the geometrical model");
        }

      }

    } //End if condition on boolean isInsideFace

  } //End of method findSupportDomain


}
