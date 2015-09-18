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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFICMMicropolarMazars;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.Damageable;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * A class representing the extention of the Mazars 
 * damage material (Mazars and Cabot 1989) to a 
 * micro-polar continuum model (see Gori, L. 2015).
 * This implementation represents the damage evolution 
 * and the material properties applied in the filter 
 * SLFICMMicropolarMazars.
 * 
 * @author Lapo Gori
 * @since September 2015
 */
public class MazarsMicropolarDamage extends Material implements MicromorphicMaterial, Damageable, Serializable {

	private static final long serialVersionUID = 1L;

	/* The keys of the Map. */

	/** The initial modulus of elasticity of this Material. */
	//public static final String E0 = "E0";

	/** The secante damage value. */
	public static final String W1 = "W1";

	/** The tangent damage value. */
	public static final String DW1 = "DW1";

	/** The damage value. */
	public static final String W2 = "W2";

	/** The Retention Coefficient . */
	public static final String BTH = "Bth";

	/** The tension resistance limit of this Material . */
	public static final String KAPPA_0 = "KAPPA_0";
	
	/** The tension resistance limit of this Material . */
	public static final String KAPPA_0_T = "KAPPA_0_T";
	
	/** The tension resistance limit of this Material . */
	public static final String KAPPA_0_C = "KAPPA_0_C";

	/** The tension stretch limit of this Material. */
	public static final String ALPHA = "Aph";
	
	/** The weighting parameters for tension and compression damage. */
	public static final String ALPHA_T = "Aph_T";
	public static final String ALPHA_C = "Aph_C";
	public static final String BETHA_T = "BETHA_T";
	public static final String BETHA_C = "BETHA_C";
	
	/** The tension stretch limit of this Material. */
	public static final String BETHA = "BETHA";

	/** The zero value of this Material. */
	private static final double ZERO = 0.000000001;

	/**
	 * Constructs a micro-polar Mazars material, defines 
	 * its label to <tt>MazarsMicropolarDamage</tt> and
	 * initializes an empty map of material values.
	 */
	public MazarsMicropolarDamage() {
		this.setLabel("MazarsMicropolarDamage");
		this.setMaterialValues(new HashMap<String, Double>(6, 1));
	}

	/**
	 * Constructs a micro-polar Mazars' material, defines
	 * its label to <tt>MazarsMicropolarDamage</tt> and
	 * initializes the map of material values with the informed 
	 * values.
	 * @param e0 the initial elasticity modulus
	 * @param ni the Poisson's modulus
	 * @param bendingLength the bending length
	 * @param alpha the proportionality coefficient among strain and stress antisymmetric tensors
	 * @param aT the weighting coefficient in tension At
	 * @param aC the weighting coefficient in compression Ac
	 * @param bT the weighting coefficient in tension Bt
	 * @param bC the weighting coefficient in compression Bt
	 * @param ko the equivalent deformation threshold value
	 */
	public MazarsMicropolarDamage(double e0, double ni, double bendingLength, double alpha, 
			double aT, double aC, double bT, double bC, double ko) {
		this.setLabel("MazarsMicropolarDamage");
		this.setMaterialValues(new HashMap<String, Double>(9));
		this.setMaterialValues(Material.ELASTICITY, e0);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, bendingLength);
		this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
		this.setMaterialValues(MazarsMicropolarDamage.ALPHA_T, aT);
		this.setMaterialValues(MazarsMicropolarDamage.ALPHA_C, aC);
		this.setMaterialValues(MazarsMicropolarDamage.BETHA_T, bT);
		this.setMaterialValues(MazarsMicropolarDamage.BETHA_C, bC);
		this.setMaterialValues(MazarsMicropolarDamage.KAPPA_0, ko);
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
		
		/*
		 * Returns the 6 x 6 matrix of material values
		 * 
		 * |  E       v      v   Lt   eta   eta |
		 * |  v       E      v   eta   Lt   eta |
		 * |  v       v      E   eta  eta    Lf |
		 * |  Lf    alpha  alpha  G   0      0  |
		 * | alpha    Lf   alpha  0   G      0  |
		 * | alpha  alpha   Lf    0   0      G  |
		 */
		
		double elasticity = 0.0;
		double poisson = 0.0;
		double shearModulus = 0.0;
		double bendingLength = 0.0;
		double alpha = 0.0;
		double torsionLength = 0.0;
		double eta = 0.0;
		
		if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
			elasticity = this.getMaterialValues(Material.ELASTICITY);
		}
		
		if (this.getMaterialValues().containsKey(Material.POISSON)) {
			poisson = this.getMaterialValues(Material.POISSON);
		}
		
		if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
			shearModulus = this.getMaterialValues(Material.SHEAR_MODULUS);
		} else {
			shearModulus = elasticity / (2.0 * (1.0 + poisson));
		}
		
		if (this.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_BENDING)) {
			bendingLength = this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING);
		}
		
		if (this.getMaterialValues().containsKey(MicromorphicMaterial.ALPHA)) {
			alpha = this.getMaterialValues(MicromorphicMaterial.ALPHA);
		}
		
		if (this.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TORSION)) {
			torsionLength = this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION);
		}
		
		if (this.getMaterialValues().containsKey(MicromorphicMaterial.ETA)) {
			eta = this.getMaterialValues(MicromorphicMaterial.ETA);
		}
		
		IMatrix ps = new IMatrix(6, 6);
		
		ps.setElement(0, 0, elasticity);
		ps.setElement(0, 1, poisson);
		ps.setElement(0, 2, poisson);
		ps.setElement(0, 3, torsionLength);
		ps.setElement(0, 4, eta);
		ps.setElement(0, 5, eta);
		
		ps.setElement(1, 0, poisson);
		ps.setElement(1, 1, elasticity);
		ps.setElement(1, 2, poisson);
		ps.setElement(1, 3, eta);
		ps.setElement(1, 4, torsionLength);
		ps.setElement(1, 5, eta);
		
		ps.setElement(2, 0, poisson);
		ps.setElement(2, 1, poisson);
		ps.setElement(2, 2, elasticity);
		ps.setElement(2, 3, eta);
		ps.setElement(2, 4, eta);
		ps.setElement(2, 5, torsionLength);
		
		ps.setElement(3, 0, bendingLength);
		ps.setElement(3, 1, alpha);
		ps.setElement(3, 2, alpha);
		ps.setElement(3, 3, shearModulus);
		
		ps.setElement(4, 0, alpha);
		ps.setElement(4, 1, bendingLength);
		ps.setElement(4, 2, alpha);
		ps.setElement(4, 4, shearModulus);
		
		ps.setElement(5, 0, alpha);
		ps.setElement(5, 1, alpha);
		ps.setElement(5, 2, bendingLength);
		ps.setElement(5, 5, shearModulus);
		
		return ps;
	}
	
	/** {@inheritDoc} */
//	@Override
//	public IMatrix getPs(IMatrix mat) {
//		IMatrix ps = new IMatrix(6, 6);
//		double e0 = this.getMaterialValues(MazarsMicropolarDamage.E0).doubleValue();
//		double e1 = e0;
//		double e2 = e0;
//		double e3 = e0;
//		double v = this.getMaterialValues(MazarsMicropolarDamage.POISSON).doubleValue();
//		double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
//		double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
//		double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);
//
//		ps.setElement(0, 0, e1);
//		ps.setElement(0, 1, v);
//		ps.setElement(0, 2, v);
//		ps.setElement(1, 0, v);
//		ps.setElement(1, 1, e2);
//		ps.setElement(1, 2, v);
//		ps.setElement(2, 0, v);
//		ps.setElement(2, 1, v);
//		ps.setElement(2, 2, e3);
//		ps.setElement(3, 3, g12);
//		ps.setElement(4, 4, g13);
//		ps.setElement(5, 5, g23);
//
//		return ps;
//	}

	/**
	 * Return an specified secant material properties.
	 * @param eps equivalente strain.
	 * @return an secant material properties
	 */
	public double getDamage(double eps) {
		double alpha = this.getMaterialValues(MazarsMicropolarDamage.ALPHA).doubleValue();
		double betha = this.getMaterialValues(MazarsMicropolarDamage.BETHA).doubleValue();
		double ko = this.getMaterialValues(MazarsMicropolarDamage.KAPPA_0).doubleValue();
		double w = 0;

		if (eps > 0.0) {
			if (eps <= ko) {
				w = 0.0;
			}
			if (eps > ko) {
				w = 1 - (1.0 - alpha) * (ko / eps) - alpha * (Math.exp(-betha * (eps - ko)));
			}
		}

		if (eps < 0.0) {
			w = 0.0;
		}

		if (eps == 0.0) {
			w = 0.0;
		}

		return w;
	}

	/**
	 * Return an specified tangent material properties.
	 * @param eps equivalente strain.
	 * @return an tangent material properties
	 */
	public double getInelasticModulus(double eps) {
		double alpha = this.getMaterialValues(MazarsMicropolarDamage.ALPHA).doubleValue();
		double betha = this.getMaterialValues(MazarsMicropolarDamage.BETHA).doubleValue();
		double ko = this.getMaterialValues(MazarsMicropolarDamage.KAPPA_0).doubleValue();
		double w = 0;

		if (eps > 0.0) {
			if (eps <= ko) {
				w = 0.0;
			}
			if (eps > ko) {
				w = (1.0 - alpha) * (ko / (eps * eps)) + (alpha * betha) * (Math.exp(-betha * (eps - ko)));
			}
		}

		if (eps < 0.0) {
			w = 0.0;
		}

		if (eps == 0.0) {
			w = 0.0;
		}

		return w;
	}
	
	/**
	 * Returns the value of the variable damage value, e.i., the 
	 * damage value itself. Depending on the kind of input for 
	 * alpha and betha, it can be the damage variable in 
	 * tension or in compression.
	 * @param eps the equivalent deformation
	 * @param alpha the A weighting parameter (in tension or compression)
	 * @param betha the B weighting parameter (in tension or compression)
	 * @param ko the threshold value for the equivalent deformation
	 * @return the damage variable in tension or compression
	 */
	public double getDamageS(double eps, double alpha, double betha, double ko) {
		double w = 0;

		if (eps > 0.0) {
			if (eps <= ko) {
				w = 0.0;
			}
			if (eps > ko) {
				w = 1.0 - (1.0 - alpha) * (ko / eps) - alpha * (Math.exp(-betha * (eps - ko)));
			}
		}

		if (eps < 0.0) {
			w = 0.0;
		}

		if (eps == 0.0) {
			w = 0.0;
		}
		return w;
	}

	/**
	 * Returns the value of the tangent damage variable, e.i., the 
	 * damage value itself. Depending on the kind of input for 
	 * alpha and betha, it can be the damage variable in 
	 * tension or in compression.
	 * @param eps the equivalent deformation
	 * @param alpha the A weighting parameter (in tension or compression)
	 * @param betha the B weighting parameter (in tension or compression)
	 * @param ko the threshold value for the equivalent deformation
	 * @return the tangent damage variable in tension or compression
	 */
	public double getDamageT(double eps, double alpha, double betha, double ko) {
		double w = 0;

		if (eps > 0.0) {
			if (eps <= ko) {
				w = 0.0;
			}
			if (eps > ko) {
				w = (1.0 - alpha) * (ko / (eps * eps)) + (alpha * betha) * (Math.exp(-betha * (eps - ko)));
			}
		}

		if (eps < 0.0) {
			w = 0.0;
		}

		if (eps == 0.0) {
			w = 0.0;
		}

		return w;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		return null;
	}

	/**
	 * The method return the getZERO.
	 * @return the zERO
	 */
	public static double getZERO() {
		return ZERO;
	}

	@Override
	public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
		if (constModel instanceof UCMSingleLoadingFunction) {
			if (((UCMSingleLoadingFunction) constModel).getFilter() instanceof SLFICMMicropolarMazars) {
				return true;				
			}
		}
		return false;
	}

}
