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
package br.ufmg.dees.insane.ui.rich.postp.postp_view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.DesktopPostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.InterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;

/**
 * This class is a implementation of the interface Command.
 * its unabled to undo or redo.
 * its "execute" method simple closes the current model and
 * exits the system by calling <pre>System.exit(0);</pre>
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @see gui.command.Command
 */
public class ViewGlobalAxisCommand implements Command {
    
    private DesktopPostp parent;
//*****************************************************************************
	
    /**
     * Creates new ExitCommand
     *
     * @see gui.command.Command#execute()
     * @param parent The JFrame parent.
     */
    public ViewGlobalAxisCommand(DesktopPostp parent) {
        this.parent = parent;
    }
	
//*****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    public void execute() {
    	PostpViewState state = ((PostpViewState)((InterfacePostp)this.parent.getDesktop().getSelectedFrame()).getView().getViewState());
    	if (state.isGlobalAxisOn()) {
    		state.setGlobalAxisOn(false);
        } else {
        	state.setGlobalAxisOn(true);
        }
    	((InterfacePostp)this.parent.getDesktop().getSelectedFrame()).getView().getDrawingArea().repaint();
     }
	
//*****************************************************************************
	
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
	
//*****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
    
//*****************************************************************************
}

