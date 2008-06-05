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
package br.ufmg.dees.insane.ui.rich.geo.controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Locale;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The vertex composer for the Mesh/FEM model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/10/2007
 * @version 20/12/2007
 */
public class VertexComposer implements Composable {

	private IView				view;
	private PrepModel			prepModel;
	private ArrayList<Draw>		pointsDrawList;
	private VertexVisualizable	vertexViewState;
	public static final String	VERTEX_COMPOSER	= "VERTEX_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public VertexComposer() {
	}

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param view The view.
	 * @param mdl The PrepModel.
	 */
	public VertexComposer(IView view, PrepModel mdl) {
		this.view = view;
		this.prepModel = mdl;
		this.vertexViewState = ((PrepViewState) view.getViewState()).getVertexVisualizable();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void compose() {
		pointsDrawList = new ArrayList<Draw>();

		PlanarSubdivision plnSub = prepModel.getDataStructure().getPlanarSubdivision();

		ListIterator<Vertex> itr = plnSub.getVertexList().listIterator();
		while (itr.hasNext()) {
			Vertex vert = itr.next();
			if (!this.vertexViewState.getInvisibleList().contains(vert)) {
				Point p = InquiryView.getPointTransformed(this.view, vert.getCoords());
				int size = this.vertexViewState.getMarkSize();
				byte type = this.vertexViewState.getMarkType();
				MarkDraw mark = new MarkDraw(p, "", size, (byte) 1, type, vert);
				if (view.getController().getSelection().contains(vert)) {
					mark.setSelected(true);
				}
				pointsDrawList.add(mark);
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		NumberFormat nf;
		nf = NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(2);
		nf.setMinimumFractionDigits(2);

		ListIterator<Draw> pts = pointsDrawList.listIterator();
		while (pts.hasNext()) {
			MarkDraw mark = (MarkDraw) pts.next();
			Vertex vert = (Vertex) mark.getRepresents();

			if (this.vertexViewState.isLabelOn()) {
				mark.setLabelOn(true);
				mark.setLabel(vert.getId());
				mark.setLabelSize(vertexViewState.getLabelSize());
				mark.setLabelFont(vertexViewState.getLabelFontType());
				mark.setLabelStyle(vertexViewState.getLabelStyle());
				mark.setLabelColor(vertexViewState.getLabelColor());
			} else {
				mark.setLabelOn(false);
			}
			mark.setMarkColor(vertexViewState.getColor());
			mark.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			mark.draw(g);
			if (view.getController().getSelection().contains(vert)) {
				mark.setSelected(true);
			}

			if (this.vertexViewState.isCoordsOn()) {
				StringDraw label = new StringDraw();
				IPoint3d p3d = vert.getCoords();

				label.setString(" (" + nf.format(p3d.getX()) + "," + nf.format(p3d.getY()) + "," + nf.format(p3d.getZ()) + ")");
				label.setFontSize(vertexViewState.getLabelSize());
				label.setCentre(mark.getLocation());
				label.setLocation(new Point(mark.getLocation().x, mark.getLocation().y + 20));
				Draw drawLbl = label;
				drawLbl.draw(g);
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void select(Point p) {
		ArrayList<Object> selections = this.view.getController().getSelection();

		if (vertexViewState.isSelectable()) {
			ListIterator<Draw> pts = pointsDrawList.listIterator();
			while (pts.hasNext()) {
				Draw draw = pts.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						int index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void selectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();

		ListIterator<Draw> itr = pointsDrawList.listIterator();
		while (itr.hasNext()) {
			Draw draw = itr.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void deSelectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();

		ListIterator<Draw> pts = pointsDrawList.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
		}

		selections.clear();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public String getLabel() {
		return VertexComposer.VERTEX_COMPOSER;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 2d point.
	 * @param p2d The Point2D.
	 * @return false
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
		IPoint3d pt;
		PlanarSubdivision plnSub = prepModel.getDataStructure().getPlanarSubdivision();
		ListIterator<Vertex> itr = plnSub.getVertexList().listIterator();
		while (itr.hasNext()) {
			pt = (itr.next()).getCoords();
			if ((pt.getX() == p3d.getX()) & (pt.getY() == p3d.getY()) & (pt.getZ() == p3d.getZ())) {
				return true;
			}
		}
		return false;
	}

// ****************************************************************************

	/**
	 * @return the pointsDrawList
	 */
	public ArrayList<Draw> getPointsDrawList() {
		return pointsDrawList;
	}

	/**
	 * {@inheritDoc}
	 */
	public Visualizable getVisualizable() {
		return vertexViewState;
	}

	/**
	 * {@inheritDoc}
	 */
	public void setVisualizable(Visualizable visualizable) {
		this.vertexViewState = (VertexVisualizable) visualizable;

	}

// ****************************************************************************
}
