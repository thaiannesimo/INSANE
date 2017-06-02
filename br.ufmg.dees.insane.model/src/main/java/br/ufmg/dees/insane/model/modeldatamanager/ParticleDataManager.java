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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.mesostructuremodel.MesostructureModel;
import br.ufmg.dees.insane.model.mesostructuremodel.Particle;
import br.ufmg.dees.insane.model.mesostructuremodel.Sieves;
import br.ufmg.dees.insane.model.mesostructuremodel.SphericalParticle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;

/**
 * This class represents a data manager for random particle distributions. The
 * class uses a stochastic heuristic algorithm (take-and-place algorithm) to
 * create and position particles inside a domain, one-by-one.
 * 
 * @author Humberto Monteiro
 *
 */
public class MesostructureModelDataManager extends ModelDataManager {

  /** A list of placed particles. */
  private ArrayList<Particle> particleList = new ArrayList<>();
  
  /** The half edge data structure of the model. Used to perform geometric checks. */
  private HalfEdgeDataStructure heds;
     
  /** The default constructor. */
  public MesostructureModelDataManager() {
    
  }
  
  /** A constructor for the particle data manager. */
  public MesostructureModelDataManager(MesostructureModel model) {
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
   * Three conditions are necessary: 
   * 
   * </p>(1) The random particle position must lie inside the domain;
   * 
   * </p>(2) The distances particle-to-particle and particle-to-boundary must 
   * respect a minimum width;
   * 
   * </p>(3) The particles cannot overlap.
   * 
   * </p> Condition (1) is verified by a 'point-in-polygon'-like algorithm. Conditions
   * (2) and (3) are checked by enlarging the size of the current particle by a factor
   * (1 + matrixWidthFactor) which represents a distance limiter. Smaller factor values 
   * lead to more packed distributions.  
   * 
   * @return A list of placed particles.
   */
  public ArrayList<Particle> takeAndPlace() {
    
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);
    
    // Some initial parameters
    ArrayList<Double> gradingInterval = getGradingInterval();
    double maxSieveSieze = ((MesostructureModel) this.getModel()).getMaxSieveSize();
    double minSieveSieze = ((MesostructureModel) this.getModel()).getMinSieveSize();
    double fullerExp = ((MesostructureModel) this.getModel()).getFullerExp();
    String particleType = ((MesostructureModel) this.getModel()).getParticleType();
    double minDistLimiter = ((MesostructureModel) this.getModel()).getMatrixWidthFactor();
    double volumeFraction = ((MesostructureModel) this.getModel()).getVolumeFraction();
    
    // TWO DIMENSIONAL PROBLEM
    if (this.getModel().getGlobalAnalysisModel() instanceof Plane) {
      
      // # BEGIN TAKE PROCESS #
      double remainingArea = 0;
      
      // Picking the domain
      ArrayList<Edge> boundaryEdges = this.heds.getBoundaryEdges();
      ArrayList<Vertex> boundaryVertices = new ArrayList<>(
          this.heds.getVerticesList(boundaryEdges));
      
      // Getting the domain bounding box
      double[] boundBox = ComputationalGeometry.getBoundingBoxCoordinates(boundaryVertices);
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
        double segmentArea = segmentPercentage * volumeFraction * domainArea;
        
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
          // Generating a random position inside the domain's bounding box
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
            boolean isParticleInside = ComputationalGeometry.checkCircleInsidePolygon(
                particle.getPosition(), particle.getCharacteristicDimension(), 
                boundaryEdges, minDistLimiter);
            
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
                 * break this inner loop (after trying to resize the particle)
                 */
                // int resizeAttempts = 0;
                if (overlap) {
                  continue placeLoop;
                  // TODO Verify resize the particles 
                  
                } // end if overlap check
                
              } // end while particlListIterator (overlapLoop)
              
              /* Add the particle to the list and subtract the particle's 
               * area from the remaining area
               */
              remainingArea -= particleArea;
              this.particleList.add(particle);
              
              String summary = numberFormat.format(particle.getPosition().getX()) 
              + " " + numberFormat.format(particle.getPosition().getY()) + " "  
              + numberFormat.format(particle.getCharacteristicDimension()) + ",";  
              System.out.println(summary);
              
              //System.out.println(remainingArea);
              
              //getPlaceProcessSummary();              
              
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
      double placeRatio = (volumeFraction * domainArea - remainingArea) 
          / (volumeFraction * domainArea);
      System.out.println("\nPlace ratio = " + placeRatio);
      
      
      // Three dimensional problem
//    } else if (this.getModel().getGlobalAnalysisModel() instanceof Solid) {
//      // # BEGIN TAKE PROCESS #
//      double remainingVolume = 0;
//      double domainVolume = 100;
//      for (int i = 0; i < gradingInterval.size(); i++) {
//        // Picking the grading segment
//        double currentSieveSize = gradingInterval.get(i);
//        double nextSieveSize = gradingInterval.get(i + 1);
//        // Computing the volume of particles to be generated in the grading segment
//        double passingPercentage = getPassingPercentage(currentSieveSize,
//            ((MesostructureModel) this.getModel()).getMaxSieveSize(),
//            ((MesostructureModel) this.getModel()).getMinSieveSize(),
//            ((MesostructureModel) this.getModel()).getFullerExp());
//        double passingVolume = passingPercentage * ((MesostructureModel) this.getModel()).getVolumeFraction()
//            * domainVolume;
//        double currentVolume = passingVolume + remainingVolume;
//        remainingVolume = currentVolume;
//        double particleVolume = 0;
//        // While the remaining volume is greater than a single particle in the grading segment, create new particles
//        while (remainingVolume >= particleVolume) {
//          // Generating a random size particle
//          double eta = Math.random();
//          double currentDimension = nextSieveSize + eta * (currentSieveSize - nextSieveSize);
//          Particle particle = createParticle(((MesostructureModel) this.getModel()).getParticleType(), currentDimension);
//          // Computing the particle's volume and subtracting it from the remaining volume
//          particleVolume = particle.getVolume();
//          // # BEGIN PLACE PROCESS #
//          // TODO Colocar a particula
//          
//          remainingVolume = remainingVolume - particleVolume;
//          particleList.add(particle);
//        }
//      } // end else if tridimensional prob

      
    } // end if 2D or 3D check
    
    return null;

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
   * Returns a list containing the grading interval based on the inputed sieves sizes.
   * 
   * @return The list containing the sieves.
   */
  public ArrayList<Double> getGradingInterval() {
    ArrayList<Double> sievesList = Sieves.getCompleteSieveSerie();
    Double maxSieveSize = ((MesostructureModel) this.getModel()).getMaxSieveSize();
    Double minSieveSize = ((MesostructureModel) this.getModel()).getMinSieveSize();
    int maxSieveIndex = sievesList.indexOf(maxSieveSize);
    int minSieveIndex = sievesList.indexOf(minSieveSize);
    ArrayList<Double> gradingInterval = new ArrayList<Double>(sievesList.subList(maxSieveIndex, 
        minSieveIndex + 1));
    return gradingInterval;
  }

  /**
   * Returns the passing percentage of particles through a sieve size. The
   * computation is based on a Fuller's type granulometric curve.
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
   * Creates a particle with some prescribed properties.
   * 
   * @param type The particle's type (geometry).
   * @param characteristicDimension The characteristic dimension of the particle.
   * @return A particle.
   */
  public Particle createParticle(String type, double characteristicDimension) {
    Particle particle = null;
    if (type.equals(SphericalParticle.class.getSimpleName())) {
      particle = new SphericalParticle(characteristicDimension);      
    }
    return particle;
  }
  
  /**
   * Creates a particle with some prescribed properties.
   * 
   * @param type The particle's type (geometry).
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
    return particle;
  }
  
  /**
   * Prints a summary of the particle's placement process. 
   */
  public void getPlaceProcessSummary() {
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.GERMANY);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);
    
    String summary = "\n *** List of Placed Particles ***\n";

    summary += "\n Number of particles: " + this.particleList.size() + "\n";
    
    for (int i = 0; i < this.particleList.size(); i++) {
      Particle p = this.particleList.get(i);
      summary += "\n " + (i + 1) + " " + numberFormat.format(p.getPosition().getX()) 
          + " " + numberFormat.format(p.getPosition().getY()) + " "  
          + numberFormat.format(p.getCharacteristicDimension());  
    }
    
//    for (int i = 0; i < this.particleList.size(); i++) {
//      Particle p = this.particleList.get(i);
//      summary += "\n (" + (i + 1) + ") " + "center: " + "[" + numberFormat.format(p.getPosition().getX()) 
//          + "; " + numberFormat.format(p.getPosition().getY()) + "; " 
//          + numberFormat.format(p.getPosition().getZ()) + "]" 
//          + " size: " + numberFormat.format(p.getCharacteristicDimension());  
//    }
//    
    System.out.println(summary);
       
  }
  
  //!!!! TESTE !!!!  
  /**
   * Test method.
   */
  public void test() {
    // Initial parameters
    String particleType = ((MesostructureModel) this.getModel()).getParticleType();
    ArrayList<Particle> partList = new ArrayList<>();
    double minDistLimiter = ((MesostructureModel) this.getModel()).getMatrixWidthFactor();
    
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
      // Check particle inside
      boolean isParticleInside = ComputationalGeometry.checkCircleInsidePolygon(
          particle.getPosition(), particle.getCharacteristicDimension(), boundaryEdges, minDistLimiter);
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