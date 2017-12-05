package br.ufmg.dees.insane.model.mesostructuremodel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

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

/**
 * This class tests the ParticleDataManager (PDM).
 * 
 * @author Humberto Monteiro
 *
 */
@RunWith(Parameterized.class)
public class ParticleDataManagerTest {

  // Some attributes
  HalfEdgeDataStructure heds;
  ArrayList<Edge> boundary;
  ParticleDataManager pdm;

  // Auxiliary list for accessory PDM methods
  ArrayList<Particle> auxPlist = new ArrayList<Particle>();

  // Expected values attributes declaration
  boolean[] expectedInside = new boolean[10];
  boolean[] expectedOverlap = new boolean[10];
  int expectedMinNumberParticles = 0;
  int expectedMaxNumberParticles = 0;
  double expectedPlaceRatio = 0.0;
  double tolerance = 0.00001;

  /**
   * Parameters for multiple runs.
   * 
   * @return Parameters.
   */
  @Parameters
  public static Collection<Object[]> generateParams() {
    List<Object[]> params = new ArrayList<Object[]>();
    for (int i = 1; i <= 100; i++) { // 100 runs
      params.add(new Object[] { i });
    }
    return params;
  }

  /**
   * Constructor for Parameterized Run.
   * 
   * @param param Number of runs.
   */
  public ParticleDataManagerTest(int param) {

  }

  /**
   * Initializes the domain and sets the particle distribution properties.
   */
  @Before
  public void setUp() {
    // # SET DOMAIN GEOMETRY #
    // Fill heds
    /*
     * 4------------3
     * |            | 10cm 
     * |            |
     * 1------------2 
     *      20cm
     */
    heds = new HalfEdgeDataStructure();

    // Vertices
    Vertex v1 = new Vertex("v1", new IPoint3d(0, 0, 0));
    Vertex v2 = new Vertex("v2", new IPoint3d(20, 0, 0));
    Vertex v3 = new Vertex("v3", new IPoint3d(20, 10, 0));
    Vertex v4 = new Vertex("v4", new IPoint3d(0, 10, 0));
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

    // Get boundary
    boundary = heds.getBoundaryEdges();
    // ArrayList<Vertex> boundaryVert = new
    // ArrayList<>(heds.getVerticesList(boundary));
    // double[] boundBox =
    // ComputationalGeometry.getAxisAlignedBoundingBox(boundaryVert);

    // # SET DATA MANAGER ATTRIBUTES #
    // Set particle parameters
    pdm = new ParticleDataManager();
    //pdm.setParticleType("SphericalParticle");
    pdm.setParticleType("IrregularParticle");
    ArrayList<Double> irr = new ArrayList<Double>();
    irr.add(0, 5.0);    // sides
    irr.add(1, 0.02);   // angular delta
    irr.add(2, 0.02);   // radial delta
    pdm.setIrregularityParameters(irr);
    pdm.setParticleFraction(0.2);    // need to change min and max particle number
    pdm.setDistributionFactor(0.3);
    pdm.setDistributionType("Continuous");
    pdm.setFullerExp(0.5);      
    pdm.setMaxSieveSize(2.5);        // need to change min and max particle number
    pdm.setMinSieveSize(1.25);       // need to change min and max particle number
    pdm.setHalfEdgeDataStructure(heds);

    // # SET EXPECTED VALUES#
    expectedMinNumberParticles = 10; // min
    expectedMaxNumberParticles = 50; // max
    expectedPlaceRatio = 0.95;       // at least XX%
  }

  /**
   * Tests checkOverlap method of PDM.
   */
  @Ignore("Tested! Ignore for now.")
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
      System.out.println("(" + i + "-" + nextIndex % auxPlist.size() + "): " + ovlp + "; ");
      assertEquals("Error: some particles overlap!", expectedOverlap[i], ovlp);
    }
  }

  /**
   * Tests isParticleInside method of PDM.
   */
  @Ignore("Tested! Ignore for now.")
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
    for (int i = 0; i < auxPlist.size(); i++) {
      boolean isIn = pdm.isParticleInside((Particle) auxPlist.get(i), 
          boundary, pdm.getDistributionFactor());
      System.out.println("(" + i + "): " + isIn + "; ");
      assertEquals("Error: current particle is not inside!", expectedInside[i], isIn);
    }
  }

  // MAIN TEST
  /**
   * Tests takeAndPlace method of PDM. If it takes to long to generate and place
   * the particles (timeout), it stops and throws an exception. It shouldn't
   * take more than 1s to generate 'SphericalParticles', with a particleFraction
   * of 20%, within a single grading segment (for example, [2.5-1.9]). Although
   * this time depends on the PC system configurations.
   * 
   * @throws InterruptedException
   *           An exception.
   */
  @Ignore("Tested! Ignore for now.")
  @Test(timeout = 10000)
  public void testTakeAndPlace() throws InterruptedException {
    // Setting the data manager model
    pdm.setModel(new RandomParticleDistributionModel());
    pdm.getModel().setGlobalAnalysisModel(new PlaneStress());

    // Triggering the PDM init
    pdm.init();

    int numberParticles = pdm.getParticleList().size();
    double placeRatio = pdm.getPlaceRatio();

    // Assertions
    assertTrue("low place ratio (placeRatio: " + placeRatio + " < expectedPlaceRatio: " 
        + expectedPlaceRatio + ")!", placeRatio > expectedPlaceRatio);
    
    assertTrue("not enough particles (numberParticles: " + numberParticles 
        + " < expectedMinNumberParticles: " + expectedMinNumberParticles + ")!",
        numberParticles >= expectedMinNumberParticles);
    
    assertTrue("too many particles (numberParticles: " + numberParticles 
        + " > expectedMaxNumberParticles: " + expectedMaxNumberParticles + ")!", 
        numberParticles <= expectedMaxNumberParticles);

  }
  

} // end class
