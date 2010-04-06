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
package br.ufmg.dees.insane.persistence;

import java.io.Serializable;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.solution.Solution;

/**
 * Class representing StepModel.
 * @author Samuel Penna
 * @since 2007
 */
public class StepModel implements Serializable {

	private static final long serialVersionUID = 1L;

	private double finalLoadFactor;
	private Solution solution;
	private int stepLabel;
	private Model model;
	private Combinable combinable;

	/**
	 * Constructor.
	 * @param model model
	 * @param solution solution
	 * @param lf lf
	 * @param combinable combinable
	 */
	public StepModel(Model model, Solution solution, double lf, Combinable combinable) {
		this.model = model;
		this.solution = solution;
		this.finalLoadFactor = lf;
		this.combinable = combinable;
	}

	/**
	 * Returns final load factor.
	 * @return final load factor
	 */
	public double getFinalLoadFactor() {
		return finalLoadFactor;
	}

	/**
	 * Sets final load factor.
	 * @param finalLoadFactor final load factor
	 */
	public void setFinalLoadFactor(double finalLoadFactor) {
		this.finalLoadFactor = finalLoadFactor;
	}

	/**
	 * Returns model.
	 * @return model
	 */
	public Model getModel() {
		return model;
	}

	/**
	 * Sets model.
	 * @param model model
	 */
	public void setModel(Model model) {
		this.model = model;
	}

	/**
	 * Returns step label.
	 * @return step label
	 */
	public int getStepLabel() {
		return stepLabel;
	}

	/**
	 * Sets step label.
	 * @param stpLabel step label
	 */
	public void setStepLabel(int stpLabel) {
		stepLabel = stpLabel;
	}

	/**
	 * Returns solution.
	 * @return solution
	 */
	public Solution getSolution() {
		return solution;
	}

	/**
	 * Sets solution.
	 * @param solution solution
	 */
	public void setSolution(Solution solution) {
		this.solution = solution;
	}
	
	/**
	 * Returns combinable.
	 * @return combinable
	 */
	public Combinable getCombinable() {
		return combinable;
	}

	/**
	 * Sets combinable.
	 * @param combinable combinable
	 */
	public void setCombinable(Combinable combinable) {
		this.combinable = combinable;
	}

}
