package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.StaticEquilibriumPathGlobalLocal;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonGlobalLocal;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.notifications.OutputEvent;
import br.ufmg.dees.insane.util.notifications.SetUpGlobalProblemEvent;
import br.ufmg.dees.insane.util.notifications.SetUpLocalProblemEvent;
import br.ufmg.dees.insane.util.notifications.SolveLocalProblemEvent;

import java.beans.PropertyChangeEvent;

/**
 * This class runs a Nonlinear Global-Local analysis.
 * 
 * <p>In this simulation the global problem is considered physically nonlinear.
 * The increments and iterations are performed in the global problem, and the
 * local problem, although has a 'inelastic' material type, is solved in a linear
 * (secant) manner.
 * 
 * @author Humberto Monteiro
 *
 */
public class GlobalLocalPhysicallyNonlinearSimulationManager extends GlobalLocalSimulationManager {

  // # BEGIN METHODS #

  /**
   * {@inheritDoc}.
   */
  @Override
  public void execute() {
    this.setUpGlobalProblem();
    this.solveGlobalProblem();
  }

  /**
   * {@inheritDoc}.
   */
  @Override
  public void solveGlobalProblem() {

    System.out.println("\nSolving Global Problem");

    // The global model
    Model globalModel = globalLocalDataManager.getGlobalModel();
    
    // The global assembler
    globalAssembler.setModel(globalModel);
    
    // The global solution
    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    // Triggering the nonlinear solution
    try {
      
      globalSolution.execute();

      // Check print
      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);
      
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * {@inheritDoc}.
   */
  @Override
  public void solveLocalProblem() {

    System.out.println("\nSolving Local Problem");
    
    // The current local model
    Model localModel = globalLocalDataManager.getLocalModelsList().get(0);

    // The current local assembler
    localAssembler.setModel(localModel);

    // The local solution
    localSolution.setAssembler(localAssembler);
    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    // Solving current local problem
    try {

      localSolution.execute();
      localSolution.update(localSolution, OutputEvent.CURRENT_SOLUTION);
      
      // Check print
      IVector displacements = localAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("StrainEnergyXuFp = " + strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * {@inheritDoc}.
   */
  @Override
  public void solveEnrichedGlobalProblem() {
    // empty! for nonlinear
  }

  /**
   * {@inheritDoc}.
   */
  @Override
  public void setUpGlobalProblem() {
    // This SM just need to configure the listening of events
    this.manageGlobalListening();
  }

  /**
   * {@inheritDoc}.
   */
  @Override
  public void setUpLocalProblem() {
    localSetuper.buildLocalProblem();
    localSetuper.setUpLocalProblem();
    this.manageLocalListening();
  }

  /**
   * {@inheritDoc}.
   */
  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();
  }

  /**
   * Depending on the type of event listened by the SM, a specific
   * routine is triggered. 
   * 
   * @author Humberto Monteiro 
   */
  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    if (evt instanceof SetUpGlobalProblemEvent) {
      this.setUpEnrichedGlobalProblem();
    }
    if (evt instanceof SetUpLocalProblemEvent) {
      this.setUpLocalProblem();
    }
    if (evt instanceof SolveLocalProblemEvent) {
      this.solveLocalProblem();
    }
  }


  // # END METHODS #

}
