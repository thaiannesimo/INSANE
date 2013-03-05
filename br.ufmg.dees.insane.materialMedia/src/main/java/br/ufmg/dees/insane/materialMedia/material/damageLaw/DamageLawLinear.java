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
 * A class representing Damage Material of the type Linear.
 * 
 * @author Samuel Silva Penna
 * @since March 2011
 */
public class DamageLawLinear extends InelasticLaw implements Serializable {

	private static final long serialVersionUID = 1L;

	private double kf;
	private double k0;

	/**
	 * Constructs a DamageLaw Linear.
	 */
	public DamageLawLinear() {
		this.setLabel("DamageLawLinear");
		super.setKappa0(0.0);
	}

	/** {@inheritDoc} */
	public double getDamage(double e11) {
		double w = 0.0;

		if (e11 > k0) {
			if (e11 > 0.0) {
				w = (kf / (kf - k0)) * (1.0 - (k0 / e11));
			}
			if (e11 == 0.0) {
				w = 0.0;
			}
		}
		if (e11 > kf) {
			w = 1.0 - InelasticLaw.ZERO;
		}

		if (this.getDamageThreshold() < w) {
			this.setRateThreshold(this.getRateThreshold() / w);
			w = this.getDamageThreshold();
		}

		return w;
	}

	/** {@inheritDoc} */
	public double getInelasticModulus(double e11) {
		double dw = 0.0;

		if (e11 > k0) {
			if (e11 > 0.0) {
				dw = (kf / (kf - k0)) * ((k0 / (e11 * e11)));
			}
			if (Math.abs(e11) < InelasticLaw.ZERO) {
				dw = 0.0;
			}
			if (Math.abs(dw) < InelasticLaw.ZERO) {
				dw = InelasticLaw.ZERO;
			}
		}
		if (e11 > kf) {
			dw = 0.0;
		}

		dw = dw * this.getRateThreshold();

		return dw;
	}

	/**
	 * Return the double.
	 * 
	 * @return the kf the double.
	 */
	public double getKf() {
		return kf;
	}

	/**
	 * Set the double to kf.
	 * 
	 * @param kf the kf to set
	 */
	public void setKf(double kf) {
		this.kf = kf;
	}

	/**
	 * Return the double.
	 * 
	 * @return the k0 the double.
	 */
	public double getK0() {
		return k0;
	}

	/**
	 * Set the double to k0.
	 * 
	 * @param k0 the k0 to set
	 */
	public void setK0(double k0) {
		this.k0 = k0;
	}
}