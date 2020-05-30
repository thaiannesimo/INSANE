package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.notifications.EventNotifier;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class StaticEquilibriumPathGlobalLocal extends StaticEquilibriumPath implements PropertyChangeListener {
  
  private static final long serialVersionUID = 1L;
  
  @Override
  public void execute() throws Exception {
    
    System.out.println("Solving for Load Combination " + loadCombination.getLabel());

    // Declaring counter 
    int cont = 0;
    
    // Listening to step now
    step.addObserver(this);
    
    // Setting iterative strategy
    step.setIterativeStrategy(iterativeStrategy[cont]);

    // Persisting initial conditions
    step.getAssembler().setXp();
    this.setCurrentStep(0);
    step.setLabel(this.getCurrentStep());
    step.update(); // to generate the STEP-000 file
    step.getAssembler().update();
    
    // Begin step
    // Setting up Newton-Raphson
    this.setCurrentStep(1); // 1st step now
    this.step.getAssembler().addLoading(loadCombination);
    this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
    this.step.setConstantLoad(this.getAssembler().setConstantLoad());

    do {
      // Checks for Xfem and Gfem
      if (step.getAssembler() instanceof XFemAssembler) {
        this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
        this.step.setConstantLoad(this.getAssembler().setConstantLoad());
      } else if (step.getAssembler() instanceof GFemAssembler) {
        // "PQ PRECISA DESSA PERGUNTA AQUI DENTRO?" == LINHA 37
        if (((GFemModel) step.getAssembler().getModel()).isWithCrackPropagation()) {
          this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
          this.step.setConstantLoad(this.getAssembler().setConstantLoad());
        }
      }

      System.out.println("\n Step: " + this.getCurrentStep() + "/" + this.getNumMaxSteps());

      // Referencing step inside the iterative strategy
      iterativeStrategy[cont].setStep(step);
      
      // Labeling the step
      step.setLabel(this.getCurrentStep());

      // Solving global problem
      step.execute();
      
      // Set iteration end (works just for some analysis models - useless for gfem)
      step.getAssembler().setIterationEnd();
      
      // Checking if step have converged
      if (!(step.getConvergence())) {
        // If not, end solution
        break;
        
      } else {
        // If so, next increment
        LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
        step.getAssembler().addLoading(lcomb);
        step.getAssembler().update(); // triggers persistence of model
        this.setCurrentStep(this.getCurrentStep() + 1);
      }
      
    } while (this.getCurrentStep() <= this.getNumMaxSteps()); // end step
  
  } // end execute()

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    // The received event is re-sent to the solution listener
    eventNotifier.firePropertyChange(evt);
  }

} // end class
