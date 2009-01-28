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
package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add vertices using the mouse.
 * @author Vilela, Carlos Henrique Belém
 * @since 17 dez 2008
 */
public class DrawVertexMouseCommand implements Command {

	private InternalInterface intFrame;
	private CrossSectionController		controller;
	private DrawingAreaJOGL				da;
	private CrossSectionGeometricModel  crossSection;

// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawVertexMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.crossSection = ((CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getCrossSection();
	}

// *************************************************************************************************************************************

	/**
	 * The execute method.<br>
	 * It adds points using the mouse to enter its coords.
	 */
	public void execute() {
		IPoint3d vertex = da.getWorldPoint();
		
		if (this.crossSection.getDataStructure().getPlanarSubdivision().getVertexList().size() == 0) {
			EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(this.crossSection.getDataStructure());
			opMVFS.addVertex(vertex);
			controller.setCrossSection(crossSection);
			controller.getVertexComposer().setCrossSection(crossSection);
			controller.getVertexComposer().compose();
			da.recompose();
		} else {
			if (this.crossSection.getDataStructure().getPlanarSubdivision().getFaceList().size() != 0) {
				if ((this.crossSection.getDataStructure().getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
					this.crossSection.getDataStructure().getPlanarSubdivision().getFaceList().removeFirst();
				}	
			}
			
			EulerOperatorMV opMV = new EulerOperatorMV(this.crossSection.getDataStructure());
			opMV.addVertex(vertex);
			if (opMV.getMessage() == null) {
				controller.setCrossSection(crossSection);
				controller.getVertexComposer().compose();
				da.recompose();
			} else {
				//JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
			}
		}
	}

// *************************************************************************************************************************************

	/** The undo method. */
	public void undo() {
		
	}

// *************************************************************************************************************************************

	/** The redo method. */
	public void redo() {
		
	}

// *************************************************************************************************************************************
	
}
