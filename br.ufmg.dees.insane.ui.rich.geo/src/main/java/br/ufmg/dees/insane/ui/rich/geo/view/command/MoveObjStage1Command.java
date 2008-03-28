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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/** This command is the first stage to the move command.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/09/2007
 * @version 17/09/2007
 */
public class MoveObjStage1Command implements Command, Cloneable {
	
    private final InternalInterfaceGeo intFrame;
    private final InsaneInterface frame;
    private final GeoPrepController controller;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeList;
    private final ArrayList<Object> selected;
    private final ResourceBundle bundle;
    private int clicks = 0;
    private final DrawingArea da;
    private IPoint3d p3di;
    private double dx, dy;
    private MoveObjStage2Command cmdMove2;
    private final HalfEdgeDataStructure dataStructure;
    
//  ****************************************************************************
	
    /** The default constructor */
    public MoveObjStage1Command(InternalInterfaceGeo parent)
    {
        this.intFrame = parent; 
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
    } 
    
//  ****************************************************************************
	
    /** Make copies of the selected edges. */
    public void execute()
    {
    	clicks++;

    	if (clicks == 1)
    	{
        	this.vertexList = new ArrayList<Vertex>();
        	this.edgeList = new ArrayList<Edge>();
    		p3di = new IPoint3d(da.getWorldPoint());
    		for (int i=0; i<selected.size(); i++)
    		{
    			Object obj = selected.get(i);
    			if (obj instanceof Edge)   { this.filterEdge((Edge)obj); }
    			if (obj instanceof Face)   { this.filterFace((Face)obj); }
    		}
    		this.cmdMove2 = new MoveObjStage2Command(intFrame);
    		cmdMove2.setBasePoint(p3di);
    		cmdMove2.setVertexList(vertexList);
    		cmdMove2.setEdgeList(edgeList);
    		da.setMovedCommand(cmdMove2);
    		da.setRepainting(true);
    		frame.getStatusBar().addText(bundle.getString("cmdMoveObj_msg1"));
    		frame.addToUndo((Command)this.clone());
    	}
    	else
    	{
    		selected.clear();
    		frame.addToUndo((Command)this.clone());
    		CancelCommand cmdCancel = new CancelCommand(intFrame);
    		cmdCancel.execute();
    	}

    }
    
//  ****************************************************************************
    
    /** Makes a list of vertex from the edges that will be moved. */
    private void filterEdge(Edge edge)
    {		
    	Vertex v1 = edge.getVStart();
		if (!vertexList.contains(v1)) { vertexList.add(v1); }
		
    	Vertex v2 = edge.getVEnd();
		if (!vertexList.contains(v2)) { vertexList.add(v2); }

		if (!edgeList.contains(edge)) { edgeList.add(edge); }
    } 
    
//  ****************************************************************************
    
    /** Makes a list of vertex and edges from the face that will be moved. */
    private void filterFace(Face face)
    {		
    	LinkedList<Vertex> temp1 = dataStructure.getVerticesFace(face);
    	Iterator<Vertex> itrV = temp1.iterator();
    	while (itrV.hasNext()) 
    	{
    	    Vertex v = itrV.next();
    	    if (!vertexList.contains(v)) { vertexList.add(v); } 
    	}
    	
    	LinkedList<Edge> temp2 = dataStructure.getEdges(face);
    	Iterator<Edge> itrE = temp2.iterator();
    	while (itrE.hasNext()) 
    	{
    		Edge edge = itrE.next();
    		if (!edgeList.contains(edge)) { edgeList.add(edge); }
    	}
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
       	Edge edge;
    	IPoint3d p1n, p2n;
    	
		dx = -1 * (cmdMove2.getFinalPoint().getX() - p3di.getX());
		dy = -1 * (cmdMove2.getFinalPoint().getY() - p3di.getY());
		
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		Vertex v = vertexList.get(i);
    		v.setCoords(changePointCoords(v.getCoords()));
    	}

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
        
        controller.getModel().update();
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
        	MoveObjStage1Command cmd = (MoveObjStage1Command)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
