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
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/**
 * A class defining a Static Equilibrium Path.
 * @author Lívia Ramos
 * @since 07/05/2019
 */
public class StaticCyclicEquilibriumPathLoadLimit extends StaticEquilibriumPath {

  
  private static final long serialVersionUID = 1L;
  
  /** Maximum previous load. 
   */
  private double previousLoad = 0.0;
  
  private double MaximumLoad = 0.0;
  
  
  /**This variable says if load limit have already occurred.
   */
  private boolean loadLimitOccurred = false;

  /** Number of cycles of unloading and reloading.
   */
  private int nCycles = 3;
  
  /** Script of unloading-loading.
   * size = 2*number of cycles
   * fist the number of the step that starts the unloading
   * second the number of the step that starts the reloading
   */
  private double[] script;
  
  private int auxCount = 1;
  
  private int i = 0;
  
  
  public int getAuxCount() {
    return auxCount;
  }


  public int getI() {
    return i;
  }


  public void setI(int i) {
    this.i = i;
  }


  public void setAuxCount(int auxCount) {
    this.auxCount = auxCount;
  }


  public int getNCycles() {
    return nCycles;
  }


  public void setNCycles(int nCycles) {
    this.nCycles = nCycles;
  }


  public double[] getScript() {
    return script;
  }


  public void setScript(double[] script) {
    this.script = script;
  }

  

  public boolean isLoadLimitOccurred() {
    return loadLimitOccurred;
  }


  public void setLoadLimitOccurred(boolean loadLimitOccurred) {
    this.loadLimitOccurred = loadLimitOccurred;
  }
  
  


  public double getPreviousLoad() {
    return previousLoad;
  }


  public void setPreviousLoad(double previousLoad) {
    this.previousLoad = previousLoad;
  }


  /**
   * The constructor of this class.
   */
  public StaticCyclicEquilibriumPathLoadLimit() {

  }
   
  public double getMaximumLoad() {
    return MaximumLoad;
  }


  public void setMaximumLoad(double maximumLoad) {
    MaximumLoad = maximumLoad;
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
      
      //this.setNCycles(1);
      double[] aux = {0.9, 0.1, 0.8, 0.1, 0.5, 0.1};
      this.setScript(aux);
      
      StandardNewtonRaphson sNr = (StandardNewtonRaphson) this.step;
      double loadLimit = 0.0;
      
      if (sNr.getIterativeStrategy() instanceof DisplacementControl) {
        DisplacementControl dC = (DisplacementControl) sNr.getIterativeStrategy();
        String labelNode = dC.getNodeControl();
        Model model = this.getAssembler().getModel();
        Node nodeControl = model.getNode(labelNode);
        int directionControl = dC.getDirectionControl(); //1 - dx//2 - dy//3 - dz
        PointValues equations = nodeControl.getNodeValues(Node.EQUATIONS);
        int eq = equations.getIntPointValue(directionControl - 1);
        loadLimit = sNr.getP().getElement(eq - 1);
      }
      
      double currentLoad = (this.step.getLoadFactorTotal() * loadLimit);
      System.out.println("\n LoadCurrent: " + currentLoad);
      if (currentLoad >= this.getMaximumLoad()) {
        this.setMaximumLoad(currentLoad);
        System.out.println("\n LoadgetMaximum: " + this.getMaximumLoad());
        System.out.println("\n LoadPrevious: " + this.getPreviousLoad());
      } else {
        this.setLoadLimitOccurred(true);
        System.out.println("\n LoadgetMaximum: " + this.getMaximumLoad());
        System.out.println("\n LoadPrevious: " + this.getPreviousLoad());
      }
      
      double tol = 0.01;
      //int i = 0;
      
      if (i < this.getScript().length) {
        double auxUnloading = this.getScript()[i];
        double auxReloading = this.getScript()[i + 1];
        
        //-----------------------------Unloading------------------------------//
        if ((currentLoad < auxUnloading * this.getMaximumLoad()) && this.isLoadLimitOccurred() && this.getAuxCount() == 1 && (currentLoad < this.getPreviousLoad())) {
          this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
          this.setAuxCount(2);
          System.out.println("Cycle " + (i + 1) + " started!");
        }
        //-----------------------------Reloading------------------------------//
        if ((currentLoad < auxReloading * this.getMaximumLoad()) && this.isLoadLimitOccurred() && this.getAuxCount() == 2 && (currentLoad < this.getPreviousLoad())) {
          this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
          this.setAuxCount(1);
          System.out.println("Cycle " + (i + 1) + " ended!");
          this.setI(this.getI() + 2);
        }
        
        /*if ((this.step.getLoadFactorTotal() * loadLimit < auxUnloading * this.getPreviousLoad()) && this.isLoadLimitOccurred() && this.getAuxCount() == 3 && auxUnloading == this.getScript()[i]) {
          this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
          this.setAuxCount(4);
        }
        //-----------------------------Reloading------------------------------//
        if ((this.step.getLoadFactorTotal() * loadLimit < auxReloading * this.getPreviousLoad()) && this.isLoadLimitOccurred() && this.getAuxCount() == 4 && auxReloading == this.getScript()[i + 1]) {
          this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
          this.setAuxCount(5);
        }*/
       
        
        //-----------------------------Unloading------------------------------//
        /*if ((this.step.getLoadFactorTotal() * loadLimit - auxUnloading * this.getPreviousLoad() < tol) && this.isLoadLimitOccurred() && this.getNCycles() == 1) {
          this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
          this.setNCycles(2);
        }
        //-----------------------------Reloading------------------------------//
        if ((this.step.getLoadFactorTotal() * loadLimit - auxReloading * this.getPreviousLoad() < tol) && this.isLoadLimitOccurred() && this.getNCycles() == 2) {
          this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
          this.setNCycles(3);
        }*/

          
      }
  
      //double test = (this.step.getLoadFactorTotal() * loadLimit);
      //this.setPreviousLoad(test);
      
        
        //= sNr.getLoadFactorTotal() * sNr.getP().scale(s, v1);; // resolver com multiplicar deltaL * P
        // int endCycle = this.getScript()[i + 1];
        //-----------------------------Unloading------------------------------//
       // if (this.getCurrentStep() == initCycle) {
       //  this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
       // }
        //-----------------------------Reloading------------------------------//
        //if (this.getCurrentStep() == endCycle) {
          //this.step.getIterativeStrategy().setLoadFactor(this.step.getIterativeStrategy().getLoadFactor() * -1.0);
        //}
      //}
            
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
        this.setPreviousLoad(currentLoad);
        step.getAssembler().update();
        this.setCurrentStep(this.getCurrentStep() + 1);
      }
    } while (this.getCurrentStep() <= this.getNumMaxSteps());
  }

 
}