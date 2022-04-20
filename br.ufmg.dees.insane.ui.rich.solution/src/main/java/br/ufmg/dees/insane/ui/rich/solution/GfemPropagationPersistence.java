package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.io.FilenameFilter;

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
    // The class test
    GfemPropagationPersistence smTest = new GfemPropagationPersistence();
    smTest.prepareTest();
    smTest.simulationManager.addObserver(p);

    // // Configuring persistence
    p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
    p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    // Running tests
    smTest.testGlobalLocal();

  }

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

    // PROBLEMA ASSINTÓTICO:
//    simulationManager.setLins2019(true);
//    simulationManager.setImposeAsymptoticSolution(true);
//    simulationManager.setMode(3);
    
//    simulationManager.setkIErrorEstimation(true);
//    simulationManager.setkIIErrorEstimation(true);
    
    
    

//    simulationManager.setEnrichmentController(0.5);
//    simulationManager.setIterMax(10);
//    simulationManager.setGlobalErrorTolerance(0.02);
//    simulationManager.setMaxPolyOrder(3);
//    
//    simulationManager.setOneLayerEnrichment(true);
//    simulationManager.setTwoLayersEnrichment(true);

//     simulationManager.setMaxOrder(true);
//    simulationManager.setMinOrder(true);
//    simulationManager.setMixedOrder(true);
    
//    simulationManager.setStableCrackEnrichmentsStrategy(true);

//     simulationManager.setCrackFunctionsAdaptivity(true);

//    simulationManager.setCompleteShapeFunctions(true);
//     simulationManager.setCompletePolynomials(true);
    //
    // simulationManager.setStablePoly(true);

    
//    this.mesh20 = true;
//    simulationManager.setLatexFigures(true);
     simulationManager.setWriteOutputFile(true);

    // Printing informations:
    // if (simulationManager.isImposeAsymptoticSolution()) {
    // System.out.println("Asymptotic problem, Mode: " +
    // simulationManager.getMode());
    //
    //
    // }

    
    if(this.mesh10) {
      simulationManager.setMesh10(true);
    }
    
    if(this.mesh20) {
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
          
          if(file.getName().startsWith("Lins2019_10x10")) {
            this.mesh10 = true;
          }  else {
            if(file.getName().startsWith("Lins2019_20x20")) {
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
