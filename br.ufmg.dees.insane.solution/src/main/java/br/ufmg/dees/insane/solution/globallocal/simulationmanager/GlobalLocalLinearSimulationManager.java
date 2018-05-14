package br.ufmg.dees.insane.solution.globallocal.solutionmanager;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalSetuper;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalSetuperGFem;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuper;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class runs a Linear Global-Local analysis.
 * 
 * <p>In this simulation, both global and local problems are ('physically') linear.
 * 
 * <p>The local adaptive model is built on the scope of "solveLocalProblem()" method.
 * 
 * <p>*NOTE*: This simulation considers only one adaptive local problem.
 * 
 * <p>*NOTE*: This simulation considers only one Global-Local cycle (@see GlobalLocalCyclesLinear
 * class).
 * 
 * <p>*NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public class GlobalLocalLinear extends GlobalLocalStrategy {

  /**
   * The class constructor.
   */
  public GlobalLocalLinear() {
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
  @Override
  public void execute() {

    this.solveGlobalProblem();
    this.solveLocalProblem();
    this.solveEnrichedGlobalProblem();

  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca
   */
  @Override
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
  @Override
  public void solveLocalProblem() {

    System.out.println("\n \nSolving Local Problem");

    // Considering only one local Model
    localSetuper.buildLocalProblem();
    localSetuper.setUpLocalProblem();
    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);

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

    System.out.println("\n \nSolving Enriched Global Problem");

    globalSetuper.setUpEnrichedGlobalProblem();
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

  // # END METHODS #

  // # BEGIN GETTERS AND SETTERS #

  @Override
  public GlobalLocalDataManager getGlobalLocalDataManager() {
    return globalLocalDataManager;
  }

  @Override
  public GlobalSetuper getGlobalProblemSetuper() {
    return (GlobalSetuperGFem) globalSetuper;
  }

  @Override
  public LocalSetuper getLocalProblemSetuper() {
    return (LocalSetuperGfem) localSetuper;
  }

  @Override
  public void setGlobalLocalDataManager(GlobalLocalDataManager globalLocalDataManager) {
    this.globalLocalDataManager = globalLocalDataManager;
  }

  // # END GETTERS AND SETTERS #

} // end class
