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
package br.ufmg.dees.insane.model.prep.mesh.material;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing Material.
 *
 * @author Marcos Fonseca, Jamile Fuina, Flavio Fonseca
 * @since 04/05/2005, last modified September 2007
 */
public class MeshMaterial implements Serializable {
	
	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;
	
	/** A string to represents the material media. */
	private String materialMedia;
	
	/** A string to represents the constitutive model associated with this material. */
	private String matContitutiveModel;

	/** The values of this Material. */
	private HashMap<String, Double> materialValues;
	
	/* The keys for the map */
	
	/** The modulus of elasticity11 of this Material.*/
	public static final String ELASTICITY = "ELASTICITY";
	
	/** The modulus of elasticity2 of this Material.*/
	public static final String ELASTICITY22 = "ELASTICITY22";
	
	/** The modulus of elasticity33 of this Material.*/
	public static final String ELASTICITY33 = "ELASTICITY33";
	
	/** The modulus of Poisson of this Material.*/
	public static final String POISSON = "POISSON";
	
	/** The modulus of Poisson12 of this Material.*/
	public static final String POISSON12 = "POISSON12";
	
	/** The modulus of Poisson13 of this Material.*/
	public static final String POISSON13 = "POISSON13";
	
	/** The modulus of Poisson21 of this Material.*/
	public static final String POISSON21 = "POISSON21";
	
	/** The modulus of Poisson23 of this Material.*/
	public static final String POISSON23 = "POISSON23";
	
	/** The modulus of Poisson31 of this Material.*/
	public static final String POISSON31 = "POISSON31";
	
	/** The modulus of Poisson32 of this Material.*/
	public static final String POISSON32 = "POISSON32";
	
	/** The coefficient of thermal expansion of this Material. */
	public static final String THERMAL_COEFF = "THERMAL_COEFF";
	
	/** The shear correction coefficient of this Material. */
    public static final String SHEAR_FACTOR = "SHEAR_FACTOR";
    
    /** The shear modulus of this Material.*/
	public static final String SHEAR_MODULUS = "SHEAR_MODULUS";

    /** The shear modulus G_13 of this Material.*/
	public static final String SHEAR_MODULUS13 = "SHEAR_MODULUS13";

    /** The shear modulus G_23 of this Material.*/
	public static final String SHEAR_MODULUS23 = "SHEAR_MODULUS23";

	/** The yielding stress of this Material.*/
	public static final String YIELDING = "YIELDING";
	
	/** The density of this Material.*/
	public static final String DENSITY = "DENSITY";
	
	/** The damping factor of this Material.*/
	public static final String DAMPING_FACTOR = "DAMPING_FACTOR";
	
	/** Returns the label of this Material.
	 * @return a The label of this Material.
	 */
	public String getLabel() {
		return label;
	}

	/** 
	 * Sets the label of this Material.
	 * @param m The label of this Material.
	 */
	public void setLabel(String m) {
		this.label = m;
	}

	/** 
	 * Returns the material values.
	 * @return The material values.
	 */
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}

	/** 
	 * Returns the material value.
	 * @param key The key of the material value.
	 * @return The material value.
	 */
	public Double getMaterialValues(String key) {
		return materialValues.get(key);
	}

	/** 
	 * Returns true if the material has the material values for the key.
	 * @param key The key of the material values.
	 * @return True if the material has the material values for the key.
	 */
	public boolean materialValuesContainsKey(String key) {
		return materialValues.containsKey(key);
	}

	/** 
	 * Sets a material value at a key of material Values.
	 * @param key The key to set the material values.
	 * @param d The material values to set.
	 */
	public void setMaterialValues(String key, double d) {
		Double od = new Double(d);
		materialValues.put(key, od);
	}

	/**
	 * @param materialValues the materialValues to set
	 */
	public void setMaterialValues(HashMap<String, Double> materialValues) {
		this.materialValues = materialValues;
	}

	/**
	 * @return the materialMedia
	 */
	public String getMaterialMedia() {
		return materialMedia;
	}

	/**
	 * @param materialMedia the materialMedia to set
	 */
	public void setMaterialMedia(String materialMedia) {
		this.materialMedia = materialMedia;
	}

	/**
	 * @return the matContitutiveModel
	 */
	public String getMatContitutiveModel() {
		return matContitutiveModel;
	}

	/**
	 * @param matContitutiveModel the matContitutiveModel to set
	 */
	public void setMatContitutiveModel(String matContitutiveModel) {
		this.matContitutiveModel = matContitutiveModel;
	}

}
