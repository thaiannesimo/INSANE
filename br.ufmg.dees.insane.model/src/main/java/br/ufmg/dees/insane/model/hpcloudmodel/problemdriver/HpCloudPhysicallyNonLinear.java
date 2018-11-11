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

package br.ufmg.dees.insane.model.hpcloudmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * A class defining a parametric physically non-linear solid mech problem
 * driver.
 * 
 * @author Luciana Camara, Roque Pitangueira, Marcos Fonseca, Flavio Fonseca
 * @since May 2005, last modified 05 May 2014
 */
public class HpCloudPhysicallyNonLinear extends HpCloudParametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "HpCloudPhysicallyNonLinear";
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {

    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix cellStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> sd = e.getSupportDomain();
    Element couplingElement = null;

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
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues()
          .get(Degeneration.SUPPORT_DOMAIN);
      couplingElement = (Element) degeneration.getMeshFreeValues().get(Degeneration.COUPLING_ELEMENT);
      IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
      IMatrix phi = new IMatrix(cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); // 11/01/2015

      aux.copySubMatrix(0, 0, cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, phi); // 11/01/2015

      IMatrix dphi = new IMatrix(aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); // 11/01/2015

      aux.copySubMatrix(cartesianNodalCoordsMatrix.getNumCol(), 0,
          aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, dphi); // 11/01/2015

      IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, phi, null, cartesianNodalCoordsMatrix); // alterado
                                                                                                                 // 11/01/2015
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);

      // System.out.println("phi: " + phi);
      // System.out.println("matrixB: " + matrixB);

      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountCt();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);

      double weight = degeneration.getRepresentation().getWeight();
      // System.out.println("weight: " + weight);

      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      // System.out.println("jac: " + jac);

      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
          degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);

      // Loop over this cell's coupling elements
      if (couplingElement != null) {

        double[] elemNaturalCoords = naturalCoords;

        Shape femShape = couplingElement.getShape();
        IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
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
          if (couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
            int index = lookup(couplingElement.getIncidence().get(i).getLabel(), degsd);
            // Copy ...
            for (int n = 0; n < nodeDOF; n++) {
              for (int j = 0; j < femB.getNumRow(); j++) {
                femMatrixB.setElement(j, index * nodeDOF + n, femB.getElement(j, i * nodeDOF + n));
              }
            }
          }
        }

        IMatrix femK1 = new IMatrix(femMatrixB.getNumCol(), matrixC.getNumCol());
        femK1.mulTransposeLeft(femMatrixB, matrixC);
        femStiffnessMatrix.mul(femK1, femMatrixB);

        femStiffnessMatrix.setScale(weight * jac * coeff);
        stiffnessMatrix.add(femStiffnessMatrix);

        IMatrix cplStiffnessMatrix = new IMatrix(matrixB.getNumCol(), femMatrixB.getNumCol());

        IMatrix cplK1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
        cplK1.mulTransposeLeft(matrixB, matrixC);
        cplStiffnessMatrix.mul(cplK1, femMatrixB);

        cplStiffnessMatrix.setScale(weight * jac * coeff);
        stiffnessMatrix.add(cplStiffnessMatrix);

        stiffnessMatrix.add(cplStiffnessMatrix.transpose3());

      } // end while

      Iterator<MfreeNode> dgNodes = degsd.iterator();

      // Inicio teste
      ArrayList<Integer> degenEqDof = new ArrayList<Integer>();
      int index1 = 0;
      int index2 = 0;
      while (dgNodes.hasNext()) {
        MfreeNode mfreeNode = dgNodes.next();
        index1 = lookup(mfreeNode.getLabel(), sd);
        int numberDOFPerNode = mfreeNode.getNumberOfDegreesOfFreedom();
        for (int i = 0; i < numberDOFPerNode; i++) {
          // degenEqDof.add(0);
          degenEqDof.add(index2, cellEq.get(index1).getIntPointValue(i));
          // degenEqDof.add(cellEq.get(index1).getIntPointValue(i)); //=
          // cellEq.get(index1).getIntPointValue(i);
          index2++;
        }
      }
      // Fim teste

      for (int i = 0; i < degenEqDof.size(); i++) {
        for (int j = 0; j < degenEqDof.size(); j++) {
          cellStiffnessMatrix.setElement(degenEqDof.get(i), degenEqDof.get(j), stiffnessMatrix.getElement(i, j));
        }
      }
      finalStiffnessMatrix.add(cellStiffnessMatrix);
      cellStiffnessMatrix.setZero();
    } // end while degeneration

    return (finalStiffnessMatrix);
  }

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
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      // IMatrix secondDerivedShapeFunction =
      // shape.getSecondDerivedShapeFunction(naturalCoords,
      // cartesianNodalCoordsMatrix);
      // Find degeneration's Cartesian coordinates
      // IPoint3d xq = new
      // IPoint3d(e.getCartesianPoint Coords(naturalCoords).toDoubleArray());
      // Find degeneration's support domain
      // ArrayList<MfreeNode> degsd = e.findPointSupportDomain(xq, sd);
      ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues()
          .get(Degeneration.SUPPORT_DOMAIN);
      couplingElement = (Element) degeneration.getMeshFreeValues().get(Degeneration.COUPLING_ELEMENT);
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
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, null, phi, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountCs();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
          degeneration.getGeometricProperties());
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
        IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);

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
          if (couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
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
     // int dgDOF = e.getAnalysisModel().getNumberOfDOF(degsd.size());
      
    //modif debora 15/11/15 - (18/01/17 pelo q eu lembro, tenho que conferir com o que esta no insane lab para ver se ja fiz considerando dof diferentes por no)
	//	System.out.println("n lin hpCloudParametric!");
		MfreeNode nodeAux =  degsd.get(0);
		int dgDOF = degsd.size() * nodeAux.getNumberOfDegreesOfFreedom();
	//	System.out.println(" n lin hpCloudParametric dgDOF:" + dgDOF);
		
      int[] degLocalEqn = new int[dgDOF];
      k = 0;
      int n = 0;
      // int r = 0;

      while (dgNodes.hasNext()) {
        MfreeNode node = dgNodes.next();
        n = lookup(node.getLabel(), sd);
        int nDOF = node.getNumberOfDegreesOfFreedom();
        for (int i = 0; i < nDOF; i++) {
          degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
          k++;
        }
        // r++;
      }

      for (int i = 0; i < dgDOF; i++) {
        for (int j = 0; j < dgDOF; j++) {
          cellStiffnessMatrix.setElement(degLocalEqn[i], degLocalEqn[j], stiffnessMatrix.getElement(i, j));
        }
      }

      finalStiffnessMatrix.add(cellStiffnessMatrix);
      cellStiffnessMatrix.setZero();
    } // end while degeneration

    return (finalStiffnessMatrix);
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane || am instanceof TimoshenkoSpaceFrame
        || am instanceof EulerSpaceFrame || am instanceof ReissnerMindlinPlate || am instanceof KirchhoffPlate
        || am instanceof Solid) {
      return true;
    }
    return false;
  }
}