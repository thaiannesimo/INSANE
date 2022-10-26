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
import java.io.FileNotFoundException;
import java.io.FilenameFilter;
import java.io.PrintStream;
import java.util.ArrayList;

import org.apache.log4j.net.SMTPAppender;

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

    for (Integer i = 0; i < numberOfGlobalModels; i++) {

      // Fill global model
      smTest.fillGlobalModel(i);

      // SimulationManager
      smTest.simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
      smTest.simulationManager.getGlobalLocalDataManager().setGlobalModel(smTest.global);

      // Creating a File object that
      // represents the disk file
      String a = "LatexLocalModelo_" + i.toString();

      String b = "LatexGlobalModelo_" + i.toString();

      String rootLocal = "C:\\Users\\gabri\\OneDrive\\Documentos\\ArquivoDeEntrada\\" + a + ".txt";
      String rootGlobal = "C:\\Users\\gabri\\OneDrive\\Documentos\\ArquivoDeEntrada\\" + b + ".txt";
      PrintStream o = null;
      try {
        o = new PrintStream(new File(rootLocal));

      } catch (FileNotFoundException e1) {
        // TODO Auto-generated catch block
        e1.printStackTrace();
      }

      // Creating a File object that
      // represents the disk file
      PrintStream o2 = null;
      try {
        o2 = new PrintStream(new File(rootGlobal));

      } catch (FileNotFoundException e1) {
        // TODO Auto-generated catch block
        e1.printStackTrace();
      }

      smTest.simulationManager.setLatexLocal(o);
      smTest.simulationManager.setLatexGlobal(o2);

      // -----------------------------------------------------------------------------

      smTest.simulationManager.setGoalOrientedGlobal(true);

      smTest.simulationManager.setStableGlobalLocalEnrichment(true);

      // // smTest.simulationManager.setcNCalculation(true);
      //
//      smTest.simulationManager.setWriteOutputFile(true);
//      smTest.simulationManager.setLatexFigures(true);

       smTest.simulationManager.setTopogicalLocalDomain(true);
//       smTest.simulationManager.setGeometericalLocalDomain(true);

       smTest.simulationManager.setA2Strategy(true);
      // smTest.simulationManager.setA2Gupta(true);
//
//      smTest.simulationManager.setAdaptiveLocalDomain(true);
      // smTest.simulationManager.setAdaptiveDomainGoalOriented(true);
//      smTest.simulationManager.setErrorParam(0.5);

      // MODEL PROBLEM:

//       smTest.simulationManager.setLins2019(true);
      // smTest.simulationManager.setCisalhamento(true);
      smTest.simulationManager.setTracao(true);
//      smTest.simulationManager.setInclinada(true);

      smTest.simulationManager.setCrackPropagationSteps(10);
      smTest.simulationManager.setCorrectedPropAngle(false);

      // Only OD enrichments
//       smTest.simulationManager.setOnlyODenrichments(true);
      // double enrichmentRadius = 0.9;
//       smTest.simulationManager.setEnrichmentRadius(enrichmentRadius);

//       smTest.simulationManager.setGeometricalEnrichment(true);

      // GOAL ORIENTED:
      //
//      smTest.simulationManager.setLocalProblemAdaptivity(true);
      // smTest.simulationManager.setGlobalProblemAdaptivity(true);
      // smTest.simulationManager.setGlobalGoAdaptivity(true);
      //
//       smTest.simulationManager.setLinsMinimal1Edge(true);
      smTest.simulationManager.setOnlyCrackAdaptivity(true);
      smTest.simulationManager.setSingleSolve(true);
      smTest.simulationManager.setEnrichmentController(0.4);
      smTest.simulationManager.setIterMax(2);
      smTest.simulationManager.setOneLayerEnrichment(true);

      // LINS 2019:
      if (smTest.simulationManager.isLins2019()) {
        smTest.simulationManager.setImposeAsymptoticSolution(true);
        smTest.simulationManager.setMode(3);

      }

      // // CISALHAMENTO:
      if (smTest.simulationManager.isCisalhamento()) {
        smTest.simulationManager.setMode(3);

      }
      //
      // // // TRAÇÃO:
      if (smTest.simulationManager.isTracao()) {
        smTest.simulationManager.setMode(3);
      }
      
      if (smTest.simulationManager.isInclinada()) {
        smTest.simulationManager.setMode(3);
      }

      // -----------------------------------------------------------------------------

      // ADAPTIVE, AUTOMATED OR PRESCRIBED LOCAL DOMAIN:

      smTest.simulationManager.setAdaptiveLEFMAnalysis(true);

      // -----------------------------------------------------------------------------

      // The STOPPING CRITERION for the global-local cycles:

      smTest.simulationManager.setGlobalLocalCycles(3);

      // -----------------------------------------------------------------------------

      // BOUNDARY CONDITIONS:

      System.out.println("CAUCHY");
      smTest.simulationManager.setKappaCalculation(true);
      smTest.simulationManager.setTransferRecovSolution(true);

      // smTest.simulationManager.setKappaCalculation(false);
      // smTest.simulationManager.setKappaParameter(1.0e10);
      // smTest.simulationManager.setTransferDiscontinuousStresses(true);

      // -----------------------------------------------------------------------------

      if (smTest.simulationManager.isCisalhamento() || smTest.simulationManager.isTracao() || smTest.simulationManager.isInclinada()) {
        smTest.simulationManager.setDivisionsNumber(3);
      } else {
        smTest.simulationManager.setDivisionsNumber(2);
      }

      // CRACK PROPAGATION

      double interactIntegRadiusMultiplier = 2.0;

      smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone");

      if (smTest.simulationManager.isCisalhamento() || smTest.simulationManager.isTracao() || smTest.simulationManager.isInclinada()) {

        if (smTest.global.getElementsList().size() == 55) {
          interactIntegRadiusMultiplier = 1.5;
          smTest.simulationManager.setErrorParam(0.8);

        } else if (smTest.global.getElementsList().size() == 495) {
          interactIntegRadiusMultiplier = 4.5;
          if (smTest.simulationManager.isGeometericalLocalDomain()) {
            smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_3Layers");
          }

        } else if (smTest.global.getElementsList().size() == 275) {
          interactIntegRadiusMultiplier = 3.0;
          if (smTest.simulationManager.isGeometericalLocalDomain()) {
            smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_2Layers");
          }
        } else if (smTest.global.getElementsList().size() == 1175) {
          interactIntegRadiusMultiplier = 8.0;
        }
      }

      else {

        // 10X10
        if (smTest.global.getElementsList().size() == 100) {
          interactIntegRadiusMultiplier = 3.0;
          smTest.simulationManager.setErrorParam(0.8);
        }
        // 20X20
        else if (smTest.global.getElementsList().size() == 400) {
          interactIntegRadiusMultiplier = 6.0;

          if (smTest.simulationManager.isGeometericalLocalDomain()) {
            smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_2Layers");
          } else {

            if (!smTest.simulationManager.getLinsMinimal1Edge()) {
              smTest.simulationManager.setRadiusMesh20(true);
            }

          }

        }

        // 40X40
        else if (smTest.global.getElementsList().size() == 1600) {
          interactIntegRadiusMultiplier = 12.0;
          if (smTest.simulationManager.isGeometericalLocalDomain()) {
            smTest.simulationManager.setLocalDomainStrategy("EnrichmentZone_6Layers");
          } else {

            if (!smTest.simulationManager.getLinsMinimal1Edge()) {
              smTest.simulationManager.setRadiusMesh40(true);
            }

          }

        }
      }
      System.out.println("\n Radius mult = " + interactIntegRadiusMultiplier);
      smTest.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

      smTest.simulationManager.setEvaluationModel("Local");

      String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
      smTest.simulationManager.setDiscontinuityType(discontinuityType);

      String label = "D1";
      smTest.simulationManager.setDiscontinuityLabel(label);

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

      // Integration by Bruna Caroline
      boolean subdivisionIntegration = true;
      smTest.simulationManager.setSubdivisionIntegration(subdivisionIntegration);

      // GFEM Analysis
      boolean gfemAnalysis = false;
      smTest.simulationManager.setGfemAnalysis(gfemAnalysis);

      // ------------------------------------------- MUDAR AQUI:

      if (smTest.simulationManager.isCisalhamento()) {

        // CISALHAMENTO:

        IPoint3d firstPoint = new IPoint3d(0.0, 8.0, 0.0);
        smTest.simulationManager.setInitialFirstPoint(firstPoint);

        double firstTheta = 0.0;

        smTest.simulationManager.setInitialFirstTheta(firstTheta);

        IPoint3d secondPoint = new IPoint3d(3.5, 8.0, 0.0);
        smTest.simulationManager.setInitialSecondPoint(secondPoint);

        double secondTheta = 0.0;
        smTest.simulationManager.setInitialSecondTheta(secondTheta);

        // Only OD enrichments
        smTest.simulationManager.setOnlyODenrichments(true);
        //
        // // Enrichment radius
        double enrichmentRadius = 1.75;
        smTest.simulationManager.setEnrichmentRadius(enrichmentRadius);

        smTest.simulationManager.setGeometricalEnrichment(true);

        smTest.simulationManager.setCrackIncrement(0.21);

      } else if (smTest.simulationManager.isLins2019()) {

        IPoint3d firstPoint = new IPoint3d(0.0, 0.5, 0.0);
        smTest.simulationManager.setInitialFirstPoint(firstPoint);

        double firstTheta = 0.0;

        smTest.simulationManager.setInitialFirstTheta(firstTheta);

        IPoint3d secondPoint = new IPoint3d(0.5, 0.5, 0.0);
        smTest.simulationManager.setInitialSecondPoint(secondPoint);

        double secondTheta = 0.0;
        smTest.simulationManager.setInitialSecondTheta(secondTheta);

      }

      // TRAÇÃO:
      else if (smTest.simulationManager.isTracao()) {
        IPoint3d firstPoint = new IPoint3d(0.0, 8.0, 0.0);
        smTest.simulationManager.setInitialFirstPoint(firstPoint);

        double firstTheta = 0.0;

        smTest.simulationManager.setInitialFirstTheta(firstTheta);

        IPoint3d secondPoint = new IPoint3d(1.38, 8.0, 0.0);
        smTest.simulationManager.setInitialSecondPoint(secondPoint);

        double secondTheta = 0.0;
        smTest.simulationManager.setInitialSecondTheta(secondTheta);

        smTest.simulationManager.setCrackIncrement(0.21);

      }
      
      // INCLINADA:
      else if (smTest.simulationManager.isInclinada()) {
        IPoint3d firstPoint = new IPoint3d(0.0, 8.0, 0.0);
        smTest.simulationManager.setInitialFirstPoint(firstPoint);

        double firstTheta = 2.094;

        smTest.simulationManager.setInitialFirstTheta(firstTheta);

        IPoint3d secondPoint = new IPoint3d(1.1951, 7.31, 0.0);
        smTest.simulationManager.setInitialSecondPoint(secondPoint);

        double secondTheta = 5.759;
        smTest.simulationManager.setInitialSecondTheta(secondTheta);

        smTest.simulationManager.setCrackIncrement(0.3);

      }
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
      ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
      smTest.simulationManager.setLocalEnrichmentsList(enrichList);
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

      // ArrayList<EnrichmentType> enrichList = new
      // ArrayList<EnrichmentType>();
      // EnrichmentType poly2 = new PolynomialEnrichment();
      // poly2.setLabel("Poly2");
      //
      // ArrayList<Integer> enrichmentParametersX_2 = new
      // ArrayList<Integer>();
      // ArrayList<Integer> enrichmentParametersY_2 = new
      // ArrayList<Integer>();
      // ArrayList<Integer> enrichmentParametersZ_2 = new
      // ArrayList<Integer>();
      //
      // enrichmentParametersX_2.add(1);
      // enrichmentParametersX_2.add(0);
      // enrichmentParametersX_2.add(2);
      // enrichmentParametersX_2.add(2);
      // enrichmentParametersX_2.add(0);
      //
      // enrichmentParametersY_2.add(0);
      // enrichmentParametersY_2.add(1);
      // enrichmentParametersY_2.add(2);
      // enrichmentParametersY_2.add(0);
      // enrichmentParametersY_2.add(2);
      //
      // enrichmentParametersZ_2.add(0);
      // enrichmentParametersZ_2.add(0);
      // enrichmentParametersZ_2.add(0);
      // enrichmentParametersZ_2.add(0);
      // enrichmentParametersZ_2.add(0);
      // poly2.setEnrichmentParameters(enrichmentParametersX_2,
      // enrichmentParametersY_2, enrichmentParametersZ_2);
      // enrichList.add(poly2);
      // smTest.simulationManager.setLocalEnrichmentsList(enrichList);

      // ArrayList<EnrichmentType> enrichList = new
      // ArrayList<EnrichmentType>();
      // EnrichmentType poly3 = new PolynomialEnrichment();
      // poly3.setLabel("Poly3");
      // ArrayList<Integer> enrichmentParametersX_3 = new
      // ArrayList<Integer>();
      // ArrayList<Integer> enrichmentParametersY_3 = new
      // ArrayList<Integer>();
      // ArrayList<Integer> enrichmentParametersZ_3 = new
      // ArrayList<Integer>();
      //
      // enrichmentParametersX_3.add(1);
      // enrichmentParametersX_3.add(0);
      // enrichmentParametersX_3.add(2);
      // enrichmentParametersX_3.add(0);
      // enrichmentParametersX_3.add(3);
      // enrichmentParametersX_3.add(0);
      // enrichmentParametersX_3.add(2);
      // enrichmentParametersX_3.add(3);
      // enrichmentParametersX_3.add(1);
      // enrichmentParametersX_3.add(3);
      //
      // enrichmentParametersY_3.add(0);
      // enrichmentParametersY_3.add(1);
      // enrichmentParametersY_3.add(0);
      // enrichmentParametersY_3.add(2);
      // enrichmentParametersY_3.add(0);
      // enrichmentParametersY_3.add(3);
      // enrichmentParametersY_3.add(2);
      // enrichmentParametersY_3.add(3);
      // enrichmentParametersY_3.add(3);
      // enrichmentParametersY_3.add(1);
      //
      // enrichmentParametersZ_3.add(0);
      // enrichmentParametersZ_3.add(0);
      // enrichmentParametersZ_3.add(0);
      // enrichmentParametersZ_3.add(0);
      // enrichmentParametersZ_3.add(0);
      // enrichmentParametersZ_3.add(0);
      // enrichmentParametersZ_3.add(0);
      // enrichmentParametersZ_3.add(0);
      // enrichmentParametersZ_3.add(0);
      // enrichmentParametersZ_3.add(0);
      // poly3.setEnrichmentParameters(enrichmentParametersX_3,
      // enrichmentParametersY_3, enrichmentParametersZ_3);
      // enrichList.add(poly3);
      // smTest.simulationManager.setLocalEnrichmentsList(enrichList);
      // -----------------------------------------------------------------------------

      smTest.simulationManager.addObserver(p);

      // // Configuring persistence
      p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
      p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

      // Running tests
      smTest.testGlobalLocal();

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
