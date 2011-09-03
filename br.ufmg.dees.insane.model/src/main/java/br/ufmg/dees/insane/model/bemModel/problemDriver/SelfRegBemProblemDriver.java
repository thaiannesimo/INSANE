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

package br.ufmg.dees.insane.model.bemModel.problemDriver;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**  A class defining a BEM problem driver for the Self Regular formulation.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */

public class SelfRegBemProblemDriver extends BemProblemDriver {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public String getLabel() {
		return "SelfRegBemProblemDriver";
	}

	@Override
	public IMatrix getA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * The method responsible to manage the different types of integration needed
	 * and return a matrix with the element coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param e The element to be integrated.
	 * @return The element e coefficients with the collocation point at cp.
	 */

	// Get element coefficients H, G and sef-reg term Tij.
	//   | Hij(n1) | Hij(n2) | ... | Hij(nn) |
	//   | ------- | ------- |-----| ------- |
	//   | Gij(n1) | Gij(n2) | ... | Gij(nn) |
	//   | ------- | ------- |-----| ------- |
	//   | Tij(sr) | ------- | ... | ------- |

	public IMatrix getCoefficients(Element e, Node cp) {

		// OBS. Considering that all nodes in an element has the same number of DoF.
		int iNodesPerElem	= e.getShape().getNumberOfNodes();
		int iDofPerNode		= cp.getNumberOfDegreesOfFreedom();
		int iDofPerElem		= iNodesPerElem * iDofPerNode;	

		// number of rows, 2 (H and G and Tij) * number of degree of freedom.
		IMatrix coefficients = new IMatrix(3 * iDofPerNode, iDofPerElem);
		coefficients.setZero();

		boolean singular = false;

		// check if any of the element nodes' points coincide with the collocation point.			
		for (int i = 0; i < iNodesPerElem; i++) {			
			if (cp.getPoint().equals(e.getNode(i).getPoint())) {
				singular = true;
			}			
		}

		if (singular) {
			integrateSingular(coefficients, e, cp);
		} else {
			integrateRegular(coefficients, e, cp, 10);
		}		

		return coefficients;	

	}	

	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param coefficients Matrix that will contain the integration coefficients.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the  regular integration
	 */

	private void integrateRegular(IMatrix coefficients, Element e, Node cp, int io) {

		// OBS. Considering constant integration order.
		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int iIntegrationOrder = io;

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF.
		int iNodesPerElem	= shape.getNumberOfNodes();
		int iDofPerNode	= cp.getNumberOfDegreesOfFreedom();	

		for (int k = 0; k < iIntegrationOrder; k++) {

			double[] naturalGaussCoords = new double[4];
			naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);			
			IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());			
			double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);			

			// OBS. For a 2D problem will have to return a Vector of size = 2. CREATE METHOD IN ANALYSIS MODEL
			IMatrix tangentVectors = derivedShapeFunction.multMatrixByMatrix(cartesianNodalCoordsMatrix);
			IVector vNormal = new IVector(2);
			vNormal.setElement(0, tangentVectors.getElement(0, 1));
			vNormal.setElement(1, -tangentVectors.getElement(0, 0));
			vNormal.scale(1 / vNormal.norm());

			// compute fundamental solutions
			IMatrix mUij = getFundamentalSolution().getUKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
			IMatrix mTij = getFundamentalSolution().getTKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

			// Loop over the element nodes
			for (int i = 0; i < iNodesPerElem; i++) {

				IMatrix scaledmQTij = mTij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);
				coefficients.addMatrix(scaledmQTij, 0, i * iDofPerNode);
				IMatrix scaledmUij = mUij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);						
				coefficients.addMatrix(scaledmUij, iDofPerNode, i * iDofPerNode);				

			}

			// self-reg term
			IMatrix scaledmPTij = mTij.scaleMatrix(jac * weight);
			coefficients.addMatrix(scaledmPTij, 2 * iDofPerNode, 0);

		}

	}

	/**
	 * The method responsible to evaluate the singular integrations.
	 * @param coefficients Matrix that will contain the integration coefficients.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @return The element e coefficients with the collocation point at cp.
	 */

	private IMatrix integrateSingular(IMatrix coefficients, Element e, Node cp) {

		// OBS. Considering constant integration order.
		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		IntegrationPoint iLogarithmicIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.LOGARITHMIC);
		int iIntegrationOrder = 10;

		// OBS. Each element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF.
		int iNodesPerElem	= shape.getNumberOfNodes();
		int iDofPerNode	= cp.getNumberOfDegreesOfFreedom();

		double c1 = getFundamentalSolution().getUC1Kernel(materialvalues);
		double c2 = getFundamentalSolution().getUC2Kernel(materialvalues);

		IVector vG1x = new IVector(2);		

		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------
		// INTEGRATION OF THE SINGULAR LOW KERNEL - G MATRIX
		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------

		// check which node coincides with the collocation point
		int iNodeLocId = 0;		
		for (int i = 0; i < iNodesPerElem; i++) {			
			if (cp.getPoint().equals(e.getNode(i).getPoint())) {
				iNodeLocId = i;
			}			
		}

		switch (iNodeLocId) {

		case 0:

			// -------------------------------------------------------------------------------
			// FIRST NODE SINGULAR - INTEGRATION OF THE SINGULAR LOW KERNEL - G MATRIX
			// -------------------------------------------------------------------------------		

			for (int k = 0; k < iIntegrationOrder; k++) {

				// evaluation of the regular part of the integrand using GAUSS QUADRATURE
				double[] naturalGaussCoords = new double[4];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				// Get the terms g1x (according to Huang 1993)
				IVector vUnit = new IVector(iNodesPerElem);
				vUnit.setElement(0, 1);

				IVector temp1 = new IVector(shapeFunction);
				temp1.sub(vUnit);
				IMatrix temp2 = new IMatrix(cartesianNodalCoordsMatrix);
				temp2.transpose();
				vG1x = temp2.mul(temp1);

				double dAux = naturalGaussCoords[0];
				dAux = dAux + 1;
				dAux = 2 / dAux;
				vG1x.scale(dAux);

				vG1x.setElement(0, vG1x.getElement(0) * vG1x.getElement(0));
				vG1x.setElement(1, vG1x.getElement(1) * vG1x.getElement(1));

				double dNonSing = -0.5 * (c1 * Math.log(vG1x.getElement(0) + vG1x.getElement(1)));

				// computation of the non-singular part of U_ij
				IMatrix mUij = new IMatrix(iDofPerNode, iDofPerNode);
				
				if (iDofPerNode == 1) {
					mUij.setElement(0, 0, c2 * dNonSing);
				}				

				if (iDofPerNode == 2) {
					IVector vDrDx = new IVector(2);
					cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDrDx);
					mUij.setElement(0, 0, c2 * (dNonSing + vDrDx.getElement(0) * vDrDx.getElement(0)));
					mUij.setElement(0, 1, c2 * vDrDx.getElement(0) * vDrDx.getElement(1));
					mUij.setElement(1, 0, mUij.getElement(0, 1));
					mUij.setElement(1, 1, c2 * (dNonSing + vDrDx.getElement(1) * vDrDx.getElement(1)));					
				}


				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {

					IMatrix scaledmUij = mUij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);						
					coefficients.addMatrix(scaledmUij, iDofPerNode, i * iDofPerNode);	

				}	




				// evaluation of the singular part of the integrand using LOGARITHMIC QUADRATURE
				naturalGaussCoords[0] = iLogarithmicIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				weight = iLogarithmicIntegrationPoints.getWeight(iIntegrationOrder - 1, k);				

				// define a new gauss point that is a function of the log intrinsic coordinate
				double dTemp = naturalGaussCoords[0];
				dTemp *= 2;
				dTemp -= 1;
				naturalGaussCoords[0] = dTemp;

				//evaluate new mapping function values and the Jacobian for the new Gauss point
				IVector shapeFunctionNew1 = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				IMatrix derivedShapeFunctionNew1 = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				double jacNew = analysisModel.getJacobianTransformation(derivedShapeFunctionNew1, cartesianNodalCoordsMatrix);

				// computation of the singular part of U_ij			
				
				for (int i = 0; i < iDofPerNode; i++) {					
					for (int j = 0; j < iDofPerNode; j++) {						
						if (i == j) {							
							mUij.setElement(i, j, 2 * c1 * c2);						
						} else {						
							mUij.setElement(i, j, 0);						
						}								
					}					
				}

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {

					IMatrix scaledmUij = mUij.scaleMatrix(shapeFunctionNew1.getElement(i) * jacNew * weight);						
					coefficients.addMatrix(scaledmUij, iDofPerNode, i * iDofPerNode);	

				}

			}

			break;

		case 1:        	
			// -------------------------------------------------------------------------------
			// SECOND NODE SINGULAR
			// -------------------------------------------------------------------------------

			for (int k = 0; k < iIntegrationOrder; k++) {

				// evaluation of the regular part of the integrand using GAUSS QUADRATURE
				double[] naturalGaussCoords = new double[4];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				// Get the terms g1x (according to Huang 1993)
				IVector vUnit = new IVector(iNodesPerElem);
				vUnit.setElement(1, 1);

				IVector temp1 = new IVector(shapeFunction);
				temp1.sub(vUnit);
				IMatrix temp2 = new IMatrix(cartesianNodalCoordsMatrix);
				temp2.transpose();
				vG1x = temp2.mul(temp1);

				double dAux = naturalGaussCoords[0];
				dAux = -dAux + 1;
				dAux = 2 / dAux;
				vG1x.scale(dAux);
				vG1x.setElement(0, vG1x.getElement(0) * vG1x.getElement(0));
				vG1x.setElement(1, vG1x.getElement(1) * vG1x.getElement(1));

				double dNonSing = -0.5 * (c1 * Math.log(vG1x.getElement(0) + vG1x.getElement(1)));				

				// computation of the non-singular part of U_ij
				IMatrix mUij = new IMatrix(iDofPerNode, iDofPerNode);

				if (iDofPerNode == 1) {
					mUij.setElement(0, 0, c2 * dNonSing);
				}				

				if (iDofPerNode == 2) {
					IVector vDrDx = new IVector(2);
					cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDrDx);
					mUij.setElement(0, 0, c2 * (dNonSing + vDrDx.getElement(0) * vDrDx.getElement(0)));
					mUij.setElement(0, 1, c2 * vDrDx.getElement(0) * vDrDx.getElement(1));
					mUij.setElement(1, 0, mUij.getElement(0, 1));
					mUij.setElement(1, 1, c2 * (dNonSing + vDrDx.getElement(1) * vDrDx.getElement(1)));					
				}				

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {

					IMatrix scaledmUij = mUij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);						
					coefficients.addMatrix(scaledmUij, iDofPerNode, i * iDofPerNode);	

				}	




				// evaluation of the singular part of the integrand using LOGARITHMIC QUADRATURE

				naturalGaussCoords[0] = iLogarithmicIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				weight = iLogarithmicIntegrationPoints.getWeight(iIntegrationOrder - 1, k);				

				// define a new gauss point that is a function of the log intrinsic coordinate
				double dTemp = naturalGaussCoords[0];
				dTemp *= -2;
				dTemp += 1;
				naturalGaussCoords[0] = dTemp;

				//evaluate new mapping function values and the Jacobian for the new gauss point
				IVector shapeFunctionNew1 = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				IMatrix derivedShapeFunctionNew1 = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				double jacNew = analysisModel.getJacobianTransformation(derivedShapeFunctionNew1, cartesianNodalCoordsMatrix);

				// computation of the singular part of U_ij

				for (int i = 0; i < iDofPerNode; i++) {					
					for (int j = 0; j < iDofPerNode; j++) {						
						if (i == j) {							
							mUij.setElement(i, j, 2 * c1 * c2);						
						} else {						
							mUij.setElement(i, j, 0);					
						}								
					}					
				}

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {

					IMatrix scaledmUij = mUij.scaleMatrix(shapeFunctionNew1.getElement(i) * jacNew * weight);						
					coefficients.addMatrix(scaledmUij, iDofPerNode, i * iDofPerNode);	

				}		

			}

			break;

		case 2:
			// -------------------------------------------------------------------------------
			// THIRD NODE SINGULAR
			// -------------------------------------------------------------------------------	

			for (int k = 0; k < iIntegrationOrder; k++) {

				// evaluation of the regular part of the integrand using GAUSS QUADRATURE
				double[] naturalGaussCoords = new double[4];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				// Get the terms g1x (according to Huang 1993)
				IVector vUnit = new IVector(iNodesPerElem);
				vUnit.setElement(2, 1);

				IVector temp1 = new IVector(shapeFunction);
				temp1.sub(vUnit);
				IMatrix temp2 = new IMatrix(cartesianNodalCoordsMatrix);
				temp2.transpose();
				vG1x = temp2.mul(temp1);

				double dAux = naturalGaussCoords[0];
				dAux = 1 / dAux;
				vG1x.scale(dAux);
				vG1x.setElement(0, vG1x.getElement(0) * vG1x.getElement(0));
				vG1x.setElement(1, vG1x.getElement(1) * vG1x.getElement(1));

				double dNonSing = -0.5 * (c1 * Math.log(vG1x.getElement(0) + vG1x.getElement(1)));

				// computation of the non-singular part of U_ij
				IMatrix mUij = new IMatrix(iDofPerNode, iDofPerNode);

				if (iDofPerNode == 1) {
					mUij.setElement(0, 0, c2 * dNonSing);
				}				

				if (iDofPerNode == 2) {
					IVector vDrDx = new IVector(2);
					cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDrDx);
					mUij.setElement(0, 0, c2 * (dNonSing + vDrDx.getElement(0) * vDrDx.getElement(0)));
					mUij.setElement(0, 1, c2 * vDrDx.getElement(0) * vDrDx.getElement(1));
					mUij.setElement(1, 0, mUij.getElement(0, 1));
					mUij.setElement(1, 1, c2 * (dNonSing + vDrDx.getElement(1) * vDrDx.getElement(1)));					
				}

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {

					IMatrix scaledmUij = mUij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);						
					coefficients.addMatrix(scaledmUij, iDofPerNode, i * iDofPerNode);	

				}	




				// evaluation of the singular part of the integrand using LOGARITHMIC QUADRATURE

				// OBS. Using the class INaturalCoords only to reorder the the Gauss points in a double array nc.toDouble();.
				naturalGaussCoords[0] = iLogarithmicIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				weight = iLogarithmicIntegrationPoints.getWeight(iIntegrationOrder - 1, k);					

				// define a new gauss point that is a function of the log intrinsic coordinate
				double[] intrinsicNewGaussCoords1 = new double[4];
				double[] intrinsicNewGaussCoords2 = new double[4];				
				double dTemp = naturalGaussCoords[0];
				intrinsicNewGaussCoords1[0] = dTemp;
				intrinsicNewGaussCoords2[0] = -dTemp;

				//evaluate new mapping function values and the Jacobian for the new gauss point
				IVector shapeFunctionNew1 = shape.getShapeFunction(intrinsicNewGaussCoords1, cartesianNodalCoordsMatrix);
				IVector shapeFunctionNew2 = shape.getShapeFunction(intrinsicNewGaussCoords2, cartesianNodalCoordsMatrix);
				IMatrix derivedShapeFunctionNew1 = shape.getDerivedShapeFunction(intrinsicNewGaussCoords1, cartesianNodalCoordsMatrix);
				IMatrix derivedShapeFunctionNew2 = shape.getDerivedShapeFunction(intrinsicNewGaussCoords2, cartesianNodalCoordsMatrix);
				double jacNew1 = analysisModel.getJacobianTransformation(derivedShapeFunctionNew1, cartesianNodalCoordsMatrix);
				double jacNew2 = analysisModel.getJacobianTransformation(derivedShapeFunctionNew2, cartesianNodalCoordsMatrix);

				// computation of the singular part of U_ij

				for (int i = 0; i < iDofPerNode; i++) {					
					for (int j = 0; j < iDofPerNode; j++) {						
						if (i == j) {							
							mUij.setElement(i, j, c1 * c2);						
						} else {						
							mUij.setElement(i, j, 0);						
						}								
					}					
				}
				
				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {

					IMatrix scaledmUij = mUij.scaleMatrix((shapeFunctionNew1.getElement(i) * jacNew1 + shapeFunctionNew2.getElement(i) * jacNew2) * weight);						
					coefficients.addMatrix(scaledmUij, iDofPerNode, i * iDofPerNode);	

				}

			}

			break;

		default:
			break;
		}

		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------
		// REGULAR INTEGRATION OF THE HIGH KERNEL - H MATRIX AND SELF-REGULAR Tij FREETERM
		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------

		for (int k = 0; k < iIntegrationOrder; k++) {

			double[] naturalGaussCoords = new double[4];
			naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);			
			IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());			
			double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);			

			// OBS. For a 2D problem will have to return a Vector of size = 2. CREATE METHOD IN ANALYSIS MODEL
			IMatrix tangentVectors = derivedShapeFunction.multMatrixByMatrix(cartesianNodalCoordsMatrix);
			IVector vNormal = new IVector(2);
			vNormal.setElement(0, tangentVectors.getElement(0, 1));
			vNormal.setElement(1, -tangentVectors.getElement(0, 0));
			vNormal.scale(1 / vNormal.norm());

			// compute fundamental solutions
			IMatrix mTij = getFundamentalSolution().getTKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

			// Loop over the element nodes
			for (int i = 0; i < iNodesPerElem; i++) {

				IMatrix scaledmQTij = mTij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);
				coefficients.addMatrix(scaledmQTij, 0, i * iDofPerNode);

			}

			IMatrix scaledmPTij = mTij.scaleMatrix(jac * weight);
			coefficients.addMatrix(scaledmPTij, 2 * iDofPerNode, 0);

		}

		return  coefficients;

	}

	@Override
	public IVector getE(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getF(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIncrementalA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIncrementalB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public String getStateVariableLabel() {
		return "Displacements";
	}

	/** {@inheritDoc} */
	@Override
	public String getDerivedStateVariableLabel() {
		return "Velocities";
	}

	/** {@inheritDoc} */
	@Override
	public String getSecondDerivedStateVariableLabel() {
		return "Accelerations";
	}

	/** {@inheritDoc} */
	@Override
	public String getDualVariableLabel() {
		return "Force";
	}

	/** {@inheritDoc} */
	@Override
	public String getUnknownDualVariableLabel() {
		return "Reactions";
	}

	/** {@inheritDoc} */
	@Override
	public String getInternalVariableLabel() {
		return "GeneralizedStrains";
	}

	/** {@inheritDoc} */
	@Override
	public String getInternalDualVariableLabel() {
		return "GeneralizedStresses";
	}

	/** {@inheritDoc} */
	@Override
	public String getMPInternalVariableLabel() {
		return "Strain";
	}

	/** {@inheritDoc} */
	@Override
	public String getMPInternalDualVariableLabel() {
		return "Stress";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientALabel() {
		return "Mass";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientBLabel() {
		return "Damping";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientCLabel() {
		return "Stiffness";
	}

	@Override
	public boolean isCombinable(AnalysisModel a) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public IVector getRpm(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

}
