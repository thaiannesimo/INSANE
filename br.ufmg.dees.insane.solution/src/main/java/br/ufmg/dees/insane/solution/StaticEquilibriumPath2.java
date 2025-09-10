package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCombination;

public class StaticEquilibriumPath2 extends StaticEquilibriumPath {
  
  private static final long serialVersionUID = 1L;
  protected Step step2;
  protected IterativeStrategy[] iterativeStrategy2;

  public StaticEquilibriumPath2() {
    // TODO Auto-generated constructor stub
  }
  
  @Override
  public void execute() throws Exception {
    int cont = 0;
    step.addObserver(this);
    step2.addObserver(this);
    step.setIterativeStrategy(iterativeStrategy[cont]);
    step2.setIterativeStrategy(iterativeStrategy2[cont]);
    step.setSolverType(this.getSolverType());
    step2.setSolverType(this.getSolverType());

    System.out.println("Solving for Load Combination " + loadCombination.getLabel());

    // Persisting initial conditions
    step.getAssembler().setXp();
    step2.getAssembler().setXp();
    this.setCurrentStep(0);
    step.setLabel(this.getCurrentStep());
    step2.setLabel(this.getCurrentStep());
    step.update();
    step2.update();
    step.getAssembler().update();
    step2.getAssembler().update();
    this.setCurrentStep(1);

    step.getAssembler().addLoading(loadCombination);
    step2.getAssembler().addLoading(loadCombination);

    this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
    this.step2.setProportionalLoad(this.getAssembler().setProportionalLoad());
    this.step.setConstantLoad(this.getAssembler().setConstantLoad());
    this.step2.setConstantLoad(this.getAssembler().setConstantLoad());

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

      System.out.println("\n Elastic Step: " + this.getCurrentStep() + "/" + this.getNumMaxSteps());

      iterativeStrategy[cont].setStep(step);
      step.setLabel(this.getCurrentStep());
      
      IVector q_init = ((StandardNewtonRaphson) step).getQ();
      IVector p_init = step.getProportionalLoad();
      IVector dx_init = step.getDx();
      IVector x_init = step.getX();
      IVector r_init = ((StandardNewtonRaphson) step).getR();
      double initialLFTotal = step.getLoadFactorTotal();
      
      step.execute();
      if (!(step.getConvergence())) {
        break;
      } else {
        ((GFemAssembler) step2.getAssembler()).setAdditionalXu(step.getAssembler().getXu());
        //LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
        //step.getAssembler().addLoading(lcomb);
        //step.getAssembler().update(); 
      }
      
      // Step 2
      /*if (step2.getAssembler() instanceof XFemAssembler) {
        this.step2.setProportionalLoad(this.getAssembler().setProportionalLoad());
        this.step2.setConstantLoad(this.getAssembler().setConstantLoad());
      } else if (step.getAssembler() instanceof GFemAssembler) {
        if (((GFemModel) step.getAssembler().getModel()).isWithCrackPropagation()) {
          this.step2.setProportionalLoad(this.getAssembler().setProportionalLoad());
          this.step2.setConstantLoad(this.getAssembler().setConstantLoad());
        }
      } */

      System.out.println("\n Cohesive Step: " + this.getCurrentStep() + "/" + this.getNumMaxSteps());

      iterativeStrategy2[cont].setStep(step2);
      step2.setLabel(this.getCurrentStep());
      
      ((StandardNewtonRaphson) step2).setQ(q_init);
      step2.setProportionalLoad(p_init);
      ((StandardNewtonRaphson) step2).setDx(dx_init);
      ((StandardNewtonRaphson) step2).setX(x_init);
      ((StandardNewtonRaphson) step2).setR(r_init);
      step2.setLoadFactorTotal(initialLFTotal);
      
      step2.execute();
      if (!(step2.getConvergence())) {
        break;
      } else {
        LoadCombination lcomb2 = step2.getAssembler().getModel().getLoadCombinationsList().get(0);
        step2.getAssembler().addLoading(lcomb2);
        step2.getAssembler().update();
        this.setCurrentStep(this.getCurrentStep() + 1); 
      }
    } while (this.getCurrentStep() <= this.getNumMaxSteps());
  }
  
  /**
   * Returns iterative strategy 2 array.
   * 
   * @return iterative strategy 2 array
   */
  public IterativeStrategy[] getIterativeStrategy2() {
    return iterativeStrategy2;
  }

  /**
   * Sets iterative strategy 2 array.
   * 
   * @param itestr2 the iterative strategy 2 array.
   */
  public void setIterativeStrategy2(IterativeStrategy[] itestr2) {
    iterativeStrategy2 = itestr2;
  }
  
  /**
   * Returns the step2.
   * 
   * @return the step2
   */
  public Step getStep2() {
    return step2;
  }

  /**
   * Sets the step2.
   * 
   * @param sp2 the step2 to set
   */
  public void setStep2(Step sp2) {
    this.step2 = sp2;
  }
  
  @Override
  public void setAssembler(Assembler assembler) {
    this.step.setAssembler(assembler);
    this.step2.setAssembler(assembler);
  }

}
