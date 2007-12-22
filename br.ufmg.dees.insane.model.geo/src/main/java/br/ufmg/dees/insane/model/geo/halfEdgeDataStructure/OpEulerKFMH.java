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
 * This class represents the Euler operator KFMH (Kill Face Make Hole).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 13/06/2007
 * @version 21/12/2007
 */
public class OpEulerKFMH {

	private HalfEdgeDataStructure	dataStructure;

// ****************************************************************************
// Constructor(s)
// ****************************************************************************

	/**
	 * This operator adds a new face in the model.
	 * @param mdlHE the half-edge data structure of the model.
	 */
	public OpEulerKFMH(HalfEdgeDataStructure mdlHE) {
		this.dataStructure = mdlHE;
	}

// ****************************************************************************
	
	/**
	 * Adds the loop of the face 2 in the face 1 list of loops.
	 * @param mainFace The main face.
	 * @param internalFace The face that represents the hole.
	 * @return face1
	 */
	public Face makeHole(Face mainFace, Face internalFace) {
		
		Loop loopF2 = internalFace.getLoopList().get(0);

		// Getting the half edges at the clock wise orientation.
		LinkedList<HalfEdge> halfEdgesToUse = new LinkedList<HalfEdge>();
		LinkedList<HalfEdge> halfEdgesLoop = (LinkedList<HalfEdge>) loopF2.getHalfEdgeList();

		for (int i = halfEdgesLoop.size() - 1; i >= 0; i--) {
			HalfEdge he = halfEdgesLoop.get(i);
			Edge edge = he.getEdge();
			int pos = he.getId().length() - 1;
			if (he.getId().charAt(pos) == 'L') {
				halfEdgesToUse.add(edge.getRightHalfEdge());
			} else {
				halfEdgesToUse.add(edge.getLeftHalfEdge());
			}
		}
		
		// Making the internal loop. 
		Loop intLoop = new Loop();
		intLoop.setHalfEdgeList(halfEdgesToUse);

		
		// Adding the internal loop to the main face.
		mainFace.getLoopList().add(intLoop);
		dataStructure.removeFaceList(internalFace);

		return mainFace;
	}

// ****************************************************************************
} // end of the class
