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
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import java.awt.Color;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * Command to show or ride the crack path.
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2010
 */
public class ShowCrackCommand implements Command {

	private InternalInterfacePostp parent;
	private PostpViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public ShowCrackCommand(InternalInterfacePostp parent) {
		this.parent = parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public ShowCrackCommand() {

	}

	/** {@inheritDoc} */
	public void execute() {
		Color c = new Color(238, 238, 238);
		this.state = (PostpViewState) (parent.getView().getViewState());
		if (this.state.getCrackPathVisualizable().isCrackOn()) {
			this.state.getCrackPathVisualizable().setIsOn(false);
			this.state.getCrackPathVisualizable().setCrackOn(false);
			InternalInterfacePostp.getShowCrackButton().setBackground(c);
		} else {
			this.state.getCrackPathVisualizable().setIsOn(true);
			this.state.getCrackPathVisualizable().setCrackOn(true);
			InternalInterfacePostp.getShowCrackButton().setBackground(Color.CYAN);
		}
		this.parent.getView().getDrawingArea().recompose();
		this.parent.getView().getDrawingArea().repaint();
	}

	/** {@inheritDoc} */
	public void undo() {
		
	}

	/** {@inheritDoc} */
	public void redo() {
		
	}

	/**The method return the getParent.
	 * @return the parent
	 */
	public InternalInterfacePostp getParent() {
		return parent;
	}

	/**The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfacePostp parent) {
		this.parent = parent;
	}

	/**The method return the getState.
	 * @return the state
	 */
	public PostpViewState getState() {
		return state;
	}

	/**The method sets the PostpViewState.
	 * @param state the state to set
	 */
	public void setState(PostpViewState state) {
		this.state = state;
	}

	
}
