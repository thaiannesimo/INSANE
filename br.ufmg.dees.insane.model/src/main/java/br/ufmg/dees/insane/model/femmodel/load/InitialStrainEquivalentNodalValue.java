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

import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class to obtain the equivalent nodal values associated with a dual value prescribed in an element.
 * @author Guilherme Botelho, Roque Pitangueira
 * @since May 2015
 * @see Element
 * @see ElementLoad
 */
public class InitialStrainEquivalentNodalValue extends EquivalentNodalValue {

  /**
   * Constructor.
   * @param element The element that contains the prescribed dual value
   * @param load The dual value prescribed in the element
   */
  public InitialStrainEquivalentNodalValue(Element element, ElementLoad load) {
    super(element, load);
  }

  /**
   * Obtains the equivalent nodal values based on the integration of the internal variable operator matrix times the
   * constitutive matrix times the initial strain vector.
   * This method assumes that the initial strain acts on the entire geometric domain of the finite element. Thus, the
   * load's geometric domain coincides with the element's geometric domain.
   * @return A vector with the Equivalent Nodal value
   * @throws Exception exception
   */
  public IVector getEquivalentNodalValues() {

    try {
      Element e = super.getElement();
      int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
      IVector feq = new IVector(numberOfDegreesOfFreedom);
      IVector feqActiveGaussPoint = new IVector(numberOfDegreesOfFreedom);
      feq.zero();
      feqActiveGaussPoint.zero();
      ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
      AnalysisModel analysisModel = e.getAnalysisModel();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix matrixT;
        if (analysisModel instanceof ContactPointPlane) {
          double angle = ((Bar) e).getOrientation();
          matrixT = ((ContactPointPlane) analysisModel).getTransformationMatrix(angle, cartesianNodalCoordsMatrix);
        } else {
          matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
        }
        IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
        matrixB = degeneration.internalVariableOperatorModifier(matrixB);
        matrixB.mul(matrixT);
        IMatrix matrixC = degeneration.mountCt();
        IMatrix matrizBtransposeC = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
        matrizBtransposeC.mulTransposeLeft(matrixB, matrixC);
        // Calculate the initial strain at the active Gauss Point:
        ElementInitialStrainLoad load = (ElementInitialStrainLoad)this.getElmLoad();
        IVector initialStrain = load.getInitialStrainAtElementNaturalCoordinate(naturalCoords, e, degeneration);
        feqActiveGaussPoint.mul(matrizBtransposeC, initialStrain);
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        feqActiveGaussPoint.scale(weight * jac * intFactor * coeff);
        feq.add(feqActiveGaussPoint);
      }
      return (feq);
    } catch (Exception e) {
      System.out.println("Error during initial strain equivalent nodal values calculation.");
      e.printStackTrace();
      return null;
    }
  }

}