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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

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

	/**
	 * Creates new OpenCommand
	 * and sets the FileFilter do FileChooser.
	 *
	 * @param parent The JFrame parent.
	 */
	public OpenLearnCommand(InsaneInternalInterface parent) {
		this.parent = parent;
	}

	/**
	 * Calls the file chooser and opens a stored model.
	 * @see gui.command.Command#execute()
	 */
	public void execute(){
		InternalInterfaceLearn intFrame = new InternalInterfaceLearn();
		intFrame.validate();
		intFrame.setModel();
		parent.getOwner().addInternalFrame(intFrame);
		intFrame.toFront();
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {}

//	*****************************************************************************
}//end of this class