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
 * A class defining a Static Equilibrium Path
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
	
	@Override
	public void execute() throws Exception{
		int cont = 0;
		currentStep = 1;
		step.getAssembler().init();
		step.addObserver(this);
		step.setIterativeStrategy(iterativeStrategy[cont]);
		
		System.out.println("Solving for Load Combination "+ loadCombination.getLabel());
		step.getAssembler().addLoading(loadCombination);

		this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
		this.step.setConstantLoad(this.getAssembler().setConstantLoad());
		
		do{
			iterativeStrategy[cont].setStep(step);
			step.setLabel(this.currentStep);
			step.execute();
			if (!(step.getConvergence())){
				if(cont < (iterativeStrategy.length)-1){
					cont++;
					step.setIterativeStrategy(iterativeStrategy[cont]);
				}
				step.setNumMaxIterations(this.changeNumMaxIterations);
				step.setTolerance(this.changeTolerance);
			}
			else{
				LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
				step.getAssembler().addLoading(lcomb);
				step.getAssembler().update();
				currentStep++;
			}
		}
		while(currentStep <= numMaxSteps);	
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
	
	@Override
	public Assembler getAssembler() {
		return this.step.getAssembler();
	}

	@Override
	public void setAssembler(Assembler assembler) {
		this.step.setAssembler(assembler);
	}

	@Override
	public LoadCombination getLoadCombination() {
		return loadCombination;
	}

	@Override
	public void setLoadCombination(LoadCombination loadCombination) {
		this.loadCombination = loadCombination;
	}
}