package br.ufmg.dees.insane.solution.globallocal;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalProblemSetuperGFem;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalProblemParser;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.solutionmanager.GlobalLocalCyclesLinear;
import br.ufmg.dees.insane.solution.globallocal.solutionmanager.GlobalLocalLinear;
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

  // # TEST CLASS ATTRIBUTES #

  /** GlobalSetuperGfem. */
  GlobalProblemSetuperGFem globalSetuperGfem = new GlobalProblemSetuperGFem();

  /** LocalSetuperGfem. */
  LocalSetuperGfem localSetuperGfem = new LocalSetuperGfem();

  /** GlobalLocalDataManager. */
  GlobalLocalDataManager gldm = new GlobalLocalDataManager();

  /** LocalProblemParser. */
  LocalProblemParser lparser = new LocalProblemParser();

  /** GlobalLocalLinear. */
  GlobalLocalLinear glLinear = new GlobalLocalLinear();

  /** GlobalLocalLinear. */
  GlobalLocalCyclesLinear glCyclesLinear = new GlobalLocalCyclesLinear();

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

    setuperTest.setUp();

    // setuperTest.testGetGlobalElementsForLocalModel();

    // setuperTest.testGetGlobalEnrichedNodes();

    // setuperTest.testSetBoundaryInformation();

    // setuperTest.testGetLocalModelTfmHeds();

    // setuperTest.testSetLocalElementsStage1();

    // setuperTest.testSetLocalElementsStage2();

    // setuperTest.testSetLocalElementsStage3();

    // setuperTest.testCreateGlDofs();

    // setuperTest.testEraseGfemGlobalDofs();

    // setuperTest.testBuildLocalModel();

    // setuperTest.testGlobalLocalLinear();

    setuperTest.testGlobalCyclesLocalLinear();
  }

  // # TEST CLASS METHODS #

  /**
   * Sets up the Insane models for tests.
   */
  public void setUp() {

    gldm.setGlobalModel(this.fillGlobalModel());

    localSetuperGfem.setGlobalLocalDataManager(gldm);

    globalSetuperGfem.setGlobalLocalDataManager(gldm);
    globalSetuperGfem.setLocalSetuperGfem(localSetuperGfem);
    globalSetuperGfem.setGlobalSolverType(1);

    // SimulationManager - GlobalLocalLinear
    glLinear.setGlobalLocalDataManager(gldm);
    glLinear.setGlobalSetuper(globalSetuperGfem);
    glLinear.setLocalSetuper(localSetuperGfem);

    // SimilationManager - GlobalLocalCyclesLinear
    glCyclesLinear.setGlobalLocalDataManager(gldm);
    glCyclesLinear.setGlobalSetuper(globalSetuperGfem);
    glCyclesLinear.setLocalSetuper(localSetuperGfem);
    glCyclesLinear.setGlobalLocalCycles(4);

    // Local Model properties

    localSetuperGfem.setLocalCenterPoint(new IPoint3d(0, 10, 0));
    localSetuperGfem.setHeight(5.0);
    localSetuperGfem.setWidth(5.0);
    localSetuperGfem.setDivisionsNumber(2);
    localSetuperGfem.setBoundaryInformationNumber(5);
    localSetuperGfem.setLocalSolverType(1);
    this.localSetuperGfem.setKappaParameter(1E4);
    this.localSetuperGfem.setPenaltyParameter(3E10);

    // Label
    this.localSetuperGfem.setLocalLabel("localModel");

    // AnalysisModel
    AnalysisModel am = new GFemPlaneStress();
    this.localSetuperGfem.setLocalAnalysisModel(am);

    // ProblemDriver
    ProblemDriver pd = new GFemParametric();
    this.localSetuperGfem.setLocalProblemDriver(pd);

    // ConstitutiveModel
    ConstitutiveModel cm = new LinearElasticConstModel();
    this.localSetuperGfem.setLocalConstitutiveModel(cm);

    // Material
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.localSetuperGfem.setLocalMaterial(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("deg");
    deg.setLabel("deg");
    this.localSetuperGfem.setLocalDegeneration(deg);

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
    this.localSetuperGfem.setLocalEnrichmentsList(enrichList);

  }

  /**
   * testGetGlobalElementsForLocalModel.
   */
  public void testGetGlobalElementsForLocalModel() {
    System.out.println("\n### testGetGlobalElementsForLocalModel");
    ArrayList<Element> globalElements = this.localSetuperGfem.getGlobalElementsForLocalModel();
    for (Element element : globalElements) {
      System.out.println("Global Elements for Local Model: " + element.getLabel());
    }
  }

  /**
   * testGetGlobalEnrichedNodes.
   */
  public void testGetGlobalEnrichedNodes() {
    System.out.println("\n### testGetGlobalEnrichedNodes");
    ArrayList<Node> globalEnriched = this.globalSetuperGfem.getAllEnrichedGlobalNodes();

    for (Node node : globalEnriched) {
      System.out.println("Global Enriched Nodes: " + node.getLabel());
    }
  }

  /**
   * testSetBoundaryInformation.
   */
  public void testSetBoundaryInformation() {
    System.out.println("\n### testGetBoundaryInformation");

    this.localSetuperGfem.setBoundaryInformation();

    for (Model localModel : this.gldm.getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Integer> boundaryInformation = (ArrayList<Integer>) localElement
            .getElementValues(GFemElement.BOUNDARY_INFORMATION);
        System.out.println("Elemento local " + localElement.getLabel() + " : " + boundaryInformation);

      }
    }

  }

  /**
   * testGetLocalModelTFMHeds.
   */
  public void testGetLocalModelTfmHeds() {
    System.out.println("\n### testGetLocalModelTFMHeds");
    System.out.println("Heds gerada a partir da divisão das arestas do modelo global preenchido nesta classe teste");

    HalfEdgeDataStructure localMesh = this.localSetuperGfem.getLocalModelTfmHeds();

  }

  /**
   * testSetLocalElementsStage1.
   */
  public void testSetLocalElementsStage1() {

    System.out.println("\n### testSetLocalElementsStage1");

    this.globalSetuperGfem.setLocalElementsStage1();

    Model global = this.gldm.getGlobalModel();

    for (Element globalElement : global.getElementsList()) {
      ArrayList<Element> localElements = (ArrayList<Element>) globalElement.getElementValues("LOCAL_ELEMENTS");
      for (int i = 0; i < localElements.size(); i++) {
        System.out.println(
            "LOCAL_ELEMENTS do elemento global " + globalElement.getLabel() + ":  " + localElements.get(i).getLabel());
      }
    }

  }

  /**
   * testSetLocalElementsStage2.
   */
  public void testSetLocalElementsStage2() {

    System.out.println("\n### testSetLocalElementsStage2");

    localSetuperGfem.setGlobalElement();

    localSetuperGfem.setLocalElementsStage2();

    Model local = this.gldm.getLocalModelsList().get(0);
    for (Element localElement : local.getElementsList()) {
      ArrayList<Element> localElements2 = (ArrayList<Element>) localElement.getElementValues("LOCAL_ELEMENTS");
      for (int i = 0; i < localElements2.size(); i++) {
        System.out.println(
            "LOCAL_ELEMENTS do elemento local " + localElement.getLabel() + ":  " + localElements2.get(i).getLabel());
      }
    }
  }

  /**
   * testSetLocalElementsStage3.
   */
  public void testSetLocalElementsStage3() {

    System.out.println("\n### testSet2LocalElementsStage3");

    globalSetuperGfem.setLocalElementsStage3();

    Model global = this.gldm.getGlobalModel();

    for (Element globalElement : global.getElementsList()) {
      ArrayList<Element> localElements = (ArrayList<Element>) globalElement.getElementValues("LOCAL_ELEMENTS");
      for (int i = 0; i < localElements.size(); i++) {
        System.out.println(
            "LOCAL_ELEMENTS do elemento global " + globalElement.getLabel() + ":  " + localElements.get(i).getLabel());
      }
    }

  }

  /**
   * testCreateGlDofs.
   */
  public void testCreateGlDofs() {
    System.out.println("\n### testCreateGlDofs");

    globalSetuperGfem.createGlDofs();

    Model global = this.gldm.getGlobalModel();

    for (Node node : global.getNodesList()) {
      for (int i = 0; i < node.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
        System.out.println("Nó " + node.getLabel() + " " + node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i));
      }

      for (int i = 0; i < node.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
        System.out.println("Nó " + node.getLabel() + " " + node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i));
      }

    }
  }

  /**
   * testEraseGfemGlobalDofs.
   */
  public void testEraseGfemGlobalDofs() { // Não funciona sem state variables nos nós!
    System.out.println("\n### testEraseGfemGlobalDofs");

    globalSetuperGfem.eraseGFemGlobalDofs();
  }

  /**
   * testBuildLocalModel.
   */
  public void testBuildLocalModel() {
    System.out.println("\n### testBuildLocalModel");

    localSetuperGfem.buildLocalModel();
  }

  /**
   * testGlobalLocalLinear.
   */
  public void testGlobalLocalLinear() {
    System.out.println("\n### testGlobalLocalLinear");

    glLinear.execute();
  }

  /**
   * testGlobalLocalLinear.
   */
  public void testGlobalCyclesLocalLinear() {
    System.out.println("\n### testGlobalLocalCyclesLinear");

    glCyclesLinear.execute();
  }

  /**
   * Modelo global - malha irregular.
   */
  public Model fillGlobalModel() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel("Global");

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(-10.000000, 10.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(-10.000000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(10.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0.000000, 10.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(10.000000, 10.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(-10.000000, -10.000000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(10.000000, -10.000000, 0.000000));
    n7.setLabel("7");

    // dof's

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);
    this.global.getNodesList().add(n5);
    this.global.getNodesList().add(n6);
    this.global.getNodesList().add(n7);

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

    n1.setNodeValues(Node.RESTRAINTS, ff);
    n2.setNodeValues(Node.RESTRAINTS, ff);
    n3.setNodeValues(Node.RESTRAINTS, ff);
    n4.setNodeValues(Node.RESTRAINTS, ff);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, tt);
    n7.setNodeValues(Node.RESTRAINTS, ft);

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
    this.global.getDegenerationsList().add(deg);

    // Elements
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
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
    e1.addDegeneration(deg); // clones the degeneration of Model
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1 = new GFemElement();
    elm1.setParametricElm(e1);

    ParametricElement e2 = new Triangular();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n4));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n5));
    int[] io2 = { 3, 0, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new T3());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    // e2.init();
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n6));
    inc3.add(new ElementNode(n7));
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n2));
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

    this.global.getElementsList().add(elm1);
    this.global.getElementsList().add(elm2);
    this.global.getElementsList().add(elm3);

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
    load.setNodalValues(n3, dpv1);
    load.setNodalValues(n7, dpv1);
    load.setNodalValues(n5, dpv1);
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

} // end class