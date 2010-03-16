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

/**
 * The class represents a Patch, that is composed of many PointModels.
 * @author Samuel Silva Penna
 * @since 13/06/2006
 */
public class Patch implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * The label of this PointModel.
	 */
	private String label;

	/**
	 * The points of the Patch.
	 */
	private String[] pointsLabels;

	/**
	 * The map that contains the patches informations.
	 */
	private HashMap<String, Object> values;

	/**
	 * The keys list of the map.
	 */
	private ArrayList<String> keys;

	/**
	 * The Default constructor.
	 */
	public Patch() {
		this.values = new HashMap<String, Object>();
		this.keys = new ArrayList<String>();
	}

	/**
	 * The constructor constructs the Patch and initialize the pointsLabels from the parameter pointsLabels.
	 * @param pointsLabels The points that compose the Patch
	 */
	public Patch(String[] pointsLabels) {
		this.pointsLabels = pointsLabels;
		this.values = new HashMap<String, Object>();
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
	public Patch(String label, String[] pointsLabels ,HashMap<String, Object> map) {
		this.label = label;
		this.pointsLabels = pointsLabels;
		this.values = new HashMap<String, Object>(map.size());
		this.keys = new ArrayList<String>();
		for (int i = 0; i < map.size(); i++) {
			String key = (String)map.keySet().toArray()[i];
			this.values.put(key, map.get(key));
			this.keys.add(key);
		}
	}

	/**
	 * The method return the label.
	 * @return Returns The label.
	 */
	public String getLabel() {
		return this.label;
	}

	/**
	 * The method set the field Label from the parameter label.
	 * @param label The label to set.
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * The method return the pointsLabels.
	 * @return Returns The pointsLabels.
	 */
	public String[] getPointsLabels() {
		return pointsLabels;
	}

	/**
	 * The method set the field pointsLabels from the parameter pointsLabels.
	 * @param pointsLabels The pointsLabels to set.
	 */
	public void setPointsLabels(String[] pointsLabels) {
		this.pointsLabels = pointsLabels;
	}

	/**
	 * The method returns a specified value.
	 * @param key The key.
	 * @return The value.
	 */
	public Object getValue(String key) {
		return this.values.get(key);
	}

	
	/**
	 * The method sets a value into a hash map associated with a key.
	 * @param key The key.
	 * @param value The value.
	 */
	public void setValue(String key, Object value) {
		if (!this.keys.contains(key)) {
			this.keys.add(key);
		}
		this.values.put(key, value);
	}

	/**
	 * Returns true if the node has the point values for the key.
	 * @param key The key of the point values.
	 * @return True if the node has the point values for the key.
	 */
	public boolean valuesContainsKey(String key) {
		return this.values.containsKey(key);
	}

	/**
	 * The method return the values.
	 * @return Returns The values.
	 */
	public HashMap<String, Object> getValues() {
		return this.values;
	}

	/**
	 * The method returns the keys of the class hash map.
	 * @return The list of keys of the hash map.
	 */
	public ArrayList<String> getKeys() {
		return keys;
	}

	/**
	 * The method sets the keys list of the class map.
	 * @param keys The list of keys.
	 */
	public void setKeys(ArrayList<String> keys) {
		this.keys = keys;
	}

} // end of this class
