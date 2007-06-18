package br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators;

import java.util.LinkedList;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;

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
	
	/** Removes the face2's loop to the face1's list loops. */
	public void removeHole(Face face, int loopNumber)
	{
		Loop loop = face.getLoopList().get(loopNumber);
		face.getLoopList().remove(loop);

		LinkedList<Vertex> vertexList =  modelHE.getVertexFromLoop(loop);
		
		OpEulerKVFS opKVFS = new OpEulerKVFS(modelHE);
		
		for (int j=0; j<vertexList.size(); j++)
		{
			opKVFS.removeVertex(vertexList.get(j));
		}
		
	}

//  ****************************************************************************
} // end of the class
