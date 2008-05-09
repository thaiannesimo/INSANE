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
package br.ufmg.dees.insane.ui.rich.solution.view.command;

import java.io.File;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.solution.InternalInterfaceSolution;
import client.SimpleClientCommand;

/**
 * This class is an implementation of the interface Command.
 * It's unabled to undo or redo.
 * Its "execute" opens a stored model calling
 * a file chooser to get the file.
 *
 * @author Samuel Penna
 * @since 29/05/2007
 */
public class LoadSolverRemoteCommand implements Command {

	private static final long serialVersionUID = 1L;

	private InternalInterfaceSolution intFrame;
	private final SimpleClientCommand remoteServiceCmd = new SimpleClientCommand();

	private InternalInterfacePostp parent;
	private final JFileChooser fileChooser = new JFileChooser();
	private boolean validFile;

	/**
	 * Constructor method.
	 * @param intFrame InternalInterfaceSolution
	 */
	public LoadSolverRemoteCommand(InternalInterfaceSolution intFrame) {
		this.intFrame = intFrame;
	}

	/** {@inheritDoc} */
	@Override
	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichSolution", intFrame.getOwner().getCurrentLocale());
		validFile = false;
		while (!validFile) {
			int retVal = fileChooser.showOpenDialog(parent);
			if (retVal == JFileChooser.APPROVE_OPTION) {
				//Checks if the file exists and is readable
				File file = fileChooser.getSelectedFile();
				if (file.exists() && file.isFile() && file.canRead()) {
					validFile = true;
				} else {
					JOptionPane.showMessageDialog(parent, bundle.getString("gmFile") + " \"" + fileChooser.getSelectedFile().getPath() + "\" " + bundle.getString("gmDoesntExist"), bundle.getString("gmError"), JOptionPane.ERROR_MESSAGE);
				}
			} else {
				return;
			}
		}

		remoteServiceCmd.fileName = fileChooser.getSelectedFile().getName();
		remoteServiceCmd.path = fileChooser.getSelectedFile().getPath();
		try {
			remoteServiceCmd.execute();
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/** {@inheritDoc} */
	@Override
	public void redo() {

	}

	/** {@inheritDoc} */
	@Override
	public void undo() {

	}

	/**
	 * @return the intFrame
	 */
	public InternalInterfaceSolution getIntFrame() {
		return intFrame;
	}

	/**
	 * @param intFrame the intFrame to set
	 */
	public void setIntFrame(InternalInterfaceSolution intFrame) {
		this.intFrame = intFrame;
	}

}
