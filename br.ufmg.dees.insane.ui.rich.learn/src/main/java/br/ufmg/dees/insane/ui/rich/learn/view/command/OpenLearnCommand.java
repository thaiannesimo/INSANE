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
package br.ufmg.dees.insane.ui.rich.learn.view.command;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;

import javax.swing.JFileChooser;

import PROVISORIO.LearnFile;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

//********************************************************************************************************

/**
 * This class is an implementation of the interface Command.
 * It's unabled to undo or redo.
 * Its "execute" opens a stored model calling
 * a file chooser to get the file.
 *
 * @author Penna, Samuel & Fonseca, Flavio & Pitangueira, Roque
 * @since 04/07/2006
 * @see gui.command.Command
 */
public class OpenLearnCommand implements Command {

	private InsaneInternalInterface parent;
	private JFileChooser fileChooser = new JFileChooser();
	private ExtensionFileFilter filter = new ExtensionFileFilter(new String[]{"learn"}, "INSANE Files");

//	********************************************************************************************************

	/**
	 * Creates new ImportXMLCommand
	 * and sets the FileFilter of FileChooser.
	 *
	 * @param parent The JFrame parent.
	 */
	public OpenLearnCommand(InsaneInternalInterface parent) {
		this.parent = parent;
		fileChooser.setFileFilter(filter);
	}

//	********************************************************************************************************

	/**
	 * Calls the file chooser an encode the fem model as a XML file.
	 * @see gui.command.Command#execute()
	 */
	public void execute() {
		fileChooser.setDialogTitle("Open INSANE-Learn File");
		if (fileChooser.showDialog(parent.getOwner(), null) == JFileChooser.APPROVE_OPTION) {
			
			try {
				ObjectInputStream stream = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()));
				LearnFile learnFile = (LearnFile) stream.readObject();
				LearnViewState viewState = (LearnViewState) learnFile.getViewState();
				viewState.setPath(fileChooser.getSelectedFile().getPath());
				viewState.setName(fileChooser.getSelectedFile().getName());
				InternalInterfaceLearn intFrame = new InternalInterfaceLearn(viewState);
				((LearnController)intFrame.getView().getController()).setPoints(learnFile.getPoints());
				Assembler a = new FemAssembler();
				a.setModel(learnFile.getModel());
				intFrame.setAssembler(a);
				intFrame.setSaved(true);
				intFrame.setTitle(fileChooser.getSelectedFile().getName().replaceAll(".learn", ""));
				intFrame.getView().getController().compose();
				intFrame.getView().getDrawingArea().repaint();
				this.parent.getOwner().addInternalFrame(intFrame);
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (ClassNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

//	********************************************************************************************************

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {}

//	********************************************************************************************************

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {}
}