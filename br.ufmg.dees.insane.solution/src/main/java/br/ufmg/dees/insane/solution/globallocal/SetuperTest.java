package br.ufmg.dees.insane.solution.globallocal;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalCrackPropagationSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalLinearSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalLinearWithCyclesSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.util.ArrayList;

/**
 * This class test some methods of the GlobalLocalDataManager, LocalGfemSetuper e GlobalGfemSetuper.
 * 
 * <p>The global model used is filled manually in this class. Each test method has the same name of
 * the original method, with the prefix test-. A main method is used to run the test class as a java
 * application.
 * 
 * @author Gabriela Fonseca
 *
 */
public class SetuperTest {

  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  /**
   * Key to change the GLSM object and avoid the need of commenting the code every time. TRUE =
   * GlobalLocalLinearWithCyclesSimulationManager FALSE =
   * GlobalLocalCrackPropagationSimulationManager
   */
  static boolean isWithCycles = false;
  static boolean isWithCrackPropagation = true;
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

    SetuperTest setuperTest = new SetuperTest();

    if (isWithCycles) {

      glsmType = GlobalLocalLinearWithCyclesSimulationManager.class.getSimpleName();
      setuperTest.prepareTest();
      setuperTest.testGlobalLocalCyclesLinear();

    } else if (isWithCrackPropagation) {

      glsmType = GlobalLocalCrackPropagationSimulationManager.class.getSimpleName();
      setuperTest.prepareTest();
      setuperTest.testGlobalLocalCrackPropagation();

    } else {
      glsmType = GlobalLocalLinearSimulationManager.class.getSimpleName();
      setuperTest.prepareTest();
      setuperTest.testGlobalLocalLinear();
    }

  }

  // # TEST CLASS METHODS #

  /**
   * Sets up the Insane models for tests.
   */
  public void prepareTest() {
    // Filling global model
    Model model = this.fillGlobalModel();

    globalSetUpType = GlobalSetuperGfem.class.getSimpleName();
    localSetUpType = LocalSetuperGfem.class.getSimpleName();

    // The simulation manager
    glsm = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
    if (glsm instanceof GlobalLocalLinearWithCyclesSimulationManager
        || glsm instanceof GlobalLocalCrackPropagationSimulationManager) {
      glsm.setGlobalLocalCycles(3);
    }
    glsm.getGlobalLocalDataManager().setGlobalModel(model);

    // Local Model properties
    glsm.setLocalProblemCenterPoint(new IPoint3d(4.5000000, 9.75000000, 0.000000));
    glsm.setLocalProblemHeight(5.00);
    glsm.setLocalProblemWidth(5.0);
    glsm.setDivisionsNumber(3);
    glsm.setBoundaryInformationNumber(3);
    glsm.setLocalSolverType(1);
    this.glsm.setKappaParameter(0);
    this.glsm.setPenaltyParameter(1E10);

    // Label
    this.glsm.setLocalLabel(localSetUpType);

    // AnalysisModel
    AnalysisModel am = new GFemPlaneStress();
    this.glsm.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new GFemParametric();
    this.glsm.setLocalProblemDriver(pd);

    // ConstitutiveModel
    ConstitutiveModel cm = new LinearElasticConstModel();
    this.glsm.setLocalConstitutiveModel(cm);

    // Material
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 1);
    mat.setMaterialValues(Material.POISSON, 0.3);
    mat.setMaterialValues(Material.FRACTURE_TOUGHNESS, 0.001);
    this.glsm.setLocalMaterial(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("deg");
    deg.setLabel("deg");
    this.glsm.setLocalDegeneration(deg);

    // Enrichment

    PolynomialEnrichment enrich = new PolynomialEnrichment();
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
    this.glsm.setLocalEnrichmentsList(enrichList);

    // Crack Propagation

    String discontinuityType = LefmCrackGrowthByGfem.class.getSimpleName();
    this.glsm.setDiscontinuityType(discontinuityType);

    String label = "D1";
    this.glsm.setDiscontinuityLabel(label);

    IPoint3d firstPoint = new IPoint3d(9, 9.75, 0.0);
    this.glsm.setInitialFirstPoint(firstPoint);

    double firstTheta = 0.0;
    this.glsm.setInitialFirstTheta(firstTheta);

    double firstQ = 0.33333;
    this.glsm.setFirstQ(firstQ);

    double firstLambda = 0.2;
    this.glsm.setFirstLambda(firstLambda);

    IPoint3d secondPoint = new IPoint3d(7.75, 9.75, 0.0);
    this.glsm.setInitialSecondPoint(secondPoint);

    double secondTheta = 3.14159265359;
    this.glsm.setInitialSecondTheta(secondTheta);

    double secondQ = 0.33333;
    this.glsm.setSecondQ(secondQ);

    double secondLambda = 0.5;
    this.glsm.setSecondLambda(secondLambda);

    int fracModes = 4;
    this.glsm.setFracModes(fracModes);

    double interactIntegRadiusMultiplier = 2.0;
    this.glsm.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

    int singleOrDoubleCrackTip = 1;
    this.glsm.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

    double crackIncrement = 0.8;
    this.glsm.setCrackIncrement(crackIncrement);

    int crackPropagationSteps = 3;
    this.glsm.setCrackPropagationSteps(crackPropagationSteps);

  }

  //
  /**
   * testGlobalLocalCrackPropagation.
   */
  public void testGlobalLocalCrackPropagation() {
    System.out.println("\n### testGlobalLocalCrackPropagation");
    glsm.execute();
  }

  /**
   * testGlobalLocalCyclesLinear.
   */
  public void testGlobalLocalCyclesLinear() {
    System.out.println("\n### testGlobalLocalCyclesLinear");
    glsm.execute();
  }

  /**
   * testGlobalLocalLinear.
   */
  public void testGlobalLocalLinear() {
    System.out.println("\n### testGlobalLocalLinear");
    glsm.execute();
  }

  /**
   * Modelo global - malha irregular.
   */
  public Model fillGlobalModel() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel(GFemModel.class.getSimpleName());

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(0.900000, 3.9000000, 0.000000));
    n1.setLabel("1");

    Node n2 = new Node(new IPoint3d(4.5000000, 3.900000, 0.000000));
    n2.setLabel("2");

    Node n3 = new Node(new IPoint3d(9.000000, 3.900000, 0.000000));
    n3.setLabel("3");

    Node n4 = new Node(new IPoint3d(0.00000, 7.80000, 0.000000));
    n4.setLabel("4");

    Node n5 = new Node(new IPoint3d(4.500000, 7.8000000, 0.000000));
    n5.setLabel("5");

    Node n6 = new Node(new IPoint3d(9.000000, 7.80000, 0.000000));
    n6.setLabel("6");

    Node n7 = new Node(new IPoint3d(0.000000, 11.700000, 0.000000));
    n7.setLabel("7");

    Node n8 = new Node(new IPoint3d(4.5000000, 11.7000000, 0.000000));
    n8.setLabel("8");

    Node n9 = new Node(new IPoint3d(9.000000, 11.7000000, 0.000000));
    n9.setLabel("9");

    Node n10 = new Node(new IPoint3d(0.000000, 15.600000, 0.000000));
    n10.setLabel("10");

    Node n11 = new Node(new IPoint3d(4.5000000, 15.600000, 0.000000));
    n11.setLabel("11");

    Node n12 = new Node(new IPoint3d(9.000000, 15.600000, 0.000000));
    n12.setLabel("12");

    Node n13 = new Node(new IPoint3d(0.000000, 19.500000, 0.000000));
    n13.setLabel("13");

    Node n14 = new Node(new IPoint3d(4.5000000, 19.5000000, 0.000000));
    n14.setLabel("14");

    Node n15 = new Node(new IPoint3d(9.000000, 19.5000000, 0.000000));
    n15.setLabel("15");

    Node n16 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n16.setLabel("16");
    
    Node n17 = new Node(new IPoint3d(4.5000000, 0.000000, 0.000000));
    n17.setLabel("17");
    
    Node n18 = new Node(new IPoint3d(9.000000, 0.000000, 0.000000));
    n18.setLabel("18");
    // dof's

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

    // Restraints
    BooleanPointValues tt = new BooleanPointValues(); // Nó 1
    tt.addPointValue(true);
    tt.addPointValue(true);
    tt.addPointValue(true);
    tt.addPointValue(true);
    tt.addPointValue(false);
    tt.addPointValue(false);
    BooleanPointValues ff = new BooleanPointValues(); // Nós 4 a 15
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    ff.addPointValue(false);
    BooleanPointValues ft = new BooleanPointValues(); // Nós 2 e 3
    ft.addPointValue(false);
    ft.addPointValue(true);
    ft.addPointValue(false);
    ft.addPointValue(true);
    ft.addPointValue(false);
    ft.addPointValue(false);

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
    n16.setNodeValues(Node.RESTRAINTS, tt);
    n17.setNodeValues(Node.RESTRAINTS, ft);
    n18.setNodeValues(Node.RESTRAINTS, ft);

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
    n16.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n17.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
    n18.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

    DoublePointValues dpv = new DoublePointValues();
    double h = 5.955;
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
    n16.setNodeValues(Node.SCALING_FACTOR, dpv);
    n17.setNodeValues(Node.SCALING_FACTOR, dpv);
    n18.setNodeValues(Node.SCALING_FACTOR, dpv);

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
    n16.setNodeValues(Node.DOF_LABELS, spv);
    n17.setNodeValues(Node.DOF_LABELS, spv);
    n18.setNodeValues(Node.DOF_LABELS, spv);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 1);
    mat.setMaterialValues(Material.POISSON, 0.3);
    mat.setMaterialValues(Material.FRACTURE_TOUGHNESS, 0.001);
    this.global.getMaterialsList().add(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    this.global.getDegenerationsList().add(deg);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n5));
    inc1.add(new ElementNode(n4));
    int[] io1 = { 8, 8, 0 };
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

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n5));
    int[] io2 = { 8, 8, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg); // clones the degeneration of Model
    // e2.init(); // creates the other integration points of the element
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n7));
    int[] io3 = { 8, 8, 0 };
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg); // clones the degeneration of Model
    // e3.init(); // creates the other integration points of the element
    GFemElement elm3 = new GFemElement();
    elm3.setParametricElm(e3);

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n8));
    int[] io4 = { 8, 8, 0 };
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg); // clones the degeneration of Model
    // e4.init(); // creates the other integration points of the element
    GFemElement elm4 = new GFemElement();
    elm4.setParametricElm(e4);

    ParametricElement e5 = new Quadrilateral();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n7));
    inc5.add(new ElementNode(n8));
    inc5.add(new ElementNode(n11));
    inc5.add(new ElementNode(n10));
    int[] io5 = { 8, 8, 0 };
    e5.setLabel("e5");
    e5.setIntegrationOrder(io5);
    e5.setIncidence(inc5);
    e5.setAnalysisModel(am);
    e5.setGlobalAnalysisModel(am);
    e5.setShape(new Q4());
    e5.setProblemDriver(pd);
    e5.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e5.addDegeneration(deg); // clones the degeneration of Model
    // e5.init(); // creates the other integration points of the element
    GFemElement elm5 = new GFemElement();
    elm5.setParametricElm(e5);

    ParametricElement e6 = new Quadrilateral();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n8));
    inc6.add(new ElementNode(n9));
    inc6.add(new ElementNode(n12));
    inc6.add(new ElementNode(n11));
    int[] io6 = { 8, 8, 0 };
    e6.setLabel("e6");
    e6.setIntegrationOrder(io6);
    e6.setIncidence(inc6);
    e6.setAnalysisModel(am);
    e6.setGlobalAnalysisModel(am);
    e6.setShape(new Q4());
    e6.setProblemDriver(pd);
    e6.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e6.addDegeneration(deg); // clones the degeneration of Model
    // e6.init(); // creates the other integration points of the element
    GFemElement elm6 = new GFemElement();
    elm6.setParametricElm(e6);

    ParametricElement e7 = new Quadrilateral();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n10));
    inc7.add(new ElementNode(n11));
    inc7.add(new ElementNode(n14));
    inc7.add(new ElementNode(n13));
    int[] io7 = { 8, 8, 0 };
    e7.setLabel("e7");
    e7.setIntegrationOrder(io7);
    e7.setIncidence(inc7);
    e7.setAnalysisModel(am);
    e7.setGlobalAnalysisModel(am);
    e7.setShape(new Q4());
    e7.setProblemDriver(pd);
    e7.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e7.addDegeneration(deg); // clones the degeneration of Model
    // e7.init(); // creates the other integration points of the element
    GFemElement elm7 = new GFemElement();
    elm7.setParametricElm(e7);

    ParametricElement e8 = new Quadrilateral();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n11));
    inc8.add(new ElementNode(n12));
    inc8.add(new ElementNode(n15));
    inc8.add(new ElementNode(n14));
    int[] io8 = { 8, 8, 0 };
    e8.setLabel("e8");
    e8.setIntegrationOrder(io8);
    e8.setIncidence(inc8);
    e8.setAnalysisModel(am);
    e8.setGlobalAnalysisModel(am);
    e8.setShape(new Q4());
    e8.setProblemDriver(pd);
    e8.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e8.addDegeneration(deg); // clones the degeneration of Model
    // e8.init(); // creates the other integration points of the element
    GFemElement elm8 = new GFemElement();
    elm8.setParametricElm(e8);
    
    ParametricElement e9 = new Quadrilateral();
    ArrayList<ElementNode> inc9 = new ArrayList<ElementNode>();
    inc9.add(new ElementNode(n16));
    inc9.add(new ElementNode(n17));
    inc9.add(new ElementNode(n2));
    inc9.add(new ElementNode(n1));
    int[] io9 = { 8, 8, 0 };
    e9.setLabel("e9");
    e9.setIntegrationOrder(io9);
    e9.setIncidence(inc9);
    e9.setAnalysisModel(am);
    e9.setGlobalAnalysisModel(am);
    e9.setShape(new Q4());
    e9.setProblemDriver(pd);
    e9.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e9.addDegeneration(deg); // clones the degeneration of Model
    // e9.init(); // creates the other integration points of the element
    GFemElement elm9 = new GFemElement();
    elm9.setParametricElm(e9);
    
    ParametricElement e10 = new Quadrilateral();
    ArrayList<ElementNode> inc10 = new ArrayList<ElementNode>();
    inc10.add(new ElementNode(n17));
    inc10.add(new ElementNode(n18));
    inc10.add(new ElementNode(n3));
    inc10.add(new ElementNode(n2));
    int[] io10 = { 8, 8, 0 };
    e10.setLabel("e10");
    e10.setIntegrationOrder(io10);
    e10.setIncidence(inc10);
    e10.setAnalysisModel(am);
    e10.setGlobalAnalysisModel(am);
    e10.setShape(new Q4());
    e10.setProblemDriver(pd);
    e10.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e10.addDegeneration(deg); // clones the degeneration of Model
    // e10.init(); // creates the other integration points of the element
    GFemElement elm10 = new GFemElement();
    elm10.setParametricElm(e10);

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

    // Loadings
    FemLoading load1 = new FemLoading();

    load1.setLabel("load1");
    DoublePointValues dpv1 = new DoublePointValues();
    dpv1.addPointValue(0);
    dpv1.addPointValue(2.25);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    dpv1.addPointValue(0.0);
    load1.setNodalValues(n13, dpv1);
    load1.setNodalValues(n15, dpv1);
    this.global.add(load1);

    FemLoading load2 = new FemLoading();

    load2.setLabel("load2");
    DoublePointValues dpv2 = new DoublePointValues();
    dpv2.addPointValue(0.0);
    dpv2.addPointValue(4.50);
    dpv2.addPointValue(0.0);
    dpv2.addPointValue(0.0);
    dpv2.addPointValue(0.0);
    dpv2.addPointValue(0.0);
    load2.setNodalValues(n14, dpv2);
    this.global.add(load2);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase1 = new LoadCase();
    lcase1.setLabel(load1.getLabel());
    lcase1.setScalarFunction(sf);
    lcase1.setIsIncremental(false);

    LoadCase lcase2 = new LoadCase();
    lcase2.setLabel(load2.getLabel());
    lcase2.setScalarFunction(sf);
    lcase2.setIsIncremental(false);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase1);
    lcomb.add(lcase2);

    this.global.getLoadingList().add(load1);
    this.global.getLoadingList().add(load2);
    this.global.getLoadCombinationsList().add(lcomb);

    this.gldm.setGlobalModel(this.global);

    return this.global;

  } // end fillGlobalModel

  /**
   * // * testGetGlobalElementsForLocalModel. //
   */
  // public void testGetGlobalElementsForLocalModel() {
  // System.out.println("\n### testGetGlobalElementsForLocalModel");
  // ArrayList<Element> globalElements = this.localSetuperGfem.getGlobalElementsForLocalModel();
  // for (Element element : globalElements) {
  // System.out.println("Global Elements for Local Model: " + element.getLabel());
  // }
  // }
  //
  /// **
  // * testGetGlobalEnrichedNodes.
  // */
  // public void testGetGlobalEnrichedNodes() {
  // System.out.println("\n### testGetGlobalEnrichedNodes");
  // ArrayList<Node> globalEnriched = this.globalSetuperGfem.getAllEnrichedGlobalNodes();
  //
  // for (Node node : globalEnriched) {
  // System.out.println("Global Enriched Nodes: " + node.getLabel());
  // }
  // }
  //
  /// **
  // * testSetBoundaryInformation.
  // */
  // public void testSetBoundaryInformation() {
  // System.out.println("\n### testGetBoundaryInformation");
  //
  // this.localSetuperGfem.setBoundaryInformation();
  //
  // for (Model localModel : this.gldm.getLocalModelsList()) {
  //
  // for (Element localElement : localModel.getElementsList()) {
  //
  // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>) localElement
  // .getElementValues(GFemElement.BOUNDARY_INFORMATION);
  // System.out.println("Elemento local " + localElement.getLabel() + " : " + boundaryInformation);
  //
  // }
  // }
  //
  // }
  //
  /// **
  // * testGetLocalModelTFMHeds.
  // */
  // public void testGetLocalModelTfmHeds() {
  // System.out.println("\n### testGetLocalModelTFMHeds");
  // System.out.println("Heds gerada a partir da divisão das arestas do modelo global preenchido
  // nesta classe teste");
  //
  // HalfEdgeDataStructure localMesh = this.localSetuperGfem.getLocalModelTfmHeds();
  //
  // }
  //
  /// **
  // * testSetLocalElementsStaginc5.
  // */
  // public void testSetLocalElementsStage1() {
  //
  // System.out.println("\n### testSetLocalElementsStage1");
  //
  // this.globalSetuperGfem.setLocalElementsStage1();
  //
  // Model global = this.gldm.getGlobalModel();
  //
  // for (Element globalElement : global.getElementsList()) {
  // ArrayList<Element> localElements = (ArrayList<Element>)
  // globalElement.getElementValues("LOCAL_ELEMENTS");
  // for (int i = 0; i < localElements.size(); i++) {
  // System.out.println(
  // "LOCAL_ELEMENTS do elemento global " + globalElement.getLabel() + ": " +
  // localElements.get(i).getLabel());
  // }
  // }
  //
  // }
  //
  /// **
  // * testSetLocalElementsStage2.
  // */
  // public void testSetLocalElementsStage2() {
  //
  // System.out.println("\n### testSetLocalElementsStage2");
  //
  // localSetuperGfem.setGlobalElement();
  //
  // localSetuperGfem.setLocalElementsStage2();
  //
  // Model local = this.gldm.getLocalModelsList().get(0);
  // for (Element localElement : local.getElementsList()) {
  // ArrayList<Element> localElements2 = (ArrayList<Element>)
  // localElement.getElementValues("LOCAL_ELEMENTS");
  // for (int i = 0; i < localElements2.size(); i++) {
  // System.out.println(
  // "LOCAL_ELEMENTS do elemento local " + localElement.getLabel() + ": " +
  // localElements2.get(i).getLabel());
  // }
  // }
  // }
  //
  /// **
  // * testSetLocalElementsStage3.
  // */
  // public void testSetLocalElementsStage3() {
  //
  // System.out.println("\n### testSet2LocalElementsStage3");
  //
  // globalSetuperGfem.setLocalElementsStage3();
  //
  // Model global = this.gldm.getGlobalModel();
  //
  // for (Element globalElement : global.getElementsList()) {
  // ArrayList<Element> localElements = (ArrayList<Element>)
  // globalElement.getElementValues("LOCAL_ELEMENTS");
  // for (int i = 0; i < localElements.size(); i++) {
  // System.out.println(
  // "LOCAL_ELEMENTS do elemento global " + globalElement.getLabel() + ": " +
  // localElements.get(i).getLabel());
  // }
  // }
  //
  // }
  //
  /// **
  // * testCreateGlDofs.
  // */
  // public void testCreateGlDofs() {
  // System.out.println("\n### testCreateGlDofs");
  //
  // globalSetuperGfem.createGlDofs();
  //
  // Model global = this.gldm.getGlobalModel();
  //
  // for (Node node : global.getNodesList()) {
  // for (int i = 0; i < node.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
  // System.out.println("Nó " + node.getLabel() + " " +
  // node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i));
  // }
  //
  // for (int i = 0; i < node.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
  // System.out.println("Nó " + node.getLabel() + " " +
  // node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i));
  // }
  //
  // }
  // }
  //
  /// **
  // * testEraseGfemGlobalDofs.
  // */
  // public void testEraseGfemGlobalDofs() { // Não funciona sem state variables nos nós!
  // System.out.println("\n### testEraseGfemGlobalDofs");
  //
  // globalSetuperGfem.eraseGFemGlobalDofs();
  // }
  //
  /// **
  // * testBuildLocalModel.
  // */
  // public void testBuildLocalModel() {
  // System.out.println("\n### testBuildLocalModel");
  //
  // localSetuperGfem.buildLocalProblem();
  // }

} // end class