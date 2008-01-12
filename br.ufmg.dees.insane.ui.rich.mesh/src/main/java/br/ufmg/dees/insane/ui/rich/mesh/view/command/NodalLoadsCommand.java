/*
 * INSANE - Interactive Structural Analysis Environment Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas Author's email : insane@dees.ufmg.br Author's
 * website : http://www.dees.ufmg.br/insane This program is free software; you
 * can redistribute it and/or modify it under the terms of the GNU General
 * Public License as published by the Free Software Foundation; either version 2
 * of the License, or any later version. This program is distributed in the hope
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details. You should have received a copy of
 * the GNU General Public License along with this program; if not, write to the
 * Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.NodalLoadsDialog;

/**
 * This command sets forces to selected nodes.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 20/10/2007
 * @version 31/10/2007
 */
public class NodalLoadsCommand implements Command, Cloneable {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private MeshPrepController		controller;
	private DrawingArea				da;
	private ArrayList<Object>		selected;
	private ResourceBundle			bundle;

// *****************************************************************************

	/** Creates new SetNodeForcesCommand */
	public NodalLoadsCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** Execute method. */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.da = this.intFrame.getView().getDrawingArea();
		this.controller = (MeshPrepController) this.intFrame.getController();
		this.selected = controller.getSelection();

		ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
		if (!selected.isEmpty()) {
			for (int i = 0; i < selected.size(); i++) {
				Object obj = selected.get(i);
				if (obj instanceof Vertex) {
					Vertex vertex = (Vertex) obj;
					vertexList.add(vertex);
				}
			}
		}

		if (!vertexList.isEmpty()) {
			frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg1"));

			NodalLoadsDialog dlg = new NodalLoadsDialog(intFrame, vertexList);

			if (dlg.getOptionButton() == 0) {
				controller.getMeshModel().update();
				frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg4"));
				SelectClearCommand cmd = new SelectClearCommand(intFrame);
				cmd.execute();
			} else {
				SelectClearCommand cmd = new SelectClearCommand(intFrame);
				cmd.execute();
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

	/** Clone method. */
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
