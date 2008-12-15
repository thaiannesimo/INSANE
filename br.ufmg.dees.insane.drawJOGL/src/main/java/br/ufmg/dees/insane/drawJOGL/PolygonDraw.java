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
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Debora Cordeiro
 * @since 2008
 */
public class PolygonDraw extends Draw {

	private Polygon shape;
	private ArrayList<IPoint3d> pointsList;
	private Color colorL = new Color(255, 255, 0);
	private Color colorB = new Color(255, 0, 0);
	private Color colorSelected = new Color(255, 255, 255);
	
	/**
	 * The constructor of this class.
	 * @param pointsList the list of points.
	 */
	public PolygonDraw(ArrayList<IPoint3d> pointsList) {
		this.pointsList = pointsList;
	
	}
	
	/**
	 * The constructor of this class.
	 * @param pointsList the list of points.
	 * @param view the view.
	 */
	public PolygonDraw(ArrayList<IPoint3d> pointsList, IView view) {
		this.pointsList = pointsList;
		this.setView(view);
	}
	
	/** {@inheritDoc} */
	public void draw(GL gl) {
		
		
		if (!isSelected()) {
			 gl.glPushMatrix();
				gl.glPointSize(5);

				gl.glBegin(GL.GL_POLYGON);
				float[] colorsB = new float[3];
				colorB.getRGBColorComponents(colorsB);
				gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
				for (int i = 0; i < pointsList.size(); i++) {
					gl.glVertex3d(pointsList.get(i).getX(), pointsList.get(i).getY(), pointsList.get(i).getZ());
				}
				gl.glEnd();

				gl.glBegin(GL.GL_LINE_LOOP);
				//gl.glLineWidth(22222222.0f); 
				float[] colorsL = new float[3];
				colorL.getRGBColorComponents(colorsL);
				gl.glColor3f(colorsL[0], colorsL[1], colorsL[2]);
				for (int i = 0; i < pointsList.size(); i++) {
					gl.glVertex3d(pointsList.get(i).getX(), pointsList.get(i).getY(), pointsList.get(i).getZ());
				}
				
				gl.glEnd();

				gl.glFlush();
				gl.glPopMatrix();
		} else {
			 gl.glPushMatrix();
				gl.glPointSize(5);

				gl.glBegin(GL.GL_POLYGON);
				float[] colorsB = new float[3];
				colorB.getRGBColorComponents(colorsB);
				gl.glColor4f(colorsB[0], colorsB[1], colorsB[2], 0.0f);
				for (int i = 0; i < pointsList.size(); i++) {
					gl.glVertex3d(pointsList.get(i).getX(), pointsList.get(i).getY(), pointsList.get(i).getZ());
				}
				gl.glEnd();
				
				gl.glBegin(GL.GL_LINE_LOOP);
				//gl.glEnable(GL.GL_LINE_STIPPLE);
				//gl.glLineStipple(8, (short) 0xAAAA);
				//gl.glLineWidth(33f); 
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
		
		
	   
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {
		shape = new Polygon();
			
			for (int i = 0; i < pointsList.size(); i++) {
				Point pv = ((IViewJOGL) this.getView()).getDrawingAreaJOGL().getViewPoint(pointsList.get(i));
				shape.addPoint(pv.x, pv.y);	
			} 
		
			return shape.contains(p);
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

	/**
	 * Return the ArrayList.
	 * @return the pointsList the ArrayList.
	 */
	public ArrayList<IPoint3d> getPointsList() {
		return pointsList;
	}

	/**
	 * Set the ArrayList to pointsList.
	 * @param pointsList the pointsList to set
	 */
	public void setPointsList(ArrayList<IPoint3d> pointsList) {
		this.pointsList = pointsList;
	}

	/**
	 * @return the shape
	 */
	public Polygon getShape() {
		return shape;
	}

	/**
	 * @param shape the shape to set
	 */
	public void setShape(Polygon shape) {
		this.shape = shape;
	}
	
}
