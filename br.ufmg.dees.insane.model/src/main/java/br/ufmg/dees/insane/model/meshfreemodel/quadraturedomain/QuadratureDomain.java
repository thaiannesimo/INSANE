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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing a quadrature (or integration) domain 
 * for a meshfree model. The main characteristic of a quadrature 
 * domain is to contain a set of integration points. 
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
   * The list of degenerations (i.e., integration points) of this 
   * quadrature domain.
   */
  private ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
  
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
   * Add a degeneration to this quadrature domain, cloned from the model.
   * @param dg the degeneration to be cloned from the model
   */
  public abstract void addDegeneration(Degeneration dg);
  
  /**
   * Returns the degenerations list.
   * @return the degenerations
   */
  public ArrayList<Degeneration> getDegenerations() {
    return degenerations;
  }

  /**
   * Set the degenerations list.
   * @param degenerations the degenerations to set
   */
  public void setDegenerations(ArrayList<Degeneration> degenerations) {
    this.degenerations = degenerations;
  }
  
  /**
   * Inits the degenerations of this quadrature domain.
   */
  public abstract void initDegenerations();
  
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
  
  /**
   * Returns the Jacobian of the transformation of 
   * this quadrature domain.
   * @return the Jacobian
   */
  public abstract double getJacobianTransformation();
  
  /**
   * Returns the integration factor associated to the coordinate system. 
   * The default value is 1.0; in case of area coordinates for triangular 
   * domains it will be 1/2,  while for volume coordinates in tetrahedral 
   * domains it will be 1/6.
   * @return the integration factor associated to the coordinates system
   */
  public double getCoordIntegrationFactor() {
    return 1.0;
  }

  /**
   * Returns the cartesian coordinates of the vertices of this quadrature 
   * domain, evaluated in the local coordinates system of the quadrature domain.
   * @return the cartesian local coordinates of the vertices of this quadrature domain
   */
  public IMatrix getLocalCartesianVerticesCoordsMatrix() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Returns the cartesian coordinates of the vertices of this quadrature 
   * domain, evaluated in the global coordinates system of the model.
   * @return the cartesian coordinates of the vertices of this quadrature domain
   */
  public IMatrix getGlobalCartesianVerticesCoordsMatrix() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Return the transformation matrix of this quadrature domain, between local 
   * and global coordinates systems.
   * @return the transformation matrix of this quadrature domain
   */
  public IMatrix getTransformationMatrix() {
    // TODO Auto-generated method stub
    return null;
  }

}
