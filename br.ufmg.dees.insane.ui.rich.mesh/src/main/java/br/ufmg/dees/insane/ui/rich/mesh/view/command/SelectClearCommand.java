/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.awt.Color;
import java.awt.Cursor;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** This command calls the controller to unselect all elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @version 05/12/2007
 */
public class SelectClearCommand implements Command {
	
    private InternalInterfaceMesh intFrame;
    
//*****************************************************************************
	
    /** This constructor receives an internal frame. 
     * @param parent The InternalInterfaceMesh.
     */
    public SelectClearCommand(InternalInterfaceMesh parent) {
        this.intFrame = parent;
    }
    
    /** The empty constructor. */
    public SelectClearCommand() {
    }
    
//*****************************************************************************
	
    /** The execute. */
    public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdSelect_msg12"));
    	((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdSelect_msg13"));
    	
    	intFrame.getView().getController().deSelectAll();
    	intFrame.getView().getDrawingArea().repaint();
    	
    	intFrame.getView().getViewState().getBoundaryVisualizable().setSelectable(true);
    	
    	intFrame.getView().getViewState().getFaceVisualizable().setSelectable(true);
    	
    	String combineElements = intFrame.getModel().getCombinedElemType();
    	if (combineElements.equalsIgnoreCase("COMB")) {
        	intFrame.getView().getViewState().getFaceVisualizable().setBoundarySelectable(false);
    	} else {
        	intFrame.getView().getViewState().getFaceVisualizable().setBoundarySelectable(true);
    	}

        intFrame.getView().getViewState().getEdgeVisualizable().setSelectable(true);
        
    	intFrame.getView().getViewState().getVertexVisualizable().setSelectable(true);
    	
    	InternalInterfaceMesh.getBtnSelectBoundary().setBackground(new Color(238, 238, 238));
	   	InternalInterfaceMesh.getBtnSelectVertex().setBackground(new Color(238, 238, 238));
		InternalInterfaceMesh.getBtnSelectEdge().setBackground(new Color(238, 238, 238));
		InternalInterfaceMesh.getBtnSelectFace().setBackground(new Color(238, 238, 238));
		
		intFrame.getView().getDrawingArea().removeAllCommands();
		intFrame.getView().getDrawingArea().setClickedCommand(new SelectObjsCommand(intFrame));
		intFrame.getView().getDrawingArea().setRightClickedCommand(new SelectClearCommand(intFrame));
		intFrame.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		intFrame.getView().getDrawingArea().setShape(null);
    }
	
//*****************************************************************************
	
    
	 /** The undo command. */
    public void undo() {
    	intFrame.getView().getController().selectAll();
    	intFrame.getView().getDrawingArea().repaint();
    }
    
//*****************************************************************************
	
	 /** The redo command. */
    public void redo() {
		this.execute();
    }
   
//  ****************************************************************************
}  // end of this class

