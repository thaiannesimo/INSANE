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

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.controller.MeshJOGLController;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.LoadingElementsConcentradedDialog;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.LoadingElementsDistributedDialog;

/**
 * This command sets the loads to selected nodes.
 * @author Debora Cordeiro
 * @since 27 Oct 2009
 */
public class ElementsDistributedLoadsCommand implements Command, Cloneable {

	private InternalInterfaceAttributes	intFrame;
	private MeshJOGLController		controller;
	private ArrayList<Edge>			selected;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceAttributes
	 */
	public ElementsDistributedLoadsCommand(InternalInterfaceAttributes parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** Execute method. */
	public void execute() {
		
		this.controller = (MeshJOGLController) ((IViewJOGL) this.intFrame.getView()).getControllerJOGL();
		this.selected = controller.getSelectedEdgesList();
	
		ArrayList<Edge> edgesList = new ArrayList<Edge>();
		edgesList.addAll(controller.getDataStructure().getEdgesList());
	
		if (!selected.isEmpty()) {
			new LoadingElementsDistributedDialog(intFrame, selected);
		} else {
			new LoadingElementsDistributedDialog(intFrame, edgesList);
		}
	}
	
// ****************************************************************************

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

// ****************************************************************************

	/** Impossible to redo - not implemented. */
	public void redo() {
	}
}
