package br.ufmg.dees.insane.model.mesostructuremodel.setuper;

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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Parametric;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.SphericalParticle;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Locale;

public class LatticeModelTreatTypeSetuperTest {

  /**
   * Main method for tests.
   * 
   * @param args the args of main method.
   * @throws Exception
   */
  public static void main(String[] args) throws Exception {
    LatticeModelTreatTypeSetuperTest lmttTest = new LatticeModelTreatTypeSetuperTest();
    // lmttTest.testDivideAllParticles();
    // lmttTest.testHalfEdge();
    // lmttTest.testMeshConform();
    // lmttTest.testMesh();
    lmttTest.prepareTest();
    //lmttTest.testSetUp();
     lmttTest.testModelGeneration();
  }

  private void testSetUp() throws Exception {
    lmtt.setUp(model, pdm);
  }

  // # TEST CLASS ATTRIBUTES #
  // Tryng to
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
   * Set-up test.
   */
  public void prepareTest() {

    // # SET DOMAIN GEOMETRY #
    // Fill heds
    /*
     * 4------------3 | | 100mm | | 1------------2 200mm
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

    Node n1 = new Node(new IPoint3d(0, 0, 0));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(200, 0, 0));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(200, 100, 0));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(0, 100, 0));
    n4.setLabel("4");

    // dof's
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    n1.setNodeValues(Node.DOF_LABELS, spv);
    n2.setNodeValues(Node.DOF_LABELS, spv);
    n3.setNodeValues(Node.DOF_LABELS, spv);
    n4.setNodeValues(Node.DOF_LABELS, spv);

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

    // state Variable

    StringPointValues statevariable = new StringPointValues();
    statevariable.addPointValue("dx");
    statevariable.addPointValue("dy");
    n1.setNodeValues(Node.STATE_VARIABLE, statevariable);
    n2.setNodeValues(Node.STATE_VARIABLE, statevariable);
    n3.setNodeValues(Node.STATE_VARIABLE, statevariable);
    n4.setNodeValues(Node.STATE_VARIABLE, statevariable);

    // Atribuing to model
    model.getNodesList().add(n1);
    model.getNodesList().add(n2);
    model.getNodesList().add(n3);
    model.getNodesList().add(n4);

    LinearElasticConstModel cm = new LinearElasticConstModel();
    model.add(cm);
    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    model.getMaterialsList().add(mat);

    Material mat2 = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat2");
    mat.setMaterialValues(Material.ELASTICITY, 80000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    model.getMaterialsList().add(mat2);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setLabel("Matriz");
    deg.setOriginalLabel("Matriz");
    deg.setArea(10);
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    deg.setIx(100);

    model.getDegenerationsList().add(deg);
    // Degenerations
    PrescribedDegeneration deg2 = new PrescribedDegeneration();
    deg2.setThickness(1.0);
    deg2.setMaterial(mat2);
    deg2.setArea(10);
    deg2.setIx(100);
    deg2.setLabel("Agregado");
    deg.setOriginalLabel("Agregado");

    model.getDegenerationsList().add(deg2);
    // Elements
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
    inc1.add(new ElementNode(n4));
    ParametricElement element1 = new Quadrilateral();
    int[] io1 = { 2, 2, 0 };
    element1.setLabel("e1");
    element1.setIntegrationOrder(io1);
    element1.setIncidence(inc1);
    element1.setAnalysisModel(am);
    element1.setGlobalAnalysisModel(am);
    element1.setShape(new Q4());
    element1.setProblemDriver(pd);
    element1.setConstitutiveModel(ConstitutiveModel.createInstance("LinearElasticConstModel", am.getLabel()));
    element1.addDegeneration(deg); // clones the degeneration of Model
    // element1.init(); // creates the other integration points of the element
    model.add(element1);
    // # SET DATA MANAGER ATTRIBUTES #
    // Set particle parameters
    pdm = new ParticleDataManager();
    pdm.setParticleType("SphericalParticle");
    pdm.setParticleFraction(0.9); // need to change min and max particle number
    pdm.setDistributionFactor(0.02);
    pdm.setDistributionType("Continuous");
    pdm.setFullerExp(0.5);
    pdm.setMaxSieveSize(25.0); // need to change min and max particle number
    pdm.setMinSieveSize(0.30); // need to change min and max particle number
    pdm.setHalfEdgeDataStructure(heds);
    pdm.setModel(model);
    ArrayList<String> degLabels = new ArrayList<String>();
    for (int i = 0; i < model.getDegenerationsList().size(); i++) {
      degLabels.add(i, model.getDegenerationsList().get(i).getLabel());
    }

    pdm.setDegenerationLabels(degLabels);

    // # INIT DATA MANAGER #
    pdm.init();
    //pdm.getParticleList().add(new SphericalParticle(new IPoint3d(150, 50, 0), 21.0));
    //pdm.getParticleList().add(new SphericalParticle(new IPoint3d(25, 50, 0), 9.5));
    // lmtt.setUp(model, pdm);
  }

  public void testHalfEdge() {
    this.prepareTest();
    lmtt.fillHedsSWithParticleData(pdm);
  }

  /**
   * Method to test the mesh creation with particles centers.
   */
  public void testMesh() {
    this.prepareTest();
    lmtt.fillHedsSWithParticleCentersData(pdm);
    lmtt.generateMeshParticleCenters(pdm);
    // HalfEdgeDataStructure mesh = lmtt.generateMeshAsConform(pdm);
    lmtt.translateMeshToModel(pdm.getHalfEdgeDataStructure(), model, pdm);
  }

  /**
   * Method to test the conform mesh.
   */
  public void testMeshConform() {
    this.prepareTest();
    lmtt.divideAllParticles(pdm);
    lmtt.fillHedsSWithParticleData(pdm);
    HalfEdgeDataStructure mesh = lmtt.generateMeshAsConform(pdm);
    lmtt.translateMeshToModel(mesh, model, pdm);
  }

  public void testDivideAllParticles() {
    this.prepareTest();
    System.out.println("\n### testDivideAllParticles");
    ArrayList<Vertex> vertices = lmtt.divideAllParticles(pdm);
    System.out.println(" Lista de Todos os nós com tamanho de " + vertices.size());
  }

  /**
   * Modelo global - malha irregular. Retorna o modelo global para uso na classe
   * BuildFemModelTest.
   */
  public Model fillModelfromInput() {
    // Problem Driver
    PlaneFrame pf = new PlaneFrame();
    model.setGlobalAnalysisModel(pf);
    ProblemDriver pd = new Parametric();
    model.setProblemDriver(pd);

    for (int i = 0; i < heds.getVerticesList().size(); i++) {
      Node node = new Node(new IPoint3d(heds.getVerticesList().get(i).getCoords()));
      node.setLabel(" " + i);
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
    for (int i = 1; i < this.model.getNodesList().size(); i++) {
      this.model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, ff);
    }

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
    return this.model;

  }

  public Model fillModel() {
    // Problem Driver
    PlaneFrame pf = new PlaneFrame();
    model.setGlobalAnalysisModel(pf);
    ProblemDriver pd = new Parametric();
    model.setProblemDriver(pd);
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
    return this.model;

  }

  /**
   * testModelGeneration.
   */
  public void testModelGeneration() {
    System.out.println("\n### testModelGeneration");
    lmtt.generateMeshParticleCenters(pdm);
    HalfEdgeDataStructure hdes = ((ParticleDataManager) pdm).getHalfEdgeDataStructure();
    // lmtt.translateMeshToModelPlaneTruss(hdes, pdm.getModel(), pdm);
    lmtt.translateMeshToModel(hdes, pdm.getModel(), pdm);

    // Formatter
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);
    System.out.println(" Tipo de elemento " + pdm.getModel().getElementsList().size());
    System.out.println(" Modelo de analise global " + pdm.getModel().getGlobalAnalysisModel().toString());
    System.out.println(
        " Tipo de analise do elemento " + pdm.getModel().getElementsList().get(0).getAnalysisModel().getLabel());
    String first = "";
    String name = "";
    String summary = "elements = [ ";
    for (int i = 0; i < pdm.getModel().getElementsList().size(); i++) {
      // Element element = pdm.getModel().getElementsList().get(i);
      ArrayList<ElementNode> incidence = pdm.getModel().getElementsList().get(i).getIncidence();
      String point = "";
      for (int j = 0; j < incidence.size(); j++) {
        ElementNode node = incidence.get(j);
        name = "\n" + "[";
        if (j == 0) {
          first = numberFormat.format(node.getX()) + " " + numberFormat.format(node.getY());
        }
        point += numberFormat.format(node.getX()) + " " + numberFormat.format(node.getY()) + "\n";
      }
      summary += name + point + first + "];\n";
    }

    summary += "];";
    System.out.println(summary);
  }

  public void testModel() throws Exception {
    for (int i = 0; i < model.getNumberOfElements(); i++) {
      Element el = model.getElementsList().get(i);
      System.out.println(model.getElementsList().get(i).getLabel());
      System.out.println(" Mariz C");
      System.out.println(model.getElementsList().get(i).getC());
      System.out.println(" deslocamentos");
      System.out.println(el.getCartesianNodalDisplacementsVector());
      System.out.println("Forças");
      System.out.println(el.getF());
    }
  }

}
