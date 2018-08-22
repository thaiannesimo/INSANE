package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class runs a Global-Local analysis with LEFM crack propagation .
 * 
 * <p>In this simulation, both global and local problems are ('physically') linear.
 * 
 * <p>The local adaptive model is built on the scope of "solveLocalProblem()" method.
 * 
 * <p>*NOTE*: This simulation considers only one adaptive local problem.
 * 
 * <p>*NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public class GlobalLocalCrackPropagationSimulationManager extends GlobalLocalSimulationManager {

  // # BEGIN METHODS #
  /**
   * This method runs the 3 stages of a Global-Local analysis with LEFM crack propagation.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void execute() {

    long startTime = System.currentTimeMillis();

    // Loop over the steps of crack propagation.

    for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {
      long parcialStartTime = System.currentTimeMillis();

      System.out.println("\n---------------------------------------------");
      System.out.println("----  Crack Propagation Step Number " + (stepNumber + 1) + "   ----");
      System.out.println("---------------------------------------------");

      // The initial global problem is solved only in the first step of crack propagation.
      if (stepNumber == 0) {

        this.solveGlobalProblem();
      }

      // Loop over the global-local cycles.

      for (int cycleNumber = 0; cycleNumber < this.getGlobalLocalCycles(); cycleNumber++) {

        System.out.println(
            "\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or global-local cycles.
        if (cycleNumber > 0 || stepNumber > 0) {

          ((GlobalSetuperGfem) globalSetuper).setStep2();

          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();

          ((LocalSetuperGfem) localSetuper).removeDegenerations();

        }

        // Builds a new local model at the beginning of each global-local cycle.
        if (cycleNumber == 0) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();
          ((LocalSetuperGfem) localSetuper).addDiscontinuity();
        }

        // Crack propagation will only be evaluated in the last global-local cycle
        if (this.getGlobalLocalCycles() > 1 && (cycleNumber + 1) < this.getGlobalLocalCycles()) {
          ((GFemModel) globalLocalDataManager.getLocalModelsList().get(0)).setWithCrackPropagation(false);
        }

        if (this.getGlobalLocalCycles() > 1 && (cycleNumber + 1) == this.getGlobalLocalCycles()) {
          ((GFemModel) globalLocalDataManager.getLocalModelsList().get(0)).setWithCrackPropagation(true);
        }

        if (this.getGlobalLocalCycles() == 1) {
          ((GFemModel) globalLocalDataManager.getLocalModelsList().get(0)).setWithCrackPropagation(true);
        }

        // Solves local and global enriched problems
        this.solveLocalProblem();

        this.solveEnrichedGlobalProblem();

        // Updates the crack tip point
        if (this.getGlobalLocalCycles() > 1 && (cycleNumber + 1) == this.getGlobalLocalCycles()) {

          IPoint3d firstPoint = ((GFemModel) globalLocalDataManager.getLocalModelsList().get(0))
              .getDiscontinuitiesNewLefmCrack().get(0).getFirstPoint();

          IPoint3d lastPoint = ((GFemModel) globalLocalDataManager.getLocalModelsList().get(0))
              .getDiscontinuitiesNewLefmCrack().get(0).getLastPoint();

          double firstTheta = ((GFemModel) globalLocalDataManager.getLocalModelsList().get(0))
              .getDiscontinuitiesNewLefmCrack().get(0).getFirstTheta0();

          double lastTheta = ((GFemModel) globalLocalDataManager.getLocalModelsList().get(0))
              .getDiscontinuitiesNewLefmCrack().get(0).getLastTheta0();

          this.setInitialFirstPoint(firstPoint);
          this.setInitialSecondPoint(lastPoint);
          this.setInitialFirstTheta(firstTheta);
          this.setInitialSecondTheta(lastTheta);

        }
      }
      long parcialEndTime = System.currentTimeMillis();
      System.out.println("\n Time of Step " + (stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);
    }

    long endTime = System.currentTimeMillis();

    System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);
  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveGlobalProblem() {

    System.out.println("\nSolving Global Problem");

    this.setUpGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();

      IVector displacements = globalAssembler.getXu();
      System.out.println("\nDisplacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Runs the second stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveLocalProblem() {

    System.out.println("\nSolving Local Problem");

    // Considering only one local Model
    this.setUpLocalProblem();

    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);

    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    try {

      localSolution.execute();

      IVector displacements = localAssembler.getXu();
      System.out.println("\nDisplacements: \n" + displacements);

      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("Strain Energy Local (XuFp) = " + strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Runs the third stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveEnrichedGlobalProblem() {

    System.out.println("\nSolving Enriched Global Problem");

    this.setUpEnrichedGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();

      IVector displacements = globalAssembler.getXu();
      System.out.println("\nDisplacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();
  }

  @Override
  public void setUpLocalProblem() {
    localSetuper.setUpLocalProblem();
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();
  }

  // # END METHODS #

} // end class
