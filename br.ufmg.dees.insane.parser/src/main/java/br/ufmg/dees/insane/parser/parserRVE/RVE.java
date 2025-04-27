package br.ufmg.dees.insane.parser.parserRVE;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.particlegenerator.CircularParticle;
import br.ufmg.dees.insane.geometry.particlegenerator.Particle;
import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;
import br.ufmg.dees.insane.geometry.particlegenerator.PolygonalParticle;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.Random;
import java.util.function.BiConsumer;

/**
 * An abstract class that represents the EVR.
 * @author Saulo Silvestre
 * @since May, 2022
 *
 */
public class RVE {
  
  private String aggregateDegeneration;
  private String matrixDegeneration;
  private String itzDegeneration;
    
  private double size;
  private double evrSizeFactor;
  private double minAggregateSizeCurve;
  private double minAggregateSizeEVR;
  private double maxAggregateSizeCurve;
  private double maxAggregateSizeEVR;
  
  private double maxSpacingBetweenAggregates;
  private double minSpacingBetweenAggregates;
  private double characteristicSpacingBetweenAggregates;
  
  private double matrixMeshSize;
  private double particleMeshSize;
  private double itzMeshSize;
  
  private double itzThickness;
  
  private HashMap<String, Double> spEVR;
  private HashMap<String, Double> spCurve;
  
 
  private double fullerExp;
  private double particleFraction;
  private double distributionFactor;
  private double transitionZoneFactor;
  
  //==================================
  ArrayList<Particle> evrParticles;
  ArrayList<Particle> evrITZParticles;
  ArrayList<Integer> partiallyParticlesId;
  ArrayList<Integer> partiallyITZId;
  //==================================
  
  private ArrayList<Integer> partialContainedPart;
  private ArrayList<Integer> totalContainedPart;
  private ArrayList<Integer> partialContainedITZ;
  private ArrayList<Integer> totalContainedITZ;
  private ArrayList<ArrayList<Integer>> groupsITZ;
  
  private String particleType;

  private String distributionType;
  
  private ParticleGenerator pg;


private HalfEdgeDataStructure evrBoundaryEdges;
  
  private ParticleGenerator pgSample;
  private HalfEdgeDataStructure hedsSample;
  private double evr_size;
  private double evr_xcg;
  private double evr_yxg;
  private boolean itz;
  
  /**
   * The Constructor method for this class.
   * 
   * @param elementLoadList The list of element loads.
   */
  public RVE() {
    
    this.aggregateDegeneration = "Aggregate";
    this.matrixDegeneration = "Matrix";
    this.itzDegeneration ="ITZ";
  }
  
  
  /**
   * @param size
   * @param minAggregateSizeCurve
   * @param maxAggregateSize
   * @param fullerExp
   * @param particleFraction
   * @param distributionFactor
   * @param particleType
   * @param distributionType
   */

  public RVE(double size, double evrSizeFactor, boolean transitionZone, ArrayList<Double> sieves, ArrayList<Double> passingPercentage, 
      double particleFraction, double distributionFactor, String particleType) {
    
    super();
   
    this.size = size;
    this.evrSizeFactor = evrSizeFactor;
    this.itz = transitionZone;
    this.transitionZoneFactor = 0.1;
    this.minAggregateSizeCurve = sieves.get(0);
    this.maxAggregateSizeCurve = sieves.get(sieves.size()-1);
    this.particleFraction = particleFraction;
    this.distributionFactor = distributionFactor;
    this.particleType = ParticleGenerator.CIRCULAR;
    this.distributionType = ParticleGenerator.PRESCRIBED;;
    
    // Degenerations tags
    this.aggregateDegeneration = "Aggregate";
    this.matrixDegeneration = "Matrix";
    
    // creating sample
    // In the sample, particles is random positioned
    pgSample = new ParticleGenerator();
    hedsSample = this.getHead(size);
        
    pgSample.setDistributionType(distributionType);
    pgSample.setParticleType(particleType);
    
    pgSample.setSizes(sieves);
    pgSample.setPrescribedPercentage(passingPercentage);
    
    pgSample.setDistributionFactor(distributionFactor);
    pgSample.setParticleFraction(particleFraction);
    pgSample.setHalfEdgeDataStructure(hedsSample);
    pgSample.init();
    
	this.partialContainedPart = new ArrayList<Integer>();
	this.partialContainedITZ = new ArrayList<Integer>();
	this.totalContainedPart =  new ArrayList<Integer>();
	this.totalContainedITZ =  new ArrayList<Integer>();
	this.groupsITZ = new ArrayList<ArrayList<Integer>>();
    
    //
    // Elaboration the statistics the evr.
    //
    ArrayList<Particle> particleList = pgSample.getParticleList();
    this.minAggregateSizeCurve = round(particleList.get(particleList.size()-1).getCharacteristicDimension()*2, 5);
    this.maxAggregateSizeCurve = round(particleList.get(0).getCharacteristicDimension()*2, 3);
    this.evr_size =  round(pgSample.getParticleList().get(0).getCharacteristicDimension()*evrSizeFactor*2, 5);
    
    // Generating EVR
    this.pg = new ParticleGenerator();
    this.evrBoundaryEdges = this.getHeadEVR(size, this.evr_size);
    
    
    
    pg.setDistributionType(distributionType);
    pg.setParticleType(particleType);
    
    pg.setSizes(sieves);
    pg.setPrescribedPercentage(passingPercentage);
    
    pg.setDistributionFactor(distributionFactor);
    pg.setParticleFraction(particleFraction);
    pg.setHalfEdgeDataStructure(evrBoundaryEdges);
    
    evrParticles = new ArrayList<Particle>(); 
    evrITZParticles = new ArrayList<Particle>();   
    partiallyParticlesId = new ArrayList<Integer>();
    partiallyITZId = new ArrayList<Integer>();
    double t = ((this.transitionZoneFactor) *((this.minAggregateSizeCurve)));  
    setItzMeshSize(t/4);
    setItzThickness(t);
    
    initEVR();
    
    updateSpacingBetweenAggregates();
    
    

    matrixMeshSize = this.characteristicSpacingBetweenAggregates/3;
    particleMeshSize = (this.minAggregateSizeCurve+this.maxAggregateSizeCurve)*0.5/5;

    
  }

  
  /**
   * @param size
   * @param minAggregateSizeCurve
   * @param maxAggregateSize
   * @param fullerExp
   * @param particleFraction
   * @param distributionFactor
   * @param particleType
   * @param distributionType
   */

  public RVE(double size, boolean transitionZone, double evrSize, ArrayList<Double> sieves, ArrayList<Double> passingPercentage, 
      double particleFraction, double distributionFactor, String particleType) {
    
    super();
   
    this.size = size;
    this.evrSizeFactor = 2.5;
    this.itz = transitionZone;
    this.transitionZoneFactor = 0.1;
    this.minAggregateSizeCurve = sieves.get(0);
    this.maxAggregateSizeCurve = sieves.get(sieves.size()-1);
    this.particleFraction = particleFraction;
    this.distributionFactor = distributionFactor;
    this.particleType = ParticleGenerator.CIRCULAR;
    this.distributionType = ParticleGenerator.PRESCRIBED;;
    
    // Degenerations tags
    this.aggregateDegeneration = "Aggregate";
    this.matrixDegeneration = "Matrix";
    
    // creating sample
    // In the sample, particles is random positioned
    pgSample = new ParticleGenerator();
    hedsSample = this.getHead(size);
        
    pgSample.setDistributionType(distributionType);
    pgSample.setParticleType(particleType);
    
    pgSample.setSizes(sieves);
    pgSample.setPrescribedPercentage(passingPercentage);
    
    pgSample.setDistributionFactor(distributionFactor);
    pgSample.setParticleFraction(particleFraction);
    pgSample.setHalfEdgeDataStructure(hedsSample);
    pgSample.init();
    
	this.partialContainedPart = new ArrayList<Integer>();
	this.partialContainedITZ = new ArrayList<Integer>();
	this.totalContainedPart =  new ArrayList<Integer>();
	this.totalContainedITZ =  new ArrayList<Integer>();
	this.groupsITZ = new ArrayList<ArrayList<Integer>>();
    
    //
    // Elaboration the statistics the evr.
    //
    ArrayList<Particle> particleList = pgSample.getParticleList();
    this.minAggregateSizeCurve = round(particleList.get(particleList.size()-1).getCharacteristicDimension()*2, 5);
    this.maxAggregateSizeCurve = round(particleList.get(0).getCharacteristicDimension()*2, 3);
    this.evr_size =  round(evrSize, 5);
    
    // Generating EVR
    this.pg = new ParticleGenerator();
    this.evrBoundaryEdges = this.getHeadEVR(size, this.evr_size);
    
    
    
    pg.setDistributionType(distributionType);
    pg.setParticleType(particleType);
    
    pg.setSizes(sieves);
    pg.setPrescribedPercentage(passingPercentage);
    
    pg.setDistributionFactor(distributionFactor);
    pg.setParticleFraction(particleFraction);
    pg.setHalfEdgeDataStructure(evrBoundaryEdges);
    
    evrParticles = new ArrayList<Particle>(); 
    evrITZParticles = new ArrayList<Particle>();   
    partiallyParticlesId = new ArrayList<Integer>();
    partiallyITZId = new ArrayList<Integer>();
    double t = ((this.transitionZoneFactor) *((this.minAggregateSizeCurve)));  
    setItzMeshSize(t/4);
    setItzThickness(t);
    
    initEVR();
    
    updateSpacingBetweenAggregates();
    
    

    matrixMeshSize = this.characteristicSpacingBetweenAggregates/3;
    particleMeshSize = (this.minAggregateSizeCurve+this.maxAggregateSizeCurve)*0.5/5;

    
  }
  
public void updateTZF(double tzf) {
  this.setTransitionZoneFactor(tzf);
  double t = ((this.transitionZoneFactor) * ((this.minAggregateSizeCurve)));
  setItzMeshSize(t / 4);
  setItzThickness(t);
  updateEvr();
}
  /**
 * @return the partialContainedPart
 */
public ArrayList<Integer> getPartialContainedPart() {
	return partialContainedPart;
}


/**
 * @param partialContainedPart the partialContainedPart to set
 */
public void setPartialContainedPart(ArrayList<Integer> partialContainedPart) {
	this.partialContainedPart = partialContainedPart;
}


public void updateEvr() {
    int id = 0;
    for (Particle particle : evrParticles) {
      id += 1;
      particle.setLabel(id);
	}
    
    initITZParticules();
    initGroups();
}


private void initEVR() {
    this.evrParticles =  pgSample.getParticleInPolygon(this.evrBoundaryEdges, 0.1);
    int id = 0;
    for (Particle particle : evrParticles) {
      id += 1;
      particle.setLabel(id);
	}
    
    initITZParticules();
    initGroups();
  }
  
  private void initITZParticules() {
    evrITZParticles = new ArrayList<Particle>();
    
    int id = evrParticles.size();
    
	for (Particle particle : evrParticles) {  
	  id += 1;
	  IPoint3d position = particle.getPosition();
	  double characteristicDimension = particle.getCharacteristicDimension();
	  Particle p = new CircularParticle(position, characteristicDimension + this.itzThickness);
	  p.setLabel(id);
	  evrITZParticles.add(p);
	}
  }
  

private void initGroups() {
	  
    double minDistLimiter = 0.001;
	this.partialContainedPart = new ArrayList<Integer>();
	this.partialContainedITZ = new ArrayList<Integer>();
	this.totalContainedPart =  new ArrayList<Integer>();
	this.totalContainedITZ =  new ArrayList<Integer>();
	
	for (int i = 0; i < evrParticles.size(); i++) {
		
	  Particle particle = evrParticles.get(i);
	  IPoint3d center = particle.getPosition();
	  double r = particle.getCharacteristicDimension();
	  ArrayList<Edge> edges = evrBoundaryEdges.getBoundaryEdges();
	  boolean isInPolygon = ComputationalGeometry.checkCircleInsidePolygon(center, r, edges, minDistLimiter);
	  
	  if (isInPolygon) {
		  
	    // Adiciona a Particula na lista da completamente contidas
		totalContainedPart.add(particle.getLabel());
		// verifica se a interface também está contida
		Particle itzParticle = evrITZParticles.get(i);
		r = itzParticle.getCharacteristicDimension();
		boolean itzIsInPolygon = ComputationalGeometry.checkCircleInsidePolygon(center, r, edges, minDistLimiter);
		
		if (itzIsInPolygon) {
		  totalContainedITZ.add(itzParticle.getLabel());
		} else {
		  partialContainedITZ.add(itzParticle.getLabel());
		};
		
		
	  } else {
		  Particle itzParticle = evrITZParticles.get(i);
		  partialContainedITZ.add(itzParticle.getLabel());
		  partialContainedPart.add(particle.getLabel());
	  };
	}
	groupsITZ = groupCircles();
  }
  



//Method to find the root of a particle with path compression
  private static int find(int[] parent, int x) {
    if (parent[x] != x) {
      parent[x] = find(parent, parent[x]); // Path compression
    }
    return parent[x];
  }
//=============================================================================
  
  public ArrayList<ArrayList<Integer>> groupCircles() {
	  ArrayList<Particle> particles = evrITZParticles;
      int n = particles.size();
      int[] parent = new int[n];
      int[] rank = new int[n];

      // Inicializa os arrays parent e rank
      for (int i = 0; i < n; i++) {
          parent[i] = i;
          rank[i] = 0;
      }

      // Função find com compressão de caminho
      java.util.function.IntUnaryOperator find = (x) -> {
          while (parent[x] != x) {
              parent[x] = parent[parent[x]]; // Compressão de caminho
              x = parent[x];
          }
          return x;
      };

      // Função union com união por rank
      BiConsumer<Integer, Integer> union = (x, y) -> {
          int rootX = find.applyAsInt(x);
          int rootY = find.applyAsInt(y);

          if (rootX != rootY) {
              if (rank[rootX] > rank[rootY]) {
                  parent[rootY] = rootX;
              } else if (rank[rootX] < rank[rootY]) {
                  parent[rootX] = rootY;
              } else {
                  parent[rootY] = rootX;
                  rank[rootX]++;
              }
          }
      };

      // Verifica interseções entre os círculos e une os conjuntos
      for (int i = 0; i < n; i++) {
        IPoint3d center1  = particles.get(i).getPosition(); 
        double radius1  = particles.get(i).getCharacteristicDimension(); 
        for (int j = i + 1; j < n; j++) {
          IPoint3d center2  = particles.get(j).getPosition();  
          double radius2 = particles.get(j).getCharacteristicDimension(); 
          if (ComputationalGeometry.checkCircleOverlapCircle(center1, radius1, center2, radius2, 0.0)) {
            union.accept(i, j);
          }
        }
      }

      // Agrupa os círculos pelos seus representantes
      Map<Integer, ArrayList<Integer>> groups = new HashMap<>();
      for (int i = 0; i < n; i++) {
          int root = find.applyAsInt(i);
          groups.putIfAbsent(root, new ArrayList<>());
          groups.get(root).add(particles.get(i).getLabel());
      }

      return new ArrayList<>(groups.values());
  }
  
//============================================================================= 
  /**
   * Groups particles that intersect using the Union-Find algorithm.
   *
   * @param particulas the list of particles to group
   * @return a list of groups, where each group is a list of particle IDs that are interconnected
   */
  public ArrayList<ArrayList<Integer>> groupParticles() {
	  
	 ArrayList<Particle> particleList = evrITZParticles;
    int n = particleList.size();
    int[] parent = new int[n];
    int[] rank = new int[n];

    // Initialize Union-Find
    for (int i = 0; i < n; i++) {
      parent[i] = i;
      rank[i] = 0;
    }

    // Union operation with union by rank
    for (int i = 0; i < n; i++) {
      for (int j = i + 1; j < n; j++) {
        IPoint3d center1  = particleList.get(i).getPosition(); 
        double radius1  = particleList.get(i).getCharacteristicDimension();  
        IPoint3d center2  = particleList.get(j).getPosition();  
        double radius2 = particleList.get(j).getCharacteristicDimension();  
        if (ComputationalGeometry.checkCircleOverlapCircle(center1, radius1, center2, radius2, 0.0)) {
          int rootI = find(parent, i);
          int rootJ = find(parent, j);
          if (rootI != rootJ) {
            if (rank[rootI] > rank[rootJ]) {
                parent[rootJ] = rootI;
            } else if (rank[rootI] < rank[rootJ]) {
                parent[rootI] = rootJ;
            } else {
                parent[rootJ] = rootI;
                rank[rootI]++;
            }
          }
        }
      }
    }

    // Map groups
    Map<Integer, ArrayList<Integer>> groups = new HashMap<>();
    for (int i = 0; i < n; i++) {
      int root = find(parent, i);
      groups.computeIfAbsent(root, k -> new ArrayList<>()).add(particleList.get(i).getLabel());
    }
    return new ArrayList<>(groups.values()); 
  }
  
  public ArrayList<Particle> getParticles_evr() {
	return evrParticles;
}

public void setParticles_evr(ArrayList<Particle> particles_evr) {
	this.evrParticles = particles_evr;
}

public boolean isItz() {
	return itz;
}

public void setItz(boolean itz) {
	this.itz = itz;
}

  public void init() {
    
    pg = new ParticleGenerator();
    evrBoundaryEdges =this.getHead(size);
    
    pg.setMinSieveSize(minAggregateSizeCurve);
    pg.setMaxSieveSize(maxAggregateSizeCurve);
    pg.setDistributionType(distributionType);
    pg.setParticleType(particleType);
    pg.setFullerExp(fullerExp);
    pg.setDistributionFactor(distributionFactor);
    pg.setParticleFraction(particleFraction);
    pg.setHalfEdgeDataStructure(evrBoundaryEdges);
    
    pg.init();
    updateEVRAggregateLimits();
    updateSpacingBetweenAggregates();
    matrixMeshSize = this.characteristicSpacingBetweenAggregates;
    particleMeshSize = this.characteristicSpacingBetweenAggregates;    
  }
  
  public ArrayList<Edge> getBoundaryEdges(){
    return evrBoundaryEdges.getBoundaryEdges();
  }
  
  public int getNumberOfParticles() {
    return evrParticles.size();  
  }
  
  public ArrayList<Particle> getParticleList(){
    return evrParticles;
  };
  
  public ArrayList<Particle> getSampleParticleList(){
    return pgSample.getParticleList();
  };
  
  public LinkedList<Vertex> getVerticesList(){
    return evrBoundaryEdges.getVerticesList();
  }

  public String[] getAgregatesIdList() {
	  
	  ArrayList<Particle> particleList = this.getEvrParticles();
    
    String[] poinstId = Arrays.stream(IntStream.rangeClosed(1, particleList.size()).toArray())
        .mapToObj(String::valueOf)
        .toArray(String[]::new);
    
    return poinstId;
  };
  
  public String[] getItzIdList() {
    
    String[] poinstId = new String[pg.getParticleList().size()];
    int nParticles = pg.getParticleList().size();
    
    for (int i = 0; i< nParticles; i++) {
      poinstId[i] = Integer.toString(nParticles+1+i);
    }
    
    return poinstId;
  };
  
  private void updateSpacingBetweenAggregates() {
    
    this.spEVR = this.getDistributionOfSpacesBetweenParticles(this.evrParticles);
    this.spCurve = this.getDistributionOfSpacesBetweenParticles(pgSample.getParticleList());
    
    double[] values= new double[spEVR.values().size()];
    int i = 0;
    
    for (Iterator<Double> iterator = spEVR.values().iterator(); iterator.hasNext();) {
      values[i] = (double) iterator.next();
      i += 1;
    }
    
    maxSpacingBetweenAggregates = Arrays.stream(values).max().getAsDouble();
    minSpacingBetweenAggregates = Arrays.stream(values).min().getAsDouble();
    
    double mean = RVE.mean(values);
    double median = RVE.getMedian(values);
    
    characteristicSpacingBetweenAggregates = Math.min(mean, median);
  }
  
  public void updateEVRAggregateLimits() {  
    ArrayList<Particle> particleList =  pg.getParticleList();
    for (Particle particle : particleList) {
     
      if (particle.getCharacteristicDimension()*2 > this.maxAggregateSizeEVR) {
        this.maxAggregateSizeEVR = particle.getCharacteristicDimension()*2;
      }
      if (particle.getCharacteristicDimension()*2 < this.minAggregateSizeEVR) {
        this.minAggregateSizeEVR = particle.getCharacteristicDimension()*2;
      }
    }
  }
  
  public HashMap<String, Double> getDistributionOfSpacesBetweenParticles(ArrayList<Particle> particleList) {
    
    double r;
   
    ArrayList<Particle> particleListTotal = new ArrayList<Particle> ();
    HalfEdgeDataStructure heds = pg.getHalfEdgeDataStructure();
    HashMap<String, Double> spacing = new HashMap<String, Double>();
    LinkedList<Vertex> vert_b = heds.getVerticesList();
    
    int i = 0;
    double[] xLimites = new double[2];
    double[] yLimites = new double[2];
    
    
    for (Vertex vertex : vert_b) {
      
      if (i == 0) {
        
        xLimites[0] = vertex.getCoords().getX();
        xLimites[1] = vertex.getCoords().getX();
        
        yLimites[0] = vertex.getCoords().getY();
        yLimites[1] = vertex.getCoords().getY();
        
      }else {
        
        if (vertex.getCoords().getX() > xLimites[1]) {
          xLimites[1] = vertex.getCoords().getX(); 
        }
        if (vertex.getCoords().getX() < xLimites[0]) {
          xLimites[0] = vertex.getCoords().getX(); 
        }        
        if (vertex.getCoords().getY() > yLimites[1]) {
          yLimites[1] = vertex.getCoords().getY(); 
        }
        if (vertex.getCoords().getY() < yLimites[0]) {
          yLimites[0] = vertex.getCoords().getY(); 
        }            
      }
      i+=1;
    }
    
    
    double incrX = (xLimites[1] - xLimites[0])/10;
    double incrY = (yLimites[1] - yLimites[0])/10;
    

    // Cria uma lista de vertices com as coordendas das particulas
    LinkedList<Vertex> vertices= new LinkedList<Vertex>();
        
    for (Particle particle : particleList) {
      vertices.add(new Vertex(Integer.toString(particle.getLabel()), particle.getPosition()));
      CircularParticle p = new CircularParticle(particle.getPosition(), particle.getCharacteristicDimension());
      p.setLabel(particle.getLabel());
      particleListTotal.add(p);
    }
    
    // pontos na borda - linhas horizontais
    i = particleList.size() + 1;
    for (double y : yLimites) {
      for (int j = 0; j < 10; j++) { 
        double x = xLimites[0] + incrX*j;
        double[] p = {x, y};
        vertices.add(new Vertex(Integer.toString(i+10000), new IPoint3d(p)));
        CircularParticle part = new CircularParticle(new IPoint3d(p), 0);
        part.setLabel(i+10000);
        particleListTotal.add(part);
        i+=1;
      }
      double[] p = {xLimites[1], y};
      vertices.add(new Vertex(Integer.toString(i+10000), new IPoint3d(p)));
      CircularParticle part = new CircularParticle(new IPoint3d(p), 0);
      part.setLabel(i+10000);
      particleListTotal.add(part);
      i+=1;
    }
    
    // pontos na borda - linhas verticais
    for (double x : xLimites) {
      for (int j = 0; j < 10; j++) { 
        double y = yLimites[0] + incrY*j;
        double[] p = {x, y};
        vertices.add(new Vertex(Integer.toString(i+10000), new IPoint3d(p)));
        CircularParticle part = new CircularParticle(new IPoint3d(p), 0);
        part.setLabel(i+10000);
        particleListTotal.add(part);
        i+=1;
      }
      double[] p = {x, yLimites[1]};
      vertices.add(new Vertex(Integer.toString(i+10000), new IPoint3d(p)));
      CircularParticle part = new CircularParticle(new IPoint3d(p), 0);
      part.setLabel(i+10000);
      particleListTotal.add(part);
      i+=1;
    }
    
    Delaunay tri = new Delaunay(vertices);
    tri.compute();
    
    LinkedList<Edge> edgeList = tri.fillHalfEdge().getEdgesList(); 
    
    for (Edge edge : edgeList) {

      Particle pI = getParticle(edge.getVStart().getCoords(), particleListTotal);
      Particle pJ= getParticle(edge.getVEnd().getCoords(), particleListTotal);
      
      if (!(pI.getLabel()>10000 && pJ.getLabel()>10000)) {
      
        String id = pI.getLabel() +"-"+ pJ.getLabel();
              
        String id_inverse = pJ.getLabel() +"-"+ pI.getLabel();
        
        
        boolean isKeyPresent = spacing.containsKey(id_inverse);
        int j = 0;
            
        if (isKeyPresent) {
          j+=1;
          System.out.print(j);
        }
        
        if (!isKeyPresent) {
          r = getParticle(edge.getVStart().getCoords(), particleListTotal).getCharacteristicDimension();
          r+= getParticle(edge.getVEnd().getCoords(), particleListTotal).getCharacteristicDimension();
          double s =  round(edge.getLength() - r, 3);
          spacing.put(id, s);
        }
        
      }
    }
    return spacing;
    
  };
  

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


  private Particle getParticle(IPoint3d center, ArrayList<Particle> particleList) {
    
    for (Particle particle : particleList) {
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
   * Documentar: gera o contorno do elemento
   */
  private HalfEdgeDataStructure getHeadEVR(double specimenSize, double evrSize) {
    
    double delta = specimenSize-evrSize;
    Random rand = new Random(); 
    
    double r = rand.nextDouble();
    this.evr_xcg =  round(evrSize*0.5 + r*delta,3);
    
    r = rand.nextDouble();
    this.evr_yxg=  round(evrSize*0.5 + r*delta, 3);
    
    LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
   
    double[] multX = {-0.5, 0.0, 0.5, 0.5, 0.5, 0.0, -0.5, -0.5};
    double[] multY = {-0.5, -0.5, -0.5, 0.0, 0.5, 0.5, 0.5, 0.0};
    String id;
    
    for (int i = 0; i < multX.length; i++) {
      id = Integer.toString(i+1);
      verticesList.add(new Vertex(id, new IPoint3d(evr_xcg  + multX[i]*evrSize, evr_yxg + multY[i]*evrSize, 0.0)));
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
    return minAggregateSizeCurve;
  }

  /**
   * @param minAggregateSize the minAggregateSize to set
   */
  public void setMinAggregateSize(double minAggregateSize) {
    this.minAggregateSizeCurve = minAggregateSize;
  }

  /**
   * @return the maxAggregateSize
   */
  public double getMaxAggregateSize() {
    return maxAggregateSizeCurve;
  }

  /**
   * @param maxAggregateSize the maxAggregateSize to set
   */
  public void setMaxAggregateSize(double maxAggregateSize) {
    this.maxAggregateSizeCurve = maxAggregateSize;
  }

  public double getMinAggregateSizeEVR() {
    return minAggregateSizeEVR;
  }


  public void setMinAggregateSizeEVR(double minAggregateSizeEVR) {
    this.minAggregateSizeEVR = minAggregateSizeEVR;
  }


  public double getMaxAggregateSizeEVR() {
    return maxAggregateSizeEVR;
  }


  public void setMaxAggregateSizeEVR(double maxAggregateSizeEVR) {
    this.maxAggregateSizeEVR = maxAggregateSizeEVR;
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
  
  public static double mean(double[] m) {
    
    double sum = 0;
    
    for (int i = 0; i < m.length; i++) {
        sum += m[i];
    }
    return sum / m.length;
}
  
  public static double getMedian(double[] numArray) {
    Arrays.sort(numArray);
    double median;
    if (numArray.length % 2 == 0)
        median = ((double)numArray[numArray.length/2] + (double)numArray[numArray.length/2 - 1])/2;
    else
        median = (double) numArray[numArray.length/2];
    
    return median;
  }

  public static double standardDeviation(double[] sd){

    if (sd.length == 0) return 0; // don't divide by zero!

    double sum = 0;

    double mean = mean(sd);

    for (int i = 0; i<sd.length; i++){
        sum = sum + (sd[i] - mean) * (sd[i] - mean);
    }
    
    double squaredDiffMean = (sum) / (sd.length); 
    double standardDev = (Math.sqrt(squaredDiffMean)); 

    return standardDev; 
  }
  
	public ArrayList<Particle> getEvrParticles() {
		return evrParticles;
	}


	public void setEvrParticles(ArrayList<Particle> evrParticles) {
		this.evrParticles = evrParticles;
	}
  /**
   * @return the characteristicSpacingBetweenAggregates
   */
  public double getCharacteristicSpacingBetweenAggregates() {
    return characteristicSpacingBetweenAggregates;
  }


  /**
   * @param characteristicSpacingBetweenAggregates the characteristicSpacingBetweenAggregates to set
   */
  public void setCharacteristicSpacingBetweenAggregates(double characteristicSpacingBetweenAggregates) {
    this.characteristicSpacingBetweenAggregates = characteristicSpacingBetweenAggregates;
  }


  /**
   * @param maxSpacingBetweenAggregates the maxSpacingBetweenAggregates to set
   */
  public void setMaxSpacingBetweenAggregates(double maxSpacingBetweenAggregates) {
    this.maxSpacingBetweenAggregates = maxSpacingBetweenAggregates;
  }


  /**
   * @param minSpacingBetweenAggregates the minSpacingBetweenAggregates to set
   */
  public void setMinSpacingBetweenAggregates(double minSpacingBetweenAggregates) {
    this.minSpacingBetweenAggregates = minSpacingBetweenAggregates;
  }
  
  /**
   * @return the spEVR
   */
  public HashMap<String, Double> getSpEVR() {
    return spEVR;
  }


  public HashMap<String, Double> getSpCurve() {
    return spCurve;
  }


  public void setSpCurve(HashMap<String, Double> spCurve) {
    this.spCurve = spCurve;
  }


  /**
   * @return the evrSizeFactor
   */
  public double getEvrSizeFactor() {
    return evrSizeFactor;
  }


  /**
   * @param evrSizeFactor the evrSizeFactor to set
   */
  public void setEvrSizeFactor(int evrSizeFactor) {
    this.evrSizeFactor = evrSizeFactor;
  }


  /**
   * @return the pgSample
   */
  public ParticleGenerator getPgSample() {
    return pgSample;
  }


  /**
   * @param pgSample the pgSample to set
   */
  public void setPgSample(ParticleGenerator pgSample) {
    this.pgSample = pgSample;
  }


  /**
   * @return the evr_size
   */
  public double getEvr_size() {
    return evr_size;
  }


  /**
   * @param evr_size the evr_size to set
   */
  public void setEvr_size(double evr_size) {
    this.evr_size = evr_size;
  }


  /**
   * @return the evr_xcg
   */
  public double getEvr_xcg() {
    return evr_xcg;
  }


  /**
   * @param evr_xcg the evr_xcg to set
   */
  public void setEvr_xcg(double evr_xcg) {
    this.evr_xcg = evr_xcg;
  }


  /**
   * @return the evr_yxg
   */
  public double getEvr_yxg() {
    return evr_yxg;
  }


  /**
   * @param evr_yxg the evr_yxg to set
   */
  public void setEvr_yxg(double evr_yxg) {
    this.evr_yxg = evr_yxg;
  }
  
  /**
   * Function to round values of a double or float.
   * 
   * @param value The value to be rounded.
   * @param place The number of decimals.
   *
   * @return rounded value
   */
  private static double round(double value, int places) {
    
    if (places < 0) throw new IllegalArgumentException();
    BigDecimal bd = new BigDecimal(Double.toString(value));
    bd = bd.setScale(places, RoundingMode.HALF_UP);
    return bd.doubleValue();
  }

  /**
   * @return the totalContainedPart
   */
  public ArrayList<Integer> getTotalContainedPart() {
  	return totalContainedPart;
  }


  /**
   * @param totalContainedPart the totalContainedPart to set
   */
  public void setTotalContainedPart(ArrayList<Integer> totalContainedPart) {
  	this.totalContainedPart = totalContainedPart;
  }


  /**
   * @return the partialContainedITZ
   */
  public ArrayList<Integer> getPartialContainedITZ() {
  	return partialContainedITZ;
  }


  /**
   * @param partialContainedITZ the partialContainedITZ to set
   */
  public void setPartialContainedITZ(ArrayList<Integer> partialContainedITZ) {
  	this.partialContainedITZ = partialContainedITZ;
  }


  /**
   * @return the totalContainedITZ
   */
  public ArrayList<Integer> getTotalContainedITZ() {
  	return totalContainedITZ;
  }


  /**
   * @param totalContainedITZ the totalContainedITZ to set
   */
  public void setTotalContainedITZ(ArrayList<Integer> totalContainedITZ) {
  	this.totalContainedITZ = totalContainedITZ;
  }

  public double getItzMeshSize() {
    return itzMeshSize;
  }


  public void setItzMeshSize(double itzMeshSize) {
    this.itzMeshSize = itzMeshSize;
  }


  public double getItzThickness() {
    return itzThickness;
  }


  public void setItzThickness(double itzThickness) {
    this.itzThickness = itzThickness;
  }

  /**
 * @return the groupsITZ
 */
  public ArrayList<ArrayList<Integer>> getGroupsITZ() {
	return groupsITZ;
  }


  /**
   * @param groupsITZ the groupsITZ to set
   */
  public void setGroupsITZ(ArrayList<ArrayList<Integer>> groupsITZ) {
	this.groupsITZ = groupsITZ;
}
public boolean transitionZone() {
	return itz;
}


public void transitionZone(boolean itz) {
	this.itz = itz;
}


public String getItzDegeneration() {
	return itzDegeneration;
}


public void setItzDegeneration(String itzDegeneration) {
	this.itzDegeneration = itzDegeneration;
}

/**
* @return the evrITZParticles
*/
public ArrayList<Particle> getEvrITZParticles() {
	return evrITZParticles;
}


/**
* @param evrITZParticles the evrITZParticles to set
*/
public void setEvrITZParticles(ArrayList<Particle> evrITZParticles) {
	this.evrITZParticles = evrITZParticles;
}


/**
 * @return the transitionZoneFactor
 */
public double getTransitionZoneFactor() {
	return transitionZoneFactor;
}


/**
 * @param transitionZoneFactor the transitionZoneFactor to set
 */
public void setTransitionZoneFactor(double transitionZoneFactor) {
	this.transitionZoneFactor = transitionZoneFactor;
}
}

