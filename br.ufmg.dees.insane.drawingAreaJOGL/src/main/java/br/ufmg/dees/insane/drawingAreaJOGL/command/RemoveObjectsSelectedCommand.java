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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;

/**
 * A command to remove the selected vertices, edges, and faces.
 * @author Vilela, Carlos Henrique Belem
 * @since 10 fev 2009
 */
public class RemoveObjectsSelectedCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private HalfEdgeDataStructure		dataStructure;
	private ResourceBundle				bundle;
	private ArrayList<Vertex>			vList;
	private ArrayList<Edge>				eList;
	private ArrayList<Face>				fList;
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public RemoveObjectsSelectedCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		this.execute();
	}

	/**
	 * The execute method.<br>
	 */
	public void execute() {
		fList = controller.getSelectedFacesList();
		eList = controller.getSelectedEdgesList();
		vList = controller.getSelectedVerticesList();
		
		while (fList.size() != 0) {
			for (int i = 0; i < fList.size(); i++) {
				EulerOperatorKF opKF = new EulerOperatorKF(dataStructure);
				opKF.removeFace(dataStructure.getPlanarSubdivision(), fList.get(i).getId());
				fList.remove(fList.get(i));
			}
		}
		
		while (eList.size() != 0) {
			for (int i = 0; i < eList.size(); i++) {
				EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);
				opKE.removeEdgeOnly(dataStructure.getPlanarSubdivision(), eList.get(i).getId());
				eList.remove(eList.get(i));
			}
		}
		
		while (vList.size() != 0) {
			for (int i = 0; i < vList.size(); i++) {
				EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
				opKV.removeVertexOnly(dataStructure.getPlanarSubdivision(), vList.get(i).getId());
				vList.remove(vList.get(i));
			}
		}
		
		controller.setDataStructure(dataStructure);
		((IViewJOGL) controller.getView()).getDrawingAreaJOGL().recompose();
		((IViewJOGL) controller.getView()).getDrawingAreaJOGL().display();
		
		((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdROSMsg"));
	}

	/** The undo method. */
	public void undo() {
		
	}

	/** The redo method. */
	public void redo() {
		
	}
	
}
