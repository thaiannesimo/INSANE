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

package br.ufmg.dees.insane.model.meshfreemodel.quadraturedomain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing a quadrature (or integration) domain for a meshfree model. 
 * The main characteristic of a quadrature domain is to contain a set of integration 
 * points. A quadrature domain is composed by a list of integration cells, i.e., 
 * instances of the class IntegrationCell. Each integration point is associated to 
 * an integration cell. This list is necessary for MLPG and PIM quadrature domain, 
 * which, in general, are not as simple as the ones of the EFG method. 
 * Due to accuracy reasons, the quadrature domains of an MLPG model are further 
 * divided in sub-domains, each one containing its own integration points. 
 * In two-dimensional PIM models, each quadrature domain is composed by a set 
 * of segments which the numerical integration is performed on. Three-dimensional 
 * PIM quadrature domains are instead composed by a set of surfaces. 
 * The simplest approach is for EFG models, where each quadrature domain is composed 
 * by a single integration cell. 
 * 
 * @author Lapo Gori
 * @since february 2017
 *
 */
public abstract class QuadratureDomain implements Serializable {


  private static final long serialVersionUID = 1L;
  
  /**
   * The label of this quadrature domain.
   */
  private String label;
  
  /**
   * The list of integration cells of this quadrature domain.
   */
  private ArrayList<IntegrationCell> integrationCells = new ArrayList<IntegrationCell>();
  
  /**
   * The list of degenerations (i.e., integration points) of this 
   * quadrature domain.
   */
//  private ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
  
  /**
   * Indicates if this quadrature domain is crossed by the 
   * boundary of the physical domain of the problem.
   */
  private boolean isCrossed;

  /**
   * The integration order of this quadrature domain. 
   * For  EFG models (or PIM based on global weak forms) it indicates the 
   * integration points in the cell. 
   * For MLPG models (or PIM based on local weak forms) it indicates the 
   * integration points inside each partition.
   * For PIM models based on weakened-weak forms it indicates the 
   * integration points on the sides of the polygonal domains 
   * or on the faces of the solid domains.
   */
  private int[] integrationOrder;
  
  
  /**
   * Returns the label of this quadrature domain.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the label of this quadrature domain.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the list of integration cells of this quadrature domain.
   * @return the list of integration cells of this quadrature domain
   */
  public ArrayList<IntegrationCell> getIntegrationCells() {
    return integrationCells;
  }

  /**
   * Set the list of integrations cells of this quadrature domain.
   * @param integrationCells the integrationCells to set
   */
  public void setIntegrationCells(ArrayList<IntegrationCell> integrationCells) {
    this.integrationCells = integrationCells;
  }
  
  /**
   * Add an integration cell to the list of integration cells of this 
   * quadrature domain.
   * @param intCell the cell to be added to the list
   */
  public void addIntegrationCell(IntegrationCell intCell) {
    this.integrationCells.add(intCell);
  }

  /**
   * Add a degeneration to this quadrature domain, cloned from the model.
   * @param dg the degeneration to be cloned from the model
   */
//  public abstract void addDegeneration(Degeneration dg);
  
  /**
   * Returns the degenerations list.
   * @return the degenerations
   */
//  public ArrayList<Degeneration> getDegenerations() {
//    return degenerations;
//  }

  /**
   * Set the degenerations list.
   * @param degenerations the degenerations to set
   */
//  public void setDegenerations(ArrayList<Degeneration> degenerations) {
//    this.degenerations = degenerations;
//  }
  
  /**
   * Inits the degenerations of this quadrature domain.
   */
  public void initDegenerations() {
    ListIterator<IntegrationCell> intCells = this.integrationCells.listIterator();
    IntegrationCell intCell;
    while (intCells.hasNext()) {
      intCell = intCells.next();
      intCell.initDegenerations(this.integrationOrder);
    }
  }
  
  /**
   * Inits this quadrature domain.
   */
  public void init() {
    //TODO
  }
  
  /**
   * Assigns the initial state of this quadrature domain.
   */
  public void assignInitialState(){
    //TODO
  }

  /**
   * Return the quadrature domain condition with respect 
   * to the boundary of the physical domain of the problem; true if the 
   * quadrature domain is crossed, false otherwise.
   * @return the isCrossed
   */
  public boolean isCrossed() {
    return isCrossed;
  }

  /**
   * Set the condition of this quadrature domain with respect 
   * to the boundary of the physical domain of the problem.
   * @param isCrossed the isCrossed to set
   */
  public void setCrossed(boolean isCrossed) {
    this.isCrossed = isCrossed;
  }

  /**
   * Set the integration order of this quadrature domain.
   * @return the integrationOrder
   */
  public int[] getIntegrationOrder() {
    return integrationOrder;
  }

  /**
   * Returns the integration order of this quadrature domain. 
   * @param integrationOrder the integrationOrder to set
   */
  public void setIntegrationOrder(int[] integrationOrder) {
    this.integrationOrder = integrationOrder;
  }
  
  

}
