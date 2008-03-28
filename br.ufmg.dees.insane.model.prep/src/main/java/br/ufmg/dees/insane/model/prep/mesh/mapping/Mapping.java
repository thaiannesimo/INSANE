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
package br.ufmg.dees.insane.model.prep.mesh.mapping;

import java.awt.geom.Point2D;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class to represents a mapping.
 * @author Brugiolo, Marcos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since January, 2005
 * @version 13/12/2007
 */
public class Mapping implements Cloneable {
	
	private ArrayList<IPoint3d>    mapPoints  	= new ArrayList<IPoint3d>();
	private ArrayList<MapElement>  mapElements  = new ArrayList<MapElement>();
	private int mapPlane = 1; // 1 = XY  |  2 = XZ  |  3 = YZ  |  4 = Slopped
	
//  ****************************************************************************
	
	/** The default constructor. */
	public Mapping() {
	}
	
//  ****************************************************************************
	
	/**
	 * @return the mapPoints
	 */
	public ArrayList<IPoint3d> getMapPoints() {
		return mapPoints;
	}

	/**
	 * @param mapPoints the mapPoints to set
	 */
	public void setMapPoints(ArrayList<IPoint3d> mapPoints) {
		this.mapPoints = mapPoints;
	}
	
//  ****************************************************************************
	
	/**
	 * @return elements
	 */
	public ArrayList<MapElement> getMapElements() {
		return mapElements;
	}

	/**
	 * @param elements the elements to set
	 */
	public void setMapElements(ArrayList<MapElement> elements) {
		this.mapElements = elements;
	}

	/**
	 * @return the mapPlane
	 */
	public int getMapPlane() {
		return mapPlane;
	}

	/**
	 * @param mapPlane the mapPlane to set
	 */
	public void setMapPlane(int mapPlane) {
		this.mapPlane = mapPlane;
	}	
	
//  ****************************************************************************
	
	/**
	 * Returns a 2d point for the mapping in the current plane.
	 * @param p3d The 3d point (x,y,z).
	 * @return a new Point2D: (x,y) or (x,z) or (y,z).
	 */
	public Point2D getPointOnCurrentPlane(IPoint3d p3d) {
		Point2D p2d;
		
		if (this.getMapPlane() == 1) {
			p2d = new Point2D.Double(p3d.getX(), p3d.getY());
		} else if (this.getMapPlane() == 2) {
			p2d = new Point2D.Double(p3d.getX(), p3d.getZ());
		} else {
			p2d = new Point2D.Double(p3d.getY(), p3d.getZ());
		}
		return p2d;
	}
	
//  ****************************************************************************
	
	/**
	 * This method makes a new 3d point at the mapping plane.
	 * <p>If the plane is XY: p3d = (a, b, c.z);</p>
	 * <p>If the plane is XZ: p3d = (a, c.y, b);</p>
	 * <p>If the plane is YZ: p3d = (c.x, a, b);</p>
	 * @param a The first map coordinate;
	 * @param b The second map coordinate;
	 * @param c The first point of the region;
	 * @return The new 3d point.
	 */
	public IPoint3d makeNewMapPoint(double a, double b, IPoint3d c) {
		IPoint3d p3d = new IPoint3d();
		
		if (this.getMapPlane() == 1) {
			p3d = new IPoint3d(a, b, c.getZ());
		} else if (this.getMapPlane() == 2) {
			p3d = new IPoint3d(a, c.getY(), b);
		} else if (this.getMapPlane() == 3) {
			p3d = new IPoint3d(c.getX(), a, b);
		}
		return p3d;
	}
	

//  ****************************************************************************
}
