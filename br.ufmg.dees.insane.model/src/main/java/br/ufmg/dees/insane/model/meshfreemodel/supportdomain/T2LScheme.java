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
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel_3D;
import br.ufmg.dees.insane.model.meshfreemodel.TriangulationDataStructure3D;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.stream.Collectors;

/**
 * A class representing a T2L-scheme for support node selection. This 
 * class should be used in combination with plane PIM models. 
 * @author Samir Silva Saliba
 * @since December 2019
 */

public class T2LScheme extends SupportNodesStrategy {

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
      } //End if condition on face ID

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
      List<Vertex> vertex2l = this.findVertex2L(face, domainTopology);
      for (Vertex vertexFace : vertex2l) {
        sd.addNode((MeshfreeNode) vertexFace.getValue(MeshfreeModel.NODE));
      }
    } else {
      /*
       * If an edge is found use the vertices belonging to the faces that contain such 
       * edge to form the support domain, otherwise check if the degeneration lies on a 
       * vertex.
       */
      if (isInsideEdge) {
        isInsideEdge = false;
//        Vertex vertexStart = edge.getVStart();
//        Vertex vertexEnd = edge.getVEnd();
        // If the edge is in a border, the support domain is only the two vertex
        if (edge.isOuter()) {
          List<Vertex> vertex2l = this.findVertex2L(face, domainTopology);
          for (Vertex vertexFace : vertex2l) {
            sd.addNode((MeshfreeNode) vertexFace.getValue(MeshfreeModel.NODE));
          }
//          ListIterator<Vertex> verticesFace = face.getVertices().listIterator();
//          while (verticesFace.hasNext()) {
//            Vertex vertexFace = (Vertex) verticesFace.next();
//            sd.addNode((MeshfreeNode) vertexFace.getValue(MeshfreeModel.NODE));
//          }
//          sd.addNode((MeshfreeNode) vertexStart.getValue(MeshfreeModel.NODE));
//          sd.addNode((MeshfreeNode) vertexEnd.getValue(MeshfreeModel.NODE));
        } else {
          Face faceLeft = edge.getLeftHalfEdge().getLoop().getFace();
          Face faceRight = edge.getRightHalfEdge().getLoop().getFace();
          List<Vertex> vertexLeft = this.findVertex2L(faceLeft, domainTopology);
          List<Vertex> vertex2l = this.findVertex2L(faceRight, domainTopology);
          for (Vertex vertexEdgeLeft : vertexLeft) {
            vertex2l.add(vertexEdgeLeft);
          }
          vertex2l = vertex2l.stream().distinct().collect(Collectors.toList());
          for (Vertex vertex : vertex2l) {
            sd.addNode((MeshfreeNode) vertex.getValue(MeshfreeModel.NODE));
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
          //Read the edges that contain this vertex
          List<Vertex> vertex2l = new ArrayList<Vertex>();
          ListIterator<Edge> edgesVertex = domainTopology.getEdges(vertex).listIterator();
          while (edgesVertex.hasNext()) {
            Edge edgeVertex = (Edge) edgesVertex.next();
            vertex2l.add(edgeVertex.getVStart());
            vertex2l.add(edgeVertex.getVEnd());
          }
          vertex2l = vertex2l.stream().distinct().collect(Collectors.toList());
          for (Vertex vertexVertex : vertex2l) {
            sd.addNode((MeshfreeNode) vertexVertex.getValue(MeshfreeModel.NODE));
          }
        } else {
          System.out.println("The degeneration doesn't belong to the geometrical model");
          throw new UnsupportedOperationException("The degeneration doesn't belong to the geometrical model");
        }
      }
    } //End if condition on boolean isInsideFace
  } //End of method findSupportDomain
  
  public List<Vertex> findVertex2L(Face face, HalfEdgeDataStructure domainTopology) {
    List<Vertex> vertex2l = new ArrayList<Vertex>();
    ListIterator<Vertex> verticesFace = face.getVertices().listIterator();
    while (verticesFace.hasNext()) {
      Vertex vertexFace = (Vertex) verticesFace.next();
      ListIterator<Edge> edgesFace = domainTopology.getEdges(vertexFace).listIterator();
      while (edgesFace.hasNext()) {
        Edge edgeFace = (Edge) edgesFace.next();
        vertex2l.add(edgeFace.getVStart());
        vertex2l.add(edgeFace.getVEnd());
      }
    }
    vertex2l = vertex2l.stream().distinct().collect(Collectors.toList());
    return vertex2l;
  }
  
  @Override
	public void findSupportDomain(SupportDomain sd, 
			TriangulationDataStructure3D domainTopology, 
			SmoothedPimMeshfreeModel_3D model) {
		throw new UnsupportedOperationException("The support nodes selection strategy " 
				+ T2LScheme.class.getSimpleName() + " is not available " 
				+ "for three-dimensional models");
	}
  
}
