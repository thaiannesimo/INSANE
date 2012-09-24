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

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.material.damageLaw.Damagable;
import br.ufmg.dees.insane.materialMedia.material.damageLaw.DamageLaw;
import br.ufmg.dees.insane.materialMedia.material.damageLaw.DamageLawExponential;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing Leukart's and Ramm's material.
 * @author Anderson Renato Vobornik Wolenski
 * @since 18/09/2012
 * @version 23/09/2012, last modified September 2012
 */
public class LeukartRammMaterial extends MicroplaneMaterial implements Damagable {

	private static final long serialVersionUID = 1L;

	/** Parameter that represents the Evolution Damage Function.*/
	private DamageLaw damageLaw;

	/** Parameter that represents the Evolution Damage Function.*/
	private DamageLawExponential damageLawExponential;
	
	/**
	 * Return the DamageLawExponential.
	 * @return damageLawExponential The Evolution Damage Function.
	 */
	public DamageLawExponential getDamageLawExponential() {
		return damageLawExponential;
	}
	/**
	 * Set the DamageLawExponential to damageLaw.
	 * @param damageLawExponential The Evolution Damage Function.
	 */
	public void setDamageLawExponential(DamageLawExponential damageLawExponential) {
		this.damageLawExponential = damageLawExponential;
	}
	
	/**
	 * Return the DamageLaw.
	 * @return damageLaw The Evolution Damage Function.
	 */
	public DamageLaw getDamageLaw() {
		return damageLaw;
	}
	/**
	 * Set the DamageLaw to damageLaw.
	 * @param damageLaw The Evolution Damage Function.
	 */
	public void setDamageLaw(DamageLaw damageLaw) {
		this.damageLaw = damageLaw;
	}
	
	/**
	 * Return the Secant Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getSecantDamage(double eps) {
		return damageLaw.getSecantDamage(eps);
	}
	/**
	 * Return the Tangent Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getTangentDamage(double eps) {
		return damageLaw.getTangentDamage(eps);
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "LeukartRammMaterial".
	 */
	public LeukartRammMaterial() {
		this.setLabel("LeukartRammMaterial");
		this.setMaterialValues(new HashMap<String, Double>(13));
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "LeukartRammMaterial".
	 * @param elast The modulus of elasticity of this Material.
	 * @param nu The modulus of Poisson of this Material.
	 * @param ratio Parameter that represents the ratio between the uniaxial compressive and tensile strength.
	 */
	public LeukartRammMaterial(double elast, double nu, double ratio) {
		this.setLabel("LeukartRammMaterial");
		this.setMaterialValues(new HashMap<String, Double>(13));
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(MicroplaneMaterial.RATIO, ratio);
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		return this.getPs();
	}
	
	/** 
	 * Returns the initial volumetric elasticity module.
	 * @return The initial volumetric elasticity module.
	 */
	public double getEvo() {
		double k =  this.getMaterialValues(Material.ELASTICITY) / (1.0 - 2.0 * this.getMaterialValues(Material.POISSON));
		return k;
	}

	/**
	 * Returns the initial deviatoric elasticity module.
	 * @return The initial deviatoric elasticity module.
	 */
	public double getEdo() {
		double edo = this.getMaterialValues(Material.ELASTICITY) / (1.0 + this.getMaterialValues(Material.POISSON));
		return edo;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setZero();
		pt.setElement(0, 0, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(0, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
//		pt.setElement(0, 3, (this.getDamageLawExponential().getAlpha()));
//		pt.setElement(0, 4, (this.getDamageLawExponential().getBetha()));
		pt.setElement(0, 5, (this.getDamageLaw().getKappa0()));
		pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 3, (this.getMaterialValues(MicroplaneMaterial.RATIO).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
//		pt.setElement(3, 0, (this.getDamageLawExponential().getAlpha()));
		pt.setElement(3, 1, (this.getMaterialValues(MicroplaneMaterial.RATIO).doubleValue()));
		pt.setElement(3, 3, (this.getShearModulus()));
//		pt.setElement(4, 0, (this.getDamageLawExponential().getBetha()));
		pt.setElement(4, 4, (this.getShearModulus()));
		pt.setElement(5, 0, (this.getDamageLaw().getKappa0()));
		pt.setElement(5, 5, (this.getShearModulus()));
		return pt;
	}
	
	/** 
	 * Returns one from the parameters that defines the equivalent strain described for modified von Mises.
	 * @return One from the parameters that defines the equivalent strain described for modified von Mises.
	 */
	public double getK0K1() {
		double k0 = (this.getMaterialValues(MicroplaneMaterial.RATIO) - 1.0) / (2.0 * this.getMaterialValues(MicroplaneMaterial.RATIO)
				* (1.0 - 2.0 * this.getMaterialValues(Material.POISSON)));
		return k0;
	}

	/** 
	 * Returns one from the parameters that defines the equivalent strain described for modified von Mises.
	 * @return One from the parameters that defines the equivalent strain described for modified von Mises.
	 */
	public double getK2() {
		double k2 = (3.0) / (this.getMaterialValues(MicroplaneMaterial.RATIO) * Math.pow(1.0 + this.getMaterialValues(Material.POISSON), 2));
		return k2;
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
