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
package br.ufmg.dees.insane.materialMedia.materialPoint;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.geometricProperties.IGeometricPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IVolume;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 *A class representing MaterialPoint.
 * @author CENOURA!!!, Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 04/05/2005
 * @version 07/09/2012, last modified September 2012
 */
public class MaterialPoint implements Cloneable, Serializable {

	private static final long serialVersionUID = 1L;
	
	/** The label of this MaterialPoint. */
	private String label;
	
    /** The IPoint3d of this MaterialPoint.*/
	private IPoint3d point;
	
    /** The Material of this MaterialPoint.*/
	private Material material;
	
    /** The ConstitutiveModel of this MaterialPoint.*/
	private ConstitutiveModel cm;

    /** The ConstitutiveModelFlter of this MaterialPoint.*/
	private ConstitutiveModelFilter cmf;

    /** The ContinuousPointModel of this MaterialPoint.*/
	private ContinuousPointModel continuousPointModel;
	
    /** The Volume of this MaterialPoint.*/
	private IVolume volume;
	
    /** The map with constitutive variables of this MaterialPoint.*/
	private HashMap<Object, Object> constitutiveVariables;
	
    /** The map with previous variables of this MaterialPoint used in nonlinear analysis.*/
	private HashMap<Object, Object> previousVariables;

    /**Constructs a MaterialPoint and sets its Ipoint3d.
     * @param p The IPoint3d of this MaterialPoint.
     */
    public MaterialPoint(IPoint3d p) {
        this.point = p;
        this.volume = new IVolume();
    }
    
    /**Constructs a MaterialPoint and sets its Ipoint3d and its constitutiveModel.
     * @param p The IPoint3d of this MaterialPoint.
     * @param constm The constitutiveModel of this MaterialPoint.
     */
    public MaterialPoint(IPoint3d p, ConstitutiveModel constm) {
        this.point = p;
        this.cm = constm;
        this.volume = new IVolume();
    }
    
    /**Constructs a MaterialPoint and sets its Ipoint3d, its constitutiveModel and its material.
     * @param p The IPoint3d of this MaterialPoint.
     * @param constm The constitutiveModel of this MaterialPoint.
     * @param mat The material of this MaterialPoint.
     */
    public MaterialPoint(IPoint3d p, ConstitutiveModel constm, Material mat) {
        this.point = p;
        this.cm = constm;
        this.material = mat;
        this.volume = new IVolume();
    }
    
    /**Constructs a MaterialPoint and sets its Ipoint3d, its constitutiveModel and its material.
     * @param p The IPoint3d of this MaterialPoint.
     * @param constm The constitutiveModel of this MaterialPoint.
     * @param am The AnalysisModel of this MaterialPoint. 
     * @param mat The material of this MaterialPoint.
     */
    public MaterialPoint(IPoint3d p, ConstitutiveModel constm, ContinuousPointModel am, Material mat) {
        this.point = p;
        this.cm = constm;
        this.material = mat;
        this.continuousPointModel = am;
        this.volume = new IVolume();
    }
    
    /**Constructs a MaterialPoint and sets its Ipoint3d and its area.
     * @param p The IPoint3d of this MaterialPoint.
     * @param d1 One side of this MaterialPoint area.
     * @param d2 Other side of this MaterialPoint area.
     */
    public MaterialPoint(IPoint3d p, double d1, double d2) {
        this.point = p;
        this.setArea(d1, d2);
    }
    
    /**Constructs a MaterialPoint and sets its Ipoint3d, its area and its constitutiveModel.
     * @param p The IPoint3d of this MaterialPoint.
     * @param constm The constitutiveModel of this MaterialPoint.
     * @param d1 One side of this MaterialPoint area.
     * @param d2 Other side of this MaterialPoint area.
     */
    public MaterialPoint(IPoint3d p, ConstitutiveModel constm, double d1, double d2) {
        this.point = p;
        this.cm = constm;
        this.setArea(d1, d2);
    }
    
    /**Constructs a MaterialPoint and sets its Ipoint3d, its area, its material and its constitutiveModel.
     * @param p The IPoint3d of this MaterialPoint.
     * @param constm The constitutiveModel of this MaterialPoint.
     * @param d1 One side of this MaterialPoint area.
     * @param d2 Other side of this MaterialPoint area.
     * @param mat The material of this MaterialPoint.
     */
    public MaterialPoint(IPoint3d p, ConstitutiveModel constm,  Material mat, double d1, double d2) {
        this.point = p;
        this.cm = constm;
        this.setArea(d1, d2);
        this.material = mat;
    }
    
    /**Constructs a MaterialPoint and sets its Ipoint3d, its area, its material and its constitutiveModel.
     * @param p The IPoint3d of this MaterialPoint.
     * @param constm The constitutiveModel of this MaterialPoint.
     * @param am The AnalysisModel of this MaterialPoint.
     * @param d1 One side of this MaterialPoint area.
     * @param d2 Other side of this MaterialPoint area.
     * @param mat The material of this MaterialPoint.
     */
    public MaterialPoint(IPoint3d p, ConstitutiveModel constm, ContinuousPointModel am, Material mat, double d1, double d2) {
        this.point = p;
        this.cm = constm;
        this.setArea(d1, d2);
        this.material = mat;
        this.continuousPointModel = am;
    }
    
    /**Constructs a MaterialPoint without fields.*/
        public MaterialPoint() {
            this.volume = new IVolume();
    }
    
    /**Returns the label of this MaterialPoint.
     * @return Returns the label of this MaterialPoint.
     */
    public String getLabel() {
        return label;
    }
    /** Sets the label of this MaterialPoint.
     * @param label The label to set.
     */
    public void setLabel(String label) {
        this.label = label;
    }
    
    /** Returns the ConstitutiveModel of this MaterialPoint.
     * @return The ConstitutiveModelof this MaterialPoint.
     */
    public ConstitutiveModel getCm() {
        return cm;
    }
    /** Sets the ConstitutiveModel of this MaterialPoint.
     * @param cm The ConstitutiveModel of this MaterialPoint.
     */
    public void setCm(ConstitutiveModel cm) {
        this.cm = cm;
    }
    
    /** Returns the ConstitutiveModelFilter of this MaterialPoint.
     * @return The ConstitutiveModelFilter this MaterialPoint.
     */
    public ConstitutiveModelFilter getCmf() {
        return cmf;
    }
    /** Sets the ConstitutiveModelFilter of this MaterialPoint.
     * @param cmf The ConstitutiveModelFilter of this MaterialPoint.
     */
    public void setCmf(ConstitutiveModelFilter cmf) {
        this.cmf = cmf;
    }
    
	/**
	 * @return Returns the ContinuousPointModel.
	 */
	public ContinuousPointModel getContinuousPointModel() {
		return continuousPointModel;
	}
	/**
	 * @param continuousPointModel The continuousPointModel to set.
	 */
	public void setContinuousPointModel(ContinuousPointModel continuousPointModel) {
		this.continuousPointModel = continuousPointModel;
	}
	
    /** Returns the material of this MaterialPoint.
     * @return Returns the material.
     */
    public Material getMaterial() {
        return material;
    }
    /** Sets the material of this MaterialPoint.
     * @param material The material to set.
     */
    public void setMaterial(Material material) {
        this.material = material;
    }
    
    /** Returns the IPoint3d of this MaterialPoint.
     * @return The IPoint3d of this MaterialPoint.
     */
    public IPoint3d getPoint() {
        return point;
    }
    /** Sets the IPoint3d of this MaterialPoint.
     * @param p The IPoint3d of this MaterialPoint.
     */
    public void setPoint(IPoint3d p) {
        this.point = p;
    }
    /** 
     * Sets the coordinates of this MaterialPoint.
     * @param y The Y coordinate of the point
     * @param z The Z coordinate of the point
     */
    public void setPoint(double y, double z) {
        IPoint3d p = new IPoint3d(0, y, z);
        this.point = p;
    }
    
    /** Returns the Volume of this MaterialPoint.
     * @return The Volume.
     */
    public IVolume getVolume() {
        return this.volume;
    }
    /** Returns the Volume Value of this MaterialPoint.
     * @return The Volume Value.
     */
    public double getVolumeValue() {
        return this.volume.volume();
    }
    /** 
     * Sets the volume of this MaterialPoint.
     * @param dx The X size of the volume
     * @param dy The Y size of the volume
     * @param dz The Z size of the volume
     */
    public void setVolume(double dx, double dy, double dz) {
        this.volume = new IVolume(dx, dy, dz);
    }
    /** 
     * Sets the volume of this MaterialPoint.
     * @param v The volume of this MaterialPoint.
     */
    public void setVolume(IVolume v) {
        this.volume = v;
    }
    
    /** Sets the area of this MaterialPoint.
     * @param dy The Y size of the area.
     * @param dz The Z size of the area.
     */
    public void setArea(double dy, double dz) {
        this.volume = new IVolume(dy, dz);
    }
    /** Sets the area of this MaterialPoint.
     * @param a The area of this MaterialPoint.
     */
    public void setArea(double a) {
        this.volume = new IVolume(a);
    }
    
    /** Returns the geometricPoint of this MaterialPoint.
     * @return Returns the geometricPoint.
     */
    public IGeometricPoint getGeometricPoint() {
        return new IGeometricPoint(this.point, this.volume);
    }
    
    /** Returns the previous variables object of this MaterialPoint.
     * @param key The key of the previous variables object of this MaterialPoint.
     * @return The previous variables object of this MaterialPoint.
     */
    public Object getPreviousVariables(String key) {
        return previousVariables.get(key);
    }
    
    /** Returns true if the MaterialPoint has the previous variables object for the key.
     * @param key The key of the previous variables object.
     * @return True if the MaterialPoint has the previous variables object for the key.
     */
    public boolean previousVariablesContainsKey(String key) {
        return previousVariables.containsKey(key);
    }
    
    /** Sets a variables object of this MaterialPoint at a key.
     * @param key The key to set the point object.
     * @param obj The object to set.
     */
    public void setPreviousVariables(String key, Object obj) {
        previousVariables.put(key, obj);
    }
    
    /** Sets a hashMap to the previous variables.
     * @param pv A HashMap The key to set the point object.
     */
    public void setPreviousVariablesMap(HashMap<Object, Object> pv) {
        previousVariables = pv;
    }
    
    /** 
     * Gets a hashMap with the previous variables.
     * @return A hashMap with the previous variables
     */
    public HashMap<Object, Object> getPreviousVariablesMap() {
        return previousVariables;
    }
    
    /** Returns the Constitutive variables object of this MaterialPoint.
     * @param key The key of the Constitutive variables object of this MaterialPoint.
     * @return The Constitutive variables object of this MaterialPoint.
     */
    public Object getConstitutiveVariables(String key) {
        return constitutiveVariables.get(key);
    }
    
    /** Returns true if the MaterialPoint has the Constitutive variables object for the key.
     * @param key The key of the Constitutive variables object.
     * @return True if the MaterialPoint has the Constitutive variables object for the key.
     */
    public boolean constitutiveContainsKey(String key) {
        return constitutiveVariables.containsKey(key);
    }
    
    /** Sets a Constitutive variables object of this MaterialPoint at a key.
     * @param key The key to set the object.
     * @param obj The object to set.
     */
    public void setConstitutiveVariables(String key, Object obj) {
        constitutiveVariables.put(key, obj);
    }
    
    /** Sets a HashMap to the Constitutive variables.
     * @param cv The HasMap to be set.
     */
    public void setConstitutiveVariablesMap(HashMap<Object, Object> cv) {
        constitutiveVariables = cv;
    }
    
    /** 
     * Gets the HashMap with the Constitutive variables.
     * @return The HashMap with the Constitutive variables.
     */
    public HashMap<Object, Object>  getConstitutiveVariablesMap() {
        return constitutiveVariables;
    }
    
    /**
     * Inits the MaterialPoint's HashMap.
     */
    public void init() {
        this.constitutiveVariables = new HashMap<Object, Object>(this.cm.getNumberOfVariables());
        this.previousVariables = new HashMap<Object, Object>(this.cm.getNumberOfPreviousVariables());
        this.cm.init(this.previousVariables, this.constitutiveVariables, this.continuousPointModel, this.material);
    }
    
    /** Asks to the constitutive model to update the internal variables of this material point.
    */
    public void update() {
        this.cm.update(this.previousVariables, this.constitutiveVariables);
    }
    
    /** {@inheritDoc} */
    @Override
	public Object clone() throws CloneNotSupportedException {
        MaterialPoint mp = new MaterialPoint();
        mp.label = this.label;
        mp.point = this.point;
        mp.material = this.material;
        mp.cm = this.cm;
        mp.cmf = this.cmf; // Ver!!! ############
        mp.continuousPointModel = this.continuousPointModel;
        mp.volume = this.volume;
    	return mp;
    }
    
    /** Returns the vector DualInternalVariable of this MaterialPoint.
     * @param v the InternalVariable of this MaterialPoint.
     * @return The vector DualInternalVariable of this MaterialPoint.
     * @throws Exception To prevent invalid data
     */
    public IVector getDualInternalVariables(IVector v) throws Exception {
        return this.getCm().mountDualInternalVariableVector(v, this.getContinuousPointModel(),
        		this.getMaterial(), this.getConstitutiveVariables(), this.getPreviousVariables());
    }
    
    /**
     * @return Returns the constitutiveVariables.
     */
    public HashMap<Object, Object> getConstitutiveVariables() {
        return constitutiveVariables;
    }
    /**
     * @return Returns the previousVariables.
     */
    public HashMap<Object, Object> getPreviousVariables() {
        return previousVariables;
    }
}
