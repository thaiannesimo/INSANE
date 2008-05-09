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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.solution.InternalInterfaceSolution;
import br.ufmg.dees.insane.ui.rich.solution.view.SolverInterface;

/**
 * This class is an implementation of the interface Command.
 * It's unabled to undo or redo.
 * Its "execute" opens a stored model calling
 * a file chooser to get the file.
 *
 * @author Samuel Penna
 * @since 29/05/2007
 * @see gui.command.Command
 */
public class LoadSolverCommand implements Command {

	private InternalInterfaceSolution intFrame;

	/**
	 * Constructor method.
	 * @param intFrame InternalInterfaceSolution
	 */
	public LoadSolverCommand(InternalInterfaceSolution intFrame) {
		super();
		this.intFrame = intFrame;
	}

	/** {@inheritDoc} */
	@Override
	public void execute() {
		SolverInterface dlg = new SolverInterface(intFrame.getOwner());
		dlg.setVisible(true);
		dlg.setLocationRelativeTo(intFrame.getOwner());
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

