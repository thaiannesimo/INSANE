package br.ufmg.dees.insane.model.geo.eulerOperators;

import java.util.LinkedList;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;

/**
 * This class represents the Euler operator KFMRH (Kill Face Make Ring Hole).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 17/06/2007
 * @version 17/06/2007
 */
public class OpEulerMFKRH {
	
	private HalfEdgePrepModel modelHE;
	

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator removes a hole from a face.*/
	public OpEulerMFKRH(HalfEdgePrepModel mdlHE) 
	{
		this.modelHE = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Removes a loop from the face. */
	public void removeHole(Face face, Loop loop)
	{
		face.getLoopList().remove(loop);

		LinkedList<Vertex> vertexList =  modelHE.getVertexFromLoop(loop);
		
		OpEulerKVFS opKVFS = new OpEulerKVFS(modelHE);
		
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
