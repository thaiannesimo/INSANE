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
package br.ufmg.dees.insane.ui.rich.geoJOGL.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add points using the mouse to enter its coords.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since January 2004
 * @version 11/09/2007
 */
public class MAddVertexCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;
//	private GeoJOGLController			controller;
	private DrawingAreaJOGL					da;
	private HalfEdgeDataStructure		dataStructure;
//	private Vertex						newVertex;

// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public MAddVertexCommand(InternalInterfaceGeoJOGL parent) {
		this.intFrame = parent;
		//this.controller = (GeoJOGLController) this.intFrame.getView().getController();
		this.da = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((GeoJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
	}

// *************************************************************************************************************************************

	/**
	 * The execute method.<br>
	 * It adds points using the mouse to enter its coords.
	 */
	public void execute() {
		IPoint3d vertex = da.getWorldPoint();
		
		if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
			EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
			opMVFS.addVertex(vertex);
			((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
			((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
			((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
		} else {
			if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
				if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
					dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
				}	
			}
			
			EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
			opMV.addVertex(vertex);
			if (opMV.getMessage() == null) {
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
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