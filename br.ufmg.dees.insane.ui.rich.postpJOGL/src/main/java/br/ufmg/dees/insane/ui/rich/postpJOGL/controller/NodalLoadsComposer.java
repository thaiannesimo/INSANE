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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.NodalLoadDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose the edges.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class NodalLoadsComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<Draw> nodalLoadsDraw = new ArrayList<Draw>();
	public static final String NODAL_LOADS_COMPOSER = "NODAL_LOADS_COMPOSER";
	private LinkedList<Vertex> vertices;
	private PostpViewStateJOGL postpViewState;
	private NodalLoadVisualizable nodalLoadsVisualizable;

	/**
	 * The Constructor method for this class.
	 */
	public NodalLoadsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param vertices the vertices
	 */
	public NodalLoadsComposer(IViewJOGL view, LinkedList<Vertex> vertices) {
		this.view = view;
		this.postpViewState = ((PostpViewStateJOGL) view.getViewStateJOGL());
		this.nodalLoadsVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getNodalLoadVisualizable();
		this.vertices = vertices;
	}

	/** {@inheritDoc} */

	public void compose() {
		if (this.nodalLoadsVisualizable.isOn() && !this.postpViewState.isInAction()) {
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
				nodalLoadsCompose();
			} else {
				nodalLoadsComposeSelection();
			}
		}
	}

	/**
	 * The method compose the restraints.
	 */
	private void nodalLoadsCompose() {
		nodalLoadsDraw = new ArrayList<Draw>();
		Vertex vertex = new Vertex();

		Iterator<Vertex> itr = this.vertices.iterator();
		while (itr.hasNext()) {
			vertex = itr.next();
			if (!postpViewState.getVertexVisualizable().getInvisibleList().contains(vertex)) {
				boolean rdx = false;
				boolean rdy = false;
				boolean rdz = false;
				boolean rrx = false;
				boolean rry = false;
				boolean rrz = false;

				// adding supports and springs
				if (vertex.getValues().containsKey("Force-Dx")) {
					rdx = true;
				}
				if (vertex.getValues().containsKey("Force-Dy")) {
					rdy = true;
				}
				if (vertex.getValues().containsKey("Force-Dz")) {
					rdz = true;
				}

				if (vertex.getValues().containsKey("Force-Rx")) {
					rrx = true;
				}

				if (vertex.getValues().containsKey("Force-Ry")) {
					rry = true;
				}
				if (vertex.getValues().containsKey("Force-Rz")) {
					rrz = true;
				}

				// Nodal Load  DX
				if (rdx) {
					Draw draw = new NodalLoadDraw.DX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  DY
				if (rdy) {
					Draw draw = new NodalLoadDraw.DY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  DZ
				if (rdz) {
					Draw draw = new NodalLoadDraw.DZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  RX
				if (rrx) {
					Draw draw = new NodalLoadDraw.RX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  RY
				if (rry) {
					Draw draw = new NodalLoadDraw.RY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  RZ
				if (rrz) {
					Draw draw = new NodalLoadDraw.RZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}
			}

		} // end loop of vertices
	}

	/**
	 * The method compose the restraints.
	 */
	private void nodalLoadsComposeSelection() {
		nodalLoadsDraw = new ArrayList<Draw>();
		Vertex vertex = new Vertex();

		Iterator<Vertex> itr = this.vertices.iterator();
		while (itr.hasNext()) {
			vertex = itr.next();
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().contains(vertex)) {
				boolean rdx = false;
				boolean rdy = false;
				boolean rdz = false;
				boolean rrx = false;
				boolean rry = false;
				boolean rrz = false;

				// adding supports and springs
				if (vertex.getValues().containsKey("Force-Dx")) {
					rdx = (Boolean) vertex.getValue("Force-Dx");
				}
				if (vertex.getValues().containsKey("Force-Dy")) {
					rdy = (Boolean) vertex.getValue("Force-Dy");
				}
				if (vertex.getValues().containsKey("Force-Dz")) {
					rdz = (Boolean) vertex.getValue("Force-Dz");
				}

				if (vertex.getValues().containsKey("Force-Rx")) {
					rrx = (Boolean) vertex.getValue("Force-Rx");
				}

				if (vertex.getValues().containsKey("Force-Ry")) {
					rry = (Boolean) vertex.getValue("Force-Ry");
				}
				if (vertex.getValues().containsKey("Force-Rz")) {
					rrz = (Boolean) vertex.getValue("Force-Rz");
				}

				// Nodal Load DX
				if (rdx) {
					Draw draw = new NodalLoadDraw.DX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  DY
				if (rdy) {
					Draw draw = new NodalLoadDraw.DY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  DZ
				if (rdz) {
					Draw draw = new NodalLoadDraw.DZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  RX
				if (rrx) {
					Draw draw = new NodalLoadDraw.RX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  RY
				if (rry) {
					Draw draw = new NodalLoadDraw.RY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load  RZ
				if (rrz) {
					Draw draw = new NodalLoadDraw.RZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadsDraw.add(draw);
				}
			}

		} // end loop of vertices
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		if (this.nodalLoadsVisualizable.isOn() && !this.view.getViewState().isInAction()) {
			// Draws supports
			Draw draw;
			ListIterator<Draw> sts = nodalLoadsDraw.listIterator();
			while (sts.hasNext()) {
				draw = sts.next();
				draw.draw(gl);
			}
		}
	}

	/** {@inheritDoc} */
	public void select(Point arg0) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void selectAll() {

	}

	/** {@inheritDoc} */
	public String getLabel() {
		return NodalLoadsComposer.NODAL_LOADS_COMPOSER;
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

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return nodalLoadsVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.nodalLoadsVisualizable = (NodalLoadVisualizable) visualizable;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return this.nodalLoadsVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		this.nodalLoadsVisualizable.setIsOn(isOn);
	}

	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void removeAll() {
		// TODO Auto-generated method stub
	}
	
	/** {@inheritDoc} */
	public HalfEdgeDataStructure getDataStructure() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		// TODO Auto-generated method stub
	}
	
	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		// TODO Auto-generated method stub
	}

}
