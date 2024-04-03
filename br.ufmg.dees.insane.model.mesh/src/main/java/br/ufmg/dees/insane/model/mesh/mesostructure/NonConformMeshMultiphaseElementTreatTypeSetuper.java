/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de
 * Engenharia Departamento de Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website :
 * http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 2 of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 * 
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 59 Temple
 * Place - Suite 330, Boston, MA 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.mesh.mesostructure;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

/**
 * This class represents the following numerical treatment type of random
 * particles distribution geometries:
 * 
 * <p>
 * NON-CONFORM MESH 2 (MULTIPHASE ELEMENT APPROACH): On the initial inputed
 * mesh, the particles geometries are superimposed and to each integration point
 * a specific material (dgn) is appointed, depending on where this point lies
 * (whether it is inside a particle or whether it lies outside the particles).
 * 
 * <p>
 * The mesh should be fine enough to capture the geometries of the particles and
 * the minimum size of the particle should be greater than the smallest face
 * (each face will only have one dgn).
 * 
 * <p>
 * Ex.: dgn1 of Face3 will receive a key informing that it contains a particle.
 * <br>
 * 
 * <pre>
 *  
 *    |y 
 *    |     Face3           Face4
 *   \7---------------8---------------9 ---> p
 *   \|   ____________|__             | --->               
 *   \|  |  dgn1      |  |   dgn1     | --->               
 *   \|  |            |  |            | --->
 *   \4--\------------5--|------------6 --->                
 *   \|   \___________|_/             | --->
 *   \|     dgn1      |     dgn1      | --->
 *   \|               |               | --->
 *   \1---------------2---------------3 ---> __x
 *          Face1           Face2
 * </pre>
 * 
 * @author Humberto Monteiro, adapted by Pamela Nogueira
 * @since last modified February 2024
 *
 */
public class NonConformMeshMultiphaseElementTreatTypeSetuper implements HeterogeneitySetuper {
  
  /** The number of faces that contain particles. */
  private int numberOfFacesWithParticles = 0;
  
  /** The number of faces in the mesostructure. */
  private int numberOfFaces;
  
  /** A list of placed particles. */
  private ArrayList<Face> facesWithParticleList = new ArrayList<>();
  
  // Some global variables for the summary
  private long startTime;
  private long endTime;

  /**
   * Checks whether a element integration point is inside a particle or not; if
   * it is, the method adds to the face a key to its hashmap informing that it
   * contains a particle.
   * 
   * @param heds The halfedge data structure that contains the mesh of the mesostructure.
   * @param dataManager The particle data manager with the particles info.
   * 
   * @author Humberto Monteiro, adapted by Pamela Nogueira
   */
  public void setUp(HalfEdgeDataStructure heds, ParticleDataManager pdm) {

    long startTime = System.currentTimeMillis();

    setNumberOfFaces(heds.getFacesList().size());
    
    // Picking faces
    for (Face face : heds.getFacesList()) {

      // Adding a string to faces inside particles
      this.addStringParticleToFaceInMultiphaseApproach(heds, pdm, face);

    } // end for each face

    long endTime = System.currentTimeMillis();
    
    System.out.println(getSetUpSummary());
  } // end setUp
  
  /**
   * Checks whether a element integration point is inside a particle or not; if
   * it is, the method adds to the face a key to its hashmap informing that it
   * contains a particle. 
   * 
   * Specific method for the case in which the user enters
   * a list of particles coordinates.
   * 
   * @param heds The halfedge data structure that contains the mesh of the mesostructure.
   * @param particlesList List of particles informed by the user (X,Y,R)
   * 
   * @author Humberto Monteiro, adapted by Pamela Nogueira
   */
  public void setUp(HalfEdgeDataStructure heds, ArrayList<ArrayList<Double>> particlesList) {
    
    String summary = "\n% ****** LIST OF PARTICLES ENTERED BY THE USER ******\n";

    summary += "\n% Number of particles: " + particlesList.size() + "\n";
    
    summary += "\n% ---- PARTICLE PROPERTIES <X,Y,R> ---- \n";
    summary += "\np=[";
    for (int i = 0; i < particlesList.size(); i++) {
      ArrayList<Double> p = particlesList.get(i);
      summary += "\n " + p.get(0) + " "
          + p.get(1) + " " + p.get(2);
    }
    summary += "];";
    
    System.out.println(summary);

    long startTime = System.currentTimeMillis();

    setNumberOfFaces(heds.getFacesList().size());
    
    // Picking faces
    for (Face face : heds.getFacesList()) {

      // Adding a string to faces inside particles
      this.addStringParticleToFaceInMultiphaseApproach(heds, particlesList, face);

    } // end for each face

    long endTime = System.currentTimeMillis();
    
    System.out.println(getSetUpSummary());
  } // end setUp

  /**
   * Checks whether a element integration point is inside a particle or not; if
   * it is, adds a key to the hashmap of the face informing that it contains a
   * particle.
   * 
   * <p>
   * "Auxiliary method extracted just for better reading of the code."
   * 
   * @param hedsThe halfedge data structure that contains the mesh of the mesostructure.
   * @param dataManager The particle data manager with the particles info.
   * @param face The current face
   * 
   * @author Humberto Monteiro, adapted by Pamela Nogueira
   */
  private void addStringParticleToFaceInMultiphaseApproach(HalfEdgeDataStructure heds, ParticleDataManager dataManager,
      Face face) {

    // Getting integration point Cartesian coordinates
    ArrayList<Vertex> verticesList = face.getVertices();
    Vertex intPoint = ComputationalGeometry.barycentre(verticesList);
    IPoint3d intPointCoord = intPoint.getCoords();

    // Checking whether the integration point is inside a particle
    for (Particle particle : dataManager.getParticleList()) {

      boolean isInsideParticle = false;

      isInsideParticle = isInsideParticle(intPointCoord, particle);

      if (isInsideParticle) {
        face.setValue(MesoModelTags.IS_PARTICLE, isInsideParticle);
        numberOfFacesWithParticles++;
        
        facesWithParticleList.add(face);

        break;

      } // end if isInsideParticle

    } // end for each particle

  } // end changeParticleDegenerationInMultiphaseApproach
  
  /**
   * Checks whether a element integration point is inside a particle or not; if
   * it is, adds a key to the hashmap of the face informing that it contains a
   * particle.
   * 
   * Specific method for the case in which the user enters
   * with a list of particles coordinates.
   * 
   * @param heds The halfedge data structure that contains the mesh of the mesostructure.
   * @param particlesList List of particles informed by the user (X,Y,R)
   * @param face The current face
   * 
   * @author Humberto Monteiro, adapted by Pamela Nogueira
   */
  private void addStringParticleToFaceInMultiphaseApproach(HalfEdgeDataStructure heds, ArrayList<ArrayList<Double>> particlesList,
      Face face) {

    // Getting integration point Cartesian coordinates
    ArrayList<Vertex> verticesList = face.getVertices();
    Vertex intPoint = ComputationalGeometry.barycentre(verticesList);
    IPoint3d intPointCoord = intPoint.getCoords();

    // Checking whether the integration point is inside a particle
    
    boolean isInsideParticle = false;
    IPoint3d particleCenter;
    double x;
    double y;
    double particleRadius;
  
    
    for (int i = 0; i < particlesList.size(); i++) {
      
      x = particlesList.get(i).get(0);
      y = particlesList.get(i).get(1);
      
      particleCenter = new IPoint3d(x,y);
      
      particleRadius = particlesList.get(i).get(2);
      
      isInsideParticle = ComputationalGeometry.isPointInOrOnCircle(intPointCoord, particleCenter,
          particleRadius);
      
      if (isInsideParticle) {
        face.setValue(MesoModelTags.IS_PARTICLE, isInsideParticle);
        numberOfFacesWithParticles++;
        
        facesWithParticleList.add(face);

        break;

      }
    }
  } 

  /**
   * Checks whether a point is inside a particle or not.
   * 
   * @param point A point.
   * @param particle A particle
   * @return true, if it is or false, otherwise.
   * 
   * @author Humberto Monteiro
   */
  private boolean isInsideParticle(IPoint3d point, Particle particle) {
    boolean isInsideParticle = false;

    if (particle instanceof SphericalParticle) {
      isInsideParticle = ComputationalGeometry.isPointInOrOnCircle(point, particle.getPosition(),
          particle.getCharacteristicDimension());
    }

    if (particle instanceof IrregularParticle) {
      isInsideParticle = ComputationalGeometry
          .isPointInPolygonByRayCast2(((IPolygon) particle.getShape()).getPointsList(), point);
    }
    return isInsideParticle;
  }

  /**
   * Prints a summary of the set up process.
   */
  public String getSetUpSummary() {

    // Number format (0.000)
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);

    String summary = "\n% ****** LIST OF FACES WITH PARTICLES ******\n";

    summary += "\n% Number of faces: " + this.numberOfFaces + "\n";
    summary += "\n% Number of faces with particles: " + this.numberOfFacesWithParticles + "\n";

    // Take and place duration
    long time = endTime - startTime;
    summary += "\n% Set up duration: " + numberFormat.format(time) + "ms \n";

    // Prints the faces 
    summary += "\n% ---- FACES <ID> ---- \n";
    summary += "\nf=[";
    for (int i = 0; i < this.facesWithParticleList.size(); i++) {
      Face face = this.facesWithParticleList.get(i);
      summary += "\n " + face.getId();
    }
    summary += "];";
    
    return summary;

  }

  /**
   * Return the number of faces in this mesostructure that contain particles.
   * 
   * @return The number of faces with particles
   */
  public int getNumberOfFacesWithParticles() {
    return numberOfFacesWithParticles;
  }

  /**
   * Set the number of faces in this mesostructure that contain particles.
   *  
   * @param numberOfFacesWithParticles The number of faces with particles
   */
  public void setNumberOfFacesWithParticles(int numberOfFacesWithParticles) {
    this.numberOfFacesWithParticles = numberOfFacesWithParticles;
  }

  /**
   * Return the list that contains the faces that contain particles.
   * 
   * @return The list of faces with particles
   */
  public ArrayList<Face> getFacesList() {
    return facesWithParticleList;
  }

  /**
   * Set the list that contains the faces that contain particles.
   * 
   * @param facesList The list of faces with particles
   */
  public void setFacesList(ArrayList<Face> facesList) {
    this.facesWithParticleList = facesList;
  }

  /**
   * Return the number of faces of the mesotructure mesh (half-edge data structure).
   * 
   * @return The number of faces
   */
  public int getNumberOfFaces() {
    return numberOfFaces;
  }

  /**
   * Set the number of faces of the mesotructure mesh (half-edge data structure).
   * 
   * @param numberOfFaces The number of faces
   */
  public void setNumberOfFaces(int numberOfFaces) {
    this.numberOfFaces = numberOfFaces;
  }

} // end class
