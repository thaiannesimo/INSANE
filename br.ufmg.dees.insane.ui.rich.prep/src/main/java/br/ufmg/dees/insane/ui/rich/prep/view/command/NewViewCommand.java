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
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;

/**
 * The class with the main method.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 */

public class NewViewCommand implements Command {
    
    private DesktopPrep parent;
	
//*****************************************************************************
	
    /**
     * Creates new NewViewCommand
     *
     * @see gui.command.AAAcommand#execute()
     * @param parent The JFrame parent.
     */
    public NewViewCommand(JFrame parent) {
        this.parent = (DesktopPrep)parent;
    }
	
//*****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    public void execute()
    {
    	// Gets de current model
    	GeoPrepModel mdl_atual = ((InterfacePrep)parent.getDesktop().getSelectedFrame()).getModel();
		String mdl_name = mdl_atual.getName();
 	    String view_name = JOptionPane.showInputDialog(mdl_name + "  >>  type a View Name");
 	   
 	    // Makes a new view for the current model
    	InterfacePrep intFrame = new InterfacePrep();
		intFrame.setModel(mdl_atual);
		intFrame.setTitle(mdl_name + " - " + view_name);
		mdl_atual.addObserver(intFrame);
		parent.addInternalFrame(intFrame);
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

