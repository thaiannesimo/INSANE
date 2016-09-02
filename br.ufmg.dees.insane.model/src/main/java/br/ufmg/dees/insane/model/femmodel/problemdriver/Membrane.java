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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ListIterator;

/**
 * Class representing a Membrane problem driver.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 23/03/2009
 */
public class Membrane extends Parametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "Membrane";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    int k = 0;
    int kCsi = 1;
    int kEta = 1;
    IMatrix stiffnessMatrixShear = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    int[] iO = ((ParametricElement) e).getIntegrationOrder();
    Representation representation = new Representation();
    IMatrix derivedShapeFunction = null;
    while (gns.hasNext()) {
      stiffnessMatrix.setZero();
      Degeneration degeneration = gns.next();
      if (k < Math.pow((Math.sqrt(e.getDegenerations().size()) - 1), 2)) {
        if (e instanceof Quadrilateral) {
          IntegrationPoint ip = new GaussPoint();
          for (int i = 0; i < kCsi; i++) {
            for (int j = 0; j < kEta; j++) {
              INaturalCoords nc = new INaturalCoords();
              nc.setCsi1(ip.getCoord((iO[0] - 2), i));
              nc.setCsi2(ip.getCoord((iO[0] - 2), j));
              representation.setNaturalcoords(nc);
              representation.setWeight(ip.getWeight((iO[0] - 2), i) * ip.getWeight((iO[0] - 2), j));
            }
          }
          kEta++;
        } else if (e instanceof Triangular) {
          IntegrationPoint ip = new GaussPoint();
          for (int i = 0; i < kCsi; i++) {
            INaturalCoords nc = new INaturalCoords();
            nc.setCsi1(ip.getCoord(iO[0] - 1, (3 * i)));
            nc.setCsi2(ip.getCoord(iO[0] - 1, (3 * i + 1)));
            representation.setNaturalcoords(nc);
            representation.setWeight(ip.getWeight(iO[0] - 1, i));
          }
        }
        if (kEta > Math.sqrt(e.getDegenerations().size()) - 1) {
          kEta = 1;
          kCsi++;
        }
        double[] naturalCoordsShear = representation.getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoordsShear,
            cartesianNodalCoordsMatrix);
        derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoordsShear,
            cartesianNodalCoordsMatrix);
        IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoordsShear,
            cartesianNodalCoordsMatrix);
        IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction,
            secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
        IMatrix matrixC = degeneration.mountC();
        IMatrix kS = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
        kS.mulTransposeLeft(matrixB, matrixC);
        stiffnessMatrixShear.mul(kS, matrixB);
        double weightShear = representation.getWeight();
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction,
            cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
            cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        stiffnessMatrixShear.setScale(weightShear * jac * intFactor * coeff);
        stiffnessMatrix.add(stiffnessMatrixShear);
      }
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      stiffnessMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(matrixT);
      k++;
    }
    return finalStiffnessMatrix;
  }

}
