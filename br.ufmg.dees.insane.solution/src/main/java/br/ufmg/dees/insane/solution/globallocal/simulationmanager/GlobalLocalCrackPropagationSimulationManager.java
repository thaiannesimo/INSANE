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
import br.ufmg.dees.insane.util.io.ConsoleManager;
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
	private int count = 0; ////ACPB
	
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
    
    //Túlio - não faz sentido, mas não uso este método - verificar
    ConsoleManager console = new ConsoleManager("Meso");

    // ADAPTIVE LEFM:
    if (this.adaptiveLEFMAnalysis) {

      this.executeAdaptiveLEFM(console);

    }

    // AUTOMATED LEFM:
    else {
      this.executeAutomatedLEFM(console);

    }

  }

  /**
   * This method runs the 3 stages of a Global-Local ADAPTIVE analysis with LEFM
   * crack propagation.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void executeAdaptiveLEFM(ConsoleManager console) {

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

        if (this.isLocalProblemAdaptivity()) {

          this.solveGlobalLocalCyclesGoalOrientedLocalAdaptivity2(console);
          // this.solveGlobalLocalCyclesGoalOrientedLocalAdaptivityUncoupledLastCycle();
        }

        else {
          this.solveGlobalLocalCyclesGoalOriented2(console);
        }

      }

      else {

        // NO ADAPTIVITY:
        this.solveGlobalLocalCyclesErrorEstimation(console);
      }

      // Prepares the solution for the next propagation step:
      ((LocalSetuperGfem) this.localSetuper).afterLastCycle();

      long parcialEndTime = System.currentTimeMillis();
      System.out.println("\n Time of Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);

    }
    this.printPropagationSteps();

  }

  /**
   * Executes global-Local cycles with the application of error estimators.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveGlobalLocalCyclesErrorEstimation(ConsoleManager console) {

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

    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();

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
    ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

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
        ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

        this.calculateEnrichedGlobalProblemError();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getGlobalLocalCycles());
    }

    this.printCycles();
  }

  /**
   * Executes global-Local cycles.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveGlobalLocalCycles(ConsoleManager console) {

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

    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    // Adding the cracks:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else {
      ((LocalSetuperGfem) this.localSetuper).addAllCracks();
    }

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();
    ((LocalSetuperGfem) this.localSetuper).calculateStressIntensityFactorsLocalModel();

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
    ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    //do
    while (this.cycleNumber < this.getGlobalLocalCycles()){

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

      // *********************************** LOCAL PROBLEM
      // ***********************************

      // SOLVING THE LOCAL PROBLEM

      this.solveLocalProblem();
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      // *********************************** ENRICHED GLOBAL PROBLEM
      // ***********************************

      this.solveEnrichedGlobalProblem();

      // SIFs:
      ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } //while (this.cycleNumber < this.getGlobalLocalCycles());

  }

  public void solveGlobalLocalCyclesGoalOrientedLocalAdaptivity2(ConsoleManager console) {
    this.cycleNumber = 0;

    do {
      this.setUpdatedLocalProblem(false);

      System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

      if (this.stepNumber > 0) {
        this.setGlobalLocalCycles(1);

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
          ((LocalSetuperGfem) this.localSetuper).addAllCracks();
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
          ((LocalSetuperGfem) this.localSetuper).addAllCracks();
        }
      }

      // Adding previous crack enrichments (from the previous step or previous
      // cycle):

      // dentro do mesmo passo: sempre enriquecer:
      if (this.cycleNumber > 0) {
        ((LocalSetuperGfem) this.localSetuper).addAdaptiveEnrichmentsFromPreviousCycle();

        if (!this.isAdaptiveLocalDomain()) {
          this.getCurrentPointsCrackFunctions().clear();
        }

      } else if (this.cycleNumber == 0) {
        //
        if (this.isUpdatedLocalProblem()) {
          // se o dominio foi aumentado, não puxar os nós do ciclo anterior e
          // limpar lista

          this.getCurrentPointsCrackFunctions().clear();
        } else {
          // se não foi aumentado, pego os enriquecimentos do passo anterior
          // ((LocalSetuperGfem)
          // this.localSetuper).addAdaptiveEnrichmentsFromPreviousCycle();
          this.getCurrentPointsCrackFunctions().clear();

        }
      }

      // Preparing the local problem for a second solve:
      if (this.stepNumber > 0 || this.cycleNumber > 0) {
        ((LocalSetuperGfem) localSetuper).setUpLocalProblemSecondCycle();
      }

      if (this.stepNumber > 0) {
        ((LocalSetuperGfem) this.localSetuper).updateCrackEnrichments();

      }

      this.solveLocalProblem();

      ((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).clearErrorDofsZZBD();
      this.calculateLocalProblemError();

      if (this.stepNumber == 0) {
        this.localProblemAdaptivityOnlyCrackSingleSolve();
      }

      else {
        this.localProblemAdaptivityOnlyCrackUncoupled();
      }

      // Printing results:
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      if (this.isLatexFigures()) {
        this.printLatexLocalProblem();
      }

      // Saving the current nodes enriched with crack functions:
      // acho que teria que descomentar para rodar com adap domain sem apagar.
      // não porque já salvo isso no final de cada passo.
      // Precisa somente no primeiro passo, quando gero locais maiores em 3
      // ciclos. Para pegar os adaptativos do primeiro ciclo e jogar no terceiro

      if (this.isAdaptiveLocalDomain() && this.stepNumber == 0) {
        ((LocalSetuperGfem) this.localSetuper).saveAlreadyEnrichedNodes();
      }
      // if (this.isAdaptiveLocalDomain()) {
      // ((LocalSetuperGfem) this.localSetuper).saveAlreadyEnrichedNodes();
      // }

      // ************************************************************************************************
      // ENRICHED GLOBAL PROBLEM

      this.solveEnrichedGlobalProblem();

      // SIFs:
      ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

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

    } while (this.cycleNumber < this.getGlobalLocalCycles());

    // System.out.println("Saving current nodes to enrich in the next step:");
    ((LocalSetuperGfem) this.localSetuper).saveAlreadyEnrichedNodes();

    this.saveStepResults();

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOriented2(ConsoleManager console) {

    do {
      this.setUpdatedLocalProblem(false);

      System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

      if (this.stepNumber > 0) {
        this.setGlobalLocalCycles(2);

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
        ((LocalSetuperGfem) this.localSetuper).addAllCracks();
      }

      // Preparing the local problem for a second solve:
      if (this.stepNumber > 0 || this.cycleNumber > 0) {
        ((LocalSetuperGfem) localSetuper).setUpLocalProblemSecondCycle();
      }

      ((LocalSetuperGfem) this.localSetuper).updateCrackEnrichments();

      this.solveLocalProblem();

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
      ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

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

    } while (this.cycleNumber < this.getGlobalLocalCycles());

    this.saveStepResults();

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOrientedLocalAdaptivityUncoupled(ConsoleManager console) {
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
    ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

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
      ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();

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
      ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
        ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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

    ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();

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

          ((LocalSetuperGfem) this.localSetuper).addAdaptiveEnrichmentsFromPreviousCycle();

          // Adds the initial notch for the first crack propagation step:
          if (this.stepNumber == 0) {
            ((LocalSetuperGfem) localSetuper).addInitialNotch();

          } else if (this.stepNumber != 0) {
            // Adds all the crack segments for the current propagation step:
            ((LocalSetuperGfem) this.localSetuper).addAllCracks();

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
        ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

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
          ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
          ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
            ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

            // Estimated error:
            this.calculateDualEnrichedGlobalProblemError();

            ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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

        ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getGlobalLocalCycles());
    }

    this.printCyclesGoalOriented_Global();
  }

  public void solveGlobalLocalCyclesGoalOrientedLocalAdaptivityUncoupledLastCycle(ConsoleManager console) {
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
    this.solveLocalProblem();

    this.calculateLocalProblemError();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();

    // SIFs:
    ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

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
      ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
      ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
        ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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

    ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();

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
        ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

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
          ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
          ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

          // Estimated error:
          this.calculateDualEnrichedGlobalProblemError();

          ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
            ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

            // Estimated error:
            this.calculateDualEnrichedGlobalProblemError();

            ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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

        ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getGlobalLocalCycles());
    }
    // this.printCyclesGoalOriented_Global();
    this.localProblemAdaptivityOnlyCrackUncoupledLastCycle(console);

  }

  public void localProblemAdaptivityOnlyCrackSingleSolve() {

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // if (!this.isAdaptiveLocalDomain()) {
    // Aqui, eu posso zerar as listas de n�s enriquecidos, pois o modelo local
    // segue o mesmo
    // e o enriquecimento j� � cumulativo
    ((LocalSetuperGfem) this.localSetuper).initEnrichedNodesList();
    // }

    if (this.isOneLayerEnrichment()) {
      for (Node n : localModel.getNodesList()) {
        n.setEnrichedCurrentIteration(false);
      }
    }

    // Searching for nodes to be enriched, with the initial value of v:
    ArrayList<Node> selectedClouds = ((LocalSetuperGfem) this.localSetuper).selectLargerErrorVertices();

    ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

    selectedCloudsChecked = selectedClouds;

    // Printing the clouds:
    System.out.println("\nSelected clouds - largest errors:" + selectedCloudsChecked.size());
    // for (Node n : selectedCloudsChecked) {
    // System.out.println(n.getLabel());
    // }

    if (this.isOneLayerEnrichment()) {
      ArrayList<Node> newNodeslist = ((LocalSetuperGfem) this.localSetuper).addAditionalLayer(selectedCloudsChecked);

      newNodeslist = ((LocalSetuperGfem) this.localSetuper).checkCrackFunctionsEnrichment(newNodeslist);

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
      ((LocalSetuperGfem) this.localSetuper).saveNodesToBeEnriched_Crack(newNodeslist2);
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

    ((LocalSetuperGfem) this.localSetuper).initEnrichedNodesList();

    int iterMax = this.getIterMax();

    int iter = 0;

    do {
      iter++;
      System.out.println("\n\n ********************** ITERATION NUMBER " + iter + " **********************");

      // Cleaning some variables from the previous iteration:
      if (this.isOneLayerEnrichment()) {
        for (Node n : this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList()) {
          n.setEnrichedCurrentIteration(false);
        }

        this.currentEnrichedNodes.clear();
      }

      // Searching for nodes to be enriched, with the initial value of v:
      ArrayList<Node> selectedClouds = ((LocalSetuperGfem) this.localSetuper).selectLargerErrorVertices();

      ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

      selectedCloudsChecked = selectedClouds;

      // Printing the clouds:
      System.out.println("\nSelected clouds - largest errors:");
      for (Node n : selectedCloudsChecked) {
        System.out.println(n.getLabel());
      }

      System.out.println("Selecting nodes with crack functions:");
      ArrayList<Node> newNodeslist = ((LocalSetuperGfem) this.localSetuper).addAditionalLayer(selectedCloudsChecked);

      newNodeslist = ((LocalSetuperGfem) this.localSetuper).checkCrackFunctionsEnrichment(newNodeslist);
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

      ((LocalSetuperGfem) this.localSetuper).enrichWithCrackFunctions(newNodeslist2);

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

  public void localProblemAdaptivityOnlyCrackUncoupledLastCycle(ConsoleManager console) {
    ((GlobalSetuperGfem) globalSetuper).setStep2();
    ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
    if (this.isStableGlobalLocalEnrichment()) {
      ((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
    }

    System.out.println("\n****STARTING THE ADAPTIVE PROCEDURE ****");

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ((LocalSetuperGfem) this.localSetuper).initEnrichedNodesList();

    int iterMax = this.getIterMax();

    int iter = 0;

    do {
      iter++;
      System.out.println("\n\n ********************** ITERATION NUMBER " + iter + " **********************");

      // Cleaning some variables from the previous iteration:
      if (this.isOneLayerEnrichment()) {
        for (Node n : this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList()) {
          n.setEnrichedCurrentIteration(false);
        }

        this.currentEnrichedNodes.clear();
      }

      // Searching for nodes to be enriched, with the initial value of v:
      ArrayList<Node> selectedClouds = ((LocalSetuperGfem) this.localSetuper).selectLargerErrorVertices();

      ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

      selectedCloudsChecked = selectedClouds;

      // Printing the clouds:
      System.out.println("\nSelected clouds - largest errors:");
      for (Node n : selectedCloudsChecked) {
        System.out.println(n.getLabel());
      }

      System.out.println("Selecting nodes with crack functions:");
      ArrayList<Node> newNodeslist = ((LocalSetuperGfem) this.localSetuper).addAditionalLayer(selectedCloudsChecked);

      newNodeslist = ((LocalSetuperGfem) this.localSetuper).checkCrackFunctionsEnrichment(newNodeslist);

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

      ((LocalSetuperGfem) this.localSetuper).enrichWithCrackFunctions(newNodeslist2);

      ((LocalSetuperGfem) localSetuper).removeDegenerations();
      this.solveLocalProblem();
      this.calculateLocalProblemError();

      this.printLatexLocalProblem();

    } while (iter < iterMax);

    this.solveEnrichedGlobalProblem();

    // SIFs:
    ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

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
      ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
      ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
        ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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

    ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();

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
      ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
      ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

      // Estimated error:
      this.calculateDualEnrichedGlobalProblemError();

      ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
        ((GlobalSetuperGfem) this.globalSetuper).getSifsGratschBathe();

        // Estimated error:
        this.calculateDualEnrichedGlobalProblemError();

        ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
        double goalOrientedError = this.calculateGoalOrientedEstimatedError();
        System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    ((GlobalSetuperGfem) this.globalSetuper).resetPrimalProblemKeys();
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
    
    if(count == 0) {

    	Model globalModel = globalLocalDataManager.getGlobalModel();

    	if (this.globalSolverType == 1) {
    		globalAssembler = new GFemAssembler();
    	} else {
    		globalAssembler = new GFemAssemblerSparse();
    	}

    	globalAssembler.setModel(globalModel);

    	globalSolution.setAssembler(globalAssembler);
    }

    	// Used in cauchy b.c:
    	int sizeofglobalXu = globalAssembler.getSizeOfXu();
    	this.setSizeOfGlobalXu(sizeofglobalXu);

    	globalSolution.setLoadCombination(globalAssembler.getModel().getLoadCombination("LoadCombination1"));

    	globalSolution.setSolverType(this.getGlobalSolverType());

    	try {

    		globalSolution.execute();

    		if (this.isWriteOutputFile()) {
    			globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);
    		}

    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    	
    	if(this.isTransferRecovSolution()) {
        	this.calculateGlobalProblemError();
    	}

    	count++;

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

    if(this.isTransferRecovSolution()) {
    	this.calculateEnrichedGlobalProblemError();
    }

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
    ((GlobalSetuperGfem) this.globalSetuper).setXuDualProblem(sel.getXVector());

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

    this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());

    if (this.isLins2019()) {
      this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());

      this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());

      this.estEnergyErrorsLocal.add(this.zz_LocalProblem.getGlobalEstError());
      this.exactEnergyErrorsLocal.add(this.zz_LocalProblem.getGlobalExactError());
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
        for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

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
        for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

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

        for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

          double kI = this.allkIGlobalProblem.get(i);

          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);
          double qEKI = (Math.sqrt(2.0 * Math.PI) - kI);

          double relativeExactError = this.getExactRelativeErrorsEnrGlobalProblem().get(i);

          double thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(i);

          // GOAL ORIENTED KI:

          double goalOrientedKI = this.goalOrientedGlobalKI.get(i);

          // SEM ADAP:
          if (!this.isLocalProblemAdaptivity()) {
            System.out.println(kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKI);
          }
          // ADAP GLOBAL E LOCAL:
          else if (this.isLocalProblemAdaptivity()) {
            int ngl = this.nglGlobal.get(i);
            int nglLocal = this.nglLocal.get(i);
            double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);
            double effectivityIndexLocal = this.effectivityIndexesLocalProblem.get(i);
            System.out.println(nglLocal + " " + exactRelativeErrorLocalProblem + " " + effectivityIndexLocal + " " + ngl + " " + kI + " " + qEKI + " " + kIerror + " " + relativeExactError + " "
                + thetaGlobal + " " + goalOrientedKI);
          }

        } // end of Mode 1
      }
      // MODE 2:

      else if (this.getMode() == 2) {

        for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

          double kII = this.allkIIGlobalProblem.get(i);

          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
          double qEKII = (Math.sqrt(2.0 * Math.PI) - kII);

          double relativeExactError = this.getExactRelativeErrorsEnrGlobalProblem().get(i);

          double thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(i);

          // GOAL ORIENTED KI:

          double goalOrientedKII = this.goalOrientedGlobalKII.get(i);

          // SEM ADAP:
          if (!this.isLocalProblemAdaptivity()) {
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
          else if (this.isLocalProblemAdaptivity()) {
            int ngl = this.nglGlobal.get(i);
            int nglLocal = this.nglLocal.get(i);
            double exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);
            System.out
                .println(nglLocal + " " + exactRelativeErrorLocalProblem + " " + ngl + " " + kII + " " + qEKII + " " + kIIerror + " " + relativeExactError + " " + thetaGlobal + " " + goalOrientedKII);
          }

        }
      } // end of Mode 2
    }// end of Lins2019

    else if (this.isCisalhamento()) {
      // PRINTING KI

      for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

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
      for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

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

        for (int i = 0; i < this.getGlobalLocalCycles(); i++) {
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

  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */

  public void printCycles() {

    for (int i = 0; i < this.getGlobalLocalCycles(); i++) {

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
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */

  public void printCyclesResults() {
    // Printing informations:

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

        System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal
            + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);

      } else {

        if (this.isCisalhamento()) {
          kIerror = (34.0 - kI) / 34.0;
          kIIerror = (4.55 - kII) / 4.55;

          kIerrorGlobal = (34.0 - kIGlobal) / 34.0;
          kIIerrorGlobal = (4.55 - kIIGlobal) / 4.55;

          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + kIIGlobal + " " + kIIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " "
              + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);

        }

        else {

          // Lins 2015:
          kIerror = (423.9899061 - kI) / 423.9899061;

          kIerrorGlobal = (423.9899061 - kIGlobal) / 423.9899061;

          System.out.println(kI + " " + kIerror + " " + kIGlobal + " " + kIerrorGlobal + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl
              + " " + numberOfEnrNodes);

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

    double height = 2.0 * (ySup - yInf);
    double width = 2.0 * (xSup - xInf);

    if (this.isLins2019()) {
      height = 10.0 * height;
      width = 10.0 * width;
    }

    BigDecimal heightbd = new BigDecimal(height).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal widthbd = new BigDecimal(width).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal yInfbd = new BigDecimal(yInf).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal ySupbd = new BigDecimal(ySup).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal xInfbd = new BigDecimal(xInf).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal xSupbd = new BigDecimal(xSup).setScale(2, RoundingMode.HALF_EVEN);

    BigDecimal x1Crackbd = new BigDecimal(x1Crack).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal x2Crackbd = new BigDecimal(x2Crack).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal y1Crackbd = new BigDecimal(y1Crack).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal y2Crackbd = new BigDecimal(y2Crack).setScale(2, RoundingMode.HALF_EVEN);

    System.out.println("\\begin{figure}\n" + "       \\begin{center}\n" + "    \\begin{tikzpicture}\n" + "         \\begin{axis}[height=" + heightbd.doubleValue() + "cm, width="
        + widthbd.doubleValue() + "cm, grid=none,\n" + "            view={0}{90},   \n" + "           xmin= " + 20.0 * xInfbd.doubleValue() + ", xmax=" + 20.0 * xSupbd.doubleValue() + ",      \n"
        + "      ymin=" + 20.0 * yInfbd.doubleValue() + ", ymax=" + 20.0 * ySupbd.doubleValue() + ",\n" + "      ticks = none,\n" + "      axis lines = none,  \n" + "      xticklabels={},\n"
        + "      yticklabels={},\n" + "                    enlargelimits=true,\n" + "            axis on top,\n" + "            point meta min=-4.0,\n" + "            point meta max=1.6,\n"
        + "                   ]\n" + "%        \\addplot [matrix plot*,point meta=explicit] file [meta=index 2] {temp2.dat};\n" + "        \n" + "        %Crack:\n"
        + "            \\draw [red,thick](axis cs:" + x1Crackbd.doubleValue() + "," + y1Crackbd.doubleValue() + ") -- (axis cs:" + x2Crackbd.doubleValue() + "," + y2Crackbd.doubleValue() + "); \n"
        + "            \n" + "            %Elements edges:\n");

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

      BigDecimal x1Latexbd = new BigDecimal(x1Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal x2Latexbd = new BigDecimal(x2Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal x3Latexbd = new BigDecimal(x3Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal x4Latexbd = new BigDecimal(x4Latex).setScale(2, RoundingMode.HALF_EVEN);

      BigDecimal y1Latexbd = new BigDecimal(y1Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal y2Latexbd = new BigDecimal(y2Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal y3Latexbd = new BigDecimal(y3Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal y4Latexbd = new BigDecimal(y4Latex).setScale(2, RoundingMode.HALF_EVEN);

      System.out.println("\\draw [black](axis cs:" + x1Latexbd.doubleValue() + "," + y1Latexbd.doubleValue() + ") -- (axis cs:" + x2Latexbd.doubleValue() + "," + y2Latexbd.doubleValue() + ");");
      System.out.println("\\draw [black](axis cs:" + x2Latexbd.doubleValue() + "," + y2Latexbd.doubleValue() + ") -- (axis cs:" + x3Latexbd + "," + y3Latexbd.doubleValue() + ");");
      System.out.println("\\draw [black](axis cs:" + x3Latexbd.doubleValue() + "," + y3Latexbd.doubleValue() + ") -- (axis cs:" + x4Latexbd + "," + y4Latexbd.doubleValue() + ");");
      System.out.println("\\draw [black](axis cs:" + x4Latexbd.doubleValue() + "," + y4Latexbd.doubleValue() + ") -- (axis cs:" + x1Latexbd + "," + y1Latexbd.doubleValue() + ");");
    }

    ArrayList<Node> nodesList = this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList();

    for (Node node : nodesList) {

      IPoint3d point = node.getPoint();
      double x = point.getX();
      double y = point.getY();

      double xLatex = -0.5 + 20 * x;
      double yLatex = -0.5 + 20 * y;

      BigDecimal xLatexbd = new BigDecimal(xLatex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal yLatexbd = new BigDecimal(yLatex).setScale(2, RoundingMode.HALF_EVEN);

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

    System.out.println(
        "\\end{axis}\n" + "      \\end{tikzpicture}\n" + "    \n" + "     \\label{energyGFEM}\n" + " \\par{STEP NUMBER " + (this.getStepNumber() + 1) + ", Ciclo " + (this.cycleNumber + 1) + " }");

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

      BigDecimal xLatexbd = new BigDecimal(xLatex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal y1bd = new BigDecimal(y1).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal y2bd = new BigDecimal(y2).setScale(2, RoundingMode.HALF_EVEN);

      System.out.println("\\draw [black](axis cs:" + xLatexbd.doubleValue() + "," + y1bd.doubleValue() + ") -- (axis cs:" + xLatexbd.doubleValue() + "," + y2bd.doubleValue() + ");");
    }

    // Linhas horizontais:
    for (int i = 0; i < (divY + 1); i++) {
      double yLatex = -0.5 + 20.0 * (yInf + dY * i);

      double x1 = -0.5 + 20.0 * xInf;
      double x2 = -0.5 + 20.0 * xSup;

      BigDecimal yLatexbd = new BigDecimal(yLatex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal x1bd = new BigDecimal(x1).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal x2bd = new BigDecimal(x2).setScale(2, RoundingMode.HALF_EVEN);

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
  public void executeAutomatedLEFM(ConsoleManager console) {

    this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
    this.listOfLastPoints.add(this.getInitialSecondPoint());

    this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
    this.listOfFirstPoints.add(this.getInitialFirstPoint());

    long startTime = System.currentTimeMillis();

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
      if (stepNumber == 0) { // stepNumber>0 = solveEnrGlobalModel

        this.solveGlobalProblem();
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

      }

      // Solves the Global-Local Cycles (until kI convergence):
      this.solveGlobalLocalCycles(console);

      // Prepares the solution for the next propagation step:
      ((LocalSetuperGfem) this.localSetuper).afterLastCycle();

      long parcialEndTime = System.currentTimeMillis();
      System.out.println("\n Time of Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);

    }
    // System.out.println("\nKI:");
    // for (int i = 0; i < this.allkILocalProblem.size(); i++) {
    // System.out.println(this.allkILocalProblem.get(i));
    // }
    //
    // System.out.println("\nKII:");
    // for (int i = 0; i < this.allkIILocalProblem.size(); i++) {
    // System.out.println(this.allkIILocalProblem.get(i));
    // }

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
