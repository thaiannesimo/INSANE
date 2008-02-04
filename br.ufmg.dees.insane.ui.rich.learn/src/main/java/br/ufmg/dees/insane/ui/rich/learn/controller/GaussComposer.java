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

package br.ufmg.dees.insane.ui.rich.learn.controller;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.DegenerationVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
 * GaussComposer is a class responsible to compose the gauss.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class GaussComposer implements Composable {

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> gaussMarks  = new ArrayList<Draw>();
	private DegenerationVisualizable degenerationVisualizable;
	public static final String GAUSS_COMPOSER = "GAUSS_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public GaussComposer() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param assembler The assembler
	 */
	public GaussComposer(IView view, Assembler assembler) {
		this.view = view;
		this.assembler = assembler;
		this.degenerationVisualizable = view.getViewState().getDegenerationVisualizable();
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {
		gaussMarks = new ArrayList<Draw>();
		Iterator<Element> elms = ((FemModel) assembler.getModel()).getElementsList().iterator();
		while (elms.hasNext()) {
			Element el = elms.next();
			IVector coordsVector = el.getCartesianNodalCoordsVector(); 
			Iterator<Degeneration> ipts = el.getDegenerations().iterator();
			while (ipts.hasNext()) {
				Degeneration ip = ipts.next();
				double[] nc = ip.getRepresentation().getNaturalcoords().toDouble();
				IVector shape = el.getShape().getShapeFunction(nc, el.getCartesianNodalCoordsMatrix());
				IMatrix matrixN = el.getAnalysisModel().getGeometricOperator(shape);
				IVector ipCoords = matrixN.mul(coordsVector);
				IPoint3d po = new IPoint3d(ipCoords.toDoubleArray());

				MarkDraw draw = new MarkDraw();
				if (view.getController().getSelection().contains(ip)) {
					draw.setSelected(true);
				}
				draw.setLocation(transform(po));
				draw.setRepresents(ip);
				draw.setLabel(ip.getLabel());

				gaussMarks.add(draw);
			}
		}	
	}
	
	/**
	 * The method that transform a point.
	 * @param p3d The first point
	 * @return this.view.getDrawingArea().getViewPoint(new Point2D.Double(x, y)) The resulting point
	 */
	private Point transform(IPoint3d p3d) {
		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		IMatrix pt = new IMatrix(1, 4);
		pt.setElement(0, 0, p3d.getX());
		pt.setElement(0, 1, p3d.getY());
		pt.setElement(0, 2, p3d.getZ());
		pt.setElement(0, 3, 1);
		pt.mul(m);
		double x = pt.getElement(0, 0);
		double y = pt.getElement(0, 1);
		//double z = pt.getElement(0,2);
		return this.view.getDrawingArea().getViewPoint(new Point2D.Double(x, y));
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		ListIterator<Draw> pts = gaussMarks.listIterator();
		while (pts.hasNext()) {
			MarkDraw pd = (MarkDraw) pts.next();

			pd.setSize(new Dimension(degenerationVisualizable.getMarkSize(), degenerationVisualizable.getMarkSize()));
			pd.setMarkColor(degenerationVisualizable.getColor());
			pd.setType(degenerationVisualizable.getMarkType());
			pd.setLabelOn(degenerationVisualizable.isLabelOn());
			pd.setLabelPlace(degenerationVisualizable.getLabelPlace());
			pd.setLabelSize(degenerationVisualizable.getLabelSize());
			pd.setLabelStyle(degenerationVisualizable.getLabelStyle());
			pd.setLabelFont(degenerationVisualizable.getLabelFontType());
			pd.setLabelColor(degenerationVisualizable.getLabelColor());

			pd.draw(g);
		}
	}

	/**
	 * Verifies if any draw contains a given point.
	 * @param p2d The given point
	 * @return true if contains and false if else
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void select(Point p) {
		if (degenerationVisualizable.isSelectable()) {
			ListIterator<Draw> gaussDrawIt = gaussMarks.listIterator();
			while (gaussDrawIt.hasNext()) {
				Draw draw = gaussDrawIt.next();
				if (draw.contains(p)) {
					if (view.getController().getSelection().contains(draw.getRepresents())) {
						view.getController().getSelection().remove(draw.getRepresents());
						draw.setSelected(false);
					} else {
						view.getController().getSelection().add(draw.getRepresents());
						draw.setSelected(true);
					}
				}
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		ListIterator<Draw> pts = gaussMarks.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(true);
			view.getController().getSelection().add(draw.getRepresents());
		}
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return GaussComposer.GAUSS_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void unSelectAll() {
		ListIterator<Draw> pts = gaussMarks.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
			view.getController().getSelection().remove(draw.getRepresents());
		}
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		return degenerationVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.degenerationVisualizable = (DegenerationVisualizable) visualizable;
	}
}
