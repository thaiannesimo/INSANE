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

package br.ufmg.dees.insane.simulationmanager;

import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.NonLinearThermalIsotropicMaterial;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class PhysicallyNonLinearSimulationManager extends SimulationManager {

  @Override
  protected void init() {
    super.init();
    this.updateIntegrationOrderOnElements();
  }
  
  /**
   * Calculate the integration order for the elements and reinitialize them.
   */
  private void updateIntegrationOrderOnElements() {
    Iterator<Element> elementListIterator = this.model.getElementsList().iterator();
    while (elementListIterator.hasNext()) {
      Element aux = elementListIterator.next();
      int elemIntegrationOrder = this.calculateIntegrationOrder((ParametricElement) aux);
      this.setIntegrationOrderOnElement((ParametricElement) aux, elemIntegrationOrder);
      aux.resetDegenerationsList();
      aux.init();
      this.initConstitutiveVariables((ParametricElement) aux);
    }
  }
  
  /**
   * Initialize the constitutive variables into the elements' degenerations.
   */
  private void initConstitutiveVariables(ParametricElement e) {
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    Shape shape = e.getShape();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      degeneration.init();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IVector stateVariables = new IVector(e.getStateVariables());
      double tempAtGaussPoint = shapeFunction.dot(stateVariables);
      degeneration.getRepresentation().getConstitutiveVariables().put("TEMPERATURE", tempAtGaussPoint);
    }
    
  }
  
  /**
   * Reset the integration order vector into the element.
   * @param e A parametric element.
   * @param integrationOrder The number of Gauss points to be used.
   */
  private void setIntegrationOrderOnElement(ParametricElement e, int integrationOrder) {
    // Get the integration order vector    
    int[] actualIntegrationOrder = e.getIntegrationOrder();
    // Modify the integration order vector
    for (int i=0; i < actualIntegrationOrder.length ; i++) {
      if(actualIntegrationOrder[i] != 0){
        actualIntegrationOrder[i] = integrationOrder;
      }      
    }
  }
  
  /**
   * Calculates the minimum number of points integrate the stiffness matrix exactly.
   * @param e A parametric element.
   * @return The minimum number of Gauss points.
   */
  private int calculateIntegrationOrder(ParametricElement e) {
    //e.init();
    int shapeOrder = ((NaturalCoordsShape)(e.getShape())).getMaxPolynomialOrder();
    int constitutiveVariableOrder = ((NonLinearThermalIsotropicMaterial)(e.getDegenerations().get(0)).getMaterial()).getMaxPolinomialDegree();
    int integrandOrder = 2*shapeOrder + constitutiveVariableOrder;
    int numberOfGaussPoints = (int) Math.ceil((integrandOrder + 1.0) / 2.0);
    return numberOfGaussPoints;
  }

  @Override
  protected void mountIndependentVector() {
    // TODO Auto-generated method stub
    
  }

  @Override
  protected void applyStateVariableBoundaryCondition() {
    // TODO Auto-generated method stub
    
  }

  @Override
  protected void applyDualVariableBoundaryConditions() {
    // TODO Auto-generated method stub
    
  }

  @Override
  protected void startSolution() {
    // TODO Auto-generated method stub
    
  }
  
  

}
