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

import br.ufmg.dees.insane.materialMedia.equivalentStrain.EquivalentStrain;
import br.ufmg.dees.insane.materialMedia.material.damageLaw.DamageLaw;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * A class representing MicroplaneMaterial.
 *
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina, Anderson Renato Vobornik Wolenski
 * @since September 2007
 * @version 10/09/2012, last modified September 2012
 */
public abstract class MicroplaneMaterial extends Material {
	
	private static final long serialVersionUID = 1L;
	
	/* The keys for the Map. */
	
	/** Parameter of the volumetric and deviatoric laws in tension, that depends of the used material.*/
	public static final String A1 = "a1";

	/** Parameter of the volumetric and deviatoric laws in tension, that depends of the used material.*/
	public static final String P1 = "p1";

	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public static final String A = "a";

	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public static final String B = "b";

	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public static final String P = "p";

	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public static final String Q = "q";

	/** Parameter of the deviatoric law in compression, that depends of the used material.*/
	public static final String A2 = "a2";

	/** Parameter of the deviatoric law in compression, that depends of the used material.*/
	public static final String P2 = "p2";

	/** Parameter of the tangential law in tension and compression, that depends of the used material.*/
	public static final String A3 = "a3";

	/** Parameter of the tangential law in tension and compression, that depends of the used material.*/
	public static final String P3 = "p3";
	
	/** Parameter used to define the deviatoric and tangential initial elasticity modulus, that depends of the used material.*/
	public static final String ETAO = "etaO";
	
	/** Parameter of the tangential law, that depends of the used material.*/
	public static final String A30 = "a30";
	
	/** Parameter of the tangential law, that depends of the used material.*/
	public static final String KA = "ka";
	
	/** Parameter that represents the maximum possible degradation.*/
	public static final String ALFA = "alfa";
	
	/** Parameter that governs the shape of the softening branch.*/
	public static final String BETA = "beta";
	
	/** Parameter that represents the damage threshold.*/
	public static final String KO = "ko";
	
	/** Parameter that represents the ratio between the uniaxial compressive and tensile strength.*/
	public static final String RATIO = "ratio";	

	/** Parameter that represents the Evolution Damage Function.*/
	private DamageLaw damageLaw;

	/** Parameter that represents the Equivalent Strain.*/
	private EquivalentStrain equivStrain;

	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		return this.getPt();        
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		return this.getPs();
	}		
	
	/** 
	 * Returns the initial volumetric elasticity module.
	 * @return the initial volumetric elasticity module.
	 */
	public abstract double getEvo();

	/** 
	 * Returns the initial deviatoric elasticity module.
	 * @return the initial deviatoric elasticity module.
	 */
	public abstract double getEdo();

	/** 
	 * Returns the initial tangential elasticity module.
	 * @return the initial tangential elasticity module.
	 */
	public double getEto() {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/**
	 * Return the DamageLaw.
	 * @return damageLaw The Evolution Damage Function.
	 */
	public DamageLaw getDamageLaw() {
		return damageLaw;
	}
	/**
	 * Set the DamageLaw to damageLaw.
	 * @param damageLaw The Evolution Damage Function
	 */
	public void setDamageLaw(DamageLaw damageLaw) {
		this.damageLaw = damageLaw;
	}
	
	/**
	 * Return the EquivalentStrain.
	 * @return equivStrain The Equivalent Strain.
	 */
	public EquivalentStrain getEquivalentStrain() {
		return equivStrain;
	}
	/**
	 * Set the EquivalentStrain to Equivalent Strain.
	 * @param equivStrain The Equivalent Strain.
	 */
	public void setEquivalentStrain(EquivalentStrain equivStrain) {
		this.equivStrain = equivStrain;
	}
	
	/**
	 * Return the Secant Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getSecantDamage(double eps) {
		return damageLaw.getSecantDamage(eps);
	}
	/**
	 * Return the Tangent Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getTangentDamage(double eps) {
		return damageLaw.getTangentDamage(eps);
	}
	
}
