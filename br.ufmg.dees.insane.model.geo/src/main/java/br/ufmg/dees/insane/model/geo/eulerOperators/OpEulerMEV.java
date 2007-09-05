package br.ufmg.dees.insane.model.geo.eulerOperators;

import java.util.ListIterator;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * This class represents the Euler operator MEV (Make Edge, Vertex).
 * @author Ferreira, Reginaldo
 * @since 14/02/2007
 * @version 04/09/2007
 */
public class OpEulerMEV {
	
	private HalfEdgePrepModel modelHE;
	private Edge newEdge;
	private HalfEdge leftHe, rightHe;
	private Edge edgeToReturn;
	private Boolean isNewEdge;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator adds a new edge and a new vertex in the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 */
	public OpEulerMEV(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Make an new edge using two vertex that already exist. */
	public Edge makeEdge(Vertex v1, Vertex v2)
	{
		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (modelHE.getNumberOfEdge() + 1));
		newEdge.setVStart(v1);
		newEdge.setVEnd(v2);
				
    	if (this.contains(newEdge))
		{
    		isNewEdge = false;
		}
    	else
    	{
    		// Make the half-edges
    		leftHe = new HalfEdge(v1, newEdge);
    		leftHe.setId("he" + newEdge.getId() + "L");
    		rightHe = new HalfEdge(v2, newEdge);
    		rightHe.setId("he" + newEdge.getId() + "R");
    		
    		// Set the half-edges to the edge.
    		newEdge.setLeftHalfEdge(leftHe);
    		newEdge.setRightHalfEdge(rightHe);
    		
    		isNewEdge = true;
    		edgeToReturn = newEdge;
    		modelHE.addEdgeInPSList(newEdge);
    	}
    	
		return this.edgeToReturn;
	}
	
//  ****************************************************************************
	
	/** Make an new edge using two vertex that already exist. */
	public Edge makeEdge(Vertex v1, Vertex v2, Curve c)
	{
		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (modelHE.getNumberOfEdge() + 1));
		newEdge.setVStart(v1);
		newEdge.setVEnd(v2);
		newEdge.setShapeCurve(c);
				
    	if (this.contains(newEdge))
		{
    		isNewEdge = false;
		}
    	else
    	{
    		// Make the half-edges
    		leftHe = new HalfEdge(v1, newEdge);
    		leftHe.setId("he" + newEdge.getId() + "L");
    		rightHe = new HalfEdge(v2, newEdge);
    		rightHe.setId("he" + newEdge.getId() + "R");
    		
    		// Set the half-edges to the edge.
    		newEdge.setLeftHalfEdge(leftHe);
    		newEdge.setRightHalfEdge(rightHe);
    		
    		isNewEdge = true;
    		edgeToReturn = newEdge;
    		modelHE.addEdgeInPSList(newEdge);
    	}
    	
		return this.edgeToReturn;
	}	
	
//  ****************************************************************************
	
	/** Make an new edge using one vertex that already exist and a new point. */
	public Edge makeEdge(Vertex v1, IPoint3d p3d)
	{
		// Make the end vertex
		Vertex v2 = new Vertex("",p3d);
		
		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (modelHE.getNumberOfEdge() + 1));
		newEdge.setVStart(v1);
		newEdge.setVEnd(v2);
				
    	if (this.contains(newEdge))
		{
    		isNewEdge = false;
		}
    	else
    	{
    		// Make the half-edges
    		leftHe = new HalfEdge(v1, newEdge);
    		leftHe.setId("he" + newEdge.getId() + "L");
    		rightHe = new HalfEdge(v2, newEdge);
    		rightHe.setId("he" + newEdge.getId() + "R");
    		
    		// Set the half-edges to the edge.
    		newEdge.setLeftHalfEdge(leftHe);
    		newEdge.setRightHalfEdge(rightHe);
    		
    		isNewEdge = true;
    		edgeToReturn = newEdge;
    		modelHE.addEdgeInPSList(newEdge);
    	}
    	
		return this.edgeToReturn;

	}
	
//  ****************************************************************************
	
	/** Make a new edge and two new vertex using 3d points. */
	public Edge makeEdge(IPoint3d p3dStart, IPoint3d p3dEnd)
	{
		// Make the vertex.
		Vertex v1 = new Vertex("",p3dStart);
		Vertex v2 = new Vertex("",p3dEnd);
		
		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (modelHE.getNumberOfEdge() + 1));
		newEdge.setVStart(v1);
		newEdge.setVEnd(v2);
				
    	if (this.contains(newEdge))
		{
    		isNewEdge = false;
		}
    	else
    	{
    		// Make the half-edges
    		leftHe = new HalfEdge(v1, newEdge);
    		leftHe.setId("he" + newEdge.getId() + "L");
    		rightHe = new HalfEdge(v2, newEdge);
    		rightHe.setId("he" + newEdge.getId() + "R");
    		
    		// Set the half-edges to the edge.
    		newEdge.setLeftHalfEdge(leftHe);
    		newEdge.setRightHalfEdge(rightHe);	
    		
    		isNewEdge = true;
            edgeToReturn = newEdge;
    		modelHE.addEdgeInPSList(newEdge);
    	}
    	
		return this.edgeToReturn;
	}
	
//  ****************************************************************************
	
	/** Adds a edge to the Planar Subdivision. */
	public void addEdge(Edge edge)
	{
		PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
		if (!plnSub.getEdgeList().contains(edge)) { modelHE.addEdgeInPSList(edge); }
	}
	
//  ****************************************************************************
    
    /** Verify if the model already contains one edge. */
    private boolean contains(Edge newEdge)
    {
    	Edge edgeMdl;
    	Curve shapeCurveMdl, shapeCurveNewEdge;
    	Boolean equalsCtrlPt;
    	
    	shapeCurveNewEdge = newEdge.getShapeCurve();
    	

        IPoint3d p1n, p2n, p1e, p2e;
        PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
        ListIterator<Edge> itr = plnSub.getEdgeList().listIterator();
        while(itr.hasNext())
        {
        	equalsCtrlPt = false;
        	
        	edgeMdl = itr.next();
        	
            p1e = edgeMdl.getVStart().getCoords();
            p2e = edgeMdl.getVEnd().getCoords();            
            
            p1n = newEdge.getVStart().getCoords();
            p2n = newEdge.getVEnd().getCoords();
        	
        	shapeCurveMdl = edgeMdl.getShapeCurve();
        	
        	
        	if ( (shapeCurveNewEdge instanceof QuadraticCurve) && (shapeCurveMdl instanceof QuadraticCurve) )
        	{
        		IPoint3d ctrl1_n = ((QuadraticCurve)newEdge.getShapeCurve()).getControlPoint();
        		IPoint3d ctrl1_e = ((QuadraticCurve)shapeCurveMdl).getControlPoint();
        		
        		if ((ctrl1_n.x == ctrl1_e.x) && (ctrl1_n.y == ctrl1_e.y) && (ctrl1_n.z == ctrl1_e.z))
        			{ equalsCtrlPt = true; }
        		else 
        			{ equalsCtrlPt = false; }
        	}
        	
        	
        	if ( (shapeCurveNewEdge instanceof CubicCurve) &&  (shapeCurveMdl instanceof CubicCurve) )
        	{
        		IPoint3d ctrl1_n = ((CubicCurve)newEdge.getShapeCurve()).getControlPoint1();
        		IPoint3d ctrl2_n = ((CubicCurve)newEdge.getShapeCurve()).getControlPoint2();
        		
        		IPoint3d ctrl1_e = ((CubicCurve)shapeCurveMdl).getControlPoint1();
        		IPoint3d ctrl2_e = ((CubicCurve)shapeCurveMdl).getControlPoint2();
        		
        		if ( ((ctrl1_n.x == ctrl1_e.x) && (ctrl1_n.y == ctrl1_e.y) && (ctrl1_n.z == ctrl1_e.z)) &&
        		     ((ctrl2_n.x == ctrl2_e.x) && (ctrl2_n.y == ctrl2_e.y) && (ctrl2_n.z == ctrl2_e.z)) )
        			{ equalsCtrlPt = true;}
        		else
        			{ equalsCtrlPt = false; }
        	}
        	
        	if ( (shapeCurveNewEdge instanceof Arc) &  (shapeCurveMdl instanceof Arc) )
        	{
        		IPoint3d pc_n = ((Arc)newEdge.getShapeCurve()).getCenter();
        		IPoint3d pc_e = ((Arc)shapeCurveMdl).getCenter();
        		
        		if ( (pc_n.x == pc_e.x) && (pc_n.y == pc_e.y) && (pc_n.z == pc_e.z))
           			{ equalsCtrlPt = true;}
           		else
           			{ equalsCtrlPt = false; }
        	}

        	
        	if ( ((p1n.x == p1e.x) && (p1n.y == p1e.y) && (p1n.z == p1e.z)) &&
        	     ((p2n.x == p2e.x) && (p2n.y == p2e.y) && (p2n.z == p2e.z)) ||
        	     
        	     ((p2n.x == p1e.x) && (p2n.y == p1e.y) && (p2n.z == p1e.z)) &&
        	     ((p1n.x == p2e.x) && (p1n.y == p2e.y) && (p1n.z == p2e.z))
        	)
            {	
            	if ((shapeCurveMdl != null) & (equalsCtrlPt == true))
            	{
            		edgeToReturn = edgeMdl;
            		return true;
            	}
            	if (shapeCurveMdl == null)
            	{
            		edgeToReturn = edgeMdl;
            		return true;
            	}
            }
        }// end while
        
        return false;    	
    	
    } 	
    
//  ****************************************************************************    
	
    /** Returns the isNewEdge variable. */
	public Boolean isNewEdge() 
	{
		return isNewEdge;
	}    
	
//  ****************************************************************************
} // end of the class
