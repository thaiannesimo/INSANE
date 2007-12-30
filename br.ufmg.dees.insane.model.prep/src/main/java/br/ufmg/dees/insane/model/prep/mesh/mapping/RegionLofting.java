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

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;

/**
 * A class representing a lofting region.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   14/12/2007
 * @version 19/12/2007
 */
public class RegionLofting extends Region {
	
	private ArrayList<Boundary> loftingBoundary;
	
//  ****************************************************************************
	
	/** The default constructor. */
	public RegionLofting() {
		this.loftingBoundary = new ArrayList<Boundary>(2);
	}

//  ****************************************************************************
	
	/**
	 * @return the loftingBoundary
	 */
	public ArrayList<Boundary> getLoftingBoundary() {
		return loftingBoundary;
	}
	
	/**
	 * @param b the boundary to be add.
	 */
	public void addBoundary(Boundary b) {
		this.getLoftingBoundary().add(b);
	}

	/**
	 * @param loftingList the ArrayList to set
	 */
	public void setLoftingBoundary(ArrayList<Boundary> loftingList) {
		this.loftingBoundary = loftingList;
	}

	
//  ****************************************************************************
	
	/** Returns the first boundary.
	 * @return the first boundary of this lofting region.
	 */
	public Boundary getBoundary1() {
		return this.getLoftingBoundary().get(0);
	}
	
	/** Returns the second boundary.
	 * @return the second boundary of this lofting region.
	 */
	public Boundary getBoundary2() {
		return this.getLoftingBoundary().get(1);
	}
	
//  ****************************************************************************	
	
	/**
	 * Returns the list of edges not used by boundaries.
	 * @return edgesList.
	 */
	public ArrayList<Edge> getEdgesNotUsed() {
		ArrayList<Edge> edgesUsed = new ArrayList<Edge>();
		
		Boundary b1 = this.getLoftingBoundary().get(0);
		if (!b1.getEdgesBoundary().isEmpty()) {
			for (int i = 0; i < b1.getEdgesBoundary().size(); i++) {
				Edge edge = b1.getEdgesBoundary().get(i);
				edgesUsed.add(edge);
			}
		}

		Boundary b2 = this.getLoftingBoundary().get(1);
		if (!b2.getEdgesBoundary().isEmpty()) {
			for (int i = 0; i < b2.getEdgesBoundary().size(); i++) {
				Edge edge = b2.getEdgesBoundary().get(i);
				edgesUsed.add(edge);
			}	
		}

		ArrayList<Edge> edgesList = new ArrayList<Edge>();
		LinkedList<HalfEdge> heRegion = (LinkedList<HalfEdge>) this.getFaceMap().getLoopList().get(0).getHalfEdgeList();
		for (int i = 0; i < heRegion.size(); i++) {
			Edge edge = heRegion.get(i).getEdge();
			edgesList.add(edge);
		}
		
		for (int i = 0; i < edgesUsed.size(); i++) {
			Edge ed = edgesUsed.get(i);
		    edgesList.remove(ed);
		}
		
		return edgesList;
	}
	
//  ****************************************************************************
}
