package br.ufmg.dees.insane.parser.parserRVE;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.particlegenerator.Particle;
import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.stream.IntStream;

public class RVE {
  
  private String aggregateDegeneration;
  private String matrixDegeneration;
    
  private double size;
  private double minAggregateSize;
  private double maxAggregateSize;
  private double maxSpacingBetweenAggregates;
  private double minSpacingBetweenAggregates;
  private double matrixMeshSize;
  private double particleMeshSize;

  
 

  private double fullerExp;
  private double particleFraction;

  private double distributionFactor;
  private String particleType;

  private String distributionType;
  
  private ParticleGenerator pg;
  private HalfEdgeDataStructure heds;
  
  /**
   * The Constructor method for this class.
   * 
   * @param elementLoadList The list of element loads.
   */
  public RVE() {
    
    this.aggregateDegeneration = "Aggregate";
    this.matrixDegeneration = "Matrix";
  }
  
  
  /**
   * @param size
   * @param minAggregateSize
   * @param maxAggregateSize
   * @param fullerExp
   * @param particleFraction
   * @param distributionFactor
   * @param particleType
   * @param distributionType
   */
  public RVE(double size, double minAggregateSize, double maxAggregateSize, double fullerExp,
      double particleFraction, double distributionFactor, String particleType, String distributionType) {
    
    super();
    this.size = size;
    this.minAggregateSize = minAggregateSize;
    this.maxAggregateSize = maxAggregateSize;
    this.fullerExp = fullerExp;
    this.particleFraction = particleFraction;
    this.distributionFactor = distributionFactor;
    this.particleType = particleType;
    this.distributionType = distributionType;
    this.aggregateDegeneration = "Aggregate";
    this.matrixDegeneration = "Matrix";
    
    pg = new ParticleGenerator();
    heds =this.getHead(size);
    
    pg.setMinSieveSize(minAggregateSize);
    pg.setMaxSieveSize(maxAggregateSize);
    pg.setDistributionType(distributionType);
    pg.setParticleType(particleType);
    pg.setFullerExp(fullerExp);
    pg.setDistributionFactor(distributionFactor);
    pg.setParticleFraction(particleFraction);
    pg.setHalfEdgeDataStructure(heds);
    
    pg.init();
    UpdateMaxSpacingBetweenAggregates();
    matrixMeshSize = this.minSpacingBetweenAggregates/2;
    particleMeshSize = this.minSpacingBetweenAggregates/2;
  }



  public void init() {
    
    pg = new ParticleGenerator();
    heds =this.getHead(size);
    
    pg.setMinSieveSize(minAggregateSize);
    pg.setMaxSieveSize(maxAggregateSize);
    pg.setDistributionType(distributionType);
    pg.setParticleType(particleType);
    pg.setFullerExp(fullerExp);
    pg.setDistributionFactor(distributionFactor);
    pg.setParticleFraction(particleFraction);
    pg.setHalfEdgeDataStructure(heds);
    
    pg.init();
    UpdateMaxSpacingBetweenAggregates();
    
  }
  
  public ArrayList<Edge> getBoundaryEdges(){
    return heds.getBoundaryEdges();
  }
  
  public int getNumberOfParticles() {
    return pg.getParticleList().size();  
  }
  
  public ArrayList<Particle> getParticleList(){
    return pg.getParticleList();
  };
  
  public LinkedList<Vertex> getVerticesList(){
    return heds.getVerticesList();
  }

  public String[] getAgregatesIdList() {
    
    String[] poinstId = Arrays.stream(IntStream.rangeClosed(1, pg.getParticleList().size()).toArray())
        .mapToObj(String::valueOf)
        .toArray(String[]::new);
    
    return poinstId;
  };
  
  private void UpdateMaxSpacingBetweenAggregates() {
        
    Vertex startVMax;
    Vertex endVMax;
    
    Vertex startVMin;
    Vertex endVMin;
    
    // Cria uma lista de vertices com as coordendas das particulas
    LinkedList<Vertex> vertices= new LinkedList<Vertex>();
    ArrayList<Particle> particleList =  pg.getParticleList();
    
    for (Particle particle : particleList) {
      vertices.add(new Vertex(Integer.toString(particle.getLabel()), particle.getPosition()));
    }
    
    Delaunay tri = new Delaunay(vertices);
    tri.compute();
    LinkedList<Edge> edgeList = tri.fillHalfEdge().getEdgesList();
    
    double lenghMax = edgeList.get(0).getLength();
    double lenghMin = edgeList.get(0).getLength();
    
    startVMax = edgeList.get(0).getVStart();
    endVMax = edgeList.get(0).getVEnd();   
    startVMin = edgeList.get(0).getVEnd();  
    endVMin = edgeList.get(0).getVEnd();  
    
    // Find max and min values
    
    for (Edge edge : edgeList) {
      if (edge.getLength() > lenghMax) {
        lenghMax = edge.getLength();
        startVMax = edge.getVStart();
        endVMax = edge.getVEnd();        
      };
      
      if (edge.getLength() < lenghMin) {
        lenghMin = edge.getLength();
        startVMin = edge.getVStart();
        endVMin = edge.getVEnd();        
      };
    };
    

    double r = getParticle(startVMax.getCoords()).getCharacteristicDimension();
    r+= getParticle(endVMax.getCoords()).getCharacteristicDimension();
    maxSpacingBetweenAggregates = lenghMax - r;
    
    r = getParticle(startVMin.getCoords()).getCharacteristicDimension();
    r+= getParticle(endVMin.getCoords()).getCharacteristicDimension();
    minSpacingBetweenAggregates = lenghMin - r;
    
  }
  

  /**
   * @return the maxSpacingBetweenAggregates
   */
  public double getMaxSpacingBetweenAggregates() {
    return maxSpacingBetweenAggregates;
  }


  /**
   * @return the minSpacingBetweenAggregates
   */
  public double getMinSpacingBetweenAggregates() {
    return minSpacingBetweenAggregates;
  }


  private Particle getParticle(IPoint3d center) {
    
    for (Particle particle : pg.getParticleList()) {
      if (center.isTheSame(particle.getPosition())) {
        return particle;
      };
    };
    
    return null;
  }
  
  /**
   * Documentar: gera o contorno do elemento
   */
  private HalfEdgeDataStructure getHead(double specimenSize ) {
    
    LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
   
    double[] multX = {0.0, 0.5, 1.0, 1.0, 1.0, 0.5, 0.0, 0.0};
    double[] multY = {0.0, 0.0, 0.0, 0.5, 1.0, 1.0, 1.0, 0.5};
    String id;
    
    for (int i = 0; i < multX.length; i++) {
      id = Integer.toString(i+1);
      verticesList.add(new Vertex(id, new IPoint3d(multX[i]*specimenSize, multY[i]*specimenSize, 0.0)));
    }
        
    HalfEdgeDataStructure boundary = new HalfEdgeDataStructure();
    boundary.fillHalfEdgeDataStructureFromFace(verticesList, "boundary");
    boundary.setVerticesList(verticesList);
    
    return boundary;
  }
  
  
  /**
   * @return the aggregateDegeneration
   */
  public String getAggregateDegeneration() {
    return aggregateDegeneration;
  }

  /**
   * @param aggregateDegeneration the aggregateDegeneration to set
   */
  public void setAggregateDegeneration(String aggregateDegeneration) {
    this.aggregateDegeneration = aggregateDegeneration;
  }

  /**
   * @return the matrixDegeneration
   */
  public String getMatrixDegeneration() {
    return matrixDegeneration;
  }

  /**
   * @param matrixDegeneration the matrixDegeneration to set
   */
  public void setMatrixDegeneration(String matrixDegeneration) {
    this.matrixDegeneration = matrixDegeneration;
  }

  /**
   * @return the size
   */
  public double getSize() {
    return size;
  }

  /**
   * @param size the size to set
   */
  public void setSize(double size) {
    this.size = size;
  }

  /**
   * @return the minAggregateSize
   */
  public double getMinAggregateSize() {
    return minAggregateSize;
  }

  /**
   * @param minAggregateSize the minAggregateSize to set
   */
  public void setMinAggregateSize(double minAggregateSize) {
    this.minAggregateSize = minAggregateSize;
  }

  /**
   * @return the maxAggregateSize
   */
  public double getMaxAggregateSize() {
    return maxAggregateSize;
  }

  /**
   * @param maxAggregateSize the maxAggregateSize to set
   */
  public void setMaxAggregateSize(double maxAggregateSize) {
    this.maxAggregateSize = maxAggregateSize;
  }

  /**
   * @return the fullerExp
   */
  public double getFullerExp() {
    return fullerExp;
  }

  /**
   * @param fullerExp the fullerExp to set
   */
  public void setFullerExp(double fullerExp) {
    this.fullerExp = fullerExp;
  }

  /**
   * @return the particleFraction
   */
  public double getParticleFraction() {
    return particleFraction;
  }

  /**
   * @param particleFraction the particleFraction to set
   */
  public void setParticleFraction(double particleFraction) {
    this.particleFraction = particleFraction;
  }

  /**
   * @return the distributionFactor
   */
  public double getDistributionFactor() {
    return distributionFactor;
  }

  /**
   * @param distributionFactor the distributionFactor to set
   */
  public void setDistributionFactor(double distributionFactor) {
    this.distributionFactor = distributionFactor;
  }

  /**
   * @return the particleType
   */
  public String getParticleType() {
    return particleType;
  }

  /**
   * @param particleType the particleType to set
   */
  public void setParticleType(String particleType) {
    this.particleType = particleType;
  }

  /**
   * @return the distributionType
   */
  public String getDistributionType() {
    return distributionType;
  }

  /**
   * @param distributionType the distributionType to set
   */
  public void setDistributionType(String distributionType) {
    this.distributionType = distributionType;
  }

  /**
   * @return the matrixMeshSize
   */
  public double getMatrixMeshSize() {
    return matrixMeshSize;
  }


  /**
   * @param matrixMeshSize the matrixMeshSize to set
   */
  public void setMatrixMeshSize(double matrixMeshSize) {
    this.matrixMeshSize = matrixMeshSize;
  }


  /**
   * @return the particleMeshSize
   */
  public double getParticleMeshSize() {
    return particleMeshSize;
  }


  /**
   * @param particleMeshSize the particleMeshSize to set
   */
  public void setParticleMeshSize(double particleMeshSize) {
    this.particleMeshSize = particleMeshSize;
  }
  
}

