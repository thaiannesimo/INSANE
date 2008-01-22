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

import java.util.HashMap;

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.util.IMatrix;

/** 
 * A class representing Carol's material.
 * @author Jamile Fuina
 * @since 07/11/2007
 */
public class Carol extends MicroplaneDamageMaterial {

	private static final long serialVersionUID = 1L;
	
	/** The maximum tangential strain.*/ 
	private double gamaMax; 

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "Carol".
	 */
	public Carol() {
		super();
		this.setLabel("Carol");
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
	 * @param q 1
	 * @param a2 a2
	 * @param p2 p2
	 * @param a3 a3
	 * @param p3 p3
	 * @param etaO eta0
	 * @param ka ka
	 * @param a30 a30
	 */
	public Carol(double elast, double nu, double a1, double p1, double a, double b, double p, double q, double a2, double p2, double a3, double p3, double etaO, double ka, double a30) {
		super();
		this.setLabel("Carol");
		this.gamaMax = 0.0;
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
		pt.setElement(5, 3, (this.getMaterialValues(MicroplaneMaterial.ETAO).doubleValue()));
		pt.setElement(5, 4, (this.getMaterialValues(MicroplaneMaterial.KA).doubleValue()));
		pt.setElement(5, 5, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		return pt;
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
	public double volDamage(double var, double ev) {
		double dv = 0.0;
		// tension
		if (ev > 0) {
			double a = Math.pow(Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			dv = 1.0 - Math.exp(-a);
		}
		// compression
		if (ev <= 0) {
			double a1 = Math.pow(1 + Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.A), -this.getMaterialValues(MicroplaneMaterial.P));
			double b1 = Math.pow(Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.B), this.getMaterialValues(MicroplaneMaterial.Q));
			dv = 1.0 - (a1 + b1);
		}
		return dv;
	}

	/** {@inheritDoc} */
	@Override
	public double devDamage(double var, double ed) {
		double dd = 0.0;
		// tension
		if (ed > 0) {
			double a = Math.pow(Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			dd = 1.0 - Math.exp(-a);
		}
		// compression
		if (ed <= 0) {
			double a = Math.pow(Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.A2), this.getMaterialValues(MicroplaneMaterial.P2));
			dd = 1.0 - Math.exp(-a);
		}
		return dd;
	}

	/** {@inheritDoc} */
	@Override
	public double tanDamage(double var, double ev) {
		double dt = 0.0;
		double a3 = this.getMaterialValues(MicroplaneMaterial.A30) + this.getMaterialValues(MicroplaneMaterial.KA) * ev;
		double a = Math.pow(Math.abs(var) / a3, this.getMaterialValues(MicroplaneMaterial.P3));
		dt = 1.0 - Math.exp(-a);
		return dt;
	}

	/** {@inheritDoc} */
	@Override
	public double volEnergy(double ev, HashMap<Object, Object> mp) {
		return (0.5 * ev * this.getEvo() * ev);
	}

	/** {@inheritDoc} */
	@Override
	public double devEnergy(double ed, HashMap<Object, Object> mp) {
		return (0.5 * ed * this.getEdo() * ed);
	}

	/** {@inheritDoc} */
	@Override
	public double tanEnergy(double et1, double et2, double et3, HashMap<Object, Object> mp) {
		double gama = Math.sqrt(et1 * et1 + et2 * et2 + et3 * et3);
		return (0.5 * gama * this.getEto().getElement(0, 0) * gama);

	}

	/** {@inheritDoc} */
	@Override
	public double volDamageGrad(double var, double ev) {
		double volGrad = 0.0;
		// tension
		if (ev > 0) {
			double a = Math.pow(Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			volGrad = Math.exp(-a) * (Math.pow(1.0 / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1)) * Math.pow(Math.abs(var), this.getMaterialValues(MicroplaneMaterial.P1) - 1.0) * this.getMaterialValues(MicroplaneMaterial.P1));
		}
		// compression
		if (ev <= 0) {
			double a2 = Math.pow(1 + Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.A), -this.getMaterialValues(MicroplaneMaterial.P) - 1.0);
			double b2 = Math.pow(Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.B), this.getMaterialValues(MicroplaneMaterial.Q) - 1.0);
			volGrad = (a2 * this.getMaterialValues(MicroplaneMaterial.P) / this.getMaterialValues(MicroplaneMaterial.A)) - (b2 * this.getMaterialValues(MicroplaneMaterial.Q) / this.getMaterialValues(MicroplaneMaterial.B));
		}
		return volGrad;
	}

	/** {@inheritDoc} */
	@Override
	public double devDamageGrad(double var, double ed) {
		double devGrad = 0.0;
		// tension
		if (ed > 0) {
			double a = Math.pow(Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			devGrad = Math.exp(-a) * (Math.pow(1.0 / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1)) * Math.pow(Math.abs(var), this.getMaterialValues(MicroplaneMaterial.P1) - 1.0) * this.getMaterialValues(MicroplaneMaterial.P1));
		}
		// compression
		if (ed <= 0) {
			double a = Math.pow(Math.abs(var) / this.getMaterialValues(MicroplaneMaterial.A2), this.getMaterialValues(MicroplaneMaterial.P2));
			devGrad = Math.exp(-a) * (Math.pow(1.0 / this.getMaterialValues(MicroplaneMaterial.A2), this.getMaterialValues(MicroplaneMaterial.P2)) * Math.pow(Math.abs(var), this.getMaterialValues(MicroplaneMaterial.P2) - 1.0) * this.getMaterialValues(MicroplaneMaterial.P2));
		}
		return devGrad;
	}

	/** {@inheritDoc} */
	@Override
	public double shearDamageGrad(double var, double ev) {
		double shearGrad = 0.0;
		double a3 = this.getMaterialValues(MicroplaneMaterial.A30) + this.getMaterialValues(MicroplaneMaterial.KA) * ev;
		double a = Math.pow(Math.abs(var) / a3, this.getMaterialValues(MicroplaneMaterial.P3));
		shearGrad = Math.exp(-a) * (Math.pow(1.0 / a3, this.getMaterialValues(MicroplaneMaterial.P3)) * Math.pow(Math.abs(var), this.getMaterialValues(MicroplaneMaterial.P3) - 1.0) * this.getMaterialValues(MicroplaneMaterial.P3));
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
	public IMatrix getEto() {
		IMatrix eto = new IMatrix(3, 3);
		eto.setZero();
		double aux = 1.0 / 3.0 * this.getEvo() * (((5.0 * (1.0 - 2.0 * this.getMaterialValues(Material.POISSON))) / (1.0 + this.getMaterialValues(Material.POISSON))) - (2.0 * this.getMaterialValues(MicroplaneMaterial.ETAO)));
		eto.setElement(0, 0, aux);
		eto.setElement(1, 1, aux);
		eto.setElement(2, 2, aux);
		return eto;
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean checkDevLoading() {
		return true;	// tem que implementar
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean checkVolLoading() {
		return true;	// tem que implementar
	}
	
	/** {@inheritDoc} */
	@Override
	public void checkTanLoading(IMatrix m, ContinuousPointModel am) {
		double tal = 0.0;
		if ((m.getElement(2, 3) * m.getElement(2, 4) >= 0.0) && ((m.getElement(2, 3) - this.gamaMax) * m.getElement(2, 3) >= 0.0)) {
			tal = this.getEto().getElement(0, 0) * m.getElement(2, 3) * this.tanDamage(m.getElement(2, 3), m.getElement(0, 0));
		}
		if (m.getElement(2, 3) == 0.0) {
			am.getDualInternalVariableOperator(this.getPs(m)).setElement(2, 2, 0.0);
			am.getDualInternalVariableOperator(this.getPs(m)).setElement(3, 3, 0.0);
			am.getDualInternalVariableOperator(this.getPs(m)).setElement(4, 4, 0.0);
		} else {
			am.getDualInternalVariableOperator(this.getPs(m)).setElement(2, 2, tal * m.getElement(2, 3));
			am.getDualInternalVariableOperator(this.getPs(m)).setElement(3, 3, tal * m.getElement(2, 3));
			am.getDualInternalVariableOperator(this.getPs(m)).setElement(4, 4, tal * m.getElement(2, 3));
		}
	}
		
	

}
