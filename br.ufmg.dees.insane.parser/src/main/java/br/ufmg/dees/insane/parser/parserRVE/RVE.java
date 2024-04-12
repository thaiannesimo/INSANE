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
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.stream.IntStream;
import java.util.Random;

public class RVE {
  
  private String aggregateDegeneration;
  private String matrixDegeneration;
    
  private double size;
  private double minAggregateSizeCurve;
  private double minAggregateSizeEVR;
  private double maxAggregateSizeCurve;
  private double maxAggregateSizeEVR;
  private double maxSpacingBetweenAggregates;
  private double minSpacingBetweenAggregates;
  private double characteristicSpacingBetweenAggregates;
  private double matrixMeshSize;
  private double particleMeshSize;
  private double itzParticleMeshSize;
  private double itzThickness;
  private double evrSizeFactor;
  private HashMap<String, Double> spEVR;
  private HashMap<String, Double> spCurve;
  
 

  private double fullerExp;
  private double particleFraction;

  private double distributionFactor;
  private String particleType;

  private String distributionType;
  
  private ParticleGenerator pg;
  private HalfEdgeDataStructure heds;
  
  private ParticleGenerator pgSample;
  private HalfEdgeDataStructure hedsSample;
  private double evr_size;
  private double evr_xcg;
  private double evr_yxg;
  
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
    this.minAggregateSizeCurve = minAggregateSize;
    this.maxAggregateSizeCurve = maxAggregateSize;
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
    updateSpacingBetweenAggregates();
    matrixMeshSize = this.characteristicSpacingBetweenAggregates/3;
    particleMeshSize = this.characteristicSpacingBetweenAggregates/3;
    double t = (1 + distributionFactor) * minAggregateSize*0.5;
    setItzParticleMeshSize(t/6);
    setItzThickness(t/2);
    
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

  public RVE(double size, double evrSizeFactor, ArrayList<Double> sieves, ArrayList<Double> passingPercentage, 
      double particleFraction, double distributionFactor, String particleType) {
    
    super();
    this.size = size;
    this.evrSizeFactor = evrSizeFactor;
    this.minAggregateSizeCurve = sieves.get(0);
    this.maxAggregateSizeCurve = sieves.get(sieves.size()-1);
    this.particleFraction = particleFraction;
    this.distributionFactor = distributionFactor;
    this.particleType = ParticleGenerator.CIRCULAR;
    this.distributionType = ParticleGenerator.PRESCRIBED;;
    this.aggregateDegeneration = "Aggregate";
    this.matrixDegeneration = "Matrix";
    
    // creating sample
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
    
    ArrayList<Particle> particleList = pgSample.getParticleList();
    this.minAggregateSizeCurve = round(particleList.get(particleList.size()-1).getCharacteristicDimension()*2, 3);
    this.maxAggregateSizeCurve = round(particleList.get(0).getCharacteristicDimension()*2, 3);

    this.evr_size =  round(pgSample.getParticleList().get(0).getCharacteristicDimension()*evrSizeFactor*2, 4);

    
    // Generating EVR
    this.pg = new ParticleGenerator();
    this.heds = this.getHeadEVR(size, this.evr_size);
    
    
    
    pg.setDistributionType(distributionType);
    pg.setParticleType(particleType);
    
    pg.setSizes(sieves);
    pg.setPrescribedPercentage(passingPercentage);
    
    pg.setDistributionFactor(distributionFactor);
    pg.setParticleFraction(particleFraction);
    pg.setHalfEdgeDataStructure(heds);
    
    initEVR();
    
    updateSpacingBetweenAggregates();
    
    double t = ((distributionFactor) *((this.minAggregateSizeCurve+this.maxAggregateSizeCurve)*0.5)*0.5)*0.95*0.5;
    matrixMeshSize = this.characteristicSpacingBetweenAggregates/3;
    particleMeshSize = t;
    setItzParticleMeshSize(t/8);
    setItzThickness(t);
    
  }
 
  private void initEVR() {
    
    ArrayList<Particle> particleList = pgSample.getParticleList();
    ArrayList<Edge> boundaryEdges = this.pg.getHalfEdgeDataStructure().getBoundaryEdges();
    HashMap<Double, Particle> particles_evr = new HashMap<Double, Particle>();
    ArrayList<Double> sizes_order = new ArrayList<Double>();
    
    for (Particle particle : particleList) {
      
      boolean isParticleInside = ComputationalGeometry.isPointInPolygonByRayCast(boundaryEdges, particle.getPosition());
      
      if (isParticleInside) {
        particles_evr.put(particle.getCharacteristicDimension(), particle);
        sizes_order.add(particle.getCharacteristicDimension());
      }
    }
    Collections.sort(sizes_order, Collections.reverseOrder());   
    takeAndPlace(particles_evr, sizes_order);
  }
  
  
  
  /**
   * This method generates and places random size and position particles inside
   * the domain of the model. It uses a heuristic-stochastic algorithm
   * (take-and-place algorithm) to place the random particles one by one.
   * 
   * <p>Three conditions are necessary:
   * 
   * <p>(1) The random particle position must lie inside the domain;
   * 
   * <p>(2) The distances particle-to-particle and particle-to-boundary must
   * respect a minimum width;
   * 
   * <p>(3) The particles cannot overlap.
   * 
   * <p>Condition (1) is verified by a 'point-in-polygon'-like algorithm.
   * Conditions (2) and (3) are checked by enlarging the size of the current
   * particle by a factor (1 + distributionFactor) which represents a distance
   * limiter. Smaller factor values lead to more packed distributions.
   * 
   * <p>Attention should be paid to the values of particleFraction and
   * distributionFactor. Larger particleFraction(s) demand smaller
   * distributionFactor(s). In general, bad prescribed grading curves, i.e.,
   * open and gap gradations, cause problems in the placement process.
   * 
   * <p>(see Wang, Z., Kwan, A. and Chan, H. (1999); Wriggers, P. and Moftah, S.
   * (2006))
   * 
   */
  public void takeAndPlace(HashMap<Double, Particle> particles, ArrayList<Double>sizes_order) {
    
    // 
    int pos = 0;
    int unpos = 0;
    // EVR particle list
    ArrayList<Particle> evrParticleList = this.pg.getParticleList();

    // Picking the domain
    ArrayList<Edge> boundaryEdges = this.heds.getBoundaryEdges();
    ArrayList<Vertex> boundaryVertices = new ArrayList<>(this.heds.getVerticesList(boundaryEdges));

    // Getting the domain bounding box
    double[] boundBox = ComputationalGeometry.getAxisAlignedBoundingBox(boundaryVertices);
    double minX = boundBox[0];
    double maxX = boundBox[1];
    double minY = boundBox[2];
    double maxY = boundBox[3];

    // Getting the domain area
    ArrayList<IPoint3d> boundaryPoints = new ArrayList<IPoint3d>();
    for (Vertex boundVert : boundaryVertices) {
      // Changing Vertex to IPoint3d
      IPoint3d boundPoint = boundVert.getCoords();
      boundaryPoints.add(boundPoint);
    }
    double domainArea = ComputationalGeometry.getPolygonArea(boundaryPoints);
    double aggregateArea = 0;
    System.out.println("===============================================");
    System.out.println("Number of particles in EVR: " + sizes_order.size());
    
    for (double size : sizes_order) {

      Particle particle =  particles.get(size);
      boolean positioned = false; 
      int cont = 0;
      placeLoop: while(!positioned) {
        cont += 1;
        // Generating a random position inside the domain bounding box
        double randX = Math.random();
        double randY = Math.random();
  
        // Random coordinates for the position of the particle
        double coordX = minX + randX * (maxX - minX);
        double coordY = minY + randY * (maxY - minY);
        IPoint3d position = new IPoint3d(coordX, coordY, 0);
  
        // Checking if the generated coordinates are inside the original
        // domain
        boolean isPointInside = ComputationalGeometry.isPointInPolygonByRayCast(boundaryEdges, position);
  
        if (isPointInside) {
  
          // put the part in the position
          particle.setPosition(position);
          //particleArea = particle.getArea();
              
          /*
           * Checking if the generated particle is completely inside the
           * domain; verifies a minimum distance between particle and
           * boundary.
           */
          boolean isParticleInside = isParticleInside(particle, boundaryEdges, this.distributionFactor);

          if (isParticleInside) {

            // First particle (just add it to the list and start again)
            if (evrParticleList.size() == 0) {
              this.pg.getParticleList().add(particle);
              System.out.println("Positioned particle : " + particle.getLabel());
              pos += 1;
              aggregateArea += particle.getArea();
              positioned = true;
              continue placeLoop;
            }
  
            // For the other particles, check the overlapping
            ListIterator<Particle> particleListIter = evrParticleList.listIterator();
            while (particleListIter.hasNext()) {
  
              // Checking if there is overlapping
              Particle particleFromList = particleListIter.next();
              boolean overlap = pg.checkOverlap(particle, particleFromList);
  
              /*
               * If the current particle overlap any already placed particle
               * in the list, break this inner loop
               */
              if (overlap) {
                if (cont > 100) {
                  System.out.println("unpositioned particle : " + particle.getLabel());
                  unpos += 1;
                  positioned = true;
                } 
                continue placeLoop;
                // TODO Verify: resize the particles
              } // end if overlap check
            } // end while particlListIterator (overlapLoop)
  
            /*
             * Add the particle to the list and subtract the particle area
             * from the remaining area
             */
            evrParticleList.add(particle);
            aggregateArea += particle.getArea();
            System.out.println("Positioned particle : " + particle.getLabel());
            pos += 1;
            positioned = true;
          } else {
            if (cont > 100) {
              System.out.println("Unpositioned particle : " + particle.getLabel());
              unpos += 1;
              positioned = true;
            } 
            continue placeLoop;
          } // end if isParticleInside

        } else {
          if (cont > 100) {
            System.out.println("Unpositioned particle : " + particle.getLabel());
            unpos += 1;
            positioned = true;
          } 
          continue placeLoop;
        } // end if isPointInside
      } // end while placeLoop
    }
    this.particleFraction =  round(aggregateArea/domainArea, 3);
    System.out.println("===============================================");
    System.out.println("Particle Fraction : " + this.particleFraction);
    System.out.println("Total Positioned Particles: " + pos);
    System.out.println("Total Non-Positioned Particles: " + unpos);
  };
  
  /**
   * Verifies whether a particle is inside a domain or not.
   * 
   * @param particle The particle in case.
   * @param boundaryEdges The boundary of the domain.
   * @param minDistLimiter A minimum distance limiter.
   * @return <code>true</code> if it is inside; <code>false</code> otherwise.
   */
  public boolean isParticleInside(Particle particle, ArrayList<Edge> boundaryEdges, double minDistLimiter) {
    boolean isParticleInside = false;
  
    if (particle instanceof CircularParticle) {
      // Triggering the computational geometry method to perform the check
      isParticleInside = ComputationalGeometry.checkCircleInsidePolygon(particle.getPosition(),
          particle.getCharacteristicDimension(), boundaryEdges, minDistLimiter);
    }
  
    if (particle instanceof PolygonalParticle) {
      // Extracting the shape of the particle
      ArrayList<IPoint3d> points = ((IPolygon) particle.getShape()).getPointsList();
  
      // Triggering the computational geometry method to perform the check
      isParticleInside = ComputationalGeometry.checkPolygonInsidePolygon(points, boundaryEdges, minDistLimiter,
          particle.getCharacteristicDimension());
    }
  
    return isParticleInside;
  }
  
  
  public void init() {
    
    pg = new ParticleGenerator();
    heds =this.getHead(size);
    
    pg.setMinSieveSize(minAggregateSizeCurve);
    pg.setMaxSieveSize(maxAggregateSizeCurve);
    pg.setDistributionType(distributionType);
    pg.setParticleType(particleType);
    pg.setFullerExp(fullerExp);
    pg.setDistributionFactor(distributionFactor);
    pg.setParticleFraction(particleFraction);
    pg.setHalfEdgeDataStructure(heds);
    
    pg.init();
    updateEVRAggregateLimits();
    updateSpacingBetweenAggregates();
    matrixMeshSize = this.characteristicSpacingBetweenAggregates;
    particleMeshSize = this.characteristicSpacingBetweenAggregates;    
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
  
  public ArrayList<Particle> getSampleParticleList(){
    return pgSample.getParticleList();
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
  
  public String[] getItzIdList() {
    
    String[] poinstId = new String[pg.getParticleList().size()];
    int nParticles = pg.getParticleList().size();
    
    for (int i = 0; i< nParticles; i++) {
      poinstId[i] = Integer.toString(nParticles+1+i);
    }
    
    return poinstId;
  };
  
  private void updateSpacingBetweenAggregates() {
    
    this.spEVR = this.getDistributionOfSpacesBetweenParticles(pg);
    this.spCurve = this.getDistributionOfSpacesBetweenParticles(pgSample);
    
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
  
  public HashMap<String, Double> getDistributionOfSpacesBetweenParticles(ParticleGenerator pg ) {
    
    double r;
   
    ArrayList<Particle> particleList = pg.getParticleList();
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


  public double getItzParticleMeshSize() {
    return itzParticleMeshSize;
  }


  public void setItzParticleMeshSize(double itzParticleMeshSize) {
    this.itzParticleMeshSize = itzParticleMeshSize;
  }


  public double getItzThickness() {
    return itzThickness;
  }


  public void setItzThickness(double itzThickness) {
    this.itzThickness = itzThickness;
  }
}

