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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.step.Step;

/** 
 * A class defining a Static Equilibrium Path.
 *
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca
 * @since March 2005, last modified October 2007
 */
public class StaticEquilibriumPath extends EquilibriumPath {
	
	private static final long serialVersionUID = 1L;
	private Step step;
	private IterativeStrategy[] iterativeStrategy;
	private double changeLoadFactor;
	private double changeTolerance;
	private int changeNumMaxIterations;
	private LoadCombination loadCombination;
	
	/** {@inheritDoc} */
	@Override
	public void execute() throws Exception {
		int cont = 0;
		this.setCurrentStep(1);
		step.addObserver(this);
		step.setIterativeStrategy(iterativeStrategy[cont]);
		
		System.out.println("Solving for Load Combination " + loadCombination.getLabel());
		
		//Persisting initial conditions
		step.getAssembler().setXp();
		this.setCurrentStep(0);
		step.setLabel(this.getCurrentStep());
		step.update();
		step.getAssembler().update();
		this.setCurrentStep(1);
		
		step.getAssembler().addLoading(loadCombination);

		this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
		this.step.setConstantLoad(this.getAssembler().setConstantLoad());
		
		do {
			iterativeStrategy[cont].setStep(step);
			step.setLabel(this.getCurrentStep());
			step.execute();
			if (!(step.getConvergence())) {
				if (cont < (iterativeStrategy.length) - 1) {
					cont++;
					step.setIterativeStrategy(iterativeStrategy[cont]);
				}
				step.setNumMaxIterations(this.changeNumMaxIterations);
				step.setTolerance(this.changeTolerance);
			} else {
				LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
				step.getAssembler().addLoading(lcomb);
				step.getAssembler().update();
				this.setCurrentStep(this.getCurrentStep() + 1);
			}
		}
		while(this.getCurrentStep() <= this.getNumMaxSteps());	
	}
	
	/**
	 * @param changeNMI the new number of maximum iteration
	 */
	public void setChangeNumMaxIterations(int changeNMI) {
		changeNumMaxIterations = changeNMI;
	}

	/**
	 * @return the current maximum number of iterations
	 */
	public int getChangeNumMaxIterations() {
		return changeNumMaxIterations;
	}

	/**
	 * Sets change tolerance.
	 * @param changeTol the change tolerance to set
	 */
	public void setChangeTolerance(double changeTol) {
		changeTolerance = changeTol;
	}

	/** {@inheritDoc} */
	public double getChangeTolerance() {
		return changeTolerance;
	}

	/**
	 * Sets change load factor.
	 * @param changeLF the change load factor to set
	 */
	public void setChangeLoadFactor(double changeLF) {
		changeLoadFactor = changeLF;
	}

	/**
	 * Returns change load factor.
	 * @return change load factor
	 */
	public double getChangeLoadFactor() {
		return changeLoadFactor;
	}
	
	/**
	 * Returns iterative strategy array.
	 * @return iterative strategy array
	 */
	public IterativeStrategy[] getIterativeStrategy() {
		return iterativeStrategy;
	}

	/**
	 * Sets iterative strategy array.
	 * @param itestr the iterative strategy array.
	 */
	public void setIterativeStrategy(IterativeStrategy[] itestr) {
		iterativeStrategy = itestr;
	}

	/**
	 * Sets the maximum number of iterations.
	 * @param nmi the maximum number of iterations
	 */
	public void setNumMaxIterations(int nmi) {
		this.step.setNumMaxIterations(nmi);
	}

	/**
	 * Sets tolerance.
	 * @param tol the tolerance to set
	 */
	public void setTolerance(double tol) {
		this.step.setTolerance(tol);
	}

	/**
	 * Returns the step.
	 * @return the step
	 */
	public Step getStep() {
		return step;
	}

	/**
	 * Sets the step.
	 * @param sp the step to set
	 */
	public void setStep(Step sp) {
		this.step = sp;
	}
	
	/** {@inheritDoc} */
	@Override
	public Assembler getAssembler() {
		return this.step.getAssembler();
	}

	/** {@inheritDoc} */
	@Override
	public void setAssembler(Assembler assembler) {
		this.step.setAssembler(assembler);
	}

	/** {@inheritDoc} */
	@Override
	public LoadCombination getLoadCombination() {
		return loadCombination;
	}

	/** {@inheritDoc} */
	@Override
	public void setLoadCombination(LoadCombination loadCombination) {
		this.getAssembler().getModel().setCurrentLoadCombination(loadCombination.getLabel());
		this.loadCombination = loadCombination;
	}
}
