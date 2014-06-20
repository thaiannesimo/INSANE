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
package br.ufmg.dees.insane.materialMedia.material.inelasticLaw;

import java.io.Serializable;

/**
 * A class representing Damage Material of the type BiLinear.
 * 
 * @author Samuel Silva Penna
 * @since March 2013
 */
public class HardeningLawLinear extends InelasticLaw implements Serializable {

	private static final long serialVersionUID = 1L;

	private double hardeningModulus;

	/**
	 * Constructs a HSELinear.
	 */
	public HardeningLawLinear() {
		this.setLabel("HSELinear");
	}

	/**
	 * Constructs a HSELinear.
	 * @param inelaticModulus the hardening/softening to set.
	 */
	public HardeningLawLinear(double inelaticModulus) {
		this.setLabel("HSELinear");
		this.setInelaticModulus(inelaticModulus);
	}

	/** {@inheritDoc} */
	public double getInelasticModulus(double e) {
		double hsm = InelasticLaw.ZERO;
		double eps = this.getKappa0() + e;
		if (eps >= this.getKappa0()) {
			hsm = hardeningModulus;
		}
		return hsm;
	}

	@Override
	public double getDamage(double eps) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/**
	 * @return the hardening/softening modulus.
	 */
	public double getInelaticModulus() {
		return hardeningModulus;
	}

	/**
	 * @param inelaticModulus the hardening/softening to set.
	 */
	public void setInelaticModulus(double inelaticModulus) {
		this.hardeningModulus = inelaticModulus;
	}

}
