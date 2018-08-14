package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * This class runs a Linear Global-Local analysis.
 * 
 * <p>In this simulation, both global and local problems are ('physically')
 * linear.
 * 
 * <p>The local adaptive model is built on the scope of "solveLocalProblem()"
 * method.
 * 
 * <p>*NOTE*: This simulation considers only one adaptive local problem.
 * 
 * <p>*NOTE*: This simulation considers only one Global-Local cycle (@see
 * GlobalLocalCyclesLinear class).
 * 
 * <p>*NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public class GlobalLocalLinearSimulationManager extends GlobalLocalSimulationManager {

  // "QUERO FAZER ESSA CLASSE EXTENDER A GLOBALLOCALWITHCYCLES COM CYCLES=1" - HM
  
  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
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
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveGlobalProblem() {

    System.out.println("\nSolving Global Problem");

    this.setUpGlobalProblem();
    
    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    //globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    globalSolution.setLoadCombination(globalModel.getLoadCombinationsList().get(0));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);
      System.out.println("No 104: = " + displacements.getElement(203) + displacements.getElement(204));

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
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveEnrichedGlobalProblem() {

    System.out.println("\nSolving Enriched Global Problem");

    //this.setUpEnrichedGlobalProblem();
    
    ((GlobalSetuperGfem) globalSetuper).setLocalElementsStage3();
    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("21"));
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("22"));
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("23"));
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("24"));
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("25"));
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("26"));
    this.setGlobalEnrichedNodes(globalEnrichedNodes);
    ((GlobalSetuperGfem) globalSetuper).createGlDofs();
    ((GlobalSetuperGfem) globalSetuper).setGlobalLocalEnrichment();
    ((GlobalSetuperGfem) globalSetuper).setStep3();
    ((GlobalSetuperGfem) globalSetuper).removeDegenerations();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    //globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    globalSolution.setLoadCombination(globalModel.getLoadCombinationsList().get(0));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);
      System.out.println("No 104: = " + displacements.getElement(215) + displacements.getElement(216));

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
    localSetuper.buildLocalProblem();
    localSetuper.setUpLocalProblem();
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();
  }

  // # END METHODS #

} // end class
