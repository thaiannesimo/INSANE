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
 * A class representing Damage Material.
 * 
 * @author Samuel Silva Penna
 * @since March 2011
 */
public class PolinomialDamage extends Material implements Damagable, Serializable {

	private static final long serialVersionUID = 1L;

	/** The initial modulus of elasticity of this Material. */
	public static final String E0 = "E0";
	
	/** The initial modulus of elasticity of this Material. */
	public static final String E0_EQ = "E0_EQ";

	/** The secant damage value. */
	public static final String WP = "WP";

	/** The tangent damage value. */
	public static final String DWP = "DWP";

	/** The damage value. */
	public static final String WN = "WN";
	
	/** The tangent damage value. */
	public static final String DWN = "DWN";

	/** The tension resistance limit of this Material . */
	public static final String KAPPA_0_P = "KAPPA_0_P";
	
	/** The tension resistance limit of this Material . */
	public static final String KAPPA_0_N = "KAPPA_0_N";
	
	/** The tension stretch limit of this Material. */
	public static final String F_LIM_P = "F_LIM_P";
	
	/** The compression stretch limit of this Material. */
	public static final String F_LIM_N = "F_LIM_N";
	
	/** The Retention Coefficient . */
	public static final String BTH = "Bth";

	/** The zero value of this Material. */
	private static final double ZERO = 0.000000001;

	private HashMap<String, Object> variables;

	/**
	 * Constructs a Concrete bilinear Material.
	 */
	public PolinomialDamage() {
		this.setLabel("PolinomialDamage");
		this.setMaterialValues(new HashMap<String, Double>(6, 1));
		variables = new HashMap<String, Object>();
	}

	/**
	 * The constructor of this class.
	 * @param e0 Elastic Modulus.
	 * @param ni Poisson.
	 * @param k0P Elastic Limit Equivalent strain in tension.
	 * @param fLimP Stress Limit in tension.
	 * @param k0N Elastic Limit Equivalent strain in compression.
	 * @param fLimN Stress Limit in compression.
	 * @param eEq Secant modulus equivalent.
	 */
	public PolinomialDamage(double e0, double ni, double k0P, double fLimP, double k0N, double fLimN, double eEq) {
		this.setLabel("PolinomialDamage");
		this.setMaterialValues(new HashMap<String, Double>(8, 1));
		this.setMaterialValues(PolinomialDamage.E0, e0);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(PolinomialDamage.KAPPA_0_P, k0P);
		this.setMaterialValues(PolinomialDamage.F_LIM_P, fLimP);
		this.setMaterialValues(PolinomialDamage.KAPPA_0_N, k0N);
		this.setMaterialValues(PolinomialDamage.F_LIM_N, fLimP);
		this.setMaterialValues(PolinomialDamage.E0_EQ, eEq);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		return getPs();
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix mat) {
		return getPs();
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix mat) {
		return getPs();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix ps = new IMatrix(6, 6);
		double e0 = this.getMaterialValues(ExponentialDamage.E0).doubleValue();
		double e1 = e0;
		double e2 = e0;
		double e3 = e0;
		double v = this.getMaterialValues(ExponentialDamage.POISSON).doubleValue();
		double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
		double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

		ps.setElement(0, 0, e1);
		ps.setElement(0, 1, v);
		ps.setElement(0, 2, v);
		ps.setElement(1, 0, v);
		ps.setElement(1, 1, e2);
		ps.setElement(1, 2, v);
		ps.setElement(2, 0, v);
		ps.setElement(2, 1, v);
		ps.setElement(2, 2, e3);
		ps.setElement(3, 3, g12);
		ps.setElement(4, 4, g13);
		ps.setElement(5, 5, g23);

		return ps;
	}

	/**{@inheritDoc} */
	public double getDamageT(double e11) {
		double fLimN = this.getMaterialValues(PolinomialDamage.F_LIM_N).doubleValue();
		double k0N = this.getMaterialValues(PolinomialDamage.KAPPA_0_N).doubleValue();
		double eEq = this.getMaterialValues(PolinomialDamage.E0_EQ).doubleValue();
		double fLimP = this.getMaterialValues(PolinomialDamage.F_LIM_P).doubleValue();
		double k0P = this.getMaterialValues(PolinomialDamage.KAPPA_0_P).doubleValue();

		double kc = 1.0 / (1.0 - (fLimN / (eEq * k0N)));
		double kt = 1.0 / (1.0 - (fLimP / (eEq * k0P)));

		double x = 0.0;
		// Tracao
		if (e11 > 0.0) {
			x = (fLimP * (kt * kt) * Math.pow(e11 / k0P, kt - 1.0)) / (eEq * (k0P * k0P) * Math.pow(kt - 1.0 + Math.pow((e11) / k0P, kt), 2));
		}
		// Compressão
		if (e11 < 0) {
			x = (fLimN * (kc * kc) * Math.pow(((-e11) / k0N), kc - 1.0)) / (eEq * (k0N * k0N) * Math.pow(kc - 1.0 + Math.pow((-e11) / k0N, kc), 2));
		}

		if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZERO()) {
			x = 0.0;
		}

		if (Math.abs(x) < FractureMechanicsBasedMaterials.getZERO()) {
			x = FractureMechanicsBasedMaterials.getZERO();
		}

		return x;
	}
	
	/**{@inheritDoc} */
	public double getDamageS(double e11) {
		double fLimN = this.getMaterialValues(PolinomialDamage.F_LIM_N).doubleValue();
		double k0N = this.getMaterialValues(PolinomialDamage.KAPPA_0_N).doubleValue();
		double eEq = this.getMaterialValues(PolinomialDamage.E0_EQ).doubleValue();
		double fLimP = this.getMaterialValues(PolinomialDamage.F_LIM_P).doubleValue();
		double k0P = this.getMaterialValues(PolinomialDamage.KAPPA_0_P).doubleValue();

		double kc = 1.0 / (1.0 - (fLimN / (eEq * k0N)));
		double kt = 1.0 / (1.0 - (fLimP / (eEq * k0P)));

		double x = 0;
		// Tração
		if (e11 > 0) {
			x = 1.0 - (1.0 / (eEq * (e11))) * ((fLimP * kt * (e11 / k0P)) / (kt - 1.0 + Math.pow(e11 / k0P, kt)));
		}
		if (e11 == 0) {
			x = 0.0;
		}

		// Compressão
		if (e11 < 0.0) {
			x = 1.0 - (1.0 / (eEq * (-e11))) * ((fLimN * kc * ((-e11) / k0N)) / (kc - 1.0 + Math.pow((-e11) / k0N, kc)));
		}
		if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZERO()) {
			x = 0.0;
		}

		return x;
	}
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		return null;
	}

	/**
	 * The method return the getZERO.
	 * @return the zERO
	 */
	public static double getZERO() {
		return ZERO;
	}

	/** {@inheritDoc} */
	public HashMap<String, Object> getVariables() {
		return variables;
	}

	/** {@inheritDoc} */
	public void setVariables(HashMap<String, Object> variables) {
		this.variables = variables;
	}

	@Override
	public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
		return false;
	}

	/** {@inheritDoc} */
	public double getDamageS(double eps, double alpha, double betha, double ko) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public double getDamageT(double eps, double alpha, double betha, double ko) {
		// TODO Auto-generated method stub
		return 0;
	}

}
