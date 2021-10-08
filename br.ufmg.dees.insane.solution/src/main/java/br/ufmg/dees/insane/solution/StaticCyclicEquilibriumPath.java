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

import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.cyclecontrol.CycleControl;
import br.ufmg.dees.insane.util.loads.LoadCombination;

/**
 * A class defining a Static Cyclic Equilibrium Path.
 * @author Lívia Ramos
 * @since 07/05/2019
 */
public class StaticCyclicEquilibriumPath extends StaticEquilibriumPath {

  
  private static final long serialVersionUID = 1L;

  /** Variable responsible for the cyclic process. 
   */
  private CycleControl cycleControl;
  public static int aditionalSteps=0;
  
  
  /**
   * The constructor of this class.
   */
  public StaticCyclicEquilibriumPath() {

  }

  
  @Override
  public void execute() throws Exception {
    int cont = 0;
    step.addObserver(this);
    step.setIterativeStrategy(iterativeStrategy[cont]);
    step.setSolverType(this.getSolverType());

    //System.out.println("Solving for Load Combination " + loadCombination.getLabel());

    // Persisting initial conditions
    step.getAssembler().setXp();
    this.setCurrentStep(0);
    step.setLabel(this.getCurrentStep());
    step.update();
    step.getAssembler().update();
    this.setCurrentStep(1);

    step.getAssembler().addLoading(loadCombination);

    this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
    this.step.setConstantLoad(this.getAssembler().setConstantLoad());

    //CountingStepsCycleControl countingSteps = new CountingStepsCycleControl(this,(StandardNewtonRaphson)step);
    do {
      if (step.getAssembler() instanceof XFemAssembler) {
        this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
        this.step.setConstantLoad(this.getAssembler().setConstantLoad());
      } else if (step.getAssembler() instanceof GFemAssembler) {
        if (((GFemModel) step.getAssembler().getModel()).isWithCrackPropagation()) {
          this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
          this.step.setConstantLoad(this.getAssembler().setConstantLoad());
        }
      }

      //System.out.println("\n Step: " + this.getCurrentStep() + "/" + this.getNumMaxSteps());
      //livia
      if (this.getCurrentStep() == 72) {
       // System.out.println("entra aqui!");
      }

      iterativeStrategy[cont].setStep(step);
      step.setLabel(this.getCurrentStep());
      
      //cycle process
    //TODO UNDO THIS MODIFICATION
//      this.cycleControl.setUpCycle();         
      //cycle process
      
      step.execute();
      step.getAssembler().setIterationEnd();
      if (!(step.getConvergence())) {
        break;
      } else {
        // corrigir System.out.println(step.getAssembler().getModel().getElementsList().get(0).getDegenerations().get(0).EIGENVALUES_DIVAR.get + " ; " + step.getIterativeStrategy().getLoadFactor());
        LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
        step.getAssembler().addLoading(lcomb);
        step.getAssembler().update();
        this.setCurrentStep(this.getCurrentStep() + 1);
      }
    //cycle process
    this.cycleControl.setUpCycle();   
    } while (this.getCurrentStep() <= (this.getNumMaxSteps()+aditionalSteps));
    aditionalSteps=0;
  }


  public CycleControl getCycleControl() {
    return cycleControl;
  }


  public void setCycleControl(CycleControl cycleControl) {
    this.cycleControl = cycleControl;
  }

 
}