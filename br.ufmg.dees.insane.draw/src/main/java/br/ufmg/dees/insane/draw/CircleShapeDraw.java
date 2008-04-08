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
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.util.Vector;

/**
 * This class represents a draw of a circle (shape).
 * @author Reginaldo Ferreira, Roque Pitangueira
 * @since 09/07/2007
 * @version 09/07/2007
 */
public class CircleShapeDraw extends Draw {

	private Point center;
	private Point pStart;

	/** The default constructor. */
	public CircleShapeDraw() {
	}

	/** 
	 * This constructor receives three parameters.
	 * @param c the center of the circle;
	 * @param ps the radius of the circle;  
	 * @param represents the object that this class represents. 
	 */
	public CircleShapeDraw(Point c, Point ps, Object represents) {
		this.setLocation(c);
		this.center = c;
		this.pStart = ps;
		this.setRepresents(represents);
	}

	/** 
	 * Returns the center of the circle.
	 * @return center point
	 */
	public Point getCenter() {
		return this.center;
	}

	/** 
	 * Returns the start point of the circle.
	 * @return start point 
	 */
	public Point getPStart() {
		return this.pStart;
	}

	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g2) {
		double w, h;
		if (pStart.getX() != center.getX()) {
			w = Math.abs((pStart.getX() - this.center.getX())) * 2;
			h = w;
		} else {
			h = Math.abs((pStart.getY() - this.center.getY())) * 2;
			w = h;
		}
		double x = this.center.getX() - w / 2;
		double y = this.center.getY() - h / 2;

		g2.draw(new Ellipse2D.Double(x, y, w, h));

		Color currentColor = g2.getColor();

		if (isSelected()) {
			g2.setColor(this.getGeneralVisualizable().getSelectColor());
			g2.draw(new Ellipse2D.Double(x, y, w, h));
		}

		g2.setColor(currentColor);
	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {
		int w = Math.abs(this.pStart.x - this.center.x) * 2;
		int h = w;
		int x = this.center.x - w / 2;
		int y = this.center.y - h / 2;

		Rectangle rect = new Rectangle(x, y, w, h);

		return rect.getBounds();
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {
		double w, h;
		if (pStart.getX() != center.getX()) {
			w = Math.abs((pStart.getX() - this.center.getX())) * 2;
			h = w;
		} else {
			h = Math.abs((pStart.getY() - this.center.getY())) * 2;
			w = h;
		}
		double x = this.center.getX() - w / 2;
		double y = this.center.getY() - h / 2;

		Ellipse2D shape = new Ellipse2D.Double(x, y, w, h);
		return shape.contains(p);
	}

}
