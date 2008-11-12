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


/**
 * This class represents the Euler operator KV (Kill Vertex).
 * @author Vilela, Carlos Henrique Belém
 * @since 15 out 2008
 */
public class EulerOperatorKV {

	private HalfEdgeDataStructure dataStructure;
	private Vertex vertex;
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

			for (int a = 0; a < dataStructure.getPlanarSubdivision().getEdgeList().size(); a++) {
				if ((dataStructure.getPlanarSubdivision().getEdgeList().get(a).getVEnd().equals(vertex)) | (dataStructure.getPlanarSubdivision().getEdgeList().get(a).getVStart().equals(vertex))) {
					edge = dataStructure.getPlanarSubdivision().getEdgeList().get(a);
					for (int i = 0; i < dataStructure.getPlanarSubdivision().getFaceList().size(); i++) {
						for (int ii = 0; ii < dataStructure.getPlanarSubdivision().getFaceList().size(); ii++) {
							for (int iii = 0; iii < dataStructure.getPlanarSubdivision().getFaceList().size(); iii++) {
								if ((dataStructure.getPlanarSubdivision().getFaceList().get(i).getLoopList().get(ii).getHalfEdgeList().get(iii).getEdge()).equals(edge)) {
									face = dataStructure.getPlanarSubdivision().getFaceList().get(i);
									EulerOperatorKF opKF = new EulerOperatorKF(dataStructure);
									opKF.removeFace(planarSubdivision, face.getId());
								}	
							}
						}
					}
					EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);
					opKE.removeEdge(planarSubdivision, edge.getId());
				}
			}
		}
	}
}