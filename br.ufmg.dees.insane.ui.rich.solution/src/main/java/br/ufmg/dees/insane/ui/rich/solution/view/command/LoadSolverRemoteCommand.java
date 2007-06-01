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

package br.ufmg.dees.insane.ui.rich.solution.view.command;

import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.solution.InternalInterfaceSolution;
import client.SimpleClientCommand;

/**
 * This class is an implementation of the interface Command.
 * It's unabled to undo or redo.
 * Its "execute" opens a stored model calling
 * a file chooser to get the file.
 *
 * @author Penna, Samuel
 * @since 29/05/2007
 * @see gui.command.Command
 */
public class LoadSolverRemoteCommand implements Command {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	
	private InternalInterfaceSolution intFrame;
	private SimpleClientCommand remoteServiceCmd = new SimpleClientCommand();

	private InternalInterfacePostp parent;
	private JFileChooser fileChooser = new JFileChooser();
	@SuppressWarnings("unused")
	private ExtensionFileFilter filter = new ExtensionFileFilter("ipp", "INSANE-POSTP Files");
	private boolean validFile;

	public LoadSolverRemoteCommand(InternalInterfaceSolution intFrame) {
		this.intFrame = intFrame;
	}

	public void execute() {
		validFile = false;
		while (!validFile) {
			int retVal = fileChooser.showOpenDialog(parent);
			if (retVal == JFileChooser.APPROVE_OPTION) {
				//Checks if the file exists and is readable
				File file = fileChooser.getSelectedFile();
				if (file.exists() && file.isFile() && file.canRead()){
					validFile = true;
				}
				else {
					JOptionPane.showMessageDialog(parent, "File \"" + fileChooser.getSelectedFile().getPath() + "\" doesn't exist.", "Error Message", JOptionPane.ERROR_MESSAGE);
				}
			}
			else return;
		}
		
		remoteServiceCmd.fileName = fileChooser.getSelectedFile().getName();
		remoteServiceCmd.path = fileChooser.getSelectedFile().getPath();
		try {
			remoteServiceCmd.execute();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
	}

	public void redo() {

	}

	public void undo() {

	}

	public InternalInterfaceSolution getIntFrame() {
		return intFrame;
	}

	public void setIntFrame(InternalInterfaceSolution intFrame) {
		this.intFrame = intFrame;
	}

//	*****************************************************************************************
}//end of this class
