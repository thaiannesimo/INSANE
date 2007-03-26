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

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;

/** The redraw command.
 *
 * @author Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class RedrawCommand implements Command {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    
//*****************************************************************************
	
    /** Constructor method */
    public RedrawCommand(JInternalFrame intFrame) {
    	this.intFrame = (InterfacePrep)intFrame;
    }
    
    public RedrawCommand() {}
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
        intFrame.getView().getController().compose();
		intFrame.getView().getDrawingArea().removeAllCommands();
		intFrame.getView().getDrawingArea().setClickedCommand(new SelectCommand(intFrame));
		intFrame.getView().getDrawingArea().setRightClickedCommand(new SelectCommand(intFrame));
		intFrame.getView().getDrawingArea().repaint();
		intFrame.getView().getDrawingArea().setCursor();
		intFrame.getController().getSelection().clear();
		desktop.getDesktopTextArea().addText("\nRedraw executed.");
	}
	
//*****************************************************************************
	
	/** Impossible to redo - Not implemented */
    public void redo() {
    }
    
//*****************************************************************************
	
	/** Impossible to undo - Not implemented */
    public void undo() {
    }
    
//  *****************************************************************************
	
    public void setParent(InterfacePrep currentintFrame, DesktopPrep dsk)
	{
		this.intFrame = currentintFrame;
		this.desktop = (DesktopPrep)dsk;
	} 
	
//  ****************************************************************************    
    
    
}

