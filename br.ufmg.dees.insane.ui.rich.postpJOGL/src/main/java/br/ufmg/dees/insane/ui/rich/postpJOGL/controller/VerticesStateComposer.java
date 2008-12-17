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
package br.ufmg.dees.insane.ui.rich.postpJOGL.controller;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The class compose the vertices state.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class VerticesStateComposer implements Composable {

	private IView view;
	private ArrayList<Draw> verticesStateDraw = new ArrayList<Draw>();
	public static final String VERTICES_STATE_COMPOSER = "VERTICES_STATE_COMPOSER";
	private LinkedList<Vertex> vertices;
	private VertexStateVisualizable vertexStateVisualizable;
	private VertexVisualizable vertexVisualizable;
	private MeshVisualizable meshVisualizable;

	/**
	 * The Constructor method for this class.
	 */
	public VerticesStateComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view the view
	 * @param vertices the vertices
	 */
	public VerticesStateComposer(IView view, LinkedList<Vertex> vertices) {
		this.view = view;
		this.vertices = vertices;
		this.vertexStateVisualizable = ((PostpViewState) view.getViewState()).getVertexStateVisualizable();
		this.vertexVisualizable = ((PostpViewState) view.getViewState()).getVertexVisualizable();
		this.meshVisualizable = ((PostpViewState) view.getViewState()).getMeshVisualizable();
	}

	/** {@inheritDoc} */
	
	public synchronized void compose() {
		if (!this.view.getViewState().isInAction()) {
			if (this.meshVisualizable.isMeshStateOnOff() && vertexStateVisualizable.isOn()) {
				if (((PostpJOGLController) ((IViewJOGL)view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
	//				composeVerticesStateDraw();
				} else {
	//				composeVerticesStateSelection();
				}

			}
		}
	}

//	/**
//	 * The method compose the vertices state draws.
//	 */
//	private synchronized void composeVerticesStateDraw() {
//		String keyX = meshVisualizable.getXKey();
//		String keyY = meshVisualizable.getYKey();
//		String keyZ = meshVisualizable.getZKey();
//		verticesStateDraw = new ArrayList<Draw>();
//		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
//		// Creating the deformed vertices draws
//		for (int i = 0; i < this.vertices.size(); i++) {
//			Vertex vertex = this.vertices.get(i);
//			if (!vertexVisualizable.getInvisibleList().contains(vertex)) {
//				if ((Double) vertex.getValue(keyX) == null) {
//					vertex.setValue(keyX, new Double(0));
//				}
//				if ((Double) vertex.getValue(keyY) == null) {
//					vertex.setValue(keyY, new Double(0));
//				}
//				if ((Double) vertex.getValue(keyZ) == null) {
//					vertex.setValue(keyZ, new Double(0));
//				}
//
//				double x = vertex.getCoords().getX() + ((Double) vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
//				double y = vertex.getCoords().getY() + ((Double) vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
//				double z = vertex.getCoords().getZ() + ((Double) vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();
//
//				IMatrix pt = new IMatrix(1, 4);
//				pt.setElement(0, 0, x);
//				pt.setElement(0, 1, y);
//				pt.setElement(0, 2, z);
//				pt.setElement(0, 3, 1);
//				pt.mul(m);
//				MarkDraw point = new MarkDraw(((IViewJOGL) this.view).getDrawingAreaJOGL().getViewPoint(pt.getElement(0, 0), pt.getElement(0, 1)), "POINT", 3, (byte) 1, (byte) 10);
//				verticesStateDraw.add(point);
//			}
//		}
//	}
//
//	/**
//	 * The method compose the vertices state draws.
//	 */
//	private synchronized void composeVerticesStateSelection() {
//		String keyX = meshVisualizable.getXKey();
//		String keyY = meshVisualizable.getYKey();
//		String keyZ = meshVisualizable.getZKey();
//		verticesStateDraw = new ArrayList<Draw>();
//		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
//		// Creating the deformed vertices draws
//		for (int i = 0; i < this.vertices.size(); i++) {
//			Vertex vertex = this.vertices.get(i);
//			if (((PostpJOGLController) ((IViewJOGL)view).getControllerJOGL()).getVisibleVerticesList().contains(vertex)) {
//				if ((Double) vertex.getValue(keyX) == null) {
//					vertex.setValue(keyX, new Double(0));
//				}
//				if ((Double) vertex.getValue(keyY) == null) {
//					vertex.setValue(keyY, new Double(0));
//				}
//				if ((Double) vertex.getValue(keyZ) == null) {
//					vertex.setValue(keyZ, new Double(0));
//				}
//
//				double x = vertex.getCoords().getX() + ((Double) vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
//				double y = vertex.getCoords().getY() + ((Double) vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
//				double z = vertex.getCoords().getZ() + ((Double) vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();
//
//				IMatrix pt = new IMatrix(1, 4);
//				pt.setElement(0, 0, x);
//				pt.setElement(0, 1, y);
//				pt.setElement(0, 2, z);
//				pt.setElement(0, 3, 1);
//				pt.mul(m);
//				MarkDraw point = new MarkDraw(((IViewJOGL) this.view).getDrawingAreaJOGL().getViewPoint(pt.getElement(0, 0), pt.getElement(0, 1)), "POINT", 3, (byte) 1, (byte) 10);
//				verticesStateDraw.add(point);
//			}
//		}
//	}

	/** {@inheritDoc} */
	public synchronized void draw(Graphics2D g) {
		if (!this.view.getViewState().isInAction()) {
			if (meshVisualizable.isMeshStateOnOff()) {
				if (this.vertexStateVisualizable.isOn()) {
					//System.out.print(this.vertexStateVisualizable.isOn());
					//verticesStateDraw(g);
				}
			}
		}
	}

//	/**
//	 * The method draws the vertices state.
//	 * @param g the java graphics 2D
//	 */
//	private synchronized void verticesStateDraw(Graphics2D g) {
//		// Drawing the vertices
//		for (int i = 0; i < this.verticesStateDraw.size(); i++) {
//			MarkDraw point = ((MarkDraw) verticesStateDraw.get(i));
//			point.setMarkColor(vertexStateVisualizable.getColor());
//			point.setSize(new Dimension(vertexStateVisualizable.getMarkSize(), vertexStateVisualizable.getMarkSize()));
//			point.setType(vertexStateVisualizable.getMarkType());
//			point.draw(g);
//		}
//	}

	/** {@inheritDoc} */
	
	public void select(Point p) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	
	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	
	public String getLabel() {
		return VerticesStateComposer.VERTICES_STATE_COMPOSER;
	}

	/** {@inheritDoc} */
	
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	
	public void deSelectAll() {
		// TODO Auto-generated method stub

	}

	/**
	 * @return true or false
	 */
	public boolean isSelected() {
		Draw draw;
		ListIterator<Draw> vtxD = verticesStateDraw.listIterator();
		while (vtxD.hasNext()) {
			draw = vtxD.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		return false;

	}

	/** {@inheritDoc} */
	
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return vertexStateVisualizable;
	}

	/** {@inheritDoc} */
	
	public void setVisualizable(Visualizable visualizable) {
		this.vertexStateVisualizable = (VertexStateVisualizable) visualizable;

	}

}
