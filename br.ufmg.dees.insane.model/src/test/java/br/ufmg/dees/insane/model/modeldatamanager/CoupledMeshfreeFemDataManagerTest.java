package br.ufmg.dees.insane.model.modeldatamanager;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressMeshfree;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CsPimTriangular2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EsPim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NsPim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.SmoothedPim;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.shape.PimShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.T3Scheme;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;

import org.junit.Before;
import org.junit.Test;

public class CoupledMeshfreeFemDataManagerTest {

  private Vertex v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13, v14, v15, v16, v17, v18, v19, v20, v21;
  //private Edge e1, e2, e3, e4, e5, e6, e7;
  private HalfEdgeDataStructure originalHeds;
  private HalfEdgeDataStructure femHeds;
  private CoupledSmoothedPimMeshfreeFemModel coupledModel;
  private ArrayList<Element> eList;
  
  /**
   * Set up the data.
   */
  @Before
  public void setup() {
    // List of vertex    
    v1 = new Vertex("1", new IPoint3d(0.0, 0.0));
    v2 = new Vertex("2", new IPoint3d(2.968, 0.0087));
    v3 = new Vertex("3", new IPoint3d(5.7627,  -0.1409));
    v4 = new Vertex("4", new IPoint3d(7.7776, -0.1914));
    v5 = new Vertex("5", new IPoint3d(-0.0249, 1.9834));
    v6 = new Vertex("6", new IPoint3d(2.9599, 2.0171));
    v7 = new Vertex("7", new IPoint3d(4.9294, 1.5804));
    v8 = new Vertex("8", new IPoint3d(7.1459, 1.4862));
    v9 = new Vertex("9", new IPoint3d(9.0202, 1.6217));
    v10 = new Vertex("10", new IPoint3d(-0.0508, 4.4374));
    v11 = new Vertex("11", new IPoint3d(1.7553, 3.7247));
    v12 = new Vertex("12", new IPoint3d(4.1958, 4.5194));
    v13 = new Vertex("13", new IPoint3d(6.0678, 3.3356));
    v14 = new Vertex("14", new IPoint3d(8.2697, 3.2919));
    v15 = new Vertex("15", new IPoint3d(9.7409, 3.5316));
    v16 = new Vertex("16", new IPoint3d(0.7759, 6.859));
    v17 = new Vertex("17", new IPoint3d(2.4499, 5.5845));
    v18 = new Vertex("18", new IPoint3d(6.4619, 4.9541));
    v19 = new Vertex("19", new IPoint3d(8.3097, 6.0226));
    v20 = new Vertex("20", new IPoint3d(3.2244, 7.4015));
    v21 = new Vertex("21", new IPoint3d(5.9776, 7.3111));
    
    // Vertex of boundary
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    vList.add(v1);
    vList.add(v2);
    vList.add(v3);
    vList.add(v4);
    vList.add(v9);
    vList.add(v15);
    vList.add(v19);
    vList.add(v21);
    vList.add(v20);
    vList.add(v16);
    vList.add(v10);
    vList.add(v5);
    
    // Meshfree nodes
    MeshfreeNode n6 = new MeshfreeNode();
    n6.setLabel("6");
    n6.setVertex(v6);
    n6.setPoint(v6.getCoords());
    MeshfreeNode n7 = new MeshfreeNode();
    n7.setLabel("7");
    n7.setVertex(v7);
    n7.setPoint(v7.getCoords());
    MeshfreeNode n8 = new MeshfreeNode();
    n8.setLabel("8");
    n8.setVertex(v8);
    n8.setPoint(v8.getCoords());
    MeshfreeNode n11 = new MeshfreeNode();
    n11.setLabel("11");
    n11.setVertex(v11);
    n11.setPoint(v11.getCoords());
    MeshfreeNode n12 = new MeshfreeNode();
    n12.setLabel("12");
    n12.setVertex(v12);
    n12.setPoint(v12.getCoords());
    MeshfreeNode n13 = new MeshfreeNode();
    n13.setLabel("13");
    n13.setVertex(v13);
    n13.setPoint(v13.getCoords());
    MeshfreeNode n14 = new MeshfreeNode();
    n14.setLabel("14");
    n14.setVertex(v14);
    n14.setPoint(v14.getCoords());
    MeshfreeNode n17 = new MeshfreeNode();
    n17.setLabel("17");
    n17.setVertex(v17);
    n17.setPoint(v17.getCoords());
    MeshfreeNode n18 = new MeshfreeNode();
    n18.setLabel("18");
    n18.setVertex(v18);
    n18.setPoint(v18.getCoords());
    MeshfreeNode n20 = new MeshfreeNode();
    n20.setLabel("20");
    n20.setVertex(v20);
    n20.setPoint(v20.getCoords());

    // Model informations
    AnalysisModel am = new PlaneStressMeshfree();
    ConstitutiveModel cm = new LinearElasticConstModel();
    Degeneration dg = new PrescribedDegeneration();
    
    // Elements
    Element e7 = new Triangular();
    e7.setLabel("11");
    e7.addNode(n6);
    e7.addNode(n12);
    e7.addNode(n11);
    e7.setAnalysisModel(am);
    e7.setConstitutiveModel(cm);
    e7.addDegeneration(dg);
    Element e16 = new Triangular();
    e16.setLabel("12");
    e16.addNode(n6);
    e16.addNode(n7);
    e16.addNode(n12);
    e16.setAnalysisModel(am);
    e16.setConstitutiveModel(cm);
    e16.addDegeneration(dg);
    Element e11 = new Triangular();
    e11.setLabel("24");
    e11.addNode(n7);
    e11.addNode(n13);
    e11.addNode(n12);
    e11.setAnalysisModel(am);
    e11.setConstitutiveModel(cm);
    e11.addDegeneration(dg);
    Element e19 = new Triangular();
    e19.setLabel("22");
    e19.addNode(n7);
    e19.addNode(n8);
    e19.addNode(n13);
    e19.setAnalysisModel(am);
    e19.setConstitutiveModel(cm);
    e19.addDegeneration(dg);
    Element e21 = new Triangular();
    e21.setLabel("23");
    e21.addNode(n8);
    e21.addNode(n14);
    e21.addNode(n13);
    e21.setAnalysisModel(am);
    e21.setConstitutiveModel(cm);
    e21.addDegeneration(dg);
    Element e22 = new Triangular();
    e22.setLabel("7");
    e22.addNode(n13);
    e22.addNode(n14);
    e22.addNode(n18);
    e22.setAnalysisModel(am);
    e22.setConstitutiveModel(cm);
    e22.addDegeneration(dg);
    Element e24 = new Triangular();
    e24.setLabel("3");
    e24.addNode(n12);
    e24.addNode(n20);
    e24.addNode(n17);
    e24.setAnalysisModel(am);
    e24.setConstitutiveModel(cm);
    e24.addDegeneration(dg);
    Element e28 = new Triangular();
    e28.setLabel("28");
    e28.addNode(n13);
    e28.addNode(n18);
    e28.addNode(n12);
    e28.setAnalysisModel(am);
    e28.setConstitutiveModel(cm);
    e28.addDegeneration(dg);
    
    eList = new ArrayList<Element>();
    eList.add(e7);
    eList.add(e11);
    eList.add(e16);
    eList.add(e19);
    eList.add(e21);
    eList.add(e22);
    eList.add(e24);
    eList.add(e28);
    
    
    this.originalHeds = new HalfEdgeDataStructure();
    this.femHeds = new HalfEdgeDataStructure();
    
    // Construct the half-edge data structure for entire domain without internal vertex
    ConstructFace cf = new ConstructFace(originalHeds);
    cf.addFaceByVertices(vList);
    
    Boundary boundary = new Boundary(originalHeds);
    boundary.divideBoundary(2.5);
    
    // Add internal vertex on the list of vertex
    vList.add(v6);
    vList.add(v7);
    vList.add(v8);
    vList.add(v11);
    vList.add(v12);
    vList.add(v13);
    vList.add(v14);
    vList.add(v17);
    vList.add(v18);
    
    double tol = 2.5 * 0.000000001;

    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(vList);
    delaunay.setTolerance(tol);
    delaunay.compute();

    // Construct the half-edge data structure with all vertex
    delaunay.applyBoundaryRestrictions(boundary);
    femHeds = delaunay.fillHalfEdge();
    
    coupledModel = new CoupledSmoothedPimMeshfreeFemModel();
    //IntegrationDomainStrategy intDomStrategy = new NsPim2dStrategy();
    //IntegrationDomainStrategy intDomStrategy = new EsPim2dStrategy();
    IntegrationDomainStrategy intDomStrategy = new CsPimTriangular2dStrategy();
    ((CsPimTriangular2dStrategy) intDomStrategy).setNumberOfCells(1);
    
    ProblemDriver pd = new SmoothedPim();
    coupledModel.setGlobalAnalysisModel(am);
    coupledModel.setProblemDriver(pd);
    coupledModel.add(cm);
    coupledModel.add(dg);
    coupledModel.setFemHeds(femHeds);
    coupledModel.setIntegrationDomainStragtegy(intDomStrategy);
    
    MeshfreeShape shape = new PimShape();
    ArrayList<MeshfreeShape> shapeList = new ArrayList<MeshfreeShape>();
    shapeList.add(shape);
    SupportNodesStrategy sns = new T3Scheme();
    HashMap<String, SupportNodesStrategy> snsList = new HashMap<String, SupportNodesStrategy>();
    snsList.put("t3scheme", sns);
    
    coupledModel.setShapeFunctionsList(shapeList);
    coupledModel.setSupportNodesStrategiesList(snsList);
  }
  
  //  @Test
  //  public void testDetermineRegions() {
  //    CoupledMeshfreeFemDataManager cmfdm = new CoupledMeshfreeFemDataManager(this.coupledModel);
  //    ArrayList<Element> elemList = new ArrayList<Element>();
  //    elemList.add(this.eList.get(0));
  //    cmfdm.determineRegions(elemList);
  //    elemList.add(this.eList.get(5));
  //    cmfdm.determineRegions(elemList);
  //    elemList.add(this.eList.get(4));
  //    cmfdm.determineRegions(elemList);
  //    elemList.add(this.eList.get(2));
  //    elemList.add(this.eList.get(3));
  //    cmfdm.determineRegions(elemList);
  //    elemList.add(this.eList.get(1));
  //    cmfdm.determineRegions(elemList);
  //    elemList.add(this.eList.get(6));
  //    cmfdm.determineRegions(elemList);
  //  }
    
    
  //  @Test
  //  public void testFindEdgeBoundaryMeshfreeRegion() {
  //    // Edges boundary meshefree region
  //    e1 = new Edge(v6, v7);
  //    e2 = new Edge(v12, v11);
  //    e3 = new Edge(v11, v6);
  //    e4 = new Edge(v7, v8);
  //    e5 = new Edge(v18, v12);
  //    e6 = new Edge(v14, v18);
  //    e7 = new Edge(v8, v14);
  //    
  //    // Edges list
  //    LinkedList<Edge> eList = new LinkedList<Edge>();
  //    eList.add(e1);
  //    eList.add(e2);
  //    eList.add(e3);
  //    eList.add(e4);
  //    eList.add(e5);
  //    eList.add(e6);
  //    eList.add(e7);
  //    
  //    CoupledMeshfreeFemDataManager cmfdm = new CoupledMeshfreeFemDataManager();
  //    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T21"));
  //    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T16"));
  //    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T7"));
  //    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T11"));
  //    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T19"));
  //    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T28"));
  //    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T22"));
  //    
  //    int numberOfTheCorrectEdgesOnBondary = 0;
  //
  //    for (Edge edge : cmfdm.getEdgeBoundaryList()) {
  //      boolean isTheSame = false;
  //      Iterator<Edge> edgeList = eList.iterator();
  //      while (edgeList.hasNext() && !isTheSame) {
  //        Edge edgeTest = (Edge) edgeList.next();
  //        isTheSame = edgeTest.isSimilarTo(edge);
  //        if (isTheSame) {
  //          numberOfTheCorrectEdgesOnBondary ++;
  //        }
  //      }
  //    }
  //    assertEquals(numberOfTheCorrectEdgesOnBondary, cmfdm.getEdgeBoundaryList().size(), 0);
  //  }
  
  @Test
  public void testModifyCoupledMeshfreeFemModel() {
//    CoupledMeshfreeFemDataManager cmfdm = new CoupledMeshfreeFemDataManager(this.coupledModel);
//    HashSet<Element> elemList0 = new HashSet<Element>();
//    HashSet<Element> elemList1 = new HashSet<Element>();
//    HashSet<Element> elemList2 = new HashSet<Element>();
//    HashSet<Element> elemList3 = new HashSet<Element>();
//    HashSet<Element> elemList4 = new HashSet<Element>();
//    HashSet<Element> elemList5 = new HashSet<Element>();
//    elemList0.add(this.eList.get(0)); // face 7: 6 - 12 - 11
//    elemList0.add(this.eList.get(6)); // face 24: 12 - 20 - 17
//    cmfdm.modifyCoupledMeshfreeFemModel(elemList0);
//    elemList1.add(this.eList.get(5)); // face 22: 13 - 14 - 18
//    cmfdm.modifyCoupledMeshfreeFemModel(elemList1);
//    elemList2.add(this.eList.get(4)); // face 21: 8 - 14 - 13
//    cmfdm.modifyCoupledMeshfreeFemModel(elemList2);
//    elemList3.add(this.eList.get(2)); // face 16: 6 - 7 - 12
//    elemList3.add(this.eList.get(3)); // face 19: 7 - 8 - 13
//    cmfdm.modifyCoupledMeshfreeFemModel(elemList3);
//    elemList4.add(this.eList.get(1)); // face 11: 7 - 13 - 12
//    cmfdm.modifyCoupledMeshfreeFemModel(elemList4);
//    elemList5.add(this.eList.get(7)); // face 28: 13 - 18 - 12
//    cmfdm.modifyCoupledMeshfreeFemModel(elemList5);
//    
//    assertEquals(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getMeshfreeHE().size(), 2, 0);

  //    System.out.println(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getIntegrationDomains().size());
  //    assertEquals(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getIntegrationDomain("SD-6").getIntegrationCells().size(), 6, 0);
  //    assertEquals(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getIntegrationDomain("SD-7").getIntegrationCells().size(), 8, 0);
  //    assertEquals(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getIntegrationDomain("SD-8").getIntegrationCells().size(), 6, 0);
  //    assertEquals(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getIntegrationDomain("SD-11").getIntegrationCells().size(), 4, 0);
  //    assertEquals(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getIntegrationDomain("SD-12").getIntegrationCells().size(), 10, 0);
  //    assertEquals(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getIntegrationDomain("SD-13").getIntegrationCells().size(), 10, 0);
  //    assertEquals(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getIntegrationDomain("SD-14").getIntegrationCells().size(), 6, 0);
  //    assertEquals(((CoupledSmoothedPimMeshfreeFemModel) cmfdm.getModel()).getIntegrationDomain("SD-18").getIntegrationCells().size(), 6, 0);
  }
  

  
  
}
