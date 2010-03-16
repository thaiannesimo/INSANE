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

package br.ufmg.dees.insane.model.postp;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class represents a point of the postpModel. 
 * This point has a undefined number of Key/values to be set in a HashMap.
 * @author Samuel Silva Penna
 * @since 13/06/2006
 */
public class PointModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * The label of this PointModel.
	 */
	private String label;

	/**
	 * The coordinate x of this PointModel.
	 */
	private double x;

	/** 
	 * The coordinate y of this PointModel.
	 */
	private double y;

	/** 
	 * The coordinate z of this PointModel.
	 */
	private double z;

	/** 
	 * The coordinates of this PointModel.
	 */
	private IPoint3d coord;

	/** 
	 * The HashMap that Contains the values of this PointModel.
	 */
	private HashMap<String, Object> values;

	/** 
	 * The HashMap that Contains values used to store the smooth values.
	 */
	private HashMap<String, Object> contMap;

	private ArrayList<String> keys;

	/**
	 * The Default constructor.
	 */
	public PointModel() {
		this.values = new HashMap<String, Object>();
		this.contMap = new HashMap<String, Object>();
		this.keys = new ArrayList<String>();
	}

	/**
	 * The constructor contructs a pointModel and initialize the coordinates of this point from the parameter points.
	 * @param point The coords of this PointModel.
	 */
	public PointModel(IPoint3d point) {
		this.x = point.getX();
		this.y = point.getY();
		this.z = point.getZ();
		this.coord = point;
		this.values = new HashMap<String, Object>();
		this.contMap = new HashMap<String, Object>();
		this.keys = new ArrayList<String>();
	}

	/**
	 * The constructor constructs a pointModel and initialize the coordinates and the HashMap of this point 
	 * from the parameters points, Keys and values respectively.
	 * @param label The label of this poinModel
	 * @param point The coordinates of this poinModel
	 * @param keys The Keys of the values to be set
	 * @param values All values of this point
	 */
	public PointModel(String label, IPoint3d point, String[] keys, Object[] values) {
		this.label = label;
		this.x = point.getX();
		this.y = point.getY();
		this.z = point.getZ();
		this.coord = point;
		this.values = new HashMap<String, Object>(keys.length);
		this.keys = new ArrayList<String>();
		for (int i = 0; i < keys.length; i++) {
			this.values.put(keys[i], values[i]);
			this.keys.add(keys[i]);
		}
	}
	
	/**
	 * The constructor constructs a pointModel and initialize the coordinates and the HashMap of this point 
	 * from the parameters points, Keys and values respectively.
	 * @param label The label of this poinModel
	 * @param point The coordinates of this poinModel
	 * @param keys The Keys of the values to be set
	 * @param values All values of this point
	 */
	public PointModel(String label, IPoint3d point,HashMap<String, Object> map) {
		this.label = label;
		this.x = point.getX();
		this.y = point.getY();
		this.z = point.getZ();
		this.coord = point;
		this.values = new HashMap<String, Object>(map.size());
		this.keys = new ArrayList<String>();
		for (int i = 0; i < map.size(); i++) {
			String key = (String)map.keySet().toArray()[i];
			this.values.put(key, map.get(key));
			this.keys.add(key);
		}
	}

	/**
	 * The method put a value with respective key, in values HashMap.
	 * @param key The key of the value.
	 * @param value The respective value.
	 */
	public void putValue(String key, Object value) {
		if (!this.keys.contains(key)) {
			this.keys.add(key);
		}
		this.values.put(key, value);
	}

	/**
	 * The method put a count with respective key, in values HashMap.
	 * @param key The key of the value.
	 * @param value The respective count.
	 */
	public void putCont(String key, Object value) {
		this.contMap.put(key, value);
	}

	/**
	 * The method return a value relative to the passed key.
	 * @param key The key of the value that will be the return.
	 * @return The respective value of the Key.
	 */
	public Object getValue(String key) {
		return this.values.get(key);
	}

	/**
	 * The method return a count relative to the passed key.
	 * @param key The key of the count that will be the return.
	 * @return The respective value of the Key.
	 */
	public Object getCont(String key) {
		return this.contMap.get(key);
	}

	/**
	 * The method return the label.
	 * @return Returns The label.
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * The method set the field label from the parameter label.
	 * @param label The label to set.
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * The method return the values.
	 * @return Returns The values.
	 */
	public HashMap<String, Object> getValues() {
		return values;
	}

	/**
	 * The method set the field values from the parameter values.
	 * @param values The values to set.
	 */
	public void setValues(HashMap<String, Object> values) {
		this.values = values;
	}

	/**
	 * The method return the x.
	 * @return Returns The x.
	 */
	public double getX() {
		return x;
	}

	/**
	 * The method set the field x from the parameter x.
	 * @param x The x to set.
	 */
	public void setX(double x) {
		this.coord.setX(x);
		this.x = x;
	}

	/**
	 * The method return the y.
	 * @return Returns The y.
	 */
	public double getY() {
		return y;
	}

	/**
	 * The method set the field y from the parameter y.
	 * @param y The y to set.
	 */
	public void setY(double y) {
		this.coord.setY(y);
		this.y = y;
	}

	/**
	 * The method return the z.
	 * @return Returns The z.
	 */
	public double getZ() {
		return z;
	}

	/**
	 * The method set the field z from the parameter z.
	 * @param z The z to set.
	 */
	public void setZ(double z) {
		this.coord.setZ(z);
		this.z = z;
	}

	/**
	 * The method return the coordinate.
	 * @return Returns The coordinate.
	 */
	public IPoint3d getCoord() {
		return coord;
	}

	/**
	 * The method set the field coordinate from the parameter coord.
	 * @param coord The coordinate to set.
	 */
	public void setCoord(IPoint3d coord) {
		this.x = coord.getX();
		this.y = coord.getY();
		this.z = coord.getZ();
		this.coord = coord;
	}

	/**
	 * The method set the field keys from the parameter keys.
	 * @return The key list.
	 */
	public ArrayList<String> getKeys() {
		return this.keys;
	}

	/**
	 * The method set the field keys from the parameter keys.
	 * @param keys The keys to set.
	 */
	public void setKeys(ArrayList<String> keys) {
		this.keys = keys;
	}

	/**
	 * The method returns a map that contains counters and keys necessaries to compute the smooth values.
	 * @return The map.
	 */
	public HashMap<String, Object> getContMap() {
		return contMap;
	}

	/**
	 * The method sets the count map.
	 * @param contMap The map.
	 */
	public void setContMap(HashMap<String, Object> contMap) {
		this.contMap = contMap;
	}

} // end of this class
