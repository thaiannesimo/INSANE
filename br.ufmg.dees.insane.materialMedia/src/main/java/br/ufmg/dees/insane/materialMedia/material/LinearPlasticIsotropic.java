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

/** A class representing LinearPlasticIsotropic
 * @author CENOURA!!!
 * @since 13/06/2005
 */
public class LinearPlasticIsotropic implements Material, Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	protected String label;
    
    /** The zero value of this Material.*/
    private static final double zero = 0.0001;
	
	/** The values of this Material. */
	protected HashMap<String, Double> materialValues;
	
	/** The keys for the Map. */
    /** The modulus of elasticity of this Material.*/
	public final String ELASTICITY = "ELASTICITY";
	
	/** The modulus of Poisson of this Material.*/
	public final String POISSON = "POISSON";
	
	/** The shear modulus of this Material.*/
	public final String SHEAR_MODULUS = "SHEAR_MODULUS";
	
	/** The shear factor of this Material.*/
	public final String SHEAR_FACTOR = "SHEAR_FACTOR";
	
	/** The coefficient of thermal expansion of this Material. */
	public final String THERMAL_COEFF = "THERMAL_COEFF";
	
	/** The yielding stress of this Material.*/
	public final String YIELDING = "YIELDING";
	
	/**Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic".*/
	public LinearPlasticIsotropic()
	{
		label = "LinearPlasticIsotropic";
		this.materialValues = new HashMap<String, Double>(4);
        this.setMaterialValues(this.SHEAR_FACTOR, 1.0);
	}
	
	/**Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic", its elasticity modulus to elast, its poisson ratio to ni and its shear modulus to shearmod.*/
	public LinearPlasticIsotropic(double elast, double shearmod, double ni, double fy)
	{
		label = "LinearPlasticIsotropic";
		this.materialValues = new HashMap<String, Double>(4);
		this.setMaterialValues(this.ELASTICITY, elast);
		this.setMaterialValues(this.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(this.POISSON, ni);
		this.setMaterialValues(this.YIELDING, fy);
        this.setMaterialValues(this.SHEAR_FACTOR, 1.0);
	}
	
	/**Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic", its elasticity modulus to elast, its poisson ratio to ni, its shear modulus to shearmod and its THERMAL_COEFF.*/
	public LinearPlasticIsotropic(double elast, double shearmod, double ni, double fy, double thermalcoeff)
	{
		label = "LinearPlasticIsotropic";
		this.materialValues = new HashMap<String, Double>(5);
		this.setMaterialValues(this.ELASTICITY, elast);
		this.setMaterialValues(this.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(this.POISSON, ni);
		this.setMaterialValues(this.YIELDING, fy);
		this.setMaterialValues(this.THERMAL_COEFF, thermalcoeff);
        this.setMaterialValues(this.SHEAR_FACTOR, 1.0);
	}
    	
	  /* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues(java.lang.String)
	 */
	public Double getMaterialValues(String key) {
	      return (Double)materialValues.get(key);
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
        Pt.setElement(0,0,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Pt.setElement(0,1,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(1,1,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Pt.setElement(1,2,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(2,2,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Pt.setElement(3,3,this.getMaterialValues(this.SHEAR_MODULUS).doubleValue());
        Pt.setElement(4,4,this.getMaterialValues(this.SHEAR_MODULUS).doubleValue());
        Pt.setElement(5,5,this.getMaterialValues(this.SHEAR_MODULUS).doubleValue());
        Pt.setElement(3,4,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPt(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,getPt11(e.getElement(0,0)));
        Pt.setElement(0,1,getPt12(e.getElement(0,1)));
        Pt.setElement(0,2,getPt13(e.getElement(0,2)));
        Pt.setElement(1,0,getPt21(e.getElement(1,0)));
        Pt.setElement(1,1,getPt22(e.getElement(1,1)));
        Pt.setElement(1,2,getPt23(e.getElement(1,2)));
        Pt.setElement(2,0,getPt31(e.getElement(2,0)));
        Pt.setElement(2,1,getPt32(e.getElement(2,1)));
        Pt.setElement(2,2,getPt33(e.getElement(2,2)));
        Pt.setElement(3,3,getPt44(e.getElement(0,1)));
        Pt.setElement(4,4,getPt55(e.getElement(0,2)));
        Pt.setElement(5,5,getPt66(e.getElement(1,2)));
        Pt.setElement(3,4,getPt45(e.getElement(0,1)));
        Pt.setElement(3,5,getPt46(e.getElement(0,1)));
        Pt.setElement(4,3,getPt54(e.getElement(0,1)));
        Pt.setElement(4,5,getPt56(e.getElement(0,1)));
        Pt.setElement(5,3,getPt64(e.getElement(0,1)));
        Pt.setElement(5,4,getPt65(e.getElement(0,1)));
        return Pt;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt11(double)
     */
    private double getPt11(double e11) {
        double x=0;
        if (e11>this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=zero;
            }
        if (e11>=-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()&e11<=this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.ELASTICITY).doubleValue();
            }
        if (e11<-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=zero;
            }
        return x;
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
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt15(double)
     */
    private double getPt15(double e15) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt16(double)
     */
    private double getPt16(double e16) {
        
        return zero;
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
        double x=0;
        if (e22>this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=zero;
            }
        if (e22>=-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()&e22<=this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.ELASTICITY).doubleValue();
            }
        if (e22<-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=zero;
            }
        return x;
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
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt25(double)
     */
    private double getPt25(double e25) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt26(double)
     */
    private double getPt26(double e26) {
        
        return zero;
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
        double x=0;
        if (e33>this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=zero;
            }
        if (e33>=-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()&e33<=this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.ELASTICITY).doubleValue();
            }
        if (e33<-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=zero;
            }
        return x;
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt34(double)
     */
    private double getPt34(double e34) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt35(double)
     */
    private double getPt35(double e35) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt36(double)
     */
    private double getPt36(double e36) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt41(double)
     */
    private double getPt41(double e41) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt42(double)
     */
    private double getPt42(double e42) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt43(double)
     */
    private double getPt43(double e43) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt44(double)
     */
    private double getPt44(double e44) {
        return this.getMaterialValues(this.SHEAR_MODULUS).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt45(double)
     */
    private double getPt45(double e45) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt46(double)
     */
    private double getPt46(double e46) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt51(double)
     */
    private double getPt51(double e51) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt52(double)
     */
    private double getPt52(double e52) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt53(double)
     */
    private double getPt53(double e53) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt54(double)
     */
    private double getPt54(double e54) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt55(double)
     */
    private double getPt55(double e55) {
        return this.getMaterialValues(this.SHEAR_MODULUS).doubleValue();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt56(double)
     */
    private double getPt56(double e56) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt61(double)
     */
    private double getPt61(double e61) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt62(double)
     */
    private double getPt62(double e62) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt63(double)
     */
    private double getPt63(double e63) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt64(double)
     */
    private double getPt64(double e64) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt65(double)
     */
    private double getPt65(double e65) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt66(double)
     */
    private double getPt66(double e66) {
        return this.getMaterialValues(this.SHEAR_MODULUS).doubleValue();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
     */
    public IMatrix getPs() {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Pt.setElement(0,1,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(1,1,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Pt.setElement(1,2,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(2,2,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Pt.setElement(3,3,this.getMaterialValues(this.SHEAR_MODULUS).doubleValue());
        Pt.setElement(4,4,this.getMaterialValues(this.SHEAR_MODULUS).doubleValue());
        Pt.setElement(5,5,this.getMaterialValues(this.SHEAR_MODULUS).doubleValue());
        Pt.setElement(3,4,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPs(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,getPs11(e.getElement(0,0)));
        Pt.setElement(0,1,getPs12(e.getElement(0,1)));
        Pt.setElement(0,2,getPs13(e.getElement(0,2)));
        Pt.setElement(1,0,getPs21(e.getElement(1,0)));
        Pt.setElement(1,1,getPs22(e.getElement(1,1)));
        Pt.setElement(1,2,getPs23(e.getElement(1,2)));
        Pt.setElement(2,0,getPs31(e.getElement(2,0)));
        Pt.setElement(2,1,getPs32(e.getElement(2,1)));
        Pt.setElement(2,2,getPs33(e.getElement(2,2)));
        Pt.setElement(3,3,getPt44(e.getElement(0,1)));
        Pt.setElement(4,4,getPt55(e.getElement(0,2)));
        Pt.setElement(5,5,getPt66(e.getElement(1,2)));
        Pt.setElement(3,4,getPt45(e.getElement(0,1)));
        Pt.setElement(3,5,getPt46(e.getElement(0,1)));
        Pt.setElement(4,3,getPt54(e.getElement(0,1)));
        Pt.setElement(4,5,getPt56(e.getElement(0,1)));
        Pt.setElement(5,3,getPt64(e.getElement(0,1)));
        Pt.setElement(5,4,getPt65(e.getElement(0,1)));
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs11(double)
     */
    private double getPs11(double e11) {
        double x=0;
        if (e11>this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.YIELDING).doubleValue()/e11;
            }
        if (e11>=-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()&e11<=this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.ELASTICITY).doubleValue();
            }
        if (e11<-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.YIELDING).doubleValue()/-e11;
            }
        return x;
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
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs15(double)
     */
    private double getPs15(double e15) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs16(double)
     */
    private double getPs16(double e16) {
        
        return zero;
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
        double x=0;
        if (e22>this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.YIELDING).doubleValue()/e22;
            }
        if (e22>=-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()&e22<=this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.ELASTICITY).doubleValue();
            }
        if (e22<-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.YIELDING).doubleValue()/-e22;
            }
        return x;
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
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs25(double)
     */
    private double getPs25(double e25) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs26(double)
     */
    private double getPs26(double e26) {
        
        return zero;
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
        double x=0;
        if (e33>this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.YIELDING).doubleValue()/e33;
            }
        if (e33>=-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()&e33<=this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.ELASTICITY).doubleValue();
            }
        if (e33<-this.getMaterialValues(this.YIELDING).doubleValue()/this.getMaterialValues(this.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(this.YIELDING).doubleValue()/-e33;
            }
        return x;
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs34(double)
     */
    private double getPs34(double e34) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs35(double)
     */
    private double getPs35(double e35) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs36(double)
     */
    private double getPs36(double e36) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs41(double)
     */
    private double getPs41(double e41) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs42(double)
     */
    private double getPs42(double e42) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs43(double)
     */
    private double getPs43(double e43) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs44(double)
     */
    private double getPs44(double e44) {
        return this.getMaterialValues(this.SHEAR_MODULUS).doubleValue();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs45(double)
     */
    private double getPs45(double e45) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs46(double)
     */
    private double getPs46(double e46) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs51(double)
     */
    private double getPs51(double e51) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs52(double)
     */
    private double getPs52(double e52) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs53(double)
     */
    private double getPs53(double e53) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs54(double)
     */
    private double getPs54(double e54) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs55(double)
     */
    private double getPs55(double e55) {
        return this.getMaterialValues(this.SHEAR_MODULUS).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs56(double)
     */
    private double getPs56(double e56) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs61(double)
     */
    private double getPs61(double e61) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs62(double)
     */
    private double getPs62(double e62) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs63(double)
     */
    private double getPs63(double e63) {
        
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs64(double)
     */
    private double getPs64(double e64) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs65(double)
     */
    private double getPs65(double e65) {
        
    	return this.getMaterialValues(this.SHEAR_FACTOR).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs66(double)
     */
    private double getPs66(double e66) {
        return this.getMaterialValues(this.SHEAR_MODULUS).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
     */
    public IMatrix getUnload() {
        IMatrix Unload = new IMatrix(6,6);
        Unload.setElement(0,0,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Unload.setElement(1,1,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Unload.setElement(2,2,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Unload.setElement(3,3,this.getMaterialValues(this.SHEAR_MODULUS).doubleValue());
        Unload.setElement(4,4,this.getMaterialValues(this.SHEAR_MODULUS).doubleValue());
        Unload.setElement(5,5,this.getMaterialValues(this.SHEAR_MODULUS).doubleValue());
        Unload.setElement(3,4,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Unload.setElement(3,5,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Unload.setElement(4,3,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Unload.setElement(4,5,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Unload.setElement(5,3,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
        Unload.setElement(5,4,this.getMaterialValues(this.SHEAR_FACTOR).doubleValue());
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

//	/* (non-Javadoc)
//	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getColor()
//	 */
//	public Color getColor() {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	/* (non-Javadoc)
//	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setColor(java.awt.Color)
//	 */
//	public void setColor(Color color) {
//		// TODO Auto-generated method stub
//		
//	}
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues()
     */
    public HashMap getMaterialValues() {
        return this.materialValues;
    }

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPsDev(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPsDev(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPsShear(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPsShear(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPsVol(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPsVol(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPtDev(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPtDev(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPtShear(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPtShear(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPtVol(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPtVol(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPuDev(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPuDev(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPuShear(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPuShear(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPuVol(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPuVol(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

}