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
import java.awt.geom.Area;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.Vector;

import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;

/**
 * @author Reginaldo Ferreira, Roque Pitangueira
 * @since 13/06/2007
 * @version 26/12/2007
 */
public class AreaGPDraw extends Draw {

	private Area faceArea;
	private ArrayList<Point> points;
	private final ArrayList<GeneralPath> faceGenPaths;
	private final ArrayList<Polygon> facePolygons;
	private boolean isBoundaryOn = false;
	private boolean isFillOn = false;
	public static final byte NONE = 1;
	public static final byte TRANSPARENT = 2;
	public static final byte OPAQUE = 3;
	private byte fillType = 2;
	private float intensity = 0.5f;
	private Float lineWidth = 1.0f;
	private Color faceColor = Color.BLUE;
	private Color fillColor = Color.MAGENTA;

	/**
	 * Constructor.
	 * @param facePolygons facePolygons
	 * @param faceGenPaths faceGenPaths
	 * @param represents represents
	 */
	public AreaGPDraw(ArrayList<Polygon> facePolygons, ArrayList<GeneralPath> faceGenPaths, Object represents) {
		this.facePolygons = facePolygons;
		this.faceGenPaths = faceGenPaths;
		this.setRepresents(represents);
	}

	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g2) {
		faceArea = new Area();
		faceArea.add(new Area(faceGenPaths.get(0)));

		if (faceArea.isEmpty()) {
			g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(faceColor);
			GeneralPath gPath = (faceGenPaths.get(0));
			g2.draw(gPath);
		} else {
			if (this.faceGenPaths.size() > 1) {
				for (int i = 1; i < faceGenPaths.size(); i++) {
					Area ar = new Area(faceGenPaths.get(i));
					faceArea.subtract(ar);
				}
			}
			this.fillArea(g2);

			if (isBoundaryOn) {
				g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.setColor(faceColor);
				GeneralPath gPath = (faceGenPaths.get(0));
				g2.draw(gPath);
			}
		}

		Stroke currentStroke = g2.getStroke();

		if (isSelected()) {
			selectedDraw(g2);
		}
		g2.setStroke(currentStroke);
	}

	/** 
	 * Fills the area.
	 * @param g2 Graphics2D
	 */
	private void fillArea(Graphics2D g2) {
		Color color;
		switch (this.fillType) {
		case NONE:
			g2.setStroke(new BasicStroke(lineWidth * 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(faceColor);

			for (int k = 0; k < faceGenPaths.size(); k++) {
				GeneralPath gPath = (faceGenPaths.get(k));
				g2.draw(gPath);
			}
			break;
		case TRANSPARENT:
			color = this.fillColor;
			float red = (color.getRed() / 255f);
			float green = (color.getGreen() / 255f);
			float blue = (color.getBlue() / 255f);
			Color trans = new Color(red, green, blue, intensity);
			g2.setPaint(trans);
			g2.fill(faceArea);
			break;
		case OPAQUE:
			color = this.fillColor;
			g2.setPaint(color);
			g2.fill(faceArea);
			break;
		default:
			break;
		}
	}

	/** 
	 * Fills the selected area. 
	 * @param g2 Graphics2D
	 */
	private void selectedDraw(Graphics2D g2) {
		if (faceArea.isEmpty()) {
			g2.setStroke(new BasicStroke(lineWidth + 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(Color.RED);
			GeneralPath gPath = (faceGenPaths.get(0));
			g2.draw(gPath);
		} else {
			Color color = Color.RED;
			float red = (color.getRed() / 255f);
			float green = (color.getGreen() / 255f);
			float blue = (color.getBlue() / 255f);
			Color selectColor = new Color(red, green, blue, 0.5f);
			g2.setPaint(selectColor);
			g2.fill(faceArea);
		}

	}

	/**
	 * Returns face polygons.
	 * @return face polygons
	 */
	public ArrayList<Polygon> getFacePolygons() {
		return this.facePolygons;
	}

	/**
	 * Returns face general paths.
	 * @return face general paths
	 */
	public ArrayList<GeneralPath> getFaceGenPaths() {
		return this.faceGenPaths;
	}

	/**
	 * Returns face area.
	 * @return face area
	 */
	public Area getFaceArea() {
		return this.faceArea;
	}


	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {
		return faceArea.getBounds();
	}


	/** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {
		Polygon shape = this.facePolygons.get(0);
		double w = shape.getBounds().getWidth();
		double h = shape.getBounds().getHeight();

		if (this.getFaceArea().isEmpty()) {
			Rectangle bounds = faceGenPaths.get(0).getBounds();

			if (bounds.getWidth() == 0 || bounds.getHeight() == 0) {
				if (w == 0) {
					w = 20;
				}
				if (h == 0) {
					h = 20;
				}

				double xCenter = shape.getBounds().getCenterX();
				double yCenter = shape.getBounds().getCenterY();
				double factor = 0.35;

				Polygon shape2 = new Polygon();
				shape2.addPoint((int) (xCenter - w * factor), (int) (yCenter - h * factor));
				shape2.addPoint((int) (xCenter + w * factor), (int) (yCenter - h * factor));
				shape2.addPoint((int) (xCenter + w * factor), (int) (yCenter + h * factor));
				shape2.addPoint((int) (xCenter - w * factor), (int) (yCenter + h * factor));
				return ComputationalGeometry.pointInPolygon(p, shape2);
			} else {
				return bounds.contains(p);
			}
		} else {
			Point pc = getCenterPolygon(facePolygons.get(0));
			int xCenter = pc.x;
			int yCenter = pc.y;
			double factor = 0.20;
			Polygon shape2 = new Polygon();
			shape2.addPoint((int) (xCenter - w * factor), (int) (yCenter - h * factor));
			shape2.addPoint((int) (xCenter + w * factor), (int) (yCenter - h * factor));
			shape2.addPoint((int) (xCenter + w * factor), (int) (yCenter + h * factor));
			shape2.addPoint((int) (xCenter - w * factor), (int) (yCenter + h * factor));
			return shape2.contains(p);
		}
	}

	/** 
	 * Return the list of points by polygon. 
	 * @param poly poly
	 * @return the list of points by polygon
	 */
	public ArrayList<Point> getPolygonPoints(Polygon poly) {
		this.getPoints();
		ArrayList<Point> polygonPoints = new ArrayList<Point>();
		Point p;

		for (int i = 0; i < poly.npoints; i++) {
			p = new Point(poly.xpoints[i], poly.ypoints[i]);
			polygonPoints.add(p);
		}

		return polygonPoints;
	}

	/** 
	 * Return the list of points of the area.
	 * @return points
	 */
	public ArrayList<Point> getPoints() {
		this.points = new ArrayList<Point>();

		if (this.getFaceArea().isEmpty()) {
			Rectangle rec = facePolygons.get(0).getBounds();

			double xCenter = rec.getBounds().getCenterX();
			double yCenter = rec.getBounds().getCenterY();
			double w = rec.getBounds().getWidth();
			double h = rec.getBounds().getHeight();

			if (rec.getWidth() == 0) {
				w = 20;
			}
			if (rec.getHeight() == 0) {
				h = 20;
			}

			points.add(new Point((int) (xCenter - w / 2), (int) (yCenter - h / 2)));
			points.add(new Point((int) (xCenter + w / 2), (int) (yCenter - h / 2)));
			points.add(new Point((int) (xCenter + w / 2), (int) (yCenter + h / 2)));
			points.add(new Point((int) (xCenter - w / 2), (int) (yCenter + h / 2)));
		} else {
			Polygon poly;
			Point p;
			for (int i = 0; i < facePolygons.size(); i++) {
				poly = new Polygon();
				poly = facePolygons.get(i);

				for (int j = 0; j < poly.npoints; j++) {
					p = new Point(poly.xpoints[j], poly.ypoints[j]);
					points.add(p);
				}
			}
		}
		return points;

	}

	/**
	 * Returns center of polygon.
	 * @param poly polygon
	 * @return center of polygon
	 */
	private Point getCenterPolygon(Polygon poly) {

		this.points = new ArrayList<Point>();
		int x = 0;
		int y = 0;

		int npts = poly.npoints;
		for (int i = 0; i < npts; i++) {
			x += poly.xpoints[i];
			y += poly.ypoints[i];
		}

		Point pc = new Point(x / npts, y / npts);
		return pc;
	}

	/**
	 * Returns face color.
	 * @return face color
	 */
	public Color getFaceColor() {
		return faceColor;
	}

	/**
	 * Sets face color.
	 * @param faceColor face color
	 */
	public void setFaceColor(Color faceColor) {
		this.faceColor = faceColor;
	}

	/**
	 * REturns fill color.
	 * @return fill color.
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
	 * Returns line width.
	 * @return line width
	 */
	public Float getLineWidth() {
		return lineWidth;
	}

	/**
	 * Sets line width.
	 * @param lineWidth line width
	 */
	public void setLineWidth(Float lineWidth) {
		this.lineWidth = lineWidth;
	}

	/**
	 * Verifies the state of the boundary (on or off).
	 * @return isBoundaryOn.
	 */
	public boolean isBoundaryOn() {
		return isBoundaryOn;
	}

	/**
	 * Sets the state of the boundary (on or off).
	 * @param isBoundaryOn The flag true or false.
	 */
	public void setBoundaryOn(boolean isBoundaryOn) {
		this.isBoundaryOn = isBoundaryOn;
	}

}
