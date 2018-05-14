package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuper;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuper;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * This class runs a Linear Global-Local analysis to not nested integration.
 * 
 * @author Larissa Novelli
 *
 */
public class GlobalLocalLinearNotNestedIntegration extends GlobalLocalSimulationManager{
  

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Larissa Novelli
   */
  public void execute() {

    this.solveGlobalProblem();
    this.solveLocalProblem();
    this.solveEnrichedGlobalProblem();

  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Larissa Novelli
   */
  public void solveGlobalProblem() {

    System.out.println("\n \nSolving Initial Global Problem");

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
   * @author Larissa Novelli
   */
  public void solveLocalProblem() {

    System.out.println("\n \nSolving Local Problem");

    // Considering only one local Model
    Model lmodel = globalLocalDataManager.getLocalModelsList().get(0);
    ((LocalSetuperGfem) localSetuper).setLocalElementsStage2();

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

      //IVector forc = localAssembler.getFp();
      //double strainEnergy = (displacements.dot(forc)) / 2;
      //System.out.println("StrainEnergyXuFp = " + strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Runs the third stage of a Linear Global-Local analysis.
   * 
   * @author Larissa Novelli
   */
  public void solveEnrichedGlobalProblem() {

    System.out.println("\n \nSolving Enriched Global Problem");

    //globalSetuper.setUpEnrichedGlobalProblem();
    ((GlobalSetuperGfem) globalSetuper).setLocalElementsStage3();
    // globalSetuper.getAllEnrichedGlobalNodes();
    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("8"));
    this.setGlobalEnrichedNodes(globalEnrichedNodes);
    
    this.getGlobalLocalDataManager().getGlobalModel().getNode("8").setNodeValues("LOCAL_ENRICHER", "0");
    
    ((GlobalSetuperGfem) globalSetuper).createGlDofs();
    ((GlobalSetuperGfem) globalSetuper).setGlobalLocalEnrichment1();
    ((GlobalSetuperGfem) globalSetuper).setStep3();
    ((GlobalSetuperGfem) globalSetuper).removeDegenerations();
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
    return (GlobalSetuperGfem) globalSetuper;
  }

  @Override
  public LocalSetuper getLocalProblemSetuper() {
    return (LocalSetuperGfem) localSetuper;
  }

  @Override
  public void setGlobalLocalDataManager(GlobalLocalDataManager globalLocalDataManager) {
    this.globalLocalDataManager = globalLocalDataManager;
  }

  @Override
  public void setUpGlobalProblem() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void setUpLocalProblem() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    // TODO Auto-generated method stub
    
  }

  // # END GETTERS AND SETTERS #

} // end class
  
