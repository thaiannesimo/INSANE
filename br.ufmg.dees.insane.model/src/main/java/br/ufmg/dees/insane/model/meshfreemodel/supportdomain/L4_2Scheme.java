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

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a L4/2-scheme for support nodes selection in one-dimensional problems,
 * that should be used in combination with (1D) PIM models based on line 
 * background cells. For boundary edges, the support domain is build using the nodes lying on 
 * the vertices of the background cell (edge) where the integration points is 
 * contained in. For interior node, in addition to the vertices of the host cell, the left vertix
 * of the left edge and the right vertix of the right edge are also added to the support domain.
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

   //Getting the vertices of the edge and adding the vertices of the current edge to the 
    //support domain. In this case the edge is coincident with the background cell
     sd.addNode((MeshfreeNode) edge.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
     sd.addNode((MeshfreeNode) edge.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
    
     /*
      * Checking if the edge is a boundary edge, that is if one 
      * of its vertex lies on the boundary of the domain.
      */
     //edge.isOuterEdge() did not work!
     boolean isOuter = false;
     int countAux = 0;
     for(Edge edgeTest : domainTopology.getEdgesList()) {
       if(edge.getId().equals(edgeTest.getId())) {
         if((countAux == 0 || countAux == (domainTopology.getEdgesList().size() - 1))) {
           isOuter = true;
         }
         break; //Stop the loop when reach the current edge inside the edge's list
       }
       countAux++;
       
     }
     
     
     /*
      * If the background cell is not a boundary cell, the three additional 
      * nodes of the three cells that share an edge with this cell are added to the 
      * support domain. 
      */
     if (!isOuter) {
       Edge edgeLeft = new Edge();
       Edge edgeRight = new Edge();
       
       int count1 = 0;
       //Search for the position of the current edge in the list of edges
       //of the model
      for(Edge edgeAux : domainTopology.getEdgesList()){
        if(edgeAux.getId().equals(edge.getId())) {
          break;       
        }    
        count1++;
      }
      int count2 = 0;
      for(Edge edgeAux : domainTopology.getEdgesList()){
      //Getting the edge on the left of the current edge
      if(count2 == (count1 - 1)) {
      edgeLeft = edgeAux;      
     }
      if(count2 == (count1 + 1)) {
      //Getting the edge on the right of the current edge
      edgeRight = edgeAux;
      break;
     }
      count2++;
     }
      
    //Getting the left vertix of the left edge and the right vertix of the right edge and
     //adding both to the support domain 
     sd.addNode((MeshfreeNode) edgeLeft.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
     sd.addNode((MeshfreeNode) edgeRight.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
      
   }
 
     
  }//End of method findSupportDomain


}
