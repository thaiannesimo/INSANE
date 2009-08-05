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
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticOrthotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.PolarLinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarLinearElasticIsotropic;

/**
 * A class to combine the numerical core classes resulting in a static linear
 * analysis.
 * @author Samuel Penna & Roque Pitangueira
 * @since 14/07/2009
 */
public class StaticLinearAnalysis extends Combinable implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Constructor default.
	 */
	public StaticLinearAnalysis() {

	}

	/**
	 * @return the label of this class.
	 */
	public String getLabel() {
		return "Static Linear Analysis";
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
		anlModelList.add(new PlaneStrain());
		anlModelList.add(new PlaneStress());
		anlModelList.add(new Axisymmetric());
		return anlModelList;
	}

	/** {@inheritDoc} */
	protected ArrayList<Material> getMaterials() {
		ArrayList<Material> materialList = new ArrayList<Material>();
		materialList.add(new LinearElasticIsotropic());
		materialList.add(new LinearElasticOrthotropic());
		materialList.add(new PolarLinearElasticIsotropic());
		materialList.add(new StretchPolarLinearElasticIsotropic());
		return materialList;
	}


	/** {@inheritDoc} */
	@Override
	public void addMaterial(String label, String instance, HashMap<String, Double> map) {
		// TODO Auto-generated method stub
		
	}
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<String> getDegenerationsList() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<Degeneration> getDegenerations() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void addDegeneration(String label, String instance, Object values) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Object getDegenerationValues(String s) {
		// TODO Auto-generated method stub
		return null;
	}

}
