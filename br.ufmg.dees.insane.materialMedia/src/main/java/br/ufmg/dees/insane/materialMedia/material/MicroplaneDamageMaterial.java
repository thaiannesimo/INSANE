/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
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

public abstract class MicroplaneDamageMaterial implements MicroplaneMaterial, Serializable { 
	
	private static final long serialVersionUID = 1L;
	
	/** The label of this Material.*/
	protected String label;

	/** The values of this Material. */
	protected HashMap<String, Double> materialValues;
	
	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "MicroplaneDamageMaterial".
	 */
	public MicroplaneDamageMaterial() {
		label = "MicroplaneDamageMaterial";
		this.materialValues = new HashMap<String, Double>(13);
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
	public double getShearModulus(double E,double nu){
		double shearModulus = E / (2.0 *(1.0 + nu));
		return shearModulus;
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPt(IMatrix e) {
		return this.getPt();        
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPs(IMatrix m) {
		IMatrix Ps = new IMatrix(3,2);
		Ps.setElement(0,0, this.volDamage(m.getElement(0,1), m.getElement(0,0)));
		Ps.setElement(1,0, this.devDamage(m.getElement(1,1), m.getElement(1,0)));
		Ps.setElement(2,0, this.tanDamage(m.getElement(2,3),m.getElement(0,0)));
		Ps.setElement(0,1, this.getEvo());
		Ps.setElement(1,1, this.getEdo());
		Ps.setElement(2,1, this.getEto().getElement(0,0));
		return Ps;
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
	 */
	public IMatrix getUnload() {
		IMatrix Unload = new IMatrix(6,6);
		Unload.setElement(0,0,this.getMaterialValues(Material.ELASTICITY).doubleValue());
		Unload.setElement(1,1,this.getMaterialValues(Material.ELASTICITY).doubleValue());
		Unload.setElement(2,2,this.getMaterialValues(Material.ELASTICITY).doubleValue());
		Unload.setElement(3,3,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		Unload.setElement(4,4,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		Unload.setElement(5,5,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));        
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
	
	/** 
	 * Returns the initial volumetric elasticity module.
	 * @return the initial volumetric elasticity module.
	 */
	public abstract double getEvo();

	/** 
	 * Returns the initial deviatoric elasticity module.
	 * @return the initial deviatoric elasticity module.
	 */
	public abstract double getEdo();

	/** 
	 * Returns the initial tangential elasticity module.
	 * @return the initial tangential elasticity module.
	 */
	public abstract IMatrix getEto();

	/** 
	 * Returns the partial derivative of the volumetric damage loading function w.r.t. their history parameters. 
	 * @return The partial derivative of the volumetric damage loading function w.r.t. their history parameters.
	 */
	public abstract double volDamageGrad(double var,double ev);

	/** 
	 * Returns the partial derivative of the deviatoric damage loading function w.r.t. their history parameters. 
	 * @return The partial derivative of the deviatoric damage loading function w.r.t. their history parameters.
	 */
	public abstract double devDamageGrad(double var,double ed);

	/** 
	 * Returns the partial derivative of the shear damage loading function w.r.t. their history parameters. 
	 * @return The partial derivative of the shear damage loading function w.r.t. their history parameters.
	 */
	public abstract double shearDamageGrad(double var, double ev);
	
	/** 
	 * Returns the volumetric damage. 
	 * @return The volumetric damage.
	 */
	public abstract double volDamage(double var, double ev);
	/** 
	 * Returns the deviatoric damage. 
	 * @return The deviatoric damage.
	 */
	public abstract double devDamage(double var, double ed);
	/** 
	 * Returns the shear damage. 
	 * @return The shear damage.
	 */
	public abstract double tanDamage(double var, double ev);
	/** 
	 * Returns the volumetric strain energy. 
	 * @return The volumetric strain energy.
	 */
	public abstract double volEnergy(double ev, HashMap<Object, Object> cv);
	/** 
	 * Returns the deviatoric strain energy. 
	 * @return The deviatoric strain energy.
	 */
	public abstract double devEnergy(double ed, HashMap<Object, Object> mp);
	/** 
	 * Returns the shear strain energy. 
	 * @return The shear strain energy.
	 */
	public abstract double tanEnergy(double et1, double et2,double et3, HashMap<Object, Object> mp);





}
