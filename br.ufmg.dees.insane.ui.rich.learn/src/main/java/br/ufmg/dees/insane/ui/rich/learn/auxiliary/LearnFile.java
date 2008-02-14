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

package br.ufmg.dees.insane.ui.rich.learn.auxiliary;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

/**
 * LearnFile is a class that contains all information to save.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class LearnFile implements Serializable {

	private static final long serialVersionUID = 1L;
	private Model model;
	private Solution solution;
	private ArrayList<Vertex> points;
	private LearnViewState viewState;

	/**
	 * The Constructor method for this class.
	 */
	public LearnFile() {
	}

	/**
	 * Return the model.
	 * @return model The femModel
	 */
	public Model getModel() {
		return model;
	}

	/**
	 * Set the model.
	 * @param model The femModel
	 */
	public void setModel(Model model) {
		this.model = model;
	}

	/**
	 * Return the points.
	 * @return points The points
	 */
	public ArrayList<Vertex> getPoints() {
		return points;
	}

	/**
	 * Set the points.
	 * @param points The points
	 */
	public void setPoints(ArrayList<Vertex> points) {
		this.points = points;
	}

	/**
	 * Return the view state.
	 * @return viewState The view state
	 */
	public LearnViewState getViewState() {
		return viewState;
	}

	/**
	 * Set the view state.
	 * @param viewState The view state
	 */
	public void setViewState(LearnViewState viewState) {
		this.viewState = viewState;
	}

	/**
	 * Return the solution.
	 * @return solution The solution
	 */
	public Solution getSolution() {
		return solution;
	}

	/**
	 * Set the solution.
	 * @param solution The solution
	 */
	public void setSolution(Solution solution) {
		this.solution = solution;
	}
}
