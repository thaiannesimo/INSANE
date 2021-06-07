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
 * A class representing a L4/2-scheme for support nodes selection in one-dimensional problems,
 * that should be used in combination with (1D) PIM models based on line 
 * background cells. For boundary points, the support domain is build using the nodes lying on 
 * the vertices of the background cell (edge) where the integration points is 
 * contained in. For interior points, in addition to the vertices of the host cell, the left vertix
 * of the left neighbour edge and the right vertix of the right neighbour edge are also added to the support domain.
 * Each integration point (a point inside the background cell) is a vertex of a (1D) smoothing domain 
* @author Felipe Pereira
* @since may 2021
* @version may 2021
*/
public class L4_2Scheme extends SupportNodesStrategy  {
  
//L4_2Scheme stands for line cell-based scheme
  @Override
  public void findSupportDomain(SupportDomain sd, HalfEdgeDataStructure domainTopology) {
    
    Edge edge = (Edge) sd.getDegeneration().getMeshFreeValues().get(Degeneration.EDGE);

    if (edge == null) {
      throw new UnsupportedOperationException("The support domain doesn't have an associated edge");
    }
   
   //Getting the vertices of the edge and adding them to the support domain. 
    //In this case the edge is coincident with the background cell
    sd.addNode((MeshfreeNode) edge.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
    sd.addNode((MeshfreeNode) edge.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
    
     /*
      * Checking if the edge is a boundary edge, that is if one 
      * of its vertex lies on the boundary of the domain.
      */
     boolean isOuter = false;
     if(domainTopology.getEdges(edge.getLeftHalfEdge().getVertex()).size() == 1 ||
       domainTopology.getEdges(edge.getRightHalfEdge().getVertex()).size() == 1 ||
       domainTopology.getFaces(edge.getLeftHalfEdge().getVertex()).size() > 1 ||
       domainTopology.getFaces(edge.getRightHalfEdge().getVertex()).size() > 1){
       isOuter = true;
       }    
     //edge.isOuterEdge() did not work!

     /*
      * If the background cell is not a boundary cell, the two additional 
      * nodes of the two cells that share a node with this cell are added to the 
      * support domain. 
      */
     if(!isOuter) {
       ArrayList<Vertex> vertices = new ArrayList();
       ArrayList<Vertex> auxVertices = new ArrayList();
       //Adding the current edge in the edges list and their vertices in the
       //vertices list
       vertices.add(edge.getLeftHalfEdge().getVertex());
       vertices.add(edge.getRightHalfEdge().getVertex());
       //Getting the edges of the related to each vertex of the vertices list
       for(Vertex vertex : vertices) {
       Iterator<Edge> edgesList = domainTopology.getEdges(vertex).iterator();
       while (edgesList.hasNext()) {
         Edge edgeAux = new Edge();
         edgeAux = edgesList.next();
         if(!(edge.equals(edgeAux))) {
           //Getting the left vertex of the left edge and the right vertex of the right edge and
           //adding both to the support domain
           auxVertices.add(edgeAux.getLeftHalfEdge().getVertex());
           auxVertices.add(edgeAux.getRightHalfEdge().getVertex());
           //sd.addNode((MeshfreeNode) edgeAux.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
           //sd.addNode((MeshfreeNode) edgeAux.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
         }
         

     } //End of while loop
    }//End of for loop    
    for(Vertex vertex:auxVertices) {
      if(!(vertex.equals(vertices.get(0)) || vertex.equals(vertices.get(1)))) {
        sd.addNode((MeshfreeNode) vertex.getValue(MeshfreeModel.NODE));
      }
    }

   }//End of the if
 
     
  }//End of method findSupportDomain

  //How this process was performed before the current version
  /*
   * if(!isOuter) { ArrayList<Vertex> vertices = new ArrayList(); //Adding the
   * current edge in the edges list and their vertices in the //vertices list
   * vertices.add(edge.getLeftHalfEdge().getVertex());
   * vertices.add(edge.getRightHalfEdge().getVertex()); //Getting the edges of
   * the related to each vertex of the vertices list for(Vertex vertex :
   * vertices) { Iterator<Edge> edgesList =
   * domainTopology.getEdges(vertex).iterator(); while (edgesList.hasNext()) {
   * Edge edgeAux = new Edge(); edgeAux = edgesList.next();
   * if(edge.equals(edgeAux)) { //Do nothing! } else {
   * 
   * //Getting the left vertex of the left edge and the right vertex of the
   * right edge and //adding both to the support domain
   * sd.addNode((MeshfreeNode)
   * edgeAux.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
   * sd.addNode((MeshfreeNode)
   * edgeAux.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE)); }
   * 
   * 
   * } //End of while loop }//End of for loop
   * 
   * 
   * }//End of the if
   */
}
