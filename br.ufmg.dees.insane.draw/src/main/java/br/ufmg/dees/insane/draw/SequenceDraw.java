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

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.GeneralPath;
import java.util.Vector;

/**
 * @author Samuel Penna, Roque Pitangueira
 * @since September 2004
 */
public class SequenceDraw extends Draw {

	private double factor;
	private double[] x;
	private double[] y;

	/**
	 * Constructor.
	 * @param n n
	 * @param x x
	 * @param y y
	 */
	public SequenceDraw(int n, double[] x, double[] y) {
		this.x = new double[n];
		this.y = new double[n];
		for (int i = 0; i < n; i++) {
			this.x[i] = x[i];
			this.y[i] = y[i];
		}
	}

	/**
	 * Constructor.
	 * @param n n
	 * @param x x
	 * @param y y
	 * @param represents represents
	 */
	public SequenceDraw(int n, double[] x, double[] y, Object represents) {
		this(n, x, y);
		this.setRepresents(represents);
	}

	/**
	 * Constructor.
	 */
	public SequenceDraw() {
	}

	/**
	 * Sets factor.
	 * @param a factor
	 */
	public void setFactor(double a) {
		this.factor = a;
	}

	/**
	 * Returns factor.
	 * @return factor
	 */
	public double getFactor() {
		return factor;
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
		int hash = 8;
		hash = 11 * hash + (int) this.getLocation().getX();
		hash = 11 * hash + (int) this.getLocation().getY();
		hash = 11 * hash + (int) this.getSize().getHeight();
		hash = 11 * hash + (int) this.getSize().getWidth();
		hash = 11 * hash + (int) this.getAngle();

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
		//int x1 = this.getLocation().x;
		//int y1 = this.getLocation().y;
		//double scale = this.getScale();
		float x1 = (float) this.x[0];
		float y1 = (float) this.y[0];
		double scale = 1.0;

		int n = this.x.length;

		GeneralPath gp = new GeneralPath();
		gp.moveTo(x1, y1);

		for (int i = 0; i < n; i++) {

			float x = (float) (this.x[i] * scale);
			float y = (float) (this.y[i] * scale);
			gp.lineTo(x, y);

		}
		g2.draw(gp);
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

}
