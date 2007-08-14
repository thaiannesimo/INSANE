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

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.NodeDialog;

/** Command which prepares the Interface to receive data to add points.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since January 2004
 * @version 31/07/2007
 */
public class DrawPointCommand implements Command {
	
    private InternalInterfacePrep intFrame;
	
// *****************************************************************************
	
    /** This constructor default. */
    public DrawPointCommand() {}
    
    
    /** This constructor receives a desktop and the current internal frame. */
    public DrawPointCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }    
	    
//  ***************************************************************************
	
	/** The execute method.<br>
	* Prepares the Interface to receive data to add points.
	*/
    public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	if (!intFrame.getView().getViewState().isSnapOn())
    	{
        	intFrame.getView().getViewState().setSnap(true);
        	intFrame.getView().getDrawingArea().setSnap(true);
        	((InsaneInterface)intFrame.getOwner()).getStatusBar().setStateButtons();
        	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdSnap_msg1"));
    	}
    	
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdPoint_msg4"));
    	
    	if (intFrame.isKeyboardOn())
    	{
			new NodeDialog(intFrame);
    	}
    	else
    	{
    		intFrame.getView().getDrawingArea().setClickedCommand(new AddPointMouseCommand(intFrame));
    	}
    	
    	intFrame.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(intFrame));
		intFrame.getView().getDrawingArea().setDraggedCommand(new DoesNothingCommand());
		intFrame.getView().getDrawingArea().setReleasedCommand(new DoesNothingCommand());
		intFrame.getView().getDrawingArea().setCursor();
    	intFrame.getView().getDrawingArea().setShape(null);
    	intFrame.getView().getDrawingArea().setMovedCommand(new DoesNothingCommand());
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
