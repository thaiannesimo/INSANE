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
package br.ufmg.dees.insane.parser.combinations;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class to represent a general combination between the classes of the fem
 * model, analysis model, materials and constitutive models.
 * @author Samuel Penna & Roque Pitangueira & Debora Cordeiro & Carlos Belem
 * @since 14/07/2009
 */
public abstract class Combinable implements Serializable {

	private static final long serialVersionUID = 1L;
	private AnalysisModel analysisModel;
	private ProblemDriver problemDriver;
	private HashMap<String, Material> materialsMap;
	private HashMap<String, Degeneration> degenerationsMap;
	
	/**
	 * @return the analysis type list.
	 */
	protected abstract ArrayList<AnalysisModel> getValidAnalysisModelsFromINSANE();
	
	
	/**
	 * @return the array list of materials.
	 */
	protected abstract ArrayList<Material> getValidMaterialsFromINSANE();
	
	
	/**
	 * @return the array list of degenerations.
	 */
	protected abstract ArrayList<Degeneration> getValidDegenerationsFromINSANE();
	

	/**
	 * This method returns a String array list with the instanciable material classes.
	 * @return m the string array list
	 */
	public ArrayList<String> getValidMaterialTypes() {
		ArrayList<Material> materialList = this.getValidMaterialsFromINSANE();
		ArrayList<String> m = new ArrayList<String>();
		for (int i = 0; i < materialList.size(); i++) {
			m.add(materialList.get(i).getLabel());
		}
		return m;
	}

	/**
	 * This method returns a hash map with the necessary keys for a given
	 * instance.
	 * @param s the instance name
	 * @return the material values
	 */
	public HashMap<String, Double> getValidMaterialMap(String s) {
		ArrayList<Material> materialList = this.getValidMaterialsFromINSANE();
		Material mat = null;
		for (int i = 0; i < materialList.size(); i++) {
			if (materialList.get(i).getLabel().equals(s)) {
				mat = materialList.get(i);
				i = materialList.size();
			}
		}
		return mat.getMaterialValues();
	}
	
	/**
	 * Returns the label of the materials that are being actually used.
	 * @return the usedMaterialslist
	 */
	public abstract ArrayList<String> getUsedMaterialsList();
	
	/**
	 * Allows the material creation. 
	 * @param label the material's label.
	 * @param instance the material's instance.
	 * @param map the material value's map.
	 */
	public abstract void addMaterial(String label, String instance, HashMap<String, Double> map);
		
	/**
	 * The method removes the material of the materials map.
	 * @param s the label of the material
	 */
	public void removeMaterial(String s) {
		materialsMap.remove(s);	
	}	
	
	/**
	 * A method that gets the valid.
	 * @return the array list of materials.
	 */
	public abstract ArrayList<String> getValidDegenerationTypes();
		
	/**
	 * Allows the degeneration creation. 
	 * @param label the degeneration's label.
	 * @param instance the degeneration's instance.
	 * @param values the degeneration's values.
	 */
	public abstract void addDegeneration(String label, String instance, Object values);
	
	/**
	 * Sets the material at a prescribed degeneration.
	 * @param label the degeneration label 
	 * @param instance the kind of degeneration
	 * @param mat the material to set
	 */
	public abstract void setMaterialAtDegeneration(String label, String instance, String mat);
	
	/**
	 * This method returns a hash map with the necessary values for a given instance.
	 * @param s the instance name
	 * @return the material values
	 */
	public abstract Object getValidDegenerationMap(String s);

	/**
	 * A method to get an array of the DOF labels of the analysis model.
	 * @return an array of the DOF labels of the analysis model
	 */
	public StringPointValues getAnalysisModelDOFLabels() {
		return analysisModel.getDOFLabels();
	}
	
	/**
	 * A method to get an array of the DOF labels of the analysis model, transformed to labels of forces.
	 * @return an array of the DOF labels of the analysis model, transformed to labels of forces.
	 */
	public String[] getDualVariableLabels() {
		String[] labels = new String[analysisModel.getDOFLabels().getSize()];

		for (int i = 0; i < labels.length; i++) {
			String s = analysisModel.getDOFLabels().getPointValue(i);
			labels[i] = "" + this.problemDriver.getDualVariableLabel() + "-" + s;
		}
		return labels;
	}
	
	/**
	 * A method to get the problem driver.
	 * @return the ProblemDriver
	 */
	public ProblemDriver getProblemDriver() {
			return problemDriver;
	}

	/**
	 * A method to set the problem driver.
	 * @param problemDriver the ProblemDriver to set
	 */
	public void setProblemDriver(ProblemDriver problemDriver) {
			this.problemDriver = problemDriver;
	}

	/**
	 * A method to get the analysis model label.
	 * @return the analysis model label
	 */
	public String getAnalysisModelLabel() {
		return analysisModel.getLabel();
	}
	
	/**
	 * A method to get the analysis model.
	 * @return the AnalysisModel
	 */
	public AnalysisModel getAnalysisModel() {
		return analysisModel;
	}

	/**
	 * A method to set the analysis model.
	 * @param s the AnalysisModel label
	 */
	public void setAnalysisModel(String s) {
		this.analysisModel = this.getAnalysisModel(s);
	}

	/**
	 * The method gets all the analysis model types available for the
	 * Combinable.
	 * @return a list of all ananylsis model types
	 */
	public String[] getAnalysisModelTypes() {
		String[] types = new String[getValidAnalysisModelsFromINSANE().size()];
		for (int i = 0; i < types.length; i++) {
			types[i] = this.getValidAnalysisModelsFromINSANE().get(i).getLabel();
		}
		return types;
	}

	/**
	 * The method gets the specified Analysis Model.
	 * @param s the name of the Analysis Model to get
	 * @return the AnalysisModel
	 */
	private AnalysisModel getAnalysisModel(String s) {
		AnalysisModel an = null;
		for (int i = 0; i < this.getAnalysisModelTypes().length; i++) {
			if (this.getAnalysisModelTypes()[i].equals(s)) {
				an = this.getValidAnalysisModelsFromINSANE().get(i);
			}
		}
		return an;
	}

	/**
	 * The method creates a instance of a specified class.
	 * @param s the label of the "instanciable" class
	 * @return a "combinable" object.
	 */
	public static Combinable getInstance(String s) {
		if (s.equals("Framed Static Linear Analysis")) {
			return new FramedStaticLinearAnalysis();
		}
		return null;
	}
	
	/**
	 * @return an instance.
	 */
	public static ArrayList<String> getInstanciables() {
		ArrayList<String> s = new ArrayList<String>();
		s.add("Framed Static Linear Analysis");
		s.add("Not Implemented Analysis");
		s.add("Albert Eisntein Analysis");
		s.add("INSANE Analysis");
		s.add("Combinable do \u03e7\u03e3\u039b\u03ed\u03e2\u03e6\u03ca Analysis");
		return s;
	}
	
	/**
	 * @return the materialsMap
	 */
	public HashMap<String, Material> getMaterialsMap() {
		return materialsMap;
	}

	/**
	 * @param materialsMap the materialsMap to set
	 */
	public void setMaterialsMap(HashMap<String, Material> materialsMap) {
		this.materialsMap = materialsMap;
	}
	
	/**
	 * @return the degenerationsMaps
	 */
	public HashMap<String, Degeneration> getDegenerationsMap() {
		return degenerationsMap;
	}

	/**
	 * @param degenerationsMap the degenerationsMap to set
	 */
	public void setDegenerationsMap(HashMap<String, Degeneration> degenerationsMap) {
		this.degenerationsMap = degenerationsMap;
	}

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
///////////////////////////////////////////    ////////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////// || ////////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////// || ///// OLD CODE /////////////////////////////////////////////////////////////////
/////////////////////////////////////////// \/ ////////////////////////////////////////////////////////////////////////////////
///////////////////////////////////////////    ////////////////////////////////////////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * This method returns a String array list with the existing materials names.
	 * @return matList the list of existing materials labels.
	 */
	public ArrayList<String> getExistingMaterialsList() {
		ArrayList<String> matList = new ArrayList<String>();
		matList.addAll(materialsMap.keySet());

		return matList;
	}

	/**
	 * This method returns a Hash Map with the existing materials values.
	 * @param key the material's name  
	 * @return the map with the materials values
	 */
	public HashMap<String, Double> getExistingMaterialsValues(String key) {
		return materialsMap.get(key).getMaterialValues();
	}

	/**
	 * @return the arraylist of materials.
	 */
	protected abstract ArrayList<Material> getMaterials();

	/**
	 * This method returns a String array list with the instanciable material classes.
	 * @return m the string array list
	 */
	public ArrayList<String> getMaterialList() {
		ArrayList<Material> materialList = this.getMaterials();
		ArrayList<String> m = new ArrayList<String>();
		for (int i = 0; i < materialList.size(); i++) {
			m.add(materialList.get(i).getLabel());
		}
		return m;
	}

	/**
	 * This method returns a hash map with the necessary keys for a given
	 * instance.
	 * @param s the instance name
	 * @return the material values
	 */
	public HashMap<String, Double> getMaterialValues(String s) {
		ArrayList<Material> materialList = this.getMaterials();
		Material mat = null;
		for (int i = 0; i < materialList.size(); i++) {
			if (materialList.get(i).getLabel().equals(s)) {
				mat = materialList.get(i);
				i = materialList.size();
			}
		}
		return mat.getMaterialValues();
	}
	
	/**
	 * This method returns a String array list with the existing degenerations names.
	 * @return matList the list of existing materials labels.
	 */
	public ArrayList<String> getExistingDegenerationsList() {
		ArrayList<String> cssList = new ArrayList<String>();
		cssList.addAll(degenerationsMap.keySet());

		return cssList;
	}
	
	/**
	 * This method returns a objetc with the existing degeneration values.
	 * @param key the material's name  
	 * @return the map with the materials values
	 */
	public HashMap<String, Object> getExistingDegenerationsValues(String key) {
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		map.putAll(degenerationsMap.get(key).getDegenerationValues());
		map.put("MATERIAL", this.getMaterialKey(materialsMap, degenerationsMap.get(key).getMaterial()));
		
		return map;
	}

	/**
	 * @return the arraylist of degenerations.
	 */
	protected abstract ArrayList<Degeneration> getDegenerations();

	/**
	 * @return the arraylist of materials.
	 */
	public abstract ArrayList<String> getDegenerationsList();
		
	/**
	 * This method returns a hash map with the necessary values for a given
	 * instance.
	 * @param s the instance name
	 * @return the material values
	 */
	public abstract Object getDegenerationValues(String s);
			
	/**
	 * @param material the material.
	 * @return the element list.
	 */
	public ArrayList<ConstitutiveModel> getConstitutiveModelList(Material material) {
		return material.getConstitutiveModels();
	}

	/**
	 * Returns the label of the given material.
	 * @param map the materials map
	 * @param obj the object
	 * @return the usedMaterialslist
	 */
	public String getMaterialKey(HashMap<String , Material> map, Material obj) {
		ArrayList<String> aux = new ArrayList<String>();
		aux.addAll(map.keySet());
		String key = null;
		for (int i = 0; i < aux.size(); i++) {
			if (map.get(aux.get(i)).equals(obj)) {
				key = aux.get(i);
			}
		}		
		return key;
		
	}
	
}
