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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.awt.Color;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * Command to show or hide the element's load.
 * @author Samuel Penna, Roque Pitangueira, Reginaldo Lopes
 * @since January 2004
 * @version 16/04/2008
 */
public class ShowElementsSectionsCommand implements Command {

	private InternalInterfaceMesh intFrame;
	private MeshPrepController controller;
	private PrepViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public ShowElementsSectionsCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public ShowElementsSectionsCommand() {

	}

	/** {@inheritDoc} */
	@Override
	public void execute() {
		Color c = new Color(238, 238, 238);
		this.controller = this.intFrame.getController();
		this.state = (PrepViewState) intFrame.getView().getViewState();
		if (this.state.getFaceVisualizable().isSectionIdOn()) {
			this.state.getFaceVisualizable().setSectionIdOn(false);
			InternalInterfaceMesh.getShowElementsSectionButton().setBackground(c);
		} else {
			this.state.getFaceVisualizable().setSectionIdOn(true);
			InternalInterfaceMesh.getShowElementsSectionButton().setBackground(Color.cyan);
		}
		controller.compose();
    	intFrame.getView().getDrawingArea().repaint();
	}

	/** {@inheritDoc} */
	@Override
	public void undo() {
		
	}

	/** {@inheritDoc} */
	@Override
	public void redo() {
		
	}

}
