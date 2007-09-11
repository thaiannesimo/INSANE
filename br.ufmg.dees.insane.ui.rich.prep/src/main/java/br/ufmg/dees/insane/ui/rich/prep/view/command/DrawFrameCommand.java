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

import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSECommand;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMEV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.FrameGeneratorDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/** This command is used to draw a 3D Frame.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/04/2007
 * @version 11/09/2007
 */
public class DrawFrameCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private GeoPrepController controller;
    private HalfEdgeDataStructure dataStructure;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeBroken;
    private ArrayList<Edge> edgesList;
    private int columns, levels, zPlane;
    private Vertex newV;
    private Vertex[][][] arrayVertex;
    private int interferences;
    private ResourceBundle bundle;
    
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
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.vertexList = new ArrayList<Vertex>();
        this.edgeBroken = new ArrayList<Edge>();
        this.edgesList = new ArrayList<Edge>();
        this.interferences = 0;
        
    	IPoint3d p3d;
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
        	
        	arrayVertex = new Vertex[levels][columns][zPlane];

        	for (int zp=0; zp<zPlane; zp++)
        	{
        		// Make the vertex
        		for (int l=0; l<levels; l++)
        		{
        			for (int c=0; c<columns; c++)
        			{
        				p3d = new IPoint3d( (x0 + c*lx), (y0 + l*ly), z0 + zp*lz);
                		OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);
                		newV = opMVFS.makeVertex(p3d);
        				arrayVertex[l][c][zp] = newV;
        				vertexList.add(newV);
        			}		
        		}
        	}// for
        	        	
    		this.drawEdges();
    		
    		controller.renumElements();
    		controller.compose();
    		da.repaint();
    		controller.getModel().update(); 
    		
    		frame.addToUndo((Command)this.clone());
    		
    		msg = bundle.getString("cmdDrawFrame_msg1") + columns + 
    		      bundle.getString("cmdDrawFrame_msg2") + levels +
    		      bundle.getString("cmdDrawFrame_msg3") + zPlane + 
    		      bundle.getString("cmdDrawFrame_msg4") + lx + 
    		      bundle.getString("cmdDrawFrame_msg5") + ly + 
    		      bundle.getString("cmdDrawFrame_msg6") + lz;
    		frame.getStatusBar().addText(msg);
    		
    		if (zPlane > 1)
    		{
    			SetPerspectiveSECommand cmd = new SetPerspectiveSECommand(intFrame);
    			cmd.execute();
    		}
        }
    }// end execute
    
//  ****************************************************************************
    
    /** Generate the edges. */
    private void drawEdges()
    {
    	Edge newEdge;
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
    	
		// Make the horizontal edges
		for (int zp=0; zp<zPlane; zp++)
		{	
			for (int l=1; l<levels; l++)
			{
				for (int c=0; c<columns-1; c++)
				{
					newEdge = new Edge();
					newEdge = opMEV.makeEdge(arrayVertex[l][c][zp],arrayVertex[l][c+1][zp]);
					edgesList.add(newEdge);
					if (!opMEV.isNewEdge())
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
					edgesList.add(newEdge);
					if (!opMEV.isNewEdge())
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
						edgesList.add(newEdge);
						if (!opMEV.isNewEdge())
						{ interferences++; }
					}		
				} 
			}	
		}
		
    	if (interferences != 0)
    	{
    		String msg = bundle.getString("cmdDrawFrame_msg7") + interferences + 
    		             bundle.getString("cmdDrawFrame_msg8");
    		JOptionPane.showMessageDialog(null, msg,
    				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    	}
    }
    

//  ****************************************************************************
    
//    /** Break de edge at vertex intersection. */
//    private void breakAtIntersection(Edge edge, Vertex vn)
//    {
//    	Vertex eV1, eV2;
//    	Edge newEdge1, newEdge2;
//    	
//    	eV1 = edge.getVStart();
//    	eV2 = edge.getVEnd();
//    	
//		OpEulerMEV op = new OpEulerMEV(dataStructure);
//		newEdge1 = op.makeEdge(eV1, vn);
//		newEdge2 = op.makeEdge(vn, eV2);
//				
//		controller.add(newEdge1);
//		controller.add(newEdge2);
//		
//		edgeBroken.add(edge);
//		controller.remove(edge);
//		
//		controller.compose();
//    } 
    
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
		OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		opMVFS.addVertex(vertexList.get(i));
    	}
    	
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
    	for (int i=0; i<edgesList.size(); i++)
    	{
    		opMEV.addEdge(edgesList.get(i));
    	}
    	
		controller.renumElements();	
		controller.compose();
		da.repaint();
		controller.getModel().update();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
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