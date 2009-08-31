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
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class to represents a general combination between the classes of the fem
 * model, analysis model, materials and constitutive models.
 * @author Samuel Penna & Roque Pitangueira & Debora Cordeiro & Carlos Belem
 * @since 14/07/2009
 */
public abstract class Combinable implements Serializable {

	private static final long serialVersionUID = 1L;
	private AnalysisModel analysisModel;
	private Element element;
	private ProblemDriver problemDriver;
	
	private HashMap<String, Material> materialsMap;
	private HashMap<String, Degeneration> degenerationsMap;
	
	// nodes
	private HashMap<String, HashMap<String, Boolean>> 	restraintsMap		= new HashMap<String, HashMap<String, Boolean>>();
	private HashMap<String, HashMap<String, Double>> 	springsMap			= new HashMap<String, HashMap<String, Double>>();
	private HashMap<String, HashMap<String, Double>> 	preDisplacementsMap = new HashMap<String, HashMap<String, Double>>();
	private HashMap<String, HashMap<String, Double>> 	massMap				= new HashMap<String, HashMap<String, Double>>();
	private HashMap<String, HashMap<String, Double>> 	constraintsMap		= new HashMap<String, HashMap<String, Double>>();
	private HashMap<String, HashMap<String, Double>> 	anglesMap			= new HashMap<String, HashMap<String, Double>>();
	private HashMap<String, HashMap<String, HashMap<String, Double>>> loadsMap = new HashMap<String, HashMap<String, HashMap<String, Double>>>();
	
	// elements
	private HashMap<String, String> elementCrossSectionMap = new HashMap<String, String>();
	private HashMap<String, String> elementMaterialMap = new HashMap<String, String>();
	private HashMap<String, HashMap<String, Boolean>> releasesMap = new HashMap<String, HashMap<String, Boolean>>();
	private HashMap<String, HashMap<String, Double>> preStrainsMap = new HashMap<String, HashMap<String, Double>>();
	private HashMap<String, HashMap<String, HashMap<String, Double>>> tempChangeMap = new HashMap<String, HashMap<String, HashMap<String, Double>>>();
	private HashMap<String, HashMap<String, HashMap<String, Double>>> initialEquivalentNodalForcesMap = new HashMap<String, HashMap<String, HashMap<String, Double>>>();
	
	/**
	 * @return the label of this class.
	 */
	public String getLabel() {
		return "Combinable";
	}

	/**
	 * @return the analysis type list.
	 */
	public abstract ArrayList<AnalysisModel> getAnalysisModelList();

	/**
	 * @return the element list.
	 */
	public ArrayList<Element> getElementList() {
		return Element.getCombinables(this.analysisModel);
	}

	/**
	 * @return the shape list.
	 */
	public ArrayList<Shape> getShapeList() {
		return Shape.getCombinables(this.element);
	}

	/**
	 * This method returns a String array list with the existing materials
	 * names.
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
	public String[] getAnalysisModelDOFLabelsTransformed() {
		String[] labels = new String[analysisModel.getDOFLabels().getSize()];

		for (int i = 0; i < labels.length; i++) {
			String s = analysisModel.getDOFLabels().getPointValue(i);
			if (s.equals("Dx")) {
				labels[i] = "Fx";
			} else if (s.equals("Dy")) {
				labels[i] = "Fy";
			} else if (s.equals("Dz")) {
				labels[i] = "Fz";
			} else if (s.equals("Rx")) {
				labels[i] = "Mx";
			} else if (s.equals("Ry")) {
				labels[i] = "My";
			} else if (s.equals("Rz")) {
				labels[i] = "Mz";
			}
		}
		return labels;
	}
	
	/**
	 * @return the analysisModelLabel
	 */
	public String getAnalysisModelLabel() {
		return analysisModel.getLabel();
	}
	
	/**
	 * @return the analysisModel
	 */
	public AnalysisModel getAnalysisModel() {
		return analysisModel;
	}

	/**
	 * @param s the analysisModel name
	 */
	public void setAnalysisModel(String s) {
		this.analysisModel = this.getAnalysisModel(s);
	}

	/**
	 * @return the element
	 */
	public Element getElement() {
		return element;
	}

	/**
	 * @param element the element to set
	 */
	public void setElement(Element element) {
		this.element = element;
	}

	/**
	 * The method gets all the analysis model types available for the
	 * Combinable.
	 * @return a list of all ananylsis model types
	 */
	public String[] getAnalysisModelTypes() {
		String[] types = new String[getAnalysisModelList().size()];
		for (int i = 0; i < types.length; i++) {
			types[i] = this.getAnalysisModelList().get(i).getLabel();
		}
		return types;
	}

	/**
	 * The method gets the specified Analysis Model.
	 * @param s the name of the Analysis Model to get
	 * @return the AnalysisModel
	 */
	public AnalysisModel getAnalysisModel(String s) {
		AnalysisModel an = null;
		for (int i = 0; i < this.getAnalysisModelTypes().length; i++) {
			if (this.getAnalysisModelTypes()[i].equals(s)) {
				an = this.getAnalysisModelList().get(i);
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
	public static String[] getInstanciables() {
		String[] s = new String[4];
		s[0] = "Framed Static Linear Analysis";
		s[1] = "Ulalá!!!";
		s[2] = "Albert Eisntein@@@@@@";
		s[3] = "INSANEEEE";
		return s;
	}
	
	/**
	 * Return the restraintsMap.
	 * @return the restraintsMap
	 */
	public HashMap<String, HashMap<String, Boolean>> getRestraintsMap() {
		return restraintsMap;
	}

	/**
	 * @param dataStructure the data structure of the model
	 * @param nodeId the node's ID
	 * @param restraint the specific restraint
	 * @param value the value of the restraint (true or false)
	 */
	public void setRestraintsMap(HalfEdgeDataStructure dataStructure, String nodeId, String restraint, Boolean value) {
		try {
			restraintsMap.get(nodeId).put(restraint, value);
		} catch (NullPointerException e) {
			restraintsMap.put(nodeId, new HashMap<String, Boolean>());
			restraintsMap.get(nodeId).put(restraint, value);
		}
		dataStructure.getVertex(nodeId).setValue(("RESTRAINTS-" + restraint), value);
	}
	
	/**
	 * Return the springsMap.
	 * @return the springsMap
	 */
	public HashMap<String, HashMap<String, Double>> getSpringsMap() {
		return springsMap;
	}

	/**
	 * @param nodeId the node's ID
	 * @param direction the specific spring direction
	 * @param value the value of the spring
	 */
	public void setSpringsMap(String nodeId, String direction, Double value) {
		try {
			springsMap.get(nodeId).put(direction, value);
		} catch (NullPointerException e) {
			springsMap.put(nodeId, new HashMap<String, Double>());
			springsMap.get(nodeId).put(direction, value);
		}
	}
	
	/**
	 * Return the preDisplacementsMap.
	 * @return the preDisplacementsMap
	 */
	public HashMap<String, HashMap<String, Double>> getPreDisplacementsMap() {
		return preDisplacementsMap;
	}

	/**
	 * @param nodeId the node's ID
	 * @param direction the specific pre-displacement direction
	 * @param value the value of the pre-displacement
	 */
	public void setPreDisplacementsMap(String nodeId, String direction, Double value) {
		try {
			preDisplacementsMap.get(nodeId).put(direction, value);
		} catch (NullPointerException e) {
			preDisplacementsMap.put(nodeId, new HashMap<String, Double>());
			preDisplacementsMap.get(nodeId).put(direction, value);
		}
	}
	
	/**
	 * Return the massMap.
	 * @return the massMap
	 */
	public HashMap<String, HashMap<String, Double>> getMassMap() {
		return massMap;
	}

	/**
	 * @param nodeId the node's ID
	 * @param direction the specific mass direction
	 * @param value the value of the mass
	 */
	public void setMassMap(String nodeId, String direction, Double value) {
		try {
			massMap.get(nodeId).put(direction, value);
		} catch (NullPointerException e) {
			massMap.put(nodeId, new HashMap<String, Double>());
			massMap.get(nodeId).put(direction, value);
		}
	}
	
	/**
	 * Return the constraintsMap.
	 * @return the constraintsMap
	 */
	public HashMap<String, HashMap<String, Double>> getConstraintsMap() {
		return constraintsMap;
	}

	/**
	 * @param nodeId the node's ID
	 * @param direction the specific constraint direction
	 * @param value the value of the constraint
	 */
	public void setConstraintsMap(String nodeId, String direction, Double value) {
		try {
			constraintsMap.get(nodeId).put(direction, value);
		} catch (NullPointerException e) {
			constraintsMap.put(nodeId, new HashMap<String, Double>());
			constraintsMap.get(nodeId).put(direction, value);
		}
	}
	
	/**
	 * Return the anglesMap.
	 * @return the anglesMap
	 */
	public HashMap<String, HashMap<String, Double>> getAnglesMap() {
		return anglesMap;
	}

	/**
	 * @param nodeId the node's ID
	 * @param type the angle type (x = x/X; y = y/Y; z = z/Z)
	 * @param value the value of the angle
	 */
	public void setAnglesMap(String nodeId, String type, Double value) {
		try {
			anglesMap.get(nodeId).put(type, value);
		} catch (NullPointerException e) {
			anglesMap.put(nodeId, new HashMap<String, Double>());
			anglesMap.get(nodeId).put(type, value);
		}
	}

	/**
	 * Return the loadsMap.
	 * @return the loadsMap
	 */
	public HashMap<String, HashMap<String, HashMap<String, Double>>> getLoadsMap() {
		return loadsMap;
	}

	/**
	 * @param dataStructure the data structure of the model
	 * @param nodeId the node's ID
	 * @param loadName the name of the load
	 * @param direction the specific load direction
	 * @param value the value of the load
	 */
	public void setLoadsMap(HalfEdgeDataStructure dataStructure, String nodeId, String loadName, String direction, Double value) {
		try {
			loadsMap.get(nodeId);
			try {
				loadsMap.get(nodeId).get(loadName).put(direction, value);
			} catch (NullPointerException e) {
				loadsMap.get(nodeId).put(loadName, new HashMap<String, Double>());
				loadsMap.get(nodeId).get(loadName).put(direction, value);
			}
		} catch (NullPointerException e) {
			loadsMap.put(nodeId, new HashMap<String, HashMap<String, Double>>());
			loadsMap.get(nodeId).put(loadName, new HashMap<String, Double>());
			loadsMap.get(nodeId).get(loadName).put(direction, value);
		}
		if (direction != null && value != null) {
			dataStructure.getVertex(nodeId).setValue(direction, value);
		}
	}
	
	/**
	 * A method to get the existing loads of a node.
	 * @param nodeId the node's ID
	 * @return an array of the node's loads 
	 */
	public ArrayList<String> getLoadsOfNode(String nodeId) {
		ArrayList<String> s = new ArrayList<String>();
		
		try {
			Iterator<String> itr = loadsMap.get(nodeId).keySet().iterator();
			while (itr.hasNext()) {
				s.add(itr.next());
			}
			Collections.sort(s);
		} catch (NullPointerException e) { }
		
		return s;
	}
	
	/**
	 * A method to add a new load to the node.
	 * @param dataStructure the data structure of the model
	 * @param nodeId the node's ID
	 * @param loadName the name of the new load
	 */
	public void addLoadToNode(HalfEdgeDataStructure dataStructure, String nodeId, String loadName) {
		this.setLoadsMap(dataStructure, nodeId, loadName, null, null);
	}
	
	/**
	 * A method to remove a load of the node.
	 * @param nodeId the node's ID
	 * @param loadName the name of the load to remove
	 */
	public void removeLoadOfNode(String nodeId, String loadName) {
		this.getLoadsMap().get(nodeId).remove(loadName);
	}
	
	/**
	 * @return the elementCrossSectionMap
	 */
	public HashMap<String, String> getElementCrossSectionMap() {
		return elementCrossSectionMap;
	}

	/**
	 * @param elementID the ID of the element to set
	 * @param crossSectionName the name of the cross section to set
	 */
	public void setElementCrossSectionMap(String elementID, String crossSectionName) {
		this.elementCrossSectionMap.put(elementID, crossSectionName);
	}

	/**
	 * @return the elementMaterialMap
	 */
	public HashMap<String, String> getElementMaterialMap() {
		return elementMaterialMap;
	}

	/**
	 * @param elementID the ID of the element to set
	 * @param materialName the name of the material to set
	 */
	public void setElementMaterialMap(String elementID, String materialName) {
		this.elementMaterialMap.put(elementID, materialName);
	}
	
	/**
	 * Return the releasesMap.
	 * @return the releasesMap
	 */
	public HashMap<String, HashMap<String, Boolean>> getReleasesMap() {
		return releasesMap;
	}

	/**
	 * @param nodeId the node's ID
	 * @param direction the direction of the release
	 * @param released the value of release (true or false)
	 */
	public void setReleasesMap(String nodeId, String direction, Boolean released) {
		try {
			restraintsMap.get(nodeId).put(direction, released);
		} catch (NullPointerException e) {
			restraintsMap.put(nodeId, new HashMap<String, Boolean>());
			restraintsMap.get(nodeId).put(direction, released);
		}
	}
	
	/**
	 * Return the preStrainsMap.
	 * @return the preStrainsMap
	 */
	public HashMap<String, HashMap<String, Double>> getPreStrainsMap() {
		return preStrainsMap;
	}

	/**
	 * @param nodeId the node's ID
	 * @param direction the specific pre-strain direction
	 * @param value the value of the pre-strain
	 */
	public void setPreStrainsMap(String nodeId, String direction, Double value) {
		try {
			preStrainsMap.get(nodeId).put(direction, value);
		} catch (NullPointerException e) {
			preStrainsMap.put(nodeId, new HashMap<String, Double>());
			preStrainsMap.get(nodeId).put(direction, value);
		}
	}

	/**
	 * Return the tempChangeMap.
	 * @return the tempChangeMap
	 */
	public HashMap<String, HashMap<String, HashMap<String, Double>>> getTempChangeMap() {
		return tempChangeMap;
	}

	/**
	 * @param elementId the element's ID
	 * @param tempChangeName the name of the load
	 * @param position the specific temperature change position
	 * @param value the temperature value
	 */
	public void setTempChangeMap(String elementId, String tempChangeName, String position, Double value) {
		try {
			tempChangeMap.get(elementId);
			try {
				tempChangeMap.get(elementId).get(tempChangeName).put(position, value);
			} catch (NullPointerException e) {
				tempChangeMap.get(elementId).put(tempChangeName, new HashMap<String, Double>());
				tempChangeMap.get(elementId).get(tempChangeName).put(position, value);
			}
		} catch (NullPointerException e) {
			tempChangeMap.put(elementId, new HashMap<String, HashMap<String, Double>>());
			tempChangeMap.get(elementId).put(tempChangeName, new HashMap<String, Double>());
			tempChangeMap.get(elementId).get(tempChangeName).put(position, value);
		}
	}
	
	/**
	 * A method to get the existing temperature changes of an element.
	 * @param elementId the element's ID
	 * @return an array of the element's temperature changes
	 */
	public ArrayList<String> getTempChangesOfElement(String elementId) {
		ArrayList<String> s = new ArrayList<String>();
		
		try {
			Iterator<String> itr = tempChangeMap.get(elementId).keySet().iterator();
			while (itr.hasNext()) {
				s.add(itr.next());
			}
			Collections.sort(s);
		} catch (NullPointerException e) { }
		
		return s;
	}
	
	/**
	 * A method to add a new temperature change to the element.
	 * @param elementId the element's ID
	 * @param tempChangeName the name of the new temperature change
	 */
	public void addTempChangeToElement(String elementId, String tempChangeName) {
		this.setTempChangeMap(elementId, tempChangeName, null, null);
	}
	
	/**
	 * A method to remove a temperature change of the element.
	 * @param elementId the element's ID
	 * @param tempChangeName the name of the temperature change to remove
	 */
	public void removeTempChangeOfElement(String elementId, String tempChangeName) {
		this.getTempChangeMap().get(elementId).remove(tempChangeName);
	}

	/**
	 * Return the initialEquivalentNodalForcesMap.
	 * @return the initialEquivalentNodalForcesMap
	 */
	public HashMap<String, HashMap<String, HashMap<String, Double>>> getInitialEquivalentNodalForcesMap() {
		return initialEquivalentNodalForcesMap;
	}

	/**
	 * @param nodeId the node's ID
	 * @param initialEquivalentNodalForcesName the name of the initial equivalent nodal forces
	 * @param direction the specific direction of the force
	 * @param value the force value
	 */
	public void setInitialEquivalentNodalForcesMap(String nodeId, String initialEquivalentNodalForcesName, String direction, Double value) {
		try {
			initialEquivalentNodalForcesMap.get(nodeId);
			try {
				initialEquivalentNodalForcesMap.get(nodeId).get(initialEquivalentNodalForcesName).put(direction, value);
			} catch (NullPointerException e) {
				initialEquivalentNodalForcesMap.get(nodeId).put(initialEquivalentNodalForcesName, new HashMap<String, Double>());
				initialEquivalentNodalForcesMap.get(nodeId).get(initialEquivalentNodalForcesName).put(direction, value);
			}
		} catch (NullPointerException e) {
			initialEquivalentNodalForcesMap.put(nodeId, new HashMap<String, HashMap<String, Double>>());
			initialEquivalentNodalForcesMap.get(nodeId).put(initialEquivalentNodalForcesName, new HashMap<String, Double>());
			initialEquivalentNodalForcesMap.get(nodeId).get(initialEquivalentNodalForcesName).put(direction, value);
		}
	}
	
	/**
	 * A method to get the existing initial equivalent nodal forces of an element.
	 * @param nodeId the node's ID
	 * @return an array of the node's initial equivalent nodal forces
	 */
	public ArrayList<String> getInitialEquivalentNodalForcesOfNode(String nodeId) {
		ArrayList<String> s = new ArrayList<String>();
		
		try {
			Iterator<String> itr = initialEquivalentNodalForcesMap.get(nodeId).keySet().iterator();
			while (itr.hasNext()) {
				s.add(itr.next());
			}
			Collections.sort(s);
		} catch (NullPointerException e) { }
		
		return s;
	}
	
	/**
	 * A method to add a new initial equivalent nodal force to the node.
	 * @param nodeId the node's ID
	 * @param initialEquivalentNodalForcesName the name of the new initial equivalent nodal force
	 */
	public void addInitialEquivalentNodalForcesToNode(String nodeId, String initialEquivalentNodalForcesName) {
		this.setInitialEquivalentNodalForcesMap(nodeId, initialEquivalentNodalForcesName, null, null);
	}
	
	/**
	 * A method to remove a initial equivalent nodal force of the node.
	 * @param nodeId the node's ID
	 * @param initialEquivalentNodalForcesName the name of the initial equivalent nodal force to remove
	 */
	public void removeInitialEquivalentNodalForcesOfElement(String nodeId, String initialEquivalentNodalForcesName) {
		this.getInitialEquivalentNodalForcesMap().get(nodeId).remove(initialEquivalentNodalForcesName);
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
	
	/**
	 * Returns the label of the materials that are being actually used.
	 * @return the usedMaterialslist
	 */
	public abstract ArrayList<String> getUsedMaterialsList();

	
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
