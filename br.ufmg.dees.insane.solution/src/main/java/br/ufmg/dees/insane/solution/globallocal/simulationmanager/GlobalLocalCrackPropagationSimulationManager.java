package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.notifications.OutputEvent;

import java.util.ArrayList;

import errorEstimation.ZZBDErrorEstimator;

/**
 * This class runs a Global-Local analysis with a LEFM crack propagation .
 * <p>
 * In this simulation, both global and local problems are ('physically') linear.
 * <p>
 * The local model is built on the scope of "solveLocalProblem()" method.
 * <p>
 * *NOTE*: This simulation considers only one (fixed or adaptive) local problem
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 */
public class GlobalLocalCrackPropagationSimulationManager extends GlobalLocalSimulationManager {

  // BEGIN ATTRIBUTES

  /** The current step of crack propagation. */
  private int stepNumber;

  /** A list with all the first crack tip points. */
  private ArrayList<IPoint3d> listOfFirstPoints = new ArrayList<IPoint3d>();

  /** A list with all the last crack tip points. */
  private ArrayList<IPoint3d> listOfLastPoints = new ArrayList<IPoint3d>();

  /** A list with all the first crack tip angles. */
  private ArrayList<Double> listOfFirstAngles = new ArrayList<Double>();

  /** A list with all the last crack tip angle. */
  private ArrayList<Double> listOfLastAngles = new ArrayList<Double>();

  /** A list with all the crack segments. */
  private ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = new ArrayList<NewLefmCrackGrowthByGfem>();

  /**
   * The first crack tip of the current propagation step (Only for double crack
   * tip).
   */
  private IPoint3d currentFirstCrackTip;

  /** The second crack tip of the current propagation step. */
  private IPoint3d currentSecondCrackTip;

  /** The current global-local cycle. */
  private int cycleNumber;

  /** The SIFs obtained after each Global-Local cycle. */
  ArrayList<Double> allkI = new ArrayList<Double>();
  ArrayList<Double> allkII = new ArrayList<Double>();

  // END ATTRIBUTES

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Global-Local analysis with LEFM crack
   * propagation.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   * @throws Exception
   */
  @Override
  public void execute() {
    this.solveGlobalProblem();
    sendMessage();

    // long startTime = System.currentTimeMillis();
    //
    // // Solution considering a fixed local problem:
    // if (!this.isAdaptiveLocalModel()) {
    // this.execute2();
    //
    // // Solution considering an adaptive local problem:
    // } else {
    //
    // // Defines the initial crack tip(s) used to build the first local
    // problem:
    //
    // this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
    // this.listOfLastPoints.add(this.getInitialSecondPoint());
    //
    // this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
    // this.listOfFirstPoints.add(this.getInitialFirstPoint());
    //
    // // LOOP OVER CRACK PROPAGATION STEPS
    //
    // for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps();
    // stepNumber++) {
    //
    // this.allkI.clear();
    // this.allkII.clear();
    //
    // long parcialStartTime = System.currentTimeMillis();
    //
    // this.stepNumber = stepNumber;
    // this.cycleNumber = 0;
    //
    // System.out.println("\n---------------------------------------------");
    // System.out.println("---- Crack Propagation Step Number " + (stepNumber +
    // 1) + " ----");
    // System.out.println("---------------------------------------------");
    //
    // // The initial global problem is solved only in the first step of crack
    // // propagation.
    // if (stepNumber == 0) {
    //
    // this.solveGlobalProblem();
    // sendMessage();
    //
    // }
    //
    // // Solves the Global-Local Cycles (until kI convergence):
    // this.solveGlobalLocalCycles();
    //
    // // Prepares the solution for the next propagation step:
    // this.afterLastCycle();
    //
    // long parcialEndTime = System.currentTimeMillis();
    // System.out.println("\n Time of Step " + (this.stepNumber + 1) + " (s) = "
    // + (parcialEndTime - parcialStartTime) / 1000);
    //
    // }
    //
    // long endTime = System.currentTimeMillis();
    //
    // System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);
    // }
  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveGlobalLocalCycles() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

    }

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();
    sendMessage();

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:
    ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
    this.allkI.add(sifsFirstCycle.get(0));
    this.allkII.add(sifsFirstCycle.get(1));
    System.out.println("kI (Cycle Number 1) = " + sifsFirstCycle.get(0) + "\n" + "kII (Cycle Number 1) = " + sifsFirstCycle.get(1));

    // SOLVES THE ENRICHED GLOBAL PROBLEM
    this.solveEnrichedGlobalProblem();
    sendMessage();

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    // The tolerance for kI convergence (to be updated after solving the cycles)
    double tolerance = 0.0;

    // Solves extra Global-Local Cycles until the convergence of kI:

    do {

      System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

      // Erases the additional degrees of freedom due to crack propagation or
      // global-local
      // cycles.
      if (cycleNumber > 0 || stepNumber > 0) {

        ((GlobalSetuperGfem) globalSetuper).setStep2();
        ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
        ((LocalSetuperGfem) localSetuper).removeDegenerations();

      }

      // SOLVES THE LOCAL PROBLEM
      this.solveLocalProblem();
      sendMessage();

      // Calculates the Stress Intensity Factors for the current Global-Local
      // Cycle
      ArrayList<Double> sifs = this.getStressIntensityFactors();
      this.allkI.add(sifs.get(0));
      this.allkII.add(sifs.get(1));

      // SOLVES THE ENRICHED GLOBAL PROBLEM
      this.solveEnrichedGlobalProblem();
      sendMessage();

      // Updates the last values of kI (for convergence analysis):
      double kICurrentCycle = 0.0;
      double kIPreviousCycle = 0.0;
      double kIICurrentCycle = 0.0;
      double kIIPreviousCycle = 0.0;
      double tolerancekI = 0.0;
      double tolerancekII = 0.0;

      // Mix mode analysis
      if (this.isConvergencekII() == true) {
        kICurrentCycle = this.allkI.get(this.allkI.size() - 1);
        kIPreviousCycle = this.allkI.get(this.allkI.size() - 2);
        tolerancekI = (kICurrentCycle - kIPreviousCycle) / kICurrentCycle;

        kIICurrentCycle = this.allkII.get(this.allkII.size() - 1);
        kIIPreviousCycle = this.allkII.get(this.allkII.size() - 2);
        tolerancekII = (kIICurrentCycle - kIIPreviousCycle) / kIICurrentCycle;

        if (Math.abs(tolerancekI) > Math.abs(tolerancekII)) {
          tolerance = tolerancekI;
        } else {
          tolerance = tolerancekII;
        }
      }

      else {
        // Mode I analysis
        kICurrentCycle = this.allkI.get(this.allkI.size() - 1);
        kIPreviousCycle = this.allkI.get(this.allkI.size() - 2);
        tolerance = (kICurrentCycle - kIPreviousCycle) / kICurrentCycle;

      }

      // Prints the current values of kI and kII
      System.out.println("kI (Cycle Number " + (this.cycleNumber + 1) + ") = " + this.allkI.get(this.allkI.size() - 1));
      System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " + this.allkII.get(this.allkII.size() - 1));

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } while (Math.abs(tolerance) > 0.01);

  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveGlobalProblem() {

    System.out.println("\nSolving Global Problem");

    this.setUpGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

//    GFemElement e1 = (GFemElement) globalModel.getElementsList().get(0);
//    GFemElement e10 = (GFemElement) globalModel.getElementsList().get(9);
//
//    e1.setImposeAsymptoticSolution(true);
//    e10.setImposeAsymptoticSolution(true);
//
//    // IVector n1 = new IVector(2);
//    // n1.setElement(1, 1.0);
//    //
//    // IVector n10 = new IVector(2);
//    // n10.setElement(1, 1.0);
//    //
//    // e1.setNormal(n1);
//    // e10.setNormal(n10);

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));

    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();
      ArrayList<NewLefmCrackGrowthByGfem> allCracks = ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack();

      if (!allCracks.isEmpty()) {
        NewLefmCrackGrowthByGfem crack = allCracks.get(0);

        crack.calculateStressIntensityFactors();

        // For simplicity, the sifs of the second crack tip will be used for the
        // convergence analysis
        // (even for double crack tip):
        ArrayList<Double> sifs = crack.getSifsSecondCrackTip();
        System.out.println("KI= " + sifs.get(0));
        System.out.println("KII= " + sifs.get(1));

      }
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

      // GFemAssemblerSparse ass = new GFemAssemblerSparse();
      // ass.setModel(globalModel);

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator((GFemModel) globalModel, 201);
      zz.calculateError();

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Runs the second stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveLocalProblem() {

    System.out.println("\nSolving Local Problem");

    // Considering only one local Model
    // this.setUpLocalProblem();

    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);

    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    try {

      localSolution.execute();
      localSolution.update(localSolution, OutputEvent.CURRENT_SOLUTION);

      IVector displacements = localAssembler.getXu();
      // System.out.println("\nDisplacements: \n" + displacements);

      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("Strain Energy Local (XuFp) = " + strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Runs the third stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   * @throws Exception
   */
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

    // -----------------------------

    // if (this.stepNumber == 0) {
    //
    // System.out.println("\nEnergia de Deforma��o por elemento: \n");
    //
    // ArrayList<Element> blendingElements = new ArrayList<Element>();
    // blendingElements =
    // globalLocalDataManager.getGlobalModel().getElementsList();
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(5));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(6));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(7));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(8));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(9));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(10));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(11));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(12));
    // //
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(41));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(42));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(43));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(44));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(45));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(46));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(47));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(48));
    // //
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(77));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(78));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(79));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(80));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(81));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(82));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(83));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(84));
    // //
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(113));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(114));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(115));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(116));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(117));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(118));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(119));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(120));
    // //
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(149));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(150));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(151));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(152));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(153));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(154));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(155));
    // //
    // blendingElements.add(globalLocalDataManager.getGlobalModel().getElementsList().get(156));
    //
    // IMatrix originalDerivedShapeFunction = new IMatrix();
    //
    // for (int i = 0; i < blendingElements.size(); i++) {
    //
    // Element auxPai = blendingElements.get(i);
    //
    // ListIterator<Element> le = ((ArrayList<Element>)
    // auxPai.getElementValues("LOCAL_ELEMENTS")).listIterator();
    //
    // double strainEnergyElement = 0;
    //
    // while (le.hasNext()) {
    //
    // Element aux = le.next();
    //
    // ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
    // GFemAnalysisModel analysisModel = (GFemAnalysisModel)
    // aux.getAnalysisModel();
    // IMatrix cartesianNodalCoordsMatrix =
    // aux.getLocalCartesianNodalCoordsMatrix();
    // EnrichedShape shape = (EnrichedShape) aux.getShape();
    //
    // while (gns.hasNext()) {
    // Degeneration degeneration = gns.next();
    // double[] naturalCoords =
    // degeneration.getRepresentation().getNaturalcoords().toDouble(); // ver
    // // se
    // // est�
    // // correto:
    // // PG
    // // do
    // // filho.
    // // Creio que est� correto, pois EnrichedShape recebe PG em coord.
    // // naturais do filho e faz a troca para o sistema do pai
    //
    // originalDerivedShapeFunction =
    // shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
    // cartesianNodalCoordsMatrix);
    // double integrationFactor = analysisModel.getIntegrationFactor(null,
    // cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
    // double weight = degeneration.getRepresentation().getWeight();
    // double jac =
    // analysisModel.getJacobianTransformation(originalDerivedShapeFunction,
    // cartesianNodalCoordsMatrix);
    // double coeff = aux.getElmCoefficient();
    // IVector stresses = null;
    // try {
    // stresses = aux.getPointDualInternalVariables(naturalCoords);
    // } catch (Exception e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // }
    // IVector strains = aux.getPointInternalVariables(naturalCoords);
    // double u = stresses.getElement(0) * strains.getElement(0) +
    // stresses.getElement(1) * strains.getElement(1) + stresses.getElement(2) *
    // strains.getElement(2);
    // u = u * 0.5 * jac * weight * coeff * integrationFactor; // soma de u
    // // pelos PG
    // // dos
    // // elementos
    // // filhos
    // // (loop nos
    // // filhos +
    // // loop nos
    // // PG do
    // // filho)
    //
    // strainEnergyElement += u;
    // }
    //
    // }
    //
    // System.out.println("Strain Energy of Element " + auxPai.getLabel() + " "
    // + strainEnergyElement);
    // }
    // }
    // ----------------------------------------

    globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

    IVector displacements = globalAssembler.getXu();
    // System.out.println("\nDisplacements: \n" + displacements);

  }

  /**
   * This method adds the new points to create the next crack segment. The new
   * points and angles are added to the lists defined as attributes of this
   * class.
   * 
   * @author Gabriela Fonseca
   */
  public void addNewCrackPointsSingleCrackTip() {

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracksFromLocalModel = localModel.getDiscontinuitiesNewLefmCrack();
    int numberOfCracks = listOfCracksFromLocalModel.size();

    // The last crack:
    NewLefmCrackGrowthByGfem lastCrack = listOfCracksFromLocalModel.get(numberOfCracks - 1);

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

  /**
   * Adds a list with all the cracks to the local model.
   * 
   * @author Gabriela Fonseca
   */
  public void addAllCracks() {

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = new ArrayList<NewLefmCrackGrowthByGfem>();

    for (int i = 0; i < listOfFirstPoints.size(); i++) { // All the 4 lists have
                                                         // the same size!

      String label = "D" + (i + 1);

      // Creates a new crack:
      NewLefmCrackGrowthByGfem newCrack = new NewLefmCrackGrowthByGfem(listOfFirstPoints.get(i), listOfLastPoints.get(i), label, (GFemModel) globalLocalDataManager.getLocalModelsList().get(0),
          listOfFirstAngles.get(i), listOfLastAngles.get(i), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), 1, this.getCrackIncrement(), this.isSubdivisionIntegration());

      if (this.getSingleOrDoubleCrackTip() == 2) {
        newCrack.setDoubleCrackTipAnalysis(true);
      }

      listOfCracks.add(newCrack);
    }

    // Adds all the cracks to the local model:
    ((LocalSetuperGfem) localSetuper).addListOfCracks(listOfCracks);

    // ArrayList<NewLefmCrackGrowthByGfem> used for the output file:
    ((GFemModel) globalLocalDataManager.getLocalModelsList().get(0)).setDiscontinuitiesNewLefmCrack(listOfCracks);
  }

  /**
   * This method adds new points to create the next crack segments of crack
   * propagation.
   * 
   * @author Gabriela Fonseca
   */
  public void addNewCrackPointsDoubleCrackTip() {

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracksFromLocalModel = localModel.getDiscontinuitiesNewLefmCrack();
    int numberOfCracks = listOfCracksFromLocalModel.size();

    // The last crack:
    NewLefmCrackGrowthByGfem lastCrack = listOfCracksFromLocalModel.get(numberOfCracks - 1);
    NewLefmCrackGrowthByGfem penultimateCrack = new NewLefmCrackGrowthByGfem();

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

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */
  public ArrayList<Double> getStressIntensityFactors() {

    ArrayList<Double> sifs = new ArrayList<Double>();

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);

    lastCrack.calculateStressIntensityFactors();

    // For simplicity, the sifs of the second crack tip will be used for the
    // convergence analysis
    // (even for double crack tip):
    sifs = lastCrack.getSifsSecondCrackTip();

    // If the crack has two tips - the SIFs of the penultimate crack segment
    // needs
    // to be calculated
    if (this.stepNumber > 0 && this.singleOrDoubleCrackTip == 2 && this.isAdaptiveLocalModel) {
      NewLefmCrackGrowthByGfem penultimateCrack = allCracks.get(allCracks.size() - 2);
      penultimateCrack.calculateStressIntensityFactors();
    }

    return sifs;
  }

  /**
   * This method prepares the solution for the next propagation step -
   * considering an adaptive local problem.
   * 
   * @author Gabriela Fonseca
   */
  public void afterLastCycle() {

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);

    // Updates the last crack segment:
    lastCrack.update();

    // If the crack has two tips, updates the penultimate segment as well:

    if (this.singleOrDoubleCrackTip == 2 && this.stepNumber > 0) {

      NewLefmCrackGrowthByGfem penultimateCrack = allCracks.get(allCracks.size() - 2);
      // ArrayList<Double> sifsPenultimateCrack =
      // penultimateCrack.calculateStressIntensityFactors();
      penultimateCrack.update();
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

  /**
   * This method runs the 3 stages of a Global-Local analysis with LEFM crack
   * propagation - considering a fixed local problem.
   * 
   * @author Gabriela Fonseca
   */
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

      // Prepares the solution for the next propagation step:
      this.afterLastCycle2();

      long parcialEndTime = System.currentTimeMillis();
      System.out.println("\n Time of Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);

    }
    long endTime = System.currentTimeMillis();

    System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);

  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI
   * - considering a fixed local problem.
   * 
   * @author Gabriela Fonseca
   */
  public void solveGlobalLocalCycles2() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

    }

    // Builds the local model only once:

    if (this.stepNumber == 0) {
      localSetuper.buildLocalProblem();
      this.setUpLocalProblem();
      ((LocalSetuperGfem) localSetuper).addInitialNotch();
    }

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();
    sendMessage();

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:
    ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
    this.allkI.add(sifsFirstCycle.get(0));
    this.allkII.add(sifsFirstCycle.get(1));
    System.out.println("kI (Cycle Number 1) = " + sifsFirstCycle.get(0) + "\n" + "kII (Cycle Number 1) = " + sifsFirstCycle.get(1));

    // SOLVES THE ENRICHED GLOBAL PROBLEM
    this.solveEnrichedGlobalProblem();
    sendMessage();

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    // The tolerance for kI convergence (to be updated after solving the cycles)
    double tolerance = 0.0;

    // Solves extra Global-Local Cycles until the convergence of kI:

    do {

      System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

      // Erases the additional degrees of freedom due to crack propagation or
      // global-local
      // cycles.
      if (cycleNumber > 0 || stepNumber > 0) {

        ((GlobalSetuperGfem) globalSetuper).setStep2();
        ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
        ((LocalSetuperGfem) localSetuper).removeDegenerations();

      }

      // SOLVES THE LOCAL PROBLEM
      this.solveLocalProblem();
      sendMessage();

      // Calculates the Stress Intensity Factors for the current Global-Local
      // Cycle
      ArrayList<Double> sifs = this.getStressIntensityFactors();
      this.allkI.add(sifs.get(0));
      this.allkII.add(sifs.get(1));

      // SOLVES THE ENRICHED GLOBAL PROBLEM
      this.solveEnrichedGlobalProblem();
      sendMessage();

      // Updates the last values of kI (for convergence analysis):
      double kICurrentCycle = this.allkI.get(this.allkI.size() - 1);
      double kIPreviousCycle = this.allkI.get(this.allkI.size() - 2);
      tolerance = (kICurrentCycle - kIPreviousCycle) / kICurrentCycle;

      // Prints the current values of kI and kII
      System.out.println("kI (Cycle Number " + (this.cycleNumber + 1) + ") = " + kICurrentCycle);
      System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " + this.allkII.get(this.allkI.size() - 1));

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } while (Math.abs(tolerance) > 0.01);

  }

  /**
   * This method prepares the solution for the next propagation step -
   * considering a fixed local problem.
   * 
   * @author Gabriela Fonseca
   */
  public void afterLastCycle2() {
    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    NewLefmCrackGrowthByGfem crack = localModel.getDiscontinuitiesNewLefmCrack().get(0);

    crack.update();
  }

  // public void enrichWithBranchFunctions() {
  //
  // Model globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
  //
  // // Par�metros da trinca
  // BranchFunctionsEnrichment bf = new BranchFunctionsEnrichment();
  // bf.setLabel("BB");
  //
  // ArrayList<Double> initialPoint = new ArrayList<Double>();
  // initialPoint.add(0.0);
  // initialPoint.add(7.50);
  // initialPoint.add(0.0);
  // bf.setInitialPoint(initialPoint);
  //
  // bf.setTheta0(0.0);
  //
  // //
  //
  // Node n1 = globalModel.getNodesList().get(0);
  // Node n2 = globalModel.getNodesList().get(2);
  //
  // // ArrayList<String> dofLabels =
  // //
  // globalModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();
  //
  // // PARA N1
  //
  // if (n1.nodeValuesContainsKey(Node.ENRICHMENT_ERROR)) {
  //
  // ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();
  //
  //// ArrayList<EnrichmentType> previousEnrichment =
  // (ArrayList<EnrichmentType>) n1.getNodeValues().get(Node.ENRICHMENT_TYPE);
  ////
  //// for (EnrichmentType enrichmentType : previousEnrichment) {
  //// newEnrichment.add(enrichmentType);
  ////
  //// }
  // newEnrichment.add(bf);
  //
  // n1.setNodeValues(Node.ENRICHMENT_ERROR, newEnrichment);
  //
  // } else {
  // ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
  // enrich.add(bf);
  // n1.setNodeValues(Node.ENRICHMENT_ERROR, enrich);
  // }
  //
  // // Includes DOFLabels relating to Crack Enrichment Mode I
  // if (n1.nodeValuesContainsKey(Node.DOF_LABELS_ERROR)) {
  // ((StringPointValues)
  // n1.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D1");
  // ((StringPointValues)
  // n1.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D2");
  // } else {
  // StringPointValues spv = new StringPointValues();
  // spv.addPointValue("D0");
  // spv.addPointValue("D1");
  // spv.addPointValue("D2");
  //
  // n1.setNodeValues(Node.DOF_LABELS_ERROR, spv);
  // }
  //
  // // --------------------------- PARA N2
  //
  // if (n2.nodeValuesContainsKey(Node.ENRICHMENT_ERROR)) {
  //
  // ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();
  //
  //// ArrayList<EnrichmentType> previousEnrichment =
  // (ArrayList<EnrichmentType>) n2.getNodeValues().get(Node.ENRICHMENT_ERROR);
  ////
  //// for (EnrichmentType enrichmentType : previousEnrichment) {
  //// newEnrichment.add(enrichmentType);
  ////
  //// }
  // newEnrichment.add(bf);
  //
  // n2.setNodeValues(Node.ENRICHMENT_ERROR, newEnrichment);
  //
  // } else {
  // ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
  // enrich.add(bf);
  // n2.setNodeValues(Node.ENRICHMENT_ERROR, enrich);
  // }
  //
  // // Includes DOFLabels relating to Crack Enrichment Mode I
  // if (n2.nodeValuesContainsKey(Node.DOF_LABELS_ERROR)) {
  // ((StringPointValues)
  // n2.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D1");
  // ((StringPointValues)
  // n2.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D2");
  // } else {
  // StringPointValues spv = new StringPointValues();
  // spv.addPointValue("D0");
  // spv.addPointValue("D1");
  // spv.addPointValue("D2");
  //
  // n2.setNodeValues(Node.DOF_LABELS_ERROR, spv);
  // }
  // }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();

    // Por enquanto, seta true em todos os elementos globais. Para evitar de procurar quais elementos estão no contorno.
    if (this.isImposeAsymptoticSolution()) {

      for (Element element : this.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {
        
        ((GFemElement) element).setImposeAsymptoticSolution(true);
      }
    }
    manageGlobalListening();
  }

  @Override
  public void setUpLocalProblem() {
    localSetuper.setUpLocalProblem();
    manageLocalListening();
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();
  }

  public int getStepNumber() {
    return stepNumber;
  }

  public void setStepNumber(int stepNumber) {
    this.stepNumber = stepNumber;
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

  public ArrayList<Double> getListOfFirstAngles() {
    return listOfFirstAngles;
  }

  public void setListOfFirstAngles(ArrayList<Double> listOfFirstAngles) {
    this.listOfFirstAngles = listOfFirstAngles;
  }

  public ArrayList<Double> getListOfLastAngles() {
    return listOfLastAngles;
  }

  public void setListOfLastAngles(ArrayList<Double> listOfLastAngles) {
    this.listOfLastAngles = listOfLastAngles;
  }

  public ArrayList<NewLefmCrackGrowthByGfem> getListOfCracks() {
    return listOfCracks;
  }

  public void setListOfCracks(ArrayList<NewLefmCrackGrowthByGfem> listOfCracks) {
    this.listOfCracks = listOfCracks;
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

  // # END METHODS #

} // end class
