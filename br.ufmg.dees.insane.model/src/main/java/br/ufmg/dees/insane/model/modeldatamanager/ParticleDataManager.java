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

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;

import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.mesostructuremodel.IrregularParticle;
import br.ufmg.dees.insane.model.mesostructuremodel.MesostructureModel;
import br.ufmg.dees.insane.model.mesostructuremodel.Particle;
import br.ufmg.dees.insane.model.mesostructuremodel.Sieves;
import br.ufmg.dees.insane.model.mesostructuremodel.SphericalParticle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class represents a data manager for random particle distributions. The
 * class uses a stochastic heuristic algorithm (take-and-place algorithm) to
 * create and position particles inside a domain, one-by-one.
 * 
 * @author Humberto Monteiro
 *
 */
public class ParticleDataManager extends ModelDataManager {

  /** A list of placed particles. */
  private ArrayList<Particle> particleList = new ArrayList<>();
  
  /** The half edge data structure of the model. Used to perform geometric checks. */
  private HalfEdgeDataStructure heds;
  
  // Some global variables for the summary
  private double area;
  private double leftArea;
     
  /** The default constructor. */
  public ParticleDataManager() {
    
  }
  
  /** A constructor for the particle data manager. */
  public ParticleDataManager(MesostructureModel model) {
    this.setModel(model);
  }

  @Override
  public void init() {
    // TODO Auto-generated method stub
    fillHalfEdgeDataStructure();
    takeAndPlace();
    //test();
    //getPlaceProcessSummary();

  }
  
  /**
   * This method generates and places random size and position particles inside 
   * the domain of the model.
   * It uses a heuristic-stochastic algorithm (take-and-place algorithm) to place 
   * the random particles one by one.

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
   * <p> Attention should be paid to the values of particleFraction and 
   * distributionFactor. Larger particleFraction(s) demand smaller distributionFactor(s).
   * In general, bad prescribed granulometric curves, i.e., open and gap gradations, 
   * cause problems in the placement process.
   * 
   */
  public void takeAndPlace() {
    
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);
    
    // Some initial parameters
    String distributionType = ((MesostructureModel) this.getModel()).getDistributionType();
    String particleType = ((MesostructureModel) this.getModel()).getParticleType();
    double minDistLimiter = ((MesostructureModel) this.getModel()).getDistributionFactor();
    double particleFraction = ((MesostructureModel) this.getModel()).getParticleFraction();
    ArrayList<Double> gradingInterval = getGradingInterval(distributionType);
    
    // TWO DIMENSIONAL PROBLEM
    if (this.getModel().getGlobalAnalysisModel() instanceof Plane) {
      
      // # BEGIN TAKE PROCESS #
      double remainingArea = 0;
      
      // Picking the domain
      ArrayList<Edge> boundaryEdges = this.heds.getBoundaryEdges();
      ArrayList<Vertex> boundaryVertices = new ArrayList<>(
          this.heds.getVerticesList(boundaryEdges));
      
      // Getting the domain bounding box
      double[] boundBox = ComputationalGeometry.getMaxBoundingBox(boundaryVertices);
      double minX = boundBox[0];
      double maxX = boundBox[1];
      double minY = boundBox[2];
      double maxY = boundBox[3];
      
      // Getting the domain area
      double domainArea = 0;
      for (int i = 0; i < this.heds.getFacesList().size(); i++) {
        Face face = this.heds.getFacesList().get(i);
        ArrayList<Vertex> faceVertices = this.heds.getVerticesFromFace(face);
        double faceArea = ComputationalGeometry.crossProduct(faceVertices.get(0),
            faceVertices.get(1),faceVertices.get(faceVertices.size() - 1));
        domainArea += faceArea;    
      }
     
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
            double maxSieveSieze = ((MesostructureModel) this.getModel()).getMaxSieveSize();
            double minSieveSieze = ((MesostructureModel) this.getModel()).getMinSieveSize();
            double fullerExp = ((MesostructureModel) this.getModel()).getFullerExp();
      
            double currentPassingPercentage = getPassingPercentage(currentSieveSize, 
                maxSieveSieze, minSieveSieze, fullerExp);
            double nextPassingPercentage = getPassingPercentage(nextSieveSize, 
                maxSieveSieze, minSieveSieze, fullerExp);
            double maxPassingPercentage = getPassingPercentage(maxSieveSieze, 
                maxSieveSieze, minSieveSieze, fullerExp);
            double minPassingPercentage = getPassingPercentage(minSieveSieze, 
                maxPassingPercentage, minSieveSieze, fullerExp);
            double segmentPercentage = (currentPassingPercentage - nextPassingPercentage)
                / (maxPassingPercentage - minPassingPercentage);
            segmentArea = segmentPercentage * particleFraction * domainArea;     
            break;
            
          case "Prescribed":
            ArrayList<Double> sieves = ((MesostructureModel) this.getModel()).getSieves();
            ArrayList<Double> passPerc = ((MesostructureModel) this.getModel())
                .getPassingPercentage();
      
            currentPassingPercentage = getPassingPercentage(currentSieveSize, sieves, passPerc);
            nextPassingPercentage = getPassingPercentage(nextSieveSize, sieves, passPerc);
            segmentPercentage = (currentPassingPercentage - nextPassingPercentage);
            segmentArea = segmentPercentage * particleFraction * domainArea; 
            break;
            
          default:
            break;
        }

        double currentArea = segmentArea + remainingArea;
        remainingArea = currentArea;
        double particleArea = 0;
       
        Particle inferiorBound = this.createParticle(particleType, nextSieveSize / 2);
        double inferiorBoundArea = inferiorBound.getArea();
        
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
            Particle particle = createParticle(((MesostructureModel) this.getModel())
                .getParticleType(), currentSize / 2);
            particle.setPosition(position);
            particleArea = particle.getArea();
            
            /* Checking if the generated particle is completely inside the domain;
             * verifies a minimum distance between particle and boundary.
             */            
            boolean isParticleInside = isParticleInside(particle, boundaryEdges, minDistLimiter);
            
            if (isParticleInside) {
              
              // First particle (just add it to the list and start again)
              if (this.particleList.size() == 0) {
                this.particleList.add(particle);
                remainingArea -= particleArea;
                
                String summary = "particles = [" + numberFormat.format(particle.getPosition().getX()) 
                + " " + numberFormat.format(particle.getPosition().getY()) + " "  
                + numberFormat.format(particle.getCharacteristicDimension()) + ",";
                System.out.println(summary);
                
                continue placeLoop;
              }
              
              // For the other particles, check the overlapping
              ListIterator<Particle> particleListIter = this.particleList.listIterator();
              overlapLoop: while (particleListIter.hasNext()) {
                
                // Checking if there are overlapping.
                Particle particleFromList = particleListIter.next();
                IPoint3d center1 = particleFromList.getPosition();
                double radius1 = particleFromList.getCharacteristicDimension();
                IPoint3d center2 = particle.getPosition();
                double radius2 = particle.getCharacteristicDimension();
                
                boolean overlap = ComputationalGeometry.checkCircleOverlapCircle(center1, 
                    radius1, center2, radius2, minDistLimiter);
                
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
              
              String summary = numberFormat.format(particle.getPosition().getX()) 
              + " " + numberFormat.format(particle.getPosition().getY()) + " "  
              + numberFormat.format(particle.getCharacteristicDimension()) + ",";  
              System.out.println(summary);       
           
            } else {
              continue placeLoop;
              
            } // end if isParticleInside
            
          } else {
            continue placeLoop;
            
          } // end if isPointInside
          
        } // end while remaningArea (placeLoop)
        
      } // end for gradingInterval
      
      /* Comparing the relation of the actual area of placed particles 
       * and the prescribed area (related to the volumeFraction)
       */
      double placeRatio = (particleFraction * domainArea - remainingArea) 
          / (particleFraction * domainArea);
      System.out.println("\nPlace ratio = " + placeRatio);
      
      leftArea = remainingArea;
      area = domainArea;
      
//    // Three dimensional problem
      // TODO 3D case
//    } else if (this.getModel().getGlobalAnalysisModel() instanceof Solid) {
//
//    } // end else if tridimensional prob

      
    } // end if 2D or 3D check

  }

  public boolean isParticleInside(Particle particle, ArrayList<Edge> boundaryEdges, 
      double minDistLimiter) {   
    boolean isParticleInside = false;
    
    if (particle instanceof SphericalParticle) {
      isParticleInside = ComputationalGeometry.checkCircleInsidePolygon(
          particle.getPosition(), particle.getCharacteristicDimension(), 
          boundaryEdges, minDistLimiter);
    }
    
    if (particle instanceof IrregularParticle) {
      
    }

    return isParticleInside;
  }
  
  /**
   * Fill the Half Edge Data Structure of the model. The HEDS will be used to perform geometric
   * operations.
   */
  public void fillHalfEdgeDataStructure() {
    this.heds = new HalfEdgeDataStructure();
    
    //Fill vertices list
    int numNodes = this.getModel().getNodesList().size();
    for (int i = 0; i < numNodes; i++) {
      String id = this.getModel().getNodesList().get(i).getLabel();
      double[] coordsVector = this.getModel().getNodesList().get(i).getCoords();
      IPoint3d coordsIpoint = new IPoint3d(coordsVector); 
      Vertex vertex = new Vertex(id, coordsIpoint);
      this.heds.getVerticesList().add(i, vertex);
    }
    
    // Fill edge, loop and face lists 
    int numElem = this.getModel().getElementsList().size();
    for (int i = 0; i < numElem; i++) {
      LinkedList<Vertex> vertices = new LinkedList<Vertex>();
      ArrayList<ElementNode> incidence = this.getModel().getElementsList().get(i).getIncidence();
      for (int j = 0; j < incidence.size(); j++) {
        Vertex vertex = this.heds.getVerticesList()
            .get(Integer.parseInt(incidence.get(j).getLabel()) - 1);
        vertices.add(vertex);        
      }
      heds.fillHalfEdgeDataStructureFromFace(vertices, Integer.toString(i + 1));
    }  
    System.out.println(heds.getSummary());
  }
  
  /**
   * Returns a list containing the grading interval based on the distribution type
   * (Continuous or Prescribed). 
   * 
   * @param distributionType The type of granulometric curve.
   * @return The list containing all the sieves within a given serie.
   */
  public ArrayList<Double> getGradingInterval(String distributionType) {
    ArrayList<Double> gradingInterval = new ArrayList<Double>();
    
    switch (distributionType) {
      case "Continuous":
        ArrayList<Double> sievesList = Sieves.getCompleteSieveSerie();
        Double maxSieveSize = ((MesostructureModel) this.getModel()).getMaxSieveSize();
        Double minSieveSize = ((MesostructureModel) this.getModel()).getMinSieveSize();
        int maxSieveIndex = sievesList.indexOf(maxSieveSize);
        int minSieveIndex = sievesList.indexOf(minSieveSize);
        gradingInterval = new ArrayList<Double>(sievesList.subList(maxSieveIndex, 
            minSieveIndex + 1));
        break;
        
      case "Prescribed":
        gradingInterval = ((MesostructureModel) this.getModel()).getSieves();
        break;
        
      default:
        break;
    }

    return gradingInterval;
  }

  /**
   * Returns the passing percentage of particles through a sieve size. The
   * computation is based on a Fuller's type granulometric curve ('Continuous').
   * 
   * @param currentSieveSize The size of the current sieve.
   * @param maxSieveSize The maximum sieve size of the particle distribution.
   * @param minSieveSize The minimum sieve size of the particle distribution.
   * @param exponent The exponent of the granulometric formula. (0.45 < n < 0.70 see
   *          Wriggers e Moftah (2006)).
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
   * Returns the passing percentage of particles through a sieve size. 'Prescribed'
   * granulometric curve. 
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
   * @param type The particle type (geometry).
   * @param characteristicDimension The characteristic dimension of the particle.
   * @param position The position of the particle center.
   * @param material The material of the particle.
   * @param constModel The constitutive model of the particle.
   * @return A particle.
   */
  public Particle createParticle(String type, IPoint3d position, double characteristicDimension, 
      Material material, ConstitutiveModel constModel) {
    Particle particle = null;
    
    if (type.equals(SphericalParticle.class.getSimpleName())) {
      particle = new SphericalParticle(position, 
          characteristicDimension, material, constModel);      
    }
    
    if (type.equals(IrregularParticle.class.getSimpleName())) {
      particle = new IrregularParticle(position, 
          characteristicDimension, material, constModel);      
    }
    return particle;
  }
  
  /**
   * Prints a summary of the particle placement process. 
   */
  public void getPlaceProcessSummary() {
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);
    
    String summary = "\n *** List of Placed Particles ***\n";

    summary += "\n Number of particles: " + this.particleList.size() + "\n";
    
    // Centers and radii
    for (int i = 0; i < this.particleList.size(); i++) {
      Particle p = this.particleList.get(i);
      summary += "\n " + (i + 1) + " " + numberFormat.format(p.getPosition().getX()) 
          + " " + numberFormat.format(p.getPosition().getY()) + " "  
          + numberFormat.format(p.getCharacteristicDimension());  
    }
    
    double particleFraction = ((MesostructureModel) this.getModel()).getParticleFraction();
    double placeRatio = (particleFraction * area - leftArea) 
        / (particleFraction * area);
    
    // Place ratio
    summary += "\n " + placeRatio;
    
    System.out.println(summary);
       
  }
  
  public void setMaterials() {
    
  }
  
  
  public ArrayList<Particle> getParticleList() {
    return particleList;
  }
  
  //!!!! TESTE !!!!  
  /**
   * Test method.
   */
  public void test() {
    // Initial parameters
    String particleType = ((MesostructureModel) this.getModel()).getParticleType();
    ArrayList<Particle> partList = new ArrayList<>();
    double minDistLimiter = ((MesostructureModel) this.getModel()).getDistributionFactor();
    
    // Picking the domain
    ArrayList<Edge> boundaryEdges = this.heds.getBoundaryEdges();
            
    // Getting the domain area
    double domainArea = 0;
    for (int i = 0; i < this.heds.getFacesList().size(); i++) {
      Face face = this.heds.getFacesList().get(i);
      ArrayList<Vertex> faceVertices = this.heds.getVerticesFromFace(face);
      double faceArea = ComputationalGeometry.crossProduct(faceVertices.get(0),
          faceVertices.get(1),faceVertices.get(faceVertices.size() - 1));
      domainArea += faceArea;    
    }
    
    // Prescribing particles
    IPoint3d pos1 = new IPoint3d(10.0,5.0,0.0);
    Particle p1 = this.createParticle(particleType, 2.0);
    p1.setPosition(pos1);
    partList.add(p1);
    
    IPoint3d pos2 = new IPoint3d(11.0,5.0,0.0);
    Particle p2 = this.createParticle(particleType, 2.0);
    p2.setPosition(pos2);
    partList.add(p2);
    
    IPoint3d pos3 = new IPoint3d(1.0,1.0,0.0);
    Particle p3 = this.createParticle(particleType, 2.0);
    p3.setPosition(pos3);
    partList.add(p3);
    
    IPoint3d pos4 = new IPoint3d(10.0,30.0,0.0);
    Particle p4 = this.createParticle(particleType, 2.0);
    p4.setPosition(pos4);
    partList.add(p4);
    
    IPoint3d pos5 = new IPoint3d(5.0,7.0,0.0);
    Particle p5 = this.createParticle(particleType, 2.0);
    p5.setPosition(pos5);
    partList.add(p5);
    
    IPoint3d pos6 = new IPoint3d(6.0,7.0,0.0);
    Particle p6 = this.createParticle(particleType, 2.0);
    p6.setPosition(pos6);
    partList.add(p6);
    
    IPoint3d pos7 = new IPoint3d(10.8,7.0,0.0);
    Particle p7 = this.createParticle(particleType, 2.0);
    p7.setPosition(pos7);
    partList.add(p7);
    
    IPoint3d pos8 = new IPoint3d(7.5,7.0,0.0);
    Particle p8 = this.createParticle(particleType, 2.0);
    p8.setPosition(pos8);
    partList.add(p8);
    
    for (int i = 0; i < partList.size(); i++) {      
      Particle particle = partList.get(i);
      boolean isParticleInside = isParticleInside(particle, boundaryEdges, minDistLimiter);
      System.out.println("Is Particle Inside The Domain?");
      System.out.println("Particle " + (i + 1) + ": " + isParticleInside);
    }
    
    // Check overlap
    // 1 - 2
    IPoint3d center1 = p1.getPosition();
    double radius1 = p1.getCharacteristicDimension();
    IPoint3d center2 = p2.getPosition();
    double radius2 = p2.getCharacteristicDimension();
    boolean overlap = ComputationalGeometry.checkCircleOverlapCircle(center1, 
        radius1, center2, radius2, minDistLimiter);
    System.out.println("Do 1 & 2 overlap? " + overlap);
    
    // 1 - 3 
    center1 = p1.getPosition();
    radius1 = p1.getCharacteristicDimension();
    center2 = p3.getPosition();
    radius2 = p3.getCharacteristicDimension();
    overlap = ComputationalGeometry.checkCircleOverlapCircle(center1, 
        radius1, center2, radius2, minDistLimiter);
    System.out.println("Do 1 & 3 overlap? " + overlap);
    
    // 6 - 7 
    center1 = p6.getPosition();
    radius1 = p6.getCharacteristicDimension();
    center2 = p7.getPosition();
    radius2 = p7.getCharacteristicDimension();
    overlap = ComputationalGeometry.checkCircleOverlapCircle(center1, 
        radius1, center2, radius2, minDistLimiter);
    System.out.println("Do 6 & 7 overlap? " + overlap);
    
    // 6 - 8 
    center1 = p6.getPosition();
    radius1 = p6.getCharacteristicDimension();
    center2 = p8.getPosition();
    radius2 = p8.getCharacteristicDimension();
    overlap = ComputationalGeometry.checkCircleOverlapCircle(center1, 
        radius1, center2, radius2, minDistLimiter);
    System.out.println("Do 6 & 8 overlap? " + overlap);
    
  }
  // !!!! TESTE !!!!

}