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

import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.ElemPlanePointLoadsDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * This command sets point loads inside of plane elements.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 14/01/2008
 * @version 14/01/2008
 */
public class ElemPlanePointLoadsCommand implements Command, Cloneable {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private MeshPrepModel			meshModel;
	private MeshPrepController		controller;
	private DrawingArea				da;
	private ArrayList<Object>		selected;
	private ResourceBundle			bundle;
	private PrepViewState			state;
	private ArrayList<Face>			facesSelected;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public ElemPlanePointLoadsCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** Execute method. */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.da = this.intFrame.getView().getDrawingArea();
		this.controller = (MeshPrepController) this.intFrame.getController();
		this.meshModel = intFrame.getController().getMeshModel();
		this.selected = controller.getSelection();
		this.state = (PrepViewState) this.intFrame.getView().getViewState();
		this.facesSelected = new ArrayList<Face>();

		if (!selected.isEmpty()) {
			for (int i = 0; i < selected.size(); i++) {
				Object obj = selected.get(i);
				if (obj instanceof Face) { 
					Face face = (Face) obj;						
					String faceType = (String) face.getValue("FACETYPE");
					if (faceType.equalsIgnoreCase("AREA")) {
						facesSelected.add(face);
					}
				}
			}
		}
		

		if (!facesSelected.isEmpty()) {
			frame.getStatusBar().addText(bundle.getString("cmdElemAttributes_msg1"));

			if (!meshModel.getLoadingList().isEmpty()) {
				state.getVertexVisualizable().setLabelOn(true);
				state.getVertexVisualizable().setCoordsOn(true);
				da.repaint();

				ElemPlanePointLoadsDialog dlg = new ElemPlanePointLoadsDialog(intFrame, facesSelected);

				if (dlg.getOptionButton() == 0) {
					state.getVertexVisualizable().setLabelOn(false);
					state.getVertexVisualizable().setCoordsOn(false);
					intFrame.getController().composeOnlyLoads();
					intFrame.getView().getDrawingArea().repaint();
					frame.getStatusBar().addText(bundle.getString("cmdElemAttributes_msg2"));
					SelectClearCommand cmd = new SelectClearCommand(intFrame);
					cmd.execute();
				} else {
					state.getVertexVisualizable().setLabelOn(false);
					state.getVertexVisualizable().setCoordsOn(false);
					da.repaint();
		        	SelectClearCommand cmd = new SelectClearCommand(intFrame);
					cmd.execute();
				}
			} else {
				String msg = bundle.getString("dlgLoading_msg39");
				JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
			}
		} else {
			String msg = bundle.getString("dlgSelectPlaneEl");
			JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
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

// ****************************************************************************

	/** {@inheritDoc} */
	public Object clone() {
		try {
			ElemPlanePointLoadsCommand cmd = (ElemPlanePointLoadsCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// ****************************************************************************
}
