package br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators;

import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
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
		
		if (!this.contains(face))
		{
			modelHE.addFaceInPSList(face);
		}

		return this.face;
	}
	
//  ****************************************************************************
    
    /** Verify if the model already contains one edge. */
    private boolean contains(Face newFace)
    {
    	int cont;
    	Face face;
    	HalfEdge he;
    	List<HalfEdge> halfEdgesNewFace = new LinkedList<HalfEdge>();
    	halfEdgesNewFace = newFace.getLoopList().get(0).getHalfEdgeList();
    	
        PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
    	
        List<HalfEdge> halfEdgesFace;
        ListIterator itr = plnSub.getFaceList().listIterator();
        while(itr.hasNext())
        {
        	face = (Face)itr.next();
        	halfEdgesFace = new LinkedList<HalfEdge>();
        	halfEdgesFace = modelHE.getFaceHalfEdges(face);
        	cont = 0;
        	for (int i=0; i<halfEdgesNewFace.size(); i++)
        	{        	
        		he = halfEdgesNewFace.get(i);
            	if (halfEdgesFace.contains(he)) { cont++; }
        	}
        	if (cont == halfEdgesNewFace.size()) { return true; }
        }
        return false;
    }	

//  ****************************************************************************
} // end of the class
