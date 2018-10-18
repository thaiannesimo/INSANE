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
package br.ufmg.dees.insane.model.femmodel.load;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.TemperatureDependable;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;


/**
 * A class to obtain the temperature dependent equivalent nodal values associated with a dual value prescribed in an element.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since October 2018
 */
public class TempDepIniStrainEquivNodalValue extends InitialStrainEquivalentNodalValue {

  /**
   * Constructor.
   * @param element The element that contains the prescribed dual value
   * @param load The dual value prescribed in the element
   */
  public TempDepIniStrainEquivNodalValue(Element element, ElementLoad load) {
    super(element, load);
  }

  /**
   * Calculates the minimum number of points integrate the stiffness matrix exactly.
   * @param e A parametric element.
   * @return The minimum number of Gauss points.
   */
  private int calculateIntegrationOrder(Shape shape, TemperatureDependable material) {    
    int shapeOrder = ((NaturalCoordsShape)shape).getMaxPolynomialOrder();    
    int constitutiveVariableOrder = material.getTemperatureDependenceIntegrationOrder();
    int integrandOrder = (shapeOrder-1) + (constitutiveVariableOrder * shapeOrder) + (shapeOrder + constitutiveVariableOrder * shapeOrder);
    int numberOfGaussPoints = (int) Math.ceil((integrandOrder + 1.0) / 2.0);
    return numberOfGaussPoints;
  }
  
  
  /**
   * Obtains the equivalent nodal values based on the integration of the internal variable operator matrix times the
   * constitutive matrix times the initial strain vector.
   * @return A vector with the Equivalent Nodal value
   * @throws Exception exception
   */
  public IVector getEquivalentNodalValues() {
    Element e = super.getElement();
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector feq = new IVector(numberOfDegreesOfFreedom);
    IVector feqActiveGaussPoint = new IVector(numberOfDegreesOfFreedom);
    feq.zero();
    feqActiveGaussPoint.zero();
    Shape shape = this.getElmLoad().getShape();    
    TemperatureDependable material = (TemperatureDependable)(e.getDegenerations().get(0).getMaterial());
    int numbGaussPoints = this.calculateIntegrationOrder(shape, material);   
    IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) shape).getIntegrationPointsNaturalCoords(numbGaussPoints);
    IVector integrationPointsWeights = ((NaturalCoordsShape) shape).getIntegrationPointsWeights(numbGaussPoints);
    AnalysisModel analysisModel = e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
      IVector elementShapeFunction = e.getShape().getShapeFunction(rst, cartesianNodalCoordsMatrix);
      IVector temperature = super.getLoadVector(naturalCoords);
      ((TemperatureDependable)material).setTemperature(temperature.getElement(0));
      IMatrix matrixB = super.getInternalVariableOperatorFunctionMatrix(rst);
      IMatrix matrixC;      
      try {
        matrixC = e.getDegenerations().get(0).mountC();
        IMatrix matrizBtransposeC = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
        matrizBtransposeC.mulTransposeLeft(matrixB, matrixC);
        // Calculate the initial strain at the active Gauss Point:
        IVector initialStrain = getInitrialStrainAtLoadNaturalCoordinate(naturalCoords);
        feqActiveGaussPoint.mul(matrizBtransposeC, initialStrain);
        double intFactor = analysisModel.getIntegrationFactor(elementShapeFunction, cartesianNodalCoordsMatrix, e.getDegenerations().get(0).getGeometricProperties());
        double jac = this.getTransformationFactor(naturalCoords); // The transformation factor between global and load natural system
        // if (e.getAnalysisModel() instanceof Axisymmetric) {
        // jac *= this.getAxisymmetricFactor(naturalCoords);
        // }
        if (e instanceof Tetrahedral) {
          jac = jac / 6.0;
        }
        feqActiveGaussPoint.scale(integrationPointsWeights.getElement(i) * jac * intFactor);
        feq.add(feqActiveGaussPoint);
      } catch (Exception e1) {
        // TODO Auto-generated catch block
        e1.printStackTrace();
      }
    }
    return (feq);
  }

  public double[] getLoadPointCartesianCoordinates(double[] loadNaturalCoords) {
    double[] cartesianCoordinates = this.getElementCartesianPointCoords(loadNaturalCoords);
    return cartesianCoordinates;
  }
  
}
