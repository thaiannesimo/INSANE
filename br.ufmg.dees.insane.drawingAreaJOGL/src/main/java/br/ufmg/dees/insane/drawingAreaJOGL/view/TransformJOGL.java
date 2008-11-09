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

package br.ufmg.dees.insane.drawingAreaJOGL.view;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.text.ParseException;


/**
 * @author Samuel Penna, Roque Pitangueira.
 * @since October 2008.
 */
public class TransformJOGL {

	private double xUnit = 1;
	private double yUnit = 1;
	private int precision = 10;
	private boolean distort = false;
	private AffineTransform transform = new AffineTransform();
	private AffineTransform inverse = new AffineTransform();
	private Rectangle2D limits = new Rectangle2D.Double();
	private Rectangle view = new Rectangle(0, 0, 800, 600);
	private NumberFormat form;

	/**
	 * The constructor of this class.
	 */
	public TransformJOGL() {
		setUpFormat();
	}

	
	/**
	 * The constructor of this class.
	 * @param view the view.
	 * @param limits the limits.
	 */
	public TransformJOGL(Rectangle view, Rectangle2D limits) {
		setUpFormat();
		setTransform(view, limits);
	}

	/**
	 * Sets thre transform.
	 * @param view the view.
	 * @param limits the limits.
	 */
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

	/**
	 * The view point.
	 * @param p the point.
	 * @return the point.
	 */
	public Point toView(Point2D p) {
		Point p2 = new Point();
		p2 = (Point) inverse.transform(p, p2);
		return p2;
	}

	/**
	 * The world point.
	 * @param p the view point.
	 * @return the world point.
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
	 * Sets the number formater. 
	 */
	private void setUpFormat() {
		form = NumberFormat.getNumberInstance();
		form.setMaximumFractionDigits(precision);
	}


	/**
	 * Return the double.
	 * @return the xUnit the double.
	 */
	public double getXUnit() {
		return xUnit;
	}


	/**
	 * Set the double to unit.
	 * @param unit the xUnit to set
	 */
	public void setXUnit(double unit) {
		xUnit = unit;
	}


	/**
	 * Return the double.
	 * @return the yUnit the double.
	 */
	public double getYUnit() {
		return yUnit;
	}


	/**
	 * Set the double to unit.
	 * @param unit the yUnit to set
	 */
	public void setYUnit(double unit) {
		yUnit = unit;
	}


	/**
	 * Return the int.
	 * @return the precision the int.
	 */
	public int getPrecision() {
		return precision;
	}


	/**
	 * Set the int to precision.
	 * @param precision the precision to set
	 */
	public void setPrecision(int precision) {
		this.precision = precision;
	}


	/**
	 * Return the boolean.
	 * @return the distort the boolean.
	 */
	public boolean isDistort() {
		return distort;
	}


	/**
	 * Set the boolean to distort.
	 * @param distort the distort to set
	 */
	public void setDistort(boolean distort) {
		this.distort = distort;
	}


	/**
	 * Return the AffineTransform.
	 * @return the transform the AffineTransform.
	 */
	public AffineTransform getTransform() {
		return transform;
	}


	/**
	 * Set the AffineTransform to transform.
	 * @param transform the transform to set
	 */
	public void setTransform(AffineTransform transform) {
		this.transform = transform;
	}


	/**
	 * Return the AffineTransform.
	 * @return the inverse the AffineTransform.
	 */
	public AffineTransform getInverse() {
		return inverse;
	}


	/**
	 * Set the AffineTransform to inverse.
	 * @param inverse the inverse to set
	 */
	public void setInverse(AffineTransform inverse) {
		this.inverse = inverse;
	}


	/**
	 * Return the Rectangle2D.
	 * @return the limits the Rectangle2D.
	 */
	public Rectangle2D getLimits() {
		return limits;
	}


	/**
	 * Set the Rectangle2D to limits.
	 * @param limits the limits to set
	 */
	public void setLimits(Rectangle2D limits) {
		this.limits = limits;
	}


	/**
	 * Return the Rectangle.
	 * @return the view the Rectangle.
	 */
	public Rectangle getView() {
		return view;
	}


	/**
	 * Set the Rectangle to view.
	 * @param view the view to set
	 */
	public void setView(Rectangle view) {
		this.view = view;
	}


	/**
	 * Return the NumberFormat.
	 * @return the form the NumberFormat.
	 */
	public NumberFormat getForm() {
		return form;
	}


	/**
	 * Set the NumberFormat to form.
	 * @param form the form to set
	 */
	public void setForm(NumberFormat form) {
		this.form = form;
	}
	
}
