/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.prep.mesh.material;

import java.io.Serializable;
import java.util.HashMap;

/** 
 * A class representing LinearElasticOrthotropic
 * @author Marcos Fonseca, Flavio Fonseca, Ramon P Silva
 * @since 04/05/2005, last modified September 2007
 */
public class MeshLinearElasticOrthotropic extends MeshMaterial implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Linear Elastic Orthotropic Material and sets its type to 
	 * "Linear Elastic Orthotropic", its elasticity {11, 22, 33} modulus to 
	 * E_{1, 2, 3}, its poisson ratio {12, 13, 23} to nu_{12, 13, 23},
	 * its shear modulus {12, 13, 23} to G_{12, 13, 23}, its THERMAL_COEFF,
	 * and its SHEAR_FACTOR.
	 */
	public MeshLinearElasticOrthotropic(double E1, double E2, double E3, double nu12, double nu13, double nu23, double G12, double G13, double G23, double thermalcoeff, double shearfactor) {
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(11);
		this.setMaterialValues(MeshMaterial.ELASTICITY, E1);
		this.setMaterialValues(MeshMaterial.ELASTICITY22, E2);
		this.setMaterialValues(MeshMaterial.ELASTICITY33, E3);
		this.setMaterialValues(MeshMaterial.POISSON12, nu12);
		this.setMaterialValues(MeshMaterial.POISSON13, nu13);
		this.setMaterialValues(MeshMaterial.POISSON23, nu23);
		this.setMaterialValues(MeshMaterial.SHEAR_MODULUS, G12);
		this.setMaterialValues(MeshMaterial.SHEAR_MODULUS13, G13);
		this.setMaterialValues(MeshMaterial.SHEAR_MODULUS23, G23);
		this.setMaterialValues(MeshMaterial.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(MeshMaterial.SHEAR_FACTOR, shearfactor);
	}
}