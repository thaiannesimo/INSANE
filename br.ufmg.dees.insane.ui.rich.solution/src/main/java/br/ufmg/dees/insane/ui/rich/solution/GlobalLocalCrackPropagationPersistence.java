package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;

public class GlobalLocalCrackPropagationPersistence {
  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalCrackPropagationSimulationManager";
  static String globalSetUpType = "GlobalSetuperGfem";
  static String localSetUpType = "LocalSetuperGfem";
  static final String ROOT_PATH = "C:\\Users\\gabri\\OneDrive\\Documentos\\ArquivoDeEntrada";

  static final String SUB_PATH = File.separator + "";
  // ----------------------------------------------------------------------
  // # TEST CLASS ATTRIBUTES #
  GlobalLocalDataManager gldm = new GlobalLocalDataManager();
  GlobalLocalSimulationManager simulationManager;
  Model global;
  static PersistenceAsXml p = new PersistenceAsXml();
  // # END TEST CLASS ATTRIBUTES #
  // ----------------------------------------------------------------------

  // # MAIN TO CALL THE TESTS #
  /**
   * Main method to run the tests.
   * <p>
   * ATTENTION! Take a look at each method to see what they're doing.
   * <p>
   * *NOTE 1*: If you change the models, take a look at each test method and see
   * if they are checking what needs to be checked.
   * 
   * @param args string
   * @throws Exception
   */
  public static void main(String[] args) throws Exception {
    // The class test

    GlobalLocalCrackPropagationPersistence smTest = new GlobalLocalCrackPropagationPersistence();

    Boolean autoTests = true;

    if (autoTests) {

      int numberOfGlobalModels = smTest.getNumberOfGlobalModelFiles();

      for (int i = 0; i < numberOfGlobalModels; i++) {

        // Fill global model
        smTest.fillGlobalModel(i);

        // SimulationManager
        smTest.simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
        smTest.simulationManager.getGlobalLocalDataManager().setGlobalModel(smTest.global);
        smTest.simulationManager.setTestsBC(true);
        // -----------------------------------------------------------------------------
        // ASYMPTOTIC PROBLEM

        smTest.simulationManager.setImposeAsymptoticSolution(true);
        smTest.simulationManager.setMode(3);

        if (smTest.simulationManager.isImposeAsymptoticSolution()) {
          System.out.println("\nAsymptotic problem, Mode: " + smTest.simulationManager.getMode());
        }

        // -----------------------------------------------------------------------------

        // OUTPUT FILE:
        smTest.simulationManager.setWriteOutputFile(false);
        smTest.simulationManager.setGlobalProblemOutputFiles(false);

        // -----------------------------------------------------------------------------

        // ADAPTIVE, AUTOMATED OR PRESCRIBED LOCAL DOMAIN:

        // Print the elements?
        smTest.simulationManager.setPrintEnrichmentZoneAndBoundary(false);

        smTest.simulationManager.setAdaptiveLEFMAnalysis(true);
        
        smTest.simulationManager.setSecondCycleTest(true);

        // Adaptive tests?
        smTest.simulationManager.setAdaptiveTest(true);

        smTest.simulationManager.setGlobalErrorPercentage(false);
        
        
        smTest.simulationManager.setA2Percentage(false);
        
//        Enriched global problem:
        
        smTest.simulationManager.setSolveEnrichedGlobalProblem(false);
         smTest.simulationManager.setErrorParam(0.95);
//         smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone");
//         smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_1Layer");
//         smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_2Layers");
//         smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_3Layers");
//         smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_4Layers");
         
         

        smTest.simulationManager.setA1Strategy(false);
        smTest.simulationManager.setA2Strategy(false);
        smTest.simulationManager.setAdaptiveCycles(false);

        // Crack enrichment in the local model:
        smTest.simulationManager.setIncludeEnrichmentRadius(false);
        smTest.simulationManager.setSmallGeometricalEnrichment(true);

        // -----------------------------------------------------------------------------

        // BOUNDARY CONDITIONS

//         smTest.simulationManager.setKappaCalculation(true);

        smTest.simulationManager.setKappaCalculation(false);
        smTest.simulationManager.setKappaParameter(1e10);

        smTest.simulationManager.setTransferDiscontinuousStresses(false);
        smTest.simulationManager.setTransferAverageStresses(false);
        smTest.simulationManager.setTransferRecovSolution(true);
        smTest.simulationManager.setTransferExactStresses(false);

        // -----------------------------------------------------------------------------
        // Printing informations:
        System.out.println("\nKappa calculation: " + smTest.simulationManager.isKappaCalculation());
        if (!smTest.simulationManager.isKappaCalculation()) {
          System.out.println("Kappa =  " + smTest.simulationManager.getKappaParameter());
        }
        System.out.println("Recovered stresses: " + smTest.simulationManager.isTransferRecovSolution());
        System.out.println("Average stresses: " + smTest.simulationManager.isTransferAverageStresses());
        System.out.println("Discontinuous stresses: " + smTest.simulationManager.isTransferDiscontinuousStresses());

        // -----------------------------------------------------------------------------

        // STABLE GLOBAL LOCAL ENRICHMENT:
        smTest.simulationManager.setStableGlobalLocalEnrichment(false);
        System.out.println("\nStable GL: " + smTest.simulationManager.isStableGlobalLocalEnrichment() + "\n");

        // -----------------------------------------------------------------------------

        // CRACK PROPAGATION

        System.out.println("\nCRACK INFORMATION:");

        smTest.simulationManager.setEvaluationModel("Local");

        String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
        smTest.simulationManager.setDiscontinuityType(discontinuityType);

        String label = "D1";
        smTest.simulationManager.setDiscontinuityLabel(label);

        IPoint3d firstPoint = new IPoint3d(0.0, 0.5, 0.0);
        smTest.simulationManager.setInitialFirstPoint(firstPoint);
        System.out.println("FirstPoint = " + firstPoint.getX() + ", " + firstPoint.getY());

        double firstTheta = 0.0;

        smTest.simulationManager.setInitialFirstTheta(firstTheta);
        System.out.println("FirstTheta = " + firstTheta);

        IPoint3d secondPoint = new IPoint3d(0.5, 0.5, 0.0);
        smTest.simulationManager.setInitialSecondPoint(secondPoint);
        System.out.println("SecondPoint = " + secondPoint.getX() + ", " + secondPoint.getY());

        double secondTheta = 0.0;
        smTest.simulationManager.setInitialSecondTheta(secondTheta);
        System.out.println("FirstTheta = " + secondTheta);

        int fracModes = 4;
        smTest.simulationManager.setFracModes(fracModes);

        double interactIntegRadiusMultiplier = 2.0;
        smTest.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

        int singleOrDoubleCrackTip = 1;
        smTest.simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

        double crackIncrement = 0.556;
        smTest.simulationManager.setCrackIncrement(crackIncrement);

        int crackPropagationSteps = 1;
        smTest.simulationManager.setCrackPropagationSteps(crackPropagationSteps);

        // Integration by Bruna Caroline
        boolean subdivisionIntegration = false;
        smTest.simulationManager.setSubdivisionIntegration(subdivisionIntegration);

        // Geometrical Enrichment
        boolean geometricalEnrichment = false;
        smTest.simulationManager.setGeometricalEnrichment(geometricalEnrichment);

        // Enrichment radius
        double enrichmentRadius = 0.0;
        smTest.simulationManager.setEnrichmentRadius(enrichmentRadius);

        // Only OD enrichments
        boolean onlyOD = false;
        smTest.simulationManager.setOnlyODenrichments(onlyOD);

        // Lins 2019
        boolean lins2019 = true;
        smTest.simulationManager.setLins2019(lins2019);

        // GFEM Analysis
        boolean gfemAnalysis = false;
        smTest.simulationManager.setGfemAnalysis(gfemAnalysis);

        // Lins 2019 with minimal enrichments
        boolean linsMinimal = false;
        smTest.simulationManager.setLinsMinimal1Edge(linsMinimal);

        // -----------------------------------------------------------------------------

        // GENERAL INFORMATIONS:

        // SOLVER
        smTest.simulationManager.setLocalSolverType(201);
        smTest.simulationManager.setGlobalSolverType(201);

        // LOCAL MESH
        smTest.simulationManager.setDivisionsNumber(2);
        smTest.simulationManager.setMeshRefinementType("TransfiniteMapping");

        // TRUE FOR MIXED MODE
        smTest.simulationManager.setConvergencekII(true);

        // Label
        smTest.simulationManager.setLocalLabel("GfemModel");

        // AnalysisModel
        AnalysisModel am = smTest.global.getGlobalAnalysisModel();
        smTest.simulationManager.setLocalAnalysisModel(am);

        // ProblemDriver
        ProblemDriver pd = new GFemParametric();
        smTest.simulationManager.setLocalProblemDriver(pd);

        // ConstitutiveModel
        ConstitutiveModel cm = new LinearElasticConstModel();
        smTest.simulationManager.setLocalConstitutiveModel(cm);

        // Material
        Material mat = smTest.global.getMaterialsList().get(0);
        smTest.simulationManager.setLocalMaterial(mat);
        
        // Degenerations
        PrescribedDegeneration deg = new PrescribedDegeneration();
        deg.setThickness(1.0);
        deg.setMaterial(mat);
        deg.setOriginalLabel("deg");
        deg.setLabel("deg");
        smTest.simulationManager.setLocalDegeneration(deg);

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

        smTest.simulationManager.setLocalEnrichmentsList(enrichList);

        // -----------------------------------------------------------------------------

        // Printing informations:
        if (smTest.simulationManager.isAdaptiveLEFMAnalysis()) {
          System.out.println("\n**** ADAPTIVE LEFM ****");
        }
        if (smTest.simulationManager.isAdaptiveLocalModel()) {
          System.out.println("\n**** AUTOMATED LEFM ****");
        }
        if (!smTest.simulationManager.isAdaptiveLEFMAnalysis() && !smTest.simulationManager.isAdaptiveLocalModel()) {
          System.out.println("\n**** PRESCRIBED LOCAL DOMAIN ****");
        }

        if (smTest.simulationManager.isA1Strategy()) {
          System.out.println("Local domain: A1 strategy");
        }

        if (smTest.simulationManager.isA2Strategy()) {
          System.out.println("Local domain: A2 strategy");
        }

        smTest.simulationManager.addObserver(p);

        // // Configuring persistence
        p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
        p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

        // Running tests
        smTest.testGlobalLocal();

        // smTest.simulationManager.execute();

      }

    }

    else {

      smTest.prepareTest();
      smTest.simulationManager.addObserver(p);

      // // Configuring persistence
      p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
      p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

      // Running tests
      smTest.testGlobalLocal();
    }

  }

  // # TEST CLASS METHODS #this.removeDegenerationsLocal();

  /**
   * Sets up the Insane models for tests.
   */
  public void prepareTest() {

    boolean testsBC = true;

    if (testsBC) {
      this.prepareTest_testsBC();
    }

    else {
      this.prepareStandardTest();
    }

  }

  public void prepareAUTOTest_testsBC() {

    int numberOfFiles = this.getNumberOfGlobalModelFiles();

    for (int cont = 0; cont < numberOfFiles; cont++) {

      // Fill global model
      this.fillGlobalModel(cont);

      // SimulationManager
      simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
      simulationManager.getGlobalLocalDataManager().setGlobalModel(global);
      simulationManager.setTestsBC(true);
      // -----------------------------------------------------------------------------
      // ASYMPTOTIC PROBLEM

      simulationManager.setImposeAsymptoticSolution(true);
      simulationManager.setMode(3);

      if (simulationManager.isImposeAsymptoticSolution()) {
        System.out.println("\nAsymptotic problem, Mode: " + simulationManager.getMode());
      }

      // -----------------------------------------------------------------------------

      // OUTPUT FILE:
      simulationManager.setWriteOutputFile(false);

      // -----------------------------------------------------------------------------

      // ADAPTIVE, AUTOMATED OR PRESCRIBED LOCAL DOMAIN:

      // Print the elements?
      simulationManager.setPrintEnrichmentZoneAndBoundary(false);

      simulationManager.setAdaptiveLEFMAnalysis(true);

      // Adaptive tests?
      simulationManager.setAdaptiveTest(true);

      simulationManager.setGlobalErrorPercentage(true);

      simulationManager.setA1Strategy(false);
      simulationManager.setA2Strategy(false);
      simulationManager.setAdaptiveCycles(false);

      // Crack enrichment in the local model:
      simulationManager.setIncludeEnrichmentRadius(false);
      simulationManager.setSmallGeometricalEnrichment(true);

      // -----------------
      simulationManager.setAdaptiveLocalModel(false);

      // -----------------------------------------------------------------------------

      // BOUNDARY CONDITIONS

      // simulationManager.setKappaCalculation(true);

      // simulationManager.setKappaCalculation(false);
      // simulationManager.setKappaParameter(1e10);

      simulationManager.setTransferDiscontinuousStresses(false);
      simulationManager.setTransferAverageStresses(false);
      simulationManager.setTransferRecovSolution(false);
      simulationManager.setTransferExactStresses(true);

      // -----------------------------------------------------------------------------
      // Printing informations:
      System.out.println("\nKappa calculation: " + simulationManager.isKappaCalculation());
      if (!simulationManager.isKappaCalculation()) {
        System.out.println("Kappa =  " + simulationManager.getKappaParameter());
      }
      System.out.println("Recovered stresses: " + simulationManager.isTransferRecovSolution());
      System.out.println("Average stresses: " + simulationManager.isTransferAverageStresses());
      System.out.println("Discontinuous stresses: " + simulationManager.isTransferDiscontinuousStresses());

      // -----------------------------------------------------------------------------

      // STABLE GLOBAL LOCAL ENRICHMENT:
      simulationManager.setStableGlobalLocalEnrichment(false);
      System.out.println("\nStable GL: " + simulationManager.isStableGlobalLocalEnrichment() + "\n");

      // -----------------------------------------------------------------------------

      // CRACK PROPAGATION

      System.out.println("\nCRACK INFORMATION:");

      simulationManager.setEvaluationModel("Local");

      String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
      this.simulationManager.setDiscontinuityType(discontinuityType);

      String label = "D1";
      this.simulationManager.setDiscontinuityLabel(label);

      IPoint3d firstPoint = new IPoint3d(0.0, 0.5, 0.0);
      this.simulationManager.setInitialFirstPoint(firstPoint);
      System.out.println("FirstPoint = " + firstPoint.getX() + ", " + firstPoint.getY());

      double firstTheta = 0.0;

      this.simulationManager.setInitialFirstTheta(firstTheta);
      System.out.println("FirstTheta = " + firstTheta);

      IPoint3d secondPoint = new IPoint3d(0.5, 0.5, 0.0);
      this.simulationManager.setInitialSecondPoint(secondPoint);
      System.out.println("SecondPoint = " + secondPoint.getX() + ", " + secondPoint.getY());

      double secondTheta = 0.0;
      this.simulationManager.setInitialSecondTheta(secondTheta);
      System.out.println("FirstTheta = " + secondTheta);

      int fracModes = 4;
      this.simulationManager.setFracModes(fracModes);

      double interactIntegRadiusMultiplier = 2.0;
      this.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

      int singleOrDoubleCrackTip = 1;
      this.simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

      double crackIncrement = 0.556;
      this.simulationManager.setCrackIncrement(crackIncrement);

      int crackPropagationSteps = 1;
      this.simulationManager.setCrackPropagationSteps(crackPropagationSteps);

      // Integration by Bruna Caroline
      boolean subdivisionIntegration = false;
      this.simulationManager.setSubdivisionIntegration(subdivisionIntegration);

      // Geometrical Enrichment
      boolean geometricalEnrichment = false;
      this.simulationManager.setGeometricalEnrichment(geometricalEnrichment);

      // Enrichment radius
      double enrichmentRadius = 0.0;
      this.simulationManager.setEnrichmentRadius(enrichmentRadius);

      // Only OD enrichments
      boolean onlyOD = false;
      this.simulationManager.setOnlyODenrichments(onlyOD);

      // Lins 2019
      boolean lins2019 = true;
      this.simulationManager.setLins2019(lins2019);

      // GFEM Analysis
      boolean gfemAnalysis = false;
      this.simulationManager.setGfemAnalysis(gfemAnalysis);

      // Lins 2019 with minimal enrichments
      boolean linsMinimal = false;
      this.simulationManager.setLinsMinimal1Edge(linsMinimal);

      // -----------------------------------------------------------------------------

      // GENERAL INFORMATIONS:

      // SOLVER
      simulationManager.setLocalSolverType(201);
      simulationManager.setGlobalSolverType(201);

      // LOCAL MESH
      simulationManager.setDivisionsNumber(2);
      simulationManager.setMeshRefinementType("TransfiniteMapping");

      // TRUE FOR MIXED MODE
      simulationManager.setConvergencekII(true);

      // Label
      simulationManager.setLocalLabel("GfemModel");

      // AnalysisModel
      AnalysisModel am = global.getGlobalAnalysisModel();
      simulationManager.setLocalAnalysisModel(am);

      // ProblemDriver
      ProblemDriver pd = new GFemParametric();
      simulationManager.setLocalProblemDriver(pd);

      // ConstitutiveModel
      ConstitutiveModel cm = new LinearElasticConstModel();
      simulationManager.setLocalConstitutiveModel(cm);

      // Material
      Material mat = global.getMaterialsList().get(0);
      simulationManager.setLocalMaterial(mat);

      // Degenerations
      PrescribedDegeneration deg = new PrescribedDegeneration();
      deg.setThickness(1.0);
      deg.setMaterial(mat);
      deg.setOriginalLabel("deg");
      deg.setLabel("deg");
      simulationManager.setLocalDegeneration(deg);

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

      simulationManager.setLocalEnrichmentsList(enrichList);

      // -----------------------------------------------------------------------------

      // Printing informations:
      if (simulationManager.isAdaptiveLEFMAnalysis()) {
        System.out.println("\n**** ADAPTIVE LEFM ****");
      }
      if (simulationManager.isAdaptiveLocalModel()) {
        System.out.println("\n**** AUTOMATED LEFM ****");
      }
      if (!simulationManager.isAdaptiveLEFMAnalysis() && !simulationManager.isAdaptiveLocalModel()) {
        System.out.println("\n**** PRESCRIBED LOCAL DOMAIN ****");
      }

      if (simulationManager.isA1Strategy()) {
        System.out.println("Local domain: A1 strategy");
      }

      if (simulationManager.isA2Strategy()) {
        System.out.println("Local domain: A2 strategy");
      }

      simulationManager.execute();
    }
  }

  public void prepareTest_testsBC() {

    // Fill global model
    this.fillGlobalModel();

    // SimulationManager
    simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(this.global);

    simulationManager.setTestsBC(true);
    // -----------------------------------------------------------------------------
    // ASYMPTOTIC PROBLEM

    simulationManager.setImposeAsymptoticSolution(true);
    simulationManager.setMode(3);

    if (simulationManager.isImposeAsymptoticSolution()) {
      System.out.println("\nAsymptotic problem, Mode: " + simulationManager.getMode());
    }

    // -----------------------------------------------------------------------------

    // OUTPUT FILE:
    simulationManager.setWriteOutputFile(false);
    simulationManager.setGlobalProblemOutputFiles(false);

    // -----------------------------------------------------------------------------

    // ADAPTIVE, AUTOMATED OR PRESCRIBED LOCAL DOMAIN:

    // Print the elements?
    simulationManager.setPrintEnrichmentZoneAndBoundary(false);

    simulationManager.setAdaptiveLEFMAnalysis(true);

    // Adaptive tests?
    simulationManager.setAdaptiveTest(true);

    simulationManager.setGlobalErrorPercentage(true);
    simulationManager.setSolveEnrichedGlobalProblem(true);

    simulationManager.setA1Strategy(false);
    simulationManager.setA2Strategy(false);
    simulationManager.setAdaptiveCycles(false);

    // Crack enrichment in the local model:
    simulationManager.setIncludeEnrichmentRadius(false);
    simulationManager.setSmallGeometricalEnrichment(true);

    // ---------------simulationManager.ionManager.setAdaptiveLocalModel(false);

    // -----------------------------------------------------------------------------

    // BOUNDARY CONDITIONS

    // simulationManager.setKappaCalculation(true);

    simulationManager.setKappaCalculation(false);
    simulationManager.setKappaParameter(1e10);

    simulationManager.setTransferDiscontinuousStresses(false);
    simulationManager.setTransferAverageStresses(false);
    simulationManager.setTransferRecovSolution(true);
    simulationManager.setTransferExactStresses(false);

    // -----------------------------------------------------------------------------
    // Printing informations:
    System.out.println("\nKappa calculation: " + simulationManager.isKappaCalculation());
    if (!simulationManager.isKappaCalculation()) {
      System.out.println("Kappa =  " + simulationManager.getKappaParameter());
    }
    System.out.println("Recovered stresses: " + simulationManager.isTransferRecovSolution());
    System.out.println("Average stresses: " + simulationManager.isTransferAverageStresses());
    System.out.println("Discontinuous stresses: " + simulationManager.isTransferDiscontinuousStresses());

    // -----------------------------------------------------------------------------

    // STABLE GLOBAL LOCAL ENRICHMENT:
    simulationManager.setStableGlobalLocalEnrichment(false);
    System.out.println("\nStable GL: " + simulationManager.isStableGlobalLocalEnrichment() + "\n");

    // -----------------------------------------------------------------------------

    // CRACK PROPAGATION

    System.out.println("\nCRACK INFORMATION:");

    simulationManager.setEvaluationModel("Local");

    String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
    simulationManager.setDiscontinuityType(discontinuityType);

    String label = "D1";
    simulationManager.setDiscontinuityLabel(label);

    IPoint3d firstPoint = new IPoint3d(0.0, 0.5, 0.0);
    simulationManager.setInitialFirstPoint(firstPoint);
    System.out.println("FirstPoint = " + firstPoint.getX() + ", " + firstPoint.getY());

    double firstTheta = 0.0;

    simulationManager.setInitialFirstTheta(firstTheta);
    System.out.println("FirstTheta = " + firstTheta);

    IPoint3d secondPoint = new IPoint3d(0.5, 0.5, 0.0);
    simulationManager.setInitialSecondPoint(secondPoint);
    System.out.println("SecondPoint = " + secondPoint.getX() + ", " + secondPoint.getY());

    double secondTheta = 0.0;
    simulationManager.setInitialSecondTheta(secondTheta);
    System.out.println("FirstTheta = " + secondTheta);

    int fracModes = 4;
    simulationManager.setFracModes(fracModes);

    double interactIntegRadiusMultiplier = 2.0;
    simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

    int singleOrDoubleCrackTip = 1;
    simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

    double crackIncrement = 0.556;
    simulationManager.setCrackIncrement(crackIncrement);

    int crackPropagationSteps = 1;
    simulationManager.setCrackPropagationSteps(crackPropagationSteps);

    // Integration by Bruna Caroline
    boolean subdivisionIntegration = false;
    simulationManager.setSubdivisionIntegration(subdivisionIntegration);

    // Geometrical Enrichment
    boolean geometricalEnrichment = false;
    simulationManager.setGeometricalEnrichment(geometricalEnrichment);

    // Enrichment radius
    double enrichmentRadius = 0.0;
    simulationManager.setEnrichmentRadius(enrichmentRadius);

    // Only OD enrichments
    boolean onlyOD = false;
    simulationManager.setOnlyODenrichments(onlyOD);

    // Lins 2019
    boolean lins2019 = true;
    simulationManager.setLins2019(lins2019);

    // GFEM Analysis
    boolean gfemAnalysis = false;
    simulationManager.setGfemAnalysis(gfemAnalysis);

    // Lins 2019 with minimal enrichments
    boolean linsMinimal = false;
    simulationManager.setLinsMinimal1Edge(linsMinimal);

    // -----------------------------------------------------------------------------

    // GENERAL INFORMATIONS:

    // SOLVER
    simulationManager.setLocalSolverType(201);
    simulationManager.setGlobalSolverType(201);

    // LOCAL MESH
    simulationManager.setDivisionsNumber(2);
    simulationManager.setMeshRefinementType("TransfiniteMapping");

    // TRUE FOR MIXED MODE
    simulationManager.setConvergencekII(true);

    // Label
    simulationManager.setLocalLabel("GfemModel");

    // AnalysisModel
    AnalysisModel am = this.global.getGlobalAnalysisModel();
    simulationManager.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new GFemParametric();
    simulationManager.setLocalProblemDriver(pd);

    // ConstitutiveModel
    ConstitutiveModel cm = new LinearElasticConstModel();
    simulationManager.setLocalConstitutiveModel(cm);

    // Material
    Material mat = global.getMaterialsList().get(0);
    simulationManager.setLocalMaterial(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("deg");
    deg.setLabel("deg");
    simulationManager.setLocalDegeneration(deg);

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

    simulationManager.setLocalEnrichmentsList(enrichList);

    // -----------------------------------------------------------------------------

    // Printing informations:
    if (simulationManager.isAdaptiveLEFMAnalysis()) {
      System.out.println("\n**** ADAPTIVE LEFM ****");
    }
    if (simulationManager.isAdaptiveLocalModel()) {
      System.out.println("\n**** AUTOMATED LEFM ****");
    }
    if (!simulationManager.isAdaptiveLEFMAnalysis() && !simulationManager.isAdaptiveLocalModel()) {
      System.out.println("\n**** PRESCRIBED LOCAL DOMAIN ****");
    }

    if (simulationManager.isA1Strategy()) {
      System.out.println("Local domain: A1 strategy");
    }

    if (simulationManager.isA2Strategy()) {
      System.out.println("Local domain: A2 strategy");
    }

    // simulationManager.execute();
  }

  public void prepareStandardTest() {

    // Fill global model
    this.fillGlobalModel();

    // SimulationManager
    simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(this.global);
    simulationManager.setTestsBC(false);

    // -----------------------------------------------------------------------------
    // ASYMPTOTIC PROBLEM

    simulationManager.setImposeAsymptoticSolution(true);
    simulationManager.setMode(3);

    if (simulationManager.isImposeAsymptoticSolution()) {
      System.out.println("\nAsymptotic problem, Mode: " + simulationManager.getMode());
    }

    // -----------------------------------------------------------------------------

    // OUTPUT FILE:
    simulationManager.setWriteOutputFile(false);
    simulationManager.setGlobalProblemOutputFiles(false);

    // -----------------------------------------------------------------------------

    // ADAPTIVE, AUTOMATED OR PRESCRIBED LOCAL DOMAIN:

    // Print the elements?
    simulationManager.setPrintEnrichmentZoneAndBoundary(false);

    simulationManager.setAdaptiveLEFMAnalysis(true);

    // Adaptive tests?
    simulationManager.setAdaptiveTest(true);

    simulationManager.setGlobalErrorPercentage(true);
    simulationManager.setSolveEnrichedGlobalProblem(true);
    this.simulationManager.setErrorParam(0.7);

    simulationManager.setA1Strategy(false);
    simulationManager.setA2Strategy(false);
    simulationManager.setAdaptiveCycles(false);

    // Crack enrichment in the local model:
    simulationManager.setIncludeEnrichmentRadius(false);
    simulationManager.setSmallGeometricalEnrichment(true);

    // ---------------simulationManager.ionManager.setAdaptiveLocalModel(false);

    // -----------------------------------------------------------------------------

    // BOUNDARY CONDITIONS

    // simulationManager.setKappaCalculation(true);

    simulationManager.setKappaCalculation(false);
    simulationManager.setKappaParameter(1e10);

    simulationManager.setTransferDiscontinuousStresses(false);
    simulationManager.setTransferAverageStresses(false);
    simulationManager.setTransferRecovSolution(true);
    simulationManager.setTransferExactStresses(false);

    // -----------------------------------------------------------------------------
    // Printing informations:
    System.out.println("\nKappa calculation: " + simulationManager.isKappaCalculation());
    if (!simulationManager.isKappaCalculation()) {
      System.out.println("Kappa =  " + simulationManager.getKappaParameter());
    }
    System.out.println("Recovered stresses: " + simulationManager.isTransferRecovSolution());
    System.out.println("Average stresses: " + simulationManager.isTransferAverageStresses());
    System.out.println("Discontinuous stresses: " + simulationManager.isTransferDiscontinuousStresses());

    // -----------------------------------------------------------------------------

    // STABLE GLOBAL LOCAL ENRICHMENT:
    simulationManager.setStableGlobalLocalEnrichment(false);
    System.out.println("\nStable GL: " + simulationManager.isStableGlobalLocalEnrichment() + "\n");

    // -----------------------------------------------------------------------------

    // CRACK PROPAGATION

    System.out.println("\nCRACK INFORMATION:");

    simulationManager.setEvaluationModel("Local");

    String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
    simulationManager.setDiscontinuityType(discontinuityType);

    String label = "D1";
    simulationManager.setDiscontinuityLabel(label);

    IPoint3d firstPoint = new IPoint3d(0.0, 0.5, 0.0);
    simulationManager.setInitialFirstPoint(firstPoint);
    System.out.println("FirstPoint = " + firstPoint.getX() + ", " + firstPoint.getY());

    double firstTheta = 0.0;

    simulationManager.setInitialFirstTheta(firstTheta);
    System.out.println("FirstTheta = " + firstTheta);

    IPoint3d secondPoint = new IPoint3d(0.5, 0.5, 0.0);
    simulationManager.setInitialSecondPoint(secondPoint);
    System.out.println("SecondPoint = " + secondPoint.getX() + ", " + secondPoint.getY());

    double secondTheta = 0.0;
    simulationManager.setInitialSecondTheta(secondTheta);
    System.out.println("FirstTheta = " + secondTheta);

    int fracModes = 4;
    simulationManager.setFracModes(fracModes);

    double interactIntegRadiusMultiplier = 2.0;
    simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

    int singleOrDoubleCrackTip = 1;
    simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

    double crackIncrement = 0.556;
    simulationManager.setCrackIncrement(crackIncrement);

    int crackPropagationSteps = 1;
    simulationManager.setCrackPropagationSteps(crackPropagationSteps);

    // Integration by Bruna Caroline
    boolean subdivisionIntegration = false;
    simulationManager.setSubdivisionIntegration(subdivisionIntegration);

    // Geometrical Enrichment
    boolean geometricalEnrichment = false;
    simulationManager.setGeometricalEnrichment(geometricalEnrichment);

    // Enrichment radius
    double enrichmentRadius = 0.0;
    simulationManager.setEnrichmentRadius(enrichmentRadius);

    // Only OD enrichments
    boolean onlyOD = false;
    simulationManager.setOnlyODenrichments(onlyOD);

    // Lins 2019
    boolean lins2019 = true;
    simulationManager.setLins2019(lins2019);

    // GFEM Analysis
    boolean gfemAnalysis = false;
    simulationManager.setGfemAnalysis(gfemAnalysis);

    // Lins 2019 with minimal enrichments
    boolean linsMinimal = false;
    simulationManager.setLinsMinimal1Edge(linsMinimal);

    // -----------------------------------------------------------------------------

    // GENERAL INFORMATIONS:

    // SOLVER
    simulationManager.setLocalSolverType(201);
    simulationManager.setGlobalSolverType(201);

    // LOCAL MESH
    simulationManager.setDivisionsNumber(2);
    simulationManager.setMeshRefinementType("TransfiniteMapping");

    // TRUE FOR MIXED MODE
    simulationManager.setConvergencekII(true);

    // Label
    simulationManager.setLocalLabel("GfemModel");

    // AnalysisModel
    AnalysisModel am = this.global.getGlobalAnalysisModel();
    simulationManager.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new GFemParametric();
    simulationManager.setLocalProblemDriver(pd);

    // ConstitutiveModel
    ConstitutiveModel cm = new LinearElasticConstModel();
    simulationManager.setLocalConstitutiveModel(cm);

    // Material
    Material mat = global.getMaterialsList().get(0);
    simulationManager.setLocalMaterial(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("deg");
    deg.setLabel("deg");
    simulationManager.setLocalDegeneration(deg);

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

    simulationManager.setLocalEnrichmentsList(enrichList);

    // -----------------------------------------------------------------------------

    // Printing informations:
    if (simulationManager.isAdaptiveLEFMAnalysis()) {
      System.out.println("\n**** ADAPTIVE LEFM ****");
    }
    if (simulationManager.isAdaptiveLocalModel()) {
      System.out.println("\n**** AUTOMATED LEFM ****");
    }
    if (!simulationManager.isAdaptiveLEFMAnalysis() && !simulationManager.isAdaptiveLocalModel()) {
      System.out.println("\n**** PRESCRIBED LOCAL DOMAIN ****");
    }

    if (simulationManager.isA1Strategy()) {
      System.out.println("Local domain: A1 strategy");
    }

    if (simulationManager.isA2Strategy()) {
      System.out.println("Local domain: A2 strategy");
    }

    // simulationManager.execute();

  }

  /**
   * testGlobalLocalLinearWithHeterogeneity.
   * 
   * @throws Exception
   */
  public void testGlobalLocal() throws Exception {
    System.out.println("\n### testGlobalLocal");
    simulationManager.execute();
  }

  public int getNumberOfGlobalModelFiles() {

    // Getting input file
    File dir = new File(ROOT_PATH + SUB_PATH);
    File[] files = null;

    if (dir.isDirectory()) {
      files = getInputFiles(dir);

    }

    return files.length;
  }

  /**
   * fillGlobalModel.
   */
  public void fillGlobalModel() {

    System.out.println("\nSTART!");
    long startTime = System.currentTimeMillis();

    // Getting input file
    File dir = new File(ROOT_PATH + SUB_PATH);

    if (dir.isDirectory()) {
      File[] files = getInputFiles(dir);

      for (int i = 0; i < files.length; i++) {
        File file = files[i];

        if (file.isFile()) {
          System.out.println("\n--------------------------------------------------");
          System.out.println("\nStart MODEL No_" + (i + 1) + ": " + file.getName());
          long startTimeRun = System.currentTimeMillis();

          // Setting file to persistence
          p.setPath(dir.getAbsolutePath());
          p.setSubPath(file.getName().replace(".xml", ""));
          p.setFileName(file.getName().replace(".xml", ""));

          // Filling Insane from file
          System.out.println("\nFilling INSANE from file...");
          try {
            p.fillInsaneFromFile(file.getPath());
          } catch (Exception e) {
            e.printStackTrace();
          }
          this.global = p.getModel();
        }
      }
    }

  } // end fillGlobalModel

  /**
   * fillGlobalModel.
   */
  public void fillGlobalModel(int fileNumber) {

    System.out.println("\nSTART!");
    long startTime = System.currentTimeMillis();

    // Getting input file
    File dir = new File(ROOT_PATH + SUB_PATH);

    if (dir.isDirectory()) {
      File[] files = getInputFiles(dir);

      File file = files[fileNumber];

      if (file.isFile()) {
        System.out.println("\n--------------------------------------------------");
        System.out.println("\nStart MODEL No_" + (fileNumber + 1) + ": " + file.getName());
        long startTimeRun = System.currentTimeMillis();

        // Setting file to persistence
        p.setPath(dir.getAbsolutePath());
        p.setSubPath(file.getName().replace(".xml", ""));
        p.setFileName(file.getName().replace(".xml", ""));

        // Filling Insane from file
        System.out.println("\nFilling INSANE from file...");
        try {
          p.fillInsaneFromFile(file.getPath());
        } catch (Exception e) {
          e.printStackTrace();
        }
        this.global = p.getModel();
      }
    }

  }

  /**
   * Gets all the .xml files inside a given directory.
   * 
   * @param dir A directory.
   * @return An array of .xml files inside dir.
   */
  public File[] getInputFiles(File dir) {
    return dir.listFiles(new FilenameFilter() {
      @Override
      public boolean accept(File dir, String name) {
        return name.toLowerCase().endsWith(".xml");
      }
    });
  }

}
