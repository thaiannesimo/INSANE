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

/**
 * A class to combine the numerical core classes resulting in a framed static
 * linear analysis.
 * @author Samuel Penna & Roque Pitangueira & Carlos Belem & Debora Cordeiro.
 * @since 22/07/2009
 * 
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
	protected ArrayList<Degeneration> getDegenerations() {
		ArrayList<Degeneration> degenerationsList = new ArrayList<Degeneration>();
		degenerationsList.add(new CrossSection());
		degenerationsList.add(new PrescribedDegeneration());
		return degenerationsList;
	}
	
	
	/**
	 * This method returns a Hash Map with the existing degenerations values.
	 * @param key the degeneration's name  
	 * @return the map with the degenerations values
	 */
	public HashMap<String, Double> getExistingDegenerationsValues(String key) {
		HashMap<String, Double>  map = null;
		
		if (this.getDegenerationsMap().get(key) instanceof PrescribedDegeneration) {
			map = ((PrescribedDegeneration) this.getDegenerationsMap().get(key)).getDegenerationValues();
		}	
		
		return map;
	}
	
	/**
	 * This method returns a hash map with the necessary values for a given
	 * instance.
	 * @param s the instance name
	 * @return the material values
	 */
	public Object getDegenerationValues(String s) {
		ArrayList<Degeneration> degenerationsList = this.getDegenerations();
		Degeneration deg = null;
		for (int i = 0; i < degenerationsList.size(); i++) {
			if (degenerationsList.get(i).getOriginalLabel().equals(s)) {
				deg = degenerationsList.get(i);
				i = degenerationsList.size();
			}
		}
		Object values = null;
		
		if (deg instanceof PrescribedDegeneration) {
			 deg.getDegenerationValues();
		} else if (deg instanceof CrossSection) {
			 deg.getMaterialPoints();
		}
		
		return values;
	}
	
	/**
	 * Allows the prescribed degeneration creation. 
	 * @param label the degeneration's label.
	 * @param map the degeneration value's map.
	 */
	public void addPrescribedDegeneration(String label, HashMap<String, Double> map) {
		PrescribedDegeneration deg = new PrescribedDegeneration();
		deg.setLabel(label);
		deg.setDegenerationValues(map);
		
	}
	
	}

