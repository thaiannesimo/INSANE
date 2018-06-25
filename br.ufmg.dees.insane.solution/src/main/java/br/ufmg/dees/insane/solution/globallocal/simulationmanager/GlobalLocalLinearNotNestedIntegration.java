package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem2;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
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
   // this.solveLocalProblem();
   // this.solveEnrichedGlobalProblem();
//  System.out.println("Fim teste");

  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Larissa Novelli
   */
  public void solveGlobalProblem() {

    System.out.println("\n \nSolving Initial Global Problem");

    this.setUpGlobalProblem();
    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);
    
    globalAssembler.init();
    ((GlobalSetuperGfem) globalSetuper).setLocalandGlobalElementInTheDegenerationGlobal();

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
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

    // Considering only one local Model
    Model lmodel = globalLocalDataManager.getLocalModelsList().get(0);
    
    //((LocalSetuperGfem) localSetuper).setLocalElementsStage2();

    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);
    
    localAssembler.init();
    ((LocalSetuperGfem) localSetuper).setLocalandGlobalElementInTheDegenerationLocal();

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
   * @author Larissa Novelli
   */
  public void solveEnrichedGlobalProblem() {

    System.out.println("\n \nSolving Enriched Global Problem");

    //globalSetuper.setUpEnrichedGlobalProblem();
    //((GlobalSetuperGfem) globalSetuper).setLocalElementsStage3();
    // globalSetuper.getAllEnrichedGlobalNodes();
    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("8"));
    this.setGlobalEnrichedNodes(globalEnrichedNodes);
    
    ((GlobalSetuperGfem) globalSetuper).createGlDofs();
    // Atenção: o método setGlobalLocalEnrichment1() é referente ao enriquecimento GlobalLocalEnrichmentNotNestedIntegration
    ((GlobalSetuperGfem) globalSetuper).setGlobalLocalEnrichment1();
    //((GlobalSetuperGfem) globalSetuper).setStep3();
    ((GlobalSetuperGfem) globalSetuper).removeDegenerations();
    
    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);
    
    globalAssembler.init();
    ((GlobalSetuperGfem) globalSetuper).setLocalandGlobalElementInTheDegenerationGlobal();

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);
      IVector v = ((GlobalSetuperGfem) globalSetuper).getPhysicalVector(displacements);
      System.out.println("Physical Displacements: \n" + v);
      
      // TESTE PARA VERFICAR O AUMENTO DE UM VETOR DE DESLOCAMENTOS
//      IVector displacementsTeste = globalAssembler.getXu();
//      int[] pos = new int[2];
//      pos[0] = 45;
//      pos[1] = 46;
//      displacementsTeste.reduceOrder(pos);
//      System.out.println("DisplacementsTeste: \n" + displacementsTeste);
//      IVector v2 = ((GlobalSetuperGfem2) globalSetuper).getVectorwithDofExtra(displacementsTeste);
//      System.out.println("DisplacementsTesteNovo: \n" + v2);
      
      
      // TESTE PARA VERIFICAR O MAPEAMENTO DAS DEGENERACOES
      //Model localModel = globalLocalDataManager.getLocalModelsList().get(0);
      
      //globalLocalDataManager.mapIntegrationPointsBetweenModels2(localModel, globalModel);
      //System.out.println("teste2 \n");
      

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

  // # END GETTERS AND SETTERS #

} // end class
  
