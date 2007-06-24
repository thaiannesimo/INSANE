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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** The redraw command.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since March 2007
 * @version 23/05/2007
 */
public class CancelCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    
//*****************************************************************************
	
    /** Cancel all commands and sets the cursor to the selection mode. */
    public CancelCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	Command repeatCmd = null;
    	Command lastCmd = null;
    	lastCmd = ((InsaneInterface)intFrame.getOwner()).getLastCommand();
    	
    	if (lastCmd != null)
    	{
    		if (lastCmd instanceof AddLineMouseCommand)
    			repeatCmd = new DrawLineCommand(intFrame);

    		if (lastCmd instanceof AddPolyLineMouseCommand)
    			repeatCmd = new DrawPolyLineCommand(intFrame);

    		if (lastCmd instanceof AddPointMouseCommand)
    			repeatCmd = new DrawPointCommand(intFrame);

    		if (lastCmd instanceof AddRectangleMouseCommand)
    			repeatCmd = new DrawRectangleCommand(intFrame);


    		intFrame.getView().getController().compose();
    		intFrame.getView().getDrawingArea().removeAllCommands();
    		intFrame.getView().getDrawingArea().setClickedCommand(new SelectCommand(intFrame));
    		intFrame.getView().getDrawingArea().setRightClickedCommand(repeatCmd);
    		intFrame.getView().getDrawingArea().repaint();
    		intFrame.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    		intFrame.getController().getSelection().clear();
    		((InsaneInterface)intFrame.getOwner()).addToUndo((Command)this.clone());
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdSelectRepeat_msg1"));
    	}
	}
	
//*****************************************************************************
	
	/** Impossible to redo - Not implemented */
    public void redo() {
    }
    
//*****************************************************************************
	
	/** Impossible to undo - Not implemented */
    public void undo() {
    }
 
    
// *****************************************************************************
	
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
//  ****************************************************************************    
    
    
}

