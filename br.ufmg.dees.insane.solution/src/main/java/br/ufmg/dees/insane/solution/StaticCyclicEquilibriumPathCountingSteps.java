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
import br.ufmg.dees.insane.util.loads.LoadCombination;

/**
 * A class defining a Static Equilibrium Path.
 * @author Lívia Ramos
 * @since 07/05/2019
 */
public class StaticCyclicEquilibriumPathCountingSteps extends StaticEquilibriumPath {

  
  private static final long serialVersionUID = 1L;

  /** Number of cycles of unloading and reloading.
   */
  private int nCycles;
  
  /** Script of unloading-loading.
   * size = 2*number of cycles
   * fist the number of the step that starts the unloading
   * second the number of the step that starts the reloading
   */
  private int[] script = new int[this.getNCycles() * 2];
  
  
  public int getNCycles() {
    return nCycles;
  }


  public void setNCycles(int nCycles) {
    this.nCycles = nCycles;
  }


  public int[] getScript() {
    return script;
  }


  public void setScript(int[] script) {
    this.script = script;
  }


  /**
   * The constructor of this class.
   */
  public StaticCyclicEquilibriumPathCountingSteps() {

  }

  
  @Override
  public void execute() throws Exception {
    int cont = 0;
    step.addObserver(this);
    step.setIterativeStrategy(iterativeStrategy[cont]);
    step.setSolverType(this.getSolverType());

    System.out.println("Solving for Load Combination " + loadCombination.getLabel());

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

      System.out.println("\n Step: " + this.getCurrentStep() + "/" + this.getNumMaxSteps());

      iterativeStrategy[cont].setStep(step);
      step.setLabel(this.getCurrentStep());
      
      //lívia - INÍCIO
      
      this.setNCycles(4);
      int[] aux = {15, 25, 45, 55, 75, 85, 105, 115};
      this.setScript(aux);
      
      for (int i = 0; i < this.getScript().length; i = i + 2) {
        int initCycle = this.getScript()[i];
        int endCycle = this.getScript()[i + 1];
        //-----------------------------Unloading------------------------------//
        if (this.getCurrentStep() == initCycle) {
          this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
        }
        //-----------------------------Reloading------------------------------//
        if (this.getCurrentStep() == endCycle) {
          this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
        }
      }
            
      //**************************** 1st Cyclic*****************************//
      //-----------------------------Unloading------------------------------//
      /*if (this.getCurrentStep() == 15) {
        this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
      }
      //-----------------------------Reloading------------------------------//
      if (this.getCurrentStep() == 25) {
        this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
      }
      
      //**************************** 2nd Cyclic*****************************/
      //-----------------------------Unloading------------------------------//
      /*if (this.getCurrentStep() == 45) {
        this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
      }
      //-----------------------------Reloading------------------------------//
      if (this.getCurrentStep() == 55) {
        this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
      }
      
      //**************************** 3rd Cyclic*****************************/
      //-----------------------------Unloading------------------------------//
      /*if (this.getCurrentStep() == 75) {
        this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
      }
      //-----------------------------Reloading------------------------------//
      if (this.getCurrentStep() == 85) {
        this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
      }
      
      //**************************** 4th Cyclic*****************************/
      //-----------------------------Unloading------------------------------//
      /*if (this.getCurrentStep() == 105) {
        this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
      }
      //-----------------------------Reloading------------------------------//
      if (this.getCurrentStep() == 115) {
        this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
      }
      
      //lívia - FIM*/
      
      step.execute();
      step.getAssembler().setIterationEnd();
      if (!(step.getConvergence())) {
        break;
      } else {
        LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
        step.getAssembler().addLoading(lcomb);
        step.getAssembler().update();
        this.setCurrentStep(this.getCurrentStep() + 1);
      }
    } while (this.getCurrentStep() <= this.getNumMaxSteps());
  }

 
}