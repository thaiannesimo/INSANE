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
package br.ufmg.dees.insane.commons.view;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.text.ParseException;

/**
 * A class to transform coords.
 * 
 * @author Flavio Fonseca, Marco Brugiolo, Roque Pitangueira
 * @since January 2004
 */
public class Transform {

	/** The unit to represent X world coord. */
	private double xUnit = 1;

	/** The unit to represent Y world coord. */
	private double yUnit = 1;

	/** The precison of the transformation. In number of zeros after comma. */
	private int precision = 2;

	private boolean distort = false;

	private final AffineTransform transform = new AffineTransform();

	private AffineTransform inverse = new AffineTransform();

	private Rectangle2D limits = new Rectangle2D.Double();

	private Rectangle view = new Rectangle();

	private NumberFormat form;

	/** 
	 * Constructor method. 
	 */
	public Transform() {
		setUpFormat();
	}

	/** 
	 * Constructor method.
	 * @param view view
	 * @param limits limits
	 */
	public Transform(Rectangle view, Rectangle2D limits) {
		setUpFormat();
		setTransform(view, limits);
	}

	/**
	 * Sets transform.
	 * @param view view
	 * @param limits limits
	 */
	public void setTransform(Rectangle view, Rectangle2D limits) {
		this.view = view;
		Rectangle2D.Double lim = (Rectangle2D.Double) limits.clone();
		xUnit = (view.width / (lim.width - lim.x));
		yUnit = (view.height / (lim.height - lim.y));

		AffineTransform aux = new AffineTransform();
		aux.setToIdentity();
		transform.setToIdentity();

		if (!distort) {
			if (xUnit > yUnit) {
				xUnit = yUnit;
				lim.width = ((view.width / xUnit) + lim.x);

			} else {
				yUnit = xUnit;
				lim.height = ((view.height / yUnit) + lim.y);
			}
		}

		aux.translate(lim.getMinX(), lim.getMinY());
		transform.concatenate(aux);
		aux.setToIdentity();
		aux.scale(1 / xUnit, -1 / yUnit);
		transform.concatenate(aux);
		aux.setToIdentity();
		aux.translate(0, (-1) * (view.height - 1));
		transform.concatenate(aux);
		try {
			inverse = transform.createInverse();
		} catch (Exception e) {
			System.out.println("Unable to create inverse trasform");
		}

		this.limits = limits;

	}

	/**
	 * Converts the point coordinates from view to world.
	 * @param p world point
	 * @return view point
	 */
	public Point toView(Point2D p) {
		Point p2 = new Point();
		p2 = (Point) inverse.transform(p, p2);
		return p2;
	}

	/**
	 * Converts the point coordinates from world to view.
	 * @param p view point
	 * @return world point
	 */
	public Point2D toWorld(Point p) {
		Point2D p2 = new Point2D.Double();
		p2 = transform.transform(p, p2);
		try {
			p2.setLocation(form.parse(form.format(p2.getX())).doubleValue(), form.parse(form.format(p2.getY())).doubleValue());
		} catch (ParseException e) {
		}

		return p2;
	}

	/**
	 * Return limits.
	 * @return limits
	 */
	public Rectangle2D getLimits() {
		return limits;
	}

	/**
	 * Sets limits.
	 * @param rect rect
	 */
	public void setLimits(Rectangle2D rect) {
		this.setTransform(view, rect);
	}

	/**
	 * Returns view.
	 * @return view
	 */
	public Rectangle getView() {
		return view;
	}

	/**
	 * Sets view.
	 * @param rect rect
	 */
	public void setView(Rectangle rect) {
		this.setTransform(rect, limits);
	}

	/**
	 * Sets precision.
	 * @param i precision
	 */
	public void setPrecision(int i) {
		precision = i;
		setUpFormat();
	}

	/**
	 * Returns precision.
	 * @return precision
	 */
	public int getPrecision() {
		return precision;
	}

	/** 
	 * Sets the number formater.
	 */
	private void setUpFormat() {
		form = NumberFormat.getNumberInstance();
		form.setMaximumFractionDigits(precision);
	}

	/**
	 * Sets distort.
	 * @param dist distort
	 */
	public void setDistort(boolean dist) {
		distort = dist;
		this.setTransform(view, limits);
	}

	/**
	 * Returns if distort is on.
	 * @return if distort is on
	 */
	public boolean isDistortOn() {
		return distort;
	}

}
