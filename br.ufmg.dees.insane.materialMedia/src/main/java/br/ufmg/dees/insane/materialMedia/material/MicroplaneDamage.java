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
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class representing Material's Von Mises 
 * @author Jamile Fuina
 * @since 01/08/2007
 */

public class MicroplaneDamage implements Material, Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	protected String label;

	/** The values of this Material. */
	protected HashMap<String, Double> materialValues;

	/* The keys for the Map. */
	/** The modulus of elasticity of this Material.*/
	public static final String ELASTICITY = "ELASTICITY";

	/** The modulus of Poisson of this Material.*/
	public static final String POISSON = "POISSON";

	/** Parameter of the volumetric and deviatoric laws in tension, that depends of the used material.*/
	public static final String a1 = "a1";

	/** Parameter of the volumetric and deviatoric laws in tension, that depends of the used material.*/
	public static final String p1 = "p1";

	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public static final String a = "a";

	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public static final String b = "b";

	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public static final String p = "p";

	/** Parameter of the volumetric law in compression, that depends of the used material.*/
	public static final String q = "q";

	/** Parameter of the deviatoric law in compression, that depends of the used material.*/
	public static final String a2 = "a2";

	/** Parameter of the deviatoric law in compression, that depends of the used material.*/
	public static final String p2 = "p2";

	/** Parameter of the tangential law in tension and compression, that depends of the used material.*/
	public static final String a3 = "a3";

	/** Parameter of the tangential law in tension and compression, that depends of the used material.*/
	public static final String p3 = "p3";

	/** Material parameter that defines the deviatoric and tangential elasticity modules.*/
	public static final String No = "No";

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type
	 * to "MicroplaneDamage".
	 */
	public MicroplaneDamage() {
		label = "MicroplaneDamage";
		this.materialValues = new HashMap<String, Double>(12);
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to 
	 * "MicroplaneDamage", and its others parameters.
	 */
	public MicroplaneDamage(double elast, double nu, double a1, double p1, double a, double b, double p, double q, double a2, double p2, double a3, double p3 ) {
		label = "MicroplaneDamage";
		this.materialValues = new HashMap<String, Double>(12);
		this.setMaterialValues(MicroplaneDamage.ELASTICITY, elast);
		this.setMaterialValues(MicroplaneDamage.POISSON, nu);
		this.setMaterialValues(MicroplaneDamage.a1, a1);
		this.setMaterialValues(MicroplaneDamage.p1, p1);
		this.setMaterialValues(MicroplaneDamage.a, a);
		this.setMaterialValues(MicroplaneDamage.b, b);
		this.setMaterialValues(MicroplaneDamage.p, p);
		this.setMaterialValues(MicroplaneDamage.q, q);
		this.setMaterialValues(MicroplaneDamage.a2, a2);
		this.setMaterialValues(MicroplaneDamage.p2, p2);
		this.setMaterialValues(MicroplaneDamage.a3, a3);
		this.setMaterialValues(MicroplaneDamage.p3, p3);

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
		Pt.setElement(0,0,(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue()));
		Pt.setElement(0,1,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(0,2,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(0,3,(this.getMaterialValues(MicroplaneDamage.a1).doubleValue()));
		Pt.setElement(0,4,(this.getMaterialValues(MicroplaneDamage.a2).doubleValue()));
		Pt.setElement(0,5,(this.getMaterialValues(MicroplaneDamage.a3).doubleValue()));
		Pt.setElement(1,0,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(1,1,(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue()));
		Pt.setElement(1,2,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(1,3,(this.getMaterialValues(MicroplaneDamage.p1).doubleValue()));
		Pt.setElement(1,4,(this.getMaterialValues(MicroplaneDamage.p2).doubleValue()));
		Pt.setElement(1,5,(this.getMaterialValues(MicroplaneDamage.p3).doubleValue()));
		Pt.setElement(2,0,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(2,1,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(2,2,(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue()));
		Pt.setElement(2,3,(this.getMaterialValues(MicroplaneDamage.a).doubleValue()));
		Pt.setElement(2,4,(this.getMaterialValues(MicroplaneDamage.b).doubleValue()));
		Pt.setElement(2,5,(this.getMaterialValues(MicroplaneDamage.p).doubleValue()));
		Pt.setElement(3,0,(this.getMaterialValues(MicroplaneDamage.a1).doubleValue()));
		Pt.setElement(3,1,(this.getMaterialValues(MicroplaneDamage.p1).doubleValue()));
		Pt.setElement(3,2,(this.getMaterialValues(MicroplaneDamage.a).doubleValue()));
		Pt.setElement(3,3,this.getShearModulus(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue(),this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(3,4,this.getMaterialValues(MicroplaneDamage.q).doubleValue());
		Pt.setElement(3,5,this.getMaterialValues(MicroplaneDamage.No).doubleValue());
		Pt.setElement(4,0,(this.getMaterialValues(MicroplaneDamage.a2).doubleValue()));
		Pt.setElement(4,1,(this.getMaterialValues(MicroplaneDamage.p2).doubleValue()));
		Pt.setElement(4,2,(this.getMaterialValues(MicroplaneDamage.b).doubleValue()));
		Pt.setElement(4,3,this.getMaterialValues(MicroplaneDamage.q).doubleValue());
		Pt.setElement(4,4,this.getShearModulus(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue(),this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(5,0,(this.getMaterialValues(MicroplaneDamage.a3).doubleValue()));
		Pt.setElement(5,1,(this.getMaterialValues(MicroplaneDamage.p3).doubleValue()));
		Pt.setElement(5,2,(this.getMaterialValues(MicroplaneDamage.p).doubleValue()));
		Pt.setElement(5,3,this.getMaterialValues(MicroplaneDamage.No).doubleValue());
		Pt.setElement(5,5,this.getShearModulus(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue(),this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPt(IMatrix e) {
		IMatrix Pt = new IMatrix(6,6);
//		Pt.setElement(0,0,getPt11(e.getElement(0,0)));
//		Pt.setElement(0,1,getPt12(e.getElement(0,1)));
//		Pt.setElement(0,2,getPt13(e.getElement(0,2)));
//		Pt.setElement(1,0,getPt21(e.getElement(1,0)));
//		Pt.setElement(1,1,getPt22(e.getElement(1,1)));
//		Pt.setElement(1,2,getPt23(e.getElement(1,2)));
//		Pt.setElement(2,0,getPt31(e.getElement(2,0)));
//		Pt.setElement(2,1,getPt32(e.getElement(2,1)));
//		Pt.setElement(2,2,getPt33(e.getElement(2,2)));
//		Pt.setElement(3,3,getPt44(e.getElement(0,1)));
//		Pt.setElement(4,4,getPt55(e.getElement(0,2)));
//		Pt.setElement(5,5,getPt66(e.getElement(1,2)));
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
	 */
	public IMatrix getPs() {
		IMatrix Pt = new IMatrix(6,6);
		Pt.setElement(0,0,(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue()));
		Pt.setElement(0,1,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(0,2,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(0,3,(this.getMaterialValues(MicroplaneDamage.a1).doubleValue()));
		Pt.setElement(0,4,(this.getMaterialValues(MicroplaneDamage.a2).doubleValue()));
		Pt.setElement(0,5,(this.getMaterialValues(MicroplaneDamage.a3).doubleValue()));
		Pt.setElement(1,0,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(1,1,(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue()));
		Pt.setElement(1,2,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(1,3,(this.getMaterialValues(MicroplaneDamage.p1).doubleValue()));
		Pt.setElement(1,4,(this.getMaterialValues(MicroplaneDamage.p2).doubleValue()));
		Pt.setElement(1,5,(this.getMaterialValues(MicroplaneDamage.p3).doubleValue()));
		Pt.setElement(2,0,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(2,1,(this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(2,2,(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue()));
		Pt.setElement(2,3,(this.getMaterialValues(MicroplaneDamage.a).doubleValue()));
		Pt.setElement(2,4,(this.getMaterialValues(MicroplaneDamage.b).doubleValue()));
		Pt.setElement(2,5,(this.getMaterialValues(MicroplaneDamage.p).doubleValue()));
		Pt.setElement(3,0,(this.getMaterialValues(MicroplaneDamage.a1).doubleValue()));
		Pt.setElement(3,1,(this.getMaterialValues(MicroplaneDamage.p1).doubleValue()));
		Pt.setElement(3,2,(this.getMaterialValues(MicroplaneDamage.a).doubleValue()));
		Pt.setElement(3,3,this.getShearModulus(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue(),this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(3,4,this.getMaterialValues(MicroplaneDamage.q).doubleValue());
		Pt.setElement(3,5,this.getMaterialValues(MicroplaneDamage.No).doubleValue());
		Pt.setElement(4,0,(this.getMaterialValues(MicroplaneDamage.a2).doubleValue()));
		Pt.setElement(4,1,(this.getMaterialValues(MicroplaneDamage.p2).doubleValue()));
		Pt.setElement(4,2,(this.getMaterialValues(MicroplaneDamage.b).doubleValue()));
		Pt.setElement(4,3,this.getMaterialValues(MicroplaneDamage.q).doubleValue());
		Pt.setElement(4,4,this.getShearModulus(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue(),this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Pt.setElement(5,0,(this.getMaterialValues(MicroplaneDamage.a3).doubleValue()));
		Pt.setElement(5,1,(this.getMaterialValues(MicroplaneDamage.p3).doubleValue()));
		Pt.setElement(5,2,(this.getMaterialValues(MicroplaneDamage.p).doubleValue()));
		Pt.setElement(5,3,this.getMaterialValues(MicroplaneDamage.No).doubleValue());
		Pt.setElement(5,5,this.getShearModulus(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue(),this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPs(IMatrix e) {
		IMatrix Pt = new IMatrix(6,6);
//		Pt.setElement(0,0,getPs11(e.getElement(0,0)));
//		Pt.setElement(0,1,getPs12(e.getElement(0,1)));
//		Pt.setElement(0,2,getPs13(e.getElement(0,2)));
//		Pt.setElement(1,0,getPs21(e.getElement(1,0)));
//		Pt.setElement(1,1,getPs22(e.getElement(1,1)));
//		Pt.setElement(1,2,getPs23(e.getElement(1,2)));
//		Pt.setElement(2,0,getPs31(e.getElement(2,0)));
//		Pt.setElement(2,1,getPs32(e.getElement(2,1)));
//		Pt.setElement(2,2,getPs33(e.getElement(2,2)));
//		Pt.setElement(3,3,getPt44(e.getElement(0,1)));
//		Pt.setElement(4,4,getPt55(e.getElement(0,2)));
//		Pt.setElement(5,5,getPt66(e.getElement(1,2)));
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
	 */
	public IMatrix getUnload() {
		IMatrix Unload = new IMatrix(6,6);
		Unload.setElement(0,0,this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue());
		Unload.setElement(1,1,this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue());
		Unload.setElement(2,2,this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue());
		Unload.setElement(3,3,this.getShearModulus(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue(),this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Unload.setElement(4,4,this.getShearModulus(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue(),this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));
		Unload.setElement(5,5,this.getShearModulus(this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue(),this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()));        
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
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getTangComposedProperties(double, double,br.ufmg.dees.insane.util.IVector)
	 */
	public IMatrix getTangComposedProperties(double ev, double ed, IVector es) {
		IMatrix TCP = new IMatrix(6,6);
		TCP.setElement(0,0,getEvTan(ev));
		TCP.setElement(1,1,getEvTan(ev));
		TCP.setElement(2,2,getEvTan(ev));
		TCP.setElement(3,3,getEdTan(ed));
		TCP.setElement(4,4,getEdTan(ed));
		TCP.setElement(5,5,getEdTan(ed));
		TCP.setElement(0,3,getEtTan(es));
		TCP.setElement(1,4,getEtTan(es));
		TCP.setElement(2,5,getEtTan(es));
		return TCP;		
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getEvo()
	 */
	public double getEvo() {        
		return (this.getMaterialValues(MicroplaneDamage.ELASTICITY).doubleValue()/(1.0 - 2.0 * this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue())); 
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getEdo()
	 */
	public double getEdo() {        
		return (this.getMaterialValues(MicroplaneDamage.No).doubleValue() * this.getEvo()); 
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getEto()
	 */
	public double getEto() {        
		return ((this.getEvo()/3.0) * (5.0 * (1.0 - 2.0 * this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue())/(1.0 + this.getMaterialValues(MicroplaneDamage.POISSON).doubleValue()) - 2.0 * this.getMaterialValues(MicroplaneDamage.No).doubleValue())); 
	}

	/** 
	 * Returns the volumetric tangent module.
	 * @return The volumetric tangent module.
	 */
	private double getEvTan(double ev) {
		double EvTan=0.0;        
		// tension
		if ( ev >= 0 )
		{
			double A = Math.pow(ev/this.getMaterialValues(MicroplaneDamage.a1).doubleValue(),this.getMaterialValues(MicroplaneDamage.p1).doubleValue());
			EvTan = this.getEvo() * (Math.exp(-A) - Math.exp(-A) * A * this.getMaterialValues(MicroplaneDamage.p1).doubleValue()); 
		} 
		// compression
		if ( ev < 0 )
		{
			double A1 = Math.pow(1-ev/this.getMaterialValues(MicroplaneDamage.a).doubleValue(),-this.getMaterialValues(MicroplaneDamage.p).doubleValue());
			double A2 = Math.pow(1-ev/this.getMaterialValues(MicroplaneDamage.a).doubleValue(),-this.getMaterialValues(MicroplaneDamage.p).doubleValue()-1.0);
			double B1 = Math.pow(-ev/this.getMaterialValues(MicroplaneDamage.b).doubleValue(),this.getMaterialValues(MicroplaneDamage.q).doubleValue());
			double B2 = Math.pow(-ev/this.getMaterialValues(MicroplaneDamage.b).doubleValue(),this.getMaterialValues(MicroplaneDamage.q).doubleValue()-1.0);
			EvTan = this.getEvo() * (A1 - B1 +  this.getMaterialValues(MicroplaneDamage.p).doubleValue() * ev/this.getMaterialValues(MicroplaneDamage.a).doubleValue() * A2 + this.getMaterialValues(MicroplaneDamage.q).doubleValue() * ev/this.getMaterialValues(MicroplaneDamage.b).doubleValue() * B2); 
		} 
		return EvTan;
	}

	/** 
	 * Returns the deviatoric tangent module.
	 * @return The deviatoric tangent module.
	 */
	private double getEdTan(double ed) {
		double EdTan=0.0;        
		// tension
		if ( ed >= 0 )
		{
			double A = Math.pow(ed/this.getMaterialValues(MicroplaneDamage.a1).doubleValue(),this.getMaterialValues(MicroplaneDamage.p1).doubleValue());
			EdTan = this.getEdo() * (Math.exp(-A) - Math.exp(-A) * A * this.getMaterialValues(MicroplaneDamage.p1).doubleValue()); 
		} 
		// compression
		if ( ed < 0 )
		{
			double A = Math.pow(ed/this.getMaterialValues(MicroplaneDamage.a2).doubleValue(),this.getMaterialValues(MicroplaneDamage.p2).doubleValue());
			EdTan = this.getEdo() * (Math.exp(-A) - Math.exp(-A) * A * this.getMaterialValues(MicroplaneDamage.p2).doubleValue());  
		} 
		return EdTan;
	}

	/** 
	 * Returns the tangential tangent module.
	 * @return The tangential tangent module.
	 */
	private double getEtTan(IVector es) {
		double EtTan=0.0;
		double  gama = Math.sqrt(es.getElement(0) * es.getElement(0) + es.getElement(1) * es.getElement(1) + es.getElement(2) * es.getElement(2));     
		double A = Math.pow(gama/this.getMaterialValues(MicroplaneDamage.a3).doubleValue(),this.getMaterialValues(MicroplaneDamage.p3).doubleValue());
		EtTan = this.getEto() * (Math.exp(-A) - Math.exp(-A) * A * this.getMaterialValues(MicroplaneDamage.p3).doubleValue()); 	
		return EtTan;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getSecComposedProperties(double, double, br.ufmg.dees.insane.util.IVector)
	 */
	public IMatrix getSecComposedProperties(double ev, double ed, IVector es) {
		IMatrix SCP = new IMatrix(6,6);
		SCP.setElement(0,0,getEvSec(ev));
		SCP.setElement(1,1,getEvSec(ev));
		SCP.setElement(2,2,getEvSec(ev));
		SCP.setElement(3,3,getEdSec(ed));
		SCP.setElement(4,4,getEdSec(ed));
		SCP.setElement(5,5,getEdSec(ed));
		SCP.setElement(0,3,getEtSec(es));
		SCP.setElement(1,4,getEtSec(es));
		SCP.setElement(2,5,getEtSec(es));
		return SCP;		
	}

	/** 
	 * Returns the volumetric secant module.
	 * @return The volumetric secant module.
	 */
	private double getEvSec(double ev) {
		double EvSec=0.0;        
		// tension
		if ( ev >= 0 )
		{
			double A = Math.pow(ev/this.getMaterialValues(MicroplaneDamage.a1).doubleValue(),this.getMaterialValues(MicroplaneDamage.p1).doubleValue());
			EvSec = this.getEvo() * Math.exp(-A); 
		} 
		// compression
		if ( ev < 0 )
		{
			double A1 = Math.pow(1-ev/this.getMaterialValues(MicroplaneDamage.a).doubleValue(),-this.getMaterialValues(MicroplaneDamage.p).doubleValue());
			double B1 = Math.pow(-ev/this.getMaterialValues(MicroplaneDamage.b).doubleValue(),this.getMaterialValues(MicroplaneDamage.q).doubleValue());
			EvSec = this.getEvo() * (A1 - B1); 
		} 
		return EvSec;
	}

	/** 
	 * Returns the deviatoric secant module.
	 * @return The deviatoric secant module.
	 */
	private double getEdSec(double ed) {
		double EdSec=0.0;        
		// tension
		if ( ed >= 0 )
		{
			double A = Math.pow(ed/this.getMaterialValues(MicroplaneDamage.a1).doubleValue(),this.getMaterialValues(MicroplaneDamage.p1).doubleValue());
			EdSec = this.getEdo() * Math.exp(-A); 
		} 
		// compression
		if ( ed < 0 )
		{
			double A = Math.pow(ed/this.getMaterialValues(MicroplaneDamage.a2).doubleValue(),this.getMaterialValues(MicroplaneDamage.p2).doubleValue());
			EdSec = this.getEdo() * Math.exp(-A);  
		} 
		return EdSec;
	}

	/** 
	 * Returns the tangential secant module.
	 * @return The tangential secant module.
	 */
	private double getEtSec(IVector es) {
		double EtSec=0.0;
		double  gama = Math.sqrt(es.getElement(0) * es.getElement(0) + es.getElement(1) * es.getElement(1) + es.getElement(2) * es.getElement(2));     
		double A = Math.pow(gama/this.getMaterialValues(MicroplaneDamage.a3).doubleValue(),this.getMaterialValues(MicroplaneDamage.p3).doubleValue());
		EtSec = this.getEto() * Math.exp(-A); 	
		return EtSec;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnlComposedProperties(double, double, br.ufmg.dees.insane.util.IVector)
	 */
	public IMatrix getUnlComposedProperties(double ev, double ed, IVector es) {
		IMatrix UCP = new IMatrix(6,6);
		UCP.setElement(0,0,getEvUnl(ev));
		UCP.setElement(1,1,getEvUnl(ev));
		UCP.setElement(2,2,getEvUnl(ev));
		UCP.setElement(3,3,getEdUnl(ed));
		UCP.setElement(4,4,getEdUnl(ed));
		UCP.setElement(5,5,getEdUnl(ed));
		UCP.setElement(0,3,getEtUnl(es));
		UCP.setElement(1,4,getEtUnl(es));
		UCP.setElement(2,5,getEtUnl(es));
		return UCP;		
	}

	/** 
	 * Returns the volumetric unloading module.
	 * @return The volumetric unloading module.
	 */
	private double getEvUnl(double ev) {
		double EvUnl=0.0;        
		// tension
		if ( ev >= 0 )
		{
			EvUnl = this.getEvSec(ev); 
		} 
		// compression
		if ( ev < 0 )
		{
			EvUnl = this.getEvo(); 
		} 
		return EvUnl;
	}

	/** 
	 * Returns the deviatoric unloading module.
	 * @return The deviatoric unloading module.
	 */
	private double getEdUnl(double ed) {
		double EdUnl=0.0;        
		// tension
		if ( ed >= 0 )
		{
			EdUnl = this.getEdSec(ed);
		} 
		// compression
		if ( ed < 0 )
		{
			EdUnl = this.getEdo();
		} 
		return EdUnl;
	}

	/** 
	 * Returns the tangential unloading module.
	 * @return The tangential unloading module.
	 */
	private double getEtUnl(IVector es) {
		double EtUnl=0.0;
		EtUnl = this.getEto();
		return EtUnl;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#volDamageGrad(double)
	 */
	public double volDamageGrad(double ev) {
		double volGrad=0.0;        
		// tension
		if ( ev >= 0 )
		{
			double A = Math.pow(ev/this.getMaterialValues(MicroplaneDamage.a1).doubleValue(),this.getMaterialValues(MicroplaneDamage.p1).doubleValue());
			volGrad = Math.exp(-A)* Math.pow(1.0/this.getMaterialValues(MicroplaneDamage.a1).doubleValue(),this.getMaterialValues(MicroplaneDamage.p1).doubleValue()) * Math.pow(ev,this.getMaterialValues(MicroplaneDamage.p1).doubleValue()-1.0) * this.getMaterialValues(MicroplaneDamage.p1).doubleValue(); 
		} 
		// compression
		if ( ev < 0 )
		{
			double A2 = Math.pow(1-ev/this.getMaterialValues(MicroplaneDamage.a).doubleValue(),-this.getMaterialValues(MicroplaneDamage.p).doubleValue()-1.0);
			double B2 = Math.pow(-ev/this.getMaterialValues(MicroplaneDamage.b).doubleValue(),this.getMaterialValues(MicroplaneDamage.q).doubleValue()-1.0);
			volGrad = (A2 * this.getMaterialValues(MicroplaneDamage.p).doubleValue()/this.getMaterialValues(MicroplaneDamage.a).doubleValue()) - (B2 * this.getMaterialValues(MicroplaneDamage.q).doubleValue()/this.getMaterialValues(MicroplaneDamage.b).doubleValue());
		} 
		return volGrad;
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#devDamageGrad(double)
	 */
	public double devDamageGrad(double ed) { 
		double devGrad=0.0;        
		// tension
		if ( ed >= 0 )
		{
			double A = Math.pow(ed/this.getMaterialValues(MicroplaneDamage.a1).doubleValue(),this.getMaterialValues(MicroplaneDamage.p1).doubleValue());
			devGrad = Math.exp(-A)* Math.pow(1.0/this.getMaterialValues(MicroplaneDamage.a1).doubleValue(),this.getMaterialValues(MicroplaneDamage.p1).doubleValue()) * Math.pow(ed,this.getMaterialValues(MicroplaneDamage.p1).doubleValue()-1.0) * this.getMaterialValues(MicroplaneDamage.p1).doubleValue(); 
		} 
		// compression
		if ( ed < 0 )
		{
			double A = Math.pow(ed/this.getMaterialValues(MicroplaneDamage.a2).doubleValue(),this.getMaterialValues(MicroplaneDamage.p2).doubleValue());
			devGrad = Math.exp(-A)* Math.pow(1.0/this.getMaterialValues(MicroplaneDamage.a2).doubleValue(),this.getMaterialValues(MicroplaneDamage.p2).doubleValue()) * Math.pow(ed,this.getMaterialValues(MicroplaneDamage.p2).doubleValue()-1.0) * this.getMaterialValues(MicroplaneDamage.p2).doubleValue(); 
		} 
		return devGrad;
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#shearDamageGrad(double)
	 */
	public double shearDamageGrad(IVector es) { 
		double shearGrad = 0.0;
		double  gama = Math.sqrt(es.getElement(0) * es.getElement(0) + es.getElement(1) * es.getElement(1) + es.getElement(2) * es.getElement(2));     
		double A = Math.pow(gama/this.getMaterialValues(MicroplaneDamage.a3).doubleValue(),this.getMaterialValues(MicroplaneDamage.p3).doubleValue());
		shearGrad = Math.exp(-A)* Math.pow(1.0/this.getMaterialValues(MicroplaneDamage.a3).doubleValue(),this.getMaterialValues(MicroplaneDamage.p3).doubleValue()) * Math.pow(gama,this.getMaterialValues(MicroplaneDamage.p3).doubleValue()-1.0) * this.getMaterialValues(MicroplaneDamage.p3).doubleValue();
		return shearGrad;
	}

}