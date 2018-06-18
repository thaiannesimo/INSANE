package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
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
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.globallocal.GfemParametricNotNestedIntegration;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.globallocal.GfemPhysicallyNonLinearNotNestedIntegration;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem2;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalLinearWithCyclesSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalPhyssicallyNonLinearTesteLarissa;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.io.File;
import java.util.ArrayList;

/**
 * This class test the not nested integration to global local problem non linear.
 * 
 * @author Larissa Novelli
 *
 */
public class GlobalLocalNonLinearTeste {

  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  /**
   * Key to change the GLSM object and avoid the need of commenting the code every time. TRUE =
   * GlobalLocalLinearWithCyclesSimulationManager FALSE = GlobalLocalLinearSimulationManager
   */
  static boolean isWithCycles = false;
  static String glsmType = "";
  static String globalSetUpType = "";
  static String localSetUpType = "";
  // ---------------------------------------------------------------------

  // # TEST CLASS ATTRIBUTES #

  /** GlobalLocalDataManager. */
  GlobalLocalDataManager gldm = new GlobalLocalDataManager();

  /** GlobalLocalSimulationManager. */
  GlobalLocalSimulationManager glsm;

  /** Manually filled global Model. */
  GFemModel global;

  /** The local model. */
  GFemModel local;

  // # END TEST CLASS ATTRIBUTES #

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

    GlobalLocalNonLinearTeste setuperTest = new GlobalLocalNonLinearTeste();

    // Escolher entre análise linear ou não linear
    glsmType = GlobalLocalPhyssicallyNonLinearTesteLarissa.class.getSimpleName();
    // glsmType = GlobalLocalLinearNotNestedIntegration.class.getSimpleName();
    setuperTest.prepareTest();
    // The persistence
    PersistenceAsXml p = new PersistenceAsXml();
    // Configuring persistence
    setuperTest.glsm.addObserver(p);
    String path = System.getProperty("user.home") + File.separator + "InsaneSimulations";
    p.setPath(path);
    p.setModel(setuperTest.glsm.getGlobalLocalDataManager().getGlobalModel());
    p.getModel().addObserver(p);
    p.setSolution(setuperTest.glsm.getGlobalSolution());

    // Setei o datamanager na persistencia
    p.setGlobalLocaldataManager(setuperTest.glsm.getGlobalLocalDataManager());

    setuperTest.testGlobalLocalNotNestedIntegration();
  }

  // # TEST CLASS METHODS #

  /**
   * Sets up the Insane models for tests.
   */
  public void prepareTest() {

    ArrayList<Model> localModelsList = new ArrayList<Model>();
    localModelsList.add(this.fillLocalModelPainel());

    Model globalModel = this.fillGlobalModelPainel();

    // Lembrar que mudei para Gfem2
    globalSetUpType = GlobalSetuperGfem2.class.getSimpleName();
    localSetUpType = LocalSetuperGfem.class.getSimpleName();

    // Escolher entre análise linear ou não linear
    // glsm = GlobalLocalLinearNotNestedIntegration.createInstance(glsmType, globalSetUpType,
    // localSetUpType);
    glsm = GlobalLocalPhyssicallyNonLinearTesteLarissa.createInstance(glsmType, globalSetUpType, localSetUpType);

    if (glsm instanceof GlobalLocalLinearWithCyclesSimulationManager) {
      glsm.setGlobalLocalCycles(4);
    }
    glsm.getGlobalLocalDataManager().setGlobalModel(globalModel);
    glsm.getGlobalLocalDataManager().setLocalModelsList(localModelsList);

    // Para o local aninhado
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm1l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm2l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm3l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm4l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));

    // Para o local nao aninhado
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm1l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm2l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm3l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm4l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm5l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm6l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm7l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm8l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));

    // Para o local samuel
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm1l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm2l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));

    // Para o local samuel refinado
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm1l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm2l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm3l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm4l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm5l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm6l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm7l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm8l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));

    // Para o local traction refinado
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm1l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm2l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm3l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm2"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm4l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm5l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm6l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm7l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
    // glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm8l").setElementValues("GLOBAL_ELEMENT",
    // glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));

    // Para o local painel
    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm1l").setElementValues("GLOBAL_ELEMENT",
        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm2l").setElementValues("GLOBAL_ELEMENT",
        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm4"));
    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm3l").setElementValues("GLOBAL_ELEMENT",
        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm4l").setElementValues("GLOBAL_ELEMENT",
        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));
    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm5l").setElementValues("GLOBAL_ELEMENT",
        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm8"));
    
    // Para o local painel refinado
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm1l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm2l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm3l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm4"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm4l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm4"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm5l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm6l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm3"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm7l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm4"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm8l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm4"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm9l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm10l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm11l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm12l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm13l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm8"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm14l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm8"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm15l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm16l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm6"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm17l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm18l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm7"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm19l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm8"));
//    glsm.getGlobalLocalDataManager().getLocalModelsList().get(0).getElement("elm20l").setElementValues("GLOBAL_ELEMENT",
//        glsm.getGlobalLocalDataManager().getGlobalModel().getElement("elm8"));

    // SimilationManager - GlobalLocalLinearNotNestedIntegration
    glsm.setGlobalSolverType(1);
    glsm.setLocalSolverType(1);

  }

  /**
   * testGlobalLocalLinear.
   */
  public void testGlobalLocalNotNestedIntegration() {
    System.out.println("\n### testGlobalLocalNotNestedIntegration");

    glsm.execute();

  }

  /**
   * This method builds a simple global numerical model, i.e., fills the essential lists and
   * attributes of a Insane Model, to perform some tests regarding the communication between the two
   * model types of a Global-Local strategy.
   * 
   * <p>The test model is:
   * 
   * <pre>
   *  |y
   *  |
   * >11--------12--------13--------14--------15 --> 1     thick=1.0
   *  |         |         |         |         |
   *  |   e5    |   e6    |   e7    |   e8    |
   *  |         |         |         |         |
   * >6---------7---------8---------9---------10 --> 1 
   *  |         |         |         |         |
   *  |   e1    |   e2    |   e3    |   e4    |
   *  |         |         |         |         |
   * >1---------2---------3---------4---------5 ---> 1 ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillGlobalModel2() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel("Global");
    globalSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemParametricNotNestedIntegration();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(1.000000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(3.000000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(4.000000, 0.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(0.000000, 1.000000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(1.000000, 1.00000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(2.000000, 1.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(3.000000, 1.00000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(4.000000, 1.000000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(0.000000, 2.000000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(1.000000, 2.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(2.000000, 2.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(3.000000, 2.00000, 0.000000));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(4.000000, 2.000000, 0.000000));
    n15.setLabel("15");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);
    this.global.getNodesList().add(n5);
    this.global.getNodesList().add(n6);
    this.global.getNodesList().add(n7);
    this.global.getNodesList().add(n8);
    this.global.getNodesList().add(n9);
    this.global.getNodesList().add(n10);
    this.global.getNodesList().add(n11);
    this.global.getNodesList().add(n12);
    this.global.getNodesList().add(n13);
    this.global.getNodesList().add(n14);
    this.global.getNodesList().add(n15);

    // Restraints
    BooleanPointValues tt = new BooleanPointValues();
    tt.addPointValue(true);
    tt.addPointValue(true);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    BooleanPointValues tf = new BooleanPointValues();
    tf.addPointValue(true);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, tt);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, tf);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, tf);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.global.add(enrich);

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n1.setNodeValues(Node.SCALING_FACTOR, dpv);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n5.setNodeValues(Node.SCALING_FACTOR, dpv);
    n6.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n10.setNodeValues(Node.SCALING_FACTOR, dpv);
    n11.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);
    n15.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.global.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("DEG_MODEL");
    this.global.getDegenerationsList().add(deg);

    // GlobalLocalDegeneration deg2 = new GlobalLocalDegeneration();
    // deg2.setThickness(1.0);
    // deg2.setMaterial(mat);
    // deg2.setOriginalLabel("DEG_MODEL");
    // deg2.setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT,
    // local.getElement("elm1l"));
    // this.global.getDegenerationsList().add(deg2);
    //
    // GlobalLocalDegeneration deg3 = new GlobalLocalDegeneration();
    // deg3.setThickness(1.0);
    // deg3.setMaterial(mat);
    // deg3.setOriginalLabel("DEG_MODEL");
    // deg3.setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT,
    // local.getElement("elm2l"));
    // this.global.getDegenerationsList().add(deg3);
    //
    // GlobalLocalDegeneration deg6 = new GlobalLocalDegeneration();
    // deg6.setThickness(1.0);
    // deg6.setMaterial(mat);
    // deg6.setOriginalLabel("DEG_MODEL");
    // deg6.setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT,
    // local.getElement("elm3l"));
    // this.global.getDegenerationsList().add(deg6);
    //
    // GlobalLocalDegeneration deg7 = new GlobalLocalDegeneration();
    // deg7.setThickness(1.0);
    // deg7.setMaterial(mat);
    // deg7.setOriginalLabel("DEG_MODEL");
    // deg7.setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT,
    // local.getElement("elm4l"));
    // this.global.getDegenerationsList().add(deg7);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n7));
    inc1.add(new ElementNode(n6));
    int[] io1 = { 4, 4, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1 = new GFemElement();
    elm1.setParametricElm(e1);
    elm1.setLabel("elm1");

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n8));
    inc2.add(new ElementNode(n7));
    int[] io2 = { 4, 4, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);
    elm2.setLabel("elm2");

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n9));
    inc3.add(new ElementNode(n8));
    int[] io3 = { 4, 4, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3 = new GFemElement();
    elm3.setParametricElm(e3);
    elm3.setLabel("elm3");

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n4));
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n10));
    inc4.add(new ElementNode(n9));
    int[] io4 = { 4, 4, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4 = new GFemElement();
    elm4.setParametricElm(e4);
    elm4.setLabel("elm4");

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n6));
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n12));
    inc5.add(new ElementNode(n11));
    int[] io5 = { 4, 4, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e5.addDegeneration(deg);
    // e5.init();
    GFemElement elm5 = new GFemElement();
    elm5.setParametricElm(e5);
    elm5.setLabel("elm5");

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n7));
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n13));
    inc6.add(new ElementNode(n12));
    int[] io6 = { 4, 4, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e6.addDegeneration(deg);
    // e6.init();
    GFemElement elm6 = new GFemElement();
    elm6.setParametricElm(e6);
    elm6.setLabel("elm6");

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n8));
    inc7.add(new ElementNode(n9));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 4, 4, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e7.addDegeneration(deg);
    // e7.init();
    GFemElement elm7 = new GFemElement();
    elm7.setParametricElm(e7);
    elm7.setLabel("elm7");

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n9));
    inc8.add(new ElementNode(n10));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 4, 4, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e8.addDegeneration(deg);
    // e8.init();
    GFemElement elm8 = new GFemElement();
    elm8.setParametricElm(e8);
    elm8.setLabel("elm8");

    this.global.getElementsList().add(elm1);
    this.global.getElementsList().add(elm2);
    this.global.getElementsList().add(elm3);
    this.global.getElementsList().add(elm4);
    this.global.getElementsList().add(elm5);
    this.global.getElementsList().add(elm6);
    this.global.getElementsList().add(elm7);
    this.global.getElementsList().add(elm8);

    // Loadings
    FemLoading load = new FemLoading();

    load.setLabel("load");
    DoublePointValues dpv1 = new DoublePointValues();
    dpv1.addPointValue(1.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    load.setNodalValues(n5, dpv1);
    load.setNodalValues(n10, dpv1);
    load.setNodalValues(n15, dpv1);
    this.global.add(load);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.global.getLoadingList().add(load);
    this.global.getLoadCombinationsList().add(lcomb);

    this.gldm.setGlobalModel(this.global);

    return this.global;

  } // end fillGlobalModel

  /**
   * Modelo Local.
   * 
   * <pre>
   *  |y
   *  |
   * >|        12--------13--------14
   *  |         |         |         |        
   *  |         |   e6    |   e7    |   
   *  |         |         |         |        
   * >|         7---------8---------9 
   *  |         |         |         |        
   *  |         |   e2    |   e3    |  
   *  |         |         |         |      
   *  |-------- 2---------3---------4----------- ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillLocalModel2() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemParametricNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n2 = new Node(new IPoint3d(1.000000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(3.000000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n7 = new Node(new IPoint3d(1.000000, 1.00000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(2.000000, 1.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(3.000000, 1.00000, 0.000000));
    n9.setLabel("9");
    Node n12 = new Node(new IPoint3d(1.000000, 2.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(2.000000, 2.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(3.000000, 2.00000, 0.000000));
    n14.setLabel("14");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n12);
    this.local.getNodesList().add(n13);
    this.local.getNodesList().add(n14);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);

    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.local.add(enrich);

    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
    inc1.add(new ElementNode(n8));
    inc1.add(new ElementNode(n7));
    int[] io1 = { 4, 4, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg);
    // e1.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(5);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n4));
    inc2.add(new ElementNode(n9));
    inc2.add(new ElementNode(n8));
    int[] io2 = { 4, 4, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(0);
    boundaryInformation2.add(5);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n7));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n13));
    inc3.add(new ElementNode(n12));
    int[] io3 = { 4, 4, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    ArrayList<Integer> boundaryInformation3 = new ArrayList<Integer>();
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(5);
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation3);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n8));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n14));
    inc4.add(new ElementNode(n13));
    int[] io4 = { 4, 4, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    ArrayList<Integer> boundaryInformation4 = new ArrayList<Integer>();
    boundaryInformation4.add(0);
    boundaryInformation4.add(5);
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation4);
    elm4l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel

  /**
   * This method builds a simple global numerical model, i.e., fills the essential lists and
   * attributes of a Insane Model, to perform some tests regarding the communication between the two
   * model types of a Global-Local strategy.
   * 
   * <p>The test model is:
   * 
   * <pre>
   *  |y
   *  |
   * >11--------12--------13--------14--------15 --> 1     thick=1.0
   *  |         |         |         |         |
   *  |   e5    |   e6    |   e7    |   e8    |
   *  |         |         |         |         |
   * >6---------7---------8---------9---------10 --> 1 
   *  |         |         |         |         |
   *  |   e1    |   e2    |   e3    |   e4    |
   *  |         |         |         |         |
   * >1---------2---------3---------4---------5 ---> 1 ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillGlobalModel3() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel("Global");
    globalSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(1.000000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(3.000000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(4.000000, 0.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(0.000000, 1.000000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(1.000000, 1.00000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(2.000000, 1.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(3.000000, 1.00000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(4.000000, 1.000000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(0.000000, 2.000000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(1.000000, 2.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(2.000000, 2.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(3.000000, 2.00000, 0.000000));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(4.000000, 2.000000, 0.000000));
    n15.setLabel("15");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);
    this.global.getNodesList().add(n5);
    this.global.getNodesList().add(n6);
    this.global.getNodesList().add(n7);
    this.global.getNodesList().add(n8);
    this.global.getNodesList().add(n9);
    this.global.getNodesList().add(n10);
    this.global.getNodesList().add(n11);
    this.global.getNodesList().add(n12);
    this.global.getNodesList().add(n13);
    this.global.getNodesList().add(n14);
    this.global.getNodesList().add(n15);

    // Restraints
    BooleanPointValues tt = new BooleanPointValues();
    tt.addPointValue(true);
    tt.addPointValue(true);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    BooleanPointValues tf = new BooleanPointValues();
    tf.addPointValue(true);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, tt);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, tf);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, tf);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.global.add(enrich);

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n1.setNodeValues(Node.SCALING_FACTOR, dpv);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n5.setNodeValues(Node.SCALING_FACTOR, dpv);
    n6.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n10.setNodeValues(Node.SCALING_FACTOR, dpv);
    n11.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);
    n15.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.global.getMaterialsList().add(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("DEG_MODEL");
    this.global.getDegenerationsList().add(deg);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n7));
    inc1.add(new ElementNode(n6));
    int[] io1 = { 4, 4, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1 = new GFemElement();
    elm1.setParametricElm(e1);
    elm1.setLabel("elm1");

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n8));
    inc2.add(new ElementNode(n7));
    int[] io2 = { 4, 4, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);
    elm2.setLabel("elm2");

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n9));
    inc3.add(new ElementNode(n8));
    int[] io3 = { 4, 4, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3 = new GFemElement();
    elm3.setParametricElm(e3);
    elm3.setLabel("elm3");

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n4));
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n10));
    inc4.add(new ElementNode(n9));
    int[] io4 = { 4, 4, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    // e3.init();
    GFemElement elm4 = new GFemElement();
    elm4.setParametricElm(e4);
    elm4.setLabel("elm4");

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n6));
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n12));
    inc5.add(new ElementNode(n11));
    int[] io5 = { 4, 4, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e5.addDegeneration(deg);
    // e3.init();
    GFemElement elm5 = new GFemElement();
    elm5.setParametricElm(e5);
    elm5.setLabel("elm5");

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n7));
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n13));
    inc6.add(new ElementNode(n12));
    int[] io6 = { 4, 4, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e6.addDegeneration(deg);
    // e3.init();
    GFemElement elm6 = new GFemElement();
    elm6.setParametricElm(e6);
    elm6.setLabel("elm6");

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n8));
    inc7.add(new ElementNode(n9));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 4, 4, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e7.addDegeneration(deg);
    // e3.init();
    GFemElement elm7 = new GFemElement();
    elm7.setParametricElm(e7);
    elm7.setLabel("elm7");

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n9));
    inc8.add(new ElementNode(n10));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 4, 4, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e8.addDegeneration(deg);
    // e3.init();
    GFemElement elm8 = new GFemElement();
    elm8.setParametricElm(e8);
    elm8.setLabel("elm8");

    this.global.getElementsList().add(elm1);
    this.global.getElementsList().add(elm2);
    this.global.getElementsList().add(elm3);
    this.global.getElementsList().add(elm4);
    this.global.getElementsList().add(elm5);
    this.global.getElementsList().add(elm6);
    this.global.getElementsList().add(elm7);
    this.global.getElementsList().add(elm8);

    // Loadings
    FemLoading load = new FemLoading();

    load.setLabel("load");
    DoublePointValues dpv1 = new DoublePointValues();
    dpv1.addPointValue(1.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    load.setNodalValues(n5, dpv1);
    load.setNodalValues(n10, dpv1);
    load.setNodalValues(n15, dpv1);
    this.global.add(load);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.global.getLoadingList().add(load);
    this.global.getLoadCombinationsList().add(lcomb);

    this.gldm.setGlobalModel(this.global);

    return this.global;

  } // end fillGlobalModel

  /**
   * Modelo Local.
   * 
   * <pre>
   *  |y
   *  |
   * >|        12--------13--------14
   *  |         |         |         |        
   *  |         |   e6    |   e7    |   
   *  |         |         |         |        
   * >|         7---------8---------9 
   *  |         |         |         |        
   *  |         |   e2    |   e3    |  
   *  |         |         |         |      
   *  |-------- 2---------3---------4----------- ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillLocalModel3() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n2 = new Node(new IPoint3d(1.000000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(3.000000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n7 = new Node(new IPoint3d(1.000000, 1.00000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(2.000000, 1.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(3.000000, 1.00000, 0.000000));
    n9.setLabel("9");
    Node n12 = new Node(new IPoint3d(1.000000, 2.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(2.000000, 2.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(3.000000, 2.00000, 0.000000));
    n14.setLabel("14");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n12);
    this.local.getNodesList().add(n13);
    this.local.getNodesList().add(n14);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);

    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.local.add(enrich);

    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
    inc1.add(new ElementNode(n8));
    inc1.add(new ElementNode(n7));
    int[] io1 = { 4, 4, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg);
    // e2.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(5);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n4));
    inc2.add(new ElementNode(n9));
    inc2.add(new ElementNode(n8));
    int[] io2 = { 4, 4, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    // e3.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(0);
    boundaryInformation2.add(5);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n7));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n13));
    inc3.add(new ElementNode(n12));
    int[] io3 = { 4, 4, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    ArrayList<Integer> boundaryInformation3 = new ArrayList<Integer>();
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(5);
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation3);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n8));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n14));
    inc4.add(new ElementNode(n13));
    int[] io4 = { 4, 4, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    // e3.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    ArrayList<Integer> boundaryInformation4 = new ArrayList<Integer>();
    boundaryInformation4.add(0);
    boundaryInformation4.add(5);
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation4);
    elm4l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel

  /**
   * This method builds a simple global numerical model, i.e., fills the essential lists and
   * attributes of a Insane Model, to perform some tests regarding the communication between the two
   * model types of a Global-Local strategy.
   * 
   * <p>The test model is:
   * 
   * <pre>
   *  |y
   *  |
   * >11--------12--------13--------14--------15 --> 1     thick=1.0
   *  |         |         |         |         |
   *  |   e5    |   e6    |   e7    |   e8    |
   *  |         |         |         |         |
   * >6---------7---------8---------9---------10 --> 1 
   *  |         |         |         |         |
   *  |   e1    |   e2    |   e3    |   e4    |
   *  |         |         |         |         |
   * >1---------2---------3---------4---------5 ---> 1 ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillNewGlobalModel2() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel("Global");
    globalSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(1.000000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(3.000000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(4.000000, 0.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(0.000000, 1.000000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(1.000000, 1.00000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(2.000000, 1.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(3.000000, 1.00000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(4.000000, 1.000000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(0.000000, 2.000000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(1.000000, 2.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(2.000000, 2.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(3.000000, 2.00000, 0.000000));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(4.000000, 2.000000, 0.000000));
    n15.setLabel("15");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);
    this.global.getNodesList().add(n5);
    this.global.getNodesList().add(n6);
    this.global.getNodesList().add(n7);
    this.global.getNodesList().add(n8);
    this.global.getNodesList().add(n9);
    this.global.getNodesList().add(n10);
    this.global.getNodesList().add(n11);
    this.global.getNodesList().add(n12);
    this.global.getNodesList().add(n13);
    this.global.getNodesList().add(n14);
    this.global.getNodesList().add(n15);

    // Restraints
    BooleanPointValues tt = new BooleanPointValues();
    tt.addPointValue(true);
    tt.addPointValue(true);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    BooleanPointValues tf = new BooleanPointValues();
    tf.addPointValue(true);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, tt);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, tf);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, tf);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.global.add(enrich);

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n1.setNodeValues(Node.SCALING_FACTOR, dpv);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n5.setNodeValues(Node.SCALING_FACTOR, dpv);
    n6.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n10.setNodeValues(Node.SCALING_FACTOR, dpv);
    n11.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);
    n15.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.global.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("DEG_MODEL");
    this.global.getDegenerationsList().add(deg);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n7));
    inc1.add(new ElementNode(n6));
    int[] io1 = { 4, 4, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1 = new GFemElement();
    elm1.setParametricElm(e1);
    elm1.setLabel("elm1");

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n8));
    inc2.add(new ElementNode(n7));
    int[] io2 = { 4, 4, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);
    elm2.setLabel("elm2");

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n9));
    inc3.add(new ElementNode(n8));
    int[] io3 = { 4, 4, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3 = new GFemElement();
    elm3.setParametricElm(e3);
    elm3.setLabel("elm3");

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n4));
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n10));
    inc4.add(new ElementNode(n9));
    int[] io4 = { 4, 4, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4 = new GFemElement();
    elm4.setParametricElm(e4);
    elm4.setLabel("elm4");

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n6));
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n12));
    inc5.add(new ElementNode(n11));
    int[] io5 = { 4, 4, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e5.addDegeneration(deg);
    // e5.init();
    GFemElement elm5 = new GFemElement();
    elm5.setParametricElm(e5);
    elm5.setLabel("elm5");

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n7));
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n13));
    inc6.add(new ElementNode(n12));
    int[] io6 = { 4, 4, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e6.addDegeneration(deg);
    // e6.init();
    GFemElement elm6 = new GFemElement();
    elm6.setParametricElm(e6);
    elm6.setLabel("elm6");

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n8));
    inc7.add(new ElementNode(n9));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 4, 4, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e7.addDegeneration(deg);
    // e7.init();
    GFemElement elm7 = new GFemElement();
    elm7.setParametricElm(e7);
    elm7.setLabel("elm7");

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n9));
    inc8.add(new ElementNode(n10));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 4, 4, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e8.addDegeneration(deg);
    // e8.init();
    GFemElement elm8 = new GFemElement();
    elm8.setParametricElm(e8);
    elm8.setLabel("elm8");

    this.global.getElementsList().add(elm1);
    this.global.getElementsList().add(elm2);
    this.global.getElementsList().add(elm3);
    this.global.getElementsList().add(elm4);
    this.global.getElementsList().add(elm5);
    this.global.getElementsList().add(elm6);
    this.global.getElementsList().add(elm7);
    this.global.getElementsList().add(elm8);

    // Loadings
    FemLoading load = new FemLoading();

    load.setLabel("load");
    DoublePointValues dpv1 = new DoublePointValues();
    dpv1.addPointValue(1.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    load.setNodalValues(n5, dpv1);
    load.setNodalValues(n10, dpv1);
    load.setNodalValues(n15, dpv1);
    this.global.add(load);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.global.getLoadingList().add(load);
    this.global.getLoadCombinationsList().add(lcomb);

    this.gldm.setGlobalModel(this.global);

    return this.global;

  } // end fillGlobalModel

  /**
   * Modelo Local.
   * 
   */
  public Model fillNewLocalModel2() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemParametricNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n1 = new Node(new IPoint3d(1.500000, 0.00000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(2.000000, 0.000000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2.500000, 0.00000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(1.500000, 0.50000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(2.000000, 0.500000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(2.500000, 0.50000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(1.500000, 1.00000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(2.000000, 1.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(2.500000, 1.0000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(1.500000, 1.50000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(2.000000, 1.500000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(2.500000, 1.50000, 0.000000));
    n12.setLabel("13");
    Node n13 = new Node(new IPoint3d(1.500000, 2.0000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(2.000000, 2.00000, 0.000000));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(2.500000, 2.0000, 0.000000));
    n15.setLabel("15");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n1);
    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n5);
    this.local.getNodesList().add(n6);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n10);
    this.local.getNodesList().add(n11);
    this.local.getNodesList().add(n12);
    this.local.getNodesList().add(n13);
    this.local.getNodesList().add(n14);
    this.local.getNodesList().add(n15);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, ff);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.local.add(enrich);

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n1.setNodeValues(Node.SCALING_FACTOR, dpv);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n5.setNodeValues(Node.SCALING_FACTOR, dpv);
    n6.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n10.setNodeValues(Node.SCALING_FACTOR, dpv);
    n11.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);
    n15.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n5));
    inc1.add(new ElementNode(n4));
    int[] io1 = { 4, 4, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg);
    // e1.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(5);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n5));
    int[] io2 = { 4, 4, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(0);
    boundaryInformation2.add(5);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n7));
    int[] io3 = { 4, 4, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n8));
    int[] io4 = { 4, 4, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm4l.setElementValues("kappaParameter", 1E4);

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n8));
    inc5.add(new ElementNode(n11));
    inc5.add(new ElementNode(n10));
    int[] io5 = { 4, 4, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e5.addDegeneration(deg);
    // e5.init();
    GFemElement elm5l = new GFemElement();
    elm5l.setParametricElm(e5);
    elm5l.setLabel("elm5l");
    elm5l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm5l.setElementValues("kappaParameter", 1E4);

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n9));
    inc6.add(new ElementNode(n12));
    inc6.add(new ElementNode(n11));
    int[] io6 = { 4, 4, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e6.addDegeneration(deg);
    // e6.init();
    GFemElement elm6l = new GFemElement();
    elm6l.setParametricElm(e6);
    elm6l.setLabel("elm6l");
    elm6l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm6l.setElementValues("kappaParameter", 1E4);

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n10));
    inc7.add(new ElementNode(n11));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 4, 4, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e7.addDegeneration(deg);
    // e7.init();
    GFemElement elm7l = new GFemElement();
    elm7l.setParametricElm(e7);
    elm7l.setLabel("elm7l");
    elm7l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm7l.setElementValues("kappaParameter", 1E4);

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n11));
    inc8.add(new ElementNode(n12));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 4, 4, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e8.addDegeneration(deg);
    // e8.init();
    GFemElement elm8l = new GFemElement();
    elm8l.setParametricElm(e8);
    elm8l.setLabel("elm8l");
    elm8l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm8l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);
    this.local.getElementsList().add(elm5l);
    this.local.getElementsList().add(elm6l);
    this.local.getElementsList().add(elm7l);
    this.local.getElementsList().add(elm8l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel

  /**
   * This method builds a simple global numerical model, i.e., fills the essential lists and
   * attributes of a Insane Model, to perform some tests regarding the communication between the two
   * model types of a Global-Local strategy.
   * 
   * <p>The test model is:
   * 
   * <pre>
   *  |y
   *  |
   * >11--------12--------13--------14--------15 --> 1     thick=1.0
   *  |         |         |         |         |
   *  |   e5    |   e6    |   e7    |   e8    |
   *  |         |         |         |         |
   * >6---------7---------8---------9---------10 --> 1 
   *  |         |         |         |         |
   *  |   e1    |   e2    |   e3    |   e4    |
   *  |         |         |         |         |
   * >1---------2---------3---------4---------5 ---> 1 ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillGlobalModel2NonLinear() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel("Global");
    globalSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(1.000000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(3.000000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(4.000000, 0.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(0.000000, 1.000000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(1.000000, 1.00000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(2.000000, 1.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(3.000000, 1.00000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(4.000000, 1.000000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(0.000000, 2.000000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(1.000000, 2.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(2.000000, 2.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(3.000000, 2.00000, 0.000000));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(4.000000, 2.000000, 0.000000));
    n15.setLabel("15");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);
    this.global.getNodesList().add(n5);
    this.global.getNodesList().add(n6);
    this.global.getNodesList().add(n7);
    this.global.getNodesList().add(n8);
    this.global.getNodesList().add(n9);
    this.global.getNodesList().add(n10);
    this.global.getNodesList().add(n11);
    this.global.getNodesList().add(n12);
    this.global.getNodesList().add(n13);
    this.global.getNodesList().add(n14);
    this.global.getNodesList().add(n15);

    // Restraints
    BooleanPointValues tt = new BooleanPointValues();
    tt.addPointValue(true);
    tt.addPointValue(true);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    BooleanPointValues tf = new BooleanPointValues();
    tf.addPointValue(true);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, tt);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, tf);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, tf);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.global.add(enrich);

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n1.setNodeValues(Node.SCALING_FACTOR, dpv);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n5.setNodeValues(Node.SCALING_FACTOR, dpv);
    n6.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n10.setNodeValues(Node.SCALING_FACTOR, dpv);
    n11.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);
    n15.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.global.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("DEG_MODEL");
    this.global.getDegenerationsList().add(deg);

    // GlobalLocalDegeneration deg2 = new GlobalLocalDegeneration();
    // deg2.setThickness(1.0);
    // deg2.setMaterial(mat);
    // deg2.setOriginalLabel("DEG_MODEL");
    // deg2.setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT,
    // local.getElement("elm1l"));
    // this.global.getDegenerationsList().add(deg2);
    //
    // GlobalLocalDegeneration deg3 = new GlobalLocalDegeneration();
    // deg3.setThickness(1.0);
    // deg3.setMaterial(mat);
    // deg3.setOriginalLabel("DEG_MODEL");
    // deg3.setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT,
    // local.getElement("elm2l"));
    // this.global.getDegenerationsList().add(deg3);
    //
    // GlobalLocalDegeneration deg6 = new GlobalLocalDegeneration();
    // deg6.setThickness(1.0);
    // deg6.setMaterial(mat);
    // deg6.setOriginalLabel("DEG_MODEL");
    // deg6.setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT,
    // local.getElement("elm3l"));
    // this.global.getDegenerationsList().add(deg6);
    //
    // GlobalLocalDegeneration deg7 = new GlobalLocalDegeneration();
    // deg7.setThickness(1.0);
    // deg7.setMaterial(mat);
    // deg7.setOriginalLabel("DEG_MODEL");
    // deg7.setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT,
    // local.getElement("elm4l"));
    // this.global.getDegenerationsList().add(deg7);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n7));
    inc1.add(new ElementNode(n6));
    int[] io1 = { 4, 4, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1 = new GFemElement();
    elm1.setParametricElm(e1);
    elm1.setLabel("elm1");

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n8));
    inc2.add(new ElementNode(n7));
    int[] io2 = { 4, 4, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);
    elm2.setLabel("elm2");

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n9));
    inc3.add(new ElementNode(n8));
    int[] io3 = { 4, 4, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3 = new GFemElement();
    elm3.setParametricElm(e3);
    elm3.setLabel("elm3");

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n4));
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n10));
    inc4.add(new ElementNode(n9));
    int[] io4 = { 4, 4, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4 = new GFemElement();
    elm4.setParametricElm(e4);
    elm4.setLabel("elm4");

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n6));
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n12));
    inc5.add(new ElementNode(n11));
    int[] io5 = { 4, 4, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e5.addDegeneration(deg);
    // e5.init();
    GFemElement elm5 = new GFemElement();
    elm5.setParametricElm(e5);
    elm5.setLabel("elm5");

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n7));
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n13));
    inc6.add(new ElementNode(n12));
    int[] io6 = { 4, 4, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e6.addDegeneration(deg);
    // e6.init();
    GFemElement elm6 = new GFemElement();
    elm6.setParametricElm(e6);
    elm6.setLabel("elm6");

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n8));
    inc7.add(new ElementNode(n9));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 4, 4, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e7.addDegeneration(deg);
    // e7.init();
    GFemElement elm7 = new GFemElement();
    elm7.setParametricElm(e7);
    elm7.setLabel("elm7");

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n9));
    inc8.add(new ElementNode(n10));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 4, 4, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e8.addDegeneration(deg);
    // e8.init();
    GFemElement elm8 = new GFemElement();
    elm8.setParametricElm(e8);
    elm8.setLabel("elm8");

    this.global.getElementsList().add(elm1);
    this.global.getElementsList().add(elm2);
    this.global.getElementsList().add(elm3);
    this.global.getElementsList().add(elm4);
    this.global.getElementsList().add(elm5);
    this.global.getElementsList().add(elm6);
    this.global.getElementsList().add(elm7);
    this.global.getElementsList().add(elm8);

    // Loadings
    FemLoading load = new FemLoading();

    load.setLabel("load");
    DoublePointValues dpv1 = new DoublePointValues();
    dpv1.addPointValue(1.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    load.setNodalValues(n5, dpv1);
    load.setNodalValues(n10, dpv1);
    load.setNodalValues(n15, dpv1);
    this.global.add(load);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(true);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.global.getLoadingList().add(load);
    this.global.getLoadCombinationsList().add(lcomb);

    this.gldm.setGlobalModel(this.global);

    return this.global;

  } // end fillGlobalModel

  /**
   * Modelo Local.
   * 
   * <pre>
   *  |y
   *  |
   * >|        12--------13--------14
   *  |         |         |         |        
   *  |         |   e6    |   e7    |   
   *  |         |         |         |        
   * >|         7---------8---------9 
   *  |         |         |         |        
   *  |         |   e2    |   e3    |  
   *  |         |         |         |      
   *  |-------- 2---------3---------4----------- ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillLocalModel2NonLinear() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n2 = new Node(new IPoint3d(1.000000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(3.000000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n7 = new Node(new IPoint3d(1.000000, 1.00000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(2.000000, 1.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(3.000000, 1.00000, 0.000000));
    n9.setLabel("9");
    Node n12 = new Node(new IPoint3d(1.000000, 2.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(2.000000, 2.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(3.000000, 2.00000, 0.000000));
    n14.setLabel("14");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n12);
    this.local.getNodesList().add(n13);
    this.local.getNodesList().add(n14);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);

    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.local.add(enrich);

    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
    inc1.add(new ElementNode(n8));
    inc1.add(new ElementNode(n7));
    int[] io1 = { 4, 4, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg);
    // e1.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(5);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n4));
    inc2.add(new ElementNode(n9));
    inc2.add(new ElementNode(n8));
    int[] io2 = { 4, 4, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(0);
    boundaryInformation2.add(5);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n7));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n13));
    inc3.add(new ElementNode(n12));
    int[] io3 = { 4, 4, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    ArrayList<Integer> boundaryInformation3 = new ArrayList<Integer>();
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(5);
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation3);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n8));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n14));
    inc4.add(new ElementNode(n13));
    int[] io4 = { 4, 4, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    ArrayList<Integer> boundaryInformation4 = new ArrayList<Integer>();
    boundaryInformation4.add(0);
    boundaryInformation4.add(5);
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation4);
    elm4l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel

  /**
   * This method builds a simple global numerical model, i.e., fills the essential lists and
   * attributes of a Insane Model, to perform some tests regarding the communication between the two
   * model types of a Global-Local strategy.
   * 
   * <p>The test model is:
   * 
   * <pre>
   *  |y                  |  1 MN
   *  |                   v
   *  11--------12--------13--------14--------15     thick=1.0
   *  |         |         |         |         |
   *  |   e5    |   e6    |   e7    |   e8    |
   *  |         |         |         |         |
   *  6---------7---------8---------9---------10 
   *  |         |         |         |         |
   *  |   e1    |   e2    |   e3    |   e4    |
   *  |         |         |         |         |
   *  1---------2---------3---------4---------5  ____x 
   *  ^                                       ^
   * </pre>
   * 
   */
  public Model fillGlobalModelSamuel() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel("Global");
    globalSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(1.500000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(3.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(4.500000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(6.000000, 0.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(0.000000, 0.500000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(1.500000, 0.50000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(3.000000, 0.500000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(4.500000, 0.50000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(6.000000, 0.500000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(0.000000, 1.000000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(1.500000, 1.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(3.000000, 1.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(4.500000, 1.00000, 0.000000));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(6.000000, 1.000000, 0.000000));
    n15.setLabel("15");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);
    this.global.getNodesList().add(n5);
    this.global.getNodesList().add(n6);
    this.global.getNodesList().add(n7);
    this.global.getNodesList().add(n8);
    this.global.getNodesList().add(n9);
    this.global.getNodesList().add(n10);
    this.global.getNodesList().add(n11);
    this.global.getNodesList().add(n12);
    this.global.getNodesList().add(n13);
    this.global.getNodesList().add(n14);
    this.global.getNodesList().add(n15);

    // Restraints
    BooleanPointValues tt = new BooleanPointValues();
    tt.addPointValue(true);
    tt.addPointValue(true);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    tt.addPointValue(false);
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    BooleanPointValues ft = new BooleanPointValues();
    ft.addPointValue(false);
    ft.addPointValue(true);
    ft.addPointValue(false);
    ft.addPointValue(false);
    ft.addPointValue(false);
    ft.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, tt);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ft);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.global.add(enrich);

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n1.setNodeValues(Node.SCALING_FACTOR, dpv);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n5.setNodeValues(Node.SCALING_FACTOR, dpv);
    n6.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n10.setNodeValues(Node.SCALING_FACTOR, dpv);
    n11.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);
    n15.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("FmbmCarreira");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.2);
    mat.setMaterialValues(Concrete.F_C, 20);
    mat.setMaterialValues(Concrete.F_T, 2);
    mat.setMaterialValues(Concrete.E_C, 0.002);
    mat.setMaterialValues(Concrete.E_T, 0.00016);
    mat.setMaterialValues(Concrete.E0, 25000);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.05);
    this.global.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(0.5);
    deg.setMaterial(mat);
    deg.setOriginalLabel("DEG_MODEL");
    this.global.getDegenerationsList().add(deg);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n7));
    inc1.add(new ElementNode(n6));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1 = new GFemElement();
    elm1.setParametricElm(e1);
    elm1.setLabel("elm1");

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n8));
    inc2.add(new ElementNode(n7));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);
    elm2.setLabel("elm2");

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n9));
    inc3.add(new ElementNode(n8));
    int[] io3 = { 2, 2, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3 = new GFemElement();
    elm3.setParametricElm(e3);
    elm3.setLabel("elm3");

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n4));
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n10));
    inc4.add(new ElementNode(n9));
    int[] io4 = { 2, 2, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4 = new GFemElement();
    elm4.setParametricElm(e4);
    elm4.setLabel("elm4");

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n6));
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n12));
    inc5.add(new ElementNode(n11));
    int[] io5 = { 2, 2, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e5.addDegeneration(deg);
    // e5.init();
    GFemElement elm5 = new GFemElement();
    elm5.setParametricElm(e5);
    elm5.setLabel("elm5");

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n7));
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n13));
    inc6.add(new ElementNode(n12));
    int[] io6 = { 2, 2, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e6.addDegeneration(deg);
    // e6.init();
    GFemElement elm6 = new GFemElement();
    elm6.setParametricElm(e6);
    elm6.setLabel("elm6");

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n8));
    inc7.add(new ElementNode(n9));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 2, 2, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e7.addDegeneration(deg);
    // e7.init();
    GFemElement elm7 = new GFemElement();
    elm7.setParametricElm(e7);
    elm7.setLabel("elm7");

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n9));
    inc8.add(new ElementNode(n10));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 2, 2, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e8.addDegeneration(deg);
    // e8.init();
    GFemElement elm8 = new GFemElement();
    elm8.setParametricElm(e8);
    elm8.setLabel("elm8");

    this.global.getElementsList().add(elm1);
    this.global.getElementsList().add(elm2);
    this.global.getElementsList().add(elm3);
    this.global.getElementsList().add(elm4);
    this.global.getElementsList().add(elm5);
    this.global.getElementsList().add(elm6);
    this.global.getElementsList().add(elm7);
    this.global.getElementsList().add(elm8);

    // Loadings
    FemLoading load = new FemLoading();

    load.setLabel("load");
    DoublePointValues dpv1 = new DoublePointValues();
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(-1.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    load.setNodalValues(n13, dpv1);
    this.global.add(load);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(true);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.global.getLoadingList().add(load);
    this.global.getLoadCombinationsList().add(lcomb);

    this.gldm.setGlobalModel(this.global);

    return this.global;

  } // end fillGlobalModel

  /**
   * Modelo Local.
   * 
   * <pre>
   *  |y
   *  |
   * >|        
   *  |            
   *  |          
   *  |               
   * >|         7---------8---------9 
   *  |         |         |         |        
   *  |         |   e1    |   e2    |  
   *  |         |         |         |      
   *  |-------- 2---------3---------4----------- ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillLocalModelSamuel() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n2 = new Node(new IPoint3d(1.50000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(3.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(4.500000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n7 = new Node(new IPoint3d(1.500000, 0.50000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(3.000000, 0.500000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(4.500000, 0.50000, 0.000000));
    n9.setLabel("9");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);

    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.local.add(enrich);

    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("FmbmCarreira");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.2);
    mat.setMaterialValues(Concrete.F_C, 20);
    mat.setMaterialValues(Concrete.F_T, 2);
    mat.setMaterialValues(Concrete.E_C, 0.002);
    mat.setMaterialValues(Concrete.E_T, 0.00016);
    mat.setMaterialValues(Concrete.E0, 25000);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.05);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(0.5);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
    inc1.add(new ElementNode(n8));
    inc1.add(new ElementNode(n7));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg);
    // e1.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(3);
    boundaryInformation1.add(3);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n4));
    inc2.add(new ElementNode(n9));
    inc2.add(new ElementNode(n8));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(0);
    boundaryInformation2.add(3);
    boundaryInformation2.add(3);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel

  /**
   * Modelo Local.
   * 
   * <pre>
   *  |y
   *  |
   * >|        
   *  |            
   *  |          
   *  |
   *  |         12--------13--------14
   *  |         |         |         |      
   *  |         |   e3    |   e4    |   
   *  |         |         |         |                   
   * >|         7---------8---------9 
   *  |         |         |         |        
   *  |         |   e1    |   e2    |  
   *  |         |         |         |      
   *  |-------- 2---------3---------4----------- ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillLocalModelSamuel4elm() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n2 = new Node(new IPoint3d(1.50000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(3.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(4.500000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n7 = new Node(new IPoint3d(1.500000, 0.50000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(3.000000, 0.500000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(4.500000, 0.50000, 0.000000));
    n9.setLabel("9");
    Node n12 = new Node(new IPoint3d(1.500000, 1.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(3.000000, 1.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(4.500000, 1.00000, 0.000000));
    n14.setLabel("14");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n12);
    this.local.getNodesList().add(n13);
    this.local.getNodesList().add(n14);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);

    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.local.add(enrich);

    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("FmbmCarreira");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.2);
    mat.setMaterialValues(Concrete.F_C, 20);
    mat.setMaterialValues(Concrete.F_T, 2);
    mat.setMaterialValues(Concrete.E_C, 0.002);
    mat.setMaterialValues(Concrete.E_T, 0.00016);
    mat.setMaterialValues(Concrete.E0, 25000);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.05);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(0.5);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
    inc1.add(new ElementNode(n8));
    inc1.add(new ElementNode(n7));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg);
    // e1.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(3);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n4));
    inc2.add(new ElementNode(n9));
    inc2.add(new ElementNode(n8));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(0);
    boundaryInformation2.add(3);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n7));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n13));
    inc3.add(new ElementNode(n12));
    int[] io3 = { 2, 2, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e3.addDegeneration(deg);
    // e2.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    ArrayList<Integer> boundaryInformation3 = new ArrayList<Integer>();
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(3);
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation3);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n8));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n14));
    inc4.add(new ElementNode(n13));
    int[] io4 = { 2, 2, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e4.addDegeneration(deg);
    // e2.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    ArrayList<Integer> boundaryInformation4 = new ArrayList<Integer>();
    boundaryInformation4.add(0);
    boundaryInformation4.add(3);
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation4);
    elm4l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel

  /**
   * Modelo Local.
   * 
   * <pre>
   *  |y
   *  |
   * >|        
   *  |            
   *  |          
   *  |               
   * >|         7---------8---------9 
   *  |         | e5 | e6 | e7 | e8 |        
   *  |         |----|----|----|----|  
   *  |         | e1 | e2 | e3 | e4 |      
   *  |-------- 2---------3---------4----------- ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillLocalModelSamuelRefinado() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n1 = new Node(new IPoint3d(1.500000, 0.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(2.250000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(3.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(3.750000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(4.500000, 0.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(1.500000, 0.250000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(2.250000, 0.250000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(3.000000, 0.250000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(3.750000, 0.250000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(4.500000, 0.250000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(1.500000, 0.500000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(2.250000, 0.500000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(3.000000, 0.500000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(3.750000, 0.500000, 0.000000));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(4.500000, 0.500000, 0.000000));
    n15.setLabel("15");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("e1");
    spv.addPointValue("e2");
    spv.addPointValue("e3");
    spv.addPointValue("e4");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n1);
    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n5);
    this.local.getNodesList().add(n6);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n10);
    this.local.getNodesList().add(n11);
    this.local.getNodesList().add(n12);
    this.local.getNodesList().add(n13);
    this.local.getNodesList().add(n14);
    this.local.getNodesList().add(n15);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, ff);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);

    EnrichmentType enrich = null;
    enrich = new PolynomialEnrichment();
    enrich.setLabel("poly");
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    enrich.setEnrichmentParameters(parX, parY, parZ);
    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
    enrichList.add(enrich);
    this.local.add(enrich);

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 1.0;
    dpv.addPointValue(h);
    n1.setNodeValues(Node.SCALING_FACTOR, dpv);
    n2.setNodeValues(Node.SCALING_FACTOR, dpv);
    n3.setNodeValues(Node.SCALING_FACTOR, dpv);
    n4.setNodeValues(Node.SCALING_FACTOR, dpv);
    n5.setNodeValues(Node.SCALING_FACTOR, dpv);
    n6.setNodeValues(Node.SCALING_FACTOR, dpv);
    n7.setNodeValues(Node.SCALING_FACTOR, dpv);
    n8.setNodeValues(Node.SCALING_FACTOR, dpv);
    n9.setNodeValues(Node.SCALING_FACTOR, dpv);
    n10.setNodeValues(Node.SCALING_FACTOR, dpv);
    n11.setNodeValues(Node.SCALING_FACTOR, dpv);
    n12.setNodeValues(Node.SCALING_FACTOR, dpv);
    n13.setNodeValues(Node.SCALING_FACTOR, dpv);
    n14.setNodeValues(Node.SCALING_FACTOR, dpv);
    n15.setNodeValues(Node.SCALING_FACTOR, dpv);

    // Materials
    Material mat = Material.createInstance("FmbmCarreira");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.2);
    mat.setMaterialValues(Concrete.F_C, 20);
    mat.setMaterialValues(Concrete.F_T, 2);
    mat.setMaterialValues(Concrete.E_C, 0.002);
    mat.setMaterialValues(Concrete.E_T, 0.00016);
    mat.setMaterialValues(Concrete.E0, 25000);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.05);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(0.5);
    deg.setMaterial(mat);
    deg.setOriginalLabel("DEG_MODEL");
    this.local.getDegenerationsList().add(deg);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n7));
    inc1.add(new ElementNode(n6));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(3);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n8));
    inc2.add(new ElementNode(n7));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n9));
    inc3.add(new ElementNode(n8));
    int[] io3 = { 2, 2, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    ArrayList<Integer> boundaryInformation3 = new ArrayList<Integer>();
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation3);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n4));
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n10));
    inc4.add(new ElementNode(n9));
    int[] io4 = { 2, 2, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    ArrayList<Integer> boundaryInformation4 = new ArrayList<Integer>();
    boundaryInformation4.add(0);
    boundaryInformation4.add(3);
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation4);
    elm4l.setElementValues("kappaParameter", 1E4);

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n6));
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n12));
    inc5.add(new ElementNode(n11));
    int[] io5 = { 2, 2, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e5.addDegeneration(deg);
    // e5.init();
    GFemElement elm5l = new GFemElement();
    elm5l.setParametricElm(e5);
    elm5l.setLabel("elm5l");
    ArrayList<Integer> boundaryInformation5 = new ArrayList<Integer>();
    boundaryInformation5.add(0);
    boundaryInformation5.add(3);
    boundaryInformation5.add(3);
    boundaryInformation5.add(0);
    elm5l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation5);
    elm5l.setElementValues("kappaParameter", 1E4);

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n7));
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n13));
    inc6.add(new ElementNode(n12));
    int[] io6 = { 2, 2, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e6.addDegeneration(deg);
    // e6.init();
    GFemElement elm6l = new GFemElement();
    elm6l.setParametricElm(e6);
    elm6l.setLabel("elm6l");
    ArrayList<Integer> boundaryInformation6 = new ArrayList<Integer>();
    boundaryInformation6.add(0);
    boundaryInformation6.add(0);
    boundaryInformation6.add(3);
    boundaryInformation6.add(0);
    elm6l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation6);
    elm6l.setElementValues("kappaParameter", 1E4);

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n8));
    inc7.add(new ElementNode(n9));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 2, 2, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e7.addDegeneration(deg);
    // e7.init();
    GFemElement elm7l = new GFemElement();
    elm7l.setParametricElm(e7);
    elm7l.setLabel("elm7l");
    ArrayList<Integer> boundaryInformation7 = new ArrayList<Integer>();
    boundaryInformation7.add(0);
    boundaryInformation7.add(0);
    boundaryInformation7.add(3);
    boundaryInformation7.add(0);
    elm7l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation7);
    elm7l.setElementValues("kappaParameter", 1E4);

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n9));
    inc8.add(new ElementNode(n10));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 2, 2, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e8.addDegeneration(deg);
    // e8.init();
    GFemElement elm8l = new GFemElement();
    elm8l.setParametricElm(e8);
    elm8l.setLabel("elm8l");
    ArrayList<Integer> boundaryInformation8 = new ArrayList<Integer>();
    boundaryInformation8.add(0);
    boundaryInformation8.add(0);
    boundaryInformation8.add(3);
    boundaryInformation8.add(3);
    elm8l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation8);
    elm8l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);
    this.local.getElementsList().add(elm5l);
    this.local.getElementsList().add(elm6l);
    this.local.getElementsList().add(elm7l);
    this.local.getElementsList().add(elm8l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    this.gldm.setGlobalModel(this.local);

    return this.local;

  } // end fillLocalModel

  /**
   * <p>The test model is:
   * 
   * <pre>
   *  |y                 
   *  |                 
   *  11---12---13---14---15 -->     thick=1.0
   *  |    |    |    |    |        
   *  | e5 | e6 | e7 | e8 |  
   *  |    |    |    |    |        
   *  6----7----8----9---10  -->
   *  |    |    |    |    |
   *  | e1 | e2 | e3 | e4 |
   *  |    |    |    |    |
   *  1----2----3----4----5  --> ____x 
   *  ^                                       ^
   * </pre>
   * 
   */
  public Model fillGlobalModelTraction() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel("Global");
    globalSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(0.2500000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(0.500000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0.750000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(1.000000, 0.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(0.000000, 0.500000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(0.250000, 0.50000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(0.500000, 0.500000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(0.750000, 0.50000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(1.000000, 0.500000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(0.000000, 1.000000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(0.250000, 1.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(0.500000, 1.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(0.750000, 1.00000, 0.000000));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(1.000000, 1.000000, 0.000000));
    n15.setLabel("15");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);
    this.global.getNodesList().add(n5);
    this.global.getNodesList().add(n6);
    this.global.getNodesList().add(n7);
    this.global.getNodesList().add(n8);
    this.global.getNodesList().add(n9);
    this.global.getNodesList().add(n10);
    this.global.getNodesList().add(n11);
    this.global.getNodesList().add(n12);
    this.global.getNodesList().add(n13);
    this.global.getNodesList().add(n14);
    this.global.getNodesList().add(n15);

    // Restraints
    BooleanPointValues tt = new BooleanPointValues();
    tt.addPointValue(true);
    tt.addPointValue(true);
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);
    BooleanPointValues tf = new BooleanPointValues();
    tf.addPointValue(true);
    tf.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, tt);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, tf);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, tf);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);

    ArrayList<EnrichmentType> enrichList2 = new ArrayList<EnrichmentType>();

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);

    // Materials
    Material mat = Material.createInstance("FmbmCarreiraIngraffea");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.2);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.F_C, 20);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.F_T, 2);
    mat.setMaterialValues(Concrete.E_C, 0.002);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.E0, 20000);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.GF, 0.00002);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.05);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.H, 0.05);
    this.global.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("DEG_MODEL");
    this.global.getDegenerationsList().add(deg);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n7));
    inc1.add(new ElementNode(n6));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1 = new GFemElement();
    elm1.setParametricElm(e1);
    elm1.setLabel("elm1");

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n8));
    inc2.add(new ElementNode(n7));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);
    elm2.setLabel("elm2");

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n9));
    inc3.add(new ElementNode(n8));
    int[] io3 = { 2, 2, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3 = new GFemElement();
    elm3.setParametricElm(e3);
    elm3.setLabel("elm3");

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n4));
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n10));
    inc4.add(new ElementNode(n9));
    int[] io4 = { 2, 2, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4 = new GFemElement();
    elm4.setParametricElm(e4);
    elm4.setLabel("elm4");

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n6));
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n12));
    inc5.add(new ElementNode(n11));
    int[] io5 = { 2, 2, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e5.addDegeneration(deg);
    // e5.init();
    GFemElement elm5 = new GFemElement();
    elm5.setParametricElm(e5);
    elm5.setLabel("elm5");

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n7));
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n13));
    inc6.add(new ElementNode(n12));
    int[] io6 = { 2, 2, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e6.addDegeneration(deg);
    // e6.init();
    GFemElement elm6 = new GFemElement();
    elm6.setParametricElm(e6);
    elm6.setLabel("elm6");

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n8));
    inc7.add(new ElementNode(n9));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 2, 2, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e7.addDegeneration(deg);
    // e7.init();
    GFemElement elm7 = new GFemElement();
    elm7.setParametricElm(e7);
    elm7.setLabel("elm7");

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n9));
    inc8.add(new ElementNode(n10));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 2, 2, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e8.addDegeneration(deg);
    // e8.init();
    GFemElement elm8 = new GFemElement();
    elm8.setParametricElm(e8);
    elm8.setLabel("elm8");

    this.global.getElementsList().add(elm1);
    this.global.getElementsList().add(elm2);
    this.global.getElementsList().add(elm3);
    this.global.getElementsList().add(elm4);
    this.global.getElementsList().add(elm5);
    this.global.getElementsList().add(elm6);
    this.global.getElementsList().add(elm7);
    this.global.getElementsList().add(elm8);

    // Loadings
    FemLoading load = new FemLoading();

    load.setLabel("load");
    DoublePointValues dpv1 = new DoublePointValues();
    dpv1.addPointValue(0.3);
    dpv1.addPointValue(0.0);
    load.setNodalValues(n5, dpv1);
    load.setNodalValues(n10, dpv1);
    load.setNodalValues(n15, dpv1);
    this.global.add(load);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(true);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.global.getLoadingList().add(load);
    this.global.getLoadCombinationsList().add(lcomb);

    this.gldm.setGlobalModel(this.global);

    return this.global;

  } // end fillGlobalModel

  /**
   * Modelo Local.
   * 
   * <pre>
   *  |y
   *  |
   * >|        12---13---14
   *  |         |    |    |        
   *  |         | e6 | e7 |   
   *  |         |    |    |        
   * >|         7----8----9 
   *  |         |    |    |        
   *  |         | e2 | e3 |  
   *  |         |    |    |      
   *  |-------- 2----3----4----------- ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillLocalModelTraction() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n2 = new Node(new IPoint3d(0.2500000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(0.500000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0.750000, 0.00000, 0.000000));
    n4.setLabel("4");
    Node n7 = new Node(new IPoint3d(0.250000, 0.50000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(0.500000, 0.500000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(0.750000, 0.50000, 0.000000));
    n9.setLabel("9");
    Node n12 = new Node(new IPoint3d(0.250000, 1.00000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(0.500000, 1.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(0.750000, 1.00000, 0.000000));
    n14.setLabel("14");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n12);
    this.local.getNodesList().add(n13);
    this.local.getNodesList().add(n14);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);

    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);

    ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();

    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    // Materials
    Material mat = Material.createInstance("FmbmCarreiraIngraffea");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.2);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.F_C, 20);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.F_T, 2);
    mat.setMaterialValues(Concrete.E_C, 0.002);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.E0, 20000);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.GF, 0.00002);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.05);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.H, 0.05);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
    inc1.add(new ElementNode(n8));
    inc1.add(new ElementNode(n7));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg);
    // e1.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(3);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n4));
    inc2.add(new ElementNode(n9));
    inc2.add(new ElementNode(n8));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(0);
    boundaryInformation2.add(3);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n7));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n13));
    inc3.add(new ElementNode(n12));
    int[] io3 = { 2, 2, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    ArrayList<Integer> boundaryInformation3 = new ArrayList<Integer>();
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(3);
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation3);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n8));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n14));
    inc4.add(new ElementNode(n13));
    int[] io4 = { 2, 2, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    ArrayList<Integer> boundaryInformation4 = new ArrayList<Integer>();
    boundaryInformation4.add(0);
    boundaryInformation4.add(3);
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation4);
    elm4l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel

  /**
   * Modelo Local.
   * 
   * <pre>
   *  |y
   *  |
   * >|        13---14---15
   *  |         |    |    |        
   *  |        10---11---12   
   *  |         |    |    |        
   * >|         7----8----9 
   *  |         |    |    |        
   *  |         4----5----6  
   *  |         |    |    |      
   *  |-------- 1----2----3----------- ____x 
   *  ^
   * </pre>
   * 
   */
  public Model fillLocalModelTractionRefinado() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n1 = new Node(new IPoint3d(0.250000, 0.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(0.500000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(0.750000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0.250000, 0.25000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(0.500000, 0.250000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(0.750000, 0.250000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(0.250000, 0.50000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(0.500000, 0.50000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(0.750000, 0.50000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(0.250000, 0.750000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(0.500000, 0.750000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(0.750000, 0.750000, 0.000000));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(0.250000, 1.000000, 0.000000));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(0.50000, 1.00000, 0.000000));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(0.750000, 1.000000, 0.000000));
    n15.setLabel("15");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n1);
    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n5);
    this.local.getNodesList().add(n6);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n10);
    this.local.getNodesList().add(n11);
    this.local.getNodesList().add(n12);
    this.local.getNodesList().add(n13);
    this.local.getNodesList().add(n14);
    this.local.getNodesList().add(n15);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, ff);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);

    ArrayList<EnrichmentType> enrichList2 = new ArrayList<EnrichmentType>();

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);

    // Materials
    Material mat = Material.createInstance("FmbmCarreiraIngraffea");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.2);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.F_C, 20);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.F_T, 2);
    mat.setMaterialValues(Concrete.E_C, 0.002);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.E0, 20000);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.GF, 0.00002);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.05);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.H, 0.05);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n5));
    inc1.add(new ElementNode(n4));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg);
    // e1.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(3);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n5));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(0);
    boundaryInformation2.add(3);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n7));
    int[] io3 = { 2, 2, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    ArrayList<Integer> boundaryInformation3 = new ArrayList<Integer>();
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(3);
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation3);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n8));
    int[] io4 = { 2, 2, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    ArrayList<Integer> boundaryInformation4 = new ArrayList<Integer>();
    boundaryInformation4.add(0);
    boundaryInformation4.add(3);
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation4);
    elm4l.setElementValues("kappaParameter", 1E4);

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n8));
    inc5.add(new ElementNode(n11));
    inc5.add(new ElementNode(n10));
    int[] io5 = { 2, 2, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e5.addDegeneration(deg);
    // e4.init();
    GFemElement elm5l = new GFemElement();
    elm5l.setParametricElm(e5);
    elm5l.setLabel("elm5l");
    ArrayList<Integer> boundaryInformation5 = new ArrayList<Integer>();
    boundaryInformation5.add(0);
    boundaryInformation5.add(0);
    boundaryInformation5.add(0);
    boundaryInformation5.add(3);
    elm5l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation5);
    elm5l.setElementValues("kappaParameter", 1E4);

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n9));
    inc6.add(new ElementNode(n12));
    inc6.add(new ElementNode(n11));
    int[] io6 = { 2, 2, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e6.addDegeneration(deg);
    // e4.init();
    GFemElement elm6l = new GFemElement();
    elm6l.setParametricElm(e6);
    elm6l.setLabel("elm6l");
    ArrayList<Integer> boundaryInformation6 = new ArrayList<Integer>();
    boundaryInformation6.add(0);
    boundaryInformation6.add(3);
    boundaryInformation6.add(0);
    boundaryInformation6.add(0);
    elm6l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation6);
    elm6l.setElementValues("kappaParameter", 1E4);

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n10));
    inc7.add(new ElementNode(n11));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 2, 2, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e7.addDegeneration(deg);
    // e4.init();
    GFemElement elm7l = new GFemElement();
    elm7l.setParametricElm(e7);
    elm7l.setLabel("elm7l");
    ArrayList<Integer> boundaryInformation7 = new ArrayList<Integer>();
    boundaryInformation7.add(0);
    boundaryInformation7.add(0);
    boundaryInformation7.add(0);
    boundaryInformation7.add(3);
    elm7l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation7);
    elm7l.setElementValues("kappaParameter", 1E4);

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n11));
    inc8.add(new ElementNode(n12));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 2, 2, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e8.addDegeneration(deg);
    // e4.init();
    GFemElement elm8l = new GFemElement();
    elm8l.setParametricElm(e8);
    elm8l.setLabel("elm8l");
    ArrayList<Integer> boundaryInformation8 = new ArrayList<Integer>();
    boundaryInformation8.add(0);
    boundaryInformation8.add(3);
    boundaryInformation8.add(0);
    boundaryInformation8.add(0);
    elm8l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation8);
    elm8l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);
    this.local.getElementsList().add(elm5l);
    this.local.getElementsList().add(elm6l);
    this.local.getElementsList().add(elm7l);
    this.local.getElementsList().add(elm8l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel

  /**
   * <p>The test model is:
   * 
   * <pre>
   *  |y                 
   *                  
   *  17---18---19---20---21 
   *  |    |    |    |    |        
   *  12---13---14---15---16  
   *  |    |    |    |    |        
   *  7----8----9---10---11  
   *  ^         |    |    |
   *  |         4----5----6
   *            |    |    |
   *            1----2----3   ____x 
   *            ^    ^    ^
   * </pre>
   * 
   */
  public Model fillGlobalModelPainel() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel("Global");
    globalSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(250.0, 0.0, 0.0));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(375.0, 0.0, 0.0));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(500.0, 0.0, 0.0));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(250.0, 125.0, 0.0));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(375.0, 125.0, 0.0));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(500.0, 125.0, 0.0));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(0.0, 250.0, 0.0));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(125.0, 250.0, 0.0));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(250.0, 250.0, 0.0));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(375.0, 250.0, 0.0));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(500.0, 250.0, 0.0));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(0.0, 375.0, 0.0));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(125.0, 375.0, 0.0));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(250.0, 375.0, 0.0));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(375.0, 375.0, 0.0));
    n15.setLabel("15");
    Node n16 = new Node(new IPoint3d(500.0, 375.0, 0.0));
    n16.setLabel("16");
    Node n17 = new Node(new IPoint3d(0.0, 500.0, 0.0));
    n17.setLabel("17");
    Node n18 = new Node(new IPoint3d(125.0, 500.0, 0.0));
    n18.setLabel("18");
    Node n19 = new Node(new IPoint3d(250.0, 500.0, 0.0));
    n19.setLabel("19");
    Node n20 = new Node(new IPoint3d(375.0, 500.0, 0.0));
    n20.setLabel("20");
    Node n21 = new Node(new IPoint3d(500.0, 500.0, 0.0));
    n21.setLabel("21");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);
    n16.setNodeValues(Node.DOF_LABELS, spv);
    n17.setNodeValues(Node.DOF_LABELS, spv);
    n18.setNodeValues(Node.DOF_LABELS, spv);
    n19.setNodeValues(Node.DOF_LABELS, spv);
    n20.setNodeValues(Node.DOF_LABELS, spv);
    n21.setNodeValues(Node.DOF_LABELS, spv);

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);
    this.global.getNodesList().add(n5);
    this.global.getNodesList().add(n6);
    this.global.getNodesList().add(n7);
    this.global.getNodesList().add(n8);
    this.global.getNodesList().add(n9);
    this.global.getNodesList().add(n10);
    this.global.getNodesList().add(n11);
    this.global.getNodesList().add(n12);
    this.global.getNodesList().add(n13);
    this.global.getNodesList().add(n14);
    this.global.getNodesList().add(n15);
    this.global.getNodesList().add(n16);
    this.global.getNodesList().add(n17);
    this.global.getNodesList().add(n18);
    this.global.getNodesList().add(n19);
    this.global.getNodesList().add(n20);
    this.global.getNodesList().add(n21);

    // Restraints
    BooleanPointValues tt = new BooleanPointValues();
    tt.addPointValue(true);
    tt.addPointValue(true);
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, tt);
    n2.setNodeValues(Node.RESTRAINTS, tt);
    n3.setNodeValues(Node.RESTRAINTS, tt);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);
    n16.setNodeValues(Node.RESTRAINTS, ff);
    n17.setNodeValues(Node.RESTRAINTS, ff);
    n18.setNodeValues(Node.RESTRAINTS, ff);
    n19.setNodeValues(Node.RESTRAINTS, ff);
    n20.setNodeValues(Node.RESTRAINTS, ff);
    n21.setNodeValues(Node.RESTRAINTS, ff);

    ArrayList<EnrichmentType> enrichList2 = new ArrayList<EnrichmentType>();

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n16.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n17.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n18.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n19.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n20.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n21.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);

    // Materials
    Material mat = Material.createInstance("FmbmCarreira");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.18);
    mat.setMaterialValues(Concrete.F_C, 31.0);
    mat.setMaterialValues(Concrete.F_T, 2.7);
    mat.setMaterialValues(Concrete.E_C, 0.0022);
    mat.setMaterialValues(Concrete.E_T, 0.0001925);
    mat.setMaterialValues(Concrete.E0, 25850);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.00);
    this.global.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(100);
    deg.setMaterial(mat);
    deg.setOriginalLabel("DEG_MODEL");
    this.global.getDegenerationsList().add(deg);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n5));
    inc1.add(new ElementNode(n4));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1 = new GFemElement();
    elm1.setParametricElm(e1);
    elm1.setLabel("elm1");

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n5));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);
    elm2.setLabel("elm2");

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n10));
    inc3.add(new ElementNode(n9));
    int[] io3 = { 2, 2, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e3.addDegeneration(deg);
    // e3.init();
    GFemElement elm3 = new GFemElement();
    elm3.setParametricElm(e3);
    elm3.setLabel("elm3");

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n11));
    inc4.add(new ElementNode(n10));
    int[] io4 = { 2, 2, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e4.addDegeneration(deg);
    // e4.init();
    GFemElement elm4 = new GFemElement();
    elm4.setParametricElm(e4);
    elm4.setLabel("elm4");

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n8));
    inc5.add(new ElementNode(n13));
    inc5.add(new ElementNode(n12));
    int[] io5 = { 2, 2, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e5.addDegeneration(deg);
    // e5.init();
    GFemElement elm5 = new GFemElement();
    elm5.setParametricElm(e5);
    elm5.setLabel("elm5");

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n9));
    inc6.add(new ElementNode(n14));
    inc6.add(new ElementNode(n13));
    int[] io6 = { 2, 2, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e6.addDegeneration(deg);
    // e6.init();
    GFemElement elm6 = new GFemElement();
    elm6.setParametricElm(e6);
    elm6.setLabel("elm6");

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n9));
    inc7.add(new ElementNode(n10));
    inc7.add(new ElementNode(n15));
    inc7.add(new ElementNode(n14));
    int[] io7 = { 2, 2, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e7.addDegeneration(deg);
    // e7.init();
    GFemElement elm7 = new GFemElement();
    elm7.setParametricElm(e7);
    elm7.setLabel("elm7");

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n10));
    inc8.add(new ElementNode(n11));
    inc8.add(new ElementNode(n16));
    inc8.add(new ElementNode(n15));
    int[] io8 = { 2, 2, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e8.addDegeneration(deg);
    // e8.init();
    GFemElement elm8 = new GFemElement();
    elm8.setParametricElm(e8);
    elm8.setLabel("elm8");

    ParametricElement e9 = new Quadrilateral();
    ArrayList<ElementNode> inc9 = new ArrayList<ElementNode>();
    inc9.add(new ElementNode(n12));
    inc9.add(new ElementNode(n13));
    inc9.add(new ElementNode(n18));
    inc9.add(new ElementNode(n17));
    int[] io9 = { 2, 2, 0 };
    e9.setLabel("e9");
    e9.setIntegrationOrder(io9);
    e9.setIncidence(inc9);
    e9.setAnalysisModel(am);
    e9.setGlobalAnalysisModel(am);
    e9.setShape(new Q4());
    e9.setProblemDriver(pd);
    e9.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e9.addDegeneration(deg);
    // e8.init();
    GFemElement elm9 = new GFemElement();
    elm9.setParametricElm(e9);
    elm9.setLabel("elm9");

    ParametricElement e10 = new Quadrilateral();
    ArrayList<ElementNode> inc10 = new ArrayList<ElementNode>();
    inc10.add(new ElementNode(n13));
    inc10.add(new ElementNode(n14));
    inc10.add(new ElementNode(n19));
    inc10.add(new ElementNode(n18));
    int[] io10 = { 2, 2, 0 };
    e10.setLabel("e10");
    e10.setIntegrationOrder(io10);
    e10.setIncidence(inc10);
    e10.setAnalysisModel(am);
    e10.setGlobalAnalysisModel(am);
    e10.setShape(new Q4());
    e10.setProblemDriver(pd);
    e10.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e10.addDegeneration(deg);
    // e8.init();
    GFemElement elm10 = new GFemElement();
    elm10.setParametricElm(e10);
    elm10.setLabel("elm10");

    ParametricElement e11 = new Quadrilateral();
    ArrayList<ElementNode> inc11 = new ArrayList<ElementNode>();
    inc11.add(new ElementNode(n14));
    inc11.add(new ElementNode(n15));
    inc11.add(new ElementNode(n20));
    inc11.add(new ElementNode(n19));
    int[] io11 = { 2, 2, 0 };
    e11.setLabel("e11");
    e11.setIntegrationOrder(io11);
    e11.setIncidence(inc11);
    e11.setAnalysisModel(am);
    e11.setGlobalAnalysisModel(am);
    e11.setShape(new Q4());
    e11.setProblemDriver(pd);
    e11.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e11.addDegeneration(deg);
    // e8.init();
    GFemElement elm11 = new GFemElement();
    elm11.setParametricElm(e11);
    elm11.setLabel("elm11");

    ParametricElement e12 = new Quadrilateral();
    ArrayList<ElementNode> inc12 = new ArrayList<ElementNode>();
    inc12.add(new ElementNode(n15));
    inc12.add(new ElementNode(n16));
    inc12.add(new ElementNode(n21));
    inc12.add(new ElementNode(n20));
    int[] io12 = { 2, 2, 0 };
    e12.setLabel("e12");
    e12.setIntegrationOrder(io12);
    e12.setIncidence(inc12);
    e12.setAnalysisModel(am);
    e12.setGlobalAnalysisModel(am);
    e12.setShape(new Q4());
    e12.setProblemDriver(pd);
    e12.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e12.addDegeneration(deg);
    // e8.init();
    GFemElement elm12 = new GFemElement();
    elm12.setParametricElm(e12);
    elm12.setLabel("elm12");

    this.global.getElementsList().add(elm1);
    this.global.getElementsList().add(elm2);
    this.global.getElementsList().add(elm3);
    this.global.getElementsList().add(elm4);
    this.global.getElementsList().add(elm5);
    this.global.getElementsList().add(elm6);
    this.global.getElementsList().add(elm7);
    this.global.getElementsList().add(elm8);
    this.global.getElementsList().add(elm9);
    this.global.getElementsList().add(elm10);
    this.global.getElementsList().add(elm11);
    this.global.getElementsList().add(elm12);

    // Loadings
    FemLoading load = new FemLoading();

    load.setLabel("load");
    DoublePointValues dpv1 = new DoublePointValues();
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(7000.0);
    load.setNodalValues(n7, dpv1);
    this.global.add(load);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(true);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.global.getLoadingList().add(load);
    this.global.getLoadCombinationsList().add(lcomb);

    this.gldm.setGlobalModel(this.global);

    return this.global;

  } // end fillGlobalModel

  /**
   * <p>The test model is:
   * 
   * <pre>
   *  |y                 
   *  |                
   *  |  
   *  |          
   *  |    8----9----10---11  
   *  |    |    |    |    |        
   *  |    4----5----6----7  
   *  |         |    |    |
   *  |         1----2----3
   *  |           
   *  | ____ ____ ____ ____ ____x
   * 
   * </pre>
   * 
   */
  public Model fillLocalModelPainel() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n1 = new Node(new IPoint3d(250.0, 125.0, 0.0));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(375.0, 125.0, 0.0));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(500.0, 125.0, 0.0));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(125.0, 250.0, 0.0));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(250.0, 250.0, 0.0));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(375.0, 250.0, 0.0));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(500.0, 250.0, 0.0));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(125.0, 375.0, 0.0));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(250.0, 375.0, 0.0));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(375.0, 375.0, 0.0));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(500.0, 375.0, 0.0));
    n11.setLabel("11");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n1);
    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n5);
    this.local.getNodesList().add(n6);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n10);
    this.local.getNodesList().add(n11);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, ff);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, ff);

    ArrayList<EnrichmentType> enrichList2 = new ArrayList<EnrichmentType>();

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);

    // Materials
    Material mat = Material.createInstance("FmbmCarreira");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.18);
    mat.setMaterialValues(Concrete.F_C, 31.0);
    mat.setMaterialValues(Concrete.F_T, 2.7);
    mat.setMaterialValues(Concrete.E_C, 0.0022);
    mat.setMaterialValues(Concrete.E_T, 0.0001925);
    mat.setMaterialValues(Concrete.E0, 25850);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.00);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(100);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n6));
    inc1.add(new ElementNode(n5));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg);
    // e1.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(3);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n7));
    inc2.add(new ElementNode(n6));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(3);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n9));
    inc3.add(new ElementNode(n8));
    int[] io3 = { 2, 2, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e3.addDegeneration(deg);
    // e2.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    ArrayList<Integer> boundaryInformation3 = new ArrayList<Integer>();
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(3);
    boundaryInformation3.add(3);
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation3);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n10));
    inc4.add(new ElementNode(n9));
    int[] io4 = { 2, 2, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e4.addDegeneration(deg);
    // e2.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    ArrayList<Integer> boundaryInformation4 = new ArrayList<Integer>();
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    boundaryInformation4.add(3);
    boundaryInformation4.add(0);
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation4);
    elm4l.setElementValues("kappaParameter", 1E4);

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n6));
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n11));
    inc5.add(new ElementNode(n10));
    int[] io5 = { 2, 2, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e5.addDegeneration(deg);
    // e2.init();
    GFemElement elm5l = new GFemElement();
    elm5l.setParametricElm(e5);
    elm5l.setLabel("elm5l");
    ArrayList<Integer> boundaryInformation5 = new ArrayList<Integer>();
    boundaryInformation5.add(0);
    boundaryInformation5.add(0);
    boundaryInformation5.add(3);
    boundaryInformation5.add(0);
    elm5l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation5);
    elm5l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);
    this.local.getElementsList().add(elm5l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel
  
  public Model fillLocalModelPainelRefinado() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");
    localSetUpType = GFemModel.class.getSimpleName();

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GfemPhysicallyNonLinearNotNestedIntegration();
    this.local.setProblemDriver(pd);

    this.local.setKappaParameter(1E4);

    this.local.setPenaltyParameter(3E10);

    Node n1 = new Node(new IPoint3d(250.0, 125.0, 0.0));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(312.5, 125.0, 0.0));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(375.0, 125.0, 0.0));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(437.5, 125.0, 0.0));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(500.0, 125.0, 0.0));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(250.0, 187.5, 0.0));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(312.5, 187.5, 0.0));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(375.0, 187.5, 0.0));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(437.5, 187.5, 0.0));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(500.0, 187.5, 0.0));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(125.0, 250.0, 0.0));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(187.5, 250.0, 0.0));
    n12.setLabel("12");
    Node n13 = new Node(new IPoint3d(250.0, 250.0, 0.0));
    n13.setLabel("13");
    Node n14 = new Node(new IPoint3d(312.5, 250.0, 0.0));
    n14.setLabel("14");
    Node n15 = new Node(new IPoint3d(375.0, 250.0, 0.0));
    n15.setLabel("15");
    Node n16 = new Node(new IPoint3d(437.5, 250.0, 0.0));
    n16.setLabel("16");
    Node n17 = new Node(new IPoint3d(500.0, 250.0, 0.0));
    n17.setLabel("17");
    Node n18 = new Node(new IPoint3d(125.0, 312.5, 0.0));
    n18.setLabel("18");
    Node n19 = new Node(new IPoint3d(187.5, 312.5, 0.0));
    n19.setLabel("19");
    Node n20 = new Node(new IPoint3d(250.0, 312.5, 0.0));
    n20.setLabel("20");
    Node n21 = new Node(new IPoint3d(312.5, 312.5, 0.0));
    n21.setLabel("21");
    Node n22 = new Node(new IPoint3d(375.0, 312.5, 0.0));
    n22.setLabel("22");
    Node n23 = new Node(new IPoint3d(437.5, 312.5, 0.0));
    n23.setLabel("23");
    Node n24 = new Node(new IPoint3d(500.0, 312.5, 0.0));
    n24.setLabel("24");
    Node n25 = new Node(new IPoint3d(125.0, 375.0, 0.0));
    n25.setLabel("25");
    Node n26 = new Node(new IPoint3d(187.5, 375.0, 0.0));
    n26.setLabel("26");
    Node n27 = new Node(new IPoint3d(250.0, 375.0, 0.0));
    n27.setLabel("27");
    Node n28 = new Node(new IPoint3d(312.5, 375.0, 0.0));
    n28.setLabel("28");
    Node n29 = new Node(new IPoint3d(375.0, 375.0, 0.0));
    n29.setLabel("29");
    Node n30 = new Node(new IPoint3d(437.5, 375.0, 0.0));
    n30.setLabel("30");
    Node n31 = new Node(new IPoint3d(500.0, 375.0, 0.0));
    n31.setLabel("31");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);
    n5.setNodeValues(Node.DOF_LABELS, spv);
    n6.setNodeValues(Node.DOF_LABELS, spv);
    n7.setNodeValues(Node.DOF_LABELS, spv);
    n8.setNodeValues(Node.DOF_LABELS, spv);
    n9.setNodeValues(Node.DOF_LABELS, spv);
    n10.setNodeValues(Node.DOF_LABELS, spv);
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    n14.setNodeValues(Node.DOF_LABELS, spv);
    n15.setNodeValues(Node.DOF_LABELS, spv);
    n16.setNodeValues(Node.DOF_LABELS, spv);
    n17.setNodeValues(Node.DOF_LABELS, spv);
    n18.setNodeValues(Node.DOF_LABELS, spv);
    n19.setNodeValues(Node.DOF_LABELS, spv);
    n20.setNodeValues(Node.DOF_LABELS, spv);
    n21.setNodeValues(Node.DOF_LABELS, spv);
    n22.setNodeValues(Node.DOF_LABELS, spv);
    n23.setNodeValues(Node.DOF_LABELS, spv);
    n24.setNodeValues(Node.DOF_LABELS, spv);
    n25.setNodeValues(Node.DOF_LABELS, spv);
    n26.setNodeValues(Node.DOF_LABELS, spv);
    n27.setNodeValues(Node.DOF_LABELS, spv);
    n28.setNodeValues(Node.DOF_LABELS, spv);
    n29.setNodeValues(Node.DOF_LABELS, spv);
    n30.setNodeValues(Node.DOF_LABELS, spv);
    n31.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n1);
    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n5);
    this.local.getNodesList().add(n6);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);
    this.local.getNodesList().add(n10);
    this.local.getNodesList().add(n11);
    this.local.getNodesList().add(n12);
    this.local.getNodesList().add(n13);
    this.local.getNodesList().add(n14);
    this.local.getNodesList().add(n15);
    this.local.getNodesList().add(n16);
    this.local.getNodesList().add(n17);
    this.local.getNodesList().add(n18);
    this.local.getNodesList().add(n19);
    this.local.getNodesList().add(n20);
    this.local.getNodesList().add(n21);
    this.local.getNodesList().add(n22);
    this.local.getNodesList().add(n23);
    this.local.getNodesList().add(n24);
    this.local.getNodesList().add(n25);
    this.local.getNodesList().add(n26);
    this.local.getNodesList().add(n27);
    this.local.getNodesList().add(n28);
    this.local.getNodesList().add(n29);
    this.local.getNodesList().add(n30);
    this.local.getNodesList().add(n31);

    // Restraints
    BooleanPointValues ff = new BooleanPointValues();
    ff.addPointValue(false);
    ff.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, ff);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, ff);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    n14.setNodeValues(Node.RESTRAINTS, ff);
    n15.setNodeValues(Node.RESTRAINTS, ff);
    n16.setNodeValues(Node.RESTRAINTS, ff);
    n17.setNodeValues(Node.RESTRAINTS, ff);
    n18.setNodeValues(Node.RESTRAINTS, ff);
    n19.setNodeValues(Node.RESTRAINTS, ff);
    n20.setNodeValues(Node.RESTRAINTS, ff);
    n21.setNodeValues(Node.RESTRAINTS, ff);
    n22.setNodeValues(Node.RESTRAINTS, ff);
    n23.setNodeValues(Node.RESTRAINTS, ff);
    n24.setNodeValues(Node.RESTRAINTS, ff);
    n25.setNodeValues(Node.RESTRAINTS, ff);
    n26.setNodeValues(Node.RESTRAINTS, ff);
    n27.setNodeValues(Node.RESTRAINTS, ff);
    n28.setNodeValues(Node.RESTRAINTS, ff);
    n29.setNodeValues(Node.RESTRAINTS, ff);
    n30.setNodeValues(Node.RESTRAINTS, ff);
    n31.setNodeValues(Node.RESTRAINTS, ff);

    ArrayList<EnrichmentType> enrichList2 = new ArrayList<EnrichmentType>();

    n1.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n2.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n3.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n4.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n5.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n6.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n7.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n8.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n9.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n10.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n11.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n12.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n13.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n14.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n15.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n16.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n17.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n18.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n19.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n20.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n21.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n22.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n23.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n24.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n25.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n26.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n27.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n28.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n29.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n30.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);
    n31.setNodeValues(Node.ENRICHMENT_TYPE, enrichList2);

    // Materials
    Material mat = Material.createInstance("FmbmCarreira");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.POISSON, 0.18);
    mat.setMaterialValues(Concrete.F_C, 31.0);
    mat.setMaterialValues(Concrete.F_T, 2.7);
    mat.setMaterialValues(Concrete.E_C, 0.0022);
    mat.setMaterialValues(Concrete.E_T, 0.0001925);
    mat.setMaterialValues(Concrete.E0, 25850);
    mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, 0.00);
    this.local.getMaterialsList().add(mat);

    // Degenerations
    GlobalLocalDegeneration deg = new GlobalLocalDegeneration();
    deg.setThickness(100);
    deg.setMaterial(mat);
    this.local.getDegenerationsList().add(deg);

    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n7));
    inc1.add(new ElementNode(n6));
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e1.addDegeneration(deg);
    // e1.init();
    GFemElement elm1l = new GFemElement();
    elm1l.setParametricElm(e1);
    elm1l.setLabel("elm1l");
    ArrayList<Integer> boundaryInformation1 = new ArrayList<Integer>();
    boundaryInformation1.add(3);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    boundaryInformation1.add(0);
    elm1l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation1);
    elm1l.setElementValues("kappaParameter", 1E4);

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n8));
    inc2.add(new ElementNode(n7));
    int[] io2 = { 2, 2, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2l = new GFemElement();
    elm2l.setParametricElm(e2);
    elm2l.setLabel("elm2l");
    ArrayList<Integer> boundaryInformation2 = new ArrayList<Integer>();
    boundaryInformation2.add(3);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    boundaryInformation2.add(0);
    elm2l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation2);
    elm2l.setElementValues("kappaParameter", 1E4);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n9));
    inc3.add(new ElementNode(n8));
    int[] io3 = { 2, 2, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e3.addDegeneration(deg);
    // e2.init();
    GFemElement elm3l = new GFemElement();
    elm3l.setParametricElm(e3);
    elm3l.setLabel("elm3l");
    ArrayList<Integer> boundaryInformation3 = new ArrayList<Integer>();
    boundaryInformation3.add(3);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    boundaryInformation3.add(0);
    elm3l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation3);
    elm3l.setElementValues("kappaParameter", 1E4);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n4));
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n10));
    inc4.add(new ElementNode(n9));
    int[] io4 = { 2, 2, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e4.addDegeneration(deg);
    // e2.init();
    GFemElement elm4l = new GFemElement();
    elm4l.setParametricElm(e4);
    elm4l.setLabel("elm4l");
    ArrayList<Integer> boundaryInformation4 = new ArrayList<Integer>();
    boundaryInformation4.add(3);
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    boundaryInformation4.add(0);
    elm4l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation4);
    elm4l.setElementValues("kappaParameter", 1E4);

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n6));
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n14));
    inc5.add(new ElementNode(n13));
    int[] io5 = { 2, 2, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e5.addDegeneration(deg);
    // e2.init();
    GFemElement elm5l = new GFemElement();
    elm5l.setParametricElm(e5);
    elm5l.setLabel("elm5l");
    ArrayList<Integer> boundaryInformation5 = new ArrayList<Integer>();
    boundaryInformation5.add(0);
    boundaryInformation5.add(0);
    boundaryInformation5.add(0);
    boundaryInformation5.add(0);
    elm5l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation5);
    elm5l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n7));
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n15));
    inc6.add(new ElementNode(n14));
    int[] io6 = { 2, 2, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e6.addDegeneration(deg);
    // e2.init();
    GFemElement elm6l = new GFemElement();
    elm6l.setParametricElm(e6);
    elm6l.setLabel("elm6l");
    ArrayList<Integer> boundaryInformation6 = new ArrayList<Integer>();
    boundaryInformation6.add(0);
    boundaryInformation6.add(0);
    boundaryInformation6.add(0);
    boundaryInformation6.add(0);
    elm6l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation6);
    elm6l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n8));
    inc7.add(new ElementNode(n9));
    inc7.add(new ElementNode(n16));
    inc7.add(new ElementNode(n15));
    int[] io7 = { 2, 2, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e7.addDegeneration(deg);
    // e2.init();
    GFemElement elm7l = new GFemElement();
    elm7l.setParametricElm(e7);
    elm7l.setLabel("elm7l");
    ArrayList<Integer> boundaryInformation7 = new ArrayList<Integer>();
    boundaryInformation7.add(0);
    boundaryInformation7.add(0);
    boundaryInformation7.add(0);
    boundaryInformation7.add(0);
    elm7l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation7);
    elm7l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n9));
    inc8.add(new ElementNode(n10));
    inc8.add(new ElementNode(n17));
    inc8.add(new ElementNode(n16));
    int[] io8 = { 2, 2, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e8.addDegeneration(deg);
    // e2.init();
    GFemElement elm8l = new GFemElement();
    elm8l.setParametricElm(e8);
    elm8l.setLabel("elm8l");
    ArrayList<Integer> boundaryInformation8 = new ArrayList<Integer>();
    boundaryInformation8.add(0);
    boundaryInformation8.add(0);
    boundaryInformation8.add(0);
    boundaryInformation8.add(0);
    elm8l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation8);
    elm8l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e9 = new Quadrilateral();
    ArrayList<ElementNode> inc9 = new ArrayList<ElementNode>();
    inc9.add(new ElementNode(n11));
    inc9.add(new ElementNode(n12));
    inc9.add(new ElementNode(n19));
    inc9.add(new ElementNode(n18));
    int[] io9 = { 2, 2, 0 };
    e9.setLabel("e9");
    e9.setIntegrationOrder(io9);
    e9.setIncidence(inc9);
    e9.setAnalysisModel(am);
    e9.setGlobalAnalysisModel(am);
    e9.setShape(new Q4());
    e9.setProblemDriver(pd);
    e9.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e9.addDegeneration(deg);
    // e2.init();
    GFemElement elm9l = new GFemElement();
    elm9l.setParametricElm(e9);
    elm9l.setLabel("elm9l");
    ArrayList<Integer> boundaryInformation9 = new ArrayList<Integer>();
    boundaryInformation9.add(0);
    boundaryInformation9.add(0);
    boundaryInformation9.add(0);
    boundaryInformation9.add(3);
    elm9l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation9);
    elm9l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e10 = new Quadrilateral();
    ArrayList<ElementNode> inc10 = new ArrayList<ElementNode>();
    inc10.add(new ElementNode(n12));
    inc10.add(new ElementNode(n13));
    inc10.add(new ElementNode(n20));
    inc10.add(new ElementNode(n19));
    int[] io10 = { 2, 2, 0 };
    e10.setLabel("e10");
    e10.setIntegrationOrder(io10);
    e10.setIncidence(inc10);
    e10.setAnalysisModel(am);
    e10.setGlobalAnalysisModel(am);
    e10.setShape(new Q4());
    e10.setProblemDriver(pd);
    e10.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e10.addDegeneration(deg);
    // e2.init();
    GFemElement elm10l = new GFemElement();
    elm10l.setParametricElm(e10);
    elm10l.setLabel("elm10l");
    ArrayList<Integer> boundaryInformation10 = new ArrayList<Integer>();
    boundaryInformation10.add(0);
    boundaryInformation10.add(0);
    boundaryInformation10.add(0);
    boundaryInformation10.add(0);
    elm10l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation10);
    elm10l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e11 = new Quadrilateral();
    ArrayList<ElementNode> inc11 = new ArrayList<ElementNode>();
    inc11.add(new ElementNode(n13));
    inc11.add(new ElementNode(n14));
    inc11.add(new ElementNode(n21));
    inc11.add(new ElementNode(n20));
    int[] io11 = { 2, 2, 0 };
    e11.setLabel("e11");
    e11.setIntegrationOrder(io11);
    e11.setIncidence(inc11);
    e11.setAnalysisModel(am);
    e11.setGlobalAnalysisModel(am);
    e11.setShape(new Q4());
    e11.setProblemDriver(pd);
    e11.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e11.addDegeneration(deg);
    // e2.init();
    GFemElement elm11l = new GFemElement();
    elm11l.setParametricElm(e11);
    elm11l.setLabel("elm11l");
    ArrayList<Integer> boundaryInformation11 = new ArrayList<Integer>();
    boundaryInformation11.add(0);
    boundaryInformation11.add(0);
    boundaryInformation11.add(0);
    boundaryInformation11.add(0);
    elm11l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation11);
    elm11l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e12 = new Quadrilateral();
    ArrayList<ElementNode> inc12 = new ArrayList<ElementNode>();
    inc12.add(new ElementNode(n14));
    inc12.add(new ElementNode(n15));
    inc12.add(new ElementNode(n22));
    inc12.add(new ElementNode(n21));
    int[] io12 = { 2, 2, 0 };
    e12.setLabel("e12");
    e12.setIntegrationOrder(io12);
    e12.setIncidence(inc12);
    e12.setAnalysisModel(am);
    e12.setGlobalAnalysisModel(am);
    e12.setShape(new Q4());
    e12.setProblemDriver(pd);
    e12.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e12.addDegeneration(deg);
    // e2.init();
    GFemElement elm12l = new GFemElement();
    elm12l.setParametricElm(e12);
    elm12l.setLabel("elm12l");
    ArrayList<Integer> boundaryInformation12 = new ArrayList<Integer>();
    boundaryInformation12.add(0);
    boundaryInformation12.add(0);
    boundaryInformation12.add(0);
    boundaryInformation12.add(0);
    elm12l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation12);
    elm12l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e13 = new Quadrilateral();
    ArrayList<ElementNode> inc13 = new ArrayList<ElementNode>();
    inc13.add(new ElementNode(n15));
    inc13.add(new ElementNode(n16));
    inc13.add(new ElementNode(n23));
    inc13.add(new ElementNode(n22));
    int[] io13 = { 2, 2, 0 };
    e13.setLabel("e13");
    e13.setIntegrationOrder(io13);
    e13.setIncidence(inc13);
    e13.setAnalysisModel(am);
    e13.setGlobalAnalysisModel(am);
    e13.setShape(new Q4());
    e13.setProblemDriver(pd);
    e13.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e13.addDegeneration(deg);
    // e2.init();
    GFemElement elm13l = new GFemElement();
    elm13l.setParametricElm(e13);
    elm13l.setLabel("elm13l");
    ArrayList<Integer> boundaryInformation13 = new ArrayList<Integer>();
    boundaryInformation13.add(0);
    boundaryInformation13.add(0);
    boundaryInformation13.add(0);
    boundaryInformation13.add(0);
    elm13l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation13);
    elm13l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e14 = new Quadrilateral();
    ArrayList<ElementNode> inc14 = new ArrayList<ElementNode>();
    inc14.add(new ElementNode(n16));
    inc14.add(new ElementNode(n17));
    inc14.add(new ElementNode(n24));
    inc14.add(new ElementNode(n23));
    int[] io14 = { 2, 2, 0 };
    e14.setLabel("e14");
    e14.setIntegrationOrder(io14);
    e14.setIncidence(inc14);
    e14.setAnalysisModel(am);
    e14.setGlobalAnalysisModel(am);
    e14.setShape(new Q4());
    e14.setProblemDriver(pd);
    e14.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e14.addDegeneration(deg);
    // e2.init();
    GFemElement elm14l = new GFemElement();
    elm14l.setParametricElm(e14);
    elm14l.setLabel("elm14l");
    ArrayList<Integer> boundaryInformation14 = new ArrayList<Integer>();
    boundaryInformation14.add(0);
    boundaryInformation14.add(0);
    boundaryInformation14.add(0);
    boundaryInformation14.add(0);
    elm14l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation14);
    elm14l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e15 = new Quadrilateral();
    ArrayList<ElementNode> inc15 = new ArrayList<ElementNode>();
    inc15.add(new ElementNode(n18));
    inc15.add(new ElementNode(n19));
    inc15.add(new ElementNode(n26));
    inc15.add(new ElementNode(n25));
    int[] io15 = { 2, 2, 0 };
    e15.setLabel("e15");
    e15.setIntegrationOrder(io15);
    e15.setIncidence(inc15);
    e15.setAnalysisModel(am);
    e15.setGlobalAnalysisModel(am);
    e15.setShape(new Q4());
    e15.setProblemDriver(pd);
    e15.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e15.addDegeneration(deg);
    // e2.init();
    GFemElement elm15l = new GFemElement();
    elm15l.setParametricElm(e15);
    elm15l.setLabel("elm15l");
    ArrayList<Integer> boundaryInformation15 = new ArrayList<Integer>();
    boundaryInformation15.add(0);
    boundaryInformation15.add(0);
    boundaryInformation15.add(3);
    boundaryInformation15.add(3);
    elm15l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation15);
    elm15l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e16 = new Quadrilateral();
    ArrayList<ElementNode> inc16 = new ArrayList<ElementNode>();
    inc16.add(new ElementNode(n19));
    inc16.add(new ElementNode(n20));
    inc16.add(new ElementNode(n27));
    inc16.add(new ElementNode(n26));
    int[] io16 = { 2, 2, 0 };
    e16.setLabel("e16");
    e16.setIntegrationOrder(io16);
    e16.setIncidence(inc16);
    e16.setAnalysisModel(am);
    e16.setGlobalAnalysisModel(am);
    e16.setShape(new Q4());
    e16.setProblemDriver(pd);
    e16.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e16.addDegeneration(deg);
    // e2.init();
    GFemElement elm16l = new GFemElement();
    elm16l.setParametricElm(e16);
    elm16l.setLabel("elm16l");
    ArrayList<Integer> boundaryInformation16 = new ArrayList<Integer>();
    boundaryInformation16.add(0);
    boundaryInformation16.add(0);
    boundaryInformation16.add(3);
    boundaryInformation16.add(0);
    elm16l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation16);
    elm16l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e17 = new Quadrilateral();
    ArrayList<ElementNode> inc17 = new ArrayList<ElementNode>();
    inc17.add(new ElementNode(n20));
    inc17.add(new ElementNode(n21));
    inc17.add(new ElementNode(n28));
    inc17.add(new ElementNode(n27));
    int[] io17 = { 2, 2, 0 };
    e17.setLabel("e17");
    e17.setIntegrationOrder(io17);
    e17.setIncidence(inc17);
    e17.setAnalysisModel(am);
    e17.setGlobalAnalysisModel(am);
    e17.setShape(new Q4());
    e17.setProblemDriver(pd);
    e17.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e17.addDegeneration(deg);
    // e2.init();
    GFemElement elm17l = new GFemElement();
    elm17l.setParametricElm(e17);
    elm17l.setLabel("elm17l");
    ArrayList<Integer> boundaryInformation17 = new ArrayList<Integer>();
    boundaryInformation17.add(0);
    boundaryInformation17.add(0);
    boundaryInformation17.add(3);
    boundaryInformation17.add(0);
    elm17l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation17);
    elm17l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e18 = new Quadrilateral();
    ArrayList<ElementNode> inc18 = new ArrayList<ElementNode>();
    inc18.add(new ElementNode(n21));
    inc18.add(new ElementNode(n22));
    inc18.add(new ElementNode(n29));
    inc18.add(new ElementNode(n28));
    int[] io18 = { 2, 2, 0 };
    e18.setLabel("e18");
    e18.setIntegrationOrder(io18);
    e18.setIncidence(inc18);
    e18.setAnalysisModel(am);
    e18.setGlobalAnalysisModel(am);
    e18.setShape(new Q4());
    e18.setProblemDriver(pd);
    e18.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e18.addDegeneration(deg);
    // e2.init();
    GFemElement elm18l = new GFemElement();
    elm18l.setParametricElm(e18);
    elm18l.setLabel("elm18l");
    ArrayList<Integer> boundaryInformation18 = new ArrayList<Integer>();
    boundaryInformation18.add(0);
    boundaryInformation18.add(0);
    boundaryInformation18.add(3);
    boundaryInformation18.add(0);
    elm18l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation18);
    elm18l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e19 = new Quadrilateral();
    ArrayList<ElementNode> inc19 = new ArrayList<ElementNode>();
    inc19.add(new ElementNode(n22));
    inc19.add(new ElementNode(n23));
    inc19.add(new ElementNode(n30));
    inc19.add(new ElementNode(n29));
    int[] io19 = { 2, 2, 0 };
    e19.setLabel("e19");
    e19.setIntegrationOrder(io19);
    e19.setIncidence(inc19);
    e19.setAnalysisModel(am);
    e19.setGlobalAnalysisModel(am);
    e19.setShape(new Q4());
    e19.setProblemDriver(pd);
    e19.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e19.addDegeneration(deg);
    // e2.init();
    GFemElement elm19l = new GFemElement();
    elm19l.setParametricElm(e19);
    elm19l.setLabel("elm19l");
    ArrayList<Integer> boundaryInformation19 = new ArrayList<Integer>();
    boundaryInformation19.add(0);
    boundaryInformation19.add(0);
    boundaryInformation19.add(3);
    boundaryInformation19.add(0);
    elm19l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation19);
    elm19l.setElementValues("kappaParameter", 1E4);
    
    ParametricElement e20 = new Quadrilateral();
    ArrayList<ElementNode> inc20 = new ArrayList<ElementNode>();
    inc20.add(new ElementNode(n23));
    inc20.add(new ElementNode(n24));
    inc20.add(new ElementNode(n31));
    inc20.add(new ElementNode(n30));
    int[] io20 = { 2, 2, 0 };
    e20.setLabel("e20");
    e20.setIntegrationOrder(io20);
    e20.setIncidence(inc20);
    e20.setAnalysisModel(am);
    e20.setGlobalAnalysisModel(am);
    e20.setShape(new Q4());
    e20.setProblemDriver(pd);
    e20.setConstitutiveModel(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", am.getLabel()));
    e20.addDegeneration(deg);
    // e2.init();
    GFemElement elm20l = new GFemElement();
    elm20l.setParametricElm(e20);
    elm20l.setLabel("elm20l");
    ArrayList<Integer> boundaryInformation20 = new ArrayList<Integer>();
    boundaryInformation20.add(0);
    boundaryInformation20.add(0);
    boundaryInformation20.add(3);
    boundaryInformation20.add(0);
    elm20l.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation20);
    elm20l.setElementValues("kappaParameter", 1E4);

    this.local.getElementsList().add(elm1l);
    this.local.getElementsList().add(elm2l);
    this.local.getElementsList().add(elm3l);
    this.local.getElementsList().add(elm4l);
    this.local.getElementsList().add(elm5l);
    this.local.getElementsList().add(elm6l);
    this.local.getElementsList().add(elm7l);
    this.local.getElementsList().add(elm8l);
    this.local.getElementsList().add(elm9l);
    this.local.getElementsList().add(elm10l);
    this.local.getElementsList().add(elm11l);
    this.local.getElementsList().add(elm12l);
    this.local.getElementsList().add(elm13l);
    this.local.getElementsList().add(elm14l);
    this.local.getElementsList().add(elm15l);
    this.local.getElementsList().add(elm16l);
    this.local.getElementsList().add(elm17l);
    this.local.getElementsList().add(elm18l);
    this.local.getElementsList().add(elm19l);
    this.local.getElementsList().add(elm20l);

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);
    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);
    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    this.local.add(load);
    this.local.add(lcomb);

    return this.local;

  } // end fillLocalModel

}
