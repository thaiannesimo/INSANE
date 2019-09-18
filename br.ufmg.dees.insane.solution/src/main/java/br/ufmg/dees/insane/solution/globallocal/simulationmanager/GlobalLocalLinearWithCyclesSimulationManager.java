package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.notifications.OutputEvent;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * This class runs a Linear Global-Local analysis, considering multiple
 * Global-Local cycles (Local Problem to Global Enriched Problem).
 * <p>
 * In this simulation, both global and local problems are ('physically') linear.
 * <p>
 * The local adaptive model is built on the scope of "solveGlobalLocalCycles()"
 * method.
 * <p>
 * *NOTE*: This simulation consider only one adaptive local problem.
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 */
public class GlobalLocalLinearWithCyclesSimulationManager extends GlobalLocalSimulationManager {

  
  private int sizeGlobalXu;
  
  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void execute() {

    this.solveGlobalProblem();
    sendMessage();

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
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

      IVector displacements = globalAssembler.getXu();
      
      this.sizeGlobalXu = globalAssembler.getXu().getSize();
      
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
  public void solveLocalProblem() {

    System.out.println("\nSolving Local Problem");

    // Considering only one local Model
    this.setUpLocalProblem();

    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);

    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    localModel.setGlobalLocalDataManager(globalLocalDataManager);
    
    localModel.setSizeOFGlobalXu(this.sizeGlobalXu);
    
    //localModel.setKappaParameter( ((GFemModel) localAssembler.getModel()).setKappaParameter(kappa););
    
    try {

      localSolution.execute();
      localSolution.update(localSolution, OutputEvent.CURRENT_SOLUTION);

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
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

    globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

    IVector displacements = globalAssembler.getXu();
    System.out.println("\nDisplacements: \n" + displacements);

  }

  /**
   * Runs the second and third stages of Global-Local analysis, considering more
   * than one Global-Local cycle.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveGlobalLocalCycles() {

    for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

      System.out.println("\n ----   Global-Local Cycle Number " + (i + 1) + "   ---- ");

      if (i > 0) {

        ((GlobalSetuperGfem) globalSetuper).setStep2();
        ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();

      }

      this.solveLocalProblem();
      sendMessage();

      this.solveEnrichedGlobalProblem();
      sendMessage();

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

  // # END METHODS #

}
