package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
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
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.NonConformMeshSinglephaseElementTreatTypeSetuper;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.Setuper;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalLinearSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalLinearWithHeterogeneitySimulationManager;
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
 * This class test some methods of the GlobalLocalDataManager, LocalGfemSetuper e GlobalGfemSetuper.
 * 
 * <p>The global model used is filled manually in this class. Each test method has the same name of
 * the original method, with the prefix test-. A main method is used to run the test class as a java
 * application.
 * 
 * @author Humberto Monteiro
 *
 */
public class GlobalLocalLinearWithHeterogTest {
  
  // -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
  static String glsmType = "GlobalLocalLinearWithHeterogeneitySimulationManager"; 
  static String globalModelType = "GFemModel";
  static String localModelType = "GFemModel";
  // ---------------------------------------------------------------------

  // # TEST CLASS ATTRIBUTES #

  /** GlobalLocalDataManager. */
  GlobalLocalDataManager gldm = new GlobalLocalDataManager();
  
  GlobalLocalLinearWithHeterogeneitySimulationManager simulationManager;

  /** Manually filled global Model. */
  GFemModel global;

  Setuper heterogSetuper = new NonConformMeshSinglephaseElementTreatTypeSetuper();
  
  ParticleDataManager pdm = new ParticleDataManager();
  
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
    // The class test
    GlobalLocalLinearWithHeterogTest smTest = new GlobalLocalLinearWithHeterogTest();
    smTest.setUp();
    // The persistence
    PersistenceAsXml p = new PersistenceAsXml();
    // Configuring persistence
    smTest.simulationManager.addObserver(p);
    String path = System.getProperty("user.home") + File.separator 
        + "InsaneSimulations";
    p.setPath(path);
    // Running tests
    smTest.testGlobalLocalLinearWithHeterogeneity();
  }

  // # TEST CLASS METHODS #

  /**
   * Sets up the Insane models for tests.
   */
  public void setUp() {
    // Fill global model
    this.fillGlobalModel();
    
    // PDM parameters
    pdm = new ParticleDataManager();
    pdm.setParticleType("SphericalParticle");
    pdm.setParticleFraction(0.2); // need to change min and max particle number
    pdm.setDistributionFactor(0.3);
    pdm.setDistributionType("Continuous");
    pdm.setFullerExp(0.5);
    pdm.setMaxSieveSize(25.0); // need to change min and max particle number
    pdm.setMinSieveSize(19.0); // need to change min and max particle number
    String dglabel1 = "dMatrix";
    String dglabel2 = "dAggr";
    ArrayList<String> dgLabels = new ArrayList<String>();
    dgLabels.add(dglabel1);
    dgLabels.add(dglabel2);
    pdm.setDegenerationLabels(dgLabels);
    
    // SimulationManager
    simulationManager = (GlobalLocalLinearWithHeterogeneitySimulationManager) GlobalLocalLinearSimulationManager.createInstance(glsmType, globalModelType, localModelType);
    simulationManager.setParticleDataManager(pdm);
    simulationManager.setHeterogeneitySetuper(heterogSetuper);
    simulationManager.getGlobalLocalDataManager().setGlobalModel(global);

    // Local Model properties (isso não é legal - setar no SM)
    simulationManager.setLocalProblemCenterPoint(new IPoint3d(100, 100, 0)); // enrich n2
    simulationManager.setLocalProblemHeight(10.0);
    simulationManager.setLocalProblemWidth(10.0);
    simulationManager.setDivisionsNumber(2);
    simulationManager.setBoundaryInformationNumber(5);
    simulationManager.setLocalSolverType(1);
    simulationManager.setKappaParameter(1E4);
    simulationManager.setPenaltyParameter(3E10);

    // Label
    simulationManager.setLocalLabel(localModelType); 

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
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("matrix");
    mat.setMaterialValues(Material.ELASTICITY, 10000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    simulationManager.setLocalMaterial(mat); // isso não é legal - setar no SM

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("dMatrix");
    simulationManager.setLocalDegeneration(deg); // isso não é legal - setar no SM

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
    simulationManager.setLocalEnrichmentsList(enrichList); //isso não é legal - setar no SM
  
  } // end setUp


  /**
   * testGlobalLocalLinearWithHeterogeneity.
   */
  public void testGlobalLocalLinearWithHeterogeneity() {
    System.out.println("\n### testGlobalLocalLinearWithHeterogeneity");
    simulationManager.execute();
  }

  /**
   * fillGlobalModel.
   */
  public void fillGlobalModel() {

    // Model
    this.global = new GFemModel();

    // Label
    this.global.setLabel(glsmType);

    // Analysis Model
    AnalysisModel am = new GFemPlaneStress();
    this.global.setGlobalAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    this.global.setProblemDriver(pd);

    Node n1 = new Node(new IPoint3d(0.000000, 0.000000, 0.000000));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(50.000000, 0.00000, 0.000000));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(100.000000, 0.000000, 0.000000));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0.000000, 50.00000, 0.000000));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(50.000000, 50.000000, 0.000000));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(100.000000, 50.000000, 0.000000));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(0.000000, 100.00000, 0.000000));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(50.000000, 100.000000, 0.000000));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(100.000000, 100.000000, 0.000000));
    n9.setLabel("9");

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
    BooleanPointValues tf = new BooleanPointValues();
    tf.addPointValue(true);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);
    tf.addPointValue(false);

    n1.setNodeValues(Node.RESTRAINTS, tt);
    n2.setNodeValues(Node.RESTRAINTS, ft);
    n3.setNodeValues(Node.RESTRAINTS, ft);
    n4.setNodeValues(Node.RESTRAINTS, tf);
    n5.setNodeValues(Node.RESTRAINTS, ff);
    n6.setNodeValues(Node.RESTRAINTS, ff);
    n7.setNodeValues(Node.RESTRAINTS, tf);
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

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("matrix");
    mat.setMaterialValues(Material.ELASTICITY, 10000);
    mat.setMaterialValues(Material.POISSON, 0.0);
    this.global.getMaterialsList().add(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setOriginalLabel("dMatrix");
    this.global.getDegenerationsList().add(deg);

    // Elements
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n5));
    inc1.add(new ElementNode(n4));
    int[] io1 = { 4, 4, 0 };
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
    // e1.init(); // creates the other integration points of the element
    GFemElement elm1 = new GFemElement();
    elm1.setParametricElm(e1);

    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
    inc2.add(new ElementNode(n2));
    inc2.add(new ElementNode(n3));
    inc2.add(new ElementNode(n6));
    inc2.add(new ElementNode(n5));
    int[] io2 = { 4, 4, 0 };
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
    GFemElement elm2 = new GFemElement();
    elm2.setParametricElm(e2);
    
    ArrayList<ElementNode> inc3 = new ArrayList<ElementNode>();
    inc3.add(new ElementNode(n4));
    inc3.add(new ElementNode(n5));
    inc3.add(new ElementNode(n8));
    inc3.add(new ElementNode(n7));
    int[] io3 = { 4, 4, 0 };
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
    GFemElement elm3 = new GFemElement();
    elm3.setParametricElm(e3);

    ArrayList<ElementNode> inc4 = new ArrayList<ElementNode>();
    inc4.add(new ElementNode(n5));
    inc4.add(new ElementNode(n6));
    inc4.add(new ElementNode(n9));
    inc4.add(new ElementNode(n8));
    int[] io4 = { 4, 4, 0 };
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
    GFemElement elm4 = new GFemElement();
    elm4.setParametricElm(e4);
    
    this.global.getElementsList().add(elm1);
    this.global.getElementsList().add(elm2);
    this.global.getElementsList().add(elm3);
    this.global.getElementsList().add(elm4);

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
    //load.setNodalValues(n3, dpv1);
    load.setNodalValues(n6, dpv1);
    //load.setNodalValues(n9, dpv1); // se enriquecer node com carga -> erro!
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
    
  } // end fillGlobalModel

} // end class
