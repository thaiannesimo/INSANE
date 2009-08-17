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
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.controller.MeshJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.NodeAttributesDialog;

/**
 * This command sets the attributes of the selected nodes.
 * @author Vilela, Carlos & Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 12/09/2007
 * @version 20/02/2009
 */
public class NodeAttributesCommand implements Command, Cloneable {

	private InternalInterfaceAttributes	intFrame;
	private MeshJOGLPrepController		controller;
	private ArrayList<Vertex>			selected;
	private ResourceBundle				bundle;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceAttributes
	 */
	public NodeAttributesCommand(InternalInterfaceAttributes parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** Execute method. */
	public void execute() {
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.controller = (MeshJOGLPrepController) ((IViewJOGL) this.intFrame.getView()).getControllerJOGL();
		this.selected = controller.getSelectedVerticesList();

		if (!selected.isEmpty()) {
			new NodeAttributesDialog(intFrame, selected);
		} else {
			String msg = bundle.getString("dlgSelectNode");
			JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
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

// *****************************************************************************

	/** {@inheritDoc} */
	public Object clone() {
		try {
			NodeAttributesCommand cmd = (NodeAttributesCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// *****************************************************************************
}
