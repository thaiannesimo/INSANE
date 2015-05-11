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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.mesh.nodeGeneration.CavendishMeshConstructor;
import br.ufmg.dees.insane.ui.rich.mesh.transfiniteMapping.mesh.TransfiniteMeshConstructor;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GeneratingMeshDialog;

/**
 * @author 
 * 
 */
public class DivideAndCreateMeshCommand implements Command {

	private InternalInterface intFrame;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;


	/**
	 * @param parent 
	 */
	public DivideAndCreateMeshCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		controller.deSelectAll();
	}

	/**
	 * The execute method.
	 */
	public void execute() {

//		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
//		da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
//		controller.deSelectAll();
//		TransfiniteMeshConstructor transfiniteMeshConstructor = new TransfiniteMeshConstructor(controller.getModel());
//		transfiniteMeshConstructor.generateMesh();
//		intFrame.getView().getViewStateJOGL().getEdgeVisualizable().setMarkOn(false);
//		controller.setModel(transfiniteMeshConstructor.getNewDataStructure());
//		intFrame.getView().getViewStateJOGL().getFaceVisualizable().setRequiredTesselator(false);
//		controller.deSelectAll();
//		da.recompose();
//		da.display();
//		
//		clearAll();
		
		HalfEdgeDataStructure original = controller.getModel();
		
		controller.deSelectAll();
		
		TransfiniteMeshConstructor meshConstructor = new TransfiniteMeshConstructor(controller, original);
		Thread threadMesh = new Thread(meshConstructor);

		GeneratingMeshDialog dlg = new GeneratingMeshDialog(intFrame, threadMesh, false);
		meshConstructor.setDlg(dlg);
		
		threadMesh.start();
		
		intFrame.getView().getViewStateJOGL().getEdgeVisualizable().setMarkOn(false);
		intFrame.getView().getViewStateJOGL().getFaceVisualizable().setRequiredTesselator(false);
	}
	
	/**
	 * Clears the initial variables.
	 */
	private void clearAll() {
		intFrame = null;
		controller = null;
		da = null;

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.command.Command#undo()
	 */
	public void undo() {

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.command.Command#redo()
	 */
	public void redo() {

	}

}
