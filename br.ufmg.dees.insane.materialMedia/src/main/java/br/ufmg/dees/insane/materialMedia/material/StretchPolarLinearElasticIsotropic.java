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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing StretchPolarLinearElasticIsotropic.
 * @author Jamile Fuina
 * @since 09/06/2008
 */
public class StretchPolarLinearElasticIsotropic extends PolarLinearElasticIsotropic {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Stretch Polar Linear Elastic Isotropic Material and sets its label to "StretchPolarLinearElasticIsotropic".
	 */
	public StretchPolarLinearElasticIsotropic() {
		super();
		this.setLabel("StretchPolarLinearElasticIsotropic");
	}

	/** 
	 * Constructs a Stretch Polar Linear Elastic Isotropic Material and sets its label to "StretchPolarLinearElasticIsotropic". 
	 * @param elast The modulus of elasticity.
	 * @param ni The Poisson's ratio.
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 * @param h The proportionality coefficient among the microstress and the increment of microstretch.
	 * @param c The parameter that relates the normal strains with the microstretch.
	 * @param la The characteristic length of the Material to the tension.
	 */
	public StretchPolarLinearElasticIsotropic(double elast, double ni, double alpha, double eta, double lf, double lt, double h, double c, double la) {
		super(elast, ni, alpha, eta, lf, lt);
		this.setLabel("StretchPolarLinearElasticIsotropic");
		this.setMaterialValues(PolarMaterial.H, h);
		this.setMaterialValues(PolarMaterial.C, c);
		this.setMaterialValues(PolarMaterial.LENGTH_TENSION, la);
	}

	/**
	 * Constructs a Stretch Polar Linear Elastic Isotropic Material and sets its label to "StretchPolarLinearElasticIsotropic". 
	 * @param elast The modulus of elasticity.
	 * @param shearmod The shear modulus.
	 * @param ni The Poisson's ratio.
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 * @param h The proportionality coefficient among the microstress and the increment of microstretch.
	 * @param c The parameter that relates the normal strains with the microstretch.
	 * @param la The characteristic length of the Material to the tension.
	 */
	public StretchPolarLinearElasticIsotropic(double elast, double shearmod, double ni, double alpha, double eta, double lf, double lt, double h, double c, double la) {
		super(elast, shearmod, ni, alpha, eta, lf, lt);
		this.setLabel("StretchPolarLinearElasticIsotropic");
		this.setMaterialValues(PolarMaterial.H, h);
		this.setMaterialValues(PolarMaterial.C, c);
		this.setMaterialValues(PolarMaterial.LENGTH_TENSION, la);
	}

	/**
	 * Constructs a Stretch Polar Linear Elastic Isotropic Material and sets its label to "StretchPolarLinearElasticIsotropic". 
	 * @param elast The modulus of elasticity.
	 * @param shearmod The shear modulus.
	 * @param ni The Poisson's ratio.
	 * @param thermalcoeff The coefficient of thermal expansion.
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 * @param h The proportionality coefficient among the microstress and the increment of microstretch.
	 * @param c The parameter that relates the normal strains with the microstretch.
	 * @param la The characteristic length of the Material to the tension.
	 */
	public StretchPolarLinearElasticIsotropic(double elast, double shearmod, double ni, double thermalcoeff, double alpha, double eta, double lf, double lt, double h, double c, double la) {
		super(elast, shearmod, ni, thermalcoeff, alpha, eta, lf, lt);
		this.setLabel("StretchPolarLinearElasticIsotropic");
		this.setMaterialValues(PolarMaterial.H, h);
		this.setMaterialValues(PolarMaterial.C, c);
		this.setMaterialValues(PolarMaterial.LENGTH_TENSION, la);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setZero();
		pt.setElement(0, 0, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(0, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 3, (this.getMaterialValues(PolarMaterial.LENGTH_TORSION).doubleValue()));
		pt.setElement(0, 4, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(0, 5, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 3, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(1, 4, (this.getMaterialValues(PolarMaterial.LENGTH_TORSION).doubleValue()));
		pt.setElement(1, 5, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(2, 3, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(2, 4, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(2, 5, (this.getMaterialValues(PolarMaterial.LENGTH_TORSION).doubleValue()));
		pt.setElement(3, 0, (this.getMaterialValues(PolarMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(3, 1, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(3, 2, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(3, 3, this.getShearModulus());
		pt.setElement(3, 4, (this.getMaterialValues(PolarMaterial.H).doubleValue()));
//		pt.setElement(3, 5, (this.getMaterialValues(PolarMaterial.C).doubleValue()));
		pt.setElement(4, 0, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(4, 1, (this.getMaterialValues(PolarMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(4, 2, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(4, 3, (this.getMaterialValues(PolarMaterial.H).doubleValue()));
		pt.setElement(4, 4, this.getShearModulus());
		pt.setElement(4, 5, (this.getMaterialValues(PolarMaterial.LENGTH_TENSION).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(5, 1, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(5, 2, (this.getMaterialValues(PolarMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(5, 3, (this.getMaterialValues(PolarMaterial.C).doubleValue()));
		pt.setElement(5, 4, (this.getMaterialValues(PolarMaterial.LENGTH_TENSION).doubleValue()));
		pt.setElement(5, 5, this.getShearModulus());
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		IMatrix pt = this.getPt();
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setZero();
		pt.setElement(0, 0, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(0, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 3, (this.getMaterialValues(PolarMaterial.LENGTH_TORSION).doubleValue()));
		pt.setElement(0, 4, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(0, 5, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 3, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(1, 4, (this.getMaterialValues(PolarMaterial.LENGTH_TORSION).doubleValue()));
		pt.setElement(1, 5, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(2, 3, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(2, 4, (this.getMaterialValues(PolarMaterial.ETA).doubleValue()));
		pt.setElement(2, 5, (this.getMaterialValues(PolarMaterial.LENGTH_TORSION).doubleValue()));
		pt.setElement(3, 0, (this.getMaterialValues(PolarMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(3, 1, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(3, 2, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(3, 3, this.getShearModulus());
		pt.setElement(3, 4, (this.getMaterialValues(PolarMaterial.H).doubleValue()));
		pt.setElement(3, 5, (this.getMaterialValues(PolarMaterial.C).doubleValue()));
		pt.setElement(4, 0, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(4, 1, (this.getMaterialValues(PolarMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(4, 2, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(4, 3, (this.getMaterialValues(PolarMaterial.H).doubleValue()));
		pt.setElement(4, 4, this.getShearModulus());
		pt.setElement(4, 5, (this.getMaterialValues(PolarMaterial.LENGTH_TENSION).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(5, 1, (this.getMaterialValues(PolarMaterial.ALPHA).doubleValue()));
		pt.setElement(5, 2, (this.getMaterialValues(PolarMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(5, 3, (this.getMaterialValues(PolarMaterial.C).doubleValue()));
		pt.setElement(5, 4, (this.getMaterialValues(PolarMaterial.LENGTH_TENSION).doubleValue()));
		pt.setElement(5, 5, this.getShearModulus());
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		IMatrix pt = this.getPt();
		return pt;
	}
	
}
