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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to make circular holes using the mouse.
 * @author Vilela, Carlos Henrique Belem
 * @since 30 jan 2009
 */
public class MakeCircularHoleMouseCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private ResourceBundle				bundle;
	private IPoint3d 					point;
	private Vertex						vertex;
	private Vertex						center;
	private double 						ray;
	private Face						faceOriginal;
	private PreviewCircleCommand		pc; 
	private int							clicks = 0;
	private LinkedList<IPoint3d> 		pList = new LinkedList<IPoint3d>();

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public MakeCircularHoleMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMCHMsg1"));
	}

	/**
	 * The execute method.<br>
	 * It adds points using the mouse to enter its coords.
	 */
	public void execute() {
		clicks++;

		countClicks();

		if ((center != null) && (vertex != null) && (ray != 0)) {
			makeCircularHole();
		}
	}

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
	
	/**
	 * Decides what to do, depending on the number of clicks.
	 */
	private void countClicks() {

		if (clicks == 1) {
			controller.deSelectAll();
			da.recompose();
			da.display();
			point = da.getWorldPoint();
			controller.select(point);
			if (!controller.getSelectedFacesList().isEmpty()) {
				faceOriginal = dataStructure.getFace(controller.getSelectedFacesList().get(0).getId());	
			} else {
				JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdMRHMsg4"), "Ooops...", 2);
				controller.deSelectAll();
				clicks = 0;
				da.setClickedCommand(new MakeCircularHoleMouseCommand(intFrame));
			}
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMCHMsg2"));
		}
		
		if (clicks == 2) {
			da.recompose();
			da.display();
			getVertex();
			
			center = dataStructure.getVertex(point);
			center.setCtrlVertex(true);
			
			if (this.hasOnlyStraightEdges(faceOriginal)) {
				if (dataStructure.isVertexOnFace(center, faceOriginal)) {
					pc = new PreviewCircleCommand(intFrame);
					pc.setCenterPoint(center.getCoords());
					da.setMovedCommand(pc);
				} else {
					clicks--;
					EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
					opKV.removeVertex(dataStructure.getPlanarSubdivision(), dataStructure.getVerticesList().getLast().getId());
					center = null;
				}
			} else {
				pc = new PreviewCircleCommand(intFrame);
				pc.setCenterPoint(center.getCoords());
				da.setMovedCommand(pc);
			}
		}
		
		if (clicks == 3) {
			int control = 0;
			
			da.recompose();
			da.display();
			getVertex();
			
			vertex = dataStructure.getVertex(point);
			vertex.setCtrlVertex(false);
			
			for (int i = 0; i < pc.getAuxiliarPoints().length; i++) {
				Vertex v = new Vertex("", pc.getAuxiliarPoints()[i]);
				if (dataStructure.isVertexOnFace(v, faceOriginal)) {
					control++;
				}
			}
			
			if (this.hasOnlyStraightEdges(faceOriginal)) {
				if (dataStructure.isVertexOnFace(vertex, faceOriginal) && control == pc.getAuxiliarPoints().length) {
					ray = (center.getCoords()).distance(vertex.getCoords());
					da.setMovedCommand(null);
					da.setShape(null);
					da.setClickedCommand(new MakeCircularHoleMouseCommand(intFrame));
					((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMCHMsg1") + bundle.getString("cmdOR"));
					((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
				} else {
					clicks--;
					EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
					opKV.removeVertex(dataStructure.getPlanarSubdivision(), dataStructure.getVerticesList().getLast().getId());
					vertex = null;
					ray = 0;
				}
			} else {
				ray = (center.getCoords()).distance(vertex.getCoords());
				da.setMovedCommand(null);
				da.setShape(null);
				da.setClickedCommand(new MakeCircularHoleMouseCommand(intFrame));
				((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMCHMsg1") + bundle.getString("cmdOR"));
				((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
			}
		}
	}
	
	/**
	 * Makes a circular hole using the two selected vertices.
	 */
	private void makeCircularHole() {
		// creates the circular edge
		for (double a = 0; a < 2 * Math.PI; a += 2 * Math.PI / 100) {
			double x = ray * Math.cos(a) + center.getCoords().getX();
			double y = ray * Math.sin(a) + center.getCoords().getY();
			
			IPoint3d point = new IPoint3d();
			point.setX(x);
			point.setY(y);
			point.setZ(center.getCoords().getZ());
			
			pList.add(point);	
		}
		
		Circle curve = new Circle(center.getCoords(), vertex.getCoords());
		Vertex v = dataStructure.getVertex(vertex.getCoords());
		EulerOperatorME opME = new EulerOperatorME(dataStructure);
		opME.addEdge(v, v, curve);
		Edge edge = dataStructure.getEdgesList().getLast();
		
		// kills the internal face and creates the hole on the original face
		EulerOperatorKFMH opKFME = new EulerOperatorKFMH(dataStructure);
		opKFME.makeCircularHole(faceOriginal, edge);
		
		if (opKFME.getMessage() == null) {
			controller.setDataStructure(dataStructure);
			da.recompose();
			da.display();
		} else {
			//JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
		}
		
		clicks = 0;
		controller.deSelectAll();
	}
	
	/**
	 * Verifies if the face contains only straight edges.
	 */
	public boolean hasOnlyStraightEdges(Face f) {
		boolean control = true;
		
		LinkedList<Edge> eList = new LinkedList<Edge>();
		
		for (int i = 0; i < f.getLoopList().size(); i++) {
			Loop loop = f.getLoopList().get(i);
			for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
				eList.add(loop.getHalfEdgeList().get(j).getEdge());
			}
		}
		
		for (int i = 0; i < eList.size(); i++) {
			if (eList.get(i).getShapeCurve() != null) {
				control = false;
			}
		}
		
		return control;
	}
	
	/** The undo method. */
	public void undo() {
		
	}

	/** The redo method. */
	public void redo() {
		
	}
	
}
