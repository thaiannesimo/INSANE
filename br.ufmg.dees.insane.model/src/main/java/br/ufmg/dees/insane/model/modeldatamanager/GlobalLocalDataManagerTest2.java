package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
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
 * This class test some methods of the GlobalLocalDataManager
 * 
 * <p>It fills two models and performs simples tests using them. Each test method
 * has the same name of the original method, with the prefix test-. A main
 * method is used to run the test class as a java application.
 * 
 * <p>The models are constructed inside {@link #fillGlobalModel()} and
 * {@link #fillLocalModel()}.
 * 
 * @author Humberto Monteiro e Gabriela Fonseca
 *
 */
public class GlobalLocalDataManagerTest2 {

  // # TEST CLASS ATTRIBUTES #

  /** The global model. */
  Model global;

  /** The local model. */
  Model local;

  /** The data manager (the link between different models). */
  GlobalLocalDataManager gldm = new GlobalLocalDataManager();

  // # END TEST CLASS ATTRIBUTES #

  // # MAIN TO CALL THE TESTS #
  /**
   * Main method to run the tests.
   * 
   * <p>ATTENTION! Take a look at each method to see what they're doing.
   * 
   * <p>*NOTE 1*: If you change the models, take a look at each test method and see
   * if they are checking what needs to be checked.
   * 
   * <p>etc.
   * 
   * @param args string
   */
  public static void main(String[] args) {
    GlobalLocalDataManagerTest2 gldmTest2 = new GlobalLocalDataManagerTest2();

    gldmTest2.setUp();

  }

  // # TEST CLASS METHODS #

  /**
   * Sets up the Insane models for tests.
   */
  public void setUp() {
    fillGlobalModel();
    fillLocalModel();

  }

  /**
   * Modelo global - malha irregular. Retorna o modelo global para uso na classe
   * BuildFemModelTest.
   */
  public Model fillGlobalModel() {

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

    ParametricElement e2 = new Triangular();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n4));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n5));
    int[] io2 = { 1, 0, 0 };
    e2.setLabel("e2");
    e2.setIntegrationOrder(io2);
    e2.setIncidence(inc2);
    e2.setAnalysisModel(am);
    e2.setGlobalAnalysisModel(am);
    e2.setShape(new T3());
    e2.setProblemDriver(pd);
    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e2.addDegeneration(deg);
    e2.init();

    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n6));
    inc3.add(new ElementNode(n7));
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n2));
    int[] io3 = { 2, 2, 0 };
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

    this.global.getElementsList().add(e1);
    this.global.getElementsList().add(e2);
    this.global.getElementsList().add(e3);
    
 // Loadings
    FemLoading load = new FemLoading();
    load.setLabel("load");
    DoublePointValues dpv = new DoublePointValues();
    dpv.addPointValue(1.0);
    dpv.addPointValue(0.0);
    load.setNodalValues(n3, dpv);
    load.setNodalValues(n7, dpv);
    load.setNodalValues(n5, dpv);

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
   * Modelo local - malha irregular. Divisions = 2.
   */
  public Model fillLocalModel() {

    // Model
    this.local = new GFemModel();

    // Label
    this.local.setLabel("local");

    // Analysis Model
    AnalysisModel am = new PlaneStress();
    this.local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    this.local.setProblemDriver(pd);

    // Nodes

    Node n1 = new Node(new IPoint3d(0.000000, 10.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(-5.000000, 10.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(-2.500000, 5.00000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(5.00000, 5.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(-10.000000, 10.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(-10.000000, 5.000000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(10.000000, 0.00000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(-10.000000, 0.00000, 0.000000));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(10.000000, 5.00000, 0.000000));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(5.000000, 10.0000, 0.000000));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(10.000000, 10.00000, 0.000000));
    n12.setLabel("12");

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
    n10.setNodeValues(Node.RESTRAINTS, ff);
    n11.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);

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

    ParametricElement e01 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
    inc1.add(new ElementNode(n4));
    int[] io1 = { 2, 2, 0 };
    e01.setLabel("e01");
    e01.setIntegrationOrder(io1);
    e01.setIncidence(inc1);
    e01.setAnalysisModel(am);
    e01.setGlobalAnalysisModel(am);
    e01.setShape(new Q4());
    e01.setProblemDriver(pd);
    e01.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e01.addDegeneration(deg);
    e01.init();

    ParametricElement e02 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n5));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n3));
    int[] io2 = { 2, 2, 0 };
    e02.setLabel("e02");
    e02.setIntegrationOrder(io2);
    e02.setIncidence(inc2);
    e02.setAnalysisModel(am);
    e02.setGlobalAnalysisModel(am);
    e02.setShape(new Q4());
    e02.setProblemDriver(pd);
    e02.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e02.addDegeneration(deg);
    e02.init();

    ParametricElement e03 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n3));
    inc3.add(new ElementNode(n7));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n4));
    int[] io3 = { 2, 2, 0 };
    e03.setLabel("e03");
    e03.setIntegrationOrder(io3);
    e03.setIncidence(inc3);
    e03.setAnalysisModel(am);
    e03.setGlobalAnalysisModel(am);
    e03.setShape(new Q4());
    e03.setProblemDriver(pd);
    e03.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e03.addDegeneration(deg);
    e03.init();

    ParametricElement e04 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n7));
    inc4.add(new ElementNode(n3));
    int[] io4 = { 2, 2, 0 };
    e04.setLabel("e04");
    e04.setIntegrationOrder(io4);
    e04.setIncidence(inc4);
    e04.setAnalysisModel(am);
    e04.setGlobalAnalysisModel(am);
    e04.setShape(new Q4());
    e04.setProblemDriver(pd);
    e04.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e04.addDegeneration(deg);
    e04.init();

    ParametricElement e05 = new Triangular();
    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
    inc5.add(new ElementNode(n8));
    inc5.add(new ElementNode(n10));
    inc5.add(new ElementNode(n4));
    int[] io5 = { 1, 0, 0 };
    e05.setLabel("e05");
    e05.setIntegrationOrder(io5);
    e05.setIncidence(inc5);
    e05.setAnalysisModel(am);
    e05.setGlobalAnalysisModel(am);
    e05.setShape(new T3());
    e05.setProblemDriver(pd);
    e05.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e05.addDegeneration(deg);
    e05.init();

    ParametricElement e06 = new Triangular();
    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
    inc6.add(new ElementNode(n10));
    inc6.add(new ElementNode(n11));
    inc6.add(new ElementNode(n4));
    int[] io6 = { 1, 0, 0 };
    e06.setLabel("e06");
    e06.setIntegrationOrder(io6);
    e06.setIncidence(inc6);
    e06.setAnalysisModel(am);
    e06.setGlobalAnalysisModel(am);
    e06.setShape(new T3());
    e06.setProblemDriver(pd);
    e06.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e06.addDegeneration(deg);
    e06.init();

    ParametricElement e07 = new Triangular();
    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
    inc7.add(new ElementNode(n10));
    inc7.add(new ElementNode(n12));
    inc7.add(new ElementNode(n11));
    int[] io7 = { 1, 0, 0 };
    e07.setLabel("e07");
    e07.setIntegrationOrder(io7);
    e07.setIncidence(inc7);
    e07.setAnalysisModel(am);
    e07.setGlobalAnalysisModel(am);
    e07.setShape(new T3());
    e07.setProblemDriver(pd);
    e07.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e07.addDegeneration(deg);
    e07.init();

    ParametricElement e08 = new Triangular();
    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
    inc8.add(new ElementNode(n11));
    inc8.add(new ElementNode(n1));
    inc8.add(new ElementNode(n4));
    int[] io8 = { 1, 0, 0 };
    e08.setLabel("e08");
    e08.setIntegrationOrder(io8);
    e08.setIncidence(inc8);
    e08.setAnalysisModel(am);
    e08.setGlobalAnalysisModel(am);
    e08.setShape(new T3());
    e08.setProblemDriver(pd);
    e08.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e08.addDegeneration(deg);
    e08.init();

    this.local.getElementsList().add(e01);
    this.local.getElementsList().add(e02);
    this.local.getElementsList().add(e03);
    this.local.getElementsList().add(e04);
    this.local.getElementsList().add(e05);
    this.local.getElementsList().add(e06);
    this.local.getElementsList().add(e07);
    this.local.getElementsList().add(e08);

    ArrayList<Model> lmList = new ArrayList<Model>();
    lmList.add(this.local);

    this.gldm.setLocalModelsList(lmList);

    return local;

  } // end filllocalModel

}
