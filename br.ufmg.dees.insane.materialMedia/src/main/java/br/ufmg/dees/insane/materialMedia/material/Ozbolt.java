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

import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelOzbolt;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing Ozbolt's material.
 * @author Jamile Fuina
 * @since 30/01/2008
 */
public class Ozbolt extends MicroplaneNonLinearMaterial {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "Ozbolt".
	 */
	public Ozbolt() {
		super();
		this.setLabel("Ozbolt");
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "Ozbolt",
	 * its elasticity modulus to elast, its poisson ratio to nu and empirical constants of the material.
	 * @param elast The modulus of elasticity of this Material.
	 * @param nu The modulus of Poisson of this Material.
	 * @param a1 Parameter of the volumetric and deviatoric laws in tension.
	 * @param p1 Parameter of the volumetric and deviatoric laws in tension.
	 * @param a Parameter of the volumetric law in compression.
	 * @param b Parameter of the volumetric law in compression.
	 * @param p Parameter of the volumetric law in compression.
	 * @param q Parameter of the volumetric law in compression.
	 * @param a2 Parameter of the deviatoric law in compression.
	 * @param p2 Parameter of the deviatoric law in compression.
	 * @param a3 Parameter of the tangential law in tension and compression.
	 * @param p3 Parameter of the tangential law in tension and compression.
	 * @param etaO Parameter used to define the deviatoric and tangential initial elasticity modulus.
	 * @param ka Parameter of the tangential law.
	 * @param a30 Parameter of the tangential law.
	 */
	public Ozbolt(double elast, double nu, double a1, double p1, double a, double b, double p, double q, double a2, double p2, double a3, double p3, double etaO, double ka, double a30) {
		super();
		this.setLabel("Ozbolt");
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


	/** 
	 * Returns the volumetric damage.
	 * @param ev The volumtric strain.
	 * @return The law volumetric damage.
	 */
	public double volDamage(double ev) {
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

	/** 
	 * Returns the deviatoric damage.
	 * @param ed The deviatoric strain.
	 * @return The law deviatoric damage.
	 */
	public double devDamage(double ed) {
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

	/** 
	 * Returns the shear damage.
	 * @param tanComp The tangential component.
	 * @param a3 A calculed parameter with others material parameters.
	 * @return The law shear damage.
	 */
	public double tanDamage(double tanComp, double a3) {
		double law = 0.0;
		double tol = 700;
		double a = Math.pow(Math.abs(tanComp) / a3, this.getMaterialValues(MicroplaneMaterial.P3));
		if (a > tol) {
			a = tol;
		}
		law = Math.exp(-a);			       	
		return law;
	}


	/** 
	 * Returns the partial derivative of the volumetric damage loading function w.r.t. their history parameters.
	 * @param ev The volumtric strain.  
	 * @return The partial derivative of the volumetric damage loading function w.r.t. their history parameters.
	 */
	public double volDamageGrad(double ev) { 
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

	/** 
	 * Returns the partial derivative of the deviatoric damage loading function w.r.t. their history parameters.
	 * @param ed The deviatoric strain.
	 * @return The partial derivative of the deviatoric damage loading function w.r.t. their history parameters.
	 */
	public double devDamageGrad(double ed) { 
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

	/** 
	 * Returns the partial derivative of the shear damage loading function w.r.t. their history parameters.
	 * @param tanComp The tangential component.
	 * @param a3 A calculed parameter with others material parameters.
	 * @return The partial derivative of the shear damage loading function w.r.t. their history parameters.
	 */
	public double shearDamageGrad(double tanComp, double a3) {
		double shearGrad = 0.0;
		double tol = 700;
		double a = Math.pow(Math.abs(tanComp) / a3, this.getMaterialValues(MicroplaneMaterial.P3));
		if (a > tol) {
			a = tol;
		}
		shearGrad = Math.exp(-a) - Math.exp(-a) * this.getMaterialValues(MicroplaneMaterial.P3) * a;
		return shearGrad;
	}

	/** {@inheritDoc} */
	@Override
	public double getEvo() {
		double evo = this.getMaterialValues(Material.ELASTICITY) / (1.0 - 2.0 * this.getMaterialValues(Material.POISSON));
		return evo;
	}

	/** {@inheritDoc} */
	@Override
	public double getEdo() {
		double edo = this.getMaterialValues(MicroplaneMaterial.ETAO) * this.getEvo();
		return edo;
	}

	/** {@inheritDoc} */
	@Override
	public double getEto() {
		double eto = 1.0 / 3.0 * this.getEvo() * (((5.0 * (1.0 - 2.0 * this.getMaterialValues(Material.POISSON))) / (1.0 + this.getMaterialValues(Material.POISSON))) - (2.0 * this.getMaterialValues(MicroplaneMaterial.ETAO)));
		return eto;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(0, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 3, (this.getMaterialValues(MicroplaneMaterial.A1).doubleValue()));
		pt.setElement(0, 4, (this.getMaterialValues(MicroplaneMaterial.A2).doubleValue()));
		pt.setElement(0, 5, (this.getMaterialValues(MicroplaneMaterial.A30).doubleValue()));
		pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 3, (this.getMaterialValues(MicroplaneMaterial.P1).doubleValue()));
		pt.setElement(1, 4, (this.getMaterialValues(MicroplaneMaterial.P2).doubleValue()));
		pt.setElement(1, 5, (this.getMaterialValues(MicroplaneMaterial.P3).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(2, 3, (this.getMaterialValues(MicroplaneMaterial.A).doubleValue()));
		pt.setElement(2, 4, (this.getMaterialValues(MicroplaneMaterial.B).doubleValue()));
		pt.setElement(2, 5, (this.getMaterialValues(MicroplaneMaterial.P).doubleValue()));
		pt.setElement(3, 0, (this.getMaterialValues(MicroplaneMaterial.A1).doubleValue()));
		pt.setElement(3, 1, (this.getMaterialValues(MicroplaneMaterial.P1).doubleValue()));
		pt.setElement(3, 2, (this.getMaterialValues(MicroplaneMaterial.A).doubleValue()));
		pt.setElement(3, 3, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(3, 4, this.getMaterialValues(MicroplaneMaterial.Q).doubleValue());
		pt.setElement(3, 5, this.getMaterialValues(MicroplaneMaterial.ETAO).doubleValue());
		pt.setElement(4, 0, (this.getMaterialValues(MicroplaneMaterial.A2).doubleValue()));
		pt.setElement(4, 1, (this.getMaterialValues(MicroplaneMaterial.P2).doubleValue()));
		pt.setElement(4, 2, (this.getMaterialValues(MicroplaneMaterial.B).doubleValue()));
		pt.setElement(4, 3, this.getMaterialValues(MicroplaneMaterial.Q).doubleValue());
		pt.setElement(4, 4, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(4, 5, (this.getMaterialValues(MicroplaneMaterial.KA).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(MicroplaneMaterial.A30).doubleValue()));
		pt.setElement(5, 1, (this.getMaterialValues(MicroplaneMaterial.P3).doubleValue()));
		pt.setElement(5, 2, (this.getMaterialValues(MicroplaneMaterial.P).doubleValue()));
		pt.setElement(5, 4, (this.getMaterialValues(MicroplaneMaterial.KA).doubleValue()));
		pt.setElement(5, 5, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setZero();
		pt.setElement(0, 0, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(0, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 3, (this.getMaterialValues(MicroplaneMaterial.A1).doubleValue()));
		pt.setElement(0, 4, (this.getMaterialValues(MicroplaneMaterial.A2).doubleValue()));
		pt.setElement(0, 5, (this.getMaterialValues(MicroplaneMaterial.A30).doubleValue()));
		pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 3, (this.getMaterialValues(MicroplaneMaterial.P1).doubleValue()));
		pt.setElement(1, 4, (this.getMaterialValues(MicroplaneMaterial.P2).doubleValue()));
		pt.setElement(1, 5, (this.getMaterialValues(MicroplaneMaterial.P3).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(2, 3, (this.getMaterialValues(MicroplaneMaterial.A).doubleValue()));
		pt.setElement(2, 4, (this.getMaterialValues(MicroplaneMaterial.B).doubleValue()));
		pt.setElement(2, 5, (this.getMaterialValues(MicroplaneMaterial.P).doubleValue()));
		pt.setElement(3, 0, (this.getMaterialValues(MicroplaneMaterial.A1).doubleValue()));
		pt.setElement(3, 1, (this.getMaterialValues(MicroplaneMaterial.P1).doubleValue()));
		pt.setElement(3, 2, (this.getMaterialValues(MicroplaneMaterial.A).doubleValue()));
		pt.setElement(3, 3, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(3, 4, this.getMaterialValues(MicroplaneMaterial.Q).doubleValue());
		pt.setElement(3, 5, this.getMaterialValues(MicroplaneMaterial.ETAO).doubleValue());
		pt.setElement(4, 0, (this.getMaterialValues(MicroplaneMaterial.A2).doubleValue()));
		pt.setElement(4, 1, (this.getMaterialValues(MicroplaneMaterial.P2).doubleValue()));
		pt.setElement(4, 2, (this.getMaterialValues(MicroplaneMaterial.B).doubleValue()));
		pt.setElement(4, 3, this.getMaterialValues(MicroplaneMaterial.Q).doubleValue());
		pt.setElement(4, 4, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(4, 5, (this.getMaterialValues(MicroplaneMaterial.KA).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(MicroplaneMaterial.A30).doubleValue()));
		pt.setElement(5, 1, (this.getMaterialValues(MicroplaneMaterial.P3).doubleValue()));
		pt.setElement(5, 2, (this.getMaterialValues(MicroplaneMaterial.P).doubleValue()));
		pt.setElement(5, 4, (this.getMaterialValues(MicroplaneMaterial.KA).doubleValue()));
		pt.setElement(5, 5, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public ConstitutiveModel getConstitutiveModel() {
		return new MicroplaneConstModelOzbolt();
	}
}
