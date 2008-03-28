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
package br.ufmg.dees.insane.model.prep.mesh.mapping;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class represents a boundary composed by a vertex list.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   03/12/2007
 * @version 19/12/2007
 */
public class Boundary implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private ArrayList<Vertex> vertexBoundary;
	private ArrayList<Vertex> auxiliarVertex;
	private ArrayList<Edge>   edgesBoundary;
	
//  ****************************************************************************
	
	/** The default constructor. */
	public Boundary() {
		this.vertexBoundary = new ArrayList<Vertex>();
		this.auxiliarVertex = new ArrayList<Vertex>();
		this.edgesBoundary  = new ArrayList<Edge>();
	}

//  ****************************************************************************
	
	/**
	 * @return the vertexBoundary
	 */
	public ArrayList<Vertex> getVertexBoundary() {
		return vertexBoundary;
	}
	
	/**
	 * Adds a vertex to the list.
	 * @param v The vertex.
	 */
	public void addVertex(Vertex v) {
		this.vertexBoundary.add(v);
	}

	/**
	 * @param vertexBoundary the vertexBoundary to set
	 */
	public void setVertexBoundary(ArrayList<Vertex> vertexBoundary) {
		this.vertexBoundary = vertexBoundary;
	}
	
	
//  ****************************************************************************	
	
	/**
	 * @return the auxiliarVertexList
	 */
	public ArrayList<Vertex> getAuxiliarVertex() {
		return auxiliarVertex;
	}
	
	/**
	 * Adds an auxiliary vertex to the list.
	 * @param v The vertex.
	 */
	public void addAuxiliarVertex(Vertex v) {
		this.auxiliarVertex.add(v);
	}	

	/**
	 * @param auxVertex the auxiliary vertex to set
	 */
	public void setAuxVertex(ArrayList<Vertex> auxVertex) {
		this.auxiliarVertex = auxVertex;
	}	

//  ****************************************************************************
	
	/**
	 * @return the edgesBoundary
	 */
	public ArrayList<Edge> getEdgesBoundary() {
		return edgesBoundary;
	}

	/**
	 * @param edgesBoundary the edgesBoundary to set
	 */
	public void setEdgesBoundary(ArrayList<Edge> edgesBoundary) {
		this.edgesBoundary = edgesBoundary;
	}	
	
//  ****************************************************************************
	
	/**
	 * This method returns a list with the boundary's points.
	 * @return points The ArrayList with the 3d points.
	 */
	public ArrayList<IPoint3d> getPoints() {
		ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
		
		if (auxiliarVertex.isEmpty()) {
			for (int i = 0; i < vertexBoundary.size(); i++) {
				IPoint3d p3d = vertexBoundary.get(i).getCoords();
				points.add(p3d);
			}
		} else {
			for (int i = 0; i < auxiliarVertex.size(); i++) {
				IPoint3d p3d = auxiliarVertex.get(i).getCoords();
				points.add(p3d);
			}
		}

		return points;
	}
	
//  ****************************************************************************
	
	/**
	 * Returns the number of points in the boundary.
	 * @return nPoints
	 */
	public int getNumberOfPoints() {
		int nPoints = this.vertexBoundary.size();
		return nPoints;
	}
	
//  ****************************************************************************
}
