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

import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.Shape;

/**
 * A class to represents a general combination between the classes of the fem
 * model, analysis model, materials and constitutive models.
 * @author Samuel Penna & Roque Pitangueira
 * @since 14/07/2009
 * 
 */
public abstract class Combinable {

	private AnalysisModel analysisModel;
	private Element element;
	private Material material;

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
	 * @return the constitutive model list.
	 */
	protected abstract ArrayList<Material> getMaterials();

	/**
	 * @return the element list.
	 */
	public ArrayList<ConstitutiveModel> getConstitutiveModelList() {
		return this.material.getConstitutiveModels();
	}

	/**
	 * @return the analysisModel
	 */
	public AnalysisModel getAnalysisModel() {
		return analysisModel;
	}

	/**
	 * @param analysisModel the analysisModel to set
	 */
	public void setAnalysisModel(AnalysisModel analysisModel) {
		this.analysisModel = analysisModel;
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
	 * @return the material
	 */
	public Material getMaterial() {
		return material;
	}

	/**
	 * @param material the material to set
	 */
	public void setMaterial(Material material) {
		this.material = material;
	}

	/**
	 * The method gets all the analysis model types available for the Combinable.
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
}
