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

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class is a implementation of the interface Command.
 * its unabled to undo or redo.
 * its "execute" method verify the existence of a model, and
 * if that is one, it calls a file chooser to set the models name and
 * the save routine is called.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 13/11/2006
 */
public class SaveFileCommand implements Command {
    
    private InternalInterfaceMesh intFrame;
    private JFileChooser fileChooser = new JFileChooser();
    private ExtensionFileFilter filter = new ExtensionFileFilter("msh", "INSANE-PREP Files");
	private boolean validFile;
	private MeshPrepModel model;
	private int msgSave;
	private ResourceBundle bundle;
	
//*****************************************************************************
	
    /**
     * Creates new SaveFileCommand
     * and sets the FileFilter do FileChooser.
     *
     * @param parent The JFrame parent.
     */
    public SaveFileCommand(InternalInterfaceMesh parent) {
        this.intFrame = parent;
        fileChooser.setFileFilter(filter);
    }
	
//*****************************************************************************
	
    /**
     * Saves the current model accordding to ModelState name.
     * If ModelState has its initial name it prompts a dialog to
     * choose another name.
     *
     * @see gui.command.AAAcommand#execute()
     */ 
    public void execute()
    {
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", ((InsaneInterface)intFrame.getOwner()).getLocale());
    	model = intFrame.getController().getMeshModel();

    	if (model.hasFile() == false)
    	{ 
    		validFile = false;
    		while (!validFile)
    		{
    			File f =  new File(model.getName());
    			fileChooser.setSelectedFile(f);

    			int retVal = fileChooser.showSaveDialog(intFrame);

    			if (retVal == JFileChooser.APPROVE_OPTION)
    			{

    				//Getting the file name
    				String s = fileChooser.getSelectedFile().getName();

    				// Sets the model's name
    				model.setName(s);

    				//Getting the file extension
    				String ext = new String();
    				int i = s.lastIndexOf('.');
    				if (i > 0 &&  i < s.length() - 1)
    				{
    					ext = s.substring(i+1).toLowerCase();
    				}

    				//Comparing the extension
    				if (!ext.equals("msh"))
    				{
    					s = s + ".msh";
    					File file = fileChooser.getSelectedFile();

    					//Changing the file in case of no good extensions
    					fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
    				}


    				//Checks if the file exists
    				if (fileChooser.getSelectedFile().exists())
    				{
    					int value = 10;
    					value = JOptionPane.showConfirmDialog(intFrame,
    							"File \"" + fileChooser.getSelectedFile().getPath() + "\" already exists." +
    							"\nDo you want to replace it?",
    							"Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    					if (value == JOptionPane.YES_OPTION)
    					{ validFile = true; }
    				}
    				else
    				{ validFile = true; }
    			}// if
    			else return;
    		}// end while

    		// Informs the model that its file exists
    		model.setHasFile(true);

    		// Informs the model that its changes was saved.
    		model.setIsModified(false);

    		// Sets the model's path
    		model.setPath(fileChooser.getSelectedFile().getPath());

    		// Saves the file and rename the title of the views
    		this.msgSave = 1;
    		this.save();
    	}

    	// Save without a dialog
    	else 
    	{
    		model.setIsModified(false);
    		this.msgSave = 2;
    		fileChooser.setSelectedFile(new File(model.getPath()));
    		this.save();

    	}

    	// Prompts a message.
    	if (msgSave == 1)
    	{
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText("The model was saved at:  " + model.getPath());
    	}
    	else
    	{
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText("The model  [ " + model.getName() + " ]  was saved.");
    	}

	}//end of method
    
//  ****************************************************************************
	
    /**
     * Writes model on disc using a FileOutputStream and 
     * an ObjectOutputStream.
     */
    private void save()
    {
    	try
    	{
    		(intFrame).getView().getViewState().setCurrentZoom(
    				(intFrame).getView().getDrawingArea().getCurrentZoom());

    		FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
    		ObjectOutputStream stream = new ObjectOutputStream(serialStream);
    		stream.writeObject(intFrame.getController().getMeshModel());
    		serialStream.flush();

    		// Rename the title of the views
    		this.updateIntFrameTitle();
    	}
    	catch (Exception exc)
    	{
    		Toolkit.getDefaultToolkit().beep();
    		JOptionPane.showMessageDialog(intFrame, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText("Error: the model wasn't save!");
    		this.msgSave = 0;
    	}

    }

//  ****************************************************************************
    
    /** Updates the title off all views from the current model. */
    private void updateIntFrameTitle()
    {
    	JInternalFrame desktopViews[] = ((InsaneInterface)intFrame.getOwner()).getDesktop().getAllFrames();
        InternalInterface view;
        
        for (int i=0; i<desktopViews.length; i++)
        {
        	view = ((InternalInterface)desktopViews[i]);
        	
			if (view instanceof InternalInterfaceMesh)
			{ 
				PrepModel mdl = ((InternalInterfaceMesh)view).getController().getMeshModel();
	        	if (mdl.equals(model) == true)
	        	{ 
	        		view.setTitle(bundle.getString("gIntFrameMesh") 
	        			+ model.getName() + " - " + view.getName());
	        	}
			}
        }     	
    }
    
//  ***************************************************************************
	
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
//  ***************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}
    
//  ***************************************************************************
}

