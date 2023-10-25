package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import java.util.ArrayList;

import br.ufmg.dees.insane.assembler.XigaAssemblerSparse;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.xigamodel.discontinuity.NewLefmCrackGrowthByXiga;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperXiga;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperXiga;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.notifications.OutputEvent;

public class GlobalLocalXigaSimulationManager extends GlobalLocalSimulationManager {

  /**
   * The first crack tip of the current propagation step (Only for double crack
   * tip).
   */
  private IPoint3d currentFirstCrackTip;

  /** The second crack tip of the current propagation step. */
  private IPoint3d currentSecondCrackTip;

  /** A list with all the first crack tip points. */
  private ArrayList<IPoint3d> listOfFirstPoints = new ArrayList<IPoint3d>();

  /** A list with all the last crack tip points. */
  private ArrayList<IPoint3d> listOfLastPoints = new ArrayList<IPoint3d>();

  /** The current step of crack propagation. */
  private int stepNumber;

  /** The SIFs obtained after each Global-Local cycle. */
  ArrayList<Double> allkI = new ArrayList<Double>();
  ArrayList<Double> allkII = new ArrayList<Double>();

  /** The current global-local cycle. */
  private int cycleNumber;

  /** A list with all the first crack tip angles. */
  private ArrayList<Double> listOfFirstAngles = new ArrayList<Double>();

  /** A list with all the last crack tip angle. */
  private ArrayList<Double> listOfLastAngles = new ArrayList<Double>();

  @Override
  public void execute() {

    long startTime = System.currentTimeMillis();

    // Solution considering a fixed local problem:
    if (!this.isAdaptiveLocalModel()) {
      this.execute2();

      // Solution considering an adaptive local problem:
    } else {

      // Defines the initial crack tip(s) used to build the first local problem:

      this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
      this.listOfLastPoints.add(this.getInitialSecondPoint());

      this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
      this.listOfFirstPoints.add(this.getInitialFirstPoint());

      // LOOP OVER CRACK PROPAGATION STEPS

      for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {

        this.allkI.clear();
        this.allkII.clear();

        long parcialStartTime = System.currentTimeMillis();

        this.stepNumber = stepNumber;
        this.cycleNumber = 0;

        System.out.println("\n---------------------------------------------");
        System.out.println("----  Crack Propagation Step Number " + (stepNumber + 1) + "   ----");
        System.out.println("---------------------------------------------");

        // The initial global problem is solved only in the first step of crack
        // propagation.
        if (stepNumber == 0) {

          this.solveGlobalProblem();

          sendMessage();

        }

        if (this.isGFemLocal) {
          ArrayList<Element> globalElmToLocalModelList = ((LocalSetuperXiga) this.localSetuper)
              .changeLocalModelXigaToGfem();

        }

        // Solves the Global-Local Cycles (until kI convergence):
        this.solveGlobalLocalCycles();

        System.out
        .println("\n ---------- SIF of the Global Problem (Step " + (this.stepNumber + 1) + ") ---------- \n");
        ((GlobalSetuperXiga) this.globalSetuper).calculateStressIntensityFactorsGlobalModel();
        System.out.println("-------------------------------------------------------");

        // Prepares the solution for the next propagation step:
        this.afterLastCycle();

        long parcialEndTime = System.currentTimeMillis();
        System.out.println(
            "\n Time of Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);

      }

      long endTime = System.currentTimeMillis();

      System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);
    }
  }

  public void execute2() {

    long startTime = System.currentTimeMillis();

    // Loop over the steps of crack propagation.

    for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {
      long parcialStartTime = System.currentTimeMillis();

      this.stepNumber = stepNumber;
      this.cycleNumber = 0;

      System.out.println("\n---------------------------------------------");
      System.out.println("----  Crack Propagation Step Number " + (stepNumber + 1) + "   ----");
      System.out.println("---------------------------------------------");

      // The initial global problem is solved only in the first step of crack
      // propagation.
      if (stepNumber == 0) {

        this.solveGlobalProblem();
        sendMessage();
      }

      // Solves the Global-Local Cycles (until kI convergence):
      this.solveGlobalLocalCycles2();
      
      System.out
      .println("\n ---------- SIF of the Global Problem (Step " + (this.stepNumber + 1) + ") ---------- \n");
      ((GlobalSetuperXiga) this.globalSetuper).calculateStressIntensityFactorsGlobalModel();
      System.out.println("-------------------------------------------------------");

      // Prepares the solution for the next propagation step:
      this.afterLastCycle2();

      long parcialEndTime = System.currentTimeMillis();
      System.out
          .println("\n Time of Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);

    }
    long endTime = System.currentTimeMillis();

    System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);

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
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

      // IVector displacements = globalAssembler.getXu();
      // System.out.println("\nDisplacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  @Override
  public void solveLocalProblem() {
    System.out.println("\nSolving Local Problem");

    // Considering only one local Model
    // this.setUpLocalProblem();

    XigaModel localModel = (XigaModel) globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler = new XigaAssemblerSparse();

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);

    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    try {

      localSolution.execute();
      localSolution.update(localSolution, OutputEvent.CURRENT_SOLUTION);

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

    // IVector displacements = globalAssembler.getXu();
    // System.out.println("\nDisplacements: \n" + displacements);

  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();
    manageGlobalListening();

  }

  @Override
  public void setUpLocalProblem() {
    // localSetuper.buildLocalProblem();
    localSetuper.setUpLocalProblem();
    manageLocalListening();

  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();

  }

  public void solveGlobalLocalCycles() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperXiga) globalSetuper).setStep2();
      ((GlobalSetuperXiga) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperXiga) localSetuper).removeDegenerations();

    }

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperXiga) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();
    sendMessage();

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:

    System.out.println("---------- SIF of the Local Problem (Cycle " + (this.cycleNumber + 1) + ") ---------- \n");

    ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
    System.out.println("---------------------------------------------------------");
    this.allkI.add(sifsFirstCycle.get(0));
    this.allkII.add(sifsFirstCycle.get(1));

    /*
     * System.out.println( "kI (Cycle Number 1) = " + sifsFirstCycle.get(0) + "\n" +
     * "kII (Cycle Number 1) = " + sifsFirstCycle.get(1));
     */
    // SOLVES THE ENRICHED GLOBAL PROBLEM
    this.solveEnrichedGlobalProblem();
    sendMessage();

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    // The tolerance for kI convergence (to be updated after solving the cycles)
    double tolerance = 0.0;

    // Solves extra Global-Local Cycles until the convergence of kI:

    for (int i = 1; i < this.getGlobalLocalCycles(); i++) {

      System.out.println(
          "\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

      // Erases the additional degrees of freedom due to crack propagation or
      // global-local
      // cycles.
      if (cycleNumber > 0 || stepNumber > 0) {

        ((GlobalSetuperXiga) globalSetuper).setStep2();
        ((GlobalSetuperXiga) globalSetuper).eraseGlobalLocalDofs();
        ((LocalSetuperXiga) localSetuper).removeDegenerations();

      }

      // SOLVES THE LOCAL PROBLEM
      this.solveLocalProblem();
      sendMessage();

      // Calculates the Stress Intensity Factors for the current Global-Local
      // Cycle
      System.out.println("---------- SIF of the Local Problem (Cycle " + (this.cycleNumber + 1) + ") ---------- \n");

      ArrayList<Double> sifs = this.getStressIntensityFactors();
      System.out.println("---------------------------------------------------------");
      this.allkI.add(sifs.get(0));
      this.allkII.add(sifs.get(1));

      // SOLVES THE ENRICHED GLOBAL PROBLEM
      this.solveEnrichedGlobalProblem();
      sendMessage();

      // Updates the last values of kI (for convergence analysis):
      /*
       * double kICurrentCycle = 0.0; double kIPreviousCycle = 0.0; double
       * kIICurrentCycle = 0.0; double kIIPreviousCycle = 0.0; double tolerancekI =
       * 0.0; double tolerancekII = 0.0;
       */

      // Mix mode analysis
      /*
       * if (this.isConvergencekII() == true) { kICurrentCycle =
       * this.allkI.get(this.allkI.size() - 1); kIPreviousCycle =
       * this.allkI.get(this.allkI.size() - 2); tolerancekI = (kICurrentCycle -
       * kIPreviousCycle) / kICurrentCycle;
       * 
       * kIICurrentCycle = this.allkII.get(this.allkII.size() - 1); kIIPreviousCycle =
       * this.allkII.get(this.allkII.size() - 2); tolerancekII = (kIICurrentCycle -
       * kIIPreviousCycle) / kIICurrentCycle;
       * 
       * if (Math.abs(tolerancekI) > Math.abs(tolerancekII)) { tolerance =
       * tolerancekI; } else { tolerance = tolerancekII; } }
       * 
       * else { // Mode I analysis kICurrentCycle = this.allkI.get(this.allkI.size() -
       * 1); kIPreviousCycle = this.allkI.get(this.allkI.size() - 2); tolerance =
       * (kICurrentCycle - kIPreviousCycle) / kICurrentCycle;
       * 
       * }
       */

      // Prints the current values of kI and kII
      // System.out.println("kI (Cycle Number " + (this.cycleNumber + 1) + ") = " +
      // this.allkI.get(this.allkI.size() - 1));
      // System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " +
      // this.allkII.get(this.allkII.size() - 1));

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } // while (Math.abs(tolerance) > 0.01);

  }

  public void solveGlobalLocalCycles2() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperXiga) globalSetuper).setStep2();
      ((GlobalSetuperXiga) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperXiga) localSetuper).removeDegenerations();

    }

    // Builds the local model only once:

    if (this.stepNumber == 0) {
      localSetuper.buildLocalProblem();
      this.setUpLocalProblem();
      System.out.println("Passou no setUp");
      ((LocalSetuperXiga) localSetuper).addInitialNotch();
      System.out.println("Passou na trinca");
    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();
    sendMessage();

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:

    System.out.println("---------- SIF of the Local Problem (Cycle " + (this.cycleNumber + 1) + ") ---------- \n");

    ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
    System.out.println("---------------------------------------------------------");
    this.allkI.add(sifsFirstCycle.get(0));
    this.allkII.add(sifsFirstCycle.get(1));
    
    // SOLVES THE ENRICHED GLOBAL PROBLEM
    this.solveEnrichedGlobalProblem();
    sendMessage();

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    // The tolerance for kI convergence (to be updated after solving the cycles)
    double tolerance = 0.0;

    // Solves extra Global-Local Cycles until the convergence of kI:

    for (int i = 1; i < this.getGlobalLocalCycles(); i++) {

      System.out.println(
          "\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

      // Erases the additional degrees of freedom due to crack propagation or
      // global-local
      // cycles.
      if (cycleNumber > 0 || stepNumber > 0) {

        ((GlobalSetuperXiga) globalSetuper).setStep2();
        ((GlobalSetuperXiga) globalSetuper).eraseGlobalLocalDofs();
        ((LocalSetuperXiga) localSetuper).removeDegenerations();

      }

      // SOLVES THE LOCAL PROBLEM
      this.solveLocalProblem();
      sendMessage();

      // Calculates the Stress Intensity Factors for the current Global-Local
      // Cycle
      
      System.out.println("---------- SIF of the Local Problem (Cycle " + (this.cycleNumber + 1) + ") ---------- \n");

      
      ArrayList<Double> sifs = this.getStressIntensityFactors();
      System.out.println("---------------------------------------------------------");
      this.allkI.add(sifs.get(0));
      this.allkII.add(sifs.get(1));

      // SOLVES THE ENRICHED GLOBAL PROBLEM
      this.solveEnrichedGlobalProblem();
      sendMessage();

      // Updates the last values of kI (for convergence analysis):
      /*
       * double kICurrentCycle = this.allkI.get(this.allkI.size() - 1); double
       * kIPreviousCycle = this.allkI.get(this.allkI.size() - 2); tolerance =
       * (kICurrentCycle - kIPreviousCycle) / kICurrentCycle;
       */

      // Prints the current values of kI and kII
      // System.out.println("kI (Cycle Number " + (this.cycleNumber + 1) + ") = " +
      // kICurrentCycle);
      // System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " +
      // this.allkII.get(this.allkI.size() - 1));

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } // while (Math.abs(tolerance) > 0.01);

  }

  public void afterLastCycle() {

    XigaModel localModel = (XigaModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<NewLefmCrackGrowthByXiga> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByXiga lastCrack = allCracks.get(allCracks.size() - 1);

    // Updates the last crack segment:
    // lastCrack.update();
    lastCrack.update2(this.allkI, this.allkII);

    // If the crack has two tips, updates the penultimate segment as well:

    if (this.singleOrDoubleCrackTip == 2 && this.stepNumber > 0) {

      NewLefmCrackGrowthByXiga penultimateCrack = allCracks.get(allCracks.size() - 2);
      // ArrayList<Double> sifsPenultimateCrack =
      penultimateCrack.calculateStressIntensityFactors();
      // penultimateCrack.update();
      penultimateCrack.update2(this.allkI, this.allkII);
    }

    // Adds the new crack points:

    // Single crack tip
    if (this.getSingleOrDoubleCrackTip() == 1) {
      this.addNewCrackPointsSingleCrackTip();

      // Double crack tip
    } else if (this.getSingleOrDoubleCrackTip() == 2) {
      this.addNewCrackPointsDoubleCrackTip();
    }

  }

  public void afterLastCycle2() {
    XigaModel localModel = (XigaModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    NewLefmCrackGrowthByXiga crack = localModel.getDiscontinuitiesNewLefmCrack().get(0);

    crack.update();
  }

  /**
   * This method adds the new points to create the next crack segment. The new
   * points and angles are added to the lists defined as attributes of this class.
   * 
   * @author Gabriela Fonseca
   */
  public void addNewCrackPointsSingleCrackTip() {

    XigaModel localModel = (XigaModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<NewLefmCrackGrowthByXiga> listOfCracksFromLocalModel = localModel.getDiscontinuitiesNewLefmCrack();
    int numberOfCracks = listOfCracksFromLocalModel.size();

    // The last crack:
    NewLefmCrackGrowthByXiga lastCrack = listOfCracksFromLocalModel.get(numberOfCracks - 1);

    // Get the initial notch (if step = 0)
    if (stepNumber == 0) {

      // listOfFirstPoints.add(lastCrack.getFirstPoint());
      listOfFirstAngles.add(lastCrack.getFirstTheta0());

      // listOfLastPoints.add(lastCrack.getLastPoint());
      listOfLastAngles.add(lastCrack.getLastTheta0());
    }
    // Get the points for the new crack (next step). It goes from the lastPoint
    // to
    // the nextLastPoint
    // of the current crack segment.

    listOfFirstPoints.add(lastCrack.getLastPoint());

    listOfFirstAngles.add(lastCrack.getLastTheta0());

    listOfLastPoints.add(lastCrack.getNextLastPoint());
    listOfLastAngles.add(lastCrack.getNextLastTheta());

    // To build the next local problem:
    this.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());

  }

  public void addNewCrackPointsDoubleCrackTip() {

    XigaModel localModel = (XigaModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<NewLefmCrackGrowthByXiga> listOfCracksFromLocalModel = localModel.getDiscontinuitiesNewLefmCrack();
    int numberOfCracks = listOfCracksFromLocalModel.size();

    // The last crack:
    NewLefmCrackGrowthByXiga lastCrack = listOfCracksFromLocalModel.get(numberOfCracks - 1);
    NewLefmCrackGrowthByXiga penultimateCrack = new NewLefmCrackGrowthByXiga();

    // Get the initial notch (if step = 0)
    if (stepNumber == 0) {

      listOfFirstAngles.add(lastCrack.getFirstTheta0());
      listOfLastAngles.add(lastCrack.getLastTheta0());

      // Updating the first tip:
      listOfFirstPoints.add(lastCrack.getFirstPoint());
      listOfFirstAngles.add(lastCrack.getFirstTheta0());

      listOfLastPoints.add(lastCrack.getNextFirstPoint());
      listOfLastAngles.add(lastCrack.getNextFirstTheta());

      // Updating the second tip:
      listOfFirstPoints.add(lastCrack.getLastPoint());
      listOfFirstAngles.add(lastCrack.getLastTheta0());

      listOfLastPoints.add(lastCrack.getNextLastPoint());
      listOfLastAngles.add(lastCrack.getNextLastTheta());

      this.setCurrentFirstCrackTip(lastCrack.getNextFirstPoint());
      this.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());

    } else if (stepNumber > 0) {

      // Get the last two cracks:
      penultimateCrack = listOfCracksFromLocalModel.get(numberOfCracks - 2);

      listOfFirstPoints.add(penultimateCrack.getLastPoint());
      listOfFirstAngles.add(penultimateCrack.getLastTheta0());

      listOfLastPoints.add(penultimateCrack.getNextLastPoint());
      listOfLastAngles.add(penultimateCrack.getNextLastTheta());

      listOfFirstPoints.add(lastCrack.getLastPoint());
      listOfFirstAngles.add(lastCrack.getLastTheta0());

      listOfLastPoints.add(lastCrack.getNextLastPoint());
      listOfLastAngles.add(lastCrack.getNextLastTheta());

      // To build the next local problem:
      this.setCurrentFirstCrackTip(penultimateCrack.getNextLastPoint());
      this.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());
    }
  }

  public IPoint3d getCurrentFirstCrackTip() {
    return currentFirstCrackTip;
  }

  public void setCurrentFirstCrackTip(IPoint3d currentFirstCrackTip) {
    this.currentFirstCrackTip = currentFirstCrackTip;
  }

  public IPoint3d getCurrentSecondCrackTip() {
    return currentSecondCrackTip;
  }

  public void setCurrentSecondCrackTip(IPoint3d currentSecondCrackTip) {
    this.currentSecondCrackTip = currentSecondCrackTip;
  }

  public ArrayList<IPoint3d> getListOfFirstPoints() {
    return listOfFirstPoints;
  }

  public void setListOfFirstPoints(ArrayList<IPoint3d> listOfFirstPoints) {
    this.listOfFirstPoints = listOfFirstPoints;
  }

  public ArrayList<IPoint3d> getListOfLastPoints() {
    return listOfLastPoints;
  }

  public void setListOfLastPoints(ArrayList<IPoint3d> listOfLastPoints) {
    this.listOfLastPoints = listOfLastPoints;
  }

  public void addAllCracks() {

    ArrayList<NewLefmCrackGrowthByXiga> listOfCracks = new ArrayList<NewLefmCrackGrowthByXiga>();

    for (int i = 0; i < listOfFirstPoints.size(); i++) { // All the 4 lists have
                                                         // the same size!

      String label = "D" + (i + 1);

      // Creates a new crack:
      NewLefmCrackGrowthByXiga newCrack = new NewLefmCrackGrowthByXiga(listOfFirstPoints.get(i),
          listOfLastPoints.get(i), label, (XigaModel) globalLocalDataManager.getLocalModelsList().get(0),
          listOfFirstAngles.get(i), listOfLastAngles.get(i), this.getFracModes(),
          this.getInteractIntegRadiusMultiplier(), 1, this.getCrackIncrement());

      if (this.getSingleOrDoubleCrackTip() == 2) {
        newCrack.setDoubleCrackTipAnalysis(true);
      }

      listOfCracks.add(newCrack);
    }

    // Adds all the cracks to the local model:
    ((LocalSetuperXiga) localSetuper).addListOfCracks(listOfCracks);

    // ArrayList<NewLefmCrackGrowthByGfem> used for the output file:
    ((XigaModel) globalLocalDataManager.getLocalModelsList().get(0)).setDiscontinuitiesNewLefmCrack(listOfCracks);
  }

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */
  public ArrayList<Double> getStressIntensityFactors() {

    ArrayList<Double> sifs = new ArrayList<Double>();

    XigaModel localModel = (XigaModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<NewLefmCrackGrowthByXiga> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByXiga lastCrack = allCracks.get(allCracks.size() - 1);

    lastCrack.calculateStressIntensityFactors();

    // For simplicity, the sifs of the second crack tip will be used for the
    // convergence analysis
    // (even for double crack tip):
    sifs = lastCrack.getSifsSecondCrackTip();

    // If the crack has two tips - the SIFs of the penultimate crack segment
    // needs
    // to be calculated
    if (this.stepNumber > 0 && this.singleOrDoubleCrackTip == 2 && this.isAdaptiveLocalModel) {
      NewLefmCrackGrowthByXiga penultimateCrack = allCracks.get(allCracks.size() - 2);
      penultimateCrack.calculateStressIntensityFactors();
    }

    return sifs;
  }

@Override
public void setUpLocalProblem2() {
	// TODO Auto-generated method stub
	
}

}
