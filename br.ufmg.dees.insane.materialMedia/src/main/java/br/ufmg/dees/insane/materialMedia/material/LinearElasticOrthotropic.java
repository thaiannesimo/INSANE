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

/** A class representing LinearElasticOrthotropic
 * @author CENOURA!!!
 * @since 04/05/2005
 */
public class LinearElasticOrthotropic implements Material {

    /** The label of this Material.*/
	protected String label;
    	
	/** The values of this Material. */
	protected HashMap<String, Double> materialValues;
	
	/** The keys for the Map. */
    /** The modulus of elasticity11 of this Material.*/
	public static final String ELASTICITY11 = "ELASTICITY11";
	
	/** The modulus of elasticity2 of this Material.*/
	public static final String ELASTICITY22 = "ELASTICITY22";
	
	/** The modulus of elasticity33 of this Material.*/
	public static final String ELASTICITY33 = "ELASTICITY33";
	
	/** The modulus of Poisson of this Material.*/
	public static final String POISSON12 = "POISSON12";
	
	/** The modulus of Poisson of this Material.*/
	public static final String POISSON13 = "POISSON13";
	
	/** The modulus of Poisson of this Material.*/
	public static final String POISSON23 = "POISSON23";

	/** The coefficient of thermal expansion of this Material. */
	public static final String THERMAL_COEFF = "THERMAL_COEFF";
	
	/** The shear correction coefficient of this Material. */
    public static final String SHEAR_FACTOR = "SHEAR_FACTOR";
    	
	/**Constructs a Linear Elastic Orthotropic Material and sets its type to "LinearElasticOrthotropic" and its shear factor to 1.*/
	public LinearElasticOrthotropic()
	{
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(4);
		this.setMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR, 1.0);
	}
	
	/**Constructs a Linear Elastic Orthotropic Material and sets its type to "Linear Elastic Orthotropic", its elasticity 11, 22 and 33 modulus to elast 11, 22 and 33 and its poisson ratio 12, 13 and 23 to ni 12, 13 and 23 and its shear factor to 1.*/
	public LinearElasticOrthotropic(double elast11, double elast22, double elast33, double ni12, double ni13, double ni23)
	{
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(6);
		this.setMaterialValues(LinearElasticOrthotropic.ELASTICITY11, elast11);
		this.setMaterialValues(LinearElasticOrthotropic.ELASTICITY22, elast22);
		this.setMaterialValues(LinearElasticOrthotropic.ELASTICITY33, elast33);
		this.setMaterialValues(LinearElasticOrthotropic.POISSON12, ni12);
		this.setMaterialValues(LinearElasticOrthotropic.POISSON13, ni13);
		this.setMaterialValues(LinearElasticOrthotropic.POISSON23, ni23);
		this.setMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR, 1.0);
	}
	
	/**Constructs a Linear Elastic Orthotropic Material and sets its type to "Linear Elastic Orthotropic", its elasticity 11, 22 and 33 modulus to elast 11, 22 and 33, its poisson ratio 12, 13 and 23 to ni 12, 13 and 23, and its THERMAL_COEFF and its shear factor to 1.*/
	public LinearElasticOrthotropic(double elast11, double elast22, double elast33, double ni12, double ni13, double ni23, double shearfactor)
	{
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(7);
		this.setMaterialValues(LinearElasticOrthotropic.ELASTICITY11, elast11);
		this.setMaterialValues(LinearElasticOrthotropic.ELASTICITY22, elast22);
		this.setMaterialValues(LinearElasticOrthotropic.ELASTICITY33, elast33);
		this.setMaterialValues(LinearElasticOrthotropic.POISSON12, ni12);
		this.setMaterialValues(LinearElasticOrthotropic.POISSON13, ni13);
		this.setMaterialValues(LinearElasticOrthotropic.POISSON23, ni23);
		this.setMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR, shearfactor);
	}
	
	/**Constructs a Linear Elastic Orthotropic Material and sets its type to "Linear Elastic Orthotropic", its elasticity 11, 22 and 33 modulus to elast 11, 22 and 33, its poisson ratio 12, 13 and 23 to ni 12, 13 and 23, and its THERMAL_COEFF and SHEAR_FACTOR.*/
	public LinearElasticOrthotropic(double elast11, double elast22, double elast33, double ni12, double ni13, double ni23, double thermalcoeff, double shearfactor)
	{
		this.label = "LinearElasticOrthotropic";
		this.materialValues = new HashMap<String, Double>(7);
		this.setMaterialValues(LinearElasticOrthotropic.ELASTICITY11, elast11);
		this.setMaterialValues(LinearElasticOrthotropic.ELASTICITY22, elast22);
		this.setMaterialValues(LinearElasticOrthotropic.ELASTICITY33, elast33);
		this.setMaterialValues(LinearElasticOrthotropic.POISSON12, ni12);
		this.setMaterialValues(LinearElasticOrthotropic.POISSON13, ni13);
		this.setMaterialValues(LinearElasticOrthotropic.POISSON23, ni23);
		this.setMaterialValues(LinearElasticOrthotropic.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR, shearfactor);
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
        Pt.setElement(0,0,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue());
        Pt.setElement(0,1,this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue());
        Pt.setElement(1,1,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue());
        Pt.setElement(1,2,this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue());
        Pt.setElement(2,2,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue());
        Pt.setElement(3,3,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue())));
        Pt.setElement(4,4,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue())));
        Pt.setElement(5,5,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue())));
        Pt.setElement(3,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        return Pt;
     }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPt(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue());
        Pt.setElement(0,1,this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue());
        Pt.setElement(1,1,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue());
        Pt.setElement(1,2,this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue());
        Pt.setElement(2,2,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue());
        Pt.setElement(3,3,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue())));
        Pt.setElement(4,4,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue())));
        Pt.setElement(5,5,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue())));
        Pt.setElement(3,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
     */
    public IMatrix getPs() {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue());
        Pt.setElement(0,1,this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue());
        Pt.setElement(1,1,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue());
        Pt.setElement(1,2,this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue());
        Pt.setElement(2,2,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue());
        Pt.setElement(3,3,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue())));
        Pt.setElement(4,4,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue())));
        Pt.setElement(5,5,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue())));
        Pt.setElement(3,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPs(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue());
        Pt.setElement(0,1,this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue());
        Pt.setElement(1,1,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue());
        Pt.setElement(1,2,this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue());
        Pt.setElement(2,2,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue());
        Pt.setElement(3,3,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue())));
        Pt.setElement(4,4,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue())));
        Pt.setElement(5,5,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue())));
        Pt.setElement(3,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(3,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(4,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Pt.setElement(5,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
     */
    public IMatrix getUnload() {
        IMatrix Unload = new IMatrix(6,6);
        Unload.setElement(0,0,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue());
        Unload.setElement(1,1,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue());
        Unload.setElement(2,2,this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue());
        Unload.setElement(3,3,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON12).doubleValue())));
        Unload.setElement(4,4,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY11).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON13).doubleValue())));
        Unload.setElement(5,5,(this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()*this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())/((this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY22).doubleValue()+this.getMaterialValues(LinearElasticOrthotropic.ELASTICITY33).doubleValue())*(1+this.getMaterialValues(LinearElasticOrthotropic.POISSON23).doubleValue())));
        Unload.setElement(3,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(3,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(4,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(4,5,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(5,3,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
        Unload.setElement(5,4,this.getMaterialValues(LinearElasticOrthotropic.SHEAR_FACTOR).doubleValue());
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