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
package br.ufmg.dees.insane.ui.rich.full_old.command;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;

/** Command which prepares the Interface to receive data to add points.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class PointCommand implements Command {
	
    private InsaneInternalInterface parent;
	
//*****************************************************************************
	
    /** Constructor method. */
    public PointCommand(JInternalFrame parent) {
        this.parent = (InsaneInternalInterface)parent;
    }
	
//*****************************************************************************
	
	/** The execute method.<br>
	* Prepares the Interface to receive data to add points.
	*/
    public void execute() {
        parent.getDrawing().setClickedCommand(new AddPointMouseCommand(parent));
        parent.getDrawing().setRightClickedCommand(new SelectCommand(parent));
        parent.getDrawing().setCursor();
		parent.getDrawing().setShape(null);
		parent.getDrawing().setMovedCommand(new DoesNothingCommand(parent));
		parent.getConsoleHandler().setToDataMode();
		parent.getConsoleHandler().setKeybCommand(new AddPointKeybCommand(parent));
		parent.addOutputText(parent.getResourceBundle().getString("cmSpecifyPoint"));
    }
	
//*****************************************************************************
	
	/** Impossible to undo - not implemented. */
    public void undo() {
    }
	
//*****************************************************************************
	
	/** Impossible to redo - not implemented. */
    public void redo() {
    }
    
//*****************************************************************************
}

