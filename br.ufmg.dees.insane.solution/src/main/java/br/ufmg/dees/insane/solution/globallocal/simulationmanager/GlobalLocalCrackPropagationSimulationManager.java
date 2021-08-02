package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackErrorEstimation;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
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

  /** The SIFs and errors obtained in each Global-Local cycle. */
  private ArrayList<Double> allkI = new ArrayList<Double>();
  private ArrayList<Double> allkII = new ArrayList<Double>();
  private ArrayList<Double> estErrorsEnrichedGlobalProblem = new ArrayList<Double>();
  private ArrayList<Double> exactErrorsEnrichedGlobalProblem = new ArrayList<Double>();
  private ArrayList<Double> exactRelativeErrorsEnrichedGlobalProblem = new ArrayList<Double>();
  private ArrayList<Double> exactErrorsLocalProblem = new ArrayList<Double>();
  private ArrayList<Double> exactRelativeErrorsLocalProblem = new ArrayList<Double>();
  private ArrayList<Double> estRelativeErrorsEnrGlobalProblem = new ArrayList<Double>();
  private ArrayList<Double> estRelativeBoundaryErrors = new ArrayList<Double>();
  private ArrayList<Double> exactRelativeBoundaryErrors = new ArrayList<Double>();

  private ArrayList<Double> estAbsBoundaryErrors = new ArrayList<Double>();
  private ArrayList<Double> exactAbsBoundaryErrors = new ArrayList<Double>();

  private ArrayList<Double> estSpecificBoundaryErrors = new ArrayList<Double>();

  private ArrayList<Double> exactRelativeCrackRegionErrors = new ArrayList<Double>();
  private ArrayList<Double> exactAbsoluteCrackRegionErrors = new ArrayList<Double>();
  private ArrayList<Double> aproxStrainEnergyLocalProblem = new ArrayList<Double>();
  private ArrayList<Double> aproxSolutionNormFixedRegion = new ArrayList<Double>();

  private ArrayList<Double> estErrorCrackedElementsGlobalProblem = new ArrayList<Double>();
  private ArrayList<Integer> numberfLocalElements = new ArrayList<Integer>();
  private ArrayList<Integer> numberofEnrichedNodes = new ArrayList<Integer>();

  private ArrayList<Double> relativeBoundaryErrors = new ArrayList<Double>();

  /** The ZZ-BD attribute of each G-L step */
  private ZZBDErrorEstimator zz_GlobalProblem;
  private ZZBDErrorEstimator zz_LocalProblem;
  private ZZBDErrorEstimator zz_EnrichedGlobalProblem;

  /** The keys for local domain selection */
  public static final String EnrichmentZone = "EnrichmentZone";
  public static final String EnrichmentZoneWithBuffer = "EnrichmentZoneWithBuffer";

  // END ATTRIBUTES

  // # BEGIN METHODS #

  /**
   * This method executes the tests of the boundary conditions in the local
   * problem, considering 5 different sizes of the local domain. The enriched
   * global problem is not solved.
   * 
   * @author Gabriela Fonseca
   */
  public void executeTestsBC_BufferZone() {

    // 1) SOLVING THE INITIAL GLOBAL PROBLEM
    this.solveGlobalProblem();

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // ################ GLOBAL ERROR PERCENTAGE:
    if (this.isGlobalErrorPercentage()) {

      // LOOP OVER THE 5 STEPS:
      for (int i = 0; i < 5; i++) {

        // ******** 70%
        if (i == 0) {
          this.setErrorParam(0.7);

          System.out.println("\n ########## 70% ########## \n");

          localSetuper.buildLocalProblem();

          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          if (this.isLins2019()) {

            // Calculating the error in the fixed region:
            this.calculateFixedRegionError();
          }

          // Printing informations:

          double kI = this.allkI.get(0);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(0);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        }

        // ******** 80%
        else if (i == 1) {

          this.setErrorParam(0.8);

          System.out.println("\n ########## 80% ########## \n");

          localSetuper.buildLocalProblem();

          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          if (this.isLins2019()) {
            // Calculating the error in the fixed region:
            this.calculateFixedRegionError();
          }

          // Printing informations:

          double kI = this.allkI.get(1);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(1);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        }

        // ******** 90%
        else if (i == 2) {
          this.setErrorParam(0.9);

          System.out.println("\n ########## 90% ########## \n");

          localSetuper.buildLocalProblem();

          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          if (this.isLins2019()) {
            // Calculating the error in the fixed region:
            this.calculateFixedRegionError();
          }

          // Printing informations:

          double kI = this.allkI.get(2);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(2);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        }

        // ******** 95%
        else if (i == 3) {
          this.setErrorParam(0.95);

          System.out.println("\n ########## 95% ########## \n");

          localSetuper.buildLocalProblem();

          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          if (this.isLins2019()) {
            // Calculating the error in the fixed region:
            this.calculateFixedRegionError();
          }

          // Printing informations:

          double kI = this.allkI.get(3);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(3);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        }

        // ******** 98%
        else if (i == 4) {

          this.setErrorParam(0.98);

          System.out.println("\n ########## 98% ########## \n");

          localSetuper.buildLocalProblem();

          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          if (this.isLins2019()) {
            // Calculating the error in the fixed region:
            this.calculateFixedRegionError();
          }

          // Printing informations:

          double kI = this.allkI.get(4);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(4);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        }

      }

    }

    // ################ A1 or A2 STRATEGIES:

    else {

      for (int i = 0; i < 5; i++) {

        if (i == 0) {
          this.setLocalDomainStrategy("EnrichmentZone");
          System.out.println("\n ########## STEP 1: Enrichment Zone ########## ");

          // 2) SOLVING THELOCAL PROBLEM

          localSetuper.buildLocalProblem();

          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          if (this.isLins2019()) {
            // Calculating the error in the fixed region:
            this.calculateFixedRegionError();
          }

          this.calculateBoundaryError();

          // Printing informations:

          double kI = this.allkI.get(0);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(0);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        } else if (i == 1) {
          this.setLocalDomainStrategy("EnrichmentZone_1Layer");
          System.out.println("\n ########## STEP 2: Enrichment Zone + 1 Layer ########## ");

          // 2) SOLVING THELOCAL PROBLEM

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          // Calculating the error in the fixed region:
          this.calculateFixedRegionError();

          this.calculateBoundaryError();

          // Printing informations
          double kI = this.allkI.get(1);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(1);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        } else if (i == 2) {
          this.setLocalDomainStrategy("EnrichmentZone_2Layers");
          System.out.println("\n ########## STEP 3: Enrichment Zone + 2 Layers ########## ");

          // 2) SOLVING THELOCAL PROBLEM

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          // Calculating the error in the fixed region:
          this.calculateFixedRegionError();

          this.calculateBoundaryError();

          // Printing informations
          double kI = this.allkI.get(2);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(2);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        } else if (i == 3) {
          this.setLocalDomainStrategy("EnrichmentZone_3Layers");
          System.out.println("\n ########## STEP 4: Enrichment Zone + 3 Layers ########## ");

          // 2) SOLVING THELOCAL PROBLEM

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          // Calculating the error in the fixed region:
          this.calculateFixedRegionError();

          this.calculateBoundaryError();

          // Printing informations
          double kI = this.allkI.get(3);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(3);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        } else if (i == 4) {
          this.setLocalDomainStrategy("EnrichmentZone_4Layers");
          System.out.println("\n ########## STEP 5: Enrichment Zone + 4 Layers ########## ");

          // 2) SOLVING THELOCAL PROBLEM

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          ((LocalSetuperGfem) localSetuper).addInitialNotch();

          this.solveLocalProblem();

          ArrayList<Double> sifs = this.getStressIntensityFactors();
          System.out.println("\nKI = " + sifs.get(0));
          this.allkI.add(sifs.get(0));
          System.out.println("KII = " + sifs.get(1));
          this.allkII.add(sifs.get(1));

          if (this.isWriteOutputFile()) {
            sendMessage();
          }

          // Calculating the error in the fixed region:
          this.calculateFixedRegionError();

          this.calculateBoundaryError();

          // Printing informations
          double kI = this.allkI.get(4);
          double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kII = this.allkII.get(4);
          double kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exactRelativeErrorLocalProblem = 0.0, absoluteErrorFixedRegion = 0.0, relativeErrorFixedRegion = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0,
              aproxSolutionNorm = 0.0;

          if (this.isLins2019()) {

            exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(i);

            absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(i);

            relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(i);

            aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(i);

          }

          double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(i);

          System.out.println("\n STEP " + (i + 1));
          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorFixedRegion + " " + relativeErrorFixedRegion + " "
              + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);

        }

      }
    }

    // Printing the informations from the 4 steps:

    // KI
    // Erro KI
    // KII
    // Erro KII
    // Eror global exato
    // Erro abs elementos trinca
    // Erro rel. elementos trinca
    // Energia deform.
    // Norma da soluo aprox. nos elementos da trinca

    System.out.println("\n----------------------------------- FINAL RESULTS -----------------------------------");

    for (int k = 0; k < 5; k++) {

      double kI = this.allkI.get(k);
      double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

      double kII = 0.0;
      double kIIerror = 0.0;

      if (this.getMode() == 3) {

        kII = this.allkII.get(k);
        kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
      }

      double exactRelativeErrorLocalProblem = 0.0, absoluteErrorCrackRegion = 0.0, relativeErrorCrackRegion = 0.0, aproxSolutionNorm = 0.0;

      if (this.isLins2019()) {

        exactRelativeErrorLocalProblem = this.exactRelativeErrorsLocalProblem.get(k);

        absoluteErrorCrackRegion = this.exactAbsoluteCrackRegionErrors.get(k);

        relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(k);

        aproxSolutionNorm = this.aproxSolutionNormFixedRegion.get(k);
      }

      double aproxStrainEnergyLocalProblem = this.aproxStrainEnergyLocalProblem.get(k);

      System.out.println("\n STEP " + (k + 1));

      if (this.getMode() == 3) {

        System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " "
            + aproxStrainEnergyLocalProblem + " " + aproxSolutionNorm);
      }

      else if (this.getMode() == 1) {
        System.out.println(kI + " " + kIerror + " " + exactRelativeErrorLocalProblem + " " + absoluteErrorCrackRegion + " " + relativeErrorCrackRegion + " " + aproxStrainEnergyLocalProblem + " "
            + aproxSolutionNorm);

      }

    }

    if (!this.isGlobalErrorPercentage()) {
      // BOUNDARY ERRORS

      System.out.println("\n BOUNDARY ERRORS IN THE GLOBAL PROBLEM:");

      System.out.println("\n Relative Estimated errors:");
      for (int a = 0; a < 5; a++) {
        System.out.println(this.estRelativeBoundaryErrors.get(a));
      }

      System.out.println("\n Absolute Estimated errors:");
      for (int a = 0; a < 5; a++) {
        System.out.println(this.estAbsBoundaryErrors.get(a));
      }

      System.out.println("\n Specific Estimated errors:");
      for (int a = 0; a < 5; a++) {
        System.out.println(this.estSpecificBoundaryErrors.get(a));
      }
    }

  }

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

    ZZBDErrorEstimator zz_local = new ZZBDErrorEstimator();
    zz_local.setModel((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0));
    zz_local.setAsymptoticProblem(true);

    // Relative error:
    double relativeExact_CrackZone = zz_local.getExactRelativeError(crackZoneLocal);

    this.exactRelativeCrackRegionErrors.add(relativeExact_CrackZone);
    System.out.println("Relative (exact) error in the cracked elements = " + relativeExact_CrackZone);

  }

  /**
   * This method calculates the relative error in the boundary of the local
   * domain.
   */
  public void calculateBoundaryError() {

    System.out.println("\n   Boundary errors in the GLOBAL problem:");
    // The global problem error estimator:

    ZZBDErrorEstimator zz_global = new ZZBDErrorEstimator();
    zz_global.setModel((GFemModel) this.getGlobalLocalDataManager().getGlobalModel());
    zz_global.setAsymptoticProblem(true);

    // The global elements in the boundary:
    ArrayList<Element> globalBoundary = this.getGlobalLocalDataManager().getBoundaryElements();

    // 1.1 The estimated relative error:
    double estRelativeBoundaryError = zz_global.getEstimatedRelativeError(globalBoundary);
    System.out.println("\nRelative (estimated) error in the boundary = " + estRelativeBoundaryError);
    this.estRelativeBoundaryErrors.add(estRelativeBoundaryError);

    // 1.2 The estimated absolute error:
    double absEstBoundaryError = zz_global.getEstimatedError(globalBoundary);
    System.out.println("\nAbsolute(estimated) error in the boundary = " + absEstBoundaryError);
    this.estAbsBoundaryErrors.add(absEstBoundaryError);

    ArrayList<Element> localDomain = this.getGlobalLocalDataManager().getLocalDomain();
    double localDomainArea = this.getArea(localDomain);
    double areaError = absEstBoundaryError / localDomainArea;
    this.estSpecificBoundaryErrors.add(areaError);
    System.out.println("Specific error = " + areaError);

    if (this.isLins2019()) {
      // 2.1 The exact relative error:
      double exactRelativeBoundaryError = zz_global.getExactRelativeError(globalBoundary);
      System.out.println("\nRelative (exact) error in the boundary = " + exactRelativeBoundaryError);
      this.exactRelativeBoundaryErrors.add(exactRelativeBoundaryError);

      // 2.2 The exact absolute error:
      double absExactBoundaryError = 0.0;
      try {
        absExactBoundaryError = zz_global.getExactEnergyNormError(globalBoundary);
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      System.out.println("\nAbsolute (exact) error in the boundary = " + absExactBoundaryError);
      this.exactAbsBoundaryErrors.add(absExactBoundaryError);
    }

  }

  /**
   * This method runs the 3 stages of a Global-Local analysis with LEFM crack
   * propagation.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   * @throws Exception
   */
  @Override
  public void execute() {

    this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
    this.listOfLastPoints.add(this.getInitialSecondPoint());

    this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
    this.listOfFirstPoints.add(this.getInitialFirstPoint());

    if (this.lPanel) {
      this.executeLpanel();
    }

    // ADAPTIVE LEFM:
    if (this.adaptiveLEFMAnalysis) {

      if (this.isPropTest()) {
        this.executePropTest();

      } else {

        this.executeTestsBC_BufferZone();

      }

    }

    // AUTOMATED LEFM:
    else {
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

      System.out.println("\n Estimated Error:");
      for (int i = 0; i < this.estErrorsEnrichedGlobalProblem.size(); i++) {
        System.out.println(this.estErrorsEnrichedGlobalProblem.get(i));
      }

      if (this.isLins2019()) {
        System.out.println("\n Exact Erros:");
        for (int i = 0; i < this.exactErrorsEnrichedGlobalProblem.size(); i++) {
          System.out.println(this.exactErrorsEnrichedGlobalProblem.get(i));
        }

        System.out.println("\n Exact Erros - LOCAL PROBLEM:");
        for (int i = 0; i < this.exactErrorsLocalProblem.size(); i++) {
          System.out.println(this.exactErrorsLocalProblem.get(i));
        }
      }

      long endTime = System.currentTimeMillis();

      System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);
      // }
    }
  }

  public void executePropTest() {
    // LOOP OVER CRACK PROPAGATION STEPS

    for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {

      this.stepNumber = stepNumber;
      this.cycleNumber = 0;

      System.out.println("\n---------------------------------------------");
      System.out.println("---- Crack Propagation Step Number " + (stepNumber + 1) + " ----");
      System.out.println("---------------------------------------------");

      if (stepNumber == 0) {

        this.solveGlobalProblem();
        if (this.isWriteOutputFile()) {
          sendMessage();
        }
      }

      // Solves the Global-Local Cycles

      if (this.isPropTestCycles()) {

        this.solveGlobalLocalCyclesTestProp();

      } else if (this.isAdapTestCycles()) {

        this.solveGlobalLocalCyclesTestAdap();

      } else {

        this.solveGlobalLocalCycles();
      }

      // Prepares the solution for the next propagation step:
      this.afterLastCycle();

    } // end steps

  }

  public void executeLpanel() {

    this.solveGlobalProblem();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();

    // Output file - local model
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    this.solveEnrichedGlobalProblem();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    cycleNumber = cycleNumber + 1;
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

      // Output file - local model
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      // *********************************** ENRICHED GLOBAL PROBLEM
      // ***********************************

      this.solveEnrichedGlobalProblem();
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } while (this.cycleNumber < 6);

  }

  /**
   * /** This method runs the 3 stages of an adaptive Global-Local analysis with
   * a static crack.
   * 
   * @author Gabriela Fonseca
   */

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

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();

    // Calculating the error in the fixed region:
    if (this.isLins2019()) {
      this.calculateFixedRegionError();
    }

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:
    ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
    this.allkI.add(sifsFirstCycle.get(0));
    this.allkII.add(sifsFirstCycle.get(1));
    System.out.println("\nkI (Cycle Number 1) = " + sifsFirstCycle.get(0) + "\n" + "kII (Cycle Number 1) = " + sifsFirstCycle.get(1));

    // Output file - local model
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

        if (this.isBufferPlusCycles()) {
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

        // SOLVES THE LOCAL PROBLEM
        this.solveLocalProblem();

        // Calculating the error in the fixed region:
        if (this.isLins2019()) {
          this.calculateFixedRegionError();
        }

        // Calculates the Stress Intensity Factors for the current Global-Local
        // Cycle
        ArrayList<Double> sifs = this.getStressIntensityFactors();
        System.out.println("\nkI (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(0));
        System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(1));

        this.allkI.add(sifs.get(0));
        this.allkII.add(sifs.get(1));

        // Output file - local model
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

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < 6);
    }

    // Printing informations:

    for (int k = 0; k < this.cycleNumber; k++) {
      double kI = this.allkI.get(k);
      double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

      double kII = this.allkII.get(k);
      double kIIerror = 0.0;

      if (this.getMode() == 3) {

        kII = this.allkII.get(k);
        kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
      }

      double relativeErrorCrackRegion = 0.0;

      if (this.isLins2019()) {

        relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(k);

      }

      int numberOfLocalElem = this.numberfLocalElements.get(k);
      int numberOfEnrNodes = this.numberofEnrichedNodes.get(k);

      double exactEnrGl = 0.0;
      if (this.isLins2019()) {
        exactEnrGl = this.exactRelativeErrorsEnrichedGlobalProblem.get(k);
      }

      double estEnrGl = this.estRelativeErrorsEnrGlobalProblem.get(k);

      double boundaryRelEstError = this.estRelativeBoundaryErrors.get(k);

      double boundaryRelExactError = 0.0;
      if (this.isLins2019()) {
        boundaryRelExactError = this.exactRelativeBoundaryErrors.get(k);
      }

      double estCrackedElements = this.estErrorCrackedElementsGlobalProblem.get(k);

      if (this.getMode() == 3) {

        System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + +relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError
            + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);
      }

      else if (this.getMode() == 1) {
        System.out.println(kI + " " + kIerror + " " + relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError + " " + boundaryRelEstError
            + " " + numberOfEnrNodes + " " + estCrackedElements);

      } else {

        if (this.isCisalhamento()) {
          kIerror = (34.0 - kI) / 34.0;
          kIIerror = (4.55 - kII) / 4.55;

          System.out
              .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);

        }

        else if (this.isCisalhamentoInclinada()) {
          kIerror = (1.508238233 - kI) / 1.508238233;
          kIIerror = (-0.729428828 - kII) / -0.729428828;

          System.out
              .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);

        }

        else {

          // Lins 2015:
          kIerror = (423.9899061 - kI) / 423.9899061;

          System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);
        }
      }

    }

    this.allkI.clear();
    this.allkII.clear();
    this.exactRelativeCrackRegionErrors.clear();
    this.exactRelativeErrorsEnrichedGlobalProblem.clear();
    this.estRelativeErrorsEnrGlobalProblem.clear();
    this.estRelativeBoundaryErrors.clear();
    this.exactRelativeBoundaryErrors.clear();
    this.estErrorCrackedElementsGlobalProblem.clear();
    this.numberfLocalElements.clear();

  }

  public void solveGlobalLocalCyclesTestProp() {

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

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();

    // Calculating the error in the fixed region:
    if (this.isLins2019()) {
      this.calculateFixedRegionError();
    }

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:
    ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
    this.allkI.add(sifsFirstCycle.get(0));
    this.allkII.add(sifsFirstCycle.get(1));
    System.out.println("\nkI (Cycle Number 1) = " + sifsFirstCycle.get(0) + "\n" + "kII (Cycle Number 1) = " + sifsFirstCycle.get(1));

    // Output file - local model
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

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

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

      if (this.isBufferPlusCycles()) {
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

      // SOLVES THE LOCAL PROBLEM
      this.solveLocalProblem();

      // Calculating the error in the fixed region:
      if (this.isLins2019()) {
        this.calculateFixedRegionError();
      }

      // Calculates the Stress Intensity Factors for the current Global-Local
      // Cycle
      ArrayList<Double> sifs = this.getStressIntensityFactors();
      System.out.println("\nkI (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(0));
      System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(1));

      this.allkI.add(sifs.get(0));
      this.allkII.add(sifs.get(1));

      // Output file - local model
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

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } while (this.cycleNumber < 4);

    // Printing informations:

    for (int k = 0; k < this.cycleNumber; k++) {
      double kI = this.allkI.get(k);
      double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

      double kII = this.allkII.get(k);
      double kIIerror = 0.0;

      if (this.getMode() == 3) {

        kII = this.allkII.get(k);
        kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
      }

      double relativeErrorCrackRegion = 0.0;

      if (this.isLins2019()) {

        relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(k);

      }

      int numberOfLocalElem = this.numberfLocalElements.get(k);
      int numberOfEnrNodes = this.numberofEnrichedNodes.get(k);

      double exactEnrGl = 0.0;
      if (this.isLins2019()) {
        exactEnrGl = this.exactRelativeErrorsEnrichedGlobalProblem.get(k);
      }

      double estEnrGl = this.estRelativeErrorsEnrGlobalProblem.get(k);

      double boundaryRelEstError = this.estRelativeBoundaryErrors.get(k);

      double boundaryRelExactError = 0.0;
      if (this.isLins2019()) {
        boundaryRelExactError = this.exactRelativeBoundaryErrors.get(k);
      }

      double estCrackedElements = this.estErrorCrackedElementsGlobalProblem.get(k);

      if (this.getMode() == 3) {

        System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + +relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError
            + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);
      }

      else if (this.getMode() == 1) {
        System.out.println(kI + " " + kIerror + " " + relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError + " " + boundaryRelEstError
            + " " + numberOfEnrNodes + " " + estCrackedElements);

      } else {

        if (this.isCisalhamento()) {
          kIerror = (34.0 - kI) / 34.0;
          kIIerror = (4.55 - kII) / 4.55;

          System.out
              .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);

        }

        else if (this.isCisalhamentoInclinada()) {
          kIerror = (1.508238233 - kI) / 1.508238233;
          kIIerror = (-0.729428828 - kII) / -0.729428828;

          System.out
              .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);

        }

        else {

          // Lins 2015:
          kIerror = (423.9899061 - kI) / 423.9899061;

          System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);
        }
      }

    }

    this.allkI.clear();
    this.allkII.clear();
    this.exactRelativeCrackRegionErrors.clear();
    this.exactRelativeErrorsEnrichedGlobalProblem.clear();
    this.estRelativeErrorsEnrGlobalProblem.clear();
    this.estRelativeBoundaryErrors.clear();
    this.exactRelativeBoundaryErrors.clear();
    this.estErrorCrackedElementsGlobalProblem.clear();
    this.numberfLocalElements.clear();
    this.numberofEnrichedNodes.clear();

    // Mudar para a = 0.5

    System.out.println("\n\n------------------------------------ STEP 2 ------------------------------------");
    this.cycleNumber = 0;

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    ((GlobalSetuperGfem) globalSetuper).setStep2();
    ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
    ((LocalSetuperGfem) localSetuper).removeDegenerations();

    // *********************************** LOCAL PROBLEM
    // ***********************************

    IPoint3d newSecondP = new IPoint3d(2.0, 4.0, 0.0);
    this.setInitialSecondPoint(newSecondP);
    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();

    // Calculating the error in the fixed region:
    if (this.isLins2019()) {
      this.calculateFixedRegionError();
    }

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:
    ArrayList<Double> sifsFirstCycle2 = this.getStressIntensityFactors();
    this.allkI.add(sifsFirstCycle2.get(0));
    this.allkII.add(sifsFirstCycle2.get(1));
    System.out.println("\nkI (Cycle Number 1) = " + sifsFirstCycle2.get(0) + "\n" + "kII (Cycle Number 1) = " + sifsFirstCycle2.get(1));

    // Output file - local model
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

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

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

      // *********************************** LOCAL PROBLEM
      // ***********************************

      // SOLVES THE LOCAL PROBLEM
      this.solveLocalProblem();

      // Calculating the error in the fixed region:
      if (this.isLins2019()) {
        this.calculateFixedRegionError();
      }

      // Calculates the Stress Intensity Factors for the current Global-Local
      // Cycle
      ArrayList<Double> sifs = this.getStressIntensityFactors();
      System.out.println("\nkI (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(0));
      System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(1));

      this.allkI.add(sifs.get(0));
      this.allkII.add(sifs.get(1));

      // Output file - local model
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

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } while (this.cycleNumber < 4);

    // Printing informations:

    for (int k = 0; k < this.cycleNumber; k++) {
      double kI = this.allkI.get(k);
      double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

      double kII = this.allkII.get(k);
      double kIIerror = 0.0;

      if (this.getMode() == 3) {

        kII = this.allkII.get(k);
        kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
      }

      double relativeErrorCrackRegion = 0.0;

      if (this.isLins2019()) {

        relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(k);

      }

      int numberOfLocalElem = this.numberfLocalElements.get(k);
      int numberOfEnrNodes = this.numberofEnrichedNodes.get(k);

      double exactEnrGl = 0.0;
      if (this.isLins2019()) {
        exactEnrGl = this.exactRelativeErrorsEnrichedGlobalProblem.get(k);
      }

      double estEnrGl = this.estRelativeErrorsEnrGlobalProblem.get(k);

      double boundaryRelEstError = this.estRelativeBoundaryErrors.get(k);

      double boundaryRelExactError = 0.0;
      if (this.isLins2019()) {
        boundaryRelExactError = this.exactRelativeBoundaryErrors.get(k);
      }

      double estCrackedElements = this.estErrorCrackedElementsGlobalProblem.get(k);

      if (this.getMode() == 3) {

        System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + +relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError
            + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);
      }

      else if (this.getMode() == 1) {
        System.out.println(kI + " " + kIerror + " " + relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError + " " + boundaryRelEstError
            + " " + numberOfEnrNodes + " " + estCrackedElements);

      } else {

        if (this.isCisalhamento()) {
          kIerror = (34.0 - kI) / 34.0;
          kIIerror = (4.55 - kII) / 4.55;

          System.out
              .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);

        }

        else if (this.isCisalhamentoInclinada()) {
          kIerror = (1.508238233 - kI) / 1.508238233;
          kIIerror = (-0.729428828 - kII) / -0.729428828;

          System.out
              .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);

        }

        else {

          // Lins 2015:
          kIerror = (423.9899061 - kI) / 423.9899061;

          System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + boundaryRelEstError + " " + numberOfEnrNodes + " " + estCrackedElements);
        }
      }

    }

    this.allkI.clear();
    this.allkII.clear();
    this.exactRelativeCrackRegionErrors.clear();
    this.exactRelativeErrorsEnrichedGlobalProblem.clear();
    this.estRelativeErrorsEnrGlobalProblem.clear();
    this.estRelativeBoundaryErrors.clear();
    this.exactRelativeBoundaryErrors.clear();
    this.estErrorCrackedElementsGlobalProblem.clear();
    this.numberfLocalElements.clear();
    this.numberofEnrichedNodes.clear();

  }

  public void solveGlobalLocalCyclesTestAdap() {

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

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();

    // Calculating the error in the fixed region:
    if (this.isLins2019()) {
      this.calculateFixedRegionError();
    }

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:
    ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
    this.allkI.add(sifsFirstCycle.get(0));
    this.allkII.add(sifsFirstCycle.get(1));
    System.out.println("\nkI (Cycle Number 1) = " + sifsFirstCycle.get(0) + "\n" + "kII (Cycle Number 1) = " + sifsFirstCycle.get(1));

    // Output file - local model
    // if (this.isWriteOutputFile()) {
    sendMessage();
    // }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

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

      if (this.isBufferPlusCycles()) {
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

      // SOLVES THE LOCAL PROBLEM
      this.solveLocalProblem();

      // Calculating the error in the fixed region:
      if (this.isLins2019()) {
        this.calculateFixedRegionError();
      }

      // Calculates the Stress Intensity Factors for the current Global-Local
      // Cycle
      ArrayList<Double> sifs = this.getStressIntensityFactors();
      System.out.println("\nkI (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(0));
      System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(1));

      this.allkI.add(sifs.get(0));
      this.allkII.add(sifs.get(1));

      // Output file - local model
      // if (this.isWriteOutputFile()) {
      sendMessage();
      // }

      // *********************************** ENRICHED GLOBAL PROBLEM
      // ***********************************

      this.solveEnrichedGlobalProblem();
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } while (this.cycleNumber < 4);

    // Printing informations:

    for (int k = 0; k < this.cycleNumber; k++) {
      double kI = this.allkI.get(k);
      double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

      double kII = 0.0;
      double kIIerror = 0.0;

      if (this.getMode() == 3) {

        kII = this.allkII.get(k);
        kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
      }

      double relativeErrorCrackRegion = 0.0;

      if (this.isLins2019()) {

        relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(k);

      }

      int numberOfLocalElem = this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList().size();
      int numberOfEnrNodes = this.getGlobalEnrichedNodes().size();

      double exactEnrGl = 0.0;
      if (this.isLins2019()) {
        exactEnrGl = this.exactRelativeErrorsEnrichedGlobalProblem.get(k);
      }

      double estEnrGl = this.estRelativeErrorsEnrGlobalProblem.get(k);

      double boundaryRelEstError = this.estRelativeBoundaryErrors.get(k);

      double boundaryRelExactError = this.exactRelativeBoundaryErrors.get(k);

      if (this.getMode() == 3) {

        System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + +relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError
            + " " + boundaryRelEstError + " " + numberOfEnrNodes);
      }

      else if (this.getMode() == 1) {
        System.out.println(kI + " " + kIerror + " " + relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError + " " + boundaryRelEstError
            + " " + numberOfEnrNodes);

      } else {
        kIerror = (423.9899061 - kI) / 423.9899061;

        System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + numberOfEnrNodes);

      }

    }

    this.allkI.clear();
    this.allkII.clear();
    this.exactRelativeCrackRegionErrors.clear();
    this.exactRelativeErrorsEnrichedGlobalProblem.clear();
    this.estRelativeErrorsEnrGlobalProblem.clear();
    this.estRelativeBoundaryErrors.clear();
    this.exactRelativeBoundaryErrors.clear();

    System.out.println("\n\n------------------------------------ LOCAL REFINADO ------------------------------------");

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    this.cycleNumber = 0;

    ((GlobalSetuperGfem) globalSetuper).setStep2();
    ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
    ((LocalSetuperGfem) localSetuper).removeDegenerations();

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // LOCAL REFINADO:

    this.setLinsMinimal1Edge(false);
    this.setLinsMinimal3Edges(true);

    // Enrichment
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    EnrichmentType enrich = new PolynomialEnrichment();
    enrich.setLabel("Poly1");
    ArrayList<Integer> enrichmentParametersX = new ArrayList<Integer>();
    enrichmentParametersX.add(1);
    enrichmentParametersX.add(0);

    ArrayList<Integer> enrichmentParametersY = new ArrayList<Integer>();
    enrichmentParametersY.add(0);
    enrichmentParametersY.add(1);

    ArrayList<Integer> enrichmentParametersZ = new ArrayList<Integer>();
    enrichmentParametersZ.add(0);
    enrichmentParametersZ.add(0);

    enrich.setEnrichmentParameterX(enrichmentParametersX);
    enrich.setEnrichmentParameterY(enrichmentParametersY);
    enrich.setEnrichmentParameterZ(enrichmentParametersZ);
    enrichList.add(enrich);

    this.setLocalEnrichmentsList(enrichList);

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    ((LocalSetuperGfem) localSetuper).addInitialNotch();

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();
    sendMessage();

    // Calculating the error in the fixed region:
    if (this.isLins2019()) {
      this.calculateFixedRegionError();
    }

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:
    ArrayList<Double> sifsFirstCycle2 = this.getStressIntensityFactors();
    this.allkI.add(sifsFirstCycle2.get(0));
    this.allkII.add(sifsFirstCycle2.get(1));
    System.out.println("\nkI (Cycle Number 1) = " + sifsFirstCycle2.get(0) + "\n" + "kII (Cycle Number 1) = " + sifsFirstCycle2.get(1));

    // Output file - local model
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }
    this.cycleNumber = 1;
    // Printing informations:

    for (int k = 0; k < this.cycleNumber; k++) {
      double kI = this.allkI.get(k);
      double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

      double kII = 0.0;
      double kIIerror = 0.0;

      if (this.getMode() == 3) {

        kII = this.allkII.get(k);
        kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
      }

      double relativeErrorCrackRegion = 0.0;

      if (this.isLins2019()) {

        relativeErrorCrackRegion = this.exactRelativeCrackRegionErrors.get(k);

      }

      int numberOfLocalElem = this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList().size();
      int numberOfEnrNodes = this.getGlobalEnrichedNodes().size();

      double exactEnrGl = 0.0;
      if (this.isLins2019()) {
        exactEnrGl = this.exactRelativeErrorsEnrichedGlobalProblem.get(k);
      }

      double estEnrGl = this.estRelativeErrorsEnrGlobalProblem.get(k);

      double boundaryRelEstError = this.estRelativeBoundaryErrors.get(k);

      double boundaryRelExactError = this.exactRelativeBoundaryErrors.get(k);

      if (this.getMode() == 3) {

        System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + +relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError
            + " " + boundaryRelEstError + " " + numberOfEnrNodes);
      }

      else if (this.getMode() == 1) {
        System.out.println(kI + " " + kIerror + " " + relativeErrorCrackRegion + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + boundaryRelExactError + " " + boundaryRelEstError
            + " " + numberOfEnrNodes);

      } else {
        kIerror = (423.9899061 - kI) / 423.9899061;

        System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + estEnrGl + " " + numberOfEnrNodes);

      }

    }

    this.allkI.clear();
    this.allkII.clear();
    this.exactRelativeCrackRegionErrors.clear();
    this.exactRelativeErrorsEnrichedGlobalProblem.clear();
    this.estRelativeErrorsEnrGlobalProblem.clear();
    this.estRelativeBoundaryErrors.clear();
    this.exactRelativeBoundaryErrors.clear();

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

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));

    globalSolution.setSolverType(this.getGlobalSolverType());

    // ERROR ESTIMATION:
    ((GFemModel) globalModel).setEnergyNormErrorEstimation(true);

    try {

      globalSolution.execute();

      this.calculateGlobalProblemError();

      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

    } catch (Exception e) {
      e.printStackTrace();
    }

    Model initialGlobalModel = new GFemModel();
    initialGlobalModel = globalModel;
    this.globalLocalDataManager.setInitialGlobalModel(initialGlobalModel);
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

    localModel.setSizeOFGlobalXu(this.globalSolution.getAssembler().getSizeOfXu());
    this.numberfLocalElements.add(localModel.getElementsList().size());

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);

    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    try {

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

    if (this.isLins2019()) {
      double exactError = 0.0;
      double exactRelativeErorr = 0.0;

      ZZBDErrorEstimator zz_local = new ZZBDErrorEstimator();
      zz_local.setModel((GFemModel) this.globalLocalDataManager.getLocalModelsList().get(0));
      zz_local.setAsymptoticProblem(true);

      try {
        exactError = zz_local.getGlobalExactEnergyNormError();
        exactRelativeErorr = zz_local.getGlobalExactRelativeError();

        this.exactErrorsLocalProblem.add(exactError);
        this.exactRelativeErrorsLocalProblem.add(exactRelativeErorr);
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }

      System.out.println("\nEXACT ERROR (LOCAL MODEL) = " + exactError);
      System.out.println("Exact relative error (LOCAL MODEL) = " + exactRelativeErorr);

      double exactStrainEnergy = zz_local.getExactStrainEnergy();
      System.out.println("Exact strain energy (LOCAL MODEL) = " + exactStrainEnergy);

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

    this.setUpEnrichedGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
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
    globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

    this.calculateEnrichedGlobalProblemError();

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
          listOfFirstAngles.get(i), listOfLastAngles.get(i), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), 1, this.getCrackIncrement(), this.isSubdivisionIntegration(),
          this.isGeometricalEnrichment(), this.getEnrichmentRadius(), this.isOnlyODenrichments(), this.isLins2019(), this.isGfemAnalysis(), this.getLinsMinimal3Edges(), this.getLinsMinimal1Edge());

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
   * Estimates de error in the global problem using the ZZ-BD error estimator.
   */
  public void calculateGlobalProblemError() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.zz_GlobalProblem = new ZZBDErrorEstimator((GFemModel) globalModel, 201);

    try {
      if (this.isLins2019()) {
        this.zz_GlobalProblem.setAsymptoticProblem(true);
        globalModel.setAsymptoticProblem(true);
      }

      if (this.islPanel()) {
        this.zz_GlobalProblem.setlPanel(true);
      }

      this.zz_GlobalProblem.calculateError();

      double estError = zz_GlobalProblem.getGlobalEstError();
      this.globalLocalDataManager.setGlobalProblemEstError(estError);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Estimates de error in the local problem using the ZZ-BD error estimator.
   */
  public void calculateLocalProblemError() {

    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);

    this.zz_LocalProblem = new ZZBDErrorEstimator((GFemModel) localModel, 201);
    try {
      this.zz_LocalProblem.calculateError();
    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Estimates de error in the global problem using the ZZ-BD error estimator.
   */
  public void calculateEnrichedGlobalProblemError() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.zz_EnrichedGlobalProblem = new ZZBDErrorEstimator((GFemModel) globalModel, 201);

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
      //
      //// double h =
      // Math.abs(globalModel.getElementsList().get(0).getIncidence().get(0).getX()
      // - globalModel.getElementsList().get(0).getIncidence().get(2).getX());
      //// crackEnrGlobalProblem.setGeometricalEnrichment(true);
      //// crackEnrGlobalProblem.setEnrichmentRadius(h*4.0);
      //
      // Adiciono no modelo global enriquecido
      ArrayList<CrackErrorEstimation> crackslist = new ArrayList<CrackErrorEstimation>();
      crackslist.add(crackEnrGlobalProblem);
      ((GFemModel) globalModel).setCrackErrorEstimation(crackslist);

      // this.zz_EnrichedGlobalProblem.setCrackInEnrichedGlobalProblem(crackEnrGlobalProblem);

    }

    try {

      this.zz_EnrichedGlobalProblem.calculateError();

      this.estErrorsEnrichedGlobalProblem.add(this.zz_EnrichedGlobalProblem.getGlobalEstError());

      this.globalLocalDataManager.setGlobalProblemEstError(this.zz_EnrichedGlobalProblem.getGlobalEstError());

      this.estRelativeErrorsEnrGlobalProblem.add(this.zz_EnrichedGlobalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {

        this.exactErrorsEnrichedGlobalProblem.add(this.zz_EnrichedGlobalProblem.getGlobalExactError());
        this.exactRelativeErrorsEnrichedGlobalProblem.add(this.zz_EnrichedGlobalProblem.getRelativeExactError());
      }

      // boundary relative error:
      ArrayList<Element> boundaryElements = this.getGlobalLocalDataManager().getBoundaryElements();

      double boundaryRelEstError = this.zz_EnrichedGlobalProblem.getEstimatedRelativeError(boundaryElements);
      this.estRelativeBoundaryErrors.add(boundaryRelEstError);
      System.out.println("\nBoundary ESTIMATED error = " + boundaryRelEstError);

      if (this.isLins2019()) {
        double boundaryRelExactError = this.zz_EnrichedGlobalProblem.getExactRelativeError(boundaryElements);
        this.exactRelativeBoundaryErrors.add(boundaryRelExactError);
        System.out.println("Boundary EXACT error = " + boundaryRelExactError);

      }

      ArrayList<Element> crackElements = ((LocalSetuperGfem) this.localSetuper).getCrackedElements();

      double estErrorCrackedElements = this.zz_EnrichedGlobalProblem.getEstimatedRelativeError(crackElements);

      this.estErrorCrackedElementsGlobalProblem.add(estErrorCrackedElements);
      System.out.println("\n Estimated relative error in the cracked elements = " + estErrorCrackedElements);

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
    // procurar quais elementos estão no contorno.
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
    // procurar quais elementos estão no contorno.
    if (this.isImposeAsymptoticSolution()) {

      for (Element element : this.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

        ((GFemElement) element).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) element).setMode(this.getMode());
      }
    }
  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveAdaptiveGlobalLocalCycles() {
    double previousBoundaryErorr = 0.0;
    double difference = 0.0;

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
    }
    // } else if (this.stepNumber != 0) {
    // // Adds all the crack segments for the current propagation step:
    // this.addAllCracks();
    // }

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Calculates the Stress Intensity Factors for the FIRST Global-Local Cycle:
    ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
    this.allkI.add(sifsFirstCycle.get(0));
    this.allkII.add(sifsFirstCycle.get(1));
    System.out.println("\nkI (Cycle Number 1) = " + sifsFirstCycle.get(0) + "\n" + "kII (Cycle Number 1) = " + sifsFirstCycle.get(1));

    // SOLVES THE ENRICHED GLOBAL PROBLEM
    this.solveEnrichedGlobalProblem();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    ArrayList<Element> boundaryLayer = this.getGlobalLocalDataManager().getBoundaryElements();
    // double boundaryError = ((LocalSetuperGfem)
    // localSetuper).getErrorSum(boundaryLayer);
    // System.out.println("Global error = " + boundaryError);

    ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
    zz.setModel((GFemModel) this.getGlobalLocalDataManager().getGlobalModel());

    double relativeBoundaryError = zz.getEstimatedRelativeError(boundaryLayer);
    this.relativeBoundaryErrors.add(relativeBoundaryError);
    System.out.println("Relative (estimated) error = " + relativeBoundaryError);

    previousBoundaryErorr = relativeBoundaryError;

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
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      // Calculates the Stress Intensity Factors for the current Global-Local
      // Cycle
      ArrayList<Double> sifs = this.getStressIntensityFactors();
      // Prints the current values of kI and kII
      System.out.println("\nkI (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(0));
      System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(1));

      this.allkI.add(sifs.get(0));
      this.allkII.add(sifs.get(1));

      // SOLVES THE ENRICHED GLOBAL PROBLEM
      this.solveEnrichedGlobalProblem();
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      // double newBoundaryError = ((LocalSetuperGfem)
      // localSetuper).getErrorSum(boundaryLayer);
      // System.out.println("Global error = " + newBoundaryError);

      double newRelativeBoundaryError = zz.getEstimatedRelativeError(boundaryLayer);
      this.relativeBoundaryErrors.add(newRelativeBoundaryError);
      System.out.println("Relative (estimated) error = " + newRelativeBoundaryError);

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

      difference = Math.abs(newRelativeBoundaryError - previousBoundaryErorr);
      previousBoundaryErorr = newRelativeBoundaryError;

    } while (this.cycleNumber < 4);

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

  public double getArea(ArrayList<Element> elemList) {

    Element e = elemList.get(0);
    double b = e.getIncidence().get(0).getNode().getX() - e.getIncidence().get(2).getNode().getX();
    double h = e.getIncidence().get(0).getNode().getY() - e.getIncidence().get(2).getNode().getY();
    double area = Math.abs(b * h * elemList.size());

    return area;
  }

  // # END METHODS #

}
