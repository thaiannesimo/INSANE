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
  Model dualGlobal;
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

    int numberOfGlobalModels = smTest.getNumberOfGlobalModelFiles();

    for (int i = 0; i < numberOfGlobalModels; i++) {

      for (int b = 0; b < 1; b++) {

        // for (int d = 0; d < 2; d++) {

        // Fill global model
        smTest.fillGlobalModel(i);
        smTest.fillDualGlobalModel(i);

        // SimulationManager
        smTest.simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
        smTest.simulationManager.getGlobalLocalDataManager().setGlobalModel(smTest.global);
        smTest.simulationManager.getGlobalLocalDataManager().setDualGlobalModel(smTest.dualGlobal);

        // -----------------------------------------------------------------------------
        // ASYMPTOTIC PROBLEM

        smTest.simulationManager.setImposeAsymptoticSolution(true);
        smTest.simulationManager.setMode(1);
        // smTest.simulationManager.setMode(3);

//         smTest.simulationManager.setStableGlobalLocalEnrichment(true);
        // -----------------------------------------------------------------------------
         smTest.simulationManager.setWriteOutputFile(true); //
        // -----------------------------------------------------------------------------

        // smTest.simulationManager.setCisalhamento(true);
        // GOAL ORIENTED:

        smTest.simulationManager.setGoalOrientedGlobal(true);

        smTest.simulationManager.setkIErrorEstimation(true);

        // if (b == 0) {
        // System.out.println("ZZ-BD");
        // } else {
        // System.out.println("SPR");
//         smTest.simulationManager.setSprEstimator(true);
        // }

        // -----------------------------------------------------------------------------

        // ADAPTIVE, AUTOMATED OR PRESCRIBED LOCAL DOMAIN:

        smTest.simulationManager.setAdaptiveLEFMAnalysis(true);

        // LOCAL DOMAIN:
//        smTest.simulationManager.setAdaptiveLocalDomain(true);
//        smTest.simulationManager.setErrorParam(0.2);

         smTest.simulationManager.setA2Strategy(true);
        
        // smTest.simulationManager.setA2Gupta(true);

        // -----------------------------------------------------------------------------

        // The STOPPING CRITERION for the global-local cycles:

        smTest.simulationManager.setNumberOfCycles(3);
        // smTest.simulationManager.setOneCycle(true);

        smTest.simulationManager.setSifsGlobalProblem(true);

        // -----------------------------------------------------------------------------

        // BOUNDARY CONDITIONS:
        //

        System.out.println("CAUCHY");
        smTest.simulationManager.setKappaCalculation(true);

        // smTest.simulationManager.setTransferDiscontinuousStresses(true);
        // smTest.simulationManager.setTransferExactStresses(true);
        smTest.simulationManager.setTransferRecovSolution(true);

        // -----------------------------------------------------------------------------

        smTest.simulationManager.setDivisionsNumber(2);
        // -----------------------------------------------------------------------------
        // if (b == 0) {
//        System.out.println("1 ARESTA");
//
//        smTest.simulationManager.setLinsMinimal1Edge(true);
//        ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
//        smTest.simulationManager.setLocalEnrichmentsList(enrichList);

        // } else if (b == 2) {
        //
        // System.out.println("1 ARESTA + POLY ADAP SEM CRACK");
        // // 1 aresta + poly adap:
        // smTest.simulationManager.setLinsMinimal1Edge(true);
        //
        //
        // smTest.simulationManager.setLocalProblemAdaptivity(true);
        // smTest.simulationManager.setCoupledAdaptivity(true);
        // // smTest.simulationManager.setCrackFunctionsAdaptivity(true);
        // smTest.simulationManager.setSingleSolve(true);
        // // // smTest.simulationManager.setLatexFigures(true);
        // smTest.simulationManager.setEnrichmentController(0.8);
        // smTest.simulationManager.setIterMax(1);
        // // smTest.simulationManager.setGlobalErrorTolerance(0.001);
        // smTest.simulationManager.setMaxPolyOrder(3);
        // smTest.simulationManager.setOneLayerEnrichment(true);
        // // // smTest.simulationManager.setMaxOrder(true);
        // smTest.simulationManager.setMinOrder(true);
        // // // smTest.simulationManager.setInteractionElementsTest(true);
        // smTest.simulationManager.setCompleteShapeFunctions(true);
        // // // smTest.simulationManager.setCompletePolynomials(true);
        //
        // ArrayList<EnrichmentType> enrichList = new
        // ArrayList<EnrichmentType>();
        // smTest.simulationManager.setLocalEnrichmentsList(enrichList);
        //
        // }

        // else if (b == 3) {
        //
        // System.out.println("1 ARESTA + ADAP CRACK");
        // // 1 aresta + poly adap:
        // smTest.simulationManager.setLinsMinimal1Edge(true);
        //
        //
        // smTest.simulationManager.setLocalProblemAdaptivity(true);
        // smTest.simulationManager.setCoupledAdaptivity(true);
        // smTest.simulationManager.setCrackFunctionsAdaptivity(true);
        // smTest.simulationManager.setSingleSolve(true);
        // // // smTest.simulationManager.setLatexFigures(true);
        // smTest.simulationManager.setEnrichmentController(0.8);
        // smTest.simulationManager.setIterMax(1);
        // // smTest.simulationManager.setGlobalErrorTolerance(0.001);
        // smTest.simulationManager.setMaxPolyOrder(3);
        // smTest.simulationManager.setOneLayerEnrichment(true);
        // // // smTest.simulationManager.setMaxOrder(true);
        // smTest.simulationManager.setMinOrder(true);
        // // // smTest.simulationManager.setInteractionElementsTest(true);
        // smTest.simulationManager.setCompleteShapeFunctions(true);
        // // // smTest.simulationManager.setCompletePolynomials(true);
        //
        // ArrayList<EnrichmentType> enrichList = new
        // ArrayList<EnrichmentType>();
        // smTest.simulationManager.setLocalEnrichmentsList(enrichList);
        //
        // }
        // else if (b == 1) {
        //
         System.out.println("RAIO");
        
         smTest.simulationManager.setSmallGeometricalEnrichment(true);
         ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
         smTest.simulationManager.setLocalEnrichmentsList(enrichList);
        //
        // }

        // CRACK PROPAGATION

        // Lins 2019
        smTest.simulationManager.setLins2019(true);

        // Lins 2019 with minimal enrichments

        // if (d == 0) {
        // System.out.println("1 ARESTA");

        // } else {
        // System.out.println("RAIO");
        // Crack enrichment in the local model:

        // }

        double interactIntegRadiusMultiplier = 2.0;
        if (smTest.global.getElementsList().size() == 100) {
          interactIntegRadiusMultiplier = 3.0;
          smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone");

        } else if (smTest.global.getElementsList().size() == 400) {
          interactIntegRadiusMultiplier = 6.0;
          smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_2Layers");

        } else if (smTest.global.getElementsList().size() == 1600) {
          interactIntegRadiusMultiplier = 12.0;
          smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_6Layers");
        }
        System.out.println("\n Radius mult = " + interactIntegRadiusMultiplier);
        smTest.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

        smTest.simulationManager.setEvaluationModel("Local");

        String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
        smTest.simulationManager.setDiscontinuityType(discontinuityType);

        String label = "D1";
        smTest.simulationManager.setDiscontinuityLabel(label);

        IPoint3d firstPoint = new IPoint3d(0.0, 0.5, 0.0);
        smTest.simulationManager.setInitialFirstPoint(firstPoint);

        double firstTheta = 0.0;

        smTest.simulationManager.setInitialFirstTheta(firstTheta);

        IPoint3d secondPoint = new IPoint3d(0.5, 0.5, 0.0);
        smTest.simulationManager.setInitialSecondPoint(secondPoint);

        double secondTheta = 0.0;
        smTest.simulationManager.setInitialSecondTheta(secondTheta);

        int fracModes = 3;

        if (smTest.simulationManager.isLins2019()) {
          if (smTest.simulationManager.getMode() == 1) {
            fracModes = 1;
          } else if (smTest.simulationManager.getMode() == 2) {
            fracModes = 2;
          }
        }
        smTest.simulationManager.setFracModes(fracModes);

        int singleOrDoubleCrackTip = 1;
        smTest.simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

        double crackIncrement = 0.0701;
        smTest.simulationManager.setCrackIncrement(crackIncrement);

        int crackPropagationSteps = 1;
        smTest.simulationManager.setCrackPropagationSteps(crackPropagationSteps);

        // Integration by Bruna Caroline
        boolean subdivisionIntegration = true;
        smTest.simulationManager.setSubdivisionIntegration(subdivisionIntegration);

        // GFEM Analysis
        boolean gfemAnalysis = false;
        smTest.simulationManager.setGfemAnalysis(gfemAnalysis);

        // ------------------------------------------- MUDAR AQUI:

        // Only OD enrichments
        // smTest.simulationManager.setOnlyODenrichments(true);
        //
        // // Enrichment radius
        // double enrichmentRadius = 0.8;
        // smTest.simulationManager.setEnrichmentRadius(enrichmentRadius);
        //
        // // Geometrical Enrichment
        // smTest.simulationManager.setGeometricalEnrichment(true);

        // -----------------------------------------------------------------------------

        // GENERAL INFORMATIONS:

        // SOLVER
        smTest.simulationManager.setLocalSolverType(201);
        smTest.simulationManager.setGlobalSolverType(201);

        // LOCAL MESH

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
        // ArrayList<EnrichmentType> enrichList = new
        // ArrayList<EnrichmentType>();

        // EnrichmentType enrich = new PolynomialEnrichment();
        // enrich.setLabel("Poly1");
        // ArrayList<Integer> enrichmentParametersX = new
        // ArrayList<Integer>();
        // ArrayList<Integer> enrichmentParametersY = new
        // ArrayList<Integer>();
        // ArrayList<Integer> enrichmentParametersZ = new
        // ArrayList<Integer>();
        // // P1:
        // enrichmentParametersX.add(1);
        // enrichmentParametersX.add(0);
        // enrichmentParametersX.add(1);
        // enrichmentParametersY.add(0);
        // enrichmentParametersY.add(1);
        // enrichmentParametersY.add(1);
        // enrichmentParametersZ.add(0);
        // enrichmentParametersZ.add(0);
        // enrichmentParametersZ.add(0);
        // enrich.setEnrichmentParameterX(enrichmentParametersX);
        // enrich.setEnrichmentParameterY(enrichmentParametersY);
        // enrich.setEnrichmentParameterZ(enrichmentParametersZ);
        // enrichList.add(enrich);

        // smTest.simulationManager.setLocalEnrichmentsList(enrichList);

        // LOCAL PROBLEM ADAPTIVITY:

        // smTest.simulationManager.setLocalProblemAdaptivity(true);
        // smTest.simulationManager.setCoupledAdaptivity(true);
        // smTest.simulationManager.setCrackFunctionsAdaptivity(true);
        // smTest.simulationManager.setSingleSolve(true);
        //// // smTest.simulationManager.setLatexFigures(true);
        // smTest.simulationManager.setEnrichmentController(0.8);
        // smTest.simulationManager.setIterMax(1);
        //// smTest.simulationManager.setGlobalErrorTolerance(0.001);
        // smTest.simulationManager.setMaxPolyOrder(3);
        // smTest.simulationManager.setOneLayerEnrichment(true);
        //// // smTest.simulationManager.setMaxOrder(true);
        // smTest.simulationManager.setMinOrder(true);
        //// // smTest.simulationManager.setInteractionElementsTest(true);
        // smTest.simulationManager.setCompleteShapeFunctions(true);
        //// // smTest.simulationManager.setCompletePolynomials(true);

        // -----------------------------------------------------------------------------

        smTest.simulationManager.addObserver(p);

        // // Configuring persistence
        p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
        p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

        // Running tests
        smTest.testGlobalLocal();

        // smTest.simulationManager.execute();

        // }

      }
    }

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
   * fillGlobalModel.
   */
  public void fillDualGlobalModel(int fileNumber) {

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
        this.dualGlobal = p.getModel();
      }
    }

  }

  public void fillDualGlobalModel() {

    // Getting input file
    File dir = new File(ROOT_PATH + SUB_PATH);

    if (dir.isDirectory()) {
      File[] files = getInputFiles(dir);

      for (int i = 0; i < files.length; i++) {
        File file = files[i];

        if (file.isFile()) {

          // Setting file to persistence
          p.setPath(dir.getAbsolutePath());
          p.setSubPath(file.getName().replace(".xml", ""));
          p.setFileName(file.getName().replace(".xml", ""));

          // Filling Insane from file
          try {
            p.fillInsaneFromFile(file.getPath());
          } catch (Exception e) {
            e.printStackTrace();
          }
          this.dualGlobal = p.getModel();
        }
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
