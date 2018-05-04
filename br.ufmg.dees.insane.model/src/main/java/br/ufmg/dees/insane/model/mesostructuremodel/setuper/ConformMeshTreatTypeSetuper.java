package br.ufmg.dees.insane.model.mesostructuremodel.setuper;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.mesh.nodegeneration.Cavendish;
import br.ufmg.dees.insane.model.mesh.nodegeneration.RandomMesh;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Particle;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * This class represents the following numerical treatment type of random
 * particles distribution geometries:
 * 
 * <p>(1) CONFORM MESH: After a specific routine had generated the particles,
 * another routine re-meshes the inputed model and establish a conform
 * triangular (and random) mesh within the domain.
 * 
 * <p>*NOTE 1*: The current implementation has a <b>BIG LIMITATION</b>:
 * 
 * <p>[a] a single (average) element size (tied to the minimum particle charact. size);
 * 
 * <p>[b] the maximum particle size must be, at the most, three times greater
 * than the minimum particle size [maxSieveSize <= 3 * minSieveSize]; i.e., the
 * grading curve must be formed by only four consecutive grading segments.
 * 
 * @author Humberto Monteiro
 *
 */
public class ConformMeshTreatTypeSetuper implements Setuper {

  private double elementSize;
  
  private ArrayList<Vertex> particleVerticesList = new ArrayList<Vertex>();
  
  @Override
  public void setUp(Model model, ModelDataManager dataManager) {
    this.generateMesh(dataManager);
  }

  /**
   * Divides a particle boundary in nDiv vertices.
   * 
   * @author Marcella Andrade
   * 
   * @param particle A particle.
   * @param nDiv The number of points on the particle boundary.
   * @param needExtraLayer A boolean which indicates whether the particle needs
   *        a extra layer o discrete points inside the particle or just points
   *        on the boundary.
   * @param controlParameter A control parameter to calculate the number of extra
   *        layers.
   * @return A list of Vertex objects representing the points in the boundary.
   */
  public ArrayList<Vertex> divideParticle(Particle particle, int nDiv, boolean needExtraLayer, int controlParameter) {
    ArrayList<IPoint3d> discreteParticlePoints = particle.getDiscretizedShape(nDiv, needExtraLayer, controlParameter);
    ArrayList<Vertex> discreteParticleVertices = new ArrayList<Vertex>();
    for (int i = 0; i < discreteParticlePoints.size(); i++) {
      Vertex vertex = new Vertex(i + "", discreteParticlePoints.get(i));
      discreteParticleVertices.add(vertex);
    }
    return discreteParticleVertices;
  }

  /**
   * Method that divide all the particles genereted by data manager based on the
   * minimium characteristic size ('radius' of the smaller particle).
   * 
   * <p>NR = R/r * nr
   * 
   * <p>in which, 'NR' is the number of divisions of a current particle; 'R' is
   * the current particle radius; 'r' is the minimum particle radius e 'nr' is
   * number of divisions of the smaller particle (THIS 'nr' NUMBER IS HARDCODED
   * HERE! We assume that the smaller particle boundary should be divided into 
   * aprox. 6 to 8 parts parts).
   * 
   * <p>*NOTE 1*: this method makes sense for spherical particles; for
   * irregular ones it returns the discretized shape (i.e., the particles
   * corner points).
   * 
   * <p>*NOTE 2*: although the number of interior points for each particle is somehow
   * calculated and fixed by the routine, the consecutive triangulation process
   * may generate some unwanted points inside the particle (but the tests didn't show 
   * any particle shape loss so far).
   * 
   * @author Marcella Andrade e Humberto Monteiro
   * 
   * @param dataManager A ParticleDataManager.
   * @return List filled with the Vertex objects on the boundary of all the
   *         particles.
   */
  public void divideAllParticles(ModelDataManager dataManager) {
    ArrayList<Vertex> discreteParticleVertices = new ArrayList<Vertex>();
    ArrayList<Vertex> allDiscreteParticlesVertices = new ArrayList<Vertex>();
    int numbParticles = ((ParticleDataManager) dataManager).getParticleList().size();
    // Dividing the particles
    for (int i = 0; i < numbParticles; i++) {
      // # HARDCODED PARAMETER # - The number of divisions of the smallest particle
      int numberDivSmallestParticle = 8;
      int nDiv = numberDivSmallestParticle
          * (int) Math.round(((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension()
              / this.smallestSizeParameter(dataManager));
      /* If the current particle is '2x bigger' than the smaller, it'll need 
       * additional points inside of itself, so the triangulation "won't generate"
       * (for the most part) unwanted points inside the particle and the particle 
       * form will be kept.
       */
      boolean needExtraLayer = false;
      if (nDiv >= 2 * numberDivSmallestParticle) {
        needExtraLayer = true;
      }
      discreteParticleVertices = this.divideParticle(((ParticleDataManager) dataManager).getParticleList().get(i), nDiv,
          needExtraLayer, numberDivSmallestParticle);
      // Adding all the discretized vertices in a unique list
      for (Vertex vertex : discreteParticleVertices) {
        this.particleVerticesList.add(vertex);
      }
    }
  }

  /**
   * Method to catch the smallest radius of a particle and than set it in the
   * element size to generate mesh.
   * 
   * @author Marcella Andrade
   * 
   * @param dataManager A model data manager.
   * @return The smallest particle radius.
   */
  public double smallestSizeParameter(ModelDataManager dataManager) {
    ArrayList<Particle> particleList = ((ParticleDataManager) dataManager).getParticleList();
    double[] particleRadioList = new double[particleList.size()];
    double minDist = 0;
    // Getting the minimum particle radius
    for (int i = 0; i < particleList.size(); i++) {
      particleRadioList[i] = ((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension();
      for (int j = 0; j < i; j++) {
        minDist = Math.min(particleRadioList[i], particleRadioList[j]);
      }
    }
    this.elementSize = minDist;
    return minDist;
  }

  /**
   * Generates a random mesh with triangular elements conforming to the domain
   * geometry and to the particles boundary.
   * 
   * <p>This method is similar to {@link RandomMesh#generateMesh()}.
   * 
   * @see RandomMesh
   * 
   * @author Humberto Monteiro e Marcella Andrade
   * 
   * @param dataManager A ParticleDataManager.
   * @return A mesh in HEDS.
   */
  public HalfEdgeDataStructure generateMesh(ModelDataManager dataManager) {
    System.out.println("\nGenerating mesh...");
    // Tic-
    long start = System.currentTimeMillis();
    
    // Creating a Boundary object based on the input Model HEDS (stored in PDM)
    Boundary boundary = new Boundary(((ParticleDataManager) dataManager).getHalfEdgeDataStructure());

    // Setting the element size to the minimum particle charact. dimension
    this.elementSize = this.smallestSizeParameter(dataManager);

    // Dividing the boundary of the domain
    boundary.divideBoundary(this.elementSize);

    /* Adding the particles vertices to the HEDS of the Boundary object (this prevents 
     * the Cavendish of generating random points too close to the particles discretization)
     */
    boundary.getNewDataStructure().getVerticesList().addAll(this.particleVerticesList);

    // Creating a Cavendish and generating random vertices all over the domain
    Cavendish cavendish = new Cavendish(this.elementSize, boundary);
    cavendish.fillNodes();
    cavendish.fillHeds();

    /* Checking if Cavendish has generated vertices inside some particle; if so,
     * remove it (this prevents the loss of the particle geometry)
     */
    LinkedList<Vertex> verticesList = cavendish.getNewDataStructure().getVerticesList();
    for (int i = 0; i < verticesList.size(); i++) {
      for (Particle particle : ((ParticleDataManager) dataManager).getParticleList()) {
        boolean isInside = ComputationalGeometry.isPointInCircle(verticesList.get(i).getCoords(),
            particle.getPosition(), particle.getCharacteristicDimension());
        if (isInside) {
          cavendish.getNewDataStructure().getVerticesList().remove(verticesList.get(i));
        }
      }
    }

    // Adding the particles discretization (vertices) to the HEDS again (as they were removed previously)
    cavendish.getNewDataStructure().getVerticesList().addAll(this.particleVerticesList);

    // Performing Constrained Delaunay triangulation
    LinkedList<Vertex> inverted = new LinkedList<Vertex>();
    int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
    do {
      inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
      i += -1;
    } while (i >= 0);

    double tol = this.elementSize * 1E-9;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
    delaunay.setTolerance(tol);
    delaunay.compute();
    delaunay.applyBoundaryRestrictions(boundary);
    // Delaunay delaunay = new Delaunay(inverted);
    // delaunay.setTolerance(tol);
    // delaunay.compute();

    // The mesh
    HalfEdgeDataStructure mesh = delaunay.fillHalfEdge();
    System.out.println(mesh.getEdgesSummary());

    // -Tac
    long end = System.currentTimeMillis();
    
    System.out.println("\nMesh generation took " + (end - start) + " ms");
    
    return mesh;
  }
  
  public Model translateMeshToModel(HalfEdgeDataStructure mesh, ModelDataManager dataManager) {
    
    return null;
  }
  
  public double getElementSize() {
    return elementSize;
  }

  public void setElementSize(double elementSize) {
    this.elementSize = elementSize;
  }

} // end class
