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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing LinearElasticIsotropic.
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 04/05/2005, last modified September 2007
 */
public class LinearElasticIsotropic extends Material implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The values of this Material. */
	private HashMap<String, Double> materialValues;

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
	 * @param elast elast
	 * @param shearmod shearmod
	 * @param ni ni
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
	 * @param elast elast
	 * @param shearmod shearmod
	 * @param ni ni
	 * @param shearfactor shearfactor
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
	 * @param elast elast
	 * @param shearmod shearmod
	 * @param ni ni
	 * @param shearfactor shearfactor
	 * @param thermalcoeff thermalcoeff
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

	/** {@inheritDoc} */
	@Override
	public Double getMaterialValues(String key) {
		return materialValues.get(key);
	}

	/** {@inheritDoc} */
	@Override
	public boolean materialValuesContainsKey(String key) {
		return materialValues.containsKey(key);
	}

	/** {@inheritDoc} */
	@Override
	public void setMaterialValues(String key, double d) {
		Double od = new Double(d);
		materialValues.put(key, od);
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
	public IMatrix getPs() {
		return this.getPt();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		return this.getPt();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload() {
		// Checking if the values are set
		// Some problems do not require all material attributes to be set
		// Ex.: A PlaneTruss needs only the elasticity
		double elasticity = 0;
		double shearModulus = 0;
		double shearFactor = 0;
		if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
			elasticity = this.getMaterialValues(Material.ELASTICITY);
		}
		if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
			shearModulus = this.getMaterialValues(Material.SHEAR_MODULUS);
		}
		if (this.getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
			shearFactor = this.getMaterialValues(Material.SHEAR_FACTOR);
		}

		IMatrix unload = new IMatrix(6, 6);
		unload.setElement(0, 0, elasticity);
		unload.setElement(1, 1, elasticity);
		unload.setElement(2, 2, elasticity);
		unload.setElement(3, 3, shearModulus);
		unload.setElement(4, 4, shearModulus);
		unload.setElement(5, 5, shearModulus);
		unload.setElement(3, 4, shearFactor);
		unload.setElement(3, 5, shearFactor);
		unload.setElement(4, 3, shearFactor);
		unload.setElement(4, 5, shearFactor);
		unload.setElement(5, 3, shearFactor);
		unload.setElement(5, 4, shearFactor);
		return unload;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload(IMatrix e) {
		return this.getUnload();
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return label;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(String m) {
		this.label = m;
	}

	/** {@inheritDoc} */
	@Override
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}

	/**
	 * @param materialValues the materialValues to set
	 */
	public void setMaterialValues(HashMap<String, Double> materialValues) {
		this.materialValues = materialValues;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel a) {
		return true;
	}

	/** {@inheritDoc} */
	@Override
	public ConstitutiveModel getConstitutiveModel() {
		return new LinearElasticConstModel();
	}

}
