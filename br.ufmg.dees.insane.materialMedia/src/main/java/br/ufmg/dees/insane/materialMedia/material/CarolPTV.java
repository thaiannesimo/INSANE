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



/** 
 * A class representing Carol's material.
 * @author Jamile Fuina
 * @since 16/01/2008
 */
public class CarolPTV extends Carol {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "Carol".
	 */
	public CarolPTV() {
		super();
		this.setLabel("CarolPTV");
	}

	/**
	 * Constructs a Bilinear Plastic Isotropic Material and sets its type to
	 * "BilinearPlasticIsotropic", its elasticity modulus to elast, its poisson
	 * ratio to ni, its shear modulus to shearmod and its THERMAL_COEFF.
	 * @param elast elast
	 * @param nu nu
	 * @param a1 a1
	 * @param p1 p1
	 * @param a a
	 * @param b b
	 * @param p p
	 * @param q q
	 * @param a2 a2
	 * @param p2 p2
	 * @param a3 a3
	 * @param p3 p3
	 * @param etaO eta0
	 * @param ka ka
	 * @param a30 a30
	 */
	public CarolPTV(double elast, double nu, double a1, double p1, double a, double b, double p, double q, double a2, double p2, double a3, double p3, double etaO, double ka, double a30) {
		super();
		this.setLabel("CarolPTV");
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(MicroplaneMaterial.ETAO, etaO);
		this.setMaterialValues(MicroplaneMaterial.A, a);
		this.setMaterialValues(MicroplaneMaterial.B, b);
		this.setMaterialValues(MicroplaneMaterial.P, p);
		this.setMaterialValues(MicroplaneMaterial.Q, q);
		this.setMaterialValues(MicroplaneMaterial.A1, a1);
		this.setMaterialValues(MicroplaneMaterial.P1, p1);
		this.setMaterialValues(MicroplaneMaterial.A2, a2);
		this.setMaterialValues(MicroplaneMaterial.P2, p2);
		this.setMaterialValues(MicroplaneMaterial.P3, p3);
		this.setMaterialValues(MicroplaneMaterial.KA, ka);
		this.setMaterialValues(MicroplaneMaterial.A30, a30);

	}

	/** {@inheritDoc} */
	@Override
	public double volDamage(double var, double ev) {
		double law = 0.0;
		double tol = 700;
		// tension
		if (ev > 0.0) {
			double a = Math.pow(Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			if (a > tol) {
				a = tol;
			}
			law = Math.exp(-a);
		}
		// compression
		if (ev <= 0.0) {
			double a1 = Math.pow(1.0 + Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.A), -this.getMaterialValues(MicroplaneMaterial.P));
			double b1 = Math.pow(Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.B), this.getMaterialValues(MicroplaneMaterial.Q));
			law = (a1 + b1);
		}
		return law;
	}

	/** {@inheritDoc} */
	@Override
	public double devDamage(double var, double ed) {
		double law = 0.0;
		double tol = 700;
		// tension
		if (ed >= 0.0) {
			double a = Math.pow(Math.abs(ed) / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			if (a > tol) {
				a = tol;
			}
			law = Math.exp(-a);
		}
		// compression
		if (ed < 0.0) {
			double a = Math.pow(Math.abs(ed) / this.getMaterialValues(MicroplaneMaterial.A2), this.getMaterialValues(MicroplaneMaterial.P2));
			if (a > tol) {
				a = tol;
			}
			law = Math.exp(-a);
		}
		return law;
	}

	/** {@inheritDoc} */
	@Override
	public double tanDamage(double gama, double ev) {
		double law = 0.0;
		double tol = 700;
		if (ev < 0.0) {
			ev = 0.0;
		}
		double a3 = this.getMaterialValues(MicroplaneMaterial.A30) + this.getMaterialValues(MicroplaneMaterial.KA) * ev;
		double a = Math.pow(gama / a3, this.getMaterialValues(MicroplaneMaterial.P3));
		if (a > tol) {
			a = tol;
		}
		law = Math.exp(-a);			       	
		return law;
	}

	
	/** {@inheritDoc} */
	@Override
	public double volDamageGrad(double var, double ev) { 
		double volGrad = 0.0;
		double tol = 700;
		// tension
		if (ev > 0.0) {
			double a = Math.pow(Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			if (a > tol) {
				a = tol;
			}
			volGrad = Math.exp(-a) - Math.exp(-a) * this.getMaterialValues(MicroplaneMaterial.P1) * a;
		}
		// compression
		if (ev <= 0.0) {
			double a2 = 1.0 + Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.A);
			double b2 = Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.B);
			volGrad = Math.pow(a2, -this.getMaterialValues(MicroplaneMaterial.P)) + Math.pow(b2, this.getMaterialValues(MicroplaneMaterial.Q)) + ev * (this.getMaterialValues(MicroplaneMaterial.P) / this.getMaterialValues(MicroplaneMaterial.A)) * Math.pow(a2, -this.getMaterialValues(MicroplaneMaterial.P) - 1.0) + this.getMaterialValues(MicroplaneMaterial.Q) * Math.pow(b2, this.getMaterialValues(MicroplaneMaterial.Q));
		}
		return volGrad;
	}

	/** {@inheritDoc} */
	@Override
	public double devDamageGrad(double var, double ed) { 
		double devGrad = 0.0;
		double tol = 700;
		// tension
		if (ed >= 0.0) {
			double a = Math.pow(Math.abs(ed) / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			if (a > tol) {
				a = tol;
			}
			devGrad = Math.exp(-a) - Math.exp(-a) * this.getMaterialValues(MicroplaneMaterial.P1) * a;
		}
		// compression
		if (ed < 0.0) {
			double a = Math.pow(Math.abs(ed) / this.getMaterialValues(MicroplaneMaterial.A2), this.getMaterialValues(MicroplaneMaterial.P2));
			if (a > tol) {
				a = tol;
			}
			devGrad = Math.exp(-a) - Math.exp(-a) * this.getMaterialValues(MicroplaneMaterial.P2) * a;
		}
		return devGrad;
	}

	/** {@inheritDoc} */
	@Override
	public double shearDamageGrad(double gama, double ev) {
		double shearGrad = 0.0;
		double tol = 700;
		if (ev < 0.0) {
			ev = 0.0;
		}
		double a3 = this.getMaterialValues(MicroplaneMaterial.A30) + this.getMaterialValues(MicroplaneMaterial.KA) * ev;
		double a = Math.pow(gama / a3, this.getMaterialValues(MicroplaneMaterial.P3));
		if (a > tol) {
			a = tol;
		}
		shearGrad = Math.exp(-a) - Math.exp(-a) * this.getMaterialValues(MicroplaneMaterial.P3) * a;
		return shearGrad;
	}
	
}
