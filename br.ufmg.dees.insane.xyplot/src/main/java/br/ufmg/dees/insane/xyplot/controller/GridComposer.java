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
package br.ufmg.dees.insane.xyplot.controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotModel.Axis;
import br.ufmg.dees.insane.xyplot.view.GridVisualizable;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

/**
 * Axis Composer.
 * @author Samuel Penna
 */
public class GridComposer implements Composable {

	private IView view;
	private ArrayList<Axis> axis = new ArrayList<Axis>();
	private ArrayList<LineDraw> xMainLines = new ArrayList<LineDraw>();
	private ArrayList<LineDraw> xSecondaryLines = new ArrayList<LineDraw>();
	private ArrayList<LineDraw> yMainLines = new ArrayList<LineDraw>();
	private ArrayList<LineDraw> ySecondaryLines = new ArrayList<LineDraw>();
	private ArrayList<LineDraw> boundaryLines = new ArrayList<LineDraw>();
	public static final String GRID_COMPOSER = "GRID_COMPOSER";
	private XYPlotViewState xyPlotViewState;
	private GridVisualizable gridVisualizable;

	/**
	 * Constructor method.
	 * @param view IView
	 * @param axis ArrayList
	 */
	public GridComposer(IView view, ArrayList<Axis> axis) {
		this.view = view;
		this.axis = axis;
		this.xyPlotViewState = (XYPlotViewState) this.view.getViewState();
		this.gridVisualizable = ((XYPlotViewState) view.getViewState()).getGridVisualizable();
	}

	/**
	 * Composes.
	 */
	public synchronized void compose() {
		if (!this.view.getViewState().isInAction()) {
			if (gridVisualizable.isXMainLinesOn()) {
				composeXMainLines();
			}
			if (gridVisualizable.isXSecondaryLinesOn()) {
				composeXSecondaryLines();
			}
			if (gridVisualizable.isYMainLinesOn()) {
				composeYMainLines();
			}
			if (gridVisualizable.isYSecondaryLinesOn()) {
				composeYSecondaryLines();
			}
			if (gridVisualizable.isBoundaryOn()) {
				composeBoundary();
			}
		}
	}

	/**
	 * Auxiliar Method.
	 */
	private void composeXMainLines() {
		xMainLines = new ArrayList<LineDraw>();

		double yi = axis.get(1).getP1().getY();
		double yf = axis.get(1).getP2().getY();
		double xi = axis.get(0).getP1().getX();
		double xf = axis.get(0).getP2().getX();

		double xCurrent = axis.get(0).getP1().getX();
		double stepX = axis.get(0).getMainMark();

		if (stepX == 0) {
			stepX = Math.abs((this.axis.get(0).getP2().getX() - this.axis.get(0).getP1().getX()) / 10);
		}

		//Creating the first grid line
		IPoint3d ipi3d = new IPoint3d(xi, yi);
		IPoint3d ipf3d = new IPoint3d(xi, yf);
		LineDraw iline = new LineDraw(ipi3d, ipf3d, this.view, null);
		xMainLines.add(iline);
		//Creating the inner grid line
		while (xCurrent < (this.axis.get(0).getP2().getX() - stepX)) {
			xCurrent += stepX;
			IPoint3d pi3d = new IPoint3d(xCurrent, yi);
			IPoint3d pf3d = new IPoint3d(xCurrent, yf);
			LineDraw line = new LineDraw(pi3d, pf3d, this.view, null);
			xMainLines.add(line);
		}
		//Creating the first grid line
		IPoint3d fpi3d = new IPoint3d(xf, yi);
		IPoint3d fpf3d = new IPoint3d(xf, yf);
		LineDraw fline = new LineDraw(fpi3d, fpf3d, this.view, null);
		xMainLines.add(fline);

	}

	/**
	 * Auxiliar Method.
	 */
	private void composeXSecondaryLines() {
		xSecondaryLines = new ArrayList<LineDraw>();

		double yi = axis.get(1).getP1().getY();
		double yf = axis.get(1).getP2().getY();
		double xi = axis.get(0).getP1().getX();
		double xf = axis.get(0).getP2().getX();

		double xCurrent = axis.get(0).getP1().getX();
		double stepX = axis.get(0).getSecondaryMark();

		if (stepX == 0) {
			stepX = Math.abs((this.axis.get(0).getP2().getX() - this.axis.get(0).getP1().getX()) / 10);
		}

		//Creating the first grid line
		IPoint3d ipi3d = new IPoint3d(xi, yi);
		IPoint3d ipf3d = new IPoint3d(xi, yf);
		LineDraw iline = new LineDraw(ipi3d, ipf3d, this.view, null);
		xSecondaryLines.add(iline);
		//Creating the inner grid line
		while (xCurrent < (this.axis.get(0).getP2().getX() - stepX)) {
			xCurrent += stepX;
			IPoint3d pi3d = new IPoint3d(xCurrent, yi);
			IPoint3d pf3d = new IPoint3d(xCurrent, yf);
			LineDraw line = new LineDraw(pi3d, pf3d, this.view, null);
			xSecondaryLines.add(line);
		}
		//		//Creating the first grid line
		IPoint3d fpi3d = new IPoint3d(xf, yi);
		IPoint3d fpf3d = new IPoint3d(xf, yf);
		LineDraw fline = new LineDraw(fpi3d, fpf3d, this.view, null);
		xSecondaryLines.add(fline);

	}

	/**
	 * Auxiliar Method.
	 */
	private void composeYMainLines() {
		yMainLines = new ArrayList<LineDraw>();

		double yi = axis.get(1).getP1().getY();
		double yf = axis.get(1).getP2().getY();
		double xi = axis.get(0).getP1().getX();
		double xf = axis.get(0).getP2().getX();

		double yCurrent = axis.get(1).getP1().getY();
		double stepY = axis.get(1).getMainMark();

		if (stepY == 0) {
			stepY = Math.abs((this.axis.get(1).getP2().getY() - this.axis.get(1).getP1().getY()) / 10.0);
		}

		//Creating the first grid line
		IPoint3d ipi3d = new IPoint3d(xi, yi);
		IPoint3d ipf3d = new IPoint3d(xf, yi);
		LineDraw iline = new LineDraw(ipi3d, ipf3d, this.view, null);
		yMainLines.add(iline);
		//Creating the inner grid line
		while (yCurrent < (this.axis.get(1).getP2().getY() - stepY)) {
			yCurrent += stepY;
			IPoint3d pi3d = new IPoint3d(xi, yCurrent);
			IPoint3d pf3d = new IPoint3d(xf, yCurrent);
			LineDraw line = new LineDraw(pi3d, pf3d, this.view, null);
			yMainLines.add(line);

		}
		//Creating the first grid line
		IPoint3d fpi3d = new IPoint3d(xi, yf);
		IPoint3d fpf3d = new IPoint3d(xf, yf);
		LineDraw fline = new LineDraw(fpi3d, fpf3d, this.view, null);
		yMainLines.add(fline);

	}

	/**
	 * Auxiliar Method.
	 */
	private void composeYSecondaryLines() {
		ySecondaryLines = new ArrayList<LineDraw>();

		double yi = axis.get(1).getP1().getY();
		double yf = axis.get(1).getP2().getY();
		double xi = axis.get(0).getP1().getX();
		double xf = axis.get(0).getP2().getX();

		double yCurrent = axis.get(1).getP1().getY();
		double stepY = axis.get(1).getSecondaryMark();

		if (stepY == 0) {
			stepY = Math.abs((this.axis.get(1).getP2().getY() - this.axis.get(1).getP1().getY()) / 10.0);
		}

		//Creating the first grid line
		IPoint3d ipi3d = new IPoint3d(xi, yi);
		IPoint3d ipf3d = new IPoint3d(xf, yi);
		LineDraw iline = new LineDraw(ipi3d, ipf3d, this.view, null);
		ySecondaryLines.add(iline);
		//Creating the inner grid line
		while (yCurrent < (this.axis.get(1).getP2().getY() - stepY)) {
			yCurrent += stepY;
			IPoint3d pi3d = new IPoint3d(xi, yCurrent);
			IPoint3d pf3d = new IPoint3d(xf, yCurrent);
			LineDraw line = new LineDraw(pi3d, pf3d, this.view, null);
			ySecondaryLines.add(line);

		}
		//Creating the first grid line
		IPoint3d fpi3d = new IPoint3d(xi, yf);
		IPoint3d fpf3d = new IPoint3d(xf, yf);
		LineDraw fline = new LineDraw(fpi3d, fpf3d, this.view, null);
		ySecondaryLines.add(fline);

	}

	/**
	 * Auxiliar Method.
	 */
	private void composeBoundary() {
		boundaryLines = new ArrayList<LineDraw>();

		double yi = axis.get(1).getP1().getY();
		double yf = axis.get(1).getP2().getY();
		double xi = axis.get(0).getP1().getX();
		double xf = axis.get(0).getP2().getX();

		IPoint3d pi = new IPoint3d(xf, yi);
		IPoint3d pf = new IPoint3d(xf, yf);
		LineDraw line = new LineDraw(pi, pf, this.view, null);
		boundaryLines.add(line);

		pi = new IPoint3d(xf, yf);
		pf = new IPoint3d(xi, yf);
		line = new LineDraw(pi, pf, this.view, null);
		boundaryLines.add(line);

		pi = new IPoint3d(xi, yf);
		pf = new IPoint3d(xi, yi);
		line = new LineDraw(pi, pf, this.view, null);
		boundaryLines.add(line);

		pi = new IPoint3d(xi, yi);
		pf = new IPoint3d(xf, yi);
		line = new LineDraw(pi, pf, this.view, null);
		boundaryLines.add(line);

	}

	/**
	 * Returns if this composer contains a Point2D.
	 * @param arg0 the point
	 * @return if this composer contains a Point2D
	 */
	public boolean contains(Point2D arg0) {
		return false;
	}

	/**
	 * Draws.
	 * @param g Graphcis2D
	 */
	public synchronized void draw(Graphics2D g) {
		if (!this.view.getViewState().isInAction()) {
			Iterator<LineDraw> itmx = xMainLines.iterator();
			while (itmx.hasNext()) {
				LineDraw line = itmx.next();
				line.setColor(xyPlotViewState.getGridVisualizable().getXMainLineColor());
				line.setWidth(xyPlotViewState.getGridVisualizable().getXMainLineWidth());
				line.draw(g);
			}

			Iterator<LineDraw> itmy = yMainLines.iterator();
			while (itmy.hasNext()) {
				LineDraw line = itmy.next();
				line.setColor(xyPlotViewState.getGridVisualizable().getYMainLineColor());
				line.setWidth(xyPlotViewState.getGridVisualizable().getYMainLineWidth());
				line.draw(g);
			}

			Iterator<LineDraw> itsx = xSecondaryLines.iterator();
			while (itsx.hasNext()) {
				LineDraw line = itsx.next();
				line.setColor(xyPlotViewState.getGridVisualizable().getXMainLineColor());
				line.setWidth(xyPlotViewState.getGridVisualizable().getXMainLineWidth());
				line.draw(g);
			}

			Iterator<LineDraw> itsy = ySecondaryLines.iterator();
			while (itsy.hasNext()) {
				LineDraw line = itsy.next();
				line.setColor(xyPlotViewState.getGridVisualizable().getYMainLineColor());
				line.setWidth(xyPlotViewState.getGridVisualizable().getYMainLineWidth());
				line.draw(g);
			}
			
			Iterator<LineDraw> itby = boundaryLines.iterator();
			while (itby.hasNext()) {
				LineDraw line = itby.next();
				line.setColor(xyPlotViewState.getGridVisualizable().getBoundaryLineColor());
				line.setWidth(xyPlotViewState.getGridVisualizable().getBoundaryLineWidth());
				line.draw(g);
			}
		}
	}

	/** {@inheritDoc} */
	public void select(Point p) {
	}

	/** {@inheritDoc} */
	public void selectAll() {
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return GridComposer.GRID_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void deSelectAll() {

	}

	/**
	 * Returns if is selected.
	 * @return if is selected
	 */
	public boolean isSelected() {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		return gridVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.gridVisualizable = (GridVisualizable) visualizable;

	}

}
