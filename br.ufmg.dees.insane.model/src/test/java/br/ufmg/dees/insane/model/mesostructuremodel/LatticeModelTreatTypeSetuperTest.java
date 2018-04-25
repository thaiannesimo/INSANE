package br.ufmg.dees.insane.model.mesostructuremodel;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.LatticeModelTreatTypeSetuper;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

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

}
