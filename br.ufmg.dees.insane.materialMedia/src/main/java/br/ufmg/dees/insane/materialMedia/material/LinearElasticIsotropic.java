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
import java.util.HashMap;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing LinearElasticIsotropic.
 * @author Marcos Fonseca, Flavio Fonseca, Jamile Fuina
 * @since 04/05/2005, last modified June 2008
 */
public class LinearElasticIsotropic extends LinearMaterial implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Linear Elastic Isotropic Material and sets its label to 
	 * "LinearElasticIsotropic" and its shear factor to 1.
	 */
	public LinearElasticIsotropic() {
		this.setLabel("LinearElasticIsotropic");
		this.setMaterialValues(new HashMap<String, Double>(4));
		double elasticity = 1.0;
		double poisson = 0.2;
		double shearModulus = elasticity / (2.0 * (1.0 + poisson));
		this.setMaterialValues(Material.ELASTICITY, elasticity);
		this.setMaterialValues(Material.POISSON, poisson);
		this.setMaterialValues(Material.SHEAR_MODULUS, shearModulus);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
		this.setMaterialValues(Material.THERMAL_COEFF, 0.0);
		this.setMaterialValues(Material.DENSITY, 0.0001);
		
	}


	/**
	 * Constructs a Linear Elastic Isotropic Material and sets its label to 
	 * "LinearElasticIsotropic", its elasticity modulus to elast, its poisson 
	 * ratio to ni, its shear modulus to shearmod and its shear factor to 1.
	 * @param elast elast
	 * @param shearmod shearmod
	 * @param ni ni
	 */
	public LinearElasticIsotropic(double elast, double shearmod, double ni) {
		this.setLabel("LinearElasticIsotropic");
		this.setMaterialValues(new HashMap<String, Double>(4));
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
		this.setMaterialValues(Material.DENSITY, 0.0001);
	}

	/**
	 * Constructs a Linear Elastic Isotropic Material and sets its label to 
	 * "LinearElasticIsotropic", its elasticity modulus to elast, its poisson 
	 * ratio to ni, its shear modulus to shearmod and its SHEAR_FACTOR.
	 * @param elast elast
	 * @param shearmod shearmod
	 * @param ni ni
	 * @param shearfactor shearfactor
	 */
	public LinearElasticIsotropic(double elast, double shearmod, double ni, double shearfactor) {
		this.setLabel("LinearElasticIsotropic");
		this.setMaterialValues(new HashMap<String, Double>(8));
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
		this.setMaterialValues(Material.DENSITY, 0.0001);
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
	public LinearElasticIsotropic(double elast, double shearmod, double ni, double shearfactor, double thermalcoeff) {
		this.setLabel("LinearElasticIsotropic");
		this.setMaterialValues(new HashMap<String, Double>(8));
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
		this.setMaterialValues(Material.DENSITY, 0.0001);
	}
	

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		// Checking if the values are set
		// Some problems do not require all material attributes to be set
		// Ex.: A PlaneTruss needs only the elasticity
		double elasticity = 0;
		double poisson = 0;
		double shearModulus = 0;
		double shearFactor = 0;
		if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
			elasticity = this.getMaterialValues(Material.ELASTICITY);
		}

		if (this.getMaterialValues().containsKey(Material.POISSON)) {
			poisson = this.getMaterialValues(Material.POISSON);
		}

		if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
			shearModulus = this.getMaterialValues(Material.SHEAR_MODULUS);
		} else {
			shearModulus = elasticity / (2.0 * (1.0 + poisson));
		}

		if (this.getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
			shearFactor = this.getMaterialValues(Material.SHEAR_FACTOR);
		}
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, elasticity);
		pt.setElement(0, 1, poisson);
		pt.setElement(0, 2, poisson);
		pt.setElement(1, 0, poisson);
		pt.setElement(1, 1, elasticity);
		pt.setElement(1, 2, poisson);
		pt.setElement(2, 0, poisson);
		pt.setElement(2, 1, poisson);
		pt.setElement(2, 2, elasticity);
		pt.setElement(3, 3, shearModulus);
		pt.setElement(4, 4, shearModulus);
		pt.setElement(5, 5, shearModulus);
		pt.setElement(3, 4, shearFactor);
		pt.setElement(3, 5, shearFactor);
		pt.setElement(4, 3, shearFactor);
		pt.setElement(4, 5, shearFactor);
		pt.setElement(5, 3, shearFactor);
		pt.setElement(5, 4, shearFactor);
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		return this.getPt();
	}	

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		return this.getPt();
	}

}
