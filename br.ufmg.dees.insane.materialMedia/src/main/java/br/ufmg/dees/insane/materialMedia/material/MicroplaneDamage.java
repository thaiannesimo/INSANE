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

import java.awt.Color;
import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.util.IMatrix;

/** A class representing Material's Von Mises 
 * @author Jamile Fuina
 * @since 01/08/2007
 */
public class MicroplaneDamage implements Material, Serializable {
	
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
	
	/** Parameter of the volumetric and deviatoric laws in tension, that depends of the used material.*/
	public final String a1 = "a1";
	
	/** Parameter of the volumetric and deviatoric laws in tension, that depends of the used material.*/
	public final String p1 = "p1";
	
	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public final String a = "a";
	
	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public final String b = "b";
	
	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public final String p = "p";
	
	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public final String q = "q";
	
	/** Parameter of the deviatoric law in compression, that depends of the used material.*/
	public final String a2 = "a2";
	
	/** Parameter of the deviatoric law in compression, that depends of the used material.*/
	public final String p2 = "p2";
	
	/** Parameter of the tangential law in tension and compression, that depends of the used material.*/
	public final String a3 = "a3";
	
	/** Parameter of the tangential law in tension and compression, that depends of the used material.*/
	public final String p3 = "p3";
	
	/**Constructs a material used in the microplane constitutive model and sets its type to "MicroplaneDamage".*/
	public MicroplaneDamage()
	{
		label = "MicroplaneDamage";
		this.materialValues = new HashMap<String, Double>(12);
	}
	
	/**Constructs a material used in the microplane constitutive model and sets its type to "MicroplaneDamage", and its others parameters .*/
	public MicroplaneDamage(double elast, double ni, double a1, double p1, double a, double b, double p, double q, double a2, double p2, double a3, double p3 )
	{
		label = "VonMises";
		this.materialValues = new HashMap<String, Double>(12);
		this.setMaterialValues(this.ELASTICITY, elast);
		this.setMaterialValues(this.POISSON, ni);
		this.setMaterialValues(this.a1, a1);
		this.setMaterialValues(this.p1, p1);
		this.setMaterialValues(this.a, a);
		this.setMaterialValues(this.b, b);
		this.setMaterialValues(this.p, p);
		this.setMaterialValues(this.q, q);
		this.setMaterialValues(this.a2, a2);
		this.setMaterialValues(this.p2, p2);
		this.setMaterialValues(this.a3, a3);
		this.setMaterialValues(this.p3, p3);
		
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
	
	/** Returns the shear modulus of this Material.
     * @return The shear modulus.
     */
    protected double getShearModulus(){
        double shearModulus = this.getMaterialValues(this.ELASTICITY).doubleValue() / (2.0 *(1.0 + this.getMaterialValues(this.POISSON).doubleValue()));
        return shearModulus;
    }
	
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt()
     */
    public IMatrix getPt() {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(this.a1).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(this.a2).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(this.a3).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(this.p1).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(this.p2).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(this.p3).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(this.a).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(this.b).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(this.p).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(this.a1).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(this.p1).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(this.a).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(3,4,this.getMaterialValues(this.q).doubleValue());
        Pt.setElement(4,0,(this.getMaterialValues(this.a2).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(this.p2).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(this.b).doubleValue()));
        Pt.setElement(4,3,this.getMaterialValues(this.q).doubleValue());
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(this.a3).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(this.p3).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(this.p).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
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
        return Pt;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt11(double)
     */
    public double getPt11(double e11) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt12(double)
     */
    public double getPt12(double e12) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt13(double)
     */
    public double getPt13(double e13) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt14(double)
     */
    public double getPt14(double e14) {
        return this.getMaterialValues(this.a1).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt15(double)
     */
    public double getPt15(double e15) {
        return this.getMaterialValues(this.a2).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt16(double)
     */
    public double getPt16(double e16) {
        return this.getMaterialValues(this.a3).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt21(double)
     */
    public double getPt21(double e21) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt22(double)
     */
    public double getPt22(double e22) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt23(double)
     */
    public double getPt23(double e23) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt24(double)
     */
    public double getPt24(double e24) {
        return this.getMaterialValues(this.p1).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt25(double)
     */
    public double getPt25(double e25) {
        return this.getMaterialValues(this.p2).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt26(double)
     */
    public double getPt26(double e26) {
        return this.getMaterialValues(this.p3).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt31(double)
     */
    public double getPt31(double e31) {
        return this.getMaterialValues(this.POISSON).doubleValue();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt32(double)
     */
    public double getPt32(double e32) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt33(double)
     */
    public double getPt33(double e33) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
        }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt34(double)
     */
    public double getPt34(double e34) {
        return this.getMaterialValues(this.a).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt35(double)
     */
    public double getPt35(double e35) {
        return this.getMaterialValues(this.b).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt36(double)
     */
    public double getPt36(double e36) {
        return this.getMaterialValues(this.p).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt41(double)
     */
    public double getPt41(double e41) {
        return this.getMaterialValues(this.a1).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt42(double)
     */
    public double getPt42(double e42) {
        return this.getMaterialValues(this.p1).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt43(double)
     */
    public double getPt43(double e43) {
        return this.getMaterialValues(this.a).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt44(double)
     */
    public double getPt44(double e44) {
        return this.getShearModulus();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt45(double)
     */
    public double getPt45(double e45) {         
        return this.getMaterialValues(this.q).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt46(double)
     */
    public double getPt46(double e46) {         
        return zero;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt51(double)
     */
    public double getPt51(double e51) {         
        return this.getMaterialValues(this.a2).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt52(double)
     */
    public double getPt52(double e52) {         
        return this.getMaterialValues(this.p2).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt53(double)
     */
    public double getPt53(double e53) {         
        return this.getMaterialValues(this.b).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt54(double)
     */
    public double getPt54(double e54) {         
        return this.getMaterialValues(this.q).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt55(double)
     */
    public double getPt55(double e55) {
        return this.getShearModulus();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt56(double)
     */
    public double getPt56(double e56) {         
        return zero;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt61(double)
     */
    public double getPt61(double e61) {         
        return this.getMaterialValues(this.a3).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt62(double)
     */
    public double getPt62(double e62) {         
        return this.getMaterialValues(this.p3).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt63(double)
     */
    public double getPt63(double e63) {         
        return this.getMaterialValues(this.p).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt64(double)
     */
    public double getPt64(double e64) {         
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt65(double)
     */
    public double getPt65(double e65) {         
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt66(double)
     */
    public double getPt66(double e66) {
        return this.getShearModulus();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
     */
    public IMatrix getPs() {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(0,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(0,3,(this.getMaterialValues(this.a1).doubleValue()));
        Pt.setElement(0,4,(this.getMaterialValues(this.a2).doubleValue()));
        Pt.setElement(0,5,(this.getMaterialValues(this.a3).doubleValue()));
        Pt.setElement(1,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,1,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(1,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(1,3,(this.getMaterialValues(this.p1).doubleValue()));
        Pt.setElement(1,4,(this.getMaterialValues(this.p2).doubleValue()));
        Pt.setElement(1,5,(this.getMaterialValues(this.p3).doubleValue()));
        Pt.setElement(2,0,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(2,2,(this.getMaterialValues(this.ELASTICITY).doubleValue()));
        Pt.setElement(2,3,(this.getMaterialValues(this.a).doubleValue()));
        Pt.setElement(2,4,(this.getMaterialValues(this.b).doubleValue()));
        Pt.setElement(2,5,(this.getMaterialValues(this.p).doubleValue()));
        Pt.setElement(3,0,(this.getMaterialValues(this.a1).doubleValue()));
        Pt.setElement(3,1,(this.getMaterialValues(this.p1).doubleValue()));
        Pt.setElement(3,2,(this.getMaterialValues(this.a).doubleValue()));
        Pt.setElement(3,3,this.getShearModulus());
        Pt.setElement(3,4,this.getMaterialValues(this.q).doubleValue());
        Pt.setElement(4,0,(this.getMaterialValues(this.a2).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(this.p2).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(this.b).doubleValue()));
        Pt.setElement(4,3,this.getMaterialValues(this.q).doubleValue());
        Pt.setElement(4,4,this.getShearModulus());
        Pt.setElement(5,0,(this.getMaterialValues(this.a3).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(this.p3).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(this.p).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus());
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
        return Pt;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt11(double)
     */
    public double getPs11(double e11) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt12(double)
     */
    public double getPs12(double e12) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt13(double)
     */
    public double getPs13(double e13) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt14(double)
     */
    public double getPs14(double e14) {
        return this.getMaterialValues(this.a1).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt15(double)
     */
    public double getPs15(double e15) {
        return this.getMaterialValues(this.a2).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt16(double)
     */
    public double getPs16(double e16) {
        return this.getMaterialValues(this.a3).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt21(double)
     */
    public double getPs21(double e21) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt22(double)
     */
    public double getPs22(double e22) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt23(double)
     */
    public double getPs23(double e23) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt24(double)
     */
    public double getPs24(double e24) {
        return this.getMaterialValues(this.p1).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt25(double)
     */
    public double getPs25(double e25) {
        return this.getMaterialValues(this.p2).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt26(double)
     */
    public double getPs26(double e26) {
        return this.getMaterialValues(this.p3).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt31(double)
     */
    public double getPs31(double e31) {
        return this.getMaterialValues(this.POISSON).doubleValue();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt32(double)
     */
    public double getPs32(double e32) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt33(double)
     */
    public double getPs33(double e33) {
        return this.getMaterialValues(this.ELASTICITY).doubleValue();
        }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt34(double)
     */
    public double getPs34(double e34) {
        return this.getMaterialValues(this.a).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt35(double)
     */
    public double getPs35(double e35) {
        return this.getMaterialValues(this.b).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt36(double)
     */
    public double getPs36(double e36) {
        return this.getMaterialValues(this.p).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt41(double)
     */
    public double getPs41(double e41) {
        return this.getMaterialValues(this.a1).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt42(double)
     */
    public double getPs42(double e42) {
        return this.getMaterialValues(this.p1).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt43(double)
     */
    public double getPs43(double e43) {
        return this.getMaterialValues(this.a).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt44(double)
     */
    public double getPs44(double e44) {
        return this.getShearModulus();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt45(double)
     */
    public double getPs45(double e45) {         
        return this.getMaterialValues(this.q).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt46(double)
     */
    public double getPs46(double e46) {         
        return zero;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt51(double)
     */
    public double getPs51(double e51) {         
        return this.getMaterialValues(this.a2).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt52(double)
     */
    public double getPs52(double e52) {         
        return this.getMaterialValues(this.p2).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt53(double)
     */
    public double getPs53(double e53) {         
        return this.getMaterialValues(this.b).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt54(double)
     */
    public double getPs54(double e54) {         
        return this.getMaterialValues(this.q).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt55(double)
     */
    public double getPs55(double e55) {
        return this.getShearModulus();
        }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt56(double)
     */
    public double getPs56(double e56) {         
        return zero;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt61(double)
     */
    public double getPs61(double e61) {         
        return this.getMaterialValues(this.a3).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt62(double)
     */
    public double getPs62(double e62) {         
        return this.getMaterialValues(this.p3).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt63(double)
     */
    public double getPs63(double e63) {         
        return this.getMaterialValues(this.p).doubleValue();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt64(double)
     */
    public double getPs64(double e64) {         
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt65(double)
     */
    public double getPs65(double e65) {         
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt66(double)
     */
    public double getPs66(double e66) {
        return this.getShearModulus();
    }
	
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
     */
    public IMatrix getUnload() {
        IMatrix Unload = new IMatrix(6,6);
        Unload.setElement(0,0,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Unload.setElement(1,1,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Unload.setElement(2,2,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Unload.setElement(3,3,this.getShearModulus());
        Unload.setElement(4,4,this.getShearModulus());
        Unload.setElement(5,5,this.getShearModulus());        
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
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getColor()
	 */
	public Color getColor() {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setColor(java.awt.Color)
	 */
	public void setColor(Color color) {
		// TODO Auto-generated method stub
		
	}

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues()
     */
    public HashMap<String, Double> getMaterialValues() {
        return this.materialValues;
    }


}
