package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.globallocal.GfemPhysicallyNonLinearNotNestedIntegration;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalLinearSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;

public class GlobalLocalTestePersistence {
  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalPhysicallyNonLinearSimulationManager";
  static String globalSetUpType = "GlobalSetuperGfem2";
  
  static String localSetUpType = "LocalSetuperGfem2";
  static final String ROOT_PATH = "D:\\usuarios\\Larissa\\Desktop\\ModelosGL";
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
    GlobalLocalTestePersistence smTest = new GlobalLocalTestePersistence();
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
    simulationManager.setLocalProblemCenterPoint(new IPoint3d(312.5, 281.25, 0.0)); // enrich n2
    simulationManager.setLocalProblemHeight(260);
    simulationManager.setLocalProblemWidth(320);
    simulationManager.setDivisionsNumber(2);
    simulationManager.setBoundaryInformationNumber(3);
    simulationManager.setLocalSolverType(SolverType.BabuskaPccgDiag);
    simulationManager.setKappaParameter(0);
    simulationManager.setPenaltyParameter(3E10);
    simulationManager.setMeshRefinementType(TransfiniteMapping.class.getSimpleName());

    // Label
    simulationManager.setLocalLabel("GfemModel");

    // AnalysisModel
    AnalysisModel am = new GFemPlaneStress();
    simulationManager.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    simulationManager.setLocalProblemDriver(pd);

    // ConstitutiveModel
    //ConstitutiveModel cm = ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel());
    //ConstitutiveModel cm = ConstitutiveModel.createInstance("SLFICM_SIDamage_Mazars", am.getLabel());
    //ConstitutiveModel cm = ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel());
    ConstitutiveModel cm = ConstitutiveModel.createInstance("MLFICM_Volumetric_DamageModel", am.getLabel());
    simulationManager.setLocalConstitutiveModel(cm);
    
    //Pega o material do global
    Material mat = this.global.getMaterialsList().get(0);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(100);
    deg.setMaterial(mat);
    deg.setOriginalLabel("dMatrix");
    simulationManager.setLocalDegeneration(deg);
    
 // Enrichment
//    PolynomialEnrichment enrich = new PolynomialEnrichment();
//    enrich.setLabel("poly");
//    ArrayList<Integer> parX = new ArrayList<Integer>();
//    parX.add(1);
//    parX.add(0);
//    ArrayList<Integer> parY = new ArrayList<Integer>();
//    parY.add(0);
//    parY.add(1);
//    ArrayList<Integer> parZ = new ArrayList<Integer>();
//    parZ.add(0);
//    parZ.add(0);
//    enrich.setEnrichmentParameters(parX, parY, parZ);
//    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
//    enrichList.add(enrich);
//    simulationManager.setLocalEnrichmentsList(enrichList);

//    // Enrichment
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    simulationManager.setLocalEnrichmentsList(enrichList);

    // SimilationManager - GlobalLocalLinearNotNestedIntegration
    simulationManager.setGlobalSolverType(SolverType.Crout);
    simulationManager.setLocalSolverType(SolverType.Crout);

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
