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

import java.util.Vector;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;

/** The undo command.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since February 2004
 */
public class UndoCommand implements Command {
    
    private Vector<Command> undoList = new Vector<Command>();
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    
//  ****************************************************************************
	
    /** Creates new UndoCommand */
    public UndoCommand(JInternalFrame parent) {
        this.intFrame = (InterfacePrep)parent;
    }
    
    public UndoCommand() {}
    
//  ****************************************************************************
	
	/** Adds a command to the undo list.
	*@param cmd The command to be added.
	*/
    public void add(Command cmd) {
        if (!(cmd instanceof UndoCommand)) {
            undoList.add(cmd);
        }
    }
    
//  ****************************************************************************
	
	/** Clears the undo list.*/
    public void clear() {
        undoList.clear();
    }
    
//  ****************************************************************************
	
	/** Execute method. */
    public void execute() {
        int index = undoList.size() - 1;
        if (index >= 0) {
            Command cmd = (Command)undoList.get(index);
            desktop.addToRedo(cmd);
            cmd.undo();
            undoList.remove(index);
            intFrame.getView().getDrawingArea().repaint();
        }
		else {
			desktop.getDesktopTextArea().addText("Nothing to undo.");
		}
		
        if (undoList.size() == 0) {
        	desktop.nothingToUndo();
        }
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
    
    /** Return the last command included at the list. */
    public Command getLast()
    {
    	return this.undoList.lastElement();
    }
    
//  ****************************************************************************

	public void setParent(InterfacePrep currentintFrame, DesktopPrep dsk)
	{
		this.intFrame = currentintFrame;
		this.desktop = (DesktopPrep)dsk;
	} 
	
//  ****************************************************************************

}

