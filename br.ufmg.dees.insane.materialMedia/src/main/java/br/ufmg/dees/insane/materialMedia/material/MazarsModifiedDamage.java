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
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UCMSingleLoadingFunction;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMMazars;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.Damageable;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * A class representing Damage Material by Mazars, 1989. 
 * See article
 * Continuum Damage Theory -- Application to concrete.
 * by J. Mazars and G. Pijaudier-Cabot - ASCE vol. 115, n. 2, 1989
 * 
 * In this article the original Mazars (Mazars's phd theses, 1984) model is revisited. 
 * This implementation represents the damage evolution and the material propertis applied in SLFICMMazars. 
 * 
 * @author Samuel Silva Penna
 * @since May 2009
 */
public class MazarsModifiedDamage extends MazarsDamage implements Damageable, Serializable {

	private static final long serialVersionUID = 1L;

	private InelasticLaw tensionDamageLaw;
	private InelasticLaw compressionDamageLaw;

	/**
	 * Constructs a Concrete bilinear Material.
	 */
	public MazarsModifiedDamage() {
		this.setLabel("MazarsModifiedDamage");
		this.setMaterialValues(new HashMap<String, Double>(6, 1));
	}

	/**
	 * Constructs a Concrete bilinear Material and sets its keys.
	 * @param e0 e0
	 * @param ni ni
	 * @param aT aT
	 * @param aC aC
	 * @param bT bT
	 * @param bC bC
	 * @param ko ko
	 */
	public MazarsModifiedDamage(double e0, double ni, double aT, double aC, double bT, double bC, double ko) {
		this.setLabel("MazarsModifiedDamage");
		this.setMaterialValues(new HashMap<String, Double>(7));
		this.setMaterialValues(MazarsModifiedDamage.E0, e0);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(MazarsModifiedDamage.ALPHA_T, aT);
		this.setMaterialValues(MazarsModifiedDamage.ALPHA_C, aC);
		this.setMaterialValues(MazarsModifiedDamage.BETHA_T, bT);
		this.setMaterialValues(MazarsModifiedDamage.BETHA_C, bC);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		return getPs();
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix mat) {
		return getPs();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix ps = new IMatrix(6, 6);
		double e0 = this.getMaterialValues(MazarsModifiedDamage.E0).doubleValue();
		double e1 = e0;
		double e2 = e0;
		double e3 = e0;
		double v = this.getMaterialValues(MazarsModifiedDamage.POISSON).doubleValue();
		double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
		double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

		ps.setElement(0, 0, e1);
		ps.setElement(0, 1, v);
		ps.setElement(0, 2, v);
		ps.setElement(1, 0, v);
		ps.setElement(1, 1, e2);
		ps.setElement(1, 2, v);
		ps.setElement(2, 0, v);
		ps.setElement(2, 1, v);
		ps.setElement(2, 2, e3);
		ps.setElement(3, 3, g12);
		ps.setElement(4, 4, g13);
		ps.setElement(5, 5, g23);

		return ps;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix mat) {
		IMatrix ps = new IMatrix(6, 6);
		double e0 = this.getMaterialValues(MazarsModifiedDamage.E0).doubleValue();
		double e1 = e0;
		double e2 = e0;
		double e3 = e0;
		double v = this.getMaterialValues(MazarsModifiedDamage.POISSON).doubleValue();
		double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
		double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

		ps.setElement(0, 0, e1);
		ps.setElement(0, 1, v);
		ps.setElement(0, 2, v);
		ps.setElement(1, 0, v);
		ps.setElement(1, 1, e2);
		ps.setElement(1, 2, v);
		ps.setElement(2, 0, v);
		ps.setElement(2, 1, v);
		ps.setElement(2, 2, e3);
		ps.setElement(3, 3, g12);
		ps.setElement(4, 4, g13);
		ps.setElement(5, 5, g23);

		return ps;
	}

	/**
	 * Return an specified secant material properties.
	 * @param eps equivalente strain.
	 * @return an secant material properties
	 */
	public double getTensionDamage(double eps) {
		double d = tensionDamageLaw.getDamage(eps);
		return d;
	}
	
	/**
	 * Return the Tangent Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getInelasticTensionModulus(double eps) {
		return tensionDamageLaw.getInelasticModulus(eps);
	}
	
	/**
	 * Return an specified secant material properties.
	 * @param eps equivalente strain.
	 * @return an secant material properties
	 */
	public double getCompressionDamage(double eps) {
		double d = compressionDamageLaw.getDamage(eps);
		return d;
	}

	/**
	 * Return the Tangent Damage.
	 * @param eps strain.
	 * @return damage
	 */
	public double getInelasticCompressionModulus(double eps) {
		return compressionDamageLaw.getInelasticModulus(eps);
	}
	
	public InelasticLaw getTensionDamageLaw() {
		return tensionDamageLaw;
	}

	public void setTensionDamageLaw(InelasticLaw tensionDamageLaw) {
		this.tensionDamageLaw = tensionDamageLaw;
	}

	public InelasticLaw getCompressionDamageLaw() {
		return compressionDamageLaw;
	}

	public void setCompressionDamageLaw(InelasticLaw compressionDamageLaw) {
		this.compressionDamageLaw = compressionDamageLaw;
	}
	
}
