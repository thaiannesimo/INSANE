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

import br.ufmg.dees.insane.commons.visualizable.VertexStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.sun.opengl.util.GLUT;

/**
 * The class compose the vertices state.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class VerticesStateComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<Draw> verticesStateDraw = new ArrayList<Draw>();
	public static final String VERTICES_STATE_COMPOSER = "VERTICES_STATE_COMPOSER";
	private LinkedList<Vertex> vertices;
	private VertexStateVisualizable vertexStateVisualizable;
	private VertexVisualizable vertexVisualizable;
	private MeshVisualizable meshVisualizable;
	private GLUT glut;

	/**
	 * The Constructor method for this class.
	 */
	public VerticesStateComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view the view
	 * @param model model
	 */
	public VerticesStateComposer(IViewJOGL view, HalfEdgeDataStructure model) {
		this.view = view;
		this.vertices = model.getVertices();
		this.vertexStateVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getVertexStateVisualizable();
		this.vertexVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getVertexVisualizable();
		this.meshVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getMeshVisualizable();
	}

	/** {@inheritDoc} */
	public synchronized void compose() {
		if (this.meshVisualizable.isMeshStateOnOff() && vertexStateVisualizable.isOn() && !(this.view.getViewStateJOGL().isInAction())) {
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
				composeVerticesStateDraw();
			} else {
				composeVerticesStateSelection();
			}

		}
	}

	/**
	 * The method compose the vertices state draws.
	 */
	private synchronized void composeVerticesStateDraw() {
		String keyX = meshVisualizable.getXKey();
		String keyY = meshVisualizable.getYKey();
		String keyZ = meshVisualizable.getZKey();

		verticesStateDraw = new ArrayList<Draw>();
		for (int i = 0; i < vertices.size(); i++) {
			Vertex vertex = this.vertices.get(i);
			if (!vertexVisualizable.getInvisibleList().contains(vertex)) {
				IPoint3d coords = vertex.getCoords();

				double valueX = 0.0;
				double valueY = 0.0;
				double valueZ = 0.0;

				if (vertex.getValues().containsKey(keyX)) {
					valueX = (Double) vertex.getValue(keyX);
				}
				if (vertex.getValues().containsKey(keyY)) {
					valueY = (Double) vertex.getValue(keyY);
				}
				if (vertex.getValues().containsKey(keyZ)) {
					valueZ = (Double) vertex.getValue(keyZ);
				}

				double x = coords.getX() + valueX * meshVisualizable.getXScale();
				double y = coords.getY() + valueY * meshVisualizable.getYScale();
				double z = coords.getZ() + valueZ * meshVisualizable.getZScale();

				IPoint3d p = new IPoint3d(x, y, z);
				PointDraw pD = new PointDraw(p, (IViewJOGL) this.view, new Vertex(vertex.getId(), p));
				pD.setSize(1);
				verticesStateDraw.add(pD);
			}
		}
	}

	/**
	 * The method compose the vertices state draws.
	 */
	private synchronized void composeVerticesStateSelection() {
		String keyX = meshVisualizable.getXKey();
		String keyY = meshVisualizable.getYKey();
		String keyZ = meshVisualizable.getZKey();

		verticesStateDraw = new ArrayList<Draw>();
		for (int i = 0; i < vertices.size(); i++) {
			Vertex vertex = this.vertices.get(i);
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().contains(vertex)) {
				IPoint3d coords = vertex.getCoords();
				if ((Double) vertex.getValue(keyX) == null) {
					vertex.setValue(keyX, new Double(0));
				}
				if ((Double) vertex.getValue(keyY) == null) {
					vertex.setValue(keyY, new Double(0));
				}
				if ((Double) vertex.getValue(keyZ) == null) {
					vertex.setValue(keyZ, new Double(0));
				}

				double x = vertex.getCoords().getX() + ((Double) vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
				double y = vertex.getCoords().getY() + ((Double) vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
				double z = vertex.getCoords().getZ() + ((Double) vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();

				IPoint3d p = new IPoint3d(x, y, z);
				PointDraw pD = new PointDraw(coords, (IViewJOGL) this.view, new Vertex(vertex.getId(), p));
				pD.setSize(1);
				verticesStateDraw.add(pD);
			}
		}
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		if (this.meshVisualizable.isMeshStateOnOff() && vertexStateVisualizable.isOn() && !(this.view.getViewStateJOGL().isInAction())) {
			if (this.vertexStateVisualizable.isOn()) {
				verticesStateDraw(drawable);
			}
		}
	}

	/**
	 * The method draws the vertices state.
	 * @param drawable drawable gl
	 */
	private synchronized void verticesStateDraw(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
		double delta = ((IViewJOGL) this.view).getViewStateJOGL().getGeneralVisualizable().getDrawUnit() / 2.0;
		for (int i = 0; i < verticesStateDraw.size(); i++) {
			PointDraw pD = (PointDraw) verticesStateDraw.get(i);
			Vertex v = (Vertex) pD.getRepresents();
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getSelectedVerticesList().contains(v)) {
				pD.setSelected(true);
				pD.setSize(5);
				pD.setColor(view.getViewStateJOGL().getSelectionVisualizable().getVertexSelectedColor());
				pD.draw(gl);
			} else {
				pD.setColor(vertexVisualizable.getColor());
				pD.setSize(1);
				pD.draw(gl);
			}

			if (this.getVisualizable().isLabelOn()) {
				gl.glRasterPos3f((float) (v.getCoords().getX() - delta), (float) (v.getCoords().getY() - delta), (float) (v.getCoords().getZ()));
				glut.glutBitmapString(vertexVisualizable.getFontOpenGL(), ((Vertex) pD.getRepresents()).getId());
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

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable#getDataStructure()
	 * @return heds
	 */
	public HalfEdgeDataStructure getDataStructure() {
		// TODO Auto-generated method stub
		return null;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable#isOn()
	 * @return true or false
	 */
	public boolean isOn() {
		// TODO Auto-generated method stub
		return false;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable#removeAll()
	 */
	public void removeAll() {
		// TODO Auto-generated method stub
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable#select(br.ufmg.dees.insane.util.geometry.IPoint3d)
	 * @param p ip3d
	 */
	public void select(IPoint3d p) {
		// TODO Auto-generated method stub
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable#setDataStructure(br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure)
	 * @param dataStructure heds
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		// TODO Auto-generated method stub
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable#setIsOn(boolean)
	 * @param isOn true or false
	 */
	public void setIsOn(boolean isOn) {
		// TODO Auto-generated method stub
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable#unSelectAll()
	 */
	public void unSelectAll() {
		// TODO Auto-generated method stub
	}

}
