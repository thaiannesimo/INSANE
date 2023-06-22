package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;

public class GlobalLocalLinearTestePersistence {

  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalLinearWithCyclesSimulationManager";
  static String globalSetUpType = "GlobalSetuperGfem";

  static String localSetUpType = "LocalSetuperGfem";
  //static final String ROOT_PATH = "C:\\Users\\gabri\\OneDrive\\Documentos\\ArquivoDeEntrada";
  static final String ROOT_PATH = "C:\\Users\\Avell\\OneDrive\\Felicio\\Orientacoes\\Mestrado\\AnaClara\\Analises\\Humberto-GLPropagation_Bruna-branch\\modificado-para-global-local-sem-trinca";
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
    GlobalLocalLinearTestePersistence smTest = new GlobalLocalLinearTestePersistence();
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

    // ALTERAR AQUI O POLÍGONO DE DEFINIÇÃO DO MODELO LOCAL

    simulationManager.setLocalProblemCenterPoint(new IPoint3d(3.7, 8.0, 0.0));
    simulationManager.setLocalProblemHeight(1);
    simulationManager.setLocalProblemWidth(1);

    simulationManager.setDivisionsNumber(3);
    simulationManager.setBoundaryInformationNumber(3);
    // simulationManager.setKappaParameter(1E14);
    simulationManager.setPenaltyParameter(1E10);

    // ALTERAR AQUI O NÚMERO DE CICLOS GLOBAL-LOCAL:

    simulationManager.setGlobalLocalCycles(3);

   
    // ADICIONAR ENRIQUECIMENTOS POLINOMIAIS NO MODELO LOCAL:


    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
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
    // enrichList.add(enrich);
    simulationManager.setLocalEnrichmentsList(enrichList);

    // NÃO ALTERAR ---------------------- :
    // Label
    simulationManager.setLocalLabel("GfemModel");

    // AnalysisModel
    AnalysisModel am = this.global.getGlobalAnalysisModel();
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
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("dMatrix");
    simulationManager.setLocalDegeneration(deg);

    simulationManager.setGlobalSolverType(201);
    simulationManager.setLocalSolverType(201);
    simulationManager.setMeshRefinementType("TransfiniteMapping");
    simulationManager.setAdaptiveLocalModel(false);

    // NÃO ALTERAR (FIM) ----------------------------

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
