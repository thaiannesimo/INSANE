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
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * A class representing a L3/2-scheme for support nodes selection in
 * one-dimensional problems, that should be used in combination with (1D) PIM
 * models based on line background cells. For boundary points, the support
 * domain is build using the nodes lying on the vertices of the background cell
 * (edge) where the integration point is contained in. For interior integrations
 * points, in addition to the vertices of the host cell, the left vertex of the
 * left neighbour edge or the right vertex of the right neighbour edge is also
 * added to the support domain, depending where the vertex associated to the
 * point of interest is placed. Each integration point is a vertex of a (1D)
 * smoothing domain
 * @author Felipe Pereira
 * @since may 2021
 * @version may 2021
 */
public class L3_2Scheme extends SupportNodesStrategy {

	// L3_2Scheme stands for line cell-based scheme
	// For an interior point three nodes are selected, and for a
	// boundary point only two nodes are selected.
	@Override
	public void findSupportDomain(SupportDomain sd, HalfEdgeDataStructure domainTopology) {

		Vertex vertex = (Vertex) sd.getDegeneration().getMeshFreeValues().get(Degeneration.VERTEX);
		Edge edge = (Edge) sd.getDegeneration().getMeshFreeValues().get(Degeneration.EDGE);
    
		if (vertex != null && edge != null) {
		  
	    Vertex edgeVertexLeft = edge.getLeftHalfEdge().getVertex();
	    Vertex edgeVertexRight = edge.getRightHalfEdge().getVertex();
			//Getting the vertices of the edge and adding them to the support domain. 
			//In this case the edge is coincident with the background cell
			sd.addNode((MeshfreeNode) edgeVertexLeft.getValue(MeshfreeModel.NODE));
			sd.addNode((MeshfreeNode) edgeVertexRight.getValue(MeshfreeModel.NODE));

			/*
			 * Checking if the edge is a boundary edge, that is if one 
			 * of its vertex lies on the boundary of the domain.
			 */
			boolean isOuter = false;
			
			if(domainTopology.getFaces(edgeVertexLeft).size() > 1 ||
			    domainTopology.getFaces(edgeVertexRight).size() > 1) {
				isOuter = true;
			}
			/*
			 * Getting the vertices from the edge(s) that the variable 'vertex' belongs
			 * to. and adding them to the support nodes list.For an interior vertex on
			 * the beam domain, two vertices will be added. For a boundary vertex only
			 * one will be added.
			 */

			if(!isOuter) {
				Iterator<Edge> edgesList = domainTopology.getEdges(vertex).iterator();
				while (edgesList.hasNext()) {
					Edge auxEdge = edgesList.next();
					if(!(edge.equals(auxEdge))) {

						//Getting the left vertex of the left edge or the right vertex of the right edge and
						//adding to the support domain
						if(!(sd.getNodesList().contains(auxEdge.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE)))) {
							sd.addNode((MeshfreeNode) auxEdge.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
						}
						if(!(sd.getNodesList().contains(auxEdge.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE)))) {
							sd.addNode((MeshfreeNode) auxEdge.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
						}

					}
				}
			}
		} else {
			//Code for the support domain associated to a distributed load
			
			//Find the vertex associated to the integration point 
			IPoint3d ip = sd.getDegeneration().getRepresentation().getCartesianCoords();
			Vertex ipVertex = domainTopology.getVertex(ip);
			
			if(ipVertex == null) {
			  ArrayList<Vertex> vertices = findEdgeVertices(ip, domainTopology);
			  sd.addNode((MeshfreeNode) vertices.get(0).getValue(MeshfreeModel.NODE));
			  sd.addNode((MeshfreeNode) vertices.get(1).getValue(MeshfreeModel.NODE));
			  
			}else {
			//Find the two edges at this vertex 
			
			/*
			 * If the Gauss-Lobatto quadrature with two points is not sufficient, 
			 * the one with three points has an integration point inside an edge. 
			 * This case should be detected once the getVertex method finds no vertex 
			 * associated to the integration point. For this central integration points 
			 * try to find the nodes that bound the edge and use only these two as support nodes. 
			 */
			
			//Added by Felipe from here========================================================
			//=================================================================================
			
			//"Find the vertex associated to the integration point"  Is this the same vertex already
			//known from the xml file?
			
			
		//Getting the vertices of the edge and adding them to the support domain. 
      //In this case the edge is coincident with the background cell
    //  sd.addNode((MeshfreeNode) edge.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
   //   sd.addNode((MeshfreeNode) edge.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE));

      /*
       * Checking if the edge is a boundary edge, that is if one 
       * of its vertex lies on the boundary of the domain.
       */
     // boolean isOuter = false;
     // if(domainTopology.getEdges(edge.getLeftHalfEdge().getVertex()).size() == 1 ||
        //  domainTopology.getEdges(edge.getRightHalfEdge().getVertex()).size() == 1 || 
         // domainTopology.getFaces(edge.getLeftHalfEdge().getVertex()).size() > 1 ||
         // domainTopology.getFaces(edge.getRightHalfEdge().getVertex()).size() > 1){
       // isOuter = true;
     // }  

      /*
       * Getting the vertices from the edge(s) that the variable 'vertex' belongs
       * to. and adding them to the support nodes list.For an interior vertex on
       * the beam domain, two vertices will be added. For a boundary vertex only
       * one will be added.
       */

     // if(!isOuter) {
        Iterator<Edge> edgesList = domainTopology.getEdges(ipVertex).iterator();
        while (edgesList.hasNext()) {
          Edge auxEdge = edgesList.next();
          //if(!(edge.equals(auxEdge))) {

            //Getting the left vertex of the left edge or the right vertex of the right edge and
            //adding to the support domain
            if(!(sd.getNodesList().contains(auxEdge.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE)))) {
              sd.addNode((MeshfreeNode) auxEdge.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
            }
            if(!(sd.getNodesList().contains(auxEdge.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE)))) {
              sd.addNode((MeshfreeNode) auxEdge.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
            }

          //}
        }
    //  }
			
		}
		}

	}// End of method findSupportDomain
	
	
	   public ArrayList<Vertex> findEdgeVertices(IPoint3d ip, HalfEdgeDataStructure domainTopology){
	     double distance = domainTopology.getVerticesList().get(0).distanceTo(domainTopology.getVerticesList().get(1));
	     double checkDist;
	     ArrayList<Vertex> vertices = new ArrayList<Vertex>();
	     int count = 0;
	     
	     Iterator<Vertex> vertexList = domainTopology.getVerticesList().iterator();
	     while (vertexList.hasNext()) {
	        Vertex auxVertex = vertexList.next();
	        checkDist = auxVertex.getCoords().distance(ip);
	        if(distance > checkDist) {
	              vertices.add(auxVertex);
	              count++;
	        }
	        if(count == 2) {
	            return vertices;
	        }
	     }
	     return null;
	   }
}
