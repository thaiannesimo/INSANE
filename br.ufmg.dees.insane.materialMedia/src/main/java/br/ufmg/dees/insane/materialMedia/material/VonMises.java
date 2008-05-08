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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.VonMisesConstModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing Material's Von Mises.
 * @author Jamile Fuina, Flavio Fonseca
 * @since 04/10/2005, last modified September 2007
 */
public class VonMises extends Material implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/* The keys for the Map. */
	/** The isotropic hardening modulus of this Material.*/
	public static final String HARDENING_MODULUS = "HARDENING_MODULUS";

	/**
	 * Constructs a Von Mises Material and sets its type to "VonMises".
	 */
	public VonMises() {
		label = "VonMises";
		this.materialValues = new HashMap<String, Double>(4);
	}

	/**
	 * Constructs a Von Mises Material and sets its type to "VonMises",
	 * its elasticity modulus to elast, its poisson ratio to ni, 
	 * its yielding stress to fy and its hardening modulus to hardening.
	 * @param elast elast
	 * @param hardening hardening
	 * @param ni ni
	 * @param fy fy
	 */
	public VonMises(double elast, double hardening, double ni, double fy) {
		label = "VonMises";
		this.materialValues = new HashMap<String, Double>(4);
		this.setMaterialValues(VonMises.ELASTICITY, elast);
		this.setMaterialValues(VonMises.HARDENING_MODULUS, hardening);
		this.setMaterialValues(VonMises.POISSON, ni);
		this.setMaterialValues(VonMises.YIELDING, fy);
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

	/** 
	 * Returns the shear modulus of this Material.
	 * @return The shear modulus.
	 */
	protected double getShearModulus() {
		double shearModulus = this.getMaterialValues(VonMises.ELASTICITY).doubleValue() / (2.0 * (1.0 + this.getMaterialValues(VonMises.POISSON).doubleValue()));
		return shearModulus;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, this.getMaterialValues(VonMises.ELASTICITY).doubleValue());
		pt.setElement(0, 1, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(0, 2, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(1, 0, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(1, 1, this.getMaterialValues(VonMises.ELASTICITY).doubleValue());
		pt.setElement(1, 2, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(2, 0, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(2, 1, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(2, 2, this.getMaterialValues(VonMises.ELASTICITY).doubleValue());
		pt.setElement(3, 3, this.getShearModulus());
		pt.setElement(4, 4, this.getShearModulus());
		pt.setElement(5, 5, this.getShearModulus());
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, getPt11(e.getElement(0, 0)));
		pt.setElement(0, 1, getPt12(e.getElement(0, 1)));
		pt.setElement(0, 2, getPt13(e.getElement(0, 2)));
		pt.setElement(1, 0, getPt21(e.getElement(1, 0)));
		pt.setElement(1, 1, getPt22(e.getElement(1, 1)));
		pt.setElement(1, 2, getPt23(e.getElement(1, 2)));
		pt.setElement(2, 0, getPt31(e.getElement(2, 0)));
		pt.setElement(2, 1, getPt32(e.getElement(2, 1)));
		pt.setElement(2, 2, getPt33(e.getElement(2, 2)));
		pt.setElement(3, 3, getPt44(e.getElement(0, 1)));
		pt.setElement(4, 4, getPt55(e.getElement(0, 2)));
		pt.setElement(5, 5, getPt66(e.getElement(1, 2)));
		return pt;
	}

	/**
	 * 
	 * @param e11 e11
	 * @return pt11
	 */
	private double getPt11(double e11) {
		double x = 0;
		if (e11 > this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue();
		}
		if (e11 >= -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue() & e11 <= this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.ELASTICITY).doubleValue();
		}
		if (e11 < -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue();
		}
		return x;
	}

	/**
	 * 
	 * @param e12 e12
	 * @return pt12
	 */
	private double getPt12(double e12) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e13 e13
	 * @return pt13
	 */
	private double getPt13(double e13) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e21 e21
	 * @return pt21
	 */
	private double getPt21(double e21) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e22 e22
	 * @return pt22
	 */
	private double getPt22(double e22) {
		double x = 0;
		if (e22 > this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue();
		}
		if (e22 >= -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue() & e22 <= this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.ELASTICITY).doubleValue();
		}
		if (e22 < -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue();
		}
		return x;
	}

	/**
	 * 
	 * @param e23 e23
	 * @return pt23
	 */
	private double getPt23(double e23) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e31 e31
	 * @return pt31
	 */
	private double getPt31(double e31) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e32 e32
	 * @return pt32
	 */
	private double getPt32(double e32) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e33 e33
	 * @return pt33
	 */
	private double getPt33(double e33) {
		double x = 0;
		if (e33 > this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue();
		}
		if (e33 >= -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue() & e33 <= this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.ELASTICITY).doubleValue();
		}
		if (e33 < -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue();
		}
		return x;
	}

	/**
	 * 
	 * @param e44 e44
	 * @return pt44
	 */
	private double getPt44(double e44) {
		return this.getShearModulus();
	}

	/**
	 * 
	 * @param e55 e55
	 * @return pt55
	 */
	private double getPt55(double e55) {
		return this.getShearModulus();
	}

	/**
	 * 
	 * @param e66 e66
	 * @return pt66
	 */
	private double getPt66(double e66) {
		return this.getShearModulus();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, this.getMaterialValues(VonMises.ELASTICITY).doubleValue());
		pt.setElement(0, 1, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(0, 2, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(1, 0, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(1, 1, this.getMaterialValues(VonMises.ELASTICITY).doubleValue());
		pt.setElement(1, 2, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(2, 0, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(2, 1, this.getMaterialValues(VonMises.POISSON).doubleValue());
		pt.setElement(2, 2, this.getMaterialValues(VonMises.ELASTICITY).doubleValue());
		pt.setElement(3, 3, this.getShearModulus());
		pt.setElement(4, 4, this.getShearModulus());
		pt.setElement(5, 5, this.getShearModulus());
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, getPs11(e.getElement(0, 0)));
		pt.setElement(0, 1, getPs12(e.getElement(0, 1)));
		pt.setElement(0, 2, getPs13(e.getElement(0, 2)));
		pt.setElement(1, 0, getPs21(e.getElement(1, 0)));
		pt.setElement(1, 1, getPs22(e.getElement(1, 1)));
		pt.setElement(1, 2, getPs23(e.getElement(1, 2)));
		pt.setElement(2, 0, getPs31(e.getElement(2, 0)));
		pt.setElement(2, 1, getPs32(e.getElement(2, 1)));
		pt.setElement(2, 2, getPs33(e.getElement(2, 2)));
		pt.setElement(3, 3, getPt44(e.getElement(0, 1)));
		pt.setElement(4, 4, getPt55(e.getElement(0, 2)));
		pt.setElement(5, 5, getPt66(e.getElement(1, 2)));
		return pt;
	}

	/**
	 * 
	 * @param e11 e11
	 * @return ps11
	 */
	private double getPs11(double e11) {
		double x = 0;
		if (e11 > this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = (this.getMaterialValues(VonMises.YIELDING).doubleValue() + (this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue() * (e11 - (this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue())))) / e11;
		}
		if (e11 >= -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue() & e11 <= this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.ELASTICITY).doubleValue();
		}
		if (e11 < -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = (this.getMaterialValues(VonMises.YIELDING).doubleValue() + (this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue() * (-e11 - (this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue())))) / -e11;
		}
		return x;
	}

	/**
	 * 
	 * @param e12 e12
	 * @return ps12
	 */
	private double getPs12(double e12) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e13 e13
	 * @return ps13
	 */
	private double getPs13(double e13) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e21 e21
	 * @return ps21
	 */
	private double getPs21(double e21) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e22 e22
	 * @return ps22
	 */
	private double getPs22(double e22) {
		double x = 0;
		if (e22 > this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = (this.getMaterialValues(VonMises.YIELDING).doubleValue() + (this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue() * (e22 - (this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue())))) / e22;
		}
		if (e22 >= -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue() & e22 <= this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.ELASTICITY).doubleValue();
		}
		if (e22 < -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = (this.getMaterialValues(VonMises.YIELDING).doubleValue() + (this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue() * (e22 - (this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue())))) / e22;
		}
		return x;
	}

	/**
	 * 
	 * @param e23 e23
	 * @return ps23
	 */
	private double getPs23(double e23) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e31 e31
	 * @return ps31
	 */
	private double getPs31(double e31) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e32 e32
	 * @return ps32
	 */
	private double getPs32(double e32) {
		return this.getMaterialValues(VonMises.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e33 e33
	 * @return ps33
	 */
	private double getPs33(double e33) {
		double x = 0;
		if (e33 > this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = (this.getMaterialValues(VonMises.YIELDING).doubleValue() + (this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue() * (e33 - (this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue())))) / e33;
		}
		if (e33 >= -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue() & e33 <= this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = this.getMaterialValues(VonMises.ELASTICITY).doubleValue();
		}
		if (e33 < -this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue()) {
			x = (this.getMaterialValues(VonMises.YIELDING).doubleValue() + (this.getMaterialValues(VonMises.HARDENING_MODULUS).doubleValue() * (e33 - (this.getMaterialValues(VonMises.YIELDING).doubleValue() / this.getMaterialValues(VonMises.ELASTICITY).doubleValue())))) / e33;
		}
		return x;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload() {
		IMatrix unload = new IMatrix(6, 6);
		unload.setElement(0, 0, this.getMaterialValues(VonMises.ELASTICITY).doubleValue());
		unload.setElement(1, 1, this.getMaterialValues(VonMises.ELASTICITY).doubleValue());
		unload.setElement(2, 2, this.getMaterialValues(VonMises.ELASTICITY).doubleValue());
		unload.setElement(3, 3, this.getShearModulus());
		unload.setElement(4, 4, this.getShearModulus());
		unload.setElement(5, 5, this.getShearModulus());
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
	public boolean isCombinable(AnalysisModel a) {
		if (a instanceof PlaneStress 
				|| a instanceof PlaneStrain
				|| a instanceof Axisymmetric
				|| a instanceof Line_1D
				|| a instanceof Line_2D
				|| a instanceof Line_3D
				|| a instanceof Solid) {
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public ConstitutiveModel getConstitutiveModel() {
		return new VonMisesConstModel();
	}

}
