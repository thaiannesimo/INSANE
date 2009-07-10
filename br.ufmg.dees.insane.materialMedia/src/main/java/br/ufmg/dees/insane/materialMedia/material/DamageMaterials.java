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

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.TimoSpaceFrame;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SmearedCrackingConstitutiveModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * A class representing Damage Material.
 * 
 * @author Samuel Silva Penna
 * @since May 2009
 */
public class DamageMaterials extends Material {

	private static final long serialVersionUID = 1L;

	/* The keys for the Map. */

	/** The initial modulus of elasticity of this Material. */
	public static final String E0 = "E0";

	/** The modulus of Poisson of this Material. */
	public static final String POISSON = "POISSON";

	/** The Retention Coeficient . */
	public static final String BTH = "Bth";

	/** The tension resistance limit of this Material . */
	public static final String F_T = "Ft";

	/** The tension stretch limit of this Material. */
	public static final String ALPHA = "Aph";

	/** The tension stretch limit of this Material. */
	public static final String BETHA = "Betha";

	/** The zero value of this Material. */
	private static final double ZERO = 0.000000001;

	/**
	 * Constructs a Concrete bilinear Material.
	 */
	public DamageMaterials() {
		this.setLabel("DamageMaterials");
		this.setMaterialValues(new HashMap<String, Double>(6, 1));
	}

	/**
	 * Constructs a Concrete bilinear Material and sets its keys.
	 * @param e0 e0
	 * @param e2 e2
	 * @param fc fc
	 * @param ft ft
	 * @param ni ni
	 */
	public DamageMaterials(double e0, double ni, double e2, double fc, double ft) {
		this.setLabel("DamageMaterials");
		this.setMaterialValues(new HashMap<String, Double>(8, 1));
		this.setMaterialValues(DamageMaterials.E0, e0);
		this.setMaterialValues(DamageMaterials.F_T, ft);
		this.setMaterialValues(Material.POISSON, ni);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		return getPs();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		IMatrix pt = new IMatrix(6, 6);

		double e0 = this.getMaterialValues(DamageMaterials.E0).doubleValue();
		double v = this.getMaterialValues(DamageMaterials.POISSON).doubleValue();
		double dw1 = getDamageT(e.getElement(0, 0));
		double w1 = getDamageS(e.getElement(0, 0));

		double e1 = (1.0 - dw1) * e0;
		double e2 = e0;
		double e3 = e0;

		double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
		double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

		pt.setElement(0, 0, e1);
		pt.setElement(0, 1, (1.0 - dw1) * v);
		pt.setElement(0, 2, (1.0 - dw1) * v);
		pt.setElement(1, 0, (1.0 - dw1) * v);
		pt.setElement(1, 1, e2);
		pt.setElement(1, 2, (1.0 - dw1) * v);
		pt.setElement(2, 0, (1.0 - dw1) * v);
		pt.setElement(2, 1, (1.0 - dw1) * v);
		pt.setElement(2, 2, e3);
		pt.setElement(3, 3, g12);
		pt.setElement(4, 4, g13);
		pt.setElement(5, 5, g23);
		
		pt.setElement(0, 3, dw1);
		pt.setElement(0, 4, w1);

		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix ps = new IMatrix(6, 6);
		double e0 = this.getMaterialValues(DamageMaterials.E0).doubleValue();
		double e1 = e0;
		double e2 = e0;
		double e3 = e0;
		double v = this.getMaterialValues(DamageMaterials.POISSON).doubleValue();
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
	public IMatrix getPs(IMatrix e) {
		IMatrix ps = new IMatrix(6, 6);

		double e0 = this.getMaterialValues(DamageMaterials.E0).doubleValue();
		double v = this.getMaterialValues(DamageMaterials.POISSON).doubleValue();
		double w1 = getDamageS(e.getElement(0, 0));
		
		double e1 = (1.0 - w1) * e0;
		double e2 = e0;
		double e3 = e0;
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
		
		ps.setElement(0, 3, w1);

		return ps;
	}

	/**
	 * Return an specified tangent material properties.
	 * @param e11 strain.
	 * @return an tangent material properties
	 */
	private double getDamageS(double e11) {
		double alpha = this.getMaterialValues(DamageMaterials.ALPHA).doubleValue();
		double betha = this.getMaterialValues(DamageMaterials.BETHA).doubleValue();
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double ft = this.getMaterialValues(DamageMaterials.F_T).doubleValue();
		double ki = ft / e0;
		double w = 0;

		if (e11 > 0.0) {
			if (e11 <= ki) {
				w = 0.0;
			}
			if (e11 > ki) {
				w = 1 - (ki / e11) * (1 - alpha + alpha * (Math.exp(-betha * (e11 - ki))));
			}
		}

		if (e11 < 0.0) {
			w = 0.0;
		}

		if (e11 == 0.0) {
			w = 0.0;
		}

		return w;
	}

	/**
	 * Return an specified secant material properties.
	 * @param e11 strain.
	 * @return an secante material properties
	 */
	protected double getDamageT(double e11) {
		double alpha = this.getMaterialValues(DamageMaterials.ALPHA).doubleValue();
		double betha = this.getMaterialValues(DamageMaterials.BETHA).doubleValue();
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double ft = this.getMaterialValues(DamageMaterials.F_T).doubleValue();
		double ki = ft / e0;
		double w = 0;

		if (e11 > 0.0) {
			if (e11 <= ki) {
				w = 0.0;
			}
			if (e11 > ki) {
				 w = (ki / Math.pow(e11, 2)) * (1 - alpha + alpha * Math.exp((-betha * (e11 - ki)))) + (ki / e11) * (alpha * betha * Math.exp((-betha * (e11 - ki))));
			}
		}

		if (e11 < 0.0) {
			w = 0.0;
		}

		if (e11 == 0.0) {
			w = 0.0;
		}

		return w;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel a) {
		if (a instanceof TimoSpaceFrame || a instanceof EulerSpaceFrame) {
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		ArrayList<ConstitutiveModel> constModels = new ArrayList<ConstitutiveModel>();
		constModels.add(new SmearedCrackingConstitutiveModel());
		return constModels;
	}

	/**
	 * The method return the getZERO.
	 * @return the zERO
	 */
	public static double getZERO() {
		return ZERO;
	}

}
