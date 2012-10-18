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
public abstract class DamageLaw implements Serializable {

	private static final long serialVersionUID = 1L;

	/* The keys for the Map. */
	public static final String EXPONENTIAL = "EXPONENTIAL";
	public static final String POLYNOMIAL = "POLYNOMIAL";
	public static final String LINEAR = "LINEAR";
	public static final String BILINEAR = "BILINEAR";
	private String label;
	private double kappa0;
	private double damageThreshold = 1.0;
	private double rateThreshold = 1.0;
	
	protected static final double ZERO = 0.000000001;
	
//	private double betha;
//	private double alpha;
//	/**
//	 * @return the alpha
//	 */
//	public double getAlpha() {
//		return alpha;
//	}
//	/**
//	 * @param alpha the alpha to set
//	 */
//	public void setAlpha(double alpha) {
//		this.alpha = alpha;
//	}
//	/**
//	 * @return the betha
//	 */
//	public double getBetha() {
//		return betha;
//	}
//	/**
//	 * @param betha the betha to set
//	 */
//	public void setBetha(double betha) {
//		this.betha = betha;
//	}
	
	/**
	 * Constructs a Concrete bilinear Material.
	 */
	public DamageLaw() {
		
	}
	
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.material.damageLaw.Damagable#getSecantDamage(double)
	 * @param eps strain
	 * @return secant damage
	 */
	public abstract double getSecantDamage(double eps);
	
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.material.damageLaw.Damagable#getTangentDamage(double)
	 * @param eps strain
	 * @return tangent damage
	 */
	public abstract double getTangentDamage(double eps);

	/**
	 * Return the String.
	 * @return the label the String.
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * Set the String to label.
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * Return the double.
	 * @return the kappa0 the double.
	 */
	public double getKappa0() {
		return kappa0;
	}

	/**
	 * Set the double to kappa0.
	 * @param kappa0 the kappa0 to set
	 */
	public void setKappa0(double kappa0) {
		this.kappa0 = kappa0;
	}

	/**
	 * Return the double.
	 * @return the damageThreshold the double.
	 */
	public double getDamageThreshold() {
		return damageThreshold;
	}

	/**
	 * Set the double to damageThreshold.
	 * @param damageThreshold the damageThreshold to set
	 */
	public void setDamageThreshold(double damageThreshold) {
		this.damageThreshold = damageThreshold;
	}

	/**
	 * Return the double.
	 * @return the rateThreshold the double.
	 */
	public double getRateThreshold() {
		return rateThreshold;
	}

	/**
	 * Set the double to rateThreshold.
	 * @param rateThreshold the rateThreshold to set
	 */
	public void setRateThreshold(double rateThreshold) {
		this.rateThreshold = rateThreshold;
	}
}
