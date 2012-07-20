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

public class BondHawkins implements BondLaw, Serializable {

	private static final long serialVersionUID = 1L;

	private double k1 = 0;
	private double k2 = 0;
	private double k3 = 0;
	private double sc = 0;
	private double s0 = 0;
	private double sn = 0;
	private double tmax = 0;
	private String label = "";

	public BondHawkins() {
		this.setLabel("HawkinsBondLaw");
	}

	public BondHawkins(double k1, double k2, double k3, double sc,
			double s0, double sn, double tmax) {
		this.setLabel("HawkinsBondLaw");
		this.k1 = k1;
		this.k2 = k2;
		this.k3 = k3;
		this.sc = sc;
		this.s0 = s0;
		this.sn = s0;
		this.tmax = tmax;
	}

	public BondHawkins(double d, double fc, double w) {

		this.setLabel("HawkinsBondLaw");
		k1 = 1357 * Math.sqrt(145 * fc);
		k2 = 0.271 * (50 * Math.sqrt(145 * fc) + 12600 - 4000 / Math.pow(
				d / 0.0254, 3));
		k3 = (-131 * fc + 550 - (1700 / Math.pow(d, 3))) * 0.27;
		tmax = (0.96 * Math.pow(145 * fc, 1.8) / 1000) + 335000
				* (2 - Math.pow(d / 0.0254, 3)) / Math.pow(d / 0.0254, 3 / 2);
		s0 = (0.002 * Math.pow(145 * fc / (d / 0.0254), 1 / 3) + 70 * 145 * fc
				/ (d / 0.0254));
		sc = (tmax - k2 * s0) / (k1 - k2);
	}

	/**
	 * @return the k1
	 */
	public double getK1() {
		return k1;
	}

	/**
	 * @param k1
	 *            the k1 to set
	 */
	public void setK1(double k1) {
		this.k1 = k1;
	}

	/**
	 * @return the k2
	 */
	public double getK2() {
		return k2;
	}

	/**
	 * @param k2
	 *            the k2 to set
	 */
	public void setK2(double k2) {
		this.k2 = k2;
	}

	/**
	 * @return the k3
	 */
	public double getK3() {
		return k3;
	}

	/**
	 * @param k3
	 *            the k3 to set
	 */
	public void setK3(double k3) {
		this.k3 = k3;
	}

	/**
	 * @return the sc
	 */
	public double getSc() {
		return sc;
	}

	/**
	 * @param sc
	 *            the sc to set
	 */
	public void setSc(double sc) {
		this.sc = sc;
	}

	/**
	 * @return the s0
	 */
	public double getS0() {
		return s0;
	}

	/**
	 * @param s0
	 *            the s0 to set
	 */
	public void setS0(double s0) {
		this.s0 = s0;
	}

	/**
	 * @return the sn
	 * @return the sn
	 */
	public double getSn() {
		return sn;
	}

	/**
	 * @param sn
	 *            the sn to set
	 */
	public void setSn(double sn) {
		this.sn = sn;
	}

	/**
	 * @return the tmax
	 */
	public double getTmax() {
		return tmax;
	}

	/**
	 * @param tmax
	 *            the tmax to set
	 */
	public void setTmax(double tmax) {
		this.tmax = tmax;
	}

	/**
	 * Returns the label of the law
	 * 
	 * @return label
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * Set the String to label.
	 * 
	 * @param label
	 *            the label to set
	 */
	public void setLabel(String label) {
		this.label = label;

	}

	/**
	 * Returns the value of tangent modulus for a given slip
	 * 
	 * @param Slip
	 * @return Tangent modulus
	 */
	public double getTangentModulus(double slip) {

		if (slip <= getSc()) {
			return getK1();
		}
		;

		if (slip > this.getSc() && slip <= this.getS0()) {
			return this.getK2();
		} else {

			return this.getK3();
		}
	}

	/**
	 * Returns the value of secant modulus for a given slip
	 * 
	 * @param Slip
	 * @return Secant modulus
	 */
	public double getSecantModulus(double slip) {

		return this.getStress(slip) / slip;
	}

	/**
	 * Returns the value of stress for a given slip
	 * 
	 * @param Slip
	 * @return Stress
	 */
	public double getStress(double slip) {

		double t = 0;
		double s = slip;

		if (s <= this.getSc()) {
			t = this.getK1() * s;
		}

		if (s > this.getSc() && s <= this.getS0()) {
			t = (this.getK1() * this.getSc()) + (s - this.getSc())
					* this.getK2();
		}

		if (s > this.getS0()) {
			t = this.getTmax() - (s - this.getS0()) * this.getK3();
		}
		return t;
	}

}
