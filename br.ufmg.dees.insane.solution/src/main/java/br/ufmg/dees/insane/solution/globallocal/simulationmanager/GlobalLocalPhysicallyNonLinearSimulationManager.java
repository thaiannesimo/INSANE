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

   // ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("25"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("26"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("28"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("30"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("32"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("62"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("61"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("63"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("64"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("65"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("20"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("19"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("24"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("27"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("29"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("31"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("33"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("18"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("23"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("34"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("35"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("36"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("37"));

//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("15"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("16"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("19"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("20"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("23"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("24"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("13"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("17"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("21"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("14"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("22"));
    //globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("18"));

//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("6"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("7"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("153"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("154"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("155"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("156"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("51"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("52"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("38"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("39"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("44"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("45"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("54"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("55"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("47"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("40"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("157"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("158"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("46"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("49"));
//     //globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("10"));
//     //globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("11"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("48"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("53"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("2"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("4"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("3"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("5"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("50"));
//     globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("56"));

    // Painel samuel

    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("21"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("73"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("72"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("74"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("75"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("76"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("77"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("78"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("79"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("80"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("4"));
    //
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("51"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("95"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("96"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("97"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("98"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("99"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("100"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("101"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("102"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("103"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("81"));
    //
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("27"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("122"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("123"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("124"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("125"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("126"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("127"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("128"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("28"));
    //
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("52"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("104"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("105"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("106"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("107"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("108"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("109"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("110"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("111"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("112"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("24"));
    //
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("19"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("82"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("83"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("84"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("85"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("86"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("87"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("88"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("20"));
    //
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("53"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("113"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("114"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("115"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("116"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("117"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("118"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("119"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("120"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("121"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("29"));
    //
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("54"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("56"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("57"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("58"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("59"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("60"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("61"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("62"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("63"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("64"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("25"));
    //
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("89"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("90"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("91"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("92"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("93"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("94"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("33"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("37"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("38"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("39"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("40"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("55"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("65"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("66"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("67"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("68"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("69"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("70"));
    // globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("71"));
    
    // Viga com localizacao induzida
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("6"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("8"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("5"));
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("7"));
    
//    globalEnrichedNodes.add(this.getGlobalLocalDataManager().getGlobalModel().getNode("4"));
//
//    this.setGlobalEnrichedNodes(globalEnrichedNodes);
//
    ((GlobalSetuperGfem) globalSetuper).getAllEnrichedGlobalNodes();
    ((GlobalSetuperGfem) globalSetuper).createGlDofs();
    // Atenção: o método setGlobalLocalEnrichment1() é referente ao enriquecimento
    // GlobalLocalEnrichmentNotNestedIntegration
    ((GlobalSetuperGfem2) globalSetuper).setGlobalLocalEnrichment();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);
    globalAssembler.init();

    this.setUpLocalProblem();
    ((GlobalSetuperGfem2) globalSetuper).setLocalandGlobalElementInTheDegenerationGlobal();

    ((EquilibriumPath) globalSolution).setNumMaxSteps(300);
    //Step step = new StandardNewtonRaphsonTeste();
    Step step = new StandardNewtonRaphsonGLLarissa();

    // Acrescentei
    ((StandardNewtonRaphsonGLLarissa) step).setGlobalSetuper(globalSetuper);
    ((StandardNewtonRaphsonGLLarissa) step).setLocalSolver(localSolution);

    //((StandardNewtonRaphsonTeste) step).setLocalSolver(localSolution);

    step.setSolverAdapter(new GfemSolverAdapter());
    step.setNumMaxIterations(100);
    step.setTolerance(0.0001);
    step.setConvType((byte) 2);
    step.setEquilibriumType((byte) 2);
    ((StaticEquilibriumPath) globalSolution).setStep(step);
    ArrayList<IterativeStrategy> isList = new ArrayList<IterativeStrategy>();
    // IterativeStrategy is = new LoadControl();
    IterativeStrategy is = new GeneralizedDisplacementControl();
    //IterativeStrategy is = new DisplacementControlGlobalLocal();
    //IterativeStrategy is = new DisplacementControl();
    //IterativeStrategy is = new CilindricalArcLengthControl();
    //IterativeStrategy is = new InitialOrthogonalArcLengthControl();
    // ((DisplacementControl) is).setNodeControl("1");
    // ((DisplacementControl) is).setDirectionControl(2);
    //((DisplacementControlGlobalLocal) is).setNodeControl("1");
    //((DisplacementControlGlobalLocal) is).setDirectionControl(2);
    //is.setLoadFactor(0.0015);
    is.setLoadFactor(0.02);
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
    //int numberEq = ((GlobalSetuperGfem2) globalSetuper).getEquationControl(2, "1");
    //((DisplacementControlGlobalLocal) is).setEqCtrl(numberEq);

    Model localModel = globalLocalDataManager.getLocalModelsList().get(0);
    
//    BooleanPointValues restraints1 = new BooleanPointValues();
//    restraints1.addPointValue(true);
//    restraints1.addPointValue(true);
//    BooleanPointValues restraints2 = new BooleanPointValues();
//    restraints2.addPointValue(false);
//    restraints2.addPointValue(true);
//    localModel.getNode("1").setNodeValues(Node.RESTRAINTS, restraints1);
//    localModel.getNode("8").setNodeValues(Node.RESTRAINTS, restraints2);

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
