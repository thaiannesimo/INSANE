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

import java.awt.Point;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.VertexDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

import com.sun.opengl.util.GLUT;

/**
 * The class compose the vertices.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class VerticesComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<Draw> verticesDraw = new ArrayList<Draw>();
	private LinkedList<Vertex> selectedVertex = new LinkedList<Vertex>();
	public static final String VERTICES_COMPOSER = "VERTICES_COMPOSER";
	private LinkedList<Vertex> vertices;
	private VertexVisualizable vertexVisualizable;
	private GLUT glut = new GLUT();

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
		this.view = (IViewJOGL) view;
		this.vertices = vertices;
		this.vertexVisualizable = ((PostpViewStateJOGL) this.view.getViewStateJOGL()).getVertexVisualizable();
	}

	/** {@inheritDoc} */

	public synchronized void compose() {
		if (vertexVisualizable.isOn() && !(this.view.getViewStateJOGL().isInAction())) {
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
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
		for (int i = 0; i < vertices.size(); i++) {
			if (!vertexVisualizable.getInvisibleList().contains(vertices.get(i))) {
				IPoint3d coords = vertices.get(i).getCoords();
				VertexDraw pD = new VertexDraw(coords, (IViewJOGL) this.view, vertices.get(i));
				verticesDraw.add(pD);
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
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().contains(vertex)) {
				IMatrix pt = new IMatrix(1, 4);
				pt.setElement(0, 0, (vertex.getCoords()).getX());
				pt.setElement(0, 1, (vertex.getCoords()).getY());
				pt.setElement(0, 2, (vertex.getCoords()).getZ());
				pt.setElement(0, 3, 1);
				pt.mul(m);

				// double x = pt.getElement(0, 0);
				// double y = pt.getElement(0, 1);
				// double z = pt.getElement(0,2);
				// MarkDraw point = new MarkDraw(((IViewJOGL)
				// this.view).getDrawingAreaJOGL().getViewPoint(x, y), "POINT", 3, (byte) 1, (byte)
				// 10, this.vertices.get(i));
				// point.setRepresents(this.vertices.get(i));
				// verticesDraw.add(point);
			}
		}
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		if (!(this.view.getViewStateJOGL().isInAction())) {
			drawVertices(drawable);
		}
	}
	
	/**
	 * Auxiliar method.
	 * @param drawable drawable.
	 */
	private void drawVertices(GLAutoDrawable drawable) {
		double delta = ((IViewJOGL) this.view).getViewStateJOGL().getGeneralVisualizable().getDrawUnit() / 10.0;

		GL gl = drawable.getGL();

		for (int i = 0; i < verticesDraw.size(); i++) {
			VertexDraw pD = (VertexDraw) verticesDraw.get(i);
			Vertex v = (Vertex) pD.getRepresents();
			pD.setColor(vertexVisualizable.getColor());
			pD.draw(gl);

			if (this.getVisualizable().isLabelOn()) {
				gl.glRasterPos3f((float) (v.getCoords().getX() - delta), (float) (v.getCoords().getY() - delta), (float) (v.getCoords().getZ()));
				glut.glutBitmapString(vertexVisualizable.getFontOpenGL(), ((Vertex) verticesDraw.get(i).getRepresents()).getId());
			}

			if (((VertexVisualizable) this.getVisualizable()).isCoordsOn()) {
				float x = (float) (v.getCoords().getX());
				float y = (float) (v.getCoords().getY());
				float z = (float) (v.getCoords().getZ());

				NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
				numberFormat.setMaximumFractionDigits(3);

				gl.glRasterPos3f((float) (x + delta), (float) (y + delta), (float) z);
				glut.glutBitmapString(vertexVisualizable.getFontOpenGL(), "" + "(" + numberFormat.format(x) + ", " + numberFormat.format(y) + ", " + numberFormat.format(z) + ")");
			}
		}
	}
	

	/** {@inheritDoc} */
	public void select(Point p) {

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
		ArrayList<Object> selections = ((IViewJOGL) this.view).getControllerJOGL().getSelection();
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

	/**
	 * The method return the getSelectedVertex.
	 * @return the selectedVertex
	 */
	public LinkedList<Vertex> getSelectedVertex() {
		return selectedVertex;
	}

	/**
	 * The method sets the LinkedList.
	 * @param selectedVertex the selectedVertex to set
	 */
	public void setSelectedVertex(LinkedList<Vertex> selectedVertex) {
		this.selectedVertex = selectedVertex;
	}

	/** {@inheritDoc} */
	public HalfEdgeDataStructure getDataStructure() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	public void removeAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub
	}

}
