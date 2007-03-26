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
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.ModelNameDialog;

/**
 * The class with the main method.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 */

public class NewModelCommand implements Command {
    
    private DesktopPrep parent;
	
//*****************************************************************************
	
    /**
     * Creates the NewModelCommand
     *
     * @see gui.command.AAAcommand#execute()
     * @param parent The JFrame parent.
     */
    public NewModelCommand(JFrame parent) {
        this.parent = (DesktopPrep)parent;
    }
	
//*****************************************************************************
	
    /**
     * Makes the model
     */
    public void execute()
    {
    	// Input the model and view name;
    	ModelNameDialog dlg = new ModelNameDialog(parent);
    	   
    	if (dlg.getOptionButton() == 0)
    	{
    	   GeoPrepModel mdl = new GeoPrepModel();
    	   mdl.setName(dlg.getModelName());
    	   
    	   // makes the Intenal Frame
    	   InterfacePrep intFrame = new InterfacePrep();
    	   intFrame.setModel(mdl);
   		   intFrame.setTitle(dlg.getModelName() + " - " + dlg.getViewName());
   		   intFrame.setName(dlg.getViewName());
   		   
    	   mdl.addObserver(intFrame);
    	   parent.addInternalFrame(intFrame);
    	   parent.addModelList(mdl);
    	   parent.getDesktopTextArea().addText("A model  [ " + dlg.getModelName() + " ]  was created.");
    	   
			// Enable the menus
			this.parent.setInterface(true);
    	}
    	else
    	{
    		parent.getDesktopTextArea().addText("Command  'New Model'  canceled.");
    	}
        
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

