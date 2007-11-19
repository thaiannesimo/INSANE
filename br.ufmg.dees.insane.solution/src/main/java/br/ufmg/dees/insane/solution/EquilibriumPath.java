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
package br.ufmg.dees.insane.solution;

import java.io.Serializable;
import java.util.Observable;
import java.util.Observer;

/** 
 * A class defining an Equilibrium Path.
 *
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca
 * @since March 2005, last modified September 2007
 */
public abstract class EquilibriumPath extends Observable implements Solution, Observer, Serializable {

	private static final long serialVersionUID = 1L;
	private int numMaxSteps;
	private int currentStep;
	private String label;
	
	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return label;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(String lbl) {
		this.label = lbl;
	}

	/**
	 * The constructor method.
	 */
	public EquilibriumPath() {
	}    
	
	/**
	 * Returns the current step.
	 * @return The current step.
	 */
	public int getCurrentStep() {
		return currentStep;
	}

	/**
	 * @return Returns the numMaxSteps.
	 */
	public int getNumMaxSteps() {
		return numMaxSteps;
	}

	/**
	 * Sets the maximum number of steps.
	 * @param numMS the maximum number of steps
	 */
	public void setNumMaxSteps(int numMS) {
		numMaxSteps = numMS;
	}

	/** {@inheritDoc} */
	@Override
	public void update(Observable o, Object arg) {
		this.hasChanged();
		this.setChanged();
		this.notifyObservers(this);
	}

	/**
	 * @param cStep the currentStep to set
	 */
	public void setCurrentStep(int cStep) {
		this.currentStep = cStep;
	}

}
