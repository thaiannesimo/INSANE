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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;

/** Gets the end point to stretch an object.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 26/07/2007
 * @version 28/07/2007
 */

public class StretchStage2Command implements Command {
	
    private InternalInterfacePrep intFrame;
    private PrepGeoController controller;
    private DrawingArea da;
	private IPoint3d pBase, pEnd;
	private Object obj;
	private Edge edgeSel;
    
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

    	if (obj instanceof Vertex)
    	{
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
        		Vertex v = (Vertex)obj;
        		v.setCoords(pEnd);
    			pBox = da.getViewPoint(pEnd.x, pEnd.y);
        		da.setShape(new Rectangle2D.Double(pBox.x - 10, pBox.y - 10, 20, 20));
        	}
    		else
    		{
        		Vertex v = (Vertex)obj;
        		v.setCoords(pEnd);
        		pBox = da.getViewPoint(pEnd.x, pEnd.y);
        		da.setShape(new Rectangle2D.Double(pBox.x - 10, pBox.y - 10, 20, 20));
    		}
    	}
    	else
    	{
    		Edge edge = (Edge)obj;
    		Vertex v1 = edge.getVStart();
    		Vertex v2 = edge.getVEnd();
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
    		
    		if (edge.getShapeCurve() instanceof Arc)
    		{
    			Arc arcCurve = (Arc)edge.getShapeCurve();
    			IPoint3d pc = arcCurve.getCenter();
    			IPoint3d pcNew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
    			IPoint3d pax = new IPoint3d(pcNew.x + 5.0, pcNew.y, pcNew.z);
    			Arc newArc = new Arc(pcNew, p1new, p2new, pax);
    			edge.setShapeCurve(newArc);
    			controller.compose();
    			da.repaint();
    		}
    		if (edge.getShapeCurve() instanceof Circle)
        	{
    			Circle circle = (Circle)edge.getShapeCurve();
    			IPoint3d pc = circle.getCenter();
    			IPoint3d pcNew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
    			Circle newCircle = new Circle(pcNew, p1new);
    			edge.setShapeCurve(newCircle);
        	}
    		da.setShape(new Rectangle2D.Double(pBox.x - 7, pBox.y - 7, 14, 14));
    		pBase = pEnd;
    	}
    	controller.getModel().update();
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
