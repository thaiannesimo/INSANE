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
package br.ufmg.dees.insane.geometry.halfEdgeDataStructure;

import java.util.LinkedList;


/**
 * This class represents the Euler operator KV (Kill Vertex).
 * @author Vilela, Carlos Henrique Belem
 * @since 15 out 2008
 */
public class EulerOperatorKV {

	private HalfEdgeDataStructure dataStructure;
	private Vertex vertex;
	private LinkedList<Edge> edgesList = new LinkedList<Edge>();
	private LinkedList<Face> facesList = new LinkedList<Face>();
	private Edge edge;
	private Face face;
	
	/**
	 * This class constructor.
	 * @param dataStructure the half-edge data structure.
	 */
	public EulerOperatorKV(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;

	}

	/**
	 * Removes a vertex of the planar subdivision by its id.
	 * @param planarSubdivision the planar subdivision
	 * @param vertexId the id of the edge
	 */
	public void removeVertex(PlanarSubdivision planarSubdivision, String vertexId) {
		if (this.dataStructure.getPlanarSubdivision().equals(planarSubdivision)) {
			for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
				if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vertexId)) {
					vertex = dataStructure.getPlanarSubdivision().getVertexList().get(i);
					dataStructure.getPlanarSubdivision().getVertexList().remove(vertex);
				}
			}
			
			edgesList = dataStructure.getEdges(vertex);
			for (int i = 0; i < edgesList.size(); i++) {
				EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);
				edge = edgesList.get(i);
				opKE.removeEdge(planarSubdivision, edge.getId());
			}
			
			facesList = dataStructure.getFacesWithTheVertex(vertex.getId());
			for (int i = 0; i < facesList.size(); i++) {
				EulerOperatorKF opKF = new EulerOperatorKF(dataStructure);
				face = facesList.get(i);
				opKF.removeFace(planarSubdivision, face.getId());
			}
		}
	}
	
	/**
	 * Removes only the vertex by its id.
	 * @param planarSubdivision the planar subdivision
	 * @param vertexId the id of the edge
	 */
	public void removeVertexOnly(PlanarSubdivision planarSubdivision, String vertexId) {
		if (this.dataStructure.getPlanarSubdivision().equals(planarSubdivision)) {
			for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
				if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vertexId)) {
					vertex = dataStructure.getPlanarSubdivision().getVertexList().get(i);
					dataStructure.getPlanarSubdivision().getVertexList().remove(vertex);
				}
			}
		}
	}
}

