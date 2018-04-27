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
 * This class represents the following numerical treatment type of random particles
 * distribution geometries:
 * 
 * <p>(1) CONFORM MESH: After a specific routine had generated the particles,
 * another routine re-meshes the inputed model and establish a conform
 * triangular (and random) mesh within the domain.
 * 
 * @author Humberto Monteiro
 *
 */
public class ConformMeshTreatTypeSetuper implements Setuper {
  
  private double elementSize;
  
  @Override
  public void setUp(Model model, ModelDataManager dataManager) {
    this.divideAllParticles(dataManager);
    this.generateMesh(dataManager);
  }
  
  /**
   * Divides a particle boundary in nDiv vertices.
   * 
   * @author Marcella Andrade
   * 
   * @param particle A particle.
   * @param nDiv The number of points on the particle boundary.
   * @return A list of Vertex objects representing the points in the boundary.
   */
  public ArrayList<Vertex> divideParticle(Particle particle, int nDiv) {
    ArrayList<IPoint3d> discreteParticlePoints = particle.getDiscretizedShape(nDiv);
    ArrayList<Vertex> discreteParticleVertices = new ArrayList<Vertex>();
    for (int i = 0; i < discreteParticlePoints.size(); i++) {
      Vertex vertex = new Vertex(i + "", discreteParticlePoints.get(i));
      discreteParticleVertices.add(vertex);
    }
    return discreteParticleVertices;
  }
  
  /**
   * Method that divide all the particles genereted by data manager based on the minimium
   * characteristic size ('radius' of the smaller particle).
   * 
   * <p>NR = R/r * nr
   * 
   * <p>in which, 'NR' is the number of divisions of a current particle; 'R' is the 
   * current particle radius; 'r' is the minimum particle radius e 'nr' is number 
   * of divisions of the smaller particle.
   * 
   * <p>*NOTE*: this method is makes sense for spherical particles; for irregular ones
   * it returns the discretized shape.
   * 
   * @author Marcella Andrade
   * 
   * @param dataManager A ParticleDataManager.
   * @return List filled with the Vertex objects on the boundary 
   *         of all the particles.
   */
  public ArrayList<Vertex> divideAllParticles(ModelDataManager dataManager) {
    ArrayList<Vertex> discreteParticleVertices = new ArrayList<Vertex>();
    ArrayList<Vertex> discreteAllParticlesVertices = new ArrayList<Vertex>();
    int numbParticles = ((ParticleDataManager) dataManager).getParticleList().size();
    // Dividing the particles
    for (int i = 0; i < numbParticles; i++) {
      // # HARDCODED PARAMETER # - The number of divisions of the smallest particle
      int numberDivSmallestParticle = 6;
      int nDiv = numberDivSmallestParticle * (int) Math.round(((ParticleDataManager) dataManager).getParticleList().get(i)
          .getCharacteristicDimension() / this.smallestSizeParameter(dataManager));
      discreteParticleVertices = this.divideParticle(((ParticleDataManager) dataManager).getParticleList().get(i), nDiv); 
      // Adding all the discretized vertices in a unique list
      for (Vertex vertex : discreteParticleVertices) {
        discreteAllParticlesVertices.add(vertex);
      }
    }
    return discreteAllParticlesVertices;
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
   * Generates a random mesh with triangular elements conforming to the 
   * domain geometry and to the particles boundary.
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
    // Creating a Boundary object based on the input Model HEDS (stored in PDM)
    Boundary boundary = new Boundary(((ParticleDataManager) dataManager).getHalfEdgeDataStructure());
    
    // Setting the element size to the minimum particle charact. dimension
    this.elementSize = this.smallestSizeParameter(dataManager);

    // Dividing the boundary of the domain 
    boundary.divideBoundary(this.elementSize);
    
    // Adding the particles vertices to HEDS
    boundary.getNewDataStructure().getVerticesList().addAll(divideAllParticles(dataManager));
    
    // Creating a Cavendish and generating random vertices all over the domain
    Cavendish cavendish = new Cavendish(this.elementSize, boundary);
    cavendish.fillNodes();
    cavendish.fillHeds();
    
    /* Checking if Cavendish has generated vertices inside some particle;
     * if so, remove it (this prevents the loss of the particle geometry) 
     * # NOT GOOD!#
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
    
    // # NOT GOOD! #
    // Adding the particles vertices to HEDS
    cavendish.getNewDataStructure().getVerticesList().addAll(divideAllParticles(dataManager));

    // Performing Constrained Delaunay triangulation
    LinkedList<Vertex> inverted = new LinkedList<Vertex>();
    int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
    do {
      inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
      i += -1;
    } while (i >= 0);

    double tol = this.elementSize * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
    delaunay.setTolerance(tol);
    delaunay.compute();
    delaunay.applyBoundaryRestrictions(boundary);
    
    // The mesh
    HalfEdgeDataStructure mesh = delaunay.fillHalfEdge();
    System.out.println(mesh.getSummary());
    
    return mesh;
  }

  public double getElementSize() {
    return elementSize;
  }

  public void setElementSize(double elementSize) {
    this.elementSize = elementSize;
  }

} // end class
