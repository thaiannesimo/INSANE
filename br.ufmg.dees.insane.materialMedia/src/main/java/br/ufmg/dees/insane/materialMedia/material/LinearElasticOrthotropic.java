/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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

import br.ufmg.dees.insane.util.IMatrix;

/** 
 * A class representing LinearElasticOrthotropic
 * @author Marcos Fonseca, Flavio Fonseca, Ramon P Silva
 * @since 04/05/2005, last modified September 2007
 */
public class LinearElasticOrthotropic implements Material, Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	protected String label;

	/** The values of this Material. */
	protected HashMap<String, Double> materialValues;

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
	 */
	public LinearElasticOrthotropic(double E1, double E2, double E3, double nu12, double nu13, double nu23, double G12, double G13, double G23) {
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(9);
		this.setMaterialValues(Material.ELASTICITY, E1);
		this.setMaterialValues(Material.ELASTICITY22, E2);
		this.setMaterialValues(Material.ELASTICITY33, E3);
		this.setMaterialValues(Material.POISSON12, nu12);
		this.setMaterialValues(Material.POISSON13, nu13);
		this.setMaterialValues(Material.POISSON23, nu23);
		this.setMaterialValues(Material.SHEAR_MODULUS, G12);
		this.setMaterialValues(Material.SHEAR_MODULUS13, G13);
		this.setMaterialValues(Material.SHEAR_MODULUS23, G23);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}

	/**
	 * Constructs a Linear Elastic Orthotropic Material and sets its type to 
	 * "Linear Elastic Orthotropic", its elasticity {11, 22, 33} modulus to 
	 * E_{1, 2, 3}, its poisson ratio {12, 13, 23} to nu_{12, 13, 23},
	 * its shear modulus {12, 13, 23} to G_{12, 13, 23}, its THERMAL_COEFF
	 * and its SHEAR_FACTOR to 1.
	 */
	public LinearElasticOrthotropic(double E1, double E2, double E3, double nu12, double nu13, double nu23, double G12, double G13, double G23, double thermalcoeff) {
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(10);
		this.setMaterialValues(Material.ELASTICITY, E1);
		this.setMaterialValues(Material.ELASTICITY22, E2);
		this.setMaterialValues(Material.ELASTICITY33, E3);
		this.setMaterialValues(Material.POISSON12, nu12);
		this.setMaterialValues(Material.POISSON13, nu13);
		this.setMaterialValues(Material.POISSON23, nu23);
		this.setMaterialValues(Material.SHEAR_MODULUS, G12);
		this.setMaterialValues(Material.SHEAR_MODULUS13, G13);
		this.setMaterialValues(Material.SHEAR_MODULUS23, G23);
		this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}

	/**
	 * Constructs a Linear Elastic Orthotropic Material and sets its type to 
	 * "Linear Elastic Orthotropic", its elasticity {11, 22, 33} modulus to 
	 * E_{1, 2, 3}, its poisson ratio {12, 13, 23} to nu_{12, 13, 23},
	 * its shear modulus {12, 13, 23} to G_{12, 13, 23}, its THERMAL_COEFF,
	 * and its SHEAR_FACTOR.
	 */
	public LinearElasticOrthotropic(double E1, double E2, double E3, double nu12, double nu13, double nu23, double G12, double G13, double G23, double thermalcoeff, double shearfactor) {
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(11);
		this.setMaterialValues(Material.ELASTICITY, E1);
		this.setMaterialValues(Material.ELASTICITY22, E2);
		this.setMaterialValues(Material.ELASTICITY33, E3);
		this.setMaterialValues(Material.POISSON12, nu12);
		this.setMaterialValues(Material.POISSON13, nu13);
		this.setMaterialValues(Material.POISSON23, nu23);
		this.setMaterialValues(Material.SHEAR_MODULUS, G12);
		this.setMaterialValues(Material.SHEAR_MODULUS13, G13);
		this.setMaterialValues(Material.SHEAR_MODULUS23, G23);
		this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues(java.lang.String)
	 */
	public Double getMaterialValues(String key) {
		return materialValues.get(key);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#materialValuesContainsKey(java.lang.String)
	 */
	public boolean materialValuesContainsKey(String key) {
		return materialValues.containsKey(key);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setMaterialValues(java.lang.String, double)
	 */
	public void setMaterialValues(String key, double d) {
		Double od = new Double(d);
		materialValues.put(key, od);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt()
	 */
	public IMatrix getPt() {
		IMatrix Pt = new IMatrix(6,6);
		double Ex  = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double Ey  = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double Ez  = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double vxy = this.getMaterialValues(Material.POISSON12).doubleValue();
		double vxz = this.getMaterialValues(Material.POISSON13).doubleValue();
		double vyz = this.getMaterialValues(Material.POISSON23).doubleValue();
		double vyx = Ex/Ey*vxy;
		double vzx = Ex/Ez*vxz;
		double vzy = Ey/Ez*vyz;
		double Gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double Gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double Gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf  = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();
		
		//double Gxy = (Ex*Ey) / (Ex*(1.0 + vxy) + Ey*(1.0 + vyx));
		//double Gxz = (Ex*Ez) / (Ex*(1.0 + vxz) + Ez*(1.0 + vzx));
		//double Gyz = (Ey*Ez) / (Ey*(1.0 + vyz) + Ez*(1.0 + vzy));
		
		Pt.setElement(0,0, Ex);
		Pt.setElement(0,1, vxy);
		Pt.setElement(0,2, vxz);
		Pt.setElement(1,0, vyx);
		Pt.setElement(1,1, Ey);
		Pt.setElement(1,2, vyz);
		Pt.setElement(2,0, vzx);
		Pt.setElement(2,1, vzy);
		Pt.setElement(2,2, Ez);
		Pt.setElement(3,3, Gxy);
		Pt.setElement(4,4, Gxz);
		Pt.setElement(5,5, Gyz);
		Pt.setElement(3,4, sf);
		Pt.setElement(3,5, sf);
		Pt.setElement(4,3, sf);
		Pt.setElement(4,5, sf);
		Pt.setElement(5,3, sf);
		Pt.setElement(5,4, sf);
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPt(IMatrix e) {
		IMatrix Pt = new IMatrix(6,6);
		double Ex  = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double Ey  = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double Ez  = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double vxy = this.getMaterialValues(Material.POISSON12).doubleValue();
		double vxz = this.getMaterialValues(Material.POISSON13).doubleValue();
		double vyz = this.getMaterialValues(Material.POISSON23).doubleValue();
		double vyx = Ex/Ey*vxy;
		double vzx = Ex/Ez*vxz;
		double vzy = Ey/Ez*vyz;
		double Gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double Gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double Gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf  = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();
		
		//double Gxy = (Ex*Ey) / (Ex*(1.0 + vxy) + Ey*(1.0 + vyx));
		//double Gxz = (Ex*Ez) / (Ex*(1.0 + vxz) + Ez*(1.0 + vzx));
		//double Gyz = (Ey*Ez) / (Ey*(1.0 + vyz) + Ez*(1.0 + vzy));
		
		Pt.setElement(0,0, Ex);
		Pt.setElement(0,1, vxy);
		Pt.setElement(0,2, vxz);
		Pt.setElement(1,0, vyx);
		Pt.setElement(1,1, Ey);
		Pt.setElement(1,2, vyz);
		Pt.setElement(2,0, vzx);
		Pt.setElement(2,1, vzy);
		Pt.setElement(2,2, Ez);
		Pt.setElement(3,3, Gxy);
		Pt.setElement(4,4, Gxz);
		Pt.setElement(5,5, Gyz);
		Pt.setElement(3,4, sf);
		Pt.setElement(3,5, sf);
		Pt.setElement(4,3, sf);
		Pt.setElement(4,5, sf);
		Pt.setElement(5,3, sf);
		Pt.setElement(5,4, sf);
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
	 */
	public IMatrix getPs() {
		IMatrix Pt = new IMatrix(6,6);
		double Ex  = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double Ey  = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double Ez  = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double vxy = this.getMaterialValues(Material.POISSON12).doubleValue();
		double vxz = this.getMaterialValues(Material.POISSON13).doubleValue();
		double vyz = this.getMaterialValues(Material.POISSON23).doubleValue();
		double vyx = Ex/Ey*vxy;
		double vzx = Ex/Ez*vxz;
		double vzy = Ey/Ez*vyz;
		double Gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double Gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double Gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf  = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();
		
		//double Gxy = (Ex*Ey) / (Ex*(1.0 + vxy) + Ey*(1.0 + vyx));
		//double Gxz = (Ex*Ez) / (Ex*(1.0 + vxz) + Ez*(1.0 + vzx));
		//double Gyz = (Ey*Ez) / (Ey*(1.0 + vyz) + Ez*(1.0 + vzy));
		
		Pt.setElement(0,0, Ex);
		Pt.setElement(0,1, vxy);
		Pt.setElement(0,2, vxz);
		Pt.setElement(1,0, vyx);
		Pt.setElement(1,1, Ey);
		Pt.setElement(1,2, vyz);
		Pt.setElement(2,0, vzx);
		Pt.setElement(2,1, vzy);
		Pt.setElement(2,2, Ez);
		Pt.setElement(3,3, Gxy);
		Pt.setElement(4,4, Gxz);
		Pt.setElement(5,5, Gyz);
		Pt.setElement(3,4, sf);
		Pt.setElement(3,5, sf);
		Pt.setElement(4,3, sf);
		Pt.setElement(4,5, sf);
		Pt.setElement(5,3, sf);
		Pt.setElement(5,4, sf);
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPs(IMatrix e) {
		IMatrix Pt = new IMatrix(6,6);
		double Ex  = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double Ey  = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double Ez  = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double vxy = this.getMaterialValues(Material.POISSON12).doubleValue();
		double vxz = this.getMaterialValues(Material.POISSON13).doubleValue();
		double vyz = this.getMaterialValues(Material.POISSON23).doubleValue();
		double vyx = Ex/Ey*vxy;
		double vzx = Ex/Ez*vxz;
		double vzy = Ey/Ez*vyz;
		double Gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double Gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double Gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf  = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();
		
		//double Gxy = (Ex*Ey) / (Ex*(1.0 + vxy) + Ey*(1.0 + vyx));
		//double Gxz = (Ex*Ez) / (Ex*(1.0 + vxz) + Ez*(1.0 + vzx));
		//double Gyz = (Ey*Ez) / (Ey*(1.0 + vyz) + Ez*(1.0 + vzy));
		
		Pt.setElement(0,0, Ex);
		Pt.setElement(0,1, vxy);
		Pt.setElement(0,2, vxz);
		Pt.setElement(1,0, vyx);
		Pt.setElement(1,1, Ey);
		Pt.setElement(1,2, vyz);
		Pt.setElement(2,0, vzx);
		Pt.setElement(2,1, vzy);
		Pt.setElement(2,2, Ez);
		Pt.setElement(3,3, Gxy);
		Pt.setElement(4,4, Gxz);
		Pt.setElement(5,5, Gyz);
		Pt.setElement(3,4, sf);
		Pt.setElement(3,5, sf);
		Pt.setElement(4,3, sf);
		Pt.setElement(4,5, sf);
		Pt.setElement(5,3, sf);
		Pt.setElement(5,4, sf);
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
	 */
	public IMatrix getUnload() {
		IMatrix Unload = new IMatrix(6,6);

		double Ex  = this.getMaterialValues(Material.ELASTICITY).doubleValue();
		double Ey  = this.getMaterialValues(Material.ELASTICITY22).doubleValue();
		double Ez  = this.getMaterialValues(Material.ELASTICITY33).doubleValue();
		double Gxy = this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
		double Gxz = this.getMaterialValues(Material.SHEAR_MODULUS13).doubleValue();
		double Gyz = this.getMaterialValues(Material.SHEAR_MODULUS23).doubleValue();
		double sf  = this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue();
		
		Unload.setElement(0,0, Ex);
		Unload.setElement(1,1, Ey);
		Unload.setElement(2,2, Ez);
		Unload.setElement(3,3, Gxy);
		Unload.setElement(4,4, Gxz);
		Unload.setElement(5,5, Gyz);
		Unload.setElement(3,4, sf);
		Unload.setElement(3,5, sf);
		Unload.setElement(4,3, sf);
		Unload.setElement(4,5, sf);
		Unload.setElement(5,3, sf);
		Unload.setElement(5,4, sf);
		return Unload;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getUnload(IMatrix e) {
		return this.getUnload();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getLabel()
	 */
	public String getLabel() {
		return label;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setLabel(java.lang.String)
	 */
	public void setLabel(String m) {
		this.label = m;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues()
	 */
	public HashMap<String, Double> getMaterialValues() {
		return materialValues;
	}
}