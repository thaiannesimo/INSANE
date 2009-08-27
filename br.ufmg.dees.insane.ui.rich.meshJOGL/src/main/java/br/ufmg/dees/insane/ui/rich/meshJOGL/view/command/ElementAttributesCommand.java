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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.ui.rich.meshJOGL.controller.MeshJOGLController;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.ElementAttributesDialog;

/**
 * This command sets the attributes of the selected elements.
 * @author Vilela, Carlos & Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 24 August 2009
 */
public class ElementAttributesCommand implements Command, Cloneable {

	private InternalInterfaceAttributes	intFrame;
	private MeshJOGLController		controller;
	private ArrayList<Edge>				selected;
	private ResourceBundle				bundle;
	private int							pane;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceAttributes
	 * @param pane the number of the pane to open
	 */
	public ElementAttributesCommand(InternalInterfaceAttributes parent, int pane) {
		this.intFrame = parent;
		this.pane = pane;
	}

// ****************************************************************************

	/** Execute method. */
	public void execute() {
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.controller = (MeshJOGLController) ((IViewJOGL) this.intFrame.getView()).getControllerJOGL();
		this.selected = controller.getSelectedEdgesList();

		if (!selected.isEmpty()) {
			ElementAttributesDialog dlg = new ElementAttributesDialog(intFrame, selected);
			dlg.getTabbedPane().setSelectedIndex(pane);
			dlg.setVisible(true);
		} else {
			String msg = "Select any element!";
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
			ElementAttributesCommand cmd = (ElementAttributesCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// *****************************************************************************
}
