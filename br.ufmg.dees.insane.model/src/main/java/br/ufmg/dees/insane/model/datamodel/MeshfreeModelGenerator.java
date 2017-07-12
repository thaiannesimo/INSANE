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

package br.ufmg.dees.insane.model.datamodel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;
import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/**
 * A class representing a data manager for meshfree models.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class MeshfreeModelGenerator {
  
  /**
   * The data model.
   */
  private DataModel dataModel;
  
  /**
   * The discrete model.
   */
  private MeshfreeModel discreteModel;
  
  /**
   * Generate a discrete model.
   * @throws Exception 
   */
  @SuppressWarnings("unchecked")
  public void generateDiscreteModel() throws Exception {
    
    System.out.println("----------------------------------------------------");
    System.out.println("Generation of the discrete model by the meshfree data manager");
    System.out.println("Method: " + this.dataModel.getDiscreteModelParameters().get(DataModel.METHOD));
    System.out.println("Domain: " + this.dataModel.getDiscreteModelParameters().get(DataModel.DOMAIN));
    System.out.println("Global analysis model: " + this.dataModel.getDiscreteModelParameters().get(DataModel.GLOBAL_ANALYSIS_MODEL));
    System.out.println("----------------------------------------------------");
    long startTimeTot = System.currentTimeMillis();
    
    //The discrete model
    String method = (String) this.dataModel.getDiscreteModelParameters().get(DataModel.METHOD);
    if (method.equals("PIM")) {
      this.discreteModel = new MeshfreeModel();
    } else {
      throw new Exception("Invalid Meshfree Model");
    }
    
    //Setting the global analysis model into the discrete model
    this.discreteModel.setGlobalAnalysisModel((AnalysisModel) this.dataModel.getDiscreteModelParameters().get(DataModel.GLOBAL_ANALYSIS_MODEL));
    
    //Setting the support nodes strategy
    this.discreteModel.setSuppNodesSelectionStrategy((SupportNodesStrategy) this.dataModel.getDiscreteModelParameters().get(DataModel.SUPPORT_NODES_SCHEME));
    
    //Setting the shape function
    // TODO see how to treat different shape functions
    this.discreteModel.setShape(((ArrayList<MeshfreeShape>) this.dataModel.getDiscreteModelParameters().get(DataModel.SHAPE_FUNCTIONS_LIST)).get(0));
    
    /*
     * Generation of the vertices in the physical domain and of 
     * the background half-edge data structure.
     */
    this.generateVertices();
    
    //Generation of the nodes.
    this.generateNodes();
    
    //Generation of the integration domains.
    this.generateIntegrationDomain();
  
    
    long endTimeTot = System.currentTimeMillis();
    System.out.println("----------------------------------------------------");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");

  }
  
  /**
   * Fills the initial domain with vertices, depending on the strategy 
   * prescribed by the class NodalDistribution.
   */
  protected void generateVertices() {
    
    System.out.println("Generation of the vertices and the background half-edge data structure");
    System.out.println("Vertices distribution strategy: " + this.dataModel.getNodalDistribution().getClass().getSimpleName());
    long startTime = System.currentTimeMillis();
    
    //The new half-edge data structure of the domain
    HalfEdgeDataStructure heds = this.dataModel.getNodalDistribution().generateVertices(this.dataModel.getPhysicalModel().getDomainTopology());
    
    //Adding the new domain topology to the model
    this.discreteModel.setDomainTopology(heds);
    
    long endTime = System.currentTimeMillis();
    System.out.println("Time: " + (endTime - startTime) + " ms");  
  }
  
  /**
   * Generates the nodes list of the model, using the vertices of the 
   * half-edge data structure generated by the NodalDistribution class.
   */
  protected void generateNodes() {
    
    HalfEdgeDataStructure heds = this.discreteModel.getDomainTopology();
    
    System.out.println("Generation of the nodes list");
    long startTime = System.currentTimeMillis();
    
    //The list of vertices of the data structure
    ListIterator<Vertex> vertices = heds.getVerticesList().listIterator();
    Vertex vertex;
    MeshfreeNode node;
    
    while (vertices.hasNext()) {
      //A vertex
      vertex = vertices.next();
      
      //The instance of Node to be filled
      node = new MeshfreeNode(vertex.getCoords());
      
      //The label of the node, copied by the label of the vertex
      node.setLabel(vertex.getId());
      
      /*
       * The DOFs labels of this node according to the global analysis model.
       * Here the labels assigned are the ones of the global analysis model; 
       * when creating the support domains, support nodes should be created 
       * as in the case of the FEM with the ElementNode class?
       */
      node.setNodeValues(Node.DOF_LABELS, this.discreteModel.getGlobalAnalysisModel().getDofLabels());
      
      //TODO restraints?
      
      //Adding the node to the model
      this.discreteModel.add(node);
      
      /*
       * Adding this node to the values list of the correspondent vertex. 
       * This is done to ease the support nodes search.
       */
      vertex.getValues().put(MeshfreeModel.NODE, node);
      
    }
    
    long endTime = System.currentTimeMillis();
    System.out.println("Time: " + (endTime - startTime) + " ms");
  }
  
  /**
   * Generates the integration domains of the problem, depending 
   * on the strategy prescribed by the class IntegrationDomainStrategy.
   */
  protected void generateIntegrationDomain() {
    
    System.out.println("Generation of the integration domains");
    long startTime = System.currentTimeMillis();
    
    this.dataModel.getIntegrationDomainsStrategy().setDomainDataStructure(this.discreteModel.getDomainTopology());
    this.dataModel.getIntegrationDomainsStrategy().setModel(this.discreteModel);
    this.dataModel.getIntegrationDomainsStrategy().generateIntegrationDomains();
    
    long endTime = System.currentTimeMillis();
    System.out.println("Time: " + (endTime - startTime) + " ms");
  }

  /**
   * Return the data model.
   * @return the data model
   */
  public DataModel getDataModel() {
    return dataModel;
  }

  /**
   * Set the data model.
   * @param dataModel the data model to set
   */
  public void setDataModel(DataModel dataModel) {
    this.dataModel = dataModel;
  }

  /**
   * Return the discrete model.
   * @return the discrete model
   */
  public MeshfreeModel getDiscreteModel() {
    return discreteModel;
  }

  /**
   * Set the discrete model.
   * @param discreteModel the discrete model to set
   */
  public void setDiscreteModel(MeshfreeModel discreteModel) {
    this.discreteModel = discreteModel;
  }



}
