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

import java.awt.Cursor;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** Command which prepares the Interface to pan the view.
 * @author Ferreira Reginaldo & Penna, Samuel, & Pitangueira, Roque
 * @since november 2006
 * @version 31/07/2007
 */
public class SetPanCommand implements Command {
    
    private InternalInterfacePrep intFrame;
	
//  ****************************************************************************
	
    /** This constructor receives an Internal frame. */
    public SetPanCommand(InternalInterfacePrep parent)
    {
    	this.intFrame = parent;   
    } 

//  ****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

    	//{"cmdPan_msg1", "Mover vista: clique e arraste [ bot�o direito para cancelar ]."},
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdPan_msg1"));
    	
    	intFrame.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(intFrame));
    	intFrame.getView().getDrawingArea().setDraggedCommand(new PanCommand(intFrame));
    	intFrame.getView().getDrawingArea().setReleasedCommand(new SetPanCommand(intFrame));
    	intFrame.getView().getDrawingArea().setCursor(new Cursor(Cursor.HAND_CURSOR));	
    }
    
//  ****************************************************************************
	
    /** Impossible to undo - not implemented. */
    public void undo() {}
    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
 
//  **************************************************************************** 
}

