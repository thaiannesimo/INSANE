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
package br.ufmg.dees.insane.materialMedia.material;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.util.IMatrix;

/** 
 * A class representing LinearElasticIsotropic
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 04/05/2005, last modified September 2007
 */
public class LinearElasticIsotropic implements Material, Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	protected String label;

	/** The values of this Material. */
	protected HashMap<String, Double> materialValues;

	/**
	 * Constructs a Linear Elastic Isotropic Material and sets its label to 
	 * "LinearElasticIsotropic" and its shear factor to 1.
	 */
	public LinearElasticIsotropic() {
		this.label = "LinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(4);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}

	/**
	 * Constructs a Linear Elastic Isotropic Material and sets its label to 
	 * "LinearElasticIsotropic", its elasticity modulus to elast, its poisson 
	 * ratio to ni, its shear modulus to shearmod and its shear factor to 1.
	 */
	public LinearElasticIsotropic(double elast, double shearmod, double ni) {
		this.label = "LinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(4);
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}

	/**
	 * Constructs a Linear Elastic Isotropic Material and sets its label to 
	 * "LinearElasticIsotropic", its elasticity modulus to elast, its poisson 
	 * ratio to ni, its shear modulus to shearmod and its SHEAR_FACTOR.
	 */
	public LinearElasticIsotropic(double elast, double shearmod, double ni, double shearfactor) {
		this.label = "LinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(8);
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
	}

	/**
	 * Constructs a Linear Elastic Isotropic Material and sets its label to 
	 * "LinearElasticIsotropic", its elasticity modulus to elast, its poisson 
	 * ratio to ni, its shear modulus to shearmod, its SHEAR_FACTOR and its THERMAL_COEFF.
	 */
	public LinearElasticIsotropic(double elast, double shearmod, double ni, double shearfactor, double thermalcoeff) {
		this.label = "LinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(8);
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues(java.lang.String)
	 */
	public Double getMaterialValues(String key) {
		return materialValues.get(key);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#materialValuesContainsKey(java.lang.String)
	 */
	public boolean materialValuesContainsKey(String key) {
		return materialValues.containsKey(key);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setMaterialValues(java.lang.String, double)
	 */
	public void setMaterialValues(String key, double d) {
		Double od = new Double(d);
		materialValues.put(key, od);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt()
	 */
	public IMatrix getPt() {
		// Checking if the values are set
		// Some problems do not require all material attributes to be set
		// Ex.: A PlaneTruss needs only the elasticity
		double elasticity = 0;
		double poisson = 0;
		double shear_modulus = 0;
		double shear_factor = 0;
		if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
			elasticity = this.getMaterialValues(Material.ELASTICITY);
		}
		
		if (this.getMaterialValues().containsKey(Material.POISSON)) {
			poisson = this.getMaterialValues(Material.POISSON);
		}
		
		if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
			shear_modulus = this.getMaterialValues(Material.SHEAR_MODULUS);
		}else{
			shear_modulus = elasticity/(2.0*(1.0+poisson));
		}
		
		if (this.getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
			shear_factor = this.getMaterialValues(Material.SHEAR_FACTOR);
		}
		IMatrix Pt = new IMatrix(6,6);
		Pt.setElement(0,0,elasticity);
		Pt.setElement(0,1,poisson);
		Pt.setElement(0,2,poisson);
		Pt.setElement(1,0,poisson);
		Pt.setElement(1,1,elasticity);
		Pt.setElement(1,2,poisson);
		Pt.setElement(2,0,poisson);
		Pt.setElement(2,1,poisson);
		Pt.setElement(2,2,elasticity);
		Pt.setElement(3,3,shear_modulus);
		Pt.setElement(4,4,shear_modulus);
		Pt.setElement(5,5,shear_modulus);
		Pt.setElement(3,4,shear_factor);
		Pt.setElement(3,5,shear_factor);
		Pt.setElement(4,3,shear_factor);
		Pt.setElement(4,5,shear_factor);
		Pt.setElement(5,3,shear_factor);
		Pt.setElement(5,4,shear_factor);
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPt(IMatrix e) {
		return this.getPt();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
	 */
	public IMatrix getPs() {
		return this.getPt();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPs(IMatrix e) {
		return this.getPt();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
	 */
	public IMatrix getUnload() {
		// Checking if the values are set
		// Some problems do not require all material attributes to be set
		// Ex.: A PlaneTruss needs only the elasticity
		double elasticity = 0;
		double shear_modulus = 0;
		double shear_factor = 0;
		if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
			elasticity = this.getMaterialValues(Material.ELASTICITY);
		}
		if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
			shear_modulus = this.getMaterialValues(Material.SHEAR_MODULUS);
		}
		if (this.getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
			shear_factor = this.getMaterialValues(Material.SHEAR_FACTOR);
		}
		
		IMatrix Unload = new IMatrix(6,6);
		Unload.setElement(0,0,elasticity);
		Unload.setElement(1,1,elasticity);
		Unload.setElement(2,2,elasticity);
		Unload.setElement(3,3,shear_modulus);
		Unload.setElement(4,4,shear_modulus);
		Unload.setElement(5,5,shear_modulus);
		Unload.setElement(3,4,shear_factor);
		Unload.setElement(3,5,shear_factor);
		Unload.setElement(4,3,shear_factor);
		Unload.setElement(4,5,shear_factor);
		Unload.setElement(5,3,shear_factor);
		Unload.setElement(5,4,shear_factor);
		return Unload;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getUnload(IMatrix e) {
		return this.getUnload();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getLabel()
	 */
	public String getLabel() {
		return label;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setLabel(java.lang.String)
	 */
	public void setLabel(String m) {
		this.label = m;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues()
	 */
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}
}