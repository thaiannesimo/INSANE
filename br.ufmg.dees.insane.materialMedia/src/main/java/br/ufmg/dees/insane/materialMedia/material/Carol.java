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
 * A class representing Carol's material.
 * @author Jamile Fuina
 * @since 07/11/2007
 */
public class Carol extends MicroplaneDamageMaterial {

	private static final long serialVersionUID = 1L;
	
	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "Carol".
	 */
	public Carol() {
		label = "Carol";
		this.materialValues = new HashMap<String, Double>(15);
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "MicroplaneDamage", and its others parameters.
	 */
	public Carol(double elast, double nu, double a1, double p1, double a, double b, double p, double q, double a2, double p2, double a3, double p3, double etaO, double ka, double a30) {
		label = "Kuhl";
		this.materialValues = new HashMap<String, Double>(15);
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(MicroplaneMaterial.etaO, etaO);
		this.setMaterialValues(MicroplaneMaterial.a, a);
		this.setMaterialValues(MicroplaneMaterial.b, b);
		this.setMaterialValues(MicroplaneMaterial.p, p);
		this.setMaterialValues(MicroplaneMaterial.q, q);
		this.setMaterialValues(MicroplaneMaterial.a1, a1);
		this.setMaterialValues(MicroplaneMaterial.p1, p1);
		this.setMaterialValues(MicroplaneMaterial.a2, a2);
		this.setMaterialValues(MicroplaneMaterial.p2, p2);
		this.setMaterialValues(MicroplaneMaterial.p3, p3);
		this.setMaterialValues(MicroplaneMaterial.ka, ka);
		this.setMaterialValues(MicroplaneMaterial.a30, a30);
		
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt()
	 */
	public IMatrix getPt() {
		IMatrix Pt = new IMatrix(6,6);
		Pt.setZero();
		Pt.setElement(0,0,(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		Pt.setElement(0,1,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(0,2,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(0,3,(this.getMaterialValues(MicroplaneMaterial.a1).doubleValue()));
		Pt.setElement(0,4,(this.getMaterialValues(MicroplaneMaterial.a2).doubleValue()));
		Pt.setElement(0,5,(this.getMaterialValues(MicroplaneMaterial.a30).doubleValue()));
		Pt.setElement(1,0,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(1,1,(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		Pt.setElement(1,2,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(1,3,(this.getMaterialValues(MicroplaneMaterial.p1).doubleValue()));
		Pt.setElement(1,4,(this.getMaterialValues(MicroplaneMaterial.p2).doubleValue()));
		Pt.setElement(1,5,(this.getMaterialValues(MicroplaneMaterial.p3).doubleValue()));
		Pt.setElement(2,0,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(2,1,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(2,2,(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		Pt.setElement(2,3,(this.getMaterialValues(MicroplaneMaterial.a).doubleValue()));
		Pt.setElement(2,4,(this.getMaterialValues(MicroplaneMaterial.b).doubleValue()));
		Pt.setElement(2,5,(this.getMaterialValues(MicroplaneMaterial.p).doubleValue()));
		Pt.setElement(3,0,(this.getMaterialValues(MicroplaneMaterial.a1).doubleValue()));
		Pt.setElement(3,1,(this.getMaterialValues(MicroplaneMaterial.p1).doubleValue()));
		Pt.setElement(3,2,(this.getMaterialValues(MicroplaneMaterial.a).doubleValue()));
		Pt.setElement(3,3,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(3,4,this.getMaterialValues(MicroplaneMaterial.q).doubleValue());
		Pt.setElement(3,5,this.getMaterialValues(MicroplaneMaterial.etaO).doubleValue());
		Pt.setElement(4,0,(this.getMaterialValues(MicroplaneMaterial.a2).doubleValue()));
		Pt.setElement(4,1,(this.getMaterialValues(MicroplaneMaterial.p2).doubleValue()));
		Pt.setElement(4,2,(this.getMaterialValues(MicroplaneMaterial.b).doubleValue()));
		Pt.setElement(4,3,this.getMaterialValues(MicroplaneMaterial.q).doubleValue());
		Pt.setElement(4,4,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(4,5,(this.getMaterialValues(MicroplaneMaterial.ka).doubleValue()));
		Pt.setElement(5,0,(this.getMaterialValues(MicroplaneMaterial.a30).doubleValue()));
		Pt.setElement(5,1,(this.getMaterialValues(MicroplaneMaterial.p3).doubleValue()));
		Pt.setElement(5,2,(this.getMaterialValues(MicroplaneMaterial.p).doubleValue()));
		Pt.setElement(5,3,(this.getMaterialValues(MicroplaneMaterial.etaO).doubleValue()));
		Pt.setElement(5,4,(this.getMaterialValues(MicroplaneMaterial.ka).doubleValue()));
		Pt.setElement(5,5,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
	 */
	public IMatrix getPs() {
		IMatrix Pt = new IMatrix(6,6);
		Pt.setElement(0,0,(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		Pt.setElement(0,1,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(0,2,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(0,3,(this.getMaterialValues(MicroplaneMaterial.a1).doubleValue()));
		Pt.setElement(0,4,(this.getMaterialValues(MicroplaneMaterial.a2).doubleValue()));
		Pt.setElement(0,5,(this.getMaterialValues(MicroplaneMaterial.a30).doubleValue()));
		Pt.setElement(1,0,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(1,1,(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		Pt.setElement(1,2,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(1,3,(this.getMaterialValues(MicroplaneMaterial.p1).doubleValue()));
		Pt.setElement(1,4,(this.getMaterialValues(MicroplaneMaterial.p2).doubleValue()));
		Pt.setElement(1,5,(this.getMaterialValues(MicroplaneMaterial.p3).doubleValue()));
		Pt.setElement(2,0,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(2,1,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(2,2,(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		Pt.setElement(2,3,(this.getMaterialValues(MicroplaneMaterial.a).doubleValue()));
		Pt.setElement(2,4,(this.getMaterialValues(MicroplaneMaterial.b).doubleValue()));
		Pt.setElement(2,5,(this.getMaterialValues(MicroplaneMaterial.p).doubleValue()));
		Pt.setElement(3,0,(this.getMaterialValues(MicroplaneMaterial.a1).doubleValue()));
		Pt.setElement(3,1,(this.getMaterialValues(MicroplaneMaterial.p1).doubleValue()));
		Pt.setElement(3,2,(this.getMaterialValues(MicroplaneMaterial.a).doubleValue()));
		Pt.setElement(3,3,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(3,4,this.getMaterialValues(MicroplaneMaterial.q).doubleValue());
		Pt.setElement(3,5,this.getMaterialValues(MicroplaneMaterial.etaO).doubleValue());
		Pt.setElement(4,0,(this.getMaterialValues(MicroplaneMaterial.a2).doubleValue()));
		Pt.setElement(4,1,(this.getMaterialValues(MicroplaneMaterial.p2).doubleValue()));
		Pt.setElement(4,2,(this.getMaterialValues(MicroplaneMaterial.b).doubleValue()));
		Pt.setElement(4,3,this.getMaterialValues(MicroplaneMaterial.q).doubleValue());
		Pt.setElement(4,4,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(4,5,(this.getMaterialValues(MicroplaneMaterial.ka).doubleValue()));
		Pt.setElement(5,0,(this.getMaterialValues(MicroplaneMaterial.a30).doubleValue()));
		Pt.setElement(5,1,(this.getMaterialValues(MicroplaneMaterial.p3).doubleValue()));
		Pt.setElement(5,2,(this.getMaterialValues(MicroplaneMaterial.p).doubleValue()));
		Pt.setElement(5,4,(this.getMaterialValues(MicroplaneMaterial.ka).doubleValue()));
		Pt.setElement(5,5,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		return Pt;
	}
	
	@Override
	public double volDamage(double var, double ev){
    	double dv = 0.0;
    	// tension
    	if ( ev > 0 )
    	{
    		double A = Math.pow(Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.a1),this.getMaterialValues(MicroplaneMaterial.p1));
    		dv = 1.0 -  Math.exp(-A); 
    	} 
    	// compression
    	if ( ev <= 0 )
    	{
    		double A1 = Math.pow(1 + Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.a),-this.getMaterialValues(MicroplaneMaterial.p));
    		double B1 = Math.pow(Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.b),this.getMaterialValues(MicroplaneMaterial.q));
    		dv = 1.0 - (A1 + B1); 
    	}
    	return dv;
    }
    
    
    @Override
	public double devDamage(double var, double ed){
    	double dd = 0.0;
    	// tension
    	if ( ed > 0 )
    	{
    		double A = Math.pow(Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.a1),this.getMaterialValues(MicroplaneMaterial.p1));
    		dd = 1.0 -  Math.exp(-A); 
    	} 
    	// compression
    	if ( ed <= 0 )
    	{
    		double A = Math.pow(Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.a2),this.getMaterialValues(MicroplaneMaterial.p2));
    		dd = 1.0 -  Math.exp(-A); 
    	}
    	return dd;
    }
    
    
    @Override
	public double tanDamage(double var, double ev){
    	double dt = 0.0;
    	double a3 = this.getMaterialValues(MicroplaneMaterial.a30) + this.getMaterialValues(MicroplaneMaterial.ka) * ev;
    	double A = Math.pow(Math.abs(var)/a3,this.getMaterialValues(MicroplaneMaterial.p3));
    	dt = 1.0 -  Math.exp(-A); 
    	return dt;
    }
    
    @Override
	public double volEnergy(double ev, HashMap<Object, Object> mp){
    	return ( 0.5 * ev * this.getEvo() * ev);
    }
    @Override
	public double devEnergy(double ed, HashMap<Object, Object> mp){
    	return ( 0.5 * ed * this.getEdo() * ed);
    }
    @Override
	public double tanEnergy(double et1, double et2,double et3, HashMap<Object, Object> mp){
    	double gama = Math.sqrt(et1 * et1 + et2 * et2 + et3 * et3);
    	return ( 0.5 * gama * this.getEto().getElement(0,0) * gama);
    	
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#volDamageGrad(double, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double volDamageGrad(double var, double ev) {
        double volGrad=0.0;        
    	// tension
    	if ( ev > 0 )
    	{
    		double A = Math.pow(Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.a1),this.getMaterialValues(MicroplaneMaterial.p1));
    		volGrad = Math.exp(-A)* (Math.pow(1.0/this.getMaterialValues(MicroplaneMaterial.a1),this.getMaterialValues(MicroplaneMaterial.p1)) * Math.pow(Math.abs(var),this.getMaterialValues(MicroplaneMaterial.p1)-1.0) * this.getMaterialValues(MicroplaneMaterial.p1)); 
    	} 
    	// compression
    	if ( ev <= 0 )
    	{
    		double A2 = Math.pow(1 + Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.a),-this.getMaterialValues(MicroplaneMaterial.p)-1.0);
    		double B2 = Math.pow(Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.b),this.getMaterialValues(MicroplaneMaterial.q)-1.0);
    		volGrad = (A2 * this.getMaterialValues(MicroplaneMaterial.p)/this.getMaterialValues(MicroplaneMaterial.a)) - (B2 * this.getMaterialValues(MicroplaneMaterial.q)/this.getMaterialValues(MicroplaneMaterial.b));
    	} 
    return volGrad;
}
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#devDamageGrad(double, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double devDamageGrad(double var, double ed) {
    	double devGrad=0.0;        
    	// tension
    	if ( ed > 0 )
    	{
    		double A = Math.pow(Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.a1),this.getMaterialValues(MicroplaneMaterial.p1));
    		devGrad = Math.exp(-A)* (Math.pow(1.0/this.getMaterialValues(MicroplaneMaterial.a1),this.getMaterialValues(MicroplaneMaterial.p1)) * Math.pow(Math.abs(var),this.getMaterialValues(MicroplaneMaterial.p1)-1.0) * this.getMaterialValues(MicroplaneMaterial.p1)); 
    	} 
    	// compression
    	if ( ed <= 0 )
    	{
    		double A = Math.pow(Math.abs(var)/this.getMaterialValues(MicroplaneMaterial.a2),this.getMaterialValues(MicroplaneMaterial.p2));
    		devGrad = Math.exp(-A)* (Math.pow(1.0/this.getMaterialValues(MicroplaneMaterial.a2),this.getMaterialValues(MicroplaneMaterial.p2)) * Math.pow(Math.abs(var),this.getMaterialValues(MicroplaneMaterial.p2)-1.0) * this.getMaterialValues(MicroplaneMaterial.p2)); 
    	} 
    	return devGrad;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#shearDamageGrad(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double shearDamageGrad(double var, double ev) {
    	double shearGrad = 0.0;
    	double a3 = this.getMaterialValues(MicroplaneMaterial.a30) + this.getMaterialValues(MicroplaneMaterial.ka) * ev;
    	double A = Math.pow(Math.abs(var)/a3,this.getMaterialValues(MicroplaneMaterial.p3));
    	shearGrad = Math.exp(-A)* (Math.pow(1.0/a3,this.getMaterialValues(MicroplaneMaterial.p3)) * Math.pow(Math.abs(var),this.getMaterialValues(MicroplaneMaterial.p3)-1.0) * this.getMaterialValues(MicroplaneMaterial.p3));
    	return shearGrad;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEvo(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double getEvo(){
    	double Evo = this.getMaterialValues(Material.ELASTICITY)/(1.0 - 2.0 * this.getMaterialValues(Material.POISSON));
    	return Evo;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEdo(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double getEdo(){
    	double Edo = this.getMaterialValues(MicroplaneMaterial.etaO)* this.getEvo();
    	return Edo;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEto(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public IMatrix getEto(){
    	IMatrix Eto = new IMatrix(3,3);
    	Eto.setZero();
    	double aux = 1.0/3.0* this.getEvo()*(((5.0*(1.0 - 2.0*this.getMaterialValues(Material.POISSON)))/(1.0 + this.getMaterialValues(Material.POISSON)))-(2.0*this.getMaterialValues(MicroplaneMaterial.etaO)));
    	Eto.setElement(0, 0, aux);
    	Eto.setElement(1, 1, aux);
    	Eto.setElement(2, 2, aux);
    	return Eto;
    }
}
