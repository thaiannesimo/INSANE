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

import java.util.ListIterator;

/**
 * A class representing a T6/3-scheme for support nodes selection, that should 
 * be used in combination with plane PIM models based on triangular 
 * background cells. 
 * <p>
 * The support domain is built with two different strategies, depending 
 * on the position of the integration point with respect to the domain of the discrete model and 
 * to the background cells. 
 * <ol>
 * <li>
 * If the integration point is entirely within a background cell and that cells 
 * is not a boundary cell, the support domain is constituted by the three nodes lying 
 * on the vertices of that cell, and by the three additional nodes of the three cells 
 * that share an edge with that cell.
 * </li>
 * <li>
 * If the integration point lies on a boundary edge, the support domain is 
 * constituted by the three nodes of the cell where the point belongs to.
 * </li>
 * </ol> 
 * <p>
 * This scheme should be used only for integration points that are inside 
 * a background cell. In case of integration points lying on the boundary 
 * between two background cells, the T4-scheme should be used. 
 * @author Lapo Gori
 * @since september 2017
 * @version june 2020
 */
public class T6_3Scheme extends SupportNodesStrategy {

	@Override
	public void findSupportDomain(SupportDomain sd, HalfEdgeDataStructure domainTopology) {	
		
		Face face = (Face) sd.getDegeneration().getMeshFreeValues().get(Degeneration.FACE);
		
		if (face == null) {
			throw new UnsupportedOperationException("The support domain doesn't have an associated face");
		}

		//Adding the vertices of the current face to the support domain
		for (Vertex faceVertex : face.getVertices() ) {
			sd.addNode((MeshfreeNode) faceVertex.getValue(MeshfreeModel.NODE));
		}

		/*
		 * Checking if the face is a boundary face, that is if one 
		 * of its edges lies on the boundary of the domain.
		 */
		boolean isOuter = false;
		for (Loop loop : face.getLoopList()) {
			for (HalfEdge halfEdge : loop.getHalfEdgeList()) {
				if (halfEdge.isOuter()) {
					isOuter = true;
				}
			}
		}

		/*
		 * If the background cell is not a boundary cell, the three additional 
		 * nodes of the three cells that share an edge with this cell are added to the 
		 * support domain. 
		 */
		if (!isOuter) {
			//Search for the additional nodes
			for (Loop loop : face.getLoopList()) {

				for (HalfEdge halfEdge : loop.getHalfEdgeList()) {

					//Get the corresponding edge
					Edge edge = halfEdge.getEdge();

					Face newFace = null;

					//Get the face associated to this edge that is not the current face
					for (Face auxFace : domainTopology.getFaces(edge)) {
						if (!(auxFace.getId().equals(face.getId()))) {
							newFace = auxFace;
							break;
						} 
					}

					for (Loop newFaceLoop : newFace.getLoopList()) {
						for (HalfEdge newFaceHalfEdge : newFaceLoop.getHalfEdgeList()) {
							if (!(sd.getNodesList().contains((MeshfreeNode) newFaceHalfEdge.getVertex().getValue(MeshfreeModel.NODE)))) {
								sd.addNode((MeshfreeNode) newFaceHalfEdge.getVertex().getValue(MeshfreeModel.NODE));
							}
						}
					} 
				} 
			}
		}

	} //End of method findSupportDomain
	
	@Override
	public void findSupportDomain(SupportDomain sd, 
			TriangulationDataStructure3D domainTopology, 
			SmoothedPimMeshfreeModel_3D model) {
		throw new UnsupportedOperationException("The support nodes selection strategy " 
				+ T6_3Scheme.class.getSimpleName() + " is not available " 
				+ "for three-dimensional models");
	}


}
