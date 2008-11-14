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
import java.util.ArrayList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Debora Cordeiro
 * @since 2008
 */
public class CDraw extends CrossSectionDraw {
	private ArrayList<IPoint3d> pointsList;
	private Color colorL = new Color(255, 255, 0);
	private Color colorB = new Color(255, 0, 0);

	/**
	 * The constructor of this class.
	 * @param pointsList the list of points.
	 * @param rep the representation.
	 */
	public CDraw(ArrayList<IPoint3d> pointsList, Object rep) {
		this.pointsList = pointsList;	
		this.setRepresents(rep);
	}
	
	/** {@inheritDoc} */
	public void draw(GL gl) {
		gl.glPushMatrix();
		gl.glPointSize(5);		
		float[] colorsB = new float[3];
		colorB.getRGBColorComponents(colorsB);
		gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
		
		gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(pointsList.get(0).getX(), pointsList.get(0).getY(), pointsList.get(0).getZ());
			gl.glVertex3d(pointsList.get(1).getX(), pointsList.get(1).getY(), pointsList.get(1).getZ());
			gl.glVertex3d(pointsList.get(4).getX(), pointsList.get(4).getY(), pointsList.get(4).getZ());
			gl.glVertex3d(pointsList.get(5).getX(), pointsList.get(5).getY(), pointsList.get(5).getZ());
		gl.glEnd();
		
		gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(pointsList.get(0).getX(), pointsList.get(0).getY(), pointsList.get(0).getZ());
			gl.glVertex3d(pointsList.get(5).getX(), pointsList.get(5).getY(), pointsList.get(5).getZ());
			gl.glVertex3d(pointsList.get(6).getX(), pointsList.get(6).getY(), pointsList.get(6).getZ());
			gl.glVertex3d(pointsList.get(7).getX(), pointsList.get(7).getY(), pointsList.get(7).getZ());
			
		gl.glEnd();
		
		gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(pointsList.get(4).getX(), pointsList.get(4).getY(), pointsList.get(4).getZ());
			gl.glVertex3d(pointsList.get(1).getX(), pointsList.get(1).getY(), pointsList.get(1).getZ());
			gl.glVertex3d(pointsList.get(2).getX(), pointsList.get(2).getY(), pointsList.get(2).getZ());
			gl.glVertex3d(pointsList.get(3).getX(), pointsList.get(3).getY(), pointsList.get(3).getZ());
		gl.glEnd();
		
		gl.glFlush();
		
		gl.glBegin(GL.GL_LINE_LOOP);
		float[] colorsL = new float[3];
		colorL.getRGBColorComponents(colorsL);
		gl.glColor3f(colorsL[0], colorsL[1], colorsL[2]);
		
		for (int i = 0; i < pointsList.size(); i++) {
			gl.glVertex3d(pointsList.get(i).getX(), pointsList.get(i).getY(), pointsList.get(i).getZ());
		}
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
	 * @return the colorL
	 */
	public Color getColorL() {
		return colorL;
	}

	/**
	 * @param colorL the colorL to set
	 */
	public void setColorL(Color colorL) {
		this.colorL = colorL;
	}

	/**
	 * @return the colorB
	 */
	public Color getColorB() {
		return colorB;
	}

	/**
	 * @param colorB the colorB to set
	 */
	public void setColorB(Color colorB) {
		this.colorB = colorB;
	}

}
