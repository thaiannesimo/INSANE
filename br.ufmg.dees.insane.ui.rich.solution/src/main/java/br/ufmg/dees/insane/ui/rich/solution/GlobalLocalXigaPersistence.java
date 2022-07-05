package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.XigaPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.model.xigamodel.problemdriver.XigaParametric;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;

public class GlobalLocalXigaPersistence {
  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalXigaSimulationManager";
  static String globalSetUpType = "GlobalSetuperXiga";
  static String localSetUpType = "LocalSetuperXiga";
  // static final String ROOT_PATH =
  // "C:\\Users\\notebook\\Documents\\ArquivoEntrada";

  static final String ROOT_PATH = "C:\\Users\\karli\\Documents\\Doutorado\\GlobalLocalXIGA\\GlobalMaisRefinado";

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
   * @throws Exception
   */
  public static void main(String[] args) throws Exception {
    // The class test
    GlobalLocalXigaPersistence smTest = new GlobalLocalXigaPersistence();
    smTest.prepareTest();
    smTest.simulationManager.addObserver(p);

    // // Configuring persistence
    // p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
    // p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    // Running tests
    smTest.testGlobalLocal();

  }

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
   // simulationManager.setDivisionsNumber(5);
    simulationManager.setBoundaryInformationNumber(3);
    simulationManager.setLocalSolverType(1);
    simulationManager.setGlobalSolverType(1);
    simulationManager.setKappaParameter(0);
    simulationManager.setPenaltyParameter(1E10);
    // simulationManager.setMeshRefinementType("TransfiniteMapping");
    simulationManager.setMeshRefinementType("IgaRefinament");
    simulationManager.setEvaluationModel("Local");
    
    // Número de ciclos:

    simulationManager.setGlobalLocalCycles(3);

    // MALHA LOCAL
    simulationManager.setAdaptiveLocalModel(false);
    //simulationManager.setLocalProblemCenterPoint(new IPoint3d(7, 10, 0.0)); Modelo real
    simulationManager.setLocalProblemCenterPoint(new IPoint3d(7.5, 10, 0.0));
    //simulationManager.setLocalProblemHeight(8); Modelo real
    simulationManager.setLocalProblemHeight(5.45454545);
    simulationManager.setLocalProblemWidth(5);

    // STABLE GLOBAL LOCAL ENRICHMENT:
    simulationManager.setStableGlobalLocalEnrichment(false);
    System.out.println("\n --------------- Stable Global-Local Enrichment = " + simulationManager.isStableGlobalLocalEnrichment() + " ---------------" + "\n");

    // CONVERGÊNCIA DE KII: true apenas para modo misto
    // simulationManager.setConvergencekII(false);

    // Label
    simulationManager.setLocalLabel("XigaModel");

    // AnalysisModel
    AnalysisModel am = new XigaPlaneStress();
    simulationManager.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new XigaParametric();
    simulationManager.setLocalProblemDriver(pd);

    // ConstitutiveModel
    ConstitutiveModel cm = new LinearElasticConstModel();
    simulationManager.setLocalConstitutiveModel(cm);

    // Material
    Material mat = global.getMaterialsList().get(0);
    simulationManager.setLocalMaterial(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(0.10);
    deg.setMaterial(mat);
    deg.setOriginalLabel("deg");
    deg.setLabel("deg");
    simulationManager.setLocalDegeneration(deg);

    // Enrichment
    /*
     * ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
     * EnrichmentType enrich = new PolynomialEnrichment();
     * enrich.setLabel("Poly1"); ArrayList<Integer> enrichmentParametersX = new
     * ArrayList<Integer>(); enrichmentParametersX.add(1);
     * enrichmentParametersX.add(0); ArrayList<Integer> enrichmentParametersY =
     * new ArrayList<Integer>(); enrichmentParametersY.add(0);
     * enrichmentParametersY.add(1); ArrayList<Integer> enrichmentParametersZ =
     * new ArrayList<Integer>(); enrichmentParametersZ.add(0);
     * enrichmentParametersZ.add(0);
     * enrich.setEnrichmentParameterX(enrichmentParametersX);
     * enrich.setEnrichmentParameterY(enrichmentParametersY);
     * enrich.setEnrichmentParameterZ(enrichmentParametersZ);
     * enrichList.add(enrich);
     */

    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList = ((XigaModel) simulationManager.getGlobalLocalDataManager().getGlobalModel()).getEnrichList();
    
    simulationManager.setLocalEnrichmentsList(enrichList);

    // Crack Propagation

    // String discontinuityType =
    // NewLefmCrackGrowthByGfem.class.getSimpleName();
    // this.simulationManager.setDiscontinuityType(discontinuityType);

    // String label = "D1";
    // this.simulationManager.setDiscontinuityLabel(label);

    // IPoint3d firstPoint = new IPoint3d(0.0, 10.0, 0.0);
    // this.simulationManager.setInitialFirstPoint(firstPoint);

    // double firstTheta = 0.0;

    // this.simulationManager.setInitialFirstTheta(firstTheta);

    // IPoint3d secondPoint = new IPoint3d(0.835, 10.0, 0.0);
    // this.simulationManager.setInitialSecondPoint(secondPoint);

    // double secondTheta = 0.0;
    // this.simulationManager.setInitialSecondTheta(secondTheta);

    // int fracModes = 4;
    // this.simulationManager.setFracModes(fracModes);

    // double interactIntegRadiusMultiplier = 2.0;
    // this.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

    // int singleOrDoubleCrackTip = 1;
    // this.simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

    // double crackIncrement = 0.556;
    // this.simulationManager.setCrackIncrement(crackIncrement);

    // int crackPropagationSteps = 10;
    // this.simulationManager.setCrackPropagationSteps(crackPropagationSteps);

  } // end setUp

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

  /**
   * testGlobalLocalLinearWithHeterogeneity.
   * 
   * @throws Exception
   */
  public void testGlobalLocal() throws Exception {
    System.out.println("\n### testGlobalLocal");
    simulationManager.execute();
  }
}
