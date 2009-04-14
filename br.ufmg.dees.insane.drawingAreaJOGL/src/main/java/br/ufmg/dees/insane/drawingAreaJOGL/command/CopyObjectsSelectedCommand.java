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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * A command to copy objects.
 * @author Vilela, Carlos Henrique Belem
 * @since 17 fev 2009
 */
public class CopyObjectsSelectedCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private ResourceBundle				bundle;
	private IPoint3d 					point;
	private IPoint3d					basePoint;
	private IPoint3d					finalPoint;
	private int							clicks = 0;
	private ArrayList<Vertex>			verticesList;
	private ArrayList<Edge>				edgesList;
	private ArrayList<Face>				facesList;
	private double 						deltaX;
	private double 						deltaY;
	private double 						deltaZ;
	private Face						face;

// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public CopyObjectsSelectedCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.verticesList = controller.getSelectedVerticesList();
		this.edgesList = controller.getSelectedEdgesList();
		this.facesList = controller.getSelectedFacesList();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdCOMsg1"));
		((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
	}

	/**
	 * The execute method.
	 */
	public void execute() {
		clicks++;
		countClicks();
	}
	
	/**
	 * Decides what to do, depending on the number of clicks.
	 */
	private void countClicks() {

		if (clicks == 1) {
			controller.deSelectAll();
			point = da.getWorldPoint();
			select(point);
			da.repaint();
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdCOMsg2"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		}
		
		if (clicks == 2) {
			basePoint = da.getWorldPoint();
			da.repaint();
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdCOMsg3"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		}
		
		if (clicks == 3) {
			finalPoint = da.getWorldPoint();
			copy();
			controller.deSelectAll();
			da.repaint();
			clicks = 0;
			da.setClickedCommand(new MoveObjectsSelectedCommand(intFrame));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdRight"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		}
		
	}
	
	/**
	 * Selects the face and all the edges and vertices of the selected face.
	 * @param point the selection point
	 */
	private void select(IPoint3d point) {
		controller.select(da.getViewPoint(point));
		if (!controller.getSelectedFacesList().isEmpty()) {
			for (int i = 0; i < controller.getSelectedFacesList().size(); i++) {
				for (int j = 0; j < dataStructure.getVerticesFace(controller.getSelectedFacesList().get(i)).size(); j++) {
					controller.getComposer("VERTEX_COMPOSER").select(da.getViewPoint(dataStructure.getVerticesFace(controller.getSelectedFacesList().get(i)).get(j).getCoords()));
				}
				for (int j = 0; j < dataStructure.getEdges(controller.getSelectedFacesList().get(i)).size(); j++) {
					controller.getComposer("EDGES_COMPOSER").select(da.getViewPoint(dataStructure.getEdges(controller.getSelectedFacesList().get(i)).get(j).getVStart().getCoords()));
				}
			}
		} else {
			controller.deSelectAll();
			da.repaint();
			da.setClickedCommand(new CopyObjectsSelectedCommand(intFrame));
		}
	}
	
	/**
	 * Copies the selected object(s).
	 */
	private void copy() {
		deltaX = finalPoint.getX() - basePoint.getX();
		deltaY = finalPoint.getY() - basePoint.getY();
		deltaZ = finalPoint.getZ() - basePoint.getZ();
		
		for (int i = 0; i < facesList.size(); i++) {
			copyFace(facesList.get(i));
		}
		for (int i = 0; i < edgesList.size(); i++) {
			copyEdge(edgesList.get(i));
		}
		for (int i = 0; i < verticesList.size(); i++) {
			copyVertex(verticesList.get(i));
		}
	}	
	
	/**
	 * This method copies the selected vertex.
	 * @param v the vertex to copy
	 * @return the vertex copied
	 */
	private Vertex copyVertex(Vertex v) {
		IPoint3d p = v.getCoords();
		Vertex newV = new Vertex();
		
		double x = p.getX() + deltaX;
		double y = p.getY() + deltaY;
		double z = p.getZ() + deltaZ;
		
		IPoint3d coords = new IPoint3d(x, y, z);
		
		EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
		opMV.addVertex(coords);
		if (opMV.getMessage() == null) {
			newV = opMV.getVertex();
		} else {
			newV = dataStructure.getVertex(coords);
		}
		
		return newV;
	}
	
	/**
	 * This method copies the selected edge.
	 * @param e the edge to copy
	 * @return the copied edge
	 */
	private Edge copyEdge(Edge e) {
		Curve curve = e.getShapeCurve();
		Edge edge = new Edge();
		
		if (curve == null) {
			// copy the start point
			Vertex start = this.copyVertex(e.getVStart());
			this.verticesList.remove((Vertex) e.getVStart());
			// copy the end point
			Vertex end = this.copyVertex(e.getVEnd());
			this.verticesList.remove((Vertex) e.getVEnd());
			// make a new straight edge
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end);
			edge = opME.getEdge();
		} else if (curve instanceof Circle) {
			// copy the center point
			Vertex center = this.copyVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			if (dataStructure.getEdges(center).isEmpty()) {
				center.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			// copy the start point
			Vertex start = this.copyVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			this.verticesList.remove(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			// make a new circle
			Circle circle = new Circle(center.getCoords(), start.getCoords());
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, start, circle);
			edge = opME.getEdge();
		} else if (curve instanceof Arc) {
			// copy the center point
			Vertex center = this.copyVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			if (dataStructure.getEdges(center).isEmpty()) {
				center.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			// copy the start point
			Vertex start = this.copyVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			// copy the end point
			Vertex end = this.copyVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			// make a new arc
			IPoint3d aux = new IPoint3d(center.getCoords().getX() + 10, center.getCoords().getY(), center.getCoords().getZ());
			Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), aux);
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end, arc);
			edge = opME.getEdge();
		} else if (curve instanceof QuadraticCurve) {
			// copy the control point
			Vertex control = this.copyVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			if (dataStructure.getEdges(control).isEmpty()) {
				control.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			// copy the start point
			Vertex start = this.copyVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			// copy the end point
			Vertex end = this.copyVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			// make a new quadratic curve
			QuadraticCurve quad = new QuadraticCurve(start.getCoords(), control.getCoords(), end.getCoords());
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end, quad);
			edge = opME.getEdge();
		} else if (curve instanceof CubicCurve) {
			// copy the control point 1
			Vertex control1 = this.copyVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			if (dataStructure.getEdges(control1).isEmpty()) {
				control1.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			// copy the control point 2
			Vertex control2 = this.copyVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			if (dataStructure.getEdges(control2).isEmpty()) {
				control2.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			// copy the start point
			Vertex start = this.copyVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			// copy the end point
			Vertex end = this.copyVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
			// make a new quadratic curve
			CubicCurve cubic = new CubicCurve(start.getCoords(), control1.getCoords(), control2.getCoords(), end.getCoords());
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end, cubic);
			edge = opME.getEdge();
		}
		
		return edge;
		
	}
	
	/**
	 * This method copies the face.
	 * @param f the face to copy
	 */
	private void copyFace(Face f) {
		for (int i = 0; i < f.getLoopList().size(); i++) {
			boolean isCircle = false;
			Edge e = new Edge();
			ArrayList<Edge> copiedEdgesForFaceList = new ArrayList<Edge>();
			// coping the edges (and vertices) of the face
			if (f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) { // if it's a circle
				isCircle = true;
				e = this.copyEdge(f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());
				this.edgesList.remove((Edge) f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());
				
				Circle auxCurve = (Circle) e.getShapeCurve();
				int np = auxCurve.getAuxiliarPoints().length;
				for (int a = 0; a < (np - 1); a++) {
					IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
					IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
					Vertex v1 = new Vertex("", coord1);
					Vertex v2 = new Vertex("", coord2);
					Edge aux = new Edge(v1, v2);
					copiedEdgesForFaceList.add(aux);
				}
				IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
				IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
				Vertex v1 = new Vertex("", coord1);
				Vertex v2 = new Vertex("", coord2);
				Edge aux = new Edge(v1, v2);
				copiedEdgesForFaceList.add(aux);
			} else { // if it isn't a circle
				isCircle = false;
				LinkedList<Edge> edgesOfFaceList = new LinkedList<Edge>();
				for (int j = 0; j < f.getLoopList().get(i).getHalfEdgeList().size(); j++) {
					if (!edgesOfFaceList.contains((Edge) f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge())) {
						edgesOfFaceList.add(f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge());
					}
				}
				for (int j = 0; j < edgesOfFaceList.size(); j++) {
					e = this.copyEdge(edgesOfFaceList.get(j));
					copiedEdgesForFaceList.add(e);
					this.edgesList.remove((Edge) edgesOfFaceList.get(j));
				}
			}
			
			// composing the face
			LinkedList<HalfEdge> heList = dataStructure.getHalfEdgesToFace(copiedEdgesForFaceList);
			if (i == 0) { // if external loop, create new face
				EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
				opMF.addFace(heList);
				if (isCircle) {
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
					dataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);
				}
				face = dataStructure.getFacesList().getLast();
			} else { // if internal loop, add hole to the face
				Loop loop = new Loop();
				loop.setHalfEdgeList(heList);
				face.getLoopList().add(loop);
				if (isCircle) {
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
					dataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);
				}
			}
		}
	}
	
	/** The undo method. */
	public void undo() {
		
	}

	/** The redo method. */
	public void redo() {
		
	}
	
}
