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
 * @since September 2012
 */
public class DamageLawPotential extends DamageLaw implements Serializable {

	private static final long serialVersionUID = 1L;

	private double a;
	private double b;
	private double k0;
	private double kf;

	/**
	 * Constructs a Concrete bilinear Material.
	 */
	public DamageLawPotential() {
		this.setLabel("DamageLawPotential");
	}

	/**
	 * Return an specified secant material properties.
	 * 
	 * @param eps equivalente strain.
	 * @return an secant material properties
	 */
	public double getSecantDamage(double eps) {
		double w = 0.0;

		if (eps > 0.0) {
			if (eps <= k0) {
				w = 0.0;
			}
			if (eps > k0) {
				w = 1.0 - Math.pow(k0 / eps, b) * Math.pow((kf - eps) / (kf - k0), a);
			}
			if (eps >= kf) {
				w = 1.0 - DamageLaw.ZERO;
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
	 * 
	 * @param eps equivalente strain.
	 * @return an tangent material properties
	 */
	public double getTangentDamage(double eps) {
		double dw = 0.0;

		if (eps > 0.0) {
			if (eps <= k0) {
				dw = 0.0;
			}
			if (eps > k0) {
				dw = -b * Math.pow(kf * eps, b - 1.0) * Math.pow(-kf / (eps * eps), 2.0) * Math.pow((kf - eps) / (kf - k0), a) - Math.pow(kf / eps, b) * a * Math.pow((kf - eps) / (kf - k0), a - 1.0) * (-1.0 / (kf - k0));
			}
		}
		if (eps < 0.0) {
			dw = 0.0;
		}
		if (eps == 0.0) {
			dw = 0.0;
		}

		dw = dw * this.getDamageThreshold();

		if (eps >= kf) {
			dw = DamageLaw.ZERO;
		}

		return dw;
	}

	/**
	 * Return the double.
	 * 
	 * @return the alpha the double.
	 */
	public double getA() {
		return a;
	}

	/**
	 * Set the double to alpha.
	 * 
	 * @param alpha the alpha to set
	 */
	public void setA(double alpha) {
		this.a = alpha;
	}

	/**
	 * Return the double.
	 * 
	 * @return the betha the double.
	 */
	public double getB() {
		return b;
	}

	/**
	 * Set the double to betha.
	 * 
	 * @param betha the betha to set
	 */
	public void setB(double betha) {
		this.b = betha;
	}

	/**
	 * Return the double.
	 * 
	 * @return the kappa the double.
	 */
	public double getK0() {
		return k0;
	}

	/**
	 * Set the double to kappa.
	 * 
	 * @param kappa the kappa to set
	 */
	public void setK0(double kappa) {
		this.k0 = kappa;
	}

	/**
	 * Return the double.
	 * 
	 * @return the kappa the double.
	 */
	public double getKf() {
		return kf;
	}

	/**
	 * Set the double to kappa.
	 * 
	 * @param kappa the kappa to set
	 */
	public void setKf(double kappa) {
		this.kf = kappa;
	}

}
