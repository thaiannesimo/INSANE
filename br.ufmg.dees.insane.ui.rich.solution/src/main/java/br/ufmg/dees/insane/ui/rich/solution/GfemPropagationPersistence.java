package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;

import java.io.File;
import java.io.FilenameFilter;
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

    GfemPropagationPersistence smTest = new GfemPropagationPersistence();

    int numberOfGlobalModels = smTest.getNumberOfGlobalModelFiles();

    for (int i = 0; i < numberOfGlobalModels; i++) {

      for (int b = 0; b < 1; b++) {
        // Fill global model
        smTest.fillGlobalModel(i);
        smTest.fillDualGlobalModel(i);

        // SimulationManager
        smTest.simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
        smTest.simulationManager.getGlobalLocalDataManager().setGlobalModel(smTest.global);
        smTest.simulationManager.getGlobalLocalDataManager().setDualGlobalModel(smTest.dualGlobal);

        // SimulationManager
        smTest.simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
        smTest.simulationManager.getGlobalLocalDataManager().setGlobalModel(smTest.global);
//        smTest.simulationManager.getGlobalLocalDataManager().setDualGlobalModel(smTest.dualGlobal);
        smTest.simulationManager.setGlobalSolverType(201);

        // PROBLEMA ASSINT�TICO:
         smTest.simulationManager.setLins2019(true);
         smTest.simulationManager.setImposeAsymptoticSolution(true);
         smTest.simulationManager.setMode(1);
        // smTest.simulationManager.setMode(2);
        
//        Manter ou alterar setInteractionIntegralElements, puxando da trinca do xml do global:
//        smTest.simulationManager.setMode(3);
//
//        smTest.simulationManager.setCisalhamento(true);
        //
//        smTest.simulationManager.setkIErrorEstimation(true);
         smTest.simulationManager.setkIErrorEstimation(true);

//        if (b == 0) {
//          smTest.simulationManager.setSprEstimator(true);
//        }

//         smTest.simulationManager.setSprEstimator(true);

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
        smTest.simulationManager.setWriteOutputFile(true);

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
    this.fillDualGlobalModel();

    // SimulationManager
    simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(global);
    simulationManager.getGlobalLocalDataManager().setDualGlobalModel(dualGlobal);
    simulationManager.setGlobalSolverType(201);

    // PROBLEMA ASSINT�TICO:
    simulationManager.setLins2019(true);
    simulationManager.setImposeAsymptoticSolution(true);
    simulationManager.setMode(3);

    simulationManager.setkIErrorEstimation(true);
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
