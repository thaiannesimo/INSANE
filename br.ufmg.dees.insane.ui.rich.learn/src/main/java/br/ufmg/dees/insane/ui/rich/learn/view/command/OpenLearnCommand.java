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

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;

import javax.swing.JFileChooser;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.LearnFile;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

/**
 * OpenLearnCommand is a command for opening learn files.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class OpenLearnCommand implements Command {

	private InsaneInternalInterface parent;
	private JFileChooser fileChooser = new JFileChooser();
	private ExtensionFileFilter filter = new ExtensionFileFilter(new String[]{"learn"}, "INSANE Files");
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public OpenLearnCommand(InsaneInternalInterface parent) {
		this.parent = parent;
		fileChooser.setFileFilter(filter);
	}

	/** {@inheritDoc} */
	@Override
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
				((LearnController) intFrame.getView().getController()).setPoints(learnFile.getPoints());
				Assembler a = new FemAssembler();
				a.setModel(learnFile.getModel());
				intFrame.setSolution(learnFile.getSolution());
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

	/** {@inheritDoc} */
	@Override
	public void undo() {
	}

	/** {@inheritDoc} */
	@Override
	public void redo() {
	}
}
