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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add circles using the mouse.
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Debora Coelho
 * @since 18 dez 2008
 * @version 16 April 2009
 */
public class DrawFaceCirMouseCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private ResourceBundle				bundle;
	private IPoint3d 					point;
	private Vertex						vertex;
	private Vertex						center;
	private double 						ray;
	private int							clicks = 0;
	private LinkedList<IPoint3d> 		pList = new LinkedList<IPoint3d>();
	
// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawFaceCirMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		controller.deSelectAll();
		((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDFCMsg1"));
	}

// *************************************************************************************************************************************

	/**
	 * The execute method.<br>
	 * It adds points using the mouse to enter its coords.
	 */
	public void execute() {
		clicks++;

		countClicks();

		if ((center != null) && (vertex != null) && (ray != 0)) {
			makeCircularFace();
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
			controller.deSelectAll();
			da.recompose();
			da.display();
			getVertex();
			dataStructure.getVertex(point).setCtrlVertex(true);
			center = dataStructure.getVertex(point);
			PreviewCircleCommand pc = new PreviewCircleCommand(intFrame);
			pc.setCenterPoint(center.getCoords());
			da.setMovedCommand(pc);
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDFCMsg2"));
		}
		if (clicks == 2) {
			da.recompose();
			da.display();
			getVertex();
			dataStructure.getVertex(point).setCtrlVertex(false);
			dataStructure.getVertex(point).getCoords().setZ(center.getCoords().getZ());
			
			vertex = dataStructure.getVertex(point);
			
			ray = (center.getCoords()).distance(vertex.getCoords());
			da.setMovedCommand(null);
			da.setShape(null);
			da.setClickedCommand(new DrawFaceCirMouseCommand(intFrame));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDFCMsg1") + bundle.getString("cmdOR"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Makes a circular face.
	 */
	private void makeCircularFace() {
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
		System.out.println("drawFaceCirMouse vertex: x: " +  v.getCoords().getX() + " y: " + v.getCoords().getY() );
		
		Edge edge = dataStructure.getEdgesList().getLast();
		
		System.out.println("drawFaceCirMouse edge.getvStart:  x: " +  edge.getVStart().getCoords().getX() + " y: " +  edge.getVStart().getCoords().getY() );
		System.out.println("drawFaceCirMouse edge.getvEnd:  x: " +  edge.getVEnd().getCoords().getX() + " y: " +  edge.getVEnd().getCoords().getY() );
		
		System.out.println("drawFaceCirMouse edge.getLeft.getvertex:  x: " +  edge.getLeftHalfEdge().getVertex().getCoords().getX() + " y: " + edge.getLeftHalfEdge().getVertex().getCoords().getY() );
		System.out.println("drawFaceCirMouse edge.getRight.getvertex:  x: " +  edge.getRightHalfEdge().getVertex().getCoords().getX() + " y: " + edge.getRightHalfEdge().getVertex().getCoords().getY() );
		
		EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
		opMF.addCircularFace(edge);
		
		controller.setDataStructure(dataStructure);
		da.recompose();
		da.display();
	
		pList.clear();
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
