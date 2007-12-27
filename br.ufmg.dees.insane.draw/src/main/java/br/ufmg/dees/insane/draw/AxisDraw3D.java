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
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Vector;

/**
 * @author Reginaldo Ferreira, Roque Pitangueira
 * @since 20/06/2007
 * @version 22/06/2007
 */
public class AxisDraw3D extends Draw {

	private final Point p1, p2, p3;
	private float penWidth;

	/** 
	 * This constructor receives 4 points. 
	 * @param pc the central point of the axis.
	 * @param p1 the point from center on X axis.
	 * @param p2 the point from center on Y axis.
	 * @param p3 the point from center on Z axis.
	 */
	public AxisDraw3D(Point pc, Point p1, Point p2, Point p3) {
		this.setLocation(pc);
		this.p1 = p1;
		this.p2 = p2;
		this.p3 = p3;
	}

	/**
	 * @return the penWidth
	 */
	public float getPenWidth() {
		return penWidth;
	}

	/**
	 * @param penWidth the penWidth to set
	 */
	public void setPenWidth(float penWidth) {
		this.penWidth = penWidth;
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
		if (super.equals(obj) && obj instanceof AxisDraw3D) {
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public int hashCode() {
		int hash = 3;
		hash = 17 * hash + (int) this.getLocation().getX();
		hash = 17 * hash + (int) this.getLocation().getY();
		hash = 17 * hash + (int) this.getSize().getHeight();
		hash = 17 * hash + (int) this.getSize().getWidth();
		hash = 17 * hash + (int) this.getAngle();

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
		Point pc = this.getLocation();
		g2.setStroke(new BasicStroke(penWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

		g2.setFont(new Font("Arial", Font.BOLD, 10));
		
		//"X" axis
		g2.setColor(new Color(0, 100, 255));
		g2.drawLine(pc.x, pc.y, p1.x, p1.y);
		
		//"Y" axis
		g2.setColor(Color.red);
		g2.drawLine(pc.x, pc.y, p2.x, p2.y);

		//"Z" axis
		g2.setColor(Color.green);
		g2.drawLine(pc.x, pc.y, p3.x, p3.y);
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

}
