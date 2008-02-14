/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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

package br.ufmg.dees.insane.ui.rich.learn.view.command;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.LearnFile;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

/**
 * SaveFileAsCommand is a command for saving files as.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class SaveFileAsCommand implements Command {

	private InternalInterfaceLearn parent;
	private final JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("learn", "INSANE-Learn Files");
	private boolean validFile;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public SaveFileAsCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
		fileChooser.setFileFilter(filter);
	}

	/** {@inheritDoc} */
	@Override
	public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		validFile = false;
		while (!validFile) {
			fileChooser.setCurrentDirectory(new File(this.parent.getView().getViewState().getPath()));
			fileChooser.setDialogTitle("Save as");
			if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
				// Getting the file name
				String s = fileChooser.getSelectedFile().getName();
				// Getting the file extension
				String ext = new String();
				int i = s.lastIndexOf('.');
				if (i > 0 && i < s.length() - 1) {
					ext = s.substring(i + 1).toLowerCase();
				}
				// Comparing the extension
				if (ext.equals("")) {
					s = s + ".learn";
					File file = fileChooser.getSelectedFile();
					// Changing the file in case of no good extensions
					fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
				}
				// Checks if the file exists
				if (fileChooser.getSelectedFile().exists()) {
					if (this.parent.getView().getViewState().getPath().equals(fileChooser.getSelectedFile().getPath())) {
						validFile = true;
					} else {
						int value = 10;
						value = JOptionPane.showConfirmDialog(parent, "File \"" + fileChooser.getSelectedFile().getPath() + "\" exists.\nDo you want to replace it?", "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
						if (value == JOptionPane.YES_OPTION) {
							validFile = true;
						}
					}
				} else {
					validFile = true;
				}
			} else {
				return;
			}
		}
		save();
		parent.setSaved(true);
		parent.setTitle(fileChooser.getSelectedFile().getName().replaceAll(".learn", ""));
		parent.getView().getViewState().setPath(fileChooser.getSelectedFile().getPath());
		parent.getView().getViewState().setName(fileChooser.getSelectedFile().getName());
	}
	
	/**
	 * Writes model on disc using a FileOutputStream and an ObjectOutputStream.
	 */
	private void save() {
		try {
			FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
			ObjectOutputStream stream = new ObjectOutputStream(serialStream);

			LearnFile file = new LearnFile();
			file.setModel(this.parent.getAssembler().getModel());
			file.setPoints(((LearnController) this.parent.getView().getController()).getPoints());
			file.setViewState((LearnViewState) this.parent.getView().getViewState());
			file.setSolution(this.parent.getSolution());
			
			stream.writeObject(file);
			serialStream.flush();
		} catch (Exception exc) {

			System.out.print(exc);

			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(parent, "Couldn't save file!", "ERROR Message", JOptionPane.ERROR_MESSAGE);
		}
	}

	/** {@inheritDoc} */
	@Override
	public void undo() {
	}

	/** {@inheritDoc} */
	@Override
	public void redo() {
	}
}
