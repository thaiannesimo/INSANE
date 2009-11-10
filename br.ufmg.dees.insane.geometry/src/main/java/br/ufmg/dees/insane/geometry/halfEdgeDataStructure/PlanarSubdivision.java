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

import java.io.Serializable;
import java.util.LinkedList;

/**
 * This class represents a planar subdivision of a half-edge data structure.
 * 
 * @author Samuel Penna, Roque Pitangueira, Carlos Belem
 * @since august 2005
 */
public class PlanarSubdivision implements Serializable {

	private static final long serialVersionUID = 1L;
	private LinkedList<Face> faceList = new LinkedList<Face>();
	private LinkedList<Edge> edgeList = new LinkedList<Edge>();
	private LinkedList<Vertex> vertexList = new LinkedList<Vertex>();
	private LinkedList<Vertex> ctrlPtsList = new LinkedList<Vertex>();
	private String id;
	private int maxNumOfVertices;
	private int maxNumOfEdges;
	private int maxNumOfFaces;

	/**
	 * The constructor of this class.
	 */
	public PlanarSubdivision() {
		maxNumOfVertices = 0;
		maxNumOfEdges = 0;
		maxNumOfFaces = 0;
	}

	/**
	 * The constructor of this class.
	 * @param id The planar subdivison identification.
	 */
	public PlanarSubdivision(String id) {
		this.id = id;
	}

	/**
	 * @return Returns the edgeList.
	 */
	public LinkedList<Edge> getEdgeList() {
		return edgeList;
	}

	/**
	 * @param edgeList The edgeList to set.
	 */
	public void setEdgeList(LinkedList<Edge> edgeList) {
		this.edgeList = edgeList;
	}

	/**
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * @param id The id to set.
	 */
	public void setId(String id) {
		this.id = id;
	}

	/**
	 * @return Returns the vertexList.
	 */
	public LinkedList<Vertex> getVertexList() {
		return vertexList;
	}

	/**
	 * @param vertexList The vertexList to set.
	 */
	public void setVertexList(LinkedList<Vertex> vertexList) {
		this.vertexList = vertexList;
	}
	
	/**
	 * Return the ctrlPtsList.
	 * @return the ctrlPtsList
	 */
	public LinkedList<Vertex> getCtrlPtsList() {
		return ctrlPtsList;
	}

	/**
	 * @param ctrlPtsList the ctrlPtsList to set
	 */
	public void setCtrlPtsList(LinkedList<Vertex> ctrlPtsList) {
		this.ctrlPtsList = ctrlPtsList;
	}

	/**
	 * @return Returns the faceList.
	 */
	public LinkedList<Face> getFaceList() {
		return faceList;
	}

	/**
	 * @param faceList The faceList to set.
	 */
	public void setFaceList(LinkedList<Face> faceList) {
		this.faceList = faceList;
	}

	/**
	 * Sets the biggest number of vertices already created.
	 * @param maxNumOfVertices the biggest number of vertices
	 */
	public void setMaxNumOfVertices(int maxNumOfVertices) {
		this.maxNumOfVertices = maxNumOfVertices;
	}

	/**
	 * Sets the biggest number of edges already created.
	 * @param maxNumOfEdges the biggest number of edges
	 */
	public void setMaxNumOfEdges(int maxNumOfEdges) {
		this.maxNumOfEdges = maxNumOfEdges;
	}

	/**
	 * Sets the biggest number of faces already created.
	 * @param maxNumOfFaces the biggest number of faces
	 */
	public void setMaxNumOfFaces(int maxNumOfFaces) {
		this.maxNumOfFaces = maxNumOfFaces;
	}

	/**
	 * Gets The biggest number of vertices already created.
	 * @return maxNumOfVertices
	 */
	public int getMaxNumOfVertices() {
		return maxNumOfVertices;
	}

	/**
	 * Gets the biggest number of edges already created.
	 * @return maxNumOfEdges
	 */
	public int getMaxNumOfEdges() {
		return maxNumOfEdges;
	}

	/**
	 * Gets the biggest number of faces already created.
	 * @return maxNumOfFaces
	 */
	public int getMaxNumOfFaces() {
		return maxNumOfFaces;
	}

}
