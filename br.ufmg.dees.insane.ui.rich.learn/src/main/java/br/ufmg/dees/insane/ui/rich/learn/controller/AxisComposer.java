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

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.AxisVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.AxisDrawLocal;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * AxisComposer is a class responsible to compose the axis.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class AxisComposer implements Composable {

	private IView view;
	private AxisVisualizable axisVisualizable;
	private ArrayList<Draw> axis  = new ArrayList<Draw>();
	public static final String AXIS_COMPOSER = "AXIS_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public AxisComposer() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 */
	public AxisComposer(IView view) {
		this.view = view;
		this.axisVisualizable = view.getViewState().getAxisVisualizable();
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {
		axis = new ArrayList<Draw>();
		double x, y, z;

		if (view.getViewState().getAxisAtBaricenter()) {
			x = view.getController().getBarycenter().getCoords().getX();
			y = view.getController().getBarycenter().getCoords().getY();
			z = view.getController().getBarycenter().getCoords().getZ();
		} else {
			x = view.getViewState().getAxisXPosition();
			y = view.getViewState().getAxisYPosition();
			z = view.getViewState().getAxisZPosition();
		}

		IPoint3d pt = new IPoint3d(x, y, z);

		AxisDrawLocal axisDraw = new AxisDrawLocal(pt, this.view, pt);
		axis.add(axisDraw);
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		ListIterator<Draw> pts = axis.listIterator();
		while (pts.hasNext()) {
			AxisDrawLocal ed = (AxisDrawLocal) pts.next();
			ed.setScale(view.getViewState().getAxisMarkSize());
			ed.draw(g);
		}

	}

	/** {@inheritDoc} */
	@Override
	public void select(Point p) {
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
	}

	/**
	 * Verifies if any draw contains a given point.
	 * @param p2d The given point
	 * @return true if contains and false if else
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

	/**
	 * Return the view.
	 * @return view The view
	 */
	public IView getView() {
		return view;
	}

	/**
	 * Set the view.
	 * @param view The view
	 */
	public void setView(IView view) {
		this.view = view;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return AxisComposer.AXIS_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void unSelectAll() {
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		return axisVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.axisVisualizable = (AxisVisualizable) visualizable;		
	}
}
