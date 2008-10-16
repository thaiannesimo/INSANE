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

import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SmearedCrackingConstitutiveModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing Fracture Mechanics Based Materail Bilinear.
 * @author Samuel Silva Penna  
 * @since 12/06/2008
 */
public class FMBMBilinear extends FractureMechanicsBasedMaterials implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The zero value of this Material.*/
	private static final double ZERO = 0.000000000000001;

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/**
	 * Constructs a Concrete bilinear Material and sets its poisson to 0.2 
	 * and its shear factor to 1.
	 */
	public FMBMBilinear() {
		this.label = "FMBMBilinear";
		this.materialValues = new HashMap<String, Double>(6, 1);
		this.setMaterialValues(Material.POISSON, 0.2);
	}

	/**
	 * Constructs a Concrete bilinear Material and sets its keys.
	 * @param e0 e0
	 * @param e2 e2
	 * @param fc fc
	 * @param ft ft
	 * @param ni ni
	 */
	public FMBMBilinear(double e0, double e2, double fc, double ft, double ni) {
		this.label = "FMBMBilinear";
		this.materialValues = new HashMap<String, Double>(8, 1);
		this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
		this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
		this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
		this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
		this.setMaterialValues(Material.POISSON, ni);
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return label;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(String m) {
		this.label = m;
	}

	/** {@inheritDoc} */
	@Override
	public Double getMaterialValues(String key) {
		return materialValues.get(key);
	}

	/** {@inheritDoc} */
	@Override
	public boolean materialValuesContainsKey(String key) {
		return materialValues.containsKey(key);
	}

	/** {@inheritDoc} */
	@Override
	public void setMaterialValues(String key, double d) {
		Double od = new Double(d);
		materialValues.put(key, od);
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
		double e1 = getPt(e.getElement(0, 0));
		double e2 = getPt(e.getElement(1, 1));
		double e3 = getPt(e.getElement(2, 2));
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double v = this.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
		double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
		double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);
		double g0 = e0 / (2.0 * (1.0 + v));

		double beta;
		if (this.getMaterialValues(FractureMechanicsBasedMaterials.BTH) != null) {
			beta = this.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
		} else {
			beta = 0.02;
		}

		if (Math.abs(g12) < beta * g0) {
			g12 = beta * g0;
			this.setC12(true);
		}
		if (Math.abs(g13) < beta * g0) {
			g13 = beta * g0;
			this.setC13(true);
		}
		if (Math.abs(g23) < beta * g0) {
			g23 = beta * g0;
			this.setC23(true);
		}

		pt.setElement(0, 0, e1);
		pt.setElement(0, 1, v);
		pt.setElement(0, 2, v);
		pt.setElement(1, 0, v);
		pt.setElement(1, 1, e2);
		pt.setElement(1, 2, v);
		pt.setElement(2, 0, v);
		pt.setElement(2, 1, v);
		pt.setElement(2, 2, e3);
		pt.setElement(3, 3, g12);
		pt.setElement(4, 4, g13);
		pt.setElement(5, 5, g23);

		return pt;
	}

	/**
	 * 
	 * @param e11 e11
	 * @return pt
	 */
	private double getPt(double e11) {
		double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
		double et = ft / e0;
		double ec = fc / e0;
		double eut = et + (2.0 * gf) / (ft * h);
		double euc = ec + fc / e2;
		double x = 0;

		if (e11 > 0) {
			if (e11 <= ft / e0) {
				x = e0;
			}
			if (e11 > ft / e0) {
				x = -ft / (eut - et);
			}

			if (Math.abs(e11) > eut) {
				x = ZERO;
			}

		}

		if (e11 <= 0) {
			if (Math.abs(e11) <= ec) {
				x = e0;
			}
			if (Math.abs(e11) > ec) {
				x = -e2;
			}

			if (Math.abs(e11) > euc) {
				x = ZERO;
			}
		}

		if (Math.abs(x) < ZERO) {
			x = ZERO;
		}

		return x;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix ps = new IMatrix(6, 6);
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double e1 = e0;
		double e2 = e0;
		double e3 = e0;
		double v = this.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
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
		double e1 = getPs(e.getElement(0, 0));
		double e2 = getPs(e.getElement(1, 1));
		double e3 = getPs(e.getElement(2, 2));
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double v = this.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
		double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
		double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);
		double g0 = e0 / (2.0 * (1.0 + v));

		double beta;
		if (this.getMaterialValues(FractureMechanicsBasedMaterials.BTH) != null) {
			beta = this.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
		} else {
			beta = 0.02;
		}

		if (Math.abs(g12) < beta * g0) {
			g12 = beta * g0;
			this.setC12(true);
		}
		if (Math.abs(g13) < beta * g0) {
			g13 = beta * g0;
			this.setC13(true);
		}
		if (Math.abs(g23) < beta * g0) {
			g23 = beta * g0;
			this.setC23(true);
		}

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
	 * 
	 * @param e11 e11
	 * @return ps
	 */
	private double getPs(double e11) {
		double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
		double et = ft / e0;
		double ec = fc / e0;
		double eut = et + (2.0 * gf) / (ft * h);
		double euc = ec + fc / e2;
		double x = 0;

		if (e11 > 0.0) {
			if (e11 < ft / e0) {
				x = e0;
			}
			if (e11 >= ft / e0) {
				//x = (ft - e2 * (e11 - ft / e0)) / e11;
				x = (ft * (eut - e11)) / (e11 * (eut - et));
			}
			if (Math.abs(e11) > eut) {
				x = ZERO;
			}
		}

		if (e11 <= 0.0) {
			if (Math.abs(e11) < ec) {
				x = e0;
			}
			if (Math.abs(e11) >= ec) {
				x = ((-e2) * (-e11 - ec * (1.0 - (e0 / (-e2))))) / (-e11);
			}
			if (Math.abs(e11) > euc) {
				x = ZERO;
			}
		}

		if (Math.abs(x) < ZERO) {
			x = ZERO;
		}

		return x;
	}

	/** {@inheritDoc} */
	@Override
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		ArrayList<ConstitutiveModel> constModels = new ArrayList<ConstitutiveModel>();
		constModels.add(new SmearedCrackingConstitutiveModel());
		return constModels;
	}
}
