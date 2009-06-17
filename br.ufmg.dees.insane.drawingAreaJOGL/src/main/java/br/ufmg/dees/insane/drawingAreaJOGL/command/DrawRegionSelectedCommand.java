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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;

/**
 * A command to draw regions/faces selecting the edges/vertices via mouse.
 * @author Vilela, Carlos Henrique Belem
 * @since 03 fev 2009
 */
public class DrawRegionSelectedCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private ResourceBundle				bundle;
	private LinkedList<Vertex>			verticesList;
	private ArrayList<Vertex>			vList;
	private ArrayList<Edge>				edgesList;
	private boolean 					closedPolygon = false;
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterface
	 */
	public DrawRegionSelectedCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		this.execute();
	}

	/**
	 * The execute method.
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
			JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdDReMsg1"), bundle.getString("cmdDReMsg5"), 0);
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
				JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdDReMsg2"), "Ooops...", 1);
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
		
			if (dataStructure.verifyFaceV(verticesList)) {
				EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
				opMF.addFaceByVertices(verticesList);
				controller.setDataStructure(dataStructure);
				da.recompose();
				da.display();
			} else {
				//JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
			}
			
		} else {
			JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdDReMsg3"), "Ooops...", 1);
		}
	}
	
	/**
	 * Creates a circular face.
	 * @param edge the circular edge
	 */
	private void createCircle(Edge edge) {
		if (dataStructure.verifyFaceE(edge)) {
			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
			opMF.addCircularFace(edge);
			controller.setDataStructure(dataStructure);
			da.recompose();
			da.display();
		} else {
			//JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
		}
	}
	
	/**
	 * Creates a non-circular face.
	 * @param eList the list of edges
	 */
	private void create(ArrayList<Edge> eList) {
		if (closedPolygon) {
			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
			
			if ((dataStructure.areVerticesAligned(eList))) {
				heList = dataStructure.get2HalfEdges(eList);
			} else {
				heList = dataStructure.getHalfEdgesToFace(eList);
			}
						
			if (dataStructure.verifyFaceHE(heList)) {
				EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
				opMF.addFace(heList);
				controller.setDataStructure(dataStructure);
				da.recompose();
				da.display();
			} else {
				//JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
			}
		} else {
			JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdDReMsg2"), "Ooops...", 1);
		}
	}
	
	/** The undo method. */
	public void undo() {
		
	}

	/** The redo method. */
	public void redo() {
		
	}
	
}
