package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.assembler.XigaAssemblerSparse;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperXiga;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperXiga;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.notifications.OutputEvent;

public class GlobalLocalXigaSimulationManager extends GlobalLocalSimulationManager {

  @Override
  public void execute() {
    this.solveGlobalProblem();
    // sendMessage();

    this.solveGlobalLocalCycles();

    // this.solveLocalProblem();
    // this.solveEnrichedGlobalProblem();
  }

  @Override
  public void solveGlobalProblem() {
    System.out.println("\nSolving Global Problem");

    this.setUpGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler = new XigaAssemblerSparse();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();
      // globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

      IVector displacements = globalAssembler.getXu();
      System.out.println("\nDisplacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  @Override
  public void solveLocalProblem() {
    System.out.println("\nSolving Local Problem");

    // Considering only one local Model
    //this.setUpLocalProblem();

    XigaModel localModel = (XigaModel) globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler = new XigaAssemblerSparse();

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);

    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    try {

      localSolution.execute();
      // localSolution.update(localSolution, OutputEvent.CURRENT_SOLUTION);

      IVector displacements = localAssembler.getXu();
      System.out.println("\nDisplacements: \n" + displacements);

      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("Strain Energy Local (XuFp) = " + strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  @Override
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

  public void solveGlobalLocalCycles() {

    for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

      System.out.println("\n ----   Global-Local Cycle Number " + (i + 1) + "   ---- ");

      if (i == 0) {
        
        // Builds the local model only once:
        this.setUpLocalProblem();

      }

      if (i > 0) {

        ((GlobalSetuperXiga) globalSetuper).setStep2();
        ((GlobalSetuperXiga) globalSetuper).eraseGlobalLocalDofs();
        ((LocalSetuperXiga) localSetuper).removeDegenerations();

      }

      this.solveLocalProblem();
      sendMessage();

      this.solveEnrichedGlobalProblem();
      sendMessage();

    }

  }

}
