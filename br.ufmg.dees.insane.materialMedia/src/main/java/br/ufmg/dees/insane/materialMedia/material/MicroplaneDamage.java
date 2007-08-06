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

/** A class representing Material's Von Mises 
 * @author Jamile Fuina
 * @since 01/08/2007
 */
public class MicroplaneDamage implements Material, Serializable {
	
	private static final long serialVersionUID = 1L;
	
	/** The tolerance used to verify damage.*/ 
    private double MD_TOL = 1.0e-6;
    
    /** The damage multiplier that represents the history parameter of the damage loading function.*/ 
    private double kv;    
    
	/** The label of this Material.*/
	protected String label;
    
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
		label = "MicroplaneDamage";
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
    protected double getShearModulus(double E,double nu){
    	double shearModulus = E / (2.0 *(1.0 + nu));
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
        Pt.setElement(3,3,this.getShearModulus(this.getMaterialValues(this.ELASTICITY).doubleValue(),this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(3,4,this.getMaterialValues(this.q).doubleValue());
        Pt.setElement(4,0,(this.getMaterialValues(this.a2).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(this.p2).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(this.b).doubleValue()));
        Pt.setElement(4,3,this.getMaterialValues(this.q).doubleValue());
        Pt.setElement(4,4,this.getShearModulus(this.getMaterialValues(this.ELASTICITY).doubleValue(),this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(5,0,(this.getMaterialValues(this.a3).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(this.p3).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(this.p).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus(this.getMaterialValues(this.ELASTICITY).doubleValue(),this.getMaterialValues(this.POISSON).doubleValue()));
        return Pt;
    }
    
    //COCHAMBRO
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPt(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
//        Pt.setElement(0,0,getPt11(e.getElement(0,0)));
//        Pt.setElement(0,1,getPt12(e.getElement(0,1)));
//        Pt.setElement(0,2,getPt13(e.getElement(0,2)));
//        Pt.setElement(1,0,getPt21(e.getElement(1,0)));
//        Pt.setElement(1,1,getPt22(e.getElement(1,1)));
//        Pt.setElement(1,2,getPt23(e.getElement(1,2)));
//        Pt.setElement(2,0,getPt31(e.getElement(2,0)));
//        Pt.setElement(2,1,getPt32(e.getElement(2,1)));
//        Pt.setElement(2,2,getPt33(e.getElement(2,2)));
//        Pt.setElement(3,3,getPt44(e.getElement(0,1)));
//        Pt.setElement(4,4,getPt55(e.getElement(0,2)));
//        Pt.setElement(5,5,getPt66(e.getElement(1,2)));
        return Pt;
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
        Pt.setElement(3,3,this.getShearModulus(this.getMaterialValues(this.ELASTICITY).doubleValue(),this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(3,4,this.getMaterialValues(this.q).doubleValue());
        Pt.setElement(4,0,(this.getMaterialValues(this.a2).doubleValue()));
        Pt.setElement(4,1,(this.getMaterialValues(this.p2).doubleValue()));
        Pt.setElement(4,2,(this.getMaterialValues(this.b).doubleValue()));
        Pt.setElement(4,3,this.getMaterialValues(this.q).doubleValue());
        Pt.setElement(4,4,this.getShearModulus(this.getMaterialValues(this.ELASTICITY).doubleValue(),this.getMaterialValues(this.POISSON).doubleValue()));
        Pt.setElement(5,0,(this.getMaterialValues(this.a3).doubleValue()));
        Pt.setElement(5,1,(this.getMaterialValues(this.p3).doubleValue()));
        Pt.setElement(5,2,(this.getMaterialValues(this.p).doubleValue()));
        Pt.setElement(5,5,this.getShearModulus(this.getMaterialValues(this.ELASTICITY).doubleValue(),this.getMaterialValues(this.POISSON).doubleValue()));
        return Pt;
    }
    
    //COCHAMBRO
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPs(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
//        Pt.setElement(0,0,getPs11(e.getElement(0,0)));
//        Pt.setElement(0,1,getPs12(e.getElement(0,1)));
//        Pt.setElement(0,2,getPs13(e.getElement(0,2)));
//        Pt.setElement(1,0,getPs21(e.getElement(1,0)));
//        Pt.setElement(1,1,getPs22(e.getElement(1,1)));
//        Pt.setElement(1,2,getPs23(e.getElement(1,2)));
//        Pt.setElement(2,0,getPs31(e.getElement(2,0)));
//        Pt.setElement(2,1,getPs32(e.getElement(2,1)));
//        Pt.setElement(2,2,getPs33(e.getElement(2,2)));
//        Pt.setElement(3,3,getPt44(e.getElement(0,1)));
//        Pt.setElement(4,4,getPt55(e.getElement(0,2)));
//        Pt.setElement(5,5,getPt66(e.getElement(1,2)));
        return Pt;
    }
    
 
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
     */
    public IMatrix getUnload() {
        IMatrix Unload = new IMatrix(6,6);
        Unload.setElement(0,0,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Unload.setElement(1,1,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Unload.setElement(2,2,this.getMaterialValues(this.ELASTICITY).doubleValue());
        Unload.setElement(3,3,this.getShearModulus(this.getMaterialValues(this.ELASTICITY).doubleValue(),this.getMaterialValues(this.POISSON).doubleValue()));
        Unload.setElement(4,4,this.getShearModulus(this.getMaterialValues(this.ELASTICITY).doubleValue(),this.getMaterialValues(this.POISSON).doubleValue()));
        Unload.setElement(5,5,this.getShearModulus(this.getMaterialValues(this.ELASTICITY).doubleValue(),this.getMaterialValues(this.POISSON).doubleValue()));        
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
		IMatrix PtVol = new IMatrix(6,6);
		PtVol.setElement(0,0,getEvTan((e.getElement(0,0)+ e.getElement(1,1)+e.getElement(2,2))/3.0));
		PtVol.setElement(0,1,(this.getMaterialValues(this.POISSON).doubleValue()));
        PtVol.setElement(0,2,(this.getMaterialValues(this.POISSON).doubleValue()));
        PtVol.setElement(0,3,(this.getMaterialValues(this.a1).doubleValue()));
		PtVol.setElement(1,0,(this.getMaterialValues(this.POISSON).doubleValue()));
		PtVol.setElement(0,0,getEvTan((e.getElement(0,0)+ e.getElement(1,1)+e.getElement(2,2))/3.0));
        PtVol.setElement(1,2,(this.getMaterialValues(this.POISSON).doubleValue()));
		PtVol.setElement(1,3,(this.getMaterialValues(this.p1).doubleValue()));
		PtVol.setElement(2,0,(this.getMaterialValues(this.POISSON).doubleValue()));
		PtVol.setElement(2,1,(this.getMaterialValues(this.POISSON).doubleValue()));
		PtVol.setElement(0,0,getEvTan((e.getElement(0,0)+ e.getElement(1,1)+e.getElement(2,2))/3.0));
        PtVol.setElement(2,3,(this.getMaterialValues(this.a).doubleValue()));
		PtVol.setElement(2,4,(this.getMaterialValues(this.b).doubleValue()));
		PtVol.setElement(2,5,(this.getMaterialValues(this.p).doubleValue()));
		PtVol.setElement(3,0,(this.getMaterialValues(this.a1).doubleValue()));
		PtVol.setElement(3,1,(this.getMaterialValues(this.p1).doubleValue()));
		PtVol.setElement(3,2,(this.getMaterialValues(this.a).doubleValue()));
		PtVol.setElement(3,3,this.getShearModulus(this.getEvTan((e.getElement(0,0)+ e.getElement(1,1)+e.getElement(2,2))/3.0),this.getMaterialValues(this.POISSON).doubleValue()));
		PtVol.setElement(3,4,this.getMaterialValues(this.q).doubleValue());
		PtVol.setElement(4,2,(this.getMaterialValues(this.b).doubleValue()));
		PtVol.setElement(4,3,this.getMaterialValues(this.q).doubleValue());
		PtVol.setElement(3,3,this.getShearModulus(this.getEvTan((e.getElement(0,0)+ e.getElement(1,1)+e.getElement(2,2))/3.0),this.getMaterialValues(this.POISSON).doubleValue()));
		PtVol.setElement(5,2,(this.getMaterialValues(this.p).doubleValue()));
		PtVol.setElement(3,3,this.getShearModulus(this.getEvTan((e.getElement(0,0)+ e.getElement(1,1)+e.getElement(2,2))/3.0),this.getMaterialValues(this.POISSON).doubleValue()));
        return PtVol;
	}
	
	private double getEvTan(double ev) {
        double EvTan=0;
        if (kv >= MD_TOL)  // check loading
       	{
        	// tension
        	if ( ev > 0 )
        	{
        		double A = Math.pow(kv/this.getMaterialValues(this.a1).doubleValue(),this.getMaterialValues(this.p1).doubleValue());
        		EvTan = this.getMaterialValues(this.ELASTICITY).doubleValue() * (Math.exp(-A) * Math.pow(1.0/this.getMaterialValues(this.a1).doubleValue(),this.getMaterialValues(this.p1).doubleValue())* this.getMaterialValues(this.p1).doubleValue() * Math.pow(kv,this.getMaterialValues(this.p1).doubleValue()-1.0)); 
        	} 
        	// compression
       	}
        return EvTan;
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
