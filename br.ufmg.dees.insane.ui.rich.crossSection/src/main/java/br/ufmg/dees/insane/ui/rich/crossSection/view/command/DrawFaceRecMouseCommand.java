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
package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import java.util.LinkedList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.PreviewRectangleCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add rectangular cross sections using the mouse.
 * @author Vilela, Carlos Henrique Belém
 * @since 16 jan 2009
 */
public class DrawFaceRecMouseCommand implements Command {

	private InternalInterface intFrame;
	private CrossSectionController		controller;
	private DrawingAreaJOGL				da;
	private CrossSectionGeometricModel  crossSection;
	private IPoint3d 					point;
	private Vertex						v1;
	private Vertex						v2;
	private int							clicks = 0;

// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawFaceRecMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.crossSection = ((CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getCrossSection();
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
			makeRecFace();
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
		controller.getVertexComposer().select(da.getViewPoint(point));
		
		if (!controller.getSelectedVerticesList().isEmpty()) {
			
			point = controller.getSelectedVerticesList().get(0).getCoords();
			
		} else {
			
			if (this.crossSection.getDataStructure().getPlanarSubdivision().getVertexList().size() == 0) {
				EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(this.crossSection.getDataStructure());
				opMVFS.addVertex(point);
				controller.setCrossSection(crossSection);
				controller.getVertexComposer().setCrossSection(crossSection);
				controller.getVertexComposer().compose();
				da.recompose();
			} else {
				if (this.crossSection.getDataStructure().getPlanarSubdivision().getFaceList().size() != 0) {
					if ((this.crossSection.getDataStructure().getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
						this.crossSection.getDataStructure().getPlanarSubdivision().getFaceList().removeFirst();
					}	
				}
			
				EulerOperatorMV opMV = new EulerOperatorMV(this.crossSection.getDataStructure());
				opMV.addVertex(point);
				if (opMV.getMessage() == null) {
					controller.setCrossSection(crossSection);
					controller.getVertexComposer().compose();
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

		if (clicks == 2) {
			da.repaint();
			getVertex();
			this.crossSection.getDataStructure().getVertex(point).setCtrlVertex(false);
			v1 = this.crossSection.getDataStructure().getVertex(point);
			PreviewRectangleCommand pr = new PreviewRectangleCommand(intFrame);
			pr.setInitialPoint(point);
			da.setMovedCommand(pr);
			da.setRepainting(true);
		}
		
		if (clicks == 4) {
			da.repaint();
			getVertex();
			this.crossSection.getDataStructure().getVertex(point).setCtrlVertex(false);
			v2 = this.crossSection.getDataStructure().getVertex(point);
			da.setMovedCommand(null);
			da.setRepainting(false);
			da.setShape(null);
			da.setClickedCommand(new DrawFaceRecMouseCommand(intFrame));
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Makes a rectangular face using the two selected vertices.
	 */
	private void makeRecFace() {
		// creates the vertices of the rectangle
		LinkedList<Vertex> vList = new LinkedList<Vertex>();
		EulerOperatorMV opMV = new EulerOperatorMV(this.crossSection.getDataStructure());
		
		vList.add(this.crossSection.getDataStructure().getVertex(v1.getCoords()));
		
		IPoint3d p1 = new IPoint3d(v2.getCoords().getX(), v1.getCoords().getY()); 
		opMV.addVertex(p1);
		vList.add(this.crossSection.getDataStructure().getVerticesList().getLast());
		
		vList.add(this.crossSection.getDataStructure().getVertex(v2.getCoords()));
		
		IPoint3d p2 = new IPoint3d(v1.getCoords().getX(), v2.getCoords().getY()); 
		opMV.addVertex(p2);
		vList.add(this.crossSection.getDataStructure().getVerticesList().getLast());
		
		// creates the edges and the rectangular face
		EulerOperatorMF opMF = new EulerOperatorMF(this.crossSection.getDataStructure());
		opMF.addFaceByVertices(vList);
		
		if (opMF.getMessage() == null) {
			controller.setCrossSection(crossSection);
			controller.getEdgesComposer().setCrossSection(crossSection);
			controller.getVertexComposer().setCrossSection(crossSection);
			controller.getEdgesComposer().compose();
			controller.getVertexComposer().compose();
			da.recompose();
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
