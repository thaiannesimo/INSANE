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
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectClearCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.controller.MeshJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.NodalLoadsDialog;

/**
 * This command sets forces to selected nodes.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque & Vilela, Carlos
 * @since 5 August 2009
 */
public class NodalLoadsCommand implements Command, Cloneable {

	private InternalInterfaceAttributes	intFrame;
	private InsaneInterface			frame;
	private MeshJOGLPrepController	controller;
	private ArrayList<Vertex>		selected;
	private ResourceBundle			bundle;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public NodalLoadsCommand(InternalInterfaceAttributes parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** Execute method. */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.controller = (MeshJOGLPrepController) ((IViewJOGL) this.intFrame.getView()).getControllerJOGL();
		this.selected = controller.getSelectedVerticesList();

		if (!selected.isEmpty()) {
			frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg1"));

			NodalLoadsDialog dlg = new NodalLoadsDialog(intFrame, selected);

			if (dlg.getOptionButton() == 0) {
				//controller.composeOnlyLoads();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
				frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg4"));
			}  else {
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
			}
		} else {
			String msg = bundle.getString("dlgSelectNode");
			JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
		}
	}

// *****************************************************************************

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

// *****************************************************************************

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

// *****************************************************************************

	/** {@inheritDoc} */
	public Object clone() {
		try {
			NodalLoadsCommand cmd = (NodalLoadsCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// *****************************************************************************
}
