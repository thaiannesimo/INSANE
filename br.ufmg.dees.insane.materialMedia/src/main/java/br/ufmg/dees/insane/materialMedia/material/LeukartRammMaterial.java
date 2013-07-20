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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.Damageable;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * A class representing Leukart's and Ramm's material.
 * 
 * @author Anderson Renato Vobornik Wolenski
 * @since 18/09/2012
 * @version 30/11/2012, last modified June 2013
 */
public class LeukartRammMaterial extends MicroplaneMaterial implements Serializable, Damageable {

	private static final long serialVersionUID = 1L;

	/** Parameter that represents the Evolution Damage Function. */
	private InelasticLaw damageLaw;

	/**
	 * Return the DamageLaw.
	 * 
	 * @return damageLaw The Evolution Damage Function.
	 */
	public InelasticLaw getDamageLaw() {
		return damageLaw;
	}

	/**
	 * Set the DamageLaw to damageLaw.
	 * 
	 * @param damageLaw The Evolution Damage Function.
	 */
	public void setDamageLaw(InelasticLaw damageLaw) {
		this.damageLaw = damageLaw;
	}

	/**
	 * Return the Secant Damage.
	 * 
	 * @param eps strain.
	 * @return damage
	 */
	public double getDamage(double eps) {
		return damageLaw.getDamage(eps);
	}

	/**
	 * Return the Tangent Damage.
	 * 
	 * @param eps strain.
	 * @return damage
	 */
	public double getInelasticModulus(double eps) {
		return damageLaw.getInelasticModulus(eps);
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "LeukartRammMaterial".
	 */
	public LeukartRammMaterial() {
		this.setLabel("LeukartRammMaterial");
		this.setMaterialValues(new HashMap<String, Double>(3));
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "LeukartRammMaterial".
	 * 
	 * @param elast The modulus of elasticity of this Material.
	 * @param nu The modulus of Poisson of this Material.
	 * @param ratio Its Parameter that represents the ratio between the uniaxial compressive and tensile strength.
	 */
	public LeukartRammMaterial(double elast, double nu, double ratio) {
		this.setLabel("LeukartRammMaterial");
		this.setMaterialValues(new HashMap<String, Double>(3));
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(MicroplaneMaterial.RATIO, ratio);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		return this.getPt();
	}

	/**
	 * Returns the initial volumetric elasticity module.
	 * 
	 * @return The initial volumetric elasticity module.
	 */
	public double getEvo() {
		double ni = this.getMaterialValues(Material.POISSON);
//		double kMIC = this.getMaterialValues(Material.ELASTICITY) / (1.0 - 2.0 * ni); // Para EPD!
		double kMIC = (this.getMaterialValues(Material.ELASTICITY) * (1 + 2.0 * ni)) / (1.0 - ni * ni); // Para EPT!
		return kMIC;
	}

	/**
	 * Returns the initial deviatoric elasticity module.
	 * 
	 * @return The initial deviatoric elasticity module.
	 */
	public double getEdo() {
		double gMIC = this.getMaterialValues(Material.ELASTICITY) / (2.0 * (1.0 + this.getMaterialValues(Material.POISSON)));
		return gMIC;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setZero();
		pt.setElement(0, 0, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(0, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(3, 3, (this.getShearModulus()));
		pt.setElement(4, 4, (this.getShearModulus()));
		pt.setElement(5, 5, (this.getShearModulus()));
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
		al.add(new UnifiedConstitutiveModel());
		return al;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
		if (a instanceof UnifiedConstitutiveModel) {
			return true;
		}
		return false;
	}
}