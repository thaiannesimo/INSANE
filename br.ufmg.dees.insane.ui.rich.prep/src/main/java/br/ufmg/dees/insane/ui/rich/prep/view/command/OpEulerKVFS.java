package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.util.ListIterator;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;

/**
 * This class represents the Euler operator KVFS (Kill Vertex, Face, SubdivPlanar).
 * @author Ferreira, Reginaldo
 * @since 14/02/2007
 */
public class OpEulerKVFS {
	
	private HalfEdgePrepModel modelHE;
	private PlanarSubdivision plnSub;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator remove one vertex of the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKVFS(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
		this.plnSub = modelHE.getPlanarSubdivision();
	}

//  ****************************************************************************
	
	/** Removes the vertex from the Planar Subdivision. */
	public void removeVertex(Vertex v)
	{
		// verifica se alguma aresta contém esse vértice
		Edge edge;
		ListIterator itr = plnSub.getEdgeList().listIterator();
		while (itr.hasNext())
		{
			edge = (Edge)itr.next();
			if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v)))
			{
				itr.remove();
			}
		}
		
		plnSub.getVertexList().remove(v);
	}

//  ****************************************************************************
} // end of the class
