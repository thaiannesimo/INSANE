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


/**
 * This class represents the Euler operator KF (KillFace).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 14/04/2007
 * @version 02/10/2007
 */
public class OpEulerKF {
	
	private HalfEdgeDataStructure dataStructure;
	private Face face;
	private ArrayList<Object> objectsRemoved;


//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator removes one face of the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKF(HalfEdgeDataStructure mdlHE)
	{
		this.dataStructure = mdlHE;
		this.objectsRemoved = new ArrayList<Object>();
	}
	
//  ****************************************************************************
	
	/** Removes the face from the Planar Subdivision. */
	public void removeFace(Face fc)
	{
		face = fc;
		objectsRemoved.add(face);
		dataStructure.removeFaceList(face);
	}	
	
//  ****************************************************************************
	
	/** Returns a list with the objects that was removed. */
	public ArrayList<Object> getObjectsRemoved()
	{
		return this.objectsRemoved;
	}	
		
//  ****************************************************************************
} // end of the class
