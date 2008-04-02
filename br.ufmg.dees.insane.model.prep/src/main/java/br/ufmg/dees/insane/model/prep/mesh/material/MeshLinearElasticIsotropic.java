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
 * A class representing LinearElasticIsotropic.
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 04/05/2005, last modified September 2007
 */
public class MeshLinearElasticIsotropic extends  MeshMaterial implements Serializable {

	private static final long serialVersionUID = 1L;
	
	/**
	 * 
	 * Default constructor.
	 */
	public MeshLinearElasticIsotropic() {
	}


	/**
	 * Constructs a Linear Elastic Isotropic Material and sets its label to 
	 * "LinearElasticIsotropic", its elasticity modulus to elast, its poisson 
	 * ratio to ni, its shear modulus to shearmod, its SHEAR_FACTOR and its THERMAL_COEFF.
	 * @param elast elast
	 * @param shearmod shearmod
	 * @param ni ni
	 * @param shearfactor shearfactor
	 * @param thermalcoeff thermalcoeff
	 */
	public MeshLinearElasticIsotropic(double elast, double shearmod, double ni, double shearfactor, double thermalcoeff) {
		this.setLabel("LinearElasticIsotropic");
		this.setMatContitutiveModel("LinearElasticConstModel");
		this.setMaterialValues(new HashMap<String, Double>(8));
		this.setMaterialValues(MeshMaterial.ELASTICITY, elast);
		this.setMaterialValues(MeshMaterial.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(MeshMaterial.POISSON, ni);
		this.setMaterialValues(MeshMaterial.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(MeshMaterial.SHEAR_FACTOR, shearfactor);
	}
}
