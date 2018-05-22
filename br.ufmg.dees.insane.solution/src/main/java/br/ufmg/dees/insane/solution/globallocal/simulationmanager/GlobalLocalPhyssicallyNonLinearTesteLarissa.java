package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

public class GlobalLocalPhyssicallyNonLinearTesteLarissa {

  /**
   * This class runs a NonLinear Global-Local analysis to not nested integration.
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

      globalSolution.setAssembler(globalAssembler);
      globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
      globalSolution.setSolverType(this.getGlobalSolverType());
      
      ((EquilibriumPath) globalSolution).setNumMaxSteps(5);
      

      try {

        globalSolution.execute();

        IVector displacements = globalAssembler.getXu();
        System.out.println("Displacements: \n" + displacements);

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

}
