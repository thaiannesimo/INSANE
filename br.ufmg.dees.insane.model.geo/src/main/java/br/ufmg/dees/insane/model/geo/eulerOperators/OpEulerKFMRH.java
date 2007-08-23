package br.ufmg.dees.insane.model.geo.eulerOperators;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;

/**
 * This class represents the Euler operator KFMRH (Kill Face Make Ring Hole).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 13/06/2007
 * @version 13/06/2007
 */
public class OpEulerKFMRH {
	
	private HalfEdgePrepModel modelHE;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator adds a new face in the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKFMRH(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Add the face2's loop to the face1's list loops. */
	public Face makeHole(Face face1, Face face2)
	{
		Loop loopF2 = face2.getLoopList().get(0);
    	face1.getLoopList().add(loopF2);
    	modelHE.removeFaceList(face2);
   
		return face1;
	}

//  ****************************************************************************
} // end of the class
