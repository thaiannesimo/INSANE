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
package br.ufmg.dees.insane.drawJOGL;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Samuel Penna, Roque Pitangueira.
 * @since September 2008
 */
public class PointDraw extends Draw {

	private IPoint3d point;
	private Color color = new Color(255, 255, 0);
	/**
	 * The constructor of this class.
	 * @param point the point.
	 */
	public PointDraw(IPoint3d point) {
		this.point = point;
	}

	/** {@inheritDoc} */
	public void draw(GL gl) {
		gl.glPushMatrix();
		gl.glPointSize(5);
		gl.glBegin(GL.GL_POINTS);
		
//		float[] colors = new float[3];
//		color.getRGBColorComponents(colors);
//		gl.glColor3f(colors[0], colors[1], colors[2]);
		gl.glColor3f(1.0f, 1.0f, 0.0f);
		gl.glVertex3d(point.getX(), point.getY(), point.getZ());
		gl.glEnd();
		gl.glFlush();
		gl.glPopMatrix();
	}

	/** {@inheritDoc} */
	public Rectangle getBounds() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public Point getLocation() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public int getOrientation() {
		// TODO Auto-generated method stub
		return 0;
	}
	
	/** {@inheritDoc} */
	public Shape getRotatedBounds() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public Dimension getSize() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public void setLocation(Point loc) {
		// TODO Auto-generated method stub
	}
	
	/** {@inheritDoc} */
	public void setOrientation(int orient) {
		// TODO Auto-generated method stub
	}
	
	/** {@inheritDoc} */
	public void setSize(Dimension dim) {
		// TODO Auto-generated method stub
	}

	/**
	 * Return the IPoint3d.
	 * @return the point the IPoint3d.
	 */
	public IPoint3d getPoint() {
		return point;
	}

	/**
	 * Set the IPoint3d to point.
	 * @param point the point to set
	 */
	public void setPoint(IPoint3d point) {
		this.point = point;
	}

	/**
	 * @return the color
	 */
	public Color getColor() {
		return color;
	}

	/**
	 * @param color the color to set
	 */
	public void setColor(Color color) {
		this.color = color;
	}

}
