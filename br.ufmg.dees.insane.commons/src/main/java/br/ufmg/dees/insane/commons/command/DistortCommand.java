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
package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.ViewState;

/**
 *
 * @author Penna, Samuel & Pitangueira, Roque
 * @since January 2006
 */
public class DistortCommand implements Command {

	private InternalInterface parent;
	private ViewState state;

	/** Creates new GridCommand.
	 * @param parent The parent InternalInterface
	 */
	public DistortCommand(InternalInterface parent) {
		this.parent = parent;
	}

	/** 
	 * Creates new GridCommand.
	 */
	public DistortCommand() {
	}

	/** {@inheritDoc} */
	public void execute() {
		state = parent.getView().getViewState();
		if (((InternalInterface) (parent).getOwner().getDesktop().getSelectedFrame()).getView().getViewState().isDistort()) {
			((InternalInterface) (parent).getOwner().getDesktop().getSelectedFrame()).getView().getViewState().setDistort(false);
			((InternalInterface) (parent).getOwner().getDesktop().getSelectedFrame()).getView().getDrawingArea().setDistort(false);
			((InternalInterface) (parent).getOwner().getDesktop().getSelectedFrame()).getView().getController().fit();
		} else {
			((InternalInterface) (parent).getOwner().getDesktop().getSelectedFrame()).getView().getViewState().setDistort(true);
			((InternalInterface) (parent).getOwner().getDesktop().getSelectedFrame()).getView().getDrawingArea().setDistort(true);
			((InternalInterface) (parent).getOwner().getDesktop().getSelectedFrame()).getView().getController().fit();
		}
		((InternalInterface) (parent).getOwner().getDesktop().getSelectedFrame()).getView().getDrawingArea().repaint();
	}

	/** {@inheritDoc} */
	public void undo() {
	}

	/** {@inheritDoc} */
	public void redo() {
	}

	/**
	 * Gets the parent InternalInterface of the command.
	 * @return return the parent InternalInterface of the command
	 */
	public InternalInterface getParent() {
		return parent;
	}

	/**
	 * Sets the parent InternalInterface of the command.
	 * @param parent The parent InternalInterface to be set
	 */
	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}

	/**
	 * Gets the view state of the command.
	 * @return The view state of the command.
	 */
	public ViewState getState() {
		return state;
	}

	/**
	 * Sets the view state of the command.
	 * @param state view state to be set.
	 */
	public void setState(ViewState state) {
		this.state = state;
	}

}
