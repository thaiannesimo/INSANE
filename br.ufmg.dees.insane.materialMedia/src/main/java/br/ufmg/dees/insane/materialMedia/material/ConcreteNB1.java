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
 * A class representing ConcreteNB1.
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 04/05/2005, last modified September 2007
 */
public class ConcreteNB1 extends Concrete implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The zero value of this Material.*/
	private static final double ZERO = 0.0001; 

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/**
	 * Constructs a Concrete NB1 Material and sets its poisson to 0.2
	 * and its shear factor to 1.
	 */
	public ConcreteNB1() {
		this.label = "ConcreteNB1";
		this.materialValues = new HashMap<String, Double>(4, 1);
		this.setMaterialValues(Material.POISSON, 0.2);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}

	/**
	 * Constructs a Concrete NB1 Material and sets its keys.
	 * @param fck fck
	 * @param ni ni
	 * @param shearfactor shearfactor
	 */
	public ConcreteNB1(double fck, double ni, double shearfactor) {
		this.label = "ConcreteNB1";
		this.materialValues = new HashMap<String, Double>(4, 1);
		this.setMaterialValues(Concrete.F_CK, fck);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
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
		pt.setElement(0, 0, 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 1, 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 2, 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		pt.setElement(3, 3, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		pt.setElement(4, 4, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		pt.setElement(5, 5, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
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
		pt.setElement(3, 3, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		pt.setElement(4, 4, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		pt.setElement(5, 5, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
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
		double x = 0;
		if (e11 > 0.0015) {
			x = ZERO;
		}
		if (e11 > (0.9 * 0.7 * 0.3 * Math.pow(this.getMaterialValues(Concrete.F_CK).doubleValue() * this.getMaterialValues(Concrete.F_CK).doubleValue(), 1.0 / 3.0) / (5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()))) & e11 <= 0.0015) {
			x = 0.1 * 0.7 * 0.3 * Math.pow(this.getMaterialValues(Concrete.F_CK).doubleValue() * this.getMaterialValues(Concrete.F_CK).doubleValue(), 1.0 / 3.0) / (0.0015 - (0.9 * 0.7 * 0.3 * Math.pow(this.getMaterialValues(Concrete.F_CK).doubleValue() * this.getMaterialValues(Concrete.F_CK).doubleValue(), 1.0 / 3.0) / (5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()))));
		}
		if (e11 <= 0.9 * 0.7 * 0.3 * Math.pow(this.getMaterialValues(Concrete.F_CK).doubleValue() * this.getMaterialValues(Concrete.F_CK).doubleValue(), 1.0 / 3.0) / (5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue())) & e11 >= 0) {
			x = 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue());
		}
		if (e11 < 0 & e11 >= -0.002) {
			x = 0.85 * (this.getMaterialValues(Concrete.F_CK).doubleValue() / 1.4) * (1000 * (1 - (-e11)));
		}
		if (e11 < -0.002 & e11 >= -0.0035) {
			x = ZERO;
		}
		if (e11 < -0.0035) {
			x = ZERO;
		}
		return x;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix ps = new IMatrix(6, 6);
		ps.setElement(0, 0, 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		ps.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 1, 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		ps.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 2, 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		ps.setElement(3, 3, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		ps.setElement(4, 4, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		ps.setElement(5, 5, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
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
		ps.setElement(3, 3, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		ps.setElement(4, 4, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		ps.setElement(5, 5, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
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
		double x = 0;
		if (e11 > 0.0015) {
			x = ZERO;
		}
		if (e11 > 0.9 * 0.7 * 0.3 * Math.pow(this.getMaterialValues(Concrete.F_CK).doubleValue() * this.getMaterialValues(Concrete.F_CK).doubleValue(), 1.0 / 3.0) / (5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue())) & e11 <= 0.0015) {
			x = ((0.7 * 0.3 * Math.pow(this.getMaterialValues(Concrete.F_CK).doubleValue() * this.getMaterialValues(Concrete.F_CK).doubleValue(), 1.0 / 3.0)) / (0.0015 - (0.9 * 0.7 * 0.3 * Math.pow(this.getMaterialValues(Concrete.F_CK).doubleValue() * this.getMaterialValues(Concrete.F_CK).doubleValue(), 1.0 / 3.0) / (5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()))))) * (0.1 * e11 + 0.00135 - (0.9 * 0.7 * 0.3 * Math.pow(this.getMaterialValues(Concrete.F_CK).doubleValue() * this.getMaterialValues(Concrete.F_CK).doubleValue(), 1.0 / 3.0) / (5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue())))) / e11;
		}
		if (e11 <= 0.9 * 0.7 * 0.3 * Math.pow(this.getMaterialValues(Concrete.F_CK).doubleValue() * this.getMaterialValues(Concrete.F_CK).doubleValue(), 1.0 / 3.0) / (5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue())) & e11 >= 0) {
			x = 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue());
		}
		if (e11 < 0 & e11 >= -0.002) {
			x = (0.85 * (this.getMaterialValues(Concrete.F_CK).doubleValue() / 1.4) * (1.0 - ((1.0 - (-e11 / 0.002)) * (1.0 - (-e11 / 0.002))))) / -e11;
		}
		if (e11 < -0.002 & e11 >= -0.0035) {
			x = (0.85 * (this.getMaterialValues(Concrete.F_CK).doubleValue() / 1.4)) / -e11;
		}
		if (e11 < -0.0035) {
			x = ZERO;
		}
		return x;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload() {
		IMatrix unload = new IMatrix(6, 6);
		unload.setElement(0, 0, 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		unload.setElement(1, 1, 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		unload.setElement(2, 2, 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		unload.setElement(3, 3, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		unload.setElement(4, 4, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
		unload.setElement(5, 5, 0.4 * 0.85 * 5600.0 * Math.sqrt(this.getMaterialValues(Concrete.F_CK).doubleValue()));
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
	public IMatrix getUnload(IMatrix e) {
		return this.getUnload();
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
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}

	/** {@inheritDoc} */
	@Override
	public ConstitutiveModel getConstitutiveModel() {
		return new OnePointConstModel();
	}
}
