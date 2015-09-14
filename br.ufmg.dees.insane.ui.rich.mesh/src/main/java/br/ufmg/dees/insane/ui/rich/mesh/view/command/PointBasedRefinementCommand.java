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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.RefineMeshDialog;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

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
		
		
		if (controller.getSelectedVerticesList().size() == 1) {
		
		RefineMeshDialog dlg = new RefineMeshDialog(intFrame, false, controller.getSelectedVerticesList().get(0).getCoords());
		dlg.setVisible(true);
		
		} else if (controller.getSelectedVerticesList().size() == 2) {
			RefineMeshDialog dlg = new RefineMeshDialog(intFrame, false, controller.getSelectedVerticesList().get(0).getCoords(), controller.getSelectedVerticesList().get(1).getCoords());
			dlg.setVisible(true);
		}
		
		ArrayList<IPoint3d> TESTE = new ArrayList<IPoint3d>();
		
		for (int i = 0; i < controller.getSelectedVerticesList().size(); i++) {
			TESTE.add(controller.getSelectedVerticesList().get(i).getCoords());
		}
		
		RefineMeshDialog dlg = new RefineMeshDialog(intFrame, false, TESTE);
		dlg.setVisible(true);
		

		da.recompose();
		da.display();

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
