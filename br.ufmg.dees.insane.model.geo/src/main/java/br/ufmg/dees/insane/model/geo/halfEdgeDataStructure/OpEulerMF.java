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
import java.util.List;
import java.util.ListIterator;


/**
 * This class represents the Euler operator MF (Make Face).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 11/04/2007
 * @version 11/09/2007
 */
public class OpEulerMF {
	
	private HalfEdgeDataStructure dataStructure;
	private Face faceToReturn;
	private Boolean isNewFace;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator adds a new face in the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerMF(HalfEdgeDataStructure mdlHE)
	{
		this.dataStructure = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Make an new face using a half-edge list. */
	public Face makeFace(LinkedList<HalfEdge> heList)
	{
		int nf = dataStructure.getNumberOfFaces() + 1;
		
		// Make an empty face.
		Face newFace = new Face();
		newFace.setIndex("R" + nf);
		
		// Make the loop
		Loop loop = new Loop();
		loop.setId("L0-R" + nf);
		loop.setFace(newFace);
		loop.setHalfEdgeList(heList);
		
		// Sets the loop to each half-edge.
		for (int i=0; i<heList.size(); i++)
		{
			HalfEdge he = heList.get(i);
			he.setLoop(loop);
		}
		
		// Set the loop to the face.
		newFace.getLoopList().add(loop);
		
    	if (this.contains(newFace))
		{
    		isNewFace = false;
		}
    	else
    	{
    		isNewFace = true;
    		newFace.setPlanarSubdivision(dataStructure.getPlanarSubdivision());
            faceToReturn = newFace;
    		dataStructure.addFaceInPSList(newFace);
    	}
    	
		return this.faceToReturn;
	}
	
//  ****************************************************************************
	
	/** Adds a face to the Planar Subdivision. */
	public void addFace(Face face)
	{
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		if (!plnSub.getFaceList().contains(face)) { dataStructure.addFaceInPSList(face); }
	}	
	
//  ****************************************************************************
    
    /** Verify if the model already contains a face. */
    private boolean contains(Face newFace)
    {
    	int cont;
    	Face faceMdl;
    	HalfEdge he;
    	List<HalfEdge> halfEdgesNewFace = newFace.getLoopList().get(0).getHalfEdgeList();
    	
        PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	
        List<HalfEdge> halfEdgesFaceMdl;
        ListIterator<Face> itr = plnSub.getFaceList().listIterator();
        while(itr.hasNext())
        {
        	faceMdl = itr.next();
        	halfEdgesFaceMdl = new LinkedList<HalfEdge>();
        	halfEdgesFaceMdl = dataStructure.getHalfEdges(faceMdl);
        	cont = 0;
        	for (int i=0; i<halfEdgesNewFace.size(); i++)
        	{        	
        		he = halfEdgesNewFace.get(i);
            	if (halfEdgesFaceMdl.contains(he)) { cont++; }
        	}
        	if (cont == halfEdgesNewFace.size())
        	{ 
        		faceToReturn = faceMdl;
        		return true; 
        	}
        }
        return false;
    }
    
//  ****************************************************************************    
	
    /** Returns the isNewface variable. */
	public Boolean isNewFace() 
	{
		return isNewFace;
	}     

//  ****************************************************************************
} // end of the class
