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
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.util.Vector;

/**
 * This class represents a draw of a circle.
 * 
 * @author Reginaldo Ferreira, Roque Pitangueira
 * @since 04/07/2007
 * @version 03/10/2007
 */
public class CircleDraw extends Draw {

	private final Point center;
	private final Point pStart;
	private Point[] drawPoints;
	private Color color;
	private float width;

	/**
	 * This constructor receives four parameters.
	 * @param c the center of the circle;
	 * @param ps the start point;
	 * @param auxPoints a array of the auxiliar points.
	 * @param represents the object that this class represents.
	 */
	public CircleDraw(Point c, Point ps, Point[] auxPoints, Object represents) {
		this.setLocation(c);
		this.center = c;
		this.pStart = ps;
		drawPoints = new Point[auxPoints.length];
		this.drawPoints = auxPoints;
		this.setRepresents(represents);
	}

	/** 
	 * Returns the center of the circle. 
	 * @return center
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

	/** 
	 * Returns the drawPoints variable.
	 * @return the drawPoints variable
	 */
	public Point[] getDrawPoints() {
		return this.drawPoints;
	}

	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g2) {
		g2.setStroke(new BasicStroke(this.width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		this.drawCircle(g2);

		Color currentColor = g2.getColor();

		if (isSelected()) {
			g2.setStroke(new BasicStroke(this.width + 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			this.setColor(this.getGeneralVisualizable().getSelectColor());
			this.drawCircle(g2);
		}

		g2.setColor(currentColor);
	}

	/** 
	 * Draw a circle with line segments.
	 * @param g2 Graphics2D
	 */
	private void drawCircle(Graphics2D g2) {
		GeneralPath gPath = new GeneralPath();
		gPath.moveTo(pStart.x, pStart.y);
		gPath.lineTo(drawPoints[0].x, drawPoints[0].y);
		for (int i = 0; i < drawPoints.length; i++) {
			if (i != drawPoints.length - 1) {
				gPath.lineTo(drawPoints[i + 1].x, drawPoints[i + 1].y);
			} else {
				gPath.closePath();
			}
		}
		g2.setColor(color);
		g2.draw(gPath);
	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {
		double a = Math.pow(pStart.x - center.x, 2);
		double b = Math.pow(pStart.y - center.y, 2);
		double sum = a + b;
		int w = (int) Math.sqrt(sum);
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

		double a = Math.pow(pStart.x - center.x, 2);
		double b = Math.pow(pStart.y - center.y, 2);
		double sum = a + b;
		w = Math.sqrt(sum);
		h = w;

		double x = this.center.getX() - w / 2;
		double y = this.center.getY() - h / 2;

		Ellipse2D shape = new Ellipse2D.Double(x, y, w, h);
		return shape.contains(p);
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
