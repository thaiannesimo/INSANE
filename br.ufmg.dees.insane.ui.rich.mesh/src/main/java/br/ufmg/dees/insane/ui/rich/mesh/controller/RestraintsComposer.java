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
package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.RestraintsDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;

/**
 * The vertex composer for the Mesh/FEM model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/10/2007
 * @version 09/01/2008
 */

public class RestraintsComposer implements Composable {

	private IView					view;
	private MeshPrepModel			meshPrepModel;
	private ArrayList<Draw>			restraintsDrawList;
	private RestraintsVisualizable	restraintsVisualizable;
	public static final String		RESTRAINTS_COMPOSER	= "RESTRAINTS_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public RestraintsComposer() {
	}

// ****************************************************************************

	/**
	 * This constructor receives the view and the meshModel.
	 * @param view The IView
	 * @param mdl The MeshPrepModel
	 */
	public RestraintsComposer(IView view, MeshPrepModel mdl) {
		this.view = view;
		this.meshPrepModel = mdl;
		this.restraintsVisualizable = view.getViewState().getRestraintsVisualizable();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void compose() {
		restraintsDrawList = new ArrayList<Draw>();

		PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();

		Draw draw;
		ListIterator<Vertex> itrNode = plnSub.getVertexList().listIterator();
		while (itrNode.hasNext()) {
			Vertex node = itrNode.next();
			BooleanPointValues restraints = (BooleanPointValues) node.getValue("RESTRAINTS");
			if (restraints != null) {
				IPoint3d p3d = node.getCoords();

				if (restraints.getBooleanPointValue(0)) {
					draw = new RestraintsDraw.DX(p3d, this.view, node);
					draw.setRepresents(node);
					restraintsDrawList.add(draw);
				}
				if (restraints.getBooleanPointValue(1)) {
					draw = new RestraintsDraw.DY(p3d, this.view, node);
					draw.setRepresents(node);
					restraintsDrawList.add(draw);
				}
				if (restraints.getBooleanPointValue(2)) {
					draw = new RestraintsDraw.DZ(p3d, this.view, node);
					draw.setRepresents(node);
					restraintsDrawList.add(draw);
				}
				if (restraints.getBooleanPointValue(3)) {
					draw = new RestraintsDraw.RX(p3d, this.view, node);
					draw.setRepresents(node);
					restraintsDrawList.add(draw);
				}
				if (restraints.getBooleanPointValue(4)) {
					draw = new RestraintsDraw.RY(p3d, this.view, node);
					draw.setRepresents(node);
					restraintsDrawList.add(draw);
				}
				if (restraints.getBooleanPointValue(5)) {
					draw = new RestraintsDraw.RZ(p3d, this.view, node);
					draw.setRepresents(node);
					restraintsDrawList.add(draw);
				}
			}
		} // while

	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		g.setColor(Color.GREEN);
		g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		ListIterator<Draw> rts = restraintsDrawList.listIterator();
		while (rts.hasNext()) {
			Draw restraintsDraw = rts.next();
			restraintsDraw.draw(g);
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void select(Point p) {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void selectAll() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void deSelectAll() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public String getLabel() {
		return RestraintsComposer.RESTRAINTS_COMPOSER;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 2d point.
	 * @param p2d The 2d point.
	 * @return false.
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 3d point.
	 * @param p3d The IPoint3d.
	 * @return false
	 */
	public boolean contains(IPoint3d p3d) {
		return false;
	}

// ****************************************************************************

	/**
	 * @return the restraintsDrawList
	 */
	public ArrayList<Draw> getRestraintsDrawList() {
		return restraintsDrawList;
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return restraintsVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.restraintsVisualizable = (RestraintsVisualizable) visualizable;

	}

// ****************************************************************************
}
