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

import java.util.HashMap;

import br.ufmg.dees.insane.util.IMatrix;

/** 
 * A class representing PolarLinearElasticIsotropic
 * @author Jamile Fuina
 * @since 15/11/2005
 */
public class PolarLinearElasticIsotropic extends LinearElasticIsotropic {

	private static final long serialVersionUID = 1L;
	
	/* The keys for the Map. */
    /** Proportionality coefficient among strain and stress antisymmetric tensors.*/
	public static final String ALPHA = "ALPHA";
	
	/** Proportionality coefficient among strain and couple-stress antisymmetric tensors.*/
	public static final String ETA = "ETA";
	
	/** Characteristic length of the Material to the bending.*/
	public static final String LENGTH_BENDING = "LENGTH_BENDING";
	
	/** Characteristic length of the Material to the torsion. */
	public static final String LENGTH_TORSION = "LENGTH_TORSION";
    	
	/**
	 * Constructs a Polar Linear Elastic Isotropic Material and sets its label to "PolarLinearElasticIsotropic".
	 */
	public PolarLinearElasticIsotropic() {
		this.label = "PolarLinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(8);	
	}
	
	/** 
	 * Constructs a Polar Linear Elastic Isotropic Material and sets its label to "PolarLinearElasticIsotropic". 
	 * @param elast The modulus of elasticity.
	 * @param ni The Poisson's ratio.
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 */
	public PolarLinearElasticIsotropic(double elast, double ni, double alpha, double eta, double lf, double lt) {
		this.label = "PolarLinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(6);
		this.setMaterialValues(LinearElasticIsotropic.ELASTICITY, elast);
		this.setMaterialValues(LinearElasticIsotropic.POISSON, ni);
		this.setMaterialValues(PolarLinearElasticIsotropic.ALPHA, alpha);
		this.setMaterialValues(PolarLinearElasticIsotropic.ETA, eta);
		this.setMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING, lf);
		this.setMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION, lt);
		this.setMaterialValues(LinearElasticIsotropic.SHEAR_MODULUS, this.getShearModulus());
	}
	
	/**
	 * Constructs a Polar Linear Elastic Isotropic Material and sets its label to "PolarLinearElasticIsotropic". 
	 * @param elast The modulus of elasticity.
	 * @param shearmod The shear modulus.
	 * @param ni The Poisson's ratio.
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 */
	public PolarLinearElasticIsotropic(double elast, double shearmod, double ni, double alpha, double eta, double lf, double lt) {
		this.label = "PolarLinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(3,1);
		this.setMaterialValues(LinearElasticIsotropic.ELASTICITY, elast);
		this.setMaterialValues(LinearElasticIsotropic.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(LinearElasticIsotropic.POISSON, ni);
		this.setMaterialValues(PolarLinearElasticIsotropic.ALPHA, alpha);
		this.setMaterialValues(PolarLinearElasticIsotropic.ETA, eta);
		this.setMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING, lf);
		this.setMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION, lt);
		this.setMaterialValues(LinearElasticIsotropic.SHEAR_MODULUS, this.getShearModulus());
	}
	
	/**
	 * Constructs a Polar Linear Elastic Isotropic Material and sets its label to "PolarLinearElasticIsotropic". 
	 * @param elast The modulus of elasticity.
	 * @param shearmod The shear modulus.
	 * @param ni The Poisson's ratio.
	 * @param thermalcoeff The coefficient of thermal expansion.
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param ETA The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 */
	public PolarLinearElasticIsotropic(double elast, double shearmod, double ni, double thermalcoeff, double alpha, double eta, double lf, double lt) {
		this.label = "PolarLinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(4,1);
		this.setMaterialValues(LinearElasticIsotropic.ELASTICITY, elast);
		this.setMaterialValues(LinearElasticIsotropic.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(LinearElasticIsotropic.POISSON, ni);
		this.setMaterialValues(LinearElasticIsotropic.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(PolarLinearElasticIsotropic.ALPHA, alpha);
		this.setMaterialValues(PolarLinearElasticIsotropic.ETA, eta);
		this.setMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING, lf);
		this.setMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION, lt);
		this.setMaterialValues(LinearElasticIsotropic.SHEAR_MODULUS, this.getShearModulus());
	}
		  
    @Override
	public IMatrix getPt() {
        IMatrix Pt = new IMatrix(6,6);
		Pt.setZero();
        Pt.setElement(0,0,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(4,0,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
        return Pt;
    }
    
    @Override
	public IMatrix getPt(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
		Pt.setZero();
        Pt.setElement(0,0,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(4,0,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
        return Pt;
    }
    
    @Override
	public IMatrix getPs() {
    	IMatrix Pt = new IMatrix(6,6);
		Pt.setZero();
        Pt.setElement(0,0,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(4,0,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
        return Pt;
    }
    
    @Override
	public IMatrix getPs(IMatrix e) {
    	IMatrix Pt = new IMatrix(6,6);
		Pt.setZero();
        Pt.setElement(0,0,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(PolarLinearElasticIsotropic.ETA).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_TORSION).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(4,0,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(PolarLinearElasticIsotropic.ALPHA).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(PolarLinearElasticIsotropic.LENGTH_BENDING).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
        return Pt;
    }
    
    /** 
     * Returns the shear modulus of this Material.
     * @return The shear modulus.
     */
    protected double getShearModulus(){
        double shearModulus = this.getMaterialValues(LinearElasticIsotropic.ELASTICITY).doubleValue() / (2.0 *(1.0 + this.getMaterialValues(LinearElasticIsotropic.POISSON).doubleValue()));
        return shearModulus;
    }
}