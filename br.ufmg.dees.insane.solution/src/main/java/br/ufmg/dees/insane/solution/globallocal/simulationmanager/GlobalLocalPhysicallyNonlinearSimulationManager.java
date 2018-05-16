package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonGlobalLocal;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class runs a Nonlinear Global-Local analysis.
 * 
 * <p>In this simulation the global problem is considered physically nonlinear. The increments and
 * iterations are performed in the global problem, and the local problem, altough has a 'inelastic'
 * material type, is solved in a linear (secant) manner.
 * 
 * @author Humberto Monteiro
 *
 */
public class GlobalLocalPhysicallyNonlinearSimulationManager extends GlobalLocalSimulationManager {

  // # BEGIN METHODS #
  
  private Step step;

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void execute() {
  
    ((StandardNewtonRaphsonGlobalLocal) ((StaticEquilibriumPath) globalSolution).getStep()).setLocalSolution(localSolution);
    this.solveGlobalProblem();
  }

  @Override
  public void solveGlobalProblem() {

    System.out.println("\nSolving Global Problem");

    this.setUpGlobalProblem();
    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  @Override
  public void solveLocalProblem() {

    System.out.println("\nSolving Local Problem");
    
    // Considering only one local Model
    this.setUpLocalProblem();

    Model localModel = globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);
    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    try {

      localSolution.execute();

      IVector displacements = localAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("StrainEnergyXuFp = " + strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  @Override
  public void solveEnrichedGlobalProblem() {

  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();
  }

  @Override
  public void setUpLocalProblem() {
    localSetuper.buildLocalProblem();
    localSetuper.setUpLocalProblem();
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();
  }

  // # END METHODS #

}
