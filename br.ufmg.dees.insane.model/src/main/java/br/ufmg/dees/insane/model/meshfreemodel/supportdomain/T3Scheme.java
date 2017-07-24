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

import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;

/**
 * A class representing a T3-scheme for support node selection. This 
 * class should be used in combination with plane PIM models. 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class T3Scheme extends SupportNodesStrategy {

  @Override
  public void findSupportDomain(SupportDomain sd, HalfEdgeDataStructure domainTopology) {
    /*
     * The method first verifies if there is a face of the topological 
     * structure associated to this integration point. If the point 
     * knows the face label, the support domain is created using the 
     * vertices of that face. If not, the method search in the topological 
     * structure the face where the point lies on.
     */

    //The degeneration of this support domain
    Degeneration dg = sd.getDegeneration();
    
    //Initialization of the face
    Face face = null;

    //Search for the face associated to this integration point
    if (dg.getMeshFreeValues().containsKey(Degeneration.FACE_ID)) {
      face = domainTopology.getFace((String) dg.getMeshFreeValues().get(Degeneration.FACE_ID));
    } else {
      Vertex aux = new Vertex();
      aux.setCoords(dg.getRepresentation().getCartesianCoords());
      //Boolean for the condition of point inside the face
      boolean isInsideFace = false;
      //Loop over the faces of the topological structure
      ListIterator<Face> faces = domainTopology.getFacesList().listIterator();
      while (faces.hasNext() && !isInsideFace) {
        face = faces.next();
        isInsideFace = aux.isInsideWn(face);
      }
      
      //If a face is not found (isInside = false), check if the degeneration lies on an edge
      if (!isInsideFace) {
        
      }
      
    }

    //Cycle over the loops
    ListIterator<Loop> loops = face.getLoopList().listIterator();
    while (loops.hasNext()) {
      //Cycle over the half-edges of each loop
      ListIterator<HalfEdge> halfEdges = loops.next().getHalfEdgeList().listIterator();
      while (halfEdges.hasNext()) {
        sd.addNode((MeshfreeNode) halfEdges.next().getVertex().getValue(MeshfreeModel.NODE));
      }
    }
  }
}
