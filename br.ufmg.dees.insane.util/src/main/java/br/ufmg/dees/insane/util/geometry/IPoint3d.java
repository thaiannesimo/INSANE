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
package br.ufmg.dees.insane.util.geometry;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.io.Serializable;

import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**A 3 element point that is represented by double precision floating point x,y,z coordinates.
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since May 2004
 * @version 06/09/2007
 */
public class IPoint3d implements Serializable, Cloneable {

	private static final long serialVersionUID = 1L;

	/**The x coordinate.*/
	private double x = 0;

	/**The y coordinate.*/
	private double y = 0;

	/**The z coordinate.*/
	private double z = 0;

	/**Constructs and initializes a IPoint3d to (0,0,0).*/
	public IPoint3d() {
		x = 0;
		y = 0;
		z = 0;
	}

	/** 
	 * Constructs and initializes a IPoint3d to (0,0,0).
	 * @param p the base Point2D
	 */
	public IPoint3d(Point2D p) {
		x = p.getX();
		y = p.getY();
		z = 0;
	}

	/**
	 * Constructs and initializes a IPoint3d to (0,0,0).
	 * @param p the base Point
	 */
	public IPoint3d(Point p) {
		x = p.getX();
		y = p.getY();
		z = 0;
	}

	/**
	 * Constructs and initializes a IPoint3d from the array of length 3.
	 * @param p the array of length 3 containing xyz in order
	 */
	public IPoint3d(double[] p) {		
		x = p[0];
		y = p[1];		
		if (p.length > 2) {
			z = p[2];
		}
	}

	/**
	 * Constructs and initializes a IPoint3d from the specified xyz coordinates.
	 * @param x the x coordinate
	 * @param y the y coordinate
	 * @param z the z coordinate
	 */
	public IPoint3d(double x, double y, double z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}

	/**
	 * Constructs and initializes a IPoint3d from the specified xy coordinates.
	 * @param x the x coordinate
	 * @param y the y coordinate
	 */
	public IPoint3d(double x, double y) {
		this.x = x;
		this.y = y;
		this.z = 0;
	}	

	/**
	 * Constructs and initializes a IPoint3d from the specified x coordinates.
	 * @param x the x coordinate
	 */
	public IPoint3d(double x) {
		this.x = x;
		this.y = 0;
		this.z = 0;
	}	

	/**
	 * Constructs and initializes a IPoint3d from the specified IPoint3d.
	 * @param p1 the IPoint3d containing the initialization x y z data
	 */
	public IPoint3d(IPoint3d p1) {
		this.x = p1.x;
		this.y = p1.y;
		this.z = p1.z;
	}

	/** 
	 * Returns the coord x of this point.
	 * @return The coord x of this point.
	 */
	public double getX() {

		return x;

	}

	/** 
	 * Returns the coord y of this point.
	 * @return The coord y of this point.
	 */
	public double getY() {

		return y;

	}

	/** 
	 * Returns the coord z of this point.
	 * @return The coord z of this point.
	 */
	public double getZ() {

		return z;

	}

	/** 
	 * Returns the coords of this point.
	 * @return The coords x, y, z of this point.
	 */
	public double[] getCoords() {
		double[] coords = {this.getX(), this.getY(), this.getZ()};
		return coords;
	}

	/** 
	 * Returns the coords of this point.
	 * @return The coords x, y, z of this point.
	 */
	public IVector toVector() {
		return new IVector(this.getCoords());
	}
	
	/**
	 * Returns the distance between this point and point p1.
	 * @param p1 the other point
	 * @return the distance
	 */
	public final double distance(IPoint3d p1) {
		double x2 = Math.pow(this.x - p1.x, 2);
		double y2 = Math.pow(this.y - p1.y, 2);
		double z2 = Math.pow(this.z - p1.z, 2);
		double sum = x2 + y2 + z2;
		return Math.sqrt(sum);
	}

	/**
	 * Returns the square of the distance between this point and point p1.
	 * @param p1 the other point
	 * @return the square of the distance
	 */
	public final double distanceSquared(IPoint3d p1) {
		double x2 = Math.pow(this.x - p1.x, 2);
		double y2 = Math.pow(this.y - p1.y, 2);
		double z2 = Math.pow(this.z - p1.z, 2);
		double sum = x2 + y2 + z2;
		return sum;
	}

	/** {@inheritDoc} */
	@Override
	public final boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if ((obj == null) || (obj.getClass() != this.getClass())) {
			return false;
		}
		IPoint3d p = (IPoint3d) obj;
		return (this.getX() == p.getX() && this.getY() == p.getY() && this.getZ() == p.getZ());
	}

	/** {@inheritDoc} */
	@Override
	public int hashCode() {
		int hash = 7;
		hash = 31 * hash + (int) this.getX();
		hash = 31 * hash + (int) this.getY();
		hash = 31 * hash + (int) this.getZ();
		return hash;
	}
	
	/** {@inheritDoc} */
	@Override
	public Object clone() {
		try {
			IPoint3d newP3d = (IPoint3d) super.clone();
			return newP3d;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

	/**
	 * @param s scale
	 */
	public void scale(double s) {
		this.x = this.x * s;
		this.y = this.y * s;
		this.z = this.z * s;
	}
	
	/**
	 * @param x the x to set
	 */
	public void setX(double x) {
		this.x = x;
	}

	/**
	 * @param y the y to set
	 */
	public void setY(double y) {
		this.y = y;
	}

	/**
	 * @param z the z to set
	 */
	public void setZ(double z) {
		this.z = z;
	}
	
	/**
	 * Returns a double with the distance between the two points and evaluates the
	 * direction cosines of the vector defined with this point, as an initial point,
	 * to point p1, as the ending point, saving its values in rDirectionCos.
	 * @param p1 The ending point.
	 * @param rDirectionCos The direction cosines.
	 * @return dR The distance.
	 */

	public double computeRadiusAndDirectionData(IPoint3d p1, IVector rDirectionCos) {

		double dR = this.distance(p1);

		if (dR > 0.0001) {
			for (int i = 0; i < rDirectionCos.getSize(); i++) {
				rDirectionCos.setElement(i, (1 / dR) * (p1.getCoords()[i] - this.getCoords()[i]));			
			}
		} else {
			throw new Error("Integration point extremely close to Node or at the same coordinates - This should never happen!");
		}		

		return dR;
	}
}
