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
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;

/**
 * A class to combine the numerical core classes resulting in a framed static
 * linear analysis.
 * @author Samuel Penna & Roque Pitangueira & Carlos Belem & Debora Cordeiro.
 * @since 22/07/2009
 */
public class FramedStaticLinearAnalysis extends StaticLinearAnalysis implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Constructor default.
	 */
	public FramedStaticLinearAnalysis() {
		super.setMaterialsMap(new HashMap<String, Material>());
		super.setDegenerationsMap(new HashMap<String, Degeneration>());
	}

	/**
	 * @return the label of this class.
	 */
	public String getLabel() {
		return "Framed Static Linear Analysis";
	}

	/** {@inheritDoc} */
	public ArrayList<AnalysisModel> getAnalysisModelList() {
		ArrayList<AnalysisModel> anlModelList = new ArrayList<AnalysisModel>();
		anlModelList.add(new PlaneFrame());
		anlModelList.add(new PlaneTruss());
		anlModelList.add(new Beam());
		anlModelList.add(new Grid());
		anlModelList.add(new SpaceFrame());
		anlModelList.add(new SpaceTruss());
		return anlModelList;
	}

	/** {@inheritDoc} */
	protected ArrayList<Material> getMaterials() {
		ArrayList<Material> materialList = new ArrayList<Material>();
		materialList.add(new LinearElasticIsotropic());
		return materialList;
	}
		
	/** {@inheritDoc} */
	public void addMaterial(String label, String instance, HashMap<String, Double> map) {

		if (super.getMaterialList().contains(instance)) {

			if (instance.equals("LinearElasticIsotropic")) {
				LinearElasticIsotropic mat = new LinearElasticIsotropic();
				mat.setMaterialValues(map);
				super.getMaterialsMap().put(label, mat);
			}
		}
	}
	
	/** {@inheritDoc} */
	@Override
	protected ArrayList<Degeneration> getDegenerations() {
		ArrayList<Degeneration> degenerationsList = new ArrayList<Degeneration>();
		degenerationsList.add(new CrossSection());
		degenerationsList.add(new PrescribedDegeneration());
		return degenerationsList;
	}
	
	/**
	 * @return the arraylist of degenerations.
	 */
	public ArrayList<String> getDegenerationsList() {
		ArrayList<Degeneration> degenerationList = this.getDegenerations();
		ArrayList<String> m = new ArrayList<String>();
		for (int i = 0; i < degenerationList.size(); i++) {
			
			if (degenerationList.get(i) instanceof CrossSection) {
				m.add("CrossSection");
							
			} else if (degenerationList.get(i) instanceof PrescribedDegeneration)  {
				m.add("PrescribedDegeneration");
			}
			
			
		}
		return m;

	}	
	
	/**
	 * This method returns a Hash Map with the existing degenerations values.
	 * @param key the degeneration's name  
	 * @return the map with the degenerations values
	 */
	public HashMap<String, Double> getExistingDegenerationsValues(String key) {
		HashMap<String, Double>  map = null;
		
		map = (this.getDegenerationsMap().get(key)).getDegenerationValues();
			
		return map;
	}
	
	/**
	 * This method returns a hash map with the necessary values for a given
	 * instance.
	 * @param s the instance name
	 * @return the material values
	 */
	public Object getDegenerationValues(String s) {
		ArrayList<String> degenerationsList = this.getDegenerationsList();
		Degeneration deg = null;
		for (int i = 0; i < degenerationsList.size(); i++) {
			if (degenerationsList.get(i).equals(s)) {
				deg = this.getDegenerations().get(i);
				i = degenerationsList.size();
			}
		}
		
		Object values = null;
		if (deg instanceof CrossSection) {
			values = deg.getMaterialPoints();
		} else {
			 values = deg.getDegenerationValues();
		}
		
				
		return  values;
	}
	
	
	/**
	 * Allows the degeneration creation. 
	 * @param label the degeneration's label.
	 * @param instance the type.
	 * @param values the degeneration's value.
	 */
	@Override
	public void addDegeneration(String label, String instance, Object values) {
		if (instance.equals("PrescribedDegeneration")) {
			PrescribedDegeneration deg = new PrescribedDegeneration();
			deg.setOriginalLabel(label);
			deg.setDegenerationValues((HashMap<String, Double>) values);
			this.getDegenerationsMap().put(label, deg);
		} 
		
		if (instance.equals("CrossSection")) {
			CrossSection css = new CrossSection();
			css.setOriginalLabel(label);
			css.setMaterialPoints((ArrayList<MaterialPoint>) values);
			this.getDegenerationsMap().put(label, css);
		}
	
	}

	@Override
	public ArrayList<String> getUsedMaterialsList() {
		ArrayList<String> usedMaterialsList = new ArrayList<String>();
		
		for (int i = 0; i < this.getExistingDegenerationsList().size(); i++) {
			
			HashMap<String, String> a = this.getDegMatMap().get(this.getExistingDegenerationsList().get(i)); 
			
			for (int j = 1; j <= a.size(); j++) {
				if (!usedMaterialsList.contains(a.get(j))) {
					usedMaterialsList.add(a.get(j));
				}
			}
						
		}
		
		return usedMaterialsList;
		
	}

	
}
