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
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.util.Vector;

/**
 * @author Flavio Fonseca, Roque Pitangueira
 * @since June 2004
 */
public class AxisDrawGlobal extends Draw {

	private String label1 = "";
	private String label2 = "";
	private String label3 = "";
	private double position = 0;

	/**
	 * Constructor.
	 */
	public AxisDrawGlobal() {
		this(new Point(0, 0));
	}

	/**
	 * Constructor.
	 * @param loc location
	 */
	public AxisDrawGlobal(Point loc) {
		this(loc, 0);
	}

	/**
	 * Constructor.
	 * @param loc location
	 * @param theta rotation angle
	 */
	public AxisDrawGlobal(Point loc, double theta) {
		this(loc, theta, " ", " ");
	}

	/**
	 * Constructor.
	 * @param loc location
	 * @param theta rotation angle
	 * @param label1 label1
	 * @param label2 label2
	 */
	public AxisDrawGlobal(Point loc, double theta, String label1, String label2) {
		this(loc, theta, label1, label2, null);
	}

	/**
	 * Constructor.
	 * @param loc location
	 * @param theta rotation angle
	 * @param label1 label1
	 * @param label2 label2
	 * @param represents represents
	 */
	public AxisDrawGlobal(Point loc, double theta, String label1, String label2, Object represents) {
		this.setLocation(loc);
		this.setAngle(theta);
		this.setLabel1(label1);
		this.setLabel2(label2);
		this.setRepresents(represents);
		this.setSize(new Dimension(18, 4));
	}

	/**
	 * Sets label1.
	 * @param label label
	 */
	public void setLabel1(String label) {
		this.label1 = label;
	}

	/**
	 * Returns label1.
	 * @return label1
	 */
	public String getLabel1() {
		return label1;
	}

	/**
	 * Sets label2.
	 * @param label label
	 */
	public void setLabel2(String label) {
		this.label2 = label;
	}

	/**
	 * Returns label2.
	 * @return label2
	 */
	public String getLabel2() {
		return label2;
	}

	/**
	 * Sets position.
	 * @param position position
	 */
	public void setPosition(double position) {
		this.position = position;
	}

	/**
	 * Returns position.
	 * @return position
	 */
	public double getPosition() {
		return this.position;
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
		if (super.equals(obj) && obj instanceof AxisDrawGlobal) {
			return true;
		}
		return false;
	}
	
	/** {@inheritDoc} */
	@Override
	public int hashCode() {
		int hash = 2;
		hash = 23 * hash + (int) this.getLocation().getX();
		hash = 23 * hash + (int) this.getLocation().getY();
		hash = 23 * hash + (int) this.getSize().getHeight();
		hash = 23 * hash + (int) this.getSize().getWidth();
		hash = 23 * hash + (int) this.getAngle();

		return hash;
	}
	
	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g2) {

		int x = this.getLocation().x;
		int y = this.getLocation().y;

		int mod = 20;
		int arrow = 6;

		g2.setFont(new Font("Arial", Font.BOLD, 10));
		FontMetrics metrics = g2.getFontMetrics();
		AffineTransform saved = g2.getTransform();
		AffineTransform rotate = AffineTransform.getRotateInstance(this.getAngle() * -1, x, y);
		g2.transform(rotate);

		//"X" axis
		g2.setColor(new Color(0, 100, 255));
		g2.drawLine(x + mod, y, x + mod - arrow, y + (arrow / 2));
		g2.drawLine(x + mod, y, x + mod - arrow, y - (arrow / 2));
		g2.drawLine(x, y, x + mod, y);
		int txtWidth = metrics.stringWidth(label1);
		int txtHeight = metrics.getHeight();
		int centreX = x + mod - txtWidth / 2;
		int centreY = y + 4;
		g2.drawString(label1, x + mod + 5, centreY);

		//"Y" axis
		g2.setColor(Color.red);
		g2.drawLine(x, y - mod, x - (arrow / 2), y - mod + arrow);
		g2.drawLine(x, y - mod, x + (arrow / 2), y - mod + arrow);
		g2.drawLine(x, y, x, y - mod);
		txtWidth = metrics.stringWidth(label2);
		txtHeight = metrics.getHeight();
		centreX = x - txtWidth / 2;
		centreY = y - mod - (txtHeight / 2);
		g2.drawString(label2, centreX, y - mod - 5);

		//"Z" axis
		g2.setColor(Color.green);
		g2.drawLine(x - mod + 10, y + mod - 10, x - mod + 10 + arrow, y + mod - 10 - (arrow / 3));
		g2.drawLine(x - mod + 10, y + mod - 10, x - mod + 10 + (arrow / 3), y + mod - 10 - arrow);
		g2.drawLine(x, y, x - mod + 10, y + mod - 10);
		txtWidth = metrics.stringWidth(label3);
		txtHeight = metrics.getHeight();
		centreX = x - txtWidth / 2;
		centreY = y - mod - (txtHeight / 2);
		g2.drawString(label3, x - mod + 3, y + mod - 3);

		g2.setColor(Color.GRAY);
		g2.fillOval(x - 1, y - 2, 4, 4);

		g2.setTransform(saved);
	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {

		int x = this.getLocation().x;
		int y = this.getLocation().y;

		int w = 10;
		int h = (w / 7);
		return new Rectangle(x, (y - h / 2), w, h);
	}

	/**
	 * Returns label3.
	 * @return label3
	 */
	public String getLabel3() {
		return label3;
	}

	/**
	 * Sets label3.
	 * @param label3 label3
	 */
	public void setLabel3(String label3) {
		this.label3 = label3;
	}

}
