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

package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.awt.Point;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/** This command is the second stage of the copy command.
 * It gets the end point to sets the new elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/09/2007
 * @version 17/09/2007
 */
public class MoveObjStage2Command implements Command, Cloneable {
	
    private final InternalInterfaceGeo intFrame;
    private final GeoPrepController controller;
    private ArrayList<Vertex> newVertexList;
    private ArrayList<Edge> edgeList;
    private double dx, dy;
    private final DrawingArea da;
    private IPoint3d pBase, p3df;
    
//  ****************************************************************************
	
    /** The default constructor */
    public MoveObjStage2Command(InternalInterfaceGeo parent)
    {
        this.intFrame = parent; 
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
    	this.da = this.intFrame.getView().getDrawingArea();
    } 
    
//  ****************************************************************************
	
    /** Make copies of the selected edges. */
    public void execute()
    {
        p3df = new IPoint3d(da.getWorldPoint());
        
        Point pBox = da.getViewPoint(p3df.getX(), p3df.getY());
        da.setShape(new Rectangle2D.Double(pBox.x - 10, pBox.y - 10, 20, 20));
        
		dx = p3df.getX() - pBase.getX();
        dy = p3df.getY() - pBase.getY();
        
        this.updateVertexPosition();
        this.updateEdges();

        pBase = p3df;
        controller.getModel().update();
    }
    
//  ****************************************************************************
    
    /** Sets the base point of the copy. */
    public void setBasePoint(IPoint3d pBase)
    {
    	this.pBase = pBase;
    }   
    
//  ****************************************************************************
    
    /** Sets a new position to all vertex. */
    private void updateVertexPosition()
    {
    	for (int i=0; i<newVertexList.size(); i++)
    	{
    		Vertex v = newVertexList.get(i);
    		v.setCoords(changePointCoords(v.getCoords()));
    	}
    }
    
//  ****************************************************************************
    
    /** Updates the edges. */
    private void updateEdges()
    {		
    	Edge edge;
    	IPoint3d p1n, p2n;

        for (int i=0; i<edgeList.size(); i++)
        {
        	edge = edgeList.get(i);
        	p1n = edge.getVStart().getCoords();
        	p2n = edge.getVEnd().getCoords();
        	
    		// Verify if the edge contain a curve.
    		if (edge.getShapeCurve() instanceof QuadraticCurve)
    		{
    			QuadraticCurve quadCurve = (QuadraticCurve)edge.getShapeCurve();
    			IPoint3d ctrl1n = this.changePointCoords(quadCurve.getControlPoint());
    			Curve newCurve = new QuadraticCurve(p1n, ctrl1n, p2n);
    			edge.setShapeCurve(newCurve);
    		}
    		else if (edge.getShapeCurve() instanceof CubicCurve)
    		{
    			CubicCurve cubCurve = (CubicCurve)edge.getShapeCurve();
    			IPoint3d ctrl1n = this.changePointCoords(cubCurve.getControlPoint1());
    			IPoint3d ctrl2n = this.changePointCoords(cubCurve.getControlPoint2());
    			Curve newCurve = new CubicCurve(p1n, ctrl1n, ctrl2n, p2n);
    			edge.setShapeCurve(newCurve);
    		}
    		else if (edge.getShapeCurve() instanceof Arc)
    		{
    			Arc arcCurve = (Arc)edge.getShapeCurve();
    			IPoint3d pcn = this.changePointCoords(arcCurve.getCenter());
    			IPoint3d pax = this.changePointCoords(arcCurve.getAuxiliarPoint());
    			Curve newCurve = new Arc(pcn, p1n, p2n, pax);
    			edge.setShapeCurve(newCurve);
    		}
    		else if (edge.getShapeCurve() instanceof Circle)
    		{
    			Circle circle = (Circle)edge.getShapeCurve();
    			IPoint3d pc = this.changePointCoords(circle.getCenter());
    			Curve newCurve = new Circle(pc, p1n);
    			edge.setShapeCurve(newCurve);
    		}
    		else
    		{
    			Curve newCurve = null;
    			edge.setShapeCurve(newCurve);
    		}
        }// for
    }
            
//  ****************************************************************************    
    
    /** Sets the edge list. */
    public void setEdgeList(ArrayList<Edge> edgeList)
    {
    	this.edgeList = edgeList;
    }
    
//  **************************************************************************** 
    
    /** Returns a list with the vertex at new position. */
    public ArrayList<Vertex> getVertexList()
    {
    	return this.newVertexList;
    }
    
//  **************************************************************************** 
    
    /** Sets the newVertexList. */
    public void setVertexList(ArrayList<Vertex> vList)
    {
    	this.newVertexList = vList;
    }    
    
//  ****************************************************************************
    
    /** Returns the final point. */
    public IPoint3d getFinalPoint()
    {
    	return this.p3df;
    }

//  ****************************************************************************
    
    /** Change the coords of the point by the increments dx, dy and dz. */
    private IPoint3d changePointCoords(IPoint3d p3d)
    {
    	IPoint3d pChanged = new IPoint3d(p3d.getX() + dx, p3d.getY() + dy, p3d.getZ());
    	return pChanged;
    }  

//  ****************************************************************************

    /** Impossible to undo - not implemented. */
    public void undo()
    {
    }    
    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() 
    {
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	MoveObjStage2Command cmd = (MoveObjStage2Command)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
