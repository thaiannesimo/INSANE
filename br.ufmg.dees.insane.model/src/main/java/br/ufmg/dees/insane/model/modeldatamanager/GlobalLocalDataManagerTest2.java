package br.ufmg.dees.insane.model.modeldatamanager;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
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

public class GlobalLocalDataManagerTest2 {
  
  public static void main(String[] args) {

    Model global = GlobalLocalDataManagerTest2.fillGlobalModel();

    Model local = GlobalLocalDataManagerTest2.fillLocalModel();
    
    

    // Setar os modelos no objeto GlobalLocalDataManager
    GlobalLocalDataManager gldm = new GlobalLocalDataManager();
    gldm.setGlobalModel(global);

    ArrayList<Model> localModelsList = new ArrayList<Model>();
    localModelsList.add(local);
    gldm.setLocalModelsList(localModelsList);

    //Setar os dados para construção do prolema local no objeto GlobalLocalDataManager
    gldm.setLocalCenterPoint(new IPoint3d(0, 10, 0));
    gldm.setHeigth(5.0);
    gldm.setWidth(5.0);
    gldm.setDivisions(2);
    
    
    /*  //Teste getGlobalModelHalfEdgeDataStructure
    
    System.out.println("HEDS do modelo:");
    String modelHedsString = modelHeds.getSummary();
    System.out.println(modelHedsString);
    */

    /*  //Teste getElementHalfEdgeDataStructure
     * 
    HalfEdgeDataStructure elemHeds = gldm.getElementHalfEdgeDataStructure(global.getElement("e1"));
    System.out.println("HEDS do elemento e1:");
    String elemHEDSString = elemHeds.getSummary();
    System.out.println(elemHEDSString);
    */
    
      //Teste getGlobalElementsForLocalModel
      
    ArrayList<Element> localElementsByGLDM = gldm.getGlobalElementsForLocalModel();
    for (Element element : localElementsByGLDM) {
      System.out.println("Global Elements for Local Model:");
      System.out.println(element.getLabel());
    }
     
    
    
      //Teste getAllEnrichedGlobalNodes
     
    ArrayList<Node> globalEnriched = gldm.getAllEnrichedGlobalNodes();

    for (Node node : globalEnriched) {
     System.out.println("Global Enriched Nodes:");
      System.out.println(node.getLabel());
    }
    
    

     //Teste getBoundaryInformation

    gldm.setBoundaryInformationNumber(5);
    ArrayList<Integer> boundInf = gldm.getBoundaryInformation(local.getElement("e8"));
    System.out.println("Boundary Information do elemento local " + local.getElement("e1").getLabel() + "\t"+ ":" + boundInf);
    
    
    
    //Teste getLocalModelTFMHeds
    
    
    HalfEdgeDataStructure localMesh =  gldm.getLocalModelTFMHeds();
    System.out.println( "\nHEDS da malha local refinada:");
    System.out.println(localMesh.getSummary());
    
   
    

  }

  /**
   * This method builds a simple local numerical model, i.e., fills the essential
   * lists and attributes of a Insane Model, to perform some tests regarding the
   * communication between the two model types of a Global-Local strategy.
   * 
   * Desenho do modelo global dividindo cada aresta em duas (4x4 elementos).
   * 
   */

  public static Model fillLocalModel() {


    // Model
    Model local = new GFemModel();

    // Label
    local.setLabel("local");

    // Analysis Model
    AnalysisModel am = new PlaneStress();
    local.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    local.setProblemDriver(pd);

    // Nodes
   

    Node n11 = new Node(new IPoint3d(0.000000, -5.000000, 0.000000));
    n11.setLabel("11");

    Node n12 = new Node(new IPoint3d(0.000000, -10.000000, 0.000000));
    n12.setLabel("12");

    Node n13 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n13.setLabel("13");

   

    Node n16 = new Node(new IPoint3d(-5.000000, -5.000000, 0.000000));
    n16.setLabel("16");

    Node n17 = new Node(new IPoint3d(-5.000000, -10.000000, 0.000000));
    n17.setLabel("17");

    Node n18 = new Node(new IPoint3d(-5.000000, 0.000000, 0.000000));
    n18.setLabel("18");

   

    Node n21 = new Node(new IPoint3d(-10.000000, -5.000000, 0.000000));
    n21.setLabel("21");

    Node n22 = new Node(new IPoint3d(-10.000000, -10.000000, 0.000000));
    n22.setLabel("22");

    Node n23 = new Node(new IPoint3d(-10.000000, 0.000000, 0.000000));
    n23.setLabel("23");

    

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
  
    n11.setNodeValues(Node.DOF_LABELS, spv);
    n12.setNodeValues(Node.DOF_LABELS, spv);
    n13.setNodeValues(Node.DOF_LABELS, spv);
    
    n16.setNodeValues(Node.DOF_LABELS, spv);
    n17.setNodeValues(Node.DOF_LABELS, spv);
    n18.setNodeValues(Node.DOF_LABELS, spv);
   
    n21.setNodeValues(Node.DOF_LABELS, spv);
    n22.setNodeValues(Node.DOF_LABELS, spv);
    n23.setNodeValues(Node.DOF_LABELS, spv);
   

    
    local.getNodesList().add(n11);
    local.getNodesList().add(n12);
    local.getNodesList().add(n13);
   
    local.getNodesList().add(n16);
    local.getNodesList().add(n17);
    local.getNodesList().add(n18);
   
    local.getNodesList().add(n21);
    local.getNodesList().add(n22);
    local.getNodesList().add(n23);
   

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

  
    n11.setNodeValues(Node.RESTRAINTS, ff);
    n12.setNodeValues(Node.RESTRAINTS, ff);
    n13.setNodeValues(Node.RESTRAINTS, ff);
    
    n16.setNodeValues(Node.RESTRAINTS, ff);
    n17.setNodeValues(Node.RESTRAINTS, ff);
    n18.setNodeValues(Node.RESTRAINTS, ff);
    
    n21.setNodeValues(Node.RESTRAINTS, ff);
    n22.setNodeValues(Node.RESTRAINTS, ff);
    n23.setNodeValues(Node.RESTRAINTS, ff);
    

    // 'Enrichments'
    // enriched node
    // String enrichNode = "n5";

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    local.getMaterialsList().add(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    local.getDegenerationsList().add(deg);

    // Elements
   

    ParametricElement e9 = new Quadrilateral();
    ArrayList<ElementNode> inc9 = new ArrayList<ElementNode>();
    inc9.add(new ElementNode(n11));
    inc9.add(new ElementNode(n16));
    inc9.add(new ElementNode(n17));
    inc9.add(new ElementNode(n12));
    int[] io9 = { 2, 2, 0 };
    e9.setLabel("e9");
    e9.setIntegrationOrder(io9);
    e9.setIncidence(inc9);
    e9.setAnalysisModel(am);
    e9.setGlobalAnalysisModel(am);
    e9.setShape(new Q4());
    e9.setProblemDriver(pd);
    e9.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e9.addDegeneration(deg);
    e9.init();

    ParametricElement e10 = new Quadrilateral();
    ArrayList<ElementNode> inc10 = new ArrayList<ElementNode>();
    inc10.add(new ElementNode(n13));
    inc10.add(new ElementNode(n18));
    inc10.add(new ElementNode(n16));
    inc10.add(new ElementNode(n11));
    int[] io10 = { 2, 2, 0 };
    e10.setLabel("e10");
    e10.setIntegrationOrder(io10);
    e10.setIncidence(inc10);
    e10.setAnalysisModel(am);
    e10.setGlobalAnalysisModel(am);
    e10.setShape(new Q4());
    e10.setProblemDriver(pd);
    e10.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e10.addDegeneration(deg);
    e10.init();

  
    ParametricElement e13 = new Quadrilateral();
    ArrayList<ElementNode> inc13 = new ArrayList<ElementNode>();
    inc13.add(new ElementNode(n16));
    inc13.add(new ElementNode(n21));
    inc13.add(new ElementNode(n22));
    inc13.add(new ElementNode(n17));
    int[] io13 = { 2, 2, 0 };
    e13.setLabel("e13");
    e13.setIntegrationOrder(io13);
    e13.setIncidence(inc13);
    e13.setAnalysisModel(am);
    e13.setGlobalAnalysisModel(am);
    e13.setShape(new Q4());
    e13.setProblemDriver(pd);
    e13.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e13.addDegeneration(deg);
    e13.init();

    ParametricElement e14 = new Quadrilateral();
    ArrayList<ElementNode> inc14 = new ArrayList<ElementNode>();
    inc14.add(new ElementNode(n18));
    inc14.add(new ElementNode(n23));
    inc14.add(new ElementNode(n21));
    inc14.add(new ElementNode(n16));
    int[] io14 = { 2, 2, 0 };
    e14.setLabel("e14");
    e14.setIntegrationOrder(io14);
    e14.setIncidence(inc14);
    e14.setAnalysisModel(am);
    e14.setGlobalAnalysisModel(am);
    e14.setShape(new Q4());
    e14.setProblemDriver(pd);
    e14.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    e14.addDegeneration(deg);
    e14.init();

    
    local.getElementsList().add(e9);
    local.getElementsList().add(e10);
    local.getElementsList().add(e13);
    local.getElementsList().add(e14);
 

    // Loadings
    FemLoading load = new FemLoading();
    load.setLabel("load");
    DoublePointValues dpv = new DoublePointValues();
    dpv.addPointValue(1.0);
    dpv.addPointValue(0.0);
    load.setNodalValues(n22, dpv);
    load.setNodalValues(n17, dpv);
   
    load.setNodalValues(n12, dpv);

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

    local.getLoadingList().add(load);
    local.getLoadCombinationsList().add(lcomb);

    return local;

  } // end filllocalModel
   

  /**
   * This method builds a simple local numerical model, i.e., fills the essential
   * lists and attributes of a Insane Model, to perform some tests regarding the
   * communication between the two model types of a Global-Local strategy.
   * 
   * <p>
   * The test model is:
   * 
   * <pre>
   *  |y
   *  |
   * >7---------8---10----9 --->1.0 
   *  |         |         |
   *  |   e3    |       |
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
  
 
  
  public static Model fillGlobalModel() {

    // Model
    Model global = new GFemModel();

    // Label
    global.setLabel("Global");

    // Analysis Model
    AnalysisModel am = new PlaneStress();
    global.setGlobalAnalysisModel(am);
    
    

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    global.setProblemDriver(pd);

    // Nodes
    Node n1 = new Node(new IPoint3d(10.000000, -10.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(10.000000, 0.000000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0.000000, -10.000000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(10.000000, 10.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(0.000000, 10.000000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(-10.000000, 10.000000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(-10.000000, 0.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(-10.000000, -10.000000, 0.000000));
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

    global.getNodesList().add(n1);
    global.getNodesList().add(n2);
    global.getNodesList().add(n3);
    global.getNodesList().add(n4);
    global.getNodesList().add(n5);
    global.getNodesList().add(n6);
    global.getNodesList().add(n7);
    global.getNodesList().add(n8);
    global.getNodesList().add(n9);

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
    global.getMaterialsList().add(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("DEG_MODEL");
    global.getDegenerationsList().add(deg);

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

    ParametricElement e2 = new Quadrilateral();
    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n5));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n3));
    int[] io2 = { 2, 2, 0 };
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
    inc3.add(new ElementNode(n6));
    inc3.add(new ElementNode(n7));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n3));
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

    ParametricElement e4 = new Quadrilateral();
    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n8));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n4));
    inc4.add(new ElementNode(n3));
    int[] io4 = { 2, 2, 0 };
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

    global.getElementsList().add(e1);
    global.getElementsList().add(e2);
    global.getElementsList().add(e3);
    global.getElementsList().add(e4);

    return global;

  } // end fillGlobalModel
  
  
  
  
  
//  public static Model fillGlobalModel() {
//
//    // Model
//    Model global = new GFemModel();
//
//    // Label
//    global.setLabel("Global");
//
//    // Analysis Model
//    AnalysisModel am = new PlaneStress();
//    global.setGlobalAnalysisModel(am);
//    
//    
//
//    // Problem Driver
//    ProblemDriver pd = new GFemParametric();
//    global.setProblemDriver(pd);
//
//    Node n1 = new Node(new IPoint3d(-10.000000, 10.000000, 0.000000));
//    n1.setLabel("1");
//    Node n2 = new Node(new IPoint3d(-10.000000, 0.00000, 0.000000));
//    n2.setLabel("2");
//    Node n3 = new Node(new IPoint3d(10.000000, 0.000000, 0.000000));
//    n3.setLabel("3");
//    Node n4 = new Node(new IPoint3d(0.000000 ,10.00000, 0.000000));
//    n4.setLabel("4");
//    Node n5 = new Node(new IPoint3d(10.000000, 10.000000, 0.000000));
//    n5.setLabel("5");
//    Node n6 = new Node(new IPoint3d(-10.000000, -10.000000, 0.000000));
//    n6.setLabel("6");
//    Node n7 = new Node(new IPoint3d(10.000000 ,-10.000000 ,0.000000));
//    n7.setLabel("7");
//    
//
//    // dof's
//    StringPointValues spv = new StringPointValues();
//    spv.addPointValue("Dx");
//    spv.addPointValue("Dy");
//    n1.setNodeValues(Node.DOF_LABELS, spv);
//    n2.setNodeValues(Node.DOF_LABELS, spv);
//    n3.setNodeValues(Node.DOF_LABELS, spv);
//    n4.setNodeValues(Node.DOF_LABELS, spv);
//    n5.setNodeValues(Node.DOF_LABELS, spv);
//    n6.setNodeValues(Node.DOF_LABELS, spv);
//    n7.setNodeValues(Node.DOF_LABELS, spv);
//   
//
//    global.getNodesList().add(n1);
//    global.getNodesList().add(n2);
//    global.getNodesList().add(n3);
//    global.getNodesList().add(n4);
//    global.getNodesList().add(n5);
//    global.getNodesList().add(n6);
//    global.getNodesList().add(n7);
//    
//   
//
//    // Restraints
//    BooleanPointValues tt = new BooleanPointValues();
//    tt.addPointValue(true);
//    tt.addPointValue(true);
//    BooleanPointValues ff = new BooleanPointValues();
//    ff.addPointValue(false);
//    ff.addPointValue(false);
//    BooleanPointValues tf = new BooleanPointValues();
//    tf.addPointValue(true);
//    tf.addPointValue(false);
//
//  
//    n1.setNodeValues(Node.RESTRAINTS, tt);
//    n2.setNodeValues(Node.RESTRAINTS, ff);
//    n3.setNodeValues(Node.RESTRAINTS, ff);
//    n4.setNodeValues(Node.RESTRAINTS, tf);
//    n5.setNodeValues(Node.RESTRAINTS, ff);
//    n6.setNodeValues(Node.RESTRAINTS, ff);
//    n7.setNodeValues(Node.RESTRAINTS, tf);
//    
//   
//
//    // 'Enrichments'
//    // enriched node
//    String enrichNode = "n5";
//
//    // Materials
//    Material mat = Material.createInstance("LinearElasticIsotropic");
//    mat.setLabel("mat");
//    mat.setMaterialValues(Material.ELASTICITY, 20000);
//    mat.setMaterialValues(Material.POISSON, 0.2);
//    global.getMaterialsList().add(mat);
//
//    // Degenerations
//    PrescribedDegeneration deg = new PrescribedDegeneration();
//    deg.setThickness(1.0);
//    deg.setMaterial(mat);
//    global.getDegenerationsList().add(deg);
//
//    // Elements
//    ParametricElement e1 = new Quadrilateral();
//    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
//    inc1.add(new ElementNode(n1));
//    inc1.add(new ElementNode(n2));
//    inc1.add(new ElementNode(n3));
//    inc1.add(new ElementNode(n4));
//    int[] io1 = { 2, 2, 0 };
//    e1.setLabel("e1");
//    e1.setIntegrationOrder(io1);
//    e1.setIncidence(inc1);
//    e1.setAnalysisModel(am);
//    e1.setGlobalAnalysisModel(am);
//    e1.setShape(new Q4());
//    e1.setProblemDriver(pd);
//    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e1.addDegeneration(deg); // clones the degeneration of Model
//    e1.init(); // creates the other integration points of the element
//
//    ParametricElement e2 = new Quadrilateral();
//    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
//    inc2.add(new ElementNode(n4));
//    inc2.add(new ElementNode(n3));
//    inc2.add(new ElementNode(n5));
//    int[] io2 = { 2, 2, 0 };
//    e2.setLabel("e2");
//    e2.setIntegrationOrder(io2);
//    e2.setIncidence(inc2);
//    e2.setAnalysisModel(am);
//    e2.setGlobalAnalysisModel(am);
//    e2.setShape(new Q4());
//    e2.setProblemDriver(pd);
//    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e2.addDegeneration(deg);
//    e2.init();
//
//    ParametricElement e3 = new Quadrilateral();
//    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
//    inc3.add(new ElementNode(n6));
//    inc3.add(new ElementNode(n7));
//    inc3.add(new ElementNode(n3));
//    inc3.add(new ElementNode(n2));
//    int[] io3 = { 2, 2, 0 };
//    e3.setLabel("e3");
//    e3.setIntegrationOrder(io3);
//    e3.setIncidence(inc3);
//    e3.setAnalysisModel(am);
//    e3.setGlobalAnalysisModel(am);
//    e3.setShape(new Q4());
//    e3.setProblemDriver(pd);
//    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e3.addDegeneration(deg);
//    e3.init();
//
//    
//
//    global.getElementsList().add(e1);
//    global.getElementsList().add(e2);
//    global.getElementsList().add(e3);
//    
//    return global;
//
//  } // end fillGlobalModel
  
  
//  /**
//   * Local T3.
//   * Divisions = 2
//   * @return
//   */
//  public static Model fillLocalModel() {
//
//
//    // Model
//    Model local = new GFemModel();
//
//    // Label
//    local.setLabel("local");
//
//    // Analysis Model
//    AnalysisModel am = new PlaneStress();
//    local.setGlobalAnalysisModel(am);
//
//    // Problem Driver
//    ProblemDriver pd = new GFemParametric();
//    local.setProblemDriver(pd);
//
//    // Nodes
//   
//
//    Node n1 = new Node(new IPoint3d(0.000000, 10.000000, 0.000000));
//    n1.setLabel("1");
//    Node n2 = new Node(new IPoint3d(-5.000000, 10.00000, 0.000000));
//    n2.setLabel("2");
//    Node n3 = new Node(new IPoint3d(-2.500000 ,5.00000, 0.000000));
//    n3.setLabel("3");
//    Node n4 = new Node(new IPoint3d(5.00000 ,5.00000, 0.000000));
//    n4.setLabel("4");
//    Node n5 = new Node(new IPoint3d(-10.000000, 10.000000, 0.000000));
//    n5.setLabel("5");
//    Node n6 = new Node(new IPoint3d(-10.000000, 5.000000, 0.000000));
//    n6.setLabel("6");
//    Node n7 = new Node(new IPoint3d(0.000000 ,0.000000 ,0.000000));
//    n7.setLabel("7");
//    Node n8 = new Node(new IPoint3d(10.000000 ,0.00000, 0.000000));
//    n8.setLabel("8");
//    Node n9 = new Node(new IPoint3d(-10.000000 ,0.00000, 0.000000));
//    n9.setLabel("9");
//    Node n10 = new Node(new IPoint3d(10.000000 ,5.00000, 0.000000));
//    n10.setLabel("10");
//    Node n11 = new Node(new IPoint3d(5.000000 ,10.0000, 0.000000));
//    n11.setLabel("11");
//    Node n12 = new Node(new IPoint3d(10.000000 ,10.00000, 0.000000));
//    n12.setLabel("12");
//    
//
//    // dof's
//    StringPointValues spv = new StringPointValues();
//    spv.addPointValue("Dx");
//    spv.addPointValue("Dy");
//    n1.setNodeValues(Node.DOF_LABELS, spv);
//    n2.setNodeValues(Node.DOF_LABELS, spv);
//    n3.setNodeValues(Node.DOF_LABELS, spv);
//    n4.setNodeValues(Node.DOF_LABELS, spv);
//    n5.setNodeValues(Node.DOF_LABELS, spv);
//    n6.setNodeValues(Node.DOF_LABELS, spv);
//    n7.setNodeValues(Node.DOF_LABELS, spv);
//    n8.setNodeValues(Node.DOF_LABELS, spv);
//    n9.setNodeValues(Node.DOF_LABELS, spv);
//    n10.setNodeValues(Node.DOF_LABELS, spv);
//    n11.setNodeValues(Node.DOF_LABELS, spv);
//    n12.setNodeValues(Node.DOF_LABELS, spv);
//
//
//    local.getNodesList().add(n1);
//    local.getNodesList().add(n2);
//    local.getNodesList().add(n3);
//    local.getNodesList().add(n4);
//    local.getNodesList().add(n5);
//    local.getNodesList().add(n6);
//    local.getNodesList().add(n7);
//    local.getNodesList().add(n8);
//    local.getNodesList().add(n9);
//    local.getNodesList().add(n10);
//    local.getNodesList().add(n11);
//    local.getNodesList().add(n12);
//   
//
//    // Restraints
//    BooleanPointValues tt = new BooleanPointValues();
//    tt.addPointValue(true);
//    tt.addPointValue(true);
//    BooleanPointValues ff = new BooleanPointValues();
//    ff.addPointValue(false);
//    ff.addPointValue(false);
//    BooleanPointValues tf = new BooleanPointValues();
//    tf.addPointValue(true);
//    tf.addPointValue(false);
//
//  
//    n1.setNodeValues(Node.RESTRAINTS, tt);
//    n2.setNodeValues(Node.RESTRAINTS, ff);
//    n3.setNodeValues(Node.RESTRAINTS, ff);
//    n4.setNodeValues(Node.RESTRAINTS, tf);
//    n5.setNodeValues(Node.RESTRAINTS, ff);
//    n6.setNodeValues(Node.RESTRAINTS, ff);
//    n7.setNodeValues(Node.RESTRAINTS, tf);
//    n8.setNodeValues(Node.RESTRAINTS, ff);
//    n9.setNodeValues(Node.RESTRAINTS, ff);
//    n10.setNodeValues(Node.RESTRAINTS, ff);
//    n11.setNodeValues(Node.RESTRAINTS, ff);
//    n12.setNodeValues(Node.RESTRAINTS, ff);
//    
//
//    // 'Enrichments'
//    // enriched node
//    // String enrichNode = "n5";
//
//    // Materials
//    Material mat = Material.createInstance("LinearElasticIsotropic");
//    mat.setLabel("mat");
//    mat.setMaterialValues(Material.ELASTICITY, 20000);
//    mat.setMaterialValues(Material.POISSON, 0.2);
//    local.getMaterialsList().add(mat);
//
//    // Degenerations
//    PrescribedDegeneration deg = new PrescribedDegeneration();
//    deg.setThickness(1.0);
//    deg.setMaterial(mat);
//    local.getDegenerationsList().add(deg);
//
//    // Elements
//   
//
//    ParametricElement e1 = new Quadrilateral();
//    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
//    inc1.add(new ElementNode(n1));
//    inc1.add(new ElementNode(n2));
//    inc1.add(new ElementNode(n3));
//    inc1.add(new ElementNode(n4));
//    int[] io1 = { 2, 2, 0 };
//    e1.setLabel("e1");
//    e1.setIntegrationOrder(io1);
//    e1.setIncidence(inc1);
//    e1.setAnalysisModel(am);
//    e1.setGlobalAnalysisModel(am);
//    e1.setShape(new Q4());
//    e1.setProblemDriver(pd);
//    e1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e1.addDegeneration(deg);
//    e1.init();
//
//    ParametricElement e2 = new Quadrilateral();
//    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
//    inc2.add(new ElementNode(n2));
//    inc2.add(new ElementNode(n5));
//    inc2.add(new ElementNode(n6));
//    inc2.add(new ElementNode(n3));
//    int[] io2 = { 2, 2, 0 };
//    e2.setLabel("e2");
//    e2.setIntegrationOrder(io2);
//    e2.setIncidence(inc2);
//    e2.setAnalysisModel(am);
//    e2.setGlobalAnalysisModel(am);
//    e2.setShape(new Q4());
//    e2.setProblemDriver(pd);
//    e2.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e2.addDegeneration(deg);
//    e2.init();
//
//    ParametricElement e3 = new Quadrilateral();
//    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
//    inc3.add(new ElementNode(n3));
//    inc3.add(new ElementNode(n7));
//    inc3.add(new ElementNode(n8));
//    inc1.add(new ElementNode(n4));
//    int[] io3 = { 2, 2, 0 };
//    e3.setLabel("e3");
//    e3.setIntegrationOrder(io3);
//    e3.setIncidence(inc3);
//    e3.setAnalysisModel(am);
//    e3.setGlobalAnalysisModel(am);
//    e3.setShape(new Q4());
//    e3.setProblemDriver(pd);
//    e3.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e3.addDegeneration(deg);
//    e3.init();
//  
//    ParametricElement e4 = new Quadrilateral();
//    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
//    inc4.add(new ElementNode(n6));
//    inc4.add(new ElementNode(n9));
//    inc4.add(new ElementNode(n7));
//    inc1.add(new ElementNode(n3));
//    int[] io4 = { 2, 2, 0 };
//    e4.setLabel("e4");
//    e4.setIntegrationOrder(io4);
//    e4.setIncidence(inc4);
//    e4.setAnalysisModel(am);
//    e4.setGlobalAnalysisModel(am);
//    e4.setShape(new Q4());
//    e4.setProblemDriver(pd);
//    e4.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e4.addDegeneration(deg);
//    e4.init();
//
//    
//    ParametricElement e5 = new Quadrilateral();
//    ArrayList<ElementNode> inc5 = new ArrayList<ElementNode>();
//    inc5.add(new ElementNode(n8));
//    inc5.add(new ElementNode(n10));
//    inc5.add(new ElementNode(n4));
//    int[] io5 = { 2, 2, 0 };
//    e5.setLabel("e5");
//    e5.setIntegrationOrder(io5);
//    e5.setIncidence(inc5);
//    e5.setAnalysisModel(am);
//    e5.setGlobalAnalysisModel(am);
//    e5.setShape(new Q4());
//    e5.setProblemDriver(pd);
//    e5.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e5.addDegeneration(deg);
//    e5.init();
//    
//    
//    ParametricElement e6 = new Quadrilateral();
//    ArrayList<ElementNode> inc6 = new ArrayList<ElementNode>();
//    inc6.add(new ElementNode(n10));
//    inc6.add(new ElementNode(n11));
//    inc6.add(new ElementNode(n4));
//    int[] io6 = { 2, 2, 0 };
//    e6.setLabel("e6");
//    e6.setIntegrationOrder(io6);
//    e6.setIncidence(inc6);
//    e6.setAnalysisModel(am);
//    e6.setGlobalAnalysisModel(am);
//    e6.setShape(new Q4());
//    e6.setProblemDriver(pd);
//    e6.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e6.addDegeneration(deg);
//    e6.init();
//    
//    
//    ParametricElement e7 = new Quadrilateral();
//    ArrayList<ElementNode> inc7 = new ArrayList<ElementNode>();
//    inc7.add(new ElementNode(n10));
//    inc7.add(new ElementNode(n12));
//    inc7.add(new ElementNode(n11));
//    int[] io7 = { 2, 2, 0 };
//    e7.setLabel("e7");
//    e7.setIntegrationOrder(io7);
//    e7.setIncidence(inc7);
//    e7.setAnalysisModel(am);
//    e7.setGlobalAnalysisModel(am);
//    e7.setShape(new Q4());
//    e7.setProblemDriver(pd);
//    e7.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e7.addDegeneration(deg);
//    e7.init();
//    
//    
//    ParametricElement e8 = new Quadrilateral();
//    ArrayList<ElementNode> inc8 = new ArrayList<ElementNode>();
//    inc8.add(new ElementNode(n11));
//    inc8.add(new ElementNode(n1));
//    inc8.add(new ElementNode(n4));
//    int[] io8 = { 2, 2, 0 };
//    e8.setLabel("e8");
//    e8.setIntegrationOrder(io8);
//    e8.setIncidence(inc8);
//    e8.setAnalysisModel(am);
//    e8.setGlobalAnalysisModel(am);
//    e8.setShape(new Q4());
//    e8.setProblemDriver(pd);
//    e8.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
//    e8.addDegeneration(deg);
//    e8.init();
//    
//    
//    
//    local.getElementsList().add(e1);
//    local.getElementsList().add(e2);
//    local.getElementsList().add(e3);
//    local.getElementsList().add(e4);
//    local.getElementsList().add(e5);
//    local.getElementsList().add(e6);
//    local.getElementsList().add(e7);
//    local.getElementsList().add(e8);
//    
// 
//
//    // Loadings
//    FemLoading load = new FemLoading();
//    load.setLabel("load");
//    DoublePointValues dpv = new DoublePointValues();
//    dpv.addPointValue(1.0);
//    dpv.addPointValue(0.0);
//    load.setNodalValues(n2, dpv);
//    load.setNodalValues(n7, dpv);
//   
//    load.setNodalValues(n2, dpv);
//
//    ScalarFunction sf = new ConstantFunction();
//    sf.setLabel("sf");
//    sf.setAmplitude(1.0);
//
//    LoadCase lcase = new LoadCase();
//    lcase.setLabel(load.getLabel());
//    lcase.setScalarFunction(sf);
//    lcase.setIsIncremental(false);
//
//    LoadCombination lcomb = new LoadCombination();
//    lcomb.setLabel("lcomb");
//    lcomb.add(lcase);
//
//    local.getLoadingList().add(load);
//    local.getLoadCombinationsList().add(lcomb);
//
//    return local;
//
//  } // end filllocalModel

}
