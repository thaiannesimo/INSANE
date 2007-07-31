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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.command;

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

//********************************************************************************************************
	
/** The redraw command.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since March 2007
 * @version 07/06/2007
 */
public class CancelCommand implements Command, Cloneable {
	
    private InternalInterfaceLearn parent;

// ********************************************************************************************************
  		
    /** Cancel all commands and sets the cursor to the selection mode. */
    public CancelCommand(InternalInterfaceLearn parent)
    {
        this.parent = parent;
    }

// ********************************************************************************************************
  		
	/** The execute method. */
    public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
    	
    	parent.getView().getDrawingArea().setCursor();
    	parent.getView().getController().compose();
    	parent.getView().getDrawingArea().removeAllCommands();
    	parent.getView().getDrawingArea().setClickedCommand(new DoesNothingCommand());
    	parent.getView().getDrawingArea().setRightClickedCommand(new DoesNothingCommand());
    	parent.getView().getDrawingArea().repaint();
    	//((InsaneInterface)intFrame.getOwner()).addToUndo((Command)this.clone());
    	((InsaneInterface)parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgCommand"));

	}

// ********************************************************************************************************
  		
	/** Impossible to redo - Not implemented */
    public void redo() {
    }

// ********************************************************************************************************
  		
	/** Impossible to undo - Not implemented */
    public void undo() {
    }

// ********************************************************************************************************
  		
	/** The clone method */
	@SuppressWarnings("unchecked")
	public Object clone()
	{
        try {
        	CancelCommand cmd = (CancelCommand)super.clone();
			return cmd;
        }
        catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }    

//********************************************************************************************************
}

