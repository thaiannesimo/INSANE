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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.model.prep.mesh.element.MeshElement;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshNode;
import br.ufmg.dees.insane.model.prep.mesh.problemDriver.MeshProblemDriver;
import br.ufmg.dees.insane.model.prep.mesh.shape.Shape;

/** This class represents the mesh model for the pre-processor.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 23/10/2007
 */
public class MeshPrepModel extends PrepModel {

	private static final long serialVersionUID = 1L;
	
	private Boolean hasAttributes;
	
	/** This Model's Nodes list. */
	private ArrayList<MeshNode> nodes = new ArrayList<MeshNode>();

	/** This Model's Elements list. */
	private ArrayList<MeshElement> elements = new ArrayList<MeshElement>();

	/** This Model's AnalysisModel list. */
	private ArrayList<AnalysisModel> analysisModels = new ArrayList<AnalysisModel>();

	/** This Model's ContinuousPointModel list. */
	private ArrayList<ContinuousPointModel> continuousPointModels = new ArrayList<ContinuousPointModel>();

	/** This Model's Shapes list. */
	private ArrayList<Shape> shapes = new ArrayList<Shape>();

	/** This Model's loadCombination list. */
	private ArrayList<MeshLoadCombination> loadCombinations = new ArrayList<MeshLoadCombination>();

	/** This Model's loading list. */
	private ArrayList<MeshLoading> loadings = new ArrayList<MeshLoading>();

	/** This Model's ProblemDriver. */
	private MeshProblemDriver probDriver;

	/** This Model's global AnalysisModel. */
	private AnalysisModel globalAnalysisModel;

	/** This Model's Degeneration list.*/
	private ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

	/** This Model's Materials list.*/
	private ArrayList<Material> materials = new ArrayList<Material>();

	/** This Model's ConstitutiveModel list.*/
	private ArrayList<ConstitutiveModel> constitutiveModels = new ArrayList<ConstitutiveModel>();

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

	public ArrayList<MeshElement> getElementsList(){
		return (elements);
	}

	public MeshElement getElement(String a) {
		MeshElement elm;
		ListIterator<MeshElement> elms = elements.listIterator();
		while (elms.hasNext()) {
			elm = elms.next();
			if (elm.getLabel().equals(a)) {
				return (elm);
			}
		}
		return (null);
	}

//  ****************************************************************************

	public ArrayList<MeshNode> getNodesList(){
		return (nodes);
	}


	public MeshNode getNode(String a) {
		MeshNode node;
		ListIterator<MeshNode> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getLabel().equals(a)) {
				return (node);
			}
		}
		return (null);
	}

//  ****************************************************************************

	public ArrayList<AnalysisModel> getAnalysisModelsList(){
		return (analysisModels);
	}

	public AnalysisModel getAnalysisModel(String a) {
		AnalysisModel am;
		ListIterator<AnalysisModel> ams = analysisModels.listIterator();
		while (ams.hasNext()) {
			am = ams.next();
			if (am.getLabel().equals(a)) {
				return (am);
			}
		}
		return (null);
	}

//  ****************************************************************************

	public ArrayList<ContinuousPointModel> getContinuousPointModelsList(){
		return (continuousPointModels);
	}

	public ContinuousPointModel getContinuousPointModel(String a) {
		ContinuousPointModel am;
		ListIterator<ContinuousPointModel> ams = continuousPointModels.listIterator();
		while (ams.hasNext()) {
			am = ams.next();
			if (am.getLabel().equals(a)) {
				return (am);
			}
		}
		return (null);
	}

//  ****************************************************************************

	public ArrayList<Shape> getShapesList(){
		return (shapes);
	}
	
	public Shape getShape(String a)	{
		Shape shape;
		ListIterator<Shape> shps = shapes.listIterator();
		while (shps.hasNext()) {
			shape = shps.next();
			if (shape.getType().equals(a)) {
				return (shape);
			}
		}
		return (null);
	}

//  ****************************************************************************
	
	public AnalysisModel getGlobalAnalysisModel(){
		return (globalAnalysisModel);
	}


	public void setGlobalAnalysisModel(AnalysisModel a){
		globalAnalysisModel = a;
	}

//  ****************************************************************************
	
	public MeshProblemDriver getProblemDriver(){
		return (probDriver);
	}


	public void setProblemDriver(MeshProblemDriver a){
		probDriver = a;
	}

//  ****************************************************************************
	
	public ArrayList<Degeneration> getDegenerationsList() {
		return (degenerations);
	}

	public Degeneration getDegeneration(String label) {
		ListIterator<Degeneration> degenerations = this.getDegenerationsList().listIterator();
		while (degenerations.hasNext()) {
			Degeneration dg = degenerations.next();
			if (dg.getOriginalLabel().equals(label)) {
				return dg;
			}
		}
		return null;
	}
	
	
	public ArrayList<String> getDegenerationLabels()
	{
    	ArrayList<String> labelList = new ArrayList<String>();
    	for (int i=0; i<this.getDegenerationsList().size(); i++)
    	{
    		labelList.add(this.getDegenerationsList().get(i).getLabel());
    	}
    	
    	return labelList;
	}
	
//  ****************************************************************************

	public ArrayList<ConstitutiveModel> getConstitutiveModelsList() {
		return this.constitutiveModels;
	}
	
	public ConstitutiveModel getConstitutiveModel(String label) {
		ListIterator<ConstitutiveModel> cms = this.getConstitutiveModelsList().listIterator();
		while (cms.hasNext()) {
			ConstitutiveModel cm = cms.next();
			if (cm.getLabel().equals(label)) {
				return cm;
			}
		}
		return null;
	}

//  ****************************************************************************

	public ArrayList<Material> getMaterialsList() {
		return this.materials;
	}
	
	public Material getMaterial(String label) {
		ListIterator<Material> mats = this.getMaterialsList().listIterator();
		while (mats.hasNext()) {
			Material mat = mats.next();
			if (mat.getLabel().equals(label)) {
				return mat;
			}
		}
		return null;
	}
	
	// >>> Verificar esse método com Roque (24/10/2007) <<<
	public void removeMaterial(Material mat)
	{
		ArrayList<Degeneration> dgList = this.getDegenerationsList();
		if (!dgList.isEmpty())
		{
			for (int i=0; i<dgList.size(); i++)
			{
				Degeneration dg = dgList.get(i);

				ArrayList<MaterialPoint> matPointsList = dg.getMaterialPoints();
				for (int j=0; j<matPointsList.size(); j++)
				{
					MaterialPoint matPoint = matPointsList.get(j);
					
					if (matPoint.getMaterial().getLabel().equalsIgnoreCase(mat.getLabel()))
					{
						matPoint.setMaterial(null);
					}
				}
			}
		this.getMaterialsList().remove(mat);
		}
	}

//  ****************************************************************************
	
	public void clearAll() 
	{
		nodes.clear();	
		elements.clear();
	  	analysisModels.clear();
		continuousPointModels.clear();
		shapes.clear();
		loadCombinations.clear();
		loadings.clear();
		degenerations.clear();	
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
}//end of this class
