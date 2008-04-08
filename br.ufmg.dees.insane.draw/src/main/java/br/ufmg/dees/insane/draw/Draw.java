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
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.util.ListIterator;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.GeneralVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * @author Flavio Fonseca, Marco Brugiolo, Roque Pitangueira, Samuel Penna
 * @since April 2004
 */
public abstract class Draw implements Drawable, Cloneable, Constants, Selectable {

	private IView view;
	private boolean labelOn = false;
	private byte labelPlace = (byte) 1;
	private int labelSize = 10;
	private byte labelStyle = Font.PLAIN;
	private String labelFont = "Arial";
	private Color labelColor = Color.RED;
	private Object represents;
	private Point location = new Point(0, 0);
	private Point control = new Point(0, 0);
	private Point control2 = new Point(0, 0);
	private Dimension dimension = new Dimension(1, 1);
	private double scale = 1;
	private double angle = 0;
	private int orientation = HORIZONTAL;
	private boolean selectable = true;
	private boolean selected = false;
	private String label = "";
	private int labelPosition = NORTH_EAST;
	private boolean isCoordsOn = false;
	private int coordsSize = 10;
	private GeneralVisualizable generalVisualizable = new GeneralVisualizable();

	/**
	 * Constructor.
	 */
	public Draw() {
	}

	/**
	 * Returns shapes.
	 * @return shapes
	 */
	public abstract Vector<Object> getShapes();

	/**
	 * Draws in a given Graphics.
	 * @param g2 the Graphics2D to draw
	 * @see java.awt.Graphics
	 */
	public void draw(Graphics2D g2) {
		Vector<Object> shapes = getShapes();
		ListIterator<Object> shps = shapes.listIterator();
		AffineTransform rot = new AffineTransform();
		rot.rotate(this.getAngle() * (-1), location.x, location.y);
		while (shps.hasNext()) {
			g2.draw(rot.createTransformedShape((Shape) shps.next()));
		}
		if (!this.getLabel().equals("")) {
			double ang = this.getAngle() * (-1);
			double width = this.getBounds().width;
			double x = location.x + Math.cos(ang) * width;
			double y = location.y + Math.sin(ang) * width;
			g2.drawString(this.getLabel(), (int) x, (int) y);
		}
		Color currentColor = g2.getColor();
		if (isSelected()) {
			g2.setColor(generalVisualizable.getSelectColor());
			Shape s = this.getRotatedBounds();
			g2.draw(s);
		}
		g2.setColor(currentColor);
	}

	/**
	 * Transform point.
	 * @param p3d point to transform
	 * @return transformed point
	 */
	protected Point transform(IPoint3d p3d) {
		IMatrix m = this.view.getViewState().getGeoTransform().getMatrix();
		IMatrix pt = new IMatrix(1, 4);
		pt.setElement(0, 0, p3d.getX());
		pt.setElement(0, 1, p3d.getY());
		pt.setElement(0, 2, p3d.getZ());
		pt.setElement(0, 3, 1);
		pt.mul(m);
		double x = pt.getElement(0, 0);
		double y = pt.getElement(0, 1);
		Point p = new Point(view.getDrawingArea().getViewPoint(x, y));

		return p;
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
		Draw d = (Draw) obj;
		if (d.getLocation().equals(location) && d.getSize().equals(dimension) && d.getAngle() == angle) {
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
		hash = 21 * hash + (int) this.getSize().getHeight();
		hash = 21 * hash + (int) this.getSize().getWidth();
		hash = 21 * hash + (int) this.getAngle();

		return hash;
	}

	/**
	 * Sets the object tha this Draw represents.
	 * @param obj The desired object to represent
	 */
	public void setRepresents(Object obj) {
		represents = obj;
	}

	/**
	 * Returns the object that this Draw represents.
	 * @return The Object tha this Draw represents
	 */
	public Object getRepresents() {
		return represents;
	}

	/**
	 * Sets the orientation. The orientation can be HORIZONTAL or VERTICAL.
	 * @param orient The orientation.
	 */
	public void setOrientation(int orient) {
		orientation = orient;
	}

	/**
	 * Returns the orientation.
	 * @return the orientation
	 */
	public int getOrientation() {
		return orientation;
	}

	/**
	 * Sets the draw position in device coordinates.
	 * @param loc The new position
	 */
	public void setLocation(Point loc) {
		this.location = loc;
	}

	/**
	 * Returns the draw position in device coordinates.
	 * @return the draw position in device coordinates
	 */
	public Point getLocation() {
		return location;
	}

	/**
	 * Sets the control point in device coordinates.
	 * @param ctrl The control point
	 */
	public void setControl(Point ctrl) {
		this.control = ctrl;
	}

	/**
	 * Returns the control point in device coordinates.
	 * @return the control point in device coordinates
	 */
	public Point getControl() {
		return control;
	}

	/**
	 * Sets the second control point in device coordinates.
	 * @param ctrl The second control point
	 */
	public void setControl2(Point ctrl) {
		this.control2 = ctrl;
	}

	/**
	 * Returns the second control point in device coordinates.
	 * @return the second control point in device coordinates
	 */
	public Point getControl2() {
		return control2;
	}

	/**
	 * Sets the draw position in device coordinates.
	 * @param dim The new Dimension
	 */
	public void setSize(Dimension dim) {
		this.dimension = dim;
	}

	/**
	 * Returns the draw dimension in device coordinates.
	 * @return The draw dimension
	 */
	public Dimension getSize() {
		return dimension;
	}

	/**
	 * Returns the draw bounds in device units.
	 * @return the draw bounds
	 */
	public abstract Rectangle getBounds();

	/**
	 * Returns the draw bounds in device units.
	 * @return the draw bounds
	 */
	public Shape getRotatedBounds() {
		AffineTransform rot = new AffineTransform();
		rot.rotate(this.getAngle() * (-1), location.x, location.y);
		return rot.createTransformedShape(getBounds());
	}

	/**
	 * Returns true if the point is inside draw bounds.
	 * @param p the point
	 * @return true if bounds contains a point
	 */
	public boolean contains(Point p) {
		return getRotatedBounds().contains(p);
	}

	/**
	 * Draws at arbitrary rotation.
	 * @param theta rotation angle.
	 */
	public void setAngle(double theta) {
		this.angle = theta;
	}

	/**
	 * Returns draw angle.
	 * @return The angle of rotation.
	 */
	public double getAngle() {
		return angle;
	}

	/**
	 * Sets the draw scale.
	 * @param scale the scale
	 */
	public void setScale(double scale) {
		this.scale = scale;
	}

	/**
	 * Returns the draw scale.
	 * @return The draw scale.
	 */
	public double getScale() {
		return scale;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isSelected() {
		return selected;
	}

	/** {@inheritDoc} */
	@Override
	public void setSelected(boolean sel) {
		selected = sel;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isSelectable() {
		return selectable;
	}

	/** {@inheritDoc} */
	@Override
	public void setSelectable(boolean sel) {
		selectable = sel;
	}

	/**
	 * Returns label.
	 * @return label
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * Sets label.
	 * @param label label
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * Sets label position.
	 * @param pos label position
	 */
	public void setLabelPosition(int pos) {
		this.labelPosition = pos;
	}

	/** {@inheritDoc} */
	@Override
	public Object clone() {
		try {
			Draw d = (Draw) super.clone();
			d.location = (Point) location.clone();
			d.dimension = (Dimension) dimension.clone();
			d.label = label;
			return d;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

	/**
	 * Returns if label is on.
	 * @return if label is on
	 */
	public boolean isLabelOn() {
		return labelOn;
	}

	/**
	 * Sets if label is on.
	 * @param labelOn if label is on
	 */
	public void setLabelOn(boolean labelOn) {
		this.labelOn = labelOn;
	}

	/**
	 * Returns label place.
	 * @return label place
	 */
	public byte getLabelPlace() {
		return labelPlace;
	}

	/**
	 * Sets label place.
	 * @param labelPlace label place
	 */
	public void setLabelPlace(byte labelPlace) {
		this.labelPlace = labelPlace;
	}

	/**
	 * Returns label size.
	 * @return label size
	 */
	public int getLabelSize() {
		return labelSize;
	}

	/**
	 * Sets label size.
	 * @param labelSize label size
	 */
	public void setLabelSize(int labelSize) {
		this.labelSize = labelSize;
	}

	/**
	 * Returns label style.
	 * @return label style
	 */
	public byte getLabelStyle() {
		return labelStyle;
	}

	/**
	 * Sets label style.
	 * @param labelStyle label style
	 */
	public void setLabelStyle(byte labelStyle) {
		this.labelStyle = labelStyle;
	}

	/**
	 * Returns label font.
	 * @return label font
	 */
	public String getLabelFont() {
		return labelFont;
	}

	/**
	 * Sets label font.
	 * @param labelFont label font
	 */
	public void setLabelFont(String labelFont) {
		this.labelFont = labelFont;
	}

	/**
	 * Returns label color.
	 * @return label color
	 */
	public Color getLabelColor() {
		return labelColor;
	}

	/**
	 * Sets label color.
	 * @param labelColor label color
	 */
	public void setLabelColor(Color labelColor) {
		this.labelColor = labelColor;
	}

	/**
	 * Returns label position.
	 * @return label position
	 */
	public int getLabelPosition() {
		return labelPosition;
	}

	/**
	 * Returns view.
	 * @return view
	 */
	public IView getView() {
		return view;
	}

	/**
	 * Sets view.
	 * @param view view
	 */
	public void setView(IView view) {
		this.view = view;
	}

	/**
	 * @return the isCoordsOn
	 */
	public boolean isCoordsOn() {
		return isCoordsOn;
	}

	/**
	 * @param isCoordsOn the isCoordsOn to set
	 */
	public void setCoordsOn(boolean isCoordsOn) {
		this.isCoordsOn = isCoordsOn;
	}

	/**
	 * @return the coordsSize
	 */
	public int getCoordsSize() {
		return coordsSize;
	}

	/**
	 * @param coordsSize the coordsSize to set
	 */
	public void setCoordsSize(int coordsSize) {
		this.coordsSize = coordsSize;
	}

	/**
	 * @return the generalVisualizable
	 */
	public GeneralVisualizable getGeneralVisualizable() {
		return generalVisualizable;
	}

	/**
	 * @param generalVisualizable the generalVisualizable to set
	 */
	public void setGeneralVisualizable(GeneralVisualizable generalVisualizable) {
		this.generalVisualizable = generalVisualizable;
	}	
}
