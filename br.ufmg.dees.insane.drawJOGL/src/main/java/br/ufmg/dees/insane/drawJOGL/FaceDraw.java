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
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.GeneralPath;
import java.util.LinkedList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class represents a face draw.
 * @author Samuel Penna, Carlos Belém.
 * @since December 2008
 * @version 29/12/2008
 */
public class FaceDraw extends Draw {

	private Polygon shape;
	private LinkedList<Vertex> verticesList;
	private double[] normal = new double[3];
	
	/**
	 * The constructor of this class.
	 * @param verticesList the face vertices.
	 * @param view the view.
	 * @param represents the represents.
	 */
	public FaceDraw(LinkedList<Vertex> verticesList, IViewJOGL view, Object represents) {
		this.verticesList = verticesList;
		this.setView(view);
		this.setRepresents(represents);
	}

	/** {@inheritDoc} */
	public void draw(GL gl) {
		gl.glRenderMode(GL.GL_RENDER);
	
		gl.glEnable(GL.GL_LIGHT0); // Enable Default Light
		gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
		gl.glEnable(GL.GL_COLOR_MATERIAL);
		//float[] lpos0 = {0.0f,0.0f,-100.0f,0.5f};
		//gl.glLightfv(GL.GL_LIGHT0, GL.GL_POSITION, lpos0, 0);
        
		float[] colors = new float[3];
		this.getColor().getRGBColorComponents(colors);
		gl.glBegin(GL.GL_POLYGON);
		gl.glNormal3d(normal[0], normal[1], normal[2]);
		gl.glColor3f(colors[0], colors[1], colors[2]);
		for (int i = 0; i < verticesList.size(); i++) {
			IPoint3d p = ((Vertex) verticesList.get(i)).getCoords();
			double x = p.getX();
			double y = p.getY();
			double z = p.getZ();
			gl.glVertex3d(x, y, z);
		}
		gl.glEnd();
		
		gl.glDisable(GL.GL_LIGHT0);      	// Enable Default Light
        gl.glDisable(GL.GL_LIGHTING);		// Enable Lighting
        gl.glDisable(GL.GL_COLOR_MATERIAL);  
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {
		shape = new Polygon();
		double[] xcoords = new double[verticesList.size()];
		double[] ycoords = new double[verticesList.size()];
		
		for (int i = 0; i < verticesList.size(); i++) {
			IPoint3d p3d = verticesList.get(i).getCoords();
			xcoords[i] = p3d.getX();
			ycoords[i] = p3d.getY();
		}
		
		return ComputationalGeometry.pointInPolygon(p, shape);
	}
	
	/** {@inheritDoc} */
	public boolean contains(IPoint3d p) {
		GeneralPath gp = new GeneralPath();
		gp.moveTo(verticesList.get(0).getCoords().getX(), verticesList.get(0).getCoords().getY());
		for (int i = 1; i < verticesList.size(); i++) {
			IPoint3d pp = verticesList.get(i).getCoords();
			gp.lineTo(pp.getX(), pp.getY());			
		}
		gp.closePath();
			
		return gp.contains(p.getX(), p.getY());			
	}
	
	/**
	 * Returns the draw bounds in device units.
	 * @return the draw bounds
	 */
	public Rectangle getBounds() {
		return new Rectangle();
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
	 * Return the LinkedList.
	 * @return the verticesList the LinkedList.
	 */
	public LinkedList<Vertex> getVerticesList() {
		return verticesList;
	}

	/**
	 * Set the LinkedList to verticesList.
	 * @param verticesList the verticesList to set
	 */
	public void setVerticesList(LinkedList<Vertex> verticesList) {
		this.verticesList = verticesList;
	}
	
	/**
	 * Return the double[].
	 * @return the normal the double[].
	 */
	public double[] getNormal() {
		return normal;
	}

	/**
	 * Set the double[] to normal.
	 * @param normal the normal to set
	 */
	public void setNormal(double[] normal) {
		this.normal = normal;
	}
}
