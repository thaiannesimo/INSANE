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

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Debora Cordeiro
 * @since 2010
 */
public class CylinderDraw extends Draw {
	
	private double ray;
	private double height;
	private int precision;
	private IPoint3d vo;
	
	/**
	 * The constructor of this class.
	 * @param rep the object represented.
	 */
	public CylinderDraw(double ray,  double height, int precision, IPoint3d vo, Object rep) {
		this.setRepresents(rep);
		this.ray = ray;
		this.height = height;
		this.precision = precision;
		this.vo = vo;
	}
	
	/** {@inheritDoc} */
	public void draw(GL gl) {
		ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();
	
		for (double i = 0; i < 2 * Math.PI; i += (double) 2 * Math.PI / precision) {
			list.add(new IPoint3d(Math.cos(i) * ray, vo.getY(), Math.sin(i) * ray));
		}
		
		gl.glRenderMode(GL.GL_RENDER);
		
		gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
		gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
		gl.glEnable(GL.GL_COLOR_MATERIAL);
		
		gl.glPushMatrix();
		gl.glPointSize(5);
		float[] colorsB = new float[3];
		this.getColor().getRGBColorComponents(colorsB);
		gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);

		for (int i = 0; i < (list.size() - 1); i++) {
			gl.glBegin(GL.GL_POLYGON);
			
			Vertex v1 = new Vertex("", new IPoint3d(list.get(i).getX(), list.get(i).getY() + height / 2.0, list.get(i).getZ()));
			Vertex v2 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY() + height / 2.0, list.get(i + 1).getZ()));
			Vertex v3 = new Vertex("", new IPoint3d(list.get(i + 1).getX(), list.get(i + 1).getY() - height / 2.0, list.get(i + 1).getZ()));
			double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
			gl.glNormal3d(normal[0], normal[1], normal[2]);
			gl.glVertex3d(list.get(i).getX(), list.get(i).getY() + height / 2.0, list.get(i).getZ());
			gl.glVertex3d(list.get(i + 1).getX(), list.get(i + 1).getY() + height / 2.0, list.get(i + 1).getZ());
			gl.glVertex3d(list.get(i + 1).getX(), list.get(i + 1).getY() - height / 2.0, list.get(i + 1).getZ());
			gl.glVertex3d(list.get(i).getX(), list.get(i).getY() - height / 2.0, list.get(i).getZ());
						
			gl.glEnd();
					
			gl.glFlush();
		}

		gl.glBegin(GL.GL_POLYGON);
		gl.glVertex3d(list.get(list.size() - 1).getX(), list.get(list.size() - 1).getY() - height / 2.0, list.get(list.size() - 1).getZ());
		gl.glVertex3d(list.get(0).getX(), list.get(0).getY() - height / 2.0, list.get(0).getZ());
		gl.glVertex3d(list.get(0).getX(), list.get(0).getY() + height / 2.0, list.get(0).getZ());
		gl.glVertex3d(list.get(list.size() - 1).getX(), list.get(list.size() - 1).getY() + height / 2.0, list.get(list.size() - 1).getZ());
		gl.glEnd();

		gl.glPopMatrix();
		
		gl.glDisable(GL.GL_LIGHT0);      	// Enable Default Light
        gl.glDisable(GL.GL_LIGHTING);		// Enable Lighting
        gl.glDisable(GL.GL_COLOR_MATERIAL); 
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
	public void setLocation(Point loc) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void setOrientation(int orient) {
		// TODO Auto-generated method stub
	}

	/**
	 * @return the ray
	 */
	public double getRay() {
		return ray;
	}

	/**
	 * @param ray the ray to set
	 */
	public void setRay(double ray) {
		this.ray = ray;
	}

	/**
	 * @return the height
	 */
	public double getHeight() {
		return height;
	}

	/**
	 * @param height the height to set
	 */
	public void setHeight(double height) {
		this.height = height;
	}

	/**
	 * @return the precision
	 */
	public int getPrecision() {
		return precision;
	}

	/**
	 * @param precision the precision to set
	 */
	public void setPrecision(int precision) {
		this.precision = precision;
	}

	/**
	 * @return the vo
	 */
	public IPoint3d getVo() {
		return vo;
	}

	/**
	 * @param vo the vo to set
	 */
	public void setVo(IPoint3d vo) {
		this.vo = vo;
	}
	
	

}
