/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.model.prep.mesh;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Region;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;

/** This class represents the mesh model for the pre-processor.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 23/10/2007
 * @version 04/12/2007
 */
public class MeshPrepModel extends PrepModel {

	private static final long serialVersionUID = 1L;
	
	/** This is a key to know if the model already has attributes. */
	private Boolean hasAttributes;
	
	/** This is a key to know if the model has combined elements.*/
	private String combinedElemType;
	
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

	/** This Model's global AnalysisModel. */
	private String globalAnalysisModel;

	/** This Model's Degeneration list.*/
	private ArrayList<MeshSection> sections = new ArrayList<MeshSection>();

	/** This Model's Materials list.*/
	private ArrayList<MeshMaterial> materials = new ArrayList<MeshMaterial>();

	/** This Model's ConstitutiveModel list.*/
	private ArrayList<String> constitutiveModels = new ArrayList<String>();

//  ****************************************************************************
	
    /** The default constructor. */
	public MeshPrepModel() {
	}	

//  ****************************************************************************
	
	public ArrayList<MeshLoadCombination> getLoadCombinationsList(){
		return (loadCombinations);
	}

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
	
	public ArrayList<MeshLoading> getLoadingList(){
		return (loadings);
	}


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

	public ArrayList<String> getAnalysisModelsList(){
		return (analysisModels);
	}

//  ****************************************************************************
	
	public String getGlobalAnalysisModel(){
		return (globalAnalysisModel);
	}


	public void setGlobalAnalysisModel(String a){
		globalAnalysisModel = a;
	}

//  ****************************************************************************
	
	public String getProblemDriver(){
		return (probDriver);
	}


	public void setProblemDriver(String a){
		probDriver = a;
	}

//  ****************************************************************************
	
	public ArrayList<MeshSection> getSectionsList() {
		return (sections);
	}
	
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

	public ArrayList<String> getSectionsLabels()
	{
    	ArrayList<String> labelList = new ArrayList<String>();
    	for (int i=0; i<this.getSectionsList().size(); i++)
    	{
    		labelList.add(this.getSectionsList().get(i).getLabel());
    	}
    	
    	return labelList;
	}
	

//  ****************************************************************************

	public ArrayList<MeshMaterial> getMaterialsList() {
		return this.materials;
	}
	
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
	 * 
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
	
//  ****************************************************************************
	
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
} //end of this class
