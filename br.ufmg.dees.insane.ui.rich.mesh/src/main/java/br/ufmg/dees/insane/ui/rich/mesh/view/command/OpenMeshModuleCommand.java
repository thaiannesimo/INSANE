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
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class is an implementation of the interface Command.
 * It's unabled to undo or redo.
 * Its "execute" opens a stored model calling
 * a file chooser to get the file.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 13/11/2006
 * @version 19/05/2007
 */
public class OpenMeshModuleCommand implements Command {
    
    private InsaneInterface frame;
    private JFileChooser fileChooser = new JFileChooser();
    private ExtensionFileFilter filter = new ExtensionFileFilter("msh", "INSANE-PREP Files");
    private boolean validFile;
    private ResourceBundle bundle;
	
//*****************************************************************************
	
    /**
     * Creates new OpenCommand
     * and sets the FileFilter do FileChooser.
     *
     * @param parent The JFrame parent.
     */
    public OpenMeshModuleCommand(InsaneInterface parent)
    {
        this.frame = parent;
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    }
    
//*****************************************************************************
	
    /** Calls the file chooser and opens a stored model.*/
    public void execute()
    {
    	fileChooser.setFileFilter(filter);
    	validFile = false;
    	while (!validFile)
    	{
    		int retVal = fileChooser.showOpenDialog(frame);

    		if (retVal == JFileChooser.APPROVE_OPTION)
    		{
    			//Checks if the file exists and is readable
    			File file = fileChooser.getSelectedFile();
    			if (file.exists() && file.isFile() && file.canRead())
    			{
    				validFile = true;
    			}
    			else
    			{
    				JOptionPane.showMessageDialog(frame, "File \"" + fileChooser.getSelectedFile().getPath() + "\" doesn't exist.", "Error Message", JOptionPane.ERROR_MESSAGE);
    			}
    		}
    		else return;
    	}

    	Object objAux = new Object();
    	try
    	{
    		ObjectInputStream stream = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()));
    		objAux = stream.readObject();
    	}
    	catch (Exception exc) 
    	{
    		Toolkit.getDefaultToolkit().beep();
    		JOptionPane.showMessageDialog(frame, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
    	}
    	
    	if(objAux instanceof MeshPrepModel)
    		{ this.openMeshModel((MeshPrepModel)objAux); }

	}
    
//  ****************************************************************************
    
    private void openMeshModel(MeshPrepModel model_to_open)
    {
    	MeshPrepModel mdl_opened;
    	Boolean modelIsOpen = false;

    	ListIterator<MeshPrepModel> it = ModelList.meshModelList.listIterator();
    	while (it.hasNext())
    	{
    		mdl_opened = it.next();
    		if (model_to_open.getName().equals(mdl_opened.getName()) == true)
    		{
    			modelIsOpen = true;
    		}
    	}
    	if (modelIsOpen == false)
    	{
    		model_to_open.setName(fileChooser.getSelectedFile().getName().replaceAll(".msh",""));
    		InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
    		newIntFrame.validate();
    		newIntFrame.setMeshModel(model_to_open);
    		newIntFrame.setName("v1");
    		newIntFrame.setTitle(bundle.getString("gIntFrameMesh") + model_to_open.getName() + " - " + newIntFrame.getName());

    		frame.addInternalFrame(newIntFrame);
    		newIntFrame.toFront();

    		model_to_open.addObserver(newIntFrame);
    		model_to_open.setIsModified(false);
    		model_to_open.setHasFile(true);
    		model_to_open.setPath(fileChooser.getSelectedFile().getPath());

    		ModelList.meshModelList.add(model_to_open);
    		frame.nothingToUndo();
    		frame.nothingToRedo();	
    		newIntFrame.getView().getViewState().setLimits(newIntFrame.getView().getViewState().getLimitsInitial());
    		newIntFrame.getView().getDrawingArea().setZoom(newIntFrame.getView().getViewState().getLimitsInitial());
    		newIntFrame.getView().getDrawingArea().repaint();
    		frame.getStatusBar().addText(bundle.getString("cmdOpen_msg1") + model_to_open.getPath());
    	}
    	else
    	{
    		String message = "The file  [  " + model_to_open.getName() + "  ]  already is open.";
    		frame.getStatusBar().addText(message);
    		JOptionPane.showMessageDialog(frame, message, "Information Message", JOptionPane.INFORMATION_MESSAGE);
    	}
    }
    
//  ****************************************************************************
    
//    private void openFemModel(FemModel model_to_open)
//    {
//    	String name = fileChooser.getSelectedFile().getName().replaceAll(".msh","");
//    	InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
//    	newIntFrame.validate();
//    	newIntFrame.setFemModel(model_to_open);
//    	newIntFrame.setName("v1");
//    	newIntFrame.setTitle(bundle.getString("gIntFrameMesh") + name + " - " + newIntFrame.getName());
//    	frame.addInternalFrame(newIntFrame);
//    	newIntFrame.toFront();
//    	model_to_open.addObserver(newIntFrame);
//    	ModelList.femModelList.add(model_to_open);
//    	frame.nothingToUndo();
//    	frame.nothingToRedo();	
//    	newIntFrame.getView().getViewState().setLimits(newIntFrame.getView().getViewState().getLimitsInitial());
//    	newIntFrame.getView().getDrawingArea().setZoom(newIntFrame.getView().getViewState().getLimitsInitial());
//    	frame.getStatusBar().addText(bundle.getString("cmdOpen_msg1") + name);
//    }    
            
//  ****************************************************************************
	
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}
    
//  ****************************************************************************
}//end of this class

