package br.ufmg.dees.insane.model.mesostructuremodel;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Parametric;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.LatticeModelTreatTypeSetuper;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public class LatticeModelTreatTypeSetuperTest {

 
  public static void main(String[] args) {
    LatticeModelTreatTypeSetuperTest lmttTest = new LatticeModelTreatTypeSetuperTest();
    //lmttTest.testDivideAllParticles();
//    lmttTest.testHalfEdge();
    lmttTest.testMeshConform();
  }
  
  // # TEST CLASS ATTRIBUTES #
  ParticleDataManager pdm = new ParticleDataManager();
  
  LatticeModelTreatTypeSetuper lmtt = new LatticeModelTreatTypeSetuper();
  Model model = new FemModel();
  HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
  public ParticleDataManager getPdm() {
    return pdm;
  }

  public void setPdm(ParticleDataManager pdm) {
    this.pdm = pdm;
  }

  public LatticeModelTreatTypeSetuper getLmtt() {
    return lmtt;
  }

  public void setLmtt(LatticeModelTreatTypeSetuper lmtt) {
    this.lmtt = lmtt;
  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public HalfEdgeDataStructure getHeds() {
    return heds;
  }

  public void setHeds(HalfEdgeDataStructure heds) {
    this.heds = heds;
  }

  /**
   * Set-up test
   */
  public void prepareTest() {
    
    
    
    // # SET DOMAIN GEOMETRY #
    // Fill heds
    /*
     * 4------------3
     * |            | 100mm 
     * |            |
     * 1------------2 
     *      200mm
     */
    
    

    // Vertices
    Vertex v1 = new Vertex("v1", new IPoint3d(0, 0, 0));
    Vertex v2 = new Vertex("v2", new IPoint3d(200, 0, 0));
    Vertex v3 = new Vertex("v3", new IPoint3d(200, 100, 0));
    Vertex v4 = new Vertex("v4", new IPoint3d(0, 100, 0));
    heds.getVerticesList().add(v1);
    heds.getVerticesList().add(v2);
    heds.getVerticesList().add(v3);
    heds.getVerticesList().add(v4);

    // Edges
    Edge e1 = new Edge(v1, v2);
    Edge e2 = new Edge(v2, v3);
    Edge e3 = new Edge(v3, v4);
    Edge e4 = new Edge(v4, v1);
    heds.getEdgesList().add(e1);
    heds.getEdgesList().add(e2);
    heds.getEdgesList().add(e3);
    heds.getEdgesList().add(e4);

    // Loops
    Loop l1 = new Loop("l1");

    // Face
    Face f1 = new Face("f1", l1);
    heds.getFacesList().add(f1);

    // Half edges
    HalfEdge he11 = new HalfEdge(v1, e1);
    HalfEdge he12 = new HalfEdge(v2, e1);
    HalfEdge he21 = new HalfEdge(v2, e2);
    HalfEdge he22 = new HalfEdge(v3, e2);
    HalfEdge he31 = new HalfEdge(v3, e3);
    HalfEdge he32 = new HalfEdge(v4, e3);
    HalfEdge he41 = new HalfEdge(v4, e4);
    HalfEdge he42 = new HalfEdge(v1, e4);

    // Setup HEDS
    l1.setFace(f1);
    he12.setLoop(l1);
    he22.setLoop(l1);
    he32.setLoop(l1);
    he42.setLoop(l1);
    e1.setRightHalfEdge(he12);
    e2.setRightHalfEdge(he22);
    e3.setRightHalfEdge(he32);
    e4.setRightHalfEdge(he42);
    e1.setLeftHalfEdge(he11);
    e2.setLeftHalfEdge(he21);
    e3.setLeftHalfEdge(he31);
    e4.setLeftHalfEdge(he41);
    LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    heList.add(0, he12);
    heList.add(1, he22);
    heList.add(2, he32);
    heList.add(3, he42);
    l1.setHalfEdgeList(heList);

    
    // # SET MODEL IN CASE NEEDED #
    // Set Model parameters
   
    AnalysisModel am = new PlaneStress();
  model.setGlobalAnalysisModel(am);
  
 // Problem Driver
    ProblemDriver pd = new Parametric();
    model.setProblemDriver(pd);

    
    // # SET DATA MANAGER ATTRIBUTES #
    // Set particle parameters
    pdm = new ParticleDataManager();
    pdm.setParticleType("SphericalParticle");
    pdm.setParticleFraction(0.2);    // need to change min and max particle number
    pdm.setDistributionFactor(0.3);
    pdm.setDistributionType("Continuous");
    pdm.setFullerExp(0.5);      
    pdm.setMaxSieveSize(50.0);        // need to change min and max particle number
    pdm.setMinSieveSize(25.0);       // need to change min and max particle number
    pdm.setHalfEdgeDataStructure(heds);
    pdm.setModel(model);
 
    // # INIT DATA MANAGER #
    pdm.init();
   // lmtt.setUp(model, pdm);
  }
  
  public void testHalfEdge() {
    this.prepareTest();
    lmtt.fillHedsSWithParticleData(pdm);
  }
  
  public void testMesh() {
    this.prepareTest();
    lmtt.fillHedsSWithParticleData(pdm);
    lmtt.generateMeshParticleCenters(pdm);
  }
  
  
  public void testMeshConform() {
    this.prepareTest();
    lmtt.divideAllParticles(pdm);
    lmtt.fillHedsSWithParticleData(pdm);
    lmtt.generateMesh(pdm);
  }
  
  public void testDivideAllParticles() {
    this.prepareTest();
    System.out.println("\n### testDivideAllParticles");
    ArrayList<Vertex> vertices = lmtt.divideAllParticles(pdm);
  System.out.println(" Lista de Todos os nós com tamanho de " + vertices.size());
//    for (int i = 0; i < vertices.size(); i++) {
//      double coordX = vertices.get(i).getCoords().getX();
//      double coordY = vertices.get(i).getCoords().getY();
//      System.out.println(" no" + i + "de coordenadas " + coordX +" " + coordY);
//    }
  }
  
  


  /**
   * Modelo global - malha irregular. Retorna o modelo global para uso na classe
   * BuildFemModelTest.
   */
  public Model  fillModelfromInput() {
    // Problem Driver
    PlaneFrame pf = new PlaneFrame();
    model.setGlobalAnalysisModel(pf);
    ProblemDriver pd = new Parametric();
    model.setProblemDriver(pd);
  
    for (int i = 0; i < heds.getVerticesList().size(); i++) {
      Node node = new Node(new IPoint3d(heds.getVerticesList().get(i).getCoords()));
      node.setLabel(" "+ i);
      // dof's
      StringPointValues spv = new StringPointValues();
      spv.addPointValue("Dx");
      spv.addPointValue("Dy");
      node.setNodeValues(Node.DOF_LABELS, spv);
      model.getGlobalAnalysisModel().getDofLabels().addPointValue(i);
      model.getGlobalAnalysisModel().getDofLabels().addPointValue(spv.getIntPointValue(i));
      model.getNodesList().add(node);
    }
    
   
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
  this.model.getNodesList().get(0).setNodeValues(Node.RESTRAINTS, tt);
  for (int i = 1; i <this.model.getNodesList().size(); i++) {
  this.model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, ff);
  }

//    n3.setNodeValues(Node.RESTRAINTS, ff);
//    n4.setNodeValues(Node.RESTRAINTS, tf);
//    n5.setNodeValues(Node.RESTRAINTS, ff);
//    n6.setNodeValues(Node.RESTRAINTS, ff);
//    n7.setNodeValues(Node.RESTRAINTS, tf);
//
   // Materials
   Material mat = Material.createInstance("LinearElasticIsotropic");
   mat.setLabel("mat");
   mat.setMaterialValues(Material.ELASTICITY, 20000);
   mat.setMaterialValues(Material.POISSON, 0.2);
   this.model.getMaterialsList().add(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
   deg.setMaterial(mat);
   this.model.getDegenerationsList().add(deg);
   
   // DOf Labels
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
//    ParametricElement e2 = new Triangular();
//    ArrayList<ElementNode> inc2 = new ArrayList<ElementNode>();
//    inc2.add(new ElementNode(n4));
//    inc2.add(new ElementNode(n3));
//    inc2.add(new ElementNode(n5));
//    int[] io2 = { 1, 0, 0 };
//    e2.setLabel("e2");
//    e2.setIntegrationOrder(io2);
//    e2.setIncidence(inc2);
//    e2.setAnalysisModel(am);
//    e2.setGlobalAnalysisModel(am);
//    e2.setShape(new T3());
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
//    this.global.getElementsList().add(e1);
//    this.global.getElementsList().add(e2);
//    this.global.getElementsList().add(e3);
//
//    this.gldm.setGlobalModel(this.global);
//
    return this.model;

  }

}
