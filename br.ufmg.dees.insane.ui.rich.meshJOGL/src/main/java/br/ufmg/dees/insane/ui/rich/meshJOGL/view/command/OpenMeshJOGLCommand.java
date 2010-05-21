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
package br.ufmg.dees.insane.ui.rich.meshJOGL.view.command;

import javax.swing.JFileChooser;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceUnidimensionalMesh;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo.
 * Its "execute" opens a stored model calling a file chooser to get the file.
 * @author Vilela, Carlos Henrique Belem
 * @since 28 July 2009
 * @see gui.command.Command
 */
public class OpenMeshJOGLCommand implements Command {

	private final InsaneInterface owner;
	private final JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter("imesh", "INSANE-MESH Files");
//	private boolean validFile;

	/**
	 * Creates new OpenCommand and sets the FileFilter do FileChooser.
	 * @param parent The JFrame parent.
	 */
	public OpenMeshJOGLCommand(InsaneInterface parent) {
		this.owner = parent;
		fileChooser.setFileFilter(filter);
	}

	/**
	 * Calls the file chooser and opens a stored model.
	 * @see gui.command.Command#execute()
	 */
	public void execute() {
		owner.addInternalFrame(new InternalInterfaceUnidimensionalMesh());
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

}
