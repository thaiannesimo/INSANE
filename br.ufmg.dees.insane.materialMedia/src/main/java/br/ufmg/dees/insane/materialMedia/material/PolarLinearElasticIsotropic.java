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

/** A class representing PolarLinearElasticIsotropic
 * @author Jamile Fuina
 * @since 15/11/2005
 */
public class PolarLinearElasticIsotropic extends LinearElasticIsotropic {

	private static final long serialVersionUID = 1L;

	/** The zero value of this Material.*/
    private static final double zero = 0.0001; 
	
	/** The keys for the Map. */
    /** Proportionality coefficient among strain and stress antisymmetric tensors.*/
	public final String ALPHA = "ALPHA";
	
	/** Proportionality coefficient among strain and couple-stress antisymmetric tensors.*/
	public final String ETA = "ETA";
	
	/** Characteristic length of the Material to the bending.*/
	public final String LENGTH_BENDING = "LENGTH_BENDING";
	
	/** Characteristic length of the Material to the torsion. */
	public final String LENGTH_TORSION = "LENGTH_TORSION";
    	
	/**Constructs a Polar Linear Elastic Isotropic Material and sets its label to "PolarLinearElasticIsotropic".*/
	public PolarLinearElasticIsotropic()
	{
		this.label = "PolarLinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(8);	
	}
	
	/**Constructs a Polar Linear Elastic Isotropic Material and sets its label to "PolarLinearElasticIsotropic". 
	 * @param elast The modulus of elasticity.
	 * @param ni The Poisson's ratio.
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 */
	public PolarLinearElasticIsotropic(double elast, double ni, double alpha, double eta, double lf, double lt)
	{
		this.label = "PolarLinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(6);
		this.setMaterialValues(this.ELASTICITY, elast);
		this.setMaterialValues(this.POISSON, ni);
		this.setMaterialValues(this.ALPHA, alpha);
		this.setMaterialValues(this.ETA, eta);
		this.setMaterialValues(this.LENGTH_BENDING, lf);
		this.setMaterialValues(this.LENGTH_TORSION, lt);
		this.setMaterialValues(this.SHEAR_MODULUS, this.getShearModulus());
	}
	
	/**Constructs a Polar Linear Elastic Isotropic Material and sets its label to "PolarLinearElasticIsotropic". 
	 * @param elast The modulus of elasticity.
	 * @param shearmod The shear modulus.
	 * @param ni The Poisson's ratio.
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 */
	public PolarLinearElasticIsotropic(double elast, double shearmod, double ni, double alpha, double eta, double lf, double lt)
	{
		this.label = "PolarLinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(3,1);
		this.setMaterialValues(this.ELASTICITY, elast);
		this.setMaterialValues(this.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(this.POISSON, ni);
		this.setMaterialValues(this.ALPHA, alpha);
		this.setMaterialValues(this.ETA, eta);
		this.setMaterialValues(this.LENGTH_BENDING, lf);
		this.setMaterialValues(this.LENGTH_TORSION, lt);
		this.setMaterialValues(this.SHEAR_MODULUS, this.getShearModulus());
	}
	
	/**Constructs a Polar Linear Elastic Isotropic Material and sets its label to "PolarLinearElasticIsotropic". 
	 * @param elast The modulus of elasticity.
	 * @param shearmod The shear modulus.
	 * @param ni The Poisson's ratio.
	 * @param thermalcoeff The coefficient of thermal expansion.
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param ETA The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 */
	public PolarLinearElasticIsotropic(double elast, double shearmod, double ni, double thermalcoeff, double alpha, double eta, double lf, double lt)
	{
		this.label = "PolarLinearElasticIsotropic";
		this.materialValues = new HashMap<String, Double>(4,1);
		this.setMaterialValues(this.ELASTICITY, elast);
		this.setMaterialValues(this.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(this.POISSON, ni);
		this.setMaterialValues(this.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(this.ALPHA, alpha);
		this.setMaterialValues(this.ETA, eta);
		this.setMaterialValues(this.LENGTH_BENDING, lf);
		this.setMaterialValues(this.LENGTH_TORSION, lt);
		this.setMaterialValues(this.SHEAR_MODULUS, this.getShearModulus());
	}
	
	  
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt()
     */
    public IMatrix getPt() {
        IMatrix Pt = new IMatrix(6,6);
		Pt.setZero();
        Pt.setElement(0,0,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(4,0,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
        return Pt;
    }
    

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPt(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
		Pt.setZero();
        Pt.setElement(0,0,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(4,0,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
        return Pt;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt11(double)
     */
    private double getPt11(double e11) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt12(double)
     */
    private double getPt12(double e12) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt13(double)
     */
    private double getPt13(double e13) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt14(double)
     */
    private double getPt14(double e14) {
        return this.getMaterialValues(this.LENGTH_TORSION).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt15(double)
     */
    private double getPt15(double e15) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt16(double)
     */
    private double getPt16(double e16) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt21(double)
     */
    private double getPt21(double e21) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt22(double)
     */
    private double getPt22(double e22) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt23(double)
     */
    private double getPt23(double e23) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt24(double)
     */
    private double getPt24(double e24) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt25(double)
     */
    private double getPt25(double e25) {
    	return this.getMaterialValues(this.LENGTH_TORSION).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt26(double)
     */
    private double getPt26(double e26) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt31(double)
     */
    private double getPt31(double e31) {
        return this.getMaterialValues(this.POISSON).doubleValue();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt32(double)
     */
    private double getPt32(double e32) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt33(double)
     */
    private double getPt33(double e33) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt34(double)
     */
    private double getPt34(double e34) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt35(double)
     */
    private double getPt35(double e35) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt36(double)
     */
    private double getPt36(double e36) {
    	return this.getMaterialValues(this.LENGTH_TORSION).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt41(double)
     */
    private double getPt41(double e41) {
    	return this.getMaterialValues(this.LENGTH_BENDING).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt42(double)
     */
    private double getPt42(double e42) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt43(double)
     */
    private double getPt43(double e43) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt44(double)
     */
    private double getPt44(double e44) {
        return this.getShearModulus();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt45(double)
     */
    private double getPt45(double e45) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt46(double)
     */
    private double getPt46(double e46) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt51(double)
     */
    private double getPt51(double e51) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt52(double)
     */
    private double getPt52(double e52) {
    	return this.getMaterialValues(this.LENGTH_BENDING).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt53(double)
     */
    private double getPt53(double e53) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt54(double)
     */
    private double getPt54(double e54) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt55(double)
     */
    private double getPt55(double e55) {
    	return this.getShearModulus();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt56(double)
     */
    private double getPt56(double e56) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt61(double)
     */
    private double getPt61(double e61) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt62(double)
     */
    private double getPt62(double e62) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt63(double)
     */
    private double getPt63(double e63) {
    	return this.getMaterialValues(this.LENGTH_BENDING).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt64(double)
     */
    private double getPt64(double e64) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt65(double)
     */
    private double getPt65(double e65) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt66(double)
     */
    private double getPt66(double e66) {
    	return this.getShearModulus();
        }


    
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
     */
    public IMatrix getPs() {
    	IMatrix Pt = new IMatrix(6,6);
		Pt.setZero();
        Pt.setElement(0,0,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(4,0,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
        return Pt;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPs(IMatrix e) {
    	IMatrix Pt = new IMatrix(6,6);
		Pt.setZero();
        Pt.setElement(0,0,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(this.ETA).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(this.LENGTH_TORSION).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(4,0,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(this.ALPHA).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(this.LENGTH_BENDING).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
        return Pt;
    } 
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs11(double)
     */
    private double getPs11(double e11) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs12(double)
     */
    private double getPs12(double e12) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs13(double)
     */
    private double getPs13(double e13) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs14(double)
     */
    private double getPs14(double e14) {
        return this.getMaterialValues(this.LENGTH_TORSION).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs15(double)
     */
    private double getPs15(double e15) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs16(double)
     */
    private double getPs16(double e16) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs21(double)
     */
    private double getPs21(double e21) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs22(double)
     */
    private double getPs22(double e22) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs23(double)
     */
    private double getPs23(double e23) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs24(double)
     */
    private double getPs24(double e24) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs25(double)
     */
    private double getPs25(double e25) {
    	return this.getMaterialValues(this.LENGTH_TORSION).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs26(double)
     */
    private double getPs26(double e26) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs31(double)
     */
    private double getPs31(double e31) {
        return this.getMaterialValues(this.POISSON).doubleValue();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs32(double)
     */
    private double getPs32(double e32) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs33(double)
     */
    private double getPs33(double e33) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs34(double)
     */
    private double getPs34(double e34) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs35(double)
     */
    private double getPs35(double e35) {
    	return this.getMaterialValues(this.ETA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs36(double)
     */
    private double getPs36(double e36) {
    	return this.getMaterialValues(this.LENGTH_TORSION).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs41(double)
     */
    private double getPs41(double e41) {
    	return this.getMaterialValues(this.LENGTH_BENDING).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs42(double)
     */
    private double getPs42(double e42) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs43(double)
     */
    private double getPs43(double e43) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs44(double)
     */
    private double getPs44(double e44) {
        return this.getShearModulus();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs45(double)
     */
    private double getPs45(double e45) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs46(double)
     */
    private double getPs46(double e46) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs51(double)
     */
    private double getPs51(double e51) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs52(double)
     */
    private double getPs52(double e52) {
    	return this.getMaterialValues(this.LENGTH_BENDING).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs53(double)
     */
    private double getPs53(double e53) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs54(double)
     */
    private double getPs54(double e54) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs55(double)
     */
    private double getPs55(double e55) {
    	return this.getShearModulus();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs56(double)
     */
    private double getPs56(double e56) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs61(double)
     */
    private double getPs61(double e61) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs62(double)
     */
    private double getPs62(double e62) {
    	return this.getMaterialValues(this.ALPHA).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs63(double)
     */
    private double getPs63(double e63) {
    	return this.getMaterialValues(this.LENGTH_BENDING).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs64(double)
     */
    private double getPs64(double e64) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs65(double)
     */
    private double getPs65(double e65) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs66(double)
     */
    private double getPs66(double e66) {
    	return this.getShearModulus();
        }
    
    /** Returns the shear modulus of this Material.
     * @return The shear modulus.
     */
    protected double getShearModulus(){
        double shearModulus = this.getMaterialValues(this.ELASTICITY).doubleValue() / (2.0 *(1.0 + this.getMaterialValues(this.POISSON).doubleValue()));
        return shearModulus;
    }
}
