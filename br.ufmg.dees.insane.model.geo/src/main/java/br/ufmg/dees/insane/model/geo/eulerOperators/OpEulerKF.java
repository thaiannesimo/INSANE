package br.ufmg.dees.insane.model.geo.eulerOperators;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;

/**
 * This class represents the Euler operator KF (KillFace).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 14/04/2007
 */
public class OpEulerKF {
	
	private HalfEdgePrepModel modelHE;
	private Face face;


//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator removes one face of the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKF(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Removes the face from the Planar Subdivision. */
	public void removeFace(Face fc)
	{
		face = fc;
		modelHE.removeFaceList(face);
	}	
		
//  ****************************************************************************
} // end of the class
