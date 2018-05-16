package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuper;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonGlobalLocal;
import br.ufmg.dees.insane.util.loads.LoadCombination;

public class StaticEquilibriumPathGlobalLocal extends StaticEquilibriumPath {
  
  private static final long serialVersionUID = 1L;
  
  private LocalSetuper localSetuper;

  @Override
  public void execute() throws Exception {
    int cont = 0;
    step.addObserver(this);
    step.setIterativeStrategy(iterativeStrategy[cont]);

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
      
      // SetUp Local problem
      if(((StandardNewtonRaphsonGlobalLocal) this.step).isThereLocalProblem()) {
        // lembrar do buildLocalProblem
        localSetuper.setUpLocalProblem();
      }
      
      step.execute();
      step.getAssembler().setIterationEnd();
      if (!(step.getConvergence())) {
        break;
      } else {
        LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
        step.getAssembler().addLoading(lcomb);
        step.getAssembler().update();
        this.setCurrentStep(this.getCurrentStep() + 1);
        ((StandardNewtonRaphsonGlobalLocal) this.step).setThereLocalProblem(true);
      }
    } while (this.getCurrentStep() <= this.getNumMaxSteps());
  }

  public LocalSetuper getLocalSetuper() {
    return localSetuper;
  }

  public void setLocalSetuper(LocalSetuper localSetuper) {
    this.localSetuper = localSetuper;
  }
  
  

}
