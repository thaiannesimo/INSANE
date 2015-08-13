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
package br.ufmg.dees.insane.model.hpCloudModel.problemDriver;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Line;
import br.ufmg.dees.insane.analysisModel.Plane;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femModel.element.TriangularCell;
import br.ufmg.dees.insane.model.femModel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.PointEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.VolumeEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.SolidMech;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.hpCloudModel.cell.HpCloudHexahedralCell;
import br.ufmg.dees.insane.model.hpCloudModel.cell.HpCloudMfreeCell;
import br.ufmg.dees.insane.model.hpCloudModel.hpQuadrilateralCell.HpBarCell;
import br.ufmg.dees.insane.model.hpCloudModel.hpQuadrilateralCell.HpQuadrilateralCell;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

/** 
 * A class defining a H-p CLoud Parametric solid mech problem driver.
 * @author Hudson C. Reis Pereira, Felicio Barros, Roque Pitangueira
 * @since Maio 2014
 */
public class HpCloudParametric extends SolidMech {

	private static final long serialVersionUID = 1L;

	private ParametricElement parametricElement;

	/**
	 * The constructor for HpCloudParematric.
	 */
	//	public HpCloudParametric() {
	//		super();
	//		 //TODO Auto-generated constructor stub
	//	}
	/** {@inheritDoc} */
	public String getLabel() {
		return "HpCloudParametric";
	}
	
	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	@Override
	public IMatrix getC(Element e) throws Exception {
		
		//System.out.println(" !!!!!!!!!!! element: " + e.getLabel() + " !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
		
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		IMatrix cellStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape(); // Funções de forma do FEM
		// MfreeShape mfShape = e.getMfreeShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		ArrayList<MfreeNode> sd = e.getSupportDomain();
		Element couplingElement = null;
		// Element couplingElement = ((QuadrilateralCell)
		// e).getCouplingElement();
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
			
	//		System.out.println(" ****************** naturalCoords: " + naturalCoords[0] + " " + naturalCoords[1]);
	//		System.out.println(" ****************** shapeFunction: " + shapeFunction);
	//		System.out.println(" ****************** derivedShapeFunction: " + derivedShapeFunction);
			
			// IMatrix secondDerivedShapeFunction =
			// shape.getSecondDerivedShapeFunction(naturalCoords,
			// cartesianNodalCoordsMatrix);
			// Find degeneration's Cartesian coordinates
			// IPoint3d xq = new
			// IPoint3d(e.getCartesianPointCoords(naturalCoords).toDoubleArray());
			// Find degeneration's support domain
			// ArrayList<MfreeNode> degsd = e.findPointSupportDomain(xq, sd);
			// Finally, evaluates shape function and its derivatives
			// couplingElement = ((QuadrilateralCell)
			// e).getElementContainingPoint(xq, ((QuadrilateralCell)
			// e).getCouplingElementsList());
			// IMatrix aux = mfShape.getShapeFunction(xq, degsd,
			// couplingElement); // aux to phi, dphi
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			couplingElement = (Element) degeneration.getMeshFreeValues().get(Degeneration.COUPLING_ELEMENT);
			IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
			// Save some data for future use
			// degeneration.setMeshFreeValues(Degeneration.COUPLING_ELEMENT,
			// couplingElement);
			// degeneration.setMeshFreeValues(Degeneration.SUPPORT_DOMAIN,
			// degsd);
			// degeneration.setMeshFreeValues(Degeneration.SHAPE_FUNCTIONS,
			// aux);
			// IMatrix aux = mfShape.getShapeFunction(xq, degsd,
			// ((QuadrilateralCell) e).getCouplingElementsList()); // aux to
			// phi, dphi
			//IVector phi = new IVector(aux.getNumCol()); // shape function in
			// global coordinates
			IMatrix phi = new IMatrix(cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //11/01/2015
		
			//aux.getRow(0, phi);
			aux.copySubMatrix(0, 0, cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, phi); //11/01/2015
			//IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); // first
			// derivatives
			// of
			// phi
			IMatrix dphi = new IMatrix(aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //11/01/2015
			//aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
			aux.copySubMatrix(cartesianNodalCoordsMatrix.getNumCol(), 0, aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, dphi); //11/01/2015
			// TODO I should have implemented the 2nd derivative
			// IMatrix matrixB =
			// analysisModel.getInternalVariablesOperator(derivedShapeFunction,
			// secondDerivedShapeFunction, shapeFunction,
			// cartesianNodalCoordsMatrix);
			//getInternalVariablesOperator
			//IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, null, phi, cartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, phi, null, cartesianNodalCoordsMatrix); //alterado 11/01/2015
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			
		//	System.out.println("phi: " + phi);
		//	System.out.println("matrixB: " + matrixB);
			
			IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
			
			IMatrix matrixC = degeneration.mountC();
		//	System.out.println("deg analysis model: " + degeneration.getRepresentation().getAnalysisModel());
		//	System.out.println("matrixC: " + matrixC);
			
			IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
			k1.mulTransposeLeft(matrixB, matrixC);
			stiffnessMatrix.mul(k1, matrixB);
			
			double weight = degeneration.getRepresentation().getWeight();
		//	System.out.println("weight: " + weight);
			
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
		//	System.out.println("jac: " + jac);
			
			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			stiffnessMatrix.setScale(weight * jac * coeff);
			// Matrix B is already in global coordinates. There's no need to
			// transform it.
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
				// Since couplingElement coincides with the integration cell,
				// there is no
				// need to map global to natural space. Use the
				// double[] elemNaturalCoords =
				// couplingElement.getNaturalCoords(xq).getCoords();
				double[] elemNaturalCoords = naturalCoords;
				// Check whether xq is inside element
				// No need anymore, since if it is a coupled element and
				// coincides with the integration cell,
				// then xq is already inside it.
				// boolean insideElement = true;
				// for (int i = 0; i < elemNaturalCoords.length; i++) {
				// insideElement = insideElement &&
				// (Math.abs(elemNaturalCoords[i]) <= (1.0 + 1.0e-8));
				// // insideElement = insideElement &&
				// (Math.abs(elemNaturalCoords[i]) <= 1.0);
				// // insideElement = insideElement &&
				// (Math.abs(Math.abs(elemNaturalCoords[i]) - 1.0) <= 1.0e-16);
				// }

				// If xq is inside coupling element, then evaluate its
				// contribution
				// if (insideElement) {
				Shape femShape = couplingElement.getShape();
				IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
				IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
				IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
				IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
				// Evaluate B^T D B for fem
				AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
				IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction, femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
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

			// Each degeneration has a different number of mesh free nodes in
			// its supporting domain.
			// Thus, it is necessary to add each entry of 'stiffnessMatrix' to
			// its
			// correct corresponding entry in the final cell stiffness matrix.
			// TODO this should be changed, since each node could have different
			// DOF's
			// dgDOF should be accounted for by counting the nDOF of each node
			// in degsd list
			Iterator<MfreeNode> dgNodes = degsd.iterator();
			//int dgDOF = e.getAnalysisModel().getNumberOfDOF(degsd.size());
			//int[] degLocalEqn = new int[dgDOF];
			///////////////////////////////////////////////////////////////////////
			//////////////////////////////////////////////////////////////////////
			//Inicio teste
			ArrayList<Integer> degenEqDof = new ArrayList<Integer>();
			int index1 = 0;
			int index2 = 0;
			while (dgNodes.hasNext()) {
				MfreeNode mfreeNode = dgNodes.next();
				index1 = lookup(mfreeNode.getLabel(), sd);
				int numberDOFPerNode = mfreeNode.getNumberOfDegreesOfFreedom();
				for (int i = 0; i < numberDOFPerNode; i++) {
					//degenEqDof.add(0);
					degenEqDof.add(index2, cellEq.get(index1).getIntPointValue(i));
					//degenEqDof.add(cellEq.get(index1).getIntPointValue(i)); //= cellEq.get(index1).getIntPointValue(i);
					index2++;
				}
			}
			//Fim teste 
			//////////////////////////////////////////////////////////////////////////
			//////////////////////////////////////////////////////////////////////////		

			//			k = 0;
			//			int n = 0;
			//			// int r = 0;
			//
			//			while (dgNodes.hasNext()) {
			//				MfreeNode node = dgNodes.next();
			//				n = lookup(node.getLabel(), sd);
			//				int nDOF = node.getNumberOfDegreesOfFreedom();
			//				for (int i = 0; i < nDOF; i++) {
			//					degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
			//					k++;
			//				}
			//				// r++;
			//			}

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

	/**
	 * Lookup the index of a node which label equals key inside the list of this
	 * cell supporting domain. Note: a binary search tree could be used.
	 * However, this will be postponed.
	 * 
	 * @param key The label of a node.
	 * @param cellSupport The target list on which the index is to be returned.
	 * @return The index of a node with label 'key'.
	 */
	protected int lookup(String key, ArrayList<MfreeNode> cellSupport) {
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
	public IVector getE(Element e) {
		// return new IVector(e.getNumberOfDegreesOfFreedom()); //null;
		// }
		IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
		if (e instanceof HpBarCell || e instanceof HpQuadrilateralCell || e instanceof HexahedralCell || e instanceof TriangularCell || e instanceof HpCloudMfreeCell || e instanceof HpCloudHexahedralCell) {
			e1.add(getN(e));	
		} else {

			// add Point Equivalent Node Values
			if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
				ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
				Iterator<PointLoad> it = dualVariables.iterator();
				while (it.hasNext()) {
					PointLoad el = it.next();
					EquivalentNodalValue equivalenteNodalValues = new PointEquivalentNodalValue(e, el);
					e1.add(equivalenteNodalValues.getEquivalentNodalValues());
				}
			}

			// add Line Equivalent Node Values
			if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
				ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
				Iterator<ElementLoad> it = dualVariables.iterator();
				while (it.hasNext()) {
					ElementLoad el = it.next();
					EquivalentNodalValue equivalenteNodalValues = new LineEquivalentNodalValue(e, el);
					e1.add(equivalenteNodalValues.getEquivalentNodalValues());
				}
			}

			// add Area Equivalent Node Values
			if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
				ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
				Iterator<ElementLoad> it = dualVariables.iterator();
				while (it.hasNext()) {
					ElementLoad el = it.next();
					EquivalentNodalValue equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
					e1.add(equivalenteNodalValues.getEquivalentNodalValues());
				}
			}

			// add Volume Equivalent Node Values
			if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)) {
				ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE);
				Iterator<ElementLoad> it = dualVariables.iterator();
				while (it.hasNext()) {
					ElementLoad el = it.next();
					EquivalentNodalValue equivalenteNodalValues = new VolumeEquivalentNodalValue(e, el);
					e1.add(equivalenteNodalValues.getEquivalentNodalValues());
				}
			}
		}
		return e1;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getQlm(Element e) {
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		Shape shapeFEM = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		int nod = e.getShape().getNumberOfNodes();
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedX = new IMatrix(nod, d);

		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				Node n = e.getNode(node).getNode();
				if (n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir)) {
					prescribedX.addElement(node, dir, n.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(dir));
				} else {
					prescribedX.addElement(node, dir, 0.0);
				}
			}
		}

		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		IVector finalQLM = new IVector(e.getGlobalAnalysisModel().getNumberOfDOF(nod));

		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shapeFEM.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector prescribedStateVariable = new IVector(boundaryElementAnalysisModel.getDominion());
			prescribedStateVariable.mult(shapeFunction, prescribedX);
			IMatrix derivedShapeFunction = shapeFEM.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix stateVariableFEMOperator = globalAnalysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			stateVariableFEMOperator.transpose();
			IVector qLM = new IVector(stateVariableFEMOperator.getNumRow());

			qLM.mul(stateVariableFEMOperator, prescribedStateVariable);

			double weight = degeneration.getRepresentation().getWeight();
			double jac = boundaryElementAnalysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			qLM.scale(weight * jac * coeff);

			finalQLM.add(qLM);
			qLM.zero();
		}
		return (finalQLM.scale2(-1));
	}

	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	@Override
	public IVector getF(Element e) throws Exception {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IVector internalForce = new IVector(numberOfDegreesOfFreedom);
		internalForce.zero();
		IVector cellInternalForce = new IVector(numberOfDegreesOfFreedom);
		cellInternalForce.zero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		int domain = analysisModel.getDominion();
		Shape shape = e.getShape();
		// MfreeShape mfShape = e.getMfreeShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = e.getSupportDomain();
		Element couplingElement = null;

		// TODO Number local equations here!
		// However, I should store this info away from the node data!!!!
		boolean debug = false;
		if (debug) {
			System.out.println("Cell " + e.getLabel() + "'s support domain:");
		}
		Iterator<MfreeNode> sdNodes = sd.iterator();
		ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());
		int eqn = 0;
		int k = 0;
		while (sdNodes.hasNext()) {
			MfreeNode node = sdNodes.next();
			if (debug) {
				System.out.print(" " + node.getLabel());
			}
			int nDOF = node.getNumberOfDegreesOfFreedom();
			IntPointValues nodeEq = new IntPointValues();
			for (int j = 0; j < nDOF; j++) {
				nodeEq.addPointValue(eqn);
				eqn++;
			}
			cellEq.add(k, nodeEq);
			k++;
		}
		if (debug) {
			System.out.println();
		}

		// TODO Number local equations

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
			// IPoint3d(e.getCartesianPointCoords(naturalCoords).toDoubleArray());
			// Find degeneration's support domain
			// ArrayList<MfreeNode> degsd = e.findPointSupportDomain(xq, sd);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			couplingElement = (Element) degeneration.getMeshFreeValues().get(Degeneration.COUPLING_ELEMENT);
			IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);

			// begin debug
			if (debug) {
				sdNodes = degsd.iterator();
				System.out.println("Degeneration " + degeneration.getLabel() + "'s support domain:");
				while (sdNodes.hasNext()) {
					MfreeNode node = sdNodes.next();
					System.out.print(" " + node.getLabel());
				}
				System.out.println();
			}
			// end debug

			// Finally, evaluates shape function and its derivatives
			// couplingElement = ((QuadrilateralCell)
			// e).getElementContainingPoint(xq, ((QuadrilateralCell)
			// e).getCouplingElementsList());
			// IMatrix aux = mfShape.getShapeFunction(xq, degsd,
			// couplingElement); // aux to phi, dphi
			IVector phi = new IVector(aux.getNumCol()); // shape function in
			// global coordinates
			aux.getRow(0, phi);
			IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); // first
			// derivatives
			// of
			// phi
			aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
			// TODO I should have implemented the 2nd derivative
			// IMatrix matrixB =
			// analysisModel.getInternalVariablesOperator(derivedShapeFunction,
			// secondDerivedShapeFunction, shapeFunction,
			// cartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getInternalVariablesOperator(dphi, null, phi, cartesianNodalCoordsMatrix);
			
			IVector f = new IVector(matrixB.getNumCol());
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			
			// // matrixB.transpose();
			// // f.mul(matrixB, ((QuadrilateralCell)
			// e).getDegenerationDualInternalVariables(degeneration));
			// // double jac =
			// analysisModel.getJacobianTransformation(derivedShapeFunction,
			// cartesianNodalCoordsMatrix);
			// // double weight = degeneration.getRepresentation().getWeight();
			// // double integrationCoef = (weight * jac * intFactor *
			// (e.getElmCoefficient()));
			// // f.scale(integrationCoef);
			// IMatrix matrixT =
			// analysisModel.getTransformationMatrix(derivedShapeFunction,
			// cartesianNodalCoordsMatrix);
			// matrixT.transpose();
			// internalForce.add(matrixT.mul(f));
			// internalForce.add(f);

			// Loop over this cell's coupling elements
			// IVector femForce = new IVector(f.getSize());
			IMatrix femMatrixB = new IMatrix(matrixB.getNumRow(), matrixB.getNumCol());

			if (couplingElement != null) {
				// Since couplingElement coincides with the integration cell,
				// there is no
				// need to map global to natural space. Use the
				// double[] elemNaturalCoords =
				// couplingElement.getNaturalCoords(xq).getCoords();
				double[] elemNaturalCoords = naturalCoords;

				// Check whether xq is inside element
				// No need anymore, since if it is a coupled element and
				// coincides with the integration cell,
				// then xq is already inside it.
				// boolean insideElement = true;
				// for (int i = 0; i < elemNaturalCoords.length; i++) {
				// insideElement = insideElement &&
				// (Math.abs(elemNaturalCoords[i]) <= (1.0 + 1.0e-8));
				// // insideElement = insideElement &&
				// (Math.abs(elemNaturalCoords[i]) <= 1.0);
				// // insideElement = insideElement &&
				// (Math.abs(Math.abs(elemNaturalCoords[i]) - 1.0) <= 1.0e-16);
				// }

				// If xq is inside coupling element, then evaluate its
				// contribution
				// if (insideElement) {
				Shape femShape = couplingElement.getShape();
				IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
				IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
				IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
				IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
				// Evaluate B^T for fem
				AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
				IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction, femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
				femB = degeneration.internalVariableOperatorModifier(femB);
				// femB =
				// couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
				// IMatrix femMatrixB = new IMatrix(matrixB.getNumCol(),
				// matrixB.getNumRow());
				// femMatrixB.setZero();
				// Maps matrix B from FEM to EFG
				int nodeDOF;
				if (debug) {
					System.out.println("Coupling element " + couplingElement.getLabel() + " incidence:");
				}
				for (int i = 0; i < couplingElement.getIncidence().size(); i++) {
					nodeDOF = couplingElement.getIncidence().get(i).getNumberOfDegreesOfFreedom();
					if (debug) {
						System.out.print(" " + couplingElement.getIncidence().get(i).getLabel() + " (" + couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0) + ")");
					}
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
				if (debug) {
					System.out.println();
				}
				// femMatrixB.transpose();
				// femForce.mul(femMatrixB, ((QuadrilateralCell)
				// e).getDegenerationDualInternalVariables(degeneration));
				// femForce.scale(integrationCoef);

				// IMatrix femMatrixT =
				// analysisModel.getTransformationMatrix(derivedShapeFunction,
				// cartesianNodalCoordsMatrix);
				// femMatrixT.transpose();
				// internalForce.add(femMatrixT.mul(femForce));
				// }
			} // end if couplingElement

			femMatrixB.transpose();
			matrixB.transpose();
			matrixB.add(femMatrixB);
			if (domain == 2) {
				if (e instanceof QuadrilateralCell) {
					f.mul(matrixB, ((QuadrilateralCell) e).getDegenerationDualInternalVariables(degeneration));
				} else if (e instanceof TriangularCell) {
					f.mul(matrixB, ((TriangularCell) e).getDegenerationDualInternalVariables(degeneration));	
				}
			} else {
				f.mul(matrixB, ((HexahedralCell) e).getDegenerationDualInternalVariables(degeneration));
			}
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double weight = degeneration.getRepresentation().getWeight();
			double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
			f.scale(integrationCoef);

			// Each degeneration has a different number of mesh free nodes in
			// its supporting domain.
			// Thus, it is necessary to add each entry of 'internalForce' to its
			// correct corresponding entry in the final cell internal force
			// vector.
			// TODO this should be changed, since each node could have different
			// DOF's
			// dgDOF should be accounted for by counting the nDOF of each node
			// in degsd list
			Iterator<MfreeNode> dgNodes = degsd.iterator();
			int dgDOF = e.getAnalysisModel().getNumberOfDOF(degsd.size());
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
				cellInternalForce.setElement(degLocalEqn[i], f.getElement(i));
				// cellInternalForce.setElement(degLocalEqn[i], f.getElement(i)
				// + femForce.getElement(i));
				// if (debug) System.out.println("i = " + i + " degLocalEqn[" +
				// i + "] = " + degLocalEqn[i] + " f[" + i + "] = " +
				// f.getElement(i) + " + fem[" + i + "] = " +
				// femForce.getElement(i) + " ==> " +
				// cellInternalForce.getElement(i));
				if (debug) {
					System.out.println("i = " + i + " degLocalEqn[" + i + "] = " + degLocalEqn[i] + " f[" + i + "] = " + f.getElement(i) + " ==> " + cellInternalForce.getElement(i));
				}
			}

			internalForce.add(cellInternalForce);
			cellInternalForce.zero();
		}
		return internalForce;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getA(Element e) {
		return null;
	}

	// int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
	// IMatrix finalMassMatrix = new IMatrix(numberOfDegreesOfFreedom,
	// numberOfDegreesOfFreedom);
	// finalMassMatrix.setZero();
	// AnalysisModel analysisModel = e.getAnalysisModel();
	// NaturalCoordsShape shape = (NaturalCoordsShape) e.getShape();
	// IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
	// IMatrix points = shape.getIntegrationPointsNaturalCoords();
	// IVector weights = shape.getIntegrationPointsWeights();
	//
	// for (int i = 0; i < weights.getSize(); i++) {
	// double weight = weights.getElement(i);
	// double[] naturalCoords = new double[points.getNumRow()];
	// points.getColumn(i, naturalCoords);
	// IVector shapeFunction = shape.getShapeFunction(naturalCoords,
	// cartesianNodalCoordsMatrix);
	// IMatrix derivedShapeFunction =
	// shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	// IMatrix matrixN =
	// analysisModel.getStateVariablesOperator(derivedShapeFunction,
	// shapeFunction, cartesianNodalCoordsMatrix);
	// //calculating the {N.transpose() * N} product
	// IMatrix massMatrix = new IMatrix(matrixN.getNumCol(),
	// matrixN.getNumCol());
	// massMatrix.mulTransposeLeft(matrixN, matrixN);
	// //rotating from local axis to global axis
	// IMatrix matrixT =
	// analysisModel.getTransformationMatrix(derivedShapeFunction,
	// cartesianNodalCoordsMatrix);
	// massMatrix.mul(matrixT);
	// matrixT.transpose();
	// matrixT.mul(massMatrix);
	// //scaling by integration factor, jacobian, rho and weight
	// double intFactor = analysisModel.getIntegrationFactor(shapeFunction,
	// cartesianNodalCoordsMatrix,
	// e.getDegenerations().get(0).getGeometricProperties());
	// double jac =
	// analysisModel.getJacobianTransformation(derivedShapeFunction,
	// cartesianNodalCoordsMatrix);
	// double rho =
	// e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DENSITY);
	// matrixT.scale(intFactor * jac * rho * weight);
	// //adding to element's matrix
	// finalMassMatrix.add(matrixT);
	// }
	// return (finalMassMatrix);
	// }

	/** {@inheritDoc} */
	@Override
	public IMatrix getB(Element e) {
		return null;
	}

	// int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
	// IMatrix finalDampMatrix = new IMatrix(numberOfDegreesOfFreedom,
	// numberOfDegreesOfFreedom);
	// finalDampMatrix.setZero();
	// AnalysisModel analysisModel = e.getAnalysisModel();
	// NaturalCoordsShape shape = (NaturalCoordsShape) e.getShape();
	// IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
	// IMatrix points = shape.getIntegrationPointsNaturalCoords();
	// IVector weights = shape.getIntegrationPointsWeights();
	//
	// for (int i = 0; i < weights.getSize(); i++) {
	// double weight = weights.getElement(i);
	// double[] naturalCoords = new double[points.getNumRow()];
	// points.getColumn(i, naturalCoords);
	// IVector shapeFunction = shape.getShapeFunction(naturalCoords,
	// cartesianNodalCoordsMatrix);
	// IMatrix derivedShapeFunction =
	// shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	// IMatrix matrixN =
	// analysisModel.getStateVariablesOperator(derivedShapeFunction,
	// shapeFunction, cartesianNodalCoordsMatrix);
	// //calculating the {N.transpose() * N} product
	// IMatrix dampMatrix = new IMatrix(matrixN.getNumCol(),
	// matrixN.getNumCol());
	// dampMatrix.mulTransposeLeft(matrixN, matrixN);
	// //rotating from local axis to global axis
	// IMatrix matrixT =
	// analysisModel.getTransformationMatrix(derivedShapeFunction,
	// cartesianNodalCoordsMatrix);
	// dampMatrix.mul(matrixT);
	// matrixT.transpose();
	// matrixT.mul(dampMatrix);
	// //scaling by integration factor, jacobian, damping factor and weight
	// double intFactor = analysisModel.getIntegrationFactor(shapeFunction,
	// cartesianNodalCoordsMatrix,
	// e.getDegenerations().get(0).getGeometricProperties());
	// double jac =
	// analysisModel.getJacobianTransformation(derivedShapeFunction,
	// cartesianNodalCoordsMatrix);
	// double dampFactor =
	// e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DAMPING_FACTOR);
	// matrixT.scale(intFactor * jac * dampFactor * weight);
	// //adding to element's matrix
	// finalDampMatrix.add(matrixT);
	// }
	// return finalDampMatrix;
	// }

	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalA(Element e) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalB(Element e) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTotalA(Element e) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTotalB(Element e) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getRpmCauchy(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	@SuppressWarnings("unchecked")
	public IMatrix getCpm(Element e) throws Exception {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix cellKPM = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		IMatrix finalKPM = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		AnalysisModel restElementAnalysisModel = e.getAnalysisModel();
		Shape shapeFEMFunction = e.getShape();
		int originalDOFsElement = globalAnalysisModel.getNumberOfDOF(shapeFEMFunction.getNumberOfNodes()); //acrescentado
		int orignalDOFsNode = originalDOFsElement / shapeFEMFunction.getNumberOfNodes(); //acrescentado

		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = e.getSupportDomain();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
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

		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFEM = shapeFEMFunction.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFEM = shapeFEMFunction.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);

			//IVector phi = new IVector(aux.getNumCol());
			IVector phiPenalty =  new IVector(aux.getNumCol());																
			//IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			IMatrix dphiPenalty = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			//aux.getRow(0, phi);	
			//aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);

			IMatrix phi = new IMatrix(cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //12/01/2015
			IMatrix dphi = new IMatrix(aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //12/01/2015
			aux.copySubMatrix(0, 0, cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, phi); //12/01/2015
			aux.copySubMatrix(cartesianNodalCoordsMatrix.getNumCol(), 0, aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, dphi); //12/01/2015
			/////////////////////////////////////////////////////
			///acrescentado///
			////////////////////////////////////////////////////
			//			int position = 0;			
			//			Iterator<MfreeNode> newDgNodes = degsd.iterator();
			//			while (newDgNodes.hasNext()) {
			//				MfreeNode node = newDgNodes.next();
			//				int numberEnrichmentParameter = (node.getNumberOfDegreesOfFreedom() - orignalDOFsNode) / orignalDOFsNode;
			//				phiPenalty.setElement(position, phi.getElement(position));
			//				for (int i = 0; i < dphi.getNumRow(); i++) {
			//					dphiPenalty.setElement(i, position, dphi.getElement(i, position));						
			//				}
			//				position += 1 + numberEnrichmentParameter;
			//			}
			////////////////////////////////////////////////////
			////////////////////////////////////////////////////												
			IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix); //alterado 27-09-2014
			IMatrix kPM = new IMatrix(stateVariableOperator.getNumCol(), stateVariableOperator.getNumCol());
			kPM.mulTransposeLeft(stateVariableOperator, stateVariableOperator);
			double weight = degeneration.getRepresentation().getWeight();
			double jac = restElementAnalysisModel.getJacobianTransformation(derivedShapeFEM, cartesianNodalCoordsMatrix);		
			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFEM, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			kPM.scale(weight * jac * coeff);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			//int dgDOF = globalAnalysisModel.getNumberOfDOF(degsd.size());
			ArrayList<Integer>  degLocalEqn = new ArrayList<Integer>();
			//int[] degLocalEqn = new int[dgDOF];
			k = 0;
			int n = 0;

			while (dgNodes.hasNext()) {			
				MfreeNode node = dgNodes.next();		
				n = lookup(node.getLabel(), sd);		
				int nDOF = node.getNumberOfDegreesOfFreedom();		
				for (int i = 0; i < nDOF; i++) {		
					//degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
					degLocalEqn.add(k, cellEq.get(n).getIntPointValue(i));
					k++;	
				}		
			}
			for (int i = 0; i < degLocalEqn.size(); i++) {			
				for (int j = 0; j < degLocalEqn.size(); j++) {		
					//cellKPM.setElement(degLocalEqn[i], degLocalEqn[j], kPM.getElement(i, j));
					cellKPM.setElement(degLocalEqn.get(i), degLocalEqn.get(j), kPM.getElement(i, j));
				}		
			}			

			finalKPM.add(cellKPM);
			cellKPM.setZero();
		}
		IMatrix compCpm = this.getComplementaryCpm(e);

		return (finalKPM.sub2(compCpm));
	}

	/**
	 * Returns the complement of matrix Cpm (called ComplementaryCpm) of
	 * the specified element in the global coords.  This matrix should be subtracted 
	 * from Cpm in order to impose a mixed boundary condition at a boundary node.
	 * @param e The Boundary Element.
	 * @return The complement of matrix Cpm from Penalty Method.
	 */
	@SuppressWarnings("unchecked")
	protected IMatrix getComplementaryCpm(Element e) {
		int mfDOF = e.getNumberOfDegreesOfFreedom();
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		Shape shapeFEM = e.getShape();
		int originalDOFsElement = globalAnalysisModel.getNumberOfDOF(shapeFEM.getNumberOfNodes()); //acrescentado
		int orignalDOFsNode = originalDOFsElement / shapeFEM.getNumberOfNodes(); //acrescentado
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = e.getSupportDomain();

		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		Iterator<MfreeNode> sdNodes = sd.iterator();
		IMatrix finalCompCpm = new IMatrix(mfDOF, mfDOF);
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

		int nod = e.getShape().getNumberOfNodes();
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedX = new IMatrix(d, nod * mfDOF);
		prescribedX.setZero();
		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				ElementNode n = e.getNode(node);
				if (!(n.getNode().getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir))) {
					ArrayList<MfreeNode> pointsSd = (ArrayList<MfreeNode>) n.getMfreeNode().getSupportDomain();
					ArrayList<MfreeNode> newPointsSd = (ArrayList<MfreeNode>) n.getMfreeNode().getSupportDomain(); //acrescentado
					IMatrix aux;
					if (n.getMfreeNode().getShapeFunctions() == null) {
						n.getMfreeNode().setShapeFunctions(e.getMfreeShape().getShapeFunction(n.getNode().getPoint(), n.getMfreeNode().getSupportDomain(), e, null, e.getAnalysisModel()));	
						aux = (IMatrix) n.getMfreeNode().getShapeFunctions();	
					} else {
						aux = (IMatrix) n.getMfreeNode().getShapeFunctions();	
					}
					//IVector phi = new IVector(aux.getNumCol());
					//IVector phiPenalty = new IVector(aux.getNumCol());
					//aux.getRow(0, phi);
					//IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
					//IMatrix dphiPenalty = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
					//aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);

					IMatrix phi = new IMatrix(cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //12/01/2015
					IMatrix dphi = new IMatrix(aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //12/01/2015
					aux.copySubMatrix(0, 0, cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, phi); //12/01/2015
					aux.copySubMatrix(cartesianNodalCoordsMatrix.getNumCol(), 0, aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, dphi); //11/01/2015
					//					/////////////////////////////////////////////////////
					//					///acrescentado///
					//					////////////////////////////////////////////////////
					//					int position = 0;
					//					Iterator<MfreeNode> newDgNodes = newPointsSd.iterator();
					//					while (newDgNodes.hasNext()) {
					//						MfreeNode mfNodeNext = newDgNodes.next();
					//						int numberEnrichmentParameter = (mfNodeNext.getNumberOfDegreesOfFreedom() - orignalDOFsNode) / orignalDOFsNode;
					//						phiPenalty.setElement(position, phi.getElement(position));
					//						for (int i = 0; i < dphi.getNumRow(); i++) {
					//							dphiPenalty.setElement(i, position, dphi.getElement(i, position));						
					//						}
					//						position += 1 + numberEnrichmentParameter;						
					//					}
					////////////////////////////////////////////////////
					////////////////////////////////////////////////////																				
					IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix); //alterado
					Iterator<MfreeNode> pointSd = pointsSd.iterator();
					//int pointDOF = e.getGlobalAnalysisModel().getNumberOfDOF(pointsSd.size());
					ArrayList<Integer> pointLocalEqn = new ArrayList<Integer>();
					//int[] pointLocalEqn = new int[pointDOF];
					int l = 0;
					int i = 0;

					while (pointSd.hasNext()) {
						MfreeNode point = pointSd.next();		
						i = lookup(point.getLabel(), sd);		
						int nDOF = point.getNumberOfDegreesOfFreedom();		
						for (int r = 0; r < nDOF; r++) {
							//pointLocalEqn[l] = cellEq.get(i).getIntPointValue(r);
							pointLocalEqn.add(l, cellEq.get(i).getIntPointValue(r));
							l++;	
						}
					}

					for (int s = 0; s < pointLocalEqn.size(); s++) {
						//prescribedX.setElement(dir, (node * mfDOF) + pointLocalEqn[s], stateVariableOperator.getElement(dir, s));	
						prescribedX.setElement(dir, (node * mfDOF) + pointLocalEqn.get(s), stateVariableOperator.getElement(dir, s));
					}

				}
			}
		}

		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shapeFEM.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shapeFEM.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);


			//			IVector phi = new IVector(aux.getNumCol());
			//			IVector phiPenalty = new IVector(aux.getNumCol());
			//			IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			//			IMatrix dphiPenalty = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			//			aux.getRow(0, phi);
			//			aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);

			IMatrix phi = new IMatrix(cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //12/01/2015
			IMatrix dphi = new IMatrix(aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //12/01/2015
			aux.copySubMatrix(0, 0, cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, phi); //12/01/2015
			aux.copySubMatrix(cartesianNodalCoordsMatrix.getNumCol(), 0, aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, dphi); //11/01/2015
			/////////////////////////////////////////////////////
			///acrescentado///
			////////////////////////////////////////////////////
			//			int position = 0;			
			//			Iterator<MfreeNode> newDgNodes = degsd.iterator();
			//			while (newDgNodes.hasNext()) {
			//				MfreeNode node = newDgNodes.next();
			//				int numberEnrichmentParameter = (node.getNumberOfDegreesOfFreedom() - orignalDOFsNode) / orignalDOFsNode;
			//				phiPenalty.setElement(position, phi.getElement(position));
			//				for (int i = 0; i < dphi.getNumRow(); i++) {
			//					dphiPenalty.setElement(i, position, dphi.getElement(i, position));						
			//				}
			//				position += 1 + numberEnrichmentParameter;
			//			}
			////////////////////////////////////////////////////
			////////////////////////////////////////////////////

			IMatrix dGstateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix); //alterado
			IMatrix stateVariableOperator = new IMatrix(d, mfDOF);
			IMatrix compCpm = new IMatrix(mfDOF, mfDOF);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			ArrayList<Integer> degLocalEqn = new ArrayList<Integer>();
			//int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
			//int[] degLocalEqn = new int[dgDOF];
			k = 0;
			int n = 0;
			while (dgNodes.hasNext()) {
				MfreeNode node = dgNodes.next();		
				n = lookup(node.getLabel(), sd);		
				int nDOF = node.getNumberOfDegreesOfFreedom();		
				for (int i = 0; i < nDOF; i++) {
					//degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);
					degLocalEqn.add(k, cellEq.get(n).getIntPointValue(i));
					k++;
				}
			}
			for (int i = 0; i < d; i++) {
				for (int j = 0; j < degLocalEqn.size(); j++) {
					//stateVariableOperator.setElement(i, degLocalEqn[j], dGstateVariableOperator.getElement(i, j));
					stateVariableOperator.setElement(i, degLocalEqn.get(j), dGstateVariableOperator.getElement(i, j));
				}
			}
			IMatrix prescribedStateVariable = new IMatrix(d, mfDOF);
			prescribedStateVariable.setZero();
			for (int dir = 0; dir < d; ++dir) {
				for (int node = 0; node < nod; ++node) {
					for (int i = 0; i < mfDOF; ++i) {
						prescribedStateVariable.setElement(dir, i, prescribedStateVariable.getElement(dir, i) + prescribedX.getElement(dir, (node * mfDOF) + i) * shapeFunction.getElement(node));
					}
				}
			}
			compCpm.mulTransposeLeft(stateVariableOperator, prescribedStateVariable);
			double weight = degeneration.getRepresentation().getWeight();
			double jac = boundaryElementAnalysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			compCpm.scale(weight * jac * coeff);
			finalCompCpm.add(compCpm);
			compCpm.setZero();
		}
		return (finalCompCpm);
	}

	/** {@inheritDoc} */
	@Override
	@SuppressWarnings("unchecked")
	public IMatrix getGlm(Element e) throws Exception { //lagrange multipliers 
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		Shape shapeFEM = e.getShape();
		int mFreeDOF = e.getNumberOfDegreesOfFreedom();
		int lambdaDOF = globalAnalysisModel.getNumberOfDOF(shapeFEM.getNumberOfNodes());
		ArrayList<MfreeNode> sd = e.getSupportDomain();
		
		IMatrix cellG = new IMatrix(mFreeDOF, lambdaDOF);
		IMatrix finalG = new IMatrix(mFreeDOF, lambdaDOF);
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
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

		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shapeFEM.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shapeFEM.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
			//IVector phi = new IVector(aux.getNumCol());
			//IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			//aux.getRow(0, phi);
			IMatrix phi = new IMatrix(cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //11/01/2015
			IMatrix dphi = new IMatrix(aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //11/01/2015
			aux.copySubMatrix(0, 0, cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, phi); //11/01/2015
			aux.copySubMatrix(cartesianNodalCoordsMatrix.getNumCol(), 0, aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, dphi); //11/01/2015
			//aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
			IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
			IMatrix stateVariableFEMOperator = globalAnalysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			IMatrix gLM = new IMatrix(stateVariableOperator.getNumCol(), stateVariableFEMOperator.getNumCol());

			gLM.mulTransposeLeft(stateVariableOperator, stateVariableFEMOperator);

			double weight = degeneration.getRepresentation().getWeight();
			double jac = boundaryElementAnalysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			gLM.scale(weight * jac * coeff);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			//int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());

			//////////////////////////////////////////////////////////////////////////
			/////////////////////////////////////////////////////////////////////////
			/////////////////////////////////////////////////////////////////////////
			//Inicio teste
			ArrayList<Integer> degenEqDof = new ArrayList<Integer>();
			int index1 = 0;
			int index2 = 0;
			while (dgNodes.hasNext()) {
				MfreeNode mfreeNode = dgNodes.next();
				index1 = lookup(mfreeNode.getLabel(), sd);
				int numberDOFPerNode = mfreeNode.getNumberOfDegreesOfFreedom();
				for (int i = 0; i < numberDOFPerNode; i++) {
					//degenEqDof.add(0);
					degenEqDof.add(index2, cellEq.get(index1).getIntPointValue(i));
					//degenEqDof.add(cellEq.get(index1).getIntPointValue(i)); //= cellEq.get(index1).getIntPointValue(i);
					index2++;
				}
			}
			//Fim teste 
			/////////////////////////////////////////////////////////////////////////
			////////////////////////////////////////////////////////////////////////
			///////////////////////////////////////////////////////////////////////			
			//			int[] degLocalEqn = new int[dgDOF];
			//			k = 0;
			//			int n = 0;
			//
			//			while (dgNodes.hasNext()) {
			//				MfreeNode node = dgNodes.next();		
			//				n = lookup(node.getLabel(), sd);	
			//				int nDOF = node.getNumberOfDegreesOfFreedom();		
			//				for (int i = 0; i < nDOF; i++) {	
			//					degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);	
			//					k++;		
			//				}
			//			}	

			for (int i = 0; i < degenEqDof.size(); i++) {
				for (int j = 0; j < lambdaDOF; j++) {
					cellG.setElement(degenEqDof.get(i), j, gLM.getElement(i, j));
				}
			}

			finalG.add(cellG);
			cellG.setZero();
		}
		return (finalG.sub2(getComplementaryGlm(e).transpose3()));
	}

	/**
	 * Returns the complement of matrix Glm (called ComplementaryGlm) of
	 * the specified element in the global coords.  This matrix should be subtracted 
	 * from Glm in order to impose a mixed boundary condition at a boundary node.
	 * @param e The Boundary Element.
	 * @return The complement of matrix Glm from Lagrange Multipliers Method.
	 */
	protected IMatrix getComplementaryGlm(Element e) {
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		Shape shapeFEM = e.getShape();
		int mfDOF = e.getNumberOfDegreesOfFreedom();
		int lambdaDOF = globalAnalysisModel.getNumberOfDOF(shapeFEM.getNumberOfNodes());
		ArrayList<MfreeNode> sd = e.getSupportDomain();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		Iterator<MfreeNode> sdNodes = sd.iterator();
		IMatrix finalCompGlm = new IMatrix(lambdaDOF, mfDOF);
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

		int nod = e.getShape().getNumberOfNodes();
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedX = new IMatrix(d, nod * mfDOF);
		prescribedX.setZero();
		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				ElementNode n = e.getNode(node);
				if (!(n.getNode().getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir))) {
					ArrayList<MfreeNode> pointsSd = (ArrayList<MfreeNode>) n.getMfreeNode().getSupportDomain();
					IMatrix aux;
					if (n.getMfreeNode().getShapeFunctions() == null) {					
						//						e.getParametricElm();
						//						((ParametricElement) e).getParametricElm();
						//						n.getMfreeNode().setShapeFunctions(e.getMfreeShape().getShapeFunction(n.getNode().getPoint(), n.getMfreeNode().getSupportDomain(), null, e.getAnalysisModel()));
						n.getMfreeNode().setShapeFunctions(e.getMfreeShape().getShapeFunction(n.getNode().getPoint(), n.getMfreeNode().getSupportDomain(), e, null, e.getAnalysisModel()));
						aux = (IMatrix) n.getMfreeNode().getShapeFunctions();	
					} else {
						aux = (IMatrix) n.getMfreeNode().getShapeFunctions();	
					}
					//IVector phi = new IVector(aux.getNumCol());
					//aux.getRow(0, phi);
					//IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
					//aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
					IMatrix phi = new IMatrix(cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //11/01/2015
					IMatrix dphi = new IMatrix(aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //11/01/2015
					aux.copySubMatrix(0, 0, cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, phi); //11/01/2015
					aux.copySubMatrix(cartesianNodalCoordsMatrix.getNumCol(), 0, aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, dphi); //11/01/2015
					IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
					Iterator<MfreeNode> pointSd = pointsSd.iterator();
					//					int pointDOF = e.getGlobalAnalysisModel().getNumberOfDOF(pointsSd.size());
					//					int[] pointLocalEqn = new int[pointDOF];
					//					int l = 0;
					//					int i = 0;
					//
					//					while (pointSd.hasNext()) {
					//						MfreeNode point = pointSd.next();		
					//						i = lookup(point.getLabel(), sd);		
					//						int nDOF = point.getNumberOfDegreesOfFreedom();		
					//						for (int r = 0; r < nDOF; r++) {
					//							pointLocalEqn[l] = cellEq.get(i).getIntPointValue(r);	
					//							l++;	
					//						}
					//					}
					//Inicio teste
					ArrayList<Integer> degenEqDof = new ArrayList<Integer>();
					int index1 = 0;
					int index2 = 0;
					while (pointSd.hasNext()) {
						MfreeNode mfreeNode = pointSd.next();
						index1 = lookup(mfreeNode.getLabel(), sd);
						int numberDOFPerNode = mfreeNode.getNumberOfDegreesOfFreedom();
						for (int i = 0; i < numberDOFPerNode; i++) {
							//degenEqDof.add(0);
							degenEqDof.add(index2, cellEq.get(index1).getIntPointValue(i));
							//degenEqDof.add(cellEq.get(index1).getIntPointValue(i)); //= cellEq.get(index1).getIntPointValue(i);
							index2++;
						}
					}
					//Fim teste 
					for (int s = 0; s < degenEqDof.size(); s++) {
						prescribedX.setElement(dir, (node * mfDOF) + degenEqDof.get(s), stateVariableOperator.getElement(dir, s));			
					}
				}
			}
		}

		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shapeFEM.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shapeFEM.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix stateVariableFEMOperator = globalAnalysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			IMatrix compGlm = new IMatrix(lambdaDOF, mfDOF);

			IMatrix prescribedStateVariable = new IMatrix(d, mfDOF);
			prescribedStateVariable.setZero();
			for (int dir = 0; dir < d; ++dir) {
				for (int node = 0; node < nod; ++node) {
					for (int i = 0; i < mfDOF; ++i) {
						prescribedStateVariable.setElement(dir, i, prescribedStateVariable.getElement(dir, i) + prescribedX.getElement(dir, (node * mfDOF) + i) * shapeFunction.getElement(node));
					}
				}
			}

			compGlm.mulTransposeLeft(stateVariableFEMOperator, prescribedStateVariable);

			double weight = degeneration.getRepresentation().getWeight();
			double jac = boundaryElementAnalysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			compGlm.scale(weight * jac * coeff);

			//IMatrix matrixT = boundaryElementAnalysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
			//matrixT.transpose();
			//compGlm.mul(matrixT, compGlm);

			finalCompGlm.add(compGlm);
			compGlm.setZero();
		}
		return (finalCompGlm);
	}


	/** {@inheritDoc} */
	@Override
	public IMatrix getCpmCauchy(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Line || am instanceof Plane
				// || am instanceof PolarPlane
				// || am instanceof KirchhoffPlate
				// || am instanceof ReissnerMindlinPlate
				// || am instanceof TimoSpaceFrame
				// || am instanceof EulerSpaceFrame
				|| am instanceof Solid) {
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	@Override
	public IVector getRpm(Element e) {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		Shape shapeFEM = e.getShape();
		int originalDOFsElement = globalAnalysisModel.getNumberOfDOF(shapeFEM.getNumberOfNodes()); //acrescentado
		int orignalDOFsNode = originalDOFsElement / shapeFEM.getNumberOfNodes(); //acrescentado
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = e.getSupportDomain();

		int nod = e.getShape().getNumberOfNodes();
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedX = new IMatrix(nod, d);
		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				Node n = e.getNode(node).getNode();
				if (n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir)) {
					prescribedX.addElement(node, dir, n.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(dir));
				} else {
					prescribedX.addElement(node, dir, 0.0);
				}
			}
		}

		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		Iterator<MfreeNode> sdNodes = sd.iterator();
		IVector cellRPM = new IVector(numberOfDegreesOfFreedom);
		IVector finalRPM = new IVector(numberOfDegreesOfFreedom);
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

		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shapeFEM.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector prescribedStateVariable = new IVector(boundaryElementAnalysisModel.getDominion());
			prescribedStateVariable.mult(shapeFunction, prescribedX);
			IMatrix derivedShapeFunction = shapeFEM.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
			//IVector phi = new IVector(aux.getNumCol());
			//IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			IVector phiPenalty = new IVector(aux.getNumCol());
			IMatrix dphiPenalty = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			//aux.getRow(0, phi);
			//aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);

			IMatrix phi = new IMatrix(cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //12/01/2015
			IMatrix dphi = new IMatrix(aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //12/01/2015
			aux.copySubMatrix(0, 0, cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, phi); //12/01/2015
			aux.copySubMatrix(cartesianNodalCoordsMatrix.getNumCol(), 0, aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, dphi); //11/01/2015
			/////////////////////////////////////////////////////
			///acrescentado///
			////////////////////////////////////////////////////
			//			int position = 0;			
			//			Iterator<MfreeNode> newDgNodes = degsd.iterator();
			//			while (newDgNodes.hasNext()) {
			//				MfreeNode node = newDgNodes.next();
			//				int numberEnrichmentParameter = (node.getNumberOfDegreesOfFreedom() - orignalDOFsNode) / orignalDOFsNode;
			//				phiPenalty.setElement(position, phi.getElement(position));
			//				for (int i = 0; i < dphi.getNumRow(); i++) {
			//					dphiPenalty.setElement(i, position, dphi.getElement(i, position));						
			//				}
			//				position += 1 + numberEnrichmentParameter;
			//			}
			////////////////////////////////////////////////////
			////////////////////////////////////////////////////
			IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
			stateVariableOperator.transpose();
			IVector rPM = new IVector(stateVariableOperator.getNumRow());

			rPM.mul(stateVariableOperator, prescribedStateVariable);

			double weight = degeneration.getRepresentation().getWeight();
			double jac = boundaryElementAnalysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			rPM.scale(weight * jac * coeff);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			//int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
			//Alteração 
			ArrayList<Integer> degLocalEqn = new ArrayList<Integer>();
			//int[] degLocalEqn = new int[dgDOF];
			k = 0;
			int n = 0;

			while (dgNodes.hasNext()) {			
				MfreeNode node = dgNodes.next();		
				n = lookup(node.getLabel(), sd);		
				int nDOF = node.getNumberOfDegreesOfFreedom();		
				for (int i = 0; i < nDOF; i++) {
					degLocalEqn.add(k, cellEq.get(n).getIntPointValue(i));
					//degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);	
					k++;	
				}		
			}		
			//for (int i = 0; i < dgDOF; i++) {
			for (int i = 0; i < degLocalEqn.size(); i++) {
				//cellRPM.setElement(degLocalEqn[i], rPM.getElement(i));
				cellRPM.setElement(degLocalEqn.get(i), rPM.getElement(i));
			}			

			finalRPM.add(cellRPM);
			cellRPM.zero();
		}
		return (finalRPM);
	}

	/**
	 * Calculates the force vector N due to prescribed points forces.
	 * @param e The Boundary Element at the Natural Boundaries.
	 * @return The force vector N for this Boundary Element.
	 */
	/**
	@SuppressWarnings("unchecked")
	protected IVector getN(Element e) {
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		Shape shapeFEM = e.getShape();
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();	
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = e.getSupportDomain();

		int nod = e.getShape().getNumberOfNodes();
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedT = new IMatrix(nod, d);
		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				Node n = e.getNode(node).getNode();
				prescribedT.addElement(node, dir, n.getNodeValues(Node.PRE_DUAL_VARIABLE).getDoublePointValue(dir));
			}
		}

		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		Iterator<MfreeNode> sdNodes = sd.iterator();
		IVector cellN = new IVector(numberOfDegreesOfFreedom);
		IVector finalN = new IVector(numberOfDegreesOfFreedom);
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

		ArrayList<ElementNode> elementIncidence = e.getIncidence();

		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shapeFEM.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector prescribedForces = new IVector(boundaryElementAnalysisModel.getDominion());
			prescribedForces.mult(shapeFunction, prescribedT);
			IMatrix derivedShapeFunction = shapeFEM.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
			IVector phi = new IVector(shapeFEM.getNumberOfNodes());
			ArrayList<MfreeNode> sdDeg = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			ArrayList<MfreeNode> degsd = new ArrayList<MfreeNode>();
			int nn = 0;
			for (int n = 0; n < sdDeg.size(); ++n) {
				MfreeNode mfNode = sdDeg.get(n);
				for (int i = 0; i < elementIncidence.size(); ++i) {
					MfreeNode incidence = elementIncidence.get(i).getMfreeNode();
					if (mfNode.getX() == incidence.getX() && mfNode.getY() == incidence.getY()) {
						degsd.add(sdDeg.get(n));
						phi.setElement(nn, aux.getElement(0, n));
						++nn;
					}
				}
			}

			IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(null, phi, cartesianNodalCoordsMatrix);
			stateVariableOperator.transpose();
			IVector prescribedN = new IVector(stateVariableOperator.getNumRow());

			prescribedN.mul(stateVariableOperator, prescribedForces);

			double weight = degeneration.getRepresentation().getWeight();
			double jac = boundaryElementAnalysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double coeff = e.getElmCoefficient();
			prescribedN.scale(weight * jac * coeff);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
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
				cellN.setElement(degLocalEqn[i], prescribedN.getElement(i));			
			}	

			finalN.add(cellN);
			cellN.zero();
		}
		return (finalN);
	}
	 **/

	/**
	 * Calculates the force vector N due to prescribed points forces.
	 * @param e The Boundary Element at the Natural Boundaries.
	 * @return The force vector N for this Boundary Element.
	 */
	@SuppressWarnings("unchecked")
	protected IVector getN(Element e) {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		Shape shapeFEM = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = e.getSupportDomain();

		int nod = e.getShape().getNumberOfNodes();
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedT = new IMatrix(nod, d);
		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				Node n = e.getNode(node).getNode();
				prescribedT.addElement(node, dir, n.getNodeValues(Node.PRE_DUAL_VARIABLE).getDoublePointValue(dir));
			}
		}

		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		Iterator<MfreeNode> sdNodes = sd.iterator();
		IVector cellN = new IVector(numberOfDegreesOfFreedom);
		IVector finalN = new IVector(numberOfDegreesOfFreedom);
		ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());

		//////////////////////////////////////////////////////////////////////////////
		//HpCloudEnrichedShape enrichedShape = (HpCloudEnrichedShape) e.getMfreeShape();
		/////////////////////////////////////////////////////////////////////////////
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

		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

			///////////////////////////////////////////////////////////////////////////////
			//			IMatrix enrichedShapeFunction = enrichedShape.getShapeFunction(xq, nodes, elem);
			///////////////////////////////////////////////////////////////////////////////

			IVector shapeFunction = shapeFEM.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector prescribedForces = new IVector(boundaryElementAnalysisModel.getDominion());
			prescribedForces.mult(shapeFunction, prescribedT);
			IMatrix derivedShapeFunction = shapeFEM.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			IMatrix aux = (IMatrix) degeneration.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
			//IVector phi = new IVector(aux.getNumCol());
			IMatrix phi = new IMatrix(cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //11/01/2015
			//IMatrix dphi = new IMatrix(aux.getNumRow() - 1 , aux.getNumCol());
			IMatrix dphi = new IMatrix(aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol()); //11/01/2015
			//aux.getRow(0, phi);
			aux.copySubMatrix(0, 0, cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, phi); //11/01/2015
			//aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
			aux.copySubMatrix(cartesianNodalCoordsMatrix.getNumCol(), 0, aux.getNumRow() - cartesianNodalCoordsMatrix.getNumCol(), aux.getNumCol(), 0, 0, dphi); //11/01/2015
			IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
			stateVariableOperator.transpose();
			IVector prescribedN = new IVector(stateVariableOperator.getNumRow());

			prescribedN.mul(stateVariableOperator, prescribedForces);

			double weight = degeneration.getRepresentation().getWeight();
			double jac = boundaryElementAnalysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double coeff = e.getElmCoefficient();
			prescribedN.scale(weight * jac * coeff);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			//int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
			//////////////////////////////////////////////////////////////////////////
			/////////////////////////////////////////////////////////////////////////
			/////////////////////////////////////////////////////////////////////////
			//Inicio teste
			ArrayList<Integer> degenEqDof = new ArrayList<Integer>();
			int index1 = 0;
			int index2 = 0;
			while (dgNodes.hasNext()) {
				MfreeNode mfreeNode = dgNodes.next();
				index1 = lookup(mfreeNode.getLabel(), sd);
				int numberDOFPerNode = mfreeNode.getNumberOfDegreesOfFreedom();
				for (int i = 0; i < numberDOFPerNode; i++) {
					//degenEqDof.add(0);
					degenEqDof.add(index2, cellEq.get(index1).getIntPointValue(i));
					//degenEqDof.add(cellEq.get(index1).getIntPointValue(i)); //= cellEq.get(index1).getIntPointValue(i);
					index2++;
				}
			}
			//Fim teste 
			/////////////////////////////////////////////////////////////////////////
			////////////////////////////////////////////////////////////////////////
			///////////////////////////////////////////////////////////////////////
			//			int[] degLocalEqn = new int[dgDOF];
			//			k = 0;
			//			int n = 0;
			//
			//			while (dgNodes.hasNext()) {			
			//				MfreeNode node = dgNodes.next();		
			//				n = lookup(node.getLabel(), sd);		
			//				int nDOF = node.getNumberOfDegreesOfFreedom();		
			//				for (int i = 0; i < nDOF; i++) {		
			//					degLocalEqn[k] = cellEq.get(n).getIntPointValue(i);	
			//					k++;	
			//				}		
			//			}		
			//
			//			for (int i = 0; i < dgDOF; i++) {				
			//				cellN.setElement(degLocalEqn[i], prescribedN.getElement(i));			
			//			}
			for (int i = 0; i < degenEqDof.size(); i++) {				
				cellN.setElement(degenEqDof.get(i), prescribedN.getElement(i));			
			}	

			finalN.add(cellN);
			cellN.zero();
		}
		return (finalN);
	}
}
