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
package br.ufmg.dees.insane.materialMedia.material.damageLaw;

import java.io.Serializable;

/**
 * A class representing Damage Material.
 * 
 * @author Samuel Silva Penna
 * @since March 2011
 */
public class DamageLawExponential extends DamageLaw implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private double alpha;
	private double betha;
	private double kappa;

	/**
	 * Constructs a Concrete bilinear Material.
	 */
	public DamageLawExponential() {
		this.setLabel("DamageLawExponential");
	}

	/**
	 * Return an specified secant material properties.
	 * @param eps equivalente strain.
	 * @return an secant material properties
	 */
	public double getSecantDamage(double eps) {
		double w = 0.0;

		if (eps > 0.0) {
			if (eps <= kappa) {
				w = 0.0;
			}
			if (eps > kappa) {
				w = 1 - (kappa / eps) * (1.0 - alpha + alpha * (Math.exp(-betha * (eps - kappa))));
			}
		}
		if (eps < 0.0) {
			w = 0.0;
		}
		if (eps == 0.0) {
			w = 0.0;
		}
		
		if (this.getDamageThreshold() < w) {
			this.setRateThreshold(this.getRateThreshold() / w);
			w = this.getDamageThreshold();
		}

		return w;
	}

	/**
	 * Return an specified tangent material properties.
	 * @param eps equivalente strain.
	 * @return an tangent material properties
	 */
	public double getTangentDamage(double eps) {
		double dw = 0.0;

		if (eps > 0.0) {
			if (eps <= kappa) {
				dw = 0.0;
			}
			if (eps > kappa) {
				dw = (kappa / Math.pow(eps, 2.0)) * (1.0 - alpha + alpha * Math.exp((-betha * (eps - kappa)))) + (kappa / eps) * (alpha * betha * Math.exp((-betha * (eps - kappa))));
			}
		}
		if (eps < 0.0) {
			dw = 0.0;
		}
		if (eps == 0.0) {
			dw = 0.0;
		}
		
		dw = dw * this.getRateThreshold();

		return dw;
	}

	/**
	 * Return the double.
	 * @return the alpha the double.
	 */
	public double getAlpha() {
		return alpha;
	}

	/**
	 * Set the double to alpha.
	 * @param alpha the alpha to set
	 */
	public void setAlpha(double alpha) {
		this.alpha = alpha;
	}

	/**
	 * Return the double.
	 * @return the betha the double.
	 */
	public double getBetha() {
		return betha;
	}

	/**
	 * Set the double to betha.
	 * @param betha the betha to set
	 */
	public void setBetha(double betha) {
		this.betha = betha;
	}

	/**
	 * Return the double.
	 * @return the kappa the double.
	 */
	public double getKappa() {
		return kappa;
	}

	/**
	 * Set the double to kappa.
	 * @param kappa the kappa to set
	 */
	public void setKappa(double kappa) {
		this.kappa = kappa;
	}

}
