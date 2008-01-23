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
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class representing Kuhl's material.
 * @author Jamile Fuina, Flavio Fonseca
 * @since 01/08/2007, last modified September 2007
 */
public class Kuhl extends MicroplaneDamageMaterial {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "Kuhl".
	 */
	public Kuhl() {
		super();
		this.setLabel("Kuhl");
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "MicroplaneDamage", and its others parameters.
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
	 */
	public Kuhl(double elast, double nu, double a1, double p1, double a, double b, double p, double q, double a2, double p2, double a3, double p3) {
		super();
		this.setLabel("Kuhl");
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(MicroplaneMaterial.A1, a1);
		this.setMaterialValues(MicroplaneMaterial.P1, p1);
		this.setMaterialValues(MicroplaneMaterial.A, a);
		this.setMaterialValues(MicroplaneMaterial.B, b);
		this.setMaterialValues(MicroplaneMaterial.P, p);
		this.setMaterialValues(MicroplaneMaterial.Q, q);
		this.setMaterialValues(MicroplaneMaterial.A2, a2);
		this.setMaterialValues(MicroplaneMaterial.P2, p2);
		this.setMaterialValues(MicroplaneMaterial.A3, a3);
		this.setMaterialValues(MicroplaneMaterial.P3, p3);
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
		pt.setElement(0, 5, (this.getMaterialValues(MicroplaneMaterial.A3).doubleValue()));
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
		pt.setElement(4, 0, (this.getMaterialValues(MicroplaneMaterial.A2).doubleValue()));
		pt.setElement(4, 1, (this.getMaterialValues(MicroplaneMaterial.P2).doubleValue()));
		pt.setElement(4, 2, (this.getMaterialValues(MicroplaneMaterial.B).doubleValue()));
		pt.setElement(4, 3, this.getMaterialValues(MicroplaneMaterial.Q).doubleValue());
		pt.setElement(4, 4, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(MicroplaneMaterial.A3).doubleValue()));
		pt.setElement(5, 1, (this.getMaterialValues(MicroplaneMaterial.P3).doubleValue()));
		pt.setElement(5, 2, (this.getMaterialValues(MicroplaneMaterial.P).doubleValue()));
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
		pt.setElement(0, 5, (this.getMaterialValues(MicroplaneMaterial.A3).doubleValue()));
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
		pt.setElement(4, 0, (this.getMaterialValues(MicroplaneMaterial.A2).doubleValue()));
		pt.setElement(4, 1, (this.getMaterialValues(MicroplaneMaterial.P2).doubleValue()));
		pt.setElement(4, 2, (this.getMaterialValues(MicroplaneMaterial.B).doubleValue()));
		pt.setElement(4, 3, this.getMaterialValues(MicroplaneMaterial.Q).doubleValue());
		pt.setElement(4, 4, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(MicroplaneMaterial.A3).doubleValue()));
		pt.setElement(5, 1, (this.getMaterialValues(MicroplaneMaterial.P3).doubleValue()));
		pt.setElement(5, 2, (this.getMaterialValues(MicroplaneMaterial.P).doubleValue()));
		pt.setElement(5, 5, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public double volDamage(double var, double ev) {
		double dv = 0.0;
		// tension
		if (ev >= 0) {
			double a = Math.pow(var / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			dv = 1.0 - Math.exp(-a);
		}
		// compression
		if (ev < 0) {
			double a1 = Math.pow(1 - var / this.getMaterialValues(MicroplaneMaterial.A), -this.getMaterialValues(MicroplaneMaterial.P));
			double b1 = Math.pow(-var / this.getMaterialValues(MicroplaneMaterial.B), this.getMaterialValues(MicroplaneMaterial.Q));
			dv = 1.0 - (a1 + b1);
		}
		return dv;
	}

	/** {@inheritDoc} */
	@Override
	public double devDamage(double var, double ed) {
		double dd = 0.0;
		// tension
		if (ed >= 0) {
			double a = Math.pow(var / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			dd = 1.0 - Math.exp(-a);
		}
		// compression
		if (ed < 0) {
			double a = Math.pow(var / this.getMaterialValues(MicroplaneMaterial.A2), this.getMaterialValues(MicroplaneMaterial.P2));
			dd = 1.0 - Math.exp(-a);
		}
		return dd;
	}

	/** {@inheritDoc} */
	@Override
	public double tanDamage(double var, double ev) {
		double dt = 0.0;
		double a = Math.pow(var / this.getMaterialValues(MicroplaneMaterial.A3), this.getMaterialValues(MicroplaneMaterial.P3));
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
		IVector aux = new IVector(3);
		aux.setElement(0, et1 * this.getEto().getElement(0, 0) + et2 * this.getEto().getElement(0, 1) + et3 * this.getEto().getElement(0, 2));
		aux.setElement(1, et1 * this.getEto().getElement(1, 0) + et2 * this.getEto().getElement(1, 1) + et3 * this.getEto().getElement(1, 2));
		aux.setElement(2, et1 * this.getEto().getElement(2, 0) + et2 * this.getEto().getElement(2, 1) + et3 * this.getEto().getElement(2, 2));
		return (0.5 * (aux.getElement(0) * et1 + aux.getElement(1) * et2 + aux.getElement(2) * et3));

	}

	/** {@inheritDoc} */
	@Override
	public double volDamageGrad(double var, double ev) {
		double volGrad = 0.0;
		// tension
		if (ev >= 0) {
			double a = Math.pow(var / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			volGrad = Math.exp(-a) * (Math.pow(1.0 / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1)) * Math.pow(var, this.getMaterialValues(MicroplaneMaterial.P1) - 1.0) * this.getMaterialValues(MicroplaneMaterial.P1));
		}
		// compression
		if (ev < 0) {
			double a2 = Math.pow(1 - var / this.getMaterialValues(MicroplaneMaterial.A), -this.getMaterialValues(MicroplaneMaterial.P) - 1.0);
			double b2 = Math.pow(-var / this.getMaterialValues(MicroplaneMaterial.B), this.getMaterialValues(MicroplaneMaterial.Q) - 1.0);
			volGrad = (a2 * this.getMaterialValues(MicroplaneMaterial.P) / this.getMaterialValues(MicroplaneMaterial.A)) - (b2 * this.getMaterialValues(MicroplaneMaterial.Q) / this.getMaterialValues(MicroplaneMaterial.B));
		}
		if (var == 0.0) {
			volGrad = 0.0; 
    		}
		return volGrad;
	}

	/** {@inheritDoc} */
	@Override
	public double devDamageGrad(double var, double ed) {
		double devGrad = 0.0;
		// tension
		if (ed >= 0) {
			double a = Math.pow(var / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1));
			devGrad = Math.exp(-a) * (Math.pow(1.0 / this.getMaterialValues(MicroplaneMaterial.A1), this.getMaterialValues(MicroplaneMaterial.P1)) * Math.pow(var, this.getMaterialValues(MicroplaneMaterial.P1) - 1.0) * this.getMaterialValues(MicroplaneMaterial.P1));
		}
		// compression
		if (ed < 0) {
			double a = Math.pow(var / this.getMaterialValues(MicroplaneMaterial.A2), this.getMaterialValues(MicroplaneMaterial.P2));
			devGrad = Math.exp(-a) * (Math.pow(1.0 / this.getMaterialValues(MicroplaneMaterial.A2), this.getMaterialValues(MicroplaneMaterial.P2)) * Math.pow(var, this.getMaterialValues(MicroplaneMaterial.P2) - 1.0) * this.getMaterialValues(MicroplaneMaterial.P2));
		}
		if (var == 0.0) {
			devGrad = 0.0; 
    		}
		return devGrad;
	}

	/** {@inheritDoc} */
	@Override
	public double shearDamageGrad(double var, double ev) {
		double shearGrad = 0.0;
		double a = Math.pow(var / this.getMaterialValues(MicroplaneMaterial.A3), this.getMaterialValues(MicroplaneMaterial.P3));
		shearGrad = Math.exp(-a) * Math.pow(1.0 / this.getMaterialValues(MicroplaneMaterial.A3), this.getMaterialValues(MicroplaneMaterial.P3)) * Math.pow(var, this.getMaterialValues(MicroplaneMaterial.P3) - 1.0) * this.getMaterialValues(MicroplaneMaterial.P3);
		if (var == 0.0) {
			shearGrad = 0.0; 
    		}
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
		double edo = this.getMaterialValues(Material.ELASTICITY) / (1.0 + this.getMaterialValues(Material.POISSON));
		return edo;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getEto() {
		IMatrix eto = new IMatrix(3, 3);
		eto.setZero();
		double aux = this.getMaterialValues(Material.ELASTICITY) / (1.0 + this.getMaterialValues(Material.POISSON));
		eto.setElement(0, 0, aux);
		eto.setElement(1, 1, aux);
		eto.setElement(2, 2, aux);
		return eto;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector checkDevLoading(IMatrix m, ContinuousPointModel am) {
		return null;	
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector checkVolLoading(IMatrix m,  ContinuousPointModel am) {
		return null;	
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector checkTanLoading(IMatrix m,  ContinuousPointModel am) {
		return null;
	   
	}

}
