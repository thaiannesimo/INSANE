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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing Ozbolt's material.
 * @author Jamile Fuina
 * @since 15/04/2008
 */
public class Leukart extends MicroplaneNonLinearMaterial {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "Leukart".
	 */
	public Leukart() {
		super();
		this.setLabel("Leukart");
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "Leukart".
	 * @param elast The modulus of elasticity of this Material.
	 * @param nu The modulus of Poisson of this Material.
	 * @param alfa Parameter that represents the maximum possible degradation.
	 * @param beta Parameter that governs the shape of the softening branch.
	 * @param ko Parameter that represents the damage threshold.
	 * @param ratio Parameter that represents the ratio between the uniaxial compressive and tensile strength.
	 */
	public Leukart(double elast, double nu, double alfa, double beta, double ko, double ratio) {
		super();
		this.setLabel("Leukart");
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(MicroplaneMaterial.ALFA, alfa);
		this.setMaterialValues(MicroplaneMaterial.BETA, beta);
		this.setMaterialValues(MicroplaneMaterial.KO, ko);
		this.setMaterialValues(MicroplaneMaterial.RATIO, ratio);

	}

	/** {@inheritDoc} */
	@Override
	public double volDamage(double var, double ev) {
		return 0.0;
	}

	/** {@inheritDoc} */
	@Override
	public double devDamage(double var, double ed) {
		return 0.0;
	}

	/** {@inheritDoc} */
	@Override
	public double tanDamage(double tanComp, double a3) {
		return 0.0;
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
	public double shearDamageGrad(double tanComp, double a3) {
		return 0.0;
	}
	
	/** {@inheritDoc} */
	@Override
	public double getEvo() {
		double k =  this.getMaterialValues(Material.ELASTICITY) / (1.0 - 2.0 * this.getMaterialValues(Material.POISSON));
		return k;
	}

	/** {@inheritDoc} */
	@Override
	public double getEdo() {
		double edo = this.getMaterialValues(Material.ELASTICITY) / (2.0 * (1.0 + this.getMaterialValues(Material.POISSON)));
		return edo;
	}

	/** {@inheritDoc} */
	@Override
	public double getEto() {
		return 0.0;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setZero();
		pt.setElement(0, 0, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(0, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 3, (this.getMaterialValues(MicroplaneMaterial.ALFA).doubleValue()));
		pt.setElement(0, 4, (this.getMaterialValues(MicroplaneMaterial.BETA).doubleValue()));
		pt.setElement(0, 5, (this.getMaterialValues(MicroplaneMaterial.KO).doubleValue()));
		pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 3, (this.getMaterialValues(MicroplaneMaterial.RATIO).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(3, 0, (this.getMaterialValues(MicroplaneMaterial.ALFA).doubleValue()));
		pt.setElement(3, 1, (this.getMaterialValues(MicroplaneMaterial.RATIO).doubleValue()));
		pt.setElement(3, 3, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(4, 0, (this.getMaterialValues(MicroplaneMaterial.BETA).doubleValue()));
		pt.setElement(4, 4, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(MicroplaneMaterial.KO).doubleValue()));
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
		pt.setElement(0, 3, (this.getMaterialValues(MicroplaneMaterial.ALFA).doubleValue()));
		pt.setElement(0, 4, (this.getMaterialValues(MicroplaneMaterial.BETA).doubleValue()));
		pt.setElement(0, 5, (this.getMaterialValues(MicroplaneMaterial.KO).doubleValue()));
		pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 3, (this.getMaterialValues(MicroplaneMaterial.RATIO).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(3, 0, (this.getMaterialValues(MicroplaneMaterial.ALFA).doubleValue()));
		pt.setElement(3, 1, (this.getMaterialValues(MicroplaneMaterial.RATIO).doubleValue()));
		pt.setElement(3, 3, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(4, 0, (this.getMaterialValues(MicroplaneMaterial.BETA).doubleValue()));
		pt.setElement(4, 4, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(MicroplaneMaterial.KO).doubleValue()));
		pt.setElement(5, 5, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		return pt;
	}
	
	/** 
	 * Returns one from the parameters that defines the equivalent strain described for modified von Mises.
	 * @return One from the parameters that defines the equivalent strain described for modified von Mises.
	 */
	public double getK0K1() {
		double k0 = (this.getMaterialValues(MicroplaneMaterial.RATIO) - 1.0) / (2.0 * this.getMaterialValues(MicroplaneMaterial.RATIO) * (1.0 - 2.0 * this.getMaterialValues(Material.POISSON)));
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
	
	
	
}
