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
	public static final String ELASTICITY = "ELASTICITY";
	
	/** The modulus of Poisson of this Material.*/
	public static final String POISSON = "POISSON";
	
	/** The shear modulus of this Material.*/
	public static final String SHEAR_MODULUS = "SHEAR_MODULUS";
	
	/** The shear factor of this Material.*/
	public static final String SHEAR_FACTOR = "SHEAR_FACTOR";
	
	/** The coefficient of thermal expansion of this Material. */
	public static final String THERMAL_COEFF = "THERMAL_COEFF";
	
	/** The yielding stress of this Material.*/
	public static final String YIELDING = "YIELDING";
	
	/**Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic" and its shear factor to 1.*/
	public LinearPlasticIsotropic()
	{
		label = "LinearPlasticIsotropic";
		this.materialValues = new HashMap<String, Double>(4);
        this.setMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR, 1.0);
	}
	
	/**Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic", its elasticity modulus to elast, its poisson ratio to ni and its shear modulus to shearmod and its shear factor to 1.*/
	public LinearPlasticIsotropic(double elast, double shearmod, double ni, double fy)
	{
		label = "LinearPlasticIsotropic";
		this.materialValues = new HashMap<String, Double>(4);
		this.setMaterialValues(LinearPlasticIsotropic.ELASTICITY, elast);
		this.setMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(LinearPlasticIsotropic.POISSON, ni);
		this.setMaterialValues(LinearPlasticIsotropic.YIELDING, fy);
        this.setMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR, 1.0);
	}
	
	/**Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic", its elasticity modulus to elast, its poisson ratio to ni, its shear modulus to shearmod and its THERMAL_COEFF and SHEAR_FACTOR.*/
	public LinearPlasticIsotropic(double elast, double shearmod, double ni, double fy, double shearfactor)
	{
		label = "LinearPlasticIsotropic";
		this.materialValues = new HashMap<String, Double>(5);
		this.setMaterialValues(LinearPlasticIsotropic.ELASTICITY, elast);
		this.setMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(LinearPlasticIsotropic.POISSON, ni);
		this.setMaterialValues(LinearPlasticIsotropic.YIELDING, fy);
        this.setMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR, shearfactor);
	}
	
	/**Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic", its elasticity modulus to elast, its poisson ratio to ni, its shear modulus to shearmod and its THERMAL_COEFF and SHEAR_FACTOR.*/
	public LinearPlasticIsotropic(double elast, double shearmod, double ni, double fy, double thermalcoeff, double shearfactor)
	{
		label = "LinearPlasticIsotropic";
		this.materialValues = new HashMap<String, Double>(5);
		this.setMaterialValues(LinearPlasticIsotropic.ELASTICITY, elast);
		this.setMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(LinearPlasticIsotropic.POISSON, ni);
		this.setMaterialValues(LinearPlasticIsotropic.YIELDING, fy);
		this.setMaterialValues(LinearPlasticIsotropic.THERMAL_COEFF, thermalcoeff);
        this.setMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR, shearfactor);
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
        Pt.setElement(0,0,this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue());
        Pt.setElement(0,1,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(1,1,this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue());
        Pt.setElement(1,2,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,2,this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue());
        Pt.setElement(3,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(4,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(5,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(3,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPt(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,getPt11(e.getElement(0,0)));
        Pt.setElement(0,1,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(1,1,getPt11(e.getElement(0,0)));
        Pt.setElement(1,2,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,2,getPt11(e.getElement(0,0)));
        Pt.setElement(3,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(4,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(5,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(3,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        return Pt;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt11(double)
     */
    private double getPt11(double e11) {
        double x=0;
        if (e11>this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue()){
            x=zero;
            }
        if (e11>=-this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue()&e11<=this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue();
            }
        if (e11<-this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue()){
            x=zero;
            }
        return x;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
     */
    public IMatrix getPs() {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue());
        Pt.setElement(0,1,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(1,1,this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue());
        Pt.setElement(1,2,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,2,this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue());
        Pt.setElement(3,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(4,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(5,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(3,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPs(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,getPs11(e.getElement(0,0)));
        Pt.setElement(0,1,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(1,1,getPs11(e.getElement(1,1)));
        Pt.setElement(1,2,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(LinearPlasticIsotropic.POISSON).doubleValue());
        Pt.setElement(2,2,getPs11(e.getElement(2,2)));
        Pt.setElement(3,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(4,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(5,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Pt.setElement(3,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs11(double)
     */
    private double getPs11(double e11) {
        double x=0;
        if (e11>this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/e11;
            }
        if (e11>=-this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue()&e11<=this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue();
            }
        if (e11<-this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue()){
            x=this.getMaterialValues(LinearPlasticIsotropic.YIELDING).doubleValue()/-e11;
            }
        return x;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
     */
    public IMatrix getUnload() {
        IMatrix Unload = new IMatrix(6,6);
        Unload.setElement(0,0,this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue());
        Unload.setElement(1,1,this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue());
        Unload.setElement(2,2,this.getMaterialValues(LinearPlasticIsotropic.ELASTICITY).doubleValue());
        Unload.setElement(3,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Unload.setElement(4,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Unload.setElement(5,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_MODULUS).doubleValue());
        Unload.setElement(3,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(3,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(4,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(4,5,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(5,3,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(5,4,this.getMaterialValues(LinearPlasticIsotropic.SHEAR_FACTOR).doubleValue());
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
        return this.materialValues;
    }
}