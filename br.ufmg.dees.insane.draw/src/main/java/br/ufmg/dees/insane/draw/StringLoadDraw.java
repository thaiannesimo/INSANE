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
import java.awt.geom.AffineTransform;
import java.util.Vector;

/** This class is used to draw the load value.
 * @author Ferreira, Reginaldo & Roque Pitangueira
 * @since 11/01/2008
 * @version 14/01/2008
 */
public class StringLoadDraw extends Draw {

	public static final String[] FONTS = { "Arial", "Monospaced", "SansSerif", "Time" };

	private String str;
	private Color strColor = Color.YELLOW;
	private Point centre;
	private String fontType = FONTS[0];
	private int fontSize = 10;
	private byte fontStyle = Font.PLAIN;

	/**
	 * Sets centre.
	 * @param a centre point
	 */
	public void setCentre(Point a) {
		centre = a;
	}

	/**
	 * Returns centre point.
	 * @return centre point
	 */
	public Point getCentre() {
		return centre;
	}

	/**
	 * Sets string.
	 * @param a string
	 */
	public void setString(String a) {
		str = a;
	}

	/**
	 * Returns string.
	 * @return string
	 */
	public String getString() {
		return str;
	}

	/**
	 * Constructor.
	 */
	public StringLoadDraw() {
		this(new Point());
	}

	/**
	 * Constructor.
	 * @param loc location
	 */
	public StringLoadDraw(Point loc) {
		this(loc, 0);
	}

	/**
	 * Constructor.
	 * @param loc location
	 * @param theta theta
	 */
	public StringLoadDraw(Point loc, double theta) {
		this(loc, theta, null);
	}

	/**
	 * Constructor.
	 * @param loc location
	 * @param theta theta
	 * @param represents represents
	 */
	public StringLoadDraw(Point loc, double theta, Object represents) {
		this.setLocation(loc);
		this.setAngle(theta);
		this.setRepresents(represents);
		this.setSize(new Dimension(4, 32));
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

		if (this.fontStyle == 0) {
			g2.setFont(new Font(this.fontType, Font.PLAIN, this.fontSize));
		}
		if (this.fontStyle == 1) {
			g2.setFont(new Font(this.fontType, Font.BOLD, this.fontSize));
		}
		if (this.fontStyle == 2) {
			g2.setFont(new Font(this.fontType, Font.ITALIC, this.fontSize));
		}
		if (this.fontStyle == 3) {
			g2.setFont(new Font(this.fontType, Font.BOLD + Font.ITALIC, this.fontSize));
		}

		AffineTransform saved = g2.getTransform();
		AffineTransform rotate = AffineTransform.getRotateInstance(this.getAngle() * -1, centre.getX(), centre.getY());
		g2.transform(rotate);
		g2.setColor(this.getStrColor());
		g2.drawString(str, x, y);
		g2.setTransform(saved);

	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {

		int x = this.getLocation().x;
		int y = this.getLocation().y;
		int w = this.getSize().width * 4;
		int h = this.getSize().height * 4;

		return new Rectangle((x - w / 2), (y - h / 2), w, h);
	}

	/**
	 * Sets font.
	 * @param ftype font type
	 * @param fsize font size
	 * @param fstyle font style
	 */
	public void setFont(String ftype, int fsize, byte fstyle) {
		this.fontType = ftype;
		this.fontSize = fsize;
		this.fontStyle = fstyle;
	}

	/**
	 * Sets font type.
	 * @param f font type
	 */
	public void setFontType(String f) {
		this.fontType = f;
	}

	/**
	 * Sets font size.
	 * @param fs font size
	 */
	public void setFontSize(int fs) {
		this.fontSize = fs;
	}

	/**
	 * Sets font style.
	 * @param fs font style
	 */
	public void setFontStyle(byte fs) {
		this.fontStyle = fs;
	}

	/**
	 * @return the strColor
	 */
	public Color getStrColor() {
		return strColor;
	}

	/**
	 * @param strColor the strColor to set
	 */
	public void setStrColor(Color strColor) {
		this.strColor = strColor;
	}
}
