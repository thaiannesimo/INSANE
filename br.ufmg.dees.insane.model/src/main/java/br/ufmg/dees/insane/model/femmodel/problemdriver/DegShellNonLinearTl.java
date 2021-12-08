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
import br.ufmg.dees.insane.analysismodel.FrameElmAnalysis;
import br.ufmg.dees.insane.analysismodel.NonLinearAnalysisModel;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.util.ListIterator;

/**
 * A class defining a parametric non-linear degenerated shell problem driver for total Lagrangean formulation.
 * @author Danilo Bento Oliveira, Samuel Silva Penna
 * @since May 2021
 */
public class DegShellNonLinearTl extends Parametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    IMatrix c = this.getLinearIncrementalC(e);
    IMatrix cNonLinear = this.getNonLinearIncrementalC(e);
    c.add(cNonLinear);
    return c;
  }
  
  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    IMatrix c = this.getLinearTotalC(e);
    IMatrix cNonLinear = this.getNonLinearIncrementalC(e);
    c.add(cNonLinear);
    return c;
  }
  
  @Override
  public IMatrix getC(Element e) throws Exception {
    IMatrix c = this.getLinearC(e);
    IMatrix cNonLinear = this.getNonLinearIncrementalC(e);
    c.add(cNonLinear);
    return c;
  }
  
  /**
   * Mounts the linear contribution to matrix incremental C.
   * Valid Tangent equilibrium.
   * @param e The element for which the matrix will be mounted
   * @return The linear contribution to matrix incremental C
   * @throws Exception An Exception can be thrown
   */
  private IMatrix getLinearIncrementalC(Element e) throws Exception {
    int ndf = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(ndf, ndf);
    IMatrix finalStiffnessMatrix = new IMatrix(ndf, ndf);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    IMatrix displacements = e.getCartesianNodalDisplacementsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB = matrixT.mul2(analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix));
      IMatrix matrixB1 = matrixT.mul2(analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix, displacements));
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB1 = degeneration.internalVariableOperatorModifier(matrixB1); // CHECK
      matrixB.add(matrixB1);
      IMatrix matrixC = degeneration.mountCt();;
      IMatrix k1 = new IMatrix(ndf, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      finalStiffnessMatrix.add(stiffnessMatrix);
    }
    return finalStiffnessMatrix;
  }
  
  /**
   * Mounts the linear contribution to matrix incremental C.
   * Valid Secant equilibrium.
   * @param e The element for which the matrix will be mounted
   * @return The linear contribution to matrix incremental C
   * @throws Exception An Exception can be thrown
   */
  private IMatrix getLinearTotalC(Element e) throws Exception {
    int ndf = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(ndf, ndf);
    IMatrix finalStiffnessMatrix = new IMatrix(ndf, ndf);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    IMatrix displacements = e.getCartesianNodalDisplacementsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB = matrixT.mul2(analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix));
      IMatrix matrixB1 = matrixT.mul2(analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix, displacements));
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB1 = degeneration.internalVariableOperatorModifier(matrixB1); // CHECK
      matrixB.add(matrixB1);
      IMatrix matrixC = degeneration.mountCs();
      IMatrix k1 = new IMatrix(ndf, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      finalStiffnessMatrix.add(stiffnessMatrix);
    }
    return finalStiffnessMatrix;
  }
  
  /**
   * Mounts the linear contribution to matrix incremental C
   * Valid Elastic equilibrium.
   * @param e The element for which the matrix will be mounted
   * @return The linear contribution to matrix incremental C
   * @throws Exception An Exception can be thrown
   */
  private IMatrix getLinearC(Element e) throws Exception {
    int ndf = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(ndf, ndf);
    IMatrix finalStiffnessMatrix = new IMatrix(ndf, ndf);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    IMatrix displacements = e.getCartesianNodalDisplacementsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB1 = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix, displacements);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB1 = degeneration.internalVariableOperatorModifier(matrixB1); // CHECK
      matrixB.add(matrixB1);
      IMatrix matrixC = degeneration.mountC();;
      IMatrix k1 = new IMatrix(ndf, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      finalStiffnessMatrix.add(stiffnessMatrix);
    }
    return finalStiffnessMatrix;
  }  

  /**
   * Mounts the non-linear contribution to matrix incremental C.
   * @param e The element for which the matrix will be mounted
   * @return The non-linear contribution to matrix incremental C
   * @throws Exception An Exception can be thrown
   */
  private IMatrix getNonLinearIncrementalC(Element e) throws Exception {
    int ndf = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(ndf, ndf);
    IMatrix finalStiffnessMatrix = new IMatrix(ndf, ndf);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = ((NonLinearAnalysisModel) analysisModel).getNonLinearInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.nonLinearInternalVariableOperatorModifier(matrixB);
      IMatrix matrixC = ((NonLinearAnalysisModel) analysisModel).getNonLinearDualInternalVariablesMatrix(((ParametricElement) e).getDegenerationPiolaDualInternalVariables(degeneration));
      IMatrix k1 = new IMatrix(ndf, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      finalStiffnessMatrix.add(stiffnessMatrix);
    }
    return finalStiffnessMatrix;
  }

  @Override
  public IVector getF(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    IMatrix displacements = e.getCartesianNodalDisplacementsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB = matrixT.mul2(analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix));
      IMatrix matrixB1 = matrixT.mul2(analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix, displacements));
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB1 = degeneration.internalVariableOperatorModifier(matrixB1); // CHECK
      matrixB.add(matrixB1);
      matrixB.transpose();
      IVector f = new IVector(numberOfDegreesOfFreedom);
      f.mul(matrixB, ((ParametricElement) e).getDegenerationPiolaDualInternalVariables(degeneration));
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double weight = degeneration.getRepresentation().getWeight();
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      internalForce.add(f);
    }
    return internalForce;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof FrameElmAnalysis || am instanceof Plane) {
      return true;
    }
    return false;
  }

}
