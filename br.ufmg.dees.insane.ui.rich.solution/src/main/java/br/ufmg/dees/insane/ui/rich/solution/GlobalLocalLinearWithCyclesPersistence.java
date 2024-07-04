package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.CoupleGlobalLocalSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalLinearWithCyclesSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.Iterator;

public class GlobalLocalLinearWithCyclesPersistence {
  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalLinearWithCyclesSimulationManager";
//  static String glsmType = "CoupleGlobalLocalSimulationManager";
  static String globalSetUpType = "GlobalSetuperGfem";
  static String localSetUpType = "LocalSetuperGfem";
//  static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModeloMultidimensional\\ExemploModeloQ4\\ProblemaMisto2Arquivos";
  //static final String ROOT_PATH = "C:\\Users\\Poliana\\Documents\\DEES\\Doutorado\\Testes\\ProblemaGabi";
// static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModeloPorticoMulti\\CompletoChapaTamanho5";
  static final String ROOT_PATH = "C:\\Users\\Eu\\OneDrive\\DEES\\Doutorado\\Testes\\ModeloCompletoPlaca\\ModeloCompletoPlacaQ4\\PlacaCompletaQ4Trinca\\ChapaCompletaRefinadaSoLocalGFEMTamanho1_6";
//  static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModeloMultidimensional\\ExemploModeloQ8\\ProblemaMisto2ArquivosQ8";
//  static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModelosCilamce2022\\ModelosChapaVigaOUVigaChapa\\VigaChapa\\VigaChapaSemTrincaSemEnrYInterfaceMudancaLadoEsqEngaste2Lados";
//  static final String ROOT_PATH = "C:\\Users\\loren\\OneDrive\\DEES\\Doutorado\\Testes\\ModelosCilamce2022\\ModeloMultiDiferentesTamanhosChapa11elem\\SemTrinca\\5elementosChapaMFNmenor";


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
    GlobalLocalLinearWithCyclesPersistence smTest = new GlobalLocalLinearWithCyclesPersistence();
    smTest.prepareTest();
    smTest.simulationManager.addObserver(p);

    // // Configuring persistence
    p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());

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
    simulationManager = (GlobalLocalLinearWithCyclesSimulationManager) GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(global);
    
    if (glsmType == "CoupleGlobalLocalSimulationManager") {
      this.fillMFNModel();
    }

    // Alterar aqui:

    // Local Model properties
    simulationManager.setDivisionsNumber(3);
    simulationManager.setBoundaryInformationNumber(3); // manter=3
    simulationManager.setLocalSolverType(201); // manter = 201
    simulationManager.setGlobalSolverType(201); // manter = 201

    simulationManager.setPenaltyParameter(1E10); //  Dirichlet
//    simulationManager.setKappaParameter(0.0); //Manter = 0

    simulationManager.setMeshRefinementType("TransfiniteMapping"); // manter

    // MALHA LOCAL
    simulationManager.setAdaptiveLocalModel(false); // manter como false

    // Polígono do problema local:

    simulationManager.setLocalProblemCenterPoint(new IPoint3d(152.5, 24.0, 0.0));
    simulationManager.setLocalProblemHeight(40.0);
    simulationManager.setLocalProblemWidth(75.0);

    // NÃºmero de ciclos:

    simulationManager.setGlobalLocalCycles(1);

    // STABLE GLOBAL LOCAL ENRICHMENT:
    simulationManager.setStableGlobalLocalEnrichment(false);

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
    simulationManager.setLocalEnrichmentsList(enrichList);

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
   * @throws Exception 
   */
  public void fillGlobalModel() throws Exception {

    System.out.println("START!");
    long startTime = System.currentTimeMillis();

    // Getting input file
    File dir = new File(ROOT_PATH + SUB_PATH);
 //   simulationManager.setGlobalPath(ROOT_PATH + SUB_PATH);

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

