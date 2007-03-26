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

import javax.swing.JFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;

/**
 * This class is a implementation of the interface Command.
 * its unabled to undo or redo.
 * its "execute" method simple closes the current model.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 * @see gui.command.AAAcommand
 */
public class CloseCommand implements Command {
    
    private DesktopPrep parent;
	
//*****************************************************************************
	
    /**
     * Creates new CloseCommand
     *
     * @see gui.command.AAAcommand#execute()
     * @param parent The JInternalFrame parent.
     */
    public CloseCommand(JFrame parent) {
        this.parent = (DesktopPrep)parent;
    }
	
//*****************************************************************************
	
    /**
     * Closes the current model.
     */
    public void execute()
    {
    	InterfacePrep intFrame = ((InterfacePrep)parent.getDesktop().getSelectedFrame());
    	GeoPrepModel model = intFrame.getModel();
        parent.closeModel(model);
        
        // if there aren't models open, locks any menus.
        if (parent.getDesktop().getAllFrames().length == 0)
        	parent.setInterface(false);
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

