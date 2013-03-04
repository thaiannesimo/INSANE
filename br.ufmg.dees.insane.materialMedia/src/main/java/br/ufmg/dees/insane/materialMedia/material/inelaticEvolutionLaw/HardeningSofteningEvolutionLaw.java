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
package br.ufmg.dees.insane.materialMedia.material.inelaticEvolutionLaw;

import java.io.Serializable;

/**
 * A class representing Damage Material.
 * 
 * @author Samuel Silva Penna
 * @since March 2013
 */
public abstract class HardeningSofteningEvolutionLaw implements Serializable {

	private static final long serialVersionUID = 1L;
	private String label;
	private double yieldStress;
	private double elasticStrainLimit;
	protected static final double ZERO = 0.000000001;

	/**
	 * Constructs a DamageLaw.
	 */
	public HardeningSofteningEvolutionLaw() {
	}
	
	/**
	 * Return the hardening/softening modulus.
	 * @param eps strain
	 * @return the hardening or softening modulus
	 */
	public abstract double getInelasticModulus(double eps);

	/**
	 * Return the String.
	 * 
	 * @return the label the String.
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * Set the String to label.
	 * 
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * @return the yield stress to set.
	 */
	public double getYieldStress() {
		return yieldStress;
	}

	/**
	 * @param yieldStress the yield stress.
	 */
	public void setYieldStress(double yieldStress) {
		this.yieldStress = yieldStress;
	}

	/**
	 * @return the elastic strain limit.
	 */
	public double getElasticStrainLimit() {
		return elasticStrainLimit;
	}

	/**
	 * @param elasticStrainLimit elastic Strain Limit to set.
	 */
	public void setElasticStrainLimit(double elasticStrainLimit) {
		this.elasticStrainLimit = elasticStrainLimit;
	}

}
