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

import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.topology.NodalDistributionStrategy;

/**
 * A class representing a data manager for meshfree models.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class MeshfreeDataManager extends ModelDataManager {
  
  /**
   * The strategy for nodes distribution.
   */
  private NodalDistributionStrategy nodalDistribution;
  
  /**
   * The strategy for the integration domains creation.
   */
  private IntegrationDomainStrategy integrationDomainsStrategy;
  
  /**
   * A map representing a set of meshfree parameters for the model construction.
   */
  private HashMap<String, Object> meshfreeParameters;

  /**
   * Default empty constructor.
   */
  public MeshfreeDataManager() {
    super();
    this.meshfreeParameters = new HashMap<>();
  }

  /**
   * Returns the strategy for nodes distribution.
   * @return the strategy for nodes distribution
   */
  public NodalDistributionStrategy getNodalDistribution() {
    return nodalDistribution;
  }

  /**
   * Set the strategy for nodes distribution.
   * @param nodalDistribution the strategy for nodes distribution to set
   */
  public void setNodalDistribution(NodalDistributionStrategy nodalDistribution) {
    this.nodalDistribution = nodalDistribution;
  }

  /**
   * Returns the strategy for integration domains generation.
   * @return the strategy for integration domains generation
   */
  public IntegrationDomainStrategy getIntegrationDomainsStrategy() {
    return integrationDomainsStrategy;
  }

  /**
   * Set the strategy for integration domains generation.
   * @param integrationDomainsStrategy the strategy to set
   */
  public void setIntegrationDomainsStrategy(IntegrationDomainStrategy integrationDomainsStrategy) {
    this.integrationDomainsStrategy = integrationDomainsStrategy;
  }
  
  /**
   * Return the map of meshfree parameters.
   * @return the map of meshfree parameters
   */
  public HashMap<String, Object> getMeshfreeParameters() {
    return meshfreeParameters;
  }

  /**
   * Set the map of meshfree parameters.
   * @param meshfreeParameters the map of meshfree parameters to set
   */
  public void setMeshfreeParameters(HashMap<String, Object> meshfreeParameters) {
    this.meshfreeParameters = meshfreeParameters;
  }
  
  /**
   * Add a meshfree parameter to the map.
   * @param key the key
   * @param parameter the parameter
   */
  public void addmeshfreeParameter(String key, Object parameter) {
    this.meshfreeParameters.put(key, parameter);
  }
    
  @Override
  public MeshfreeModel getModel() {
    return (MeshfreeModel) super.getModel();
  }
  
  @Override
  public void init() {
    
    System.out.println("----------------------------------------------------");
    System.out.println("Initialization of the meshfree data manager");
    System.out.println("----------------------------------------------------");
    long startTimeTot = System.currentTimeMillis();
    
    /*
     * Generation of the nodes of the domain and of the background 
     * half-edge data structure.
     */
    this.generateNodes();
    
    /*
     * Generation of the integration domains.
     */
    this.generateIntegrationDomain();
  
    
    long endTimeTot = System.currentTimeMillis();
    System.out.println("----------------------------------------------------");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");

  }
  
  /**
   * Fills the initial domain with nodes, depending on the strategy 
   * prescribed by the class NodalDistribution.
   */
  private void generateNodes() {
    
    System.out.println("Generation of the vertices and the background half-edge data structure");
    long startTime = System.currentTimeMillis();
    
    //The new half-edge data structure of the domain
    HalfEdgeDataStructure heds = this.nodalDistribution
        .generateNodes(this.getModel().getInputDomainTopology());
    
    //Adding the new domain topology to the model
    this.getModel().setDomainTopology(heds);
    
    long endTime = System.currentTimeMillis();
    System.out.println(endTime - startTime + " ms");
    
    //Adding the nodes to the model using the vertices of the new topology
    this.setNodesList(heds);
    
    
    
  }
  
  /**
   * Generates the nodes list of the model, using the vertices of the 
   * half-edge data structure generated by the NodalDistribution class.
   */
  private void setNodesList(HalfEdgeDataStructure heds) {
    
    System.out.println("Generation of the nodes list");
    long startTime = System.currentTimeMillis();
    
    //The list of vertices of the data structure
    ListIterator<Vertex> vertices = heds.getVerticesList().listIterator();
    Vertex vertex;
    MeshfreeNode node;
    //A counter
    int index = 1;
    
    while (vertices.hasNext()) {
      //A vertex
      vertex = vertices.next();
      
      //The instance of Node to be filled
      node = new MeshfreeNode(vertex.getCoords());
      
      //The label of the node, copied by the label of the vertex
      //node.setLabel("nd-" + Integer.toString(index));
      node.setLabel(vertex.getId());
      
      /*
       * The DOFs labels of this node according to the global analysis model.
       * Here the labels assigned are the ones of the global analysis model; 
       * when creating the support domains, support nodes should be created 
       * as in the case of the FEM with the ElementNode class?
       */
      node.setNodeValues(Node.DOF_LABELS, this.getModel().getGlobalAnalysisModel().getDofLabels());
      
      //TODO restraints?
      
      //Adding the node to the model
      this.getModel().add(node);
      
      /*
       * Adding this node to the values list of the correspondent vertex. 
       * This is done to ease the support nodes search.
       */
      vertex.getValues().put(MeshfreeModel.NODE, node);
      
    }
    
    long endTime = System.currentTimeMillis();
    System.out.println(endTime - startTime + " ms");
  }
  
  /**
   * Generates the integation domains of the problem, depending 
   * on the strategy prescribed by the class IntegrationDomainStrategy.
   */
  private void generateIntegrationDomain() {
    
    System.out.println("Generation of the integration domains");
    long startTime = System.currentTimeMillis();
    
    this.getIntegrationDomainsStrategy().setDomainDataStructure(this.getModel()
        .getDomainTopology());
    this.getIntegrationDomainsStrategy().setModel(this.getModel());
    this.getIntegrationDomainsStrategy().generateIntegrationDomains();
    
    long endTime = System.currentTimeMillis();
    System.out.println(endTime - startTime + " ms");
  }



}
