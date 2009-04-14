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
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * A command to move objects.
 * @author Vilela, Carlos Henrique Belem
 * @since 17 fev 2009
 */
public class MoveObjectsSelectedCommand implements Command {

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
	private double 						deltaX;
	private double 						deltaY;
	private double 						deltaZ;

// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public MoveObjectsSelectedCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.verticesList = controller.getSelectedVerticesList();
		this.edgesList = controller.getSelectedEdgesList();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdMOMsg1"));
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
		
		if (clicks == 2) {
			controller.deSelectAll();
			point = da.getWorldPoint();
			select(point);
			da.repaint();
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdMOMsg2"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		}
		
		if (clicks == 4) {
			basePoint = da.getWorldPoint();
			da.repaint();
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdMOMsg3"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		}
		
		if (clicks == 6) {
			finalPoint = da.getWorldPoint();
			move();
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
			da.setClickedCommand(new MoveObjectsSelectedCommand(intFrame));
		}
	}
	
	/**
	 * Moves the selected object(s).
	 */
	private void move() {
		deltaX = finalPoint.getX() - basePoint.getX();
		deltaY = finalPoint.getY() - basePoint.getY();
		deltaZ = finalPoint.getZ() - basePoint.getZ();
		
		for (int i = 0; i < edgesList.size(); i++) {
			moveEdge(edgesList.get(i));
		}
		for (int i = 0; i < verticesList.size(); i++) {
			moveVertex(verticesList.get(i));
		}
	}
	
	/**
	 * This method moves the selected vertex.
	 * @param v the vertex to move
	 * @return the vertex moved
	 */
	private Vertex moveVertex(Vertex v) {
		IPoint3d coord = v.getCoords();
		
		double x = coord.getX() + deltaX;
		double y = coord.getY() + deltaY;
		double z = coord.getZ() + deltaZ;
		
		IPoint3d coords = new IPoint3d(x, y, z);
		
		v.setCoords(coords);
		
		return v;
	}
	
	/**
	 * This method moves the selected edge.
	 * @param e the edge to move
	 */
	private void moveEdge(Edge e) {
		Curve curve = e.getShapeCurve();
		
		if (curve instanceof Circle) {
			// move the center point
			Vertex center = this.moveVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			verticesList.remove((Vertex) center);
			((Circle) e.getShapeCurve()).setCenter(center.getCoords());
			// move the start point
			Vertex start = this.moveVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			verticesList.remove((Vertex) start);
			((Circle) e.getShapeCurve()).setPStart(start.getCoords());
			// redo the circle
			((Circle) e.getShapeCurve()).makeAuxiliarPoints();
		} else if (curve instanceof Arc) {
			// move the center point
			Vertex center = this.moveVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			verticesList.remove((Vertex) center);
			((Arc) e.getShapeCurve()).setCenter(center.getCoords());
			// move the start point
			Vertex start = this.moveVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			verticesList.remove((Vertex) start);
			((Arc) e.getShapeCurve()).setStart(start.getCoords());
			// move the end point
			Vertex end = this.moveVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			verticesList.remove((Vertex) end);
			((Arc) e.getShapeCurve()).setEnd(end.getCoords());
			// redo the arc
			((Arc) e.getShapeCurve()).makeAuxiliarPoints();
		} else if (curve instanceof QuadraticCurve) {
			// move the control point
			Vertex control = this.moveVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			verticesList.remove((Vertex) control);
			((QuadraticCurve) e.getShapeCurve()).setCtrl((control.getCoords()));
			// move the start point
			Vertex start = this.moveVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			verticesList.remove((Vertex) start);
			((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
			// move the end point
			Vertex end = this.moveVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			verticesList.remove((Vertex) end);
			((QuadraticCurve) e.getShapeCurve()).setPEnd(end.getCoords());
			// redo the quadratic curve
			((QuadraticCurve) e.getShapeCurve()).discrete();
		} else if (curve instanceof CubicCurve) {
			// move the control point 1
			Vertex control = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			verticesList.remove((Vertex) control);
			((CubicCurve) e.getShapeCurve()).setCtrl1(control.getCoords());
			// move the control point 2
			Vertex control2 = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			verticesList.remove((Vertex) control2);
			((CubicCurve) e.getShapeCurve()).setCtrl2(control2.getCoords());
			// move the start point
			Vertex start = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			verticesList.remove((Vertex) start);
			((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
			// move the end point
			Vertex end = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
			verticesList.remove((Vertex) end);
			((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
			// redo the cubic curve
			((CubicCurve) e.getShapeCurve()).discrete();
		}
	}
	
	/** The undo method. */
	public void undo() {
		
	}

	/** The redo method. */
	public void redo() {
		
	}
	
}
