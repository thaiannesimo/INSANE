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
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.GridGeneratorDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/** This command is used to draw a grid.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 19/09/2007
 * @version 19/09/2007
 */
public class DrawGridCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private GeoPrepController controller;
    private HalfEdgeDataStructure dataStructure;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgesList;
    private double dimX, dimZ, espX, espZ;
    private int nEspX, nEspZ, nvX, nvZ;
    private Vertex newV;
    private Vertex[][] arrayVertex;
    private ResourceBundle bundle;
    
//  ****************************************************************************
    
    /** The default constructor. */
    public DrawGridCommand(InternalInterfacePrep parent)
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
        this.edgesList = new ArrayList<Edge>();
    	
    	IPoint3d p3d;
    	
        GridGeneratorDialog dlg = new GridGeneratorDialog(intFrame);
        dlg.setVisible(true);
        
        if (dlg.getOptionButton() == 0)
        {
        	dimX      = dlg.getDimensionX();
        	dimZ      = dlg.getDimensionZ();
        	nEspX     = dlg.getNumEspX();
        	nEspZ     = dlg.getNumEspZ();
        	double x0 = dlg.getXini();
        	double y0 = dlg.getYini();
        	double z0 = dlg.getZini();
        	
        	espX = dimX / nEspX;
        	espZ = dimZ / nEspZ;
        	
        	nvX = nEspX + 1;
        	nvZ = nEspZ + 1;
	
        	arrayVertex = new Vertex[nvX][nvZ];
        	
			OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);

        	// Make the vertex
        	for (int i=0; i<nvX; i++)
        	{
        		for (int j=0; j<nvZ; j++)
        		{
        			p3d = new IPoint3d( (x0 + i*espX), y0, z0 + j*espZ);
        			newV = opMVFS.makeVertex(p3d);
        			arrayVertex[i][j] = newV;
        			vertexList.add(newV);
        		}		
        	}
   	
    		this.drawGrid();
    		
    		controller.renumElements();
    		controller.getModel().update(); 
    		
    		frame.addToUndo((Command)this.clone());
    		
    		String msg = bundle.getString("cmdDrawGrid_msg1") + dimX + 
		      bundle.getString("cmdDrawGrid_msg2") + dimZ +
		      bundle.getString("cmdDrawGrid_msg3") + espX + 
		      bundle.getString("cmdDrawGrid_msg4") + espZ; 
    		frame.getStatusBar().addText(msg);
    		
			SetPerspectiveSECommand cmd = new SetPerspectiveSECommand(intFrame);
			cmd.execute();
			controller.fit();
        }

    }// end execute
    
    
//  ****************************************************************************
    
    /** Generate the edges. */
    private void drawGrid()
    {
    	Edge newEdge;
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
    	
		// Making the vertical edges
    	for (int i=0; i<nvX; i++)
    	{
    		for (int j=0; j<nvZ-1; j++)
    		{
    			newEdge = new Edge();
    			newEdge = opMEV.makeEdge(arrayVertex[i][j],arrayVertex[i][j+1]);
    			edgesList.add(newEdge);
    		}		
    	}


		// Make the horizontal edges
		for (int i=0; i<nvX-1; i++)
		{
			for (int j=0; j<nvZ; j++)
			{
				newEdge = new Edge();
				newEdge = opMEV.makeEdge(arrayVertex[i][j],arrayVertex[i+1][j]);
				edgesList.add(newEdge);
			}		
		} 

    }    
    
//  ****************************************************************************
	
    /** The undo removes the vertex stored in a list and all edges. */
    public void undo()
    {
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		controller.remove(vertexList.get(i));
    	}

		controller.renumElements();	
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
        	DrawGridCommand cmd = (DrawGridCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}