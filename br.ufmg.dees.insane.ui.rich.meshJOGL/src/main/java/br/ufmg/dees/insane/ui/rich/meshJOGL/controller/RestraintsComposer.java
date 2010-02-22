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

import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.RestraintsDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.AttributesViewState;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.MeshJOGLViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose the edges.
 * @author Samuel Silva Penna, Carlos Belem
 * @since September 2007
 */
public class RestraintsComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<RestraintsDraw> restraintsDraw = new ArrayList<RestraintsDraw>();
	public static final String RESTRAINTS_COMPOSER = "RESTRAINTS_COMPOSER";
	private LinkedList<Vertex> vertices;
	private AttributesViewState attributesViewState;
	private MeshJOGLViewState meshViewState;
	private RestraintsVisualizable restraintsVisualizable;

	/**
	 * The Constructor method for this class.
	 */
	public RestraintsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param vertices the vertices
	 */
	public RestraintsComposer(IViewJOGL view, LinkedList<Vertex> vertices) {
		this.view = view;
		try {
			this.meshViewState = ((MeshJOGLViewState) view.getViewStateJOGL());
			this.restraintsVisualizable = meshViewState.getRestraintsVisualizable();
		} catch (ClassCastException e) {
			this.attributesViewState = ((AttributesViewState) view.getViewStateJOGL());
			this.restraintsVisualizable = attributesViewState.getRestraintsVisualizable();
		}
		this.vertices = vertices;
	}

	/** {@inheritDoc} */

	public void compose() {
//		if (this.restraintsVisualizable.isOn() && !this.viewState.isInAction()) {
//			if (((MeshJOGLPrepController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
//				restraintsCompose();
//			} else {
//				restraintsComposeSelection();
//			}
//		}
		if (this.restraintsVisualizable.isOn()) {
			restraintsCompose();
		}
	}

	/**
	 * The method composes the RESTRAINT.
	 */
	private void restraintsCompose() {
//		ViewStateJOGL viewState;
//		
//		try {
//			viewState = meshViewState;
//		} catch (NullPointerException e) {
//			viewState = attributesViewState;
//		}
		
		restraintsDraw = new ArrayList<RestraintsDraw>();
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

				if (vertex.getValues().containsKey("RESTRAINT-Dx")) {
					rdx = (Boolean) vertex.getValue("RESTRAINT-Dx");
				}

				if (vertex.getValues().containsKey("RESTRAINT-Dy")) {
					rdy = (Boolean) vertex.getValue("RESTRAINT-Dy");
				}
				
				if (vertex.getValues().containsKey("RESTRAINT-Dz")) {
					rdz = (Boolean) vertex.getValue("RESTRAINT-Dz");
				}

				if (vertex.getValues().containsKey("RESTRAINT-Rx")) {
					rrx = (Boolean) vertex.getValue("RESTRAINT-Rx");
				}

				if (vertex.getValues().containsKey("RESTRAINT-Ry")) {
					rry = (Boolean) vertex.getValue("RESTRAINT-Ry");
				}
				if (vertex.getValues().containsKey("RESTRAINT-Rz")) {
					rrz = (Boolean) vertex.getValue("RESTRAINT-Rz");
				}

				// RESTRAINT DX
				if (rdx) {
					RestraintsDraw draw = new RestraintsDraw.DX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// RESTRAINT DY
				if (rdy) {
					RestraintsDraw draw = new RestraintsDraw.DY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// RESTRAINT DZ
				if (rdz) {
					RestraintsDraw draw = new RestraintsDraw.DZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RX
				if (rrx) {
					RestraintsDraw draw = new RestraintsDraw.RX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RY
				if (rry) {
					RestraintsDraw draw = new RestraintsDraw.RY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RZ
				if (rrz) {
					RestraintsDraw draw = new RestraintsDraw.RZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}
			//}

		} // end loop of vertices
	}

//	/**
//	 * The method compose the RESTRAINT.
//	 */
//	private void restraintsComposeSelection() {
//		restraintsDraw = new ArrayList<RestraintsDraw>();
//		Vertex vertex = new Vertex();
//
//		Iterator<Vertex> itr = this.vertices.iterator();
//		while (itr.hasNext()) {
//			vertex = itr.next();
//			//if (((MeshJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().contains(vertex)) {
//				boolean rdx = false;
//				boolean rdy = false;
//				boolean rdz = false;
//				boolean rrx = false;
//				boolean rry = false;
//				boolean rrz = false;
//
//				// adding supports and springs
//				if (vertex.getValues().containsKey("RESTRAINT-Dx")) {
//					rdx = (Boolean) vertex.getValue("RESTRAINT-Dx");
//				}
//				if (vertex.getValues().containsKey("RESTRAINT-Dy")) {
//					rdy = (Boolean) vertex.getValue("RESTRAINT-Dy");
//				}
//				if (vertex.getValues().containsKey("RESTRAINT-Dz")) {
//					rdz = (Boolean) vertex.getValue("RESTRAINT-Dz");
//				}
//
//				if (vertex.getValues().containsKey("RESTRAINT-Rx")) {
//					rrx = (Boolean) vertex.getValue("RESTRAINT-Rx");
//				}
//
//				if (vertex.getValues().containsKey("RESTRAINT-Ry")) {
//					rry = (Boolean) vertex.getValue("RESTRAINT-Ry");
//				}
//				if (vertex.getValues().containsKey("RESTRAINT-Rz")) {
//					rrz = (Boolean) vertex.getValue("RESTRAINT-Rz");
//				}
//
//				// RESTRAINT DX
//				if (rdx) {
//					RestraintsDraw draw = new RestraintsDraw.DX(vertex.getCoords(), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsDraw.add(draw);
//				}
//
//				// RESTRAINT DY
//				if (rdy) {
//					RestraintsDraw draw = new RestraintsDraw.DY(vertex.getCoords(), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsDraw.add(draw);
//				}
//
//				// RESTRAINT DZ
//				if (rdz) {
//					RestraintsDraw draw = new RestraintsDraw.DZ(vertex.getCoords(), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsDraw.add(draw);
//				}
//
//				// Restraint RX
//				if (rrx) {
//					RestraintsDraw draw = new RestraintsDraw.RX(vertex.getCoords(), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsDraw.add(draw);
//				}
//
//				// Restraint RY
//				if (rry) {
//					RestraintsDraw draw = new RestraintsDraw.RY(vertex.getCoords(), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsDraw.add(draw);
//				}
//
//				// Restraint RZ
//				if (rrz) {
//					RestraintsDraw draw = new RestraintsDraw.RZ(vertex.getCoords(), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsDraw.add(draw);
//				}
//			//}
//
//		} // end loop of vertices
//	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		//gl.glEnable(GL.GL_BLEND);
		//gl.glBlendFunc(GL.GL_SRC_ALPHA, GL.GL_ONE);
		//if (this.restraintsVisualizable.isOn() && !this.view.getViewState().isInAction()) {
			// Draws supports
			RestraintsDraw draw;
			ListIterator<RestraintsDraw> sts = restraintsDraw.listIterator();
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
		return RestraintsComposer.RESTRAINTS_COMPOSER;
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
		return restraintsVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.restraintsVisualizable = (RestraintsVisualizable) visualizable;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return this.restraintsVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		this.restraintsVisualizable.setIsOn(isOn);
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
