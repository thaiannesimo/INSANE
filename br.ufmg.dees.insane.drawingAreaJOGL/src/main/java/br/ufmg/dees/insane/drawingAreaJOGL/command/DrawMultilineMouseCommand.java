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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add multilines using the mouse.
 * @author Vilela, Carlos Henrique Belem
 * @since 18 dez 2008
 */
public class DrawMultilineMouseCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private ResourceBundle				bundle;
	private IPoint3d 					point;
	private Vertex						start;
	private int							clicks = 0;
	private ArrayList<Edge> 			eList = new ArrayList<Edge>();
	private IPoint3d                    p;
	private Vertex                      v1;
	private Vertex                      v2;
	private boolean select;
// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawMultilineMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdDMMsg1"));
		((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		select = false;
		
	}

// *************************************************************************************************************************************
	
	/**
	 * The execute method.<br>
	 * It adds points using the mouse to enter its coords.
	 */
	public void execute() {
		clicks++;
		countClicks();
		da.repaint();
		
	}

// *************************************************************************************************************************************

	/**
	 * Gets a point of the view and verify if it's a vertex.
	 * If it's not, makes a new vertex with the points coordinates.
	 */
	private void getVertex() {
		point = new IPoint3d(da.getWorldPoint());
		controller.select(point);
	
		if (!controller.getSelectedVerticesList().isEmpty()) {
			point = controller.getSelectedVerticesList().get(0).getCoords();
			p = point;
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
		
		if (clicks >= 2) {
			makeEdges();	
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Decides what to do, depending on the number of clicks.
	 */
	private void countClicks() {

		if (clicks == 1) {
			getVertex();
			
			dataStructure.getVertex(point).setCtrlVertex(false);
			start = dataStructure.getVertex(point);
    		PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
			pl.setInitialPoint(start.getCoords());
			da.setMovedCommand(pl);
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdDMMsg2"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		}
		
		if (clicks >= 2) {
			
			getVertex();
			start = dataStructure.getVertex(v2.getCoords());
			dataStructure.getVertex(point).setCtrlVertex(false);
			PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
			pl.setInitialPoint(start.getCoords());
			da.setMovedCommand(pl);
			((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(bundle.getString("cmdRight"));
			((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Makes lines connecting the vertices.
	 */
	private void makeEdges() {
		
		int size = dataStructure.getVerticesList().size();
		if (p != null) {
			 v1 = dataStructure.getVerticesList().get(size - 1);
			 v2 = dataStructure.getVertex(p);
			 select = true;
			 p = null;
		
		} else {
				if (select) {
					v2 = dataStructure.getVerticesList().get(size - 1);
					v1 = dataStructure.getVertex(point);
					select = false;
				} else {
				 v2 = dataStructure.getVerticesList().get(size - 1);
				 v1 = dataStructure.getVerticesList().get(size - 2);
				}
		}
		
		if ((v1 != v2) & (v1 != null) & (v2 != null)) {
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(v1, v2);
			
			Edge edge = dataStructure.getEdgesList().getLast();
			eList.add(edge);
			
			if (opME.getMessage() == null) {
				controller.setDataStructure(dataStructure);
				da.recompose();
			} else {
				//JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
			}
		}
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
