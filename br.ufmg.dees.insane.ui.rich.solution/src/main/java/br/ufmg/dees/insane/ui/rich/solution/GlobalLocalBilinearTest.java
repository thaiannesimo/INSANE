package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.globallocal.GfemPhysicallyNonLinearNotNestedIntegration;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;

public class GlobalLocalBilinearTest {

  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalPhyssicallyNonLinearTesteLarissa2";
  static String globalSetUpType = "GlobalSetuperGfem2";
  static String localSetUpType = "LocalSetuperGfem2";
  static final String ROOT_PATH = System.getProperty("user.home") + File.separator + "InsaneSimulations";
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
   * 
   * <p>* ATTENTION! Take a look at each method to see what they're doing.
   * 
   * <p>*NOTE 1*: If you change the models, take a look at each test method
   * and see if they are checking what needs to be checked.
   * 
   * @param args string
   */
  public static void main(String[] args) {
    // The class test
    GlobalLocalBilinearTest smTest = new GlobalLocalBilinearTest();
    smTest.prepareTest();
    smTest.simulationManager.addObserver(p);

    // Configuring persistence
    String path = System.getProperty("user.home") + File.separator + "InsaneSimulations";
    p.setPath(path);
    p.setModel(smTest.simulationManager.getGlobalLocalDataManager().getGlobalModel());
    p.getModel().addObserver(p);
    p.setSolution(smTest.simulationManager.getGlobalSolution());

    // Setei o datamanager na persistencia
    p.setGlobalLocaldataManager(smTest.simulationManager.getGlobalLocalDataManager());
    // Running tests
    smTest.testGlobalLocal();
  }

  // # TEST CLASS METHODS #

  /**
   * Sets up the Insane models for tests.
   */
  public void prepareTest() {
    // Fill global model
    this.fillGlobalModel();

    // SimulationManager
    simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(global);

    // Local Model properties
    simulationManager.setLocalProblemCenterPoint(new IPoint3d(250, 437.5, 0.0)); // enrich
                                                                                   // n2
    simulationManager.setLocalProblemHeight(65);
    simulationManager.setLocalProblemWidth(252);
    simulationManager.setDivisionsNumber(1);
    simulationManager.setBoundaryInformationNumber(3);
    simulationManager.setLocalSolverType(4);
    simulationManager.setKappaParameter(1E4);
    simulationManager.setPenaltyParameter(3E10);

    // Label
    simulationManager.setLocalLabel("GfemModel");

    // AnalysisModel
    AnalysisModel am = new GFemPlaneStress();
    simulationManager.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    simulationManager.setLocalProblemDriver(pd);

    // ConstitutiveModel
    ConstitutiveModel cm = ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel());
    simulationManager.setLocalConstitutiveModel(cm);

    // Materials
    Material mat = Material.createInstance("FmbmBilinear");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.18);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.F_C, 31.0);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.F_T, 2.7);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.E_C, 0.0022);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.E_T, 0.0001925);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.E0, 25850);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.H, 28.0);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.0);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.E2, 2855);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.GF, 0.065);
    simulationManager.setLocalMaterial(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(100);
    deg.setMaterial(mat);
    deg.setOriginalLabel("dMatrix");
    simulationManager.setLocalDegeneration(deg);

    // Enrichment
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    simulationManager.setLocalEnrichmentsList(enrichList);

    // SimilationManager - GlobalLocalLinearNotNestedIntegration
    simulationManager.setGlobalSolverType(1);
    simulationManager.setLocalSolverType(1);

  } // end setUp

  /**
   * testGlobalLocalLinearWithHeterogeneity.
   */
  public void testGlobalLocal() {
    System.out.println("\n### testGlobalLocal");
    simulationManager.execute();
  }

  /**
   * fillGlobalModel.
   */
  public void fillGlobalModel() {

    System.out.println("START!");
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
