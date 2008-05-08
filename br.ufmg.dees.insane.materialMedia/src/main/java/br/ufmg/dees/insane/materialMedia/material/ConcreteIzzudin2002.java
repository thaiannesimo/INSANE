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
 * A class representing ConcreteIzzudin2002.
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 07/12/2005, last modified September 2007
 */
public class ConcreteIzzudin2002  extends Concrete implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The zero value of this Material.*/
	private static final double ZERO = 0.0001; 

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/**
	 * Constructs a ConcreteIzzudin2002 Material and sets its poisson to 0.2 
	 * and its shear factor to 1.
	 */
	public ConcreteIzzudin2002() {
		this.label = "ConcreteIzzudin2002";
		this.materialValues = new HashMap<String, Double>(4);
		this.setMaterialValues(Material.POISSON, 0.2);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}


	/**
	 * Constructs a ConcreteIzzudin2002 Material and sets its Keys. 
	 * @param fc fc
	 * @param ec0 ec0
	 * @param ni ni
	 * @param shearfactor shearfactor
	 */
	public ConcreteIzzudin2002(double fc, double ec0, double ni, double shearfactor) {
		this.label = "ConcreteIzzudin2002";
		this.materialValues = new HashMap<String, Double>(4);
		this.setMaterialValues(Concrete.F_C, fc);
		this.setMaterialValues(Concrete.E_C0, ec0);
		this.setMaterialValues(Material.POISSON, 0.2);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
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
		pt.setElement(0, 0, 2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 1, 2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 2, 2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		pt.setElement(3, 3, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(4, 4, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(5, 5, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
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
		pt.setElement(3, 3, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(4, 4, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(5, 5, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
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
		if (e11 > 0) {
			x = ZERO;
		}
		if (e11 == 0) {
			x = (2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		}
		if (e11 < 0 & e11 > -this.getMaterialValues(Concrete.E_C0).doubleValue()) {
			x = (2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue())) * (1.0 + (e11 / (this.getMaterialValues(Concrete.E_C0).doubleValue())));
		}
		if (e11 <= -this.getMaterialValues(Concrete.E_C0).doubleValue()) {
			x = ZERO;
		}
		return x;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix ps = new IMatrix(6, 6);
		ps.setElement(0, 0, 2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		ps.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 1, 2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		ps.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 2, 2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		ps.setElement(3, 3, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(4, 4, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(5, 5, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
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
		ps.setElement(3, 3, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(4, 4, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(5, 5, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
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
		if (e11 > 0) {
			x = ZERO;
		}
		if (e11 == 0) {
			x = (2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		}
		if (e11 < 0 & e11 >= -this.getMaterialValues(Concrete.E_C0).doubleValue()) {
			x = ((this.getMaterialValues(Concrete.F_C).doubleValue()) * (((2.0 * (e11)) / (this.getMaterialValues(Concrete.E_C0).doubleValue())) + (Math.pow(e11 / this.getMaterialValues(Concrete.E_C0).doubleValue(), 2.0)))) / e11;
		}
		if (e11 < -this.getMaterialValues(Concrete.E_C0).doubleValue()) {
			x = (this.getMaterialValues(Concrete.F_C).doubleValue()) / -e11;
		}
		return x;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload() {
		IMatrix unload = new IMatrix(6, 6);
		unload.setElement(0, 0, 2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		unload.setElement(1, 1, 2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		unload.setElement(2, 2, 2.0 * (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue()));
		unload.setElement(3, 3, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		unload.setElement(4, 4, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
		unload.setElement(5, 5, (this.getMaterialValues(Concrete.F_C).doubleValue()) / (this.getMaterialValues(Concrete.E_C0).doubleValue() * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue())));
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
