/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.mesostructuremodel.MesostructureModel;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.IrregularParticle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Particle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Sieves;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.SphericalParticle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Random;

/**
 * This class represents a data manager for random particle distributions. 
 * It pre-processes the input data and provides the Model with the particle 
 * distribution information needed. The class uses a stochastic heuristic 
 * algorithm (take-and-place algorithm) to create and position particles 
 * inside a domain, one-by-one.
 * 
 * <p>References: 
 * 
 * <p>Wang, Z., Kwan, A. and Chan, H., 1999. ‘Mesoscopic study of concrete i: 
 * generation of random aggregate structure and finite element mesh’. 
 * Computers & Structures, vol. 70(5), pp. 533-544.
 * 
 * <p>Wriggers, P. and Moftah, S., 2006. ‘Mesoscale models for concrete: 
 * Homogenization and damage behavior’. Finite Elements in Analysis and Design,
 * vol. 42(7), pp. 623-636.
 * 
 * @author Humberto Monteiro
 *
 */
public class ParticleDataManager extends ModelDataManager {

  // # BEGIN INPUT DATA ATTRIBUTES #
  /** Distribution type ('Continuous' or 'Prescribed'). */
  private String distributionType;
   
  // Continuous curve parameters
  /** Superior sieve bound. */
  private double maxSieveSize;
  
  /** Inferior sieve bound. */
  private double minSieveSize;
    
  /** The exponent of the Fuller's granulometric curve. */
  private double fullerExp;
 
  // Prescribed curve parameters
  /** Particles sizes (ex: sieves from a granulometric test). */
  private ArrayList<Double> prescribedSizes;
  
  /** Passing percentage through each size (sieve). */
  private ArrayList<Double> prescribedPercentage;
  
  // Common parameters
  /** Particle's fraction (area or volume fraction of particles).
   * For coarse aggregates in concrete: ~0.4-0.5 (see Wang et al. (1999)). 
   */
  private double particleFraction;
  
  /** Factor which determines the minimum width of matrix around the particles. */
  private double distributionFactor;
  
  /** The type of particles used. Ex: SphericalParticle. */
  private String particleType;
  
  /** List of materials of the particles. */
  private ArrayList<String> materialLabels;
  
  /** List of materials of the particles. */
  private ArrayList<String> degenerationLabels;
  
  /** List of sides and angular and radial deviation parameters for irregular particles. */
  private ArrayList<Double> irregularityParameters;
  // # END INPUT DATA ATTRIBUTES #
  
  // # BEGIN SPECIFIC DATA MANAGER ATTRIBUTES #
  /** A list of placed particles. */
  private ArrayList<Particle> particleList = new ArrayList<>();
  
  /** The half edge data structure of the model. Used to perform geometric checks. */
  private HalfEdgeDataStructure heds;
  
  // Some global variables for the summary
  private double area;
  private double leftArea;
  private long startTime;
  private long endTime;
  
  // # END SPECIFIC DATA MANAGER ATTRIBUTES #
    
  // # BEGIN CONSTRUCTORS #
  /** The default constructor. */
  public ParticleDataManager() {
    
  }
  
  /** A constructor for the particle data manager. */
  public ParticleDataManager(MesostructureModel model) {
    this.setModel(model);
  }
  // # END CONSTRUCTORS #
  
  // # BEGIN CLASS METHODS #
  @Override
  public void init() {
    startTime = System.currentTimeMillis();
    takeAndPlace();
    //test();
    endTime = System.currentTimeMillis();
    getPlaceProcessSummary();

  }
  
  /**
   * This method generates and places random size and position particles inside 
   * the domain of the model.
   * It uses a heuristic-stochastic algorithm (take-and-place algorithm) to place 
   * the random particles one by one.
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
   * <p>Condition (1) is verified by a 'point-in-polygon'-like algorithm. Conditions
   * (2) and (3) are checked by enlarging the size of the current particle by a factor
   * (1 + distributionFactor) which represents a distance limiter. Smaller factor values 
   * lead to more packed distributions.
   * 
   * <p>Attention should be paid to the values of particleFraction and 
   * distributionFactor. Larger particleFraction(s) demand smaller distributionFactor(s).
   * In general, bad prescribed grading curves, i.e., open and gap gradations, 
   * cause problems in the placement process.
   * 
   * <p>(see Wang, Z., Kwan, A. and Chan, H. (1999); Wriggers, P. and Moftah, S. (2006))
   * 
   */
  public void takeAndPlace() {
    // TODO remover prints!!
//    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
//    numberFormat.setMaximumFractionDigits(3);
//    numberFormat.setMinimumFractionDigits(3);
    
    // Some initial parameters
    ArrayList<Double> gradingInterval = getGradingInterval();
    
    // TWO DIMENSIONAL PROBLEM
    if (this.getModel().getGlobalAnalysisModel() instanceof Plane) {
      
      // # BEGIN TAKE PROCESS #
      double remainingArea = 0;
      
      // Picking the domain
      ArrayList<Edge> boundaryEdges = this.heds.getBoundaryEdges();
      ArrayList<Vertex> boundaryVertices = new ArrayList<>(
          this.heds.getVerticesList(boundaryEdges));
      
      // Getting the domain bounding box
      double[] boundBox = ComputationalGeometry.getAxisAlignedBoundingBox(boundaryVertices);
      double minX = boundBox[0];
      double maxX = boundBox[1];
      double minY = boundBox[2];
      double maxY = boundBox[3];
      
      // Getting the domain area
      ArrayList<IPoint3d> boundaryPoints = new ArrayList<IPoint3d>(); 
      for (Vertex boundVert : boundaryVertices) {
        IPoint3d boundPoint = boundVert.getCoords();
        boundaryPoints.add(boundPoint);
      }
      double domainArea = ComputationalGeometry.getPolygonArea(boundaryPoints);
      
      for (int i = 0; i < gradingInterval.size(); i++) {
        
        // Checking if all the sieves were used
        if ((i + 1) == gradingInterval.size()) {
          break;
        }
        
        // Picking the grading segment
        double currentSieveSize = gradingInterval.get(i);
        double nextSieveSize = gradingInterval.get(i + 1);
        
        // Computing the area of particles to be generated in the grading segment
        double segmentArea = 0.0;
        switch (distributionType) {
          case "Continuous":
      
            double currentPassingPercentage = getPassingPercentage(currentSieveSize, 
                this.maxSieveSize, this.minSieveSize, this.fullerExp);
            double nextPassingPercentage = getPassingPercentage(nextSieveSize, 
                this.maxSieveSize, this.minSieveSize, this.fullerExp);
            double maxPassingPercentage = getPassingPercentage(this.maxSieveSize, 
                this.maxSieveSize, this.minSieveSize, this.fullerExp);
            double minPassingPercentage = getPassingPercentage(this.minSieveSize, 
                maxPassingPercentage, this.minSieveSize, this.fullerExp);
            double segmentPercentage = (currentPassingPercentage - nextPassingPercentage)
                / (maxPassingPercentage - minPassingPercentage);
            segmentArea = segmentPercentage * this.particleFraction * domainArea;     
            break;
            
          case "Prescribed":
     
            currentPassingPercentage = getPassingPercentage(currentSieveSize, this.prescribedSizes, 
                this.prescribedPercentage);
            nextPassingPercentage = getPassingPercentage(nextSieveSize, this.prescribedSizes, 
                this.prescribedPercentage);
            segmentPercentage = (currentPassingPercentage - nextPassingPercentage);
            segmentArea = segmentPercentage * this.particleFraction * domainArea; 
            break;
            
          default:
            break;
        }

        // Adding the remaining area from the previous segment to the current segment
        double currentArea = segmentArea + remainingArea;
        remainingArea = currentArea;
        double particleArea = 0;
       
        /* For simplicity, the inferior bound area is equivalent to the area of 
         * a SphericalParticle, regardless the particleType. 
         */
        Particle inferiorBound = this.createParticle("SphericalParticle", nextSieveSize / 2);
        double inferiorBoundArea = inferiorBound.getArea();
        
//        double ratioTolerance = 0.90;
//        if ((particleFraction * domainArea - remainingArea) / (particleFraction * domainArea) 
//            >= ratioTolerance * this.particleFraction * domainArea ) {
//          break;
//        }
        
        /* While the remaining area is greater than the smaller particle in the grading segment,
         * create new particles
         */
        placeLoop: while (remainingArea >= inferiorBoundArea) {
                    
          // # BEGIN PLACE PROCESS #
          
          // Generating a random position inside the domain bounding box
          double randX = Math.random();
          double randY = Math.random();
          
          // Random coordinates for the position of the particle
          double coordX = minX + randX * (maxX - minX);
          double coordY = minY + randY * (maxY - minY);
          IPoint3d position = new IPoint3d(coordX, coordY, 0);
          
          // Checking if the generated coordinates are inside the original domain
          boolean isPointInside = ComputationalGeometry.isPointInPolygonByRayCast(
              boundaryEdges, position);
          
          if (isPointInside) {
            
            // Generating a random size particle
            double randSize = Math.random();
            double currentSize = nextSieveSize + randSize * (currentSieveSize - nextSieveSize);
            Particle particle = createParticle(position, currentSize / 2);
            particleArea = particle.getArea();
            
            /* Checking if the generated particle is completely inside the domain;
             * verifies a minimum distance between particle and boundary.
             */            
            boolean isParticleInside = isParticleInside(particle, boundaryEdges,
                this.distributionFactor);
            
            if (isParticleInside) {
              
              // First particle (just add it to the list and start again)
              if (this.particleList.size() == 0) {
                this.particleList.add(particle);
                remainingArea -= particleArea;
                
//                String summary = "particles = [" + numberFormat.format(particle.getPosition().getX()) 
//                + " " + numberFormat.format(particle.getPosition().getY()) + " "  
//                + numberFormat.format(particle.getCharacteristicDimension()) + ",";
//                System.out.println(summary);
                
                continue placeLoop;
              }
              
              // For the other particles, check the overlapping
              ListIterator<Particle> particleListIter = this.particleList.listIterator();
              overlapLoop: while (particleListIter.hasNext()) {
                
                // Checking if there is overlapping
                Particle particleFromList = particleListIter.next();
                boolean overlap = checkOverlap(particle, particleFromList);
                
                /* If the current particle overlap any already placed particle in the list,
                 * break this inner loop
                 */
                if (overlap) {
                  continue placeLoop;
                  // TODO Verify: resize the particles 
                  
                } // end if overlap check
                
              } // end while particlListIterator (overlapLoop)
              
              /* Add the particle to the list and subtract the particle 
               * area from the remaining area
               */
              remainingArea -= particleArea;
              this.particleList.add(particle);
              
//              String summary = numberFormat.format(particle.getPosition().getX()) 
//              + " " + numberFormat.format(particle.getPosition().getY()) + " "  
//              + numberFormat.format(particle.getCharacteristicDimension()) + ",";  
//              System.out.println(summary);       
           
            } else {
              continue placeLoop;
              
            } // end if isParticleInside
            
          } else {
            continue placeLoop;
            
          } // end if isPointInside
          
        } // end while placeLoop
        
      } // end for gradingInterval
      
      // For the summary
      leftArea = remainingArea;
      area = domainArea;
      
      
      
      // Three dimensional problem
      // TODO 3D case
      // } else if (this.getModel().getGlobalAnalysisModel() instanceof Solid) {
      //
      // } // end else if 3D problem
     
    } // end if 2D or 3D check

  }

  /**
   * This method checks whether a particle overlaps another already placed
   * particle.
   * 
   * @param particle The current generated particle.
   * @param particleFromList Another particle.
   * @return <code>true</code> if there are any overlapping or 
   *         <code>false</code> otherwise.
   */
  public boolean checkOverlap(Particle particle, Particle particleFromList) {
    boolean overlap = false;
    
    if (particle instanceof SphericalParticle) {
      // Getting a particle from the list
      IPoint3d center1 = particleFromList.getPosition();
      double radius1 = particleFromList.getCharacteristicDimension();

      // The current particle 
      IPoint3d center2 = particle.getPosition();
      double radius2 = particle.getCharacteristicDimension();
      
      overlap = ComputationalGeometry.checkCircleOverlapCircle(center1, 
          radius1, center2, radius2, this.distributionFactor);
    }
    
    if (particle instanceof IrregularParticle) {
      // Extracting the shape and the charact. dim. of a particle from the list
      ArrayList<IPoint3d> poly1 = ((IPolygon) particleFromList.getShape()).getPointsList();
      double charactDim1 = particleFromList.getCharacteristicDimension();
      
      // Extracting the shape and the charact. dim. of the current particle
      ArrayList<IPoint3d> poly2 = ((IPolygon) particle.getShape()).getPointsList();
      double charactDim2 = particle.getCharacteristicDimension();
      
      /* Picking the smaller characteristic dimension to set the tolerance
       * distance in the next method
       */
      double minCharactDim = Math.min(charactDim1, charactDim2);
      
      // Triggering the computational geometry method to perform the check
      overlap = ComputationalGeometry.checkPolygonOverlapPolygon(poly1, poly2, 
          this.distributionFactor, minCharactDim);      
    }
   
    return overlap;
  }

  /**
   * Verifies whether a particle is inside a domain or not.
   * 
   * @param particle The particle in case.
   * @param boundaryEdges The boundary of the domain.
   * @param minDistLimiter A minimum distance limiter.
   * @return <code>true</code> if it is inside;
   *         <code>false</code> otherwise.
   */
  public boolean isParticleInside(Particle particle, ArrayList<Edge> boundaryEdges, 
      double minDistLimiter) {   
    boolean isParticleInside = false;
    
    if (particle instanceof SphericalParticle) {
      // Triggering the computational geometry method to perform the check
      isParticleInside = ComputationalGeometry.checkCircleInsidePolygon(
          particle.getPosition(), particle.getCharacteristicDimension(), 
          boundaryEdges, minDistLimiter);
    }
    
    if (particle instanceof IrregularParticle) {
      // Extracting the shape of the particle
      ArrayList<IPoint3d> points = ((IPolygon) particle.getShape()).getPointsList();
            
      // Triggering the computational geometry method to perform the check 
      isParticleInside = ComputationalGeometry.checkPolygonInsidePolygon(points, 
          boundaryEdges, minDistLimiter, particle.getCharacteristicDimension());
    }

    return isParticleInside;
  }
    
  /**
   * Returns a list containing the grading interval based on the distribution type
   * ('Continuous' or 'Prescribed'). 
   * 
   * @return The list containing all the sieves within a given series.
   */
  public ArrayList<Double> getGradingInterval() {
    ArrayList<Double> gradingInterval = new ArrayList<Double>();
    
    switch (this.distributionType) {
      case "Continuous":
        ArrayList<Double> sievesList = Sieves.getCompleteSieveSerie();
        int maxSieveIndex = sievesList.indexOf(this.maxSieveSize);
        int minSieveIndex = sievesList.indexOf(this.minSieveSize);
        gradingInterval = new ArrayList<Double>(sievesList.subList(maxSieveIndex, 
            minSieveIndex + 1));
        break;
        
      case "Prescribed":
        gradingInterval = this.prescribedSizes;
        break;
        
      default:
        break;
    }

    return gradingInterval;
  }

  // TODO alterar getPassingPercentage: passar distributionType e currentSieveSize
  // e dentro do método fazer o devido tratamento
  // !!acho que vou deixar assim mesmo!!
  /**
   * Returns the passing percentage of particles through a sieve size.
   * 'Continuous' granulometric curve. 
   * 
   * @param currentSieveSize The size of the current sieve.
   * @param maxSieveSize The maximum sieve size of the particle distribution.
   * @param minSieveSize The minimum sieve size of the particle distribution.
   * @param exponent The exponent of the granulometric formula. (0.45 < n < 0.70 see
   *          Wriggers and Moftah (2006)).
   * @return The passing percentage of particles.
   */
  public double getPassingPercentage(double currentSieveSize, double maxSieveSize, 
      double minSieveSize, double exponent) {
    double percentage;
    percentage = Math.pow((currentSieveSize - minSieveSize)
        / (maxSieveSize - minSieveSize), exponent);
    return percentage;
  }
  
  /**
   * Returns the passing percentage of particles through a sieve size. 
   * 'Prescribed' granulometric curve. 
   * 
   * @param currentSieveSize The size of the current sieve.
   * @param sieves List of prescribed sieves.
   * @param passPerc List of prescribed passing percentages.
   * @return The passing percentage of particles.
   */
  public double getPassingPercentage(double currentSieveSize, ArrayList<Double> sieves, 
      ArrayList<Double> passPerc) { 
    int currentSieveIndex = sieves.indexOf(currentSieveSize);
    double percentage = passPerc.get(currentSieveIndex);    
    return percentage;
  }
  
  /**
   * Creates a particle with some prescribed properties.
   * 
   * @param type The particle type (geometry).
   * @param characteristicDimension The characteristic dimension of the particle.
   * @return A particle.
   */
  public Particle createParticle(String type, double characteristicDimension) {
    Particle particle = null;
    
    if (type.equals(SphericalParticle.class.getSimpleName())) {
      particle = new SphericalParticle(characteristicDimension);      
    }
    
    if (type.equals(IrregularParticle.class.getSimpleName())) {
      particle = new IrregularParticle(characteristicDimension);            
    }
    
    return particle;
  }
  
  /**
   * Creates a particle with some prescribed properties.
   * 
   * @param position The particle position.
   * @param characteristicDimension The characteristic dimension of the particle.
   * @return A particle.
   */
  public Particle createParticle(IPoint3d position, double characteristicDimension) {
    Particle particle = null;
    
    if (this.particleType.equals(SphericalParticle.class.getSimpleName())) {
      particle = new SphericalParticle(position, characteristicDimension);      
    }
    
    if (this.particleType.equals(IrregularParticle.class.getSimpleName())) {
      // TODO colocar referencia
      // Some variables
      int numVerts = this.irregularityParameters.get(0).intValue();
      double angularDelta = this.irregularityParameters.get(1).doubleValue();
      double radialDelta = this.irregularityParameters.get(2).doubleValue();
      double[] angleSteps = new double[numVerts];
      double lowerAng = (2 * Math.PI / numVerts) - angularDelta;
      double upperAng = (2 * Math.PI / numVerts) + angularDelta;
      Random random = new Random();
           
      // Generating n angle steps
      double sum = 0.0;
      for (int i = 0; i < numVerts; i++) {
        double angIncrement = lowerAng + (upperAng - lowerAng) * random.nextDouble();
        angleSteps[i] = angIncrement;
        sum += angIncrement;
      }

      // Normalizing the steps so that point 0 and point n+1 are the 'same'
      double normFactor = sum / (2 * Math.PI);
      for (int i = 0; i < numVerts; i++) {
        angleSteps[i] = angleSteps[i] / normFactor;       
      }

      // Generating the polygon vertices
      ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
      double angle = 2 * Math.PI * random.nextDouble();
      for (int i = 0; i < numVerts; i++) {
        double radius = characteristicDimension + random.nextGaussian() * radialDelta;
        double coordX = position.getX() + radius * Math.cos(angle);
        double coordY = position.getY() + radius * Math.sin(angle);
        IPoint3d point = new IPoint3d(coordX, coordY, 0);
        points.add(point);
        angle += angleSteps[i];        
      }
      
      /* Creating a IrregularParticle; its 'characteristicDimension' is taken as the
       * average radius of a circumscribed circle centered in 'position'
       */
      particle = new IrregularParticle(position, points, characteristicDimension);      
    }
    
    return particle;
  }
   
  /**
   * Prints a summary of the particle placement process. 
   * The print format was constructed to plot the particles in OCTAVE/MATLAB for
   * test. 
   */
  public void getPlaceProcessSummary() {
    
    // Number format (0.000)
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);
    
    String summary = "\n% ****** LIST OF PLACED PARTICLES ******\n";

    summary += "\n% Number of particles: " + this.particleList.size() + "\n";
    
    // Place ratio
    double particleFraction = this.particleFraction;
    double placeRatio = (particleFraction * area - leftArea) 
        / (particleFraction * area);
    
    summary += "\n% Place ratio: " + placeRatio + "\n";
    
    // Take and place duration
    long time = endTime - startTime;
    summary += "\n% Take-and-place duration: " + numberFormat.format(time) + "ms \n";
    
    // Preparing the string
    switch (this.particleType) {
    
      case "SphericalParticle":
        summary += "\n% Particle type: 'SphericalParticle' \n";
        summary += "\n% ---- PARTICLE PROPERTIES <X,Y,R> ---- \n";
        summary += "\np=[";
        for (int i = 0; i < this.particleList.size(); i++) {
          Particle p = this.particleList.get(i);
          summary += "\n " + numberFormat.format(p.getPosition().getX()) 
              + " " + numberFormat.format(p.getPosition().getY()) + " "  
              + numberFormat.format(p.getCharacteristicDimension());  
        } 
        summary += "];";
        break;
        
      case "IrregularParticle":
        /* The first point of a particle is placed in the end of the particle list to
         * plot the particles in OCTAVE/MATLAB more easily.
         */
        summary += "\n% Particle type: 'IrregularParticle' \n";
        summary += "\n% -- PARTICLE VERTICES COORDINATES <X,Y> -- \n";
        summary += "\np=[";
        String first = "";
        String name = "";
        for (int i = 0; i < this.particleList.size(); i++) {
          Particle p = this.particleList.get(i);
          ArrayList<IPoint3d> shape = ((IPolygon) p.getShape()).getPointsList();
          String point = "";
          for (int j = 0; j < shape.size(); j++) {
            IPoint3d pt = shape.get(j);
            name = "\np" + (i + 1) + "=[";
            if (j == 0) {
              first = numberFormat.format(pt.getX()) + " " + numberFormat.format(pt.getY());
            }
            point += numberFormat.format(pt.getX()) + " " 
                + numberFormat.format(pt.getY()) + "\n"; 
          }
          summary += name + point + first + "]\n";   
        }
        summary += "];";
        summary += "\n% MINIMUM BOUNDING BOX OF EACH PARTICLE";
        summary += "\nmmb=[";
        for (int i = 0; i < this.particleList.size(); i++) {
          Particle p = this.particleList.get(i);
          ArrayList<IPoint3d> shape = ((IPolygon) p.getShape()).getPointsList();
          ArrayList<IPoint3d> hull = ComputationalGeometry.quickHull(shape);
          ArrayList<IPoint3d> mmb = ComputationalGeometry.getMinimumBoundingBox(hull);
          String point = ""; 
          for (int j = 0; j < mmb.size(); j++) {
            IPoint3d pt = mmb.get(j);
            name = "\nmmb" + (i + 1) + "=[";
            if (j == 0) {
              first = numberFormat.format(pt.getX()) + " " + numberFormat.format(pt.getY());
            }
            point += numberFormat.format(pt.getX()) + " " 
                + numberFormat.format(pt.getY()) + "\n"; 
          }
          summary += name + point + first + "]\n";   
        }
        summary += "];";
        break;
  
      default:
        break;
    }
    
    System.out.println(summary);
       
  }
  
  // # BEGIN GETTERS AND SETTERS #
  /**
   * Returns the placed particles.
   * 
   * @return A list containing the placed particles.
   */
  public ArrayList<Particle> getParticleList() {
    return particleList;
  }
  
  /**
   * Sets a list of particles.
   * 
   * @param particleList A list containing particles.
   */
  public void setParticleList(ArrayList<Particle> particleList) {
    this.particleList = particleList;
  }
  
  /**
   * Returns the inputed maximum sieve size. 'Continuous' grading
   * curve parameter.
   * 
   * @return The largest input sieve size.
   */
  public double getMaxSieveSize() {
    return maxSieveSize;
  }

  /**
   * Sets the maximum sieve size. 'Continuous' grading
   * curve parameter.
   * 
   * @param maxSieveSize The largest input sieve size.
   */
  public void setMaxSieveSize(double maxSieveSize) {
    this.maxSieveSize = maxSieveSize;
  }

  /**
   * Returns the inputed minimum sieve size. 'Continuous' grading
   * curve parameter.
   * 
   * @return The smaller input sieve size.
   */
  public double getMinSieveSize() {
    return minSieveSize;
  }

  /**
   * Sets the minimum sieve size. 'Continuous' grading
   * curve parameter.
   * 
   * @param minSieveSize The smaller input sieve size.
   */
  public void setMinSieveSize(double minSieveSize) {
    this.minSieveSize = minSieveSize;
  }

  /**
   * Returns the inputed particle fraction.
   * 
   * @return The particle fraction.
   */
  public double getParticleFraction() {
    return particleFraction;
  }

  /**
   * Sets the particle fraction. 
   * 
   * @param particleFraction A particle fraction.
   */
  public void setParticleFraction(double particleFraction) {
    this.particleFraction = particleFraction;
  }

  /**
   * Returns the inputed distribution factor (rules the distance
   * between particles)
   *  
   * @return The distribution factor.
   */
  public double getDistributionFactor() {
    return distributionFactor;
  }

  /**
   * Sets the distribution factor.
   * 
   * @param matrixWidthFactor The distribution factor
   */
  public void setDistributionFactor(double distributionFactor) {
    this.distributionFactor = distributionFactor;
  }

  /**
   * Returns the Fuller's grading curve exponent. 'Continuous'
   * grading curve parameter.
   * 
   * @return The grading curve exponent.
   */
  public double getFullerExp() {
    return fullerExp;
  }

  /**
   * Sets the Fuller's grading curve exponent. 'Continuous'
   * grading curve parameter.
   * 
   * @param fullerExp A exponent for the grading curve (0.45<n<0.70)
   *    see Wriggers and Moftah (2006).
   */
  public void setFullerExp(double fullerExp) {
    this.fullerExp = fullerExp;
  }

  /**
   * Returns the type of particle of the random distribution.
   * 
   * @return The particle type.
   */
  public String getParticleType() {
    return particleType;
  }

  /**
   * Sets the particle type of particle of the random distribution.
   * 
   * @param particleType A type of particle.
   */
  public void setParticleType(String particleType) {
    this.particleType = particleType;
  }

  /**
   * Returns the list of materials used in the random distribution.
   * 
   * @return A list of material names.
   */
  public ArrayList<String> getMaterialLabels() {
    return materialLabels;
  }

  /**
   * Sets the list of materials to be used in the random distribution.
   * The first material label in the list refers to the matrix, the
   * other ones to relate the particles.
   * 
   * @param materials A list of material names.
   */
  public void setMaterialLabels(ArrayList<String> materials) {
    this.materialLabels = materials;
  }
  
  /**
   * Returns the list of degenerations used in the random distribution.
   * 
   * @return The list of defenerations.
   */
  public ArrayList<String> getDegenerationLabels() {
    return degenerationLabels;
  }

  /**
   * Sets the list of degenerations to be used in the random distribution.
   * The first degeneration label in the list refers to the matrix, the
   * other ones relate to the particles. 
   * 
   * @param degenerations A list of degenerations names.
   */
  public void setDegenerationLabels(ArrayList<String> degenerations) {
    this.degenerationLabels = degenerations;
  }

  /**
   * Returns the list of prescribed passing percentages through prescribed
   * sizes. 'Prescribed' grading curve parameter.
   *  
   * @return The list list of prescribed percentages.
   */
  public ArrayList<Double> getPrescribedPercentage() {
    return prescribedPercentage;
  }

  /**
   * Sets the list of prescribed passing percentages through prescribed
   * sizes. 'Prescribed' grading curve parameter.
   * 
   * @param passingPercentage A list of prescribed passing percentages.
   */
  public void setPrescribedPercentage(ArrayList<Double> passingPercentage) {
    this.prescribedPercentage = passingPercentage;
  }

  /**
   * Returns the list of prescribed sizes. 'Prescribed' grading curve parameter.
   * 
   * @return The list of prescribed sizes.
   */
  public ArrayList<Double> getSizes() {
    return prescribedSizes;
  }

  /**
   * Sets the list of prescribed sizes. 'Prescribed' grading curve parameter.
   * 
   * @param sieves A list of prescribed sizes.
   */
  public void setSizes(ArrayList<Double> sieves) {
    this.prescribedSizes = sieves;
  }

  /**
   * Returns the distribution type. 'Continuous' or 'Prescribed'.
   * 
   * @return The distribution type.
   */
  public String getDistributionType() {
    return distributionType;
  }

  /**
   * Sets the distribution type. 'Continuous' or 'Prescribed'.
   * 
   * @param distributionType A distribution type.
   */
  public void setDistributionType(String distributionType) {
    this.distributionType = distributionType;
  }

  /**
   * Returns the irregular particle parameters. 
   * [Number of Sides; Angular Deviation; Radial Deviation];
   *  
   * @return The irregular particle parameters.
   */
  public ArrayList<Double> getIrregularityParameters() {
    return irregularityParameters;
  }

  /**
   * Sets the irregular particle parameters. 
   * [Number of Sides; Angular Deviation; Radial Deviation];
   *  
   * @param irregularityParameters Irregular particle parameters.
   */
  public void setIrregularityParameters(ArrayList<Double> irregularityParameters) {
    this.irregularityParameters = irregularityParameters;
  }
  
  /**
   * Returns the internal data manager attribute which represents 
   * the Half Edge Data Structure of the model.
   * 
   * @return The Half Edge Data Structure of the model.
   */
  public HalfEdgeDataStructure getHalfEdgeDataStructure() {
    return heds;
  }

  /**
   * Sets the internal data manager Half Edge Data Structure which
   * represents the Model.
   * 
   * @param heds A Half Edge Data Structure of the model.
   */
  public void setHalfEdgeDataStructure(HalfEdgeDataStructure heds) {
    this.heds = heds;
  }
  // # END GETTERS AND SETTERS #

  
  //!!!! TESTE !!!!  
  /**
   * Test method.
   */
  public static void main(String[] args) {
    
    // Fill HEDS
    /* 
     * 4------------3
     * |            | 10cm
     * |            |
     * 1------------2
     *      20cm
     */
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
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
    //Half edges
    HalfEdge he11 = new HalfEdge(v1, e1);
    HalfEdge he12 = new HalfEdge(v2, e1);
    HalfEdge he21 = new HalfEdge(v2, e2);
    HalfEdge he22 = new HalfEdge(v3, e2);
    HalfEdge he31 = new HalfEdge(v3, e3);
    HalfEdge he32 = new HalfEdge(v4, e3);
    HalfEdge he41 = new HalfEdge(v4, e4);
    HalfEdge he42 = new HalfEdge(v1, e4);
    //Loops
    Loop l1 = new Loop("l1");
    //Face
    Face f1 = new Face("f1", l1);
    heds.getFacesList().add(f1);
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
    ArrayList<Edge> boundary = heds.getBoundaryEdges();
    ArrayList<Vertex> boundaryVert = new ArrayList<>(heds.getVerticesList(boundary));
    double[] boundBox = ComputationalGeometry.getAxisAlignedBoundingBox(boundaryVert);
    
    //Create particle
    // Set particle parameters
    ParticleDataManager pdm = new ParticleDataManager();
    pdm.setParticleType("IrregularParticle");
    ArrayList<Double> irr = new ArrayList<Double>();
    irr.add(0,4.0);
    irr.add(1,0.0);
    irr.add(2,0.0);
    pdm.setIrregularityParameters(irr);
    pdm.setParticleFraction(0.4);
    pdm.setDistributionFactor(0.3);
    pdm.setDistributionType("Continuous");
    pdm.setFullerExp(0.5);
    pdm.setMaxSieveSize(2.5);
    pdm.setMinSieveSize(1.9);
    
    double rand1 = Math.random();
    double x1 = boundBox[0] + (boundBox[1] - boundBox[0]) * rand1;
    double y1 = boundBox[2] + (boundBox[3] - boundBox[2]) * rand1;
    double rand2 = Math.random();
    double x2 = boundBox[0] + (boundBox[1] - boundBox[0]) * rand2;
    double y2 = boundBox[2] + (boundBox[3] - boundBox[2]) * rand2;
    double rand3 = Math.random();
    double x3 = boundBox[0] + (boundBox[1] - boundBox[0]) * rand3;
    double y3 = boundBox[2] + (boundBox[3] - boundBox[2]) * rand3;
    double rand4 = Math.random();
    double up = 2.5;
    double low = 1.9;
    double size = low + (up - low) * rand4;
    Particle p1 = pdm.createParticle(new IPoint3d(10.0, 8.0, 0.0), 2);
    Particle p2 = pdm.createParticle(new IPoint3d(10.0, 4.0, 0.0), 2);
    Particle p3 = pdm.createParticle(new IPoint3d(4.0, 6.0, 0.0), 1);
    
    //Summary
    System.out.println("Particles");
    String print = "";
    String first = "";
    print += "p1 = [";
    for (int i = 0; i < IPolygon.class.cast(p1.getShape()).getPointsList().size(); i++) {
      IPoint3d p = IPolygon.class.cast(p1.getShape()).getPointsList().get(i);
      if (i == 0) {
        first = p.getX() + " " + p.getY();
      }
      print += p.getX() + " " + p.getY() + ",\n";
    }
    print += first + "]\n" + "\np2 = [";
    for (int i = 0; i < IPolygon.class.cast(p2.getShape()).getPointsList().size(); i++) {
      IPoint3d p = IPolygon.class.cast(p2.getShape()).getPointsList().get(i);
      if (i == 0) {
        first = p.getX() + " " + p.getY();
      }
      print += p.getX() + " " + p.getY() + ",\n";
    }
    print += first + "]\n" + "\np3 = [";
    for (int i = 0; i < IPolygon.class.cast(p3.getShape()).getPointsList().size(); i++) {
      IPoint3d p = IPolygon.class.cast(p3.getShape()).getPointsList().get(i);
      if (i == 0) {
        first = p.getX() + " " + p.getY();
      }
      print += p.getX() + " " + p.getY() + ",\n";
    }
    print += first + "]\n";
    print += "\nA1 = " + p1.getArea() + " A2 = " + p2.getArea() + " A3 = " + p3.getArea();
    System.out.println(print);
    
    ArrayList plist = new ArrayList();
    plist.add(p1);
    plist.add(p2);
    plist.add(p3);
    
    System.out.println("\nIsInsideDomain");
    for (int i = 0; i < plist.size(); i++) {
      boolean isIn = pdm.isParticleInside((Particle)plist.get(i), boundary, pdm.getDistributionFactor());
      System.out.println(isIn);
    }

    boolean ovlp1 = pdm.checkOverlap(p1, p2);
    boolean ovlp2 = pdm.checkOverlap(p1, p3);
    boolean ovlp3 = pdm.checkOverlap(p2, p3);
    
    System.out.println("\nOverlapping");
    System.out.println(ovlp1);
    System.out.println(ovlp2);
    System.out.println(ovlp3);
    
  }
  // !!!! TESTE !!!!

}