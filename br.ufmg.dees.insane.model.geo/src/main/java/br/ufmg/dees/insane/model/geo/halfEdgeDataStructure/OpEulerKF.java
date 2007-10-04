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
