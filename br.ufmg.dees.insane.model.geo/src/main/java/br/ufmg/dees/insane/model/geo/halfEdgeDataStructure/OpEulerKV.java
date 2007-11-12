package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;



/**
 * This class represents the Euler operator KVFS (Kill Vertex, Face, SubdivPlanar).
 * @author Ferreira, Reginaldo
 * @since 14/02/2007
 * @version 12/11/2007
 */
public class OpEulerKV {
	
	private HalfEdgeDataStructure dataStructure;
	private ArrayList<Object> objectsRemoved;
	private ArrayList<Face> facesToRemove;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator remove one vertex of the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKV(HalfEdgeDataStructure mdlHE)
	{
		this.dataStructure = mdlHE;
		this.objectsRemoved = new ArrayList<Object>();
		this.facesToRemove = new ArrayList<Face>();
	}

//  ****************************************************************************
	
	/** Removes the vertex from the Planar Subdivision. */
	public void removeVertex(Vertex v)
	{
		// verifica se alguma aresta cont�m esse v�rtice
		Edge edge;
		ListIterator<Edge> itr = dataStructure.getPlanarSubdivision().getEdgeList().listIterator();
		while (itr.hasNext())
		{
			edge = itr.next();
			if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v)))
			{
				objectsRemoved.add(edge);
				verifyFacesToRemove(edge);
				itr.remove();
			}
		}
		objectsRemoved.add(v);
		dataStructure.removeVertexList(v);
	}
	
//  ****************************************************************************
	
	/** Verify if some face contains the edge removed and remove it. */
	private void verifyFacesToRemove(Edge edge)
	{
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		List<HalfEdge> halfEdgesFace;
		Face face;

		List<Face> listFace = dataStructure.getPlanarSubdivision().getFaceList();
		for (int i=0; i<listFace.size(); i++)
		{
			face = listFace.get(i);
			halfEdgesFace = new LinkedList<HalfEdge>();
			halfEdgesFace = dataStructure.getHalfEdgesFace(face);
			if ( (halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR)) )
			{
				objectsRemoved.add(face);
				facesToRemove.add(face);
			}
		}
		
		for (int i=0; i<facesToRemove.size(); i++)
		{
			dataStructure.removeFaceList(facesToRemove.get(i));
		}

	}
	
//  ****************************************************************************
	
	/** Returns a list with the objects that was removed. */
	public ArrayList<Object> getObjectsRemoved()
	{
		return this.objectsRemoved;
	}

//  ****************************************************************************
} // end of the class
