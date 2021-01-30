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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel_3D;
import br.ufmg.dees.insane.model.meshfreemodel.TriangulationDataStructure3D;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import CGAL.Kernel.Point_3;
import CGAL.Triangulation_3.CGAL_Triangulation_3;
import CGAL.Triangulation_3.Triangulation_3_Cell_handle;
import CGAL.Triangulation_3.Triangulation_3_Facet;
import CGAL.Triangulation_3.Triangulation_3_Vertex_handle;

/**
 * A class representing a T3-scheme for support nodes selection, that should 
 * be used in combination with plane PIM models based on triangular 
 * background cells. The support domain is build using the nodes lying on 
 * the vertices of the background cell where the integration point is 
 * contained in. 
 * <p>
 * This scheme should be used only for integration points that are inside 
 * a background cell. In case of integration points lying on the boundary 
 * between two background cells, the T4-scheme should be used. 
 * @author Lapo Gori
 * @since june 2017
 * @version june 2020
 */
public class T3Scheme extends SupportNodesStrategy {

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

	} //End of method findSupportDomain
	
	@Override
	public void findSupportDomain(SupportDomain sd, 
			TriangulationDataStructure3D domainTopology, 
			SmoothedPimMeshfreeModel_3D model) {
		
		Triangulation_3_Cell_handle containingTetrahedron = null;
		//Check if the point associated to the support domain lies on a boundary facet
		if (sd.getDegeneration().getMeshFreeValues().containsKey(Degeneration.FACE)) {
			int[] facet = (int[]) sd.getDegeneration().getMeshFreeValues().get(Degeneration.FACE);
			containingTetrahedron = domainTopology.getTetrahedron(facet[0]);
		} else if (sd.getDegeneration().getMeshFreeValues().containsKey(Degeneration.TETRAHEDRON)) {
			containingTetrahedron = domainTopology.getTetrahedron((int) sd.getDegeneration().getMeshFreeValues().get(Degeneration.TETRAHEDRON));
		} else {
			IPoint3d sdPoint = sd.getDegeneration().getRepresentation().getCartesianCoords();
			CGAL.Kernel.Point_3 cgalPoint = new Point_3(sdPoint.getX(), sdPoint.getY(), sdPoint.getZ());
			containingTetrahedron = domainTopology.getCgalTriangulation().locate(cgalPoint);
		}
		if (domainTopology.getCgalTriangulation().is_infinite(containingTetrahedron)) {
			//If the cell is infinite, takes the adjacent cell
			//0. Get the index of the infinite vertex inside the cell
			//1. Get the facet opposite to the infinite vertex
			//2. Get the mirror facet
			//3. Get the cell which the mirror facet belongs to
//			Triangulation_3_Vertex_handle infiniteVertex = containingTetrahedron
//					.vertex(containingTetrahedron.index(domainTopology.getCgalTriangulation().infinite_vertex()));
			Triangulation_3_Facet facet = new Triangulation_3_Facet(containingTetrahedron, 
					containingTetrahedron.index(domainTopology.getCgalTriangulation().infinite_vertex()));
			Triangulation_3_Facet mirrorFacet = domainTopology.getCgalTriangulation().mirror_facet(facet);
			Triangulation_3_Cell_handle mirrorTetrahedron = mirrorFacet.getFirst();
			for (int i = 0; i < 4; i++) {
				CGAL.Kernel.Point_3 point = mirrorTetrahedron.vertex(i).point();
				MeshfreeNode node = (MeshfreeNode) model.getNode(point.x(), point.y(), point.z());
				if (node == null) {
					throw new RuntimeException("A node with the informed coordinates has not been found");
				} else {
					sd.addNode(node);
				}
			}
			
		} else {
			for (int i = 0; i < 4; i++) {
				CGAL.Kernel.Point_3 point = containingTetrahedron.vertex(i).point();
				MeshfreeNode node = (MeshfreeNode) model.getNode(point.x(), point.y(), point.z());
				if (node == null) {
					throw new RuntimeException("A node with the informed coordinates has not been found");
				} else {
					sd.addNode(node);
				}
			}
		}
		
//		if (containingTetrahedron != null) {
//			for (int i = 0; i < 4; i++) {
//				CGAL.Kernel.Point_3 point = containingTetrahedron.vertex(i).point();
//				MeshfreeNode node = (MeshfreeNode) model.getNode(point.x(), point.y(), point.z());
//				if (node == null) {
//					throw new RuntimeException("A node with the informed coordinates has not been found");
//				} else {
//					sd.addNode(node);
//				}
//			}
//		} else {
//			throw new RuntimeException("The " + T3Scheme.class.getSimpleName() + " has failed to find "
//					+ "a containing tetrahedron for the informed point os the smoothing domain " 
//					+ sd.getLabel());
//		}
	}


}
