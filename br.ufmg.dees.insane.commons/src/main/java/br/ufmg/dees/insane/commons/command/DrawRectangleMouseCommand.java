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
package br.ufmg.dees.insane.commons.command;

import java.util.LinkedList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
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

	/**
	 * Default constructor.
	 * @param parent The InternalInterface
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

	/**
	 * The execute method.
	 */
	public void execute() {
		clicks++;

		countClicks();

		if ((v1 != null) && (v2 != null)) {
			makeRectangle();
		}

		controller.deSelectAll();
	}

	/**
	 * Gets a point of the view and verify if it's a vertex.
	 * If it's not, it makes a new vertex with the point's coordinates.
	 */
	private void getVertex() {
		point = da.getWorldPoint();
		//if Z is locked, get its value;
		if (((IViewJOGL) controller.getView()).getViewStateJOGL().isZLocked()) {
			point.setZ(((IViewJOGL) controller.getView()).getViewStateJOGL().getZ());
		}
		controller.select(point);

		if (!controller.getSelectedVerticesList().isEmpty()) {

			boolean aux = false;
			for (int i = 0; i < controller.getSelectedVerticesList().size(); i++) {
				if(!controller.getSelectedVerticesList().get(i).isCtrlVertex()){
					if(clicks == 1) {
						v1 = controller.getSelectedVerticesList().get(i);
						aux = true;
					} else if(clicks == 2) {
						v2 = controller.getSelectedVerticesList().get(i);
						aux = true;
					}
				}
			}

			if (!aux) {
				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
				opMV.addVertex(point);

				if(clicks == 1) {
					v1 = dataStructure.getVerticesList().getLast();
				} else if(clicks == 2) {
					v2 = dataStructure.getVerticesList().getLast();
				}
			}

		} else {

			if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
				EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
				opMVFS.addVertex(point);

				if(clicks == 1) {
					v1 = dataStructure.getVerticesList().getLast();
				} else {
					v2 = dataStructure.getVerticesList().getLast();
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
				if(clicks == 1) {
					v1 = dataStructure.getVerticesList().getLast();
				} else {
					v2 = dataStructure.getVerticesList().getLast();
				}

				controller.setDataStructure(dataStructure);
				da.recompose();
				da.display();
			}
		}
	}

	/**
	 * Decides what to do, depending on the number of clicks.
	 */
	private void countClicks() {

		if (clicks == 1) {
			controller.deSelectAll();
			getVertex();
			v1.setCtrlVertex(false);
			v1.setNotMovable(false);
			PreviewRectangleCommand pr = new PreviewRectangleCommand(intFrame);
			pr.setInitialPoint(point);
			da.setMovedCommand(pr);
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDRMsg2"));
		}

		if (clicks == 2) {
			getVertex();
			v2.setCtrlVertex(false);
			v2.setNotMovable(false);
			da.setMovedCommand(null);
			da.setShape(null);
			da.setClickedCommand(new DrawRectangleMouseCommand(intFrame));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDRMsg1") + bundle.getString("cmdOR"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
		}

	}

	/**
	 * Makes a rectangle using the two selected vertices.
	 */
	private void makeRectangle() {
		// creates the vertices of the rectangle
		LinkedList<Vertex> vList = new LinkedList<Vertex>();
		EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);

		vList.add(v1);

		IPoint3d p1 = new IPoint3d(v2.getCoords().getX(), v1.getCoords().getY(), v1.getCoords().getZ()); 
		if (dataStructure.verifyVertex(p1)) {
			opMV.addVertex(p1);
			vList.add(dataStructure.getVerticesList().getLast());
		} else {
			Vertex vP1 = getVertex(p1);
			if (vP1 == null) {
				opMV.addVertex(p1);
				vList.add(dataStructure.getVerticesList().getLast());
			} else {
				vList.add(vP1);
			}
		}

		vList.add(v2);

		IPoint3d p2 = new IPoint3d(v1.getCoords().getX(), v2.getCoords().getY(), v2.getCoords().getZ()); 
		if (dataStructure.verifyVertex(p2)) {
			opMV.addVertex(p2);
			vList.add(dataStructure.getVerticesList().getLast());
		} else {
			Vertex vP2 = getVertex(p2);
			if (vP2 == null) {
				opMV.addVertex(p2);
				vList.add(dataStructure.getVerticesList().getLast());
			} else {
				vList.add(vP2);
			}
		}

		EulerOperatorME opME = new EulerOperatorME(dataStructure);
		opME.addEdge(vList.get(0), vList.get(1));
		opME.addEdge(vList.get(1), vList.get(2));
		opME.addEdge(vList.get(2), vList.get(3));
		opME.addEdge(vList.get(3), vList.get(0));
		v1 = new Vertex();
		v1 = new Vertex();
		clicks = 0;
		point = new IPoint3d(); 
	}

	/**
	 * Returns the vertex. If there is only control vertex, null is returned. 
	 * @param p3dn the vertex coordinates
	 * @param v2 the vertex 2 
	 */
	public Vertex getVertex(IPoint3d p3dn) {
		double tolerance = 0.0000001;
		ListIterator<Vertex> itr = dataStructure.getVerticesList().listIterator();
		while (itr.hasNext()) {
			Vertex v = itr.next();
			IPoint3d p3de = v.getCoords();
			if ((p3de.getX() == p3dn.getX()) && (p3de.getY() == p3dn.getY()) && (p3de.getZ() == p3dn.getZ())) {
				if (!v.isCtrlVertex()) {
					return v;
				}
			}
			if (Math.abs(p3de.getX() - p3dn.getX()) <= tolerance && Math.abs(p3de.getY() - p3dn.getY()) <= tolerance && Math.abs(p3de.getZ() - p3dn.getZ()) <= tolerance) {
				if (!v.isCtrlVertex()) {
					return v;
				}
			}
		}
		return null;
	}

	/** The undo method. */
	public void undo() {

	}

	/** The redo method. */
	public void redo() {

	}

}
