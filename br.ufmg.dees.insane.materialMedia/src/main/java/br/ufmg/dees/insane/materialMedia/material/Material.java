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

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * A class representing Material.
 *
 * @author Marcos Fonseca, Jamile Fuina, Flavio Fonseca
 * @since 04/05/2005, last modified September 2007
 */
public abstract class Material {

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
	public abstract String getLabel();

	/** 
	 * Sets the label of this Material.
	 * @param m The label of this Material.
	 */
	public abstract void setLabel(String m);

	/** 
	 * Returns the material values.
	 * @return The material values.
	 */
	public abstract HashMap<String, Double> getMaterialValues();

	/** 
	 * Returns the material value.
	 * @param key The key of the material value.
	 * @return The material value.
	 */
	public abstract Double getMaterialValues(String key);

	/** 
	 * Returns true if the material has the material values for the key.
	 * @param key The key of the material values.
	 * @return True if the material has the material values for the key.
	 */
	public abstract boolean materialValuesContainsKey(String key);

	/** 
	 * Sets a material value at a key of material Values.
	 * @param key The key to set the material values.
	 * @param d The values to set.
	 */
	public abstract void setMaterialValues(String key, double d);

	/** 
	 * Returns a matrix with the tangent material properties at zero internal variable.
	 * @return a matrix with the tangent material properties at zero internal variable.
	 */
	public abstract IMatrix getPt();

	/** 
	 * Returns a matrix with the tangent material properties at the informed internal variable e.
	 * @param e a matrix representing the material point internal variable.
	 * @return a matrix with the tangent material properties at the informed internal variable e.
	 */
	public abstract IMatrix getPt(IMatrix e);

	/** 
	 * Returns a matrix with the secant material properties at zero internal variable.
	 * @return a matrix with the secant material properties at zero internal variable.
	 */
	public abstract IMatrix getPs();

	/** 
	 * Returns a matrix with the secant material properties at the informed internal variable e.
	 * @param e a matrix representing the material point internal variable.
	 * @return a matrix with the secant material properties at the informed internal variable e.
	 */
	public abstract IMatrix getPs(IMatrix e);

	/** 
	 * Returns the matrix with the material properties for unloading path of this Material at the informed internal variable e.
	 * @param e matrix
	 * @return a The matrix with the material properties for unloading path of this Material at the informed internal variable e.
	 */
	public abstract IMatrix getUnload(IMatrix e);

	/** 
	 * Returns the matrix with the material properties for unloading path of this Material at zero internal variable e.
	 * @return a The matrix with the material properties for unloading path of this Material at zero internal variable e.
	 */
	public abstract IMatrix getUnload();

	/** 
	 * Checks if an given analysisModel is combinable with this material.
	 * @param a The analysis model to be checked.
	 * @return Returns true if the analysis model is combinable with this material.
	 */
	public abstract boolean isCombinable(AnalysisModel a);

	/** 
	 * Returns an instance of Constitutive Model corresponding to this material.
	 * @return An instance of Constitutive Model corresponding to this material.
	 */
	public abstract ConstitutiveModel getConstitutiveModel();
	
	
	/**
	 * Generates a list of the materials that combine with a given analysis model.
	 * @param am The given analysis model
	 * @return An array with the materials that combine with the given analysis model
	 */
	public static ArrayList<Material> getCombinables(AnalysisModel am) {
		ArrayList<Material> materialList  = new ArrayList<Material>();
		ArrayList<Material> all =  Material.getInstanciables();
		for (int i = 0; i < all.size(); i++) {
			Material m = all.get(i);
			if (m.isCombinable(am)) {
				materialList.add(m);
			}
		}
		return materialList;
	}

	/**
	 * Returns a list with all instanciable materials.
	 * @return A list with all instanciable materials.
	 */
	public static ArrayList<Material> getInstanciables() {
		ArrayList<Material> imats = new ArrayList<Material>();
		imats.add(new Anisotropic());
		imats.add(new BilinearPlasticIsotropic());
		imats.add(new ConcreteCarreira());
		imats.add(new ConcreteEC2());
		imats.add(new ConcreteIzzudin2002());
		imats.add(new ConcreteNB1());
		imats.add(new ConcreteSun1993());
		imats.add(new Leukart());
		imats.add(new LinearElasticIsotropic());
		imats.add(new LinearElasticOrthotropic());
		imats.add(new LinearPlasticIsotropic());
		imats.add(new Ozbolt());
		imats.add(new PolarLinearElasticIsotropic());
		imats.add(new PolarVonMises());
		imats.add(new VonMises());
		return imats;
	}

	/**
	 * Creates a instance of Material according with its label.
	 * @param mat The string label of the material to be created
	 * @return A instance of Material according with its label
	 */
	public static Material createInstance(String mat) {
		ArrayList<Material> all = Material.getInstanciables();
		for (int i = 0; i < all.size(); i++) {
			Material m = all.get(i);
			if (m.getLabel().equals(mat.trim())) {
				return m;
			}
		}
		return null;
	}

}
