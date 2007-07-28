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
import br.ufmg.dees.insane.util.geometry.Curve;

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
    
//  ****************************************************************************
	
    /** The default constructor */
    public StretchStage2Command(InternalInterfacePrep parent)
    {
        this.intFrame = parent;  
    	this.da = this.intFrame.getView().getDrawingArea();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
    } 
    
//  ****************************************************************************
	
    /** Moves the vertex. */
    public void execute()
    {
    	pEnd = new IPoint3d(da.getWorldPoint());

    	Object obj = controller.getSelection().get(0);

    	if (obj instanceof Vertex)
    	{
    		Vertex v = (Vertex)obj;
    		v.setCoords(pEnd);
    		Point pAux = da.getViewPoint(pEnd.x, pEnd.y);
    		da.setShape(new Rectangle2D.Double(pAux.x - 10, pAux.y - 10, 20, 20));
    	}
    	
    	if (obj instanceof Edge)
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
    		Point pBox = da.getViewPoint((p1new.x + p2new.x)/2, (p1new.y + p2new.y)/2);
        	
    		if (edge.getShapeCurve() instanceof Arc)
    		{
    			Arc arcCurve = (Arc)edge.getShapeCurve();
    			IPoint3d pc = arcCurve.getCenter();
    			IPoint3d pcNew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
    			IPoint3d pax = new IPoint3d(pcNew.x + 5.0, pcNew.y, pcNew.z);
    			Curve newCurve = new Arc(pcNew, p1new, p2new, pax);
    			edge.setShapeCurve(newCurve);
    			pBox = da.getViewPoint(pcNew.x, pcNew.y);
    		}
    		if (edge.getShapeCurve() instanceof Circle)
        	{
    			Circle circle = (Circle)edge.getShapeCurve();
    			IPoint3d pc = circle.getCenter();
    			IPoint3d pcNew = new IPoint3d(pc.x + dx, pc.y + dy, pc.z);
    			Curve newCurve = new Circle(pcNew, p1new);
    			edge.setShapeCurve(newCurve);
        		pBox = da.getViewPoint(pcNew.x, pcNew.y);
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
