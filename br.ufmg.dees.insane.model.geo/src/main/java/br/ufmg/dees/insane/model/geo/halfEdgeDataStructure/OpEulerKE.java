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
 * This class represents the Euler operator KEV (Kill Edge, Vertex).
 * @author Ferreira, Reginaldo
 * @since 19/02/2007
 * @version 11/09/2007
 */
public class OpEulerKE {
	
	private HalfEdgeDataStructure dataStructure;
	private ArrayList<Object> objectsRemoved;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator removes one edge of the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKE(HalfEdgeDataStructure mdlHE)
	{
		this.dataStructure = mdlHE;
		this.objectsRemoved = new ArrayList<Object>();
	}

//  ****************************************************************************
	
	/** Removes the edge from the Planar Subdivision. */
	public void removeEdge(Edge edge)
	{
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		List<HalfEdge> halfEdgesFace;
		Face face;
		ArrayList<Face> facesToRemove = new ArrayList<Face>();
		
		// Make a list of the faces that have the same edge.
		List<Face> listFace = dataStructure.getPlanarSubdivision().getFaceList();
		for (int i=0; i<listFace.size(); i++)
		{
			face = listFace.get(i);
			halfEdgesFace = new LinkedList<HalfEdge>();
			halfEdgesFace = dataStructure.getHalfEdges(face);
	        if ( (halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR)) )
	        {
	        	facesToRemove.add(face);
	        }
		}
		
		// Remove the faces from the planar subdivision.
		for (int j=0; j<facesToRemove.size(); j++)
		{
			objectsRemoved.add(facesToRemove.get(j));
			dataStructure.removeFaceList(facesToRemove.get(j));
		}
		
		// Remove the edge from  the planar subdivision.
		objectsRemoved.add(edge);
		dataStructure.removeEdgeList(edge);
	}

//  ****************************************************************************
	
	/** Returns a list with the objects that was removed. */
	public ArrayList<Object> getObjectsRemoved()
	{
		return this.objectsRemoved;
	}

//  ****************************************************************************
} // end of the class
