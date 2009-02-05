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

import java.util.LinkedList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MakePolygonalHoleMouseCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKFMH;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;

/**
 * A command to make polygonal holes using the mouse.
 * @author Vilela, Carlos Henrique Belém
 * @since 30 jan 2009
 */
public class MakePolygonalHoleMouseCommand2 implements Command {

	private InternalInterfaceGeoJOGL	intFrame;
	private GeoJOGLPrepController		controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private Face						faceOriginal;
	private Face						faceHole;
	private LinkedList<Vertex>			vList;

// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public MakePolygonalHoleMouseCommand2(InternalInterfaceGeoJOGL parent) {
		this.intFrame = parent;
		this.controller = (GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		vList = new LinkedList<Vertex>();
	}

	/**
	 * The execute method.<br>
	 */
	public void execute() {
		EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
		opKV.removeVertex(dataStructure.getPlanarSubdivision(), dataStructure.getVerticesList().getLast().getId());
		makeHole();
		vList = new LinkedList<Vertex>();
		da.setClickedCommand(new MakePolygonalHoleMouseCommand(intFrame));
	}

	/**
	 * Makes the polygonal hole.
	 */
	private void makeHole() {
		// kills the internal face and creates the hole on the original face
		EulerOperatorKFMH opKFME = new EulerOperatorKFMH(dataStructure);
		opKFME.makeHoleByVertices(faceOriginal, vList);
		
		if (opKFME.getMessage() == null) {
			controller.setDataStructure(dataStructure);
			controller.getEdgesComposer().setDataStructure(dataStructure);
			controller.getVertexComposer().setDataStructure(dataStructure);
			controller.getEdgesComposer().compose();
			controller.getVertexComposer().compose();
			da.recompose();
		} else {
			//JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
		}
		
		controller.deSelectAll();
		
	}
	
	/** The undo method. */
	public void undo() {
		
	}

	/** The redo method. */
	public void redo() {
		
	}
	
}
