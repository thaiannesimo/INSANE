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
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.PreviewZoomCommand;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.DrawRectangleDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A command to add a retangular face using the mouse.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/02/2007
 * @version 11/09/2007
 */
public class AddFaceMouseCommand implements Command, Cloneable {
    
    private final InternalInterfaceGeo intFrame;
    private final InsaneInterface frame;
    private final GeoPrepController controller;
    private final HalfEdgeDataStructure dataStructure;
    private final DrawingArea da;
    private Face face;
    private int clicks = 0;
    private IPoint3d pStart, pEnd;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeList;
    private final ResourceBundle bundle;
    
//*****************************************************************************
	
    /** Constructor method
	* @param parent The parent of this command.
	*/
    public AddFaceMouseCommand(InternalInterfaceGeo parent) 
    {
        this.intFrame = parent;
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
    }
    
//*****************************************************************************
    
	/** The execute method.<br>
	* It adds lines, or just the initial or final point of a line,
	* using the mouse to enter data (the coords of the points).
	*/
    public void execute()
    {
    	this.vertexList = new ArrayList<Vertex>();
    	this.edgeList = new ArrayList<Edge>();
        
        Point2D po = da.getWorldPoint();
        
        clicks ++;
        
        if (clicks == 1)
        {
        	pStart = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
            PreviewZoomCommand pz = new PreviewZoomCommand(intFrame);
            pz.setInitialPoint(intFrame.getView().getDrawingArea().getViewPoint());
            intFrame.getView().getDrawingArea().setMovedCommand(pz);
            intFrame.getView().getDrawingArea().setRepainting(true); 
        	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdFace_msg2"));
        	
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
        ArrayList<IPoint3d> points3d = new ArrayList<IPoint3d>();
        
    	da.setMovedCommand(null);
    	da.setRepainting(false);
    	da.setShape(null);
    	
    	// cria os pontos 3d para os v�rtices.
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
    		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
    		vert = opMVFS.makeVertex(points3d.get(i));
    		vertexList.add(vert);
    	}
    	
    	// cria arestas
		OpEulerME opMEV= new OpEulerME(dataStructure);
		edgeList.add(opMEV.makeEdge(vertexList.get(0), vertexList.get(1)));
		edgeList.add(opMEV.makeEdge(vertexList.get(1), vertexList.get(2)));
		edgeList.add(opMEV.makeEdge(vertexList.get(2), vertexList.get(3)));
		edgeList.add(opMEV.makeEdge(vertexList.get(3), vertexList.get(0)));

    	// cria a face a partir das arestas filtradas acima.
    	LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    	heList = FaceTools.getHalfEdgesToFace(edgeList);
    	
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		face = opMF.makeFace(heList);
		Vertex vC = ComputationalGeometry.barycentre(dataStructure.getVerticesFace(face));
		face.setValue("CENTER", vC.getCoords());

		if (opMF.isNewFace() == true)
		{
			controller.renumElements();
			controller.compose();
			controller.getModel().update();
		}
		else
		{
        	String msg = bundle.getString("dlgExistFace");
        	JOptionPane.showMessageDialog(null, msg,
        		bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
    	

		((InsaneInterface)intFrame.getOwner()).addToUndo((Command)this.clone());
		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdFace_msg1"));
    	clicks = 0;
    }
  
 	
//	****************************************************************************		
	
    /** Undo: remove the vertex that was created. */
    public void undo()
    {
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		controller.remove(vertexList.get(i));
    		controller.remove(face);
			controller.compose();
			controller.getModel().update();
    	}
    }
    
//  ****************************************************************************
	
	/** The redo method - not implemented yet. */
    public void redo()
    {
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		opMVFS.addVertex(vertexList.get(i));
    	}
    	
		OpEulerME opMEV = new OpEulerME(dataStructure);
    	for (int i=0; i<edgeList.size(); i++)
    	{
    		opMEV.addEdge(edgeList.get(i));
    	}
    	
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		opMF.addFace(face);
		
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
            AddFaceMouseCommand cmd = (AddFaceMouseCommand)super.clone();
			return cmd;
        }
        catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }
	
//  ****************************************************************************
}

