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

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class represents the Euler operator MV (Make Vertex).
 * @author Vilela, Carlos Henrique Belem
 * @since 15 out 2008
 */
public class EulerOperatorMV {

	private HalfEdgeDataStructure dataStructure;
	private Vertex vertex;
//	private String message;
	
	/**
	 * This class constructor.
	 * @param dataStructure the half-edge data structure
	 */
	public EulerOperatorMV(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	/**
	 * Adds a vertex into the planar subdivision.
	 * @param p the vertex coords
	 */
	public void addVertex(IPoint3d p) {
//		boolean control = true;
//		message = null;
//
//		for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
//			IPoint3d auxC = dataStructure.getPlanarSubdivision().getVertexList().get(i).getCoords();
//			if ((auxC.getX() == p.getX()) && (auxC.getY() == p.getY()) && (auxC.getZ() == p.getZ())) {
//				control = false;
//			}
//		}

//		if (control) {
			int num = dataStructure.getPlanarSubdivision().getMaxNumOfVertices();
			this.vertex = new Vertex((num + 1) + "", p);
			this.dataStructure.getPlanarSubdivision().getVertexList().add(vertex);
			int max = dataStructure.getPlanarSubdivision().getMaxNumOfVertices();
			this.dataStructure.getPlanarSubdivision().setMaxNumOfVertices(max + 1);
//		} else {
//			message = "The vertex (" + p.getX() + "," + p.getY() + "," + p.getZ() + ") already exists!";
//		}

	}

	/**
	 * @return the vertex
	 */
	public Vertex getVertex() {
		return vertex;
	}

	/**
	 * @param vertex the vertex
	 */
	public void setVertex(Vertex vertex) {
		this.vertex = vertex;
	}

//	/**
//	 * @return the error message (if it exists)
//	 */
//	public String getMessage() {
//		return message;
//	}

}

