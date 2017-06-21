package br.ufmg.dees.insane.model.mesostructuremodel;

import static org.junit.Assert.*;

import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Particle;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;

/**
 * This class tests the ParticleDataManager (PDM). 
 * 
 * @author Humberto Monteiro
 *
 */
public class ParticleDataManagerTest {

  // Some attributes
  static HalfEdgeDataStructure heds;
  static ArrayList<Edge> boundary;
  static ParticleDataManager pdm;
  
  // Auxiliary list for accessory PDM methods
  ArrayList<Particle> auxPlist = new ArrayList<Particle>();
  
  // Expected values arrays
  boolean[] expectedInside = new boolean[10];
  boolean[] expectedOverlap = new boolean[10];
  static int[] expectedNumberParticles = new int[2];
  static double expectedPlaceRatio = 0.0;
  
  /**
   * Initializes the domain and sets the particle distribution 
   * properties.
   */
  @BeforeClass
  public static void setUp() {
    // Fill HEDS
    /* 
     * 4------------3
     * |            | 10cm
     * |            |
     * 1------------2
     *      20cm
     */
    heds = new HalfEdgeDataStructure();
    
    // Vertices
    Vertex v1 = new Vertex("v1", new IPoint3d(0,0,0));
    Vertex v2 = new Vertex("v2", new IPoint3d(20,0,0));
    Vertex v3 = new Vertex("v3", new IPoint3d(20,10,0));
    Vertex v4 = new Vertex("v4", new IPoint3d(0,10,0));
    heds.getVerticesList().add(v1);
    heds.getVerticesList().add(v2);
    heds.getVerticesList().add(v3);
    heds.getVerticesList().add(v4);
    
    //Edges
    Edge e1 = new Edge(v1, v2);
    Edge e2 = new Edge(v2, v3);
    Edge e3 = new Edge(v3, v4);
    Edge e4 = new Edge(v4, v1);
    heds.getEdgesList().add(e1);
    heds.getEdgesList().add(e2);
    heds.getEdgesList().add(e3);
    heds.getEdgesList().add(e4);
        
    //Loops
    Loop l1 = new Loop("l1");
    
    //Face
    Face f1 = new Face("f1", l1);
    heds.getFacesList().add(f1);
    
    //Half edges
    HalfEdge he11 = new HalfEdge(v1, e1);
    HalfEdge he12 = new HalfEdge(v2, e1);
    HalfEdge he21 = new HalfEdge(v2, e2);
    HalfEdge he22 = new HalfEdge(v3, e2);
    HalfEdge he31 = new HalfEdge(v3, e3);
    HalfEdge he32 = new HalfEdge(v4, e3);
    HalfEdge he41 = new HalfEdge(v4, e4);
    HalfEdge he42 = new HalfEdge(v1, e4);
    
    //Setup HEDS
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
    
    //Get boundary
    boundary = heds.getBoundaryEdges();
    //ArrayList<Vertex> boundaryVert = new ArrayList<>(heds.getVerticesList(boundary));
    //double[] boundBox = ComputationalGeometry.getAxisAlignedBoundingBox(boundaryVert);
    
    // Set particle parameters
    pdm = new ParticleDataManager();
    pdm.setParticleType("SphericalParticle"); // or "IrregularParticular"
    //ArrayList<Double> irr = new ArrayList<Double>();
    //irr.add(0,4.0); // sides
    //irr.add(1,0.0); // angular delta
    //irr.add(2,0.0); // radial delta
    //pdm.setIrregularityParameters(irr);
    pdm.setParticleFraction(0.4);
    pdm.setDistributionFactor(0.3);
    pdm.setDistributionType("Continuous");
    pdm.setFullerExp(0.5);
    pdm.setMaxSieveSize(2.5);
    pdm.setMinSieveSize(1.9);
    pdm.setHalfEdgeDataStructure(heds);
    
    // Expected values
    expectedNumberParticles[0] = 20; // min
    expectedNumberParticles[1] = 30; // max
    expectedPlaceRatio = 0.95; // at least 95%
    
  }
  
  /**
   * Tests checkOverlap method of PDM.
   */
  @Ignore("Ignored for now.")
  @Test
  public void testCheckOverlap() {
    // Create particles
    Particle p1 = pdm.createParticle(new IPoint3d(10.0, 8.0, 0.0), 2);
    Particle p2 = pdm.createParticle(new IPoint3d(10.0, 4.0, 0.0), 2);
    Particle p3 = pdm.createParticle(new IPoint3d(4.0, 6.0, 0.0), 1);
    auxPlist.add(p1);
    auxPlist.add(p2);
    auxPlist.add(p3);
    
    // Expected values
    expectedOverlap[0] = true; // 1-2
    expectedOverlap[1] = false; // 2-3
    expectedOverlap[2] = false; // 3-1
    
    System.out.println("\nOverlapping");
    for (int i = 0; i < auxPlist.size(); i++) {
      int nextIndex = i + 1;
      Particle current = auxPlist.get(i);
      Particle next = auxPlist.get(nextIndex % auxPlist.size());
      boolean ovlp = pdm.checkOverlap(current, next);
      System.out.println("(" + i + "-" + nextIndex % auxPlist.size() 
          + "): " + ovlp + "; ");
      assertEquals("Error: some particles overlap!", expectedOverlap[i], ovlp); 
    }   
  }

  /**
   * Tests isParticleInside method of PDM.
   */
  @Ignore("Ignored for now.")
  @Test
  public void testIsParticleInside() {
    // Create particles
    Particle p1 = pdm.createParticle(new IPoint3d(10.0, 8.0, 0.0), 2);
    Particle p2 = pdm.createParticle(new IPoint3d(10.0, 4.0, 0.0), 2);
    Particle p3 = pdm.createParticle(new IPoint3d(4.0, 6.0, 0.0), 1);
    auxPlist.add(p1);
    auxPlist.add(p2);
    auxPlist.add(p3);
    
    // Expected values
    expectedInside[0] = false;
    expectedInside[1] = true;
    expectedInside[2] = true;
    
    System.out.println("\nIs Inside Domain?");
    for (int i = 0; i <  auxPlist.size(); i++) {
      boolean isIn = pdm.isParticleInside((Particle) auxPlist.get(i), 
          boundary, pdm.getDistributionFactor());
      System.out.println("(" + i + "): " + isIn + "; ");
      assertEquals("Error: current particle is not inside!", expectedInside[i], isIn); 
    }   
  }
  
  /**
   * Tests takeAndPlace method of PDM. If it takes to long to
   * generate and place the particles (timeout), it stops and throws
   * an exception.
   * It shouldn't take more than 1s to generate 'SphericalParticles',
   * with a particleFraction of 40%, within a single grading segment 
   * (for example, [2.5-1.9]). Although this time depends on the PC 
   * system configurations.
   * 
   * @throws InterruptedException An exception.
   */
  @Test(timeout = 10000)
  public void testTakeAndPlace() throws InterruptedException {
    // Setting the data manager model 
    pdm.setModel(new MesostructureModel());
    pdm.getModel().setGlobalAnalysisModel(new PlaneStress());
        
    pdm.init();
    
    int numberParticles = pdm.getParticleList().size();
    double placeRatio = pdm.getPlaceRatio();
    
    // Assertions
    assertTrue("Error: not enough particles!", numberParticles > expectedNumberParticles[0]);
    assertTrue("Error: too many particles!", numberParticles < expectedNumberParticles[1]);
    assertTrue("Error: low place ratio!", placeRatio > expectedPlaceRatio);
  }

}
