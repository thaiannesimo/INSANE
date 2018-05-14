package br.ufmg.dees.insane.solution.globallocal.solutionmanager;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalSetuper;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalSetuperGFem;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuper;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class runs a Linear Global-Local analysis, considering multiple Global-Local cycles (Local
 * Problem to Global Enriched Problem).
 * 
 * <p>In this simulation, both global and local problems are ('physically') linear.
 * 
 * <p>The local adaptive model is built on the scope of "solveGlobalLocalCycles()" method.
 * 
 * <p>*NOTE*: This simulation consider only one adaptive local problem.
 * 
 * <p>*NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public class GlobalLocalCyclesLinear extends GlobalLocalStrategy {

  /**
   * The class constructor.
   */
  public GlobalLocalCyclesLinear() {
    super(new LocalSetuperGfem(), new GlobalSetuperGFem(), new GlobalLocalDataManager());

    this.localSetuper.setGlobalLocalStrategy(this);
    this.globalSetuper.setGlobalLocalStrategy(this);

  }

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca
   */
  public void execute() {

    this.solveGlobalProblem();
    this.solveGlobalLocalCycles();
  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca
   */
  public void solveGlobalProblem() {

    System.out.println("\n \nSolving Global Problem");

    globalSetuper.setUpGlobalProblem();
    Model globalModel = globalLocalDataManager.getGlobalModel();

    Assembler globalAssembler = null;
    globalAssembler = new GFemAssembler();
    globalAssembler.setModel(globalModel);

    SteadyState steadyState = new SteadyState();
    steadyState.setAssembler(globalAssembler);
    steadyState.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    steadyState.setSolverType(this.getGlobalSolverType());

    try {

      steadyState.execute();

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Runs the second stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca
   */
  public void solveLocalProblem() {

    System.out.println("\n \nSolving Local Problem");

    // Considering only one local Model
    Model localModel = globalLocalDataManager.getLocalModelsList().get(0);

    Assembler localAssembler = null;
    localAssembler = new GFemAssembler();
    localAssembler.setModel(localModel);

    SteadyState steadyState = new SteadyState();
    steadyState.setAssembler(localAssembler);
    steadyState.setLoadCombination(localModel.getLoadCombination("lcomb"));
    steadyState.setSolverType(this.getLocalSolverType());

    try {

      steadyState.execute();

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
   * Runs the third stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca
   */
  public void solveEnrichedGlobalProblem() {

    System.out.println("\n Solving Enriched Global Problem");

    ((GlobalSetuperGFem) globalSetuper).setUpEnrichedGlobalProblem();
    Model globalModel = globalLocalDataManager.getGlobalModel();

    Assembler globalAssembler = null;
    globalAssembler = new GFemAssembler();
    globalAssembler.setModel(globalModel);

    SteadyState steadyState = new SteadyState();
    steadyState.setAssembler(globalAssembler);
    steadyState.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    steadyState.setSolverType(this.getGlobalSolverType());

    try {

      steadyState.execute();

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Runs the second and third stages of Global-Local analysis, considering more than one
   * Global-Local cycle.
   * 
   * @author Gabriela Fonseca
   */
  public void solveGlobalLocalCycles() {

    // The local model must be built only once - outside the loop.

    System.out.println("\n -------   Global-Local Cycle Number 1" + "-------");

    ((LocalSetuperGfem) localSetuper).buildLocalProblem();
    ((LocalSetuperGfem) localSetuper).setUpLocalProblem();

    this.solveLocalProblem();
    this.solveEnrichedGlobalProblem();

    for (int i = 1; i < this.getGlobalLocalCycles(); i++) {

      System.out.println("\n -------   Global-Local Cycle Number " + (i + 1) + " -------");

      ((GlobalSetuperGFem) globalSetuper).setStep2();
      ((GlobalSetuperGFem) globalSetuper).eraseGFemGlobalDofs();
      this.solveLocalProblem();
      this.solveEnrichedGlobalProblem();

    }

  }

  // # END METHODS #

  // # BEGIN GETTERS AND SETTERS #

  @Override
  public GlobalLocalDataManager getGlobalLocalDataManager() {

    return globalLocalDataManager;
  }

  @Override
  public void setGlobalLocalDataManager(GlobalLocalDataManager globalLocalDataManager) {
    this.globalLocalDataManager = globalLocalDataManager;
  }

  @Override
  public GlobalSetuper getGlobalProblemSetuper() {
    return (GlobalSetuperGFem) globalSetuper;
  }

  @Override
  public LocalSetuper getLocalProblemSetuper() {
    return (LocalSetuperGfem) localSetuper;
  }

  // # END GETTERS AND SETTERS #

}
