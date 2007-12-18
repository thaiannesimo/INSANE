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
import java.util.ListIterator;

/**
 * This class represents the Euler operator KFV (Kill Face Vertex).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 17/12/2007
 * @version 17/12/2007
 */
public class OpEulerKFV {
	
	private HalfEdgeDataStructure dataStructure;
	private Face face;
	private ArrayList<Object> objectsRemoved;
	private ArrayList<Edge> edgesToRemove;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** 
	 * This operator removes one face of the model.
	 * @param mdlHE the half-edge data structure of the model.
	 */
	public OpEulerKFV(HalfEdgeDataStructure mdlHE) {
		this.dataStructure = mdlHE;
		this.objectsRemoved = new ArrayList<Object>();
		this.edgesToRemove  = new ArrayList<Edge>();
	}
	
//  ****************************************************************************
	
	/** Removes the face from the Planar Subdivision. 
	 * @param fc The face that will be removed. 
	 */
	public void removeFace(Face fc) {
		face = fc;
		LinkedList<Vertex> vertexBoundary = new LinkedList<Vertex>();
		vertexBoundary = dataStructure.getVertexFromLoop(fc.getLoopList().get(0));
		
		
		// Searching by the internal vertex.
		if (face.valuesContainsKey("INTVERTEX")) {
			ArrayList<Vertex> internalVertex = new ArrayList<Vertex>();
			
			ArrayList<String> intVertexIdList  = (ArrayList<String>) face.getValue("INTVERTEX");
			for (int i = 0; i < intVertexIdList.size(); i++) {
				Vertex v = dataStructure.getVertex(intVertexIdList.get(i));
				internalVertex.add(v);
			}
			
			for (int i = 0; i < internalVertex.size(); i++) {
				Vertex v = internalVertex.get(i);
				objectsRemoved.add(v);
				dataStructure.removeVertexList(v);
			}
		}
		
		// Removing the face;
		objectsRemoved.add(face);
		dataStructure.removeFaceList(face);
		
		
		// Verifying if the boundary vertex are alone.		
		for (int i = 0; i < vertexBoundary.size(); i++) {
			Vertex vb = vertexBoundary.get(i);
			LinkedList<Face> facesWithThisVertex = new LinkedList<Face>();
			facesWithThisVertex = dataStructure.getFacesWithTheVertex(vb.getId());
			
			if (facesWithThisVertex.isEmpty()) {
				this.verifyEdgesToRemove(vb.getId());
				objectsRemoved.add(vb);
				dataStructure.removeVertexList(vb);
			}
		}
		
		
		// Removing edges.
		for (int i = 0; i < edgesToRemove.size(); i++) {
			Edge edge = edgesToRemove.get(i);
			objectsRemoved.add(edge);
			dataStructure.removeEdgeList(edge);
		}
	}	

//  ****************************************************************************
	
	/**
	 * Makes a list of edges that contains a specified vertex.
	 * @param id The vertex id that will be removed.
	 */
	private void verifyEdgesToRemove(String id) {

		ListIterator<Edge> itr = dataStructure.getPlanarSubdivision().getEdgeList().listIterator();
		while (itr.hasNext()) {
			Edge edge = itr.next();
			if ((edge.getVStart().getId().equalsIgnoreCase(id)) 
			 || (edge.getVEnd().getId().equalsIgnoreCase(id))) {
				if (!edgesToRemove.contains(edge)) {
					edgesToRemove.add(edge);
				}
			}
		}	
	}
	
//  ****************************************************************************
	
	/** Returns a list with the objects that was removed. 
	 * @return objectsRemoved The list of objects that was removed.
	 */
	public ArrayList<Object> getObjectsRemoved() {
		return this.objectsRemoved;
	}	
		
//  ****************************************************************************
} // end of the class
