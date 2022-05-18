package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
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

public class GlobalLocalLinearTestePersistenceOriginal {

  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalLinearSimulationManager";
  static String globalSetUpType = "GlobalSetuperGfem";

  static String localSetUpType = "LocalSetuperGfem";
  static final String ROOT_PATH = "C:\\Users\\karli\\Documents\\Doutorado\\GlobalLocalGFEM";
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
   */
  public static void main(String[] args) {
    // The class test
    GlobalLocalLinearTestePersistenceOriginal smTest = new GlobalLocalLinearTestePersistenceOriginal();
    smTest.prepareTest();
    smTest.simulationManager.addObserver(p);

    // Configuring persistence
    String path = System.getProperty("user.home") + File.separator + "InsaneSimulations";
    p.setPath(path);
    p.setModel(smTest.simulationManager.getGlobalLocalDataManager().getGlobalModel());
    p.getModel().addObserver(p);
    p.setSolution(smTest.simulationManager.getGlobalSolution());

    // Setei o datamanager na persistencia
    p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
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
    simulationManager.setLocalProblemCenterPoint(new IPoint3d(7.0, 10.0, 0.0)); // enrich
                                                                                // n2
    simulationManager.setLocalProblemHeight(8);
    simulationManager.setLocalProblemWidth(6);
    simulationManager.setDivisionsNumber(3);
    simulationManager.setBoundaryInformationNumber(3);
    simulationManager.setKappaParameter(0);
    simulationManager.setPenaltyParameter(1E10);

    // Label
    simulationManager.setLocalLabel("GfemModel");

    // AnalysisModel
    AnalysisModel am = new GFemPlaneStress();
    simulationManager.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new GFemParametric();
    simulationManager.setLocalProblemDriver(pd);

    // ConstitutiveModel
    ConstitutiveModel cm = ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel());
    simulationManager.setLocalConstitutiveModel(cm);

    // Pega o material do global
    Material mat = this.global.getMaterialsList().get(0);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(50.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("dMatrix");
    simulationManager.setLocalDegeneration(deg);

    // // Enrichment
    // PolynomialEnrichment enrich = new PolynomialEnrichment();
    // enrich.setLabel("poly");
    // ArrayList<Integer> parX = new ArrayList<Integer>();
    // parX.add(1);
    // parX.add(0);
    // ArrayList<Integer> parY = new ArrayList<Integer>();
    // parY.add(0);
    // parY.add(1);
    // ArrayList<Integer> parZ = new ArrayList<Integer>();
    // parZ.add(0);
    // parZ.add(0);
    // enrich.setEnrichmentParameters(parX, parY, parZ);
    // ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    // enrichList.add(enrich);
    // simulationManager.setLocalEnrichmentsList(enrichList);

    // // Enrichment
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    simulationManager.setLocalEnrichmentsList(enrichList);

    /*
     * PolynomialEnrichment enrich = new PolynomialEnrichment();
     * enrich.setLabel("poly"); ArrayList<Integer> parX = new
     * ArrayList<Integer>(); parX.add(1); parX.add(0); ArrayList<Integer> parY =
     * new ArrayList<Integer>(); parY.add(0); parY.add(1); ArrayList<Integer>
     * parZ = new ArrayList<Integer>(); parZ.add(0); parZ.add(0);
     * enrich.setEnrichmentParameters(parX, parY, parZ); enrichList.add(enrich);
     */

    CrackEnrichmentMode1 enrichC1 = new CrackEnrichmentMode1();
    enrichC1.setLabel("crackI");
    enrichC1.setLambda(0.5);

    ArrayList<Double> initialPoint = new ArrayList<Double>();
    initialPoint.add(8.0);
    initialPoint.add(0.0);
    initialPoint.add(0.0);

    enrichC1.setInitialPoint(initialPoint);
    enrichC1.setQ(0.333333333);
    enrichC1.setTheta0(3.14159265358);
    enrichList.add(enrichC1);

    CrackEnrichmentMode1 enrichC2 = new CrackEnrichmentMode1();
    enrichC2.setLabel("crackI");
    enrichC2.setLambda(0.5);

    enrichC2.setInitialPoint(initialPoint);
    enrichC2.setQ(-1.000000);
    enrichC2.setTheta0(3.14159265358);
    enrichList.add(enrichC2);

    simulationManager.setLocalEnrichmentsList(enrichList);

    // SimilationManager - GlobalLocalLinearNotNestedIntegration
    simulationManager.setGlobalSolverType(1);
    simulationManager.setLocalSolverType(1);
    simulationManager.setMeshRefinementType("PointBasedMesh");
    simulationManager.setAdaptiveLocalModel(false);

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
