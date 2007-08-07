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
import br.ufmg.dees.insane.commons.view.InsaneInterface;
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
 * @version 07/08/2007
 */

public class StretchStage2Command implements Command {
	
    private InternalInterfacePrep intFrame;
    private PrepGeoController controller;
    private DrawingArea da;
	private IPoint3d pBase, pEnd;
	private Object obj;
	private Edge edgeSel;
	private ArrayList<Edge> edgesList;
    
//  ****************************************************************************
	
    /** The default constructor */
    public StretchStage2Command(InternalInterfacePrep parent, Object obj, Edge edge)
    {
        this.intFrame = parent;  
    	this.da = this.intFrame.getView().getDrawingArea();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.obj = obj;
        this.edgeSel = edge;
    } 
    
//  ****************************************************************************
	
    /** Moves the vertex. */
    public void execute()
    {
        pEnd = new IPoint3d(da.getWorldPoint());
        
        this.edgesList = new ArrayList<Edge>();
    	
    	if (obj instanceof Vertex)
    	{
    		Vertex v = (Vertex)obj;
            this.filterCurves(v);
			v.setCoords(pEnd);
			Point pBox = da.getViewPoint(pEnd.x, pEnd.y);
			da.setShape(new Rectangle2D.Double(pBox.x - 10, pBox.y - 10, 20, 20));
			if (!edgesList.isEmpty()) { this.updatesCurveEdges(); }
    	}
    	else
    	{
    		Edge edge = (Edge)obj;
    		Vertex v1 = null;
    		Vertex v2 = null;
    		
    		if (edge.getShapeCurve() == null)
    		{
        		v1 = edge.getVStart();
        		this.filterCurves(v1);
        		v2 = edge.getVEnd();
        		this.filterCurves(v2);
    		}
    		else if (edge.getShapeCurve() instanceof Circle)
    		{
        		v1 = edge.getVStart();
        		this.filterCurves(v1);
        		v2 = edge.getVEnd();
    		}
    		else if (edge.getShapeCurve() instanceof Arc)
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
    		
    		if (!edgesList.isEmpty()) { this.updateMovedCurve(dx, dy, p1new, p2new); }
    		
    		pBase = pEnd;
    	}
    	controller.getModel().update();
    }
    
//  ****************************************************************************
	
	/** Filters the edges that share a vertex and represents a curve. */
	public void filterCurves(Vertex v)
	{
		Edge edge;

		HalfEdgePrepModel modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
		
		ListIterator itr = modelHE.getPlanarSubdivision().getEdgeList().listIterator();
		while (itr.hasNext())
		{
			edge = (Edge)itr.next();
			if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v)))
			{
				if ((edge.getShapeCurve() instanceof Arc)  || 
					(edge.getShapeCurve() instanceof Circle))
				    { edgesList.add(edge); }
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

			if (edge.getShapeCurve() instanceof Arc)
			{
//	    		double dx = pEnd.x - pBase.x;
//	    		double dy = pEnd.y - pBase.y;
//
//				Arc arcCurve = (Arc)edge.getShapeCurve();
//				
//	    		IPoint3d p1new = new IPoint3d(arcCurve.getStart().x + dx, arcCurve.getStart().y + dy, arcCurve.getStart().z);
//	    		IPoint3d p2new = new IPoint3d(arcCurve.getEnd().x + dx, arcCurve.getEnd().y + dy, arcCurve.getEnd().z);
//	    		
//				IPoint3d pc = arcCurve.getCenter();
//				IPoint3d pcNew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
//				IPoint3d pax = new IPoint3d(pcNew.x + 5.0, pcNew.y, pcNew.z);
//				Arc newArc = new Arc(pcNew, p1new, p2new, pax);
//				edge.setShapeCurve(newArc);
//				edge.getVEnd().setCoords(newArc.getEnd());
				edge.setShapeCurve(null);

			}
			else if (edge.getShapeCurve() instanceof Circle)
			{
				IPoint3d pc = ((Circle)edge.getShapeCurve()).getCenter();
				Circle newCircle = new Circle(pc, pEnd);
				edge.setShapeCurve(newCircle);
			}	
		}
	
	}
	
//  ****************************************************************************	
	
	/** Updates the curve edges that was moved. */
	private void updateMovedCurve(double dx, double dy, IPoint3d p1new, IPoint3d p2new)
	{
		Edge edge;
		
		for (int i=0; i<edgesList.size(); i++)
		{
			edge = edgesList.get(i);

			if (edge.getShapeCurve() instanceof Arc)
			{
				Arc arcCurve = (Arc)edge.getShapeCurve();
				IPoint3d pc = arcCurve.getCenter();
				IPoint3d pcNew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
				IPoint3d pax = new IPoint3d(pcNew.x + 5.0, pcNew.y, pcNew.z);
				Arc newArc = new Arc(pcNew, p1new, p2new, pax);
				edge.setShapeCurve(newArc);
				edge.getVEnd().setCoords(newArc.getEnd());
			}
			else if (edge.getShapeCurve() instanceof Circle)
			{
				Circle circle = (Circle)edge.getShapeCurve();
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

//    /** The vertex will be moved back to the original position. */
    public void undo() 
    {
    }

//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
    
   
//	****************************************************************************  
}
