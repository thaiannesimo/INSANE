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

package br.ufmg.dees.insane.model.mesh.mesostructure;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.nodegeneration.RandomMesh;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.util.geometry.IPoint3d;


/**
 * A class representing a factory for the mesostructure of a heterogeneous material.
 * @author Pamela Nogueira
 * @since October 2020, last modified February 2024
 */

public class MesostructureFactory {


  /** Deals with the particle distribution. */
  public static ParticleDataManager pdm;
    

  /**
   * Method that generates the mesostructure of a heterogeneous material.
   * 
   * @param rveSize RVE (representative volume element) size
   * @param distributionType Particles distribution type (e.g. continuous or prescribed)
   * @param mappingType Mapping type for the generation of the RVE mesh ("Transfinite" or "Random")
   * @param minSieveSize Minimum sieve size for the distribution of the particles
   * @param maxSieveSize Maximum sieve size for the distribution of the particles
   * @param elementSize Element size for the definition of the RVE mesh
   * @param fullerExp <i>n</i> exponent in Fuller equation of gradation
   * @param particleFraction Volume fraction of particles
   * @param distributionFactor Defines the minimum thickness of the mortar film between two particles
   * @param particleType Particle type (e.g. spherical or irregular/polygonal)
   * @return The mesostructure half-edge data structure
   */
  public static HalfEdgeDataStructure generateMesostructure(double rveSize, String distributionType, String mappingType, double minSieveSize, 
      double maxSieveSize, double elementSize, double fullerExp, double particleFraction, double distributionFactor, String particleType) {
    
    //Setting the half-edge data structure
    
    //1 - Setting the half-edge boundary
    double xmax = rveSize / 2;
    double ymax = rveSize / 2;
    double xmin = - rveSize / 2;
    double ymin = - rveSize / 2;
    
    IPoint3d pointA = new IPoint3d(xmin, ymin, 0.0);
    Vertex vertexA = new Vertex("a", pointA);

    IPoint3d pointB = new IPoint3d(xmax, ymin, 0.0);
    Vertex vertexB = new Vertex("b", pointB);

    IPoint3d pointC = new IPoint3d(xmax, ymax, 0.0);
    Vertex vertexC = new Vertex("c", pointC);

    IPoint3d pointD = new IPoint3d(xmin, ymax, 0.0);
    Vertex vertexD = new Vertex("d", pointD);
    
    LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
    verticesList.add(vertexA);
    verticesList.add(vertexB);
    verticesList.add(vertexC);
    verticesList.add(vertexD);
    
    HalfEdgeDataStructure boundary = new HalfEdgeDataStructure();
    boundary.fillHalfEdgeDataStructureFromFace(verticesList, "boundary");
        
    // 2 - Filling the RVE half-edge data structure

    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    if (mappingType.equals(MesoModelTags.RANDOM)) { // Random distribution
      RandomMesh randomMesh = new RandomMesh(boundary, elementSize);
      randomMesh.generateMesh();
      heds = randomMesh.getNewDataStructure();

    } else if (mappingType.equals(MesoModelTags.TRANSFINITE)) { // Transfinite mapping
      int numberOfDivisions = (int) (rveSize / elementSize);
      Divisions.setNumberOfDivisions(
          boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(0).getEdge(),
          numberOfDivisions);
      Divisions.setNumberOfDivisions(
          boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(1).getEdge(),
          numberOfDivisions);
      Divisions.setNumberOfDivisions(
          boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(2).getEdge(),
          numberOfDivisions);
      TransfiniteMapping transfiniteMapping = new TransfiniteMapping(boundary);
      transfiniteMapping.generateMesh();
      heds = transfiniteMapping.getNewDataStructure();

    }
    
    // Generating the particle distribution
    pdm = new ParticleDataManager();

    pdm.setHalfEdgeDataStructure(heds);
    pdm.setDistributionType(distributionType);
    pdm.setMinSieveSize(minSieveSize);
    pdm.setMaxSieveSize(maxSieveSize);
    pdm.setDistributionFactor(distributionFactor);
    pdm.setParticleType(particleType);
    pdm.setFullerExp(fullerExp);
    pdm.setParticleFraction(particleFraction);

    pdm.init();
    
    NonConformMeshMultiphaseElementTreatTypeSetuper setuper = new NonConformMeshMultiphaseElementTreatTypeSetuper();
    setuper.setUp(heds, pdm);
    
    return heds;
    
  }
  
  /**
   * Method that generates the mesostructure of a heterogeneous material based on a list of particles (coordinates and radius) given by the user.
   * 
   * @param mappingType Mapping type for the generation of the RVE mesh ("Transfinite" or "Random")
   * @param elementSize Element size for the definition of the RVE mesh
   * @param particlesList List containing the x and y coordinates of the particle's center and its radius.
   * @return The mesostructure half-edge data structure
   */
  public static HalfEdgeDataStructure generateMesostructure(double rveSize, String mappingType, double elementSize, 
      ArrayList<ArrayList<Double>> particlesList) {
    
    //Setting the half-edge data structure
    
    //1 - Setting the half-edge boundary
    double xmax = rveSize / 2;
    double ymax = rveSize / 2;
    double xmin = - rveSize / 2;
    double ymin = - rveSize / 2;
    
    IPoint3d pointA = new IPoint3d(xmin, ymin, 0.0);
    Vertex vertexA = new Vertex("a", pointA);

    IPoint3d pointB = new IPoint3d(xmax, ymin, 0.0);
    Vertex vertexB = new Vertex("b", pointB);

    IPoint3d pointC = new IPoint3d(xmax, ymax, 0.0);
    Vertex vertexC = new Vertex("c", pointC);

    IPoint3d pointD = new IPoint3d(xmin, ymax, 0.0);
    Vertex vertexD = new Vertex("d", pointD);
    
    LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
    verticesList.add(vertexA);
    verticesList.add(vertexB);
    verticesList.add(vertexC);
    verticesList.add(vertexD);
    
    HalfEdgeDataStructure boundary = new HalfEdgeDataStructure();
    boundary.fillHalfEdgeDataStructureFromFace(verticesList, "boundary");
        
    // 2 - Filling the RVE half-edge data structure

    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    if (mappingType.equals(MesoModelTags.RANDOM)) { // Random distribution
      RandomMesh randomMesh = new RandomMesh(boundary, elementSize);
      randomMesh.generateMesh();
      heds = randomMesh.getNewDataStructure();

    } else if (mappingType.equals(MesoModelTags.TRANSFINITE)) { // Transfinite mapping
      int numberOfDivisions = (int) (rveSize / elementSize);
      Divisions.setNumberOfDivisions(
          boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(0).getEdge(),
          numberOfDivisions);
      Divisions.setNumberOfDivisions(
          boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(1).getEdge(),
          numberOfDivisions);
      Divisions.setNumberOfDivisions(
          boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(2).getEdge(),
          numberOfDivisions);
      TransfiniteMapping transfiniteMapping = new TransfiniteMapping(boundary);
      transfiniteMapping.generateMesh();
      heds = transfiniteMapping.getNewDataStructure();

    }
    
    NonConformMeshMultiphaseElementTreatTypeSetuper setuper = new NonConformMeshMultiphaseElementTreatTypeSetuper();
    setuper.setUp(heds, particlesList);
    
    return heds;
    
  }



}