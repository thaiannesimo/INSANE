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

/** 
 * A class representing Kuhl's material
 * @author Jamile Fuina, Flavio Fonseca
 * @since 01/08/2007, last modified September 2007
 */
public class Kuhl implements MicroplaneMaterial, Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	protected String label;

	/** The values of this Material. */
	protected HashMap<String, Double> materialValues;

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "MicroplaneDamage".
	 */
	public Kuhl() {
		label = "Kuhl";
		this.materialValues = new HashMap<String, Double>(13);
	}

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "MicroplaneDamage", and its others parameters.
	 */
	public Kuhl(double elast, double nu, double a1, double p1, double a, double b, double p, double q, double a2, double p2, double a3, double p3, double no ) {
		label = "Kuhl";
		this.materialValues = new HashMap<String, Double>(12);
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(MicroplaneMaterial.a1, a1);
		this.setMaterialValues(MicroplaneMaterial.p1, p1);
		this.setMaterialValues(MicroplaneMaterial.a, a);
		this.setMaterialValues(MicroplaneMaterial.b, b);
		this.setMaterialValues(MicroplaneMaterial.p, p);
		this.setMaterialValues(MicroplaneMaterial.q, q);
		this.setMaterialValues(MicroplaneMaterial.a2, a2);
		this.setMaterialValues(MicroplaneMaterial.p2, p2);
		this.setMaterialValues(MicroplaneMaterial.a3, a3);
		this.setMaterialValues(MicroplaneMaterial.p3, p3);
		this.setMaterialValues(MicroplaneMaterial.No, no);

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
		Pt.setElement(0,0,(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		Pt.setElement(0,1,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(0,2,(this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(0,3,(this.getMaterialValues(MicroplaneMaterial.a1).doubleValue()));
		Pt.setElement(0,4,(this.getMaterialValues(MicroplaneMaterial.a2).doubleValue()));
		Pt.setElement(0,5,(this.getMaterialValues(MicroplaneMaterial.a3).doubleValue()));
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
		Pt.setElement(3,5,this.getMaterialValues(MicroplaneMaterial.No).doubleValue());
		Pt.setElement(4,0,(this.getMaterialValues(MicroplaneMaterial.a2).doubleValue()));
		Pt.setElement(4,1,(this.getMaterialValues(MicroplaneMaterial.p2).doubleValue()));
		Pt.setElement(4,2,(this.getMaterialValues(MicroplaneMaterial.b).doubleValue()));
		Pt.setElement(4,3,this.getMaterialValues(MicroplaneMaterial.q).doubleValue());
		Pt.setElement(4,4,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(5,0,(this.getMaterialValues(MicroplaneMaterial.a3).doubleValue()));
		Pt.setElement(5,1,(this.getMaterialValues(MicroplaneMaterial.p3).doubleValue()));
		Pt.setElement(5,2,(this.getMaterialValues(MicroplaneMaterial.p).doubleValue()));
		Pt.setElement(5,3,this.getMaterialValues(MicroplaneMaterial.No).doubleValue());
		Pt.setElement(5,5,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPt(IMatrix e) {
		return this.getPt();        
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
		Pt.setElement(0,5,(this.getMaterialValues(MicroplaneMaterial.a3).doubleValue()));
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
		Pt.setElement(3,5,this.getMaterialValues(MicroplaneMaterial.No).doubleValue());
		Pt.setElement(4,0,(this.getMaterialValues(MicroplaneMaterial.a2).doubleValue()));
		Pt.setElement(4,1,(this.getMaterialValues(MicroplaneMaterial.p2).doubleValue()));
		Pt.setElement(4,2,(this.getMaterialValues(MicroplaneMaterial.b).doubleValue()));
		Pt.setElement(4,3,this.getMaterialValues(MicroplaneMaterial.q).doubleValue());
		Pt.setElement(4,4,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(5,0,(this.getMaterialValues(MicroplaneMaterial.a3).doubleValue()));
		Pt.setElement(5,1,(this.getMaterialValues(MicroplaneMaterial.p3).doubleValue()));
		Pt.setElement(5,2,(this.getMaterialValues(MicroplaneMaterial.p).doubleValue()));
		Pt.setElement(5,3,this.getMaterialValues(MicroplaneMaterial.No).doubleValue());
		Pt.setElement(5,5,this.getShearModulus(this.getMaterialValues(Material.ELASTICITY).doubleValue(),this.getMaterialValues(Material.POISSON).doubleValue()));
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPs(IMatrix e) {
		return this.getPs();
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

}
