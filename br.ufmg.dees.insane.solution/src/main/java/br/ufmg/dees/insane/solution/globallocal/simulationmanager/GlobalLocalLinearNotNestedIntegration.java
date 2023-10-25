package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem2;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem2;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * This class runs a Linear Global-Local analysis to not nested integration.
 * 
 * @author Larissa Novelli
 *
 */
public class GlobalLocalLinearNotNestedIntegration extends GlobalLocalSimulationManager {
  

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
//  System.out.println("Fim teste");

  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Larissa Novelli
   */
  public void solveGlobalProblem() {

    System.out.println("\n \nSolving Initial Global Problem");

    //this.setUpGlobalProblem();
    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);   
    globalAssembler.init();
    
    this.setUpLocalProblem();
    ((GlobalSetuperGfem2) globalSetuper).setLocalandGlobalElementInTheDegenerationGlobal();

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombinationsList().get(0));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();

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

    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);
    
    localAssembler.init();
    ((LocalSetuperGfem2) localSetuper).setLocalandGlobalElementInTheDegenerationLocal();

    localSolution.setAssembler(localAssembler);
    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    try {

      localSolution.execute();

      IVector displacements = localAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

//      IVector forc = localAssembler.getFp();
//      double strainEnergy = (displacements.dot(forc)) / 2;
//      System.out.println("StrainEnergyXuFp = " + strainEnergy);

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

    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("6"));
    this.setGlobalEnrichedNodes(globalEnrichedNodes);
    
    ((GlobalSetuperGfem) globalSetuper).createGlDofs();
    // Atenção: o método setGlobalLocalEnrichment1() é referente ao enriquecimento GlobalLocalEnrichmentNotNestedIntegration
    ((GlobalSetuperGfem2) globalSetuper).setGlobalLocalEnrichment();
    
    ((GlobalSetuperGfem) globalSetuper).removeDegenerations();
    
    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);
    
    globalAssembler.init();
    ((GlobalSetuperGfem2) globalSetuper).setLocalandGlobalElementInTheDegenerationGlobal();

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombinationsList().get(0));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);
      IVector v = ((GlobalSetuperGfem2) globalSetuper).getPhysicalVector(displacements);
      System.out.println("Physical Displacements: \n" + v);     

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  // # END METHODS #

  // # BEGIN GETTERS AND SETTERS #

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

@Override
public void setUpLocalProblem2() {
	// TODO Auto-generated method stub
	
}

  // # END GETTERS AND SETTERS #

} // end class
  
