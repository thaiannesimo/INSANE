package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem2;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControlGlobalLocal;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.solveradapter.GfemSolverAdapter;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonGLLarissa;
import br.ufmg.dees.insane.solution.step.Step;

import java.util.ArrayList;

public class GlobalLocalPhyssicallyNonLinearTesteLarissa2 extends GlobalLocalSimulationManager {

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Larissa Novelli
   */
  public void execute() {

    this.solveGlobalProblem();

    // System.out.println("Fim teste");

  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Larissa Novelli
   */
  public void solveGlobalProblem() {

    System.out.println("\n \nSolving Initial Global Problem");

    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("11"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("16"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("21"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("38"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("39"));
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("25"));
    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("26"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("28"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("30"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("32"));
    this.setGlobalEnrichedNodes(globalEnrichedNodes);

    ((GlobalSetuperGfem) globalSetuper).createGlDofs();
    // Atenção: o método setGlobalLocalEnrichment1() é referente ao enriquecimento GlobalLocalEnrichmentNotNestedIntegration
    ((GlobalSetuperGfem2) globalSetuper).setGlobalLocalEnrichment();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);
    globalAssembler.init();

    this.setUpLocalProblem();
    ((GlobalSetuperGfem) globalSetuper).setLocalandGlobalElementInTheDegenerationGlobal();

    ((EquilibriumPath) globalSolution).setNumMaxSteps(50);
    // Step step = new StandardNewtonRaphsonGlobalLocalNew();
    Step step = new StandardNewtonRaphsonGLLarissa();

    // Acrescentei
    ((StandardNewtonRaphsonGLLarissa) step).setGlobalSetuper(globalSetuper);
    ((StandardNewtonRaphsonGLLarissa) step).setLocalSolver(localSolution);

    // ((StandardNewtonRaphsonGlobalLocalNew) step).setLocalSolver(localSolution);

    step.setSolverAdapter(new GfemSolverAdapter());
    step.setNumMaxIterations(100);
    step.setTolerance(0.0001);
    step.setConvType((byte) 2);
    step.setEquilibriumType((byte) 2);
    ((StaticEquilibriumPath) globalSolution).setStep(step);
    ArrayList<IterativeStrategy> isList = new ArrayList<IterativeStrategy>();
    // IterativeStrategy is = new LoadControl();
    IterativeStrategy is = new DisplacementControlGlobalLocal();
    // IterativeStrategy is = new CilindricalArcLengthControl();
    ((DisplacementControlGlobalLocal) is).setNodeControl("1");
    ((DisplacementControlGlobalLocal) is).setDirectionControl(2);
    is.setLoadFactor(0.02);
    // is.setLoadFactor(0.25);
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
    int numberEq = ((GlobalSetuperGfem2) globalSetuper).getEquationControl(2, "1");
    ((DisplacementControlGlobalLocal) is).setEqCtrl(numberEq);

    Model localModel = globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);

    localAssembler.init();
    ((LocalSetuperGfem) localSetuper).setLocalandGlobalElementInTheDegenerationLocal();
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
