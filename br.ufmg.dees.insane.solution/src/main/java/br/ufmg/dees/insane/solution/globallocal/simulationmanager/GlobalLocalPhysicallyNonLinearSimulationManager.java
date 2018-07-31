package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem2;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem2;
import br.ufmg.dees.insane.solution.iterativestrategy.GeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.solveradapter.GfemSolverAdapter;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonGLLarissa;
import br.ufmg.dees.insane.solution.step.Step;

import java.util.ArrayList;

public class GlobalLocalPhysicallyNonLinearSimulationManager extends GlobalLocalSimulationManager {

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Larissa Novelli
   */
  public void execute() {

    this.solveGlobalProblem();

  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Larissa Novelli
   */
  public void solveGlobalProblem() {

    System.out.println("\n \nSolving Initial Global Problem");

//    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("72"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("74"));
////    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("153"));
////    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("154"));
////    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("155"));
////    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("156"));
////    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("76"));
////    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("99"));
////    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("77"));
////    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("100"));
//    //globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("78"));
//    //globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("101"));
//    this.setGlobalEnrichedNodes(globalEnrichedNodes);
//
//    ((GlobalSetuperGfem) globalSetuper).createGlDofs();
//    // Atenção: o método setGlobalLocalEnrichment1() é referente ao enriquecimento GlobalLocalEnrichmentNotNestedIntegration
//    ((GlobalSetuperGfem2) globalSetuper).setGlobalLocalEnrichment();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);
    globalAssembler.init();

    this.setUpLocalProblem();
    ((GlobalSetuperGfem2) globalSetuper).setLocalandGlobalElementInTheDegenerationGlobal();

    ((EquilibriumPath) globalSolution).setNumMaxSteps(150);
    //Step step = new StandardNewtonRaphsonTeste();
    Step step = new StandardNewtonRaphsonGLLarissa();

    // Acrescentei
    ((StandardNewtonRaphsonGLLarissa) step).setGlobalSetuper(globalSetuper);
    ((StandardNewtonRaphsonGLLarissa) step).setLocalSolver(localSolution);

     //((StandardNewtonRaphsonTeste) step).setLocalSolver(localSolution);

    step.setSolverAdapter(new GfemSolverAdapter());
    step.setNumMaxIterations(200);
    step.setTolerance(0.0001);
    step.setConvType((byte) 2);
    step.setEquilibriumType((byte) 1);
    ((StaticEquilibriumPath) globalSolution).setStep(step);
    ArrayList<IterativeStrategy> isList = new ArrayList<IterativeStrategy>();
    // IterativeStrategy is = new LoadControl();
    IterativeStrategy is = new GeneralizedDisplacementControl();
    //IterativeStrategy is = new DisplacementControlGlobalLocal();
    //IterativeStrategy is = new DisplacementControl();
    //IterativeStrategy is = new CilindricalArcLengthControl();
    //((DisplacementControl) is).setNodeControl("10");
    //((DisplacementControl) is).setDirectionControl(2);
    //((DisplacementControlGlobalLocal) is).setNodeControl("6");
    //((DisplacementControlGlobalLocal) is).setDirectionControl(2);
    is.setLoadFactor(0.02);
    //is.setLoadFactor(0.0025);
    isList.add(is);
    IterativeStrategy[] isVector = new IterativeStrategy[isList.size()];
    for (int i = 0; i < isList.size(); i++) {
      isVector[i] = isList.get(i);
    }
    ((StaticEquilibriumPath) globalSolution).setIterativeStrategy(isVector);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombinationsList().get(0));
    globalSolution.setSolverType(this.getGlobalSolverType());

    // teste para calculo da equacao de controle
    //int numberEq = ((GlobalSetuperGfem2) globalSetuper).getEquationControl(2, "6");
    //((DisplacementControlGlobalLocal) is).setEqCtrl(numberEq);

    Model localModel = globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);

    localAssembler.init();
    ((LocalSetuperGfem2) localSetuper).setLocalandGlobalElementInTheDegenerationLocal();
    localSolution.setAssembler(localAssembler);
    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    ((GlobalSetuperGfem2) globalSetuper).mapDegenerationsLocaltoGlobalModel();

    try {

      globalSolution.execute();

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
  public void solveLocalProblem() {
    // TODO Auto-generated method stub

  }

  @Override
  public void solveEnrichedGlobalProblem() {
    // TODO Auto-generated method stub

  }

  // # END GETTERS AND SETTERS #
}
