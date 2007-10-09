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
 * A class defining an Equilibrium Path
 *
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca
 * @since March 2005, last modified September 2007
 */
public abstract class EquilibriumPath extends Observable implements Solution, Observer, Serializable {

	protected static final long serialVersionUID = 1L;
	protected int numMaxSteps;
	protected int currentStep;
	protected String label;
	
	@Override
	public String getLabel() {
		return label;
	}

	@Override
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * The constructor method
	 */
	public EquilibriumPath() {
	}    
	
	public int getCurrentStep(){
		return currentStep;
	}

	/**
	 * @return Returns the numMaxSteps.
	 */
	public int getNumMaxSteps() {
		return numMaxSteps;
	}

	public void setNumMaxSteps(int numMS){
		numMaxSteps = numMS;
	}
	
	public abstract void execute() throws Exception;

	@Override
	public void update(Observable o, Object arg) {
		this.hasChanged();
		this.setChanged();
		this.notifyObservers(this);
	}

}