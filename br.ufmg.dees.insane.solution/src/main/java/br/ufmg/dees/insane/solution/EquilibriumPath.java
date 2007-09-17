/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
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
package br.ufmg.dees.insane.solution;

import java.io.Serializable;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.step.Step;

/** 
 * A class defining an Equilibrium Path
 *
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca
 * @since March 2005, last modified September 2007
 */
public abstract class EquilibriumPath extends Observable implements Solution, Observer, Serializable {

	protected static final long serialVersionUID = 1L;
	protected int numMaxSteps;    
	protected Step step;
	protected IterativeStrategy[] iterativeStrategy;
	protected double changeLoadFactor;
	protected double changeTolerance;
	protected int changeNumMaxIterations;
	protected int currentStep;
	protected String label;

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.solution.Solution#getLabel()
	 */
	public String getLabel() {
		return label;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.solution.Solution#setLabel(java.lang.String)
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * The constructor method
	 */
	public EquilibriumPath() {
	}    

	/**
	 * The constructor method
	 * @param numMaxSteps the maximum number of steps
	 * @param numMaxIterations the maximum number of iteration
	 * @param loadFactor the specified first load factor
	 * @param tolerance the tolerance to check the convergence
	 */
	public EquilibriumPath(int numMaxSteps, Step sp, IterativeStrategy[] is, double clf, double ctol, int cnmi) {
		this.numMaxSteps = numMaxSteps;
		this.step = sp;
		this.iterativeStrategy = is;
		this.changeLoadFactor = clf;
		this.changeTolerance = ctol;
		this.changeNumMaxIterations = cnmi;
	}    

	/**
	 * @param changeNMI the new umber of maximum iteration
	 */
	public void setChangeNumMaxIterations(int changeNMI){
		changeNumMaxIterations = changeNMI;
	}		

	/**
	 * @return the current maximum number of iterations
	 */
	public int getChangeNumMaxIterations(){
		return changeNumMaxIterations;
	}		

	public void setChangeTolerance(double changeTol){
		changeTolerance = changeTol;
	}		

	public double getChangeTolerance(){
		return changeTolerance;
	}	

	public void setChangeLoadFactor(double changeLF){
		changeLoadFactor = changeLF;
	}	

	public double getChangeLoadFactor(){

		return changeLoadFactor;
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

	public IterativeStrategy[] getIterativeStrategy() {
		return iterativeStrategy;
	}

	public void setIterativeStrategy(IterativeStrategy[] itestr){
		iterativeStrategy = itestr;
	}

	public void setNumMaxInterations(int nmi){
		this.step.setNumMaxIterations(nmi);
	}

	public void setTolerance(double tol){
		this.step.setTolerance(tol);
	}

	public Step getStep(){
		return step;
	}

	public void setStep(Step sp){
		this.step = sp;
	}

	public abstract void execute() throws Exception;

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.solution.Solution#getAssembler()
	 */
	public Assembler getAssembler() {
		return this.step.getAssembler();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.solution.Solution#setAssembler(br.ufmg.dees.insane.assembler.Assembler)
	 */
	public void setAssembler(Assembler assembler) {
		this.step.setAssembler(assembler);
	}

	/* (non-Javadoc)
	 * @see java.util.Observer#update(java.util.Observable, java.lang.Object)
	 */
	public void update(Observable o, Object arg) {
		this.hasChanged();
		this.setChanged();
		this.notifyObservers(this);
	}

}
