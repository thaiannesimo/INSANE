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

import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.TextAreaPanel;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/03/2007
 */
public class AddAreaMouseCommand implements Command, Cloneable {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    private DrawingArea da;
    private PrepControllerHE controller;
    private ArrayList selected = new ArrayList();
    private TextAreaPanel DesktopTextArea;
    @SuppressWarnings("unused")
	private HalfEdgePrepModel modelHE;
    @SuppressWarnings("unused")
	private Vertex vStart, vEnd;
    private int clicks = 0;
    private Point pView;
    
//  ****************************************************************************
	
    /** This command break a frame at a especified node. */
    public AddAreaMouseCommand(JInternalFrame parent)
    {
    	this.intFrame = (InterfacePrep)parent;
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.desktop = this.intFrame.getDesktopFrame();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();
    }  
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
        // Obtem os segmentos dos contorno
        this.getLinesSegments();
        
        String msg = "\nCliques = " + clicks;
        DesktopTextArea.addText(msg);
        

    	// limpa as listas
		selected.clear();
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
		desktop.addToUndo((Command)this.clone());
    }   
    
//  ****************************************************************************
    
    private void getLinesSegments()
    {
    	pView = da.getViewPoint();
    	Object obj = (Object)controller.getRepresents(pView);
    	
    	if (vStart == null)
    	{
    		if (obj instanceof Vertex)
    		{
    			vStart = (Vertex)obj;
    			PreviewLineCommand pl = new PreviewLineCommand(intFrame);
    			pl.setInitialPoint(pView);
    			da.setMovedCommand(pl);
    			da.setRepainting(true);
    			DesktopTextArea.addText("Especify the second point: ");
    			clicks++;
    		}
    		else
    		{
    			String msg = "You must select the initial vertex.";
    			JOptionPane.showMessageDialog(null, msg,
    					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    		}
    	}
    	else
    	{
        	if (obj instanceof Vertex)
        	{
        		vEnd = (Vertex)obj;
    			PreviewLineCommand pl = new PreviewLineCommand(intFrame);
    			pl.setInitialPoint(pView);
    			da.setMovedCommand(pl);
    			da.setRepainting(true);
    			DesktopTextArea.addText("Especify the second point: ");
        		clicks++;
        	}
        	else
        	{
            	String msg = "You must select the final vertex.";
            	JOptionPane.showMessageDialog(null, msg,
    				"Alert Message", JOptionPane.INFORMATION_MESSAGE);
        	}
    	}
    }

//  ****************************************************************************
	
    /** Impossible to undo - not implemented yet */
    public void undo()
    {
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
        	AddAreaMouseCommand cmd = (AddAreaMouseCommand)super.clone();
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
