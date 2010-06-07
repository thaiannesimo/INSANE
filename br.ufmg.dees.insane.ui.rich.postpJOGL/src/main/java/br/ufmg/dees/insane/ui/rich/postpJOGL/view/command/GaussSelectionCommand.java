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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

import java.awt.Color;
import java.awt.Cursor;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;

/**
 * Select a degeneration point.
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2005
 */
public class GaussSelectionCommand implements Command {

	private InternalInterfacePostpJOGL parent;
	private PostpViewStateJOGL state;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public GaussSelectionCommand(InternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

	/** Creates new GridCommand. */
	public GaussSelectionCommand() {

	}

	/** {@inheritDoc} */
	public void execute() {
		// Color c = new Color(238, 238, 238);
		// this.state = (PostpViewStateJOGL)
		// (((IViewJOGL)this.parent.getView()).getViewStateJOGL());
		// if (this.state.isGaussSelected()) {
		// this.state.setGaussSelected(false);
		// InternalInterfacePostp.getGaussSelectionButton().setBackground(c);
		// } else {
		// this.state.setGaussSelected(true);
		// InternalInterfacePostp.getGaussSelectionButton().setBackground(Color.cyan);
		// }

		this.state = (PostpViewStateJOGL) (((IViewJOGL) this.parent.getView()).getViewStateJOGL());
		this.state.getFaceVisualizable().setSelectable(false);
		this.state.getEdgeVisualizable().setSelectable(false);
		this.state.getVertexVisualizable().setSelectable(false);
		this.state.getDegenerationVisualizable().setSelectable(true);

		InternalInterfacePostpJOGL.getNodeSelectButton().setBackground(Color.LIGHT_GRAY);
		InternalInterfacePostpJOGL.getDegenerationSelectButton().setBackground(Color.CYAN);
		InternalInterfacePostpJOGL.getElementSelectButton().setBackground(Color.LIGHT_GRAY);
		((IViewJOGL)this.parent.getView()).getDrawingAreaJOGL().setClickedCommand(new SelectCommand(parent));
		((IViewJOGL)this.parent.getView()).getDrawingAreaJOGL().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));

	}

	/** {@inheritDoc} */
	public void undo() {

	}

	/** {@inheritDoc} */
	public void redo() {

	}

	/**
	 * The method return the getParent.
	 * @return the parent
	 */
	public InternalInterfacePostpJOGL getParent() {
		return parent;
	}

	/**
	 * The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

	/**
	 * The method return the getState.
	 * @return the state
	 */
	public PostpViewStateJOGL getState() {
		return state;
	}

	/**
	 * The method sets the PostpViewStateJOGL.
	 * @param state the state to set
	 */
	public void setState(PostpViewStateJOGL state) {
		this.state = state;
	}

}
