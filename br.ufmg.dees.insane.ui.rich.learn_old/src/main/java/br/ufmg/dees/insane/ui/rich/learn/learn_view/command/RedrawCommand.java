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
import javax.swing.JFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;

/** The redraw command.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class RedrawCommand implements Command {
	
    private LearnInterface parent;
    
//*****************************************************************************
	
    /** Constructor method */
    public RedrawCommand(JFrame parent) {
        this.parent = (LearnInterface)parent;
    }
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute() {
        parent.getView().getController().compose();
		parent.getView().getDrawingArea().removeAllCommands();
		parent.getView().getDrawingArea().setClickedCommand(new SelectCommand(parent));
		parent.getView().getDrawingArea().setRightClickedCommand(new SelectCommand(parent));
        parent.getView().getDrawingArea().repaint();
		parent.getView().getDrawingArea().setCursor();
		parent.getConsoleHandler().setToCommandMode();
		parent.getConsoleHandler().setKeybCommand(null);
		parent.getConsolePanel().addOutputText("**CANCEL**");
	}
	
//*****************************************************************************
	
	/** Impossible to redo - Not implemented */
    public void redo() {
    }
    
//*****************************************************************************
	
	/** Impossible to undo - Not implemented */
    public void undo() {
    }
    
//*****************************************************************************
}

