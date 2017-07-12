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

package br.ufmg.dees.insane.model.meshfreemodel;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteDomainValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteValues;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.NodalDistributionStrategy;
import br.ufmg.dees.insane.model.modeldatamanager.MeshfreeDataManager;

/**
 * A class representing a generic model for a meshfree method.
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class MeshfreeModel extends Model {

  /**
   * The data manager of this meshfree model. This object drives 
   * the nodes generation inside the domain and the integration 
   * cells construction. 
   */
  private MeshfreeDataManager dataManager;
  
  /**
   * This object represents the strategy for the nodal distribution.
   */
  private NodalDistributionStrategy nodalDistributionStrategy;
  
  /**
   * This object represents the data structure of the internal domain as 
   * provided by the input file. This should contain the regions of the 
   * domain with their attributes. This object must be filled by the class 
   * PersistenceAsXml. It is used by a data manager to fill the meshfree model.
   */
  private HalfEdgeDataStructure inputDomainTopology;
  
//  /**
//   * This object represents the data structure of the boundary of the 
//   * domain as provided by the input file.
//   */
//  private Boundary inputBoundaryTopology;
  
  /**
   * This object represents the data structure of the domain, as 
   * provided by the data manager after the node generation and 
   * redefinition of the half-edge data structure.
   */
  private HalfEdgeDataStructure domainTopology;
  
  /**
   * The list of integration domains of this model. It doesn't contains the 
   * integration domains of the boundary of the physical domain of the model. 
   */
  private ArrayList<IntegrationDomain> integrationDomains = new ArrayList<IntegrationDomain>();
  
//  /**
//   * The list of integration domains of this model placed on the boundary.
//   */
//  private ArrayList<IntegrationDomain> boundaryIntegrationDomains = new ArrayList<IntegrationDomain>();
  
//  /**
//   * The list of integration domains (both internal or on the boundary) interested by 
//   * natural boundary conditions. This list should be filled by the assembler inside 
//   * the method "addLoading": once a support domain is endowed with a certain load, 
//   * the integration domain which the support domain belongs to is added to this list. 
//   * This should save some time during the assembly phase.
//   */
//  private ArrayList<IntegrationDomain> naturalIntegrationDomains = new ArrayList<IntegrationDomain>();
//  
//  /**
//   * The list of integration domains placed on the essential boundary of the 
//   * domain of the problem.
//   */
//  private ArrayList<IntegrationDomain> essentialBoundaryIntegrationDomains = new ArrayList<IntegrationDomain>();
//  
//  /**
//   * The list of integration domains placed on the essential boundary of the 
//   * domain of the problem.
//   */
//  private ArrayList<IntegrationDomain> naturalBoundaryIntegrationDomains = new ArrayList<IntegrationDomain>();
  
  /**
   * Indicates the strategy adopted for the protected boundaries treatment.
   */
  private String protectedBoundaryTreatment;
  
  /**
   * The selection strategy for the support nodes selection.
   */
  private SupportNodesStrategy supportNodesStrategy;
  
  /**
   * The meshfree shape function type associated to this model.
   */
  private MeshfreeShape shape;
  
  /**
   * The list of loadings of this meshfree model, as provided 
   * by the input file.
   */
  private final ArrayList<DiscreteValues> meshfreeLoadings = new ArrayList<DiscreteValues>();
  
  /**
   * The list of restraints of this meshfree model, as provided 
   * by the input file and processed by the data manager.
   */
  private final ArrayList<DiscreteValues> meshfreeRestraints = new ArrayList<DiscreteValues>();
  
  /**
   * The list of current loads applied to this meshfree model, 
   * as indicated by the loads combination that is being analyzed.
   */
  private final ArrayList<DiscreteValues> currentMeshfreeLoadings = new ArrayList<DiscreteValues>();
  
  /**
   * The list of current restraints applied to this meshfree model, 
   * as indicated by the restraints combination that is being analyzed.
   */
  private final ArrayList<DiscreteValues> currentMeshfreeRestraints = new ArrayList<DiscreteValues>();
  
  /**
   * A key for the analysis model definition in the 
   * values of the half-edge data structure.
   */
  public static final String ANALYSIS_MODEL = "ANALYSIS_MODEL";
  
  /**
   * A key for the constitutive model definition in the 
   * values of the half-edge data structure.
   */
  public static final String CONSTITUTIVE_MODEL = "CONSTITUTIVE_MODEL";
  
  /**
   * A key for the material definition in the 
   * values of the half-edge data structure.
   */
  public static final String MATERIAL = "MATERIAL";
  
  /**
   * A key for the degeneration definition in the 
   * values of the half-edge data structure.
   */
  public static final String DEGENERATION = "DEGENERATION";
  
  /**
   * A key for the node definition in the values list 
   * of a vertex of the half-edge data structure.
   */
  public static final String NODE = "NODE";
  
  /**
   * Returns the data manager of this model.
   * @return the data manager of this model
   */
  public MeshfreeDataManager getDataManager() {
    return dataManager;
  }

  /**
   * Set the data manager of this model.
   * @param dataManager the data manager to set
   */
  public void setDataManager(MeshfreeDataManager dataManager) {
    this.dataManager = dataManager;
  }

  /**
   * Returns the strategy for the nodal distribution.
   * @return the strategy for the nodal distribution
   */
  public NodalDistributionStrategy getNodalDistributionStrategy() {
    return nodalDistributionStrategy;
  }

  /**
   * Set the strategy for the nodal distribution.
   * @param nodalDistribution the nodal distribution strategy to set
   */
  public void setNodalDistributionStrategy(NodalDistributionStrategy nodalDistribution) {
    this.nodalDistributionStrategy = nodalDistribution;
  }

  /**
   * Returns the input topology of the domain. 
   * @return the input topology of the domain
   */
  public HalfEdgeDataStructure getInputDomainTopology() {
    return inputDomainTopology;
  }

  /**
   * Set the input topology of the domain.
   * @param inputDomainTopology the input topology to set
   */
  public void setInputDomainTopology(HalfEdgeDataStructure inputDomainTopology) {
    this.inputDomainTopology = inputDomainTopology;
  }

//  /**
//   * Returns the input topology of the domain boundary.
//   * @return the input topology of the domain boundary
//   */
//  public Boundary getInputBoundaryTopology() {
//    return inputBoundaryTopology;
//  }

//  /**
//   * Set the input topology of the domain boundary.
//   * @param inputBoundaryTopology the input topology of the domain boundary to set
//   */
//  public void setInputBoundaryTopology(Boundary inputBoundaryTopology) {
//    this.inputBoundaryTopology = inputBoundaryTopology;
//  }

  /**
   * Returns the domain topology.
   * @return the domain topology
   */
  public HalfEdgeDataStructure getDomainTopology() {
    return domainTopology;
  }

  /**
   * Set the domain topology.
   * @param domainTopology the domain topology to set
   */
  public void setDomainTopology(HalfEdgeDataStructure domainTopology) {
    this.domainTopology = domainTopology;
  }
  
  /**
   * Returns the list of integration domains of this model.
   * @return the integration domains of this problem
   */
  public ArrayList<IntegrationDomain> getIntegrationDomains() {
    return integrationDomains;
  }

  /**
   * Set the list of integration domains of this model.
   * @param integrationDomains the integration domains to set
   */
  public void setIntegrationDomains(ArrayList<IntegrationDomain> integrationDomains) {
    this.integrationDomains = integrationDomains;
  }
  
  /**
   * Returns the integration domain associated to the informed label.
   * @param st the label of the integration domain
   * @return the integration domain associated to the indormed label
   */
  public IntegrationDomain getIntegrationDomain(String st) {
    ListIterator<IntegrationDomain> domains = this.getIntegrationDomains().listIterator();
    while (domains.hasNext()) {
      IntegrationDomain domain = domains.next();
      if (domain.getLabel().equals(st)) {
        return domain;
      }
    }
    return null;
  }
   
  /**
   * Add a quadrature domain to the integration domains list of this model.
   * @param qd the integration domain to be added to the model
   */
  public void addIntegrationDomain(IntegrationDomain qd) {
    this.integrationDomains.add(qd);
  }

//  /**
//   * Returns the boundary integration domains of this model.
//   * @return the boundary integration domains
//   */
//  public ArrayList<IntegrationDomain> getBoundaryIntegrationDomains() {
//    return boundaryIntegrationDomains;
//  }
//
//  /**
//   * Set the boundary integration domains of this model.
//   * @param boundaryIntegrationDomains the boundary integration domains to set
//   */
//  public void setBoundaryIntegrationDomains(ArrayList<IntegrationDomain> boundaryIntegrationDomains) {
//    this.boundaryIntegrationDomains = boundaryIntegrationDomains;
//  }
//  
//  /**
//   * Add an integration domain to the list of boundary integration 
//   * domains of this model.
//   * @param id the integration domain to add
//   */
//  public void addBoundaryIntegrationDomain(IntegrationDomain id) {
//    this.boundaryIntegrationDomains.add(id);
//  }

//  /**
//   * Returns the list of integration domains interested by 
//   * natural boundary conditions. 
//   * @return the list of integration domains interested by natural boundary conditions
//   */
//  public ArrayList<IntegrationDomain> getNaturalIntegrationDomains() {
//    return naturalIntegrationDomains;
//  }
//
//  /**
//   * Set the list of integration domains interested by natural boundary conditions.
//   * @param naturalIntegrationDomains the list to set
//   */
//  public void setNaturalIntegrationDomains(ArrayList<IntegrationDomain> naturalIntegrationDomains) {
//    this.naturalIntegrationDomains = naturalIntegrationDomains;
//  }
//  
//  /**
//   * Add an integration domain to the list of integration domains interested 
//   * by natural boundary conditions.
//   * @param intDom the integration domain to be added
//   */
//  public void addNaturalIntegrationDomain(IntegrationDomain intDom) {
//    this.naturalIntegrationDomains.add(intDom);
//  }
//
//  /**
//   * Returns the list of the integration domains placed on the 
//   * essential boundary of the problem.
//   * @return the list of integration domains placed on the essential boundary of the problem
//   */
//  public ArrayList<IntegrationDomain> getEssentialBoundaryIntegrationDomains() {
//    return essentialBoundaryIntegrationDomains;
//  }
//
//  /**
//   * Set the list of integration domains placed on the essential 
//   * boundary of the problem.
//   * @param essentialBoundaryIntegrationDomains the list of essential boundary integration 
//   *        domains to set
//   */
//  public void setEssentialBoundaryIntegrationDomains(ArrayList<IntegrationDomain> 
//        essentialBoundaryIntegrationDomains) {
//    this.essentialBoundaryIntegrationDomains = essentialBoundaryIntegrationDomains;
//  }
//  
//  /**
//   * Add an integration domain to the list of essential boundary integration 
//   * domains of this model.
//   * @param qd the integration domain to be added to the list of essential 
//   *        boundary integration domains
//   */
//  public void addEssentialBoundaryIntegrationDomain(IntegrationDomain qd) {
//    this.essentialBoundaryIntegrationDomains.add(qd);
//  }
//
//  /**
//   * Returns the list of the integration domains placed on the 
//   * natural boundary of the problem.
//   * @return the list of natural boundary integration domains
//   */
//  public ArrayList<IntegrationDomain> getNaturalBoundaryIntegrationDomains() {
//    return naturalBoundaryIntegrationDomains;
//  }
//
//  /**
//   * Set the list of integration domains places on the natural
//   * boundary of the problem.
//   * @param naturalBoundaryIntegrationDomains the natural boundary integation domains to set
//   */
//  public void setNaturalBoundaryIntegrationDomains(ArrayList<IntegrationDomain> 
//        naturalBoundaryIntegrationDomains) {
//    this.naturalBoundaryIntegrationDomains = naturalBoundaryIntegrationDomains;
//  }
//  
//  /**
//   * Add an integration domain to the list of natural boundary integration 
//   * domains of the model.
//   * @param intDom the integration domain to be added to the list of natural 
//   *        boundary integration domains
//   */
//  public void addNaturalBoundaryIntegrationDomain(IntegrationDomain intDom) {
//    this.naturalBoundaryIntegrationDomains.add(intDom);
//  }

  /**
   * Returns the scheme adopted for the support nodes selection.
   * @return the scheme for the support node selection
   */
  public SupportNodesStrategy getSupportNodesStrategy() {
    return supportNodesStrategy;
  }

  /**
   * Set the scheme adopted for the support nodes selection.
   * @param supportNodesSelectionScheme the scheme for the support nodes selection to set
   */
  public void setSupportNodesStrategy(SupportNodesStrategy supportNodesSelectionScheme) {
    this.supportNodesStrategy = supportNodesSelectionScheme;
  }

  /**
   * Return the shape function associated to this model.
   * @return the shape function associated to this model
   */
  public MeshfreeShape getShape() {
    return shape;
  }

  /**
   * Set the shape function associated to this model.
   * @param shape the shape to set
   */
  public void setShape(MeshfreeShape shape) {
    this.shape = shape;
  }

  /**
   * Returns the strategy adopted for the protected boundaries treatment.
   * @return the strategy adopted for the protected boundaries treatment
   */
  public String getProtectedBoundaryTreatment() {
    return protectedBoundaryTreatment;
  }

  /**
   * Set the strategy for the protected boundaries treatment.
   * @param protectedBoundaryTreatment the strategy for the protected boundaries treatment to set
   */
  public void setProtectedBoundaryTreatment(String protectedBoundaryTreatment) {
    this.protectedBoundaryTreatment = protectedBoundaryTreatment;
  }

  /**
   * Returns the object representing the selection strategy for the support nodes.
   * @return the object representing the selection strategy for the support nodes
   */
  public SupportNodesStrategy getSuppNodesSelectionStrategy() {
    return supportNodesStrategy;
  }

  /**
   * Set the object representing the selection strategy for the support nodes.
   * @param suppNodesSelectionStrategy the object representing the selection strategy to set
   */
  public void setSuppNodesSelectionStrategy(SupportNodesStrategy suppNodesSelectionStrategy) {
    this.supportNodesStrategy = suppNodesSelectionStrategy;
  }

  /**
   * Returns the list of loadings.
   * @return the list of loadings
   */
  public ArrayList<DiscreteValues> getMeshfreeLoadings() {
    return meshfreeLoadings;
  }
  
  /**
   * Returns the meshfree loadings associated to the informed label.
   * @param a the label which the searched meshfree loading is associated to
   * @return the meshfree loading associated to the informed label
   */
  public DiscreteValues getMeshFreeLoadings(String a) {
    
    DiscreteValues value;
    
    //Loop over the list of meshfree loadings
    ListIterator<DiscreteValues> values = this.meshfreeLoadings.listIterator();
    while (values.hasNext()) {
      value = values.next();
      if (value.getLabel().equals(a)) {
        return value;
      }
    }
    return null;
  }

//  /**
//   * Set the list of loadings.
//   * @param initialMfreeLoadings the list of loadings to set
//   */
//  public void setMeshfreeLoadings(ArrayList<Values> initialMfreeLoadings) {
//    this.meshfreeLoadings = initialMfreeLoadings;
//  }
  
  /**
   * Add a set of values to the list of loads of this meshfree model.
   * @param values the values to add to the list
   */
  public void addMeshfreeLoading(DiscreteValues values) {
    this.meshfreeLoadings.add(values);
  }

  /**
   * Returns the list of restraints.
   * @return the list of restraints
   */
  public ArrayList<DiscreteValues> getMeshfreeRestraints() {
    return meshfreeRestraints;
  }

//  /**
//   * Set the list of restraints.
//   * @param initialMfreeRestraints the list of restraints to set
//   */
//  public void setMeshfreeRestraints(ArrayList<Values> initialMfreeRestraints) {
//    this.meshfreeRestraints = initialMfreeRestraints;
//  }
  
  /**
   * Add a set of values to the list of restraints of this meshfree model.
   * @param values the values to be added to the list
   */
  public void addMeshfreeRestraint(DiscreteValues values) {
    this.meshfreeRestraints.add(values);
  }

  /**
   * Returns the list of current loadings of the model.
   * @return the list of current loadings of the model
   */
  public ArrayList<DiscreteValues> getCurrentMeshfreeLoadings() {
    return currentMeshfreeLoadings;
  }

//  /**
//   * Set the list of current loadings of the model.
//   * @param mfreeLoadings the list of current loadings to set
//   */
//  public void setCurrentMeshfreeLoadings(ArrayList<Values> mfreeLoadings) {
//    this.currentMeshfreeLoadings = mfreeLoadings;
//  }
  
  /**
   * Add a set of values to the list of current loadings of 
   * this meshfree model.
   * @param values the valus to be added to the list
   */
  public void addCurrentMeshfreeLoading(DiscreteValues values) {
    this.currentMeshfreeLoadings.add(values);
  }

  /**
   * Returns the list of restraints of the model.
   * @return the list of restraints
   */
  public ArrayList<DiscreteValues> getMfreeRestraints() {
    return currentMeshfreeRestraints;
  }

//  /**
//   * Set the list of restraints of the model.
//   * @param mfreeRestraints the list of restraints to set
//   */
//  public void setMfreeRestraints(ArrayList<Values> mfreeRestraints) {
//    this.currentMeshfreeRestraints = mfreeRestraints;
//  }
  
  /**
   * Add a set of values to the list of current restaints of this 
   * meshfree model.
   * @param values the values to be added to the list
   */
  public void addCurrentmeshfreeRestraint(DiscreteValues values) {
    this.currentMeshfreeRestraints.add(values);
  }

  @Override
  public void init() {
    // TODO Auto-generated method stub
    
    /*
     * Initialization of the data manager. This provides the nodes generation in 
     * the domain, as well as the integration domain creation, depending on the 
     * peculiar model.
     */
//    this.dataManager.generateDiscreteModel();
    
    this.initIntegrationDomains();
    
    this.initMeshfreeLoadings();
    
    this.findSupportDomains();
    
    this.computeShapeFunctions();

  }

  public void computeShapeFunctions() {
    // TODO Auto-generated method stub
    
  }

  /**
   * Initialization of the integration domains.
   */
  public void initIntegrationDomains() {
    ListIterator<IntegrationDomain> intDoms = this.integrationDomains.listIterator();
    while (intDoms.hasNext()) {
      intDoms.next().init();
    } 
  }
  
  /**
   * Initialization of the meshfree loadings.
   */
  public void initMeshfreeLoadings() {
    ListIterator<DiscreteValues> values = this.meshfreeLoadings.listIterator();
    while (values.hasNext()) {
      values.next().init();
    }
  }
  
  /**
   * Initialization of the meshfree restraints.
   */
  public void initMeshfreeRestraints() {
    ListIterator<DiscreteValues> values = this.meshfreeRestraints.listIterator();
    while (values.hasNext()) {
      values.next().init();
    }
  }
  
  /**
   * Set the support domains of this model.
   */
  public void findSupportDomains() {
    
    //Loop over the integration domains
    ListIterator<IntegrationDomain> intDoms = this.integrationDomains.listIterator();
    while (intDoms.hasNext()) {
      IntegrationDomain intDom = intDoms.next();
      //Loop over the integration cells of each integration domain
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      while (intCells.hasNext()) {
        IntegrationCell intCell = intCells.next();
        //Loop over the integration points of each integration cell
        ListIterator<Degeneration> dgs = intCell.getDegenerations().listIterator();
        while (dgs.hasNext()) {
          this.supportNodesStrategy.findSupportDomain(dgs.next(), this.domainTopology);
        }
      }
    }
    
    //Loop over the loadings
    ListIterator<DiscreteValues> loadings = this.meshfreeLoadings.listIterator();
    while (loadings.hasNext()) {
      //Loop over the domain values
      ListIterator<DiscreteDomainValue> values = loadings.next().getDomainValues();
      while (values.hasNext()) {
        //Loop over the integration points
        ListIterator<Degeneration> dgs = values.next().getIntegrationPoints().listIterator();
        while (dgs.hasNext()) {
          this.supportNodesStrategy.findSupportDomain(dgs.next(), this.domainTopology);
        }
      }
    }
    
  }
  
  @Override
  public void clean() {
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#cleanResults()
   */
  @Override
  public void cleanResults() {
    // TODO Auto-generated method stub

  }

  @Override
  public void update() throws Exception {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(this);
    
    //Update the integration domains
    ListIterator<IntegrationDomain> intDomains = this.getIntegrationDomains().listIterator();
    while (intDomains.hasNext()) {
      IntegrationDomain intDomain = intDomains.next();
      intDomain.update();
    }
  }

}
