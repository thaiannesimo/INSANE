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
import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * A class defining a mesh free parametric physically non-linear solid mech
 * problem driver.
 *
 * @author Roque Pitangueira, Ramon P Silva
 * @since May 2005, last modified October 2011
 */
public class MfreePhysicallyNonLinear extends MfreeParametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "MfreePhysicallyNonLinear";
  }

  /** {@inheritDoc} */
  @SuppressWarnings("unchecked")
  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix cellStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    // MfreeShape mfShape = e.getMfreeShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> sd = e.getSupportDomain();
    Element couplingElement = null;
    // Element couplingElement = ((QuadrilateralCell) e).getCouplingElement();
    // ArrayList<Element> elemList = ((QuadrilateralCell)
    // e).getCouplingElementsList();

    // TODO Number local equations here!
    // However, I should store this info away from the node data!!!!
    Iterator<MfreeNode> sdNodes = sd.iterator();
    ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());
    int eqn = 0;
    int k = 0;
    while (sdNodes.hasNext()) {
      MfreeNode node = sdNodes.next();
      int nDOF = node.getNumberOfDegreesOfFreedom();
      IntPointValues nodeEq = new IntPointValues();
      for (int j = 0; j < nDOF; j++) {
        nodeEq.addPointValue(eqn);
        eqn++;
      }
      cellEq.add(k, nodeEq);
      k++;
    }
    // TODO Number local equations

    // Loop over gauss points
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      // IMatrix secondDerivedShapeFunction =
      // shape.getSecondDerivedShapeFunction(naturalCoords,
      // cartesianNodalCoordsMatrix);
      // Find degeneration's Cartesian coordinates
      // IPoint3d xq = new
      // IPoint3d(e.getCartesianPointCoords(naturalCoords).toDoubleArray());
      // Find degeneration's support domain
      // ArrayList<MfreeNode> degsd = e.findPointSupportDomain(xq, sd);
      ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues()
          .get(Degeneration.SUPPORT_DOMAIN);
      couplingElement = (Element) degeneration.getMeshFreeValues()
          .get(Degeneration.COUPLING_ELEMENT);
      IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);

      // Finally, evaluates shape function and its derivatives
      // couplingElement = ((QuadrilateralCell) e).getElementContainingPoint(xq,
      // ((QuadrilateralCell) e).getCouplingElementsList());
      // IMatrix aux = mfShape.getShapeFunction(xq, degsd, couplingElement); //
      // aux to phi, dphi
      // IMatrix aux = mfShape.getShapeFunction(xq, degsd, ((QuadrilateralCell)
      // e).getCouplingElementsList()); // aux to phi, dphi
      IVector phi = new IVector(aux.getNumCol()); // shape function in global
                                                  // coordinates
      aux.getRow(0, phi);
      IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); // first
                                                                        // derivatives
                                                                        // of
                                                                        // phi
      aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
      // TODO I should have implemented the 2nd derivative
      // IMatrix matrixB =
      // analysisModel.getInternalVariablesOperator(derivedShapeFunction,
      // secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, null, phi,
          cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountCt();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);

      // Matrix B is already in global coordinates. There's no need to transform
      // it.
      // IMatrix matrixT =
      // analysisModel.getTransformationMatrix(derivedShapeFunction,
      // cartesianNodalCoordsMatrix);
      // stiffnessMatrix.mul(matrixT);
      // matrixT.transpose();
      // matrixT.mul(stiffnessMatrix);
      // finalStiffnessMatrix.add(matrixT);
      // finalStiffnessMatrix.add(stiffnessMatrix);

      // Loop over this cell's coupling elements
      if (couplingElement != null) {
        // Since couplingElement coincides with the integration cell, there is
        // no
        // need to map global to natural space. Use the
        // double[] elemNaturalCoords =
        // couplingElement.getNaturalCoords(xq).getCoords();
        double[] elemNaturalCoords = naturalCoords;

        // Check whether xq is inside element
        // No need anymore, since if it is a coupled element and coincides with
        // the integration cell,
        // then xq is already inside it.
        // boolean insideElement = true;
        // for (int i = 0; i < elemNaturalCoords.length; i++) {
        // insideElement = insideElement && (Math.abs(elemNaturalCoords[i]) <=
        // (1.0 + 1.0e-8));
        // // insideElement = insideElement && (Math.abs(elemNaturalCoords[i])
        // <= 1.0);
        // // insideElement = insideElement &&
        // (Math.abs(Math.abs(elemNaturalCoords[i]) - 1.0) <= 1.0e-16);
        // }

        // If xq is inside coupling element, then evaluate its contribution
        // if (insideElement) {
        Shape femShape = couplingElement.getShape();
        IMatrix elemCartesianNodalCoordsMatrix = couplingElement
            .getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femSecondDerivedShapeFunction = femShape
            .getSecondDerivedShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);

        // Evaluate B^T D B for fem
        AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
        IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
            femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
        femB = degeneration.internalVariableOperatorModifier(femB);
        // femB =
        // couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
        IMatrix femStiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
        IMatrix femMatrixB = new IMatrix(matrixB.getNumRow(), matrixB.getNumCol());
        // Maps matrix B from FEM to EFG
        int nodeDOF;
        for (int i = 0; i < couplingElement.getIncidence().size(); i++) {
          nodeDOF = couplingElement.getIncidence().get(i).getNumberOfDegreesOfFreedom();
          if (couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE)
              .getBooleanPointValue(0)) {
            int index = lookup(couplingElement.getIncidence().get(i).getLabel(), degsd);
            // Copy ...
            for (int n = 0; n < nodeDOF; n++) {
              for (int j = 0; j < femB.getNumRow(); j++) {
                femMatrixB.setElement(j, index * nodeDOF + n, femB.getElement(j, i * nodeDOF + n));
              }
            }
          }
        }

        // matrixC = degeneration.mountCt();
        IMatrix femK1 = new IMatrix(femMatrixB.getNumCol(), matrixC.getNumCol());
        femK1.mulTransposeLeft(femMatrixB, matrixC);
        femStiffnessMatrix.mul(femK1, femMatrixB);
        // Integration is over the cell, not over the element
        // weight = degeneration.getRepresentation().getWeight();
        // jac =
        // analysisModel.getJacobianTransformation(femDerivedShapeFunction,
        // elemCartesianNodalCoordsMatrix);
        // integrationFactor =
        // analysisModel.getIntegrationFactor(femShapeFunction,
        // elemCartesianNodalCoordsMatrix,
        // degeneration.getGeometricProperties());
        // coeff = elem.getElmCoefficient() * integrationFactor;
        femStiffnessMatrix.setScale(weight * jac * coeff);
        stiffnessMatrix.add(femStiffnessMatrix);

        // Matrix B is already in global coordinates. There's no need to
        // transform it.
        // IMatrix matrixT =
        // analysisModel.getTransformationMatrix(femDerivedShapeFunction,
        // elemCartesianNodalCoordsMatrix);
        // femStiffnessMatrix.mul(matrixT);
        // matrixT.transpose();
        // matrixT.mul(femStiffnessMatrix);
        // finalStiffnessMatrix.add(matrixT);
        // finalStiffnessMatrix.add(stiffnessMatrix);

        // Evaluate (B^T)_EFG D B_FEM
        IMatrix cplStiffnessMatrix = new IMatrix(matrixB.getNumCol(), femMatrixB.getNumCol());
        // IMatrix matrixC = degeneration.mountCt();
        IMatrix cplK1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
        cplK1.mulTransposeLeft(matrixB, matrixC);
        cplStiffnessMatrix.mul(cplK1, femMatrixB);
        // weight = degeneration.getRepresentation().getWeight();
        // jac =
        // analysisModel.getJacobianTransformation(femDerivedShapeFunction,
        // elemCartesianNodalCoordsMatrix);
        // integrationFactor =
        // analysisModel.getIntegrationFactor(femShapeFunction,
        // elemCartesianNodalCoordsMatrix,
        // degeneration.getGeometricProperties());
        // coeff = elem.getElmCoefficient() * integrationFactor;
        cplStiffnessMatrix.setScale(weight * jac * coeff);
        stiffnessMatrix.add(cplStiffnessMatrix);
        // cplStiffnessMatrix.transpose();
        stiffnessMatrix.add(cplStiffnessMatrix.transpose3());
        // } // end if inside
      } // end while

      // Each degeneration has a different number of mesh free nodes in its
      // supporting domain.
      // Thus, it is necessary to add each entry of 'stiffnessMatrix' to its
      // correct corresponding entry in the final cell stiffness matrix.
      // TODO this should be changed, since each node could have different DOF's
      // dgDOF should be accounted for by counting the nDOF of each node in
      // degsd list
      Iterator<MfreeNode> dgNodes = degsd.iterator();
      int dgDOF = e.getAnalysisModel().getNumberOfDOF(degsd.size());
      int[] degLocalEqn = new int[dgDOF];
      k = 0;
      int n = 0;

      while (dgNodes.hasNext()) {
        MfreeNode node = dgNodes.next();
        n = lookup(node.getLabel(), sd);
        int nDOF = node.getNumberOfDegreesOfFreedom();
        for (int i = 0; i < nDOF; i++) {
          degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
          k++;
        }
      }

      for (int i = 0; i < dgDOF; i++) {
        for (int j = 0; j < dgDOF; j++) {
          cellStiffnessMatrix.setElement(degLocalEqn[i], degLocalEqn[j],
              stiffnessMatrix.getElement(i, j));
        }
      }

      finalStiffnessMatrix.add(cellStiffnessMatrix);
      cellStiffnessMatrix.setZero();
    } // end while degeneration

    return (finalStiffnessMatrix);
  }

  /**
   * Lookup the index of a node which label equals key inside the list of this
   * cell supporting domain. Note: a binary search tree could be used. However,
   * this will be postponed.
   * 
   * @param key The label of a node.
   * @param cellSupport The target list on which the index is to be returned.
   * @return The index of a node with label 'key'.
   */
  public int lookup(String key, ArrayList<MfreeNode> cellSupport) {
    Iterator<MfreeNode> nodeIterator = cellSupport.iterator();
    int i = 0;
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
      if (node.getLabel().equalsIgnoreCase(key)) {
        return i;
      } else {
        i++;
      }
    }
    return -1;
  }

  /** {@inheritDoc} */
  @SuppressWarnings("unchecked")
  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix cellStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    // MfreeShape mfShape = e.getMfreeShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> sd = e.getSupportDomain();
    Element couplingElement = null;
    // Element couplingElement = ((QuadrilateralCell) e).getCouplingElement();
    // ArrayList<Element> elemList = ((QuadrilateralCell)
    // e).getCouplingElementsList();

    // TODO Number local equations here!
    // However, I should store this info away from the node data!!!!
    Iterator<MfreeNode> sdNodes = sd.iterator();
    ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());
    int eqn = 0;
    int k = 0;
    while (sdNodes.hasNext()) {
      MfreeNode node = sdNodes.next();
      int nDOF = node.getNumberOfDegreesOfFreedom();
      IntPointValues nodeEq = new IntPointValues();
      for (int j = 0; j < nDOF; j++) {
        nodeEq.addPointValue(eqn);
        eqn++;
      }
      cellEq.add(k, nodeEq);
      k++;
    }
    // TODO Number local equations

    // Loop over gauss points
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      // IMatrix secondDerivedShapeFunction =
      // shape.getSecondDerivedShapeFunction(naturalCoords,
      // cartesianNodalCoordsMatrix);
      // Find degeneration's Cartesian coordinates
      // IPoint3d xq = new
      // IPoint3d(e.getCartesianPointCoords(naturalCoords).toDoubleArray());
      // Find degeneration's support domain
      // ArrayList<MfreeNode> degsd = e.findPointSupportDomain(xq, sd);
      ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues()
          .get(Degeneration.SUPPORT_DOMAIN);
      couplingElement = (Element) degeneration.getMeshFreeValues()
          .get(Degeneration.COUPLING_ELEMENT);
      IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);

      // Finally, evaluates shape function and its derivatives
      // couplingElement = ((QuadrilateralCell) e).getElementContainingPoint(xq,
      // ((QuadrilateralCell) e).getCouplingElementsList());
      // IMatrix aux = mfShape.getShapeFunction(xq, degsd, couplingElement); //
      // aux to phi, dphi
      // IMatrix aux = mfShape.getShapeFunction(xq, degsd, ((QuadrilateralCell)
      // e).getCouplingElementsList()); // aux to phi, dphi
      IVector phi = new IVector(aux.getNumCol()); // shape function in global
                                                  // coordinates
      aux.getRow(0, phi);
      IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); // first
                                                                        // derivatives
                                                                        // of
                                                                        // phi
      aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
      // TODO I should have implemented the 2nd derivative
      // IMatrix matrixB =
      // analysisModel.getInternalVariablesOperator(derivedShapeFunction,
      // secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, null, phi,
          cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountCs();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);

      // Matrix B is already in global coordinates. There's no need to transform
      // it.
      // IMatrix matrixT =
      // analysisModel.getTransformationMatrix(derivedShapeFunction,
      // cartesianNodalCoordsMatrix);
      // stiffnessMatrix.mul(matrixT);
      // matrixT.transpose();
      // matrixT.mul(stiffnessMatrix);
      // finalStiffnessMatrix.add(matrixT);
      // finalStiffnessMatrix.add(stiffnessMatrix);

      // Loop over this cell's coupling elements
      if (couplingElement != null) {
        // Since couplingElement coincides with the integration cell, there is
        // no
        // need to map global to natural space. Use the
        // double[] elemNaturalCoords =
        // couplingElement.getNaturalCoords(xq).getCoords();
        double[] elemNaturalCoords = naturalCoords;

        // Check whether xq is inside element
        // No need anymore, since if it is a coupled element and coincides with
        // the integration cell,
        // then xq is already inside it.
        // boolean insideElement = true;
        // for (int i = 0; i < elemNaturalCoords.length; i++) {
        // insideElement = insideElement && (Math.abs(elemNaturalCoords[i]) <=
        // (1.0 + 1.0e-8));
        // // insideElement = insideElement && (Math.abs(elemNaturalCoords[i])
        // <= 1.0);
        // // insideElement = insideElement &&
        // (Math.abs(Math.abs(elemNaturalCoords[i]) - 1.0) <= 1.0e-16);
        // }

        // If xq is inside coupling element, then evaluate its contribution
        // if (insideElement) {
        Shape femShape = couplingElement.getShape();
        IMatrix elemCartesianNodalCoordsMatrix = couplingElement
            .getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femSecondDerivedShapeFunction = femShape
            .getSecondDerivedShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);

        // Evaluate B^T D B for fem
        AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
        IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
            femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
        femB = degeneration.internalVariableOperatorModifier(femB);
        // femB =
        // couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
        IMatrix femStiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
        IMatrix femMatrixB = new IMatrix(matrixB.getNumRow(), matrixB.getNumCol());
        // Maps matrix B from FEM to EFG
        int nodeDOF;
        for (int i = 0; i < couplingElement.getIncidence().size(); i++) {
          nodeDOF = couplingElement.getIncidence().get(i).getNumberOfDegreesOfFreedom();
          if (couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE)
              .getBooleanPointValue(0)) {
            int index = lookup(couplingElement.getIncidence().get(i).getLabel(), degsd);
            // Copy ...
            for (int n = 0; n < nodeDOF; n++) {
              for (int j = 0; j < femB.getNumRow(); j++) {
                femMatrixB.setElement(j, index * nodeDOF + n, femB.getElement(j, i * nodeDOF + n));
              }
            }
          }
        }

        // IMatrix matrixC = degeneration.mountC();
        IMatrix femK1 = new IMatrix(femMatrixB.getNumCol(), matrixC.getNumCol());
        femK1.mulTransposeLeft(femMatrixB, matrixC);
        femStiffnessMatrix.mul(femK1, femMatrixB);
        // Integration is over the cell, not over the element
        // weight = degeneration.getRepresentation().getWeight();
        // jac =
        // analysisModel.getJacobianTransformation(femDerivedShapeFunction,
        // elemCartesianNodalCoordsMatrix);
        // integrationFactor =
        // analysisModel.getIntegrationFactor(femShapeFunction,
        // elemCartesianNodalCoordsMatrix,
        // degeneration.getGeometricProperties());
        // coeff = elem.getElmCoefficient() * integrationFactor;
        femStiffnessMatrix.setScale(weight * jac * coeff);
        stiffnessMatrix.add(femStiffnessMatrix);

        // Matrix B is already in global coordinates. There's no need to
        // transform it.
        // IMatrix matrixT =
        // analysisModel.getTransformationMatrix(femDerivedShapeFunction,
        // elemCartesianNodalCoordsMatrix);
        // femStiffnessMatrix.mul(matrixT);
        // matrixT.transpose();
        // matrixT.mul(femStiffnessMatrix);
        // finalStiffnessMatrix.add(matrixT);
        // finalStiffnessMatrix.add(stiffnessMatrix);

        // Evaluate (B^T)_EFG D B_FEM
        IMatrix cplStiffnessMatrix = new IMatrix(matrixB.getNumCol(), femMatrixB.getNumCol());
        // IMatrix matrixC = degeneration.mountC();
        IMatrix cplK1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
        cplK1.mulTransposeLeft(matrixB, matrixC);
        cplStiffnessMatrix.mul(cplK1, femMatrixB);
        // weight = degeneration.getRepresentation().getWeight();
        // jac =
        // analysisModel.getJacobianTransformation(femDerivedShapeFunction,
        // elemCartesianNodalCoordsMatrix);
        // integrationFactor =
        // analysisModel.getIntegrationFactor(femShapeFunction,
        // elemCartesianNodalCoordsMatrix,
        // degeneration.getGeometricProperties());
        // coeff = elem.getElmCoefficient() * integrationFactor;
        cplStiffnessMatrix.setScale(weight * jac * coeff);
        stiffnessMatrix.add(cplStiffnessMatrix);
        // cplStiffnessMatrix.transpose();
        stiffnessMatrix.add(cplStiffnessMatrix.transpose3());
        // } // end if inside
      } // end while

      // Each degeneration has a different number of mesh free nodes in its
      // supporting domain.
      // Thus, it is necessary to add each entry of 'stiffnessMatrix' to its
      // correct corresponding entry in the final cell stiffness matrix.
      // TODO this should be changed, since each node could have different DOF's
      // dgDOF should be accounted for by counting the nDOF of each node in
      // degsd list
      Iterator<MfreeNode> dgNodes = degsd.iterator();
      int dgDOF = e.getAnalysisModel().getNumberOfDOF(degsd.size());
      int[] degLocalEqn = new int[dgDOF];
      k = 0;
      int n = 0;

      while (dgNodes.hasNext()) {
        MfreeNode node = dgNodes.next();
        n = lookup(node.getLabel(), sd);
        int nDOF = node.getNumberOfDegreesOfFreedom();
        for (int i = 0; i < nDOF; i++) {
          degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
          k++;
        }
      }

      for (int i = 0; i < dgDOF; i++) {
        for (int j = 0; j < dgDOF; j++) {
          cellStiffnessMatrix.setElement(degLocalEqn[i], degLocalEqn[j],
              stiffnessMatrix.getElement(i, j));
        }
      }

      finalStiffnessMatrix.add(cellStiffnessMatrix);
      cellStiffnessMatrix.setZero();
    } // end while degeneration

    return (finalStiffnessMatrix);
  }

  /** {@inheritDoc} */
  @SuppressWarnings("unchecked")
  @Override
  public IMatrix getIncrementalCnm(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix cellStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    // AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> sd = e.getSupportDomain();

    // Number local equations here!
    Iterator<MfreeNode> sdNodes = sd.iterator();
    ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());
    int eqn = 0;
    int k = 0;
    while (sdNodes.hasNext()) {
      MfreeNode node = sdNodes.next();
      int nDOF = node.getNumberOfDegreesOfFreedom();
      IntPointValues nodeEq = new IntPointValues();
      for (int j = 0; j < nDOF; j++) {
        nodeEq.addPointValue(eqn);
        eqn++;
      }
      cellEq.add(k, nodeEq);
      k++;
    }

    // Loop over gauss points
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      // IMatrix secondDerivedShapeFunction =
      // shape.getSecondDerivedShapeFunction(naturalCoords,
      // cartesianNodalCoordsMatrix);

      // Support domain of this degeneration
      ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues()
          .get(Degeneration.SUPPORT_DOMAIN);
      // aux to phi, dphi
      IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
      // shape function in global coordinates
      IVector phi = new IVector(aux.getNumCol());
      aux.getRow(0, phi);
      // first derivatives of phi
      IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
      aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
      // TODO I should have implemented the 2nd derivative

      IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, null, phi,
          cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);

      IMatrix nitscheSecTerm = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());

      IMatrix matrixC = degeneration.mountCt();
      IMatrix matrixCB = new IMatrix(matrixC.getNumRow(), matrixB.getNumCol());
      // C . B
      matrixCB.mul(matrixC, matrixB);
      // criando a matrix com n sendo o vetor ortogonal ja e transposta por
      // definicao
      IMatrix ort = getOrtogonalMatrix(e);
      // k1 = n^t . C . B
      IMatrix k1 = new IMatrix(ort.getNumRow(), matrixCB.getNumCol());
      k1.mul(ort, matrixCB);
      // Matriz das funcoes de forma N
      IMatrix stateVariableOperator = analysisModel.getStateVariablesOperator(dphi, phi,
          cartesianNodalCoordsMatrix);
      // Montagem do segundo termo Transpoe N e faz N^t(n^tDB)
      nitscheSecTerm.mul((stateVariableOperator.transpose3()), k1);

      // Termos da integração
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;

      // Realiza a integracao de contorno
      nitscheSecTerm.setScale(weight * jac * coeff);

      // Each degeneration has a different number of mesh free nodes in its
      // supporting domain.
      // Thus, it is necessary to add each entry of 'stiffnessMatrix' to its
      // correct corresponding entry in the final cell stiffness matrix.
      // TODO this should be changed, since each node could have different DOF's
      // dgDOF should be accounted for by counting the nDOF of each node in
      // degsd list

      // Assembler do Segundo termo local em coordenadas globais colocando na
      // finalStifenesMatrix as contribuicoes de cada celula
      Iterator<MfreeNode> dgNodes = degsd.iterator();
      int dgDOF = e.getAnalysisModel().getNumberOfDOF(degsd.size());
      int[] degLocalEqn = new int[dgDOF];
      k = 0;
      int n = 0;

      while (dgNodes.hasNext()) {
        MfreeNode node = dgNodes.next();
        n = lookup(node.getLabel(), sd);
        int nDOF = node.getNumberOfDegreesOfFreedom();
        for (int i = 0; i < nDOF; i++) {
          degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
          k++;
        }
      }

      for (int i = 0; i < dgDOF; i++) {
        for (int j = 0; j < dgDOF; j++) {
          cellStiffnessMatrix.setElement(degLocalEqn[i], degLocalEqn[j],
              (nitscheSecTerm.getElement(i, j) + nitscheSecTerm.getElement(j, i)));
        }
      }

      finalStiffnessMatrix.add(cellStiffnessMatrix);
      cellStiffnessMatrix.setZero();

    } // end while degeneration

    return (finalStiffnessMatrix);
  }

  /** {@inheritDoc} */
  @SuppressWarnings("unchecked")
  @Override
  public IMatrix getTotalCnm(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix cellStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    // AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> sd = e.getSupportDomain();

    // Number local equations here!
    Iterator<MfreeNode> sdNodes = sd.iterator();
    ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());
    int eqn = 0;
    int k = 0;
    while (sdNodes.hasNext()) {
      MfreeNode node = sdNodes.next();
      int nDOF = node.getNumberOfDegreesOfFreedom();
      IntPointValues nodeEq = new IntPointValues();
      for (int j = 0; j < nDOF; j++) {
        nodeEq.addPointValue(eqn);
        eqn++;
      }
      cellEq.add(k, nodeEq);
      k++;
    }

    // Loop over gauss points
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      // IMatrix secondDerivedShapeFunction =
      // shape.getSecondDerivedShapeFunction(naturalCoords,
      // cartesianNodalCoordsMatrix);

      // Support domain of this degeneration
      ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues()
          .get(Degeneration.SUPPORT_DOMAIN);
      // aux to phi, dphi
      IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
      // shape function in global coordinates
      IVector phi = new IVector(aux.getNumCol());
      aux.getRow(0, phi);
      // first derivatives of phi
      IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
      aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
      // TODO I should have implemented the 2nd derivative

      IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, null, phi,
          cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);

      IMatrix nitscheSecTerm = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());

      IMatrix matrixC = degeneration.mountCs();
      IMatrix matrixCB = new IMatrix(matrixC.getNumRow(), matrixB.getNumCol());
      // C . B
      matrixCB.mul(matrixC, matrixB);
      // criando a matrix com n sendo o vetor ortogonal ja e transposta por
      // definicao
      IMatrix ort = getOrtogonalMatrix(e);
      // k1 = n^t . C . B
      IMatrix k1 = new IMatrix(ort.getNumRow(), matrixCB.getNumCol());
      k1.mul(ort, matrixCB);
      // Matriz das funcoes de forma N
      IMatrix stateVariableOperator = analysisModel.getStateVariablesOperator(dphi, phi,
          cartesianNodalCoordsMatrix);
      // Montagem do segundo termo Transpoe N e faz N^t(n^tDB)
      nitscheSecTerm.mul((stateVariableOperator.transpose3()), k1);

      // Termos da integração
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;

      // Realiza a integracao de contorno
      nitscheSecTerm.setScale(weight * jac * coeff);

      // Each degeneration has a different number of mesh free nodes in its
      // supporting domain.
      // Thus, it is necessary to add each entry of 'stiffnessMatrix' to its
      // correct corresponding entry in the final cell stiffness matrix.
      // TODO this should be changed, since each node could have different DOF's
      // dgDOF should be accounted for by counting the nDOF of each node in
      // degsd list

      // Assembler do Segundo termo local em coordenadas globais colocando na
      // finalStifenesMatrix as contribuicoes de cada celula
      Iterator<MfreeNode> dgNodes = degsd.iterator();
      int dgDOF = e.getAnalysisModel().getNumberOfDOF(degsd.size());
      int[] degLocalEqn = new int[dgDOF];
      k = 0;
      int n = 0;

      while (dgNodes.hasNext()) {
        MfreeNode node = dgNodes.next();
        n = lookup(node.getLabel(), sd);
        int nDOF = node.getNumberOfDegreesOfFreedom();
        for (int i = 0; i < nDOF; i++) {
          degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
          k++;
        }
      }

      for (int i = 0; i < dgDOF; i++) {
        for (int j = 0; j < dgDOF; j++) {
          cellStiffnessMatrix.setElement(degLocalEqn[i], degLocalEqn[j],
              (nitscheSecTerm.getElement(i, j) + nitscheSecTerm.getElement(j, i)));
        }
      }

      finalStiffnessMatrix.add(cellStiffnessMatrix);
      cellStiffnessMatrix.setZero();

    } // end while degeneration

    return (finalStiffnessMatrix);
  }

  /** {@inheritDoc} */
  @SuppressWarnings("unchecked")
  @Override
  public IVector getIncrementalRNmComplementary(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector finalForce = new IVector(numberOfDegreesOfFreedom);
    IVector cellForceVector = new IVector(numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    // AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> sd = e.getSupportDomain();

    int nod = e.getShape().getNumberOfNodes();
    int d = analysisModel.getDominion();
    IMatrix prescribedX = new IMatrix(nod, d);
    for (int dir = 0; dir < d; ++dir) {
      for (int node = 0; node < nod; ++node) {
        Node n = e.getNode(node).getNode();
        if (n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir)) {
          prescribedX.addElement(node, dir,
              n.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(dir));
        } else {
          prescribedX.addElement(node, dir, 0.0);
        }
      }
    }
    // Number local equations here!
    Iterator<MfreeNode> sdNodes = sd.iterator();
    ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());
    int eqn = 0;
    int k = 0;
    while (sdNodes.hasNext()) {
      MfreeNode node = sdNodes.next();
      int nDOF = node.getNumberOfDegreesOfFreedom();
      IntPointValues nodeEq = new IntPointValues();
      for (int j = 0; j < nDOF; j++) {
        nodeEq.addPointValue(eqn);
        eqn++;
      }
      cellEq.add(k, nodeEq);
      k++;
    }

    // Loop over gauss points
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      // IMatrix secondDerivedShapeFunction =
      // shape.getSecondDerivedShapeFunction(naturalCoords,
      // cartesianNodalCoordsMatrix);

      // Support domain of this degeneration
      ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues()
          .get(Degeneration.SUPPORT_DOMAIN);
      // aux to phi, dphi
      IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
      // shape function in global coordinates
      IVector phi = new IVector(aux.getNumCol());
      aux.getRow(0, phi);
      // first derivatives of phi
      IVector prescribedStateVariable = new IVector(analysisModel.getDominion());
      prescribedStateVariable.mult(shapeFunction, prescribedX);
      IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
      aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
      // TODO I should have implemented the 2nd derivative

      IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, null, phi,
          cartesianNodalCoordsMatrix); // rps
      matrixB = degeneration.internalVariableOperatorModifier(matrixB); // rps
      IMatrix matrixC = degeneration.mountCt();
      IMatrix matrixCB = new IMatrix(matrixC.getNumRow(), matrixB.getNumCol());
      // C . B
      matrixCB.mul(matrixC, matrixB);
      // criando a matrix com n sendo o vetor ortogonal ja e transposta por
      // definicao
      IMatrix ort = getOrtogonalMatrix(e);
      // k1 = n^t . C . B
      IMatrix k1 = new IMatrix(ort.getNumRow(), matrixCB.getNumCol());
      k1.mul(ort, matrixCB);
      k1.transpose();
      IVector force = new IVector(k1.getNumRow());
      force.mul(k1, prescribedStateVariable);

      // Termos da integracao
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;

      // Realiza a integracao de contorno
      force.scale(weight * jac * coeff);

      Iterator<MfreeNode> dgNodes = degsd.iterator();
      int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
      int[] degLocalEqn = new int[dgDOF];
      k = 0;
      int n = 0;

      while (dgNodes.hasNext()) {
        // Faz as interacoes em cada incidencia da celula, talvez deveria ser
        // pelo dominio de suporte
        MfreeNode node = dgNodes.next();
        n = lookup(node.getLabel(), sd);
        int nDOF = node.getNumberOfDegreesOfFreedom();
        for (int i = 0; i < nDOF; i++) {
          degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
          k++;
        }
      }

      for (int i = 0; i < dgDOF; i++) {
        cellForceVector.setElement(degLocalEqn[i], force.getElement(i));
      }

      finalForce.add(cellForceVector);
      cellForceVector.zero();
    }

    return finalForce;
  }

  /** {@inheritDoc} */
  @SuppressWarnings("unchecked")
  @Override
  public IVector getTotalRNmComplementary(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector finalForce = new IVector(numberOfDegreesOfFreedom);
    IVector cellForceVector = new IVector(numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    // AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> sd = e.getSupportDomain();

    int nod = e.getShape().getNumberOfNodes();
    int d = analysisModel.getDominion();
    IMatrix prescribedX = new IMatrix(nod, d);
    for (int dir = 0; dir < d; ++dir) {
      for (int node = 0; node < nod; ++node) {
        Node n = e.getNode(node).getNode();
        if (n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir)) {
          prescribedX.addElement(node, dir,
              n.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(dir));
        } else {
          prescribedX.addElement(node, dir, 0.0);
        }
      }
    }
    // Number local equations here!
    Iterator<MfreeNode> sdNodes = sd.iterator();
    ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());
    int eqn = 0;
    int k = 0;
    while (sdNodes.hasNext()) {
      MfreeNode node = sdNodes.next();
      int nDOF = node.getNumberOfDegreesOfFreedom();
      IntPointValues nodeEq = new IntPointValues();
      for (int j = 0; j < nDOF; j++) {
        nodeEq.addPointValue(eqn);
        eqn++;
      }
      cellEq.add(k, nodeEq);
      k++;
    }

    // Loop over gauss points
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      // IMatrix secondDerivedShapeFunction =
      // shape.getSecondDerivedShapeFunction(naturalCoords,
      // cartesianNodalCoordsMatrix);

      // Support domain of this degeneration
      ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues()
          .get(Degeneration.SUPPORT_DOMAIN);
      // aux to phi, dphi
      IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
      // shape function in global coordinates
      IVector phi = new IVector(aux.getNumCol());
      aux.getRow(0, phi);
      // first derivatives of phi
      IVector prescribedStateVariable = new IVector(analysisModel.getDominion());
      prescribedStateVariable.mult(shapeFunction, prescribedX);
      IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
      aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
      // TODO I should have implemented the 2nd derivative

      IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, null, phi,
          cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix matrixC = degeneration.mountCs();
      IMatrix matrixCB = new IMatrix(matrixC.getNumRow(), matrixB.getNumCol());
      // C . B
      matrixCB.mul(matrixC, matrixB);
      // criando a matrix com n sendo o vetor ortogonal ja e transposta por
      // definicao
      IMatrix ort = getOrtogonalMatrix(e);
      // k1 = n^t . C . B
      IMatrix k1 = new IMatrix(ort.getNumRow(), matrixCB.getNumCol());
      k1.mul(ort, matrixCB);
      k1.transpose();
      IVector force = new IVector(k1.getNumRow());
      force.mul(k1, prescribedStateVariable);

      // Termos da integracao
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;

      // Realiza a integracao de contorno
      force.scale(weight * jac * coeff);

      Iterator<MfreeNode> dgNodes = degsd.iterator();
      int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
      int[] degLocalEqn = new int[dgDOF];
      k = 0;
      int n = 0;

      while (dgNodes.hasNext()) {
        // Faz as interacoes em cada incidencia da celula, talvez deveria ser
        // pelo dominio de suporte
        MfreeNode node = dgNodes.next();
        n = lookup(node.getLabel(), sd);
        int nDOF = node.getNumberOfDegreesOfFreedom();
        for (int i = 0; i < nDOF; i++) {
          degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
          k++;
        }
      }

      for (int i = 0; i < dgDOF; i++) {
        cellForceVector.setElement(degLocalEqn[i], force.getElement(i));
      }

      finalForce.add(cellForceVector);
      cellForceVector.zero();
    }

    return finalForce;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane
    // || am instanceof PolarPlane
    // || am instanceof TimoSpaceFrame
    // || am instanceof EulerSpaceFrame
    // || am instanceof ReissnerMindlinPlate
    // || am instanceof KirchhoffPlate
        || am instanceof Solid) {
      return true;
    }
    return false;
  }

}
