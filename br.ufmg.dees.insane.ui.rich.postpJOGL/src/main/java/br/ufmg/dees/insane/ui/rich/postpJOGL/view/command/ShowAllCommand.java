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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;

/**
 * Command to show or ride the nodes.
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2004
 */
public class ShowAllCommand implements Command {

	private InternalInterfacePostpJOGL parent;
	private PostpViewStateJOGL state;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public ShowAllCommand(InternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public ShowAllCommand() {

	}

	/** {@inheritDoc} */
	public void execute() {
		Color c = new Color(238, 238, 238);
		this.state = (PostpViewStateJOGL) (((IViewJOGL) this.parent.getView()).getViewStateJOGL());

		this.state.getVertexVisualizable().setIsOn(true);
		InternalInterfacePostpJOGL.getShowNodesButton().setBackground(Color.CYAN);

		this.state.getFaceVisualizable().setFillType("Transparent");
		InternalInterfacePostpJOGL.getShowElementsButton().setBackground(Color.CYAN);

		this.state.getDegenerationVisualizable().setIsOn(true);
		InternalInterfacePostpJOGL.getShowDegenerationsButton().setBackground(Color.CYAN);

		this.state.getMeshVisualizable().setMeshOnOff(true);
		InternalInterfacePostpJOGL.getShowMeshButton().setBackground(Color.CYAN);

		this.state.getRestraintsVisualizable().setIsOn(true);
		InternalInterfacePostpJOGL.getShowRestraintsButton().setBackground(Color.CYAN);

		this.state.getNodalLoadVisualizable().setIsOn(true);
		InternalInterfacePostpJOGL.getShowNodalLoadsButton().setBackground(Color.CYAN);

		this.state.getElementLoadVisualizable().setIsOn(true);
		InternalInterfacePostpJOGL.getShowElementLoadsButton().setBackground(Color.CYAN);

		this.state.getVertexVisualizable().setLabelOn(false);
		InternalInterfacePostpJOGL.getShowNodesLabelButton().setBackground(c);

		this.state.getVertexVisualizable().setCoordsOn(false);
		InternalInterfacePostpJOGL.getShowNodesCoordsButton().setBackground(c);

		this.state.getFaceVisualizable().setLabelOn(false);
		InternalInterfacePostpJOGL.getShowElementsLabelsButton().setBackground(c);

		((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().recompose();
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
