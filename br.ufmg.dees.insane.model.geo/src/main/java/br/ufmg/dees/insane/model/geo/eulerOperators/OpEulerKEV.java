package br.ufmg.dees.insane.model.geo.eulerOperators;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;

/**
 * This class represents the Euler operator KEV (Kill Edge, Vertex).
 * @author Ferreira, Reginaldo
 * @since 19/02/2007
 * @version 30/08/2007
 */
public class OpEulerKEV {
	
	private HalfEdgePrepModel modelHE;
	private ArrayList<Object> objectsRemoved;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator removes one edge of the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKEV(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
		this.objectsRemoved = new ArrayList<Object>();
	}

//  ****************************************************************************
	
	/** Removes the edge from the Planar Subdivision. */
	public void removeEdge(Edge edge)
	{
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		List<HalfEdge> halfEdgesFace;
		Face face;
		ArrayList<Face> facesToRemove = new ArrayList<Face>();
		
		// Make a list of the faces that have the same edge.
		List<Face> listFace = modelHE.getPlanarSubdivision().getFaceList();
		for (int i=0; i<listFace.size(); i++)
		{
			face = listFace.get(i);
			halfEdgesFace = new LinkedList<HalfEdge>();
			halfEdgesFace = modelHE.getFaceHalfEdges(face);
	        if ( (halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR)) )
	        {
	        	facesToRemove.add(face);
	        }
		}
		
		// Remove the faces from the planar subdivision.
		for (int j=0; j<facesToRemove.size(); j++)
		{
			objectsRemoved.add(facesToRemove.get(j));
			modelHE.removeFaceList(facesToRemove.get(j));
		}
		
		// Remove the edge from  the planar subdivision.
		objectsRemoved.add(edge);
		modelHE.removeEdgeList(edge);
	}

//  ****************************************************************************
	
	/** Returns a list with the objects that was removed. */
	public ArrayList<Object> getObjectsRemoved()
	{
		return this.objectsRemoved;
	}

//  ****************************************************************************
} // end of the class
