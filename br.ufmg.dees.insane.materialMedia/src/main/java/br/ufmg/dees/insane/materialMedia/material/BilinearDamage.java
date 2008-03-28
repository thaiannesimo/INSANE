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
import java.util.HashMap;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing material BilinearDamage.
 * @author Carvalho, Alda Carolina
 * @since 01/05/2007
 */
public class BilinearDamage implements Concrete, Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The zero value of this Material.*/
	private final double zero = 0.0001; 

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/**
	 * Constructs a BilinearDamage Material.
	 */
	public BilinearDamage() {
		label = "BilinearDamage";
		this.materialValues = new HashMap<String, Double>(7);
	}


	/**
	 * Constructs a BilinearDamage Material and sets its type to "CarreiraIngraffea",
	 * its elasticity modulus to E, its poisson ratio to ni and its beta to beta.
	 * @param e0 e0
	 * @param es es
	 * @param nu nu
	 * @param fc fc
	 * @param ec ec
	 * @param ft ft
	 * @param gf gf
	 * @param b b
	 */
	public BilinearDamage(double e0, double es, double nu, double fc, double ec, double ft, double gf, double b) {
		label = "BilinearDamage";
		this.materialValues = new HashMap<String, Double>(7);
		this.setMaterialValues(Concrete.E0, e0);
		this.setMaterialValues(Concrete.E_S, es);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(Concrete.F_C, fc);
		this.setMaterialValues(Concrete.F_T, ft);
		this.setMaterialValues(Concrete.GF, gf);
		this.setMaterialValues(Concrete.BETA, b);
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
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, this.getMaterialValues(Concrete.E0).doubleValue());
		pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 1, this.getMaterialValues(Concrete.E0).doubleValue());
		pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 2, this.getMaterialValues(Concrete.E0).doubleValue());
		double go = this.getMaterialValues(Concrete.E0).doubleValue() / (2 * (1 + this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(3, 3, go);
		pt.setElement(4, 4, go);
		pt.setElement(5, 5, go);
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		IMatrix pt = new IMatrix(6, 6);
		double eo = this.getMaterialValues(Concrete.E0).doubleValue();
		double e1 = this.getPt(e.getElement(0, 0));
		double e2 = this.getPt(e.getElement(1, 1));
		double e3 = this.getPt(e.getElement(2, 2));
		pt.setElement(0, 0, e1);
		pt.setElement(0, 1, this.getMaterialValues(Material.POISSON) * (e2 / eo));
		pt.setElement(0, 2, this.getMaterialValues(Material.POISSON) * (e3 / eo));

		pt.setElement(1, 0, this.getMaterialValues(Material.POISSON) * (e1 / eo));
		pt.setElement(1, 1, e2);
		pt.setElement(1, 2, this.getMaterialValues(Material.POISSON) * (e3 / eo));

		pt.setElement(2, 0, this.getMaterialValues(Material.POISSON) * (e1 / eo));
		pt.setElement(2, 1, this.getMaterialValues(Material.POISSON) * (e2 / eo));
		pt.setElement(2, 2, e3);

		pt.setElement(3, 3, getG(e1, e2));
		pt.setElement(4, 4, getG(e1, e3));
		pt.setElement(5, 5, getG(e2, e3));
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		return this.getPt();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		IMatrix ps = new IMatrix(6, 6);
		double eo = this.getMaterialValues(Concrete.E0).doubleValue();
		double e1 = this.getPs(e.getElement(0, 0));
		double e2 = this.getPs(e.getElement(1, 1));
		double e3 = this.getPs(e.getElement(2, 2));
		ps.setElement(0, 0, e1);
		ps.setElement(0, 1, this.getMaterialValues(Material.POISSON) * (e2 / eo));
		ps.setElement(0, 2, this.getMaterialValues(Material.POISSON) * (e3 / eo));

		ps.setElement(1, 0, this.getMaterialValues(Material.POISSON) * (e1 / eo));
		ps.setElement(1, 1, e2);
		ps.setElement(1, 2, this.getMaterialValues(Material.POISSON) * (e3 / eo));

		ps.setElement(2, 0, this.getMaterialValues(Material.POISSON) * (e1 / eo));
		ps.setElement(2, 1, this.getMaterialValues(Material.POISSON) * (e2 / eo));
		ps.setElement(2, 2, e3);

		ps.setElement(3, 3, getG(e1, e2));
		ps.setElement(4, 4, getG(e1, e3));
		ps.setElement(5, 5, getG(e2, e3));
		return ps;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload(IMatrix e) {
		return this.getPs(e);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload() {
		return this.getPs();
	}

	/** {@inheritDoc} */
	@Override
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}
	
	/**
	 * @param ei The longitudinal modulus in i direction
	 * @param ej The longitudinal modulus in j direction
	 * @return the Shear modulus in i-j plane
	 */
	private double getG(double ei, double ej) {
		double eo = this.getMaterialValues(Concrete.E0).doubleValue();
		double nu = this.getMaterialValues(Material.POISSON);
		double gij = eo * ei * ej / (eo * ei + eo * ej + 2 * nu * ei * ej);
		double go = this.getMaterialValues(Concrete.E0).doubleValue() / (2 * (1 + this.getMaterialValues(Material.POISSON).doubleValue()));
		double b = this.getMaterialValues(Concrete.BETA);
		if (gij >= b * go) {
			return gij;
		} else {
			return go;
		}
	}

	/**
	 * 
	 * @param e e
	 * @return pt
	 */
	private double getPt(double e) {
		double fc = this.getMaterialValues(Concrete.F_C).doubleValue();
		double es = this.getMaterialValues(Concrete.E_S).doubleValue();
		double e0 = this.getMaterialValues(Concrete.E0).doubleValue();
		double ft = this.getMaterialValues(Concrete.F_T).doubleValue();
		double gf = this.getMaterialValues(Concrete.GF).doubleValue();

		double etan = this.zero;
		if (e > 0.0) {
			double epsilon = ft / e0;
			if (e < epsilon) {
				etan = e0;
			} else {
				etan = -1.0 * Math.pow(ft, 2) / (2 * gf);
			}
		} else {
			double epsilon = fc / e0;
			if (Math.abs(e) < epsilon) {
				etan = e0;
			} else {
				etan = es;
			}
		}
		return etan;
	}

	/**
	 * 
	 * @param e e
	 * @return ps
	 */
	private double getPs(double e) {
		double fc = this.getMaterialValues(Concrete.F_C).doubleValue();
		double es = this.getMaterialValues(Concrete.E_S).doubleValue();
		double e0 = this.getMaterialValues(Concrete.E0).doubleValue();
		double ft = this.getMaterialValues(Concrete.F_T).doubleValue();
		double gf = this.getMaterialValues(Concrete.GF);

		double esec = this.zero;
		if (e > 0) {
			double epsilon = ft / e0;
			if (e < epsilon) {
				esec = e0;
			} else {
				double ecr = epsilon + (2 * gf) / ft;
				if (e < ecr) {
					esec = (ft / (e0 * (ecr - e))) * (ecr - e) / e;
				} else {
					esec = this.zero;
				}
			}
		} else {
			double epsilon = Math.abs(fc / e0);
			if (Math.abs(e) < epsilon) {
				esec = e0;
			} else {
				esec = (fc - Math.abs(es) * (Math.abs(e) - epsilon)) / Math.abs(e);
			}
		}
		return esec;
	}

}
