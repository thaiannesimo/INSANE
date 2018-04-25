package br.ufmg.dees.insane.model.gfemmodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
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
 * Test class to check the mapping of degenerations between different models.
 * 
 * @author Humberto Monteiro
 *
 */
public class DegenerationMappingTest {

  // # MAIN #

  /**
   * Main to run this class as java app.
   */
  public static void main(String[] args) {
    DegenerationMappingTest test = new DegenerationMappingTest();
    test.setUp();
    test.testMapIntegrationPointsBetweenModels();
    test.testGetNaturalCoords();
    test.testGetNaturalCoords2();
  }

  // # CLASS METHODS AND TESTS #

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
   * testMapIntegrationPointsBetweenModels.
   */
  public void testMapIntegrationPointsBetweenModels() {
    // System.out.println("\n### testMapIntegrationPointsBetweenModels");
    System.out.println("Model 1: " + global);
    System.out.println("Model 2: " + local);
    System.out.println("");
    ArrayList<Degeneration> mappedDgn = gldm.mapIntegrationPointsBetweenModels(global, local);
    for (int i = 0; i < mappedDgn.size(); i++) {
      System.out.println("Mapped Degeneration (" + (i + 1) + "): " + mappedDgn.get(i));
      System.out.println("Representation: " + mappedDgn.get(i).getRepresentation());
      String natCoord = "Natural Coord.: ";
      for (int j = 0; j < mappedDgn.get(i).getRepresentation().getNaturalcoords().toDouble().length; j++) {
        natCoord += mappedDgn.get(i).getRepresentation().getNaturalcoords().toDouble()[j] + "; ";
      }
      System.out.println(natCoord + "\n");
    }
  }

  /**
   * testGetNaturalCoords.
   */
  public void testGetNaturalCoords() {
    System.out.println("\n### testGetNaturalCoords");
    IPoint3d point = new IPoint3d(0.0, 0.0, 0.0);
    System.out.println("Cart. Coord.: " + point.getX() + "; " + point.getY() + "; " + point.getZ());
    IPoint3d natCoord = this.local.getElement("el1").getNaturalCoords(point);
    String print = "Natural Coord.: ";
    for (int i = 0; i < natCoord.getCoords().length; i++) {
      print += natCoord.getCoords()[i] + "; ";
    }
    System.out.println(print);
  }

  /**
   * testGetNaturalCoords2.
   */
  public void testGetNaturalCoords2() {
    System.out.println("\n### testGetNaturalCoords2");
    IPoint3d point = new IPoint3d(0.0, 0.0, 0.0);
    System.out.println("Cart. Coord.: " + point.getX() + "; " + point.getY() + "; " + point.getZ());
    INaturalCoords natCoord = this.local.getElement("el1").getNaturalCoords2(point);
    String print = "Natural Coord.: ";
    for (int i = 0; i < natCoord.toDouble().length; i++) {
      print += natCoord.toDouble()[i] + "; ";
    }
    System.out.println(print);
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
   * >4----3 --->  thick=1.0
   *  |    |
   *  | e1 |
   *  |    |    1.0
   * >1----2 ---> ____x 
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
    Node n2 = new Node(new IPoint3d(10, 0, 0));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(10, 10, 0));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0, 10, 0));
    n4.setLabel("4");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);

    this.global.getNodesList().add(n1);
    this.global.getNodesList().add(n2);
    this.global.getNodesList().add(n3);
    this.global.getNodesList().add(n4);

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
    deg.setOriginalLabel("deg");
    this.global.getDegenerationsList().add(deg);

    // Elements
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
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

    this.global.getElementsList().add(e1);

    // Loadings
    FemLoading load = new FemLoading();
    load.setLabel("load");
    DoublePointValues dpv = new DoublePointValues();
    dpv.addPointValue(1.0);
    dpv.addPointValue(0.0);
    load.setNodalValues(n2, dpv);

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
   * >4---3 ---> thick=1.0
   *  |\e2|
   *  | \ |
   *  |e1\|    1.0
   * >1---2 ---> ____x 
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
    Node n2 = new Node(new IPoint3d(10, 0, 0));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(10, 10, 0));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0, 10, 0));
    n4.setLabel("4");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);

    this.local.getNodesList().add(n1);
    this.local.getNodesList().add(n2);
    this.local.getNodesList().add(n3);
    this.local.getNodesList().add(n4);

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
    inc1.add(new ElementNode(n4));
    int[] io1 = { 3, 0, 0 };
    ParametricElement e1 = new Triangular();
    e1.setLabel("el1");
    e1.setIntegrationOrder(io1);
    e1.setIncidence(inc1);
    e1.setAnalysisModel(am);
    e1.setGlobalAnalysisModel(am);
    e1.setShape(new T3());
    e1.setProblemDriver(pd);
    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e1.addDegeneration(deg); // clones the degeneration of Model
    e1.init(); // creates the other integration points of the element

    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n4));
    int[] io2 = { 3, 0, 0 };
    ParametricElement e2 = new Triangular();
    e2.setLabel("el2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new T3());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg); // clones the degeneration of Model
    e2.init(); // creates the other integration points of the element

    this.local.getElementsList().add(e1);
    this.local.getElementsList().add(e2);

    ArrayList<Model> lmList = new ArrayList<Model>();
    lmList.add(this.local);

    this.gldm.setLocalModelsList(lmList);

  } // end fillLocalModel

}
