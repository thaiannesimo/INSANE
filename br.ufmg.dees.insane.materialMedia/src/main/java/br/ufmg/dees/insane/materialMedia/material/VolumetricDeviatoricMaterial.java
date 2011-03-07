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
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing a Volumetric/Deviatoric degrading material.
 * @author Samuel Silva Penna
 * @since March 2011
 */
public class VolumetricDeviatoricMaterial extends VolumetricMaterial implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private DamageLaw volumetricTensionLaw;
	private DamageLaw volumetricCompressionLaw;
	private DamageLaw deviatoricLaw;

	/**
	 * Constructs a Concrete bilinear Material.
	 */
	public VolumetricDeviatoricMaterial() {
		this.setLabel("VolumetricDeviatoricMaterial");
		this.setMaterialValues(new HashMap<String, Double>(6, 1));
	}

	/**
	 * The Constructor method for this class.
	 * @param e0 e0
	 * @param ni ni
	 */
	public VolumetricDeviatoricMaterial(double e0, double ni) {
		this.setLabel("VolumetricDeviatoricMaterial");
		this.setMaterialValues(new HashMap<String, Double>(6, 1));
		this.setMaterialValues(Material.ELASTICITY, e0);
		this.setMaterialValues(Material.POISSON, ni);
		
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
	
	/**{@inheritDoc} */
	protected double getPt(double e11) {
		return 0.0;
	}

	/**{@inheritDoc} */
	protected double getPs(double e11) {
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		return e0;
	}
	
	/**
	 * Return the Secant Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getSecantVolumetricTensionDamage(double eps) {
		return volumetricTensionLaw.getSecantDamage(eps);
	}
	
	/**
	 * Return the Tangent Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getTangentVolumetricTensionDamage(double eps) {
		return volumetricTensionLaw.getTangentDamage(eps);
	}
	
	/**
	 * Return the Secant Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getSecantVolumetricCompressionDamage(double eps) {
		return volumetricCompressionLaw.getSecantDamage(eps);
	}
	
	/**
	 * Return the Tangent Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getTangentVolumetricCompressionDamage(double eps) {
		return volumetricCompressionLaw.getTangentDamage(eps);
	}
		
	/**
	 * Return the Secant Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getSecantDeviatoricDamage(double eps) {
		return deviatoricLaw.getSecantDamage(eps);
	}
	
	/**
	 * Return the Tangent Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getTangentDeviatoricDamage(double eps) {
		return deviatoricLaw.getTangentDamage(eps);
	}
	
	/**
	 * Return the DamageLaw.
	 * @return the deviatoricLaw the DamageLaw.
	 */
	public DamageLaw getDeviatoricLaw() {
		return deviatoricLaw;
	}

	/**
	 * Set the DamageLaw to deviatoricLaw.
	 * @param deviatoricLaw the deviatoricLaw to set
	 */
	public void setDeviatoricLaw(DamageLaw deviatoricLaw) {
		this.deviatoricLaw = deviatoricLaw;
	}
	
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getConstitutiveModels()
	 * @return list.
	 */
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		// TODO Auto-generated method stub
		return null;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#isCombinable(br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel, br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 * @param constModel const model
	 * @param am am.
	 * @return true or false
	 */
	public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
		// TODO Auto-generated method stub
		return false;
	}

}
