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

import java.util.ListIterator;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * This class is a implementation of the interface Command.
 * Its unabled to undo or redo.
 * Its "execute" method simple closes all models and
 * exits the system.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 14/11/2006
 * @see gui.command.AAAcommand
 */
public class ExitCommand implements Command {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    
//*****************************************************************************
	
    /**
     * Creates new ExitCommand
     *
     * @see gui.command.AAAcommand#execute()
     * @param parent The JFrame parent.
     */
    public ExitCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
	
//*****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.closeAllModels();
        System.exit(0);
     }
    
//  ****************************************************************************
	
	/** This method is used by the ExitCommand.
	  *  It closes all models.
	  */
	public void closeAllModels()
	{
		GeoPrepModel model;
		
	    ListIterator<PrepModel> iterator = ModelList.modelList.listIterator();
	    while (iterator.hasNext())
	    {
	    	model = (GeoPrepModel)iterator.next();  
	    	if (model.isModified() == true)
	    	{
	        	int value = 10;
	            value = JOptionPane.showConfirmDialog(frame,
	                    "Save the changes in " + model.getName() + " ?", "Exit and Save",
	                    JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
	            
	            if (value == JOptionPane.YES_OPTION)
	            {
	            	SaveOnExitCommand save = new SaveOnExitCommand(frame, model);
	            	save.execute();
	            }
	    	}
	    }// while
	}    
	
//  ****************************************************************************
	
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

