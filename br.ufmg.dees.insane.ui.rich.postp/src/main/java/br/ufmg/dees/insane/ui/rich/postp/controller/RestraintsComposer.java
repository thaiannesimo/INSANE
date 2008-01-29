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
package br.ufmg.dees.insane.ui.rich.postp.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.RestraintsStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.RestraintsDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The class compose the edges.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class RestraintsComposer implements Composable {

	private IView view;
	private ArrayList<Draw> restraintsDraw = new ArrayList<Draw>();
	private ArrayList<Draw> restraintsOnMeshStateDraw = new ArrayList<Draw>();
	public static final String RESTRAINTS_COMPOSER = "RESTRAINTS_COMPOSER";
	private LinkedList<Vertex> vertices;
	private PostpViewState postpViewState;
	private RestraintsVisualizable restraintsVisualizable;
	private RestraintsStateVisualizable restraintsStateVisualizable;
	private MeshVisualizable meshVisualizable;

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
	public RestraintsComposer(IView view, LinkedList<Vertex> vertices) {
		this.view = view;
		this.postpViewState = ((PostpViewState) view.getViewState());
		this.restraintsVisualizable = ((PostpViewState) view.getViewState()).getRestraintsVisualizable();
		this.restraintsStateVisualizable = ((PostpViewState) view.getViewState()).getRestraintsStateVisualizable();
		this.meshVisualizable = ((PostpViewState) view.getViewState()).getMeshVisualizable();
		this.vertices = vertices;
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {
		if (this.restraintsVisualizable.isOn() && !this.postpViewState.isInAction()) {
			if (((PostpController) view.getController()).getVisibleVerticesList().size() == 0) {
				restraintsCompose();
			} else {
				restraintsComposeSelection();
			}
		}

		if (this.meshVisualizable.isMeshStateOnOff() && this.restraintsStateVisualizable.isOn() && !this.postpViewState.isInAction()) {
			if (((PostpController) view.getController()).getVisibleVerticesList().size() == 0) {
				restraintsOnMeshStateCompose();
			} else {
				restraintsOnMeshStateComposeSelection();
			}
		}

	}

	/**
	 * The method compose the restraints.
	 */
	private void restraintsCompose() {
		restraintsDraw = new ArrayList<Draw>();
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
				if (vertex.getValues().containsKey("RESTRAINTS-Dx")) {
					rdx = (Boolean) vertex.getValue("RESTRAINTS-Dx");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Dy")) {
					rdy = (Boolean) vertex.getValue("RESTRAINTS-Dy");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Dz")) {
					rdz = (Boolean) vertex.getValue("RESTRAINTS-Dz");
				}

				if (vertex.getValues().containsKey("RESTRAINTS-Rx")) {
					rrx = (Boolean) vertex.getValue("RESTRAINTS-Rx");
				}

				if (vertex.getValues().containsKey("RESTRAINTS-Ry")) {
					rry = (Boolean) vertex.getValue("RESTRAINTS-Ry");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Rz")) {
					rrz = (Boolean) vertex.getValue("RESTRAINTS-Rz");
				}

				// Restraints DX
				if (rdx) {
					Draw draw = new RestraintsDraw.DX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraints DY
				if (rdy) {
					Draw draw = new RestraintsDraw.DY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraints DZ
				if (rdz) {
					Draw draw = new RestraintsDraw.DZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RX
				if (rrx) {
					Draw draw = new RestraintsDraw.RX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RY
				if (rry) {
					Draw draw = new RestraintsDraw.RY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RZ
				if (rrz) {
					Draw draw = new RestraintsDraw.RZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}
			}

		} // end loop of vertices
	}

	/**
	 * The method compose the restraints.
	 */
	private void restraintsComposeSelection() {
		restraintsDraw = new ArrayList<Draw>();
		Vertex vertex = new Vertex();

		Iterator<Vertex> itr = this.vertices.iterator();
		while (itr.hasNext()) {
			vertex = itr.next();
			if (((PostpController) view.getController()).getVisibleVerticesList().contains(vertex)) {
				boolean rdx = false;
				boolean rdy = false;
				boolean rdz = false;
				boolean rrx = false;
				boolean rry = false;
				boolean rrz = false;

				// adding supports and springs
				if (vertex.getValues().containsKey("RESTRAINTS-Dx")) {
					rdx = (Boolean) vertex.getValue("RESTRAINTS-Dx");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Dy")) {
					rdy = (Boolean) vertex.getValue("RESTRAINTS-Dy");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Dz")) {
					rdz = (Boolean) vertex.getValue("RESTRAINTS-Dz");
				}

				if (vertex.getValues().containsKey("RESTRAINTS-Rx")) {
					rrx = (Boolean) vertex.getValue("RESTRAINTS-Rx");
				}

				if (vertex.getValues().containsKey("RESTRAINTS-Ry")) {
					rry = (Boolean) vertex.getValue("RESTRAINTS-Ry");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Rz")) {
					rrz = (Boolean) vertex.getValue("RESTRAINTS-Rz");
				}

				// Restraints DX
				if (rdx) {
					Draw draw = new RestraintsDraw.DX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraints DY
				if (rdy) {
					Draw draw = new RestraintsDraw.DY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraints DZ
				if (rdz) {
					Draw draw = new RestraintsDraw.DZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RX
				if (rrx) {
					Draw draw = new RestraintsDraw.RX(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RY
				if (rry) {
					Draw draw = new RestraintsDraw.RY(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RZ
				if (rrz) {
					Draw draw = new RestraintsDraw.RZ(vertex.getCoords(), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}
			}

		} // end loop of vertices
	}

	/**
	 * The method compose the restraints on mesh state.
	 */
	private void restraintsOnMeshStateCompose() {
		restraintsOnMeshStateDraw = new ArrayList<Draw>();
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
				if (vertex.getValues().containsKey("RESTRAINTS-Dx")) {
					rdx = (Boolean) vertex.getValue("RESTRAINTS-Dx");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Dy")) {
					rdy = (Boolean) vertex.getValue("RESTRAINTS-Dy");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Dz")) {
					rdz = (Boolean) vertex.getValue("RESTRAINTS-Dz");
				}

				if (vertex.getValues().containsKey("RESTRAINTS-Rx")) {
					rrx = (Boolean) vertex.getValue("RESTRAINTS-Rx");
				}

				if (vertex.getValues().containsKey("RESTRAINTS-Ry")) {
					rry = (Boolean) vertex.getValue("RESTRAINTS-Ry");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Rz")) {
					rrz = (Boolean) vertex.getValue("RESTRAINTS-Rz");
				}

				double xv = 0.0;
				double yv = 0.0;
				double zv = 0.0;

				if (vertex.getKeys().contains(meshVisualizable.getXKey())) {
					xv = vertex.getCoords().getX() + ((Double) vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
				}
				if (vertex.getKeys().contains(meshVisualizable.getYKey())) {
					yv = vertex.getCoords().getY() + ((Double) vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
				}
				if (vertex.getKeys().contains(meshVisualizable.getZKey())) {
					zv = vertex.getCoords().getZ() + ((Double) vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();
				}

				// Restraints DX
				if (rdx) {
					Draw draw = new RestraintsDraw.DX(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraints DY
				if (rdy) {
					Draw draw = new RestraintsDraw.DY(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraints DZ
				if (rdz) {
					Draw draw = new RestraintsDraw.DZ(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RX
				if (rrx) {
					Draw draw = new RestraintsDraw.RX(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RY
				if (rry) {
					Draw draw = new RestraintsDraw.RY(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RZ
				if (rrz) {
					Draw draw = new RestraintsDraw.RZ(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}
			}

		} // end loop of vertices

	}

	/**
	 * The method compose the restraints on mesh state.
	 */
	private void restraintsOnMeshStateComposeSelection() {
		restraintsOnMeshStateDraw = new ArrayList<Draw>();
		Vertex vertex = new Vertex();
		if (((PostpController) view.getController()).getVisibleVerticesList().contains(vertex)) {
			Iterator<Vertex> itr = this.vertices.iterator();
			while (itr.hasNext()) {
				vertex = itr.next();
				boolean rdx = false;
				boolean rdy = false;
				boolean rdz = false;
				boolean rrx = false;
				boolean rry = false;
				boolean rrz = false;

				// adding supports and springs
				if (vertex.getValues().containsKey("RESTRAINTS-Dx")) {
					rdx = (Boolean) vertex.getValue("RESTRAINTS-Dx");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Dy")) {
					rdy = (Boolean) vertex.getValue("RESTRAINTS-Dy");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Dz")) {
					rdz = (Boolean) vertex.getValue("RESTRAINTS-Dz");
				}

				if (vertex.getValues().containsKey("RESTRAINTS-Rx")) {
					rrx = (Boolean) vertex.getValue("RESTRAINTS-Rx");
				}

				if (vertex.getValues().containsKey("RESTRAINTS-Ry")) {
					rry = (Boolean) vertex.getValue("RESTRAINTS-Ry");
				}
				if (vertex.getValues().containsKey("RESTRAINTS-Rz")) {
					rrz = (Boolean) vertex.getValue("RESTRAINTS-Rz");
				}

				double xv = 0.0;
				double yv = 0.0;
				double zv = 0.0;

				if (vertex.getKeys().contains(meshVisualizable.getXKey())) {
					xv = vertex.getCoords().getX() + ((Double) vertex.getValue(meshVisualizable.getXKey())).doubleValue() * meshVisualizable.getXScale();
				}
				if (vertex.getKeys().contains(meshVisualizable.getYKey())) {
					yv = vertex.getCoords().getY() + ((Double) vertex.getValue(meshVisualizable.getYKey())).doubleValue() * meshVisualizable.getYScale();
				}
				if (vertex.getKeys().contains(meshVisualizable.getZKey())) {
					zv = vertex.getCoords().getZ() + ((Double) vertex.getValue(meshVisualizable.getZKey())).doubleValue() * meshVisualizable.getZScale();
				}

				// Restraints DX
				if (rdx) {
					Draw draw = new RestraintsDraw.DX(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraints DY
				if (rdy) {
					Draw draw = new RestraintsDraw.DY(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraints DZ
				if (rdz) {
					Draw draw = new RestraintsDraw.DZ(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RX
				if (rrx) {
					Draw draw = new RestraintsDraw.RX(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RY
				if (rry) {
					Draw draw = new RestraintsDraw.RY(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}

				// Restraint RZ
				if (rrz) {
					Draw draw = new RestraintsDraw.RZ(new IPoint3d(xv, yv, zv), this.view, vertex);
					draw.setRepresents(vertex);
					restraintsDraw.add(draw);
				}
			}

		} // end loop of vertices

	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		if (this.restraintsVisualizable.isOn() && !this.view.getViewState().isInAction()) {
			// Draws supports
			Draw draw;
			g.setColor(Color.GREEN);
			g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			ListIterator<Draw> sts = restraintsDraw.listIterator();
			while (sts.hasNext()) {
				draw = sts.next();
				draw.draw(g);
			}
		}

		if (this.restraintsStateVisualizable.isOn() && !this.postpViewState.isInAction()) {
			// Draws supports
			Draw draw;
			g.setColor(Color.GREEN);
			g.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			ListIterator<Draw> sts = restraintsOnMeshStateDraw.listIterator();
			while (sts.hasNext()) {
				draw = sts.next();
				draw.draw(g);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void select(Point arg0) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {

	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return RestraintsComposer.RESTRAINTS_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void unSelectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return restraintsVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.restraintsVisualizable = (RestraintsVisualizable) visualizable;

	}

}
