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

package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * This class represents the Euler operator KVFS (Kill Vertex, Face,
 * SubdivPlanar).
 * 
 * @author Ferreira, Reginaldo
 * @since 14/02/2007
 * @version 12/11/2007
 */
public class OpEulerKV {

	private HalfEdgeDataStructure dataStructure;
	private ArrayList<Object> objectsRemoved;
	private ArrayList<Edge> edgesToRemove;
	private ArrayList<Face> facesToRemove;

	// *************************************************************************
	// Constructor(s)
	// *************************************************************************

	/**
	 * This operator remove one vertex of the model.
	 * 
	 * @param mdlHE The half-edge data structure of the model.    
	 */
	public OpEulerKV(HalfEdgeDataStructure mdlHE) {
		this.dataStructure = mdlHE;
		this.objectsRemoved = new ArrayList<Object>();
		this.edgesToRemove = new ArrayList<Edge>();
		this.facesToRemove = new ArrayList<Face>();
	}

	// *************************************************************************

	/** 
	 * Removes the vertex from the Planar Subdivision.
	 * @param v The Vertex
	 */
	public void removeVertex(Vertex v) {

		this.verifyEdgesToRemove(v);
		this.verifyFacesToRemove(v);
		
		objectsRemoved.add(v);
		dataStructure.removeVertexList(v);
	}

	// *************************************************************************

	/** 
	 * Verify if any edge contains the vertex and remove it.
	 * @param v The Vertex
	 */
	private void verifyEdgesToRemove(Vertex v) {

		LinkedList<Edge> edgesList = dataStructure.getEdges(v);
		for (int i = 0; i < edgesList.size(); i++) {
				Edge edge = edgesList.get(i);
				objectsRemoved.add(edge);
				edgesToRemove.add(edge);
			}
		

		for (int i = 0; i < edgesToRemove.size(); i++) {
			System.out.println("Removendo edge " + edgesToRemove.get(i).getId());
			dataStructure.removeEdgeList(edgesToRemove.get(i));
		}

	}
	
	// *************************************************************************

	/** 
	 * Verify if some face contains the vertex and remove it.
	 * @param v The Vertex
	 */
	private void verifyFacesToRemove(Vertex v) {
		Face face;

		List<Face> listFace = dataStructure.getPlanarSubdivision().getFaceList();
		for (int i = 0; i < listFace.size(); i++) {
			face = listFace.get(i);
			LinkedList<Vertex> vertexFace = dataStructure.getVerticesFace(face);
			if (vertexFace.contains(v))  {
				objectsRemoved.add(face);
				facesToRemove.add(face);
			}
		}

		for (int i = 0; i < facesToRemove.size(); i++) {
			System.out.println("Removendo face " + facesToRemove.get(i).getId());
			dataStructure.removeFaceList(facesToRemove.get(i));
		}

	}	

	// *************************************************************************

	/** Returns a list with the objects that was removed. */
	public ArrayList<Object> getObjectsRemoved() {
		return this.objectsRemoved;
	}

	// *************************************************************************
} // end of the class
