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

import java.awt.Toolkit;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMEV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** This command joins two edges at the commons vertex.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 05/03/2007
 * @version 11/09/2007
 */
public class JoinFramesCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private HalfEdgeDataStructure dataStructure;
    private Edge edge1, edge2, newEdge;
    private Vertex vertexRemoved;
    
//  ****************************************************************************
	
    /** This command break a frame at a especified node. */
    public JoinFramesCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	String msg = "";
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        
    	if ((!selected.isEmpty()) && (selected.size() == 2))
    	{	    	
    		if ( (selected.get(0) instanceof Edge) &&
    		     (selected.get(1) instanceof Edge))
    		{
    			edge1 = (Edge)selected.get(0);
    			edge2 = (Edge)selected.get(1);
    			this.mergeFrames();
    			msg = "The frames was merged .";
    			frame.getStatusBar().addText(msg);
    		}
    		else
    		{
    			Toolkit.getDefaultToolkit().beep();
        		msg = "One of the elements is not a frame.";
        		frame.getStatusBar().addText(msg);	
    			JOptionPane.showMessageDialog(frame, msg,
    					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    		}
    	}
    	else
    	{
    		Toolkit.getDefaultToolkit().beep();
    		msg = "It's necessary to select only two frames.";
    		frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}
    	// limpa as listas
		selected.clear();
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
		frame.addToUndo((Command)this.clone());
    }   
    
//  ****************************************************************************
    
    private void mergeFrames()
    {
    	Vertex e1Vi, e1Vf, e2Vi, e2Vf;
    	String msg = "";

      	e1Vi = edge1.getVStart();
    	e1Vf = edge1.getVEnd();
    	
      	e2Vi = edge2.getVStart();
    	e2Vf = edge2.getVEnd();
    	
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
    	
    	if ( e1Vi.equals(e2Vi) )
    	{
    		newEdge = opMEV.makeEdge(e1Vf, e2Vf);
    		vertexRemoved = e1Vi;
    	}
    	else if ( e1Vf.equals(e2Vi))
    	{
    		newEdge = opMEV.makeEdge(e1Vi, e2Vf);
    		vertexRemoved = e1Vf;
    	}
    	else if ( e1Vi.equals(e2Vf))
    	{
    		newEdge = opMEV.makeEdge(e1Vf, e2Vi);
    		vertexRemoved = e1Vi;
    	}
    	else if ( e1Vf.equals(e2Vf))
    	{
    		newEdge = opMEV.makeEdge(e1Vi, e2Vi);
    		vertexRemoved = e1Vf;
    	}
    	else
    	{
    		Toolkit.getDefaultToolkit().beep();
    		msg = "It's not possible to merge the selected edges.";
    		frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}
		controller.remove(edge1);
		controller.remove(edge2);
		controller.remove(vertexRemoved);
		
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	opMEV = new OpEulerMEV(dataStructure);
    	if (!plnSub.getEdgeList().contains(newEdge)) { opMEV.addEdge(newEdge); }
    }
        
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
    	OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);
    	
		controller.remove(newEdge);
		
		if (!plnSub.getEdgeList().contains(edge1)) { opMEV.addEdge(edge1); }
		if (!plnSub.getEdgeList().contains(edge2)) { opMEV.addEdge(edge2); }
		if (!plnSub.getVertexList().contains(vertexRemoved)) { opMVFS.addVertex(vertexRemoved); }

		controller.renumElements();
		controller.compose();
		controller.getModel().update();
    }
	
//  ****************************************************************************
	
    /** The Redo command */
    public void redo()
    {
		controller.remove(edge1);
		controller.remove(edge2);
		controller.remove(vertexRemoved);
		
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
    	opMEV = new OpEulerMEV(dataStructure);
    	if (!plnSub.getEdgeList().contains(newEdge)) { opMEV.addEdge(newEdge); }

		controller.renumElements();
		controller.compose();
		controller.getModel().update();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	JoinFramesCommand cmd = (JoinFramesCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
