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
package br.ufmg.dees.insane.model.prep.mesh;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;

/**
 * This class represents the mesh model for the pre-processor.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 23/10/2007
 * @version 29/01/2008
 */

public class MeshPrepModel extends PrepModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/** This is a key to know if the model already has attributes. */
	private Boolean hasAttributes;

	/** This is a key to know if the model has combined elements. */
	private String combinedElemType;
	
	/** This is a key to identifies the kind of combination. */
	private String combinationId;

	/** This Model's Boundary list. */
	private ArrayList<Boundary> boundaryList = new ArrayList<Boundary>(4);

	/** This Model's AnalysisModel list. */
	private ArrayList<String> analysisModels = new ArrayList<String>();

	/** This Model's loadCombination list. */
	private ArrayList<MeshLoadCombination> loadCombinations = new ArrayList<MeshLoadCombination>();

	/** This Model's loading list. */
	private ArrayList<MeshLoading> loadings = new ArrayList<MeshLoading>();

	/** This Model's ProblemDriver. */
	private String probDriver;
	
	/** This global Analysis Type. 
	 *  See MeshAnalysisModel at { br.ufmg.dees.insane.model.prep.mesh.analysis }
	 */
	private String globalAnTypeId;

	/** This Model's global AnalysisModel. */
	private String globalAnModelId;

	/** This Model's Degeneration list. */
	private ArrayList<MeshSection> sections = new ArrayList<MeshSection>();

	/** This Model's Materials list. */
	private ArrayList<MeshMaterial> materials = new ArrayList<MeshMaterial>();

	/** This Model's ConstitutiveModel list. */
	private ArrayList<String> constitutiveModels = new ArrayList<String>();

//  ****************************************************************************

	/** The default constructor. */
	public MeshPrepModel() {
	}
	
//  ****************************************************************************

	/**
	 * Returns the load combination list.
	 * @return ArrayList of MeshLoadCombination
	 */
	public ArrayList<MeshLoadCombination> getLoadCombinationsList() {
		return (loadCombinations);
	}

	/**
	 * Returns a load combination specified by an id.
	 * @param a The id of the load combination
	 * @return MeshLoadCombination
	 */
	public MeshLoadCombination getLoadCombination(String a) {
		MeshLoadCombination lc;
		ListIterator<MeshLoadCombination> lcs = loadCombinations.listIterator();
		while (lcs.hasNext()) {
			lc = lcs.next();
			if (lc.getLabel().equals(a)) {
				return (lc);
			}
		}
		return (null);
	}

//  ****************************************************************************

	/**
	 * Returns the list of loadings.
	 * @return loadings
	 */
	public ArrayList<MeshLoading> getLoadingList() {
		return loadings;
	}

	
	/**
	 * Returns the loading specified by an id.
	 * @param a The id.
	 * @return loading
	 */
	public MeshLoading getLoading(String a) {
		MeshLoading loading;
		ListIterator<MeshLoading> lcs = loadings.listIterator();
		while (lcs.hasNext()) {
			loading = lcs.next();
			if (loading.getLabel().equals(a)) {
				return (loading);
			}
		}
		return (null);
	}

//  ****************************************************************************

	/**
	 * Returns the list of analysis model.
	 * @return analysisModels
	 */
	public ArrayList<String> getAnalysisModelsList() {
		return analysisModels;
	}

//  ****************************************************************************

	/**
	 * @return the globalAnTypeId
	 */
	public String getGlobalAnTypeId() {
		return globalAnTypeId;
	}

	/**
	 * @param globalAnTypeId the globalAnTypeId to set
	 */
	public void setGlobalAnTypeId(String globalAnTypeId) {
		this.globalAnTypeId = globalAnTypeId;
	}

	/**
	 * @return the globalAnModelId
	 */
	public String getGlobalAnModelId() {
		return globalAnModelId;
	}

	/**
	 * @param globalAnModelId the globalAnModelId to set
	 */
	public void setGlobalAnModelId(String globalAnModelId) {
		this.globalAnModelId = globalAnModelId;
	}

//  ****************************************************************************

	/**
	 * Returns the problem driver.
	 * @return probDriver
	 */
	public String getProblemDriver() {
		return probDriver;
	}

	
	/**
	 * Sets the problem driver.
	 * @param a The string that represents the problem driver;
	 */
	public void setProblemDriver(String a) {
		probDriver = a;
	}

//  ****************************************************************************

	/**
	 * Returns the sections list.
	 * @return sections
	 */
	public ArrayList<MeshSection> getSectionsList() {
		return sections;
	}

	/**
	 * Returns the cross section specified by an id.
	 * @param label The id of a cross section
	 * @return section
	 */
	public MeshSection getSection(String label) {
		ListIterator<MeshSection> secs = this.getSectionsList().listIterator();
		while (secs.hasNext()) {
			MeshSection section = secs.next();
			if (section.getLabel().equals(label)) {
				return section;
			}
		}
		return null;
	}

	/**
	 * Returns a list with the labels of all cross section.
	 * @return labelList
	 */
	public ArrayList<String> getSectionsLabels() {
		ArrayList<String> labelList = new ArrayList<String>();
		for (int i = 0; i < this.getSectionsList().size(); i++) {
			labelList.add(this.getSectionsList().get(i).getLabel());
		}

		return labelList;
	}

//  ****************************************************************************

	/**
	 * Returns the material list.
	 * @return materials
	 */
	public ArrayList<MeshMaterial> getMaterialsList() {
		return this.materials;
	}

	/**
	 * Returns the material specified by an id.
	 * @param label The id of a material
	 * @return mat
	 */
	public MeshMaterial getMaterial(String label) {
		ListIterator<MeshMaterial> mats = this.getMaterialsList().listIterator();
		while (mats.hasNext()) {
			MeshMaterial mat = mats.next();
			if (mat.getLabel().equals(label)) {
				return mat;
			}
		}
		return null;
	}

//  ****************************************************************************

	/**
	 * Clears all list.
	 */
	public void clearAll() {
		analysisModels.clear();
		loadCombinations.clear();
		loadings.clear();
		sections.clear();
		materials.clear();
		constitutiveModels.clear();
	}

//  ****************************************************************************

	/**
	 * @return the hasAttributes
	 */
	public Boolean hasAttributes() {
		return hasAttributes;
	}

	/**
	 * @param hasAttributes the hasAttributes to set
	 */
	public void setHasAttributes(Boolean hasAttributes) {
		this.hasAttributes = hasAttributes;
	}

//  ****************************************************************************

	/**
	 * @return the combinedElemType
	 */
	public String getCombinedElemType() {
		return combinedElemType;
	}

	/**
	 * @param combinedElemType the combinedElemType to set
	 */
	public void setCombinedElemType(String combinedElemType) {
		this.combinedElemType = combinedElemType;
	}
	
	
//  ****************************************************************************	
	/**
	 * @return the combinationId
	 */
	public String getCombinationId() {
		return combinationId;
	}

	/**
	 * @param combinationId the combinationId to set
	 */
	public void setCombinationId(String combinationId) {
		this.combinationId = combinationId;
	}	

//  ****************************************************************************

	/**
	 * @return the boundaryList
	 */
	public ArrayList<Boundary> getBoundaryList() {
		return boundaryList;
	}

	/**
	 * @param b the boundary to be added.
	 */
	public void addBoundary(Boundary b) {
		this.boundaryList.add(b);
	}

	/**
	 * @param boundaryList the boundaryList to set
	 */
	public void setBoundaryList(ArrayList<Boundary> boundaryList) {
		this.boundaryList = boundaryList;
	}
	
//  ****************************************************************************

	/**
	 * @return nodekeys.
	 */
	public ArrayList<String> getNodeKeys() {
		ArrayList<String> nodekeys = new ArrayList<String>(10);
		nodekeys.add("RESTRAINTS");
		nodekeys.add("ANGLE");
		nodekeys.add("PRE_STATE_VARIABLE"); // used to set PreDisplacements
		nodekeys.add("PRE_DERIVED_STATE_VARIABLE");
		nodekeys.add("PRE_SECOND_DERIVED_STATE_VARIABLE");
		nodekeys.add("PRE_DUAL_VARIABLE");
		nodekeys.add("DOF_LABELS");
		nodekeys.add("COEFFICIENTS_A"); // used to set Mass
		nodekeys.add("COEFFICIENTS_B"); // used to set Constraints
		nodekeys.add("COEFFICIENTS_C"); // used to set Springs
		return nodekeys;
	}

// ****************************************************************************

	/**
	 * @return elementkeys
	 */
	public ArrayList<String> getElementKeys() {
		ArrayList<String> elementkeys = new ArrayList<String>(8);
		elementkeys.add("ANALYSISMODEL");
		elementkeys.add("CONSTITUTIVEMODEL");
		elementkeys.add("SECTION");
		elementkeys.add("POINT_DUAL_VARIABLE");
		elementkeys.add("LINE_DUAL_VARIABLE");
		elementkeys.add("AREA_DUAL_VARIABLE");
		elementkeys.add("VOLUME_DUAL_VARIABLE");
		elementkeys.add("TEMPERATURE_VARIATION");
		return elementkeys;
	}

//  ****************************************************************************
} // end of this class
