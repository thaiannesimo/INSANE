/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.util.ListIterator;

import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * This class represents the Euler operator MEV (Make Edge, Vertex).
 * @author Ferreira, Reginaldo
 * @since 14/02/2007
 * @version 11/09/2007
 */
public class OpEulerME {
	
	private final HalfEdgeDataStructure dataStructure;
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
	public OpEulerME(HalfEdgeDataStructure mdlHE)
	{
		this.dataStructure = mdlHE;
	}
	
//  ****************************************************************************
	
	/** Make an new edge using two vertex that already exist. */
	public Edge makeEdge(Vertex v1, Vertex v2)
	{
		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (dataStructure.getNumberOfEdge() + 1));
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
    		dataStructure.addEdgeInPSList(newEdge);
    	}
    	
		return this.edgeToReturn;
	}
	
//  ****************************************************************************
	
	/** Make an new edge using two vertex that already exist. 
	 * @return edgeToReturn: the new edge or one that already exist.
	 */
	public Edge makeEdge(Vertex v1, Vertex v2, Curve curve)
	{
		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (dataStructure.getNumberOfEdge() + 1));
		newEdge.setVStart(v1);
		newEdge.setVEnd(v2);
		newEdge.setShapeCurve(curve);
				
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
    		dataStructure.addEdgeInPSList(newEdge);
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
		newEdge.setId("" + (dataStructure.getNumberOfEdge() + 1));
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
    		dataStructure.addEdgeInPSList(newEdge);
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
		newEdge.setId("" + (dataStructure.getNumberOfEdge() + 1));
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
    		dataStructure.addEdgeInPSList(newEdge);
    	}
    	
		return this.edgeToReturn;
	}
	
//  ****************************************************************************
	
	/** Adds a edge to the Planar Subdivision. */
	public void addEdge(Edge edge)
	{
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		if (!plnSub.getEdgeList().contains(edge)) { dataStructure.addEdgeInPSList(edge); }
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
        PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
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
        		
        		if ((ctrl1_n.getX() == ctrl1_e.getX()) && (ctrl1_n.getY() == ctrl1_e.getY()) && (ctrl1_n.getZ() == ctrl1_e.getZ()))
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
        		
        		if ( ((ctrl1_n.getX() == ctrl1_e.getX()) && (ctrl1_n.getY() == ctrl1_e.getY()) && (ctrl1_n.getZ() == ctrl1_e.getZ())) &&
        		     ((ctrl2_n.getX() == ctrl2_e.getX()) && (ctrl2_n.getY() == ctrl2_e.getY()) && (ctrl2_n.getZ() == ctrl2_e.getZ())) )
        			{ equalsCtrlPt = true;}
        		else
        			{ equalsCtrlPt = false; }
        	}
        	
        	if ( (shapeCurveNewEdge instanceof Arc) &  (shapeCurveMdl instanceof Arc) )
        	{
        		IPoint3d pc_n = ((Arc)newEdge.getShapeCurve()).getCenter();
        		IPoint3d pc_e = ((Arc)shapeCurveMdl).getCenter();
        		
        		if ( (pc_n.getX() == pc_e.getX()) && (pc_n.getY() == pc_e.getY()) && (pc_n.getZ() == pc_e.getZ()))
           			{ equalsCtrlPt = true;}
           		else
           			{ equalsCtrlPt = false; }
        	}

        	
        	if ( ((p1n.getX() == p1e.getX()) && (p1n.getY() == p1e.getY()) && (p1n.getZ() == p1e.getZ())) &&
        	     ((p2n.getX() == p2e.getX()) && (p2n.getY() == p2e.getY()) && (p2n.getZ() == p2e.getZ())) ||
        	     
        	     ((p2n.getX() == p1e.getX()) && (p2n.getY() == p1e.getY()) && (p2n.getZ() == p1e.getZ())) &&
        	     ((p1n.getX() == p2e.getX()) && (p1n.getY() == p2e.getY()) && (p1n.getZ() == p2e.getZ()))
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
