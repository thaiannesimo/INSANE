package br.ufmg.dees.insane.model.gfemmodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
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
 * This class test some methods of the GlobalLocalDataManager.
 * 
 * <p>It fills two models and performs simples tests using them. Each test method has the same name
 * of the original method, with the prefix test-. A main method is used to run the test class as a
 * java application.
 * 
 * <p>The models are constructed inside {@link #fillGlobalModel()} and {@link #fillLocalModel()}.
 * 
 * @author Humberto Monteiro
 *
 */
public class GlobalLocalDataManagerTest {

  // # MAIN TO CALL THE TESTS #

  /**
   * Main method to run the tests.
   * 
   * <p>ATTENTION! Take a look at each method to see what they're doing.
   * 
   * <p>*NOTE 1*: If you change the models, take a look at each test method and see if they are
   * checking what needs to be checked.
   * 
   * <p>*NOTE 2*: If you want to check whether a node is inside a local model, go to the method that
   * test this feature and change the node!
   * 
   * <p>etc.
   * 
   * @param args string
   */
  public static void main(String[] args) {
    GlobalLocalDataManagerTest test = new GlobalLocalDataManagerTest();
    test.setUp();
    test.testGetGlobalModel();
    test.testGetLocalModels();
    test.testGetIntegrationPointsFromModel();
    test.testGetNodeCloud();
    test.testGetModelHalfEdgeDataStructure();
    test.testGetModelBoundaryEdges();
    test.testGetModelBoundaryVertices();
    test.testGetAllGlobalElements();
    test.testIsGlobalNodeInAnyLocalModel();
    test.testIsGlobalNodeInLocalModel();
    test.testMapIntegrationPointsBetweenModels();

    // gldmTest.testGetAllLocalModelsHalfEdgeDataStructures();
    // gldmTest.testGetAllLocalModelsBoundaryEdges();
    // gldmTest.testGetAllLocalElements();
  }

  // ------------------------------------------------------------------------

  // # TEST CLASS ATTRIBUTES AND METHODS #

  /** The global model. */
  Model global;

  /** The local model. */
  Model local;

  /** The data manager (the link between different models). */
  GlobalLocalDataManager gldm = new GlobalLocalDataManager();

  /**
   * Sets up the Insane models for tests.
   */
  public void setUp() {
    fillGlobalModel();
    fillLocalModel();
  }

  /**
   * testGetGlobalModel.
   */
  public void testGetGlobalModel() {
    System.out.println("\n### testGetGlobalModel");
    System.out.println("Global Model: " + gldm.getGlobalModel());
  }

  /**
   * testGetLocalModels.
   */
  public void testGetLocalModels() {
    System.out.println("\n### testGetLocalModels");
    for (int i = 0; i < gldm.getLocalModelsList().size(); i++) {
      System.out.println("Local Model " + (i + 1) + ": " + gldm.getLocalModelsList().get(i));
    }
  }

  /**
   * testGetIntegrationPointsFromModel.
   */
  public void testGetIntegrationPointsFromModel() {
    System.out.println("\n### testGetIntegrationPointsFromModel");
    System.out.println("*Test Model: " + global);
    for (int i = 0; i < gldm.getIntegrationPointsFromModel(global).size(); i++) {
      System.out.println("PG" + (i + 1) + ": " + gldm.getIntegrationPointsFromModel(global).get(i));
    }
  }

  /**
   * testGetNodeCloud.
   */
  public void testGetNodeCloud() {
    System.out.println("\n### testGetNodeCloud");
    Node node = global.getNodesList().get(0);
    System.out.println("*Test Model: " + global);
    for (int i = 0; i < gldm.getNodeCloud(node, global).size(); i++) {
      Element elem = gldm.getNodeCloud(node, global).get(i);
      System.out.println("Element " + elem.getLabel() + " belongs to node " + node.getLabel() + " cloud");
    }
  }

  /**
   * testGetModelHalfEdgeDataStructure.
   */
  public void testGetModelHalfEdgeDataStructure() {
    System.out.println("\n### testGetModelHalfEdgeDataStructure");
    System.out.println("*Test Model: " + global);
    System.out.println(gldm.getModelHalfEdgeDataStructure(global).getSummary());
  }

  /**
   * testGetAllLocalModelsHalfEdgeDataStructures.
   */
  public void testGetAllLocalModelsHalfEdgeDataStructures() {
    // adding two more models - erase them from GLDM later!
    gldm.getLocalModelsList().add(1, local);
    gldm.getLocalModelsList().add(2, local);
    System.out.println("\n### testGetAllLocalModelsHalfEdgeDataStructures");
    for (int i = 0; i < gldm.getAllLocalModelsHalfEdgeDataStructures().size(); i++) {
      System.out.println("*Local Model " + (i + 1) + ": " + gldm.getLocalModelsList().get(i));
      System.out.println(gldm.getAllLocalModelsHalfEdgeDataStructures().get(i).getSummary());
    }
  }

  /**
   * testGetModelBoundaryEdges.
   */
  public void testGetModelBoundaryEdges() {
    System.out.println("\n### testGetModelBoundaryEdges");
    System.out.println("*Test Model: " + global);
    for (int i = 0; i < gldm.getModelBoundaryEdges(global).size(); i++) {
      Edge edge = gldm.getModelBoundaryEdges(global).get(i);
      System.out.println("Edge (" + (i + 1) + "): " + edge.getVStart().getId() + "-" + edge.getVEnd().getId());
    }
  }

  /**
   * testGetModelBoundaryVertices.
   */
  public void testGetModelBoundaryVertices() {
    System.out.println("\n### testGetModelBoundaryVertices");
    System.out.println("*Test Model: " + global);
    for (Vertex vertex : gldm.getModelBoundaryVertices(global)) {
      System.out.print(vertex.getId() + "; ");
    }
    System.out.println("");
  }

  /**
   * testGetAllLocalModelsBoundaryEdges.
   */
  public void testGetAllLocalModelsBoundaryEdges() {
    System.out.println("\n### testGetAllLocalModelsBoundaryEdges");
    for (int i = 0; i < gldm.getAllLocalModelsBoundaryEdges().size(); i++) {
      System.out.println("\n*Local Model " + (i + 1) + ": " + gldm.getLocalModelsList().get(i));
      for (int j = 0; j < gldm.getAllLocalModelsBoundaryEdges().get(i).size(); j++) {
        System.out.println(
            "Edge (" + (j + 1) + "): " + gldm.getAllLocalModelsBoundaryEdges().get(i).get(j).getVStart().getId() + "-"
                + gldm.getAllLocalModelsBoundaryEdges().get(i).get(j).getVEnd().getId());
      }
    }
  }

  /**
   * testGetAllGlobalElements.
   */
  public void testGetAllGlobalElements() {
    System.out.println("\n### testGetAllGlobalElements");
    System.out.println("*Test Model: " + global);
    for (Element element : gldm.getAllGlobalElements()) {
      System.out.println("Element " + element.getLabel() + " (" + element + ")");
    }
  }

  /**
   * testGetAllLocalElements.
   */
  public void testGetAllLocalElements() {
    System.out.println("\n### testGetAllGlobalElements");
    for (Element element : gldm.getAllLocalElements()) {
      System.out.println("Element " + element.getLabel() + " (" + element + ")");
    }
  }

  /**
   * testIsGlobalNodeInAnyLocalModel.
   */
  public void testIsGlobalNodeInAnyLocalModel() {
    System.out.println("\n### testIsGlobalNodeInAnyLocalModel");
    Node node = global.getNodesList().get(0);
    if (gldm.isGlobalNodeInAnyLocalModel(node)) {
      System.out.println(
          gldm.isGlobalNodeInAnyLocalModel(node) + ": Global Node (" + node.getLabel() + ") IS IN some Local Model");
    } else {
      System.out.println(
          gldm.isGlobalNodeInAnyLocalModel(node) + ": Global Node (" + node.getLabel() + ") IS NOT IN any Local Model");
    }
  }

  /**
   * testIsGlobalNodeInLocalModel.
   */
  public void testIsGlobalNodeInLocalModel() {
    System.out.println("\n### testIsGlobalNodeInLocalModel");
    Node node = global.getNodesList().get(0);
    if (gldm.isGlobalNodeInLocalModel(node, local)) {
      System.out.println(gldm.isGlobalNodeInLocalModel(node, local) + ": Global Node (" + node.getLabel()
          + ") IS IN Local Model (" + local + ")");
    } else {
      System.out.println(gldm.isGlobalNodeInLocalModel(node, local) + ": Global Node (" + node.getLabel()
          + ") IS NOT IN Local Model (" + local + ")");
    }
  }

  /**
   * testMapIntegrationPointsBetweenModels.
   */
  public void testMapIntegrationPointsBetweenModels() {
    System.out.println("\n### testMapIntegrationPointsBetweenModels");
    System.out.println("[Test I]\n");
    System.out.println("Model 1: " + global);
    System.out.println("Model 2: " + local);
    ArrayList<Degeneration> mappedDgn = gldm.mapIntegrationPointsBetweenModels(global, local);
    System.out.println("");
    for (int i = 0; i < mappedDgn.size(); i++) {
      System.out.println("Mapped Degeneration (" + (i + 1) + "): " + mappedDgn.get(i));
      System.out.println("Representation: " + mappedDgn.get(i).getRepresentation());
      String natCoord = "Natural Coord.: ";
      for (int j = 0; j < mappedDgn.get(i).getRepresentation().getNaturalcoords().toDouble().length; j++) {
        natCoord += mappedDgn.get(i).getRepresentation().getNaturalcoords().toDouble()[j] + "; ";
      }
      System.out.println(natCoord + "\n");
    }
    System.out.println("[Test II]\n");
    DegenerationMappingTest dgnmapTest = new DegenerationMappingTest();
    dgnmapTest.setUp();
    dgnmapTest.testMapIntegrationPointsBetweenModels();
  }

  // ### GLOBAL ###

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
   * >7---------8---------9 --->1.0 
   *  |         |         |
   *  |   e3    |   e4    |
   *  |         |         |
   * >4---------5---------6 --->     thick=1.0
   *  |         |         |
   *  |   e1    |   e2    |
   *  |         |         |
   * >1---------2---------3 ---> ____x 
   *  ^
   * </pre>
   * 
   */
  private void fillGlobalModel() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel("Global");

    // Analysis Model
    AnalysisModel am = new PlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    this.global.setProblemDriver(pd);

    // Nodes
    Node n1 = new Node(new IPoint3d(0, 0, 0));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(1, 0, 0));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2, 0, 0));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0, 1, 0));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(1, 1, 0));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(2, 1, 0));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(0, 2, 0));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(1, 2, 0));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(2, 2, 0));
    n9.setLabel("9");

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

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);
    this.global.getNodesList().add(n5);
    this.global.getNodesList().add(n6);
    this.global.getNodesList().add(n7);
    this.global.getNodesList().add(n8);
    this.global.getNodesList().add(n9);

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
    n4.setNodeValues(Node.RESTRAINTS, tf);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, tf);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);

    // 'Enrichments'
    // enriched node
    // String enrichNode = "n5";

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
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n5));
    inc1.add(new ElementNode(n4));
    ParametricElement e1 = new Quadrilateral();
    int[] io1 = { 2, 2, 0 };
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    e1.init(); // creates the other integration points of the element

    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n5));
    int[] io2 = { 2, 2, 0 };
    ParametricElement e2 = new Quadrilateral();
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    e2.init();

    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n7));
    int[] io3 = { 2, 2, 0 };
    ParametricElement e3 = new Quadrilateral();
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    e3.init();

    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n8));
    int[] io4 = { 2, 2, 0 };
    ParametricElement e4 = new Quadrilateral();
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    e4.init();

    this.global.getElementsList().add(e1);
    this.global.getElementsList().add(e2);
    this.global.getElementsList().add(e3);
    this.global.getElementsList().add(e4);

    // Loadings
    FemLoading load = new FemLoading();
    load.setLabel("load");
    DoublePointValues dpv = new DoublePointValues();
    dpv.addPointValue(1.0);
    dpv.addPointValue(0.0);
    load.setNodalValues(n3, dpv);
    load.setNodalValues(n6, dpv);
    load.setNodalValues(n9, dpv);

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

  } // end fillGlobalModel

  // ### LOCAL ### (same model)

  /**
   * This method builds a simple local numerical model, i.e., fills the essential lists and
   * attributes of a Insane Model, to perform some tests regarding the communication between the two
   * model types of a Global-Local strategy.
   * 
   * <p>The test model is:
   * 
   * <pre>
   *  |y
   *  |
   * >7---------8---------9 --->1.0 
   *  |         |         |
   *  |   e3    |   e4    |
   *  |         |         |
   * >4---------5---------6 --->     thick=1.0
   *  |         |         |
   *  |   e1    |   e2    |
   *  |         |         |
   * >1---------2---------3 ---> ____x 
   *  ^
   * </pre>
   * 
   */
  private void fillLocalModel() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("Local");

    // Analysis Model
    AnalysisModel am = new PlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    this.local.setProblemDriver(pd);

    // Nodes
    Node n1 = new Node(new IPoint3d(0, 0, 0));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(1, 0, 0));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(2, 0, 0));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0, 1, 0));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(1, 1, 0));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(2, 1, 0));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(0, 2, 0));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(1, 2, 0));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(2, 2, 0));
    n9.setLabel("9");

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

    this.local.getNodesList().add(n1);
    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);
    this.local.getNodesList().add(n5);
    this.local.getNodesList().add(n6);
    this.local.getNodesList().add(n7);
    this.local.getNodesList().add(n8);
    this.local.getNodesList().add(n9);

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
    n4.setNodeValues(Node.RESTRAINTS, tf);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, tf);
    n8.setNodeValues(Node.RESTRAINTS, ff);
    n9.setNodeValues(Node.RESTRAINTS, ff);

    // 'Enrichments'
    // enriched node
    // String enrichNode = "n5";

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

    // Elements
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n5));
    inc1.add(new ElementNode(n4));
    int[] io1 = { 2, 2, 0 };
    ParametricElement e1 = new Quadrilateral();
    e1.setLabel("e1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new Q4());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    e1.init(); // creates the other integration points of the element

    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n5));
    int[] io2 = { 2, 2, 0 };
    ParametricElement e2 = new Quadrilateral();
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new Q4());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    e2.init();

    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n7));
    int[] io3 = { 2, 2, 0 };
    ParametricElement e3 = new Quadrilateral();
    e3.setLabel("e3");
    e3.setIntegrationOrder(io3);
    e3.setIncidence(inc3);
    e3.setAnalysisModel(am);
    e3.setGlobalAnalysisModel(am);
    e3.setShape(new Q4());
    e3.setProblemDriver(pd);
    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e3.addDegeneration(deg);
    e3.init();

    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n8));
    int[] io4 = { 2, 2, 0 };
    ParametricElement e4 = new Quadrilateral();
    e4.setLabel("e4");
    e4.setIntegrationOrder(io4);
    e4.setIncidence(inc4);
    e4.setAnalysisModel(am);
    e4.setGlobalAnalysisModel(am);
    e4.setShape(new Q4());
    e4.setProblemDriver(pd);
    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e4.addDegeneration(deg);
    e4.init();

    this.local.getElementsList().add(e1);
    this.local.getElementsList().add(e2);
    this.local.getElementsList().add(e3);
    this.local.getElementsList().add(e4);

    ArrayList<Model> lmList = new ArrayList<Model>();
    lmList.add(this.local);

    this.gldm.setLocalModelsList(lmList);

  } // end fillLocalModel

} // end class
