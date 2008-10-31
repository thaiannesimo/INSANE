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
import java.awt.Rectangle;
import java.util.LinkedList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Samuel Penna, Roque Pitangueira.
 * @since September 2008
 */
public class FaceDraw extends Draw {

	private LinkedList<Vertex> vertexList;
	private Color color = new Color(255, 255, 0);

	public FaceDraw( LinkedList<Vertex> vertexList) {
		this.vertexList = vertexList;
	}

	public void draw(GL gl) {
		float[] colors = new float[3];
		color.getRGBColorComponents(colors);
		
		gl.glBegin(GL.GL_POLYGON);
		gl.glColor3f(colors[0], colors[1],colors[2]);
			for (int i = 0; i < vertexList.size(); i++) {
				IPoint3d p = ((Vertex)vertexList.get(i)).getCoords();
				gl.glVertex3d(p.getX(), p.getY(), p.getZ());
			}
		gl.glEnd();
		gl.glFlush();
	}

	/**
	 * Returns the draw bounds in device units.
	 * @return the draw bounds
	 */
	public Rectangle getBounds() {

		return new Rectangle();
	}

	/**
	 * @return the vertexList
	 */
	public  LinkedList<Vertex> getVertexList() {
		return vertexList;
	}

	/**
	 * @param vertexList the vertexList to set
	 */
	public void setVertexList( LinkedList<Vertex> vertexList) {
		this.vertexList = vertexList;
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
