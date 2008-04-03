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
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.NodeAttributesDialog;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * This command sets the restraints to selected nodes.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 12/09/2007
 * @version 20/02/2009
 */
public class NodeAttributesCommand implements Command, Cloneable {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private MeshPrepController		controller;
	private ArrayList<Object>		selected;
	private ResourceBundle			bundle;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public NodeAttributesCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** Execute method. */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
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

			NodeAttributesDialog dlg = new NodeAttributesDialog(intFrame, vertexList);

			if (dlg.getOptionButton() == 0) {
				BooleanPointValues restr = new BooleanPointValues();
				restr.addPointValue(dlg.isRdx()); // Dx
				restr.addPointValue(dlg.isRdy()); // Dy
				restr.addPointValue(dlg.isRdz()); // Dz
				restr.addPointValue(dlg.isRrx()); // Rx
				restr.addPointValue(dlg.isRry()); // Ry
				restr.addPointValue(dlg.isRrz()); // Rz
				restr.addPointValue(dlg.isWxx()); // Wxx
				restr.addPointValue(dlg.isWxy()); // Wxy
				restr.addPointValue(dlg.isWyy()); // Wyy

				DoublePointValues preStateVar = new DoublePointValues();
				preStateVar.addPointValue(dlg.getDx());
				preStateVar.addPointValue(dlg.getDy());
				preStateVar.addPointValue(dlg.getDz());
				preStateVar.addPointValue(dlg.getRx());
				preStateVar.addPointValue(dlg.getRy());
				preStateVar.addPointValue(dlg.getRz());
				preStateVar.addPointValue(0.0);
				preStateVar.addPointValue(0.0);
				preStateVar.addPointValue(0.0);

				DoublePointValues coefA = new DoublePointValues();
				coefA.addPointValue(dlg.getMsx());
				coefA.addPointValue(dlg.getMsy());
				coefA.addPointValue(dlg.getMsz());
				coefA.addPointValue(dlg.getMsrx());
				coefA.addPointValue(dlg.getMsry());
				coefA.addPointValue(dlg.getMsrz());
				coefA.addPointValue(0.0);
				coefA.addPointValue(0.0);
				coefA.addPointValue(0.0);

				DoublePointValues coefB = new DoublePointValues();
				coefB.addPointValue(dlg.getCx());
				coefB.addPointValue(dlg.getCy());
				coefB.addPointValue(dlg.getCz());
				coefB.addPointValue(dlg.getCrx());
				coefB.addPointValue(dlg.getCry());
				coefB.addPointValue(dlg.getCrz());
				coefB.addPointValue(0.0);
				coefB.addPointValue(0.0);
				coefB.addPointValue(0.0);

				DoublePointValues coefC = new DoublePointValues();
				coefC.addPointValue(dlg.getKx());
				coefC.addPointValue(dlg.getKy());
				coefC.addPointValue(dlg.getKz());
				coefC.addPointValue(dlg.getKrx());
				coefC.addPointValue(dlg.getKry());
				coefC.addPointValue(dlg.getKrz());
				coefC.addPointValue(0.0);
				coefC.addPointValue(0.0);
				coefC.addPointValue(0.0);
				

				for (int i = 0; i < vertexList.size(); i++) {
					Vertex vertex = vertexList.get(i);
					vertex.setValue("RESTRAINTS", restr);
					vertex.setValue("PRE_STATE_VARIABLE", preStateVar);
					vertex.setValue("COEFFICIENTS_A", coefA);
					vertex.setValue("COEFFICIENTS_B", coefB);
					vertex.setValue("COEFFICIENTS_C", coefC);

					DoublePointValues dpvAngle = new DoublePointValues();
					dpvAngle.addPointValue(dlg.getAngX());
					dpvAngle.addPointValue(dlg.getAngY());
					dpvAngle.addPointValue(dlg.getAngZ());
					vertex.setValue("ANGLE", dpvAngle);
				} // for
				
				controller.getMeshModel().update();
				frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg2"));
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
