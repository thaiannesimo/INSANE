/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.model.prep.mesh.element.MeshElement;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshNode;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * A class representing a set of loadings.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since 2006, last modified October 2007
 */
public class MeshLoading implements Serializable{

	private static final long serialVersionUID = 1L;

	private String label;
	private HashMap<MeshNode, PointValues> nodalLoads;
	private ArrayList<MeshInitialEquivalentNodalLoad> iniEqNodalLoads;
	private HashMap<MeshElement, ArrayList<MeshPointLoad>> elmPointLoads;
	private HashMap<MeshElement, ArrayList<MeshElementLoad>> elmLineLoads;
	private HashMap<MeshElement, ArrayList<MeshElementLoad>> elmAreaLoads;
	private HashMap<MeshElement, ArrayList<MeshElementLoad>> elmVolumeLoads;
	private HashMap<MeshElement, DoublePointValues> elmThermalLoad;

	public MeshLoading() {
		this.nodalLoads = new HashMap<MeshNode, PointValues>(2);
		this.iniEqNodalLoads = new ArrayList<MeshInitialEquivalentNodalLoad>(2);
		this.elmPointLoads = new HashMap<MeshElement, ArrayList<MeshPointLoad>>(2);
		this.elmLineLoads = new HashMap<MeshElement, ArrayList<MeshElementLoad>>(2);
		this.elmAreaLoads = new HashMap<MeshElement, ArrayList<MeshElementLoad>>(2);
		this.elmVolumeLoads = new HashMap<MeshElement, ArrayList<MeshElementLoad>>(2);
		this.elmThermalLoad = new HashMap<MeshElement, DoublePointValues>(2);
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
	public HashMap<MeshNode, PointValues> getNodalValues() {
		return this.nodalLoads;
	}

	/**
	 * The method set the field nodalValues from the parameter nodalValues.
	 * @param nodalValues  The nodalValues to set.
	 */
	public void setNodalValues(HashMap<MeshNode, PointValues> nodalValues) {
		this.nodalLoads = nodalValues;
	}

	/** Returns the node point values.
	 * @param key A node.
	 * @return The node point values.
	 */
	public PointValues getNodalValues(MeshNode key) {
		return nodalLoads.get(key);
	}

	/** 
	 * Returns true if the nodalValues has the node as key.
	 * @param key A node.
	 * @return True if the map has the node as key.
	 */
	public boolean nodalValuesContainsKey(MeshNode key) {
		return nodalLoads.containsKey(key);
	}

	/** 
	 * Sets a point value at a key of nodalValues.
	 * @param key A node.
	 * @param pv The node point values to set.
	 */
	public void setNodalValues(MeshNode key, PointValues pv) {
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
	public HashMap<MeshElement, ArrayList<MeshPointLoad>> getElmPointLoads() {
		return this.elmPointLoads;
	}

	/**
	 * The method set the field elmPointLoads from the parameter elmPointLoads.
	 * @param elmPointLoads  The elmPointLoads to set.
	 */
	public void setElmPointLoads(HashMap<MeshElement, ArrayList<MeshPointLoad>> elmPointLoads) {
		this.elmPointLoads = elmPointLoads;
	}

	/** 
	 * Returns the element point loads list.
	 * @param key An element.
	 * @return The corresponding point loads list.
	 */
	public ArrayList<MeshPointLoad> getElmPointLoad(MeshElement key) {
		return elmPointLoads.get(key);
	}

	/** 
	 * Returns true if the elmPointLoads has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmPointLoadContainsKey(MeshElement key) {
		return elmPointLoads.containsKey(key);
	}

	/** 
	 * Sets an ArrayList of PointLoad at a key of elmValues.
	 * @param key An element.
	 * @param pv The ArrayList of PointLoad to set.
	 */
	public void setElmPointLoad(MeshElement key, ArrayList<MeshPointLoad> obj) {
		this.elmPointLoads.put(key, obj);
	}

	/**
	 * This method adds an object to an ArrayList stored in the HashMap ElementValues.
	 * @param key The key corresponding to the ArrayList in ElementValues.
	 * @param value The object to be added to the ArrayList.
	 */
	public void addPointLoad(MeshElement key, MeshPointLoad value) {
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
	public HashMap<MeshElement, ArrayList<MeshElementLoad>> getElmLineLoads() {
		return this.elmLineLoads;
	}

	/**
	 * The method returns the nodalValues.
	 * @return  Returns the nodalValues.
	 */
	public HashMap<MeshElement, ArrayList<MeshElementLoad>> getElmAreaLoads() {
		return this.elmAreaLoads;
	}

	/**
	 * The method returns the nodalValues.
	 * @return  Returns the nodalValues.
	 */
	public HashMap<MeshElement, ArrayList<MeshElementLoad>> getElmVolumeLoads() {
		return this.elmVolumeLoads;
	}

	/**
	 * The method set the field elmLineLoads from the parameter elmLineLoads.
	 * @param elmPointLoads  The elmLineLoads to set.
	 */
	public void setElmLineLoads(HashMap<MeshElement, ArrayList<MeshElementLoad>> elmLineLoads) {
		this.elmLineLoads = elmLineLoads;
	}

	/** 
	 * Returns the element line loads list.
	 * @param key An element.
	 * @return The corresponding line loads list.
	 */
	public ArrayList<MeshElementLoad> getElmLineLoad(MeshElement key) {
		return elmLineLoads.get(key);
	}

	/** 
	 * Returns true if the elmLineLoads has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmLineLoadContainsKey(MeshElement key) {
		return elmLineLoads.containsKey(key);
	}

	/** 
	 * Sets an ArrayList of ElementLoad at a key of elmValues.
	 * @param key An element.
	 * @param pv The ArrayList of ElementLoad to set.
	 */
	public void setElmLineLoad(MeshElement key, ArrayList<MeshElementLoad> obj) {
		this.elmLineLoads.put(key, obj);
	}

	/**
	 * This method adds an object to an ArrayList stored in the HashMap ElementValues.
	 * @param key The key corresponding to the ArrayList in ElementValues.
	 * @param value The object to be added to the ArrayList.
	 */
	public void addLineLoad(MeshElement key, MeshElementLoad value) {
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
	 * @param elmPointLoads  The elmAreaLoads to set.
	 */
	public void setElmAreaLoads(HashMap<MeshElement, ArrayList<MeshElementLoad>> elmAreaLoads) {
		this.elmAreaLoads = elmAreaLoads;
	}

	/** 
	 * Returns the element Area loads list.
	 * @param key An element.
	 * @return The corresponding Area loads list.
	 */
	public ArrayList<MeshElementLoad> getElmAreaLoad(MeshElement key) {
		return elmAreaLoads.get(key);
	}

	/** 
	 * Returns true if the elmAreaLoads has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmAreaLoadContainsKey(MeshElement key) {
		return elmAreaLoads.containsKey(key);
	}

	/** 
	 * Sets an ArrayList of ElementLoad at a key of elmValues.
	 * @param key An element.
	 * @param pv The ArrayList of ElementLoad to set.
	 */
	public void setElmAreaLoad(MeshElement key, ArrayList<MeshElementLoad> obj) {
		this.elmAreaLoads.put(key, obj);
	}

	/**
	 * This method adds an object to an ArrayList stored in the HashMap ElementValues.
	 * @param key The key corresponding to the ArrayList in ElementValues.
	 * @param value The object to be added to the ArrayList.
	 */
	public void addAreaLoad(MeshElement key, MeshElementLoad value) {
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
	 * @param elmPointLoads  The elmVolumeLoads to set.
	 */
	public void setElmVolumeLoads(HashMap<MeshElement, ArrayList<MeshElementLoad>> elmVolumeLoads) {
		this.elmVolumeLoads = elmVolumeLoads;
	}

	/** 
	 * Returns the element Volume loads list.
	 * @param key An element.
	 * @return The corresponding Volume loads list.
	 */
	public ArrayList<MeshElementLoad> getElmVolumeLoad(MeshElement key) {
		return elmVolumeLoads.get(key);
	}

	/** 
	 * Returns true if the elmVolumeLoads has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmVolumeLoadContainsKey(MeshElement key) {
		return elmVolumeLoads.containsKey(key);
	}

	/** 
	 * Sets an ArrayList of ElementLoad at a key of elmValues.
	 * @param key An element.
	 * @param pv The ArrayList of ElementLoad to set.
	 */
	public void setElmVolumeLoad(MeshElement key, ArrayList<MeshElementLoad> obj) {
		this.elmVolumeLoads.put(key, obj);
	}

	/**
	 * This method adds an object to an ArrayList stored in the HashMap ElementValues.
	 * @param key The key corresponding to the ArrayList in ElementValues.
	 * @param value The object to be added to the ArrayList.
	 */
	public void addVolumeLoad(MeshElement key, MeshElementLoad value) {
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
	public HashMap<MeshElement, DoublePointValues> getThermalLoads() {
		return this.elmThermalLoad;
	}

	/**
	 * The method set the field elmThermalLoad from the parameter elmThermalLoad.
	 * @param elmThermalLoad  The elmThermalLoad to set.
	 */
	public void setElmThermalLoad(HashMap<MeshElement, DoublePointValues> elmThermalLoad) {
		this.elmThermalLoad = elmThermalLoad;
	}

	/** 
	 * Returns the element thermal load.
	 * @param key An element.
	 * @return The corresponding line loads list.
	 */
	public DoublePointValues getElmThermalLoad(MeshElement key) {
		return elmThermalLoad.get(key);
	}

	/** 
	 * Returns true if the elmThermalLoad has the element as key.
	 * @param key An element.
	 * @return True if the map has the element as key.
	 */
	public boolean elmThermalLoadContainsKey(MeshElement key) {
		return elmThermalLoad.containsKey(key);
	}

	/** 
	 * Sets an DoublePointValues at a key of elmThermalLoad.
	 * @param key An element.
	 * @param pv The DoublePointValues to set.
	 */
	public void setElmThermalLoad(MeshElement key, DoublePointValues obj) {
		this.elmThermalLoad.put(key, obj);
	}

}