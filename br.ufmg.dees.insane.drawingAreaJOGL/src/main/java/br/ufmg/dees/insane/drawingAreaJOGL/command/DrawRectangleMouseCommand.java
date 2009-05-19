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

import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add rectangles using the mouse.
 * @author Vilela, Carlos Henrique Belem
 * @since 16 jan 2009
 */
public class DrawRectangleMouseCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private ResourceBundle				bundle;
	private IPoint3d 					point;
	private Vertex						v1;
	private Vertex						v2;
	private int							clicks = 0;

// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawRectangleMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		controller.deSelectAll();
		((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDRMsg1"));
	}

// *************************************************************************************************************************************

	/**
	 * The execute method.<br>
	 * It adds points using the mouse to enter its coords.
	 */
	public void execute() {
		clicks++;

		countClicks();

		if ((v1 != null) && (v2 != null)) {
			makeRectangle();
		}
		
		controller.deSelectAll();
	}

// *************************************************************************************************************************************

	/**
	 * Gets a point of the view and verify if it's a vertex.
	 * If it's not, makes a new vertex with the points coordinates.
	 */
	private void getVertex() {
		point = da.getWorldPoint();
		controller.select(point);
		
		if (!controller.getSelectedVerticesList().isEmpty()) {
			
			point = controller.getSelectedVerticesList().get(0).getCoords();
			
		} else {
			
			if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
				EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
				opMVFS.addVertex(point);
				
				//if Z is locked, get its value;
				if (((IViewJOGL) controller.getView()).getViewStateJOGL().isZLocked()) {
						dataStructure.getVerticesList().getLast().getCoords().setZ(((IViewJOGL) controller.getView()).getViewStateJOGL().getZ());
				}
				controller.setDataStructure(dataStructure);
				da.recompose();
				da.display();
			} else {
				if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
					if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
						dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
					}	
				}
			
				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
				opMV.addVertex(point);
				
				//if Z is locked, get its value;
				if (((IViewJOGL) controller.getView()).getViewStateJOGL().isZLocked()) {
						dataStructure.getVerticesList().getLast().getCoords().setZ(((IViewJOGL) controller.getView()).getViewStateJOGL().getZ());
				}
				if (opMV.getMessage() == null) {
					controller.setDataStructure(dataStructure);
					da.recompose();
					da.display();
				} else {
					//JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
				}
			}
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Decides what to do, depending on the number of clicks.
	 */
	private void countClicks() {

		if (clicks == 1) {
			da.recompose();
			da.display();
			getVertex();
			dataStructure.getVertex(point).setCtrlVertex(false);
			v1 = dataStructure.getVertex(point);
			PreviewRectangleCommand pr = new PreviewRectangleCommand(intFrame);
			pr.setInitialPoint(point);
			da.setMovedCommand(pr);
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDRMsg2"));
		}
		
		if (clicks == 2) {
			da.recompose();
			da.display();
			getVertex();
			dataStructure.getVertex(point).setCtrlVertex(false);
			v2 = dataStructure.getVertex(point);
			da.setMovedCommand(null);
			da.setShape(null);
			da.setClickedCommand(new DrawRectangleMouseCommand(intFrame));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDRMsg1") + bundle.getString("cmdOR"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Makes a rectangle using the two selected vertices.
	 */
	private void makeRectangle() {
		// creates the vertices of the rectangle
		LinkedList<Vertex> vList = new LinkedList<Vertex>();
		EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
		
		vList.add(dataStructure.getVertex(v1.getCoords()));
		
		IPoint3d p1 = new IPoint3d(v2.getCoords().getX(), v1.getCoords().getY(), v1.getCoords().getZ()); 
		opMV.addVertex(p1);
		vList.add(dataStructure.getVerticesList().getLast());
		
		vList.add(dataStructure.getVertex(v2.getCoords()));
		
		IPoint3d p2 = new IPoint3d(v1.getCoords().getX(), v2.getCoords().getY(), v1.getCoords().getZ()); 
		opMV.addVertex(p2);
		vList.add(dataStructure.getVerticesList().getLast());
		
		// creates the edges and the rectangular face
		EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
		opMF.addFaceByVertices(vList);
		
		// removes the face (in order to create only the edges and vertices)
		EulerOperatorKF opKF = new EulerOperatorKF(dataStructure);
		opKF.removeFace(dataStructure.getPlanarSubdivision(), dataStructure.getFacesList().getLast().getId());
		dataStructure.getPlanarSubdivision().setMaxNumOfEdges(dataStructure.getPlanarSubdivision().getMaxNumOfFaces() - 1);
		
		if (opMF.getMessage() == null) {
			controller.setDataStructure(dataStructure);
			da.recompose();
			da.display();
		} else {
			//JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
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
