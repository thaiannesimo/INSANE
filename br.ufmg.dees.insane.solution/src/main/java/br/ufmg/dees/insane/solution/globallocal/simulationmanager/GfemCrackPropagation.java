package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.notifications.OutputEvent;

import java.util.ArrayList;

/**
 * This class runs a Global-Local analysis with LEFM crack propagation .
 * <p>
 * In this simulation, both global and local problems are ('physically') linear.
 * <p>
 * The local adaptive model is built on the scope of "solveLocalProblem()"
 * method.
 * <p>
 * *NOTE*: This simulation considers only one adaptive local problem.
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 */
public class GfemCrackPropagation extends GlobalLocalSimulationManager {

  // BEGIN ATTRIBUTES

  /** The current step of crack propagation. */
  private int stepNumber;

  // END ATTRIBUTES

  // # BEGIN METHODS #z

  /**
   * This method runs the GFEM crack propagation.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void execute() {

    long startTime = System.currentTimeMillis();

    // LOOP OVER CRACK PROPAGATION STEPS

    for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {

      this.stepNumber = stepNumber;

      System.out.println("\n---------------------------------------------");
      System.out.println("----  Crack Propagation Step Number " + (stepNumber + 1) + "   ----");
      System.out.println("---------------------------------------------");

      if (this.stepNumber == 0) {
        this.addInitialNotch();
      }

      this.solveGlobalProblem();
      sendMessage();

      NewLefmCrackGrowthByGfem crack = ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel()).getDiscontinuitiesNewLefmCrack().get(0);
//      crack.calculateStressIntensityFactors();

      crack.update();

      long endTime = System.currentTimeMillis();

      System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);

    }

  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   */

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
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

      IVector displacements = globalAssembler.getXu();
      System.out.println("\nDisplacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Adds the initial notch of a LEFM Crack Propagation analysis.
   *
   * @author Gabriela Fonseca
   */
  public void addInitialNotch() {

    Model model = this.getGlobalLocalDataManager().getGlobalModel();
    NewLefmCrackGrowthByGfem firstCrack = new NewLefmCrackGrowthByGfem(this.getInitialFirstPoint(), this.getInitialSecondPoint(), "D0", model, this.getInitialFirstTheta(),
        this.getInitialSecondTheta(), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), this.getSingleOrDoubleCrackTip(), this.getCrackIncrement());

    ((GFemModel) model).getDiscontinuitiesNewLefmCrack().add(firstCrack);
    ((GFemModel) model).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    firstCrack.setAdaptiveLocalModel(false);
    firstCrack.buildNotch();
  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();
    manageGlobalListening();
  }

  @Override
  public void setUpLocalProblem() {
    localSetuper.setUpLocalProblem();
    manageLocalListening();
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();
  }

  public int getStepNumber() {
    return stepNumber;
  }

  public void setStepNumber(int stepNumber) {
    this.stepNumber = stepNumber;
  }

  @Override
  public void solveLocalProblem() {
    // TODO Auto-generated method stub

  }

  @Override
  public void solveEnrichedGlobalProblem() {
    // TODO Auto-generated method stub

  }

@Override
public void setUpLocalProblem2() {
	// TODO Auto-generated method stub
	
}

} // end class
