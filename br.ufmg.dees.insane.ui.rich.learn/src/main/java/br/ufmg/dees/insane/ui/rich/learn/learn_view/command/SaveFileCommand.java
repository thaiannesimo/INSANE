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
import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.ExtensionFileFilter;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;

/**
 * This class is an implementation of the interface Command.
 * its unabled to undo or redo.
 * its "execute" method verify the existence of a model, and
 * if that is one, the save routine is called.
 * If necessary it calls a file chooser to set the models name.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since February 2004
 * @see gui.command.Command
 */
public class SaveFileCommand implements Command {
    
    private LearnInterface parent;
    private JFileChooser fileChooser = new JFileChooser();
    private ExtensionFileFilter filter = new ExtensionFileFilter("isn", "INSANE Files");
	private boolean validFile;
	
//*****************************************************************************
	
    /**
     * Creates new SaveFileCommand
     * and sets the FileFilter do FileChooser.
     *
     * @param parent The JFrame parent.
     */
    public SaveFileCommand(JFrame parent) {
        this.parent = (LearnInterface)parent;
        fileChooser.setFileFilter(filter);
    }
	
//*****************************************************************************
	
    /**
     * Saves the current model accordding to ModelState name.
     * If ModelState has its initial name it prompts a dialog to
     * choose another name.
     *
     * @see gui.command.Command#execute()
     */ 
    public void execute() {
        if (parent.getModel() != null) {
			
			if (parent.getView().getViewState().getName().equals("untitled.isn")){
				
				validFile = false;
				while (!validFile) {
					int retVal = fileChooser.showSaveDialog(parent);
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
						if (!ext.equals("isn")) {
							s = s + ".isn";
							File file = fileChooser.getSelectedFile();
							
							//Changing the file in case of no good extensions
							fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
						}
						
						//Checks if the file exists
						if (fileChooser.getSelectedFile().exists()){
							int value = 10;
							value = JOptionPane.showConfirmDialog(parent,
							"File \"" + fileChooser.getSelectedFile().getPath() + "\" exists.\nDo you want to replace it?",
							"Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
							if (value == JOptionPane.YES_OPTION){
								validFile = true;
							}
						}
						else {
							validFile = true;
						}
					}
					else return;
				}
				
				parent.getView().getViewState().setName(fileChooser.getSelectedFile().getName());
				parent.getView().getViewState().setPath(fileChooser.getSelectedFile().getPath());
				save();
				
			}else {
				
				fileChooser.setSelectedFile(new File(parent.getView().getViewState().getPath()));
				save();
				
			}
			
			parent.repaint();
		}
	}
    
//*****************************************************************************
	
    /**
     * Writes model on disc using a FileOutputStream and 
     * an ObjectOutputStream.
     */
    private void save() {
        try{
			parent.getView().getViewState().setCurrentZoom(parent.getView().getDrawingArea().getCurrentZoom());
            FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
            ObjectOutputStream stream = new ObjectOutputStream(serialStream);
            stream.writeObject(parent.getModel());
            serialStream.flush();
			parent.setTitle("INSANE " + parent.getProperties().getVersion() + " - " + parent.getView().getViewState().getName());
			parent.addOutputText("File \"" + fileChooser.getSelectedFile().getPath() + "\" successfully saved.");
		}catch (Exception exc){
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(parent, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
			parent.addOutputText("" + exc.getClass());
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

