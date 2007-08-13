package br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;

/**
 * This class represents the Euler operator KVFS (Kill Vertex, Face, SubdivPlanar).
 * @author Ferreira, Reginaldo
 * @since 14/02/2007
 * @version 13/08/2007
 */
public class OpEulerKVFS {
	
	private HalfEdgePrepModel modelHE;
	private ArrayList<Object> objectsRemoved;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator remove one vertex of the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKVFS(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
		this.objectsRemoved = new ArrayList<Object>();
	}

//  ****************************************************************************
	
	/** Removes the vertex from the Planar Subdivision. */
	public void removeVertex(Vertex v)
	{
		// verifica se alguma aresta cont�m esse v�rtice
		Edge edge;
		ListIterator<Edge> itr = modelHE.getPlanarSubdivision().getEdgeList().listIterator();
		while (itr.hasNext())
		{
			edge = (Edge)itr.next();
			if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v)))
			{
				objectsRemoved.add(edge);
				itr.remove();
				verifyFacesToRemove(edge);
			}
		}
		objectsRemoved.add(v);
		modelHE.removeVertexList(v);
	}
	
//  ****************************************************************************
	
	/** Verify if some face contains the edge removed and remove it. */
	private void verifyFacesToRemove(Edge edge)
	{
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		List<HalfEdge> halfEdgesFace;
		Face face;

		List<Face> listFace = modelHE.getPlanarSubdivision().getFaceList();
		for (int i=0; i<listFace.size(); i++)
		{
			face = listFace.get(i);
			halfEdgesFace = new LinkedList<HalfEdge>();
			halfEdgesFace = face.getLoopList().get(0).getHalfEdgeList();
			if ( (halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR)) )
			{
				objectsRemoved.add(face);
				modelHE.removeFaceList(face);
			}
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
