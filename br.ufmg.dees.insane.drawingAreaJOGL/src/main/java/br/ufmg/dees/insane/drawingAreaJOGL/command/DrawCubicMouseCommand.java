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

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add cubic edges using the mouse.
 * @author Vilela, Carlos Henrique Belem
 * @since 18 dez 2008
 */
public class DrawCubicMouseCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private ResourceBundle				bundle;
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
	public DrawCubicMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdDCuMsg1"));
		((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
	}

// *************************************************************************************************************************************

	/**
	 * The execute method.<br>
	 * It adds points using the mouse to enter its coords.
	 */
	public void execute() {
		clicks++;

		countClicks();

		if ((start != null) && (control1 != null) && (control2 != null) && (end != null)) {
			makeQuadEdge();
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
			da.repaint();
			getVertex();
			dataStructure.getVertex(point).setCtrlVertex(false);
			start = dataStructure.getVertex(point);
    		PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
			pl.setInitialPoint(start.getCoords());
			da.setMovedCommand(pl);
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdDCuMsg2"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		}
		
		if (clicks == 2) {
			da.repaint();
			getVertex();
			dataStructure.getVertex(point).setCtrlVertex(true);
			control1 = dataStructure.getVertex(point);
			PreviewQuadCommand pq = new PreviewQuadCommand(intFrame);
			pq.setStartPoint(start.getCoords());
			pq.setControlPoint(control1.getCoords());
			pq.setEndPoint(point);
			da.setMovedCommand(pq);
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdDCuMsg3"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		}
		
		if (clicks == 3) {
			da.repaint();
			getVertex();
			dataStructure.getVertex(point).setCtrlVertex(true);
			control2 = dataStructure.getVertex(point);
			PreviewCubicCommand pc = new PreviewCubicCommand(intFrame);
			pc.setStartPoint(start.getCoords());
			pc.setControl1Point(control1.getCoords());
			pc.setControl2Point(control2.getCoords());
			pc.setEndPoint(point);
			da.setMovedCommand(pc);
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdDCuMsg4"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		} 
		
		if (clicks == 4) {
			da.repaint();
			getVertex();
			dataStructure.getVertex(point).setCtrlVertex(false);
			end = dataStructure.getVertex(point);
			da.setMovedCommand(null);
			da.setShape(null);
			da.setClickedCommand(new DrawCubicMouseCommand(intFrame));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdRight"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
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
			controller.setDataStructure(dataStructure);
			da.recompose();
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
