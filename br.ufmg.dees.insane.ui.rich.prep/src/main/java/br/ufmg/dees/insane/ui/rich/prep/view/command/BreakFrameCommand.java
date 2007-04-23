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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.TextAreaPanel;
import br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators.OpEulerMEV;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 05/03/2007
 */
public class BreakFrameCommand implements Command, Cloneable {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    private PrepControllerHE controller;
    private ArrayList selected = new ArrayList();
    private TextAreaPanel DesktopTextArea;
    private HalfEdgePrepModel modelHE;
    private Edge oldEdge, newEdge1, newEdge2;
    
//  ****************************************************************************
	
    /** This command break a frame at a especified node. */
    public BreakFrameCommand() {}  
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	Vertex vn = null;
    	Edge ed = null;
    	
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();
        
    	if ((!selected.isEmpty()) && (selected.size() == 2))
    	{	    		
    		if ( ((Object)selected.get(0) instanceof Vertex) &&
    		     ((Object)selected.get(1) instanceof Edge) ) 
    		{
    			vn = (Vertex)selected.get(0);
    			ed = (Edge)selected.get(1);
    			this.breakEdge(ed, vn);
    		}
    		else if ( ((Object)selected.get(1) instanceof Vertex) &&
       		          ((Object)selected.get(0) instanceof Edge) ) 
    		{
    			vn = (Vertex)selected.get(1);
    			ed = (Edge)selected.get(0);
    			this.breakEdge(ed, vn);
    		}
    		else
        		this.alertMessage();
    	}
    	else
    		this.alertMessage();
		
    	controller.compose();
		controller.getModel().update();
		selected.clear();
    }
    
//  ****************************************************************************
    
    /** Show an alert message. */
    private void alertMessage()
    {
		String msg = "It's necessary to select only one frame and one node.";
		desktop.getDesktopTextArea().addText(msg);
		JOptionPane.showMessageDialog(desktop, msg,
				"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    }
    
    
//  ****************************************************************************
    
    /** Break de edge at vertex intersection. */
    public void breakEdge(Edge edge, Vertex vn)
    {
    	Vertex eV1, eV2;
    	
    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerMEV op = new OpEulerMEV(modelHE);
		newEdge1 = op.makeEdge(eV1, vn);
		newEdge2 = op.makeEdge(vn, eV2);
		
		oldEdge = edge;
		
		controller.remove(edge);
		controller.add(newEdge1);
		controller.add(newEdge2);
	
		desktop.addToUndo((Command)this.clone());

		String msg = "The frame was broken at node " + InquiryView.getCoordsStr(vn);
		DesktopTextArea.addText(msg);
    }
        
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {
    	String msg = "";
    	
		controller.add(oldEdge);
		controller.remove(newEdge1);
		controller.remove(newEdge2);
		controller.compose();
		controller.getModel().update();
		
		msg = "[Undo] The original fame was remaked.";
		DesktopTextArea.addText(msg);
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
        	BreakFrameCommand cmd = (BreakFrameCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
    
//	****************************************************************************
	
    /** Sets the desktop and the current internalFrame */
	public void setParent(InterfacePrep currentIntFrame, DesktopPrep dsk)
	{
		this.intFrame = currentIntFrame;
		this.desktop = (DesktopPrep)dsk;
	}    
	
//	****************************************************************************  
}
