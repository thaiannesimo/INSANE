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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.meshJOGL.transfiniteMapping.mesh.TransfiniteMeshConstructor;
import br.ufmg.dees.insane.ui.rich.meshJOGL.transfiniteMapping.mesh.Trilinear;
import br.ufmg.dees.insane.util.geometry.Curve;

/**
 * @author gabriel
 * 
 */
public class CopyOfDivideAndCreateMeshCommand implements Command {

	private InternalInterface intFrame;
	private ControllerJOGL controller;
	DrawingAreaJOGL da;


	/**
	 * @param parent 
	 */
	public CopyOfDivideAndCreateMeshCommand(InternalInterface parent) {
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

		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		controller.deSelectAll();
		intFrame.getView().getViewStateJOGL().getEdgeVisualizable().setMarkOn(false);
		Curve c1 = controller.getModel().getEdgesList().get(0).getShapeCurve();
		Curve c2 = controller.getModel().getEdgesList().get(1).getShapeCurve();
		Curve c3 = controller.getModel().getEdgesList().get(2).getShapeCurve();
		//Curve c4 = controller.getModel().getEdgesList().get(3).getShapeCurve();
		TransfiniteMeshConstructor mc = new TransfiniteMeshConstructor(controller.getModel());
		Trilinear t = new Trilinear(mc);
		t.generateMesh(c1, c2, c3,13);
		controller.setModel(t.getDataStructure());
		intFrame.getView().getViewStateJOGL().getFaceVisualizable().setRequiredTesselator(false);
		controller.deSelectAll();
		da.recompose();
		da.display();
		intFrame = null;
		controller = null;
		da = null;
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
