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
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;

/**
 * A class to combine the numerical core classes resulting in a framed static
 * linear analysis.
 * @author Samuel Penna & Roque Pitangueira & Carlos Belem & Debora Cordeiro.
 * @since 22/07/2009
 * 
 */
public class FramedStaticLinearAnalysis extends StaticLinearAnalysis {

	/**
	 * Constructor default.
	 */
	public FramedStaticLinearAnalysis() {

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
	public String[] getMaterialList() {
		ArrayList<Material> materialList = this.getMaterials();
		String[] m = new String[materialList.size()];
		for (int i = 0; i < m.length; i++) {
			m[i] = materialList.get(i).getLabel();
		}
		return m;
	}

	/** {@inheritDoc} */
	public HashMap<String, Double> getMaterialValues(String s) {
		ArrayList<Material> materialList = this.getMaterials();
		materialList.get(0).getMaterialValues();
		return materialList.get(0).getMaterialValues();
	}

}
