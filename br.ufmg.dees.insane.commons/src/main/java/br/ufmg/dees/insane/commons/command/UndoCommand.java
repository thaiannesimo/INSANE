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
package br.ufmg.dees.insane.commons.command;

import java.util.Vector;

import javax.swing.JFrame;

import br.ufmg.dees.insane.commons.view.Interface;

/** The undo command.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque, Ferreira, Reginaldo
 * @since February 2004
 * @version 15/05/2007
 */
public class UndoCommand implements Command {
    
    private Vector<Command> undoList = new Vector<Command>();
    private Interface parent;
    
//  ****************************************************************************
	
    /** Creates new UndoCommand */
    public UndoCommand(JFrame parent) {
        this.parent = (Interface)parent;
    }
    
//  ****************************************************************************
	
	/** Adds a command to the undo list.
	*@param cmd The command to be added.
	*/
    public void add(Command cmd) {
        if (!(cmd instanceof UndoCommand)) 
        {
            undoList.add(cmd);
            parent.getActiveInternalFrame().setStateUndoRedo();
        }
    }
    
//  ****************************************************************************
	
	/** Clears the undo list.*/
    public void clear() {
        undoList.clear();
    }
    
//  ****************************************************************************
	
	/** Execute method. */
    public void execute()
    {
        int index = undoList.size() - 1;
        if (index >= 0) 
        {
            Command cmd = (Command)undoList.get(index);
            parent.addToRedo(cmd);
            cmd.undo();
            undoList.remove(index);
            parent.repaint();
        	parent.getActiveInternalFrame().setStateUndoRedo();
        }
		else 
		{
			parent.nothingToUndo();
			parent.addOutputText("Nothing to undo.");
        	parent.getActiveInternalFrame().setStateUndoRedo();
		}

    }
    
//  ****************************************************************************
    
    /** Return the last command included at the list. */
    public Command getLast()
    {
    	return this.undoList.lastElement();
    }
    
//  ****************************************************************************
    
    /** Returns the undoList. */
    public Vector<Command> getUndoList()
    {
    	return this.undoList;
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
}

