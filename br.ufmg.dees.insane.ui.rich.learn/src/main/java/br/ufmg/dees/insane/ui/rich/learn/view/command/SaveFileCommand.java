/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.ui.rich.learn.view.command;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import PROVISORIO.LearnFile;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

/**
 * This class is a implementation of the interface Command.
 * @author Penna, Samuel & Pitangueira, Roque
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class SaveFileCommand implements Command{

	private final InternalInterfaceLearn parent;
	private final JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("learn", "INSANE-Learn Files");

	/**
	 * Creates new SaveFileCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public SaveFileCommand(InternalInterfaceLearn parent){
		this.parent = parent;
		fileChooser.setFileFilter(filter);
	}

	/**
	 * Saves the current model accordding to ModelState name. If ModelState has
	 * its initial name it prompts a dialog to choose another name.
	 * @see gui.command.Command#execute()
	 */
	public void execute(){
		if(this.parent.isSaved()){
			save();
		}else{
			SaveFileAsCommand saveFileAs = new SaveFileAsCommand(this.parent);
			saveFileAs.execute();
		}
		parent.setSaved(true);
		parent.setTitle(fileChooser.getSelectedFile().getName().replaceAll(".learn", ""));
		parent.getView().getViewState().setPath(fileChooser.getSelectedFile().getPath());
		parent.getView().getViewState().setName(fileChooser.getSelectedFile().getName());

	}// end of method

	/**
	 * Writes model on disc using a FileOutputStream and an ObjectOutputStream.
	 */
	private void save(){
		try{
			fileChooser.setSelectedFile(new File(parent.getView().getViewState().getPath()));
			FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile().getPath());
			ObjectOutputStream stream = new ObjectOutputStream(serialStream);

			LearnFile file = new LearnFile();
			file.setModel(this.parent.getAssembler().getModel());
			file.setPoints(((LearnController)this.parent.getView().getController()).getPoints());
			file.setViewState((LearnViewState)this.parent.getView().getViewState());

			stream.writeObject(file);
			serialStream.flush();
		}catch(Exception exc){
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(parent, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo(){
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo(){
	}

//	*****************************************************************************
}