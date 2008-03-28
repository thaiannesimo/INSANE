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
package br.ufmg.dees.insane.model.prep.mesh.load;

import java.io.Serializable;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * A class representing a concentrated load.
 * @author  Ferreira, Reginaldo & Pitangueira, Roque
 * @since  September 2003, modified October 2007
 */

public class MeshPointLoad implements Serializable {
	
	private static final long serialVersionUID = 1L;

	/** The coord of the application point of this PointLoad. */
	private IPoint3d coord = new IPoint3d();
	
	/** The global coordinates of this MeshPointLoad. */
	private IPoint3d globalCoords = new IPoint3d();
	
	/** The relative distance  from a point. */
	private double relativeDistance;
	
	/** The six possible forces of this PointLoad.<br>*/
	private DoublePointValues load;
		
	/**
	 * Constructs a new PointLoad.
	 */
	public MeshPointLoad() {
		load = new DoublePointValues();
	}
	
	/**
	 * Constructs a new PointLoad as a copy of the given one.
	 * @param pl the PointLoad to be copied
	 */
	public MeshPointLoad(MeshPointLoad pl) {
		this.setCoord(pl.getCoord().getX(), pl.getCoord().getY(), pl.getCoord().getZ());
		this.setLoad(new DoublePointValues(pl.getLoads()));
	}
	
	/**
	 * Returns the size of this PointLoad.
	 * @return The size for this PointLoad
	 */
	public int getSize() {
		return load.getSize();
	}
	
	/** Returns the force of this PointLoad at the specified position.
	*@param a The position of the load.
	*@return The force at the specified position.
	*/
	public double getLoad(int a) {
		return (load.getDoublePointValue(a));
	}
	
	/** Return the force of this PointLoad.
	*@return The DoublePointValues with the all forces of this PointLoad.
	*/
	public DoublePointValues getLoads()	{
		return load;
	}
	
	/** Sets the force of this PointLoad at the specified position.
	*@param a The position of the force.
	*@param b The force at the specified position.
	*/
	public void setLoad(int a, double b) {
		load.setPointValueAsDouble(a, b);
	}
	
	/**
	 * Set the force of this PointLoad.
	 * @param a  The DoublePointValues with all possible forces of this PointLoad.
	 */
	public void setLoad(DoublePointValues a) {
		load = a;
	}
	
	/** Set the value of force to the sum of itself and a.
	*@param a The IVector that will be added.
	*/
	public void addLoad(DoublePointValues a) {
		load.add(a);
	}
	
	/**
	 * Returns the application point of this PointLoad.
	 * @return  The application point of this PointLoad.
	 */
	public IPoint3d getCoord() {
		return (coord);
	}
	
	/**
	 * Sets the application point of this PointLoad.
	 * @param a  The application point of this PointLoad.
	 */
	public void setCoord(IPoint3d a) {
		coord = a;
	}
	
	/** Sets the application point of this PointLoad.
	*@param x The coord X of the application point of this PointLoad.
	*@param y The coord Y of the application point of this PointLoad.
	*@param z The coord Z of the application point of this PointLoad.
	*/
	public void setCoord(double x, double y, double z) {
		IPoint3d aux = new IPoint3d(x, y, z);
		coord = aux;
	}
	
	/**
	 * @return the globalCoords
	 */
	public IPoint3d getGlobalCoords() {
		return globalCoords;
	}

	/**
	 * @param globalCoords the globalCoords to set
	 */
	public void setGlobalCoords(IPoint3d globalCoords) {
		this.globalCoords = globalCoords;
	}	

	/**
	 * @return the relativeDistance
	 */
	public double getRelativeDistance() {
		return relativeDistance;
	}

	/**
	 * @param relativeDistance the relativeDistance to set
	 */
	public void setRelativeDistance(double relativeDistance) {
		this.relativeDistance = relativeDistance;
	}
}
