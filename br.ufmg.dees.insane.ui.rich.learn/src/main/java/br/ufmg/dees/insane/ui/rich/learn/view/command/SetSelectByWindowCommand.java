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

import java.awt.Cursor;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

/**
 * This command is used to select elements by window.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class SetSelectByWindowCommand implements Command {

	private InternalInterfaceLearn		parent;

	/**
	 * Default constructor.
	 * @param parent The current InternalInterfaceMesh.
	 */
	public SetSelectByWindowCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		parent.getView().getViewState().getDegenerationVisualizable().setSelectable(true);
    	parent.getView().getViewState().getVertexVisualizable().setSelectable(true);
    	parent.getView().getViewState().getFaceVisualizable().setSelectable(true);
    	((LearnViewState) parent.getView().getViewState()).getPointVisualizable().setSelectable(true);
    	
		parent.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		parent.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(parent));
		parent.getView().getDrawingArea().setClickedCommand(new SelectByWindowCommand(parent));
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
} // end of this class
