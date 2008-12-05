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

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Debora Cordeiro
 * @since 2008
 */
public class IDraw extends CrossSectionDraw {
	
	private Polygon[] shape = new Polygon[3];
	private ArrayList<IPoint3d> pointsList;
	
	
    /**The constructor of this class.
	 * @param pointsList the points list.
	 * @param rep the representation.
	 */
	public IDraw(ArrayList<IPoint3d> pointsList, Object rep) {
		this.pointsList = pointsList;
		this.setRepresents(rep);
		shape = new Polygon[3];
	}
	
	/** {@inheritDoc} */
	public void draw(GL gl) {
		
		gl.glPushMatrix();
		gl.glPointSize(5);		
		float[] colorsB = new float[3];
		this.getColorB().getRGBColorComponents(colorsB);
		gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
		
		gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(pointsList.get(1).getX(), pointsList.get(1).getY(), pointsList.get(1).getZ());
			gl.glVertex3d(pointsList.get(2).getX(), pointsList.get(2).getY(), pointsList.get(2).getZ());
			gl.glVertex3d(pointsList.get(3).getX(), pointsList.get(3).getY(), pointsList.get(3).getZ());
			gl.glVertex3d(pointsList.get(4).getX(), pointsList.get(4).getY(), pointsList.get(4).getZ());
		gl.glEnd();
		
		gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(pointsList.get(5).getX(), pointsList.get(5).getY(), pointsList.get(5).getZ());
			gl.glVertex3d(pointsList.get(6).getX(), pointsList.get(6).getY(), pointsList.get(6).getZ());
			gl.glVertex3d(pointsList.get(11).getX(), pointsList.get(11).getY(), pointsList.get(11).getZ());
			gl.glVertex3d(pointsList.get(0).getX(), pointsList.get(0).getY(), pointsList.get(0).getZ());
		gl.glEnd();
		
		gl.glBegin(GL.GL_POLYGON);
			gl.glVertex3d(pointsList.get(9).getX(), pointsList.get(9).getY(), pointsList.get(9).getZ());
			gl.glVertex3d(pointsList.get(10).getX(), pointsList.get(10).getY(), pointsList.get(10).getZ());
			gl.glVertex3d(pointsList.get(7).getX(), pointsList.get(7).getY(), pointsList.get(7).getZ());
			gl.glVertex3d(pointsList.get(8).getX(), pointsList.get(8).getY(), pointsList.get(8).getZ());
		gl.glEnd();
		
		gl.glFlush();
		
		gl.glBegin(GL.GL_LINE_LOOP);
		float[] colorsL = new float[3];
		this.getColorL().getRGBColorComponents(colorsL);
		gl.glColor3f(colorsL[0], colorsL[1], colorsL[2]);
		
		for (int i = 0; i < pointsList.size(); i++) {
			gl.glVertex3d(pointsList.get(i).getX(), pointsList.get(i).getY(), pointsList.get(i).getZ());
		}
		gl.glEnd();

		gl.glFlush();
		gl.glPopMatrix();

	}
	
	/** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {
			DrawingAreaJOGL da = ((IViewJOGL) this.getView()).getDrawingAreaJOGL();
			boolean isPointInPolygon = false;
	
			Point pv1 = da.getViewPoint(pointsList.get(1));
			shape[0].addPoint(pv1.x, pv1.y);
			Point pv2 = da.getViewPoint(pointsList.get(2));
			shape[0].addPoint(pv2.x, pv2.y);
			Point pv3 = da.getViewPoint(pointsList.get(3));
			shape[0].addPoint(pv3.x, pv3.y);
			Point pv4 = da.getViewPoint(pointsList.get(4));
			shape[0].addPoint(pv4.x, pv4.y);	
			//isPointInPolygon = ComputationalGeometry.pointInPolygon(p, shape[0]);
			isPointInPolygon = shape[0].contains(p);
			
			if (!isPointInPolygon) {
				
				Point pv5 = da.getViewPoint(pointsList.get(5));
				shape[1].addPoint(pv5.x, pv5.y);
				Point pv6 = da.getViewPoint(pointsList.get(6));
				shape[1].addPoint(pv6.x, pv6.y);
				Point pv11 = da.getViewPoint(pointsList.get(11));
				shape[1].addPoint(pv11.x, pv11.y);
				Point pv0 = da.getViewPoint(pointsList.get(4));
				shape[1].addPoint(pv0.x, pv0.y);	
				//isPointInPolygon = ComputationalGeometry.pointInPolygon(p, shape[1]);
				isPointInPolygon = shape[1].contains(p);
			}
			
			if (!isPointInPolygon) {
				
				Point pv9 = da.getViewPoint(pointsList.get(5));
				shape[2].addPoint(pv9.x, pv9.y);
				Point pv10 = da.getViewPoint(pointsList.get(6));
				shape[2].addPoint(pv10.x, pv10.y);
				Point pv7 = da.getViewPoint(pointsList.get(11));
				shape[2].addPoint(pv7.x, pv7.y);
				Point pv8 = da.getViewPoint(pointsList.get(4));
				shape[2].addPoint(pv8.x, pv8.y);	
				//isPointInPolygon = ComputationalGeometry.pointInPolygon(p, shape[0]);
				isPointInPolygon = shape[2].contains(p);
				
			}	
		
			return isPointInPolygon;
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
	 * @return the pointsList
	 */
	public ArrayList<IPoint3d> getPointsList() {
		return pointsList;
	}

	/**
	 * @param pointsList the pointsList to set
	 */
	public void setPointsList(ArrayList<IPoint3d> pointsList) {
		this.pointsList = pointsList;
	}

}
