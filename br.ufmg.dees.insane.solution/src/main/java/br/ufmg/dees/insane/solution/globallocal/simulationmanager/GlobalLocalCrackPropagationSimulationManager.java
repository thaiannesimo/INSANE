package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackErrorEstimation;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.notifications.OutputEvent;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

import errorEstimation.SPRErrorEstimator;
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

  public ArrayList<Double> goalOrientedLocalKI = new ArrayList<Double>();
  public ArrayList<Double> goalOrientedLocalKII = new ArrayList<Double>();

  public ArrayList<Double> goalOrientedGlobalKI = new ArrayList<Double>();
  public ArrayList<Double> goalOrientedGlobalKII = new ArrayList<Double>();

  // END ATTRIBUTES

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   * @throws Exception
   */
  @Override
  public void execute() {

    // ADAPTIVE LEFM:
    if (this.adaptiveLEFMAnalysis) {

      this.executeAdaptiveLEFM();

    }

    // AUTOMATED LEFM:
    else {
      this.executeAutomatedLEFM();

    }

  }

  /**
   * This method runs the 3 stages of a Global-Local ADAPTIVE analysis with LEFM
   * crack propagation.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void executeAdaptiveLEFM() {

    // Setting the crack informations:
    this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
    this.listOfLastPoints.add(this.getInitialSecondPoint());

    this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
    this.listOfFirstPoints.add(this.getInitialFirstPoint());

    this.solveGlobalProblem();
    if (this.isWriteOutputFile()) {
    }

    // Solves the Global-Local Cycles

    if (this.isStopCyclesCriterion()) {
      this.solveGlobalLocalCyclesWithStopCriterion();

    } else {

      // GOAL ORIENTED - GLOBAL

      if (this.isGoalOrientedGlobal()) {

        if (this.isLocalProblemAdaptivity()) {
          this.solveGlobalLocalCyclesGoalOriented_Global_LocalAdaptivity();

        }

        else {

          this.solveGlobalLocalCyclesGoalOriented_Global();

        }

      }

      // GOAL ORIENTED - LOCAL:
      else if (this.isGoalOrientedLocal()) {
        this.solveGlobalLocalCyclesGoalOriented_Local();

      }

      // SEM GOAL ORIENTED:

      else {

        // COUPLED ADAPTIVITY:
        if (this.isCoupledAdaptivity()) {

          if (this.isAdaptiveLocalDomain()) {
            this.solveGlobalLocalCyclesCoupledAdaptivityAdapDomainSingleSolve();

          } else {

            this.solveGlobalLocalCyclesCoupledAdaptivitySingleSolve();
          }
        }

        else {
          // NO ADAPTIVITY:
          this.solveGlobalLocalCycles();

        }

      }
    }

  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveGlobalLocalCyclesWithStopCriterion() {

    double currentErrorCrack = 0.0;
    double previousErrorCrack = 0.0;

    double difference = 0.0;
    double absDifference = 0.0;

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

    }

    // *********************************** LOCAL PROBLEM
    // ***********************************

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

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();

    this.calculateStressIntensityFactors();

    this.calculateLocalProblemError();

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();
    this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    previousErrorCrack = this.estimatedErrorCrackedElementsGlobalProblem.get(0);
    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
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

        if (this.isAdaptiveLocalDomain()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          if (this.stepNumber == 0) {
            ((LocalSetuperGfem) localSetuper).addInitialNotch();

          } else if (this.stepNumber != 0) {
            // Adds all the crack segments for the current propagation step:
            this.addAllCracks();
          }

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();

        this.calculateStressIntensityFactors();

        this.calculateLocalProblemError();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        currentErrorCrack = this.estimatedErrorCrackedElementsGlobalProblem.get(cycleNumber);

        difference = currentErrorCrack - previousErrorCrack;
        System.out.println("\n ** Error difference = " + difference + "\n");

        absDifference = Math.abs(difference);

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

        previousErrorCrack = currentErrorCrack;

      } while (difference > 1E-6 || absDifference > this.getCyclesErrorTolerance());
    }

    this.printCyclesResults();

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

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();
    // this.zz_LocalProblem = new ZZBDErrorEstimator((GFemModel)
    // this.getGlobalLocalDataManager().getLocalModelsList().get(0), 201);

    if (this.isLocalProblemAdaptivity()) {
      // Setting the initial polynomial order (in case of p1 in the input file)
      this.setInitialPolyOrder();
    }

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();

    localModelDofs.add(((SteadyState) localSolution).getNgl());

    // this.calculateLocalProblemError();

    this.calculateStressIntensityFactors();

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    if (this.isLatexFigures()) {
      this.printLatex();
    }

    // Calculating the error in the fixed region:
    // if (this.isLins2019()) {
    // this.calculateFixedRegionError();
    // }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    if (!this.isTransferExactStresses()) {
      this.solveEnrichedGlobalProblem();

      if (this.isSifsGlobalProblem()) {
        this.calculateStressIntensityFactorsGlobalModel();
      }

      this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
      if (this.isWriteOutputFile()) {
        sendMessage();
      }
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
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

        if (this.isAdaptiveLocalDomain()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          if (this.stepNumber == 0) {
            ((LocalSetuperGfem) localSetuper).addInitialNotch();

          } else if (this.stepNumber != 0) {
            // Adds all the crack segments for the current propagation step:
            this.addAllCracks();
          }

          if (this.isLocalProblemAdaptivity()) {
            // Setting the initial polynomial order (in case of p1 in the input
            // file)
            this.setInitialPolyOrder();
          }
        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();
        localModelDofs.add(((SteadyState) localSolution).getNgl());

        // this.calculateLocalProblemError();

        this.calculateStressIntensityFactors();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // Calculating the error in the fixed region:
        // if (this.isLins2019()) {
        // this.calculateFixedRegionError();
        // }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isSifsGlobalProblem()) {
          this.calculateStressIntensityFactorsGlobalModel();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    if (!this.isTransferExactStresses()) {
      this.printCyclesResults();

    }
  }

  // public void solveGlobalLocalCyclesGoalOriented_Global() {
  //
  // // THE FIRST CYCLE
  //
  // System.out.println("\n ---------------------- Global-Local Cycle Number 1"
  // + " ---------------------- ");
  //
  // // *********************************** LOCAL PROBLEM
  // // ***********************************
  //
  // // Builds a new local model at the beginning of each global-local cycle:
  // localSetuper.buildLocalProblem();
  //
  // this.setUpLocalProblem();
  //
  // // Adds the initial notch for the first crack propagation step:
  // ((LocalSetuperGfem) localSetuper).addInitialNotch();
  //
  // // SOLVING THE LOCAL PROBLEM
  // this.solveLocalProblem();
  // this.calculateLocalProblemError();
  // this.calculateStressIntensityFactors();
  //
  // if (this.isWriteOutputFile()) {
  // // sendMessage();
  // }
  //
  // // *********************************** ENRICHED GLOBAL PROBLEM
  // // ***********************************
  //
  // this.solveEnrichedGlobalProblem();
  //
  // if (this.isSifsGlobalProblem()) {
  // this.calculateStressIntensityFactorsGlobalModel();
  // }
  //
  // if (this.isWriteOutputFile()) {
  // sendMessage();
  // }
  //
  // // DUAL GLOBAL MODEL:
  //
  // // SOLVING THE DUAL PROBLEM:
  // try {
  // this.solveDualEnrichedGlobalProblem();
  // } catch (Exception e) {
  // e.printStackTrace();
  // }
  //
  // // CALCULATING THE GOAL ORIENTED ERROR:
  // double goalOrientedError = 0.0;
  // try {
  // goalOrientedError = this.calculateGoalOrientedEstimatedError_Global();
  // } catch (Exception e) {
  // e.printStackTrace();
  // }
  // System.out.println("\n\nGOAL ORIENTED = " + goalOrientedError);
  //
  // if (this.isWriteOutputFile()) {
  // sendMessage();
  // }
  //
  // // Updates the cycle number:
  // this.cycleNumber = this.cycleNumber + 1;
  //
  // if (!this.isOneCycle()) {
  // do {
  //
  // System.out.println("\n ---------------------- Global-Local Cycle Number " +
  // (cycleNumber + 1) + " ---------------------- ");
  //
  // // Erases the additional degrees of freedom due to crack propagation or
  // // global-local
  // // cycles.
  // if (cycleNumber > 0 || stepNumber > 0) {
  //
  // ((GlobalSetuperGfem) globalSetuper).setStep2();
  // ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
  //
  // ((GlobalSetuperGfem) globalSetuper).setDualStep2();
  // ((GlobalSetuperGfem) globalSetuper).eraseDualGlobalLocalDofs();
  //
  // ((LocalSetuperGfem) localSetuper).removeDegenerations();
  //
  // }
  //
  // if (this.isAdaptiveLocalDomain()) {
  //
  // localSetuper.buildLocalProblem();
  // this.setUpLocalProblem();
  // this.setUpDualLocalProblem();
  //
  // // Adds the initial notch for the first crack propagation step:
  // ((LocalSetuperGfem) localSetuper).addInitialNotch();
  //
  // }
  //
  // // *********************************** LOCAL PROBLEM
  // // ***********************************
  //
  // // SOLVING THE LOCAL PROBLEM
  // this.solveLocalProblem();
  // this.calculateLocalProblemError();
  // this.calculateStressIntensityFactors();
  //
  // if (this.isWriteOutputFile()) {
  // // sendMessage();
  // }
  //
  // // *********************************** ENRICHED GLOBAL PROBLEM
  // // ***********************************
  //
  // this.solveEnrichedGlobalProblem();
  // if (this.isWriteOutputFile()) {
  // sendMessage();
  // }
  //
  // if (this.isSifsGlobalProblem()) {
  // this.calculateStressIntensityFactorsGlobalModel();
  // }
  //
  // // SOLVING THE DUAL PROBLEM:
  // try {
  // this.solveDualEnrichedGlobalProblem();
  // } catch (Exception e) {
  // e.printStackTrace();
  // }
  //
  // // CALCULATING THE GOAL ORIENTED ERROR:
  // double goalOrientedError2 = 0.0;
  // try {
  // goalOrientedError2 = this.calculateGoalOrientedEstimatedError_Global();
  // } catch (Exception e) {
  // e.printStackTrace();
  // }
  // System.out.println("\n\nGOAL ORIENTED = " + goalOrientedError2);
  //
  // // double kI2 = 0.0;
  // // for (Element dualGlobalElement : dualGlobalModel.getElementsList()) {
  // // ArrayList<Element> localElements = (ArrayList<Element>)
  // // ((GFemElement)
  // // dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
  // // for (Element localElement : localElements) {
  // // localElement.setElementValues("Teste", true);
  // // IVector k2 = localElement.getE();
  // // double kIElement2 = k2.getElement(0);
  // // kI2 += kIElement2;
  // // }
  // //
  // // }
  // //
  // // System.out.println(" K (Gratsh e Bathe) =" + kI2);
  // //
  // // for (Element dualGlobalElement : dualGlobalModel.getElementsList()) {
  // //
  // // ArrayList<Element> localElements = (ArrayList<Element>)
  // // ((GFemElement)
  // // dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
  // // for (Element localElement : localElements) {
  // // localElement.setElementValues("Teste", false);
  // // }
  // //
  // // }
  // if (this.isWriteOutputFile()) {
  // sendMessage();
  // }
  //
  // // Updates the cycle number:
  // this.cycleNumber = this.cycleNumber + 1;
  //
  // } while (this.cycleNumber < this.getNumberOfCycles());
  // }
  //
  // this.printCyclesGoalOriented_Global();
  // }

  public void solveGlobalLocalCyclesGoalOriented_Global() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();

    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();
    // this.calculateLocalProblemError();
    // this.calculateStressIntensityFactors();

    if (this.isWriteOutputFile()) {
      // sendMessage();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    // SIFs:
    this.calculateStressIntensityFactorsGlobalModel();

    // Estimated error:

    if (this.isSprEstimator()) {
      this.calculateEnrichedGlobalProblemErrorSPR();
    } else {
      this.calculateEnrichedGlobalProblemError();
    }


    // SOLVING THE DUAL PROBLEM:
    try {
      this.solveDualEnrichedGlobalProblem();
    } catch (Exception e) {
      e.printStackTrace();
    }

    // Estimated error:
    if (this.isSprEstimator()) {
      this.calculateStressIntensityFactorsDualGlobalModel();
      this.calculateDualEnrichedGlobalProblemErrorSPR();
    } else {
      this.calculateDualEnrichedGlobalProblemError();
    }

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    double kI = 0.0;
    for (Element dualGlobalElement : globalModel.getElementsList()) {
      ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement) dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
      for (Element localElement : localElements) {
        localElement.setElementValues("Teste", true);
        IVector k = localElement.getE();
        double kIElement = k.getElement(0);
        kI += kIElement;
      }

    }

    System.out.println(" K (Gratsh e Bathe) =" + kI);

    for (Element dualGlobalElement : globalModel.getElementsList()) {

      ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement) dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
      for (Element localElement : localElements) {
        localElement.setElementValues("Teste", false);
      }

    }

    ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel()).setDualProblem(false);
    // CALCULATING THE GOAL ORIENTED ERROR:
    double goalOrientedError = 0.0;
    try {

      goalOrientedError = this.calculateGoalOrientedEstimatedError_Global();
    } catch (Exception e) {
      e.printStackTrace();
    }
    if (this.iskIErrorEstimation()) {
      System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
    } else {
      System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }
    ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel()).setDualProblem(false);
    for (Element e : globalModel.getElementsList()) {
      ((GFemElement) e).setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
    }
    
    

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {
          ((GlobalSetuperGfem) globalSetuper).eraseInteractionIntegralElementsDualEnrichedGlobalModel2();
          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
          ((LocalSetuperGfem) localSetuper).removeDegenerations();

        }

        if (this.isAdaptiveLocalDomain()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();
          this.setUpDualLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          ((LocalSetuperGfem) localSetuper).addInitialNotch();

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();
        // this.calculateLocalProblemError();
        // this.calculateStressIntensityFactors();

        if (this.isWriteOutputFile()) {
          // sendMessage();
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();

        // SIFs:
        this.calculateStressIntensityFactorsGlobalModel();

        // Estimated error:

        if (this.isSprEstimator()) {
          this.calculateEnrichedGlobalProblemErrorSPR();
        } else {
          this.calculateEnrichedGlobalProblemError();
        }


        // SOLVING THE DUAL PROBLEM:
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        double kI2 = 0.0;
        for (Element dualGlobalElement : globalModel.getElementsList()) {
          ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement) dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
          for (Element localElement : localElements) {
            localElement.setElementValues("Teste", true);
            IVector k = localElement.getE();
            double kIElement = k.getElement(0);
            kI2 += kIElement;
          }

        }

        System.out.println(" K (Gratsh e Bathe) =" + kI2);

        for (Element dualGlobalElement : globalModel.getElementsList()) {

          ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement) dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
          for (Element localElement : localElements) {
            localElement.setElementValues("Teste", false);
          }

        }
        // Estimated error:
        if (this.isSprEstimator()) {
          this.calculateStressIntensityFactorsDualGlobalModel();
          this.calculateDualEnrichedGlobalProblemErrorSPR();
        } else {
          this.calculateDualEnrichedGlobalProblemError();
        }
        
        ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel()).setDualProblem(false);
        // CALCULATING THE GOAL ORIENTED ERROR:
        double goalOrientedError2 = 0.0;
        try {
          goalOrientedError2 = this.calculateGoalOrientedEstimatedError_Global();
        } catch (Exception e) {
          e.printStackTrace();
        }

        if (this.iskIErrorEstimation()) {
          System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError2);
        } else {
          System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError2);
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }
        ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel()).setDualProblem(false);
        for (Element e : globalModel.getElementsList()) {
          ((GFemElement) e).setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
        }
        

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOriented_Global_LocalAdaptivity() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();

    this.setUpLocalProblem();

    // Setting the initial polynomial order (in case of p1 in the input
    // file)
    this.setInitialPolyOrder();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();
    this.calculateLocalProblemError();
    this.calculateStressIntensityFactors();

    if (this.isWriteOutputFile()) {
      // sendMessage();
    }

    if (this.isLatexFigures()) {
      this.printLatex();
    }

    if (this.isCrackFunctionsAdaptivity()) {
      this.localProblemAdaptivityFirstCrackSingleSolve();

    } else {
      this.localProblemAdaptivitySingleSolve();

    }

    if (this.isLatexFigures()) {
      this.printLatex();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    // SIFs:
    this.calculateStressIntensityFactorsGlobalModel();

    // Estimated error:

    if (this.isSprEstimator()) {
      this.calculateEnrichedGlobalProblemErrorSPR();
    } else {
      this.calculateEnrichedGlobalProblemError();
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // DUAL GLOBAL MODEL:

    // SOLVING THE DUAL PROBLEM:
    try {
      this.solveDualEnrichedGlobalProblem();
    } catch (Exception e) {
      e.printStackTrace();
    }

    // Estimated error:
    if (this.isSprEstimator()) {
      this.calculateStressIntensityFactorsDualGlobalModel();
      this.calculateDualEnrichedGlobalProblemErrorSPR();
    } else {
      this.calculateDualEnrichedGlobalProblemError();
    }
    // CALCULATING THE GOAL ORIENTED ERROR:
    double goalOrientedError = 0.0;
    try {
      goalOrientedError = this.calculateGoalOrientedEstimatedError_Global();
    } catch (Exception e) {
      e.printStackTrace();
    }
    if (this.iskIErrorEstimation()) {
      System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
    } else {
      System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
    }

    // Model dualGlobalModel =
    // this.getGlobalLocalDataManager().getDualGlobalModel();
    //
    // double kI = 0.0;
    // for (Element dualGlobalElement : dualGlobalModel.getElementsList()) {
    // ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement)
    // dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
    // for (Element localElement : localElements) {
    // localElement.setElementValues("Teste", true);
    // IVector k = localElement.getE();
    // double kIElement = k.getElement(0);
    // kI += kIElement;
    // }
    //
    // }
    //
    // System.out.println(" K (Gratsh e Bathe) =" + kI);
    //
    // for (Element dualGlobalElement : dualGlobalModel.getElementsList()) {
    //
    // ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement)
    // dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
    // for (Element localElement : localElements) {
    // localElement.setElementValues("Teste", false);
    // }
    //
    // }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {

          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();

          ((GlobalSetuperGfem) globalSetuper).setDualStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseDualGlobalLocalDofs();

          ((LocalSetuperGfem) localSetuper).removeDegenerations();

        }

        if (this.isAdaptiveLocalDomain()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();
          this.setUpDualLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          ((LocalSetuperGfem) localSetuper).addInitialNotch();
          ((LocalSetuperGfem) localSetuper).addInitialNotchDualLocalModel();

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        this.addAdaptiveEnrichmentsFromPreviousCycle();

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();
        this.calculateLocalProblemError();
        this.calculateStressIntensityFactors();

        if (this.isWriteOutputFile()) {
          // sendMessage();
        }

        this.currentNodesPolyOrder.clear();
        this.currentNodesCrackFunctions.clear();

        if (this.isCrackFunctionsAdaptivity()) {
          this.localProblemAdaptivityFirstCrackSingleSolve();

        } else {
          this.localProblemAdaptivitySingleSolve();

        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        // SIFs:
        this.calculateStressIntensityFactorsGlobalModel();

        // Estimated error:

        if (this.isSprEstimator()) {
          this.calculateEnrichedGlobalProblemErrorSPR();
        } else {
          this.calculateEnrichedGlobalProblemError();
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // SOLVING THE DUAL PROBLEM:
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // Estimated error:
        if (this.isSprEstimator()) {
          this.calculateStressIntensityFactorsDualGlobalModel();
          this.calculateDualEnrichedGlobalProblemErrorSPR();
        } else {
          this.calculateDualEnrichedGlobalProblemError();
        }

        // CALCULATING THE GOAL ORIENTED ERROR:
        double goalOrientedError2 = 0.0;
        try {
          goalOrientedError2 = this.calculateGoalOrientedEstimatedError_Global();
        } catch (Exception e) {
          e.printStackTrace();
        }
        if (this.iskIErrorEstimation()) {
          System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError2);
        } else {
          System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError2);
        }

        // double kI2 = 0.0;
        // for (Element dualGlobalElement : dualGlobalModel.getElementsList()) {
        // ArrayList<Element> localElements = (ArrayList<Element>)
        // ((GFemElement)
        // dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
        // for (Element localElement : localElements) {
        // localElement.setElementValues("Teste", true);
        // IVector k2 = localElement.getE();
        // double kIElement2 = k2.getElement(0);
        // kI2 += kIElement2;
        // }
        //
        // }
        //
        // System.out.println(" K (Gratsh e Bathe) =" + kI2);
        //
        // for (Element dualGlobalElement : dualGlobalModel.getElementsList()) {
        //
        // ArrayList<Element> localElements = (ArrayList<Element>)
        // ((GFemElement)
        // dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
        // for (Element localElement : localElements) {
        // localElement.setElementValues("Teste", false);
        // }
        //
        // }
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOriented_Local() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();

    this.setUpLocalProblem();
    this.setUpDualLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();
    ((LocalSetuperGfem) localSetuper).addInitialNotchDualLocalModel();

    // Setting the key: GFemElement.DUAL_PROBLEM_ELEMENT:
    ((LocalSetuperGfem) this.localSetuper).setInteractionIntegralElementsDualLocalModel();

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();
    this.calculateLocalProblemError();
    this.calculateStressIntensityFactors();

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // SOLVING THE DUAL LOCAL PROBLEM:
    // Aqui n�o h� kappa e nem global element:
    this.solveDualLocalProblem();
    this.calculateDualLocalProblemError();

    // // CALCULATING THE GOAL ORIENTED ERROR:
    double goalOrientedError = 0.0;
    try {
      goalOrientedError = this.calculateGoalOrientedEstimatedError_Local();
    } catch (Exception e) {
      e.printStackTrace();
    }
    System.out.println("\n\nGOAL ORIENTED = " + goalOrientedError);
    // this.testeErro();

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Model dualLocalModel =
    // this.getGlobalLocalDataManager().getDualLocalModel();
    // double kI = 0.0;
    // for (Element duallocalElement : dualLocalModel.getElementsList()) {
    // duallocalElement.setElementValues("Teste", true);
    // IVector k = duallocalElement.getE();
    // double kIElement = k.getElement(0);
    // kI += kIElement;
    // duallocalElement.setElementValues("Teste", false);
    // }
    // System.out.println(" K (Gratsh e Bathe) =" + kI);

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    if (this.isSifsGlobalProblem()) {
      this.calculateStressIntensityFactorsGlobalModel();
    }

    if (this.isWriteOutputFile()) {
      // sendMessage();
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {

          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();

          ((LocalSetuperGfem) localSetuper).removeDegenerations();
          ((LocalSetuperGfem) localSetuper).removeDegenerationsDualLocalModel();

        }

        if (this.isAdaptiveLocalDomain()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();
          this.setUpDualLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          ((LocalSetuperGfem) localSetuper).addInitialNotch();
          ((LocalSetuperGfem) localSetuper).addInitialNotchDualLocalModel();

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
        // ((LocalSetuperGfem)this.localSetuper).setLocalModelRestraintsDispl();
        this.solveLocalProblem();
        this.calculateLocalProblemError();
        this.calculateStressIntensityFactors();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // SOLVING THE DUAL LOCAL PROBLEM:
        // Aqui n�o h� kappa e nem global element:
        // ((LocalSetuperGfem)this.localSetuper).setDualLocalModelRestraintsDispl();
        this.solveDualLocalProblem();
        this.calculateDualLocalProblemError();

        // CALCULATING THE GOAL ORIENTED ERROR:
        double goalOrientedError2 = 0.0;
        try {
          goalOrientedError2 = this.calculateGoalOrientedEstimatedError_Local();
        } catch (Exception e) {
          e.printStackTrace();
        }
        System.out.println("\n\nGOAL ORIENTED = " + goalOrientedError2);

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // double kI2 = 0.0;
        // for (Element duallocalElement : dualLocalModel.getElementsList()) {
        // duallocalElement.setElementValues("Teste", true);
        // IVector k = duallocalElement.getE();
        // double kIElement = k.getElement(0);
        // kI2 += kIElement;
        // duallocalElement.setElementValues("Teste", false);
        // }
        // System.out.println(" K (Gratsh e Bathe) =" + kI2);

        // this.testeErro();

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        if (this.isWriteOutputFile()) {
          // sendMessage();
        }

        if (this.isSifsGlobalProblem()) {
          this.calculateStressIntensityFactorsGlobalModel();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    this.printCyclesGoalOriented();
  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public double calculateGoalOrientedEstimatedError_Local() throws Exception {

    double globalError = 0.0;

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    Model dualLocalModel = this.getGlobalLocalDataManager().getDualLocalModel();

    int numberOfElements = localModel.getElementsList().size();

    // Loop over the elements:
    for (int i = 0; i < numberOfElements; i++) {
      Element element = localModel.getElementsList().get(i);
      Element dualElement = dualLocalModel.getElementsList().get(i);

      double elementError = 0.0;

      GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();

      IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

      ListIterator<Degeneration> gns = element.getDegenerations().listIterator();

      while (gns.hasNext()) { // Loop over the integration points

        Degeneration degeneration = gns.next();

        // Natural coordinates in localCloudElement:
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // Cartesian coordinates:
        IVector cartesianCoords = element.getCartesianPointCoords(naturalCoords);

        // 1) Getting the GFEM stresses:
        // The local element must call this method, with its natural
        // coordinates.

        IVector stresses = element.getPointDualInternalVariables(naturalCoords);
        IVector dualStresses = dualElement.getPointDualInternalVariables(naturalCoords);

        // 2) Getting the recovered stresses:

        IVector recoveredStresses = this.zz_LocalProblem.getRecoveredStressesAtGaussPoint((GFemElement) element, naturalCoords, cartesianCoords);
        IVector dualRecoveredStresses = this.zz_DualLocalProblem.getRecoveredStressesAtGaussPoint((GFemElement) dualElement, naturalCoords, cartesianCoords);

        // 3) Subtracting Sigma* - Sigma

        IVector diff = recoveredStresses.sub2(stresses);
        IVector dualDiff = dualRecoveredStresses.sub2(dualStresses);

        // 3) Getting the C matrix (Compliance matrix: {strains} = [C]
        // {Stresses})
        IMatrix C = null;

        if (analysisModel instanceof GFemPlaneStress) {
          PlaneStress auxAnalysisModel = new PlaneStress();

          C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

        } else if (analysisModel instanceof GFemPlaneStrain) {

          PlaneStrain auxAnalysisModel = new PlaneStrain();

          C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

        }

        // 4) Multiplying by C:

        IVector cxDualDiff = C.mul(dualDiff);

        // Computing the error in energy norm:

        double tempError = IVector.mul(diff, cxDualDiff);

        // Getting the integration factors

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(element.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoords, element.getLocalCartesianNodalCoordsMatrix()),
            element.getLocalCartesianNodalCoordsMatrix());
        if (element.isRedefined()) {
          jac = 1.0;
        }
        double coeff = element.getElmCoefficient();

        tempError = tempError * weight * jac * integrationFactor * coeff;

        elementError += tempError;

      } // End of loop over the integration points

      // Saving the square root of the element error:

      // dualElesment.setElementValues(GFemElement.GOAL_ORIENTED_ERROR,
      // Math.sqrt(Math.abs(elementError)));
      dualElement.setElementValues(GFemElement.GOAL_ORIENTED_ERROR, elementError);

      DoublePointValues aux = new DoublePointValues();

      // aux.addDoublePointValue(0, Math.sqrt(Math.abs(elementError)));
      aux.addDoublePointValue(0, elementError);

      for (ElementNode n : dualElement.getIncidence()) {
        n.setElementNodeValues(ElementNode.GOAL_ORIENTED_ERROR, aux);
      }

      globalError += elementError;

    } // End of loop over the elements

    // this.testeErro();
    // this.testeErroNormaEnergia();

    if (this.iskIErrorEstimation()) {
      this.goalOrientedLocalKI.add(globalError);
    } else {
      this.goalOrientedLocalKII.add(globalError);
    }

    return globalError;

  }

  public void testeErro() {

    Model dualLocalModel = this.getGlobalLocalDataManager().getDualLocalModel();
    double boundaryError = 0.0;
    double lineError = 0.0;

    double enrichError = 0.0;
    for (Element dualLocalElement : dualLocalModel.getElementsList()) {

      ArrayList<Boolean> boundaryInfo = (ArrayList<Boolean>) ((GFemElement) dualLocalElement).getElementValues(GFemElement.BOUNDARY_INFORMATION);

      for (boolean a : boundaryInfo) {
        if (a == true) {
          double elementError = (double) dualLocalElement.getElementValues(GFemElement.GOAL_ORIENTED_ERROR);
          boundaryError += elementError;
          break;
        }
      }

    }

    for (Element dualLocalElement : dualLocalModel.getElementsList()) {

      if (((GFemElement) dualLocalElement).elementValuesContainsKey(GFemElement.DUAL_PROBLEM_INTERACTION_INTEGRAL_ELEMENT)) {
        double elementError2 = (double) dualLocalElement.getElementValues(GFemElement.GOAL_ORIENTED_ERROR);
        lineError += elementError2;
        break;
      }

    }

    for (Element dualLocalElement : dualLocalModel.getElementsList()) {

      for (ElementNode n : dualLocalElement.getIncidence()) {
        Node node = n.getNode();
        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e instanceof CrackEnrichmentMode1) {
              double elementError3 = (double) dualLocalElement.getElementValues(GFemElement.GOAL_ORIENTED_ERROR);
              enrichError += elementError3;
              break;

            }
          }
        }
      }

    }

    System.out.println("Boundary error = " + boundaryError);
    System.out.println("Interaction Integral = " + lineError);
    System.out.println("Enrichment error= " + enrichError);
  }

  public void testeErroNormaEnergia() {

    Model dualLocalModel = this.getGlobalLocalDataManager().getDualLocalModel();
    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    double boundaryError = 0.0;

    double enrichError = 0.0;

    double boundaryError2 = 0.0;

    double enrichError2 = 0.0;
    for (Element dualLocalElement : dualLocalModel.getElementsList()) {

      ArrayList<Boolean> boundaryInfo = (ArrayList<Boolean>) ((GFemElement) dualLocalElement).getElementValues(GFemElement.BOUNDARY_INFORMATION);

      for (boolean a : boundaryInfo) {
        if (a == true) {
          double elementError = (double) dualLocalElement.getElementValues(GFemElement.ERROR_ZZBD);
          boundaryError += elementError * elementError;
          break;
        }
      }

    }

    for (Element dualLocalElement : dualLocalModel.getElementsList()) {

      for (ElementNode n : dualLocalElement.getIncidence()) {
        Node node = n.getNode();
        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e instanceof CrackEnrichmentMode1) {
              double elementError3 = (double) dualLocalElement.getElementValues(GFemElement.ERROR_ZZBD);
              enrichError += elementError3 * elementError3;
              break;

            }
          }
        }
      }

    }

    for (Element localElement : localModel.getElementsList()) {

      ArrayList<Boolean> boundaryInfo = (ArrayList<Boolean>) ((GFemElement) localElement).getElementValues(GFemElement.BOUNDARY_INFORMATION);

      for (boolean a : boundaryInfo) {
        if (a == true) {
          double elementError2 = (double) localElement.getElementValues(GFemElement.ERROR_ZZBD);
          boundaryError2 += elementError2 * elementError2;
          break;
        }
      }

    }

    for (Element localElement : localModel.getElementsList()) {

      for (ElementNode n : localElement.getIncidence()) {
        Node node = n.getNode();
        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e instanceof CrackEnrichmentMode1) {
              double elementError4 = (double) localElement.getElementValues(GFemElement.ERROR_ZZBD);
              enrichError2 += elementError4 * elementError4;
              break;

            }
          }
        }
      }

    }

    System.out.println("Boundary error, dual = " + Math.sqrt(boundaryError));
    System.out.println("Enrichment error, dual= " + Math.sqrt(enrichError));

    System.out.println("Boundary error, primal = " + Math.sqrt(boundaryError2));
    System.out.println("Enrichment error, primal = " + Math.sqrt(enrichError2));

  }

  public void printCyclesGoalOriented() {
    // Printing informations:

    // if (this.localProblemAdaptivity) {

    for (int k = 0; k < this.cycleNumber; k++) {
      double kI = this.allkI.get(k);
      double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

      double kII = this.allkII.get(k);
      double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

      // double kIGlobal = 0.0;
      // double kIerrorGlobal = 0.0;

      double relativeExactError = 0.0;

      if (this.isLins2019()) {

        relativeExactError = this.exactRelativeErrorsLocalProblem.get(k);

      }

      double relativeEstimatedError = this.estimatedRelativeErrorsLocalProblem.get(k);
      double thetaLocal = 0.0;

      if (this.isLins2019()) {
        thetaLocal = this.effectivityIndexesLocalProblem.get(k);
      }

      if (this.getMode() == 3) {

        if (this.iskIErrorEstimation()) {
          double goalOrientedKI = this.goalOrientedLocalKI.get(k);
          System.out.println(kI + " " + kIerror + " " + relativeExactError + " " + thetaLocal + " " + goalOrientedKI);
        } else {
          double goalOrientedKII = this.goalOrientedLocalKII.get(k);
          System.out.println(kII + " " + kIIerror + " " + relativeExactError + " " + thetaLocal + " " + goalOrientedKII);

        }

      }

      else if (this.getMode() == 1) {

        double goalOrientedKI = this.goalOrientedLocalKI.get(k);
        System.out.println(kI + " " + kIerror + " " + relativeExactError + " " + thetaLocal + " " + goalOrientedKI);
      } else {
        // Tra��o:
        double goalOrientedKI = this.goalOrientedLocalKI.get(k);
        System.out.println(kI + " " + kIerror + " " + relativeEstimatedError + " " + goalOrientedKI);

      }

    }

    // COUPLED ADAPTIVITY:
    this.allkI.clear();
    this.allkIGlobalProblem.clear();
    this.allkII.clear();
    this.allkIIGlobalProblem.clear();
    this.exactRelativeErrorsCrackRegionLocalProblem.clear();
    this.exactRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedErrorCrackedElementsGlobalProblem.clear();
    this.numberfLocalElements.clear();

  }

  public void printCyclesGoalOriented_Global() {
    // Printing informations:

    // if (this.localProblemAdaptivity) {

    for (int k = 0; k < this.cycleNumber; k++) {

      if (this.isLins2019()) {

        double kI = this.allkIGlobalProblem.get(k);

        double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);
        double qEKI = (Math.sqrt(2.0 * Math.PI) - kI);

        double kII = this.allkIIGlobalProblem.get(k);
        double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
        double qEKII = (Math.sqrt(2.0 * Math.PI) - kII);

        int numberLocalElem = this.numberfLocalElements.get(k);

        // double kIGlobal = 0.0;
        // double kIerrorGlobal = 0.0;

        double relativeExactError = 0.0;

        if (this.isLins2019()) {

          relativeExactError = this.getExactRelativeErrorsEnrGlobalProblem().get(k);

        }

        double thetaGlobal = 0.0;

        if (this.isLins2019()) {
          thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(k);
        }

        double relativeEstimatedError = this.getEstimatedRelativeErrorsEnrGlobalProblem().get(k);

        if (this.getMode() == 3) {

          if (this.iskIErrorEstimation()) {
            double goalOrientedKI = this.goalOrientedGlobalKI.get(k);

            if (this.adaptiveLocalDomain) {
              System.out.println(kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " " + numberLocalElem + " " + thetaGlobal + " " + goalOrientedKI);
            } else {
              System.out.println(kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKI);
            }

          } else {
            double goalOrientedKII = this.goalOrientedGlobalKII.get(k);

            if (this.adaptiveLocalDomain) {
              System.out.println(kII + " " + qEKII + " " + kIIerror + " " + relativeExactError + " " + numberLocalElem + " " + thetaGlobal + " " + goalOrientedKII);
            } else {
              System.out.println(kII + " " + qEKII + " " + kIIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKII);
            }
          }

        }

        else if (this.getMode() == 1) {

          double goalOrientedKI = this.goalOrientedGlobalKI.get(k);
          System.out.println(kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKI);
        }

        else if (this.getMode() == 2) {

          double goalOrientedKII = this.goalOrientedGlobalKII.get(k);
          System.out.println(kII + " " + qEKII + " " + kIIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKII);
        }

      }
      // end of Lins2019

      else if (this.isCisalhamento()) {
        // Tra��o:

        double k2 = 0.0;
        double goalOrientedK = 0.0;
        double qE = 0.0;
        double kerror = 0.0;

        if (this.iskIErrorEstimation()) {
          k2 = this.allkIGlobalProblem.get(k);
          goalOrientedK = this.goalOrientedGlobalKI.get(k);
          qE = 34.0 - k2;
          kerror = qE / 34.0;
        } else {

          k2 = this.allkIIGlobalProblem.get(k);
          goalOrientedK = this.goalOrientedGlobalKII.get(k);
          qE = 4.55 - k2;
          kerror = qE / 4.55;
        }

        double relativeEstimatedError = this.getEstimatedRelativeErrorsEnrGlobalProblem().get(k);

        System.out.println(k2 + " " + qE + " " + kerror + " " + relativeEstimatedError + " " + goalOrientedK);

      } else {
        // Tra��o:
        double kI = this.allkIGlobalProblem.get(k);
        double goalOrientedKI = this.goalOrientedGlobalKI.get(k);
        double relativeEstimatedError = this.getEstimatedRelativeErrorsEnrGlobalProblem().get(k);

        double qEKI = 425.11121240722100 - kI;
        double kIerror = qEKI / 425.11121240722100;

        System.out.println(kI + " " + qEKI + " " + kIerror + " " + relativeEstimatedError + " " + goalOrientedKI);

      }

    } // end of k

    // COUPLED ADAPTIVITY:
    this.allkI.clear();
    this.allkIGlobalProblem.clear();
    this.allkII.clear();
    this.allkIIGlobalProblem.clear();
    this.exactRelativeErrorsCrackRegionLocalProblem.clear();
    this.exactRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedErrorCrackedElementsGlobalProblem.clear();
    this.numberfLocalElements.clear();

  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public double calculateGoalOrientedEstimatedError_Global() throws Exception {

    double globalError = 0.0;

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    int numberOfElements = globalModel.getElementsList().size();

    // Loop over the elements:
    for (int i = 0; i < numberOfElements; i++) {
      double elementError = 0.0;
      Element globalElement = globalModel.getElementsList().get(i);

      GFemAnalysisModel analysisModel = (GFemAnalysisModel) globalElement.getAnalysisModel();
      IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();

      ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement) globalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
      // Locais do primal: iguais aos do dual somente se não for local de si
      // mesmo.
      for (int j = 0; j < localElements.size(); j++) {

        // Ou é o local comum aos 2 ou é o globalElement
        Element localElement = localElements.get(j);

        ListIterator<Degeneration> gns = localElement.getDegenerations().listIterator();

        while (gns.hasNext()) { // Loop over the integration points

          Degeneration degeneration = gns.next();

          // Natural coordinates in localCloudElement:
          double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Cartesian coordinates:
          IVector cartesianCoords = localElement.getCartesianPointCoords(naturalCoordsSon);

          // Natural coordinates in global element:
          double[] naturalCoordsFather = globalElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();

          // 1) Getting the GFEM stresses:
          // The local element must call this method, with its natural
          // coordinates.
          globalElement.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
          IVector stresses = localElement.getPointDualInternalVariables(naturalCoordsSon);

          // Passo o dual global como par�metro, para conseguir acessar os
          // deslocamentos nodais do dual:
          // IVector dualStresses = ((GFemElement)
          // dualLocalElement).getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
          globalElement.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, true);
          IVector dualStresses = ((GFemElement) localElement).getPointDualInternalVariables(naturalCoordsSon);

          // 2) Getting the recovered stresses:

          IVector recoveredStresses, dualRecoveredStresses = null;

          if (this.isSprEstimator()) {
            recoveredStresses = this.spr_EnrichedGlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) globalElement, naturalCoordsFather, cartesianCoords);
            dualRecoveredStresses = this.spr_DualEnrichedGlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) globalElement, naturalCoordsFather, cartesianCoords);

          } else {
            globalElement.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
            recoveredStresses = this.zz_EnrichedGlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) globalElement, naturalCoordsFather, cartesianCoords);
            globalElement.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, true);
            dualRecoveredStresses = this.zz_DualEnrichedGlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) globalElement, naturalCoordsFather, cartesianCoords);

          }

          // 3) Subtracting Sigma* - Sigma

          IVector diff = recoveredStresses.sub2(stresses);
          IVector dualDiff = dualRecoveredStresses.sub2(dualStresses);

          // 3) Getting the C matrix (Compliance matrix: {strains} = [C]
          // {Stresses})
          IMatrix C = null;

          if (analysisModel instanceof GFemPlaneStress) {
            PlaneStress auxAnalysisModel = new PlaneStress();

            C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

          } else if (analysisModel instanceof GFemPlaneStrain) {

            PlaneStrain auxAnalysisModel = new PlaneStrain();

            C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

          }

          // 4) Multiplying by C:

          IVector cxDualDiff = C.mul(dualDiff);

          // Computing the error in energy norm:

          double tempError = IVector.mul(diff, cxDualDiff);

          // Getting the integration factors

          double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
          double weight = degeneration.getRepresentation().getWeight();
          double jac = analysisModel.getJacobianTransformation(localElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, localElement.getLocalCartesianNodalCoordsMatrix()),
              localElement.getLocalCartesianNodalCoordsMatrix());
          if (localElement.isRedefined()) {
            jac = 1.0;
          }
          double coeff = localElement.getElmCoefficient();

          tempError = tempError * weight * jac * integrationFactor * coeff;

          elementError += tempError;

        }// End of loop over the integration points

      } // End of loop over the local elements

      // Saving the square root of the element error:

      globalElement.setElementValues(GFemElement.GOAL_ORIENTED_ERROR, Math.sqrt(Math.abs(elementError)));

      DoublePointValues aux = new DoublePointValues();

      aux.addDoublePointValue(0, Math.sqrt(Math.abs(elementError)));

      for (ElementNode n : globalElement.getIncidence()) {
        n.setElementNodeValues(ElementNode.GOAL_ORIENTED_ERROR, aux);
      }

      globalError += elementError;

    } // End of loop over the elements

    if (this.iskIErrorEstimation()) {
      this.goalOrientedGlobalKI.add(globalError);
    } else {
      this.goalOrientedGlobalKII.add(globalError);
    }

    // Para o arquivo de saída:
    ((GFemModel) globalModel).setDualProblem(true);

    return globalError;

  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  // public double calculateGoalOrientedEstimatedError_GlobalSPR() throws
  // Exception {
  //
  // double globalError = 0.0;
  //
  // Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();
  //
  // Model dualGlobalModel =
  // this.getGlobalLocalDataManager().getDualGlobalModel();
  //
  // int numberOfElements = globalModel.getElementsList().size();
  //
  // // Loop over the elements:
  // for (int i = 0; i < numberOfElements; i++) {
  // double elementError = 0.0;
  // Element globalElement = globalModel.getElementsList().get(i);
  // Element dualGlobalElement = dualGlobalModel.getElementsList().get(i);
  //
  // GFemAnalysisModel analysisModel = (GFemAnalysisModel)
  // globalElement.getAnalysisModel();
  // IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();
  //
  // ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement)
  // globalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
  //
  // for (int j = 0; j < localElements.size(); j++) {
  //
  // Element localElement = localElements.get(j);
  //
  // ListIterator<Degeneration> gns =
  // localElement.getDegenerations().listIterator();
  //
  // while (gns.hasNext()) { // Loop over the integration points
  //
  // Degeneration degeneration = gns.next();
  //
  // // Natural coordinates in localCloudElement:
  // double[] naturalCoordsSon =
  // degeneration.getRepresentation().getNaturalcoords().toDouble();
  //
  // // Cartesian coordinates:
  // IVector cartesianCoords =
  // localElement.getCartesianPointCoords(naturalCoordsSon);
  //
  // // Natural coordinates in global element:
  // double[] naturalCoordsFather = globalElement.getNaturalCoords(new
  // IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1),
  // cartesianCoords.getElement(2))).getCoords();
  //
  // // 1) Getting the GFEM stresses:
  // // The local element must call this method, with its natural
  // // coordinates.
  //
  // IVector stresses =
  // localElement.getPointDualInternalVariables(naturalCoordsSon);
  //
  // // Passo o dual global como par�metro, para conseguir acessar os
  // // deslocamentos nodais do dual:
  // IVector dualStresses = ((GFemElement)
  // localElement).getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
  //
  // // 2) Getting the recovered stresses:
  //
  // IVector recoveredStresses =
  // this.spr_EnrichedGlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement)
  // globalElement, naturalCoordsFather, cartesianCoords);
  // IVector dualRecoveredStresses =
  // this.spr_DualEnrichedGlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement)
  // dualGlobalElement, naturalCoordsFather, cartesianCoords);
  //
  // // 3) Subtracting Sigma* - Sigma
  //
  // IVector diff = recoveredStresses.sub2(stresses);
  // IVector dualDiff = dualRecoveredStresses.sub2(dualStresses);
  //
  // // 3) Getting the C matrix (Compliance matrix: {strains} = [C]
  // // {Stresses})
  // IMatrix C = null;
  //
  // if (analysisModel instanceof GFemPlaneStress) {
  // PlaneStress auxAnalysisModel = new PlaneStress();
  //
  // C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());
  //
  // } else if (analysisModel instanceof GFemPlaneStrain) {
  //
  // PlaneStrain auxAnalysisModel = new PlaneStrain();
  //
  // C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());
  //
  // }
  //
  // // 4) Multiplying by C:
  //
  // IVector cxDualDiff = C.mul(dualDiff);
  //
  // // Computing the error in energy norm:
  //
  // double tempError = IVector.mul(diff, cxDualDiff);
  //
  // // Getting the integration factors
  //
  // double integrationFactor = analysisModel.getIntegrationFactor(null, cN,
  // degeneration.getGeometricProperties());
  // double weight = degeneration.getRepresentation().getWeight();
  // double jac =
  // analysisModel.getJacobianTransformation(localElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon,
  // localElement.getLocalCartesianNodalCoordsMatrix()),
  // localElement.getLocalCartesianNodalCoordsMatrix());
  // if (localElement.isRedefined()) {
  // jac = 1.0;
  // }
  // double coeff = localElement.getElmCoefficient();
  //
  // tempError = tempError * weight * jac * integrationFactor * coeff;
  //
  // elementError += tempError;
  //
  // }// End of loop over the integration points
  //
  // } // End of loop over the local elements
  //
  // // Saving the square root of the element error:
  //
  // dualGlobalElement.setElementValues(GFemElement.GOAL_ORIENTED_ERROR,
  // Math.sqrt(Math.abs(elementError)));
  //
  // DoublePointValues aux = new DoublePointValues();
  //
  // aux.addDoublePointValue(0, Math.sqrt(Math.abs(elementError)));
  //
  // for (ElementNode n : dualGlobalElement.getIncidence()) {
  // n.setElementNodeValues(ElementNode.GOAL_ORIENTED_ERROR, aux);
  // }
  //
  // globalError += elementError;
  //
  // } // End of loop over the elements
  //
  // if (this.iskIErrorEstimation()) {
  // this.goalOrientedGlobalKI.add(globalError);
  // } else {
  // this.goalOrientedGlobalKII.add(globalError);
  // }
  //
  // return globalError;
  //
  // }

  public void solveGlobalLocalCyclesCoupledAdaptivitySingleSolve() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

    }

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Setting the initial polynomial order (in case of p1 in the input
    // file)
    this.setInitialPolyOrder();

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();

    this.calculateStressIntensityFactors();

    this.calculateLocalProblemError();

    localModelDofs.add(((SteadyState) localSolution).getNgl());

    this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());
    if (this.isLins2019()) {
      this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());
      this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
      this.effectivityIndexesAdapLocalProblem.add(0.0);
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }
    if (this.isLatexFigures()) {
      this.printLatex();
    }

    if (this.isCrackFunctionsAdaptivity()) {
      this.localProblemAdaptivityFirstCrackSingleSolve();

    } else {
      this.localProblemAdaptivitySingleSolve();

    }

    if (this.isLatexFigures()) {
      this.printLatex();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    if (!this.isTransferExactStresses()) {
      this.solveEnrichedGlobalProblem();
      this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
      if (this.isWriteOutputFile()) {
        sendMessage();
      }
    }

    if (this.isSifsGlobalProblem()) {
      this.calculateStressIntensityFactorsGlobalModel();
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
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

        if (this.isAdaptiveLocalDomain()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          if (this.stepNumber == 0) {
            ((LocalSetuperGfem) localSetuper).addInitialNotch();

          } else if (this.stepNumber != 0) {
            // Adds all the crack segments for the current propagation step:
            this.addAllCracks();
          }

          // this.addPreviousEnrichmentsAdapLocalDomain();

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        this.addAdaptiveEnrichmentsFromPreviousCycle();

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();

        this.calculateStressIntensityFactors();

        this.calculateLocalProblemError();

        localModelDofs.add(((SteadyState) localSolution).getNgl());

        this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());
        if (this.isLins2019()) {
          this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());
          this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
          this.effectivityIndexesAdapLocalProblem.add(0.0);
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isLatexFigures()) {
          this.printLatex();
        }

        this.currentNodesPolyOrder.clear();
        this.currentNodesCrackFunctions.clear();

        if (this.isCrackFunctionsAdaptivity()) {
          this.localProblemAdaptivityFirstCrackSingleSolve();

        } else {
          this.localProblemAdaptivitySingleSolve();

        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isSifsGlobalProblem()) {
          this.calculateStressIntensityFactorsGlobalModel();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    if (!this.isTransferExactStresses()) {
      this.printCyclesResults();

    }
  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */

  public void solveGlobalLocalCyclesCoupledAdaptivityAdapDomainSingleSolve() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

    }

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Setting the initial polynomial order (in case of p1 in the input
    // file)
    this.setInitialPolyOrder();

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();

    this.calculateStressIntensityFactors();

    this.calculateLocalProblemError();

    localModelDofs.add(((SteadyState) localSolution).getNgl());

    this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());
    if (this.isLins2019()) {
      this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());
      this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
      this.effectivityIndexesAdapLocalProblem.add(0.0);
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    this.initEnrichedNodesList();

    this.localProblemAdaptivityFirstCrackSingleSolve();

    if (this.isLatexFigures()) {
      this.printLatex();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    if (!this.isTransferExactStresses()) {
      this.solveEnrichedGlobalProblem();
      this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
      if (this.isWriteOutputFile()) {
        // sendMessage();
      }
    }

    if (this.isSifsGlobalProblem()) {
      this.calculateStressIntensityFactorsGlobalModel();
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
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

        localSetuper.buildLocalProblem();
        this.setUpLocalProblem();

        // Adds the initial notch for the first crack propagation step:
        if (this.stepNumber == 0) {
          ((LocalSetuperGfem) localSetuper).addInitialNotch();

        } else if (this.stepNumber != 0) {
          // Adds all the crack segments for the current propagation step:
          this.addAllCracks();
        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // No ciclo 3, vai enriquecer:
        // 1) Os n�s que estavam enriquecidos no ciclo 2
        // 2) Os n�s selecionados pelo procedimento adaptativo do ciclo 2
        // Todos armazeandos em currentNodesPolyOrder e currentNodesCrack.
        this.addAdaptiveEnrichmentsFromPreviousCycle();

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();

        this.calculateStressIntensityFactors();

        this.calculateLocalProblemError();

        localModelDofs.add(((SteadyState) localSolution).getNgl());

        this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());
        if (this.isLins2019()) {
          this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());
          this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
          this.effectivityIndexesAdapLocalProblem.add(0.0);
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // Salvando os n�s enriquecidos: diferen�a em rela��o ao modelo local
        // fixo
        // Preparando para o pr�ximo ciclo:
        this.saveAlreadyEnrichedNodes_CrakPoly();

        // Aqui, as listas de n�s a serem enriquecidos aumentam - com os j�
        // enriquecidos neste ciclo
        // e os selecionados pelo processo adaptativo.
        this.localProblemAdaptivityFirstCrackSingleSolve();

        if (this.isLatexFigures()) {
          this.printLatex();
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isSifsGlobalProblem()) {
          this.calculateStressIntensityFactorsGlobalModel();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    if (!this.isTransferExactStresses()) {
      this.printCyclesResults();

    }
  }

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */
  public void calculateStressIntensityFactors() {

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
    if (this.stepNumber > 0 && this.singleOrDoubleCrackTip == 2 && this.isAutomatedLocalModel) {
      NewLefmCrackGrowthByGfem penultimateCrack = allCracks.get(allCracks.size() - 2);
      penultimateCrack.calculateStressIntensityFactors();
    }

    this.allkI.add(sifs.get(0));
    this.allkII.add(sifs.get(1));
    System.out.println("\nkI (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(0) + "\nkII (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(1));

  }

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */
  public void calculateStressIntensityFactorsGlobalModel() {

    ArrayList<Double> sifs = new ArrayList<Double>();

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);
    lastCrack.setGlobalModel(globalModel);
    lastCrack.setEvaluationModel("Global");
    // lastCrack.setIntegralRadiusMultiplier(1.0);

    lastCrack.calculateStressIntensityFactors();

    // For simplicity, the sifs of the second crack tip will be used for the
    // convergence analysis
    // (even for double crack tip):
    sifs = lastCrack.getSifsSecondCrackTip();

    // If the crack has two tips - the SIFs of the penultimate crack segment
    // needs
    // to be calculated
    if (this.stepNumber > 0 && this.singleOrDoubleCrackTip == 2 && this.isAutomatedLocalModel) {
      NewLefmCrackGrowthByGfem penultimateCrack = allCracks.get(allCracks.size() - 2);
      penultimateCrack.calculateStressIntensityFactors();
    }

    this.allkIGlobalProblem.add(sifs.get(0));
    this.allkIIGlobalProblem.add(sifs.get(1));

    ((GFemModel) globalModel).setkI(sifs.get(0));
    ((GFemModel) globalModel).setkII(sifs.get(1));

    // Armazenando K nos elementos: usado em cauchy
    if (this.isTransferRecovSolution() && this.isSprEstimator()) {
      for (Element element : globalModel.getElementsList()) {
        ((GFemElement) element).setkI(sifs.get(0));
        ((GFemElement) element).setkII(sifs.get(1));

        ((GFemElement) element).setCurrentModelCrackTip(lastCrack.getLastPoint());
        ((GFemElement) element).setCurrentModelCrackTheta(lastCrack.getLastTheta0());
      }
    }

    System.out.println("\nSIFs calculated in the enriched global problem:");
    System.out.println("kI (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(0) + "\nkII (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(1));

    // Voltando para o local:
    lastCrack.setEvaluationModel("Local");
    // lastCrack.setIntegralRadiusMultiplier(this.getInteractIntegRadiusMultiplier());
  }

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */
  public void calculateStressIntensityFactorsDualGlobalModel() {

    Model dualGlobalModel = this.getGlobalLocalDataManager().getDualGlobalModel();

    // double kI = ((GFemModel)
    // this.getGlobalLocalDataManager().getGlobalModel()).getkI();
    // double kII = ((GFemModel)
    // this.getGlobalLocalDataManager().getGlobalModel()).getkII();
    //
    //
    // ((GFemModel) dualGlobalModel).setkI(kI);
    // ((GFemModel) dualGlobalModel).setkII(kII);

    // ((GFemModel) dualGlobalModel).setkI(0.0);
    // ((GFemModel) dualGlobalModel).setkII(0.0);

    ArrayList<Double> sifs = new ArrayList<Double>();

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);
    lastCrack.setGlobalModel(dualGlobalModel);
    lastCrack.setEvaluationModel("Global");

    lastCrack.setIntegralRadiusMultiplier(2.0);
    lastCrack.calculateStressIntensityFactors();

    // For simplicity, the sifs of the second crack tip will be used for the
    // convergence analysis
    // (even for double crack tip):
    sifs = lastCrack.getSifsSecondCrackTip();

    ((GFemModel) dualGlobalModel).setkI(sifs.get(0));
    ((GFemModel) dualGlobalModel).setkII(sifs.get(1));

    // System.out.println("\nSIFs calculated in the DUAL enriched global
    // problem:");
    // System.out.println("kI (Cycle Number " + (this.cycleNumber + 1) + ") = "
    // + sifs.get(0) + "\nkII (Cycle Number " + (this.cycleNumber + 1) + ") = "
    // + sifs.get(1));

    // Voltando para o local:
    lastCrack.setEvaluationModel("Local");
    lastCrack.setIntegralRadiusMultiplier(this.getInteractIntegRadiusMultiplier());
  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveGlobalProblem() {

    System.out.println("\n***** Solving Global Problem *****");

    this.setUpGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    if (this.globalSolverType == 1) {
      globalAssembler = new GFemAssembler();
    } else {
      globalAssembler = new GFemAssemblerSparse();
    }

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);

    // Used in cauchy b.c:
    int sizeofglobalXu = globalAssembler.getSizeOfXu();
    this.setSizeOfGlobalXu(sizeofglobalXu);

    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));

    globalSolution.setSolverType(this.getGlobalSolverType());

    // ERROR ESTIMATION:
    ((GFemModel) globalModel).setEnergyNormErrorEstimation(true);

    try {

      globalSolution.execute();

      if (this.isSprEstimator()) {
        this.calculateGlobalProblemErrorSPR();
      } else {
        this.calculateGlobalProblemError();
      }

      if (this.isWriteOutputFile()) {
        globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);
      }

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

    System.out.println("\n***** Solving Local Problem *****");

    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);
    localModel.setEnergyNormErrorEstimation(false); // usado na persistencia

    if (this.lins2019) {
      localModel.setAsymptoticProblem(true);
    }

    if (this.localSolverType == 1) {
      this.setLocalAssembler(new GFemAssembler());
    }

    else {
      this.setLocalAssembler(new GFemAssemblerSparse());
    }

    localModel.setSizeOFGlobalXu(this.getSizeOfGlobalXu());
    this.numberfLocalElements.add(localModel.getElementsList().size());

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);

    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    try {

      // for(Node n: localModel.getNodesList()) {
      // ArrayList<EnrichmentType> enr =
      // n.getArrayNodeValues(Node.ENRICHMENT_TYPE);
      //
      // if(!enr.isEmpty()) {
      // for(EnrichmentType enrich : enr) {
      // System.out.println(n.getLabel() + " " + enrich.getLabel());
      // }
      // }
      // }

      localSolution.execute();

      if (this.isWriteOutputFile()) {
        localSolution.update(localSolution, OutputEvent.CURRENT_SOLUTION);
      }

      IVector displacements = localAssembler.getXu();
      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("Strain Energy Local (XuFp) = " + strainEnergy);
      this.aproxStrainEnergyLocalProblem.add(strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public void solveDualLocalProblem() {

    System.out.println("\n***** Solving DUAL Local Problem *****");

    GFemModel dualLocalModel = (GFemModel) globalLocalDataManager.getDualLocalModel();
    dualLocalModel.setEnergyNormErrorEstimation(false); // usado na persistencia

    if (this.isLins2019()) {
      dualLocalModel.setAsymptoticProblem(true);
    }

    if (this.localSolverType == 1) {
      this.setDualLocalAssembler(new GFemAssembler());
    } else {
      this.setDualLocalAssembler(new GFemAssemblerSparse());
    }

    dualLocalModel.setSizeOFGlobalXu(this.getSizeOfGlobalXu());

    dualLocalAssembler.setModel(dualLocalModel);

    dualLocalSolution.setAssembler(dualLocalAssembler);

    dualLocalSolution.setLoadCombination(dualLocalModel.getLoadCombination("lcomb"));
    dualLocalSolution.setSolverType(this.getLocalSolverType());

    try {

      dualLocalSolution.execute();

      if (this.isWriteOutputFile()) {
        dualLocalSolution.update(dualLocalSolution, OutputEvent.CURRENT_SOLUTION);
      }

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

    System.out.println("\n***** Solving Enriched Global Problem *****");

    // if(this.cycleNumber ==0) {
    this.setUpEnrichedGlobalProblem();
    // }
    //
    // else {
    // ((GlobalSetuperGfem)
    // this.globalSetuper).setUpEnrichedGlobalProblemCycles();;
    // }

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);

    // Used in cauchy b.c:
    int sizeofglobalXu = globalAssembler.getSizeOfXu();
    this.setSizeOfGlobalXu(sizeofglobalXu);

    ((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).setSizeOFGlobalXu(this.globalSolution.getAssembler().getSizeOfXu());

    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {
      globalSolution.execute();
    } catch (Exception e) {
      e.printStackTrace();
    }
    if (this.isWriteOutputFile()) {
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);
    }

    // this.calculateEnrichedGlobalProblemError();

  }

  public void solveDualEnrichedGlobalProblem() {

    System.out.println("\n***** Solving DUAL Enriched Global Problem *****");

    IMatrix cuu = ((SteadyState) this.globalSolution).getCuu();
    Model globalModel = ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel());

    ((GFemModel) globalModel).setDualProblem(true);
    ((GlobalSetuperGfem) this.globalSetuper).setInteractionIntegralElementsDualEnrichedGlobalModel2();

    for (Element e : globalModel.getElementsList()) {
      ((GFemElement) e).setElementValues(GFemElement.DUAL_MODEL_ELEMENT, true);
    }
    IVector dualEp = this.globalAssembler.getEp();

    LinearEquationSystems sel = new LinearEquationSystems();
    // Setting Ad and Fd:
    sel.setBVector(dualEp);
    sel.setAMatrix(cuu);

    double[] w = new double[dualEp.getSize()];

    w = ((SparseMatrix) cuu).babuskaSparseSolver(dualEp.getVector(), w);
    sel.setXVector(new IVector(w));

    // Storing the nodal parameters of the recovered solution:
    this.setXdualProblem(sel.getXVector());

    // this.setUpDualEnrichedGlobalProblem();
    //
    // Model dualGlobalModel = globalLocalDataManager.getDualGlobalModel();
    //
    // if (this.globalSolverType == 1) {
    // dualGlobalAssembler = new GFemAssembler();
    // } else {
    // dualGlobalAssembler = new GFemAssemblerSparse();
    // }
    //
    // dualGlobalAssembler.setModel(dualGlobalModel);
    //
    // dualGlobalSolution.setAssembler(dualGlobalAssembler);
    //
    // // Used in cauchy b.c:
    //
    // dualGlobalSolution.setLoadCombination(dualGlobalModel.getLoadCombination("LoadCombination1"));
    // dualGlobalSolution.setSolverType(this.getGlobalSolverType());
    //
    // try {
    // dualGlobalSolution.execute();
    // } catch (Exception e) {
    // e.printStackTrace();
    // }
    // if (this.isWriteOutputFile()) {
    // dualGlobalSolution.update(dualGlobalSolution,
    // OutputEvent.CURRENT_SOLUTION);
    // }

    // this.calculateDualEnrichedGlobalProblemError();

  }

  /**
   * Sets the state variabels of the dual problem.
   * 
   * @author Gabriela Fonseca
   * @param x a vector with the state variables
   */
  public void setXdualProblem(IVector x) {

    Node node;

    ListIterator<Node> nodes = this.getGlobalLocalDataManager().getGlobalModel().getNodesList().listIterator();

    while (nodes.hasNext()) {

      node = nodes.next();

      ArrayList<Double> tempStateVariable = new ArrayList<Double>();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {

        tempStateVariable.add(x.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));

      }

      node.getNodeValues(Node.DUAL_PROBLEM_STATE_VARIABLES).setPointValueAsDouble(tempStateVariable);

    }
  }

  
  /**
   * Estimates the error in the global problem using the ZZ-BD error estimator.
   */
  public void calculateGlobalProblemError() {

    this.setUpGlobalErrorCalculation();

    try {
      this.zz_GlobalProblem.calculateError();
    } catch (Exception e) {
      e.printStackTrace();
    }

    double estError = zz_GlobalProblem.getGlobalEstError();
    this.globalLocalDataManager.setGlobalProblemEstError(estError);

  }

  public void calculateGlobalProblemErrorSPR() {

    this.setUpGlobalErrorCalculationSPR();

    try {
      this.spr_GlobalProblem.calculateError();
    } catch (Exception e) {
      e.printStackTrace();
    }

    double estError = spr_GlobalProblem.getGlobalEstError();
    this.globalLocalDataManager.setGlobalProblemEstError(estError);

  }

  /**
   * Estimates de error in the local problem using the ZZ-BD error estimator.
   */
  public void calculateLocalProblemError() {

    this.setUpLocalErrorCalculation();

    try {
      this.zz_LocalProblem.calculateError();
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (!this.isCoupledAdaptivity()) {
      this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {
        this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());

        this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
      }
    }

  }

  public void calculateDualLocalProblemError() {

    this.setUpDualLocalErrorCalculation();

    try {
      this.zz_DualLocalProblem.calculateError();
    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Estimates de error in the global problem using the ZZ-BD error estimator.
   */
  public void calculateEnrichedGlobalProblemError() {

    this.setUpEnrichedGlobalErrorCalculation();
    try {

      this.zz_EnrichedGlobalProblem.calculateError();

      this.globalLocalDataManager.setGlobalProblemEstError(this.zz_EnrichedGlobalProblem.getGlobalEstError());

      this.estimatedRelativeErrorsEnrGlobalProblem.add(this.zz_EnrichedGlobalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {

        this.exactRelativeErrorsEnrGlobalProblem.add(this.zz_EnrichedGlobalProblem.getRelativeExactError());
        this.effectivityIndexesEnrGlobalProblem.add(zz_EnrichedGlobalProblem.getEffectivityIndex());
      }

      ArrayList<Element> crackElements = ((LocalSetuperGfem) this.localSetuper).getCrackedElements();

      // double estErrorCrackedElements =
      // this.zz_EnrichedGlobalProblem.getEstimatedRelativeError(crackElements);
      //
      // this.estimatedErrorCrackedElementsGlobalProblem.add(estErrorCrackedElements);
      // System.out.println("\n Estimated relative error in the cracked elements
      // = " + estErrorCrackedElements);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public void calculateEnrichedGlobalProblemErrorSPR() {

    this.setUpEnrichedGlobalErrorCalculationSPR();
    try {

      this.spr_EnrichedGlobalProblem.calculateError();

      this.globalLocalDataManager.setGlobalProblemEstError(this.spr_EnrichedGlobalProblem.getGlobalEstError());

      this.estimatedRelativeErrorsEnrGlobalProblem.add(this.spr_EnrichedGlobalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {

        this.exactRelativeErrorsEnrGlobalProblem.add(this.spr_EnrichedGlobalProblem.getRelativeExactError());
        this.effectivityIndexesEnrGlobalProblem.add(spr_EnrichedGlobalProblem.getEffectivityIndex());
      }

      // ArrayList<Element> crackElements = ((LocalSetuperGfem)
      // this.localSetuper).getCrackedElements();
      //
      // double estErrorCrackedElements =
      // this.zz_EnrichedGlobalProblem.getEstimatedRelativeError(crackElements);
      //
      // this.estimatedErrorCrackedElementsGlobalProblem.add(estErrorCrackedElements);
      // System.out.println("\n Estimated relative error in the cracked elements
      // = " + estErrorCrackedElements);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public void calculateDualEnrichedGlobalProblemError() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();

    this.zz_DualEnrichedGlobalProblem = new ZZBDErrorEstimator((GFemModel) globalModel, 201);
    this.zz_DualEnrichedGlobalProblem.setDualProblem(true);

    this.zz_DualEnrichedGlobalProblem.setEnrichedGlobalProblem(true);

    this.zz_DualEnrichedGlobalProblem.setNodesEnrichedWithGL(this.getGlobalEnrichedNodes());

    if (this.isLins2019()) {
      this.zz_DualEnrichedGlobalProblem.setAsymptoticProblem(true);
    }

    // Busco a trinca existente no problema local:
    // Por enquanto, apenas 1 segmento

    if (!((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().isEmpty()) {
      CrackErrorEstimation crackEnrGlobalProblem = new CrackErrorEstimation(((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().get(0),
          globalModel);

      // Adiciono no modelo global enriquecido
      ArrayList<CrackErrorEstimation> crackslist = new ArrayList<CrackErrorEstimation>();
      crackslist.add(crackEnrGlobalProblem);
      ((GFemModel) globalModel).setCrackErrorEstimation(crackslist);

    }

    // GFemModel dualGlobalModel = (GFemModel)
    // globalLocalDataManager.getDualGlobalModel();
    //
    // this.zz_DualGlobalProblem = new ZZBDErrorEstimator((GFemModel)
    // dualGlobalModel, 201);
    // this.zz_DualGlobalProblem.setDualProblem(true);

    if (this.isGeometricalBranchFunctionsEnrichment()) {
      zz_DualEnrichedGlobalProblem.setGeometricalBranchFunctionsEnrichment(true);
    }

    try {

      this.zz_DualEnrichedGlobalProblem.calculateError();

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public void calculateDualEnrichedGlobalProblemErrorSPR() {

    this.setUpDualEnrichedGlobalErrorCalculationSPR();
    try {

      this.spr_DualEnrichedGlobalProblem.calculateError();

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();

    manageGlobalListening();
  }

  @Override
  public void setUpLocalProblem() {
    localSetuper.setUpLocalProblem();

    // Por enquanto, seta true em todos os elementos globais. Para evitar de
    // procurar quais elementos est�o no contorno.
    if (this.isImposeAsymptoticSolution()) {

      for (Element element : this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList()) {

        ((GFemElement) element).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) element).setMode(this.getMode());
      }
    }
    manageLocalListening();
  }

  public void setUpDualLocalProblem() {
    ((LocalSetuperGfem) localSetuper).setUpDualLocalProblem();

    // Necess�rio para o teste de Bathe:
    if (this.isImposeAsymptoticSolution()) {

      for (Element dualElement : this.getGlobalLocalDataManager().getDualLocalModel().getElementsList()) {

        ((GFemElement) dualElement).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) dualElement).setMode(this.getMode());
      }
    }

    manageDualLocalListening();
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();

    // Por enquanto, seta true em todos os elementos globais. Para evitar de
    // procurar quais elementos est�o no contorno.
    if (this.isImposeAsymptoticSolution()) {

      for (Element element : this.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

        ((GFemElement) element).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) element).setMode(this.getMode());
      }
    }
  }

  public void setUpDualEnrichedGlobalProblem() {
    ((GlobalSetuperGfem) globalSetuper).setUpDualEnrichedGlobalProblem();

    // Por enquanto, seta true em todos os elementos globais. Para evitar de
    // procurar quais elementos est�o no contorno.
    if (this.isImposeAsymptoticSolution()) {

      for (Element element : this.getGlobalLocalDataManager().getDualGlobalModel().getElementsList()) {

        ((GFemElement) element).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) element).setMode(this.getMode());
      }
    }

    manageDualGlobalListening();
  }

  public void setUpGlobalErrorCalculation() {
    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.zz_GlobalProblem = new ZZBDErrorEstimator((GFemModel) globalModel, 201);

    if (this.isLins2019()) {
      this.zz_GlobalProblem.setAsymptoticProblem(true);
      globalModel.setAsymptoticProblem(true);
    }

  }

  public void setUpGlobalErrorCalculationSPR() {
    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.spr_GlobalProblem = new SPRErrorEstimator((GFemModel) globalModel, 201);

    if (this.isLins2019()) {
      this.spr_GlobalProblem.setAsymptoticProblem(true);
      globalModel.setAsymptoticProblem(true);
    }

  }

  public void setUpLocalErrorCalculation() {
    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);
    localModel.setEnergyNormErrorEstimation(true);

    this.zz_LocalProblem = new ZZBDErrorEstimator((GFemModel) localModel, 201);

    if (this.isLins2019()) {
      this.zz_LocalProblem.setAsymptoticProblem(true);
      localModel.setAsymptoticProblem(true);
    }

    if (this.isGeometricalBranchFunctionsEnrichment()) {
      zz_LocalProblem.setGeometricalBranchFunctionsEnrichment(true);
    }
  }

  public void setUpDualLocalErrorCalculation() {
    GFemModel dualLocalModel = (GFemModel) globalLocalDataManager.getDualLocalModel();
    dualLocalModel.setEnergyNormErrorEstimation(true);

    this.zz_DualLocalProblem = new ZZBDErrorEstimator((GFemModel) dualLocalModel, 201);
    this.zz_DualLocalProblem.setDualProblem(true);

    if (this.isLins2019()) {
      this.zz_DualLocalProblem.setAsymptoticProblem(true);
    }

  }

  public void setUpEnrichedGlobalErrorCalculation() {
    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.zz_EnrichedGlobalProblem = new ZZBDErrorEstimator(globalModel, 201);

    this.zz_EnrichedGlobalProblem.setEnrichedGlobalProblem(true);

    this.zz_EnrichedGlobalProblem.setNodesEnrichedWithGL(this.getGlobalEnrichedNodes());

    if (this.isLins2019()) {
      this.zz_EnrichedGlobalProblem.setAsymptoticProblem(true);
    }

    if (this.islPanel()) {
      this.zz_EnrichedGlobalProblem.setlPanel(true);
    }

    // Busco a trinca existente no problema local:
    // Por enquanto, apenas 1 segmento

    if (!((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().isEmpty()) {
      CrackErrorEstimation crackEnrGlobalProblem = new CrackErrorEstimation(((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().get(0),
          globalModel);

      // Adiciono no modelo global enriquecido
      ArrayList<CrackErrorEstimation> crackslist = new ArrayList<CrackErrorEstimation>();
      crackslist.add(crackEnrGlobalProblem);
      ((GFemModel) globalModel).setCrackErrorEstimation(crackslist);

    }

  }

  public void setUpEnrichedGlobalErrorCalculationSPR() {
    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.spr_EnrichedGlobalProblem = new SPRErrorEstimator(globalModel, 201);

    this.spr_EnrichedGlobalProblem.setEnrichedGlobalProblem(true);

    if (this.isLins2019()) {
      this.spr_EnrichedGlobalProblem.setAsymptoticProblem(true);
    }

    // Busco a trinca existente no problema local:
    // Por enquanto, apenas 1 segmento

    if (!((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().isEmpty()) {
      CrackErrorEstimation crackEnrGlobalProblem = new CrackErrorEstimation(((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().get(0),
          globalModel);

      // Adiciono no modelo global enriquecido
      ArrayList<CrackErrorEstimation> crackslist = new ArrayList<CrackErrorEstimation>();
      crackslist.add(crackEnrGlobalProblem);
      ((GFemModel) globalModel).setCrackErrorEstimation(crackslist);

    }

  }

  public void setUpDualEnrichedGlobalErrorCalculation() {
    GFemModel dualGlobalModel = (GFemModel) globalLocalDataManager.getDualGlobalModel();
    dualGlobalModel.setEnergyNormErrorEstimation(true);

    this.zz_DualEnrichedGlobalProblem = new ZZBDErrorEstimator((GFemModel) dualGlobalModel, 201);
    this.zz_DualEnrichedGlobalProblem.setEnrichedGlobalProblem(true);

    this.zz_DualEnrichedGlobalProblem.setNodesEnrichedWithGL(this.getDualGlobalEnrichedNodes());

    if (this.isLins2019()) {
      this.zz_DualEnrichedGlobalProblem.setAsymptoticProblem(true);
    }

    // Busco a trinca existente no problema local:
    // Por enquanto, apenas 1 segmento

    if (!((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().isEmpty()) {
      CrackErrorEstimation crackEnrGlobalProblem = new CrackErrorEstimation(((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().get(0),
          dualGlobalModel);

      // Adiciono no modelo global enriquecido
      ArrayList<CrackErrorEstimation> crackslist = new ArrayList<CrackErrorEstimation>();
      crackslist.add(crackEnrGlobalProblem);
      ((GFemModel) dualGlobalModel).setCrackErrorEstimation(crackslist);

    }

  }

  public void setUpDualEnrichedGlobalErrorCalculationSPR() {
    GFemModel dualGlobalModel = (GFemModel) globalLocalDataManager.getDualGlobalModel();
    dualGlobalModel.setEnergyNormErrorEstimation(true);

    this.spr_DualEnrichedGlobalProblem = new SPRErrorEstimator((GFemModel) dualGlobalModel, 201);
    this.spr_DualEnrichedGlobalProblem.setEnrichedGlobalProblem(true);

    if (this.isLins2019()) {
      this.spr_DualEnrichedGlobalProblem.setAsymptoticProblem(true);
    }

    // Busco a trinca existente no problema local:
    // Por enquanto, apenas 1 segmento

    if (!((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().isEmpty()) {
      CrackErrorEstimation crackEnrGlobalProblem = new CrackErrorEstimation(((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().get(0),
          dualGlobalModel);

      // Adiciono no modelo global enriquecido
      ArrayList<CrackErrorEstimation> crackslist = new ArrayList<CrackErrorEstimation>();
      crackslist.add(crackEnrGlobalProblem);
      ((GFemModel) dualGlobalModel).setCrackErrorEstimation(crackslist);

    }

  }

  /**
   * This method triggers adaptivity procedure in the local problem based on the
   * estimated error in the energy norm.
   * 
   * @author Gabriela Fonseca
   */
  public void localProblemAdaptivity() {

    System.out.println("\n\n ************** STARTING THE ADAPTIVE PROCEDURE **************");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // Creating the polynomial enrichments:
    ((LocalSetuperGfem) this.localSetuper).createPolynomialEnrichments();

    // The maximum number of iterations:
    int iterMax = this.getIterMax();

    int iter = 0;

    boolean stopPolyOrder = false;

    // Checking the global error for the first iteration:
    boolean stopGlobalError = this.checkGlobalError();

    if (!stopGlobalError) {

      do {
        iter++;
        System.out.println("\n\n ********************** ITERATION NUMBER " + iter + " **********************");

        if (this.isOneLayerEnrichment()) {
          this.selectedNodes = 0;
          for (Node n : localModel.getNodesList()) {
            n.setEnrichedCurrentIteration(false);
          }

        }

        ArrayList<Node> selectedClouds = new ArrayList<Node>();

        selectedClouds = this.selectLargerErrorVertices();

        // Searching for nodes to be enriched, with the initial value of v:

        // Checking the polynomial order and removing the nodes with p =
        // p_max:
        ArrayList<Node> selectedCloudsChecked = this.checkPolyOrder(selectedClouds);

        // Printing the clouds:
        System.out.println("\nSelected clouds - largest errors:");
        for (Node n : selectedCloudsChecked) {
          System.out.println(n.getLabel());
        }

        // No clouds selected:
        if (selectedCloudsChecked.isEmpty()) {
          stopPolyOrder = true;
        }

        if (stopPolyOrder) {
          // If all nodes have p = p_max: reduce v

          do {
            stopPolyOrder = false;

            // Reducing v by 10%:
            this.enrichmentController = 0.9 * this.enrichmentController;
            System.out.println("\nReducing v:  = " + this.enrichmentController);

            // Selecting new nodes:
            ArrayList<Node> selectedClouds2 = this.selectLargerErrorVertices();
            System.out.println("Selecting new Nodes....");

            // Checking the polynomial order and removing the nodes with p =
            // p_max:
            ArrayList<Node> selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);

            // Updating the nodes list:
            selectedCloudsChecked = selectedCloudsChecked2;

            // If all nodes have p = p_max:
            if (selectedCloudsChecked.isEmpty()) {
              stopPolyOrder = true;
            }

            System.out.println("\nSelected clouds - largest errors:");
            for (Node n : selectedCloudsChecked) {
              System.out.println(n.getLabel());
            }

            // continues until the nodes list is not empty.
          } while (stopPolyOrder);

        }

        // Enriching the selected nodes:

        System.out.println("\nEnriching nodes with the following polynomial order:");

        // L = 1:
        if (this.isOneLayerEnrichment()) {

          if (this.isMinOrder()) {
            this.selectingCloudNodesMinimumOrder(selectedCloudsChecked);

          } else if (this.isMaxOrder()) {
            this.selectingCloudNodesMaximumOrder(selectedCloudsChecked);
          }
          this.selectedNodesList.add(this.selectedNodes);

        }

        // L =0:
        else {
          this.enrichWithPolynomials(selectedCloudsChecked);
        }

        // SOLVING THE LOCAL PROBLEM
        ((LocalSetuperGfem) this.localSetuper).removeDegenerations();
        this.solveLocalProblem();

        this.calculateStressIntensityFactors();

        this.calculateLocalProblemError();

        localModelDofs.add(((SteadyState) localSolution).getNgl());

        this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());
        if (this.isLins2019()) {
          this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());

          this.effectivityIndexesAdapLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // Storing the results of the current iteration:

        if (!this.isCoupledAdaptivity()) {
          this.settingIterationResults();
        }
        // Checking the global error again:
        // stopGlobalError = this.checkGlobalError();

        if (this.isOneLayerEnrichment()) {
          // Ao final da itera��o, atualizar o grau de cada n�:
          for (Node n : localModel.getNodesList()) {

            if (n.getPolyOrderCurrentIteration() != 0) {
              n.setPolynomialOrder(n.getPolyOrderCurrentIteration());
            }

          }
        }

        // repeat until the global error is achieved or the last iteration is
        // performed.
      } while (!stopGlobalError && iter < iterMax);

      // Printing all the results:

      if (!this.isCoupledAdaptivity()) {
        this.printAdaptivityResults();
      }
    }

  }

  public void localProblemAdaptivityFirstCrackSingleSolve() {

    System.out.println("\n\n ************** STARTING THE ADAPTIVE PROCEDURE **************");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    if (!this.isAdaptiveLocalDomain()) {
      // Aqui, eu posso zerar as listas de n�s enriquecidos, pois o modelo local
      // segue o mesmo
      // e o enriquecimento j� � cumulativo
      this.initEnrichedNodesList();
    }

    // Creating the polynomial enrichments:
    ((LocalSetuperGfem) this.localSetuper).createPolynomialEnrichments();

    // The maximum number of iterations:
    int iterMax = this.getIterMax();

    int iter = 0;

    boolean stopPolyOrder = false;

    // Checking the global error for the first iteration:
    boolean stopGlobalError = this.checkGlobalError();

    if (!stopGlobalError) {

      do {
        iter++;

        System.out.println("\n\n ********************** ITERATION NUMBER " + iter + " **********************");

        if (this.isOneLayerEnrichment()) {
          this.selectedNodes = 0;
          for (Node n : localModel.getNodesList()) {
            n.setEnrichedCurrentIteration(false);
          }
        }

        // Searching for nodes to be enriched, with the initial value of v:
        ArrayList<Node> selectedClouds = this.selectLargerErrorVertices();

        // Checking the polynomial order and removing the nodes with p =
        // p_max:
        ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

        if (this.isCoupledAdaptivity()) {
          if (this.cycleNumber != 0) {
            selectedCloudsChecked = this.checkPolyOrder(selectedClouds);
          } else {

            selectedCloudsChecked = selectedClouds;
          }
        } else {
          if (iter != 1) {
            selectedCloudsChecked = this.checkPolyOrder(selectedClouds);
          } else {

            selectedCloudsChecked = selectedClouds;
          }
        }

        // Printing the clouds:
        System.out.println("\nSelected clouds - largest errors:");
        for (Node n : selectedCloudsChecked) {
          System.out.println(n.getLabel());
        }

        // No clouds selected:
        if (selectedCloudsChecked.isEmpty()) {
          stopPolyOrder = true;
        }

        if (stopPolyOrder) {
          // If all nodes have p = p_max: reduce v

          do {
            stopPolyOrder = false;

            // Reducing v by 10%:
            this.enrichmentController = 0.9 * this.enrichmentController;
            System.out.println("\nReducing v:  = " + this.enrichmentController);

            // Selecting new nodes:
            ArrayList<Node> selectedClouds2 = this.selectLargerErrorVertices();
            System.out.println("Selecting new Nodes....");

            // Checking the polynomial order and removing the nodes with p =
            // p_max:

            ArrayList<Node> selectedCloudsChecked2 = new ArrayList<Node>();

            if (this.isCoupledAdaptivity()) {
              if (this.cycleNumber != 0) {

                selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);
              } else {

                selectedCloudsChecked2 = selectedClouds2;
              }
            }

            else {
              if (iter != 1) {

                selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);
              } else {

                selectedCloudsChecked2 = selectedClouds2;
              }
            }

            // Updating the nodes list:
            selectedCloudsChecked = selectedCloudsChecked2;

            // If all nodes have p = p_max:
            if (selectedCloudsChecked.isEmpty()) {
              stopPolyOrder = true;
            }

            System.out.println("\nSelected clouds - largest errors:");
            for (Node n : selectedCloudsChecked) {
              System.out.println(n.getLabel());
            }

            // continues until the nodes list is not empty.
          } while (stopPolyOrder);

        }

        if (this.isCoupledAdaptivity()) {

          if (this.cycleNumber == 0) {
            if (this.isOneLayerEnrichment()) {
              System.out.println("Selecting nodes with crack functions:");
              ArrayList<Node> newNodeslist = this.addAditionalLayer(selectedCloudsChecked);

              newNodeslist = this.checkCrackFunctionsEnrichment(newNodeslist);

              this.saveNodesToBeEnriched_Crack(newNodeslist);
              this.selectedNodesList.add(newNodeslist.size());
              // this.enrichWithCrackFunctions(newNodeslist);
            }
          } else {

            // i > 1: Poly enrichments:

            System.out.println("\nSelecting nodes with the following polynomial order:");

            // L = 1:
            if (this.isOneLayerEnrichment()) {

              if (this.isMinOrder()) {
                // this.enrichingCloudNodesMinimumOrder(selectedCloudsChecked);

                this.saveCloudNodesToBeEnrichedMinimumOrder(selectedCloudsChecked);
                this.selectedNodesList.add(this.selectedNodes);
              }

            }

          }
        }

      } while (!stopGlobalError && iter < iterMax);

    }

  }

  public void localProblemAdaptivitySingleSolve() {

    System.out.println("\n\n ************** STARTING THE ADAPTIVE PROCEDURE **************");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    if (!this.isAdaptiveLocalDomain()) {
      // Aqui, eu posso zerar as listas de n�s enriquecidos, pois o modelo local
      // segue o mesmo
      // e o enriquecimento j� � cumulativo
      this.initEnrichedNodesList();
    }

    // Creating the polynomial enrichments:
    ((LocalSetuperGfem) this.localSetuper).createPolynomialEnrichments();

    // The maximum number of iterations:
    int iterMax = this.getIterMax();

    int iter = 0;

    boolean stopPolyOrder = false;

    // Checking the global error for the first iteration:
    boolean stopGlobalError = this.checkGlobalError();

    if (!stopGlobalError) {

      do {
        iter++;

        System.out.println("\n\n ********************** ITERATION NUMBER " + iter + " **********************");

        if (this.isOneLayerEnrichment()) {
          this.selectedNodes = 0;
          for (Node n : localModel.getNodesList()) {
            n.setEnrichedCurrentIteration(false);
          }
        }

        // Searching for nodes to be enriched, with the initial value of v:
        ArrayList<Node> selectedClouds = this.selectLargerErrorVertices();

        // Checking the polynomial order and removing the nodes with p =
        // p_max:
        ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

        selectedCloudsChecked = this.checkPolyOrder(selectedClouds);

        // Printing the clouds:
        System.out.println("\nSelected clouds - largest errors:");
        for (Node n : selectedCloudsChecked) {
          System.out.println(n.getLabel());
        }

        // No clouds selected:
        if (selectedCloudsChecked.isEmpty()) {
          stopPolyOrder = true;
        }

        if (stopPolyOrder) {
          // If all nodes have p = p_max: reduce v

          do {
            stopPolyOrder = false;

            // Reducing v by 10%:
            this.enrichmentController = 0.9 * this.enrichmentController;
            System.out.println("\nReducing v:  = " + this.enrichmentController);

            // Selecting new nodes:
            ArrayList<Node> selectedClouds2 = this.selectLargerErrorVertices();
            System.out.println("Selecting new Nodes....");

            // Checking the polynomial order and removing the nodes with p =
            // p_max:

            ArrayList<Node> selectedCloudsChecked2 = new ArrayList<Node>();

            if (this.isCoupledAdaptivity()) {
              if (this.cycleNumber != 0) {

                selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);
              } else {

                selectedCloudsChecked2 = selectedClouds2;
              }
            }

            else {
              if (iter != 1) {

                selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);
              } else {

                selectedCloudsChecked2 = selectedClouds2;
              }
            }

            // Updating the nodes list:
            selectedCloudsChecked = selectedCloudsChecked2;

            // If all nodes have p = p_max:
            if (selectedCloudsChecked.isEmpty()) {
              stopPolyOrder = true;
            }

            System.out.println("\nSelected clouds - largest errors:");
            for (Node n : selectedCloudsChecked) {
              System.out.println(n.getLabel());
            }

            // continues until the nodes list is not empty.
          } while (stopPolyOrder);

        }

        // Poly enrichments:

        System.out.println("\nSelecting nodes with the following polynomial order:");

        // L = 1:
        if (this.isOneLayerEnrichment()) {

          if (this.isMinOrder()) {
            // this.enrichingCloudNodesMinimumOrder(selectedCloudsChecked);

            this.saveCloudNodesToBeEnrichedMinimumOrder(selectedCloudsChecked);
            this.selectedNodesList.add(this.selectedNodes);
          }

        }

      } while (!stopGlobalError && iter < iterMax);

    }

  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param nodesList
   */
  public void enrichWithPolynomials(ArrayList<Node> nodesList) {

    System.out.println("Number of nodes = " + nodesList.size());

    PolynomialEnrichment poly1 = this.getPoly1();
    PolynomialEnrichment poly2 = this.getPoly2();
    PolynomialEnrichment poly3 = this.getPoly3();

    // The enrcihment to be used:
    PolynomialEnrichment poly = new PolynomialEnrichment();

    for (Node node : nodesList) {

      int order = 0;

      int previousOrder = node.getPolynomialOrder();
      // Definido como zero na classe Node - alterar

      if (previousOrder == 0) {
        // Enrich with poly1:
        poly = poly1;
        order = 1;

      } else if (previousOrder == 1) {
        // Enrich with poly2:
        poly = poly2;
        order = 2;

      } else if (previousOrder == 2) {
        poly = poly3;
        order = 3;
      }

      System.out.println("Node " + node.getLabel() + " order = " + order);

      // Setting the polynomial order:
      node.setPolynomialOrder(order);

      boolean erasePreviousPoly = false;
      PolynomialEnrichment previousPoly = new PolynomialEnrichment();

      ArrayList<EnrichmentType> newEnrichmentList = new ArrayList<EnrichmentType>();
      if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        // Adding the previous enrichment:
        ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);
        ArrayList<EnrichmentType> correctedPreviousEnrichmentType = new ArrayList<EnrichmentType>();

        if (previousEnrichmentType != null) {
          for (EnrichmentType previousEnrichment : previousEnrichmentType) {

            if (previousEnrichment.getClass().getSimpleName().equals(PolynomialEnrichment.class.getSimpleName())) {
              erasePreviousPoly = true;
              previousPoly = (PolynomialEnrichment) previousEnrichment;

            } else {
              correctedPreviousEnrichmentType.add(previousEnrichment);
            }

          }
          newEnrichmentList = correctedPreviousEnrichmentType;
        }
      }

      // Adding the polynomial enrichment Poly1:
      newEnrichmentList.add(poly);
      node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentList);

      if (erasePreviousPoly) {

        // DOF LABELS:
        int oldNumberOfDofs = node.getNumberOfDegreesOfFreedom();

        StringPointValues newDofLabels = new StringPointValues();

        int previousNumberOfParam = previousPoly.getNumberOfParameters();

        // Considerando que o poly adaptativo foi adicionado por �ltimo: retiro
        // os �ltimos. Pode acontecer de um n� ter sido enriquecido por �ltimo
        // com fun��o de trinca (processo p partindo de poly em todos os n�s,
        // por exemplo). Neste caso, os dof labels podem ficar com nomes
        // trocados. Mas o tamanho permanece certo.
        for (int k = 0; k < (oldNumberOfDofs - 2 * previousNumberOfParam); k++) {
          newDofLabels.addPointValue(node.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
        }

        node.setNodeValues(Node.DOF_LABELS, newDofLabels);

        // RESTRAINTS:

        BooleanPointValues newRestraints = new BooleanPointValues();

        for (int k = 0; k < oldNumberOfDofs - 2 * previousNumberOfParam; k++) {
          newRestraints.addPointValue(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
        }
        node.setNodeValues(Node.RESTRAINTS, newRestraints);

        // STATE VARIABLE:
        // Deixando state variables do mesmo tamanho de newDos
        DoublePointValues stateVariable = new DoublePointValues();
        for (int k = 0; k < newDofLabels.getSize(); k++) {
          stateVariable.addDoublePointValue(k, 0.0);
        }
        node.setNodeValues(Node.STATE_VARIABLE, stateVariable);

        // PRE STATE VARIABLE:
        DoublePointValues preStateVariable = new DoublePointValues();
        for (int k = 0; k < newDofLabels.getSize(); k++) {
          preStateVariable.addDoublePointValue(k, 0.0);
        }
        node.setNodeValues(Node.PRE_STATE_VARIABLE, preStateVariable);

        // Adding the terms related to the new poly:

        int numberOfParameters = poly.getNumberOfParameters();

        // Adding DOFS:
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
        }

        // Including restraints (all false):
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          for (int j = 0; j < 2 * numberOfParameters; j++) {
            ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        }

        // STATE VARIABLE:
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
        }

        // PRE STATE VARIABLE:
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }

      }

      // No previous poly:
      else {

        // 2 for Poly 1:
        int numberOfParameters = poly.getNumberOfParameters();

        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
        }

        // Including restraints (all false):
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          for (int j = 0; j < 2 * numberOfParameters; j++) {
            ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);

          }
        }

        // STATE VARIABLE:

        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
        }

        // PRE STATE VARIABLE:

        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }

      }

    }

  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param nodesList
   */

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param nodesList
   */
  public void enrichWithPolynomials(Node node, int order) {
    System.out.println("Node " + node.getLabel() + ", order: " + order);

    PolynomialEnrichment poly1 = this.getPoly1();
    PolynomialEnrichment poly2 = this.getPoly2();
    PolynomialEnrichment poly3 = this.getPoly3();

    // The enrcihment to be used:
    PolynomialEnrichment poly = new PolynomialEnrichment();

    if (order == 1) {
      // Enrich with poly1:
      poly = poly1;

    } else if (order == 2) {
      // Enrich with poly2:
      poly = poly2;

    } else if (order == 3) {

      // Enrich with poly3:
      poly = poly3;
    }

    // Setting the polynomial order:
    node.setPolynomialOrder(order);

    boolean erasePreviousPoly = false;
    PolynomialEnrichment previousPoly = new PolynomialEnrichment();

    ArrayList<EnrichmentType> newEnrichmentList = new ArrayList<EnrichmentType>();
    if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

      // Adding the previous enrichment:
      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);
      ArrayList<EnrichmentType> correctedPreviousEnrichmentType = new ArrayList<EnrichmentType>();

      if (previousEnrichmentType != null) {
        for (EnrichmentType previousEnrichment : previousEnrichmentType) {

          if (previousEnrichment.getClass().getSimpleName().equals(PolynomialEnrichment.class.getSimpleName())) {
            erasePreviousPoly = true;
            previousPoly = (PolynomialEnrichment) previousEnrichment;

          } else {
            correctedPreviousEnrichmentType.add(previousEnrichment);
          }

        }
        newEnrichmentList = correctedPreviousEnrichmentType;
      }
    }

    // Adding the polynomial enrichment Poly1:
    newEnrichmentList.add(poly);
    node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentList);

    if (erasePreviousPoly) {

      // DOF LABELS:
      int oldNumberOfDofs = node.getNumberOfDegreesOfFreedom();

      StringPointValues newDofLabels = new StringPointValues();

      int previousNumberOfParam = previousPoly.getNumberOfParameters();

      // Considerando que o poly adaptativo foi adicionado por �ltimo: retiro
      // os �ltimos. Pode acontecer de um n� ter sido enriquecido por �ltimo
      // com fun��o de trinca (processo p partindo de poly em todos os n�s,
      // por exemplo). Neste caso, os dof labels podem ficar com nomes
      // trocados. Mas o tamanho permanece certo.
      for (int k = 0; k < (oldNumberOfDofs - 2 * previousNumberOfParam); k++) {
        newDofLabels.addPointValue(node.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
      }

      node.setNodeValues(Node.DOF_LABELS, newDofLabels);

      // RESTRAINTS:

      BooleanPointValues newRestraints = new BooleanPointValues();

      for (int k = 0; k < oldNumberOfDofs - 2 * previousNumberOfParam; k++) {
        newRestraints.addPointValue(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
      }
      node.setNodeValues(Node.RESTRAINTS, newRestraints);

      // STATE VARIABLE:
      // Deixando state variables do mesmo tamanho de newDofs
      DoublePointValues stateVariable = new DoublePointValues();
      for (int k = 0; k < newDofLabels.getSize(); k++) {
        stateVariable.addDoublePointValue(k, 0.0);
      }
      node.setNodeValues(Node.STATE_VARIABLE, stateVariable);

      // PRE STATE VARIABLE:
      DoublePointValues preStateVariable = new DoublePointValues();
      for (int k = 0; k < newDofLabels.getSize(); k++) {
        preStateVariable.addDoublePointValue(k, 0.0);
      }
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preStateVariable);

      // Adding the terms related to the new poly:

      int numberOfParameters = poly.getNumberOfParameters();

      // Adding DOFS:
      for (int j = 0; j < 2 * numberOfParameters; j++) {
        ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
      }

      // Including restraints (all false):
      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
        }
      }

      // STATE VARIABLE:
      for (int j = 0; j < 2 * numberOfParameters; j++) {
        ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
      }

      // PRE STATE VARIABLE:
      for (int j = 0; j < 2 * numberOfParameters; j++) {
        ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
      }

    }

    // No previous poly:
    else {

      // 2 for Poly 1:
      int numberOfParameters = poly.getNumberOfParameters();

      for (int j = 0; j < 2 * numberOfParameters; j++) {
        ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
      }

      // Including restraints (all false):
      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);

        }
      }

      // STATE VARIABLE:
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // PRE STATE VARIABLE:
      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }

  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param nodesList
   */
  public void enrichWithPolynomialsInTheIteration(Node node, int order) {
    System.out.println("Node " + node.getLabel() + ", order: " + order);
    this.selectedNodes = this.selectedNodes + 1;

    PolynomialEnrichment poly1 = this.getPoly1();
    PolynomialEnrichment poly2 = this.getPoly2();
    PolynomialEnrichment poly3 = this.getPoly3();

    // The enrcihment to be used:
    PolynomialEnrichment poly = new PolynomialEnrichment();

    if (order == 1) {
      // Enrich with poly1:
      poly = poly1;

    } else if (order == 2) {
      // Enrich with poly2:
      poly = poly2;

    } else if (order == 3) {

      // Enrich with poly3:
      poly = poly3;
    }

    // Setting the polynomial order:

    node.setPolyOrderCurrentIteration(order);

    boolean erasePreviousPoly = false;
    PolynomialEnrichment previousPoly = new PolynomialEnrichment();

    ArrayList<EnrichmentType> newEnrichmentList = new ArrayList<EnrichmentType>();
    if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

      // Adding the previous enrichment:
      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);
      ArrayList<EnrichmentType> correctedPreviousEnrichmentType = new ArrayList<EnrichmentType>();

      if (previousEnrichmentType != null) {
        for (EnrichmentType previousEnrichment : previousEnrichmentType) {

          if (previousEnrichment.getClass().getSimpleName().equals(PolynomialEnrichment.class.getSimpleName())) {
            erasePreviousPoly = true;
            previousPoly = (PolynomialEnrichment) previousEnrichment;

          } else {
            correctedPreviousEnrichmentType.add(previousEnrichment);
          }

        }
        newEnrichmentList = correctedPreviousEnrichmentType;
      }
    }

    // Adding the polynomial enrichment Poly1:
    newEnrichmentList.add(poly);
    node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentList);

    if (erasePreviousPoly) {

      // DOF LABELS:
      int oldNumberOfDofs = node.getNumberOfDegreesOfFreedom();

      StringPointValues newDofLabels = new StringPointValues();

      int previousNumberOfParam = previousPoly.getNumberOfParameters();

      // Considerando que o poly adaptativo foi adicionado por �ltimo: retiro
      // os �ltimos. Pode acontecer de um n� ter sido enriquecido por �ltimo
      // com fun��o de trinca (processo p partindo de poly em todos os n�s,
      // por exemplo). Neste caso, os dof labels podem ficar com nomes
      // trocados. Mas o tamanho permanece certo.
      for (int k = 0; k < (oldNumberOfDofs - 2 * previousNumberOfParam); k++) {
        newDofLabels.addPointValue(node.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
      }

      node.setNodeValues(Node.DOF_LABELS, newDofLabels);

      // RESTRAINTS:

      BooleanPointValues newRestraints = new BooleanPointValues();

      for (int k = 0; k < oldNumberOfDofs - 2 * previousNumberOfParam; k++) {
        newRestraints.addPointValue(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
      }
      node.setNodeValues(Node.RESTRAINTS, newRestraints);

      // STATE VARIABLE:
      // Deixando state variables do mesmo tamanho de newDofs
      DoublePointValues stateVariable = new DoublePointValues();
      for (int k = 0; k < newDofLabels.getSize(); k++) {
        stateVariable.addDoublePointValue(k, 0.0);
      }
      node.setNodeValues(Node.STATE_VARIABLE, stateVariable);

      // PRE STATE VARIABLE:
      DoublePointValues preStateVariable = new DoublePointValues();
      for (int k = 0; k < newDofLabels.getSize(); k++) {
        preStateVariable.addDoublePointValue(k, 0.0);
      }
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preStateVariable);

      // Adding the terms related to the new poly:

      int numberOfParameters = poly.getNumberOfParameters();

      // Adding DOFS:
      for (int j = 0; j < 2 * numberOfParameters; j++) {
        ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
      }

      // Including restraints (all false):
      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
        }
      }

      // STATE VARIABLE:
      for (int j = 0; j < 2 * numberOfParameters; j++) {
        ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
      }

      // PRE STATE VARIABLE:
      for (int j = 0; j < 2 * numberOfParameters; j++) {
        ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
      }

    }

    // No previous poly:
    else {

      // 2 for Poly 1:
      int numberOfParameters = poly.getNumberOfParameters();

      for (int j = 0; j < 2 * numberOfParameters; j++) {
        ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
      }

      // Including restraints (all false):
      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);

        }
      }

      // STATE VARIABLE:
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // PRE STATE VARIABLE:
      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }

  }

  /**
   * This method adds crack enrichment functions to the nodes list.
   * 
   * @author Gabriela Fonseca
   */
  /**
   * This method adds crack enrichment functions to the nodes list.
   * 
   * @author Gabriela Fonseca
   */
  public void enrichWithCrackFunctions(ArrayList<Node> nodesList) {

    this.selectedNodesList.add(nodesList.size());

    System.out.println("\n......................Enriching new nodes with crack functions! ");
    System.out.println("Number of nodes = " + nodesList.size());

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // Creating the crack enrichments:

    NewLefmCrackGrowthByGfem crack = ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().get(0);

    // Used in "enrichWithBranchFunctions()" - ZZBDErrorEstimator:
    crack.getEnrichedNodesByCrackEnrLastPoint().addAll(nodesList);

    CrackEnrichmentMode1 enrichmentCrack1LastPoint = crack.getEnrichmentCrack1LastPoint();
    CrackEnrichmentMode2 enrichmentCrack2LastPoint = crack.getEnrichmentCrack2LastPoint();

    StableEnrichmentType enrichmentCrack1LastPointStable = crack.getStableEnrichmentCrack1LastPoint();
    StableEnrichmentType enrichmentCrack2LastPointStable = crack.getStableEnrichmentCrack2LastPoint();

    ArrayList<String> dofLabels = localModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();

    for (Node node : nodesList) {
      System.out.println(node.getLabel());

      // Changing the integration order:
      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getLocalNodeCloud(node);
      int[] integrationOrder = { 10, 10, 0 };
      for (Element e : cloud) {
        ((ParametricElement) e).setIntegrationOrder(integrationOrder);
      }

      // Assigns Crack Enrichment Mode I

      ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichment.isEmpty()) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }

        if (this.isStableCrackEnrichmentsStrategy()) {
          newEnrichment.add(enrichmentCrack1LastPointStable);

        } else {
          newEnrichment.add(enrichmentCrack1LastPoint);
        }

        node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        if (this.isStableCrackEnrichmentsStrategy()) {
          enrich.add(enrichmentCrack1LastPointStable);

        } else {
          enrich.add(enrichmentCrack1LastPoint);
        }

        node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue(crack.getLabel() + "-crackEnrModeILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(crack.getLabel() + "-crackEnrModeILastP-" + dofLabels.get(j));
        }
        node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

        }
        for (int j = 0; j < localModel.getLoadingList().size(); j++) {
          if (localModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
            for (int k = 0; k < dofLabels.size(); k++) {
              localModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
            }
          }
        }
      }

      // ******** Assigns Crack Enrichment Mode II

      ArrayList<EnrichmentType> previousEnrichment2 = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichment2.isEmpty()) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        for (EnrichmentType enrichmentType : previousEnrichment2) {
          newEnrichment.add(enrichmentType);

        }
        if (this.isStableCrackEnrichmentsStrategy()) {
          newEnrichment.add(enrichmentCrack2LastPointStable);

        } else {
          newEnrichment.add(enrichmentCrack2LastPoint);
        }

        node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

        if (this.isStableCrackEnrichmentsStrategy()) {
          enrich.add(enrichmentCrack2LastPointStable);

        } else {
          enrich.add(enrichmentCrack2LastPoint);
        }
        node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue(crack.getLabel() + "-crackEnrModeIILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(crack.getLabel() + "-crackEnrModeIILastP-" + dofLabels.get(j));
        }
        node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

        }
        for (int j = 0; j < localModel.getLoadingList().size(); j++) {
          if (localModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
            for (int k = 0; k < dofLabels.size(); k++) {
              localModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
            }
          }
        }
      }

    }
  }

  public void enrichWithCrackFunctions(Node node) {

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // Creating the crack enrichments:

    NewLefmCrackGrowthByGfem crack = ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().get(0);

    // Used in "enrichWithBranchFunctions()" - ZZBDErrorEstimator:
    crack.getEnrichedNodesByCrackEnrLastPoint().add(node);

    CrackEnrichmentMode1 enrichmentCrack1LastPoint = crack.getEnrichmentCrack1LastPoint();
    CrackEnrichmentMode2 enrichmentCrack2LastPoint = crack.getEnrichmentCrack2LastPoint();

    StableEnrichmentType enrichmentCrack1LastPointStable = crack.getStableEnrichmentCrack1LastPoint();
    StableEnrichmentType enrichmentCrack2LastPointStable = crack.getStableEnrichmentCrack2LastPoint();

    ArrayList<String> dofLabels = localModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();

    // Changing the integration order:
    ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getLocalNodeCloud(node);
    int[] integrationOrder = { 10, 10, 0 };
    for (Element e : cloud) {
      ((ParametricElement) e).setIntegrationOrder(integrationOrder);
    }

    // Assigns Crack Enrichment Mode I

    ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

    if (!previousEnrichment.isEmpty()) {

      ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

      for (EnrichmentType enrichmentType : previousEnrichment) {
        newEnrichment.add(enrichmentType);

      }

      if (this.isStableCrackEnrichmentsStrategy()) {
        newEnrichment.add(enrichmentCrack1LastPointStable);

      } else {
        newEnrichment.add(enrichmentCrack1LastPoint);
      }

      node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

    } else {
      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
      if (this.isStableCrackEnrichmentsStrategy()) {
        enrich.add(enrichmentCrack1LastPointStable);

      } else {
        enrich.add(enrichmentCrack1LastPoint);
      }

      node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
    }

    if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue(crack.getLabel() + "-crackEnrModeILastP-" + dofLabels.get(j));
      }
    } else {
      StringPointValues spvDofLabels = new StringPointValues();
      for (int j = 0; j < dofLabels.size(); j++) {
        spvDofLabels.addPointValue(dofLabels.get(j));
      }
      for (int j = 0; j < dofLabels.size(); j++) {
        spvDofLabels.addPointValue(crack.getLabel() + "-crackEnrModeILastP-" + dofLabels.get(j));
      }
      node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
    }

    if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
      }
    }

    if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

      }
      for (int j = 0; j < localModel.getLoadingList().size(); j++) {
        if (localModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
          for (int k = 0; k < dofLabels.size(); k++) {
            localModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
          }
        }
      }
    }

    // ******** Assigns Crack Enrichment Mode II

    ArrayList<EnrichmentType> previousEnrichment2 = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

    if (!previousEnrichment2.isEmpty()) {

      ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

      for (EnrichmentType enrichmentType : previousEnrichment2) {
        newEnrichment.add(enrichmentType);

      }
      if (this.isStableCrackEnrichmentsStrategy()) {
        newEnrichment.add(enrichmentCrack2LastPointStable);

      } else {
        newEnrichment.add(enrichmentCrack2LastPoint);
      }

      node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

    } else {
      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

      if (this.isStableCrackEnrichmentsStrategy()) {
        enrich.add(enrichmentCrack2LastPointStable);

      } else {
        enrich.add(enrichmentCrack2LastPoint);
      }
      node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
    }

    if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue(crack.getLabel() + "-crackEnrModeIILastP-" + dofLabels.get(j));
      }
    } else {
      StringPointValues spvDofLabels = new StringPointValues();
      for (int j = 0; j < dofLabels.size(); j++) {
        spvDofLabels.addPointValue(dofLabels.get(j));
      }
      for (int j = 0; j < dofLabels.size(); j++) {
        spvDofLabels.addPointValue(crack.getLabel() + "-crackEnrModeIILastP-" + dofLabels.get(j));
      }
      node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
    }

    if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
      }
    }

    if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

      }
      for (int j = 0; j < localModel.getLoadingList().size(); j++) {
        if (localModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
          for (int k = 0; k < dofLabels.size(); k++) {
            localModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
          }
        }
      }
    }

  }

  public ArrayList<Node> selectLargerErrorVertices() {

    // The maximum cloud error:
    double maxCloudError = this.zz_LocalProblem.getMaxCloudEstError();
    System.out.println("Max error = " + maxCloudError);

    // The enrichment controller parameter:
    double v = this.getEnrichmentController();

    // The selection criterion:
    double indicatorTol = v * maxCloudError;

    // The list of nodes to be enriched:
    ArrayList<Node> largerErrorVertices = new ArrayList<Node>();

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    System.out.println("\n Selecting nodes: indicator tolerance = " + indicatorTol);
    for (Node node : localModel.getNodesList()) {
      // The cloud error:
      double cloudError = node.getCloudError();

      // Checking the indicator tolerance:

      if (cloudError > indicatorTol) {
        largerErrorVertices.add(node);
        // System.out.println(node.getLabel());
      }
    }

    return largerErrorVertices;
  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param largerErrorVertices
   */
  public void selectingCloudNodesMinimumOrder(ArrayList<Node> largerErrorVertices) {

    for (Node largerErrorVertex : largerErrorVertices) {
      // Getting the cloud:
      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getLocalNodeCloud(largerErrorVertex);

      // Getting all nodes of the cloud:
      ArrayList<Node> cloudNodes = new ArrayList<Node>();
      for (Element cloudElement : cloud) {
        for (ElementNode elmN : cloudElement.getIncidence()) {
          Node cloudElementNode = elmN.getNode();
          if (!cloudNodes.contains(cloudElementNode)) {
            cloudNodes.add(cloudElementNode);
          }
        }
      }

      // Getting the minimum order of the cloud:
      int minOrder = this.getMinimumPolyOrder(cloud);

      // A ordem m�nima j� est� calculada. Vou enriquecer apenas os n�s que
      // possuem
      // essa ordem:

      for (Node node : cloudNodes) {
        int previousOrder = node.getPolynomialOrder();

        if (previousOrder == minOrder) {

          // Checar se o n� n�o foi enriquecido nessa mesma itera��o,
          // considerando outra nuvem
          if (minOrder < this.getMaxPolyOrder() && !node.isEnrichedCurrentIteration()) {

            this.enrichWithPolynomialsInTheIteration(node, (previousOrder + 1));
            node.setEnrichedCurrentIteration(true);
          }
        }
      }

    }

  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param largerErrorVertices
   */
  public void selectingCloudNodesMaximumOrder(ArrayList<Node> largerErrorVertices) {

    for (Node largerErrorVertex : largerErrorVertices) {
      boolean stop;

      if (largerErrorVertex.getLabel().equals("177")) {
        stop = true;
      }
      // Getting the cloud:

      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getLocalNodeCloud(largerErrorVertex);

      // Getting all nodes of the cloud:
      ArrayList<Node> cloudNodes = new ArrayList<Node>();
      for (Element cloudElement : cloud) {
        for (ElementNode elmN : cloudElement.getIncidence()) {
          Node cloudElementNode = elmN.getNode();
          if (!cloudNodes.contains(cloudElementNode)) {
            cloudNodes.add(cloudElementNode);
          }
        }
      }

      // Getting the maximum order of the cloud:
      int maxOrder = this.getMaximumPolyOrder(cloud);

      for (Node node : cloudNodes) {

        if (!node.isEnrichedCurrentIteration()) {
          int previousOrder = node.getPolynomialOrder();

          // ---------------1 Ordem menor que a m�xima: precisamos chegar em
          // maxOrder + 1:
          if (previousOrder < maxOrder) {

            if (maxOrder == 1) {

              // Ordem m�xima = 1: n� tem ordem 0. Recebe p1 e p2:
              this.enrichWithPolynomials(node, 1);
              this.enrichWithPolynomials(node, 2);
              node.setEnrichedCurrentIteration(true);

            } else if (maxOrder == 2) {

              // Ordem m�xima = 2: n� tem ordem 0 ou ordem 1. Recebe p1, p2 e p3
              // ou p2 e p3

              if (previousOrder == 0) {

                this.enrichWithPolynomials(node, 1);
                this.enrichWithPolynomials(node, 2);
                this.enrichWithPolynomials(node, 3);
                node.setEnrichedCurrentIteration(true);

              } else if (previousOrder == 1) {

                this.enrichWithPolynomials(node, 2);
                this.enrichWithPolynomials(node, 3);
                node.setEnrichedCurrentIteration(true);

              }
            }

            else if (maxOrder == 3) {

              // Ordem m�xima = 3: n� tem ordem 0, 1 ou 2. Recebe p1, p2 e p3
              // ou p2 e p3 ou p3.

              if (previousOrder == 0) {

                this.enrichWithPolynomials(node, 1);
                this.enrichWithPolynomials(node, 2);
                this.enrichWithPolynomials(node, 3);
                node.setEnrichedCurrentIteration(true);

              } else if (previousOrder == 1) {

                this.enrichWithPolynomials(node, 2);
                this.enrichWithPolynomials(node, 3);
                node.setEnrichedCurrentIteration(true);
              }

              else if (previousOrder == 2) {

                this.enrichWithPolynomials(node, 3);
                node.setEnrichedCurrentIteration(true);
              }
            }

          }

          // --------------- 2 // Ordem = m�xima na nuvem:
          else if (previousOrder == maxOrder) {
            // Aumentar 1 grau, desde que seja menor que 3:
            if (maxOrder < 3) {
              this.enrichWithPolynomials(node, (maxOrder + 1));
              node.setEnrichedCurrentIteration(true);
            }

          }
        }
      }

    }

  }

  public void initEnrichedNodesList() {

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<Node> nodesList = localModel.getNodesList();

    int numberOfNodes = nodesList.size();
    // Criando as listas:
    this.setCurrentNodesPolyOrder(new ArrayList<Integer>(numberOfNodes));
    this.setCurrentNodesCrackFunctions(new ArrayList<Boolean>(numberOfNodes));

    // Inicializando as listas:
    for (int i = 0; i < numberOfNodes; i++) {
      this.getCurrentNodesPolyOrder().add(0);
      this.getCurrentNodesCrackFunctions().add(false);
    }
  }

  public void saveNodesToBeEnriched_Crack(ArrayList<Node> nodesToBeEnriched) {
    System.out.println("Saving the adaptive enrichments...");

    for (int a = 0; a < nodesToBeEnriched.size(); a++) {
      Node node = nodesToBeEnriched.get(a);

      String label = node.getLabel();
      int position = Integer.parseInt(label);
      position = position - 1;

      this.getCurrentNodesCrackFunctions().set(position, true);

    }

  }

  public void saveCloudNodesToBeEnrichedMinimumOrder(ArrayList<Node> largerErrorVertices) {
    System.out.println("Saving the adaptive enrichments...");

    for (Node largerErrorVertex : largerErrorVertices) {
      // Getting the cloud:
      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getLocalNodeCloud(largerErrorVertex);

      // Getting all nodes of the cloud:
      ArrayList<Node> cloudNodes = new ArrayList<Node>();
      for (Element cloudElement : cloud) {
        for (ElementNode elmN : cloudElement.getIncidence()) {
          Node cloudElementNode = elmN.getNode();
          if (!cloudNodes.contains(cloudElementNode)) {
            cloudNodes.add(cloudElementNode);
          }
        }
      }

      // Getting the minimum order of the cloud:
      int minOrder = this.getMinimumPolyOrder(cloud);

      // A ordem m�nima j� est� calculada. Vou enriquecer apenas os n�s que
      // possuem
      // essa ordem:

      for (Node node : cloudNodes) {
        int previousOrder = node.getPolynomialOrder();

        if (previousOrder == minOrder) {

          // Checar se o n� n�o foi enriquecido nessa mesma itera��o,
          // considerando outra nuvem
          if (minOrder < this.getMaxPolyOrder() && !node.isEnrichedCurrentIteration()) {

            // this.enrichWithPolynomials(node, (previousOrder + 1));
            this.saveNodesToBeEnriched_Poly(node, (previousOrder + 1));
            this.selectedNodes = this.selectedNodes + 1;
            node.setEnrichedCurrentIteration(true);
          }
        }
      }

    }

  }

  public void saveNodesToBeEnriched_Poly(Node node, int order) {

    String label = node.getLabel();
    int position = Integer.parseInt(label);
    position = position - 1;

    this.getCurrentNodesPolyOrder().set(position, order);
    System.out.println("Node " + node.getLabel() + ", order = " + order);

  }

  public void saveAlreadyEnrichedNodes_CrakPoly() {
    System.out.println("Saving the adaptive enrichments...");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<Node> nodesList = localModel.getNodesList();

    int numberOfNodes = nodesList.size();
    this.initEnrichedNodesList();

    for (int a = 0; a < numberOfNodes; a++) {
      Node node = nodesList.get(a);
      int order = 0;
      boolean crack = false;

      ArrayList<EnrichmentType> enrichList = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

      if (!enrichList.isEmpty()) {

        for (EnrichmentType enr : enrichList) {
          if (enr instanceof PolynomialEnrichment) {
            int numberOfParam = ((PolynomialEnrichment) enr).getNumberOfParameters();

            if (numberOfParam == 3) {
              order = 1;
            } else if (numberOfParam == 5) {
              order = 2;
            } else if (numberOfParam == 10) {
              order = 3;
            }
            this.getCurrentNodesPolyOrder().set(a, order);
            // System.out.println("Node " + node.getLabel() + "order = " +
            // order);

          } else if (enr instanceof CrackEnrichmentMode1) {
            crack = true;
            this.getCurrentNodesCrackFunctions().set(a, crack);
            // System.out.println("Node " + node.getLabel() + "crack");
          }
        }
      }
    }

  }

  public void addAdaptiveEnrichmentsFromPreviousCycle() {
    System.out.println("\nEnriching nodes from the previous cycle...");

    ArrayList<Node> currentNodesList = this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList();

    // Sempre enriquecer com poly e f. de trinca:
    if (this.isAdaptiveLocalDomain()) {

      ArrayList<Boolean> previousCrackFunctions = this.getCurrentNodesCrackFunctions();

      for (int i = 0; i < previousCrackFunctions.size(); i++) {

        boolean previousCrack = previousCrackFunctions.get(i);

        if (previousCrack) {
          boolean isEnriched = this.checkCrackFunctionsEnrichment(currentNodesList.get(i));

          if (!isEnriched) {
            this.enrichWithCrackFunctions(currentNodesList.get(i));
            System.out.println("Node " + currentNodesList.get(i).getLabel() + ", : crack");

          }

        }

      }

      ArrayList<Integer> previousPolyOrders = this.getCurrentNodesPolyOrder();

      for (int i = 0; i < previousPolyOrders.size(); i++) {

        int previousOrder = previousPolyOrders.get(i);

        if (previousOrder != 0) {
          this.enrichWithPolynomials(currentNodesList.get(i), previousOrder);
        }

      }
    }

    else {
      // Enriquecer com f. de trinca apenas no primeiro ciclo
      if (this.cycleNumber == 1) {

        ArrayList<Boolean> previousCrackFunctions = this.getCurrentNodesCrackFunctions();

        for (int i = 0; i < previousCrackFunctions.size(); i++) {

          boolean previousCrack = previousCrackFunctions.get(i);

          if (previousCrack) {
            // n�o preciso checar as f. de trinca:
            this.enrichWithCrackFunctions(currentNodesList.get(i));
            System.out.println("Node " + currentNodesList.get(i).getLabel() + ", : crack");

          }

        }
      }

      else {
        ArrayList<Integer> previousPolyOrders = this.getCurrentNodesPolyOrder();

        for (int i = 0; i < previousPolyOrders.size(); i++) {

          int previousOrder = previousPolyOrders.get(i);

          if (previousOrder != 0) {
            this.enrichWithPolynomials(currentNodesList.get(i), previousOrder);
            System.out.println("Node " + currentNodesList.get(i).getLabel() + ", order = " + previousOrder);
          }

        }
      }

    }
  }

  /**
   * This method checks if the nodes in the list have p < p_max = 3. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> checkPolyOrder(ArrayList<Node> nodesList) {

    ArrayList<Node> newNodesList = new ArrayList<Node>();
    System.out.println("\nChecking poly order...");

    for (Node node : nodesList) {

      int order = node.getPolynomialOrder();
      // System.out.println("Node " + node.getLabel() + " : = " + order);
      if (order < this.getMaxPolyOrder()) {
        newNodesList.add(node);
      }
    }

    return newNodesList;
  }

  /**
   * This method checks if the nodes in the list are already enriched with crack
   * functions.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> checkCrackFunctionsEnrichment(ArrayList<Node> nodesList) {

    System.out.println("\nChecking previous crack functions. Enriching nodes:");

    ArrayList<Node> newNodesList = new ArrayList<Node>();

    for (Node node : nodesList) {
      int cont = 0;

      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichmentType.isEmpty()) {

        for (EnrichmentType enrich : previousEnrichmentType) {

          if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2) {
            cont++;
          } else if (enrich instanceof StableEnrichmentType) {

            if (((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode1 || ((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode2) {
              cont++;
            }
          }
        }
      }

      if (cont == 0) {
        newNodesList.add(node);
        System.out.println("Node " + node.getLabel());
      }
    }

    return newNodesList;
  }

  /**
   * This method checks if the nodes in the list are already enriched with crack
   * functions.
   * 
   * @author Gabriela Fonseca
   */
  public boolean checkCrackFunctionsEnrichment(Node node) {
    boolean isEnriched = false;

    int cont = 0;

    ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

    if (!previousEnrichmentType.isEmpty()) {

      for (EnrichmentType enrich : previousEnrichmentType) {

        if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2) {
          cont++;
        } else if (enrich instanceof StableEnrichmentType) {

          if (((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode1 || ((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode2) {
            cont++;
          }
        }
      }
    }

    if (cont != 0) {
      isEnriched = true;
    }

    return isEnriched;
  }

  /**
   * This method checks whether global error tolerance has been achieved. Used
   * in the local problem adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public boolean checkGlobalError() {
    System.out.println("\n ------ Checking the global error ---------- ");

    boolean stop = false;

    double globalError = this.zz_LocalProblem.getGlobalEstError();
    System.out.println("Global error = " + globalError);

    double solutionNorm = 0.0;
    try {
      solutionNorm = this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
    } catch (Exception e1) {
      e1.printStackTrace();
    }
    System.out.println("Solution norm = " + solutionNorm);

    // The global error tolerance:
    double globalTol = this.getGlobalErrorTolerance();

    // Checking the tolerance:

    double checkGlobalError = globalError / (globalTol * solutionNorm);
    System.out.println("Ratio = " + checkGlobalError + "\n");

    if (checkGlobalError < 1.0) {
      stop = true;
      System.out.println("\n ***** STOP: GLOBAL ERROR TOLERANCE ACHIEVED! ******");
    }

    return stop;
  }

  /**
   * This method adds one layer of nodes to the nodesList.
   * 
   * @param nodesList
   * @return
   */
  public ArrayList<Node> addAditionalLayer(ArrayList<Node> nodesList) {
    System.out.println("\nAdding one layer: L=1.....");

    ArrayList<Node> newNodesList = new ArrayList<Node>();

    // Adding the previous nodes:
    newNodesList.addAll(nodesList);

    for (Node node : nodesList) {

      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getLocalNodeCloud(node);

      for (Element e : cloud) {
        for (ElementNode cloudElmNode : e.getIncidence()) {

          Node cloudNode = cloudElmNode.getNode();

          // Adding the cloud nodes:
          if (!newNodesList.contains(cloudNode)) {
            newNodesList.add(cloudNode);
            // System.out.println(cloudNode.getLabel());
          }
        }
      }
    }

    return newNodesList;

  }

  // /**
  // * This method runs the 3 stages of a Global-Local analysis with LEFM crack
  // * propagation - considering a fixed local problem.
  // *
  // * @author Gabriela Fonseca
  // */
  // public void execute2() {
  //
  // long startTime = System.currentTimeMillis();
  //
  // // Loop over the steps of crack propagation.
  //
  // for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps();
  // stepNumber++) {
  // long parcialStartTime = System.currentTimeMillis();
  //
  // this.stepNumber = stepNumber;
  // this.cycleNumber = 0;
  //
  // System.out.println("\n---------------------------------------------");
  // System.out.println("---- Crack Propagation Step Number " + (stepNumber + 1)
  // + " ----");
  // System.out.println("---------------------------------------------");
  //
  // // The initial global problem is solved only in the first step of crack
  // // propagation.
  // if (stepNumber == 0) {
  //
  // this.solveGlobalProblem();
  // sendMessage();
  // }
  //
  // // Solves the Global-Local Cycles (until kI convergence):
  // this.solveGlobalLocalCycles2();
  //
  // // Prepares the solution for the next propagation step:
  // this.afterLastCycle2();
  //
  // long parcialEndTime = System.currentTimeMillis();
  // System.out.println("\n Time of Step " + (this.stepNumber + 1) + " (s) = " +
  // (parcialEndTime - parcialStartTime) / 1000);
  //
  // }
  // long endTime = System.currentTimeMillis();
  //
  // System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);
  //
  // }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI
   * - considering a fixed local problem.
   * 
   * @author Gabriela Fonseca
   */
  // public void solveGlobalLocalCycles2() {
  //
  // // THE FIRST CYCLE
  //
  // System.out.println("\n ---------------------- Global-Local Cycle Number 1"
  // + " ---------------------- ");
  //
  // if (this.stepNumber > 0) {
  //
  // ((GlobalSetuperGfem) globalSetuper).setStep2();
  // ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
  // ((LocalSetuperGfem) localSetuper).removeDegenerations();
  //
  // }
  //
  // // Builds the local model only once:
  //
  // if (this.stepNumber == 0) {
  // localSetuper.buildLocalProblem();
  // this.setUpLocalProblem();
  // ((LocalSetuperGfem) localSetuper).addInitialNotch();
  // }
  //
  // // SOLVES THE LOCAL PROBLEM
  // this.solveLocalProblem();
  // sendMessage();
  //
  // // Calculates the Stress Intensity Factors for the FIRST Global-Local
  // Cycle:
  // ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
  // this.allkI.add(sifsFirstCycle.get(0));
  // this.allkII.add(sifsFirstCycle.get(1));
  // System.out.println("kI (Cycle Number 1) = " + sifsFirstCycle.get(0) + "\n"
  // + "kII (Cycle Number 1) = " + sifsFirstCycle.get(1));
  //
  // // SOLVES THE ENRICHED GLOBAL PROBLEM
  // this.solveEnrichedGlobalProblem();
  // sendMessage();
  //
  // // Updates the cycle number:
  // this.cycleNumber = this.cycleNumber + 1;
  //
  // // The tolerance for kI convergence (to be updated after solving the
  // cycles)
  // double tolerance = 0.0;
  //
  // // Solves extra Global-Local Cycles until the convergence of kI:
  //
  // do {
  //
  // System.out.println("\n ---------------------- Global-Local Cycle Number " +
  // (cycleNumber + 1) + " ---------------------- ");
  //
  // // Erases the additional degrees of freedom due to crack propagation or
  // // global-local
  // // cycles.
  // if (cycleNumber > 0 || stepNumber > 0) {
  //
  // ((GlobalSetuperGfem) globalSetuper).setStep2();
  // ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
  // ((LocalSetuperGfem) localSetuper).removeDegenerations();
  //
  // }
  //
  // // SOLVES THE LOCAL PROBLEM
  // this.solveLocalProblem();
  // sendMessage();
  //
  // // Calculates the Stress Intensity Factors for the current Global-Local
  // // Cycle
  // ArrayList<Double> sifs = this.getStressIntensityFactors();
  // this.allkI.add(sifs.get(0));
  // this.allkII.add(sifs.get(1));
  //
  // // SOLVES THE ENRICHED GLOBAL PROBLEM
  // this.solveEnrichedGlobalProblem();
  // sendMessage();
  //
  // // Updates the last values of kI (for convergence analysis):
  // double kICurrentCycle = this.allkI.get(this.allkI.size() - 1);
  // double kIPreviousCycle = this.allkI.get(this.allkI.size() - 2);
  // tolerance = (kICurrentCycle - kIPreviousCycle) / kICurrentCycle;
  //
  // // Prints the current values of kI and kII
  // System.out.println("kI (Cycle Number " + (this.cycleNumber + 1) + ") = " +
  // kICurrentCycle);
  // System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " +
  // this.allkII.get(this.allkI.size() - 1));
  //
  // // Updates the cycle number:
  // this.cycleNumber = this.cycleNumber + 1;
  //
  // } while (Math.abs(tolerance) > 0.01);
  //
  // }

  // /**
  // * This method prepares the solution for the next propagation step -
  // * considering a fixed local problem.
  // *
  // * @author Gabriela Fonseca
  // */
  // public void afterLastCycle2() {
  // GFemModel localModel = (GFemModel)
  // this.getGlobalLocalDataManager().getLocalModelsList().get(0);
  //
  // NewLefmCrackGrowthByGfem crack =
  // localModel.getDiscontinuitiesNewLefmCrack().get(0);
  //
  // crack.update();
  // }

  // public void enrichWithBranchFunctions() {
  //
  // Model globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
  //
  // // Parmetros da trinca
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

  /**
   * This method runs the 3 stages of a Global-Local AUTOMATED analysis with
   * LEFM crack propagation.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void executeAutomatedLEFM() {

    this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
    this.listOfLastPoints.add(this.getInitialSecondPoint());

    this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
    this.listOfFirstPoints.add(this.getInitialFirstPoint());

    long startTime = System.currentTimeMillis();

    // // Solution considering a fixed local problem:
    // if (!this.isAdaptiveLocalModel()) {
    // this.execute2();
    //
    // // Solution considering an adaptive local problem:
    // } else {

    // Defines the initial crack tip(s) used to build the first local problem:

    // LOOP OVER CRACK PROPAGATION STEPS

    for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {

      this.allkI.clear();
      this.allkII.clear();

      long parcialStartTime = System.currentTimeMillis();

      this.stepNumber = stepNumber;
      this.cycleNumber = 0;

      System.out.println("\n---------------------------------------------");
      System.out.println("---- Crack Propagation Step Number " + (stepNumber + 1) + " ----");
      System.out.println("---------------------------------------------");

      // The initial global problem is solved only in the first step of crack
      // propagation.
      if (stepNumber == 0) {

        this.solveGlobalProblem();
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

      }

      // Solves the Global-Local Cycles (until kI convergence):
      this.solveGlobalLocalCycles();

      // Prepares the solution for the next propagation step:
      this.afterLastCycle();

      long parcialEndTime = System.currentTimeMillis();
      System.out.println("\n Time of Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);

    }
    System.out.println("\nKI:");
    for (int i = 0; i < this.allkI.size(); i++) {
      System.out.println(this.allkI.get(i));
    }

    System.out.println("\nKII:");
    for (int i = 0; i < this.allkII.size(); i++) {
      System.out.println(this.allkII.get(i));
    }

    long endTime = System.currentTimeMillis();

    System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);
    // }
  }

  /**
   * This method executes the tests of the boundary conditions in the local
   * problem, considering 5 different sizes of the local domain. The enriched
   * global problem is not solved.
   * 
   * @author Gabriela Fonseca
   */

  /**
   * This method calculates the exact error in fixed regions of the local
   * problem. Works only for the asymptotic problem.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateFixedRegionError() {

    System.out.println("\n   Fixed region in the LOCAL problem:");
    ((GlobalSetuperGfem) globalSetuper).setLocalElementsStage3();

    // Finding the local elements belonging to the cracked zone: only in the 3
    // edges
    ArrayList<Element> crackZoneGlobal = ((LocalSetuperGfem) this.localSetuper).getCrackedElements();
    ArrayList<Element> crackZoneLocal = new ArrayList<Element>();

    for (Element globalElement : crackZoneGlobal) {
      ArrayList<Element> localElements = (ArrayList<Element>) globalElement.getElementValues(GFemElement.LOCAL_ELEMENTS);
      for (Element localElement : localElements) {
        crackZoneLocal.add(localElement);
      }
    }

    // Calculating the exact error in the local elements:

    // Relative error:
    double relativeExact_CrackZone = this.zz_LocalProblem.getExactRelativeError(crackZoneLocal);

    this.exactRelativeErrorsCrackRegionLocalProblem.add(relativeExact_CrackZone);
    System.out.println("Relative (exact) error in the cracked elements = " + relativeExact_CrackZone);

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
          listOfFirstAngles.get(i), listOfLastAngles.get(i), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), 1, this.getCrackIncrement(), this.isSubdivisionIntegration(),
          this.isGeometricalEnrichment(), this.getEnrichmentRadius(), this.isOnlyODenrichments(), this.isLins2019(), this.isGfemAnalysis(), this.getLinsMinimal3Edges(), this.getLinsMinimal1Edge(),
          this.isStableCrackEnrichmentsStrategy());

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

  public void setInitialPolyOrder() {
    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    for (Node n : localModel.getNodesList()) {
      int order = 0;
      if (n.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        // Adding the previous enrichment:
        ArrayList<EnrichmentType> initialEnrichmentType = (ArrayList<EnrichmentType>) n.getNodeValues().get(Node.ENRICHMENT_TYPE);

        if (!initialEnrichmentType.isEmpty()) {
          for (EnrichmentType enr : initialEnrichmentType) {
            if (enr instanceof PolynomialEnrichment) {
              // Poly 1 completo:
              if (((PolynomialEnrichment) enr).getNumberOfParameters() == 3) {
                order = 1;

              } else {
                if (((PolynomialEnrichment) enr).getNumberOfParameters() == 5) {
                  order = 2;

                } else {
                  if (((PolynomialEnrichment) enr).getNumberOfParameters() == 10) {
                    order = 3;

                  }
                }

              }

            }
          }
        }

      }

      n.setPolynomialOrder(order);
    }
  }

  /**
   * /** This method stores the results of each iteration of the adaptive
   * procedure in the local model.
   * 
   * @author Gabriela Fonseca
   */
  public void settingIterationResults() {

    if (this.isLins2019()) {
      exactError_Adap.add(this.exactRelativeErrorsLocalProblem.get(this.exactRelativeErrorsLocalProblem.size() - 1));

      estError_Adap.add(this.estimatedRelativeErrorsLocalProblem.get(this.estimatedRelativeErrorsLocalProblem.size() - 1));

      double globalError = this.zz_LocalProblem.getGlobalEstError();
      double solutionNorm = 0.0;
      try {
        solutionNorm = this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
      } catch (Exception e1) {
        e1.printStackTrace();
      }

      double ratio = globalError / (solutionNorm);
      ratios.add(ratio);

      this.vList.add(this.enrichmentController);

      this.effectivityIndexesLocalProblemAdap.add(this.effectivityIndexesLocalProblem.get(this.effectivityIndexesLocalProblem.size() - 1));

    }

    else if (this.isCisalhamento()) {

      estError_Adap.add(this.estimatedRelativeErrorsLocalProblem.get(this.estimatedRelativeErrorsLocalProblem.size() - 1));

      double globalError = this.zz_LocalProblem.getGlobalEstError();
      double solutionNorm = 0.0;
      try {
        solutionNorm = this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
      } catch (Exception e1) {
        e1.printStackTrace();
      }

      double ratio = globalError / (solutionNorm);
      ratios.add(ratio);

      this.vList.add(this.enrichmentController);

    }

    else {

      estError_Adap.add(this.estimatedRelativeErrorsLocalProblem.get(this.estimatedRelativeErrorsLocalProblem.size() - 1));

      double globalError = this.zz_LocalProblem.getGlobalEstError();
      double solutionNorm = 0.0;
      try {
        solutionNorm = this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
      } catch (Exception e1) {
        e1.printStackTrace();
      }

      double ratio = globalError / (solutionNorm);
      ratios.add(ratio);

      this.vList.add(this.enrichmentController);

    }

  }

  /**
   * This method prints the results of all the adaptivity iterations.
   * 
   * @author Gabriela Fonseca
   */
  public void printAdaptivityResults() {
    System.out.println("\n \n LOCAL PROBLEM ADAPTIVITY RESULTS:");

    if (this.isLins2019()) {
      for (int i = 0; i < allkI.size(); i++) {

        double kI = allkI.get(i);
        double kII = allkII.get(i);

        double kIError = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

        double kIIError = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

        double exact = exactError_Adap.get(i);
        double est = estError_Adap.get(i);

        double theta = effectivityIndexesLocalProblemAdap.get(i);

        int ngl = this.localModelDofs.get(i);

        int nodes = this.selectedNodesList.get(i);

        double currentV = this.vList.get(i);

        System.out.println(kI + " " + kIError + " " + kII + " " + kIIError + " " + ngl + " " + exact + " " + est + " " + theta + " " + nodes + " " + currentV);
      }
    } else if (this.isCisalhamento()) {
      for (int i = 0; i < allkI.size(); i++) {

        double kI = allkI.get(i);
        double kII = allkII.get(i);

        double kIError = (34.0 - kI) / 34.0;
        double kIIError = (4.55 - kII) / 4.55;

        double est = estError_Adap.get(i);

        int ngl = this.localModelDofs.get(i);

        int nodes = this.selectedNodesList.get(i);

        double currentV = this.vList.get(i);

        System.out.println(kI + " " + kIError + " " + kII + " " + kIIError + " " + ngl + " " + est + " " + nodes + " " + currentV);
      }
    }

    else {
      for (int i = 0; i < allkI.size(); i++) {

        double kI = allkI.get(i);

        double kIError = (423.9899061 - kI) / 423.9899061;

        double est = estError_Adap.get(i);

        double ratio = ratios.get(i);

        int ngl = this.localModelDofs.get(i);

        int nodes = this.selectedNodesList.get(i);

        double currentV = this.vList.get(i);

        System.out.println(kI + " " + kIError + " " + ngl + " " + est + " " + ratio + " " + nodes + " " + currentV);
      }
    }

  }

  /**
   * This method calculates the minimum polynomial order of the cloud.
   * 
   * @return
   */
  public int getMinimumPolyOrder(ArrayList<Element> cloud) {

    int minOrder = 0;
    int cont = 0;
    for (Element cloudElement : cloud) {

      for (ElementNode elmN : cloudElement.getIncidence()) {
        cont++;
        Node cloudElementNode = elmN.getNode();

        int polyOrder = cloudElementNode.getPolynomialOrder();

        if (cont == 1) {
          minOrder = polyOrder;
        } else {
          if (polyOrder < minOrder) {
            minOrder = polyOrder;
          }
        }

      }
    }

    return minOrder;
  }

  /**
   * This method calculates the minimum polynomial order of the cloud.
   * 
   * @return
   */
  public int getMaximumPolyOrder(ArrayList<Element> cloud) {

    int maxOrder = 0;

    for (Element cloudElement : cloud) {

      int cont = 0;

      for (ElementNode elmN : cloudElement.getIncidence()) {
        cont++;
        Node cloudElementNode = elmN.getNode();

        int polyOrder = cloudElementNode.getPolynomialOrder();

        if (cont == 1) {
          maxOrder = polyOrder;
        } else {
          if (polyOrder > maxOrder) {
            maxOrder = polyOrder;
          }
        }

      }
    }

    return maxOrder;
  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */

  public void printCyclesResults() {
    // Printing informations:

    if (!this.isCoupledAdaptivity()) {

      // if (this.localProblemAdaptivity) {

      for (int k = 0; k < this.cycleNumber; k++) {
        double kI = this.allkI.get(k);
        double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

        double kII = this.allkII.get(k);
        double kIIerror = 0.0;

        double kIGlobal = 0.0;
        double kIerrorGlobal = 0.0;

        double kIIGlobal = 0.0;
        double kIIerrorGlobal = 0.0;

        if (this.isSifsGlobalProblem()) {

          kIGlobal = this.allkIGlobalProblem.get(k);
          kIerrorGlobal = (Math.sqrt(2.0 * Math.PI) - kIGlobal) / Math.sqrt(2.0 * Math.PI);
          kIIGlobal = this.allkIIGlobalProblem.get(k);
        }

        if (this.getMode() == 3) {

          kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          if (this.isSifsGlobalProblem()) {
            kIIerrorGlobal = (Math.sqrt(2.0 * Math.PI) - kIIGlobal) / Math.sqrt(2.0 * Math.PI);
          }
        }

        double relativeExactError = 0.0;

        if (this.isLins2019()) {

          relativeExactError = this.exactRelativeErrorsLocalProblem.get(k);

        }

        int numberOfLocalElem = this.numberfLocalElements.get(k);

        int ngl = this.localModelDofs.get(k);

        double relativeEstimatedError = this.estimatedRelativeErrorsLocalProblem.get(k);
        double thetaLocal = 0.0;

        if (this.isLins2019()) {
          thetaLocal = this.effectivityIndexesLocalProblem.get(k);
        }

        int numberOfEnrNodes = this.numberofEnrichedNodes.get(k);

        double estEnrGl = this.estimatedRelativeErrorsEnrGlobalProblem.get(k);
        double exactEnrGl = 0.0;

        double thetaGlobal = 0.0;
        if (this.isLins2019()) {
          exactEnrGl = this.exactRelativeErrorsEnrGlobalProblem.get(k);
          thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(k);
        }

        double estCrackedElements = this.estimatedErrorCrackedElementsGlobalProblem.get(k);

        if (this.getMode() == 3) {

          if (this.isSifsGlobalProblem()) {
            System.out
                .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + kIIGlobal + " " + kIIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " "
                    + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
          } else {

            System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + ngl + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " "
                + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
          }
        }

        else if (this.getMode() == 1) {

          if (this.isSifsGlobalProblem()) {
            System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeExactError + " " + relativeEstimatedError + " "
                + thetaLocal + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
          }

          else {
            System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + ngl + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " " + estCrackedElements + " "
                + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
          }

        } else {

          if (this.isCisalhamento()) {
            kIerror = (34.0 - kI) / 34.0;
            kIIerror = (4.55 - kII) / 4.55;

            if (this.isSifsGlobalProblem()) {
              kIerrorGlobal = (34.0 - kIGlobal) / 34.0;
              kIIerrorGlobal = (4.55 - kIIGlobal) / 4.55;
            }

            if (this.isSifsGlobalProblem()) {

              System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + kIIGlobal + " " + kIIerrorGlobal + " " + numberOfLocalElem + " " + ngl
                  + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);

            } else {
              System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " "
                  + numberOfEnrNodes);

            }

          }

          else if (this.isCisalhamentoInclinada()) {
            kIerror = (1.508238233 - kI) / 1.508238233;
            kIIerror = (-0.729428828 - kII) / -0.729428828;

            System.out
                .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);

          }

          else {

            // Lins 2015:
            kIerror = (423.9899061 - kI) / 423.9899061;

            if (this.isSifsGlobalProblem()) {
              kIerrorGlobal = (423.9899061 - kIGlobal) / 423.9899061;
            }

            if (this.isSifsGlobalProblem()) {
              System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " "
                  + estEnrGl + " " + numberOfEnrNodes);
            } else {
              System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);
            }

          }
        }

      }

    }

    // COUPLED ADAPTIVITY:
    else {

      for (int k = 0; k < this.cycleNumber; k++) {

        double kI = this.allkI.get(k);
        double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

        double kII = this.allkII.get(k);
        double kIIerror = 0.0;

        double kIGlobal = 0.0;
        double kIerrorGlobal = 0.0;

        double kIIGlobal = 0.0;
        double kIIerrorGlobal = 0.0;

        if (this.isSifsGlobalProblem()) {

          kIGlobal = this.allkIGlobalProblem.get(k);
          kIerrorGlobal = (Math.sqrt(2.0 * Math.PI) - kIGlobal) / Math.sqrt(2.0 * Math.PI);
          kIIGlobal = this.allkIIGlobalProblem.get(k);
        }

        if (this.getMode() == 3) {

          kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          if (this.isSifsGlobalProblem()) {
            kIIerrorGlobal = (Math.sqrt(2.0 * Math.PI) - kIIGlobal) / Math.sqrt(2.0 * Math.PI);
          }
        }

        double relativeExactError = 0.0;

        if (this.isLins2019()) {

          relativeExactError = this.exactRelativeErrorsLocalProblem.get(k);

        }

        int numberOfLocalElem = this.numberfLocalElements.get(k);

        int ngl = this.localModelDofs.get(k);

        double relativeEstimatedError = this.estimatedRelativeErrorsLocalProblem.get(k);
        double thetaLocal = 0.0;
        double thetaLocalAdap = 0.0;
        if (this.isLins2019()) {
          thetaLocal = this.effectivityIndexesLocalProblem.get(k);
          thetaLocalAdap = this.effectivityIndexesAdapLocalProblem.get(k);
        }

        int numberOfEnrNodes = this.numberofEnrichedNodes.get(k);

        double estEnrGl = this.estimatedRelativeErrorsEnrGlobalProblem.get(k);
        double exactEnrGl = 0.0;

        double thetaGlobal = 0.0;
        if (this.isLins2019()) {
          exactEnrGl = this.exactRelativeErrorsEnrGlobalProblem.get(k);
          thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(k);
        }

        double estCrackedElements = this.estimatedErrorCrackedElementsGlobalProblem.get(k);

        int selectedNodes = this.selectedNodesList.get(k);

        if (this.getMode() == 3) {

          if (this.isSifsGlobalProblem()) {
            System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + kIIGlobal + " " + kIIerrorGlobal + " " + numberOfLocalElem + " " + ngl
                + " " + selectedNodes + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " " + thetaLocalAdap + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl
                + " " + thetaGlobal + " " + numberOfEnrNodes);
          } else {
            System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + " " + numberOfLocalElem + " " + ngl + " " + selectedNodes + " " + relativeExactError + " "
                + relativeEstimatedError + " " + thetaLocal + " " + thetaLocalAdap + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
          }

        }

        else if (this.getMode() == 1) {

          if (this.isSifsGlobalProblem()) {
            System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeExactError + " " + relativeEstimatedError + " "
                + thetaLocal + " " + thetaLocalAdap + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
          }

          else {
            System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + ngl + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " " + thetaLocalAdap + " "
                + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
          }

        } else {

          if (this.isCisalhamento()) {
            kIerror = (34.0 - kI) / 34.0;
            kIIerror = (4.55 - kII) / 4.55;

            if (this.isSifsGlobalProblem()) {
              kIerrorGlobal = (34.0 - kIGlobal) / 34.0;
              kIIerrorGlobal = (4.55 - kIIGlobal) / 4.55;

              System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + kIIGlobal + " " + kIIerrorGlobal + " " + numberOfLocalElem + " " + ngl
                  + " " + selectedNodes + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);
            } else {
              System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + " " + numberOfLocalElem + " " + ngl + " " + selectedNodes + " " + relativeEstimatedError + " "
                  + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);
            }

          }

          else if (this.isCisalhamentoInclinada()) {
            kIerror = (1.508238233 - kI) / 1.508238233;
            kIIerror = (-0.729428828 - kII) / -0.729428828;

            System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl
                + " " + numberOfEnrNodes);

          }

          else {

            // Lins 2015:
            kIerror = (423.9899061 - kI) / 423.9899061;

            if (this.isSifsGlobalProblem()) {
              kIerrorGlobal = (423.9899061 - kIGlobal) / 423.9899061;

              System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " "
                  + estEnrGl + " " + numberOfEnrNodes);

            } else {
              System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);
            }

          }
        }

      }

    }
    this.allkI.clear();
    this.allkIGlobalProblem.clear();
    this.allkII.clear();
    this.allkIIGlobalProblem.clear();
    this.exactRelativeErrorsCrackRegionLocalProblem.clear();
    this.exactRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedErrorCrackedElementsGlobalProblem.clear();
    this.numberfLocalElements.clear();

  }

  public void printLatex() {

    System.out.println("\\begin{figure}\r\n" + "       \\begin{center}\r\n" + "    \\begin{tikzpicture}\r\n" + "         \\begin{axis}[height=10cm, width=10cm, grid=none,\r\n"
        + "            view={0}{90},   \r\n" + "           xmin= 0.0, xmax=20.0,      \r\n" + "      ymin=0.0, ymax=20.0,\r\n" + "      ticks = none,\r\n" + "      axis lines = none,  \r\n"
        + "      xticklabels={},\r\n" + "      yticklabels={},\r\n" + "                    enlargelimits=true,\r\n" + "            axis on top,\r\n" + "            point meta min=-4.0,\r\n"
        + "            point meta max=1.6,\r\n" + "                   ]\r\n" + "\r\n" + "        \r\n" + "        %Crack:\r\n"
        + "            \\draw [red,thick](axis cs:-0.5,9.5) -- (axis cs:9.5,9.5); \r\n" + "            \r\n" + "            %Elements edges:\r\n" + "        \r\n"
        + "%        Linhas verticais: cada uma espa�ada de 1 pt\r\n" + "      \\draw [black](axis cs:-0.5,5.5) -- (axis cs:-0.5,13.5); \r\n"
        + "     \\draw [black](axis cs:0.5,5.5) -- (axis cs:0.5,13.5); \r\n" + "     \\draw [black](axis cs:1.5,5.5) -- (axis cs:1.5,13.5); \r\n"
        + "     \\draw [black](axis cs:2.5,5.5) -- (axis cs:2.5,13.5); \r\n" + "      \\draw [black](axis cs:3.5,5.5) -- (axis cs:3.5,13.5); \r\n"
        + "       \\draw [black](axis cs:4.5,5.5) -- (axis cs:4.5,13.5); \r\n" + "       \\draw [black](axis cs:5.5,5.5) -- (axis cs:5.5,13.5); \r\n"
        + "     \\draw [black](axis cs:6.5,5.5) -- (axis cs:6.5,13.5); \r\n" + "     \\draw [black](axis cs:7.5,5.5) -- (axis cs:7.5,13.5); \r\n"
        + "     \\draw [black](axis cs:8.5,5.5) -- (axis cs:8.5,13.5); \r\n" + "      \\draw [black](axis cs:9.5,5.5) -- (axis cs:9.5,13.5); \r\n"
        + "       \\draw [black](axis cs:10.5,5.5) -- (axis cs:10.5,13.5); \r\n" + "           \\draw [black](axis cs:11.5,5.5) -- (axis cs:11.5,13.5); \r\n"
        + "     \\draw [black](axis cs:12.5,5.5) -- (axis cs:12.5,13.5); \r\n" + "      \\draw [black](axis cs:13.5,5.5) -- (axis cs:13.5,13.5); \r\n" + "\r\n" + "  \r\n"
        + "%        Linhas horizontais: cada uma espa�ada de 1 pt           \r\n" + "\r\n" + "         \\draw [black](axis cs:-0.5,5.5) -- (axis cs:13.5,5.5); \r\n"
        + "          \\draw [black](axis cs:-0.5,6.5) -- (axis cs:13.5,6.5); \r\n" + "           \\draw [black](axis cs:-0.5,7.5) -- (axis cs:13.5,7.5); \r\n"
        + "      \\draw [black](axis cs:-0.5,8.5) -- (axis cs:13.5,8.5); \r\n" + "       \\draw [black](axis cs:-0.5,9.5) -- (axis cs:13.5,9.5); \r\n"
        + "        \\draw [black](axis cs:-0.5,10.5) -- (axis cs:13.5,10.5); \r\n" + "         \\draw [black](axis cs:-0.5,11.5) -- (axis cs:13.5,11.5); \r\n"
        + "          \\draw [black](axis cs:-0.5,12.5) -- (axis cs:13.5,12.5); \r\n" + "           \\draw [black](axis cs:-0.5,13.5) -- (axis cs:13.5,13.5); ");

    ArrayList<Node> nodesList = this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList();

    for (Node node : nodesList) {

      IPoint3d point = node.getPoint();
      double x = point.getX();
      double y = point.getY();

      double xLatex = -0.5 + 20 * x;
      double yLatex = -0.5 + 20 * y;

      int order = node.getPolynomialOrder();

      String color = null;

      if (order > 0) {
        if (order == 1) {
          color = "azul";
        } else if (order == 2) {
          color = "verde";
        } else if (order == 3) {
          color = "laranja";
        }

        System.out.println("\\node[fill=" + color + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");
        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
              System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
            }

            else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
              if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              }

            }
          }
        }
      }
      //
      else {
        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
              System.out.println("\\node[fill= red" + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");
            }

            else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
              if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              }

            }
          }
        }
      }
    }
    //

    System.out.println("\\end{axis}\n" + "      \\end{tikzpicture}\n" + "    \n" + "     \\label{energyGFEM}\n" + " \\caption{Ciclo " + (this.cycleNumber + 1) + " }");

    System.out.println(" \\end{center}\n" + "  \\end{figure}\n");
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

  public ZZBDErrorEstimator getZz_GlobalProblem() {
    return zz_GlobalProblem;
  }

  public void setZz_GlobalProblem(ZZBDErrorEstimator zz_GlobalProblem) {
    this.zz_GlobalProblem = zz_GlobalProblem;
  }

  public ZZBDErrorEstimator getZz_LocalProblem() {
    return zz_LocalProblem;
  }

  public void setZz_LocalProblem(ZZBDErrorEstimator zz_LocalProblem) {
    this.zz_LocalProblem = zz_LocalProblem;
  }

  public ZZBDErrorEstimator getZz_EnrichedGlobalProblem() {
    return zz_EnrichedGlobalProblem;
  }

  public void setZz_EnrichedGlobalProblem(ZZBDErrorEstimator zz_EnrichedGlobalProblem) {
    this.zz_EnrichedGlobalProblem = zz_EnrichedGlobalProblem;
  }

  public ArrayList<Integer> getCurrentNodesPolyOrder() {
    return currentNodesPolyOrder;
  }

  public void setCurrentNodesPolyOrder(ArrayList<Integer> currentNodesPolyOrder) {
    this.currentNodesPolyOrder = currentNodesPolyOrder;
  }

  public ArrayList<Boolean> getCurrentNodesCrackFunctions() {
    return currentNodesCrackFunctions;
  }

  public void setCurrentNodesCrackFunctions(ArrayList<Boolean> currentNodesCrackFunctions) {
    this.currentNodesCrackFunctions = currentNodesCrackFunctions;
  }

  public ZZBDErrorEstimator getZz_DualLocalProblem() {
    return zz_DualLocalProblem;
  }

  public void setZz_DualLocalProblem(ZZBDErrorEstimator zz_DualLocalProblem) {
    this.zz_DualLocalProblem = zz_DualLocalProblem;
  }

  public void solveDualGlobalProblem() {
    System.out.println("\n------------------------ Solving the Dual Problem ------------------------");

    if (this.globalSolverType == 201) {
      this.setDualGlobalAssembler(new GFemAssemblerSparse());
    }

    else {
      this.setDualGlobalAssembler(new GFemAssembler());
    }

    this.setUpDualGlobalProblem();

    Model dualGlobalModel = globalLocalDataManager.getDualGlobalModel();

    dualGlobalAssembler.setModel(dualGlobalModel);

    dualGlobalSolution.setAssembler(dualGlobalAssembler);
    dualGlobalSolution.setLoadCombination(dualGlobalModel.getLoadCombination("LoadCombination1"));

    dualGlobalSolution.setSolverType(this.getGlobalSolverType());

    // Condition number calculation:
    if (this.isImposeAsymptoticSolution()) {
      // ((SteadyState) dualGlobalSolution).getSel().setAsymptoticProblem(true);
    }

    // ERROR ESTIMATION:
    ((GFemModel) dualGlobalModel).setEnergyNormErrorEstimation(true);

    try {

      dualGlobalSolution.execute();

      // TRIGGERS THE ERROR CALCULATION:
      if (this.isSprEstimator()) {
        this.calculateGlobalProblemErrorSPR();
      } else {
        this.calculateGlobalProblemError();
      }

    } catch (Exception e) {
      e.printStackTrace();
    }
    if (this.isWriteOutputFile()) {
      dualGlobalSolution.update(dualGlobalSolution, OutputEvent.CURRENT_SOLUTION);
    }

  }

  public void setUpDualGlobalProblem() {
    ((GlobalSetuperGfem) globalSetuper).setUpDualGlobalProblem();

    // Por enquanto, seta true em todos os elementos globais. Para evitar de
    // procurar quais elementos estão no contorno.
    if (this.isImposeAsymptoticSolution()) {

      for (Element element : this.getGlobalLocalDataManager().getDualGlobalModel().getElementsList()) {

        ((GFemElement) element).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) element).setMode(this.getMode());
      }
    }

    manageDualGlobalListening();
  }

  public void calculateDualGlobalProblemError() {

    GFemModel dualGlobalModel = (GFemModel) globalLocalDataManager.getDualGlobalModel();

    this.zz_DualGlobalProblem = new ZZBDErrorEstimator((GFemModel) dualGlobalModel, 201);
    this.zz_DualGlobalProblem.setDualProblem(true);

    if (this.isGeometricalBranchFunctionsEnrichment()) {
      zz_DualGlobalProblem.setGeometricalBranchFunctionsEnrichment(true);
    }

    try {

      this.zz_DualGlobalProblem.calculateError();

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public int getCycleNumber() {
    return cycleNumber;
  }

  public void setCycleNumber(int cycleNumber) {
    this.cycleNumber = cycleNumber;
  }

  // # END METHODS #

}
