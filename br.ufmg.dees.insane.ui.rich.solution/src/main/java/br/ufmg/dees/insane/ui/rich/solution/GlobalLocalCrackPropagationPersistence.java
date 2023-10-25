package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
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

public class GlobalLocalCrackPropagationPersistence {
  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalCrackPropagationSimulationManager";
  static String globalSetUpType = "GlobalSetuperGfem";
  static String localSetUpType = "LocalSetuperGfem";

  //static final String ROOT_PATH = "C:\\Users\\karli\\Documents\\Doutorado\\PropagacaoGFEM\\TrincaInclinada\\P211x11";
  static final String ROOT_PATH = "C:\\Users\\thiag\\Karla\\Doutorado\\CisalhamentoGfem\\P2R00";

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
   * NOTE 1: If you change the models, take a look at each test method and see
   * if they are checking what needs to be checked.
   * 
   * @param args string
   * @throws Exception
   */
  public static void main(String[] args) throws Exception {
    // The class test
    GlobalLocalCrackPropagationPersistence smTest = new GlobalLocalCrackPropagationPersistence();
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

    // SimulationManager
    simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(global);

    // Local Model properties
    simulationManager.setDivisionsNumber(3);
    simulationManager.setBoundaryInformationNumber(3);
    simulationManager.setLocalSolverType(201);
    simulationManager.setGlobalSolverType(201);
    simulationManager.setKappaParameter(0);
    simulationManager.setPenaltyParameter(1E10);
    simulationManager.setMeshRefinementType("TransfiniteMapping");
    simulationManager.setEvaluationModel("Local");

    // MALHA LOCAL
    simulationManager.setAdaptiveLocalModel(true);
    simulationManager.setLocalDomainStrategy("EnrichmentZone_1Layer");
    //simulationManager.setLocalDomainStrategy("None");
    simulationManager.setMinimalGlEnrichment(true);
    
    //simulationManager.setLocalProblemCenterPoint(new IPoint3d(5.0, 5.0, 0.0));
    //simulationManager.setLocalProblemHeight((10.0 / 11 * 5.0));
    //simulationManager.setLocalProblemWidth((10.0 / 11 * 5.0));
    
    //simulationManager.setLocalProblemHeight(4.5454);//trinca inclinada
    //simulationManager.setLocalProblemWidth(4.5454);//trinca inclinada
    //simulationManager.setGlobalLocalProblemEnrichedHeight(0.9091); //trinca inclinada
    //simulationManager.setGlobalLocalProblemEnrichedWidth(0.9091); //trinca inclinada
    
    //simulationManager.setLocalProblemCenterPoint(new IPoint3d(3.0, 8.0, 0.0)); //Modelo Cisalhamento
    //simulationManager.setLocalProblemHeight(5.3332); //Modelo Cisalhamento
	 //simulationManager.setLocalProblemWidth(5.9999); //Modelo Cisalhamento
	 //simulationManager.setEnrichedProblemCenterPoint(new IPoint3d(2.0, 8.0, 0.0)); //Modelo Cisalhamento
	 //simulationManager.setGlobalLocalProblemEnrichedHeight(1.0666); //Modelo Cisalhamento
	 //simulationManager.setGlobalLocalProblemEnrichedWidth(4.0); //Modelo Cisalhamento
    
    // {yMin,yMax,xMin,xMax}
    //simulationManager.setLocalBoundary(new boolean[] { true, true, true, true });
	 
	 //simulationManager.setLocalBoundary(new boolean[] { true, true, false, true }); //modelo cisalhamento

    // STABLE GLOBAL LOCAL ENRICHMENT:
    simulationManager.setStableGlobalLocalEnrichment(false);
    System.out.println("\n --------------- Stable Global-Local Enrichment = "
        + simulationManager.isStableGlobalLocalEnrichment() + " ---------------" + "\n");

    // CONVERGÊNCIA DE KII: true apenas para modo misto
    simulationManager.setConvergencekII(false);

    // Label
    simulationManager.setLocalLabel("GfemModel");

    // AnalysisModel
    //AnalysisModel am = new GFemPlaneStress();
    AnalysisModel am = new GFemPlaneStrain();
    simulationManager.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new GFemParametric();
    simulationManager.setLocalProblemDriver(pd);

    // ConstitutiveModel
    ConstitutiveModel cm = new LinearElasticConstModel();
    simulationManager.setLocalConstitutiveModel(cm);

    // Material
    Material mat = global.getMaterialsList().get(0);
    simulationManager.setLocalMaterial(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.00);
    deg.setMaterial(mat);
    deg.setOriginalLabel("deg");
    deg.setLabel("deg");
    simulationManager.setLocalDegeneration(deg);

    // Enrichment
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    /*
     * EnrichmentType enrich = new PolynomialEnrichment(); enrich.setLabel("Poly1");
     * ArrayList<Integer> enrichmentParametersX = new ArrayList<Integer>();
     * enrichmentParametersX.add(1); enrichmentParametersX.add(0);
     * enrichmentParametersX.add(2); enrichmentParametersX.add(0);
     * 
     * ArrayList<Integer> enrichmentParametersY = new ArrayList<Integer>();
     * enrichmentParametersY.add(0); enrichmentParametersY.add(1);
     * enrichmentParametersY.add(0); enrichmentParametersY.add(2);
     * 
     * ArrayList<Integer> enrichmentParametersZ = new ArrayList<Integer>();
     * enrichmentParametersZ.add(0); enrichmentParametersZ.add(0);
     * enrichmentParametersZ.add(0); enrichmentParametersZ.add(0);
     * 
     * enrich.setEnrichmentParameterX(enrichmentParametersX);
     * enrich.setEnrichmentParameterY(enrichmentParametersY);
     * enrich.setEnrichmentParameterZ(enrichmentParametersZ);
     * 
     * enrichList.add(enrich);
     */

    simulationManager.setLocalEnrichmentsList(enrichList);

    // Crack Propagation

    String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
    this.simulationManager.setDiscontinuityType(discontinuityType);

    String label = "D1";
    this.simulationManager.setDiscontinuityLabel(label);
    
    IPoint3d firstPoint = new IPoint3d(0.0, 8.0, 0.0); //Modelo Chapa Cisalhamento

    //IPoint3d firstPoint = new IPoint3d(0.0, 10.0, 0.0); //Tracao 
    //IPoint3d firstPoint = new IPoint3d(5.43, 5.25, 0.0); //Modelo trinca inclinada 30 graus
    //IPoint3d firstPoint = new IPoint3d(5.4096, 5.2868, 0.0); //Modelo trinca inclinada 35 graus
    
    //IPoint3d firstPoint = new IPoint3d(5.3072, 5.2151, 0.0); //Modelo trinca inclinada 35 graus menor
    
    this.simulationManager.setInitialFirstPoint(firstPoint);

    double firstTheta = 0; //Modelo Chapa Cisalhamento
    
    //double firstTheta = 0; //Modelo tracao
    //double firstTheta = 0.523598; // Modelo trinca inclinada 30 graus
    //double firstTheta = 0.610865; // Modelo trinca inclinada 35 graus

    this.simulationManager.setInitialFirstTheta(firstTheta);

    IPoint3d secondPoint = new IPoint3d(3.5, 8.0, 0.0);  //Modelo Chapa Cisalhamento
    
    //IPoint3d secondPoint = new IPoint3d(0.835, 10.0, 0.0);  //Tracao
    //IPoint3d secondPoint = new IPoint3d(4.57, 4.75, 0.0); //Modelo trinca inclinada 30 graus
    //IPoint3d secondPoint = new IPoint3d(4.5904, 4.7132, 0.0); //Modelo trinca inclinada 35 graus
    
    //IPoint3d secondPoint = new IPoint3d(4.6928, 4.7849, 0.0); //Modelo trinca inclinada 35 graus menor

    this.simulationManager.setInitialSecondPoint(secondPoint);

    double secondTheta = 0; //Modelo Chapa Cisalhamento
    
    //double secondTheta = 0; //Modelo tracao
    //double secondTheta = 3.6651; //Modelo trinca inclinada 30 graus
    //double secondTheta = 3.752458; //Modelo trinca inclinada 35 graus
    
    this.simulationManager.setInitialSecondTheta(secondTheta);
 
    
    int fracModes = 4;
    this.simulationManager.setFracModes(fracModes);
    //double interactIntegRadiusMultiplier = 1.45;
    double interactIntegRadiusMultiplier = 1.45;
    this.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

    int singleOrDoubleCrackTip = 1; //Modelo Tração e Chapa Cisalhamento
    //int singleOrDoubleCrackTip = 2; //Modelo trinca inclinada
    this.simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

    double crackIncrement = 0.333; //Modelo Chapa Cisalhamento
    //double crackIncrement = 0.556; //Modelo tracao
    //double crackIncrement = 0.370; //trinca inclinada com malha 9x9
    //double crackIncrement = 0.3030; //trinca inclinada com malha 11x11
    this.simulationManager.setCrackIncrement(crackIncrement);

    int crackPropagationSteps = 8;
    this.simulationManager.setCrackPropagationSteps(crackPropagationSteps);

  } // end setUp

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