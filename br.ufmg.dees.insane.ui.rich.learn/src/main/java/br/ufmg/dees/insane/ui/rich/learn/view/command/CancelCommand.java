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
package br.ufmg.dees.insane.ui.rich.learn.view.command;

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseB2Command;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;

/** The cancel command.
 *
 * @since March 2007
 * @version 24/05/2007
 */
public class CancelCommand implements Command {
	
    private InternalInterface intFrame;
    
//*****************************************************************************
	
    /** Cancel all commands and sets the cursor to the selection mode. */
    public CancelCommand(InternalInterface parent)
    {
        this.intFrame = parent;
    }
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", intFrame.getOwner().getLocale());
        intFrame.getView().getController().compose();
		intFrame.getView().getDrawingArea().removeAllCommands();
		intFrame.getView().getDrawingArea().setRightClickedCommand(this);
		intFrame.getView().getDrawingArea().setClickedCommand(new SelectCommand(intFrame));
		intFrame.getView().getDrawingArea().setWheelCommand(new ZoomWheelCommand(intFrame));
		intFrame.getView().getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(intFrame));
    	intFrame.getView().getDrawingArea().setCursor();
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdCancel"));
	}
	
//*****************************************************************************
	
	/** Impossible to redo - Not implemented */
    public void redo() {
    }
    
//*****************************************************************************
	
	/** Impossible to undo - Not implemented */
    public void undo() {
    }
    
//  ****************************************************************************    
}

