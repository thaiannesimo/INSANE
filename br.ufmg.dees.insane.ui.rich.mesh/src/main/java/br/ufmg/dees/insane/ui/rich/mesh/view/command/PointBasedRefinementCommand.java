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
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.RefineMeshDialog;

/**
 * @author gabriel
 * 
 */
public class PointBasedRefinementCommand implements Command {

	private InternalInterfacePlaneMesh intFrame;
	private ControllerJOGL controller;
	DrawingAreaJOGL da;


	/**
	 * @param parent 
	 */
	public PointBasedRefinementCommand(InternalInterfacePlaneMesh parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		controller.deSelectAll();
	}

	/*
	 * (non-Javadoc)	 * 
	 * @see br.ufmg.dees.insane.commons.command.Command#execute()
	 */
	public void execute() {
		RefineMeshDialog dlg = new RefineMeshDialog(intFrame, false, controller.getSelectedVerticesList().get(0).getCoords());
		dlg.setVisible(true);
//		IPoint3d p = controller.getSelectedVerticesList().get(0).getCoords();
//		PBRefinementMeshConstructor pbrmc = new PBRefinementMeshConstructor(controller, controller.getModel(), p, 5.0, 0.1, false, 13);
//		pbrmc.generateMesh();
//		controller.setModel(pbrmc.getNewDataStructure());
		da.recompose();		
		da.display();
		//dlg.setVisible(true);

	}

	//	/**
	//	 * Clears the initial variables.
	//	 */
	//	private void clearAll() {
	//		intFrame = null;
	//		controller = null;
	//		da = null;
	//
	//	}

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
