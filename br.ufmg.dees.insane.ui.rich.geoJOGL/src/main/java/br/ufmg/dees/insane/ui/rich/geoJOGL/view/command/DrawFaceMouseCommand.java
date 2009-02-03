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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;

/**
 * A command to draw regions/faces selecting the edges/vertices via mouse.
 * @author Vilela, Carlos Henrique Belém
 * @since 03 fev 2009
 */
public class DrawFaceMouseCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;
	private GeoJOGLPrepController		controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private LinkedList<Vertex>			verticesList;
	private ArrayList<Vertex>			vList;
	private ArrayList<Edge>				edgesList;
	private boolean 					closedPolygon = false;
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawFaceMouseCommand(InternalInterfaceGeoJOGL parent) {
		this.intFrame = parent;
		this.controller = (GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		JOptionPane.showMessageDialog(intFrame, "If you want to create the region using vertices, attention:\n\n"
				+ "The vertices must be selected in the correct order! (cw or ccw)\n\n"
				+ "(the new polygon created uses only straight lines)", "Attention!", 2);
		// CONTIUE? YES/NO
		this.execute();
	}

	/**
	 * The execute method.<br>
	 */
	public void execute() {
		vList = controller.getSelectedVerticesList();
		verticesList = new LinkedList<Vertex>();
		verticesList.addAll(vList);
		edgesList = controller.getSelectedEdgesList();
		if ((verticesList.size() != 0) && (edgesList.size() == 0)) {
			createByVertices();
		} else if ((verticesList.size() == 0) && (edgesList.size() != 0)) {
			defineShape();
		} else {
			JOptionPane.showMessageDialog(intFrame, "Error!!!", "Error!", 0);
		}
		controller.deSelectAll();
	}

	/**
	 * Defines the shape of the face.
	 */
	private void defineShape() {
		
		boolean control = false;
		
		if (edgesList.size() == 1) {
			Curve shapeCurve = edgesList.get(0).getShapeCurve();
			if (shapeCurve instanceof Circle) {
				createCircle(edgesList.get(0));
			} else {
				JOptionPane.showMessageDialog(intFrame, "You must select a closed polygon to compose a face!", "Ooops...", 1);
			}
		} else {
			this.closedPolygon = dataStructure.putEdgesInOrder(edgesList);
			control = true;
		}
		
		if (control) {
			create(edgesList);
		}
		
	}
	
	/**
	 * Creates the face using the list of vertices. 
	 */
	private void createByVertices() {
		if (verticesList.size() > 2) {
		
			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
			opMF.addFaceByVertices(verticesList);
			
			if (opMF.getMessage() == null) {
				controller.setDataStructure(dataStructure);
				controller.getFacesComposer().setDataStructure(dataStructure);
				controller.getEdgesComposer().setDataStructure(dataStructure);
				controller.getVertexComposer().setDataStructure(dataStructure);
				controller.getFacesComposer().compose();
				controller.getEdgesComposer().compose();
				controller.getVertexComposer().compose();
				da.recompose();	
			} else {
				JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
			}
			
		} else {
			JOptionPane.showMessageDialog(intFrame, "You must select at least 3 vertices to compose a face!", "Ooops...", 1);
		}
	}
	
	/**
	 * Creates a circular face.
	 * @param edge the circular edge
	 */
	private void createCircle(Edge edge) {
		EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
		opMF.addCircularFace(edge);
		
		if (opMF.getMessage() == null) {
			controller.setDataStructure(dataStructure);
			controller.getFacesComposer().setDataStructure(dataStructure);
			controller.getEdgesComposer().setDataStructure(dataStructure);
			controller.getVertexComposer().setDataStructure(dataStructure);
			controller.getFacesComposer().compose();
			controller.getEdgesComposer().compose();
			controller.getVertexComposer().compose();
			da.recompose();	
		} else {
			JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
		}
	}
	
	/**
	 * Creates a non-circular face.
	 * @param eList the list of edges
	 */
	private void create(ArrayList<Edge> eList) {
		if (closedPolygon) {
			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
			heList = dataStructure.getHalfEdgesToFace(eList);
			
			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
			opMF.addFace(heList);

			if (opMF.getMessage() == null) {
				controller.setDataStructure(dataStructure);
				controller.getFacesComposer().setDataStructure(dataStructure);
				controller.getEdgesComposer().setDataStructure(dataStructure);
				controller.getVertexComposer().setDataStructure(dataStructure);
				controller.getFacesComposer().compose();
				controller.getEdgesComposer().compose();
				controller.getVertexComposer().compose();
				da.recompose();	
			} else {
				JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
			}
		} else {
			JOptionPane.showMessageDialog(intFrame, "You must select a closed polygon to create a face!", "Ooops...", 1);
		}
	}
	
	/** The undo method. */
	public void undo() {
		
	}

	/** The redo method. */
	public void redo() {
		
	}
	
}
