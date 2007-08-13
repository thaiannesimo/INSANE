/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.awt.Point;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;

/** Gets the end point to stretch an object.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 26/07/2007
 * @version 09/08/2007
 */

public class StretchStage2Command implements Command {
	
    private InternalInterfacePrep intFrame;
    private PrepGeoController controller;
    private DrawingArea da;
	private IPoint3d pBase, pEnd;
	private Object obj;
	private Edge edgeSel;
	private ArrayList<Edge> edgesList, oldEdgeList;
	private Vertex vert;
    
//  ****************************************************************************
	
    /** The default constructor */
    public StretchStage2Command(InternalInterfacePrep parent, Object obj, Edge edge)
    {
        this.intFrame = parent;  
    	this.da = this.intFrame.getView().getDrawingArea();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.obj = obj;
        this.edgeSel = edge;
        this.edgesList = new ArrayList<Edge>();
        this.oldEdgeList = new ArrayList<Edge>();
    } 
    
//  ****************************************************************************
	
    /** Moves the vertex. */
    public void execute()
    {
        pEnd = new IPoint3d(da.getWorldPoint());

    	if (obj instanceof Vertex)
    	{
    		vert = (Vertex)obj;
    		
			Point pBox;
    		if (edgeSel.getShapeCurve() instanceof Arc)
    		{
    			if (edgeSel.getVEnd() == (Vertex)obj)
    			{
    				Arc arcCurve = (Arc)edgeSel.getShapeCurve();
    				IPoint3d p1 = arcCurve.getStart();
    				IPoint3d pc  = arcCurve.getCenter();
    				IPoint3d pax = arcCurve.getAuxiliarPoint();
    				p1 = edgeSel.getVStart().getCoords();
    				Arc newArc = new Arc(pc, p1, pEnd, pax);
    				edgeSel.setShapeCurve(newArc);
    				edgeSel.getVEnd().setCoords(newArc.getEnd());
    				pBox = da.getViewPoint(newArc.getEnd().x, newArc.getEnd().y);
    				da.setShape(new Rectangle2D.Double(pBox.x - 10, pBox.y - 10, 20, 20));
    			}
    		}
    		else if (edgeSel.getShapeCurve() instanceof Circle)
        	{
    			IPoint3d pc = ((Circle)edgeSel.getShapeCurve()).getCenter();
    			Circle newCircle = new Circle(pc, pEnd);
    			edgeSel.setShapeCurve(newCircle);
        		vert.setCoords(pEnd);
    			pBox = da.getViewPoint(pEnd.x, pEnd.y);
        		da.setShape(new Rectangle2D.Double(pBox.x - 10, pBox.y - 10, 20, 20));
        	}
    		else
    		{
    			pBox = da.getViewPoint(pEnd.x, pEnd.y);
    			vert.setCoords(pEnd);
    			this.filterCurves(vert);
    			if (!edgesList.isEmpty()) { this.updatesCurveEdges(); }
    			da.setShape(new Rectangle2D.Double(pBox.x - 10, pBox.y - 10, 20, 20));
    			pBase = pEnd;
    		}
        	controller.getModel().update();
    	}
    	else
    	{
    		Edge edge = (Edge)obj;
    		Vertex v1 = null;
    		Vertex v2 = null;
    		
    		if ((edge.getShapeCurve() == null) || (edge.getShapeCurve() instanceof Arc))
    		{
        		v1 = edge.getVStart();
        		this.filterCurves(v1);
        		v2 = edge.getVEnd();
        		this.filterCurves(v2);
    		}
    		if (edge.getShapeCurve() instanceof Circle)
    		{
        		v1 = edge.getVStart();
        		this.filterCurves(v1);
        		v2 = edge.getVEnd();
    		}

    		IPoint3d p1 = v1.getCoords();
    		IPoint3d p2 = v2.getCoords();
    		double dx = pEnd.x - pBase.x;
    		double dy = pEnd.y - pBase.y;
    		IPoint3d p1new = new IPoint3d(p1.x + dx, p1.y + dy, p1.z);
    		IPoint3d p2new = new IPoint3d(p2.x + dx, p2.y + dy, p2.z);
    		v1.setCoords(p1new);
    		v2.setCoords(p2new);
    		edge.setVStart(v1);
    		edge.setVEnd(v2);

    		Point pBox = da.getViewPoint(pBase.x, pBase.y);
    		da.setShape(new Rectangle2D.Double(pBox.x - 7, pBox.y - 7, 14, 14));
    		da.repaint();
    		
    		if (!edgesList.isEmpty()) 
    		   { this.updateMovedCurve(v1, v2, dx, dy); }
    		
    		pBase = pEnd;
        	controller.getModel().update();
    	}
    }
    
//  ****************************************************************************
	
	/** Filters the edges that share a vertex and represents a curve. */
	public void filterCurves(Vertex v)
	{		
		Edge edge;

		HalfEdgePrepModel modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
		
		ListIterator<Edge> itr = modelHE.getPlanarSubdivision().getEdgeList().listIterator();
		while (itr.hasNext())
		{
			edge = (Edge)itr.next();
			if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v)))
			{
				if ((edge.getShapeCurve() instanceof Arc)  || (edge.getShapeCurve() instanceof Circle))
				{
				    if (!edgesList.contains(edge))
				    {
				    	edgesList.add(edge);
				    	
				    	Edge oldEdge = new Edge();
				    	oldEdge.setId(edge.getId());
				    	oldEdge.setVStart(new Vertex("", edge.getVStart().getCoords())); 
				    	oldEdge.setVEnd(new Vertex("", edge.getVEnd().getCoords())); 
				    	oldEdge.setShapeCurve(edge.getShapeCurve());
				    	oldEdge.setLeftHalfEdge(edge.getLeftHalfEdge());
				    	oldEdge.setRightHalfEdge(edge.getRightHalfEdge());
						oldEdgeList.add(oldEdge);
				    }
				}
			}
		}
	}    
	
//  ****************************************************************************	
	
	/** Updates the edges that represents a curve. */
	private void updatesCurveEdges()
	{
		Edge edge;
		
		for (int i=0; i<edgesList.size(); i++)
		{
			edge = edgesList.get(i);
    		
			double dx = pEnd.x - pBase.x;
    		double dy = pEnd.y - pBase.y;
			
    		if (edge.getShapeCurve() instanceof Arc)
			{

				Arc arc = (Arc)edge.getShapeCurve();
	    		IPoint3d p1new = new IPoint3d(arc.getStart().x + dx, arc.getStart().y + dy, arc.getStart().z);
	    		IPoint3d p2new = new IPoint3d(arc.getEnd().x + dx, arc.getEnd().y + dy, arc.getEnd().z);
				IPoint3d pc = arc.getCenter();
				IPoint3d paux = arc.getAuxiliarPoint();
				IPoint3d pcnew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
				IPoint3d paxnew = new IPoint3d(paux.x + dx, paux.y + dy, paux.z);

				Arc newArc = new Arc(pcnew, p1new, p2new, paxnew);
				edge.setShapeCurve(newArc);
				
				if (edge.getVEnd() == vert)
					{ edge.getVStart().setCoords(p1new); }
				else
					{ edge.getVEnd().setCoords(p2new); }
			}
			else if (edge.getShapeCurve() instanceof Circle)
			{
				IPoint3d pc = ((Circle)edge.getShapeCurve()).getCenter();
				IPoint3d pcnew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
				Circle newCircle = new Circle(pcnew, pEnd);
				edge.setShapeCurve(newCircle);
			}
		}
	}
	
//  ****************************************************************************	
	
	/** Updates the curve edges that was moved. */
	private void updateMovedCurve(Vertex v1, Vertex v2, double dx, double dy)
	{
		Edge edge;
		
		for (int i=0; i<edgesList.size(); i++)
		{
			edge = edgesList.get(i);
			
			if (edge.getShapeCurve() instanceof Arc)
			{
				Arc arc = (Arc)edge.getShapeCurve();
	    		IPoint3d p1new = new IPoint3d(arc.getStart().x + dx, arc.getStart().y + dy, arc.getStart().z);
	    		IPoint3d p2new = new IPoint3d(arc.getEnd().x + dx, arc.getEnd().y + dy, arc.getEnd().z);
				IPoint3d pc = arc.getCenter();
				IPoint3d paux = arc.getAuxiliarPoint();
				IPoint3d pcnew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
				IPoint3d paxnew = new IPoint3d(paux.x + dx, paux.y + dy, paux.z);
				Arc newArc = new Arc(pcnew, p1new, p2new, paxnew);
				edge.setShapeCurve(newArc);
				
				if ((edge.getVEnd() == v1) || (edge.getVEnd() == v2))
					{ edge.getVStart().setCoords(p1new); }
				else
					{ edge.getVEnd().setCoords(p2new); }
			}
			else if (edge.getShapeCurve() instanceof Circle)
			{
				Circle circle = (Circle)edge.getShapeCurve();
				IPoint3d p1 = circle.getPStart();
				IPoint3d p1new = new IPoint3d(p1.x + dx, p1.y + dy, p1.z);
				IPoint3d pc = circle.getCenter();
				IPoint3d pcNew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
				Circle newCircle = new Circle(pcNew, p1new);
				edge.setShapeCurve(newCircle);
			}	
		}
	}	
    
//  ****************************************************************************	

	/** Sets the pBase variable. */
    public void setBasePoint(IPoint3d p3d)
    {
    	this.pBase = p3d;
    }
    
   
//  ****************************************************************************
    
    /** Returns the pEnd variable. */
    public IPoint3d getEndPoint()
    {
    	return this.pEnd;
    } 
    
//  ****************************************************************************
    
    /** Returns the oldEdgesList variable. */
    public ArrayList<Edge> getOldEdgeList()
    {
    	return this.oldEdgeList;
    }
    
//  ****************************************************************************
    
    /** Returns the edgesList variable. */
    public ArrayList<Edge> getEdgesList()
    {
    	return this.edgesList;
    }
    
//  ****************************************************************************

    /** Impossible to undo - not implemented. */
    public void undo() 
    {
    }

//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
    
   
//	****************************************************************************  
}
