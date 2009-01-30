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

import java.util.ArrayList;
import java.util.LinkedList;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKFMH;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to make polygonal holes using the mouse.
 * @author Vilela, Carlos Henrique Belém
 * @since 30 jan 2009
 */
public class MakePolygonalHoleMouseCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;
	private GeoJOGLPrepController		controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private IPoint3d 					point;
	private Vertex 						start;
	private Vertex	 					end;
	private Face						faceOriginal;
	private Face						faceHole;
	private int							clicks = 0;
	private ArrayList<Edge> 			eList = new ArrayList<Edge>();
	private LinkedList<Vertex>			vList;

// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public MakePolygonalHoleMouseCommand(InternalInterfaceGeoJOGL parent) {
		this.intFrame = parent;
		this.controller = (GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		vList = new LinkedList<Vertex>();
	}

// *************************************************************************************************************************************

	/**
	 * The execute method.<br>
	 * It adds points using the mouse to enter its coords.
	 */
	public void execute() {
		clicks++;

		countClicks();
		
	}

// *************************************************************************************************************************************

	/**
	 * Gets a point of the view and verify if it's a vertex.
	 * If it's not, makes a new vertex with the points coordinates.
	 */
	private void getVertex() {
		point = da.getWorldPoint();
		controller.getVertexComposer().select(da.getViewPoint(point));
		
		if (!controller.getSelectedVerticesList().isEmpty()) {
			
			point = controller.getSelectedVerticesList().get(0).getCoords();
			
		} else {
			
			if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
				EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
				opMVFS.addVertex(point);
				controller.setDataStructure(dataStructure);
				controller.getVertexComposer().setDataStructure(dataStructure);
				controller.getVertexComposer().compose();
				da.recompose();
			} else {
				if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
					if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
						dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
					}	
				}
			
				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
				opMV.addVertex(point);
				if (opMV.getMessage() == null) {
					controller.setDataStructure(dataStructure);
					controller.getVertexComposer().compose();
					da.recompose();	
				} else {
					//JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
				}
			}
		}
		
//		if (clicks >= 4) {
//			makeEdges();	
//		}
		
		if (clicks == 12) {
			EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
			opKV.removeVertex(dataStructure.getPlanarSubdivision(), dataStructure.getVerticesList().getLast().getId());
			makeHole();
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Decides what to do, depending on the number of clicks.
	 */
	private void countClicks() {

		if (clicks % 2 == 0) {
			if (clicks == 2) {
				controller.deSelectAll();
				da.repaint();
				point = da.getWorldPoint();
				controller.getFacesComposer().select(da.getViewPoint(point));
				if (!controller.getSelectedFacesList().isEmpty()) {
					faceOriginal = dataStructure.getFace(controller.getSelectedFacesList().get(0).getId());	
				} else {
					JOptionPane.showMessageDialog(intFrame, "Select a face!", "Ooops...", 2);
					controller.deSelectAll();
					clicks = 0;
					da.setClickedCommand(new MakePolygonalHoleMouseCommand(intFrame));
				}				
			} else {
				da.repaint();
				getVertex();
				vList.add(dataStructure.getVertex(point));
				dataStructure.getVertex(point).setCtrlVertex(false);
			}
		}
		
//		if (clicks == 4) {
//			da.repaint();
//			getVertex();
//			vList.add(dataStructure.getVertex(point));
//			dataStructure.getVertex(point).setCtrlVertex(false);
//			start = dataStructure.getVertex(point);
//			PreviewMultilineCommand pl = new PreviewMultilineCommand(intFrame);
//			pl.setInitialPoint(start.getCoords());
//			da.setMovedCommand(pl);
//			da.setRepainting(true);
//		}
		
//		if (clicks > 4) {
//			da.repaint();
//			getVertex();
//			vList.add(dataStructure.getVertex(point));
//			dataStructure.getVertex(point).setCtrlVertex(false);
//			start = dataStructure.getVertex(dataStructure.getVerticesList().getLast().getCoords());
//			end = dataStructure.getVertex(point);
//			PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
//			pl.setInitialPoint(start.getCoords());
//			da.setMovedCommand(pl);
//			da.setRepainting(true);
//		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Makes lines connecting the vertices.
	 */
	private void makeEdges() {
		Vertex v1 = start;
		Vertex v2 = end;

		if ((v1 != v2) & (v1 != null) & (v2 != null)) {
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(v1, v2);
			
			Edge edge = dataStructure.getEdgesList().getLast();
			eList.add(edge);
			
			if (opME.getMessage() == null) {
				controller.setDataStructure(dataStructure);
				controller.getEdgesComposer().setDataStructure(dataStructure);
				controller.getVertexComposer().setDataStructure(dataStructure);
				controller.getEdgesComposer().compose();
				controller.getVertexComposer().compose();
				da.recompose();
			} else {
				//JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
			}
		}
	}
	
// *************************************************************************************************************************************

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
		
		clicks = 0;
		controller.deSelectAll();
		vList = new LinkedList<Vertex>();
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
