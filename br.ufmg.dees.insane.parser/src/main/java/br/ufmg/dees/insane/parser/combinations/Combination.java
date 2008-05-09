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
package br.ufmg.dees.insane.parser.combinations;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.solution.Solution;

/**
 * This class represents a consistent combination of the FemModel parameters.
 * @author Roque Pitangueira
 * @since 06/05/2008
 */
public abstract class Combination {

	/** The one dimensional problem driver model that characterizes this combination. */
	private ProblemDriver oneDimensionalProblemDriver;

	/** The one dimensional analysis model that characterizes this combination. */
	private AnalysisModel oneDimensionalAnalysisModel;

	/** The two dimensional problem driver that characterizes this combination. */
	private ProblemDriver twoDimensionalProblemDriver;

	/** The two dimensional analysis model that characterizes this combination. */
	private AnalysisModel twoDimensionalAnalysisModel;

	/** The global analysis model that characterizes this combination. */
	private AnalysisModel globalAnalysisModel;

	/** The map to put the materials that characterize this combination. */
	private final HashMap<String, Material> materials = new HashMap<String, Material>();

	/** The map to put the degenerations that characterize this combination. */
	private final HashMap<String, Degeneration> degenerations = new HashMap<String, Degeneration>();

	/** The map to put the elements that characterize this combination. */
	private final HashMap<String, Object> elements = new HashMap<String, Object>();

	/**
	 * Returns an array with all the possible combinations implemented in the INSANE System. 
	 * @return An array with all the possible combinations implemented in the INSANE System
	 */
	public static ArrayList<Combination> getCombinations() {
		ArrayList<Combination> combs = new ArrayList<Combination>();
		combs.add(new StiffenedSlabCombination());
		return combs;
	}

	/**
	 * Returns an array with all the possible one-dimensional combinations implemented in the INSANE System. 
	 * @return An array with all the possible one-dimensional combinations implemented in the INSANE System
	 */
	public static ArrayList<Combination> get1DCombinations() {
		return null;	
	}

	/**
	 * Returns an array with all the possible two-dimensional combinations implemented in the INSANE System. 
	 * @return An array with all the possible two-dimensional combinations implemented in the INSANE System
	 */
	public static ArrayList<Combination> get2DCombinations() {
		ArrayList<Combination> combs = new ArrayList<Combination>();
		combs.add(new PlaneStressCombination());
		return combs;
	}

	/**
	 * Return an array with all possible one-dimensional shape functions to this combination.
	 * @return An array with all possible one-dimensional shape functions to this combination
	 */
	public ArrayList<Shape> get1DShapes() {
		return Shape.getCombinables(this.getOneDimensionalAnalysisModel());
	}

	/**
	 * Return an array with all possible two-dimensional shape functions to this combination.
	 * @return An array with all possible two-dimensional shape functions to this combination
	 */
	public ArrayList<Shape> get2DShapes() {
		return Shape.getCombinables(this.getTwoDimensionalAnalysisModel());
	}

	/**
	 * Stores the shape function and the corresponding element into a map.
	 * @param s The shape function to be stored
	 */
	public void put(Shape s) {
		this.elements.put(s.getClass().getSimpleName(), s);
		this.elements.put(s.getElement().getClass().getSimpleName(), s.getElement());
	}

	/**
	 * @param key The shape function key to be get.
	 * @return The shape function corresponding to the key.
	 */
	public Shape getShape(String key) {
		return (Shape) this.elements.get(key);
	}

	/**
	 * @param key The element key to be get.
	 * @return The element corresponding to the key.
	 */
	public Element getElement(String key) {
		return (Element) this.elements.get(key);
	}

	/**
	 * Return an array with all possible one-dimensional materials to this combination.
	 * @return An array with all possible one-dimensional materials to this combination
	 */
	public ArrayList<Material> get1DMaterials() {
		return Material.getCombinables(this.getOneDimensionalAnalysisModel());
	}

	/**
	 * Return an array with all possible two-dimensional materials to this combination.
	 * @return An array with all possible two-dimensional materials to this combination
	 */
	public ArrayList<Material> get2DMaterials() {
		return Material.getCombinables(this.getTwoDimensionalAnalysisModel());
	}

	/**
	 * Stores the material into a map.
	 * @param key The key of the material
	 * @param m The material to be stored
	 */
	public void put(String key, Material m) {
		this.materials.put(key, m);
	}

	/**
	 * @param key The material key to be get.
	 * @return The material corresponding to the key.
	 */
	public Material getMaterial(String key) {
		return this.materials.get(key);
	}

	/**
	 * Return an array with all possible one-dimensional degenerations functions to this combination.
	 * @return An array with all possible one-dimensional degenerations functions to this combination
	 */
	public ArrayList<Degeneration> get1DDegenerations() {
		return Degeneration.getCombinables(this.getOneDimensionalAnalysisModel());
	}

	/**
	 * Return an array with all possible two-dimensional degenerations functions to this combination.
	 * @return An array with all possible two-dimensional degenerations functions to this combination
	 */
	public ArrayList<Degeneration> get2DDegenerations() {
		return Degeneration.getCombinables(this.getTwoDimensionalAnalysisModel());
	}

	/**
	 * Stores the degeneration into a map.
	 * @param key The key of the degeneration
	 * @param d The degeneration to be stored
	 */
	public void put(String key, Degeneration d) {
		this.degenerations.put(key, d);
	}

	/**
	 * @param key The degeneration key to be get.
	 * @return The degeneration corresponding to the key.
	 */
	public Degeneration getDegeneration(String key) {
		return this.degenerations.get(key);
	}

	/**
	 * Return an array with all possible solutions to this combination.
	 * @return An array with all possible solutions to this combination
	 */
	public ArrayList<Solution> getSolutions() {
		ArrayList<Solution> combs = new ArrayList<Solution>();
		ArrayList<Solution> sols = Solution.getInstanciables();
		for (int i = 0; i < sols.size(); i++) {
			Solution sol = sols.get(i);
			if (this.getOneDimensionalAnalysisModel() != null) {
				if (this.getTwoDimensionalAnalysisModel() != null) {
					if (sol.isCombinable(this.getOneDimensionalAnalysisModel()) && sol.isCombinable(this.getTwoDimensionalAnalysisModel())) {
						combs.add(sol);
					}
				} else {
					if (sol.isCombinable(this.getOneDimensionalAnalysisModel())) {
						combs.add(sol);
					}
				}
			} else if (this.getTwoDimensionalAnalysisModel() != null) {
				if (sol.isCombinable(this.getTwoDimensionalAnalysisModel())) {
					combs.add(sol);
				}
			}
		}
		return combs;
	}

	/**
	 * Returns a string representing the label of this combination.
	 * @return A string representing the label of this combination.
	 */
	@Override
	public abstract String toString();

	/**
	 * Returns a string that describes this combination.
	 * @return A string that describes this combination
	 */
	public abstract String getDescription();

	/**
	 * @return the oneDimensionalAnalysisModel
	 */
	public AnalysisModel getOneDimensionalAnalysisModel() {
		return oneDimensionalAnalysisModel;
	}

	/**
	 * @param oneDimensionalAnalysisModel the oneDimensionalAnalysisModel to set
	 */
	public void setOneDimensionalAnalysisModel(AnalysisModel oneDimensionalAnalysisModel) {
		this.oneDimensionalAnalysisModel = oneDimensionalAnalysisModel;
	}

	/**
	 * @return the twoDimensionalProblemDriver
	 */
	public ProblemDriver getTwoDimensionalProblemDriver() {
		return twoDimensionalProblemDriver;
	}

	/**
	 * @return the twoDimensionalAnalysisModel
	 */
	public AnalysisModel getTwoDimensionalAnalysisModel() {
		return twoDimensionalAnalysisModel;
	}

	/**
	 * @param twoDimensionalAnalysisModel the twoDimensionalAnalysisModel to set
	 */
	public void setTwoDimensionalAnalysisModel(AnalysisModel twoDimensionalAnalysisModel) {
		this.twoDimensionalAnalysisModel = twoDimensionalAnalysisModel;
	}

	/**
	 * @param globalAnalysisModel the globalAnalysisModel to set
	 */
	public void setGlobalAnalysisModel(AnalysisModel globalAnalysisModel) {
		this.globalAnalysisModel = globalAnalysisModel;
	}

	/**
	 * @return the globalAnalysisModel
	 */
	public AnalysisModel getGlobalAnalysisModel() {
		return globalAnalysisModel;
	}

	/**
	 * @return the oneDimensionalProblemDriver
	 */
	public ProblemDriver getOneDimensionalProblemDriver() {
		return oneDimensionalProblemDriver;
	}

	/**
	 * @param oneDimensionalProblemDriver the oneDimensionalProblemDriver to set
	 */
	public void setOneDimensionalProblemDriver(ProblemDriver oneDimensionalProblemDriver) {
		this.oneDimensionalProblemDriver = oneDimensionalProblemDriver;
	}

	/**
	 * @param twoDimensionalProblemDriver the twoDimensionalProblemDriver to set
	 */
	public void setTwoDimensionalProblemDriver(ProblemDriver twoDimensionalProblemDriver) {
		this.twoDimensionalProblemDriver = twoDimensionalProblemDriver;
	}

	/**
	 * Returns a set with the materials keys.
	 * @return A set with the materials keys.
	 */
	public Set<String> getMaterialKeys() {
		return this.materials.keySet();
	}

	/**
	 * Returns a set with a material keys.
	 * @param m A material 
	 * @return A set with a material keys.
	 */
	public Set<String> getKeys(Material m) {
		return m.getMaterialValues().keySet();
	}

	/**
	 * Returns a set with the degeneration keys.
	 * @return A set with the degeneration keys.
	 */
	public Set<String> getDegnerationKeys() {
		return this.degenerations.keySet();
	}

	/**
	 * Returns a set with a degeneration keys.
	 * @param d A Degeneration 
	 * @return A set with a degeneration keys.
	 */
	public Set<String> getKeys(Degeneration d) {
		return d.getDegenerationValues().keySet();
	}

	/**
	 * Returns an instance of Constitutive Model according with the material.
	 * @param m The material 
	 * @return An instance of Constitutive Model according with the material.
	 */
	public ConstitutiveModel getConstitutiveModel(Material m) {
		return m.getConstitutiveModel();
	}
}
