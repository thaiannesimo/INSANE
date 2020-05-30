package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.NonConformMeshSinglephaseElementTreatTypeSetuper;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.HeterogeneitySetuper;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalLinearSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalLinearWithHeterogeneitySimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;

/**
 * This class test some methods of the GlobalLocalDataManager, LocalGfemSetuper e GlobalGfemSetuper.
 * 
 * <p>The global model used is filled manually in this class. Each test method has the same name of
 * the original method, with the prefix test-. A main method is used to run the test class as a java
 * application.
 * 
 * @author Humberto Monteiro
 *
 */
public class GlobalLocalLinearWithHeterogTest {
  
  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalLinearWithHeterogeneitySimulationManager"; 
  static String globalSetUpType = "GlobalSetuperGfem";
  static String localSetUpType = "LocalSetuperGfem";
  static final String ROOT_PATH = System.getProperty("user.home") + File.separator + "InsaneSimulations";
  static final String SUB_PATH = File.separator + "";
  // ----------------------------------------------------------------------
  // # TEST CLASS ATTRIBUTES #
  GlobalLocalDataManager gldm = new GlobalLocalDataManager();
  GlobalLocalLinearWithHeterogeneitySimulationManager simulationManager;
  Model global;
  HeterogeneitySetuper heterogSetuper = new NonConformMeshSinglephaseElementTreatTypeSetuper();
  ParticleDataManager pdm = new ParticleDataManager();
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
    GlobalLocalLinearWithHeterogTest smTest = new GlobalLocalLinearWithHeterogTest();
    smTest.prepareTest();
    smTest.simulationManager.addObserver(p);
    // Running tests
    smTest.testGlobalLocalLinearWithHeterogeneity();
  }

  // # TEST CLASS METHODS #

  /**
   * Sets up the Insane models for tests.
   */
  public void prepareTest() {
    // Fill global model
    this.fillGlobalModel();
    
    // PDM parameters
    pdm = new ParticleDataManager();
    pdm.setParticleType("SphericalParticle");
    pdm.setParticleFraction(0.3); // need to change min and max particle number
    pdm.setDistributionFactor(0.3);
    pdm.setDistributionType("Continuous");
    pdm.setFullerExp(0.5);
    pdm.setMaxSieveSize(25.0); // need to change min and max particle number
    pdm.setMinSieveSize(19.0); // need to change min and max particle number
    String dglabel1 = "dMatrix";
    String dglabel2 = "dAggr";
    ArrayList<String> dgLabels = new ArrayList<String>();
    dgLabels.add(dglabel1);
    dgLabels.add(dglabel2);
    pdm.setDegenerationLabels(dgLabels);
    
    // SimulationManager
    simulationManager = (GlobalLocalLinearWithHeterogeneitySimulationManager) GlobalLocalLinearSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    p.setDataManager(simulationManager.getGlobalLocalDataManager());
    simulationManager.setParticleDataManager(pdm);
    simulationManager.setHeterogeneitySetuper(heterogSetuper);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(global);
    simulationManager.setMeshRefinementType("TransfiniteMapping");

    // Local Model properties 
    simulationManager.setLocalProblemCenterPoint(new IPoint3d(50.0, 50.0, 0.0)); // enrich n2
    simulationManager.setLocalProblemHeight(22);
    simulationManager.setLocalProblemWidth(22);
    simulationManager.setDivisionsNumber(4);
    simulationManager.setBoundaryInformationNumber(3);
    simulationManager.setLocalSolverType(SolverType.BabuskaPccgDiag);
    simulationManager.setKappaParameter(1E4);
    simulationManager.setPenaltyParameter(3E10);

    // Label
    simulationManager.setLocalLabel(localSetUpType); 

    // AnalysisModel
    AnalysisModel am = new GFemPlaneStress();
    simulationManager.setLocalAnalysisModel(am); 

    // ProblemDriver
    ProblemDriver pd = new GFemParametric();
    simulationManager.setLocalProblemDriver(pd); 

    // ConstitutiveModel
    ConstitutiveModel cm = new LinearElasticConstModel();
    simulationManager.setLocalConstitutiveModel(cm); 

    // Material
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("matrix");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.3);
    simulationManager.setLocalMaterial(mat); 

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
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
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
//    enrichList.add(enrich);
    simulationManager.setLocalEnrichmentsList(enrichList); 
  
  } // end setUp


  /**
   * testGlobalLocalLinearWithHeterogeneity.
   */
  public void testGlobalLocalLinearWithHeterogeneity() {
    System.out.println("\n### testGlobalLocalLinearWithHeterogeneity");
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

} // end class
