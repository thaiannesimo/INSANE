package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.util.LinkedList;


/**
 * This class represents the Euler operator KFMRH (Kill Face Make Ring Hole).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 17/06/2007
 * @version 11/09/2007
 */
public class OpEulerMFKRH {
	
	private HalfEdgeDataStructure dataStructure;
	

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator removes a hole from a face.*/
	public OpEulerMFKRH(HalfEdgeDataStructure mdlHE) 
	{
		this.dataStructure = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Removes a loop from the face. */
	public void removeHole(Face face, Loop loop)
	{
		face.getLoopList().remove(loop);

		LinkedList<Vertex> vertexList =  dataStructure.getVertexFromLoop(loop);
		
		OpEulerKVFS opKVFS = new OpEulerKVFS(dataStructure);
		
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
