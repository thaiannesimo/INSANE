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
 * This class represents the Euler operator MVFS (Make Vertex, Face, Planar Subdivision).
 * @author Vilela, Carlos Henrique Belém
 * @since 15 out 2008
 */
public class EulerOperatorMVFS {

	private HalfEdgeDataStructure dataStructure;
	private Face face;
	private Vertex vertex;
	
	/**
	 * This class constructor.
	 * @param dataStructure the half-edge data structure
	 */
	public EulerOperatorMVFS(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;

	}

	/**
	 * Adds the first vertex and a null face into the planar subdivision.
	 * @param p the vertex coords
	 */
	public void addVertex(IPoint3d p) {
		int num = dataStructure.getPlanarSubdivision().getMaxNumOfVertices();
		this.vertex = new Vertex((num + 1) + "", p);
		this.dataStructure.getPlanarSubdivision().getVertexList().add(vertex);
		int max = dataStructure.getPlanarSubdivision().getMaxNumOfVertices();
		this.dataStructure.getPlanarSubdivision().setMaxNumOfVertices(max + 1);
		
		this.face = new Face();
		this.dataStructure.getPlanarSubdivision().getFaceList().add(face);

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

	/**
	 * @return planarSubdivision the planar subdivision
	 */
	public PlanarSubdivision getPlanarSubdivision() {
		return dataStructure.getPlanarSubdivision();
	}

	/**
	 * @param planarSubdivision the planar subdivision
	 */
	public void setPlanarSubdivision(PlanarSubdivision planarSubdivision) {
		this.dataStructure.setPlanarSubdivision(planarSubdivision);
	}
	
}

