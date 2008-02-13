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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.beans.PropertyVetoException;

import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;



/**
 * This class is a implementation of the interface Command.
 * its unabled to undo or redo.
 * its "execute" method simple closes the current model.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 * @see gui.command.AAAcommand
 * @version 10/06/2007
 */
public class CloseCommand implements Command {
    
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
	
//*****************************************************************************
	
    /**
     * Creates new CloseCommand
     *
     * @see gui.command.AAAcommand#execute()
     * @param parent The JInternalFrame parent.
     */
    public CloseCommand(InternalInterfaceMesh parent) {
        this.intFrame = parent;
    }
	
//*****************************************************************************
	
    /**
     * Closes the current model.
     */
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	MeshPrepModel model = intFrame.getController().getMeshModel();
    	this.closeModel(model);
    }
 
//  ****************************************************************************    
    
    /** Closes the Model. */
    private void closeModel(MeshPrepModel model)
    {
    	if (model.isModified() == true)
    	{
    		int value = 10;
    		value = JOptionPane.showConfirmDialog(frame,
    				"Save the changes in " + model.getName() + " before close it ?", "Save changes and Close",
    				JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

    		if (value == JOptionPane.YES_OPTION)
    		{
    			SaveOnExitCommand save = new SaveOnExitCommand(intFrame, model);
    			save.execute();
    		}
    	}

    	JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
    	int nViewsDtk = desktopViews.length;
    	InternalInterface view;

    	for (int k=0; k<nViewsDtk; k++)
    	{
    		view = (InternalInterface)desktopViews[k];

    		if (view instanceof InternalInterfaceMesh)
    		{
    			if ( ((InternalInterfaceMesh)view).getController().getMeshModel().equals(model) == true)
    				frame.getDesktop().remove(view);
    		}
    	}
    	model.deleteObservers();
    	ModelList.getMeshModelList().remove(model);

    	frame.getDesktop().repaint();
    	frame.getStatusBar().addText("The model  [ " + model.getName() + " ]  was closed.");

    	desktopViews = frame.getDesktop().getAllFrames();

    	if (desktopViews.length != 0)
    	{
    		InternalInterface currentView = (InternalInterface)desktopViews[0];
    		try{
    			currentView.setSelected(true);
    		}catch (PropertyVetoException e){
    			e.printStackTrace();
    		}
    	}

    	if (ModelList.getMeshModelList().size() == 0)
    	{
    		frame.getStatusBar().disableStateButtons();
    		frame.getItemClose().setCommand(new DoesNothingCommand());
    		frame.getItemSave().setCommand(new DoesNothingCommand());
    		frame.getItemSaveAs().setCommand(new DoesNothingCommand());
    		if (desktopViews.length == 0)
    		{
    			frame.setInitialInterface();
    			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_NONE);
    		}
    	}

    }    
	
//  ****************************************************************************
	
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
	
//  ****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
    
//  ****************************************************************************
}

