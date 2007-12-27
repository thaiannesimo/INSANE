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
package br.ufmg.dees.insane.draw;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.util.Vector;

/**
 * @author Samuel Penna, Roque Pitangueira, Roque
 * @since September 2004
 */
public class XYPlotAxisDraw extends Draw {

	/**
	 * Constructor.
	 * @param x1 x1
	 * @param y1 y1
	 * @param x2 x2
	 * @param y2 y2
	 */
	public XYPlotAxisDraw(int x1, int y1, int x2, int y2) {
		this(new Point(x1, y1), new Point(x2, y2));
	}

	/**
	 * Constructor.
	 * @param p1 p1
	 * @param p2 p2
	 */
	public XYPlotAxisDraw(Point p1, Point p2) {
		this(p1, p2, null);
	}

	/**
	 * Constructor.
	 * @param p1 p1
	 * @param p2 p2
	 * @param represents represents
	 */
	public XYPlotAxisDraw(Point p1, Point p2, Object represents) {
		this.setLocation(p1);
		this.setSize(new Dimension(p2.x, p2.y));
		this.setRepresents(represents);
	}

	/** {@inheritDoc} */
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if ((obj == null) || (obj.getClass() != this.getClass())) {
			return false;
		}
		XYPlotAxisDraw d = (XYPlotAxisDraw) obj;
		if (d.getP2().equals(getP2())) {
			return true;
		}

		return false;
	}

	/** {@inheritDoc} */
	@Override
	public int hashCode() {
		int hash = 5;
		hash = 21 * hash + (int) this.getLocation().getX();
		hash = 21 * hash + (int) this.getLocation().getY();

		hash = 21 * hash + (int) this.getP2().getX();
		hash = 21 * hash + (int) this.getP2().getY();

		hash = 21 * hash + (int) this.getSize().getHeight();
		hash = 21 * hash + (int) this.getSize().getWidth();
		hash = 21 * hash + (int) this.getAngle();

		return hash;
	}

	/**
	 * Returns p1.
	 * @return p1
	 */
	public Point getP1() {
		return this.getLocation();
	}

	/**
	 * Returns p2.
	 * @return p2
	 */
	public Point getP2() {
		Point po = new Point(this.getSize().width, this.getSize().height);
		return po;
	}

	/**
	 * Returns length.
	 * @return length
	 */
	public double getLength() {
		double dx = this.getX2() - this.getX1();
		double dy = this.getY2() - this.getY1();
		double l = Math.sqrt(Math.pow(dx, 2) + Math.pow(dy, 2));
		return l;
	}

	/**
	 * Returns x1.
	 * @return x1
	 */
	public double getX1() {
		return getLocation().x;
	}

	/**
	 * Returns y1.
	 * @return y1
	 */
	public double getY1() {
		return getLocation().y;
	}

	/**
	 * Returns x2.
	 * @return x2
	 */
	public double getX2() {
		return getSize().width;
	}

	/**
	 * Returns y2.
	 * @return y2
	 */
	public double getY2() {
		return getSize().height;
	}

	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getAngle() {
		double theta;
		double dx = getX2() - getX1();
		double dy = getY2() - getY1();
		theta = Math.atan2(dy, dx);
		return theta;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g2) {

		int x1 = this.getLocation().x;
		int y1 = this.getLocation().y;
		int x2 = this.getSize().width;
		int y2 = this.getSize().height;

		g2.draw(new Line2D.Double(x1, y1, x2, y2));

		//drawing the axis arrow 
		int x = this.getP1().x;
		int y = this.getP1().y;

		AffineTransform saved = g2.getTransform();
		AffineTransform rotate = AffineTransform.getRotateInstance(this.getAngle(), x, y);
		g2.transform(rotate);

		g2.setTransform(saved);

		Color currentColor = g2.getColor();
		if (isSelected()) {
			g2.setColor(new Color(255, 0, 0));
			g2.draw(new Line2D.Double(x1, y1, x2, y2));
		}
		g2.setColor(currentColor);
	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {

		int x1 = this.getLocation().x;
		int y1 = this.getLocation().y;
		int x2 = this.getSize().width;
		int y2 = this.getSize().height;
		Rectangle rect = new Rectangle(x1, y1, x2 - x1, y2 - y1);

		return rect;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {
		int x1 = this.getLocation().x;
		int y1 = this.getLocation().y;
		int x2 = this.getSize().width;
		int y2 = this.getSize().height;

		Line2D.Double line = new Line2D.Double(x1, y1, x2, y2);

		return line.intersects(p.x - 3, p.y - 3, 6, 6);
	}

}
