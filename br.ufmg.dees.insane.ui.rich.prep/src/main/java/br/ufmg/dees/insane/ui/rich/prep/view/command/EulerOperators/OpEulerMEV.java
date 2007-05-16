package br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class represents the Euler operator MEV (Make Edge, Vertex).
 * @author Ferreira, Reginaldo
 * @since 14/02/2007
 */
public class OpEulerMEV {
	
	//@SuppressWarnings("unused")
	//private HalfEdgePrepModel modelHE;
	private Edge edge;
	private HalfEdge leftHe, rightHe;
	private int numE;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator adds a new edge and a new vertex in the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerMEV(HalfEdgePrepModel mdlHE)
	{
		//this.modelHE = mdlHE;
		this.numE = mdlHE.getNumberOfEdge();
	}
	
//  ****************************************************************************
	
	/** Make an new edge using two vertex that already exist. */
	public Edge makeEdge(Vertex v1, Vertex v2)
	{
		// Make the edge
		edge = new Edge();
		edge.setId("" + (numE + 1));
		edge.setVStart(v1);
		edge.setVEnd(v2);
		
		
		// Make the half-edges
		leftHe = new HalfEdge(v1, edge);
		leftHe.setId("he" + edge.getId() + "L");
		rightHe = new HalfEdge(v2, edge);
		rightHe.setId("he" + edge.getId() + "R");
		
		
		// Set the half-edges to the edge.
		edge.setLeftHalfEdge(leftHe);
		edge.setRightHalfEdge(rightHe);
		
		return this.edge;
	}
	
//  ****************************************************************************
	
	/** Make an new edge using one vertex that already exist and a new point. */
	public Edge makeEdge(Vertex v1, IPoint3d p3d)
	{
		// Make the end vertex
		Vertex v2 = new Vertex("",p3d);
		
		
		// Make the edge
		edge = new Edge();
		edge.setId("" + (numE + 1));
		edge.setVStart(v1);
		edge.setVEnd(v2);
		
		
		// Make the half-edges
		leftHe = new HalfEdge(v1, edge);
		leftHe.setId("he" + edge.getId() + "L");
		rightHe = new HalfEdge(v2, edge);
		rightHe.setId("he" + edge.getId() + "R");
		
		
		// Set the half-edges to the edge.
		edge.setLeftHalfEdge(leftHe);
		edge.setRightHalfEdge(rightHe);		
		
		return this.edge;
	}
	
//  ****************************************************************************
	
	/** Make a new edge and two new vertex using 3d points. */
	public Edge makeEdge(IPoint3d p3dStart, IPoint3d p3dEnd)
	{
		// Make the vertex.
		Vertex v1 = new Vertex("",p3dStart);
		Vertex v2 = new Vertex("",p3dEnd);
		
		
		// Make the edge
		edge = new Edge();
		edge.setId("" + (numE + 1));
		edge.setVStart(v1);
		edge.setVEnd(v2);
		
		
		// Make the half-edges
		leftHe = new HalfEdge(v1, edge);
		leftHe.setId("he" + edge.getId() + "L");
		rightHe = new HalfEdge(v2, edge);
		rightHe.setId("he" + edge.getId() + "R");
		
		
		// Set the half-edges to the edge.
		edge.setLeftHalfEdge(leftHe);
		edge.setRightHalfEdge(rightHe);	
	
		return this.edge;
	}	
	
//  ****************************************************************************
} // end of the class
