package br.ufmg.dees.insane.model.mesostructuremodel.setuper;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.integration.NearWeakly2DSemiAnalyticalTellesCe;
import br.ufmg.dees.insane.model.mesh.Mesh;
import br.ufmg.dees.insane.model.mesh.nodegeneration.Cavendish;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Particle;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class LatticeModelTreatTypeSetuper implements Setuper {

  private HalfEdgeDataStructure originalDataStructure = null;
  private LinkedList<Edge> outerEdges = null;
  private double elementSize;
  Mesh mesh;

  /**
   * A method to generate the mesh. CONFORM MESH
   */
  public void generateMesh(ModelDataManager dataManager) {
    Boundary boundary = new Boundary(((ParticleDataManager) dataManager).getHalfEdgeDataStructure());
    elementSize = this.smallestSizeParameter(dataManager);
    boundary.divideBoundary(elementSize);
    Cavendish cavendish = new Cavendish(elementSize, boundary);
    cavendish.fillNodes();
    cavendish.fillHeds();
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
    LinkedList<Vertex> inverted = new LinkedList<Vertex>();

    int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
    do {
      inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
      i += -1;
    } while (i >= 0);

    double tol = elementSize * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
    delaunay.setTolerance(tol);
    delaunay.compute();

    delaunay.applyBoundaryRestrictions(boundary);
    HalfEdgeDataStructure newDataStructure = delaunay.fillHalfEdge();
    
    System.out.println(newDataStructure.getSummary());

  }

  /**
   * Mesh LESS REFINED A method to generate the mesh connecting the centers of
   * this particles
   */
  public void generateMeshParticleCenters(ModelDataManager dataManager) {
    // Boundary boundary = new Boundary(((ParticleDataManager)
    // dataManager).getHalfEdgeDataStructure());
    LinkedList<Vertex> particleCentersVertexList = new LinkedList<Vertex>();
    particleCentersVertexList = ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().getVerticesList();
    // int numbParticles = particleCentersVertexList.size();
    Delaunay delaunay = new Delaunay(particleCentersVertexList);
    // delaunay.setTolerance(tol);
    delaunay.compute();
    // delaunay.applyBoundaryRestrictions(boundary);
    HalfEdgeDataStructure newDataStructure = delaunay.fillHalfEdge();
    System.out.println(" sobre Dealaunay numero de faces " + delaunay.getHalfEdge().getNumberOfFaces());
    System.out.println(" sobre Dealaunay sumario " + delaunay.getHalfEdge().getSummary());
  }

  /**
   * Method that fills the halfedgeStrcture from the points generated from
   * particles.
   * 
   * @param dataManager
   */
  public void fillHedsSWithParticleData(ModelDataManager dataManager) {
    HalfEdgeDataStructure adicionalVertex = new HalfEdgeDataStructure();
    ArrayList<Vertex> verticesParticles = this.divideAllParticles(dataManager);
    for (int j = 0; j < verticesParticles.size(); j++) {
      ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().addVertex(verticesParticles.get(j));
     // System.out.println(" Vertice das particulas " + verticesParticles.get(j).getId());
    }
    System.out.println(" sumario da Heads"  + ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().getSummary());
    // LinkedList<Edge> edges = new LinkedList<Edge>();
    // LinkedList<Face> faces = new LinkedList<Face>();
    // LinkedList<Loop> loops = new LinkedList<Loop>();
    // for ( int j = 0; j < verticesParticles.size()/ 4 ; j++) {
    // Face face = new Face();
    // face.setIndex(" f" + 4 * j);
    // Loop loop = new Loop();
    // loop.setId(" loop " + 4 * j);
    // faces.add(face);
    // loops.add(loop);
    // newDataStructure.getFacesList().get(j).getLoopList().add(loop);
    // }
    ////
    // newDataStructure.setFacesList(faces);
    //
    //
    // for(int i = 0; i < verticesParticles.size() ; i++){
    // newDataStructure.getVerticesList().add(verticesParticles.get(i));
    // Edge e = new Edge();
    // if (i< (verticesParticles.size()-1)) {
    // e = new Edge(verticesParticles.get(i), (verticesParticles.get(i + 1)) );
    // }else {
    // e = new Edge(verticesParticles.get(i), (verticesParticles.get(0)) );
    // }
    //// edges.add(e);
    // newDataStructure.setEdgesList(edges);
    // newDataStructure.getFacesList().get(i).setLoopList(loops);

    // }

    // newDataStructure.setSolidsList((((ParticleDataManager)
    // dataManager).getHalfEdgeDataStructure().getSolidsList()));
    // newDataStructure.setVerticesList(((((ParticleDataManager)
    // dataManager).getHalfEdgeDataStructure().getVerticesList())));
    // newDataStructure.setEdgesList(((((ParticleDataManager)
    // dataManager).getHalfEdgeDataStructure().getEdgesList())));
    // newDataStructure.setFacesList(((((ParticleDataManager)
    // dataManager).getHalfEdgeDataStructure().getFacesList())));

  }

  /**
   * Method that divide only one particle in nDiv vertex in the particle boundary
   * 
   * @param particle
   * @param nDiv
   * @return list of vertex that will be used to discretize all problem
   *         analyzed.
   * @author Marcella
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
   * Method to catch the smallest radius of a particle and than set it in the
   * element size to generate mesh for example.
   * 
   * @param dataManager
   * @return the smallest radius particle
   * @author Marcella
   */
  public double smallestSizeParameter(ModelDataManager dataManager) {
    ArrayList<Particle> particleList = ((ParticleDataManager) dataManager).getParticleList();
    double particleRadioList[] = new double[particleList.size()];
    double minDist = 0;
    for (int i = 0; i < particleList.size(); i++) {
      particleRadioList[i] = ((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension();
      for (int j = 0; j < i; j++) {
        minDist = Math.min(particleRadioList[i], particleRadioList[j]);

      }
    }
    this.elementSize = minDist;
    System.out.println(" Menor particula " + minDist);
    return minDist;
  }

  /**
   * Method that divide all particles genereted based on the minimium
   * characteristic size.
   * 
   * @param dataManager
   * @return ArrayList<Vertex> filled with the vertex that are in the particles
   *         boundary.
   */
  public ArrayList<Vertex> divideAllParticles(ModelDataManager dataManager) {
    ArrayList<Vertex> discreteParticleVertices = new ArrayList<Vertex>();
    ArrayList<Vertex> discreteAllParticlesVertices = new ArrayList<Vertex>();
    int numbParticles = ((ParticleDataManager) dataManager).getParticleList().size();
    int count = 0;
    for (int i = 0; i < numbParticles; i++) {
      int numberDivSmallestParticle = 6;
      int div = numberDivSmallestParticle * (int) Math.round(((ParticleDataManager) dataManager).getParticleList().get(i)
          .getCharacteristicDimension() / this.smallestSizeParameter(dataManager));
      discreteParticleVertices = this.divideParticle(((ParticleDataManager) dataManager).getParticleList().get(i), div); 
      for (Vertex vertex : discreteParticleVertices) {
        System.out.println("\nDiscretized Particle");
        System.out.println(vertex.getCoords().getX() + "; " + vertex.getCoords().getY());
      }
      count = count + div;
      System.out.println(" Lista da Particula " + i);
      System.out.println(" Dividida em " + div);
      System.out.println(" raio particula atual " + ((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension());
      System.out.println(" raio particula menor " + this.smallestSizeParameter(dataManager));
      System.out.println(" razão dos raios  " + (((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension()
          / this.smallestSizeParameter(dataManager)));
      for (Vertex vertex : discreteParticleVertices) {
        discreteAllParticlesVertices.add(vertex);
        // System.out.println(" posição" + vertex + " pontos com coordenadas " +
        // vertex.getCoords().getX() + " e y = " + vertex.getCoords().getY());
      }
      // for (int j = i * discreteParticleVertices.size(); j < (i + 1) * div; j ++ ) {
      // discreteAllParticlesVertices.addAll(j, discreteParticleVertices);
      // }
    }
    System.out.println(" count vale " + count);
    return discreteAllParticlesVertices;
  }

  @Override
  public void setUp(Model model, ModelDataManager dataManager) {
    // fillHedsSWithParticleData(dataManager);
    divideAllParticles(dataManager);
    // generateMesh(dataManager);

  }

}
