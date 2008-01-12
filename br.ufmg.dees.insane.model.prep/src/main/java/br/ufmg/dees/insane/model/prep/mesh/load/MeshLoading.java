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

import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * A class representing a set of loadings.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october/2007
 * @version 11/01/2008
 */
public class MeshLoading implements Serializable {

	private static final long serialVersionUID = 1L;

	private String label;
	private Color color = Color.GREEN;
	private Boolean isVisible = true;
	private HashMap<Vertex, PointValues> nodalLoads;
	private ArrayList<MeshInitialEquivalentNodalLoad> iniEqNodalLoads;
	private HashMap<String, ArrayList<MeshPointLoad>> elmPointLoads;
	private HashMap<String, ArrayList<MeshElementLoad>> elmLineLoads;
	private HashMap<String, ArrayList<MeshElementLoad>> elmAreaLoads;
	private HashMap<String, ArrayList<MeshElementLoad>> elmVolumeLoads;
	private HashMap<String, DoublePointValues> elmThermalLoad;

	/** The Constructor. */
	public MeshLoading() {
		this.nodalLoads = new HashMap<Vertex, PointValues>(2);
		this.iniEqNodalLoads = new ArrayList<MeshInitialEquivalentNodalLoad>(2);
		this.elmPointLoads = new HashMap<String, ArrayList<MeshPointLoad>>(2);
		this.elmLineLoads = new HashMap<String, ArrayList<MeshElementLoad>>(2);
		this.elmAreaLoads = new HashMap<String, ArrayList<MeshElementLoad>>(2);
		this.elmVolumeLoads = new HashMap<String, ArrayList<MeshElementLoad>>(2);
		this.elmThermalLoad = new HashMap<String, DoublePointValues>(2);
	}

	/**
	 * @return Returns the label.
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * @param label The label to set.
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * The method returns the nodalValues.
	 * @return  Returns The nodalValues.
	 */
	public HashMap<Vertex, PointValues> getNodalValues() {
		return this.nodalLoads;
	}

	/**
	 * The method set the field nodalValues from the parameter nodalValues.
	 * @param nodalValues  The nodalValues to set.
	 */
	public void setNodalValues(HashMap<Vertex, PointValues> nodalValues) {
		this.nodalLoads = nodalValues;
	}

	/** Returns the node point values.
	 * @param key A node.
	 * @return The node point values.
	 */
	public PointValues getNodalValues(Vertex key) {
		return nodalLoads.get(key);
	}

	/** 
	 * Returns true if the nodalValues has the node as key.
	 * @param key A node.
	 * @return True if the map has the node as key.
	 */
	public boolean nodalValuesContainsKey(Vertex key) {
		return nodalLoads.containsKey(key);
	}

	/** 
	 * Sets a point value at a key of nodalValues.
	 * @param key A node.
	 * @param pv The node point values to set.
	 */
	public void setNodalValues(Vertex key, PointValues pv) {
		this.nodalLoads.put(key, pv);
	}

	/**
	 * The method returns the iniEqNodalLoads.
	 * @return  Returns The iniEqNodalLoads.
	 */
	public ArrayList<MeshInitialEquivalentNodalLoad> getIniEqNodalLoad() {
		return this.iniEqNodalLoads;
	}

	/**
	 * The method set the field iniEqNodalLoads from the parameter iniEqNodalLoads.
	 * @param iniEqNodalLoads  The iniEqNodalLoads to set.
	 */
	public void setIniEqNodalLoad(ArrayList<MeshInitialEquivalentNodalLoad> iniEqNodalLoads) {
		this.iniEqNodalLoads = iniEqNodalLoads;
	}

	/** 
	 * Adds an initial equivalent nodal load to list.
	 * @param pv The Initial Equivalent Nodal Load to set.
	 */
	public void addInitialEquivalentNodalLoad(MeshInitialEquivalentNodalLoad pv) {
		this.iniEqNodalLoads.add(pv);
	}

	/**
	 * The method returns the elmPointLoads.
	 * @return  Returns the elmPointLoads.
	 */
	public HashMap<String, ArrayList<MeshPointLoad>> getElmPointLoads() {
		return this.elmPointLoads;
	}

	/**
	 * The method set the field elmPointLoads from the parameter elmPointLoads.
	 * @param elmPointLoads  The elmPointLoads to set.
	 */
	public void setElmPointLoads(HashMap<String, ArrayList<MeshPointLoad>> elmPointLoads) {
		this.elmPointLoads = elmPointLoads;
	}

	/** 
	 * Returns the element point loads list.
	 * @param key An element.
	 * @return The corresponding point loads list.
	 */
	public ArrayList<MeshPointLoad> getElmPointLoad(String key) {
		return elmPointLoads.get(key);
	}

	/** 
	 * Returns true if the elmPointLoads has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmPointLoadContainsKey(String key) {
		return elmPointLoads.containsKey(key);
	}

	/** 
	 * Sets an ArrayList of PointLoad at a key of elmValues.
	 * @param key An element.
	 * @param obj The ArrayList of PointLoad to set.
	 */
	public void setElmPointLoad(String key, ArrayList<MeshPointLoad> obj) {
		this.elmPointLoads.put(key, obj);
	}

	/**
	 * This method adds an object to an ArrayList stored in the HashMap ElementValues.
	 * @param key The key corresponding to the ArrayList in ElementValues.
	 * @param value The object to be added to the ArrayList.
	 */
	public void addPointLoad(String key, MeshPointLoad value) {
		ArrayList<MeshPointLoad> list;
		if (elmPointLoads.containsKey(key)) {
			list = elmPointLoads.get(key);
		} else {
			list = new ArrayList<MeshPointLoad>();
		}
		list.add(value);
		elmPointLoads.put(key, list);
	}

	/**
	 * The method returns the nodalValues.
	 * @return  Returns the nodalValues.
	 */
	public HashMap<String, ArrayList<MeshElementLoad>> getElmLineLoads() {
		return this.elmLineLoads;
	}

	/**
	 * The method returns the nodalValues.
	 * @return  Returns the nodalValues.
	 */
	public HashMap<String, ArrayList<MeshElementLoad>> getElmAreaLoads() {
		return this.elmAreaLoads;
	}

	/**
	 * The method returns the nodalValues.
	 * @return  Returns the nodalValues.
	 */
	public HashMap<String, ArrayList<MeshElementLoad>> getElmVolumeLoads() {
		return this.elmVolumeLoads;
	}

	/**
	 * The method set the field elmLineLoads from the parameter elmLineLoads.
	 * @param elmLineLoads  The elmLineLoads to set.
	 */
	public void setElmLineLoads(HashMap<String, ArrayList<MeshElementLoad>> elmLineLoads) {
		this.elmLineLoads = elmLineLoads;
	}

	/** 
	 * Returns the element line loads list.
	 * @param key An element.
	 * @return The corresponding line loads list.
	 */
	public ArrayList<MeshElementLoad> getElmLineLoad(String key) {
		return elmLineLoads.get(key);
	}

	/** 
	 * Returns true if the elmLineLoads has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmLineLoadContainsKey(String key) {
		return elmLineLoads.containsKey(key);
	}

	/** 
	 * Sets an ArrayList of ElementLoad at a key of elmValues.
	 * @param key An element.
	 * @param obj The ArrayList of ElementLoad to set.
	 */
	public void setElmLineLoad(String key, ArrayList<MeshElementLoad> obj) {
		this.elmLineLoads.put(key, obj);
	}

	/**
	 * This method adds an object to an ArrayList stored in the HashMap ElementValues.
	 * @param key The key corresponding to the ArrayList in ElementValues.
	 * @param value The object to be added to the ArrayList.
	 */
	public void addLineLoad(String key, MeshElementLoad value) {
		ArrayList<MeshElementLoad> list;
		if (elmLineLoads.containsKey(key)) {
			list = elmLineLoads.get(key);
		} else {
			list = new ArrayList<MeshElementLoad>();
		}
		list.add(value);
		elmLineLoads.put(key, list);
	}

	/**
	 * The method set the field elmAreaLoads from the parameter elmLineLoads.
	 * @param elmAreaLoads  The elmAreaLoads to set.
	 */
	public void setElmAreaLoads(HashMap<String, ArrayList<MeshElementLoad>> elmAreaLoads) {
		this.elmAreaLoads = elmAreaLoads;
	}

	/** 
	 * Returns the element Area loads list.
	 * @param key An element.
	 * @return The corresponding Area loads list.
	 */
	public ArrayList<MeshElementLoad> getElmAreaLoad(String key) {
		return elmAreaLoads.get(key);
	}

	/** 
	 * Returns true if the elmAreaLoads has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmAreaLoadContainsKey(String key) {
		return elmAreaLoads.containsKey(key);
	}

	/** 
	 * Sets an ArrayList of ElementLoad at a key of elmValues.
	 * @param key An element.
	 * @param obj The ArrayList of ElementLoad to set.
	 */
	public void setElmAreaLoad(String key, ArrayList<MeshElementLoad> obj) {
		this.elmAreaLoads.put(key, obj);
	}

	/**
	 * This method adds an object to an ArrayList stored in the HashMap ElementValues.
	 * @param key The key corresponding to the ArrayList in ElementValues.
	 * @param value The object to be added to the ArrayList.
	 */
	public void addAreaLoad(String key, MeshElementLoad value) {
		ArrayList<MeshElementLoad> list;
		if (elmAreaLoads.containsKey(key)) {
			list = elmAreaLoads.get(key);
		} else {
			list = new ArrayList<MeshElementLoad>();
		}
		list.add(value);
		elmAreaLoads.put(key, list);
	}

	/**
	 * The method set the field elmVolumeLoads from the parameter elmVolumeLoads.
	 * @param elmVolumeLoads  The elmVolumeLoads to set.
	 */
	public void setElmVolumeLoads(HashMap<String, ArrayList<MeshElementLoad>> elmVolumeLoads) {
		this.elmVolumeLoads = elmVolumeLoads;
	}

	/** 
	 * Returns the element Volume loads list.
	 * @param key An element.
	 * @return The corresponding Volume loads list.
	 */
	public ArrayList<MeshElementLoad> getElmVolumeLoad(String key) {
		return elmVolumeLoads.get(key);
	}

	/** 
	 * Returns true if the elmVolumeLoads has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmVolumeLoadContainsKey(String key) {
		return elmVolumeLoads.containsKey(key);
	}

	/** 
	 * Sets an ArrayList of ElementLoad at a key of elmValues.
	 * @param key An element.
	 * @param obj The ArrayList of ElementLoad to set.
	 */
	public void setElmVolumeLoad(String key, ArrayList<MeshElementLoad> obj) {
		this.elmVolumeLoads.put(key, obj);
	}

	/**
	 * This method adds an object to an ArrayList stored in the HashMap ElementValues.
	 * @param key The key corresponding to the ArrayList in ElementValues.
	 * @param value The object to be added to the ArrayList.
	 */
	public void addVolumeLoad(String key, MeshElementLoad value) {
		ArrayList<MeshElementLoad> list;
		if (elmVolumeLoads.containsKey(key)) {
			list = elmVolumeLoads.get(key);
		} else {
			list = new ArrayList<MeshElementLoad>();
		}
		list.add(value);
		elmVolumeLoads.put(key, list);
	}

	/**
	 * The method returns the elmThermalLoad.
	 * @return  Returns the elmThermalLoad.
	 */
	public HashMap<String, DoublePointValues> getThermalLoads() {
		return this.elmThermalLoad;
	}

	/**
	 * The method set the field elmThermalLoad from the parameter elmThermalLoad.
	 * @param elmThermalLoad  The elmThermalLoad to set.
	 */
	public void setElmThermalLoad(HashMap<String, DoublePointValues> elmThermalLoad) {
		this.elmThermalLoad = elmThermalLoad;
	}

	/** 
	 * Returns the element thermal load.
	 * @param key An element.
	 * @return The corresponding line loads list.
	 */
	public DoublePointValues getElmThermalLoad(String key) {
		return elmThermalLoad.get(key);
	}

	/** 
	 * Returns true if the elmThermalLoad has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmThermalLoadContainsKey(String key) {
		return elmThermalLoad.containsKey(key);
	}

	/** 
	 * Sets an DoublePointValues at a key of elmThermalLoad.
	 * @param key An element.
	 * @param obj The DoublePointValues to set.
	 */
	public void setElmThermalLoad(String key, DoublePointValues obj) {
		this.elmThermalLoad.put(key, obj);
	}

	/**
	 * @return the color
	 */
	public Color getColor() {
		return color;
	}

	/**
	 * @param color the color to set
	 */
	public void setColor(Color color) {
		this.color = color;
	}

	/**
	 * @return the isVisible
	 */
	public Boolean getIsVisible() {
		return isVisible;
	}

	/**
	 * @param isVisible the isVisible to set
	 */
	public void setIsVisible(Boolean isVisible) {
		this.isVisible = isVisible;
	}	
}
