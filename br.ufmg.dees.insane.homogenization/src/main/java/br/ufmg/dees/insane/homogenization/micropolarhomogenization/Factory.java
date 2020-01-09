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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.meshfreemodel.topology.RandomDistribution;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.NonConformMeshMultiphaseElementTreatTypeSetuper;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;

/**
 * Class that uses the information about the RVE (size, particles sizes, distribution type, etc.)
 * and create a PlaneRepresentativeVolumeElement. The aim is to create a FEM Model containing all
 * the information needed to create the plane RVE.
 * @author rarm1
 *
 */

public class Factory {

  private String distributionType;
  private double rveSize;
  private double subdivisionSize;
  
  
  
  private ParticleDataManager pdm; //Lida com a distribuição das partículas
  
  /*
   * Associa pontos de integração com propriedades de partículas ou da matriz
   */
  private NonConformMeshMultiphaseElementTreatTypeSetuper setuper; //herda de HeterogeneitySetuper
  
  /* Quando se declara esta variável como NodalDistributionStrategy
   * e no construtor utiliza-se o construtor da classe RandomDistribution,
   * não é possível utilizar o método setSubdivionSize da classe filha.
   * 
   * Classe que cria a HEDS
   */
  
  private RandomDistribution nodalDistribution;
  
  //private NodalDistributionStrategy nodalDistribution;
  
  private RepresentativeVolumeElement rve;
  
  /*
   * Tranforma a HEDS em um fem model
   * Instanciar, no construtor para PlaneStaticAnalisys 
   */
  private Combinable comb;
  
  /**
   * Class Constructor.
   * @param distributionType particles distribution type.
   * @param rveSize RVE's size
   * @param subSize subdivison size.
   */
  public PlaneRepresentativeVolumeElement generateRve(String distributionType, double rveSize, double subSize) {
    
    this.distributionType = distributionType;
    this.rveSize = rveSize;
    this.subdivisionSize = subSize;
    
    //Setting the half-edge data structure
    //1 - Setting the halfe-edge boundary
    double xmax = rveSize / 2;
    double ymax = rveSize / 2;
    double xmin = - rveSize / 2;
    double ymin = - rveSize / 2;
    HalfEdgeDataStructure boundary = new HalfEdgeDataStructure();
    //TODO Fill the boudary
    
    //2 - Filling the RVE half-edge data structure
    this.nodalDistribution = new RandomDistribution();
    nodalDistribution.setSubdivisionSize(subSize);
    HalfEdgeDataStructure heds = nodalDistribution.generateVertices(boundary);
    
    //Creating the FEM model
    this.comb = new PlaneStaticAnalysis();
    //TODO Fill the Combinable attributes
    FemModel model = this.comb.buildFemModel(heds);
    
    if (true) {
    //Generating the particle distribution
    this.pdm = new ParticleDataManager();
    //TODO Fill the particle data manager
    pdm.init(); //Or pdm.takeAndPlace
    
    //Modifying the gauss points material values
    this.setuper.setUp(model, pdm);
    };
    
    //Setting and returning the RVE
    PlaneRepresentativeVolumeElement rve = new PlaneRepresentativeVolumeElement(model);
    return rve;
    
  }
  
}
