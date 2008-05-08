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

import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.OnePointConstModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing ConcreteCarreira.
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 26/03/2006, last modified September 2007
 */
public class ConcreteCarreira extends Concrete implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The zero value of this Material.*/
	private static final double ZERO = 0.0001;

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/**
	 * Constructs a Concrete Carreira Material and sets its poisson to 0.2 
	 * and its shear factor to 1.
	 */
	public ConcreteCarreira() {
		this.label = "ConcreteCarreira";
		this.materialValues = new HashMap<String, Double>(6, 1);
		this.setMaterialValues(Material.POISSON, 0.2);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}

	/**
	 * Constructs a Concrete Carreira Material and sets its keys.
	 * @param e0 e0
	 * @param fc fc
	 * @param ec ec
	 * @param ft ft
	 * @param et et
	 * @param ni ni
	 * @param shearfactor shearfactor
	 */
	public ConcreteCarreira(double e0, double fc, double ec, double ft, double et, double ni, double shearfactor) {
		this.label = "ConcreteCarreira";
		this.materialValues = new HashMap<String, Double>(7, 1);
		this.setMaterialValues(Concrete.E0, e0);
		this.setMaterialValues(Concrete.F_C, fc);
		this.setMaterialValues(Concrete.E_C, ec);
		this.setMaterialValues(Concrete.F_T, ft);
		this.setMaterialValues(Concrete.E_T, et);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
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
		pt.setElement(3, 3, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(4, 4, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(5, 5, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, getPt(e.getElement(0, 0)));
		pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 1, getPt(e.getElement(1, 1)));
		pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 2, getPt(e.getElement(2, 2)));
		pt.setElement(3, 3, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(4, 4, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(5, 5, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		return pt;
	}

	/**
	 * 
	 * @param e11 e11
	 * @return pt
	 */
	private double getPt(double e11) {
		double fc = this.getMaterialValues(Concrete.F_C).doubleValue();
		double ec = this.getMaterialValues(Concrete.E_C).doubleValue();
		double e0 = this.getMaterialValues(Concrete.E0).doubleValue();
		double ft = this.getMaterialValues(Concrete.F_T).doubleValue();
		double et = this.getMaterialValues(Concrete.E_T).doubleValue();
		double kc = 1.0 / (1.0 - (fc / (e0 * ec)));
		double kt = 1.0 / (1.0 - (ft / (e0 * et)));

		double x = 0;
		if (e11 > 0) {
			x = (ft * kt / et) * (((-kt * Math.pow((e11 / et), kt)) / Math.pow((kt - 1.0 + Math.pow((e11 / et), kt)), 2.0)) + 1.0 / (kt - 1.0 + Math.pow((e11 / et), kt)));
			if (x == 0) {
				x = ZERO;
			}
		}
		if (e11 <= 0) {
			x = (fc * kc / ec) * (((-kc * Math.pow((-e11 / ec), kc)) / Math.pow((kc - 1.0 + Math.pow((-e11 / ec), kc)), 2.0)) + 1.0 / (kc - 1.0 + Math.pow((-e11 / ec), kc)));
			if (x == 0) {
				x = ZERO;
			}
		}
		return x;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix ps = new IMatrix(6, 6);
		ps.setElement(0, 0, this.getMaterialValues(Concrete.E0).doubleValue());
		ps.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 1, this.getMaterialValues(Concrete.E0).doubleValue());
		ps.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 2, this.getMaterialValues(Concrete.E0).doubleValue());
		ps.setElement(3, 3, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(4, 4, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(5, 5, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		return ps;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		IMatrix ps = new IMatrix(6, 6);
		ps.setElement(0, 0, getPs(e.getElement(0, 0)));
		ps.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 1, getPs(e.getElement(1, 1)));
		ps.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 2, getPs(e.getElement(2, 2)));
		ps.setElement(3, 3, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(4, 4, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(5, 5, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		return ps;
	}

	/**
	 * 
	 * @param e11 e11
	 * @return ps
	 */
	private double getPs(double e11) {
		double fc = this.getMaterialValues(Concrete.F_C).doubleValue();
		double ec = this.getMaterialValues(Concrete.E_C).doubleValue();
		double e0 = this.getMaterialValues(Concrete.E0).doubleValue();
		double ft = this.getMaterialValues(Concrete.F_T).doubleValue();
		double et = this.getMaterialValues(Concrete.E_T).doubleValue();
		double kc = 1.0 / (1.0 - (fc / (e0 * ec)));
		double kt = 1.0 / (1.0 - (ft / (e0 * et)));
		double x = 0;
		if (e11 > 0) {
			x = ((ft * kt * (e11 / et)) / (kt - 1.0 + Math.pow((e11 / et), kt))) / e11;
			if (x == 0) {
				x = ZERO;
			}
		}
		if (e11 == 0) {
			x = e0;
		}
		if (e11 < 0) {
			x = ((fc * kc * (-e11 / ec)) / (kc - 1.0 + Math.pow((-e11 / ec), kc))) / -e11;
			if (x == 0) {
				x = ZERO;
			}
		}
		return x;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload(IMatrix e) {
		return this.getUnload();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload() {
		IMatrix unload = new IMatrix(6, 6);
		unload.setElement(0, 0, this.getMaterialValues(Concrete.E0).doubleValue());
		unload.setElement(1, 1, this.getMaterialValues(Concrete.E0).doubleValue());
		unload.setElement(2, 2, this.getMaterialValues(Concrete.E0).doubleValue());
		unload.setElement(3, 3, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		unload.setElement(4, 4, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		unload.setElement(5, 5, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		unload.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		unload.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		unload.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		unload.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		unload.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		unload.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		return unload;
	}

	/** {@inheritDoc} */
	@Override
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}

	/** {@inheritDoc} */
	@Override
	public ConstitutiveModel getConstitutiveModel() {
		return new OnePointConstModel();
	}
}
