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
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.DegenerationVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The class compose the degenerations.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class DegenerationComposer implements Composable {

	private IView view;
	private ArrayList<Draw> degenerationDraw = new ArrayList<Draw>();
	public static final String DEGENERATION_COMPOSER = "DEGENERATION_COMPOSER";
	private LinkedList<Vertex> degenerations;
	private DegenerationVisualizable degenerationVisualizable;
	private NumberFormat nf;

	/**
	 * The Default constructor.
	 */
	public DegenerationComposer() {

	}

	/**
	 * The constructor method for the degeneration view.
	 * @param view The view of this controller
	 * @param vertices The vertices list that is associated with the degeneration.
	 */
	public DegenerationComposer(IView view, LinkedList<Vertex> vertices) {
		this.view = view;
		this.degenerations = vertices;
		this.degenerationVisualizable = ((PostpViewState) view.getViewState()).getDegenerationVisualizable();
	}

	/** {@inheritDoc} */

	public void compose() {
		if (degenerationVisualizable.isOn()) {
			if (((PostpController) view.getController()).getVisibleVerticesList().size() == 0) {
				composeDegenenrationDraw();
			} else {
				composeDegenenrationSelection();
			}
		}
	}

	/**
	 * The method compose the degeneration draw.
	 */
	private void composeDegenenrationDraw() {
		degenerationDraw = new ArrayList<Draw>();
		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		for (int i = 0; i < this.degenerations.size(); i++) {
			Vertex dg = this.degenerations.get(i);
			if (!degenerationVisualizable.getInvisibleList().contains(dg)) {
				IMatrix pt = new IMatrix(1, 4);
				pt.setElement(0, 0, (dg.getCoords()).getX());
				pt.setElement(0, 1, (dg.getCoords()).getY());
				pt.setElement(0, 2, (dg.getCoords()).getZ());
				pt.setElement(0, 3, 1);
				pt.mul(m);

				double x = pt.getElement(0, 0);
				double y = pt.getElement(0, 1);
				// double z = pt.getElement(0,2);
				MarkDraw point = new MarkDraw(((PostpView) this.view).getDrawingArea().getViewPoint(x, y), "POINT", 3, (byte) 1, (byte) 10, this.degenerations.get(i));
				point.setRepresents(this.degenerations.get(i));
				degenerationDraw.add(point);
			}
		}
	}

	/**
	 * The method compose the degeneration draw.
	 */
	private void composeDegenenrationSelection() {
		degenerationDraw = new ArrayList<Draw>();
		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		for (int i = 0; i < this.degenerations.size(); i++) {
			Vertex dg = this.degenerations.get(i);
			if (((PostpController) view.getController()).getVisibleVerticesList().contains(dg)) {
				IMatrix pt = new IMatrix(1, 4);
				pt.setElement(0, 0, (dg.getCoords()).getX());
				pt.setElement(0, 1, (dg.getCoords()).getY());
				pt.setElement(0, 2, (dg.getCoords()).getZ());
				pt.setElement(0, 3, 1);
				pt.mul(m);

				double x = pt.getElement(0, 0);
				double y = pt.getElement(0, 1);
				// double z = pt.getElement(0,2);
				MarkDraw point = new MarkDraw(((PostpView) this.view).getDrawingArea().getViewPoint(x, y), "POINT", 3, (byte) 1, (byte) 10, this.degenerations.get(i));
				point.setRepresents(this.degenerations.get(i));
				degenerationDraw.add(point);
			}
		}
	}

	/** {@inheritDoc} */

	public void draw(Graphics2D g) {
		if (this.degenerationVisualizable.isOn() && !this.view.getViewState().isInAction()) {
			degenerationsDraw(g);
		}
	}

	/**
	 * The method draws the degeneration.
	 * @param g The java graphics 2D.
	 */
	private void degenerationsDraw(Graphics2D g) {
		nf = NumberFormat.getNumberInstance();
		// Drawing the gaussMarks
		g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Color.CYAN);
		for (int i = 0; i < this.degenerationDraw.size(); i++) {

			Vertex dg = this.degenerations.get(i);
			MarkDraw gaussMark = ((MarkDraw) degenerationDraw.get(i));
			if (dg.valuesContainsKey("Used for Crack Direction Computation")) {
				if (dg.getValue("Used for Crack Direction Computation").equals(true)) {
					gaussMark.setMarkColor(Color.BLUE);
				}
			} else {
				gaussMark.setMarkColor(Color.WHITE);
			}
			gaussMark.setType(MarkDraw.POINT);

			if (degenerationVisualizable.isLabelOn() & !degenerationVisualizable.isCoordsOn()) {
				gaussMark.setLabelColor(degenerationVisualizable.getLabelColor());
				String lb = dg.getId();
				gaussMark.setLabelOn(true);
				gaussMark.setLabel(lb);
				gaussMark.setLabelFont(degenerationVisualizable.getLabelFontType());
				gaussMark.setLabelSize(degenerationVisualizable.getLabelSize());
				gaussMark.setLabelStyle(degenerationVisualizable.getLabelStyle());
			}
			if (!degenerationVisualizable.isLabelOn() & degenerationVisualizable.isCoordsOn()) {
				gaussMark.setLabelColor(degenerationVisualizable.getLabelColor());
				String lb = ("(" + nf.format((dg.getCoords()).getX()) + ";" + nf.format((dg.getCoords()).getY()) + ")");
				gaussMark.setLabelOn(true);
				gaussMark.setLabel(lb);
				gaussMark.setLabelFont(degenerationVisualizable.getLabelFontType());
				gaussMark.setLabelSize(degenerationVisualizable.getLabelSize());
				gaussMark.setLabelStyle(degenerationVisualizable.getLabelStyle());
			}
			if (degenerationVisualizable.isLabelOn() & degenerationVisualizable.isCoordsOn()) {
				gaussMark.setLabelColor(degenerationVisualizable.getLabelColor());
				String lb = dg.getId() + " - " + "(" + nf.format((dg.getCoords()).getX()) + ";" + nf.format((dg.getCoords()).getY()) + ")";
				gaussMark.setLabelOn(true);
				gaussMark.setLabel(lb);
				gaussMark.setLabelFont(degenerationVisualizable.getLabelFontType());
				gaussMark.setLabelSize(degenerationVisualizable.getLabelSize());
				gaussMark.setLabelStyle(degenerationVisualizable.getLabelStyle());
			}
			gaussMark.draw(g);
		}

	}

	/** {@inheritDoc} */

	public void select(Point p) {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;
		int index;
		if (((PostpViewState) view.getViewState()).getDegenerationVisualizable().isSelectable()) {
			ListIterator<Draw> vtx = degenerationDraw.listIterator();
			while (vtx.hasNext()) {
				draw = vtx.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}
			this.view.getDrawingArea().repaint();
		}
	}

	/** {@inheritDoc} */

	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */

	public String getLabel() {
		return DegenerationComposer.DEGENERATION_COMPOSER;
	}

	/** {@inheritDoc} */

	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */

	public void deSelectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();
		ListIterator<Draw> pts = degenerationDraw.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
		}
		selections.clear();
	}

	/** {@inheritDoc} */

	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return degenerationVisualizable;
	}

	/** {@inheritDoc} */

	public void setVisualizable(Visualizable visualizable) {
		this.degenerationVisualizable = (DegenerationVisualizable) visualizable;

	}

}
