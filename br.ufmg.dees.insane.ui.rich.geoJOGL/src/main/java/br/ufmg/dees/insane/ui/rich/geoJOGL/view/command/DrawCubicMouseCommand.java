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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add cubic edges using the mouse.
 * @author Vilela, Carlos Henrique Belém
 * @since 18 dez 2008
 */
public class DrawCubicMouseCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;
//	private GeoJOGLController			controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private IPoint3d 					point;
	private Vertex						start;
	private Vertex						control1;
	private Vertex						control2;
	private Vertex						end;
	private int							clicks = 0;
	
// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawCubicMouseCommand(InternalInterfaceGeoJOGL parent) {
		this.intFrame = parent;
//		this.controller = (GeoJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
	}

// *************************************************************************************************************************************

	/**
	 * The execute method.<br>
	 * It adds points using the mouse to enter its coords.
	 */
	public void execute() {
		clicks++;

		da.repaint();
		getVertex();	
		countClicks();

		if ((start != null) && (control1 != null) && (control2 != null) && (end != null)) {
			makeQuadEdge();
		} else {
			
		}
		
	}

// *************************************************************************************************************************************

	/**
	 * Gets a point of the view and verify if it's a vertex.
	 * If it's not, makes a new vertex with the points coordinates.
	 */
	private void getVertex() {
		point = da.getWorldPoint();
		
		if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
			EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
			opMVFS.addVertex(point);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
		} else {
			if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
				if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
					dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
				}	
			}
			
			EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
			opMV.addVertex(point);
			if (opMV.getMessage() == null) {
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
			} else {
				//JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
			}
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Decides what to do, depending on the number of clicks.
	 */
	private void countClicks() {

		if (clicks == 2) {
			start = dataStructure.getVertex(point);
    		PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
			pl.setInitialPoint(start.getCoords());
			da.setMovedCommand(pl);
			da.setRepainting(true);
		}
		
		if (clicks == 4) {
			control1 = dataStructure.getVertex(point);
			PreviewQuadCommand pq = new PreviewQuadCommand(intFrame);
			pq.setStartPoint(start.getCoords());
			pq.setControlPoint(control1.getCoords());
			pq.setEndPoint(point);
			da.setMovedCommand(pq);
		}
		
		if (clicks == 6) {
			control2 = dataStructure.getVertex(point);
			PreviewCubicCommand pc = new PreviewCubicCommand(intFrame);
			pc.setStartPoint(start.getCoords());
			pc.setControl1Point(control1.getCoords());
			pc.setControl2Point(control2.getCoords());
			pc.setEndPoint(point);
			da.setMovedCommand(pc);
		} 
		
		if (clicks == 8) {
			end = dataStructure.getVertex(point);
			da.setMovedCommand(null);
			da.setRepainting(false);
			da.setShape(null);
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Makes a cubic edge.
	 */
	private void makeQuadEdge() {
		
		CubicCurve curve = new CubicCurve(start.getCoords(), control1.getCoords(), control2.getCoords(), end.getCoords());

		EulerOperatorME opME = new EulerOperatorME(dataStructure);
		opME.addEdge(start, end, curve);
		
		if (opME.getMessage() == null) {
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
		} else {
			JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
		}
		
		clicks = 0;
		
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
