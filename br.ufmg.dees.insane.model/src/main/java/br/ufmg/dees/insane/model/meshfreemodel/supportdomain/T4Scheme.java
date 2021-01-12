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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel_3D;
import br.ufmg.dees.insane.model.meshfreemodel.TriangulationDataStructure3D;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;

/**
 * A class representing a T4-scheme for support nodes selection. That should be 
 * used in combination with the cell-based smoothed point interpolation method 
 * (CS-PIM) for plane models.
 * <p>
 * In the  CS-PIM, the integration points on the boundary of each smoothing 
 * domain can lie inside a background cell or on the boundary between 
 * background cells. If the integration point is on a boundary between two
 * background cells, the support nodes are chosen as follows:
 * <ul>
 * <li>the three nodes lying on the vertices of the triangular 
 * background cell containing the smoothing domain
 * </li>
 * <li>the additional node lying on the vertex of other 
 * triangular background cell 
 * </li>
 * </ul>
 * If the integration point is within a triangular background cell, only the 
 * three nodes lying on the vertices of this cell are used as support nodes; 
 * in this case the selection reduces to a T3-scheme.
 * 
 * @author Samir Silva Saliba, Lapo Gori
 * @since June 2020
 */

public class T4Scheme extends SupportNodesStrategy {

	@Override
	public void findSupportDomain(SupportDomain sd, HalfEdgeDataStructure domainTopology) {

		/*
		 * The method constructs the support domain considering the face and the 
		 * edge associated to this integration point. First, it adds to the support 
		 * domain the three nodes lying on the vertices of the face associated to the 
		 * integration point. If the integration point lies on an edge, an additional 
		 * node is added, the one lying on the vertex opposing the edge and belonging 
		 * to the other face sharing the edge.
		 */
		
		//The face where the degeneration belongs to
		Face face = (Face) sd.getDegeneration().getMeshFreeValues().get(Degeneration.FACE);
		
		if (face == null) {
			throw new UnsupportedOperationException("The support domain doesn't have an associated face");
		}

		for (Vertex faceVertex : face.getVertices() ) {
			sd.addNode((MeshfreeNode) faceVertex.getValue(MeshfreeModel.NODE));
		}
		
		if (sd.getDegeneration().getMeshFreeValues().containsKey(Degeneration.EDGE)) {
			Edge edge = (Edge) sd.getDegeneration().getMeshFreeValues().get(Degeneration.EDGE);
			for (Face otherFace : domainTopology.getFaces(edge)) {
				if (!otherFace.getId().equals(face.getId())) {
					for (Vertex otherFaceVertex : otherFace.getVertices()) {
						if ( (!otherFaceVertex.getId().equals(edge.getVStart().getId())) && 
								(!otherFaceVertex.getId().equals(edge.getVEnd().getId()))) {
							sd.addNode((MeshfreeNode) otherFaceVertex.getValue(MeshfreeModel.NODE));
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
				+ T4Scheme.class.getSimpleName() + " is not available " 
				+ "for three-dimensional models");
	}
}
