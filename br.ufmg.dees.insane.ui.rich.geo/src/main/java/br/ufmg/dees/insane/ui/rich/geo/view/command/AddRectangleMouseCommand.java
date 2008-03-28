/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.PreviewZoomCommand;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.DrawRectangleDialog;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/** This command draw four lines making a rectangle.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/02/2007
 * @version 11/09/2007
 */
public class AddRectangleMouseCommand implements Command, Cloneable {
    
    private final InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private HalfEdgeDataStructure HalfEdgeDataStructure;
    private DrawingArea da;
    private int clicks = 0;
    private IPoint3d pStart, pEnd;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgesList;
    private ResourceBundle bundle;

    
//*****************************************************************************
	
    /** Constructor method
	* @param parent The parent of this command.
	*/
    public AddRectangleMouseCommand(InternalInterfaceGeo parent) 
    {
        this.intFrame = parent;
    }
    
//*****************************************************************************
    
	/** The execute method. */
    public void execute()
    {
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.HalfEdgeDataStructure = (this.intFrame.getModel()).getDataStructure();
        this.vertexList = new ArrayList<Vertex>();
        this.edgesList = new ArrayList<Edge>();
        
        Point2D po = da.getWorldPoint();
        
        clicks ++;
        
        if (clicks == 1)
        {
    		pStart = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
            PreviewZoomCommand pz = new PreviewZoomCommand(intFrame);
            pz.setInitialPoint(intFrame.getView().getDrawingArea().getViewPoint());
            da.setMovedCommand(pz);
            da.setRepainting(true);
        	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRectangle_msg2"));
        	
	    	if (intFrame.isKeyboardOn())
	    	{
	    		DrawRectangleDialog dlg = new DrawRectangleDialog(frame);
	    		if (dlg.getOptionButton() == 0)
	    		{ 
	    			pEnd = new IPoint3d(pStart.getX() + dlg.getRecWidth(), pStart.getY() + dlg.getRecHeigth(), pStart.getZ());
	    			this.drawRectangle();
	    			clicks = 0;
	    		}
	    		else
	    		{ 
	    			controller.getModel().update();
	    			CancelCommand cmd = new CancelCommand(intFrame);
	    			cmd.execute();
	    		}	
	    	}
        }
        else
        {
        	pEnd = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
        	this.drawRectangle();
        }    	

    }// execute
    
//	****************************************************************************
    
    /** Draw a rectangle. */
    private void drawRectangle()
    {  
        IPoint3d p1, p2, p3, p4;
        Vertex vert;
        Edge edge;
        ArrayList<IPoint3d> points3d = new ArrayList<IPoint3d>();
        
    	da.setMovedCommand(null);
    	da.setRepainting(false);
    	da.setShape(null);
    	
    	p1 = pStart;
    	points3d.add(p1);
    	p2 = new IPoint3d(pEnd.getX(), pStart.getY(), pStart.getZ());
    	points3d.add(p2);
    	p3 = pEnd;
    	points3d.add(p3);
    	p4 = new IPoint3d(pStart.getX(), pEnd.getY(), pStart.getZ());
    	points3d.add(p4);

    	// cria os v�rtices
    	for (int i=0; i<points3d.size(); i++)
    	{
    		OpEulerMV opMVFS = new OpEulerMV(HalfEdgeDataStructure);
    		vert = opMVFS.makeVertex(points3d.get(i));
    		vertexList.add(vert);
    	}
    	
		OpEulerME opMEV = new OpEulerME(HalfEdgeDataStructure);
		
		edge = opMEV.makeEdge(vertexList.get(0), vertexList.get(1));
		if (opMEV.isNewEdge()) {edgesList.add(edge); }
		
		edge = opMEV.makeEdge(vertexList.get(1), vertexList.get(2));
		if (opMEV.isNewEdge()) {edgesList.add(edge); }
		
		edge = opMEV.makeEdge(vertexList.get(2), vertexList.get(3));
		if (opMEV.isNewEdge()) {edgesList.add(edge); }
		
		edge = opMEV.makeEdge(vertexList.get(3), vertexList.get(0));
		if (opMEV.isNewEdge()) {edgesList.add(edge);}
	
		controller.compose();
		controller.renumElements();
		controller.getModel().update();
		((InsaneInterface)intFrame.getOwner()).addToUndo((Command)this.clone());
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRectangle_msg1"));
    	
    	clicks = 0;
    }
  	
//	****************************************************************************		
	
	/** Undo: remove the vertex that was created. */
    public void undo()
    {
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		controller.remove(vertexList.get(i));
			controller.compose();
			controller.getModel().update();
    	}
    }
    
//  ****************************************************************************
	
	/** The redo method - not implemented yet. */
    public void redo()
    {
		OpEulerMV opMVFS = new OpEulerMV(HalfEdgeDataStructure);
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		opMVFS.addVertex(vertexList.get(i));
    	}
    	
		OpEulerME opMEV = new OpEulerME(HalfEdgeDataStructure);
    	for (int i=0; i<edgesList.size(); i++)
    	{
    		opMEV.addEdge(edgesList.get(i));
    	}
		
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
		da.repaint();
    }
    
// *****************************************************************************
	
	/** The clone method */
	@Override
	@SuppressWarnings("unchecked")
	public Object clone()
	{
        try {
            AddRectangleMouseCommand cmd = (AddRectangleMouseCommand)super.clone();
			return cmd;
        }
        catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }
	
//  ****************************************************************************
}

