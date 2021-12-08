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
import br.ufmg.dees.insane.analysismodel.NonLinearAnalysisModel;
import br.ufmg.dees.insane.analysismodel.nonlinear.MarguerrePlaneShell;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.shape.Colocation;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.util.ListIterator;

/**
 * A class defining a parametric non-linear flat shell problem driver for total Lagrangean formulation.
 * A class representing the technique of selective integration used to prevent the "locking" in the analysis of thin
 * plates
 * @author Danilo Bento Oliveira, Samuel Silva Penna
 * @since November 2019
 */
public class FlatShellCiNonLinearTl extends Parametric {
  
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
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();;
    IMatrix displacements = e.getCartesianNodalDisplacementsMatrix();
    IMatrix samplingPoints = ((Colocation) shape).samplingPoints(); 
    IMatrix c = this.matrixC(shape, samplingPoints, cartesianNodalCoordsMatrix);
    IMatrix bc = this.matrixBc(analysisModel, shape, samplingPoints, cartesianNodalCoordsMatrix);
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      IMatrix j = this.getJacobian(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix apt = ((Colocation) shape).getApt(naturalCoords, cartesianNodalCoordsMatrix);
      matrixB = this.modifyInternalVariableOperator(matrixB, this.getSubstituteMatrix(j, apt, c, bc), cartesianNodalCoordsMatrix);
      IMatrix matrixB1 = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix, displacements);
      matrixB1 = this.modifyInternalVariableOperator(matrixB1, this.getSubstituteMatrix(j, apt, c, bc), cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB1 = degeneration.internalVariableOperatorModifier(matrixB1); // CHECK
      matrixB.add(matrixB1);
      IMatrix matrixC = degeneration.mountCt();
      IMatrix k1 = new IMatrix(ndf, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      //IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      //stiffnessMatrix.mul(matrixT);
      //matrixT.transpose();
      //matrixT.mul(stiffnessMatrix);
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
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();;
    IMatrix displacements = e.getCartesianNodalDisplacementsMatrix();
    IMatrix samplingPoints = ((Colocation) shape).samplingPoints(); 
    IMatrix c = this.matrixC(shape, samplingPoints, cartesianNodalCoordsMatrix);
    IMatrix bc = this.matrixBc(analysisModel, shape, samplingPoints, cartesianNodalCoordsMatrix);
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      IMatrix j = this.getJacobian(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix apt = ((Colocation) shape).getApt(naturalCoords, cartesianNodalCoordsMatrix);
      matrixB = this.modifyInternalVariableOperator(matrixB, this.getSubstituteMatrix(j, apt, c, bc), cartesianNodalCoordsMatrix);
      IMatrix matrixB1 = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix, displacements);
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
      //IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      //stiffnessMatrix.mul(matrixT);
      //matrixT.transpose();
      //matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(stiffnessMatrix);
    }
    return finalStiffnessMatrix;
  }
  
  /**
   * Mounts the linear contribution to matrix incremental C.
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
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();;
    IMatrix displacements = e.getCartesianNodalDisplacementsMatrix();
    IMatrix samplingPoints = ((Colocation) shape).samplingPoints(); 
    IMatrix c = this.matrixC(shape, samplingPoints, cartesianNodalCoordsMatrix);
    IMatrix bc = this.matrixBc(analysisModel, shape, samplingPoints, cartesianNodalCoordsMatrix);
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      IMatrix j = this.getJacobian(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix apt = ((Colocation) shape).getApt(naturalCoords, cartesianNodalCoordsMatrix);
      matrixB = this.modifyInternalVariableOperator(matrixB, this.getSubstituteMatrix(j, apt, c, bc), cartesianNodalCoordsMatrix);
      IMatrix matrixB1 = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix, displacements);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB1 = degeneration.internalVariableOperatorModifier(matrixB1); // CHECK
      matrixB.add(matrixB1);
      IMatrix matrixC = degeneration.mountC();
      IMatrix k1 = new IMatrix(ndf, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      //IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      //stiffnessMatrix.mul(matrixT);
      //matrixT.transpose();
      //matrixT.mul(stiffnessMatrix);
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
      //IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      //stiffnessMatrix.mul(matrixT);
      //matrixT.transpose();
      //matrixT.mul(stiffnessMatrix);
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
    IMatrix samplingPoints = ((Colocation) shape).samplingPoints(); 
    IMatrix c = this.matrixC(shape, samplingPoints, cartesianNodalCoordsMatrix);
    IMatrix bc = this.matrixBc(analysisModel, shape, samplingPoints, cartesianNodalCoordsMatrix);
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      IMatrix j = this.getJacobian(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix apt = ((Colocation) shape).getApt(naturalCoords, cartesianNodalCoordsMatrix);
      matrixB = this.modifyInternalVariableOperator(matrixB, this.getSubstituteMatrix(j, apt, c, bc), cartesianNodalCoordsMatrix);
      IMatrix matrixB1 = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix, displacements);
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
      //IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      //matrixT.transpose();
      internalForce.add(f);
    }
    return internalForce;
  }

  /**
   * matrixC.
   * @param shp Shape
   * @param sp IMatrix
   * @param cn IMatrix
   * @return matrix c
   */
  private IMatrix matrixC(Shape shp, IMatrix sp, IMatrix cn) {
    IMatrix c = new IMatrix(2 * sp.getNumRow(), 2 * sp.getNumRow());
    IMatrix cl = this.getLocalCartesianNodalCoordsMatrix(cn);
    IMatrix jacobian = new IMatrix(2, 2);
    double[] samplingPoint = new double[2];
    int k = 0;
    for (int i = 0; i < sp.getNumRow(); i++) {
      jacobian.setZero();
      for (int j = 0; j < sp.getNumCol(); j++) {
        samplingPoint[j] = sp.getElement(i, j);
      }
      jacobian.mul(shp.getDerivedShapeFunction(samplingPoint, cl), cl);
      for (int j = 0; j < jacobian.getNumRow(); j++) {
        for (int k1 = 0; k1 < jacobian.getNumCol(); k1++) {
          c.setElement(j + k, k1 + k, jacobian.getElement(j, k1));
        }
      }
      k = k + 2;
    }
    return c;
  }

  public IMatrix getLocalCartesianNodalCoordsMatrix(IMatrix cn) {
    int nNos = cn.getNumRow();
    IMatrix r = this.getRotationMatrix(cn);
    IMatrix localCoords = new IMatrix(nNos, 2);
    for (int i = 0; i < nNos; i++) {
      IVector gc = new IVector(3);
      cn.getRow(i, gc);
      IVector lc = new IVector(3);
      lc.mul(r, gc);
      localCoords.setElement(i, 0, lc.getElement(0));
      localCoords.setElement(i, 1, lc.getElement(1));
    }
    return localCoords;
  }

  /**
   * Returns the rotation matrix for a frame in the space.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  private IMatrix getRotationMatrix(IMatrix cN) {
    int i = 0;
    int j = 1;
    int m = cN.getNumRow() - 1;
    double xi = cN.getElement(i, 0);
    double yi = cN.getElement(i, 1);
    double zi = cN.getElement(i, 2);
    double xj = cN.getElement(j, 0);
    double yj = cN.getElement(j, 1);
    double zj = cN.getElement(j, 2);
    double xm = cN.getElement(m, 0);
    double ym = cN.getElement(m, 1);
    double zm = cN.getElement(m, 2);

    // Calculates the direction cosines of the z local axis
    double xim = xm - xi;
    double yim = ym - yi;
    double zim = zm - zi;
    double xij = xj - xi;
    double yij = yj - yi;
    double zij = zj - zi;
    double lzx = yij * zim - zij * yim;
    double lzy = xim * zij - zim * xij;
    double lzz = xij * yim - yij * xim;
    double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
    lzx = lzx / dz;
    lzy = lzy / dz;
    lzz = lzz / dz;

    double lxx = 0.0;
    double lxy = 0.0;
    double lxz = 0.0;
    double lyx = 0.0;
    double lyy = 0.0;
    double lyz = 0.0;

    // Calculates the direction cosines of the x local axis
    if (lzx == 0.0 && lzy == 0) {
      lxx = 1.0;
      lxy = 0.0;
      lxz = 0.0;
    } else {
      lxx = -1.0 / Math.sqrt(1.0 + (lzx / lzy) * (lzx / lzy));
      lxy = 1.0 / Math.sqrt(1.0 + (lzy / lzx) * (lzy / lzx));
      lxz = 0.0;
    }

    // Calculates the direction cosines of the y local axis
    if (lzx == 0.0 && lzy == 0) {
      lyx = 0.0;
      lyy = 1.0;
      lyz = 0.0;
    } else {
      lyx = -lxy * lzz;
      lyy = lzz * lxx;
      lyz = lzx * lxy - lzy * lxx;
      double dy = Math.sqrt(lyx * lyx + lyy * lyy + lyz * lyz);
      lyx = lyx / dy;
      lyy = lyy / dy;
      lyz = lyz / dy;
    }

    IMatrix l = new IMatrix(3, 3);
    l.setElement(0, 0, lxx);
    l.setElement(0, 1, lxy);
    l.setElement(0, 2, lxz);
    l.setElement(1, 0, lyx);
    l.setElement(1, 1, lyy);
    l.setElement(1, 2, lyz);
    l.setElement(2, 0, lzx);
    l.setElement(2, 1, lzy);
    l.setElement(2, 2, lzz);

    return l;
  }
  
  /**
   * matrixBc.
   * @param am AnalysisModel
   * @param shp Shape
   * @param sp IMatrix
   * @param cn IMatrix
   * @return matrix bc
   */
  private IMatrix matrixBc(AnalysisModel am, Shape shp, IMatrix sp, IMatrix cn) {
    IMatrix bc = new IMatrix(2 * sp.getNumRow(), cn.getNumRow() * 3);
    double[] samplingPoint = new double[2];
    int k = 0;
    for (int i = 0; i < sp.getNumRow(); i++) {
      for (int j = 0; j < sp.getNumCol(); j++) {
        samplingPoint[j] = sp.getElement(i, j);
      }
      IMatrix bc1 = this.getInternalVariableOperatorShear(
          am.getInternalVariablesOperator(shp.getDerivedShapeFunction(samplingPoint, cn), shp.getSecondDerivedShapeFunction(samplingPoint, cn), shp.getShapeFunction(samplingPoint, cn), cn));
      for (int j = 0; j < bc1.getNumRow(); j++) {
        for (int k1 = 0; k1 < cn.getNumRow(); k1++) {
          bc.setElement(j + k, 3 * k1,     bc1.getElement(j, 5 * k1 + 2));
          bc.setElement(j + k, 3 * k1 + 1, bc1.getElement(j, 5 * k1 + 3));
          bc.setElement(j + k, 3 * k1 + 2, bc1.getElement(j, 5 * k1 + 4));
        }
      }
      k = k + 2;
    }
    return bc;
  }

  /**
   * Mounts the internal variable operator shear matrix (BS).
   * @param b matrix complete 5 x 5.
   * @return bShear matrix, part of B matrix complete relative the shear.
   */
  private IMatrix getInternalVariableOperatorShear(IMatrix b) {
    IMatrix bShear = new IMatrix(2, b.getNumCol());
    for (int i = 0; i < b.getNumCol(); i++) {
      bShear.setElement(0, i, b.getElement(6, i));
      bShear.setElement(1, i, b.getElement(7, i));
    }
    return bShear;
  }

  /**
   * getSubstituteMatrix.
   * @param j IMatrix
   * @param apt IMatrix
   * @param c IMatrix
   * @param bc IMatrix
   * @return substituteMatrix
   */
  private IMatrix getSubstituteMatrix(IMatrix j, IMatrix apt, IMatrix c, IMatrix bc) {
    IMatrix aux1 = new IMatrix(2, apt.getNumCol());
    IMatrix aux2 = new IMatrix(2, c.getNumCol());
    IMatrix invJ = new IMatrix(j.getNumRow(), j.getNumCol());

    invJ = j.pseudoInverse();
    aux1.mul(invJ, apt);
    aux2.mul(aux1, c);
    IMatrix bc1 = new IMatrix(2, bc.getNumCol());
    bc1.mul(aux2, bc);

    return bc1;
  }

  /**
   * modifyInternalVariableOperator.
   * @param b IMatrix
   * @param bs IMatrix
   * @return modified internal variable operator
   */
  private IMatrix modifyInternalVariableOperator(IMatrix b, IMatrix bs, IMatrix cN) {
    IMatrix b1 = new IMatrix(b.getNumRow(), b.getNumCol());
    
    int contM = 0;
    int contF = 0;
    for (int i = 0; i < cN.getNumRow(); i++) {
      b.copySubMatrix(0, contM, b.getNumRow() - bs.getNumRow(), 5, 0, contM, b1);
      bs.copySubMatrix(0, contF, bs.getNumRow(), 3, b.getNumRow() - bs.getNumRow(), contM + 2, b1);

      contM = contM + 5;
      contF = contF + 3;
    }

    return b1;
  }
  
  private IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix cl = this.getLocalCartesianNodalCoordsMatrix(cN);
    IMatrix jacobian = new IMatrix(2, 2);
    jacobian.mul(dl, cl);
    return jacobian;
  }
  
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof MarguerrePlaneShell) {
      return true;
    }
    return false;
  }

}
