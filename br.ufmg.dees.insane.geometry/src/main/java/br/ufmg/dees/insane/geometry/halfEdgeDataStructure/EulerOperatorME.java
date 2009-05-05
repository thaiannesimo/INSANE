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

import java.util.ResourceBundle;

import br.ufmg.dees.insane.util.geometry.Curve;


/**
 * This class represents the Euler operator ME (Make Edge).
 * @author Vilela, Carlos Henrique Belem
 * @since 15 out 2008
 */
public class EulerOperatorME {

	private HalfEdgeDataStructure dataStructure;
	private ResourceBundle bundle;
	private Edge edge;
	private String message;
		
	/**
	 * This class constructor.
	 * @param dataStructure the half-edge data structure
	 */
	public EulerOperatorME(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Geometry");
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
			if (auxE.getShapeCurve() == null) {
				if (((auxE.getVEnd() == v1) && (auxE.getVStart() == v2)) || ((auxE.getVEnd() == v2) && (auxE.getVStart() == v1))) {
				control = false;
				}
			} 
			
		}

		if (control) {
			this.edge = new Edge(v1, v2);
			int num = dataStructure.getPlanarSubdivision().getMaxNumOfEdges();
			this.edge.setId((num + 1) + "");
			this.edge.getLeftHalfEdge().setId("he" + this.edge.getId() + "L");
			this.edge.getRightHalfEdge().setId("he" + this.edge.getId() + "R");
			this.dataStructure.getPlanarSubdivision().getEdgeList().add(edge);
			int max = dataStructure.getPlanarSubdivision().getMaxNumOfEdges();
			this.dataStructure.getPlanarSubdivision().setMaxNumOfEdges(max + 1);
		} else {
			message = bundle.getString("eulerME1") + v1.getCoords().getX() + "," + v1.getCoords().getY() + ","
						+ v1.getCoords().getZ() + bundle.getString("eulerME2") + v2.getCoords().getX() + "," + v2.getCoords().getY() + ","
						+ v2.getCoords().getZ() + bundle.getString("eulerME3");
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
			if (((auxE.getVEnd() == v1) && (auxE.getVStart() == v2)) || ((auxE.getVEnd() == v2) && (auxE.getVStart() == v1))) {
				if (auxE.getShapeCurve() == curve) {
					control = false;					
				}
			}
		}

		if (control) {
			this.edge = new Edge(v1, v2);
			int num = dataStructure.getPlanarSubdivision().getMaxNumOfEdges();
			this.edge.setId((num + 1) + "");
			this.dataStructure.getPlanarSubdivision().getEdgeList().add(edge);
			this.dataStructure.getPlanarSubdivision().getEdgeList().getLast().setShapeCurve(curve);
			int max = dataStructure.getPlanarSubdivision().getMaxNumOfEdges();
			this.dataStructure.getPlanarSubdivision().setMaxNumOfEdges(max + 1);
		} else {
			message = bundle.getString("eulerME1") + v1.getCoords().getX() + "," + v1.getCoords().getY() + ","
						+ v1.getCoords().getZ() + bundle.getString("eulerME2") + v2.getCoords().getX() + "," + v2.getCoords().getY() + ","
						+ v2.getCoords().getZ() + bundle.getString("eulerME3");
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

	/**
	 * A method to return the error message (if it exists).
	 * @return the error message
	 */
	public String getMessage() {
		return message;
	}

}

