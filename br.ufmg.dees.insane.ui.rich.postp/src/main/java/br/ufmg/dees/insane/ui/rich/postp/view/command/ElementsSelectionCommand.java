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
import java.awt.Cursor;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * Commad to to control the elements selection.
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2005
 */
public class ElementsSelectionCommand implements Command {

	private InternalInterfacePostp parent;
	private PostpViewState state;

	/** 
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public ElementsSelectionCommand(InternalInterfacePostp parent) {
		this.parent = parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public ElementsSelectionCommand() {

	}

	/** {@inheritDoc} */
	@Override
	public void execute() {
//		Color c = new Color(238, 238, 238);
//		this.state = (PostpViewState) (parent.getView().getViewState());
//		if (this.state.isElementsSelected()) {
//			this.state.setElementsSelected(false);
//			InternalInterfacePostp.getElementSelectionButton().setBackground(c);
//		} else {
//			this.state.setElementsSelected(true);
//			InternalInterfacePostp.getElementSelectionButton().setBackground(Color.cyan);
//
//		}
    	
		this.state = (PostpViewState) (parent.getView().getViewState());
		this.state.getFaceVisualizable().setSelectable(true);
		this.state.getEdgeVisualizable().setSelectable(false);
		this.state.getVertexVisualizable().setSelectable(false);
		this.state.getDegenerationVisualizable().setSelectable(false);
		
		InternalInterfacePostp.getNodeSelectButton().setBackground(Color.LIGHT_GRAY);
		InternalInterfacePostp.getDegenerationSelectButton().setBackground(Color.LIGHT_GRAY);
		InternalInterfacePostp.getElementSelectButton().setBackground(Color.CYAN);
    	parent.getView().getDrawingArea().setClickedCommand(new SelectCommand(parent));
    	parent.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));

	}

	/** {@inheritDoc} */
	@Override
	public void undo() {

	}

	/** {@inheritDoc} */
	@Override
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
