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
package br.ufmg.dees.insane.ui.rich.meshJOGL.controller;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.NodalLoadDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.AttributesViewState;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.MeshJOGLViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose the nodal loads.
 * @author Samuel Silva Penna, Carlos Henrique Belem Vilela
 * @since 13 November 2009
 */
public class NodalLoadsComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<NodalLoadDraw> nodalLoadDraw = new ArrayList<NodalLoadDraw>();
	public static final String NODAL_LOADS_COMPOSER = "NODAL_LOADS_COMPOSER";
	private LinkedList<Vertex> vertices;
	private AttributesViewState attributesViewState;
	private MeshJOGLViewState meshViewState;
	private NodalLoadVisualizable nodalLoadVisualizable;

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
		try {
			this.meshViewState = ((MeshJOGLViewState) view.getViewStateJOGL());
			this.nodalLoadVisualizable = meshViewState.getNodalLoadVisualizable();
		} catch (ClassCastException e) {
			this.attributesViewState = ((AttributesViewState) view.getViewStateJOGL());
			this.nodalLoadVisualizable = attributesViewState.getNodalLoadVisualizable();
		}
		this.vertices = vertices;
	}

	/** {@inheritDoc} */

	public void compose() {
//		if (this.nodalLoadVisualizable.isOn() && !this.viewState.isInAction()) {
//			if (((MeshJOGLPrepController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
//				restraintsCompose();
//			} else {
//				restraintsComposeSelection();
//			}
//		}
		nodalLoadsCompose();
	}

	/**
	 * The method compose the NODAL LOADS.
	 */
	private void nodalLoadsCompose() {
//		ViewStateJOGL viewState;
//		
//		try {
//			viewState = meshViewState;
//		} catch (NullPointerException e) {
//			viewState = attributesViewState;
//		}
		
		nodalLoadDraw = new ArrayList<NodalLoadDraw>();
		Vertex vertex = new Vertex();

		Iterator<Vertex> itr = this.vertices.iterator();
		while (itr.hasNext()) {
			vertex = itr.next();
			//if (!viewState.getVertexVisualizable().getInvisibleList().contains(vertex)) {
				boolean rdx = false;
				boolean rdy = false;
				boolean rdz = false;
				boolean rrx = false;
				boolean rry = false;
				boolean rrz = false;

				// adding supports and springs
				if (vertex.getValues().containsKey("NODAL_LOAD-Dx")) {
					rdx = (Boolean) vertex.getValue("NODAL_LOAD-Dx");
				}
				if (vertex.getValues().containsKey("NODAL_LOAD-Dy")) {
					rdy = (Boolean) vertex.getValue("NODAL_LOAD-Dy");
				}
				if (vertex.getValues().containsKey("NODAL_LOAD-Dz")) {
					rdz = (Boolean) vertex.getValue("NODAL_LOAD-Dz");
				}

				if (vertex.getValues().containsKey("NODAL_LOAD-Rx")) {
					rrx = (Boolean) vertex.getValue("NODAL_LOAD-Rx");
				}

				if (vertex.getValues().containsKey("NODAL_LOAD-Ry")) {
					rry = (Boolean) vertex.getValue("NODAL_LOAD-Ry");
				}
				if (vertex.getValues().containsKey("NODAL_LOAD-Rz")) {
					rrz = (Boolean) vertex.getValue("NODAL_LOAD-Rz");
				}

				// RESTRAINT DX
				if (rdx) {
					NodalLoadDraw draw = new NodalLoadDraw.DX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// RESTRAINT DY
				if (rdy) {
					NodalLoadDraw draw = new NodalLoadDraw.DY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// RESTRAINT DZ
				if (rdz) {
					NodalLoadDraw draw = new NodalLoadDraw.DZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// Restraint RX
				if (rrx) {
					NodalLoadDraw draw = new NodalLoadDraw.RX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// Restraint RY
				if (rry) {
					NodalLoadDraw draw = new NodalLoadDraw.RY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// Restraint RZ
				if (rrz) {
					NodalLoadDraw draw = new NodalLoadDraw.RZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}
			//}

		} // end loop of vertices
	}

	/**
	 * The method compose the RESTRAINT.
	 */
	private void restraintsComposeSelection() {
		nodalLoadDraw = new ArrayList<NodalLoadDraw>();
		Vertex vertex = new Vertex();

		Iterator<Vertex> itr = this.vertices.iterator();
		while (itr.hasNext()) {
			vertex = itr.next();
			//if (((MeshJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().contains(vertex)) {
				boolean rdx = false;
				boolean rdy = false;
				boolean rdz = false;
				boolean rrx = false;
				boolean rry = false;
				boolean rrz = false;

				// adding supports and springs
				if (vertex.getValues().containsKey("NODAL_LOAD-Dx")) {
					rdx = (Boolean) vertex.getValue("NODAL_LOAD-Dx");
				}
				if (vertex.getValues().containsKey("NODAL_LOAD-Dy")) {
					rdy = (Boolean) vertex.getValue("NODAL_LOAD-Dy");
				}
				if (vertex.getValues().containsKey("NODAL_LOAD-Dz")) {
					rdz = (Boolean) vertex.getValue("NODAL_LOAD-Dz");
				}

				if (vertex.getValues().containsKey("NODAL_LOAD-Rx")) {
					rrx = (Boolean) vertex.getValue("NODAL_LOAD-Rx");
				}

				if (vertex.getValues().containsKey("NODAL_LOAD-Ry")) {
					rry = (Boolean) vertex.getValue("NODAL_LOAD-Ry");
				}
				if (vertex.getValues().containsKey("NODAL_LOAD-Rz")) {
					rrz = (Boolean) vertex.getValue("NODAL_LOAD-Rz");
				}

				// RESTRAINT DX
				if (rdx) {
					NodalLoadDraw draw = new NodalLoadDraw.DX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// RESTRAINT DY
				if (rdy) {
					NodalLoadDraw draw = new NodalLoadDraw.DY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// RESTRAINT DZ
				if (rdz) {
					NodalLoadDraw draw = new NodalLoadDraw.DZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// Restraint RX
				if (rrx) {
					NodalLoadDraw draw = new NodalLoadDraw.RX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// Restraint RY
				if (rry) {
					NodalLoadDraw draw = new NodalLoadDraw.RY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}

				// Restraint RZ
				if (rrz) {
					NodalLoadDraw draw = new NodalLoadDraw.RZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					nodalLoadDraw.add(draw);
				}
			//}

		} // end loop of vertices
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		//gl.glEnable(GL.GL_BLEND);
		//gl.glBlendFunc(GL.GL_SRC_ALPHA, GL.GL_ONE);
		//if (this.nodalLoadVisualizable.isOn() && !this.view.getViewState().isInAction()) {
			// Draws supports
			NodalLoadDraw draw;
			ListIterator<NodalLoadDraw> sts = nodalLoadDraw.listIterator();
			while (sts.hasNext()) {
				draw = sts.next();
				draw.draw(gl);
			}
		//}
		gl.glDisable(GL.GL_BLEND);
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
		return nodalLoadVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.nodalLoadVisualizable = (NodalLoadVisualizable) visualizable;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return this.nodalLoadVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		this.nodalLoadVisualizable.setIsOn(isOn);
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
