package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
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
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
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

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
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

  static final String SUB_PATH = File.separator + "";

  public ArrayList<Double> goalOrientedLocalKI = new ArrayList<Double>();
  public ArrayList<Double> goalOrientedLocalKII = new ArrayList<Double>();

  public ArrayList<Double> goalOrientedGlobalKI = new ArrayList<Double>();
  public ArrayList<Double> goalOrientedGlobalKII = new ArrayList<Double>();

  public ArrayList<Double> estEnergyErrors = new ArrayList<Double>();
  public ArrayList<Double> exactEnergyErrors = new ArrayList<Double>();

  public ArrayList<Double> estEnergyErrorsLocal = new ArrayList<Double>();
  public ArrayList<Double> exactEnergyErrorsLocal = new ArrayList<Double>();

  public ArrayList<Integer> nglGlobal = new ArrayList<Integer>();
  public ArrayList<Integer> nglLocal = new ArrayList<Integer>();

  private int selectedNodesNumber = 0;
  ArrayList<Node> currentEnrichedNodes = new ArrayList<Node>();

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

    // LOOP OVER CRACK PROPAGATION STEPS

    for (int step = 0; step < this.getCrackPropagationSteps(); step++) {

      long parcialStartTime = System.currentTimeMillis();

      this.stepNumber = step;
      this.cycleNumber = 0;

      System.out.println("\n---------------------------------------------");
      System.out.println("---- Crack Propagation Step Number " + (stepNumber + 1) + " ----");
      System.out.println("---------------------------------------------");

      // The initial global problem is solved only in the first step of crack
      // propagation.
      if (stepNumber == 0) {

        this.solveGlobalProblem();
        // if (this.isWriteOutputFile()) {
        // sendMessage();
        // }

      }

      // GOAL ORIENTED - GLOBAL

      if (this.isGoalOrientedGlobal()) {

        if (this.isGlobalProblemAdaptivity()) {
          this.solveGlobalLocalCyclesGoalOrientedGlobalAdaptivity();

        } else if (this.isLocalProblemAdaptivity()) {

          if (this.isCoupledAdaptivity()) {
            this.solveGlobalLocalCyclesGoalOrientedLocalAdaptivity2();
          } else {
            this.solveGlobalLocalCyclesGoalOrientedLocalAdaptivityUncoupledLastCycle();
          }
        }

        else {
          this.solveGlobalLocalCyclesGoalOriented2();
        }

      }

      else {

        // NO ADAPTIVITY:
        this.solveGlobalLocalCycles();
      }

      // Prepares the solution for the next propagation step:
      this.afterLastCycle();

      long parcialEndTime = System.currentTimeMillis();
      System.out.println("\n Time of Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);

    }
    this.printPropagationSteps();

  }

  /**
   * 
   */
  /**
   * This method triggers the global-local cycles including the goal oriented
   * error estimation.
   */
  public void solveGlobalLocalCyclesGoalOriented() {

    if (this.stepNumber > 0) {
      ((GlobalSetuperGfem) globalSetuper).eraseInteractionIntegralElementsDualEnrichedGlobalModel();
      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

      if (this.isStableGlobalLocalEnrichment()) {
        ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
      }

      this.clearLists();
    }
    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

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
    this.calculateLocalProblemError();

    if (this.isLatexFigures()) {
      this.printLatexLocalProblem();
    }
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    // SIFs:
    this.calculateStressIntensityFactorsGlobalModel();

    this.calculateEnrichedGlobalProblemError();

    // SOLVING THE DUAL PROBLEM:

    if (this.getMode() == 3 && !this.isTracao()) {
      // -------------KI
      this.setkIErrorEstimation(true);
      this.setkIIErrorEstimation(false);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

      // -------------KII

      this.setkIErrorEstimation(false);
      this.setkIIErrorEstimation(true);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

    } else {

      // MODE I:

      this.setkIErrorEstimation(true);
      try {
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // GRATSCH AND BATHE TEST:
        this.getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        this.resetPrimalProblemKeys();
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    if (this.isLatexFigures()) {
      this.printLatexGlobalProblem();
    }

    this.resetPrimalProblemKeys();

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        ((GlobalSetuperGfem) globalSetuper).eraseInteractionIntegralElementsDualEnrichedGlobalModel();
        ((GlobalSetuperGfem) globalSetuper).setStep2();
        ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
        ((LocalSetuperGfem) localSetuper).removeDegenerations();

        if (this.isStableGlobalLocalEnrichment()) {
          ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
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

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();
        this.calculateLocalProblemError();

        if (this.isLatexFigures()) {
          this.printLatexLocalProblem();
        }
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();

        // SIFs:
        this.calculateStressIntensityFactorsGlobalModel();

        // Estimated error:

        this.calculateEnrichedGlobalProblemError();

        // SOLVING THE DUAL PROBLEM:

        if (this.getMode() == 3 && !this.isTracao()) {
          // -------------KII

          this.setkIErrorEstimation(true);
          this.setkIIErrorEstimation(false);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError2 = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError2);
          } catch (Exception e) {
            e.printStackTrace();
          }

          // -------------KII

          this.setkIErrorEstimation(false);
          this.setkIIErrorEstimation(true);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError2 = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError2);
          } catch (Exception e) {
            e.printStackTrace();
          }
        } else {
          this.setkIErrorEstimation(true);
          // MODE I:
          try {
            try {
              this.solveDualEnrichedGlobalProblem();
            } catch (Exception e) {
              e.printStackTrace();
            }

            // GRATSCH AND BATHE TEST:
            this.getSifsGratschBathe();

            // Estimated error:
            this.calculateDualEnrichedGlobalProblemError();

            this.resetPrimalProblemKeys();
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isLatexFigures()) {
          this.printLatexGlobalProblem();
        }

        this.resetPrimalProblemKeys();

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    this.finalEstimatedRelativeErrorsLocalProblem.add(this.estimatedRelativeErrorsLocalProblem.get(estimatedRelativeErrorsLocalProblem.size() - 1));
    this.finalEstimatedRelativeErrorsEnrGlobalProblem.add(this.estimatedRelativeErrorsEnrGlobalProblem.get(estimatedRelativeErrorsEnrGlobalProblem.size() - 1));
    this.finalGoalOrientedGlobalKI.add(this.goalOrientedGlobalKI.get(goalOrientedGlobalKI.size() - 1));

    if (!this.finalGoalOrientedGlobalKII.isEmpty()) {
      this.finalGoalOrientedGlobalKII.add(this.goalOrientedGlobalKII.get(goalOrientedGlobalKII.size() - 1));
    }

    this.finalKilist.add(this.allkIGlobalProblem.get(this.allkIGlobalProblem.size() - 1));
    this.finalKiilist.add(this.allkIIGlobalProblem.get(this.allkIIGlobalProblem.size() - 1));

    this.finalNglGlobal.add(this.nglGlobal.get(this.nglGlobal.size() - 1));
    this.finalNglLocal.add(this.nglLocal.get(this.nglLocal.size() - 1));

    double a = this.getCurrentSecondCrackTip().getX();
    double ab = a / 7.0;

    this.finalAlist.add(a);
    this.finalAblist.add(ab);

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOrientedLocalAdaptivity() {

    if (this.stepNumber > 0) {
      ((GlobalSetuperGfem) globalSetuper).eraseInteractionIntegralElementsDualEnrichedGlobalModel();
      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

      if (this.isStableGlobalLocalEnrichment()) {
        ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
      }

      this.clearLists();

      // this.setOneCycle(true);
    }
    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    // *********************************** LOCAL PROBLEM
    // ***********************************

    if (this.stepNumber == 0) {
      // Builds a new local model at the beginning of each global-local cycle:
      localSetuper.buildLocalProblem();
      this.setUpLocalProblem();
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    }

    else if (this.stepNumber != 0) {
      localSetuper.buildLocalProblem();
      this.setUpLocalProblem();

      this.addAllCracks();
      this.addAdaptiveEnrichmentsFromPreviousCycle();
    }

    // SOLVING THE LOCAL PROBLEMA
    this.setInitialPolyOrder();
    this.solveLocalProblem();

    this.calculateLocalProblemError();
    // this.calculateFixedRegionError();

    if (this.isCrackFunctionsAdaptivity()) {
      this.localProblemAdaptivityFirstCrackSingleSolve();

    } else if (this.isOnlyCrackAdaptivity()) {
      this.localProblemAdaptivityOnlyCrackSingleSolve();
    } else {
      this.localProblemAdaptivitySingleSolve();

    }

    if (this.isLatexFigures()) {
      this.printLatexLocalProblem();
    }
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    if (this.isAdaptiveLocalDomain()) {
      this.saveAlreadyEnrichedNodes();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    // SIFs:
    this.calculateStressIntensityFactorsGlobalModel();

    // Estimated error:
    this.calculateEnrichedGlobalProblemError();

    // SOLVING THE DUAL PROBLEM:

    if (this.getMode() == 3 && !this.isTracao()) {

      this.setkIErrorEstimation(true);
      this.setkIIErrorEstimation(false);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

      // -------------KII

      this.setkIErrorEstimation(false);
      this.setkIIErrorEstimation(true);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

    } else {

      // MODE I:
      this.setkIErrorEstimation(true);
      try {
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // GRATSCH AND BATHE TEST:
        this.getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        this.resetPrimalProblemKeys();
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    if (this.isLatexFigures()) {
      this.printLatexGlobalProblem();
    }

    this.resetPrimalProblemKeys();

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        ((GlobalSetuperGfem) globalSetuper).eraseInteractionIntegralElementsDualEnrichedGlobalModel();
        ((GlobalSetuperGfem) globalSetuper).setStep2();
        ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
        ((LocalSetuperGfem) localSetuper).removeDegenerations();

        if (this.isStableGlobalLocalEnrichment()) {
          ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
        if (this.isAdaptiveLocalDomain() && this.stepNumber == 0) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();
          ((LocalSetuperGfem) localSetuper).addInitialNotch();

        } else if (this.stepNumber != 0) {
          this.addAllCracks();
        }

        // SOLVING THE LOCAL PROBLEM

        this.addAdaptiveEnrichmentsFromPreviousCycle();

        this.solveLocalProblem();

        ((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).clearErrorDofsZZBD();
        this.calculateLocalProblemError();
        this.currentNodesPolyOrderLocalModel.clear();
        this.currentNodesCrackFunctions.clear();

        if (this.isOnlyCrackAdaptivity()) {
          this.localProblemAdaptivityOnlyCrackSingleSolve();
        }

        else if (this.isCrackFunctionsAdaptivity()) {
          this.localProblemAdaptivityFirstCrackSingleSolve();

        }

        else {
          this.localProblemAdaptivitySingleSolve();

        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isLatexFigures()) {
          this.printLatexLocalProblem();
        }

        if (this.isAdaptiveLocalDomain() && this.stepNumber == 0) {
          this.saveAlreadyEnrichedNodes();
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();

        // SIFs:
        this.calculateStressIntensityFactorsGlobalModel();

        this.calculateEnrichedGlobalProblemError();

        // SOLVING THE DUAL PROBLEM:

        if (this.getMode() == 3 && !this.isTracao()) {

          this.setkIErrorEstimation(true);
          this.setkIIErrorEstimation(false);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }

          // -------------KII

          this.setkIErrorEstimation(false);
          this.setkIIErrorEstimation(true);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }

        } else {
          this.setkIErrorEstimation(true);
          // MODE I:
          try {
            try {
              this.solveDualEnrichedGlobalProblem();
            } catch (Exception e) {
              e.printStackTrace();
            }

            // GRATSCH AND BATHE TEST:
            this.getSifsGratschBathe();

            // Estimated error:
            this.calculateDualEnrichedGlobalProblemError();

            this.resetPrimalProblemKeys();
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isLatexFigures()) {
          this.printLatexGlobalProblem();
        }

        this.resetPrimalProblemKeys();

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    this.finalEstimatedRelativeErrorsLocalProblem.add(this.estimatedRelativeErrorsLocalProblem.get(estimatedRelativeErrorsLocalProblem.size() - 1));
    this.finalEstimatedRelativeErrorsEnrGlobalProblem.add(this.estimatedRelativeErrorsEnrGlobalProblem.get(estimatedRelativeErrorsEnrGlobalProblem.size() - 1));
    this.finalGoalOrientedGlobalKI.add(this.goalOrientedGlobalKI.get(goalOrientedGlobalKI.size() - 1));

    if (!this.finalGoalOrientedGlobalKII.isEmpty()) {
      this.finalGoalOrientedGlobalKII.add(this.goalOrientedGlobalKII.get(goalOrientedGlobalKII.size() - 1));
    }

    this.finalKilist.add(this.allkIGlobalProblem.get(this.allkIGlobalProblem.size() - 1));
    this.finalKiilist.add(this.allkIIGlobalProblem.get(this.allkIIGlobalProblem.size() - 1));

    this.finalNglGlobal.add(this.nglGlobal.get(this.nglGlobal.size() - 1));
    this.finalNglLocal.add(this.nglLocal.get(this.nglLocal.size() - 1));

    double a = this.getCurrentSecondCrackTip().getX();
    double ab = a / 7.0;

    this.finalAlist.add(a);
    this.finalAblist.add(ab);

    // Salvando para o próximo passo de propagação:
    // no dominio adaptativo, essa lista já é salva em todos os ciclos
    if (!this.isAdaptiveLocalDomain()) {
      this.saveAlreadyEnrichedNodes();
    } else {

    }

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOrientedLocalAdaptivity2() {
    this.cycleNumber = 0;

    do {
      this.setUpdatedLocalProblem(false);

      System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

      if (this.stepNumber > 0) {
        this.setNumberOfCycles(2);

      }
      // ********** LOCAL PROBLEM

      // Para usar a propagação de trincas, precisamos gerar um novo modelo a
      // cada novo passo.
      // No primeiro passo, sempre gero um novo local com adapDomain:

      if (this.isAdaptiveLocalDomain()) {
        if (this.stepNumber == 0) {
          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();
          ((LocalSetuperGfem) localSetuper).addInitialNotch();
        }

        else if (this.stepNumber > 0 && this.cycleNumber == 0) {
          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();
          this.addAllCracks();
        }

      } else {
        if (this.cycleNumber == 0) {
          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();
        }
        // Adding the cracks:
        if (this.stepNumber == 0 && this.cycleNumber == 0) {
          ((LocalSetuperGfem) localSetuper).addInitialNotch();

        } else if (this.stepNumber > 0 && this.cycleNumber == 0) {
          this.addAllCracks();
        }
      }

      // Adding previous crack enrichments (from the previous step or previous
      // cycle):

      // dentro do mesmo passo: sempre enriquecer:
      if (this.cycleNumber > 0) {
        this.addAdaptiveEnrichmentsFromPreviousCycle();
        this.getCurrentPointsCrackFunctions().clear();

      } else if (this.cycleNumber == 0) {

        if (this.isUpdatedLocalProblem()) {
          // se o dominio foi atualizado, não puxar os nós do ciclo anterior e
          // limpar lista

          this.getCurrentPointsCrackFunctions().clear();
        } else {
          // se não for atualizado, pego os enriquecimentos do passo anterior
          this.addAdaptiveEnrichmentsFromPreviousCycle();
          this.getCurrentPointsCrackFunctions().clear();

        }
      }

      // Preparing the local problem for a second solve:
      if (this.stepNumber > 0 || this.cycleNumber > 0) {
        ((LocalSetuperGfem) localSetuper).setUpLocalProblemSecondCycle();
      }

      if (this.stepNumber > 0) {

        GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);
        ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();
        NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);
        for (Node node : localModel.getNodesList()) {

          ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

          if (!previousEnrichmentType.isEmpty()) {

            for (EnrichmentType enrich : previousEnrichmentType) {

              if (enrich instanceof CrackEnrichmentMode1) {

                ((CrackEnrichmentMode1) enrich).setDiscontinuity(lastCrack, lastCrack.getLastPoint(), 0.3333333, 0.5, lastCrack.getLastTheta0());

              } else if (enrich instanceof CrackEnrichmentMode2) {

                ((CrackEnrichmentMode2) enrich).setDiscontinuity(lastCrack, lastCrack.getLastPoint(), 0.3333333, 0.5, lastCrack.getLastTheta0());

              }
            }

          }

        }
      }

      this.solveLocalProblem();

      ((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).clearErrorDofsZZBD();
      this.calculateLocalProblemError();

      this.localProblemAdaptivityOnlyCrackSingleSolve();

      // Printing results:
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      if (this.isLatexFigures()) {
        this.printLatexLocalProblem();
      }

      // Saving the current nodes enriched with crack functions:
      // this.saveAlreadyEnrichedNodes();

      // ************************************************************************************************
      // ENRICHED GLOBAL PROBLEM

      this.solveEnrichedGlobalProblem();

      // SIFs:
      this.calculateStressIntensityFactorsGlobalModel();

      this.calculateEnrichedGlobalProblemError();

      // GO error:
      this.startGoalOrientedCalculation();

      // Printing results:
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      if (this.isLatexFigures()) {
        this.printLatexGlobalProblem();
      }

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } while (this.cycleNumber < this.getNumberOfCycles());

    // System.out.println("Saving current nodes to enrich in the next step:");
    this.saveAlreadyEnrichedNodes();

    this.saveStepResults();

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOriented2() {

    do {
      this.setUpdatedLocalProblem(false);

      System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

      if (this.stepNumber > 0) {
        this.setNumberOfCycles(2);

      }
      // ********** LOCAL PROBLEM

      // Para usar a propagação de trincas, precisamos gerar um novo modelo a
      // cada novo passo.
      // No primeiro passo, sempre gero um novo local com adapDomain:

      if (this.cycleNumber == 0) {
        localSetuper.buildLocalProblem();
        this.setUpLocalProblem();
      }

      // Adding the cracks:
      if (this.stepNumber == 0 && this.cycleNumber == 0) {
        ((LocalSetuperGfem) localSetuper).addInitialNotch();

      } else if (this.stepNumber > 0 && this.cycleNumber == 0) {
        this.addAllCracks();
      }

      // Preparing the local problem for a second solve:
      if (this.stepNumber > 0 || this.cycleNumber > 0) {
        ((LocalSetuperGfem) localSetuper).setUpLocalProblemSecondCycle();
      }

      this.solveLocalProblem();

      ((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).clearErrorDofsZZBD();
      this.calculateLocalProblemError();

      // Printing results:
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      if (this.isLatexFigures()) {
        this.printLatexLocalProblem();
      }

      // ************************************************************************************************
      // ENRICHED GLOBAL PROBLEM

      this.solveEnrichedGlobalProblem();

      // SIFs:
      this.calculateStressIntensityFactorsGlobalModel();

      this.calculateEnrichedGlobalProblemError();

      // GO error:
      this.startGoalOrientedCalculation();

      // Printing results:
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      if (this.isLatexFigures()) {
        this.printLatexGlobalProblem();
      }

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } while (this.cycleNumber < this.getNumberOfCycles());

    this.saveStepResults();

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOrientedLocalAdaptivityUncoupled() {
    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();

    // SOLVING THE LOCAL PROBLEMA
    this.setInitialPolyOrder();
    this.solveLocalProblem();

    this.calculateLocalProblemError();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    this.localProblemAdaptivityOnlyCrackUncoupled();

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    // SIFs:
    this.calculateStressIntensityFactorsGlobalModel();

    // Estimated error:
    this.calculateEnrichedGlobalProblemError();

    // SOLVING THE DUAL PROBLEM:

    if (this.getMode() == 3 && !this.isTracao()) {

      this.setkIErrorEstimation(true);
      this.setkIIErrorEstimation(false);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

      // -------------KII

      this.setkIErrorEstimation(false);
      this.setkIIErrorEstimation(true);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

    } else {

      // MODE I:
      this.setkIErrorEstimation(true);
      try {
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // GRATSCH AND BATHE TEST:
        this.getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        this.resetPrimalProblemKeys();
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    if (this.isLatexFigures()) {
      this.printLatexGlobalProblem();
    }

    this.resetPrimalProblemKeys();

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {
          ((GlobalSetuperGfem) globalSetuper).eraseInteractionIntegralElementsDualEnrichedGlobalModel();
          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
          ((LocalSetuperGfem) localSetuper).removeDegenerations();

          if (this.isStableGlobalLocalEnrichment()) {
            ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
          }

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM

        // SOLVING THE LOCAL PROBLEM
        if (this.isAdaptiveLocalDomain()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          this.addAdaptiveEnrichmentsFromPreviousCycle();

          // Adds the initial notch for the first crack propagation step:
          if (this.stepNumber == 0) {
            ((LocalSetuperGfem) localSetuper).addInitialNotch();

          } else if (this.stepNumber != 0) {
            // Adds all the crack segments for the current propagation step:
            this.addAllCracks();
          }

        }
        // SOLVING THE LOCAL PROBLEM

        this.solveLocalProblem();

        ((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).clearErrorDofsZZBD();
        this.calculateLocalProblemError();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        this.localProblemAdaptivityOnlyCrackUncoupled();

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();

        // SIFs:
        this.calculateStressIntensityFactorsGlobalModel();

        this.calculateEnrichedGlobalProblemError();

        // SOLVING THE DUAL PROBLEM:

        if (this.getMode() == 3 && !this.isTracao()) {

          this.setkIErrorEstimation(true);
          this.setkIIErrorEstimation(false);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }

          // -------------KII

          this.setkIErrorEstimation(false);
          this.setkIIErrorEstimation(true);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }

        } else {
          this.setkIErrorEstimation(true);
          // MODE I:
          try {
            try {
              this.solveDualEnrichedGlobalProblem();
            } catch (Exception e) {
              e.printStackTrace();
            }

            // GRATSCH AND BATHE TEST:
            this.getSifsGratschBathe();

            // Estimated error:
            this.calculateDualEnrichedGlobalProblemError();

            this.resetPrimalProblemKeys();
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isLatexFigures()) {
          this.printLatexGlobalProblem();
        }

        this.resetPrimalProblemKeys();

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOrientedLocalAdaptivityUncoupledLastCycle() {
    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();

    // SOLVING THE LOCAL PROBLEMA
    this.setInitialPolyOrder();
    this.solveLocalProblem();

    this.calculateLocalProblemError();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    // SIFs:
    this.calculateStressIntensityFactorsGlobalModel();

    // Estimated error:
    this.calculateEnrichedGlobalProblemError();

    // SOLVING THE DUAL PROBLEM:

    if (this.getMode() == 3 && !this.isTracao()) {

      this.setkIErrorEstimation(true);
      this.setkIIErrorEstimation(false);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

      // -------------KII

      this.setkIErrorEstimation(false);
      this.setkIIErrorEstimation(true);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

    } else {

      // MODE I:
      this.setkIErrorEstimation(true);
      try {
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // GRATSCH AND BATHE TEST:
        this.getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        this.resetPrimalProblemKeys();
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    if (this.isLatexFigures()) {
      this.printLatexGlobalProblem();
    }

    this.resetPrimalProblemKeys();

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {
          ((GlobalSetuperGfem) globalSetuper).eraseInteractionIntegralElementsDualEnrichedGlobalModel();
          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
          ((LocalSetuperGfem) localSetuper).removeDegenerations();

          if (this.isStableGlobalLocalEnrichment()) {
            ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
          }

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM

        // SOLVING THE LOCAL PROBLEM

        this.solveLocalProblem();

        ((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).clearErrorDofsZZBD();
        this.calculateLocalProblemError();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();

        // SIFs:
        this.calculateStressIntensityFactorsGlobalModel();

        this.calculateEnrichedGlobalProblemError();

        // SOLVING THE DUAL PROBLEM:

        if (this.getMode() == 3 && !this.isTracao()) {

          this.setkIErrorEstimation(true);
          this.setkIIErrorEstimation(false);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }

          // -------------KII

          this.setkIErrorEstimation(false);
          this.setkIIErrorEstimation(true);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }

        } else {
          this.setkIErrorEstimation(true);
          // MODE I:
          try {
            try {
              this.solveDualEnrichedGlobalProblem();
            } catch (Exception e) {
              e.printStackTrace();
            }

            // GRATSCH AND BATHE TEST:
            this.getSifsGratschBathe();

            // Estimated error:
            this.calculateDualEnrichedGlobalProblemError();

            this.resetPrimalProblemKeys();
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isLatexFigures()) {
          this.printLatexGlobalProblem();
        }

        this.resetPrimalProblemKeys();

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }
    // this.printCyclesGoalOriented_Global();
    this.localProblemAdaptivityOnlyCrackUncoupledLastCycle();

  }

  /**
   * This method triggers the global-local cycles including the goal oriented
   * error estimation.
   */
  public void solveGlobalLocalCyclesGoalOrientedGlobalAdaptivity() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();

    // SOLVING THE LOCAL PROBLEMA
    this.setInitialPolyOrder();
    this.solveLocalProblem();

    if (this.isLocalProblemAdaptivity()) {
      this.calculateLocalProblemError();
      this.calculateFixedRegionError();

      if (this.isCrackFunctionsAdaptivity()) {
        this.localProblemAdaptivityFirstCrackSingleSolve();

      } else if (this.isOnlyCrackAdaptivity()) {
        this.localProblemAdaptivityOnlyCrackSingleSolve();
      } else {
        this.localProblemAdaptivitySingleSolve();

      }

      if (this.isLatexFigures()) {
        this.printLatexLocalProblem();
      }
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    // SIFs:
    this.calculateStressIntensityFactorsGlobalModel();

    // Estimated error:
    this.calculateEnrichedGlobalProblemError();

    // SOLVING THE DUAL PROBLEM:

    if (this.getMode() == 3 && !this.isTracao()) {

      this.setkIErrorEstimation(true);
      this.setkIIErrorEstimation(false);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

      // -------------KII

      this.setkIErrorEstimation(false);
      this.setkIIErrorEstimation(true);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

    } else {
      // MODE I:
      this.setkIErrorEstimation(true);
      try {
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // GRATSCH AND BATHE TEST:
        this.getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        this.resetPrimalProblemKeys();
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    if (this.isLatexFigures()) {
      this.printLatexGlobalProblem();
    }

    this.resetPrimalProblemKeys();

    this.globalProblemAdaptivity();

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {
          ((GlobalSetuperGfem) globalSetuper).eraseInteractionIntegralElementsDualEnrichedGlobalModel();
          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
          ((LocalSetuperGfem) localSetuper).removeDegenerations();

          if (this.isStableGlobalLocalEnrichment()) {
            ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
          }

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM

        // SOLVING THE LOCAL PROBLEM
        if (this.isLocalProblemAdaptivity()) {
          this.addAdaptiveEnrichmentsFromPreviousCycle();
        }

        this.solveLocalProblem();

        if (this.isLocalProblemAdaptivity()) {

          ((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).clearErrorDofsZZBD();
          this.calculateLocalProblemError();
          this.calculateFixedRegionError();
          this.currentNodesPolyOrderLocalModel.clear();
          this.currentNodesCrackFunctions.clear();

          if (this.isOnlyCrackAdaptivity()) {
            this.localProblemAdaptivityOnlyCrackSingleSolve();
          }

          else if (this.isCrackFunctionsAdaptivity()) {
            this.localProblemAdaptivityFirstCrackSingleSolve();

          }

          else {
            this.localProblemAdaptivitySingleSolve();

          }

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          if (this.isLatexFigures()) {
            this.printLatexLocalProblem();
          }
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.addAdaptiveEnrichmentsFromPreviousCycleGlobalModel();
        this.solveEnrichedGlobalProblem();

        // SIFs:
        this.calculateStressIntensityFactorsGlobalModel();

        // Estimated error:
        // Chamar sempre que resolver o primal pela segunda vez:
        this.zz_EnrichedGlobalProblem.clearErrorDOFS();
        this.calculateEnrichedGlobalProblemError();

        this.printLatexGlobalProblem();

        // SOLVING THE DUAL PROBLEM:

        // MIXED MODE:

        if (this.getMode() == 3 && !this.isTracao()) {
          // -------------KI
          this.setkIErrorEstimation(true);
          this.setkIIErrorEstimation(false);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }

          // -------------KII

          this.setkIErrorEstimation(false);
          this.setkIIErrorEstimation(true);

          try {
            this.solveDualEnrichedGlobalProblem();
          } catch (Exception e) {
            e.printStackTrace();
          }

          // GRATSCH AND BATHE TEST:
          this.getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          this.resetPrimalProblemKeys();
          try {
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }

        } else {

          // MODE I:
          try {

            this.setkIErrorEstimation(true);
            try {
              this.solveDualEnrichedGlobalProblem();
            } catch (Exception e) {
              e.printStackTrace();
            }

            // GRATSCH AND BATHE TEST:
            this.getSifsGratschBathe();

            // Estimated error:
            this.calculateDualEnrichedGlobalProblemError();

            this.resetPrimalProblemKeys();
            double goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
          } catch (Exception e) {
            e.printStackTrace();
          }
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        if (this.isLatexFigures()) {
          this.printLatexGlobalProblem();
        }

        this.resetPrimalProblemKeys();

        this.currentNodesPolyOrderGlobalModel.clear();

        this.globalProblemAdaptivity();

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    this.printCyclesGoalOriented_Global();
  }

  public void saveStepResults() {
    this.finalEstimatedRelativeErrorsLocalProblem.add(this.estimatedRelativeErrorsLocalProblem.get(estimatedRelativeErrorsLocalProblem.size() - 1));
    this.finalEstimatedRelativeErrorsEnrGlobalProblem.add(this.estimatedRelativeErrorsEnrGlobalProblem.get(estimatedRelativeErrorsEnrGlobalProblem.size() - 1));
    this.finalGoalOrientedGlobalKI.add(this.goalOrientedGlobalKI.get(goalOrientedGlobalKI.size() - 1));

    if (!this.finalGoalOrientedGlobalKII.isEmpty()) {
      this.finalGoalOrientedGlobalKII.add(this.goalOrientedGlobalKII.get(goalOrientedGlobalKII.size() - 1));
    }

    this.finalKilist.add(this.allkIGlobalProblem.get(this.allkIGlobalProblem.size() - 1));
    this.finalKiilist.add(this.allkIIGlobalProblem.get(this.allkIIGlobalProblem.size() - 1));

    this.finalNglGlobal.add(this.nglGlobal.get(this.nglGlobal.size() - 1));
    this.finalNglLocal.add(this.nglLocal.get(this.nglLocal.size() - 1));

    double a = this.getCurrentSecondCrackTip().getX();
    double ab = a / 7.0;

    this.finalAlist.add(a);
    this.finalAblist.add(ab);
  }

  public void saveAlreadyEnrichedNodes() {
    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);
    int cont = 0;
    for (Node node : localModel.getNodesList()) {
      if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        if (!node.getArrayNodeValues(Node.ENRICHMENT_TYPE).isEmpty()) {
          for (EnrichmentType enr : node.getArrayNodeValues(Node.ENRICHMENT_TYPE)) {
            if (enr.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName()) || enr.getClass().getSimpleName().equals(CrackEnrichmentMode2.class.getSimpleName())) {
              IPoint3d point = node.getPoint();

              if (!this.getCurrentPointsCrackFunctions().contains(node)) {
                this.getCurrentPointsCrackFunctions().add(point);
                cont++;
                // System.out.println(node.getLabel());
                break;
              }

            }
          }
        }
      }
    }

    System.out.println(cont);
  }

  /**
   * This method triggers the global-local cycles including the goal oriented
   * error estimation.
   */

  public void globalProblemAdaptivity() {

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();
    this.initEnrichedNodesListGlobalModel();
    // }

    // Creating the polynomial enrichments:
    ((GlobalSetuperGfem) this.globalSetuper).createPolynomialEnrichments();

    boolean stopPolyOrder = false;

    // Checking the global error for the first iteration:
    boolean stopGlobalError = this.checkGlobalErrorGlobalProblem();

    if (!stopGlobalError) {

      if (this.isOneLayerEnrichment()) {
        this.selectedNodesGlobalProblem = 0;
        for (Node n : globalModel.getNodesList()) {
          n.setEnrichedCurrentIteration(false);
        }
      }

      // Searching for nodes to be enriched, with the initial value of v:
      ArrayList<Node> selectedClouds = this.selectLargerErrorVerticesGlobalProblem();

      // Checking the polynomial order and removing the nodes with p =
      // p_max:
      ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

      selectedCloudsChecked = this.checkPolyOrder(selectedClouds);

      // Printing the clouds:
      System.out.println("\nSelected clouds - largest errors:" + selectedCloudsChecked.size());
      // for (Node n : selectedCloudsChecked) {
      // System.out.println(n.getLabel());
      // }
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
          ArrayList<Node> selectedClouds2 = this.selectLargerErrorVerticesGlobalProblem();
          System.out.println("Selecting new Nodes....");

          // Checking the polynomial order and removing the nodes with p =
          // p_max:

          ArrayList<Node> selectedCloudsChecked2 = new ArrayList<Node>();

          if (this.cycleNumber != 0) {

            selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);
          } else {

            selectedCloudsChecked2 = selectedClouds2;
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

      // L = 1:
      if (this.isOneLayerEnrichment()) {

        this.saveCloudNodesToBeEnrichedMinimumOrderGlobalProblem(selectedCloudsChecked);
        this.selectedNodesList.add(this.selectedNodes);

      } else {

        // L=0:
        for (Node node : selectedCloudsChecked) {
          int previousOrder = node.getPolynomialOrder();
          this.saveNodesToBeEnrichedGlobalModel(node, (previousOrder + 1));
        }

      }

    }

  }

  /**
   * This method triggers adaptivity procedure in the local problem based on the
   * estimated error in the energy norm.
   * 
   * @author Gabriela Fonseca
   */
  public void globalProblemAdaptivityUncoupled() {

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");

    // Setting the initial polynomial order (in case of p1 in the input file)
    this.setInitialPolyOrder();

    // Creating the polynomial enrichments:
    ((GlobalSetuperGfem) this.globalSetuper).createPolynomialEnrichments();

    // The maximum number of iterations:
    int iterMax = this.getIterMax();

    int iter = 0;

    boolean stopPolyOrder = false;

    // Checking the global error for the first iteration:
    // boolean stopGlobalError = this.checkGlobalErrorGlobalProblem();
    boolean stopGlobalError = false;

    if (!stopGlobalError) {

      do {
        iter++;

        System.out.println("\n\n ********************** ITERATION NUMBER " + iter + " **********************");

        // Cleaning some variables from the previous iteration:
        if (this.isOneLayerEnrichment()) {
          this.selectedNodesNumber = 0;
          for (Node n : this.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {
            n.setEnrichedCurrentIteration(false);
          }

          this.currentEnrichedNodes.clear();
        }

        // Searching for nodes to be enriched, with the initial value of v:
        ArrayList<Node> selectedClouds = this.selectLargerErrorVerticesGlobalProblem();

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
            ArrayList<Node> selectedClouds2 = this.selectLargerErrorVerticesGlobalProblem();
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

        System.out.println("\nEnriching nodes with the following polynomial order:");

        // L = 1:
        if (this.isOneLayerEnrichment() || this.isTwoLayersEnrichment()) {

          this.enrichingCloudNodesMinimumOrderGlobalProblem(selectedCloudsChecked);

          this.selectedNodesList.add(this.selectedNodesNumber);

        }

        // L =0:
        else {
          this.enrichWithPolynomials(selectedCloudsChecked);
        }

        // Preparing the model:
        ((GlobalSetuperGfem) globalSetuper).setUpGlobalProblemAdaptivity();
        // -------------------------------------------------------------------
        this.solveEnrichedGlobalProblem();
        this.calculateStressIntensityFactorsGlobalModel();

        // Chamar sempre que resolver o primal pela segunda vez:
        this.zz_EnrichedGlobalProblem.clearErrorDOFS();
        this.calculateEnrichedGlobalProblemError();

        // this.printLatex(1);

        // SOLVING THE DUAL PROBLEM:
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        this.getSifsGratschBathe();

        this.calculateDualEnrichedGlobalProblemError();

        this.resetPrimalProblemKeys();

        // CALCULATING THE GOAL ORIENTED ERROR:
        double goalOrientedError = 0.0;
        try {

          goalOrientedError = this.calculateGoalOrientedEstimatedError();
          System.out.println("\n ZZ-BD:");
          System.out.println("GOAL ORIENTED (ZZ-BD) = " + goalOrientedError);
        } catch (Exception e) {
          e.printStackTrace();
        }

        this.printLatexGlobalProblem();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        this.resetPrimalProblemKeys();

        // -------------------------------------------------------------------
        // Storing the results of the current iteration:
        this.settingIterationResultsGlobalProblem();

        // Checking the global error again:
        stopGlobalError = this.checkGlobalErrorGlobalProblem();

        if (this.isOneLayerEnrichment() || this.isTwoLayersEnrichment()) {
          // Ao final da itera��o, atualizar o grau de cada n�:
          for (Node n : this.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {

            if (n.getPolyOrderCurrentIteration() != 0) {
              n.setPolynomialOrder(n.getPolyOrderCurrentIteration());
            }

          }
        }

        // repeat until the global error is achieved or the last iteration is
        // performed.
      } while (!stopGlobalError && iter < iterMax);

    }

  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param largerErrorVertices
   */
  public void enrichingCloudNodesMinimumOrderGlobalProblem(ArrayList<Node> largerErrorVertices) {

    for (Node largerErrorVertex : largerErrorVertices) {
      // Getting the cloud:

      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(largerErrorVertex);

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

      if (this.isTwoLayersEnrichment()) {

        ArrayList<Node> cloudNodes2 = new ArrayList<Node>();
        for (Node cloudNode2 : cloudNodes) {
          ArrayList<Element> cloud2 = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(cloudNode2);
          for (Element cloudElement2 : cloud2) {

            if (!cloud.contains(cloudElement2)) {
              cloud.add(cloudElement2);
            }

            for (ElementNode elmN2 : cloudElement2.getIncidence()) {
              Node cloudElementNode2 = elmN2.getNode();
              if (!cloudNodes2.contains(cloudElementNode2)) {
                cloudNodes2.add(cloudElementNode2);
              }
            }
          }

        }

        for (Node n2 : cloudNodes2) {
          if (!cloudNodes.contains(n2)) {
            cloudNodes.add(n2);
          }
        }
      }

      // Getting the minimum order of the cloud:
      int minOrder = this.getMinimumPolyOrder(cloud);

      // A ordem m�nima j� est� calculada. Vou enriquecer apenas os n�s que
      // possuem
      // essa ordem:

      // cloudNodes =
      // this.getGlobalLocalDataManager().getGlobalModel().getNodesList();
      for (Node node : cloudNodes) {
        int previousOrder = node.getPolynomialOrder();

        if (previousOrder == minOrder) {

          // Checar se o n� n�o foi enriquecido nessa mesma itera��o,
          // considerando outra nuvem
          if (minOrder < this.getMaxPolyOrder() && !node.isEnrichedCurrentIteration()) {

            // if(this.isStablePoly()) {
            // if(previousOrder == 0) {
            // this.enrichWithStablePolynomials(node, (2));
            // }else {
            // this.enrichWithStablePolynomials(node, (previousOrder + 1));
            // }
            //
            // }else {
            this.enrichWithPolynomials(node, (previousOrder + 1));
            // }

            node.setEnrichedCurrentIteration(true);
            this.currentEnrichedNodes.add(node);
          }
        }
      }

    }

  }

  public void startGoalOrientedCalculation() {

    if (this.getMode() == 3 && !this.isTracao()) {

      this.setkIErrorEstimation(true);
      this.setkIIErrorEstimation(false);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

      // -------------KII

      this.setkIErrorEstimation(false);
      this.setkIIErrorEstimation(true);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

    } else {
      this.setkIErrorEstimation(true);
      // MODE I:
      try {
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // GRATSCH AND BATHE TEST:
        this.getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        this.resetPrimalProblemKeys();
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    this.resetPrimalProblemKeys();
  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public double calculateGoalOrientedEstimatedError() throws Exception {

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
      for (int j = 0; j < localElements.size(); j++) {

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
          // The local element calls this method, with its natural
          // coordinates.
          globalElement.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
          IVector stresses = localElement.getPointDualInternalVariables(naturalCoordsSon);

          globalElement.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, true);
          IVector dualStresses = ((GFemElement) localElement).getPointDualInternalVariables(naturalCoordsSon);

          // 2) Getting the recovered stresses:

          IVector recoveredStresses = null;
          IVector dualRecoveredStresses = null;

          this.zz_EnrichedGlobalProblem.setDualProblem(false);
          globalElement.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
          recoveredStresses = this.zz_EnrichedGlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) globalElement, naturalCoordsFather, cartesianCoords);

          this.zz_EnrichedGlobalProblem.setDualProblem(true);
          globalElement.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, true);
          dualRecoveredStresses = this.zz_EnrichedGlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) globalElement, naturalCoordsFather, cartesianCoords);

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

      if (this.iskIErrorEstimation()) {
        globalElement.setElementValues(GFemElement.GOAL_ORIENTED_ERROR_KI, Math.sqrt(Math.abs(elementError)));

      } else {
        globalElement.setElementValues(GFemElement.GOAL_ORIENTED_ERROR_KII, Math.sqrt(Math.abs(elementError)));

      }

      // ((GFemElement)
      // globalElement).setGoalOrientedError(Math.sqrt(Math.abs(elementError)));

      DoublePointValues aux = new DoublePointValues();

      aux.addDoublePointValue(0, Math.sqrt(Math.abs(elementError)));

      for (ElementNode n : globalElement.getIncidence()) {
        // CORRIGIR AQUI KI E KII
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

  /**
   * Resets the keys to solve the primal problem again.
   */
  public void resetPrimalProblemKeys() {
    ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel()).setDualProblem(false);
    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();
    for (Element e : globalModel.getElementsList()) {
      ((GFemElement) e).setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
    }
  }

  /**
   * Calculates K using the equation of Gratsch and Bathe.
   */
  public void getSifsGratschBathe() {
    double k = 0.0;

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();
    for (Element dualGlobalElement : globalModel.getElementsList()) {
      ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement) dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
      for (Element localElement : localElements) {
        localElement.setElementValues("Teste", true);
        IVector kVector = localElement.getE();
        double kElement = kVector.getElement(0);
        k += kElement;
      }

    }

    System.out.println(" K (Gratsh e Bathe) =" + k);

    for (Element dualGlobalElement : globalModel.getElementsList()) {

      ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement) dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
      for (Element localElement : localElements) {
        localElement.setElementValues("Teste", false);
      }

    }
  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */

  public void printPropagationSteps() {

    // TRAÇÃO:

    for (int i = 0; i < this.getCrackPropagationSteps(); i++) {

      double kI = this.finalKilist.get(i);
      double goalOrientedKI = this.finalGoalOrientedGlobalKI.get(i);
      double relativeEstimatedError = this.finalEstimatedRelativeErrorsEnrGlobalProblem.get(i);
      int ngl = this.finalNglGlobal.get(i);

      double relativeEstimatedErrorLocal = this.finalEstimatedRelativeErrorsLocalProblem.get(i);
      int nglLocal = this.finalNglLocal.get(i);

      double a = this.finalAlist.get(i);
      double ab = this.finalAblist.get(i);

      System.out.println(a + " " + ab + " " + ngl + " " + nglLocal + " " + kI + " " + relativeEstimatedError + " " + relativeEstimatedErrorLocal + " " + goalOrientedKI);

    }

  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */

  public void printCyclesGoalOriented_Global() {

    // LINS 2019:

    if (this.isLins2019()) {

      // MODE 3:
      if (this.getMode() == 3 && !this.isTracao()) {

        // PRINTING KI
        for (int i = 0; i < this.getNumberOfCycles(); i++) {

          double kI = this.allkIGlobalProblem.get(i);

          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);
          double qEKI = (Math.sqrt(2.0 * Math.PI) - kI);

          double relativeExactError = this.getExactRelativeErrorsEnrGlobalProblem().get(i);

          double thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(i);
          double thetaLocal = this.effectivityIndexesLocalProblem.get(i);

          // GOAL ORIENTED KI:

          double goalOrientedKI = this.goalOrientedGlobalKI.get(i);

          int ngl = this.nglGlobal.get(i);
          int nglLocal = this.nglLocal.get(i);
          double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);
          System.out.println(ngl + " " + nglLocal + " " + kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " " + exactRelativeErrorLocalProblem + " " + thetaGlobal + " " + thetaLocal + " "
              + goalOrientedKI);
          // System.out.println(ngl + " " + kI + " " + qEKI + " " + kIerror + "
          // " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKI);

        }

        // PRINTING KII
        System.out.println(" ");
        System.out.println(" ");
        for (int i = 0; i < this.getNumberOfCycles(); i++) {

          double kII = this.allkIIGlobalProblem.get(i);

          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
          double qEKII = (Math.sqrt(2.0 * Math.PI) - kII);

          double relativeExactError = this.getExactRelativeErrorsEnrGlobalProblem().get(i);

          double thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(i);
          double thetaLocal = this.effectivityIndexesLocalProblem.get(i);

          // GOAL ORIENTED KI:

          double goalOrientedKII = this.goalOrientedGlobalKII.get(i);
          int ngl = this.nglGlobal.get(i);
          int nglLocal = this.nglLocal.get(i);
          double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);
          System.out.println(ngl + " " + nglLocal + " " + kII + " " + qEKII + " " + kIIerror + " " + relativeExactError + " " + exactRelativeErrorLocalProblem + " " + thetaGlobal + " " + thetaLocal
              + " " + goalOrientedKII);

          // System.out.println(ngl + " " + kII + " " + qEKII + " " + kIIerror +
          // " " + relativeExactError + " " + thetaGlobal + " " +
          // goalOrientedKII);

        }

        // for (int a = 0; a < this.exactRelativeErrorsLocalProblem.size(); a++)
        // {
        // double thetaLocal = this.effectivityIndexesLocalProblem.get(a);
        // double exactRelativeErrorLocalProblem =
        // this.exactRelativeErrorsLocalProblem.get(a);
        // int nglLocal = this.nglLocal.get(a);
        //
        // System.out.println(nglLocal + " " + thetaLocal + " " +
        // exactRelativeErrorLocalProblem);
        // }

      }// end of Mode 3

      // MODE 1:
      else if (this.getMode() == 1) {

        for (int i = 0; i < this.getNumberOfCycles(); i++) {

          double kI = this.allkIGlobalProblem.get(i);

          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);
          double qEKI = (Math.sqrt(2.0 * Math.PI) - kI);

          double relativeExactError = this.getExactRelativeErrorsEnrGlobalProblem().get(i);

          double thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(i);

          // GOAL ORIENTED KI:

          double goalOrientedKI = this.goalOrientedGlobalKI.get(i);

          // ADAP GLOBAL:
          if (this.isGlobalProblemAdaptivity() && !this.isLocalProblemAdaptivity()) {
            int ngl = this.nglGlobal.get(i);
            System.out.println(ngl + " " + kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKI);
          }
          // SEM ADAP:
          else if (!this.isGlobalProblemAdaptivity() && !this.isLocalProblemAdaptivity()) {
            System.out.println(kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKI);
          }
          // ADAP GLOBAL E LOCAL:
          else if (this.isGlobalProblemAdaptivity() && this.isLocalProblemAdaptivity()) {
            int ngl = this.nglGlobal.get(i);
            int nglLocal = this.nglLocal.get(i);
            double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);
            double effectivityIndexLocal = this.effectivityIndexesLocalProblem.get(i);
            System.out.println(nglLocal + " " + exactRelativeErrorLocalProblem + " " + effectivityIndexLocal + " " + ngl + " " + kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " "
                + thetaGlobal + " " + goalOrientedKI);
          }

          // ADAP LOCAL:
          else if (!this.isGlobalProblemAdaptivity() && this.isLocalProblemAdaptivity()) {
            int nglLocal = this.nglLocal.get(i);
            double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);
            double effectivityIndexLocal = this.effectivityIndexesLocalProblem.get(i);
            System.out.println(nglLocal + " " + exactRelativeErrorLocalProblem + " " + effectivityIndexLocal + " " + kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " " + thetaGlobal
                + " " + goalOrientedKI);
          }

        } // end of Mode 1
      }
      // MODE 2:

      else if (this.getMode() == 2) {

        for (int i = 0; i < this.getNumberOfCycles(); i++) {

          double kII = this.allkIIGlobalProblem.get(i);

          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
          double qEKII = (Math.sqrt(2.0 * Math.PI) - kII);

          double relativeExactError = this.getExactRelativeErrorsEnrGlobalProblem().get(i);

          double thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(i);

          // GOAL ORIENTED KI:

          double goalOrientedKII = this.goalOrientedGlobalKII.get(i);

          // ADAP GLOBAL:
          if (this.isGlobalProblemAdaptivity() && !this.isLocalProblemAdaptivity()) {
            int ngl = this.nglGlobal.get(i);
            System.out.println(ngl + " " + kII + " " + qEKII + " " + kIIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKII);
          }

          // SEM ADAP:
          else if (!this.isGlobalProblemAdaptivity() && !this.isLocalProblemAdaptivity()) {
            // int ngl = this.nglGlobal.get(i);
            // int nglLocal = this.nglLocal.get(i);
            // double exactRelativeErrorLocalProblem =
            // this.exactRelativeErrorsLocalProblem.get(i);
            // double effectivityIndexLocal =
            // this.effectivityIndexesLocalProblem.get(i);
            // System.out.println(nglLocal + " " +
            // exactRelativeErrorLocalProblem + " " + effectivityIndexLocal +
            // " " + ngl + " " + kI + " " + qEKI + " " + kIerror + " " +
            // relativeExactError + " "
            // + thetaGlobal + " " + goalOrientedKI);
            // System.out.println(ngl + " " + kI + " " + qEKI + " " + kIerror
            // + " " + relativeExactError + " " + thetaGlobal + " " +
            // goalOrientedKI);

            int nglLocal = this.nglLocal.get(i);
            double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            System.out.println(nglLocal + " " + exactRelativeErrorLocalProblem + " " + kII + " " + qEKII + " " + kIIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKII);
          }

          // ADAP GLOBAL E LOCAL:
          else if (this.isGlobalProblemAdaptivity() && this.isLocalProblemAdaptivity()) {
            int ngl = this.nglGlobal.get(i);
            int nglLocal = this.nglLocal.get(i);
            double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);
            System.out
                .println(nglLocal + " " + exactRelativeErrorLocalProblem + " " + ngl + " " + kII + " " + qEKII + " " + kIIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKII);
          }

          // ADAP LOCAL:
          else if (!this.isGlobalProblemAdaptivity() && this.isLocalProblemAdaptivity()) {
            int nglLocal = this.nglLocal.get(i);
            double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);
            // double effectivityIndexLocal =
            // this.effectivityIndexesLocalProblem.get(i);

            System.out.println(nglLocal + " " + exactRelativeErrorLocalProblem + " " + kII + " " + qEKII + " " + kIIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKII);
          }

        }
      } // end of Mode 2
    }// end of Lins2019

    else if (this.isCisalhamento()) {
      // PRINTING KI

      for (int i = 0; i < this.getNumberOfCycles(); i++) {

        double kI = this.allkIGlobalProblem.get(i);
        double relativeEstimatedError = this.getEstimatedRelativeErrorsEnrGlobalProblem().get(i);

        double qEKI = 34.124 - kI;
        double kIerror = qEKI / 34.124;

        double goalOrientedKI = this.goalOrientedGlobalKI.get(i);

        int ngl = this.nglGlobal.get(i);

        // if (this.isGlobalProblemAdaptivity() &&
        // !this.isLocalProblemAdaptivity()) {
        // System.out.println(ngl + " " + kI + " " + qEKI + " " + kIerror + " "
        // + relativeEstimatedError + " " + goalOrientedKI);
        //
        // } else if (this.isLocalProblemAdaptivity()) {

        double relativeEstimatedErrorLocal = this.getEstimatedRelativeErrorsLocalProblem().get(i);
        int nglLocal = this.nglLocal.get(i);
        System.out.println(ngl + " " + nglLocal + " " + kI + " " + qEKI + " " + kIerror + " " + relativeEstimatedError + " " + relativeEstimatedErrorLocal + " " + goalOrientedKI);

        // System.out.println(nglLocal + " " + relativeEstimatedErrorLocal + "
        // " + kI + " " + qEKI + " " + kIerror + " " + relativeEstimatedError
        // + " " + goalOrientedKI);

        // } else {
        // System.out.println(ngl + " " + kI + " " + qEKI + " " + kIerror + " "
        // + relativeEstimatedError + " " + " - " + goalOrientedKI);
        //
        // // System.out.println(nglGlobal + " " + kI + " " + qEKI + " " +
        // // kIerror + " " + relativeEstimatedError + " " + goalOrientedKI);
        //
        // }
      }

      // PRINTING KII
      System.out.println(" ");
      System.out.println(" ");
      for (int i = 0; i < this.getNumberOfCycles(); i++) {

        double kII = this.allkIIGlobalProblem.get(i);
        double relativeEstimatedError = this.getEstimatedRelativeErrorsEnrGlobalProblem().get(i);

        double qEKII = 4.5441 - kII;
        double kIIerror = qEKII / 4.5441;
        double goalOrientedKII = this.goalOrientedGlobalKII.get(i);

        int ngl = this.nglGlobal.get(i);

        // if (this.isGlobalProblemAdaptivity() &&
        // !this.isLocalProblemAdaptivity()) {
        // System.out.println(nglGlobal + " " + kII + " " + qEKII + " " +
        // kIIerror + " " + relativeEstimatedError + " " + goalOrientedKII);
        //
        // } else if (this.isLocalProblemAdaptivity()) {

        double relativeEstimatedErrorLocal = this.getEstimatedRelativeErrorsLocalProblem().get(i);
        int nglLocal = this.nglLocal.get(i);
        System.out.println(ngl + " " + nglLocal + " " + kII + " " + qEKII + " " + kIIerror + " " + relativeEstimatedError + " " + relativeEstimatedErrorLocal + " " + goalOrientedKII);

        // System.out.println(nglLocal + " " + relativeEstimatedErrorLocal + "
        // " + kII + " " + qEKII + " " + kIIerror + " " +
        // relativeEstimatedError + " " + goalOrientedKII);

        // } else {
        // System.out.println(ngl + " " + kII + " " + qEKII + " " + kIIerror + "
        // " + relativeEstimatedError + " " + " - " + goalOrientedKII);
        //
        // // System.out.println(nglGlobal + " " + kII + " " + qEKII + " " +
        // // kIIerror + " " + relativeEstimatedError + " " + goalOrientedKII);
        //
        // }

      }
    } // end of loop cisalhamento

    else {
      // TRAÇÃO:
      if (this.stepNumber == 0) {

        for (int i = 0; i < this.getNumberOfCycles(); i++) {
          double kI = this.allkIGlobalProblem.get(i);
          double goalOrientedKI = this.goalOrientedGlobalKI.get(i);
          double relativeEstimatedError = this.estimatedRelativeErrorsEnrGlobalProblem.get(i);
          int ngl = this.nglGlobal.get(i);

          double relativeEstimatedErrorLocal = this.getEstimatedRelativeErrorsLocalProblem().get(i);
          int nglLocal = this.nglLocal.get(i);

          // double a = this.finalAlist.get(i);
          // double ab = this.finalAblist.get(i);

          System.out.println(" " + " " + " " + " " + ngl + " " + nglLocal + " " + kI + " " + relativeEstimatedError + " " + relativeEstimatedErrorLocal + " " + goalOrientedKI);

          // double kI = this.allkIGlobalProblem.get(i);
          // double goalOrientedKI = this.goalOrientedGlobalKI.get(i);
          // double relativeEstimatedError =
          // this.getEstimatedRelativeErrorsEnrGlobalProblem().get(i);
          // int ngl = this.nglGlobal.get(i);
          //
          // double relativeEstimatedErrorLocal =
          // this.getEstimatedRelativeErrorsLocalProblem().get(i);
          // int nglLocal = this.nglLocal.get(i);
          //
          // double qEKI = 9.38125832 - kI;
          // double kIerror = qEKI / 9.38125832;
          //
          // System.out.println(ngl + " " + nglLocal + " " + kI + " " + qEKI + "
          // "
          // + kIerror + " " + relativeEstimatedErrorLocal + " " +
          // relativeEstimatedError + " " + goalOrientedKI);

        }
      }
    } // // end of loop TRAÇÃO

    // Validação norma energia local:
    // double fixedRegion =
    // this.exactRelativeErrorsCrackRegionLocalProblem.get(i);
    // double exactRelativefGlobalP =
    // this.getExactRelativeErrorsEnrGlobalProblem().get(i);
    //
    // double kI = this.allkIGlobalProblem.get(i);
    // double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 *
    // Math.PI);
    //
    // double kII = this.allkIIGlobalProblem.get(i);
    // double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 *
    // Math.PI);
    //
    // System.out.println(fixedRegion + " " + exactRelativefGlobalP + " " + kI
    // + " " + kIerror + " " + kII + " " + kIIerror);
    // }
    // } // end of Lins2019
    // if (this.isLins2019()) {
    //
    // double relativeExactError =
    // this.getExactRelativeErrorsEnrGlobalProblem().get(i);
    // double relativeEstError =
    // this.getEstimatedRelativeErrorsEnrGlobalProblem().get(i);
    // double thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(i);
    // double estErrorGlobal = estEnergyErrors.get(i);
    // double exactErrorGlobal = exactEnergyErrors.get(i);
    //
    // double relativeExactErrorLocal =
    // this.getExactRelativeErrorsLocalProblem().get(i);
    // double relativeEstErrorLocal =
    // this.getEstimatedRelativeErrorsLocalProblem().get(i);
    // double estErrorLocal = estEnergyErrorsLocal.get(i);
    // double exactErrorLocal = exactEnergyErrorsLocal.get(i);
    // double thetaLocal = this.effectivityIndexesLocalProblem.get(i);
    //
    // System.out.println(exactErrorLocal + " " + estErrorLocal + " " +
    // thetaLocal + " " + relativeExactErrorLocal + " " +
    // relativeEstErrorLocal + " " + exactErrorGlobal + " " + estErrorGlobal +
    // " "
    // + thetaGlobal + " " + relativeExactError + " " + relativeEstError);
    //
    // }

  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */

  public void printCycles() {

    for (int i = 0; i < this.getNumberOfCycles(); i++) {

      // LINS 2019:

      if (this.isLins2019()) {

        double kI = this.allkIGlobalProblem.get(i);

        double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

        double kII = this.allkIIGlobalProblem.get(i);
        double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

        double relativeExactError = this.getExactRelativeErrorsEnrGlobalProblem().get(i);

        double thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(i);

        int nglLocal = this.nglLocal.get(i);
        double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);
        double effectivityIndexLocal = this.effectivityIndexesLocalProblem.get(i);

        // MODE 3:
        if (this.getMode() == 3 && !this.isTracao()) {
          System.out.println(
              nglLocal + " " + exactRelativeErrorLocalProblem + " " + effectivityIndexLocal + " " + kI + " " + kIerror + " " + kII + " " + kIIerror + " " + relativeExactError + " " + thetaGlobal);

        }

        // MODE 1:
        else if (this.getMode() == 1) {
          System.out.println(nglLocal + " " + exactRelativeErrorLocalProblem + " " + effectivityIndexLocal + " " + kI + " " + kIerror + " " + relativeExactError + " " + thetaGlobal);
        } // end of Mode 1

        // MODE 2:

        else if (this.getMode() == 2) {
          System.out.println(nglLocal + " " + exactRelativeErrorLocalProblem + " " + effectivityIndexLocal + " " + kII + " " + kIIerror + " " + relativeExactError + " " + thetaGlobal);
        } // end of Mode 2
      } // end of Lins2019

      // else if (this.isCisalhamento()) {
      // // Tra��o:
      //
      // double k = 0.0;
      // double goalOrientedK = 0.0;
      // double qE = 0.0;
      // double kerror = 0.0;
      //
      // if (this.iskIErrorEstimation()) {
      // k = this.allkIGlobalProblem.get(i);
      // goalOrientedK = this.goalOrientedGlobalKI.get(i);
      // // qE = 34.0 - k;
      // // kerror = qE / 34.0;
      // } else {
      //
      // k = this.allkIIGlobalProblem.get(i);
      // goalOrientedK = this.goalOrientedGlobalKII.get(i);
      // // qE = 4.55 - k;
      // // kerror = qE / 4.55;
      // }
      //
      // double relativeEstimatedError =
      // this.getEstimatedRelativeErrorsEnrGlobalProblem().get(i);
      //
      // System.out.println(relativeEstimatedError + " " + k + " " + qE + " " +
      // kerror + " " + goalOrientedK);
      //
      // } else {
      // // Tra��o:
      // double kI = this.allkIGlobalProblem.get(i);
      // double goalOrientedKI = this.goalOrientedGlobalKI.get(i);
      // double relativeEstimatedError =
      // this.getEstimatedRelativeErrorsEnrGlobalProblem().get(i);
      //
      // double qEKI = 9.38125832 - kI;
      // double kIerror = qEKI / 9.38125832;
      //
      // System.out.println(kI + " " + qEKI + " " + kIerror + " " +
      // relativeEstimatedError + " " + goalOrientedKI);
      //
      // }

    } // // end of loop over cycles (i)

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

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */
  public void calculateStressIntensityFactorsLocalModel() {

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

    this.allkILocalProblem.add(sifs.get(0));
    this.allkIILocalProblem.add(sifs.get(1));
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

    if (((GFemModel) globalModel).isDualProblem()) {
      lastCrack.setIntegralRadiusMultiplier(2.0);
    }

    lastCrack.setIntegralRadiusMultiplier(this.getInteractIntegRadiusMultiplier());
    lastCrack.calculateStressIntensityFactors();

    // For simplicity, the sifs of the second crack tip will be used for the
    // convergence analysis
    // (even for double crack tip):
    sifs = lastCrack.getSifsSecondCrackTip();

    // If the crack has two tips - the SIFs of the penultimate crack segment
    // needs
    // to be calculated
    if (this.stepNumber > 0 && this.singleOrDoubleCrackTip == 2) {
      NewLefmCrackGrowthByGfem penultimateCrack = allCracks.get(allCracks.size() - 2);
      penultimateCrack.calculateStressIntensityFactors();
    }

    if (!((GFemModel) globalModel).isDualProblem()) {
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
    } else {
      ((GFemModel) globalModel).setDualkI(sifs.get(0));
      ((GFemModel) globalModel).setDualkII(sifs.get(1));
    }

    System.out.println("\nSIFs calculated in the enriched global problem:");
    System.out.println("kI (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(0) + "\nkII (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(1));

    // Voltando para o local:
    lastCrack.setEvaluationModel("Local");

  }

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveGlobalProblem() {

    if (this.iscNCalculation()) {
      this.globalSolverType = 1;
    }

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

      // System.out.println("\n Number of enrichments per node:");
      // for(Node n: localModel.getNodesList()) {
      // ArrayList<EnrichmentType> enr =
      // n.getArrayNodeValues(Node.ENRICHMENT_TYPE);
      //
      // if(!enr.isEmpty()) {
      // System.out.println(n.getLabel() + " " + enr.size());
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

    this.nglLocal.add(((SteadyState) localSolution).getNgl());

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

    ArrayList<NewLefmCrackGrowthByGfem> cracksList = ((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack();
    ((GFemModel) globalModel).setDiscontinuitiesNewLefmCrack(cracksList);

    for (NewLefmCrackGrowthByGfem crack : ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack()) {
      crack.setBuildNotch(false);
    }
    try {
      globalSolution.execute();
    } catch (Exception e) {
      e.printStackTrace();
    }
    if (this.isWriteOutputFile()) {
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);
    }

    this.nglGlobal.add(((SteadyState) globalSolution).getNgl());

    // this.calculateEnrichedGlobalProblemError();

  }

  public void solveDualEnrichedGlobalProblem() {

    System.out.println("\n***** Solving DUAL Enriched Global Problem *****");
    ((GlobalSetuperGfem) this.globalSetuper).setUpDualEnrichedGlobalProblem();

    IMatrix cuu = ((SteadyState) this.globalSolution).getCuu();
    IVector dualEp = this.globalAssembler.getEp();

    LinearEquationSystems sel = new LinearEquationSystems();
    sel.setBVector(dualEp);
    sel.setAMatrix(cuu);

    if (this.globalSolverType == 1) {

      IVector wV = sel.babuskaSolverWithPccgDiag(cuu, dualEp);
      sel.setXVector(wV);

    } else {
      double[] w = new double[dualEp.getSize()];
      w = ((SparseMatrix) cuu).babuskaSparseSolver(dualEp.getVector(), w);
      sel.setXVector(new IVector(w));
    }

    // Storing the nodal parameters of the recovered solution:
    this.setXuDualProblem(sel.getXVector());

  }

  /**
   * Sets the state variabels of the dual problem.
   * 
   * @author Gabriela Fonseca
   * @param x a vector with the state variables
   */
  public void setXuDualProblem(IVector x) {

    Node node;

    ListIterator<Node> nodes = this.getGlobalLocalDataManager().getGlobalModel().getNodesList().listIterator();

    while (nodes.hasNext()) {

      node = nodes.next();

      ArrayList<Double> tempStateVariable = new ArrayList<Double>();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          tempStateVariable.add(x.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        } else if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          tempStateVariable.add(0.0);
        }

      }

      node.getNodeValues(Node.DUAL_PROBLEM_STATE_VARIABLES).setPointValueAsDouble(tempStateVariable);

    }
  }

  /**
   * Estimates the error in the global problem using the ZZ-BD error estimator.
   */
  public void calculateGlobalProblemError() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.zz_GlobalProblem = new ZZBDErrorEstimator((GFemModel) globalModel, 201);

    if (this.isLins2019()) {
      this.zz_GlobalProblem.setAsymptoticProblem(true);
      globalModel.setAsymptoticProblem(true);
    }

    try {
      this.zz_GlobalProblem.calculateError();
    } catch (Exception e) {
      e.printStackTrace();
    }

    double estError = zz_GlobalProblem.getGlobalEstError();
    this.globalLocalDataManager.setGlobalProblemEstError(estError);

  }

  public void calculateGlobalProblemErrorSPR() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.spr_GlobalProblem = new SPRErrorEstimator((GFemModel) globalModel, 201);

    if (this.isLins2019()) {
      this.spr_GlobalProblem.setAsymptoticProblem(true);
      globalModel.setAsymptoticProblem(true);
    }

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

    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);
    localModel.setEnergyNormErrorEstimation(true);

    this.zz_LocalProblem = new ZZBDErrorEstimator((GFemModel) localModel, 201);

    if (this.isLins2019()) {
      this.zz_LocalProblem.setAsymptoticProblem(true);
      localModel.setAsymptoticProblem(true);
    }

    try {
      this.zz_LocalProblem.calculateError();
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (this.isCoupledAdaptivity()) {
      this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {
        this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());

        this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());

        this.estEnergyErrorsLocal.add(this.zz_LocalProblem.getGlobalEstError());
        this.exactEnergyErrorsLocal.add(this.zz_LocalProblem.getGlobalExactError());
      }
    }

  }

  /**
   * Estimates de error in the global problem using the ZZ-BD error estimator.
   */
  public void calculateEnrichedGlobalProblemError() {
    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.zz_EnrichedGlobalProblem = new ZZBDErrorEstimator(globalModel, 201);

    this.zz_EnrichedGlobalProblem.setEnrichedGlobalProblem(true);

    this.zz_EnrichedGlobalProblem.setNodesEnrichedWithGL(this.getGlobalEnrichedNodes());

    if (this.isLins2019()) {
      this.zz_EnrichedGlobalProblem.setAsymptoticProblem(true);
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

    try {

      // double globalExactNorms[] =
      // this.zz_EnrichedGlobalProblem.getGlobalExactEnergyNormErrorAndSolutionNorm();
      // System.out.println("EXACT GLOBAL ERROR = " + globalExactNorms[0]);
      // this.zz_EnrichedGlobalProblem.setGlobalExactError(globalExactNorms[0]);
      // this.zz_EnrichedGlobalProblem.setGlobalExactSolutionNorm(globalExactNorms[1]);

      this.zz_EnrichedGlobalProblem.calculateError();

      this.globalLocalDataManager.setGlobalProblemEstError(this.zz_EnrichedGlobalProblem.getGlobalEstError());

      this.estimatedRelativeErrorsEnrGlobalProblem.add(this.zz_EnrichedGlobalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {

        this.exactRelativeErrorsEnrGlobalProblem.add(this.zz_EnrichedGlobalProblem.getRelativeExactError());
        this.effectivityIndexesEnrGlobalProblem.add(zz_EnrichedGlobalProblem.getEffectivityIndex());

        this.estEnergyErrors.add(this.zz_EnrichedGlobalProblem.getGlobalEstError());
        this.exactEnergyErrors.add(this.zz_EnrichedGlobalProblem.getGlobalExactError());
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

  public void calculateEnrichedGlobalProblemErrorSPR() {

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
    try {

      this.spr_EnrichedGlobalProblem.calculateError();

      this.globalLocalDataManager.setGlobalProblemEstError(this.spr_EnrichedGlobalProblem.getGlobalEstError());

      this.estimatedRelativeErrorsEnrGlobalProblem.add(this.spr_EnrichedGlobalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {

        this.exactRelativeErrorsEnrGlobalProblem.add(this.spr_EnrichedGlobalProblem.getRelativeExactError());
        this.effectivityIndexesEnrGlobalProblem.add(spr_EnrichedGlobalProblem.getEffectivityIndex());
      }

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public void calculateDualEnrichedGlobalProblemError() {

    this.zz_EnrichedGlobalProblem.setDualProblem(true);
    try {
      this.zz_EnrichedGlobalProblem.calculateError();
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

    // GFemModel globalModel = (GFemModel)
    // globalLocalDataManager.getGlobalModel();
    //
    // this.zz_DualEnrichedGlobalProblem = new ZZBDErrorEstimator((GFemModel)
    // globalModel, 201);
    // this.zz_DualEnrichedGlobalProblem.setDualProblem(true);
    //
    // this.zz_DualEnrichedGlobalProblem.setEnrichedGlobalProblem(true);
    //
    // this.zz_DualEnrichedGlobalProblem.setNodesEnrichedWithGL(this.getGlobalEnrichedNodes());
    //
    // if (this.isLins2019()) {
    // this.zz_DualEnrichedGlobalProblem.setAsymptoticProblem(true);
    // }
    //
    // this.zz_DualEnrichedGlobalProblem.setaD_xx(this.zz_EnrichedGlobalProblem.getaD_xx());
    // this.zz_DualEnrichedGlobalProblem.setaD_yy(this.zz_EnrichedGlobalProblem.getaD_yy());
    // this.zz_DualEnrichedGlobalProblem.setaD_xy(this.zz_EnrichedGlobalProblem.getaD_xy());
    //
    // // Busco a trinca existente no problema local:
    // // Por enquanto, apenas 1 segmento
    //
    // if (!((GFemModel)
    // this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().isEmpty())
    // {
    // CrackErrorEstimation crackEnrGlobalProblem = new
    // CrackErrorEstimation(((GFemModel)
    // this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().get(0),
    // globalModel);
    //
    // // Adiciono no modelo global enriquecido
    // ArrayList<CrackErrorEstimation> crackslist = new
    // ArrayList<CrackErrorEstimation>();
    // crackslist.add(crackEnrGlobalProblem);
    // ((GFemModel) globalModel).setCrackErrorEstimation(crackslist);
    //
    // }
    //
    // try {
    //
    // this.zz_DualEnrichedGlobalProblem.calculateError();
    //
    // } catch (Exception e) {
    // e.printStackTrace();
    // }

  }

  public void calculateDualEnrichedGlobalProblemErrorSPR() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();

    this.spr_DualEnrichedGlobalProblem = new SPRErrorEstimator((GFemModel) globalModel, 201);
    this.spr_DualEnrichedGlobalProblem.setDualProblem(true);

    this.spr_DualEnrichedGlobalProblem.setEnrichedGlobalProblem(true);

    if (this.isLins2019()) {
      this.spr_DualEnrichedGlobalProblem.setAsymptoticProblem(true);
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

  }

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

    this.calculateStressIntensityFactorsLocalModel();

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
      this.printLatexLocalProblem();
    }

    if (this.isCrackFunctionsAdaptivity()) {
      this.localProblemAdaptivityFirstCrackSingleSolve();

    } else {
      this.localProblemAdaptivitySingleSolve();

    }

    if (this.isLatexFigures()) {
      this.printLatexLocalProblem();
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

    this.calculateStressIntensityFactorsGlobalModel();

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

        this.calculateStressIntensityFactorsLocalModel();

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
          this.printLatexLocalProblem();
        }

        this.currentNodesPolyOrderLocalModel.clear();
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

        this.calculateStressIntensityFactorsGlobalModel();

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

    this.calculateStressIntensityFactorsLocalModel();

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
      this.printLatexLocalProblem();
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

    this.calculateStressIntensityFactorsGlobalModel();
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

        this.calculateStressIntensityFactorsLocalModel();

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
          this.printLatexLocalProblem();
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        this.calculateStressIntensityFactorsGlobalModel();
        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    if (!this.isTransferExactStresses()) {
      this.printCyclesResults();

    }
  }

  /**
   * This method triggers adaptivity procedure in the local problem based on the
   * estimated error in the energy norm.
   * 
   * @author Gabriela Fonseca
   */
  public void localProblemAdaptivity() {

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");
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

        this.calculateStressIntensityFactorsLocalModel();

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

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // if (!this.isAdaptiveLocalDomain()) {
    // Aqui, eu posso zerar as listas de n�s enriquecidos, pois o modelo local
    // segue o mesmo
    // e o enriquecimento j� � cumulativo
    this.initEnrichedNodesList();
    // }

    // Creating the polynomial enrichments:
    ((LocalSetuperGfem) this.localSetuper).createPolynomialEnrichments();

    boolean stopPolyOrder = false;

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

    if (this.cycleNumber != 0) {
      selectedCloudsChecked = this.checkPolyOrder(selectedClouds);
    } else {

      selectedCloudsChecked = selectedClouds;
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

        if (this.cycleNumber != 0) {

          selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);
        } else {

          selectedCloudsChecked2 = selectedClouds2;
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

  public void localProblemAdaptivityOnlyCrackSingleSolve() {

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // if (!this.isAdaptiveLocalDomain()) {
    // Aqui, eu posso zerar as listas de n�s enriquecidos, pois o modelo local
    // segue o mesmo
    // e o enriquecimento j� � cumulativo
    this.initEnrichedNodesList();
    // }

    if (this.isOneLayerEnrichment()) {
      this.selectedNodes = 0;
      for (Node n : localModel.getNodesList()) {
        n.setEnrichedCurrentIteration(false);
      }
    }

    // Searching for nodes to be enriched, with the initial value of v:
    ArrayList<Node> selectedClouds = this.selectLargerErrorVertices();

    ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

    selectedCloudsChecked = selectedClouds;

    // Printing the clouds:
    System.out.println("\nSelected clouds - largest errors:" + selectedCloudsChecked.size());
    // for (Node n : selectedCloudsChecked) {
    // System.out.println(n.getLabel());
    // }

    if (this.isOneLayerEnrichment()) {
      ArrayList<Node> newNodeslist = this.addAditionalLayer(selectedCloudsChecked);

      newNodeslist = this.checkCrackFunctionsEnrichment(newNodeslist);

      ArrayList<Node> newNodeslist2 = new ArrayList<Node>();
      ArrayList<Vertex> boundaryNodes = this.getGlobalLocalDataManager().getModelBoundaryVertices(localModel);

      for (Node node : newNodeslist) {
        int cont = 0;
        for (Vertex v : boundaryNodes) {
          if (v.getCoords().isTheSame(node.getPoint())) {
            cont++;
            break;
          }
        }

        if (cont == 0) {
          newNodeslist2.add(node);
        }

      }
      this.saveNodesToBeEnriched_Crack(newNodeslist2);
      this.selectedNodesList.add(newNodeslist2.size());
    }

  }

  public void localProblemAdaptivityOnlyCrackUncoupled() {
    // ((GlobalSetuperGfem) globalSetuper).setStep2();
    // ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
    // if (this.isStableGlobalLocalEnrichment()) {
    // ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
    // }

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    this.initEnrichedNodesList();

    int iterMax = this.getIterMax();

    int iter = 0;

    do {
      iter++;
      System.out.println("\n\n ********************** ITERATION NUMBER " + iter + " **********************");

      // Cleaning some variables from the previous iteration:
      if (this.isOneLayerEnrichment()) {
        this.selectedNodesNumber = 0;
        for (Node n : this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList()) {
          n.setEnrichedCurrentIteration(false);
        }

        this.currentEnrichedNodes.clear();
      }

      // Searching for nodes to be enriched, with the initial value of v:
      ArrayList<Node> selectedClouds = this.selectLargerErrorVertices();

      ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

      selectedCloudsChecked = selectedClouds;

      // Printing the clouds:
      System.out.println("\nSelected clouds - largest errors:");
      for (Node n : selectedCloudsChecked) {
        System.out.println(n.getLabel());
      }

      System.out.println("Selecting nodes with crack functions:");
      ArrayList<Node> newNodeslist = this.addAditionalLayer(selectedCloudsChecked);

      newNodeslist = this.checkCrackFunctionsEnrichment(newNodeslist);

      ArrayList<Node> newNodeslist2 = new ArrayList<Node>();
      System.out.println("Removing boundary nodes...");
      ArrayList<Vertex> boundaryNodes = this.getGlobalLocalDataManager().getModelBoundaryVertices(localModel);

      for (Node node : newNodeslist) {
        int cont = 0;
        for (Vertex v : boundaryNodes) {
          if (v.getCoords().isTheSame(node.getPoint())) {
            cont++;
            break;
          }
        }

        if (cont == 0) {
          newNodeslist2.add(node);
        }

      }

      this.enrichWithCrackFunctions(newNodeslist2);

      ((LocalSetuperGfem) localSetuper).removeDegenerations();
      this.solveLocalProblem();
      this.calculateLocalProblemError();

      this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {
        this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());

        this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());

        this.estEnergyErrorsLocal.add(this.zz_LocalProblem.getGlobalEstError());
        this.exactEnergyErrorsLocal.add(this.zz_LocalProblem.getGlobalExactError());
      }

      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      this.printLatexLocalProblem();

    } while (iter < iterMax);

  }

  public void localProblemAdaptivityOnlyCrackUncoupledLastCycle() {
    ((GlobalSetuperGfem) globalSetuper).setStep2();
    ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
    if (this.isStableGlobalLocalEnrichment()) {
      ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
    }

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    this.initEnrichedNodesList();

    int iterMax = this.getIterMax();

    int iter = 0;

    do {
      iter++;
      System.out.println("\n\n ********************** ITERATION NUMBER " + iter + " **********************");

      // Cleaning some variables from the previous iteration:
      if (this.isOneLayerEnrichment()) {
        this.selectedNodesNumber = 0;
        for (Node n : this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList()) {
          n.setEnrichedCurrentIteration(false);
        }

        this.currentEnrichedNodes.clear();
      }

      // Searching for nodes to be enriched, with the initial value of v:
      ArrayList<Node> selectedClouds = this.selectLargerErrorVertices();

      ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

      selectedCloudsChecked = selectedClouds;

      // Printing the clouds:
      System.out.println("\nSelected clouds - largest errors:");
      for (Node n : selectedCloudsChecked) {
        System.out.println(n.getLabel());
      }

      System.out.println("Selecting nodes with crack functions:");
      ArrayList<Node> newNodeslist = this.addAditionalLayer(selectedCloudsChecked);

      newNodeslist = this.checkCrackFunctionsEnrichment(newNodeslist);

      ArrayList<Node> newNodeslist2 = new ArrayList<Node>();
      ArrayList<Vertex> boundaryNodes = this.getGlobalLocalDataManager().getModelBoundaryVertices(localModel);

      for (Node node : newNodeslist) {
        int cont = 0;
        for (Vertex v : boundaryNodes) {
          if (v.getCoords().isTheSame(node.getPoint())) {
            cont++;
            break;
          }
        }

        if (cont == 0) {
          newNodeslist2.add(node);
        }

      }

      this.enrichWithCrackFunctions(newNodeslist2);

      ((LocalSetuperGfem) localSetuper).removeDegenerations();
      this.solveLocalProblem();
      this.calculateLocalProblemError();

      this.printLatexLocalProblem();

    } while (iter < iterMax);

    this.solveEnrichedGlobalProblem();

    // SIFs:
    this.calculateStressIntensityFactorsGlobalModel();

    this.calculateEnrichedGlobalProblemError();

    // SOLVING THE DUAL PROBLEM:

    if (this.getMode() == 3 && !this.isTracao()) {

      this.setkIErrorEstimation(true);
      this.setkIIErrorEstimation(false);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

      // -------------KII

      this.setkIErrorEstimation(false);
      this.setkIIErrorEstimation(true);

      try {
        this.solveDualEnrichedGlobalProblem();
      } catch (Exception e) {
        e.printStackTrace();
      }

      // GRATSCH AND BATHE TEST:
      this.getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      this.resetPrimalProblemKeys();
      try {
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }

    } else {
      this.setkIErrorEstimation(true);
      // MODE I:
      try {
        try {
          this.solveDualEnrichedGlobalProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // GRATSCH AND BATHE TEST:
        this.getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        this.resetPrimalProblemKeys();
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    if (this.isLatexFigures()) {
      this.printLatexGlobalProblem();
    }

    this.resetPrimalProblemKeys();

  }

  public void localProblemAdaptivitySingleSolve() {

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // if (!this.isAdaptiveLocalDomain()) {
    // Aqui, eu posso zerar as listas de n�s enriquecidos, pois o modelo local
    // segue o mesmo
    // e o enriquecimento j� � cumulativo
    this.initEnrichedNodesList();
    // }

    // Creating the polynomial enrichments:
    ((LocalSetuperGfem) this.localSetuper).createPolynomialEnrichments();

    boolean stopPolyOrder = false;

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

        if (this.cycleNumber != 0) {

          selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);
        } else {

          selectedCloudsChecked2 = selectedClouds2;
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

    // L = 1:
    if (this.isOneLayerEnrichment()) {

      if (this.isMinOrder()) {
        this.saveCloudNodesToBeEnrichedMinimumOrder(selectedCloudsChecked);
        this.selectedNodesList.add(this.selectedNodes);
      }

    } else {
      // L=0:
      for (Node node : selectedCloudsChecked) {
        int previousOrder = node.getPolynomialOrder();
        this.saveNodesToBeEnrichedLocalModel(node, (previousOrder + 1));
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
    // ESTÁ SEMPRE ENRIQUECENDO COM CRACK 1 E 2!

    this.selectedNodesList.add(nodesList.size());

    System.out.println("\n......................Enriching new nodes with crack functions! ");
    System.out.println("Number of nodes = " + nodesList.size());

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // Creating the crack enrichments:

    NewLefmCrackGrowthByGfem crack = ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().get(((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().size() - 1);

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
    // System.out.println("Enriching new nodes:");

    // ESTÁ SEMPRE ENRIQUECENDO COM MODOS 1 E 2!
    // System.out.println("Node " + node.getLabel() + " enriching with crack");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // Creating the crack enrichments:

    NewLefmCrackGrowthByGfem crack = ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().get(((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().size() - 1);
    // System.out.println("crack tip = " + crack.getLastPoint().getX());
    // Used in "enrichWithBranchFunctions()" - ZZBDErrorEstimator:

    if (!crack.getEnrichedNodesByCrackEnrLastPoint().contains(node)) {
      crack.getEnrichedNodesByCrackEnrLastPoint().add(node);
    }

    CrackEnrichmentMode1 enrichmentCrack1LastPoint = crack.getEnrichmentCrack1LastPoint();
    CrackEnrichmentMode2 enrichmentCrack2LastPoint = crack.getEnrichmentCrack2LastPoint();

    StableEnrichmentType enrichmentCrack1LastPointStable = crack.getStableEnrichmentCrack1LastPoint();
    StableEnrichmentType enrichmentCrack2LastPointStable = crack.getStableEnrichmentCrack2LastPoint();

    ArrayList<String> dofLabels = localModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();

    // Changing the integration order:
    // ArrayList<Element> cloud = ((LocalSetuperGfem)
    // this.localSetuper).getLocalNodeCloud(node);
    // int[] integrationOrder = { 10, 10, 0 };
    // for (Element e : cloud) {
    // ((ParametricElement) e).setIntegrationOrder(integrationOrder);
    // }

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
    // System.out.println("Max error = " + maxCloudError);

    // The enrichment controller parameter:
    double v = this.getEnrichmentController();

    // The selection criterion:
    double indicatorTol = v * maxCloudError;

    // The list of nodes to be enriched:
    ArrayList<Node> largerErrorVertices = new ArrayList<Node>();

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    System.out.println("Selecting nodes: indicator tolerance = " + indicatorTol);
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

  public ArrayList<Node> selectLargerErrorVerticesGlobalProblem() {

    // The maximum cloud error:
    double maxCloudError = 0.0;
    if (this.isGlobalGoAdaptivity()) {
      maxCloudError = ((GlobalSetuperGfem) this.globalSetuper).getMaxCloudGoalOrientedError();

    } else {
      maxCloudError = this.zz_EnrichedGlobalProblem.getMaxCloudEstError();
    }

    System.out.println("Max error = " + maxCloudError);

    // The enrichment controller parameter:
    double v = this.getEnrichmentController();

    // The selection criterion:
    double indicatorTol = v * maxCloudError;

    // The list of nodes to be enriched:
    ArrayList<Node> largerErrorVertices = new ArrayList<Node>();

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    System.out.println("\n Selecting nodes: indicator tolerance = " + indicatorTol);
    for (Node node : globalModel.getNodesList()) {
      // The cloud error:
      double cloudError = 0.0;
      if (this.isGlobalGoAdaptivity()) {
        cloudError = node.getCloudGoalOrientedError();
      } else {
        cloudError = node.getCloudError();
      }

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
    this.setCurrentNodesPolyOrderLocalModel(new ArrayList<Integer>(numberOfNodes));
    this.setCurrentNodesCrackFunctions(new ArrayList<Boolean>(numberOfNodes));

    // Inicializando as listas:
    for (int i = 0; i < numberOfNodes; i++) {
      this.getCurrentNodesPolyOrderLocalModel().add(0);
      this.getCurrentNodesCrackFunctions().add(false);
    }
  }

  public void initEnrichedNodesListGlobalModel() {

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();
    ArrayList<Node> nodesList = globalModel.getNodesList();

    int numberOfNodes = nodesList.size();
    // Criando as listas:
    this.setCurrentNodesPolyOrderGlobalModel(new ArrayList<Integer>(numberOfNodes));

    // Inicializando as listas:
    for (int i = 0; i < numberOfNodes; i++) {
      this.getCurrentNodesPolyOrderGlobalModel().add(0);
    }
  }

  public void saveNodesToBeEnriched_Crack(ArrayList<Node> nodesToBeEnriched) {
    System.out.println("Saving adaptive crack enrichments in the following nodes:" + nodesToBeEnriched.size());

    for (int a = 0; a < nodesToBeEnriched.size(); a++) {
      Node node = nodesToBeEnriched.get(a);

      // System.out.println(node.getLabel());
      IPoint3d point = node.getPoint();
      this.getCurrentPointsCrackFunctions().add(point);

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

  public void saveCloudNodesToBeEnrichedMinimumOrderGlobalProblem(ArrayList<Node> largerErrorVertices) {
    System.out.println("Saving the adaptive enrichments...");

    for (Node largerErrorVertex : largerErrorVertices) {
      // Getting the cloud:
      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(largerErrorVertex);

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
            this.saveNodesToBeEnrichedGlobalModel(node, (previousOrder + 1));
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

    this.getCurrentNodesPolyOrderLocalModel().set(position, order);
    System.out.println("Node " + node.getLabel() + ", order = " + order);

  }

  public void saveNodesToBeEnrichedGlobalModel(Node node, int order) {

    String label = node.getLabel();
    int position = Integer.parseInt(label);
    position = position - 1;

    this.getCurrentNodesPolyOrderGlobalModel().set(position, order);
    System.out.println("Node " + node.getLabel() + ", order = " + order);

  }

  public void saveNodesToBeEnrichedLocalModel(Node node, int order) {

    String label = node.getLabel();
    int position = Integer.parseInt(label);
    position = position - 1;

    this.getCurrentNodesPolyOrderLocalModel().set(position, order);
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
            this.getCurrentNodesPolyOrderLocalModel().set(a, order);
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
    System.out.println("\nEnriching nodes from the previous cycle:");

    ArrayList<Node> currentNodesList = this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList();

    if (this.isOnlyCrackAdaptivity()) {
      int cont = 0;
      ArrayList<IPoint3d> previousCrackFunctionsPoints = this.getCurrentPointsCrackFunctions();

      if (!previousCrackFunctionsPoints.isEmpty()) {
        for (IPoint3d point : previousCrackFunctionsPoints) {
          for (Node node : currentNodesList) {
            if (node.getPoint().isTheSame(point)) {

              if (this.checkCrackFunctionsEnrichment(node) == false) {
                this.enrichWithCrackFunctions(node);
                // System.out.println(node.getLabel());
                cont++;
                break;
              }

            }
          }
        }

        System.out.println("Number of nodes = " + cont);
      }
    } else {
      ArrayList<Integer> previousPolyOrders = this.getCurrentNodesPolyOrderLocalModel();

      for (int i = 0; i < previousPolyOrders.size(); i++) {

        int previousOrder = previousPolyOrders.get(i);

        if (previousOrder != 0) {
          this.enrichWithPolynomials(currentNodesList.get(i), previousOrder);
          // System.out.println("Node " + currentNodesList.get(i).getLabel() +
          // ", order = " + previousOrder);
        }

      }
    }

  }

  public void addAdaptiveEnrichmentsFromPreviousCycleGlobalModel() {
    System.out.println("\nEnriching nodes from the previous cycle...");

    ArrayList<Node> currentNodesList = this.getGlobalLocalDataManager().getGlobalModel().getNodesList();

    ArrayList<Integer> previousPolyOrders = this.getCurrentNodesPolyOrderGlobalModel();

    for (int i = 0; i < previousPolyOrders.size(); i++) {

      int previousOrder = previousPolyOrders.get(i);

      if (previousOrder != 0) {
        this.enrichWithPolynomials(currentNodesList.get(i), previousOrder);
        // System.out.println("Node " + currentNodesList.get(i).getLabel() + ",
        // order = " + previousOrder);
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

    System.out.println("Checking previous crack functions...");

    ArrayList<Node> newNodesList = new ArrayList<Node>();

    for (Node node : nodesList) {
      int cont = 0;

      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichmentType.isEmpty()) {

        for (EnrichmentType enrich : previousEnrichmentType) {

          if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2 || enrich instanceof DiscontinuousEnrichment) {
            cont++;
          } else if (enrich instanceof StableEnrichmentType) {

            if (((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode1 || ((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode2
                || ((StableEnrichmentType) enrich).getEnrich() instanceof DiscontinuousEnrichment) {
              cont++;
            }
          }
        }
      }

      if (cont == 0) {
        newNodesList.add(node);
        // System.out.println("Node " + node.getLabel());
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

        if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2 || enrich instanceof DiscontinuousEnrichment) {
          cont++;
          break;
        } else if (enrich instanceof StableEnrichmentType) {

          if (((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode1 || ((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode2
              || ((StableEnrichmentType) enrich).getEnrich() instanceof DiscontinuousEnrichment) {
            cont++;
            break;
          }
        }
      }
    }

    if (cont != 0) {
      isEnriched = true;
      // System.out.println("Node " + node.getLabel());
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
   * This method checks whether global error tolerance has been achieved. Used
   * in the local problem adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public boolean checkGlobalErrorGlobalProblem() {
    System.out.println("\n ------ Checking the global error ---------- ");

    boolean stop = false;

    double globalError = this.zz_EnrichedGlobalProblem.getGlobalEstError();
    System.out.println("Global error = " + globalError);

    double solutionNorm = 0.0;
    try {
      solutionNorm = this.zz_EnrichedGlobalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getGlobalModel().getElementsList());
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
    System.out.println("Adding one layer: L=1...");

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

    this.calculateStressIntensityFactorsLocalModel();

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

        this.calculateStressIntensityFactorsLocalModel();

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

  public void clearLists() {
    this.allkIGlobalProblem.clear();
    this.allkIIGlobalProblem.clear();
    this.estimatedRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedRelativeErrorsLocalProblem.clear();
    this.nglGlobal.clear();
    this.nglLocal.clear();
    this.goalOrientedGlobalKI.clear();
    this.goalOrientedGlobalKII.clear();
  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveGlobalLocalCycles() {

    // THE FIRST CYCLE

    this.clearLists();
    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {
      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

      if (this.isStableGlobalLocalEnrichment()) {
        ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
      }

    }

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();

    this.setInitialPolyOrder();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();
    this.calculateLocalProblemError();

    if (this.isLocalProblemAdaptivity()) {
      if (this.isCrackFunctionsAdaptivity()) {
        this.localProblemAdaptivityFirstCrackSingleSolve();

      } else if (this.isOnlyCrackAdaptivity()) {
        this.localProblemAdaptivityOnlyCrackSingleSolve();
      } else {
        this.localProblemAdaptivitySingleSolve();

      }
    }

    if (this.isLatexFigures()) {
      this.printLatexLocalProblem();
    }
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    // SIFs:
    this.calculateStressIntensityFactorsGlobalModel();

    this.calculateEnrichedGlobalProblemError();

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
        ((GlobalSetuperGfem) globalSetuper).setStep2();
        ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
        ((LocalSetuperGfem) localSetuper).removeDegenerations();

        if (this.isStableGlobalLocalEnrichment()) {
          ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
        }

        if (this.isAdaptiveLocalDomain()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          ((LocalSetuperGfem) localSetuper).addInitialNotch();

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM

        this.solveLocalProblem();
        this.calculateLocalProblemError();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();

        // SIFs:
        this.calculateStressIntensityFactorsGlobalModel();

        this.calculateEnrichedGlobalProblemError();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    this.finalEstimatedRelativeErrorsLocalProblem.add(this.estimatedRelativeErrorsLocalProblem.get(estimatedRelativeErrorsLocalProblem.size() - 1));
    this.finalEstimatedRelativeErrorsEnrGlobalProblem.add(this.estimatedRelativeErrorsLocalProblem.get(estimatedRelativeErrorsLocalProblem.size() - 1));
    this.finalGoalOrientedGlobalKI.add(this.goalOrientedGlobalKI.get(goalOrientedGlobalKI.size() - 1));

    if (!this.finalGoalOrientedGlobalKII.isEmpty()) {
      this.finalGoalOrientedGlobalKII.add(this.goalOrientedGlobalKII.get(goalOrientedGlobalKII.size() - 1));
    }

    this.finalKilist.add(this.allkIGlobalProblem.get(this.allkIGlobalProblem.size() - 1));
    this.finalKiilist.add(this.allkIIGlobalProblem.get(this.allkIIGlobalProblem.size() - 1));

    this.finalNglGlobal.add(this.nglGlobal.get(this.nglGlobal.size() - 1));
    this.finalNglLocal.add(this.nglLocal.get(this.nglLocal.size() - 1));

    double a = this.getCurrentSecondCrackTip().getX();
    double ab = a / 7.0;

    this.finalAlist.add(a);
    this.finalAblist.add(ab);

    this.printCycles();
  }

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

      this.allkILocalProblem.clear();
      this.allkIILocalProblem.clear();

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
    for (int i = 0; i < this.allkILocalProblem.size(); i++) {
      System.out.println(this.allkILocalProblem.get(i));
    }

    System.out.println("\nKII:");
    for (int i = 0; i < this.allkIILocalProblem.size(); i++) {
      System.out.println(this.allkIILocalProblem.get(i));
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
      System.out.println(label);

      // Creates a new crack:
      NewLefmCrackGrowthByGfem newCrack = new NewLefmCrackGrowthByGfem(listOfFirstPoints.get(i), listOfLastPoints.get(i), label, (GFemModel) globalLocalDataManager.getLocalModelsList().get(0),
          listOfFirstAngles.get(i), listOfLastAngles.get(i), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), 1, this.getCrackIncrement(), this.isSubdivisionIntegration(),
          this.isGeometricalEnrichment(), this.getEnrichmentRadius(), this.isOnlyODenrichments(), this.isLins2019(), false, this.getLinsMinimal1Edge(), this.isStableCrackEnrichmentsStrategy());

      // if (i == listOfFirstPoints.size() - 1) {
      // newCrack.setLastCrack(true);
      //
      // }

      // newCrack.buildNotch();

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
   * /** This method stores the results of each iteration of the adaptive
   * procedure in the local model.
   * 
   * @author Gabriela Fonseca
   */
  public void settingIterationResultsGlobalProblem() {

    if (this.isLins2019()) {
      exactError_Adap.add(this.exactRelativeErrorsEnrGlobalProblem.get(this.exactRelativeErrorsEnrGlobalProblem.size() - 1));

      // estError_Adap.add(this.estimatedRelativeErrorsLocalProblem.get(this.estimatedRelativeErrorsLocalProblem.size()
      // - 1));
      //
      // double globalError = this.zz_LocalProblem.getGlobalEstError();
      // double solutionNorm = 0.0;
      // try {
      // solutionNorm =
      // this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
      // } catch (Exception e1) {
      // e1.printStackTrace();
      // }
      //
      // double ratio = globalError / (solutionNorm);
      // ratios.add(ratio);
      //
      // this.vList.add(this.enrichmentController);

      this.effectivityIndexesEnrGlobalProblem.add(this.effectivityIndexesEnrGlobalProblem.get(this.effectivityIndexesEnrGlobalProblem.size() - 1));

    }

    else if (this.isCisalhamento()) {

      // estError_Adap.add(this.estimatedRelativeErrorsLocalProblem.get(this.estimatedRelativeErrorsLocalProblem.size()
      // - 1));
      //
      // double globalError = this.zz_LocalProblem.getGlobalEstError();
      // double solutionNorm = 0.0;
      // try {
      // solutionNorm =
      // this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
      // } catch (Exception e1) {
      // e1.printStackTrace();
      // }
      //
      // double ratio = globalError / (solutionNorm);
      // ratios.add(ratio);
      //
      // this.vList.add(this.enrichmentController);

    }

    else {
      //
      // estError_Adap.add(this.estimatedRelativeErrorsLocalProblem.get(this.estimatedRelativeErrorsLocalProblem.size()
      // - 1));
      //
      // double globalError = this.zz_LocalProblem.getGlobalEstError();
      // double solutionNorm = 0.0;
      // try {
      // solutionNorm =
      // this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
      // } catch (Exception e1) {
      // e1.printStackTrace();
      // }
      //
      // double ratio = globalError / (solutionNorm);
      // ratios.add(ratio);
      //
      // this.vList.add(this.enrichmentController);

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
      for (int i = 0; i < allkILocalProblem.size(); i++) {

        double kI = allkILocalProblem.get(i);
        double kII = allkIILocalProblem.get(i);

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
      for (int i = 0; i < allkILocalProblem.size(); i++) {

        double kI = allkILocalProblem.get(i);
        double kII = allkIILocalProblem.get(i);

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
      for (int i = 0; i < allkILocalProblem.size(); i++) {

        double kI = allkILocalProblem.get(i);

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
        double kI = this.allkILocalProblem.get(k);
        double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

        double kII = this.allkIILocalProblem.get(k);
        double kIIerror = 0.0;

        double kIGlobal = 0.0;
        double kIerrorGlobal = 0.0;

        double kIIGlobal = 0.0;
        double kIIerrorGlobal = 0.0;

        kIGlobal = this.allkIGlobalProblem.get(k);
        kIerrorGlobal = (Math.sqrt(2.0 * Math.PI) - kIGlobal) / Math.sqrt(2.0 * Math.PI);
        kIIGlobal = this.allkIIGlobalProblem.get(k);

        if (this.getMode() == 3 && !this.isTracao()) {

          kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          kIIerrorGlobal = (Math.sqrt(2.0 * Math.PI) - kIIGlobal) / Math.sqrt(2.0 * Math.PI);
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

        if (this.getMode() == 3 && !this.isTracao()) {

          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + kIIGlobal + " " + kIIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " "
              + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
        }

        else if (this.getMode() == 1) {

          System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeExactError + " " + relativeEstimatedError + " "
              + thetaLocal + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);

        } else {

          if (this.isCisalhamento()) {
            kIerror = (34.0 - kI) / 34.0;
            kIIerror = (4.55 - kII) / 4.55;

            kIerrorGlobal = (34.0 - kIGlobal) / 34.0;
            kIIerrorGlobal = (4.55 - kIIGlobal) / 4.55;

            System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + kIIGlobal + " " + kIIerrorGlobal + " " + numberOfLocalElem + " " + ngl
                + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);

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

            kIerrorGlobal = (423.9899061 - kIGlobal) / 423.9899061;

            System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " "
                + estEnrGl + " " + numberOfEnrNodes);

          }
        }

      }

    }

    // COUPLED ADAPTIVITY:
    else {

      for (int k = 0; k < this.cycleNumber; k++) {

        double kI = this.allkILocalProblem.get(k);
        double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

        double kII = this.allkIILocalProblem.get(k);
        double kIIerror = 0.0;

        double kIGlobal = 0.0;
        double kIerrorGlobal = 0.0;

        double kIIGlobal = 0.0;
        double kIIerrorGlobal = 0.0;

        kIGlobal = this.allkIGlobalProblem.get(k);
        kIerrorGlobal = (Math.sqrt(2.0 * Math.PI) - kIGlobal) / Math.sqrt(2.0 * Math.PI);
        kIIGlobal = this.allkIIGlobalProblem.get(k);

        if (this.getMode() == 3 && !this.isTracao()) {

          kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          kIIerrorGlobal = (Math.sqrt(2.0 * Math.PI) - kIIGlobal) / Math.sqrt(2.0 * Math.PI);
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

        if (this.getMode() == 3 && !this.isTracao()) {

          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + kIIGlobal + " " + kIIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " "
              + selectedNodes + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " " + thetaLocalAdap + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " "
              + thetaGlobal + " " + numberOfEnrNodes);

        }

        else if (this.getMode() == 1) {
          System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeExactError + " " + relativeEstimatedError + " "
              + thetaLocal + " " + thetaLocalAdap + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);

        } else {

          if (this.isCisalhamento()) {
            kIerror = (34.0 - kI) / 34.0;
            kIIerror = (4.55 - kII) / 4.55;

            kIerrorGlobal = (34.0 - kIGlobal) / 34.0;
            kIIerrorGlobal = (4.55 - kIIGlobal) / 4.55;

            System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + kIIGlobal + " " + kIIerrorGlobal + " " + numberOfLocalElem + " " + ngl
                + " " + selectedNodes + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);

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

            kIerrorGlobal = (423.9899061 - kIGlobal) / 423.9899061;

            System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " "
                + estEnrGl + " " + numberOfEnrNodes);

          }
        }

      }

    }
    this.allkILocalProblem.clear();
    this.allkIGlobalProblem.clear();
    this.allkIILocalProblem.clear();
    this.allkIIGlobalProblem.clear();
    this.exactRelativeErrorsCrackRegionLocalProblem.clear();
    this.exactRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedErrorCrackedElementsGlobalProblem.clear();
    this.numberfLocalElements.clear();

  }

  public void printLatexLocalProblem() {

    // Store current System.out
    // before assigning a new value
    PrintStream console = System.out;

    System.setOut(this.getLatexLocal());

    System.out.println("\n\n\n\n\n");

    // System.out.println("\\begin{figure}\r\n" + " \\begin{center}\r\n" + "
    // \\begin{tikzpicture}\r\n" + " \\begin{axis}[height=10cm, width=10cm,
    // grid=none,\r\n"
    // + " view={0}{90}, \r\n" + " xmin= 0.0, xmax=20.0, \r\n" + " ymin=0.0,
    // ymax=20.0,\r\n" + " ticks = none,\r\n" + " axis lines = none, \r\n"
    // + " xticklabels={},\r\n" + " yticklabels={},\r\n" + "
    // enlargelimits=true,\r\n" + " axis on top,\r\n" + " point meta
    // min=-4.0,\r\n"
    // + " point meta max=1.6,\r\n" + " ]\r\n" + "\r\n" + " \r\n" + "
    // %Crack:\r\n"
    // + " \\draw [red,thick](axis cs:-0.5,9.5) -- (axis cs:9.5,9.5); \r\n" + "
    // \r\n" + " %Elements edges:\r\n" + " \r\n"
    // + "% Linhas verticais: cada uma espa�ada de 1 pt\r\n" + " \\draw
    // [black](axis cs:-0.5,5.5) -- (axis cs:-0.5,13.5); \r\n"
    // + " \\draw [black](axis cs:0.5,5.5) -- (axis cs:0.5,13.5); \r\n" + "
    // \\draw [black](axis cs:1.5,5.5) -- (axis cs:1.5,13.5); \r\n"
    // + " \\draw [black](axis cs:2.5,5.5) -- (axis cs:2.5,13.5); \r\n" + "
    // \\draw [black](axis cs:3.5,5.5) -- (axis cs:3.5,13.5); \r\n"
    // + " \\draw [black](axis cs:4.5,5.5) -- (axis cs:4.5,13.5); \r\n" + "
    // \\draw [black](axis cs:5.5,5.5) -- (axis cs:5.5,13.5); \r\n"
    // + " \\draw [black](axis cs:6.5,5.5) -- (axis cs:6.5,13.5); \r\n" + "
    // \\draw [black](axis cs:7.5,5.5) -- (axis cs:7.5,13.5); \r\n"
    // + " \\draw [black](axis cs:8.5,5.5) -- (axis cs:8.5,13.5); \r\n" + "
    // \\draw [black](axis cs:9.5,5.5) -- (axis cs:9.5,13.5); \r\n"
    // + " \\draw [black](axis cs:10.5,5.5) -- (axis cs:10.5,13.5); \r\n" + "
    // \\draw [black](axis cs:11.5,5.5) -- (axis cs:11.5,13.5); \r\n"
    // + " \\draw [black](axis cs:12.5,5.5) -- (axis cs:12.5,13.5); \r\n" + "
    // \\draw [black](axis cs:13.5,5.5) -- (axis cs:13.5,13.5); \r\n" + "\r\n" +
    // " \r\n"
    // + "% Linhas horizontais: cada uma espa�ada de 1 pt \r\n" + "\r\n" + "
    // \\draw [black](axis cs:-0.5,5.5) -- (axis cs:13.5,5.5); \r\n"
    // + " \\draw [black](axis cs:-0.5,6.5) -- (axis cs:13.5,6.5); \r\n" + "
    // \\draw [black](axis cs:-0.5,7.5) -- (axis cs:13.5,7.5); \r\n"
    // + " \\draw [black](axis cs:-0.5,8.5) -- (axis cs:13.5,8.5); \r\n" + "
    // \\draw [black](axis cs:-0.5,9.5) -- (axis cs:13.5,9.5); \r\n"
    // + " \\draw [black](axis cs:-0.5,10.5) -- (axis cs:13.5,10.5); \r\n" + "
    // \\draw [black](axis cs:-0.5,11.5) -- (axis cs:13.5,11.5); \r\n"
    // + " \\draw [black](axis cs:-0.5,12.5) -- (axis cs:13.5,12.5); \r\n" + "
    // \\draw [black](axis cs:-0.5,13.5) -- (axis cs:13.5,13.5); ");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    Element generalElement = localModel.getElementsList().get(0);
    double dX = generalElement.getIncidence().get(0).getX() - generalElement.getIncidence().get(2).getX();

    double dY = generalElement.getIncidence().get(0).getY() - generalElement.getIncidence().get(2).getY();

    dX = Math.abs(dX);
    dY = Math.abs(dY);

    // Getting the external edges:

    ArrayList<Vertex> boundaryNodes = this.getGlobalLocalDataManager().getModelBoundaryVertices(localModel);

    double xInf = 0.0;
    double xSup = 0.0;
    double yInf = 0.0;
    double ySup = 0.0;

    int cont = 0;
    for (Vertex v : boundaryNodes) {

      double x = v.getCoords().getX();
      double y = v.getCoords().getY();

      if (cont == 0) {
        // apenas para não iniciar com zeros:
        xInf = x;
        xSup = x;
        yInf = y;
        ySup = y;
        cont++;
      } else {
        if (x < xInf) {
          xInf = x;
        }

        if (x > xSup) {
          xSup = x;
        }

        if (y < yInf) {
          yInf = y;
        }

        if (y > ySup) {
          ySup = y;
        }
      }

    }

    NewLefmCrackGrowthByGfem crack = ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().get(((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().size() - 1);
    double x1Crack = -0.5 + 20.0 * this.getInitialFirstPoint().getX();
    double y1Crack = -0.5 + 20.0 * this.getInitialFirstPoint().getY();

    double x2Crack = -0.5 + 20.0 * crack.getLastPoint().getX();
    double y2Crack = -0.5 + 20.0 * crack.getLastPoint().getY();

    double height = ySup - yInf;
    double width = xSup - xInf;

    if (this.isLins2019()) {
      height = 10.0 * height;
      width = 10.0 * width;
    }

    System.out.println("\\begin{figure}\n" + "       \\begin{center}\n" + "    \\begin{tikzpicture}\n" + "         \\begin{axis}[height=" + height + "cm, width=" + width + "cm, grid=none,\n"
        + "            view={0}{90},   \n" + "           xmin= " + 20.0 * xInf + ", xmax=" + 20.0 * xSup + ",      \n" + "      ymin=" + 20.0 * yInf + ", ymax=" + 20.0 * ySup + ",\n"
        + "      ticks = none,\n" + "      axis lines = none,  \n" + "      xticklabels={},\n" + "      yticklabels={},\n" + "                    enlargelimits=true,\n" + "            axis on top,\n"
        + "            point meta min=-4.0,\n" + "            point meta max=1.6,\n" + "                   ]\n"
        + "%        \\addplot [matrix plot*,point meta=explicit] file [meta=index 2] {temp2.dat};\n" + "        \n" + "        %Crack:\n" + "            \\draw [red,thick](axis cs:" + x1Crack + ","
        + y1Crack + ") -- (axis cs:" + x2Crack + "," + y2Crack + "); \n" + "            \n" + "            %Elements edges:\n");

    for (Element element : localModel.getElementsList()) {
      IPoint3d p1, p2, p3, p4 = new IPoint3d();

      p1 = element.getIncidence().get(0).getPoint();
      p2 = element.getIncidence().get(1).getPoint();
      p3 = element.getIncidence().get(2).getPoint();
      p4 = element.getIncidence().get(3).getPoint();

      double x1Latex = -0.5 + 20.0 * (p1.getX());
      double x2Latex = -0.5 + 20.0 * (p2.getX());
      double x3Latex = -0.5 + 20.0 * (p3.getX());
      double x4Latex = -0.5 + 20.0 * (p4.getX());

      double y1Latex = -0.5 + 20.0 * (p1.getY());
      double y2Latex = -0.5 + 20.0 * (p2.getY());
      double y3Latex = -0.5 + 20.0 * (p3.getY());
      double y4Latex = -0.5 + 20.0 * (p4.getY());

      BigDecimal x1Latexbd = new BigDecimal(x1Latex).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal x2Latexbd = new BigDecimal(x2Latex).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal x3Latexbd = new BigDecimal(x3Latex).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal x4Latexbd = new BigDecimal(x4Latex).setScale(3, RoundingMode.HALF_EVEN);

      BigDecimal y1Latexbd = new BigDecimal(y1Latex).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal y2Latexbd = new BigDecimal(y2Latex).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal y3Latexbd = new BigDecimal(y3Latex).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal y4Latexbd = new BigDecimal(y4Latex).setScale(3, RoundingMode.HALF_EVEN);

      System.out.println("\\draw [black](axis cs:" + x1Latexbd.doubleValue() + "," + y1Latexbd.doubleValue() + ") -- (axis cs:" + x2Latexbd.doubleValue() + "," + y2Latexbd.doubleValue() + ");");
      System.out.println("\\draw [black](axis cs:" + x2Latexbd.doubleValue() + "," + y2Latexbd.doubleValue() + ") -- (axis cs:" + x3Latexbd + "," + y3Latexbd.doubleValue() + ");");
      System.out.println("\\draw [black](axis cs:" + x3Latexbd.doubleValue() + "," + y3Latexbd.doubleValue() + ") -- (axis cs:" + x4Latexbd + "," + y4Latexbd.doubleValue() + ");");
      System.out.println("\\draw [black](axis cs:" + x4Latexbd.doubleValue() + "," + y4Latexbd.doubleValue() + ") -- (axis cs:" + x1Latexbd + "," + y1Latexbd.doubleValue() + ");");
    }

    //
    //
    //
    // double divXDouble = ((xSup - xInf) / dX);
    // double divYDouble = ((ySup - yInf) / dY);
    //
    // int divX = (int) Math.round(divXDouble);
    // int divY = (int) Math.round(divYDouble);
    //
    // // Linhas verticais:
    // for (int i = 0; i < (divX + 1); i++) {
    // double xLatex = -0.5 + 20.0 * (xInf + dX * i);
    //
    // double y1 = -0.5 + 20.0 * yInf;
    // double y2 = -0.5 + 20.0 * ySup;
    //
    // BigDecimal xLatexbd = new BigDecimal(xLatex).setScale(3,
    // RoundingMode.HALF_EVEN);
    // BigDecimal y1bd = new BigDecimal(y1).setScale(3, RoundingMode.HALF_EVEN);
    // BigDecimal y2bd = new BigDecimal(y2).setScale(3, RoundingMode.HALF_EVEN);
    //
    // System.out.println("\\draw [black](axis cs:" + xLatexbd.doubleValue() +
    // "," + y1bd.doubleValue() + ") -- (axis cs:" + xLatexbd.doubleValue() +
    // "," + y2bd.doubleValue() + ");");
    // }
    //
    // // Linhas horizontais:
    // for (int i = 0; i < (divY + 1); i++) {
    // double yLatex = -0.5 + 20.0 * (yInf + dY * i);
    //
    // double x1 = -0.5 + 20.0 * xInf;
    // double x2 = -0.5 + 20.0 * xSup;
    //
    // BigDecimal yLatexbd = new BigDecimal(yLatex).setScale(3,
    // RoundingMode.HALF_EVEN);
    // BigDecimal x1bd = new BigDecimal(x1).setScale(3, RoundingMode.HALF_EVEN);
    // BigDecimal x2bd = new BigDecimal(x2).setScale(3, RoundingMode.HALF_EVEN);
    //
    // // System.out.println("\\\\draw [black](axis cs:-0.5,-0.5) -- (axis
    // // cs:-0.5,19.5); ");
    // System.out.println("\\draw [black](axis cs:" + x1bd.doubleValue() + "," +
    // yLatexbd.doubleValue() + ") -- (axis cs:" + x2bd.doubleValue() + "," +
    // yLatexbd.doubleValue() + ");");
    // }
    ArrayList<Node> nodesList = this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList();

    for (Node node : nodesList) {

      IPoint3d point = node.getPoint();
      double x = point.getX();
      double y = point.getY();

      double xLatex = -0.5 + 20 * x;
      double yLatex = -0.5 + 20 * y;

      BigDecimal xLatexbd = new BigDecimal(xLatex).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal yLatexbd = new BigDecimal(yLatex).setScale(3, RoundingMode.HALF_EVEN);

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

        if (this.isMesh10()) {
          System.out.println("\\node[fill=" + color + ",circle,scale=0.7] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
        } else {
          System.out.println("\\node[fill=" + color + ",circle,scale=0.4] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
        }

        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
              if (this.isMesh10()) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              } else {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              }

            }

            else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
              if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                if (this.isMesh10()) {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.1] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
                } else {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.1] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
                }
              }

            }
          }
        }
      }
      // order=0
      else {
        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
              if (this.isMesh10()) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.7] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              } else {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              }

            } else if (e.getClass().getSimpleName().equals(DiscontinuousEnrichment.class.getSimpleName())) {
              if (this.isMesh10()) {
                System.out.println("\\node[fill= green" + ",circle,scale=0.7] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              } else {
                System.out.println("\\node[fill= green" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              }

            }

            else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
              if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                if (this.isMesh10()) {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.7] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
                } else {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
                }
              }

            }
          }
        }
      }
    }
    //

    System.out.println("\\end{axis}\n" + "      \\end{tikzpicture}\n" + "    \n" + "     \\label{energyGFEM}\n" + " \\caption{STEP NUMBER  " + (this.getStepNumber() + 1) + ", Ciclo "
        + (this.cycleNumber + 1) + " }");

    System.out.println(" \\end{center}\n" + "  \\end{figure}\n");

    // Use stored value for output stream
    System.setOut(console);

  }

  public void printLatexGlobalProblem() {

    // Store current System.out
    // before assigning a new value
    PrintStream console = System.out;

    System.setOut(this.getLatexGlobal());

    System.out.println("\n\n\n\n\n");
    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    Element generalElement = globalModel.getElementsList().get(0);
    double dX = generalElement.getIncidence().get(0).getX() - generalElement.getIncidence().get(2).getX();

    double dY = generalElement.getIncidence().get(0).getY() - generalElement.getIncidence().get(2).getY();

    dX = Math.abs(dX);
    dY = Math.abs(dY);

    // Getting the external edges:

    ArrayList<Vertex> boundaryNodes = this.getGlobalLocalDataManager().getModelBoundaryVertices(globalModel);

    double xInf = 0.0;
    double xSup = 0.0;
    double yInf = 0.0;
    double ySup = 0.0;

    int cont = 0;
    for (Vertex v : boundaryNodes) {

      double x = v.getCoords().getX();
      double y = v.getCoords().getY();

      if (cont == 0) {
        // apenas para não iniciar com zeros:
        xInf = x;
        xSup = x;
        yInf = y;
        ySup = y;
        cont++;
      } else {
        if (x < xInf) {
          xInf = x;
        }

        if (x > xSup) {
          xSup = x;
        }

        if (y < yInf) {
          yInf = y;
        }

        if (y > ySup) {
          ySup = y;
        }
      }

    }

    double x1Crack = -0.5 + 20.0 * this.getInitialFirstPoint().getX();
    double y1Crack = -0.5 + 20.0 * this.getInitialFirstPoint().getY();

    double x2Crack = -0.5 + 20.0 * this.getInitialSecondPoint().getX();
    double y2Crack = -0.5 + 20.0 * this.getInitialSecondPoint().getY();

    double height = ySup - yInf;
    double width = xSup - xInf;

    if (this.isLins2019()) {
      height = 10.0 * height;
      width = 10.0 * width;
    }

    System.out.println("\\begin{figure}\n" + "       \\begin{center}\n" + "    \\begin{tikzpicture}\n" + "         \\begin{axis}[height=" + height + "cm, width=" + width + "cm, grid=none,\n"
        + "            view={0}{90},   \n" + "           xmin= " + 20.0 * xInf + ", xmax=" + 20.0 * xSup + ",      \n" + "      ymin=" + 20.0 * yInf + ", ymax=" + 20.0 * ySup + ",\n"
        + "      ticks = none,\n" + "      axis lines = none,  \n" + "      xticklabels={},\n" + "      yticklabels={},\n" + "                    enlargelimits=true,\n" + "            axis on top,\n"
        + "            point meta min=-4.0,\n" + "            point meta max=1.6,\n" + "                   ]\n"
        + "%        \\addplot [matrix plot*,point meta=explicit] file [meta=index 2] {temp2.dat};\n" + "        \n" + "        %Crack:\n" + "            \\draw [red,thick](axis cs:" + x1Crack + ","
        + y1Crack + ") -- (axis cs:" + x2Crack + "," + y2Crack + "); \n" + "            \n" + "            %Elements edges:\n");

    double divXDouble = ((xSup - xInf) / dX);
    double divYDouble = ((ySup - yInf) / dY);

    int divX = (int) Math.round(divXDouble);
    int divY = (int) Math.round(divYDouble);

    // Linhas verticais:
    for (int i = 0; i < (divX + 1); i++) {
      double xLatex = -0.5 + 20.0 * (xInf + dX * i);

      double y1 = -0.5 + 20.0 * yInf;
      double y2 = -0.5 + 20.0 * ySup;

      BigDecimal xLatexbd = new BigDecimal(xLatex).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal y1bd = new BigDecimal(y1).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal y2bd = new BigDecimal(y2).setScale(3, RoundingMode.HALF_EVEN);

      System.out.println("\\draw [black](axis cs:" + xLatexbd.doubleValue() + "," + y1bd.doubleValue() + ") -- (axis cs:" + xLatexbd.doubleValue() + "," + y2bd.doubleValue() + ");");
    }

    // Linhas horizontais:
    for (int i = 0; i < (divY + 1); i++) {
      double yLatex = -0.5 + 20.0 * (yInf + dY * i);

      double x1 = -0.5 + 20.0 * xInf;
      double x2 = -0.5 + 20.0 * xSup;

      BigDecimal yLatexbd = new BigDecimal(yLatex).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal x1bd = new BigDecimal(x1).setScale(3, RoundingMode.HALF_EVEN);
      BigDecimal x2bd = new BigDecimal(x2).setScale(3, RoundingMode.HALF_EVEN);

      // System.out.println("\\\\draw [black](axis cs:-0.5,-0.5) -- (axis
      // cs:-0.5,19.5); ");
      System.out.println("\\draw [black](axis cs:" + x1bd.doubleValue() + "," + yLatexbd.doubleValue() + ") -- (axis cs:" + x2bd.doubleValue() + "," + yLatexbd.doubleValue() + ");");
    }

    // if (this.isMesh10()) {
    // System.out.println("\\begin{figure}\n" + " \\begin{center}\n" + "
    // \\begin{tikzpicture}\n" + " \\begin{axis}[height=10cm, width=10cm,
    // grid=none,\n"
    // + " view={0}{90}, \n" + " xmin= 0.0, xmax=20.0, \n" + " ymin=0.0,
    // ymax=20.0,\n" + " ticks = none,\n" + " axis lines = none, \n"
    // + " xticklabels={},\n" + " yticklabels={},\n" + " enlargelimits=true,\n"
    // + " axis on top,\n" + " point meta min=-4.0,\n"
    // + " point meta max=1.6,\n" + " ]\n" + "% \\addplot [matrix plot*,point
    // meta=explicit] file [meta=index 2] {temp2.dat};\n" + " \n"
    // + " %Crack:\n" + " \\draw [red,thick](axis cs:-0.5,9.5) -- (axis
    // cs:9.5,9.5); \n" + " \n" + " %Elements edges:\n" + " \n"
    // + " \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:-0.5,19.5); \n" + " \n"
    // + " \\draw [black](axis cs:1.5,-0.5) -- (axis cs:1.5,19.5); \n" + " \n"
    // + " \\draw [black](axis cs:3.5,-0.5) -- (axis cs:3.5,19.5); \n" + " \n" +
    // " \\draw [black](axis cs:5.5,-0.5) -- (axis cs:5.5,19.5); \n" + " \n"
    // + " \\draw [black](axis cs:7.5,-0.5) -- (axis cs:7.5,19.5); \n" + " \n" +
    // " \\draw [black](axis cs:9.5,-0.5) -- (axis cs:9.5,19.5); \n" + " \n"
    // + " \\draw [black](axis cs:11.5,-0.5) -- (axis cs:11.5,19.5); \n" + " \n"
    // + " \\draw [black](axis cs:13.5,-0.5) -- (axis cs:13.5,19.5); \n" + " \n"
    // + " \\draw [black](axis cs:15.5,-0.5) -- (axis cs:15.5,19.5); \n" + " \n"
    // + " \\draw [black](axis cs:17.5,-0.5) -- (axis cs:17.5,19.5); \n" + " \n"
    // + " \\draw [black](axis cs:19.5,-0.5) -- (axis cs:19.5,19.5); \n" + " \n"
    // + " \n" + " \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:19.5,-0.5); \n"
    // + " \n" + " \\draw [black](axis cs:-0.5,1.5) -- (axis cs:19.5,1.5); \n" +
    // " \n" + " \\draw [black](axis cs:-0.5,3.5) -- (axis cs:19.5,3.5); \n" + "
    // \n"
    // + " \\draw [black](axis cs:-0.5,5.5) -- (axis cs:19.5,5.5); \n" + " \n" +
    // " \\draw [black](axis cs:-0.5,7.5) -- (axis cs:19.5,7.5); \n" + " \n"
    // + " \\draw [black](axis cs:-0.5,9.5) -- (axis cs:19.5,9.5); \n" + " \n" +
    // " \\draw [black](axis cs:-0.5,11.5) -- (axis cs:19.5,11.5); \n" + " \n"
    // + " \\draw [black](axis cs:-0.5,13.5) -- (axis cs:19.5,13.5); \n" + " \n"
    // + " \\draw [black](axis cs:-0.5,15.5) -- (axis cs:19.5,15.5); \n" + " \n"
    // + " \\draw [black](axis cs:-0.5,17.5) -- (axis cs:19.5,17.5); \n" + " \n"
    // + " \\draw [black](axis cs:-0.5,19.5) -- (axis cs:19.5,19.5); ");
    // }
    //
    // else if (this.isMesh20()) {
    // System.out.println(
    // "\\begin{document}\n" + "\n" + "\n" + "\n" + "\\begin{figure}\n" + "
    // \\begin{center}\n" + " \\begin{tikzpicture}\n" + "
    // \\begin{axis}[height=10cm, width=10cm, grid=none,\n"
    // + " view={0}{90}, \n" + " xmin= 0.0, xmax=20.0, \n" + " ymin=0.0,
    // ymax=20.0,\n" + " ticks = none,\n" + " axis lines = none, \n"
    // + " xticklabels={},\n" + " yticklabels={},\n" + " enlargelimits=true,\n"
    // + " axis on top,\n" + " point meta min=-4.0,\n"
    // + " point meta max=1.6,\n" + " ]\n" + "% \\addplot [matrix plot*,point
    // meta=explicit] file [meta=index 2] {temp2.dat};\n" + " \n"
    // + " %Crack:\n" + " \\draw [red,thick](axis cs:-0.5,9.5) -- (axis
    // cs:9.5,9.5); \n" + " \n" + " %Elements edges:\n" + " \n"
    // + " \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:-0.5,19.5); \n" + "
    // \\draw [black](axis cs:0.5,-0.5) -- (axis cs:0.5,19.5); \n"
    // + " \\draw [black](axis cs:1.5,-0.5) -- (axis cs:1.5,19.5); \n" + "
    // \\draw [black](axis cs:2.5,-0.5) -- (axis cs:2.5,19.5); \n"
    // + " \\draw [black](axis cs:3.5,-0.5) -- (axis cs:3.5,19.5); \n" + "
    // \\draw [black](axis cs:4.5,-0.5) -- (axis cs:4.5,19.5); \n"
    // + " \\draw [black](axis cs:5.5,-0.5) -- (axis cs:5.5,19.5); \n" + "
    // \\draw [black](axis cs:6.5,-0.5) -- (axis cs:6.5,19.5); \n"
    // + " \\draw [black](axis cs:7.5,-0.5) -- (axis cs:7.5,19.5); \n" + "
    // \\draw [black](axis cs:8.5,-0.5) -- (axis cs:8.5,19.5); \n"
    // + " \\draw [black](axis cs:9.5,-0.5) -- (axis cs:9.5,19.5); \n" + "
    // \\draw [black](axis cs:10.5,-0.5) -- (axis cs:10.5,19.5); \n"
    // + " \\draw [black](axis cs:11.5,-0.5) -- (axis cs:11.5,19.5); \n" + "
    // \\draw [black](axis cs:12.5,-0.5) -- (axis cs:12.5,19.5); \n"
    // + " \\draw [black](axis cs:13.5,-0.5) -- (axis cs:13.5,19.5); \n" + "
    // \\draw [black](axis cs:14.5,-0.5) -- (axis cs:14.5,19.5); \n"
    // + " \\draw [black](axis cs:15.5,-0.5) -- (axis cs:15.5,19.5); \n" + "
    // \\draw [black](axis cs:16.5,-0.5) -- (axis cs:16.5,19.5); \n"
    // + " \\draw [black](axis cs:17.5,-0.5) -- (axis cs:17.5,19.5); \n" + "
    // \\draw [black](axis cs:18.5,-0.5) -- (axis cs:18.5,19.5); \n"
    // + " \\draw [black](axis cs:19.5,-0.5) -- (axis cs:19.5,19.5); \n" + " \n"
    // + " \n" + " \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:19.5,-0.5); \n"
    // + " \\draw [black](axis cs:-0.5,0.5) -- (axis cs:19.5,0.5); \n" + "
    // \\draw [black](axis cs:-0.5,1.5) -- (axis cs:19.5,1.5); \n"
    // + " \\draw [black](axis cs:-0.5,2.5) -- (axis cs:19.5,2.5); \n" + "
    // \\draw [black](axis cs:-0.5,3.5) -- (axis cs:19.5,3.5); \n"
    // + " \\draw [black](axis cs:-0.5,4.5) -- (axis cs:19.5,4.5); \n" + "
    // \\draw [black](axis cs:-0.5,5.5) -- (axis cs:19.5,5.5); \n"
    // + " \\draw [black](axis cs:-0.5,6.5) -- (axis cs:19.5,6.5); \n" + "
    // \\draw [black](axis cs:-0.5,7.5) -- (axis cs:19.5,7.5); \n"
    // + " \\draw [black](axis cs:-0.5,8.5) -- (axis cs:19.5,8.5); \n" + "
    // \\draw [black](axis cs:-0.5,9.5) -- (axis cs:19.5,9.5); \n"
    // + " \\draw [black](axis cs:-0.5,10.5) -- (axis cs:19.5,10.5); \n" + "
    // \\draw [black](axis cs:-0.5,11.5) -- (axis cs:19.5,11.5); \n"
    // + " \\draw [black](axis cs:-0.5,12.5) -- (axis cs:19.5,12.5); \n" + "
    // \\draw [black](axis cs:-0.5,13.5) -- (axis cs:19.5,13.5); \n"
    // + " \\draw [black](axis cs:-0.5,14.5) -- (axis cs:19.5,14.5); \n" + "
    // \\draw [black](axis cs:-0.5,15.5) -- (axis cs:19.5,15.5); \n"
    // + " \\draw [black](axis cs:-0.5,16.5) -- (axis cs:19.5,16.5); \n" + "
    // \\draw [black](axis cs:-0.5,17.5) -- (axis cs:19.5,17.5); \n"
    // + " \\draw [black](axis cs:-0.5,18.5) -- (axis cs:19.5,18.5); \n" + "
    // \\draw [black](axis cs:-0.5,19.5) -- (axis cs:19.5,19.5); ");
    // }

    ArrayList<Node> nodesList = this.getGlobalLocalDataManager().getGlobalModel().getNodesList();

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

        if (this.isMesh10()) {
          System.out.println("\\node[fill=" + color + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");
        } else {
          System.out.println("\\node[fill=" + color + ",circle,scale=0.4] at (axis cs:" + xLatex + "," + yLatex + ") {};");
        }

        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e instanceof GlobalLocalEnrichment) {
              if (this.isMesh10()) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              } else {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              }

            }

            else if (e instanceof StableEnrichmentType) {
              if (((StableEnrichmentType) e).getEnrich() instanceof GlobalLocalEnrichment) {
                if (this.isMesh10()) {
                  System.out.println("\\node[fill= yellow" + ",circle,scale=0.1] at (axis cs:" + xLatex + "," + yLatex + ") {};");
                } else {
                  System.out.println("\\node[fill= yellow" + ",circle,scale=0.1] at (axis cs:" + xLatex + "," + yLatex + ") {};");
                }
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
            if (e instanceof GlobalLocalEnrichment) {
              if (this.isMesh10()) {
                System.out.println("\\node[fill= yellow" + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              } else {
                System.out.println("\\node[fill= yellow" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              }

            }

            else if (e instanceof StableEnrichmentType) {
              if (((StableEnrichmentType) e).getEnrich() instanceof GlobalLocalEnrichment) {
                if (this.isMesh10()) {
                  System.out.println("\\node[fill= yellow" + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");
                } else {
                  System.out.println("\\node[fill= yellow" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
                }
              }

            }
          }
        }
      }
    }
    //

    System.out.println("\\end{axis}\n" + "      \\end{tikzpicture}\n" + "    \n" + "     \\label{energyGFEM}\n" + " \\caption{Ciclo " + (this.cycleNumber + 1) + " }");

    System.out.println(" \\end{center}\n" + "  \\end{figure}\n");

    // Use stored value for output stream
    System.setOut(console);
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

  public ArrayList<Integer> getCurrentNodesPolyOrderLocalModel() {
    return currentNodesPolyOrderLocalModel;
  }

  public void setCurrentNodesPolyOrderLocalModel(ArrayList<Integer> currentNodesPolyOrder) {
    this.currentNodesPolyOrderLocalModel = currentNodesPolyOrder;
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

  public int getCycleNumber() {
    return cycleNumber;
  }

  public void setCycleNumber(int cycleNumber) {
    this.cycleNumber = cycleNumber;
  }

  // # END METHODS #

}
