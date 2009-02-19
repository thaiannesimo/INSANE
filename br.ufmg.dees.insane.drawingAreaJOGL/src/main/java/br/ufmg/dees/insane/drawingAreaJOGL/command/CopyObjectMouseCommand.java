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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to copy objects.
 * @author Vilela, Carlos Henrique Belem
 * @since 17 fev 2009
 */
public class CopyObjectMouseCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private DrawingAreaJOGL				da;
	private HalfEdgeDataStructure		dataStructure;
	private IPoint3d 					point;
	private IPoint3d					basePoint;
	private IPoint3d					finalPoint;
	private LinkedList<Vertex>			vList;
	private LinkedList<Vertex>			vListNewObject = new LinkedList<Vertex>();
	private int							clicks = 0;

// *************************************************************************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public CopyObjectMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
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

//		if (clicks == 0) {
//			JOptionPane.showMessageDialog(intFrame, "1) Select the object (by face);\n" +
//					"2) Select a base point;\n" +
//					"3) Click to move the object.", "Instructions", 1);
//		}
		
		if (clicks == 2) {
			point = da.getWorldPoint();
			select(point);
			da.repaint();
		}
		
		if (clicks == 4) {
			vList = dataStructure.getVerticesFace(controller.getSelectedFacesList().get(0));
			basePoint = da.getWorldPoint();
			da.repaint();
		}
		
		if (clicks == 6) {
			finalPoint = da.getWorldPoint();
			copy();
			controller.deSelectAll();
			da.repaint();
			clicks = 0;
			da.setClickedCommand(new CopyObjectMouseCommand(intFrame));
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
			vList = dataStructure.getVerticesFace(controller.getSelectedFacesList().get(0));
		} else {
			controller.deSelectAll();
			da.repaint();
			da.setClickedCommand(new CopyObjectMouseCommand(intFrame));
		}
	}
	
	/**
	 * Moves the selected object(s).
	 */
	private void copy() {

		double deltaX = finalPoint.getX() - basePoint.getX();
		double deltaY = finalPoint.getY() - basePoint.getY();
		double deltaZ = finalPoint.getZ() - basePoint.getZ();
		
		for (int i = 0; i < vList.size(); i++) {
			double x = 0;
			double y = 0;
			double z = 0;
			
			x = vList.get(i).getCoords().getX() + deltaX;
			y = vList.get(i).getCoords().getY() + deltaY;
			z = vList.get(i).getCoords().getZ() + deltaZ;
			
			IPoint3d p = new IPoint3d(x, y, z);
			
			EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
			opMV.addVertex(p);
			vListNewObject.add(dataStructure.getVertex(p));
		}
		
		EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
		opMF.addFaceByVertices(vListNewObject);
		
	}
	
	/** The undo method. */
	public void undo() {
		
	}

	/** The redo method. */
	public void redo() {
		
	}
	
}
