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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.CubicCurve2D;
import java.util.Vector;

/**
 * @author Flavio Fonseca, Marco Brugiolo, Roque Pitangueira
 * @since April 2004
 * @version 03/10/2007 (Reginaldo)
 */
public class CubicCurveDraw extends Draw {

	private Color color;
	private float width;

	/**
	 * Constructor.
	 * @param x1 x1
	 * @param y1 y1
	 * @param cx1 cx1
	 * @param cy1 cy1
	 * @param cx2 cx2
	 * @param cy2 cy2
	 * @param x2 x2
	 * @param y2 y2
	 */
	public CubicCurveDraw(int x1, int y1, int cx1, int cy1, int cx2, int cy2, int x2, int y2) {
		this(new Point(x1, y1), new Point(cx1, cy1), new Point(cx2, cy2), new Point(x2, y2));
	}

	/**
	 * Constructor.
	 * @param p1 p1
	 * @param c1 c1
	 * @param c2 c2
	 * @param p2 p2
	 */
	public CubicCurveDraw(Point p1, Point c1, Point c2, Point p2) {
		this(p1, c1, c2, p2, null);
	}

	/**
	 * Constructor.
	 * @param p1 p1
	 * @param c1 c1
	 * @param c2 c2
	 * @param p2 p2
	 * @param represents represents
	 */
	public CubicCurveDraw(Point p1, Point c1, Point c2, Point p2, Object represents) {
		this.setLocation(p1);
		this.setSize(new Dimension(p2.x, p2.y));
		this.setControl(c1);
		this.setControl2(c2);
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
		if (super.equals(obj) && obj instanceof CubicCurveDraw) {
			CubicCurveDraw d = (CubicCurveDraw) obj;
			if (d.getP2().equals(getP2())) {
				if (d.getControl().equals(getControl())) {
					if (d.getControl2().equals(getControl2())) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public int hashCode() {
		int hash = 9;
		hash = 41 * hash + (int) this.getLocation().getX();
		hash = 41 * hash + (int) this.getLocation().getY();
		hash = 41 * hash + (int) this.getSize().getHeight();
		hash = 41 * hash + (int) this.getSize().getWidth();
		hash = 41 * hash + (int) this.getAngle();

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

	/**
	 * Returns xCtrl1.
	 * @return xCtrl1
	 */
	public double getXCtrl1() {
		return getControl().x;
	}

	/**
	 * Returns yCtrl1.
	 * @return yCtrl1
	 */
	public double getYCtrl1() {
		return getControl().y;
	}

	/**
	 * Returns xCtrl2.
	 * @return xCtrl2
	 */
	public double getXCtrl2() {
		return getControl2().x;
	}

	/**
	 * Returns yCtrl2.
	 * @return yCtrl2
	 */
	public double getYCtrl2() {
		return getControl2().y;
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
		double dx = getX2() - getXCtrl2();
		double dy = getY2() - getYCtrl2();
		theta = Math.atan2(-dy, dx);
		return theta;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g2) {

		int x1 = this.getLocation().x;
		int y1 = this.getLocation().y;
		int cx1 = this.getControl().x;
		int cy1 = this.getControl().y;
		int cx2 = this.getControl2().x;
		int cy2 = this.getControl2().y;
		int x2 = this.getSize().width;
		int y2 = this.getSize().height;

		g2.setStroke(new BasicStroke(this.width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.setColor(this.color);
		g2.draw(new CubicCurve2D.Double(x1, y1, cx1, cy1, cx2, cy2, x2, y2));

		if (!this.getLabel().equals("")) {
			double ang = this.getAngle();
			double ang2 = Math.atan2(15, (this.getLength() / 2));
			double l = 15 / Math.sin(ang2);
			double x = x1 + l * Math.cos(ang + ang2);
			double y = y1 + l * Math.sin(ang + ang2);
			g2.drawString(this.getLabel(), (int) x, (int) y);
		}

		Color currentColor = g2.getColor();

		if (isSelected()) {
			g2.setStroke(new BasicStroke(this.width + 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(this.getGeneralVisualizable().getSelectColor());
			g2.draw(new CubicCurve2D.Double(x1, y1, cx1, cy1, cx2, cy2, x2, y2));
		}

		g2.setColor(currentColor);
	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {
		int x1 = this.getLocation().x;
		int y1 = this.getLocation().y;
		int cx1 = this.getControl().x;
		int cy1 = this.getControl().y;
		int cx2 = this.getControl2().x;
		int cy2 = this.getControl2().y;
		int x2 = this.getSize().width;
		int y2 = this.getSize().height;
		CubicCurve2D.Double cc = new CubicCurve2D.Double(x1, y1, cx1, cy1, cx2, cy2, x2, y2);
		return cc.getBounds();
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {

		int x1 = this.getLocation().x;
		int y1 = this.getLocation().y;
		int cx1 = this.getControl().x;
		int cy1 = this.getControl().y;
		int cx2 = this.getControl2().x;
		int cy2 = this.getControl2().y;
		int x2 = this.getSize().width;
		int y2 = this.getSize().height;

		CubicCurve2D.Double cubic = new CubicCurve2D.Double(x1, y1, cx1, cy1, cx2, cy2, x2, y2);
		return cubic.intersects(p.x - 5, p.y - 5, 10, 10);
	}

	/**
	 * Returns color.
	 * @return color
	 */
	public Color getColor() {
		return color;
	}

	/**
	 * Sets color.
	 * @param color color
	 */
	public void setColor(Color color) {
		this.color = color;
	}

	/**
	 * Returns width.
	 * @return width
	 */
	public float getWidth() {
		return width;
	}

	/**
	 * Sets width.
	 * @param width width
	 */
	public void setWidth(float width) {
		this.width = width;
	}
	
}
