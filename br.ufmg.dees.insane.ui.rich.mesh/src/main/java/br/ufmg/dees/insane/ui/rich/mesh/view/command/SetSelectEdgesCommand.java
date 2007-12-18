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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.awt.Color;
import java.awt.Cursor;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** Command which prepares the Interface to select only Edges / Frame Elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 13/09/2007
 * @version 10/10/2007
 */
public class SetSelectEdgesCommand implements Command {
	
    private InternalInterfaceMesh intFrame;
	
// *****************************************************************************
	
    /** This constructor receives a InternalFrame */
    public SetSelectEdgesCommand(InternalInterfaceMesh parent)
    {
        this.intFrame = parent;
    }
    
	
//  ***************************************************************************
	
    /** The execute method. */
    public void execute() {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdSelect_msg21")
    			                   + "   " + bundle.getString("cmdSelect_msg0"));

    	intFrame.getView().getViewState().getBoundaryVisualizable().setSelectable(false);
    	
        intFrame.getView().getViewState().getFaceVisualizable().setSelectable(false);
        intFrame.getView().getViewState().getFaceVisualizable().setBoundarySelectable(true);
        
        intFrame.getView().getViewState().getEdgeVisualizable().setSelectable(true);

    	intFrame.getView().getViewState().getVertexVisualizable().setSelectable(false);
   
    	InternalInterfaceMesh.getBtnSelectBoundary().setBackground(Color.LIGHT_GRAY);
    	InternalInterfaceMesh.getBtnSelectVertex().setBackground(Color.LIGHT_GRAY);
    	InternalInterfaceMesh.getBtnSelectEdge().setBackground(new Color(204, 255, 204));
    	InternalInterfaceMesh.getBtnSelectFace().setBackground(Color.LIGHT_GRAY);
    	
    	intFrame.getView().getDrawingArea().removeAllCommands();
    	intFrame.getView().getDrawingArea().setClickedCommand(new SelectObjsCommand(intFrame));
    	intFrame.getView().getDrawingArea().setRightClickedCommand(new SetSelectByWindowCommand(intFrame));
		intFrame.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    	intFrame.getView().getDrawingArea().setShape(null);
    }
	
//  ****************************************************************************
	
	/** Impossible to undo - not implemented. */
    public void undo() {
    }
	
//  ****************************************************************************
	
	/** Impossible to redo - not implemented. */
    public void redo() {
    }
   
//  ****************************************************************************
}  // end of this class
