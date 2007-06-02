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
import java.util.ArrayList;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Projection;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.FrameGeneratorDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/04/2007
 */
public class DrawFrameCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private PrepGeoController controller;
    private HalfEdgePrepModel modelHE;
    private ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
    private ArrayList<Edge> edgeBroken = new ArrayList<Edge>();
    private int columns, levels, zPlane;
    private Vertex newV;
    private Vertex[][][] arrayVertex;
    private int interferences;
    
//  ****************************************************************************
    
    /** The default constructor. */
    public DrawFrameCommand(InternalInterfacePrep parent)
    {
    	this.intFrame = parent;
    }
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.vertexList.clear();
        this.edgeBroken.clear();
        this.interferences = 0;
        
    	IPoint3d p3d;
    	Point p;
    	Object obj;
    	String msg = "";
    	
        FrameGeneratorDialog dlg = new FrameGeneratorDialog(intFrame);
        dlg.setVisible(true);

        if (dlg.getOptionButton() == 0)
        {
        	columns = dlg.getNumberOfColumns();
        	levels  = dlg.getNumberOfLevels();
        	zPlane  = dlg.getNumberOfZPlane();
        	double lx   = dlg.getColumnsWidth();
        	double ly   = dlg.getLevelsHeight();
        	double lz   = dlg.getZDeep();
        	double x0   = dlg.getXini();
        	double y0   = dlg.getYini();
        	double z0   = dlg.getZini();
        	
    		if (zPlane > 1)
    		{
    	        this.set3dProjection();
    		}

        	arrayVertex = new Vertex[levels][columns][zPlane];

        	for (int zp=0; zp<zPlane; zp++)
        	{
        		// Make the vertex
        		for (int l=0; l<levels; l++)
        		{
        			for (int c=0; c<columns; c++)
        			{
        				p3d = new IPoint3d( (x0 + c*lx), (y0 + l*ly), z0 + zp*lz);
        				p = InquiryView.getPointTransformed(intFrame, p3d);
        				obj = (Object)controller.getRepresents(p);
        				newV = this.getObjectAtPoint(obj, p3d);
        				arrayVertex[l][c][zp] = newV;
        				vertexList.add(newV);
        			}		
        		}
        	}// for
        	
    		this.drawEdges();
    		
    		controller.compose();
    		controller.fit();
    		controller.renumElements();
    		da.repaint();
    		controller.getModel().update(); 
    		frame.addToUndo((Command)this.clone());
    		msg = "Frame drawed: Columns= " + columns + "  Levels= " + levels +
    		"  Width= " + lx + "  Height= " + ly;;
    		frame.getStatusBar().addText(msg);
        }
    }// end execute
    
//  ****************************************************************************
    
    /** Generate the edges. */
    private void drawEdges()
    {
    	Edge newEdge;
    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
    	
		// Make the horizontal edges
		for (int zp=0; zp<zPlane; zp++)
		{	
			for (int l=1; l<levels; l++)
			{
				for (int c=0; c<columns-1; c++)
				{
					newEdge = new Edge();
					newEdge = opMEV.makeEdge(arrayVertex[l][c][zp],arrayVertex[l][c+1][zp]);
					if (!controller.contains(newEdge))
						{ controller.add(newEdge); }
					else
						{ interferences++; }
				}		
			}
		}

		// Make the vertical edges
		for (int zp=0; zp<zPlane; zp++)
		{
			for (int l=0; l<levels-1; l++)
			{
				for (int c=0; c<columns; c++)
				{
					newEdge = new Edge();
					newEdge = opMEV.makeEdge(arrayVertex[l][c][zp],arrayVertex[l+1][c][zp]);
					if (!controller.contains(newEdge))
						{ controller.add(newEdge); }
					else
						{ interferences++; }
				}		
			} 
		}
		
		// Make the edges in Z plane
		if (zPlane > 1)
		{
			for (int zp=0; zp<zPlane-1; zp++)
			{
				for (int l=1; l<levels; l++)
				{
					for (int c=0; c<columns; c++)
					{
						newEdge = new Edge();
						newEdge = opMEV.makeEdge(arrayVertex[l][c][zp],arrayVertex[l][c][zp+1]);
						if (!controller.contains(newEdge))
							{ controller.add(newEdge); }
						else
							{ interferences++; }
					}		
				} 
			}	
		}
		
    	if (interferences != 0)
    	{
    		String msg = "Edges that are overlaping (at all: " 
    			         + interferences + " )\n will not be generated.";
    		JOptionPane.showMessageDialog(null, msg,
    				"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}
    }
    
//  ****************************************************************************
    
    /** Verify if the vertex exist. */
    private Vertex getObjectAtPoint(Object obj, IPoint3d pt)
    {
    	Vertex v = null;
    	OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
    	
    	// Se o ponto est� sobre uma aresta...
    	if ((obj != null) && (obj instanceof Edge))
    	{
			v = opMVFS.makeVertex(pt);
			controller.add(v);
			this.breakAtIntersection( (Edge)obj, v);
    	}
    	// Se o ponto (pt) � um v�rtice existente...
    	else if ((obj != null) && (obj instanceof Vertex))
    	{
			v = (Vertex)obj;
    	}
    	// Caso n�o seja, cria um novo v�rtice com as coordenadas de pt.
		else
		{
			v = opMVFS.makeVertex(pt);
			controller.add(v);
		}  
    	
		return v;
    }  
    
//  ****************************************************************************
    
    /** Break de edge at vertex intersection. */
    private void breakAtIntersection(Edge edge, Vertex vn)
    {
    	Vertex eV1, eV2;
    	Edge newEdge1, newEdge2;
    	
    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerMEV op = new OpEulerMEV(modelHE);
		newEdge1 = op.makeEdge(eV1, vn);
		newEdge2 = op.makeEdge(vn, eV2);
				
		controller.add(newEdge1);
		controller.add(newEdge2);
		
		edgeBroken.add(edge);
		controller.remove(edge);
		
		controller.compose();
    } 
    
//  ****************************************************************************    
    
    /** Sets the transfomation. */
    private void set3dProjection()
    {
    	Projection projection = new Axonometric(-45,35.26);
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().clearTransformation();
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(projection);
		intFrame.getView().getViewState().setSnap(false);
		intFrame.getView().getDrawingArea().setSnap(false);
    	intFrame.getView().getViewState().setGrid(false);
    	intFrame.getView().getDrawingArea().setGrid(false);
    	frame.getStatusBar().setStateButtons();
    }
    

//  ****************************************************************************
	
    /** The undo removes the vertex stored in a list and all edges. */
    public void undo()
    {
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		controller.remove(vertexList.get(i));
    	}
    	
    	for (int j=0; j<edgeBroken.size(); j++)
    	{
    		controller.add(edgeBroken.get(j));
    	}
		controller.renumElements();	
		controller.compose();
		da.repaint();
		controller.getModel().update();
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented yet */
    public void redo()
    {
    	
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	public Object clone() {
        try {
        	DrawFrameCommand cmd = (DrawFrameCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}