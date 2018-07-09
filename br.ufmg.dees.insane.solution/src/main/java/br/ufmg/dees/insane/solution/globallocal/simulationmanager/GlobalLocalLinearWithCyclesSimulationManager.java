package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.notifications.OutputEvent;

/**
 * This class runs a Linear Global-Local analysis, considering multiple
 * Global-Local cycles (Local Problem to Global Enriched Problem).
 * 
 * <p>
 * In this simulation, both global and local problems are ('physically') linear.
 * 
 * <p>
 * The local adaptive model is built on the scope of "solveGlobalLocalCycles()"
 * method.
 * 
 * <p>
 * *NOTE*: This simulation consider only one adaptive local problem.
 * 
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public class GlobalLocalLinearWithCyclesSimulationManager extends GlobalLocalSimulationManager {

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void execute() {

    this.solveGlobalProblem();
    this.solveGlobalLocalCycles();
  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveGlobalProblem() {

    System.out.println("\nSolving Global Problem");

    this.setUpGlobalProblem();
    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombinationsList().get(0)); // HM
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }

    sendMessage();
  }

  /**
   * Runs the second stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveLocalProblem() {

    System.out.println("\nSolving Local Problem");

    // Considering only one local Model
    // this.setUpLocalProblem();

    Model localModel = globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);
    localSolution.setLoadCombination(localModel.getLoadCombinationsList().get(0)); // HM
    localSolution.setSolverType(this.getLocalSolverType());

    try {

      localSolution.execute();
      localSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

      IVector displacements = localAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("Strain Energy Local (XuFp) = " + strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

    sendMessage();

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
    globalSolution.setLoadCombination(globalModel.getLoadCombinationsList().get(0));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }

    sendMessage();

  }

  /**
   * Runs the second and third stages of Global-Local analysis, considering more
   * than one Global-Local cycle.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveGlobalLocalCycles() {

    this.setUpLocalProblem();

    for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

      System.out.println("\n---------------------------------------------");
      System.out.println("----  Global-Local Cycle Number " + (i + 1) + "   ----");
      System.out.println("---------------------------------------------");

      if (i > 0) {

        ((GlobalSetuperGfem) globalSetuper).setStep2();

        ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();

        ((LocalSetuperGfem) localSetuper).removeDegenerations();

      }

      this.solveLocalProblem();
      this.solveEnrichedGlobalProblem();

    }

  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();
    manageGlobalListening();
  }

  @Override
  public void setUpLocalProblem() {
    localSetuper.buildLocalProblem();
    localSetuper.setUpLocalProblem();
    manageLocalListening();
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();
  }

  // private IMatrix getShapeFunction() {
  // Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();
  // for (Node node : globalEnrichedNodes) {
  // Element element =
  // globalLocalDataManager.getGlobalElementsOfPoint3D(node.getPoint()).get(0);
  // double[] g = new double[2];
  // g[0] = node.getX();
  // g
  // ((EnrichedShape) ((GFemElement) element).getShape().getShapeFunction(g,
  // cN);
  // }
  // }
  // # END METHODS #

}
