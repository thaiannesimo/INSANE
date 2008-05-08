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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing LinearElasticOrthotropic.
 * @author Marcos Fonseca, Flavio Fonseca, Ramon P Silva
 * @since 04/05/2005, last modified September 2007
 */
public class LinearElasticOrthotropic extends Material implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/**
	 * Constructs a Linear Elastic Orthotropic Material and sets its type to 
	 * "LinearElasticOrthotropic" and its shear factor to 1.
	 */
	public LinearElasticOrthotropic() {
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(4);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}


	/**
	 * Constructs a Linear Elastic Orthotropic Material and sets its type to 
	 * "Linear Elastic Orthotropic", its elasticity {11, 22, 33} modulus to 
	 * E_{1, 2, 3}, its poisson ratio {12, 13, 23} to nu_{12, 13, 23},
	 * its shear modulus {12, 13, 23} to G_{12, 13, 23} and its SHEAR_FACTOR to 1.
	 * @param e1 e1
	 * @param e2 e2
	 * @param e3 e3
	 * @param nu12 nu12
	 * @param nu13 nu13
	 * @param nu23 nu23
	 * @param g12 g12
	 * @param g13 g13
	 * @param g23 g23
	 */
	public LinearElasticOrthotropic(double e1, double e2, double e3, double nu12, double nu13, double nu23, double g12, double g13, double g23) {
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(9);
		this.setMaterialValues(Material.ELASTICITY, e1);
		this.setMaterialValues(Material.ELASTICITY22, e2);
		this.setMaterialValues(Material.ELASTICITY33, e3);
		this.setMaterialValues(Material.POISSON12, nu12);
		this.setMaterialValues(Material.POISSON13, nu13);
		this.setMaterialValues(Material.POISSON23, nu23);
		this.setMaterialValues(Material.SHEAR_MODULUS, g12);
		this.setMaterialValues(Material.SHEAR_MODULUS13, g13);
		this.setMaterialValues(Material.SHEAR_MODULUS23, g23);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}


	/**
	 * Constructs a Linear Elastic Orthotropic Material and sets its type to 
	 * "Linear Elastic Orthotropic", its elasticity {11, 22, 33} modulus to 
	 * E_{1, 2, 3}, its poisson ratio {12, 13, 23} to nu_{12, 13, 23},
	 * its shear modulus {12, 13, 23} to G_{12, 13, 23}, its THERMAL_COEFF
	 * and its SHEAR_FACTOR to 1.
	 * @param e1 e1
	 * @param e2 e2
	 * @param e3 e3
	 * @param nu12 nu12
	 * @param nu13 nu13
	 * @param nu23 nu23
	 * @param g12 g12
	 * @param g13 g13
	 * @param g23 g23
	 * @param thermalcoeff thermalcoeff
	 */
	public LinearElasticOrthotropic(double e1, double e2, double e3, double nu12, double nu13, double nu23, double g12, double g13, double g23, double thermalcoeff) {
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(10);
		this.setMaterialValues(Material.ELASTICITY, e1);
		this.setMaterialValues(Material.ELASTICITY22, e2);
		this.setMaterialValues(Material.ELASTICITY33, e3);
		this.setMaterialValues(Material.POISSON12, nu12);
		this.setMaterialValues(Material.POISSON13, nu13);
		this.setMaterialValues(Material.POISSON23, nu23);
		this.setMaterialValues(Material.SHEAR_MODULUS, g12);
		this.setMaterialValues(Material.SHEAR_MODULUS13, g13);
		this.setMaterialValues(Material.SHEAR_MODULUS23, g23);
		this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}

	/**
	 * Constructs a Linear Elastic Orthotropic Material and sets its type to 
	 * "Linear Elastic Orthotropic", its elasticity {11, 22, 33} modulus to 
	 * E_{1, 2, 3}, its poisson ratio {12, 13, 23} to nu_{12, 13, 23},
	 * its shear modulus {12, 13, 23} to G_{12, 13, 23}, its THERMAL_COEFF,
	 * and its SHEAR_FACTOR.
	 * @param e1 e1
	 * @param e2 e2
	 * @param e3 e3
	 * @param nu12 nu12
	 * @param nu13 nu13
	 * @param nu23 nu23
	 * @param g12 g12
	 * @param g13 g13
	 * @param g23 g23
	 * @param thermalcoeff thermalcoeff
	 * @param shearfactor shearfactor
	 */
	public LinearElasticOrthotropic(double e1, double e2, double e3, double nu12, double nu13, double nu23, double g12, double g13, double g23, double thermalcoeff, double shearfactor) {
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(11);
		this.setMaterialValues(Material.ELASTICITY, e1);
		this.setMaterialValues(Material.ELASTICITY22, e2);
		this.setMaterialValues(Material.ELASTICITY33, e3);
		this.setMaterialValues(Material.POISSON12, nu12);
		this.setMaterialValues(Material.POISSON13, nu13);
		this.setMaterialValues(Material.POISSON23, nu23);
		this.setMaterialValues(Material.SHEAR_MODULUS, g12);
		this.setMaterialValues(Material.SHEAR_MODULUS13, g13);
		this.setMaterialValues(Material.SHEAR_MODULUS23, g23);
		this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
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
		double ex = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double ey = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double ez = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double vxy = this.getMaterialValues(Material.POISSON12).doubleValue();
		double vxz = this.getMaterialValues(Material.POISSON13).doubleValue();
		double vyz = this.getMaterialValues(Material.POISSON23).doubleValue();
		double vyx = ex / ey * vxy;
		double vzx = ex / ez * vxz;
		double vzy = ey / ez * vyz;
		double gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();

		pt.setElement(0, 0, ex);
		pt.setElement(0, 1, vxy);
		pt.setElement(0, 2, vxz);
		pt.setElement(1, 0, vyx);
		pt.setElement(1, 1, ey);
		pt.setElement(1, 2, vyz);
		pt.setElement(2, 0, vzx);
		pt.setElement(2, 1, vzy);
		pt.setElement(2, 2, ez);
		pt.setElement(3, 3, gxy);
		pt.setElement(4, 4, gxz);
		pt.setElement(5, 5, gyz);
		pt.setElement(3, 4, sf);
		pt.setElement(3, 5, sf);
		pt.setElement(4, 3, sf);
		pt.setElement(4, 5, sf);
		pt.setElement(5, 3, sf);
		pt.setElement(5, 4, sf);
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		IMatrix pt = new IMatrix(6, 6);
		double ex = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double ey = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double ez = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double vxy = this.getMaterialValues(Material.POISSON12).doubleValue();
		double vxz = this.getMaterialValues(Material.POISSON13).doubleValue();
		double vyz = this.getMaterialValues(Material.POISSON23).doubleValue();
		double vyx = ex / ey * vxy;
		double vzx = ex / ez * vxz;
		double vzy = ey / ez * vyz;
		double gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();

		pt.setElement(0, 0, ex);
		pt.setElement(0, 1, vxy);
		pt.setElement(0, 2, vxz);
		pt.setElement(1, 0, vyx);
		pt.setElement(1, 1, ey);
		pt.setElement(1, 2, vyz);
		pt.setElement(2, 0, vzx);
		pt.setElement(2, 1, vzy);
		pt.setElement(2, 2, ez);
		pt.setElement(3, 3, gxy);
		pt.setElement(4, 4, gxz);
		pt.setElement(5, 5, gyz);
		pt.setElement(3, 4, sf);
		pt.setElement(3, 5, sf);
		pt.setElement(4, 3, sf);
		pt.setElement(4, 5, sf);
		pt.setElement(5, 3, sf);
		pt.setElement(5, 4, sf);
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix pt = new IMatrix(6, 6);
		double ex = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double ey = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double ez = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double vxy = this.getMaterialValues(Material.POISSON12).doubleValue();
		double vxz = this.getMaterialValues(Material.POISSON13).doubleValue();
		double vyz = this.getMaterialValues(Material.POISSON23).doubleValue();
		double vyx = ex / ey * vxy;
		double vzx = ex / ez * vxz;
		double vzy = ey / ez * vyz;
		double gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();

		pt.setElement(0, 0, ex);
		pt.setElement(0, 1, vxy);
		pt.setElement(0, 2, vxz);
		pt.setElement(1, 0, vyx);
		pt.setElement(1, 1, ey);
		pt.setElement(1, 2, vyz);
		pt.setElement(2, 0, vzx);
		pt.setElement(2, 1, vzy);
		pt.setElement(2, 2, ez);
		pt.setElement(3, 3, gxy);
		pt.setElement(4, 4, gxz);
		pt.setElement(5, 5, gyz);
		pt.setElement(3, 4, sf);
		pt.setElement(3, 5, sf);
		pt.setElement(4, 3, sf);
		pt.setElement(4, 5, sf);
		pt.setElement(5, 3, sf);
		pt.setElement(5, 4, sf);
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		IMatrix pt = new IMatrix(6, 6);
		double ex = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double ey = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double ez = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double vxy = this.getMaterialValues(Material.POISSON12).doubleValue();
		double vxz = this.getMaterialValues(Material.POISSON13).doubleValue();
		double vyz = this.getMaterialValues(Material.POISSON23).doubleValue();
		double vyx = ex / ey * vxy;
		double vzx = ex / ez * vxz;
		double vzy = ey / ez * vyz;
		double gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();

		pt.setElement(0, 0, ex);
		pt.setElement(0, 1, vxy);
		pt.setElement(0, 2, vxz);
		pt.setElement(1, 0, vyx);
		pt.setElement(1, 1, ey);
		pt.setElement(1, 2, vyz);
		pt.setElement(2, 0, vzx);
		pt.setElement(2, 1, vzy);
		pt.setElement(2, 2, ez);
		pt.setElement(3, 3, gxy);
		pt.setElement(4, 4, gxz);
		pt.setElement(5, 5, gyz);
		pt.setElement(3, 4, sf);
		pt.setElement(3, 5, sf);
		pt.setElement(4, 3, sf);
		pt.setElement(4, 5, sf);
		pt.setElement(5, 3, sf);
		pt.setElement(5, 4, sf);
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload() {
		IMatrix unload = new IMatrix(6, 6);

		double ex = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double ey = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double ez = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();

		unload.setElement(0, 0, ex);
		unload.setElement(1, 1, ey);
		unload.setElement(2, 2, ez);
		unload.setElement(3, 3, gxy);
		unload.setElement(4, 4, gxz);
		unload.setElement(5, 5, gyz);
		unload.setElement(3, 4, sf);
		unload.setElement(3, 5, sf);
		unload.setElement(4, 3, sf);
		unload.setElement(4, 5, sf);
		unload.setElement(5, 3, sf);
		unload.setElement(5, 4, sf);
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
		return materialValues;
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
		return new LinearElasticConstModel();
	}

}
