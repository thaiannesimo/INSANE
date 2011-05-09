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

package br.ufmg.dees.insane.model.postp.oldPostpModel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * This class represent the basics structures of this PostpModel.
 * The fields can be initiate by a points list and a defined Boudaries,
 * or a points list and the respectives Patches, or just a points list.
 * @author Samuel Silva Penna
 * @since 13/06/2006
 */
public class OldStepPostp implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 
	 * The label of this PostpModel.
	 */
	private String label;

	/** 
	 * The patches list of this PostpModel.
	 */
	private ArrayList<OldGeoPostpModel> geoPostpModelList;

	/** 
	 * The values of this Step.  
	 */
	private HashMap<String, Object> stepValues;

	private static String solutionType = "SOLUTION_TYPE";

	private ArrayList<String> keys;

	/** 
	 * The default constructor.
	 */
	public OldStepPostp() {
		this.geoPostpModelList = new ArrayList<OldGeoPostpModel>();
		this.stepValues = new HashMap<String, Object>();
		this.keys = new ArrayList<String>();
	}

	/**
	 * The method add a post processor geometric model into a list.
	 * @param geoPostpModel The geometric model
	 */
	public void addGeoPostpModel(OldGeoPostpModel geoPostpModel) {
		this.geoPostpModelList.add(geoPostpModel);
	}

	/**
	 * The method add a post processor geometric model in a specified position of the list.
	 * @param index The position.
	 * @param geoPostpModel The geometric model.
	 */
	public void addGeoPostpModel(int index, OldGeoPostpModel geoPostpModel) {
		this.geoPostpModelList.add(index, geoPostpModel);
	}

	/**
	 * Remove a Step from the list.
	 * @param label The label of the step to be removed
	 * @return Geopostp.
	 */
	public OldGeoPostpModel getGeoPostpModel(String label) {
		OldGeoPostpModel model = null;
		ListIterator<OldGeoPostpModel> i = this.geoPostpModelList.listIterator();
		while (i.hasNext()) {
			OldGeoPostpModel s = i.next();
			if (s.getLabel().equals(label)) {
				model = s;
			}
		}
		return model;
	}

	/**
	 * Remove a Step from the list.
	 * @param label The label of the step to be removed
	 */
	public void removeGeoPostpModel(String label) {
		ListIterator<OldGeoPostpModel> i = this.geoPostpModelList.listIterator();
		while (i.hasNext()) {
			OldGeoPostpModel s = i.next();
			if (s.getLabel().equals(label)) {
				this.geoPostpModelList.remove(s);
			}
		}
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
	 * The method return the stepList.
	 * @return Returns The stepList.
	 */
	public ArrayList<OldGeoPostpModel> getGeoPostpModelList() {
		return geoPostpModelList;
	}

	/**
	 * The method set the field stepList from the parameter stepList.
	 * @param stepList The stepList to set.
	 */
	public void setGeoPostpModelList(ArrayList<OldGeoPostpModel> stepList) {
		this.geoPostpModelList = stepList;
	}

	/** 
	 * The method put a value with respective key, in values HashMap.
	 * @param key The key of the value.
	 * @param value The respective value.
	 */
	public void putStepValue(String key, Object value) {
		this.stepValues.put(key, value);
		this.keys.add(key);
	}

	/**
	 * The method return a value relative to the passed key.
	 * @param key The key of the value that will be the return. 
	 * @return The respective value of the Key.
	 */
	public Object getStepValue(String key) {
		return this.stepValues.get(key);
	}

	/**
	 * The method return the keys.
	 * @return Returns The keys.
	 */
	public ArrayList<String> getKeys() {
		return keys;
	}

	/**
	 * The method set the field keys from the parameter keys.
	 * @param keys The keys to set.
	 */
	public void setKeys(ArrayList<String> keys) {
		this.keys = keys;
	}

	/**
	 * The method return the values.
	 * @return Returns The values.
	 */
	public HashMap<String, Object> getStepValues() {
		return this.stepValues;
	}

	/**
	 * The method set the field values from the parameter values.
	 * @param values The values to set.
	 */
	public void setStepValues(HashMap<String, Object> values) {
		this.stepValues = values;
	}

	/**The method return the getSOLUTION_TYPE.
	 * @return the sOLUTION_TYPE
	 */
	public static String getSolutionType() {
		return solutionType;
	}

	/**The method sets the String.
	 * @param solutionType the solution Type to set
	 */
	public static void setSolutionType(String solutionType) {
		OldStepPostp.solutionType = solutionType;
	}

} //end of this class
