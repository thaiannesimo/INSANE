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
import br.ufmg.dees.insane.commons.command.SetPlanXYCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXZCommand;
import br.ufmg.dees.insane.commons.command.SetPlanYZCommand;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.ElementAreaLoadsDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This command sets area loads on plane elements.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 18/01/2008
 * @version 18/01/2008
 */
public class ElementAreaLoadsCommand implements Command, Cloneable {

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
	public ElementAreaLoadsCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** Execute method. */
	@SuppressWarnings("unchecked")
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
				state.getFaceVisualizable().setLabelOn(true);
				state.getVertexVisualizable().setLabelOn(true);
				da.repaint();
				
				this.setPlaneOfTheView(facesSelected.get(0));

				ElementAreaLoadsDialog dlg = new ElementAreaLoadsDialog(intFrame, facesSelected);

				if (dlg.getOptionButton() == 0) {
					state.getFaceVisualizable().setLabelOn(false);
					state.getVertexVisualizable().setLabelOn(false);
					intFrame.getController().composeOnlyLoads();
		        	intFrame.getView().getController().deSelectAll();
		        	da.repaint();
					frame.getStatusBar().addText(bundle.getString("cmdElemAttributes_msg2"));
				} else {
					state.getFaceVisualizable().setLabelOn(false);
					state.getVertexVisualizable().setLabelOn(false);
		        	intFrame.getView().getController().deSelectAll();
		        	da.repaint();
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
	
	
	/**
	 * Sets the plane of the view to put the loads.
	 * @param face The selected face
	 */
	@SuppressWarnings("unchecked")
	private void setPlaneOfTheView(Face face) {
    	ArrayList<String> incidence = (ArrayList<String>) face.getValue("INCIDENCE");
    	Vertex v = meshModel.getDataStructure().getVertex(incidence.get(0));
		
		IPoint3d pc = (IPoint3d) face.getValue("CENTER"); 
		IPoint3d p1 = v.getCoords();
		String facePlane = FaceTools.getPlane(pc, p1);
		
		if (facePlane.equals("XY")) {
			Command cmd = new SetPlanXYCommand(this.intFrame);
			cmd.execute();
		} else if (facePlane.equals("XZ")) {
			Command cmd = new SetPlanXZCommand(this.intFrame);
			cmd.execute();
		} else if (facePlane.equals("YZ")) {
			Command cmd = new SetPlanYZCommand(this.intFrame);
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
			ElementAreaLoadsCommand cmd = (ElementAreaLoadsCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// ****************************************************************************
}
