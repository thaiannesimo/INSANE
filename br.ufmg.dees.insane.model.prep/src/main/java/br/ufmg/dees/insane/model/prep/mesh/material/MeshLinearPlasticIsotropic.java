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
package br.ufmg.dees.insane.model.prep.mesh.material;

import java.io.Serializable;
import java.util.HashMap;

/** 
 * A class representing LinearPlasticIsotropic.
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 13/06/2005, last modified September 2007
 */
public class MeshLinearPlasticIsotropic extends MeshMaterial implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Linear Plastic Isotropic Material and sets its type to 
	 * "LinearPlasticIsotropic", its elasticity modulus to elast, its poisson 
	 * ratio to ni, its shear modulus to shearmod and its THERMAL_COEFF and SHEAR_FACTOR.
	 * @param elast elast
	 * @param shearmod shearmod
	 * @param ni ni
	 * @param fy fy
	 * @param thermalcoeff thermalcoeff
	 * @param shearfactor shearfactor
	 */
	public MeshLinearPlasticIsotropic(double elast, double shearmod, double ni, double fy, double thermalcoeff, double shearfactor) {
		this.setLabel("LinearPlasticIsotropic");
		this.setMatContitutiveModel("LinearElasticConstModel");
		this.setMaterialValues(new HashMap<String, Double>(6));
		this.setMaterialValues(MeshMaterial.ELASTICITY, elast);
		this.setMaterialValues(MeshMaterial.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(MeshMaterial.POISSON, ni);
		this.setMaterialValues(MeshMaterial.YIELDING, fy);
		this.setMaterialValues(MeshMaterial.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(MeshMaterial.SHEAR_FACTOR, shearfactor);
	}
}
