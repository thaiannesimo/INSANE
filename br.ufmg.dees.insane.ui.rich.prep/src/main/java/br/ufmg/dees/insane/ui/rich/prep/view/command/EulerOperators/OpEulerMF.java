package br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators;

import java.util.LinkedList;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;

/**
 * This class represents the Euler operator MF (Make Face).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 11/04/2007
 */
public class OpEulerMF {
	
	private HalfEdgePrepModel modelHE;
	private Face face;
	private int numF;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator adds a new face in the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerMF(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
		this.numF = modelHE.getNumberOfFaces();
	}
	
//  ****************************************************************************
	
	/** Make an new face using a loop list. */
	public Face makeFace(LinkedList<HalfEdge> heList)
	{
		// Make an empty face.
		face = new Face();
		
		// Make the loop
		Loop loop = new Loop();
		loop.setFace(face);
		loop.setId("Loop");
		loop.setHalfEdgeList(heList);
		
		// Set the id and the loop to the face.
		face.setIndex("F" + (numF + 1));
		face.getLoopList().add(loop);
		face.setPlanarSubdivision(modelHE.getPlanarSubdivision());
	
		return this.face;
	}

//  ****************************************************************************
} // end of the class
