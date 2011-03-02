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
package br.ufmg.dees.insane.materialMedia.material;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;

/**
 * ThermalMaterial class.
 * 
 */
public class ThermalMaterial extends Material implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * The constructor of this class.
	 */
	public ThermalMaterial() {
		this.setLabel("Thermal");
		this.setMaterialValues(new HashMap<String, Double>(4));
		double conductivity = 1.0;
		double density = 1.0;
		double specificHeat = 1.0;
		double emissivity = 1.0;

		this.setMaterialValues(Material.CONDUCTIVITY, conductivity);
		this.setMaterialValues(Material.DENSITY, density);
		this.setMaterialValues(Material.SPECIFC_HEAT, specificHeat);
		this.setMaterialValues(Material.EMISSIVITY, emissivity);

	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getConstitutiveModels()
	 * @return list.
	 */
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
		al.add(new LinearElasticConstModel());
		return al;
	}

	/**
	 * @param a cm
	 * @return true or false
	 */
	public boolean isCombinable(ConstitutiveModel a) {
		if (a instanceof LinearElasticConstModel) {
			return true;
		}
		return false;
	}

	@Override
	public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
		// TODO Auto-generated method stub
		return false;
	}

}
