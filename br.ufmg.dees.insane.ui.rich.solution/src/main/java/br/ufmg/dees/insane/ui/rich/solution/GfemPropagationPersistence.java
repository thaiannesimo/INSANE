package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FilenameFilter;
import java.io.PrintStream;
import java.util.ArrayList;

public class GfemPropagationPersistence {
  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GfemCrackPropagation";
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
  boolean mesh10 = false;
  boolean mesh20 = false;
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

    // IPoint3d firstPoint = new IPoint3d(0.0, 3.5, 0.0);
    // this.simulationManager.setInitialFirstPoint(firstPoint);
    //
    // double firstTheta = 2.356194;
    //
    // this.simulationManager.setInitialFirstTheta(firstTheta);
    //
    // IPoint3d secondPoint = new IPoint3d(0.3535, 3.1465, 0.0);
    // this.simulationManager.setInitialSecondPoint(secondPoint);
    //
    // double secondTheta = 5.497787;
    // this.simulationManager.setInitialSecondTheta(secondTheta);

    GfemPropagationPersistence smTest = new GfemPropagationPersistence();

    int numberOfGlobalModels = smTest.getNumberOfGlobalModelFiles();

    for (Integer i = 0; i < numberOfGlobalModels; i++) {

      for (int b = 0; b < 1; b++) {
        // Fill global model
        smTest.fillGlobalModel(i);

        // SimulationManager
        smTest.simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
        smTest.simulationManager.getGlobalLocalDataManager().setGlobalModel(smTest.global);
        smTest.simulationManager.setGlobalSolverType(201);
        
        String aux = "LatexGfem" + i.toString();


        String rootLocal = "C:\\Users\\gabri\\OneDrive\\Documentos\\ArquivoDeEntrada\\" + aux + ".txt";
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
          o2 = new PrintStream(new File(rootLocal));

        } catch (FileNotFoundException e1) {
          // TODO Auto-generated catch block
          e1.printStackTrace();
        }

        smTest.simulationManager.setLatexGlobal(o2);

        // smTest.simulationManager.setGeometricalEnrichment(true);
        // smTest.simulationManager.setOnlyODenrichments(true);

        smTest.simulationManager.setWriteOutputFile(true);
        // IPoint3d firstPoint = new IPoint3d(0.0, 8.0, 0.0);
        // smTest.simulationManager.setInitialFirstPoint(firstPoint);
        //
        // double firstTheta =2.094;
        //
        // smTest.simulationManager.setInitialFirstTheta(firstTheta);
        //
        // IPoint3d secondPoint = new IPoint3d(1.1951, 7.31, 0.0);
        // smTest.simulationManager.setInitialSecondPoint(secondPoint);
        //
        // double secondTheta = 5.759;
        // smTest.simulationManager.setInitialSecondTheta(secondTheta);
        IPoint3d firstPoint = new IPoint3d(0.0, 0.5, 0.0);
        smTest.simulationManager.setInitialFirstPoint(firstPoint);

        double firstTheta = 0.0;

        smTest.simulationManager.setInitialFirstTheta(firstTheta);

        IPoint3d secondPoint = new IPoint3d(0.5, 0.5, 0.0);
        smTest.simulationManager.setInitialSecondPoint(secondPoint);

        double secondTheta = 0.0;
        smTest.simulationManager.setInitialSecondTheta(secondTheta);

        // smTest.simulationManager.setCrackIncrement(0.3);
        smTest.simulationManager.setFracModes(3);

        int singleOrDoubleCrackTip = 1;
        smTest.simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

        // Integration by Bruna Caroline
        boolean subdivisionIntegration = true;
        smTest.simulationManager.setSubdivisionIntegration(subdivisionIntegration);

        // GFEM Analysis
        boolean gfemAnalysis = false;
        smTest.simulationManager.setGfemAnalysis(gfemAnalysis);

        double interactIntegRadiusMultiplier = 2.0;

        // 10X10
//        if (smTest.global.getElementsList().size() == 100) {
//          interactIntegRadiusMultiplier = 3.0;
//        }
//        // 20X20
//        else if (smTest.global.getElementsList().size() == 400) {
//          interactIntegRadiusMultiplier = 6.0;
//        }
//
//        // 40X40
//        else if (smTest.global.getElementsList().size() == 1600) {
//          interactIntegRadiusMultiplier = 12.0;
//
//        }
//        
//     // 80X80
//        else if (smTest.global.getElementsList().size() == 6400) {
//          interactIntegRadiusMultiplier = 24.0;
//
//        }

        smTest.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);
        System.out.println("\n Radius mult = " + interactIntegRadiusMultiplier);

        smTest.simulationManager.setEvaluationModel("Local");

        String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
        smTest.simulationManager.setDiscontinuityType(discontinuityType);

        String label = "D1";
        smTest.simulationManager.setDiscontinuityLabel(label);

        smTest.simulationManager.setCrackPropagationSteps(1);
        smTest.simulationManager.setCorrectedPropAngle(false);

        // PROBLEMA ASSINT�TICO:
        smTest.simulationManager.setLins2019(true);
        smTest.simulationManager.setImposeAsymptoticSolution(true);
        smTest.simulationManager.setMode(3);

        smTest.simulationManager.setGoalOrientedGlobal(true);

        //
        // smTest.simulationManager.setCisalhamento(true);
        //
        // smTest.simulationManager.setkIErrorEstimation(true);
        // smTest.simulationManager.setkIIErrorEstimation(true);

        // if (b == 0) {
        // smTest.simulationManager.setSprEstimator(true);
        // }

        // smTest.simulationManager.setSprEstimator(true);

        // smTest.simulationManager.setGoalOrientedAdaptivity(true);
        // smTest.simulationManager.setEnrichmentController(0.8);
        // smTest.simulationManager.setIterMax(5);
        // smTest.simulationManager.setGlobalErrorTolerance(0.000002);
        // smTest.simulationManager.setMaxPolyOrder(3);
        //
        // smTest.simulationManager.setOneLayerEnrichment(true);
        // // smTest.simulationManager.setTwoLayersEnrichment(true);
        // // smTest.simulationManager.setMaxOrder(true);
        // smTest.simulationManager.setMinOrder(true);
        // // smTest.simulationManager.setMixedOrder(true);
        // // smTest.simulationManager.setStableCrackEnrichmentsStrategy(true);
        // // smTest.simulationManager.setCrackFunctionsAdaptivity(true);
        // smTest.simulationManager.setCompleteShapeFunctions(true);
        // // smTest.simulationManager.setCompletePolynomials(true);

        // smTest.simulationManager.setStablePoly(true);

        smTest.simulationManager.setLatexFigures(true);

        //
        // Printing informations:
        // if (simulationManager.isImposeAsymptoticSolution()) {
        // System.out.println("Asymptotic problem, Mode: " +
        // simulationManager.getMode());
        //
        //
        // }

        smTest.simulationManager.addObserver(p);

        // // Configuring persistence
        p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
        p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

        // Running tests
        smTest.testGlobalLocal();
        
        // Creating a File object that
        // represents the disk file

        

      }
    }
  }

  // MAIN RAFAEL:

  // public static void main(String[] args) throws Exception {
  //
  //
  //
  //// MUDAR
  // GETRADIUS!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
  //
  // GfemPropagationPersistence smTest = new GfemPropagationPersistence();
  //
  // ArrayList<Double> kIList = new ArrayList<Double>();
  // ArrayList<Double> kIIList = new ArrayList<Double>();
  //
  // for (int i = 0; i < 50; i++) {
  // System.out.println("\n\n\n\n MODEL NUMBER " + (i + 1) + "\n\n\n\n");
  // smTest.fillGlobalModel();
  //
  // // SimulationManager
  // smTest.simulationManager =
  // GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType,
  // localSetUpType);
  // smTest.simulationManager.getGlobalLocalDataManager().setGlobalModel(smTest.global);
  //
  // // SimulationManager
  // smTest.simulationManager =
  // GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType,
  // localSetUpType);
  // smTest.simulationManager.getGlobalLocalDataManager().setGlobalModel(smTest.global);
  // smTest.simulationManager.setGlobalSolverType(201);
  //
  // smTest.simulationManager.addObserver(p);
  //// smTest.simulationManager.setWriteOutputFile(true);
  //
  // // // Configuring persistence
  // p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
  // p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());
  //
  // double radius = 0.175 + 0.028 * i;
  // // double radius = 1.547;
  // //
  // ((GFemModel)
  // smTest.simulationManager.getGlobalLocalDataManager().getGlobalModel()).setRadiusSifs(radius);
  //
  // // Running tests
  // smTest.testGlobalLocal();
  //
  // double kI = ((GFemModel)
  // smTest.simulationManager.getGlobalLocalDataManager().getGlobalModel()).getkI();
  // double kII = ((GFemModel)
  // smTest.simulationManager.getGlobalLocalDataManager().getGlobalModel()).getkII();
  //
  // kIList.add(kI);
  //
  // kIIList.add(kII);
  // }
  //
  // for (int j = 0; j < kIList.size(); j++) {
  //
  // double kIerror = 34.0 - kIList.get(j);
  // double kIerrorRel = kIerror / 34.0;
  // double kIerrorRelAbs = Math.abs(kIerrorRel) ;
  //
  // double kIIerror = 4.55 - kIIList.get(j);
  // double kIIerrorRel = kIIerror / 4.55;
  // double kIIerrorRelAbs = Math.abs(kIIerrorRel) ;
  //
  // System.out.println(kIList.get(j) + " " + kIerror + " " + kIerrorRel + " " +
  // kIerrorRelAbs+ " " + kIIList.get(j) + " " + kIIerror + " " + kIIerrorRel+ "
  // " + kIIerrorRelAbs);
  // }
  //
  // }

  // # TEST CLASS METHODS #this.removeDegenerationsLocal();

  /**
   * Sets up the Insane models for tests.
   */
  public void prepareTest() {
    // Fill global model
    this.fillGlobalModel();

    // SimulationManager
    simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(global);
    simulationManager.setGlobalSolverType(201);

    // PROBLEMA ASSINT�TICO:
    // simulationManager.setLins2019(true);
    // simulationManager.setImposeAsymptoticSolution(true);
    // simulationManager.setMode(3);
    //
    // simulationManager.setkIIErrorEstimation(true);
    // simulationManager.setkIIErrorEstimation(true);

    // simulationManager.setEnrichmentController(0.5);
    // simulationManager.setIterMax(10);
    // simulationManager.setGlobalErrorTolerance(0.02);
    // simulationManager.setMaxPolyOrder(3);
    //
    // simulationManager.setOneLayerEnrichment(true);
    // simulationManager.setTwoLayersEnrichment(true);

    // simulationManager.setMaxOrder(true);
    // simulationManager.setMinOrder(true);
    // simulationManager.setMixedOrder(true);

    // simulationManager.setStableCrackEnrichmentsStrategy(true);

    // simulationManager.setCrackFunctionsAdaptivity(true);

    // simulationManager.setCompleteShapeFunctions(true);
    // simulationManager.setCompletePolynomials(true);
    //
    // simulationManager.setStablePoly(true);

    // this.mesh20 = true;
    // simulationManager.setLatexFigures(true);
    // simulationManager.setWriteOutputFile(true);

    // Printing informations:
    // if (simulationManager.isImposeAsymptoticSolution()) {
    // System.out.println("Asymptotic problem, Mode: " +
    // simulationManager.getMode());
    //
    //
    // }

    if (this.mesh10) {
      simulationManager.setMesh10(true);
    }

    if (this.mesh20) {
      simulationManager.setMesh20(true);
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

  /**
   * fillGlobalModel.
   */
  public void fillGlobalModel() {

    System.out.println("START!");

    // Getting input file
    File dir = new File(ROOT_PATH + SUB_PATH);

    if (dir.isDirectory()) {
      File[] files = getInputFiles(dir);

      for (int i = 0; i < files.length; i++) {
        File file = files[i];

        if (file.isFile()) {
          System.out.println("\n--------------------------------------------------");
          System.out.println("\nStart MODEL No_" + (i + 1) + ": " + file.getName());

          if (file.getName().startsWith("Lins2019_10x10")) {
            this.mesh10 = true;
          } else {
            if (file.getName().startsWith("Lins2019_20x20")) {
              this.mesh20 = true;

            }
          }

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

  public int getNumberOfGlobalModelFiles() {

    // Getting input file
    File dir = new File(ROOT_PATH + SUB_PATH);
    File[] files = null;

    if (dir.isDirectory()) {
      files = getInputFiles(dir);

    }

    return files.length;
  }
}
