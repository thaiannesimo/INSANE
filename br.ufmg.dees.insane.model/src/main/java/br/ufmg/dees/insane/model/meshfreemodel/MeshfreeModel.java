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

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SuppNodesSelectionStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.BoundaryTopology;

/**
 * A class representing a generic model for a meshfree method.
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class MeshfreeModel extends Model {

  /**
   * The list of quadrature domains of this model. It doesn't contains the 
   * quadrature domains of the boundary of the physical domain of the model. 
   */
  private ArrayList<IntegrationDomain> quadratureDomains = new ArrayList<IntegrationDomain>();
  
  /**
   * The list of quadrature domains placed on the essential boundary of the 
   * domain of the problem.
   */
  private ArrayList<IntegrationDomain> essentialBoundaryQuadratureDomains = 
      new ArrayList<IntegrationDomain>();
  
  /**
   * Indicates the scheme adopted for the suppor nodes selection stategy.
   */
  private String supportNodesSelectionScheme;
  
  /**
   * Indicates the strategy adopted for the protected boundaries treatment.
   */
  private String protectedBoundaryTreatment;
  
  /**
   * The selection strategy for the support nodes selection.
   */
  private SuppNodesSelectionStrategy suppNodesSelectionStrategy;
  
  /**
   * The topological structure of the boundary of the domain.
   */
  private BoundaryTopology boundaryTopology;
  
  /**
   * Returns the list of quadrature domains of this model.
   * @return the quadratureDomains
   */
  public ArrayList<IntegrationDomain> getQuadratureDomains() {
    return quadratureDomains;
  }

  /**
   * Set the list of quadrature domains of this model.
   * @param quadratureDomains the quadratureDomains to set
   */
  public void setQuadratureDomains(ArrayList<IntegrationDomain> quadratureDomains) {
    this.quadratureDomains = quadratureDomains;
  }
  
  /**
   * Add a quadrature domain to the quadrature domains list of this model.
   * @param qd the quadrature domain to be added to the model
   */
  public void addQuadratureDomain(IntegrationDomain qd) {
    this.quadratureDomains.add(qd);
  }

  /**
   * Returns the list of the quadrature domains placed on the 
   * essential boundary of the problem.
   * @return the list of quadrature domains placed on the essential boundary of the problem
   */
  public ArrayList<IntegrationDomain> getEssentialBoundaryQuadratureDomains() {
    return essentialBoundaryQuadratureDomains;
  }

  /**
   * Set the list of quadrature domains placed on the essential 
   * boundary of the problem.
   * @param essentialBoundaryQuadratureDomains the list of essential boundary quadrature 
   *        domains to set
   */
  public void setEssentialBoundaryQuadratureDomains(ArrayList<IntegrationDomain> 
        essentialBoundaryQuadratureDomains) {
    this.essentialBoundaryQuadratureDomains = essentialBoundaryQuadratureDomains;
  }
  
  /**
   * Add a quadrature domain to the list of essential boundary quadrature 
   * domains of this model.
   * @param qd the quadrature domain to be added to the list of essential 
   *        boundary quadrature domains
   */
  public void addEssentialBoundaryQuadratureDomain(IntegrationDomain qd) {
    this.essentialBoundaryQuadratureDomains.add(qd);
  }

  /**
   * Returns the scheme adopted for the support nodes selection.
   * @return the scheme for the support node selection
   */
  public String getSupportNodesSelectionScheme() {
    return supportNodesSelectionScheme;
  }

  /**
   * Set the scheme adopted for the support nodes selection.
   * @param supportNodesSelectionScheme the scheme for the support nodes selection to set
   */
  public void setSupportNodesSelectionScheme(String supportNodesSelectionScheme) {
    this.supportNodesSelectionScheme = supportNodesSelectionScheme;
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
  public SuppNodesSelectionStrategy getSuppNodesSelectionStrategy() {
    return suppNodesSelectionStrategy;
  }

  /**
   * Set the object representing the selection strategy for the support nodes.
   * @param suppNodesSelectionStrategy the object representing the selection strategy to set
   */
  public void setSuppNodesSelectionStrategy(SuppNodesSelectionStrategy suppNodesSelectionStrategy) {
    this.suppNodesSelectionStrategy = suppNodesSelectionStrategy;
  }

  /**
   * Returns the topological structure of the boundary of the domain.
   * @return the topological structure of the domain boundary
   */
  public BoundaryTopology getBoundaryTopology() {
    return boundaryTopology;
  }

  /**
   * Set the topological structure of the domain boundary.
   * @param boundaryTopology the topological structure to set
   */
  public void setBoundaryTopology(BoundaryTopology boundaryTopology) {
    this.boundaryTopology = boundaryTopology;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#init()
   */
  @Override
  public void init() {
    // TODO Auto-generated method stub

  }

  public void initSupportDomains() {
    
    //TODO
    
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#clean()
   */
  @Override
  public void clean() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#cleanResults()
   */
  @Override
  public void cleanResults() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#update()
   */
  @Override
  public void update() throws Exception {
    // TODO Auto-generated method stub

  }

}
