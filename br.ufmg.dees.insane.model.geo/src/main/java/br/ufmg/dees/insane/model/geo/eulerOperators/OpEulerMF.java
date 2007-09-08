package br.ufmg.dees.insane.model.geo.eulerOperators;

import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;

/**
 * This class represents the Euler operator MF (Make Face).
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 11/04/2007
 * @version 06/09/2007
 */
public class OpEulerMF {
	
	private HalfEdgePrepModel modelHE;
	private Face faceToReturn;
	private Boolean isNewFace;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator adds a new face in the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerMF(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Make an new face using a half-edge list. */
	public Face makeFace(LinkedList<HalfEdge> heList)
	{
		int nf = modelHE.getNumberOfFaces() + 1;
		
		// Make an empty face.
		Face newFace = new Face();
		newFace.setIndex("F" + nf);
		
		// Make the loop
		Loop loop = new Loop();
		loop.setId("L0-F" + nf);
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
    		newFace.setPlanarSubdivision(modelHE.getPlanarSubdivision());
            faceToReturn = newFace;
    		modelHE.addFaceInPSList(newFace);
    	}
    	
		return this.faceToReturn;
	}
	
//  ****************************************************************************
	
	/** Adds a face to the Planar Subdivision. */
	public void addFace(Face face)
	{
		PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
		if (!plnSub.getFaceList().contains(face)) { modelHE.addFaceInPSList(face); }
	}	
	
//  ****************************************************************************
    
    /** Verify if the model already contains a face. */
    private boolean contains(Face newFace)
    {
    	int cont;
    	Face faceMdl;
    	HalfEdge he;
    	List<HalfEdge> halfEdgesNewFace = newFace.getLoopList().get(0).getHalfEdgeList();
    	
        PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
    	
        List<HalfEdge> halfEdgesFaceMdl;
        ListIterator<Face> itr = plnSub.getFaceList().listIterator();
        while(itr.hasNext())
        {
        	faceMdl = itr.next();
        	halfEdgesFaceMdl = new LinkedList<HalfEdge>();
        	halfEdgesFaceMdl = modelHE.getFaceHalfEdges(faceMdl);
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
