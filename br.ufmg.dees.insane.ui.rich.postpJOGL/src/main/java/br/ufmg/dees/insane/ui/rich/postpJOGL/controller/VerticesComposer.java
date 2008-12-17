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
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The class compose the vertices.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class VerticesComposer implements Composable {

	private IView view;
	private ArrayList<Draw> verticesDraw = new ArrayList<Draw>();
	private LinkedList<Vertex> selectedVertex = new LinkedList<Vertex>();
	public static final String VERTICES_COMPOSER = "VERTICES_COMPOSER";
	private LinkedList<Vertex> vertices;
	private VertexVisualizable vertexVisualizable;
	private NumberFormat nf;

	/**
	 * The Constructor method for this class.
	 */
	public VerticesComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view the view.
	 * @param vertices the vertices list.
	 */
	public VerticesComposer(IView view, LinkedList<Vertex> vertices) {
		this.view = view;
		this.vertices = vertices;
		this.vertexVisualizable = ((PostpViewState) view.getViewState()).getVertexVisualizable();
	}

	/** {@inheritDoc} */
	
	public synchronized void compose() {
		if (vertexVisualizable.isOn()) {
			if (((PostpJOGLController) ((IViewJOGL)view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
				composeVerticesDraw();
			} else {
				composeVerticesSelection();
			}
		}
	}

	/**
	 * The method compose the vertices.
	 */
	private synchronized void composeVerticesDraw() {
		verticesDraw = new ArrayList<Draw>();
		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		for (int i = 0; i < this.vertices.size(); i++) {
			Vertex vertex = this.vertices.get(i);
			if (!vertexVisualizable.getInvisibleList().contains(vertex)) {
				IMatrix pt = new IMatrix(1, 4);
				pt.setElement(0, 0, (vertex.getCoords()).getX());
				pt.setElement(0, 1, (vertex.getCoords()).getY());
				pt.setElement(0, 2, (vertex.getCoords()).getZ());
				pt.setElement(0, 3, 1);
				pt.mul(m);

				double x = pt.getElement(0, 0);
				double y = pt.getElement(0, 1);
				// double z = pt.getElement(0,2);
//				MarkDraw point = new MarkDraw(((IViewJOGL) this.view).getDrawingAreaJOGL().getViewPoint(x, y), "POINT", 3, (byte) 1, (byte) 10, this.vertices.get(i));
//				point.setRepresents(this.vertices.get(i));
//				verticesDraw.add(point);
			}
		}
	}

	/**
	 * The method compose the vertices.
	 */
	private synchronized void composeVerticesSelection() {
		verticesDraw = new ArrayList<Draw>();
		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		for (int i = 0; i < this.vertices.size(); i++) {
			Vertex vertex = this.vertices.get(i);
			if (((PostpJOGLController) ((IViewJOGL)view).getControllerJOGL()).getVisibleVerticesList().contains(vertex)) {
				IMatrix pt = new IMatrix(1, 4);
				pt.setElement(0, 0, (vertex.getCoords()).getX());
				pt.setElement(0, 1, (vertex.getCoords()).getY());
				pt.setElement(0, 2, (vertex.getCoords()).getZ());
				pt.setElement(0, 3, 1);
				pt.mul(m);

				double x = pt.getElement(0, 0);
				double y = pt.getElement(0, 1);
				// double z = pt.getElement(0,2);
//				MarkDraw point = new MarkDraw(((IViewJOGL) this.view).getDrawingAreaJOGL().getViewPoint(x, y), "POINT", 3, (byte) 1, (byte) 10, this.vertices.get(i));
//				point.setRepresents(this.vertices.get(i));
//				verticesDraw.add(point);
			}
		}
	}

	/** {@inheritDoc} */
	
	public synchronized void draw(Graphics2D g) {
		if (this.vertexVisualizable.isOn() && !this.view.getViewState().isInAction()) {
			//verticesDraw(g);
		}
	}

//	/**
//	 * The method draws the vertices.
//	 * @param g the java graphics 2D.
//	 */
//	private synchronized void verticesDraw(Graphics2D g) {
//		nf = NumberFormat.getNumberInstance();
//		for (int i = 0; i < this.verticesDraw.size(); i++) {
//			MarkDraw point = ((MarkDraw) verticesDraw.get(i));
//			point.setMarkColor(vertexVisualizable.getColor());
//			point.setSize(new Dimension(vertexVisualizable.getMarkSize(), vertexVisualizable.getMarkSize()));
//			point.setType(vertexVisualizable.getMarkType());
//			if (vertexVisualizable.isLabelOn() && !vertexVisualizable.isCoordsOn()) {
//				point.setLabelColor(vertexVisualizable.getLabelColor());
//				String lb = (this.vertices.get(i)).getId();
//				point.setLabelOn(true);
//				point.setLabel(lb);
//			}
//			if (!vertexVisualizable.isLabelOn() && vertexVisualizable.isCoordsOn()) {
//				point.setLabelColor(vertexVisualizable.getLabelColor());
//				String lb = ("(" + nf.format(((this.vertices.get(i)).getCoords()).getX()) + ";" + nf.format(((this.vertices.get(i)).getCoords()).getY()) + ")");
//				point.setLabelOn(true);
//				point.setLabel(lb);
//			}
//			if (vertexVisualizable.isLabelOn() && vertexVisualizable.isCoordsOn()) {
//				point.setLabelColor(vertexVisualizable.getLabelColor());
//				String lb = (this.vertices.get(i)).getId() + " - " + "(" + nf.format(((this.vertices.get(i)).getCoords()).getX()) + ";" + nf.format(((this.vertices.get(i)).getCoords()).getY()) + ")";
//				point.setLabelOn(true);
//				point.setLabel(lb);
//			}
//			if (!vertexVisualizable.isLabelOn() && !vertexVisualizable.isCoordsOn()) {
//				point.setLabelOn(false);
//			}
//			point.setLabelFont(vertexVisualizable.getLabelFontType());
//			point.setLabelSize(vertexVisualizable.getLabelSize());
//			point.setLabelStyle(vertexVisualizable.getLabelStyle());
//
//			point.draw(g);
//		}
//	}

	/** {@inheritDoc} */
	
	public void select(Point p) {
//		ArrayList<Object> selections = ((IViewJOGL)this.view).getControllerJOGL().getSelection();
//		Draw draw;
//		int index;
//		if (((PostpViewState) view.getViewState()).getVertexVisualizable().isSelectable()) {
//			ListIterator<Draw> vtx = verticesDraw.listIterator();
//			while (vtx.hasNext()) {
//				draw = vtx.next();
//				if (draw.contains(p)) {
//					if (draw.isSelected()) {
//						draw.setSelected(false);
//						index = selections.indexOf(draw.getRepresents());
//						selections.remove(index);
//						selectedVertex.remove(index);
//						return;
//					} else {
//						draw.setSelected(true);
//						selections.add(draw.getRepresents());
//						selectedVertex.add((Vertex) draw.getRepresents());
//						return;
//					}
//				}
//			}
//			this.view.getDrawingAreaJOGL().repaint();
//		}

	}

	/** {@inheritDoc} */
	
	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	
	public String getLabel() {
		return VerticesComposer.VERTICES_COMPOSER;
	}

	/** {@inheritDoc} */
	
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	
	public void deSelectAll() {
		ArrayList<Object> selections = ((IViewJOGL)this.view).getControllerJOGL().getSelection();
		ListIterator<Draw> pts = verticesDraw.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
		}
		selections.clear();
	}

	/**
	 * @return true or false
	 */
	public boolean isSelected() {
		Draw draw;

		ListIterator<Draw> vtx = verticesDraw.listIterator();
		while (vtx.hasNext()) {
			draw = vtx.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		return false;
	}

	/** {@inheritDoc} */
	
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return vertexVisualizable;
	}

	/** {@inheritDoc} */
	
	public void setVisualizable(Visualizable visualizable) {
		this.vertexVisualizable = (VertexVisualizable) visualizable;
	}

	/**The method return the getSelectedVertex.
	 * @return the selectedVertex
	 */
	public LinkedList<Vertex> getSelectedVertex() {
		return selectedVertex;
	}

	/**The method sets the LinkedList.
	 * @param selectedVertex the selectedVertex to set
	 */
	public void setSelectedVertex(LinkedList<Vertex> selectedVertex) {
		this.selectedVertex = selectedVertex;
	}

}
