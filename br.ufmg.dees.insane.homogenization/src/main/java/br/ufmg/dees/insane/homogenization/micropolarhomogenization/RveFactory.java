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


package br.ufmg.dees.insane.homogenization.micropolarhomogenization;

import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Parametric;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.model.meshfreemodel.topology.RandomDistribution;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.NonConformMeshMultiphaseElementTreatTypeSetuper;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.NonConformMeshSinglephaseElementTreatTypeSetuper;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.RandomDegenerationTreatTypeSetuper;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * Class that uses the information about the RVE (size, particles sizes, distribution type, etc.)
 * and create a PlaneRepresentativeVolumeElement. The aim is to create a FEM Model containing all
 * the information needed to create the plane RVE.
 * @author rarm1
 *
 */

public class RveFactory {

  //private String distributionType;
  //private double rveSize;
  //private double subdivisionSize;


  /** Deals with the particle distribution. */
  public static ParticleDataManager pdm;

  /*
   * Associa pontos de integração com propriedades de partículas ou da matriz
   */
  //	private NonConformMeshMultiphaseElementTreatTypeSetuper setuper; //herda de HeterogeneitySetuper

  /* 
   * Classe que cria a HEDS. Instanciar para RandomDistribution
   */

  //	private RandomDistribution nodalDistribution;

  //private NodalDistributionStrategy nodalDistribution;

  /*
   * Tranforma a HEDS em um fem model
   * Instanciar para PlaneStaticAnalisys 
   */
  //	private Combinable comb;

  /**
   * Method that returns a RVE. 
   * @param rveSize size of the RVE
   * @param distributionType "Continuous" or "Prescribed".
   * @param mappingType "Transfinite" or "Random"
   * @param minSieveSize  minimum sieve size.
   * @param maxSieveSize maximum sieve size.
   * @param fullerExp Fuller's curve exponent 
   * @param particleFraction Particle's fraction (area or volume fraction of particles). For coarse aggregates in concrete: ~0.4-0.5 (see Wang et al. (1999)).
   * @param distributionFactor Factor which determines the minimum width of matrix around the particles.
   * @param particleType The type of particles used. i.e.: SphericalParticle.
   * @param matrixE Matrix's materiass's Young's modulus.
   * @param matrixNu Matrix's material's Poisson's coefficient.
   * @param particlesE Particles's materiass's Young's modulus.
   * @param particlesNu Particles's material's Poisson's coefficient.
   * @return
   */
  public static PlaneRepresentativeVolumeElement generateRve(double rveSize, String distributionType, String mappingType, String treatmentType, double minSieveSize, 
      double maxSieveSize, double elementSize, double fullerExp, double particleFraction, double distributionFactor, String particleType,
      double matrixE, double matrixNu, double particlesE, double particlesNu, boolean generateParticles) {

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

    Combinable comb = new PlaneStaticAnalysis("PlaneStrain");
    //2 - Filling the RVE half-edge data structure

    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    if (mappingType.equals("Random1")) { //Random distribution
      RandomDistribution nodalDistribution = new RandomDistribution();
      nodalDistribution.setSubdivisionSize(elementSize);
      heds = nodalDistribution.generateVertices(boundary);

      //Setting the triangular shape function into the combinable
      ArrayList<Shape> shapes = new ArrayList<Shape>();
      shapes.add(new T3());
      comb.setShapeList(shapes);

    } else if (mappingType.equals("Random3")) { //Random distribution
      RandomDistribution nodalDistribution = new RandomDistribution();
      nodalDistribution.setSubdivisionSize(elementSize);
      heds = nodalDistribution.generateVertices(boundary);

      //Setting the triangular shape function into the combinable
      ArrayList<Shape> shapes = new ArrayList<Shape>();
      shapes.add(new T3());
      comb.setShapeList(shapes);

    }  else if (mappingType.equals("Transfinite1")) { //Transfinite mapping
      int numberOfDivisions = (int) (rveSize / elementSize);
      Divisions.setNumberOfDivisions(boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(0).getEdge(), numberOfDivisions);
      Divisions.setNumberOfDivisions(boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(1).getEdge(), numberOfDivisions);
      Divisions.setNumberOfDivisions(boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(2).getEdge(), numberOfDivisions);
      TransfiniteMapping transfiniteMapping = new TransfiniteMapping(boundary);
      transfiniteMapping.generateMesh();
      heds = transfiniteMapping.getNewDataStructure();

      //Setting the Q4 shape function into the combinable
      ArrayList<Shape> shapes = new ArrayList<Shape>();
      shapes.add(new Q4());
      comb.setShapeList(shapes);

    } else if (mappingType.equals("Transfinite2")) { //Transfinite mapping
      int numberOfDivisions = (int) (rveSize / elementSize);
      Divisions.setNumberOfDivisions(boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(0).getEdge(), numberOfDivisions);
      Divisions.setNumberOfDivisions(boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(1).getEdge(), numberOfDivisions);
      Divisions.setNumberOfDivisions(boundary.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(2).getEdge(), numberOfDivisions);
      TransfiniteMapping transfiniteMapping = new TransfiniteMapping(boundary);
      transfiniteMapping.generateMesh();
      heds = transfiniteMapping.getNewDataStructure();

      //Setting the Q4 shape function into the combinable
      ArrayList<Shape> shapes = new ArrayList<Shape>();
      shapes.add(new Q4());
      comb.setShapeList(shapes);

    } 

    //Creating the FEM model

    Material mat1 = new LinearElasticIsotropic();
    mat1.setLabel("matrix");
    mat1.setMaterialValues(LinearElasticIsotropic.ELASTICITY, matrixE);
    mat1.setMaterialValues(LinearElasticIsotropic.POISSON, matrixNu);

    Material mat2 = new LinearElasticIsotropic();
    mat2.setLabel("particle");
    mat2.setMaterialValues(LinearElasticIsotropic.ELASTICITY, particlesE);
    mat2.setMaterialValues(LinearElasticIsotropic.POISSON, particlesNu);

    ArrayList<String> matLabels = new ArrayList<String>();
    matLabels.add(mat1.getLabel());
    matLabels.add(mat2.getLabel());

    PrescribedDegeneration matrixDegeneration = new PrescribedDegeneration();
    matrixDegeneration.setLabel("matrix-degeneration");
    matrixDegeneration.setOriginalLabel(matrixDegeneration.getLabel());
    matrixDegeneration.setMaterial(mat1);    

    PrescribedDegeneration particleDegeneration = new PrescribedDegeneration();
    particleDegeneration.setLabel("particle-degeneration");
    particleDegeneration.setOriginalLabel(particleDegeneration.getLabel());
    particleDegeneration.setMaterial(mat2);

    comb.setConstitutiveModelLabel(PlaneStaticAnalysis.LINEAR_ANALYSIS);
    comb.setAnalysisModel(PlaneStrain.class.getSimpleName());
    comb.setProblemDriver(new Parametric());

    //Verificar este trecho
    comb.addDegeneration(matrixDegeneration.getLabel(), PrescribedDegeneration.class.getSimpleName(), matrixDegeneration.getDegenerationValues());
    ((PrescribedDegeneration) comb.getDegenerationsMap().get(matrixDegeneration.getLabel())).setMaterial(mat1);

    ListIterator<Face> faces = heds.getFacesList().listIterator();

    while (faces.hasNext()) {
      faces.next().setValue("DEGENERATION", matrixDegeneration.getLabel());
    }

    FemModel model = comb.buildFemModel(heds);
    String modelLabel = "VE_" + rveSize + "_" + mappingType + "_" + treatmentType + "_mesh_" + elementSize;
    model.setLabel(modelLabel);

    if (mappingType.equals("Random1")) {
      int[] intOrd = {1, 0, 0};
      ListIterator<Element> elements = model.getElementsList().listIterator();
      while (elements.hasNext()) {
        ParametricElement element = (ParametricElement) elements.next();
        element.setIntegrationOrder(intOrd);
      }

    } else if (mappingType.equals("Random3")) {
      int[] intOrd = {3, 0, 0};
      ListIterator<Element> elements = model.getElementsList().listIterator();
      while (elements.hasNext()) {
        ParametricElement element = (ParametricElement) elements.next();
        element.setIntegrationOrder(intOrd);
      }

    } else if (mappingType.equals("Transfinite1")) {
      int[] intOrd = {1, 1, 0};
      ListIterator<Element> elements = model.getElementsList().listIterator();
      while (elements.hasNext()) {
        ParametricElement element = (ParametricElement) elements.next();
        element.setIntegrationOrder(intOrd);
      }

    } else if (mappingType.equals("Transfinite2")) {
      int[] intOrd = {2, 2, 0};
      ListIterator<Element> elements = model.getElementsList().listIterator();
      while (elements.hasNext()) {
        ParametricElement element = (ParametricElement) elements.next();
        element.setIntegrationOrder(intOrd);
      }
    } 

    model.init();
    System.out.println("FEM model created");

    //    model.add(matrixDegeneration);
    model.add(particleDegeneration);
    //    model.add(mat1);
    model.add(mat2);

    ArrayList<String> degLabels = new ArrayList<String>();
    degLabels.add(matrixDegeneration.getLabel());
    degLabels.add(particleDegeneration.getLabel());

    if (generateParticles) {
      //Generating the particle distribution
      pdm = new ParticleDataManager();

      pdm.setHalfEdgeDataStructure(heds);
      pdm.setDistributionType(distributionType);
      pdm.setMinSieveSize(minSieveSize);
      pdm.setMaxSieveSize(maxSieveSize);
      pdm.setDistributionFactor(distributionFactor);
      pdm.setParticleType(particleType);
      pdm.setFullerExp(fullerExp);
      pdm.setParticleFraction(particleFraction);
      pdm.setDegenerationLabels(degLabels);
      pdm.setMaterialLabels(matLabels);
      pdm.setModel(model);

      pdm.init(); //Or pdm.takeAndPlace
      System.out.println("Take and Place completed");
    } else {
      System.out.println("Using previous distribution");
    }

    //Modifying the Gauss's points material values
    
    if (treatmentType.equals("singlePhase")) {
      NonConformMeshSinglephaseElementTreatTypeSetuper setuper = new NonConformMeshSinglephaseElementTreatTypeSetuper();
      setuper.setUp(model, pdm);
    }
    else if (treatmentType.equals("multiPhase")) {
      NonConformMeshMultiphaseElementTreatTypeSetuper setuper = new NonConformMeshMultiphaseElementTreatTypeSetuper();
      setuper.setUp(model, pdm);
    }
    else if (treatmentType.equals("RandomDegeneration")) {
      RandomDegenerationTreatTypeSetuper setuper = new RandomDegenerationTreatTypeSetuper();
      setuper.setUp(model, pdm);
    }
   
    System.out.println("Degeneration setup completed");

    //Setting and returning the RVE
    PlaneRepresentativeVolumeElement rve = new PlaneRepresentativeVolumeElement(model);

    return rve;

  }

}
