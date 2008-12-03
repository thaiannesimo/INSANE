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

import br.ufmg.dees.insane.util.geometry.Curve;


/**
 * This class represents the Euler operator ME (Make Edge).
 * @author Vilela, Carlos Henrique Belém
 * @since 15 out 2008
 */
public class EulerOperatorME {

	private HalfEdgeDataStructure dataStructure;
	private Edge edge;
	private String message;
		
	/**
	 * This class constructor.
	 * @param dataStructure the half-edge data structure
	 */
	public EulerOperatorME(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;

	}

	/**
	 * Adds an edge into the planar subdivision.
	 * @param v1 the first vertex
	 * @param v2 the second vertex
	 */
	public void addEdge(Vertex v1, Vertex v2) {
		boolean control = true;
		message = null;
		
		for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
			Edge auxE = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
			if (((auxE.getVEnd() == v1) & (auxE.getVStart() == v2)) | ((auxE.getVEnd() == v2) & (auxE.getVStart() == v1))) {
				control = false;
			}
		}

		Edge auxEdge1 = new Edge (v1, v2);
		Edge auxEdge2 = new Edge (v2, v1);
		
		if (control) {
			this.edge = new Edge(v1, v2);
			int num = dataStructure.getPlanarSubdivision().getMaxNumOfEdges();
			this.edge.setId((num + 1) + "");
			this.dataStructure.getPlanarSubdivision().getEdgeList().add(edge);
			int max = dataStructure.getPlanarSubdivision().getMaxNumOfEdges();
			this.dataStructure.getPlanarSubdivision().setMaxNumOfEdges(max + 1);
		} else {
			if((!dataStructure.getPlanarSubdivision().getVertexList().contains(v1))
					& (dataStructure.getPlanarSubdivision().getVertexList().contains(v2))){
				message = "The vertex " + v1.getId() + " doesn't exist!";
			} 
			if((!dataStructure.getPlanarSubdivision().getVertexList().contains(v2))
					& (dataStructure.getPlanarSubdivision().getVertexList().contains(v1))){
				message = "The vertex " + v2.getId() + " doesn't exist!";
			} 
			if((!dataStructure.getPlanarSubdivision().getVertexList().contains(v2))
					& (!dataStructure.getPlanarSubdivision().getVertexList().contains(v1))){
				message = "The vertices " + v1.getId() + " and " + v2.getId() + " don't exist!";
			} 
			if((dataStructure.getPlanarSubdivision().getEdgeList().contains(auxEdge1))
					| (dataStructure.getPlanarSubdivision().getEdgeList().contains(auxEdge2))) {
				message = "The edge which vertices are (" + v1.getCoords().getX() + "," + v1.getCoords().getY() + ","
							+ v1.getCoords().getZ() + ") and (" + v2.getCoords().getX() + "," + v2.getCoords().getY() + ","
							+ v2.getCoords().getZ() + ") already exists!";
			}
		}
	}

	/**
	 * Adds an edge into the planar subdivision.
	 * @param v1 the first vertex
	 * @param v2 the second vertex
	 * @param curve the shape curve
	 */
	public void addEdge(Vertex v1, Vertex v2, Curve curve) {
		boolean control = true;
		message = null;
		
		for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
			Edge auxE = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
			if (((auxE.getVEnd() == v1) & (auxE.getVStart() == v2)) | ((auxE.getVEnd() == v2) & (auxE.getVStart() == v1))) {
				control = false;
			}
		}

		Edge auxEdge1 = new Edge (v1, v2);
		Edge auxEdge2 = new Edge (v2, v1);
		
		if (control) {
			this.edge = new Edge(v1, v2);
			int num = dataStructure.getPlanarSubdivision().getMaxNumOfEdges();
			this.edge.setId((num + 1) + "");
			this.edge.setShapeCurve(curve);
			this.dataStructure.getPlanarSubdivision().getEdgeList().add(edge);
			int max = dataStructure.getPlanarSubdivision().getMaxNumOfEdges();
			this.dataStructure.getPlanarSubdivision().setMaxNumOfEdges(max + 1);
		} else {
			if((!dataStructure.getPlanarSubdivision().getVertexList().contains(v1))
					& (dataStructure.getPlanarSubdivision().getVertexList().contains(v2))){
				message = "The vertex " + v1.getId() + " doesn't exist!";
			} 
			if((!dataStructure.getPlanarSubdivision().getVertexList().contains(v2))
					& (dataStructure.getPlanarSubdivision().getVertexList().contains(v1))){
				message = "The vertex " + v2.getId() + " doesn't exist!";
			} 
			if((!dataStructure.getPlanarSubdivision().getVertexList().contains(v2))
					& (!dataStructure.getPlanarSubdivision().getVertexList().contains(v1))){
				message = "The vertices " + v1.getId() + " and " + v2.getId() + " don't exist!";
			} 
			if((dataStructure.getPlanarSubdivision().getEdgeList().contains(auxEdge1))
					| (dataStructure.getPlanarSubdivision().getEdgeList().contains(auxEdge2))) {
				message = "The edge which vertices are (" + v1.getCoords().getX() + "," + v1.getCoords().getY() + ","
							+ v1.getCoords().getZ() + ") and (" + v2.getCoords().getX() + "," + v2.getCoords().getY() + ","
							+ v2.getCoords().getZ() + ") already exists!";
			}
		}
	}
	
	/**
	 * @return the edge
	 */
	public Edge getEdge() {
		return edge;
	}

	/**
	 * @param edge the edge
	 */
	public void setEdge(Edge edge) {
		this.edge = edge;
	}

	public String getMessage() {
		return message;
	}

}