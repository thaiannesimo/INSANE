package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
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
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.CoupleGlobalLocalSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;

public class GlobalLocalCrackPropagationPersistence {
  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
//  static String glsmType = "GlobalLocalCrackPropagationSimulationManager";
  static String glsmType = "CoupleGlobalLocalSimulationManager";
  static String globalSetUpType = "GlobalSetuperGfem";
  static String localSetUpType = "LocalSetuperGfem";
//  static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModeloVigaTracionada\\VigaMulti\\ReduzindoChapaGlobal\\5elementosChapa";
//  static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModeloCompletoPlaca\\ModeloCompletoPlacaQ4\\PlacaCompletaQ4Trinca\\ChapaCompletaRefinadaSoLocalGFEMTamanho1_6";
  static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModelosCilamce2022\\ModeloMulti\\Modelo8ElementosInterfaceTrinca\\ModeloApenaIteracaoRigida\\ModeloMultiCompletoSemZerar";
//    static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModeloVigaTracionada\\VigaTracionadaRefinadaGFEMTamanho1_6";
//  static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModeloPorticoMulti\\ModeloCompletoPlaneStress\\CompletoChapaTamanho1_6Trinca";
//  static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModeloCompletoPlaca\\ModeloCompletoPlacaQ4\\PlacaCompletaQ4Trinca\\ChapaCompletaRefinadaSoLocalGFEMTamanho1_6";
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
   * @throws Exception 
   */
  public void prepareTest() throws Exception {
    // Fill global model
    this.fillGlobalModel();

    // SimulationManager
    simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(global);
    
    //lorena
    if (glsmType == "CoupleGlobalLocalSimulationManager") {
      this.fillMFNModel();
    }

    // Local Model properties
    simulationManager.setDivisionsNumber(3);
    simulationManager.setBoundaryInformationNumber(3);
    simulationManager.setLocalSolverType(201);
    simulationManager.setGlobalSolverType(1);
    simulationManager.setKappaParameter(0);
    simulationManager.setPenaltyParameter(1E15);
    simulationManager.setMeshRefinementType("TransfiniteMapping");
    simulationManager.setEvaluationModel("Local");

    // Save file
    simulationManager.setWriteOutputFile(true);

    // MALHA LOCAL Solution considering a fixed local problem:
    simulationManager.setAdaptiveLocalModel(true);

    // STABLE GLOBAL LOCAL ENRICHMENT:
    simulationManager.setStableGlobalLocalEnrichment(true);

    // CONVERGÃŠNCIA DE KII: true apenas para modo misto
    simulationManager.setConvergencekII(false);

    // Label
    simulationManager.setLocalLabel("GfemModel");

    // AnalysisModel
    AnalysisModel am = global.getGlobalAnalysisModel();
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
    deg.setThickness(8.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("deg");
    deg.setLabel("deg");
    simulationManager.setLocalDegeneration(deg);

    // Enrichment
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    // EnrichmentType enrich = new PolynomialEnrichment();
    // enrich.setLabel("Poly1");
    // ArrayList<Integer> enrichmentParametersX = new ArrayList<Integer>();
    // enrichmentParametersX.add(1);
    // enrichmentParametersX.add(0);
    //
    // ArrayList<Integer> enrichmentParametersY = new ArrayList<Integer>();
    // enrichmentParametersY.add(0);
    // enrichmentParametersY.add(1);
    //
    // ArrayList<Integer> enrichmentParametersZ = new ArrayList<Integer>();
    // enrichmentParametersZ.add(0);
    // enrichmentParametersZ.add(0);
    //
    // enrich.setEnrichmentParameterX(enrichmentParametersX);
    // enrich.setEnrichmentParameterY(enrichmentParametersY);
    // enrich.setEnrichmentParameterZ(enrichmentParametersZ);
    //
    // enrichList.add(enrich);

    simulationManager.setLocalEnrichmentsList(enrichList);
    
    // Número de ciclos:

    //simulationManager.setGlobalLocalCycles(1);

    // Crack Propagation

    String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
    this.simulationManager.setDiscontinuityType(discontinuityType);

    String label = "D1";
    this.simulationManager.setDiscontinuityLabel(label);

    IPoint3d firstPoint = new IPoint3d(152.5, 40.0, 0.0); //viga
//    IPoint3d firstPoint = new IPoint3d(30.0, 270.0, 0.0); //Portico
//    IPoint3d firstPoint = new IPoint3d(5.0, 10.0, 0.0); //Gabi
    this.simulationManager.setInitialFirstPoint(firstPoint);

//    double firstTheta = -0.3217506;//Portico
    double firstTheta = 1.570796327;//viga
//    double firstTheta = 5.49778714378214;
//    double firstTheta = 2.356194490; //gabi

    this.simulationManager.setInitialFirstTheta(firstTheta);

    IPoint3d secondPoint = new IPoint3d(152.5, 24.0, 0.0);//viga
//    IPoint3d secondPoint = new IPoint3d(22.5, 272.5, 0.0);//Portico
//    IPoint3d secondPoint = new IPoint3d(5.0, 5.0, 0.0);//Gabi
    this.simulationManager.setInitialSecondPoint(secondPoint);

    //double secondTheta = 0.0;
    double secondTheta = 4.71238898038;//viga
 //   double secondTheta = 2.819842;//Portico
//    double secondTheta = 5.497787144; //gabi
    this.simulationManager.setInitialSecondTheta(secondTheta);

    int fracModes = 4;
    this.simulationManager.setFracModes(fracModes);

    double interactIntegRadiusMultiplier = 2.0;
    //double interactIntegRadiusMultiplier = 1.5;
    this.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

    int singleOrDoubleCrackTip = 1;
    this.simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

    double crackIncrement = 1.6667;
    this.simulationManager.setCrackIncrement(crackIncrement);

    int crackPropagationSteps = 1;
    this.simulationManager.setCrackPropagationSteps(crackPropagationSteps);

    // Integration by Bruna Caroline
    boolean subdivisionIntegration = false;
    this.simulationManager.setSubdivisionIntegration(subdivisionIntegration);

    // Geometrical Enrichment
    boolean geometricalEnrichment = false;
    this.simulationManager.setGeometricalEnrichment(geometricalEnrichment);

    // Enrichment radius
    double enrichmentRadius = 10.0;
    this.simulationManager.setEnrichmentRadius(enrichmentRadius);

    // Only OD enrichments
    boolean onlyOD = false;
    this.simulationManager.setOnlyODenrichments(onlyOD);
    
    //Local com trinca maior
    this.simulationManager.setLocalDomainStrategy("EnrichmentZone_6Layer");
    this.simulationManager.setMinimalGlEnrichment(true); //enriquecer glogal com menos nós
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
  
  
  //lorena
  
  public void fillMFNModel() throws Exception {
    
    String globalPath = ROOT_PATH + SUB_PATH;
    String s = globalPath.replace(".xml", "");
    
    String currentLocalPath = s + p.getSubPath() + "-1" + ".xml";
    
    File file = new File(currentLocalPath);

    PersistenceAsXml pl = new PersistenceAsXml();
    
    pl.setId("local");
    pl.setPath(p.getPath());
    pl.setSubPath(p.getSubPath());
    String aux2 = file.getName().replace(".xml", "");
    pl.setFileName(aux2);
    
    try {
      pl.fillInsaneFromFile(currentLocalPath);
    } catch (Exception e) {
      e.printStackTrace();
    }
    

    Assembler currentLocalAssembler= new FemAssembler();
//    Assembler currentLocalAssembler = new GFemAssembler();

    pl.init();
    currentLocalAssembler.setModel(pl.getModel());
    pl.getModel().addObserver(pl);
    
    pl.getModel().setLabel("-1");
    
   // Iterator<LoadCombination> itl = pl.getModel().getLoadCombinationsList().iterator();
    
   // while (itl.hasNext()) {
   //   LoadCombination loadCombination = itl.next();
   //   pl.getSolution().setLoadCombination(loadCombination);
   // }  
    
    ((CoupleGlobalLocalSimulationManager) simulationManager).setNodalForceAssembler(currentLocalAssembler);
    
    
  }
  

}
