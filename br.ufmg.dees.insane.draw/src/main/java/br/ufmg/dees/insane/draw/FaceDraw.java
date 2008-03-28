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
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Samuel Silva Penna
 */
public class FaceDraw extends Draw {

	private Polygon shape;
	private ArrayList<IPoint3d> points;
	private boolean isBoundaryOn = false;
	private boolean isFillOn = false;
	private byte fillType = 2;
	private float intensity = 0.5f;
	private Color fillColor = Color.RED;
	public static final byte NONE = 1;
	public static final byte TRANSPARENT = 2;
	public static final byte OPAQUE = 3;

	/**
	 * Constructor.
	 * @param points points
	 * @param view view
	 * @param represents represents
	 */
	public FaceDraw(ArrayList<IPoint3d> points, IView view, Object represents) {
		this.points = points;
		this.setView(view);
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
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public int hashCode() {
		int hash = 5;
		hash = 22 * hash + (int) this.getLocation().getX();
		hash = 22 * hash + (int) this.getLocation().getY();
		hash = 22 * hash + (int) this.getSize().getHeight();
		hash = 22 * hash + (int) this.getSize().getWidth();
		hash = 22 * hash + (int) this.getAngle();

		return hash;
	}
	
	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getAngle() {
		double theta = 0.0;
		return theta;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g2) {
		shape = new Polygon();
		for (int j = 0; j < points.size(); j++) {
			Point p = this.transform(points.get(j));
			shape.addPoint(p.x, p.y);
		}
		Color color;
		switch (this.fillType) {
		case NONE:
			if (isBoundaryOn) {
				g2.setStroke(new BasicStroke(0.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.setColor(this.fillColor);
				g2.draw(shape);
			}
			break;
		case TRANSPARENT:
			color = this.fillColor;
			float red = (color.getRed() / 255f);
			float green = (color.getGreen() / 255f);
			float blue = (color.getBlue() / 255f);
			Color trans = new Color(red, green, blue, intensity);
			g2.setPaint(trans);
			g2.setStroke(new BasicStroke(0.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.fill(shape);
			if (isBoundaryOn) {
				g2.setColor(this.fillColor);
				g2.draw(shape);
			}
			break;
		case OPAQUE:
			color = this.fillColor;
			g2.setPaint(color);
			g2.fill(shape);
			if (isBoundaryOn) {
				g2.setColor(this.fillColor);
				g2.draw(shape);
			}
			break;
		default:
			break;
		}
		Stroke currentStroke = g2.getStroke();
		if (isSelected()) {
			selectedDraw(g2);
		}
		g2.setStroke(currentStroke);
	}

	/**
	 * SelectedDraw.
	 * @param g2 Graphics2D
	 */
	private void selectedDraw(Graphics2D g2) {
		shape = new Polygon();
		for (int j = 0; j < points.size(); j++) {
			Point p = this.transform(points.get(j));
			shape.addPoint(p.x, p.y);
		}
		Color trans = new Color(0.0f, 1.0f, 1.0f, 0.5f);
		g2.setPaint(trans);
		g2.fill(shape);
		if (isBoundaryOn) {
			g2.draw(shape);
		}

		g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.setColor(new Color(0.0f, 1.0f, 1.0f));

	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {
		return shape.getBounds();
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {
		if (shape.npoints < 3) {
			double xCenter = shape.getBounds().getCenterX();
			double yCenter = shape.getBounds().getCenterY();
			double w = shape.getBounds().getWidth();
			double h = shape.getBounds().getHeight();
			if (w == 0) {
				w = 4;
			}
			if (h == 0) {
				h = 4;
			}
			Polygon shape = new Polygon();
			shape.addPoint((int) (xCenter - w / 2), (int) (yCenter - h / 2));
			shape.addPoint((int) (xCenter + w / 2), (int) (yCenter - h / 2));
			shape.addPoint((int) (xCenter + w / 2), (int) (yCenter + h / 2));
			shape.addPoint((int) (xCenter - w / 2), (int) (yCenter + h / 2));
			return ComputationalGeometry.pointInPolygon(p, shape);
		} else {
			return ComputationalGeometry.pointInPolygon(p, shape);
		}
	}

	/**
	 * Returns fill color.
	 * @return fill color
	 */
	public Color getFillColor() {
		return fillColor;
	}

	/**
	 * Sets fill color.
	 * @param fillColor fill color
	 */
	public void setFillColor(Color fillColor) {
		this.fillColor = fillColor;
	}

	/**
	 * Returns fill type.
	 * @return fill type
	 */
	public byte getFillType() {
		return fillType;
	}

	/**
	 * Sets fill type.
	 * @param fillType fill type
	 */
	public void setFillType(byte fillType) {
		this.fillType = fillType;
	}

	/**
	 * Returns intensity.
	 * @return intensity
	 */
	public float getIntensity() {
		return intensity;
	}

	/**
	 * Sets intensity.
	 * @param intensity intensity
	 */
	public void setIntensity(float intensity) {
		this.intensity = intensity;
	}

	/**
	 * Returns if fill is on.
	 * @return if fill is on
	 */
	public boolean isFillOn() {
		return isFillOn;
	}

	/**
	 * Sets if fill is on.
	 * @param isFill if fill is on
	 */
	public void setFillOn(boolean isFill) {
		this.isFillOn = isFill;
	}

	/**
	 * Return points.
	 * @return points
	 */
	public synchronized ArrayList<IPoint3d> getPoints() {
		return points;
	}

	/**
	 * Sets points.
	 * @param points points
	 */
	public synchronized void setPoints(ArrayList<IPoint3d> points) {
		this.points.clear();
		this.points = points;
	}

	/**
	 * Returns if boundary is on.
	 * @return if boundary is on
	 */
	public boolean isBoundaryOn() {
		return isBoundaryOn;
	}

	/**
	 * Sets if boundary is on.
	 * @param isBoundaryOn if boundary is on
	 */
	public void setBoundaryOn(boolean isBoundaryOn) {
		this.isBoundaryOn = isBoundaryOn;
	}

}
