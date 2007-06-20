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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A command to add lines, or just the initial or final point of a line,
 * using the mouse to enter data (the coords of the points).
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/02/2007
 * @version 18/06/2007
 */
public class AddRectangleMouseCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private PrepGeoController controller;
    private HalfEdgePrepModel modelHE;
    private DrawingArea da;
    private int click = 0;
    private Point2D pStart, pEnd;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgesList;

    
//*****************************************************************************
	
    /** Constructor method
	* @param parent The parent of this command.
	*/
    public AddRectangleMouseCommand(InternalInterfacePrep parent) 
    {
        this.intFrame = parent;
    }
    
//*****************************************************************************
    
	/** The execute method.<br>
	* It adds lines, or just the initial or final point of a line,
	* using the mouse to enter data (the coords of the points).
	*/
    public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        
        IPoint3d p1, p2, p3, p4;
        Vertex vert;
        ArrayList<IPoint3d> points3d = new ArrayList<IPoint3d>();
        vertexList = new ArrayList<Vertex>();
        edgesList = new ArrayList<Edge>();
        
        Point2D p2d = intFrame.getView().getDrawingArea().getWorldPoint();
        
        click ++;
        
        if (click == 1)
        {
        	pStart = p2d;
            PreviewZoomCommand pz = new PreviewZoomCommand(intFrame);
            pz.setInitialPoint(intFrame.getView().getDrawingArea().getViewPoint());
            da.setMovedCommand(pz);
            da.setRepainting(true);
        	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRectangle_msg2"));   
        }
        else
        {
        	pEnd = p2d;   
        	da.setMovedCommand(null);
        	da.setRepainting(false);
        	da.setShape(null);
        	
        	p1 = new IPoint3d(pStart.getX(), pStart.getY());
        	points3d.add(p1);
        	p2 = new IPoint3d(pEnd.getX(), pStart.getY());
        	points3d.add(p2);
        	p3 = new IPoint3d(pEnd.getX(), pEnd.getY());
        	points3d.add(p3);
        	p4 = new IPoint3d(pStart.getX(), pEnd.getY());
        	points3d.add(p4);

        	// cria os vértices
        	for (int i=0; i<points3d.size(); i++)
        	{
        		OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
        		vert = opMVFS.makeVertex(points3d.get(i));
        		vertexList.add(vert);
        	}
        	
        	int cont = 0;
			OpEulerMEV opMEV = new OpEulerMEV(modelHE);
			edgesList.add(opMEV.makeEdge(vertexList.get(0), vertexList.get(1)));
			if (!opMEV.isNewEdge()) { cont ++; }
			
			edgesList.add(opMEV.makeEdge(vertexList.get(1), vertexList.get(2)));
			if (!opMEV.isNewEdge()) { cont ++; }
			
			edgesList.add(opMEV.makeEdge(vertexList.get(2), vertexList.get(3)));
			if (!opMEV.isNewEdge()) { cont ++; }
			
			edgesList.add(opMEV.makeEdge(vertexList.get(3), vertexList.get(0)));
			if (!opMEV.isNewEdge()) { cont ++; }
					
			controller.compose();
			controller.renumElements();
			controller.getModel().update();
			((InsaneInterface)intFrame.getOwner()).addToUndo((Command)this.clone());
        	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRectangle_msg1"));
        	
        	if (cont > 0)
        	{
        		String msg = bundle.getString("cmdLine_msg10") + cont;
        		JOptionPane.showMessageDialog(null, msg,
        				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
        	}
        	click = 0;
        }    	

    }// execute
  	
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
		OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		opMVFS.addVertex(vertexList.get(i));
    	}
    	
		OpEulerMEV opMEV = new OpEulerMEV(modelHE);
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

