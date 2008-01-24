/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * 
 * @author Jamile Fuina, Roque Pitangueira
 *
 */
public abstract class MicroplaneDamageMaterial implements MicroplaneMaterial, Serializable { 
	
	private static final long serialVersionUID = 1L;
	
	/** The label of this Material.*/
	private String label;

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;
	
	/** The corresponding tangential stress to the previous strain .*/ 
	private double talCorrespEtult; 
	
	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "MicroplaneDamageMaterial".
	 */
	public MicroplaneDamageMaterial() {
		label = "MicroplaneDamageMaterial";
		this.materialValues = new HashMap<String, Double>(13);
	}
	
	/** {@inheritDoc} */
	@Override
	public Double getMaterialValues(String key) {
		return materialValues.get(key);
	}

	/** {@inheritDoc} */
	@Override
	public boolean materialValuesContainsKey(String key) {
		return materialValues.containsKey(key);
	}

	/** {@inheritDoc} */
	@Override
	public void setMaterialValues(String key, double d) {
		Double od = new Double(d);
		materialValues.put(key, od);
	}
	
	/**
	 * Returns the shear modulus of this Material.
	 * @param e e
	 * @param nu nu
	 * @return The shear modulus.
	 */
	public double getShearModulus(double e, double nu) {
		double shearModulus = e / (2.0 * (1.0 + nu));
		return shearModulus;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		return this.getPt();        
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix m) {
		IMatrix ps = new IMatrix(3, 2);
		ps.setElement(0, 0, this.volDamage(m.getElement(0, 1), m.getElement(0, 0)));
		ps.setElement(1, 0, this.devDamage(m.getElement(1, 1), m.getElement(1, 0)));
		ps.setElement(2, 0, this.tanDamage(m.getElement(2, 3), m.getElement(0, 0)));
		ps.setElement(0, 1, this.getEvo());
		ps.setElement(1, 1, this.getEdo());
		ps.setElement(2, 1, this.getEto().getElement(0, 0));
		return ps;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload() {
		IMatrix unload = new IMatrix(6, 6);
		unload.setElement(0, 0, this.getMaterialValues(Material.ELASTICITY).doubleValue());
		unload.setElement(1, 1, this.getMaterialValues(Material.ELASTICITY).doubleValue());
		unload.setElement(2, 2, this.getMaterialValues(Material.ELASTICITY).doubleValue());
		unload.setElement(3, 3, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		unload.setElement(4, 4, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		unload.setElement(5, 5, this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(), this.getMaterialValues(Material.POISSON).doubleValue()));
		return unload;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload(IMatrix e) {
		return this.getUnload();
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return label;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(String m) {
		this.label = m;
	}

	/** {@inheritDoc} */
	@Override
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}
	
	/** 
	 * Returns the corresponding tangential stress to the previous strain .
	 * @return The corresponding tangential stress to the previous strain .
	 */
	public double gettalCorrespEtult() {
		return (this.talCorrespEtult);
	}
	
	/** 
	 * Sets the value of the corresponding tangential stress to the previous strain .
	 * @param value The corresponding tangential stress to the previous strain .
	 */
	public void settalCorrespEtult(double value) {
		this.talCorrespEtult = value;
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
	 * @param var var
	 * @param ev ev  
	 * @return The partial derivative of the volumetric damage loading function w.r.t. their history parameters.
	 */
	public abstract double volDamageGrad(double var, double ev);

	/** 
	 * Returns the partial derivative of the deviatoric damage loading function w.r.t. their history parameters.
	 * @param var var 
	 * @param ed ed
	 * @return The partial derivative of the deviatoric damage loading function w.r.t. their history parameters.
	 */
	public abstract double devDamageGrad(double var, double ed);

	/** 
	 * Returns the partial derivative of the shear damage loading function w.r.t. their history parameters.
	 * @param var var
	 * @param ev ev 
	 * @return The partial derivative of the shear damage loading function w.r.t. their history parameters.
	 */
	public abstract double shearDamageGrad(double var, double ev);
	
	/** 
	 * Returns the volumetric damage.
	 * @param var var
	 * @param ev ev
	 * @return The volumetric damage.
	 */
	public abstract double volDamage(double var, double ev);
	
	/** 
	 * Returns the deviatoric damage.
	 * @param var var
	 * @param ed ed 
	 * @return The deviatoric damage.
	 */
	public abstract double devDamage(double var, double ed);
	
	/** 
	 * Returns the shear damage.
	 * @param var The variable of loading function.
	 * @param ev The volumetric strain.
	 * @return The shear damage.
	 */
	public abstract double tanDamage(double var, double ev);
	
	/** 
	 * Returns the volumetric strain energy.
	 * @param ev ev
	 * @param cv cv
	 * @return The volumetric strain energy.
	 */
	public abstract double volEnergy(double ev, HashMap<Object, Object> cv);
	
	/** 
	 * Returns the deviatoric strain energy.
	 * @param ed ed
	 * @param mp mp 
	 * @return The deviatoric strain energy.
	 */
	public abstract double devEnergy(double ed, HashMap<Object, Object> mp);
	
	/** 
	 * Returns the shear strain energy.
	 * @param et1 et1
	 * @param et2 et2
	 * @param et3 et3
	 * @param mp mp
	 * @return The shear strain energy.
	 */
	public abstract double tanEnergy(double et1, double et2, double et3, HashMap<Object, Object> mp);
	
	/** 
	 * Returns the vector that contains the volumetric stress and the constitutive module tangent volumetric.
	 * @param m The matrix with the components of strain in the microplanes..
	 * @param am The analysis model.
	 * @return The vector that contains the volumetric stress and the constitutive module tangent volumetric.
	 */
	public abstract IVector checkVolLoading(IMatrix m, ContinuousPointModel am);
	
	/** 
	 * Returns the vector that contains the deviatoric stress and the constitutive module tangent deviatoric.
	 * @param m The matrix with the components of strain in the microplanes..
	 * @param am The analysis model.
	 * @return The vector that contains the deviatoric stress and the constitutive module tangent deviatoric.
	 */
	public abstract IVector checkDevLoading(IMatrix m, ContinuousPointModel am);
	
	/** 
	 * Returns the vector of the tangential constitutive relation.
	 * @param m The matrix with the components of strain in the microplanes.
	 * @param am The analysis model.
	 * @return The vector that contains the tangential stress and the constitutive module tangent tangential.
	 */
	public abstract IVector checkTanLoading(IMatrix m, ContinuousPointModel am);


}
