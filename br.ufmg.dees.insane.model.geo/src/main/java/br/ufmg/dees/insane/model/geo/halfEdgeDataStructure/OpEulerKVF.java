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
import java.util.ListIterator;

/**
 * This class represents the Euler operator KVFS (Kill Vertex, Face,
 * SubdivPlanar).
 * @author Ferreira, Reginaldo
 * @since 17/12/2007
 * @version 17/12/2007
 */
public class OpEulerKVF {

	private HalfEdgeDataStructure	dataStructure;
	private ArrayList<Object>		objectsRemoved;
	private ArrayList<Edge>			edgesToRemove;
	private Face					faceIntVer;

// ****************************************************************************
// Constructor(s)
// ****************************************************************************

	/**
	 * This operator remove one vertex of the model.
	 * @param mdlHE the half-edge data structure of the model.
	 */
	public OpEulerKVF(HalfEdgeDataStructure mdlHE) {
		this.dataStructure = mdlHE;
		this.objectsRemoved = new ArrayList<Object>();
		this.edgesToRemove = new ArrayList<Edge>();
	}

//  ****************************************************************************

	/**
	 * Removes the vertex from the Planar Subdivision.
	 * @param v The vertex that will be removed.
	 */
	public void removeVertex(Vertex v) {
		// Verifying if any edge contains this vertex.
		Edge edge;
		ListIterator<Edge> itr1 = dataStructure.getPlanarSubdivision().getEdgeList().listIterator();
		while (itr1.hasNext()) {
			edge = itr1.next();
			if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v))) {
				objectsRemoved.add(edge);
				edgesToRemove.add(edge);
				verifyFacesToRemove(edge);
			}
		}

		// Verifying if this vertex is inside of any face.
		Face face;
		LinkedList<Face> allFaces = dataStructure.getPlanarSubdivision().getFaceList();
		for (int i = 0; i < allFaces.size(); i++) {
			face = allFaces.get(i);

			ArrayList<Vertex> internalVertex = this.getFaceInternalVertex(face);

			if (internalVertex.contains(v)) {
				faceIntVer = face;
				objectsRemoved.add(face);
				dataStructure.removeFaceList(faceIntVer);
				i = allFaces.size();
			}
		}

		// Removing the faces and verifying the boundary's vertex.
		if (faceIntVer != null) {
			LinkedList<Vertex> vertexBoundary = new LinkedList<Vertex>();
			vertexBoundary = dataStructure.getVertexFromLoop(faceIntVer.getLoopList().get(0));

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
		}

		// Removing edges included at edgesToRemove list.
		for (int i = 0; i < edgesToRemove.size(); i++) {
			edge = edgesToRemove.get(i);
			objectsRemoved.add(edge);
			dataStructure.removeEdgeList(edge);
		}

		// Finally removes the vertex.
		objectsRemoved.add(v);
		dataStructure.removeVertexList(v);
	}

// ****************************************************************************

	/**
	 * Makes a list of edges that contains a specified vertex.
	 * @param id The vertex id that will be removed.
	 */
	private void verifyEdgesToRemove(String id) {

		ListIterator<Edge> itr = dataStructure.getPlanarSubdivision().getEdgeList().listIterator();
		while (itr.hasNext()) {
			Edge edge = itr.next();
			if ((edge.getVStart().getId().equalsIgnoreCase(id)) || (edge.getVEnd().getId().equalsIgnoreCase(id))) {
				if (!edgesToRemove.contains(edge)) {
					edgesToRemove.add(edge);
				}
			}
		}
	}

// ****************************************************************************

	/**
	 * Verify if some face contains the edge removed and remove it.
	 * @param edge The edge that will be removed.
	 */
	private void verifyFacesToRemove(Edge edge) {
		ArrayList<Face> facesToRemove = new ArrayList<Face>();
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		List<HalfEdge> halfEdgesFace;
		Face face;

		// Verifying if the edge is in any face.
		List<Face> listFace = dataStructure.getPlanarSubdivision().getFaceList();
		for (int i = 0; i < listFace.size(); i++) {
			face = listFace.get(i);
			halfEdgesFace = new LinkedList<HalfEdge>();
			halfEdgesFace = dataStructure.getHalfEdgesFace(face);
			if ((halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR))) {
				objectsRemoved.add(face);
				facesToRemove.add(face);
			}
		}

		// Verifying if the removed faces had internal vertex.
		for (int i = 0; i < facesToRemove.size(); i++) {
			face = facesToRemove.get(i);
			ArrayList<Vertex> internalVertex = this.getFaceInternalVertex(face);
			if (!internalVertex.isEmpty()) {
				for (int k = 0; k < internalVertex.size(); k++) {
					Vertex vIn = internalVertex.get(k);
					objectsRemoved.add(vIn);
					dataStructure.removeVertexList(vIn);
				}
			}
		}

		// Removing faces of the dataStructure.
		for (int i = 0; i < facesToRemove.size(); i++) {
			dataStructure.removeFaceList(facesToRemove.get(i));
		}

		// Verifying if the faces removed from dataStructure, had boundary's
		// vertex.
		for (int i = 0; i < facesToRemove.size(); i++) {
			face = facesToRemove.get(i);
			LinkedList<Vertex> vertexBoundary = new LinkedList<Vertex>();
			vertexBoundary = dataStructure.getVertexFromLoop(face.getLoopList().get(0));

			for (int j = 0; j < vertexBoundary.size(); j++) {
				Vertex vb = vertexBoundary.get(j);
				LinkedList<Face> facesWithThisVertex = new LinkedList<Face>();
				facesWithThisVertex = dataStructure.getFacesWithTheVertex(vb.getId());

				if (facesWithThisVertex.isEmpty()) {
					this.verifyEdgesToRemove(vb.getId());
					if (!objectsRemoved.contains(vb)) {
						objectsRemoved.add(vb);
					}
					dataStructure.removeVertexList(vb);
				}
			}
		}
	}

// ****************************************************************************

	/**
	 * Its search by the internal vertex of a face.
	 * @param face The face to be searched.
	 * @return internalVertex The list of face's internal vertex.
	 */
	private ArrayList<Vertex> getFaceInternalVertex(Face face) {

		ArrayList<Vertex> internalVertex = new ArrayList<Vertex>();

		if (face.valuesContainsKey("INTVERTEX")) {
			ArrayList<String> intVertexIdList = (ArrayList<String>) face.getValue("INTVERTEX");
			for (int i = 0; i < intVertexIdList.size(); i++) {
				Vertex v = dataStructure.getVertex(intVertexIdList.get(i));
				internalVertex.add(v);
			}
		}
		return internalVertex;
	}

// ****************************************************************************

	/**
	 * Returns a list with the objects that was removed.
	 * @return objectsRemoved The list of objects that will be removed.
	 */
	public ArrayList<Object> getObjectsRemoved() {
		return this.objectsRemoved;
	}

// ****************************************************************************
} // end of the class
