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

import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.persistence.PostpPersistence.PostpPersistenceAsXML;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.ModelList;

/**
 * This class is an implementation of the interface Command.
 * It's unabled to undo or redo.
 * Its "execute" method fills the current fem model with
 * the data from a XML file in a given file.
 *
 * @author Penna, Samuel & Fonseca, Flavio & Pitangueira, Roque
 * @since 05/07/2006 2004
 * @see gui.command.Command
 */
public class ImportPostpXMLCommand implements Command {
    
    private InsaneInterface owner;
    private JFileChooser fileChooser = new JFileChooser();
    private ExtensionFileFilter filter = new ExtensionFileFilter(new String[]{"xml"}, "XML Files");
    private PostpModel postpModel;
	
//*****************************************************************************
	
    /**
     * Creates new ImportXMLCommand
     * and sets the FileFilter of FileChooser.
     *
     * @param parent The JFrame parent.
     */
    public ImportPostpXMLCommand(InsaneInterface parent) {
        this.owner = parent;
        fileChooser.setFileFilter(filter);
    }
    
//*****************************************************************************
	
    /**
     * Calls the file chooser an encode the fem model as a XML file.
     *
     * @see gui.command.Command#execute()
     */
    public void execute() {
		fileChooser.setDialogTitle("Import XML");
		int retVal = fileChooser.showDialog(owner, "Import");
        if (retVal == JFileChooser.APPROVE_OPTION) {
        	//Getting the file name
            String s = fileChooser.getSelectedFile().getName();
            
			//Getting the file extension
            String ext = new String();
            int i = s.lastIndexOf('.');
            if (i > 0 &&  i < s.length() - 1) {
                ext = s.substring(i+1).toLowerCase();
            }
            
			//Comparing the extension
            if (!ext.equals("xml")) {
                s = s + ".xml";
                File file = fileChooser.getSelectedFile();
                
				//Changing the file in case of no good extensions
                fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
            }
            
            owner.setInitialInterface();

	            PostpPersistenceAsXML p = new PostpPersistenceAsXML();
	            p.fillInsaneFromFile(fileChooser.getSelectedFile()+"");

                StepPostp step = new StepPostp();
                step = p.getStep();
                
	            postpModel = new PostpModel();
	            postpModel.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".xml",""));
	            postpModel.addStep(step);
				
	         if(ModelList.modelList.containsKey(postpModel.getLabel())){
	          
	        	 ModelList.modelList.remove(postpModel.getLabel());
	        	 ModelList.modelList.put(postpModel.getLabel(),postpModel);
	            
	            InternalInterfacePostp intFrame = new InternalInterfacePostp();
	            intFrame.validate();
	            intFrame.setPostpModel(postpModel);
	            intFrame.setModel((StepPostp)postpModel.getStepList().get(0));
	            intFrame.setTitle(postpModel.getLabel());
	            this.owner.addInternalFrame(intFrame);
	            intFrame.toFront();
	            
			 	String message = "A model with same name was found and overrided!"; 
				JOptionPane.showMessageDialog(owner, message, "Warning", JOptionPane.INFORMATION_MESSAGE);
	            
			}else{
	           
				ModelList.modelList.put(postpModel.getLabel(),postpModel);
	            
				InternalInterfacePostp intFrame = new InternalInterfacePostp();
	            intFrame.validate();
	            intFrame.setPostpModel(postpModel);
	            intFrame.setModel((StepPostp)postpModel.getStepList().get(0));
	            intFrame.setTitle(postpModel.getLabel());
	            this.owner.addInternalFrame(intFrame);
	            intFrame.toFront();
			}
		 	
        }
    }
    
    
//*****************************************************************************
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
//*****************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}

//*****************************************************************************
}
