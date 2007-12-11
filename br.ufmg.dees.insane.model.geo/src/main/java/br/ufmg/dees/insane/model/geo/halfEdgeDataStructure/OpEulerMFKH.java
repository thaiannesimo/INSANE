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

import java.util.LinkedList;



/**
 * This class represents the Euler operator KFMRH (Kill Face Make Ring Hole).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 17/06/2007
 * @version 11/09/2007
 */
public class OpEulerMFKH {
	
	private final HalfEdgeDataStructure dataStructure;
	

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator removes a hole from a face.*/
	public OpEulerMFKH(HalfEdgeDataStructure mdlHE) 
	{
		this.dataStructure = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Removes a loop from the face. */
	public void removeHole(Face face, Loop loop)
	{
		face.getLoopList().remove(loop);

		LinkedList<Vertex> vertexList =  dataStructure.getVertexFromLoop(loop);
		
		OpEulerKV opKVFS = new OpEulerKV(dataStructure);
		
		for (int j=0; j<vertexList.size(); j++)
		{
			opKVFS.removeVertex(vertexList.get(j));
		}
		
	}
	
//  ****************************************************************************
	
	/** Removes the face2's loop to the face1's list loops. */
	public void removeHole(Face face1, Face face2)
	{
		Loop loop = face2.getLoopList().get(0);
		face1.getLoopList().remove(loop);
	}	

//  ****************************************************************************
} // end of the class
