package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;


/**
 * This class represents the Euler operator KF (KillFace).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 14/04/2007
 * @version 11/09/2007
 */
public class OpEulerKF {
	
	private HalfEdgeDataStructure dataStructure;
	private Face face;


//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator removes one face of the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKF(HalfEdgeDataStructure mdlHE)
	{
		this.dataStructure = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Removes the face from the Planar Subdivision. */
	public void removeFace(Face fc)
	{
		face = fc;
		dataStructure.removeFaceList(face);
	}	
		
//  ****************************************************************************
} // end of the class
