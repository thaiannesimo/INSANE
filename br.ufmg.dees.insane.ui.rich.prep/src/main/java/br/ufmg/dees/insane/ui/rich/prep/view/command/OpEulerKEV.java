package br.ufmg.dees.insane.ui.rich.prep.view.command;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;

/**
 * This class represents the Euler operator KEV (Kill Edge, Vertex).
 * @author Ferreira, Reginaldo
 * @since 19/02/2007
 */
public class OpEulerKEV {
	
	private HalfEdgePrepModel modelHE;
	private Edge edge;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator remove one edge of the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerKEV(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
	}

//  ****************************************************************************
	
	/** Removes the vertex from the Planar Subdivision. */
	public void removeEdge(Edge ed)
	{
		this.edge = ed;
		
        // remove o vértice da subdivisão planar
		PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
		plnSub.getEdgeList().remove(edge);
	}
	
//  ****************************************************************************
} // end of the class
