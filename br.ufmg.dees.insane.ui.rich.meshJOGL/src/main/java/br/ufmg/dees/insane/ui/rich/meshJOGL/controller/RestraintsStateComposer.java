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

import br.ufmg.dees.insane.commons.visualizable.RestraintsStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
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
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class RestraintsStateComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<RestraintsDraw> restraintsOnMeshStateDraw = new ArrayList<RestraintsDraw>();
	public static final String RESTRAINTS_STATE_COMPOSER = "RESTRAINTS_STATE_COMPOSER";
	private LinkedList<Vertex> vertices;
	private AttributesViewState attributesViewState;
	private MeshJOGLViewState meshViewState;
	private RestraintsStateVisualizable restraintsStateVisualizable;
	//private MeshVisualizable meshVisualizable;

	/**
	 * The Constructor method for this class.
	 */
	public RestraintsStateComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param vertices the vertices
	 */
	public RestraintsStateComposer(IViewJOGL view, LinkedList<Vertex> vertices) {
		this.view = view;
		try {
			this.meshViewState = ((MeshJOGLViewState) view.getViewStateJOGL());
			this.restraintsStateVisualizable = meshViewState.getRestraintsStateVisualizable();
		} catch (ClassCastException e) {
			this.attributesViewState = ((AttributesViewState) view.getViewStateJOGL());
			this.restraintsStateVisualizable = attributesViewState.getRestraintsStateVisualizable();
		}
		//this.meshVisualizable = viewState.getMeshVisualizable();
		this.vertices = vertices;
	}

	/** {@inheritDoc} */
	public void compose() {
		//if (this.meshVisualizable.isMeshStateOnOff() && this.restraintsStateVisualizable.isOn() && !this.postpViewState.isInAction()) {
		//	if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
		//		restraintsOnMeshStateCompose();
		//	} else {
		//		restraintsOnMeshStateComposeSelection();
		//	}
		//}
		restraintsOnMeshStateCompose();
	}

	/**
	 * The method compose the RESTRAINT on mesh state.
	 */
	private void restraintsOnMeshStateCompose() {
//		ViewStateJOGL viewState;
//		
//		try {
//			viewState = meshViewState;
//		} catch (NullPointerException e) {
//			viewState = attributesViewState;
//		}
		
		restraintsOnMeshStateDraw = new ArrayList<RestraintsDraw>();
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

				double xv = 0.0;
				double yv = 0.0;
				double zv = 0.0;

//				if (vertex.getKeys().contains(meshVisualizable.getXKey())) {
//					xv = vertex.getCoords().getX() + ((Double) vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
//				}
//				if (vertex.getKeys().contains(meshVisualizable.getYKey())) {
//					yv = vertex.getCoords().getY() + ((Double) vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
//				}
//				if (vertex.getKeys().contains(meshVisualizable.getZKey())) {
//					zv = vertex.getCoords().getZ() + ((Double) vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();
//				}

//				xv = vertex.getCoords().getX() + ((Double) vertex.getValue("Fx")).doubleValue() * 3.0;
//				yv = vertex.getCoords().getY() + ((Double) vertex.getValue("Fy")).doubleValue() * 3.0;
//				zv = vertex.getCoords().getZ() + ((Double) vertex.getValue("Fz")).doubleValue() * 3.0;
				
				xv = vertex.getCoords().getX() + 3.0;
				yv = vertex.getCoords().getY() + 3.0;
				zv = vertex.getCoords().getZ() + 3.0;
				
				// RESTRAINT DX
				if (rdx) {
					RestraintsDraw draw = new RestraintsDraw.DX(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsOnMeshStateDraw.add(draw);
				}

				// RESTRAINT DY
				if (rdy) {
					RestraintsDraw draw = new RestraintsDraw.DY(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsOnMeshStateDraw.add(draw);
				}

				// RESTRAINT DZ
				if (rdz) {
					RestraintsDraw draw = new RestraintsDraw.DZ(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsOnMeshStateDraw.add(draw);
				}

				// Restraint RX
				if (rrx) {
					RestraintsDraw draw = new RestraintsDraw.RX(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsOnMeshStateDraw.add(draw);
				}

				// Restraint RY
				if (rry) {
					RestraintsDraw draw = new RestraintsDraw.RY(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsOnMeshStateDraw.add(draw);
				}

				// Restraint RZ
				if (rrz) {
					RestraintsDraw draw = new RestraintsDraw.RZ(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsOnMeshStateDraw.add(draw);
				}
			//}

		} // end loop of vertices

	}

//	/**
//	 * The method compose the RESTRAINT on mesh state.
//	 */
//	private void restraintsOnMeshStateComposeSelection() {
//		restraintsOnMeshStateDraw = new ArrayList<RestraintsDraw>();
//		Vertex vertex = new Vertex();
//		//if (((MeshJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().contains(vertex)) {
//			Iterator<Vertex> itr = this.vertices.iterator();
//			while (itr.hasNext()) {
//				vertex = itr.next();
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
//				double xv = 0.0;
//				double yv = 0.0;
//				double zv = 0.0;
//
////				if (vertex.getKeys().contains(meshVisualizable.getXKey())) {
////					xv = vertex.getCoords().getX() + ((Double) vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
////				}
////				if (vertex.getKeys().contains(meshVisualizable.getYKey())) {
////					yv = vertex.getCoords().getY() + ((Double) vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
////				}
////				if (vertex.getKeys().contains(meshVisualizable.getZKey())) {
////					zv = vertex.getCoords().getZ() + ((Double) vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();
////				}
//
//				// RESTRAINT DX
//				if (rdx) {
//					RestraintsDraw draw = new RestraintsDraw.DX(new IPoint3d(xv, yv, zv), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsOnMeshStateDraw.add(draw);
//				}
//
//				// RESTRAINT DY
//				if (rdy) {
//					RestraintsDraw draw = new RestraintsDraw.DY(new IPoint3d(xv, yv, zv), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsOnMeshStateDraw.add(draw);
//				}
//
//				// RESTRAINT DZ
//				if (rdz) {
//					RestraintsDraw draw = new RestraintsDraw.DZ(new IPoint3d(xv, yv, zv), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsOnMeshStateDraw.add(draw);
//				}
//
//				// Restraint RX
//				if (rrx) {
//					RestraintsDraw draw = new RestraintsDraw.RX(new IPoint3d(xv, yv, zv), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsOnMeshStateDraw.add(draw);
//				}
//
//				// Restraint RY
//				if (rry) {
//					RestraintsDraw draw = new RestraintsDraw.RY(new IPoint3d(xv, yv, zv), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsOnMeshStateDraw.add(draw);
//				}
//
//				// Restraint RZ
//				if (rrz) {
//					RestraintsDraw draw = new RestraintsDraw.RZ(new IPoint3d(xv, yv, zv), this.view, vertex);
//					draw.setRepresents(vertex);
//					restraintsOnMeshStateDraw.add(draw);
//				}
//			//}
//
//		} // end loop of vertices
//
//	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		gl.glEnable(GL.GL_BLEND);
		gl.glBlendFunc(GL.GL_SRC_ALPHA, GL.GL_ONE);
		//if (this.restraintsStateVisualizable.isOn() && !this.view.getViewState().isInAction()) {
			// Draws supports
			Draw draw;
			ListIterator<RestraintsDraw> sts = restraintsOnMeshStateDraw.listIterator();
			while (sts.hasNext()) {
				draw = sts.next();
				draw.draw(gl);
			}
		///}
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
		return RestraintsStateComposer.RESTRAINTS_STATE_COMPOSER;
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
		return restraintsStateVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.restraintsStateVisualizable = (RestraintsStateVisualizable) visualizable;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return restraintsStateVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		restraintsStateVisualizable.setIsOn(isOn);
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
