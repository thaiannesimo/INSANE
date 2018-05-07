package br.ufmg.dees.insane.solution.globallocal.solutionmanager;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalProblemSetuperGFem;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class runs a Linear Global-Local analysis.
 * 
 * <p>In this simulation, both global and local problems are ('physically') linear.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public class GlobalLocalLinear {

  // # BEGIN ATTRIBUTES #

  /** The data manager (the link between different models). */
  private GlobalLocalDataManager globalLocalDataManager;

  /** GlobalProblemSetuperGFem (prepares the global model). */
  private GlobalProblemSetuperGFem globalSetuper;

  /** LocalSetuperGfem (builds and prepares the local adaptive model). */
  private LocalSetuperGfem localSetuper;

  // # END ATTRIBUTES #

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca
   */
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
    steadyState.setSolverType(globalSetuper.getGlobalSolverType());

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
    localSetuper.buildLocalModel();
    localSetuper.setUpLocalModel();
    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);

    Assembler localAssembler = null;
    localAssembler = new GFemAssembler();
    localAssembler.setModel(localModel);

    SteadyState steadyState = new SteadyState();
    steadyState.setAssembler(localAssembler);
    steadyState.setLoadCombination(localModel.getLoadCombination("lcomb"));
    steadyState.setSolverType(localSetuper.getLocalSolverType());
    
    try {
      
      steadyState.execute();
      
      IVector displacements = localAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);
     
      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("StrainEnergyGLXuFp = " + strainEnergy);
      
      IVector forc2 = localAssembler.getE();
      IVector displacements2 = localAssembler.getX();
      
      double strainEnergy2 = (displacements2.dot(forc2)) / 2;
      System.out.println("StrainEnergyGLXE = " + strainEnergy2);
      
      double strainEnergy3 = (displacements.dot(forc2)) / 2;
      System.out.println("StrainEnergyGLXuE = " + strainEnergy3);
      
      
      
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
    steadyState.setSolverType(globalSetuper.getGlobalSolverType());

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
  public GlobalLocalDataManager getGlobalLocalDataManager() {
    return globalLocalDataManager;
  }

  public void setGlobalLocalDataManager(GlobalLocalDataManager globalLocalDataManager) {
    this.globalLocalDataManager = globalLocalDataManager;
  }

  public GlobalProblemSetuperGFem getGlobalSetuper() {
    return globalSetuper;
  }

  public void setGlobalSetuper(GlobalProblemSetuperGFem globalSetuper) {
    this.globalSetuper = globalSetuper;
  }

  public LocalSetuperGfem getLocalSetuper() {
    return localSetuper;
  }

  public void setLocalSetuper(LocalSetuperGfem localSetuper) {
    this.localSetuper = localSetuper;
  }

  // # END GETTERS AND SETTERS #

} // end class
