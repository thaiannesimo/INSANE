/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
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

import br.ufmg.dees.insane.model.femModel.loads.LoadCombination;

/** 
 * A class defining a Static Equilibrium Path
 *
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca
 * @since March 2005, last modified September 2007
 */
public class StaticEquilibriumPath extends EquilibriumPath {
	
	protected static final long serialVersionUID = 1L;
	
	@Override
	public void execute() throws Exception{
		int cont = 0;
		currentStep = 1;
		step.getAssembler().init();
		step.addObserver(this);
		step.setIterativeStrategy(iterativeStrategy[cont]);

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

}