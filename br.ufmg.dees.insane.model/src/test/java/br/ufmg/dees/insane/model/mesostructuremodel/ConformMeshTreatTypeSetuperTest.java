package br.ufmg.dees.insane.model.mesostructuremodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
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
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Particle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.SphericalParticle;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.ConformMeshTreatTypeSetuper;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Locale;

/**
 * This class test the Conform Mesh Treatment Type Setuper.
 * 
 * @author Humberto Monteiro
 */
public class ConformMeshTreatTypeSetuperTest {

  /**
   * Main.
   * 
   * @param args string
   */
  public static void main(String[] args) {
    ConformMeshTreatTypeSetuperTest test = new ConformMeshTreatTypeSetuperTest();
    test.prepareTest();
    test.testModelGeneration();
    // test.testMeshGeneration();
  }

  // # TEST CLASS ATTRIBUTES #

  ParticleDataManager pdm = new ParticleDataManager();

  ConformMeshTreatTypeSetuper cmtt = new ConformMeshTreatTypeSetuper();

  /**
   * Set-up test.
   * 
   * <pre>
   * 4------------3
   * |            | 100mm 
   * |            |
   * 1------------2 
   *      200mm
   * </pre>
   */
  public void prepareTest() {

    // # SET DOMAIN GEOMETRY #
    // Fill heds
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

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
    Model model = new FemModel();
    AnalysisModel am = new PlaneStress();
    model.setGlobalAnalysisModel(am);
    // Problem Driver
    ProblemDriver pd = new GFemParametric();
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

    // Atribuing to model
    model.getNodesList().add(n1);
    model.getNodesList().add(n2);
    model.getNodesList().add(n3);
    model.getNodesList().add(n4);

    // Materials
    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    model.getMaterialsList().add(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    model.getDegenerationsList().add(deg);

    // Elements
    ParametricElement element1 = new Quadrilateral();
    ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    inc1.add(new ElementNode(n1));
    inc1.add(new ElementNode(n2));
    inc1.add(new ElementNode(n3));
    inc1.add(new ElementNode(n4));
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
    pdm.setParticleFraction(0.4); // need to change min and max particle number
    pdm.setDistributionFactor(0.3);
    pdm.setDistributionType("Continuous");
    pdm.setFullerExp(0.5);
    pdm.setMaxSieveSize(25.0); // need to change min and max particle number
    pdm.setMinSieveSize(9.5); // need to change min and max particle number
    pdm.setHalfEdgeDataStructure(heds);
    pdm.setModel(model);

    // # INIT DATA MANAGER #
    // pdm.init();

    pdm.getParticleList().add(new SphericalParticle(new IPoint3d(150, 50, 0), 21.0));
    pdm.getParticleList().add(new SphericalParticle(new IPoint3d(25, 50, 0), 9.5));
    System.out.println(pdm.getPlaceProcessSummary());
  }

  /**
   * testMeshGeneration.
   */
  public void testMeshGeneration() {
    System.out.println("\n### testMeshGeneration");
    cmtt.divideAllParticles(pdm);
    cmtt.generateMesh(pdm);
  }

  public void testModelGeneration() {
    System.out.println("\n### testMeshGeneration");
    cmtt.divideAllParticles(pdm);
    HalfEdgeDataStructure hdes = cmtt.generateMesh(pdm);
    cmtt.translateMeshToModel(hdes, pdm.getModel(), pdm);
    
    // Formatter
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);

//    String summary = "elements = [ ";
//    for (int i = 0; i < pdm.getModel().getElementsList().size(); i++) {
//      for (int j = 0; j < pdm.getModel().getElementsList().get(i).getIncidence().size(); j++) {
//        double[] coords = pdm.getModel().getElementsList().get(i).getIncidence().get(j).getCoords();
//        summary += ("\n" + numberFormat.format(coords[0]) + ", " + numberFormat.format(coords[1]) + ", "
//            + numberFormat.format(coords[2]) + "; ");
//      }
//    }
    String first = "";
    String name = "";
    String summary = "elements = [ ";
    for (int i = 0; i < pdm.getModel().getElementsList().size(); i++) {
      Element element = pdm.getModel().getElementsList().get(i);
      ArrayList<ElementNode> incidence = pdm.getModel().getElementsList().get(i).getIncidence();
      String point = "";
      for (int j = 0; j < incidence.size(); j++) {
        ElementNode node = incidence.get(j);
        name = "\n" +  "[";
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

} // end class
