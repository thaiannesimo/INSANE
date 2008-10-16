/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */

package br.ufmg.dees.insane.drawingAreaJOGL.view;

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
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class TransformJOGL {

	/** The unit to represent X world coord. */
	@SuppressWarnings("unused")
	private double xUnit = 1;

	/** The unit to represent Y world coord. */
	@SuppressWarnings("unused")
	private double yUnit = 1;

	/**
	 * The precison of the transformation. In number of zeros after coma.
	 */
	private int precision = 10;

	private boolean distort = false;

	private AffineTransform transform = new AffineTransform();

	private AffineTransform inverse = new AffineTransform();

	//private AffineTransform aux = new AffineTransform();

	private Rectangle2D limits = new Rectangle2D.Double();

	private Rectangle view = new Rectangle(0, 0, 800, 600);

	private NumberFormat form;

	// *****************************************************************************

	/** Constructor method */
	public TransformJOGL() {
		setUpFormat();
	}

	// *****************************************************************************

	/** Constructor method */
	public TransformJOGL(Rectangle view, Rectangle2D limits) {
		setUpFormat();
		setTransform(view, limits);
	}

	// *****************************************************************************

	public void setTransform(Rectangle view, Rectangle2D limits) {
		this.view = view;
		Rectangle2D.Double lim = (Rectangle2D.Double) limits.clone();
		xUnit = (view.height) / (view.width);
		yUnit = 0;

		AffineTransform aux = new AffineTransform();
		aux.setToIdentity();
		transform.setToIdentity();

		if (view.width <= view.height) {
			xUnit = (view.height) / (view.width);
			yUnit = (view.height) / (view.width);
			System.out.println("passou1");
		} else {
			xUnit = (view.width) / (view.height);
			yUnit = (view.width) / (view.height);
		}

		aux.translate(lim.getMinX(), lim.getMaxY());
		transform.concatenate(aux);
		aux.setToIdentity();

		try {
			inverse = transform.createInverse();
		} catch (Exception e) {
			System.out.println("Unable to create inverse trasform");
		}

		this.limits = limits;
	}

	// *****************************************************************************

	public Point toView(Point2D p) {
		Point p2 = new Point();
		p2 = (Point) inverse.transform(p, p2);
		return p2;
	}

	// *****************************************************************************

	public Point2D toWorld(Point p) {
		Point2D p2 = new Point2D.Double();
		p2 = transform.transform(p, p2);
		try {
			p2.setLocation(form.parse(form.format(p2.getX())).doubleValue(), form.parse(form.format(p2.getY())).doubleValue());
		} catch (ParseException e) {
		}

		return p2;
	}

	// *****************************************************************************

	public Rectangle2D getLimits() {
		return limits;
	}

	// *****************************************************************************

	public void setLimits(Rectangle2D rect) {
		this.setTransform(view, rect);
	}

	// *****************************************************************************

	public Rectangle getView() {
		return view;
	}

	// *****************************************************************************

	public void setView(Rectangle rect) {
		this.setTransform(rect, limits);
	}

	// *****************************************************************************

	public void setPrecision(int i) {
		precision = i;
		setUpFormat();
	}

	// *****************************************************************************

	public int getPrecision() {
		return precision;
	}

	// *****************************************************************************

	/** Sets the number formater */
	private void setUpFormat() {
		form = NumberFormat.getNumberInstance();
		form.setMaximumFractionDigits(precision);
	}

	//*****************************************************************************

	public void setDistort(boolean dist) {
		distort = dist;
		this.setTransform(view, limits);
	}

	//*****************************************************************************

	public boolean isDistortOn() {
		return distort;
	}

	// *****************************************************************************
}
