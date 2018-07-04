package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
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
  static final String ROOT_PATH = "/home/users/insane/gabrielafonseca/Desktop/ArquivosEntrada2";
  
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
   * <p>ATTENTION! Take a look at each method to see what they're doing.
   * 
   * <p>*NOTE 1*: If you change the models, take a look at each test method and see if they are
   * checking what needs to be checked.
   * 
   * @param args string
   */
  public static void main(String[] args) {
    // The class test
    GlobalLocalCrackPropagationPersistence smTest = new GlobalLocalCrackPropagationPersistence();
    smTest.prepareTest();
    smTest.simulationManager.addObserver(p);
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

    // SimulationManager
    simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(global);

    // Local Model properties
    simulationManager.setLocalProblemCenterPoint(new IPoint3d(8.0, 0.4, 0.0));
    simulationManager.setLocalProblemHeight(2);
    simulationManager.setLocalProblemWidth(2);
    simulationManager.setDivisionsNumber(3);
    simulationManager.setBoundaryInformationNumber(3);
    simulationManager.setLocalSolverType(1);
    simulationManager.setGlobalSolverType(1);
    simulationManager.setKappaParameter(0);
    simulationManager.setPenaltyParameter(1E10);
    simulationManager.setMeshRefinementType("TransfiniteMapping");
    simulationManager.setGlobalLocalCycles(3);
    simulationManager.setEvaluationModel("Global");


    // Label
    simulationManager.setLocalLabel("GfemModel");

    // AnalysisModel
    AnalysisModel am = new GFemPlaneStress();
    simulationManager.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new GFemParametric();
    simulationManager.setLocalProblemDriver(pd);

    // ConstitutiveModel
    ConstitutiveModel cm = new LinearElasticConstModel();
    simulationManager.setLocalConstitutiveModel(cm);

    // Materials
    // Material
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 1);
    mat.setMaterialValues(Material.POISSON, 0.3);
    mat.setMaterialValues(Material.FRACTURE_TOUGHNESS, 0.001);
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
    simulationManager.setLocalEnrichmentsList(enrichList);

    // Crack Propagation

    String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
    this.simulationManager.setDiscontinuityType(discontinuityType);

    String label = "D1";
    this.simulationManager.setDiscontinuityLabel(label);

    IPoint3d firstPoint = new IPoint3d(8.0, 0.0, 0.0);
    this.simulationManager.setInitialFirstPoint(firstPoint);

    double firstTheta = 4.712338;
    this.simulationManager.setInitialFirstTheta(firstTheta);

    IPoint3d secondPoint = new IPoint3d(8.0, 0.4, 0.0);
    this.simulationManager.setInitialSecondPoint(secondPoint);

    double secondTheta = 1.570796;
    this.simulationManager.setInitialSecondTheta(secondTheta);

    int fracModes = 4;
    this.simulationManager.setFracModes(fracModes);

    double interactIntegRadiusMultiplier = 2.0;
    this.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

    int singleOrDoubleCrackTip = 1;
    this.simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

    double crackIncrement = 0.375;
    this.simulationManager.setCrackIncrement(crackIncrement);

    int crackPropagationSteps = 1;
    this.simulationManager.setCrackPropagationSteps(crackPropagationSteps);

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
