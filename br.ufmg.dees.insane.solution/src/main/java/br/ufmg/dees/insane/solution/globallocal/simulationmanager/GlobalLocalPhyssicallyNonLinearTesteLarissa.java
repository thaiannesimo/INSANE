package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem2;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.solveradapter.GfemSolverAdapter;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonGLLarissa;
import br.ufmg.dees.insane.solution.step.Step;

import java.util.ArrayList;

/**
 * This class runs a NonLinear Global-Local analysis to not nested integration.
 * 
 * @author Larissa Novelli
 *
 */
public class GlobalLocalPhyssicallyNonLinearTesteLarissa extends GlobalLocalSimulationManager{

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

    // this.setUpGlobalProblem();
    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalAssembler.init();
    ((GlobalSetuperGfem) globalSetuper).setLocalandGlobalElementInTheDegenerationGlobal();
    
    ((EquilibriumPath) globalSolution).setNumMaxSteps(4);
    //Step step = new StandardNewtonRaphsonGlobalLocalNew();
    Step step = new StandardNewtonRaphsonGLLarissa();
    
    // Acrescentei
    ((StandardNewtonRaphsonGLLarissa) step).setGlobalSetuper(globalSetuper);
    
    step.setSolverAdapter(new GfemSolverAdapter());
    step.setNumMaxIterations(5);
    step.setTolerance(0.0001);
    step.setConvType((byte) 2);
    step.setEquilibriumType((byte) 1);
    ((StaticEquilibriumPath) globalSolution).setStep(step);
    ArrayList<IterativeStrategy> isList = new ArrayList<IterativeStrategy>();
    IterativeStrategy is = new LoadControl();
    //IterativeStrategy is = new DisplacementControl();
    //((DisplacementControl) is).setNodeControl("10");
    //((DisplacementControl) is).setDirectionControl(1);
    //is.setLoadFactor(0.000085);
    is.setLoadFactor(0.25);
    isList.add(is);
    IterativeStrategy[] isVector = new IterativeStrategy[isList.size()];
    for (int i = 0; i < isList.size(); i++) {
      isVector[i] = isList.get(i);
    }
    ((StaticEquilibriumPath) globalSolution).setIterativeStrategy(isVector);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    globalSolution.setSolverType(this.getGlobalSolverType());
    
    Model localModel = globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);

    localAssembler.init();
    ((LocalSetuperGfem) localSetuper).setLocalandGlobalElementInTheDegenerationLocal();
    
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
