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
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.shape.Colocation;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ListIterator;

/**
 * A class representing the technique of selective integration used to prevent
 * the "locking" in the analysis of thin plates of Reissner-Mindlin.
 *
 * @author Samir Silva
 * @since 20/07/2006
 */
public class RMThinPlateSubstituteShearStrain extends Parametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "RMThinPlateSubstituteShearStrain";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = ((ParametricElement) e).getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    IMatrix samplingPoints = ((Colocation) shape).samplingPoints();
    IMatrix c = this.c(shape, samplingPoints, cartesianNodalCoordsMatrix);
    IMatrix bc = this.bc(analysisModel, shape, samplingPoints, cartesianNodalCoordsMatrix);
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction,
          secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      IMatrix j = new IMatrix(2, 2);
      j.mul(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix apt = ((Colocation) shape).getAPT(naturalCoords, cartesianNodalCoordsMatrix);
      matrixB = this.modifyInternalVariableOperator(matrixB,
          this.getSubstituteMatrix(j, apt, c, bc));
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.mul(matrixT);
      IMatrix matrixC = degeneration.mountC();
      IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      finalStiffnessMatrix.add(stiffnessMatrix);
    }
    return (finalStiffnessMatrix);
  }

  /**
   * 
   * @param shp Shape
   * @param sp IMatrix
   * @param cn IMatrix
   * @return matrix c
   */
  private IMatrix c(Shape shp, IMatrix sp, IMatrix cn) {
    IMatrix c = new IMatrix(2 * sp.getNumRow(), 2 * sp.getNumRow());
    IMatrix jacobian = new IMatrix(2, 2);
    double[] samplingPoint = new double[2];
    int k = 0;
    for (int i = 0; i < sp.getNumRow(); i++) {
      jacobian.setZero();
      for (int j = 0; j < sp.getNumCol(); j++) {
        samplingPoint[j] = sp.getElement(i, j);
      }
      jacobian.mul(shp.getDerivedShapeFunction(samplingPoint, cn), cn);
      for (int j = 0; j < jacobian.getNumRow(); j++) {
        for (int k1 = 0; k1 < jacobian.getNumCol(); k1++) {
          c.setElement(j + k, k1 + k, jacobian.getElement(j, k1));
        }
      }
      k = k + 2;
    }
    return c;
  }

  /**
   * 
   * @param am AnalysisModel
   * @param shp Shape
   * @param sp IMatrix
   * @param cn IMatrix
   * @return matrix bc
   */
  private IMatrix bc(AnalysisModel am, Shape shp, IMatrix sp, IMatrix cn) {
    IMatrix bc = new IMatrix(2 * sp.getNumRow(), cn.getNumRow() * 3);
    double[] samplingPoint = new double[2];
    int k = 0;
    for (int i = 0; i < sp.getNumRow(); i++) {
      for (int j = 0; j < sp.getNumCol(); j++) {
        samplingPoint[j] = sp.getElement(i, j);
      }
      IMatrix bc1 = this.getInternalVariableOperatorShear(
          am.getInternalVariablesOperator(shp.getDerivedShapeFunction(samplingPoint, cn),
              shp.getSecondDerivedShapeFunction(samplingPoint, cn),
              shp.getShapeFunction(samplingPoint, cn), cn));
      for (int j = 0; j < bc1.getNumRow(); j++) {
        for (int k1 = 0; k1 < bc1.getNumCol(); k1++) {
          bc.setElement(j + k, k1, bc1.getElement(j, k1));
        }
      }
      k = k + 2;
    }
    return bc;
  }

  /**
   * Mounts the internal variable operator shear matrix (BS).
   * 
   * @param b matrix complete 5 x 5.
   * @return bShear matrix, part of B matrix complete relative the shear.
   */
  private IMatrix getInternalVariableOperatorShear(IMatrix b) {
    IMatrix bShear = new IMatrix(2, b.getNumCol());
    for (int i = 0; i < b.getNumCol(); i++) {
      bShear.setElement(0, i, b.getElement(3, i));
      bShear.setElement(1, i, b.getElement(4, i));
    }
    return bShear;
  }

  /**
   * 
   * @param j IMatrix
   * @param apt IMatrix
   * @param c IMatrix
   * @param bc IMatrix
   * @return substituteMatrix
   */
  private IMatrix getSubstituteMatrix(IMatrix j, IMatrix apt, IMatrix c, IMatrix bc) {
    IMatrix bc1 = new IMatrix(2, bc.getNumCol());
    IMatrix aux1 = new IMatrix(2, apt.getNumCol());
    IMatrix aux2 = new IMatrix(2, c.getNumCol());
    IMatrix invJ = new IMatrix(j.getNumRow(), j.getNumCol());

    invJ = j.pseudoInverse();
    aux1.mul(invJ, apt);
    aux2.mul(aux1, c);
    bc1.mul(aux2, bc);

    return bc1;
  }

  /**
   * 
   * @param b IMatrix
   * @param bs IMatrix
   * @return modified internal variable operator
   */
  private IMatrix modifyInternalVariableOperator(IMatrix b, IMatrix bs) {
    IMatrix b1 = new IMatrix(b.getNumRow(), b.getNumCol());
    for (int i = 0; i < b.getNumCol(); i++) {
      b1.setElement(0, i, b.getElement(0, i));
      b1.setElement(1, i, b.getElement(1, i));
      b1.setElement(2, i, b.getElement(2, i));
      b1.setElement(3, i, bs.getElement(0, i));
      b1.setElement(4, i, bs.getElement(1, i));
    }

    return b1;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof ReissnerMindlinPlate) {
      return true;
    }
    return false;
  }

}
