package br.ufmg.dees.insane.model.gfemmodel;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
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

public class GlobalLocalDataManagerTest {

  /** The global model. */
  Model global;

  /** The local model. */
  Model local;
    
  /** The data manager (the link between different models). */
  GlobalLocalDataManager gldm = new GlobalLocalDataManager();
  
  /**
   * Sets up the Insane models for tests.
   */
  @Before
  public void setUp() {
    fillGlobalModel();
    fillLocalModel();   
  }
  
  @Test
  public void testGetGlobalModel() {
    gldm.setGlobalModel(global);
    assertEquals("Error: GLDM Global is different!", global, gldm.getGlobalModel());
    System.out.println(global);
    System.out.println(gldm.getGlobalModel());
  }
  
  @Test
  public void testGetLocalModels() {
    ArrayList<Model> localModels = new ArrayList<Model>();
    localModels.add(local);
    gldm.setLocalModelsList(localModels);
    assertEquals("Error: GLDM Local is different!", local, gldm.getLocalModelsList().get(0));    
    System.out.println(local);
    System.out.println(gldm.getLocalModelsList().get(0));
  }

  // ### GLOBAL ###
  
  /**
   * This method builds a simple global numerical model, i.e., fills the 
   * essential lists and attributes of a Insane Model, to perform some
   * tests regarding the communication between the two model types of a
   * Global-Local strategy.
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
   * >1---------2---------4 ---> ____x 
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
    n8.setLabel("9");
    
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
    String enrichNode = "n5";
    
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
    inc1.add(new ElementNode(n5));
    inc1.add(new ElementNode(n4));
    int[] io1 = {2, 2, 0};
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
    
    
    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n5));
    int[] io2 = {2, 2, 0};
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
    
    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n7));
    int[] io3 = {2, 2, 0};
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
    
    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n8));
    int[] io4 = {2, 2, 0};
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
  
  } //end fillGlobalModel

  // ### LOCAL ### (same model)
  
  /**
   * This method builds a simple local numerical model, i.e., fills the 
   * essential lists and attributes of a Insane Model, to perform some
   * tests regarding the communication between the two model types of a
   * Global-Local strategy.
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
   * >1---------2---------4 ---> ____x 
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
    n8.setLabel("9");
    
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
    String enrichNode = "n5";
    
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
    ParametricElement e1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n5));
    inc1.add(new ElementNode(n4));
    int[] io1 = {2, 2, 0};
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
    
    
    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n5));
    int[] io2 = {2, 2, 0};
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
    
    ParametricElement e3 = new Quadrilateral();
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n7));
    int[] io3 = {2, 2, 0};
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
    
    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n8));
    int[] io4 = {2, 2, 0};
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
      
  } //end fillLocalModel
  
 

} // end class
