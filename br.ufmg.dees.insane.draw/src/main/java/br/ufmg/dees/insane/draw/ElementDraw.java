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
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author Samuel Silva Penna
 */
public class ElementDraw extends Draw {

	private Polygon shape;
	private ArrayList<IPoint3d> points;
	private boolean isBoundaryOn = true;
	private boolean isFillOn = false;
	public static final byte NONE = 1;
	public static final byte TRANSPARENT = 2;
	public static final byte OPAQUE = 3;
	private byte fillType = 2;
	private float intensity = 0.5f;
	private Float lineWidth = 3.0f;
	private Color faceColor = Color.YELLOW;
	private Color fillColor = Color.RED;

	/**
	 * Constructor.
	 * @param points points
	 * @param view view
	 * @param represents represents
	 */
	public ElementDraw(ArrayList<IPoint3d> points, IView view, Object represents) {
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
		int hash = 7;
		hash = 27 * hash + (int) this.getLocation().getX();
		hash = 27 * hash + (int) this.getLocation().getY();
		hash = 27 * hash + (int) this.getSize().getHeight();
		hash = 27 * hash + (int) this.getSize().getWidth();
		hash = 27 * hash + (int) this.getAngle();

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

		shape = new Polygon();
		for (int j = 0; j < points.size(); j++) {
			Point p = this.transform(points.get(j));
			shape.addPoint(p.x, p.y);
		}
		Color color;
		
		switch (this.fillType) {
		case NONE:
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
			break;
		case OPAQUE:
			color = this.fillColor;
			g2.setPaint(color);
			g2.fill(shape);
			break;
		default:
			break;
		}
				
		LineDraw line = new LineDraw();
		if (isBoundaryOn) {
			g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(faceColor);
			for (int i = 0; i < this.points.size(); i++) {
				if (i != this.points.size() - 1) {
					line = new LineDraw(points.get(i), points.get(i + 1), this.getView(), null);
				} else if (i == this.points.size() - 1) {
					line = new LineDraw(points.get(i), points.get(0), this.getView(), null);
				}
				line.draw(g2);
			}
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
		g2.setPaint(new Color(this.getSelectColor().getRed() / 255f, this.getSelectColor().getGreen() / 255f, this.getSelectColor().getBlue() / 255f, 0.5f));
		g2.fill(shape);
		g2.draw(shape);
		g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.setColor(new Color(this.getSelectColor().getRed() / 255f, this.getSelectColor().getGreen() / 255f, this.getSelectColor().getBlue() / 255f, 0.5f));
		LineDraw line = new LineDraw();
		if (isBoundaryOn) {
			g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(new Color(this.getSelectColor().getRed() / 255f, this.getSelectColor().getGreen() / 255f, this.getSelectColor().getBlue() / 255f, 0.5f));
			for (int i = 0; i < this.points.size(); i++) {
				if (i != this.points.size() - 1) {
					line = new LineDraw(points.get(i), points.get(i + 1), this.getView(), null);
				} else if (i == this.points.size() - 1) {
					line = new LineDraw(points.get(i), points.get(0), this.getView(), null);
				}
				line.draw(g2);
			}
		}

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
			System.out.println("Point ");
			System.out.println(p);
			double l = Math.pow(Math.pow(this.shape.xpoints[1] - this.shape.xpoints[0], 2) + Math.pow(this.shape.ypoints[1] - this.shape.ypoints[0], 2), 0.5);
			double c = (this.shape.xpoints[1] - this.shape.xpoints[0]) / l;
			double s = (this.shape.ypoints[1] - this.shape.ypoints[0]) / l;
			
			for (int i = 0; i < shape.npoints; i++) {
				System.out.println("Shape " + i);
				System.out.println("x " + shape.xpoints[i]);
				System.out.println("y " + shape.ypoints[i]);
			}
			
			IMatrix tMatriz = new IMatrix(2, 2);
			tMatriz.setElement(0, 0, c);
			tMatriz.setElement(0, 1, s);
			tMatriz.setElement(1, 1, c);
			tMatriz.setElement(1, 0, -s);
			tMatriz.inverse();
			
			IVector aVector = new IVector(2);
			aVector.setElement(0, l);
			aVector.setElement(1, 4);
			aVector = tMatriz.mul(aVector);
			
			IVector bVector = new IVector(2);
			bVector.setElement(0, l);
			bVector.setElement(1, -4);
			bVector = tMatriz.mul(bVector);
			
			IVector cVector = new IVector(2);
			cVector.setElement(0, 0);
			cVector.setElement(1, 4);
			cVector = tMatriz.mul(cVector);
			
			IVector dVector = new IVector(2);
			dVector.setElement(0, 0);
			dVector.setElement(1, -4);
			dVector = tMatriz.mul(dVector);
			
			IVector rVector = new IVector(2);
			rVector.setElement(0, this.shape.xpoints[0]);
			rVector.setElement(1, this.shape.ypoints[0]);
			
			ArrayList<IVector> pointsVector = new ArrayList<IVector>();
			pointsVector.add(aVector);
			pointsVector.add(bVector);
			pointsVector.add(cVector);
			pointsVector.add(dVector);
			
			Polygon shape = new Polygon();
			for (int i = 0; i < pointsVector.size(); i++) {
				pointsVector.get(i).add(rVector);
				System.out.println("Point " + i);
				System.out.println("x " + rVector.getElement(0));
				System.out.println("x " + rVector.getElement(1));
				shape.addPoint((int) pointsVector.get(i).getElement(0), (int) pointsVector.get(i).getElement(1));
			}
			return ComputationalGeometry.pointInPolygon(p, shape);
		} else {
			return ComputationalGeometry.pointInPolygon(p, shape);
		}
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
	 * Returns fill color.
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
	 * Returns points.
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
