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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryOuterBoundary;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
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

	/** {@inheritDoc} */
	public HashMap<String, IMatrix> getCoefficients(BemElement e, BemNode cp) {	

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		boolean singular = e.containNode(cp);
		int d = e.getAnalysisModel().getDominion();		

		if (e instanceof BemBoundaryElement) {
			BemBoundaryElement be = (BemBoundaryElement) e;
			if (singular) {				
				if (d == 2) { integrateSingular2D(coefficients, be, cp);
				} else { integrateSingular3D(coefficients, be, cp);
				}
			} else {
				if (d == 2) { integrateRegular2D(coefficients, be, cp, 10);
				} else { integrateRegular3D(coefficients, be, cp, 10, 10);
				}
			}			
		}

		if (e instanceof BemDomainCell) {
			BemDomainCell dc = (BemDomainCell) e;
			if (singular) {				
				if (d == 2) { integrateSingular2D(coefficients, dc, cp);
				} else { integrateSingular3D(coefficients, dc, cp);
				}
			} else {
				if (d == 2) { integrateRegular2D(coefficients, dc, cp, 10, 10);
				} else { integrateRegular3D(coefficients, dc, cp, 8, 8, 8);
				}
			}			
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
	private void integrateRegular2D(HashMap<String, IMatrix> coefficients, BemBoundaryElement e, BemNode cp, int io) {

		// OBS. Considering constant integration order.
		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int iIntegrationOrder = io;

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF and DIV (dual internal variables)
		int iNodesPerElem = shape.getNumberOfNodes();
		int iDoF = cp.getNumberOfDegreesOfFreedom();
		int dominion = e.getAnalysisModel().getDominion();
		int iDIV = e.getAnalysisModel().getNumberOfDualInternalVariables();

		// displacement BIE coefficients (SR = SELF-REG)
		coefficients.put("mTij", new IMatrix(iDoF, iDoF * iNodesPerElem));  coefficients.get("mTij").setZero();
		coefficients.put("mUij", new IMatrix(iDoF, iDoF * iNodesPerElem));  coefficients.get("mUij").setZero();
		coefficients.put("mTijSR", new IMatrix(iDoF, iDoF)); 				coefficients.get("mTijSR").setZero();

		// stress BIE coefficients (SR = SELF-REG)
		coefficients.put("mSij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mSij").setZero();
		coefficients.put("mDij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mDij").setZero();
		coefficients.put("mxSijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mxSijSR").setZero();
		coefficients.put("mnDijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mnDijSR").setZero();
		coefficients.put("mSijSR", new IMatrix(iDIV, iDoF));                coefficients.get("mSijSR").setZero();

		// strain BIE coefficients (SR = SELF-REG)
		coefficients.put("mSeij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mSeij").setZero();
		coefficients.put("mDeij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mDeij").setZero();
		coefficients.put("mxSeijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mxSeijSR").setZero();
		coefficients.put("mnDeijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mnDeijSR").setZero();
		coefficients.put("mSeijSR", new IMatrix(iDIV, iDoF));                coefficients.get("mSeijSR").setZero();

		for (int i = 0; i < iIntegrationOrder; i++) {

			double[] naturalGaussCoords = new double[1];
			naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);			
			IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());			
			double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
			double jac = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);			

			IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

			// compute fundamental solutions
			IMatrix fundTij = getFundamentalSolution().getTKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
			IMatrix fundUij = getFundamentalSolution().getUKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);			
			IMatrix fundSij = getFundamentalSolution().getSKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
			IMatrix fundDij = getFundamentalSolution().getDKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
			IMatrix fundSeij = getFundamentalSolution().getSeKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
			IMatrix fundDeij = getFundamentalSolution().getDeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

			// Loop over the element nodes
			for (int k = 0; k < iNodesPerElem; k++) {

				// displacement BIE terms
				IMatrix scaledmQTij = fundTij.scaleMatrix(shapeFunction.getElement(k) * jac * weight);
				coefficients.get("mTij").addMatrix(scaledmQTij, 0, k * iDoF);
				IMatrix scaledmQUij = fundUij.scaleMatrix(shapeFunction.getElement(k) * jac * weight);						
				coefficients.get("mUij").addMatrix(scaledmQUij, 0, k * iDoF);	

				// stress BIE terms
				IMatrix scaledmQSij = fundSij.scaleMatrix(shapeFunction.getElement(k) * jac * weight);
				coefficients.get("mSij").addMatrix(scaledmQSij, 0, k * iDoF);
				IMatrix scaledmQDij = fundDij.scaleMatrix(shapeFunction.getElement(k) * jac * weight);						
				coefficients.get("mDij").addMatrix(scaledmQDij, 0, k * iDoF);

				// strain BIE terms
				IMatrix scaledmQSeij = fundSeij.scaleMatrix(shapeFunction.getElement(k) * jac * weight);
				coefficients.get("mSeij").addMatrix(scaledmQSeij, 0, k * iDoF);
				IMatrix scaledmQDeij = fundDeij.scaleMatrix(shapeFunction.getElement(k) * jac * weight);						
				coefficients.get("mDeij").addMatrix(scaledmQDeij, 0, k * iDoF);

			}

			// displacement BIE self-regular term
			IMatrix scaledmPTij = fundTij.scaleMatrix(jac * weight);
			coefficients.get("mTijSR").addMatrix(scaledmPTij, 0, 0);

			// stress BIE self-regular terms
			IMatrix scaledmPSij = fundSij.scaleMatrix(jac * weight);
			coefficients.get("mSijSR").addMatrix(scaledmPSij, 0, 0);
			for (int k = 0; k < dominion; k++) {				
				IMatrix scaledmxSmij = fundSij.scaleMatrix(cartesianGaussPoint.getCoords()[k] * jac * weight);
				coefficients.get("mxSijSR").addMatrix(scaledmxSmij, 0, k * iDoF);				
				IMatrix scaledmnDmij = fundDij.scaleMatrix(vNormal.getElement(k) * jac * weight);
				coefficients.get("mnDijSR").addMatrix(scaledmnDmij, 0, k * iDoF);
			}

			// strain BIE self-regular terms
			IMatrix scaledmPSeij = fundSeij.scaleMatrix(jac * weight);
			coefficients.get("mSeijSR").addMatrix(scaledmPSeij, 0, 0);
			for (int k = 0; k < dominion; k++) {				
				IMatrix scaledmxSemij = fundSeij.scaleMatrix(cartesianGaussPoint.getCoords()[k] * jac * weight);
				coefficients.get("mxSeijSR").addMatrix(scaledmxSemij, 0, k * iDoF);
				IMatrix scaledmnDemij = fundDeij.scaleMatrix(vNormal.getElement(k) * jac * weight);
				coefficients.get("mnDeijSR").addMatrix(scaledmnDemij, 0, k * iDoF);	
			}

		}

	}

	/**
	 * The method responsible to evaluate the singular integrations.
	 * @param coefficients Matrix that will contain the integration coefficients.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 */
	private void integrateSingular2D(HashMap<String, IMatrix> coefficients, BemBoundaryElement e, BemNode cp) {

		// OBS. Considering constant integration order.
		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		IntegrationPoint iLogarithmicIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.LOGARITHMIC);
		int iIntegrationOrder = 8;

		// OBS. Each element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF and DIV (dual internal variables)
		int iNodesPerElem = shape.getNumberOfNodes();
		int iDoF = cp.getNumberOfDegreesOfFreedom();
		int dominion = e.getAnalysisModel().getDominion();
		int iDIV = e.getAnalysisModel().getNumberOfDualInternalVariables();

		// displacement BIE coefficients (SR = SELF-REG)
		coefficients.put("mTij", new IMatrix(iDoF, iDoF * iNodesPerElem));  coefficients.get("mTij").setZero();
		coefficients.put("mUij", new IMatrix(iDoF, iDoF * iNodesPerElem));  coefficients.get("mUij").setZero();
		coefficients.put("mTijSR", new IMatrix(iDoF, iDoF)); 				coefficients.get("mTijSR").setZero();

		// stress BIE coefficients (SR = SELF-REG)
		coefficients.put("mSij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mSij").setZero();
		coefficients.put("mDij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mDij").setZero();
		coefficients.put("mxSijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mxSijSR").setZero();
		coefficients.put("mnDijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mnDijSR").setZero();
		coefficients.put("mSijSR", new IMatrix(iDIV, iDoF));                coefficients.get("mSijSR").setZero();

		// strain BIE coefficients (SR = SELF-REG)
		coefficients.put("mSeij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mSeij").setZero();
		coefficients.put("mDeij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mDeij").setZero();
		coefficients.put("mxSeijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mxSeijSR").setZero();
		coefficients.put("mnDeijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mnDeijSR").setZero();
		coefficients.put("mSeijSR", new IMatrix(iDIV, iDoF));                coefficients.get("mSeijSR").setZero();

		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------
		// REGULAR INTEGRATION: OF THE HIGH KERNEL H MATRIX (Tij*) & SELF-REGULAR Tij* FREETERM & Dij e Sij.
		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------

		for (int k = 0; k < iIntegrationOrder; k++) {

			double[] naturalGaussCoords = new double[1];
			naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);			
			IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());			
			double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
			double jac = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);			

			IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);  

			// compute fundamental solutions
			IMatrix fundTij = getFundamentalSolution().getTKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);			
			IMatrix fundSij = getFundamentalSolution().getSKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
			IMatrix fundDij = getFundamentalSolution().getDKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
			IMatrix fundSeij = getFundamentalSolution().getSeKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
			IMatrix fundDeij = getFundamentalSolution().getDeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

			// Loop over the element nodes
			for (int i = 0; i < iNodesPerElem; i++) {

				// displacement BIE term
				IMatrix scaledmQTij = fundTij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);
				coefficients.get("mTij").addMatrix(scaledmQTij, 0, i * iDoF);

				// stress BIE terms
				IMatrix scaledmQSij = fundSij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);
				coefficients.get("mSij").addMatrix(scaledmQSij, 0, i * iDoF);
				IMatrix scaledmQDij = fundDij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);						
				coefficients.get("mDij").addMatrix(scaledmQDij, 0, i * iDoF);

				// strain BIE terms
				IMatrix scaledmQSeij = fundSeij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);
				coefficients.get("mSeij").addMatrix(scaledmQSeij, 0, i * iDoF);
				IMatrix scaledmQDeij = fundDeij.scaleMatrix(shapeFunction.getElement(i) * jac * weight);						
				coefficients.get("mDeij").addMatrix(scaledmQDeij, 0, i * iDoF);

			}

			// displacement BIE self-regular term
			IMatrix scaledmPTij = fundTij.scaleMatrix(jac * weight);
			coefficients.get("mTijSR").addMatrix(scaledmPTij, 0, 0);

			// stress BIE self-regular terms
			IMatrix scaledmPSij = fundSij.scaleMatrix(jac * weight);
			coefficients.get("mSijSR").addMatrix(scaledmPSij, 0, 0);
			for (int i = 0; i < dominion; i++) {				
				IMatrix scaledmxSmij = fundSij.scaleMatrix(cartesianGaussPoint.getCoords()[i] * jac * weight);
				coefficients.get("mxSijSR").addMatrix(scaledmxSmij, 0, i * iDoF);				
				IMatrix scaledmnDmij = fundDij.scaleMatrix(vNormal.getElement(i) * jac * weight);
				coefficients.get("mnDijSR").addMatrix(scaledmnDmij, 0, i * iDoF);
			}

			// strain BIE self-regular terms
			IMatrix scaledmPSeij = fundSeij.scaleMatrix(jac * weight);
			coefficients.get("mSeijSR").addMatrix(scaledmPSeij, 0, 0);
			for (int i = 0; i < dominion; i++) {				
				IMatrix scaledmxSemij = fundSeij.scaleMatrix(cartesianGaussPoint.getCoords()[i] * jac * weight);
				coefficients.get("mxSeijSR").addMatrix(scaledmxSemij, 0, i * iDoF);
				IMatrix scaledmnDemij = fundDeij.scaleMatrix(vNormal.getElement(i) * jac * weight);
				coefficients.get("mnDeijSR").addMatrix(scaledmnDemij, 0, i * iDoF);	
			}

		}




		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------
		// INTEGRATION OF THE SINGULAR LOW KERNEL - G MATRIX (Uij*)
		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------

		// check which node coincides with the collocation point
		int iNodeLocId = e.whichNode(cp);

		double c1 = getFundamentalSolution().getUC1Kernel(materialvalues);
		double c2 = getFundamentalSolution().getUC2Kernel(materialvalues);

		IVector vG1x = new IVector(2);

		switch (iNodeLocId) {

		case 0:

			// -------------------------------------------------------------------------------
			// FIRST NODE SINGULAR - INTEGRATION OF THE SINGULAR LOW KERNEL - G MATRIX (Uij*)
			// -------------------------------------------------------------------------------		

			for (int k = 0; k < iIntegrationOrder; k++) {

				// evaluation of the regular part of the integrand using GAUSS QUADRATURE
				double[] naturalGaussCoords = new double[1];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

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
				IMatrix mUij = new IMatrix(iDoF, iDoF);

				if (iDoF == 1) {
					mUij.setElement(0, 0, c2 * dNonSing);
				}				

				if (iDoF == 2) {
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
					coefficients.get("mUij").addMatrix(scaledmUij, 0, i * iDoF);	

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
				IVector shapeFunctionNew1 = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunctionNew1 = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				double jacNew = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunctionNew1, cartesianNodalCoordsMatrix);

				// computation of the singular part of U_ij			

				for (int i = 0; i < iDoF; i++) {					
					for (int j = 0; j < iDoF; j++) {						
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
					coefficients.get("mUij").addMatrix(scaledmUij, 0, i * iDoF);	

				}

			}

			break;

		case 1:        	
			// -------------------------------------------------------------------------------
			// SECOND NODE SINGULAR - INTEGRATION OF THE SINGULAR LOW KERNEL - G MATRIX (Uij*)
			// -------------------------------------------------------------------------------

			for (int k = 0; k < iIntegrationOrder; k++) {

				// evaluation of the regular part of the integrand using GAUSS QUADRATURE
				double[] naturalGaussCoords = new double[1];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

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
				IMatrix mUij = new IMatrix(iDoF, iDoF);

				if (iDoF == 1) {
					mUij.setElement(0, 0, c2 * dNonSing);
				}				

				if (iDoF == 2) {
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
					coefficients.get("mUij").addMatrix(scaledmUij, 0, i * iDoF);	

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
				IVector shapeFunctionNew1 = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunctionNew1 = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				double jacNew = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunctionNew1, cartesianNodalCoordsMatrix);

				// computation of the singular part of U_ij

				for (int i = 0; i < iDoF; i++) {					
					for (int j = 0; j < iDoF; j++) {						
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
					coefficients.get("mUij").addMatrix(scaledmUij, 0, i * iDoF);	

				}		

			}

			break;

		case 2:
			// -------------------------------------------------------------------------------
			// THIRD NODE SINGULAR - INTEGRATION OF THE SINGULAR LOW KERNEL - G MATRIX (Uij*)
			// -------------------------------------------------------------------------------	

			for (int k = 0; k < iIntegrationOrder; k++) {

				// evaluation of the regular part of the integrand using GAUSS QUADRATURE
				double[] naturalGaussCoords = new double[1];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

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
				IMatrix mUij = new IMatrix(iDoF, iDoF);

				if (iDoF == 1) {
					mUij.setElement(0, 0, c2 * dNonSing);
				}				

				if (iDoF == 2) {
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
					coefficients.get("mUij").addMatrix(scaledmUij, 0, i * iDoF);	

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
				IVector shapeFunctionNew1 = shape.getShapeFunction(intrinsicNewGaussCoords1, cartesianNodalCoordsMatrix, lb);
				IVector shapeFunctionNew2 = shape.getShapeFunction(intrinsicNewGaussCoords2, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunctionNew1 = shape.getDerivedShapeFunction(intrinsicNewGaussCoords1, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunctionNew2 = shape.getDerivedShapeFunction(intrinsicNewGaussCoords2, cartesianNodalCoordsMatrix, lb);
				double jacNew1 = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunctionNew1, cartesianNodalCoordsMatrix);
				double jacNew2 = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunctionNew2, cartesianNodalCoordsMatrix);

				// computation of the singular part of U_ij

				for (int i = 0; i < iDoF; i++) {					
					for (int j = 0; j < iDoF; j++) {						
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
					coefficients.get("mUij").addMatrix(scaledmUij, 0, i * iDoF);	

				}

			}

			break;

		default:
			break;
		}

	}

	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param coefficients Matrix that will contain the integration coefficients.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param xsiIntegrationOrder The first direction integration order to be used in the regular integration
	 * @param etaIntegrationOrder The second direction integration order to be used in the regular integration
	 */	
	private void integrateRegular3D(HashMap<String, IMatrix> coefficients, BemBoundaryElement e, BemNode cp, int xsiIntegrationOrder, int etaIntegrationOrder) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF and DIV (dual internal variables)
		int iNodesPerElem = shape.getNumberOfNodes();
		int iDoF = cp.getNumberOfDegreesOfFreedom();
		int dominion = e.getAnalysisModel().getDominion();
		int iDIV = e.getAnalysisModel().getNumberOfDualInternalVariables();

		// displacement BIE coefficients (SR = SELF-REG)
		coefficients.put("mTij", new IMatrix(iDoF, iDoF * iNodesPerElem));  coefficients.get("mTij").setZero();
		coefficients.put("mUij", new IMatrix(iDoF, iDoF * iNodesPerElem));  coefficients.get("mUij").setZero();
		coefficients.put("mTijSR", new IMatrix(iDoF, iDoF)); 				coefficients.get("mTijSR").setZero();

		// stress BIE coefficients (SR = SELF-REG)
		coefficients.put("mSij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mSij").setZero();
		coefficients.put("mDij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mDij").setZero();
		coefficients.put("mxSijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mxSijSR").setZero();
		coefficients.put("mnDijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mnDijSR").setZero();
		coefficients.put("mSijSR", new IMatrix(iDIV, iDoF));                coefficients.get("mSijSR").setZero();

		// strain BIE coefficients (SR = SELF-REG)
		coefficients.put("mSeij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mSeij").setZero();
		coefficients.put("mDeij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mDeij").setZero();
		coefficients.put("mxSeijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mxSeijSR").setZero();
		coefficients.put("mnDeijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mnDeijSR").setZero();
		coefficients.put("mSeijSR", new IMatrix(iDIV, iDoF));                coefficients.get("mSeijSR").setZero();

		for (int i = 0; i < xsiIntegrationOrder; i++) {			

			for (int j = 0; j < etaIntegrationOrder; j++) {

				double[] naturalGaussCoords = new double[2];

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
				double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

				naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
				double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());				
				double jac = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

				// compute fundamental solutions
				IMatrix fundTij = getFundamentalSolution().getTKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				IMatrix fundUij = getFundamentalSolution().getUKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);			
				IMatrix fundSij = getFundamentalSolution().getSKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				IMatrix fundDij = getFundamentalSolution().getDKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
				IMatrix fundSeij = getFundamentalSolution().getSeKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				IMatrix fundDeij = getFundamentalSolution().getDeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

				// Loop over the element nodes
				for (int k = 0; k < iNodesPerElem; k++) {

					// displacement BIE terms
					IMatrix scaledmQTij = fundTij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mTij").addMatrix(scaledmQTij, 0, k * iDoF);
					IMatrix scaledmQUij = fundUij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);						
					coefficients.get("mUij").addMatrix(scaledmQUij, 0, k * iDoF);	

					// stress BIE terms
					IMatrix scaledmQSij = fundSij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mSij").addMatrix(scaledmQSij, 0, k * iDoF);
					IMatrix scaledmQDij = fundDij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);						
					coefficients.get("mDij").addMatrix(scaledmQDij, 0, k * iDoF);

					// strain BIE terms
					IMatrix scaledmQSeij = fundSeij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mSeij").addMatrix(scaledmQSeij, 0, k * iDoF);
					IMatrix scaledmQDeij = fundDeij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);						
					coefficients.get("mDeij").addMatrix(scaledmQDeij, 0, k * iDoF);

				}

				// displacement BIE self-regular term
				IMatrix scaledmPTij = fundTij.scaleMatrix(jac * xsiWeight * etaWeight);
				coefficients.get("mTijSR").addMatrix(scaledmPTij, 0, 0);

				// stress BIE self-regular terms
				IMatrix scaledmPSij = fundSij.scaleMatrix(jac * xsiWeight * etaWeight);
				coefficients.get("mSijSR").addMatrix(scaledmPSij, 0, 0);
				for (int k = 0; k < dominion; k++) {				
					IMatrix scaledmxSmij = fundSij.scaleMatrix(cartesianGaussPoint.getCoords()[k] * jac * xsiWeight * etaWeight);
					coefficients.get("mxSijSR").addMatrix(scaledmxSmij, 0, k * iDoF);				
					IMatrix scaledmnDmij = fundDij.scaleMatrix(vNormal.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mnDijSR").addMatrix(scaledmnDmij, 0, k * iDoF);
				}

				// strain BIE self-regular terms
				IMatrix scaledmPSeij = fundSeij.scaleMatrix(jac * xsiWeight * etaWeight);
				coefficients.get("mSeijSR").addMatrix(scaledmPSeij, 0, 0);
				for (int k = 0; k < dominion; k++) {				
					IMatrix scaledmxSemij = fundSeij.scaleMatrix(cartesianGaussPoint.getCoords()[k] * jac * xsiWeight * etaWeight);
					coefficients.get("mxSeijSR").addMatrix(scaledmxSemij, 0, k * iDoF);
					IMatrix scaledmnDemij = fundDeij.scaleMatrix(vNormal.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mnDeijSR").addMatrix(scaledmnDemij, 0, k * iDoF);	
				}

			}

		}

	}

	/**
	 * The method responsible to evaluate the singular integrations.
	 * @param coefficients Matrix that will contain the integration coefficients.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 */	
	private void integrateSingular3D(HashMap<String, IMatrix> coefficients, BemBoundaryElement e, BemNode cp) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int xsiIntegrationOrder = 8;
		int etaIntegrationOrder = 8;

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF and DIV (dual internal variables)
		int iNodesPerElem = shape.getNumberOfNodes();
		int iDoF = cp.getNumberOfDegreesOfFreedom();
		int dominion = e.getAnalysisModel().getDominion();
		int iDIV = e.getAnalysisModel().getNumberOfDualInternalVariables();

		// displacement BIE coefficients (SR = SELF-REG)
		coefficients.put("mTij", new IMatrix(iDoF, iDoF * iNodesPerElem));  coefficients.get("mTij").setZero();
		coefficients.put("mUij", new IMatrix(iDoF, iDoF * iNodesPerElem));  coefficients.get("mUij").setZero();
		coefficients.put("mTijSR", new IMatrix(iDoF, iDoF)); 				coefficients.get("mTijSR").setZero();

		// stress BIE coefficients (SR = SELF-REG)
		coefficients.put("mSij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mSij").setZero();
		coefficients.put("mDij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mDij").setZero();
		coefficients.put("mxSijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mxSijSR").setZero();
		coefficients.put("mnDijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mnDijSR").setZero();
		coefficients.put("mSijSR", new IMatrix(iDIV, iDoF));                coefficients.get("mSijSR").setZero();

		// strain BIE coefficients (SR = SELF-REG)
		coefficients.put("mSeij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mSeij").setZero();
		coefficients.put("mDeij", new IMatrix(iDIV, iDoF * iNodesPerElem));  coefficients.get("mDeij").setZero();
		coefficients.put("mxSeijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mxSeijSR").setZero();
		coefficients.put("mnDeijSR", new IMatrix(iDIV, dominion * iDoF));    coefficients.get("mnDeijSR").setZero();
		coefficients.put("mSeijSR", new IMatrix(iDIV, iDoF));                coefficients.get("mSeijSR").setZero();

		for (int i = 0; i < xsiIntegrationOrder; i++) {			

			for (int j = 0; j < etaIntegrationOrder; j++) {

				double[] naturalGaussCoords = new double[2];

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
				double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

				naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
				double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());				
				double jac = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

				// compute fundamental solutions
				IMatrix fundTij = getFundamentalSolution().getTKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);		
				IMatrix fundSij = getFundamentalSolution().getSKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				IMatrix fundDij = getFundamentalSolution().getDKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
				IMatrix fundSeij = getFundamentalSolution().getSeKernel(cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				IMatrix fundDeij = getFundamentalSolution().getDeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

				// Loop over the element nodes
				for (int k = 0; k < iNodesPerElem; k++) {

					// displacement BIE terms
					IMatrix scaledmQTij = fundTij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mTij").addMatrix(scaledmQTij, 0, k * iDoF);

					// stress BIE terms
					IMatrix scaledmQSij = fundSij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mSij").addMatrix(scaledmQSij, 0, k * iDoF);
					IMatrix scaledmQDij = fundDij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);						
					coefficients.get("mDij").addMatrix(scaledmQDij, 0, k * iDoF);

					// strain BIE terms
					IMatrix scaledmQSeij = fundSeij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mSeij").addMatrix(scaledmQSeij, 0, k * iDoF);
					IMatrix scaledmQDeij = fundDeij.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);						
					coefficients.get("mDeij").addMatrix(scaledmQDeij, 0, k * iDoF);

				}

				// displacement BIE self-regular term
				IMatrix scaledmPTij = fundTij.scaleMatrix(jac * xsiWeight * etaWeight);
				coefficients.get("mTijSR").addMatrix(scaledmPTij, 0, 0);

				// stress BIE self-regular terms
				IMatrix scaledmPSij = fundSij.scaleMatrix(jac * xsiWeight * etaWeight);
				coefficients.get("mSijSR").addMatrix(scaledmPSij, 0, 0);
				for (int k = 0; k < dominion; k++) {				
					IMatrix scaledmxSmij = fundSij.scaleMatrix(cartesianGaussPoint.getCoords()[k] * jac * xsiWeight * etaWeight);
					coefficients.get("mxSijSR").addMatrix(scaledmxSmij, 0, k * iDoF);				
					IMatrix scaledmnDmij = fundDij.scaleMatrix(vNormal.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mnDijSR").addMatrix(scaledmnDmij, 0, k * iDoF);
				}

				// strain BIE self-regular terms
				IMatrix scaledmPSeij = fundSeij.scaleMatrix(jac * xsiWeight * etaWeight);
				coefficients.get("mSeijSR").addMatrix(scaledmPSeij, 0, 0);
				for (int k = 0; k < dominion; k++) {				
					IMatrix scaledmxSemij = fundSeij.scaleMatrix(cartesianGaussPoint.getCoords()[k] * jac * xsiWeight * etaWeight);
					coefficients.get("mxSeijSR").addMatrix(scaledmxSemij, 0, k * iDoF);
					IMatrix scaledmnDemij = fundDeij.scaleMatrix(vNormal.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mnDeijSR").addMatrix(scaledmnDemij, 0, k * iDoF);	
				}

			}

		}

		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------
		// INTEGRATION OF THE SINGULAR LOW KERNEL - G MATRIX (Uij*)
		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------

		// check which node coincides with the collocation point
		int iSingularNode = e.whichNode(cp);
		IVector vKroneckerDelta = new IVector(iNodesPerElem);
		vKroneckerDelta.setElement(iSingularNode, 1);

		// Evaluation of the mEijk and mWijkl subcell terms.
		ArrayList<BemAuxiliarySubElement> subCellsList = e.getSubCells(cp);
		ListIterator<BemAuxiliarySubElement> subCells = subCellsList.listIterator();
		while (subCells.hasNext()) {

			BemAuxiliarySubElement cSubCell = subCells.next();

			for (int i = 0; i < xsiIntegrationOrder; i++) {

				for (int j = 0; j < etaIntegrationOrder; j++) {

					double[] naturalGaussCoords = new double[2];

					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
					double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

					naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
					double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

					// get the modified coordinates
					double[] modifiedNaturalCoords = cSubCell.getTransformedCoordinates(naturalGaussCoords);

					// mapping function values
					IVector shapeFunctionS = e.getSInterpolation(modifiedNaturalCoords);					

					// jacobian
					IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
					double dModifiedJacobian = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
					double dJacobian = cSubCell.getJacobian(naturalGaussCoords);
					double jac = dModifiedJacobian * dJacobian;

					IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

					// compute fundamental solution

					IMatrix fundUij = getFundamentalSolution().getUKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

					// Loop over the element nodes
					for (int k = 0; k < iNodesPerElem; k++) {
						IMatrix scaledmQUij = fundUij.scaleMatrix(shapeFunctionS.getElement(k) * jac * xsiWeight * etaWeight);
						coefficients.get("mUij").addMatrix(scaledmQUij, 0, k * iDoF);
					}					
				}
			}
		}

	}

	/**
	 * The method responsible to evaluate the regular integrations of 2Dcells.
	 * @param coefficients Matrix that will contain the integration coefficients.
	 * @param c The cell to be integrated.
	 * @param cp The current collocation node.
	 * @param xsiIntegrationOrder The first direction integration order to be used in the regular integration
	 * @param etaIntegrationOrder The second direction integration order to be used in the regular integration
	 */
	private void integrateRegular2D(HashMap<String, IMatrix> coefficients, BemDomainCell c, BemNode cp, int xsiIntegrationOrder, int etaIntegrationOrder) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = c.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) c.getAnalysisModel();
		Shape shape = c.getShape();
		double[] lb = c.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = c.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF and DIV (dual internal variables)
		int iNodesPerElem = shape.getNumberOfNodes();
		int iDoF = cp.getNumberOfDegreesOfFreedom();
		int iDIV = c.getAnalysisModel().getNumberOfDualInternalVariables();

		// Displacement, Stress and Strain BIEs cells coefficients
		coefficients.put("mEijk", new IMatrix(iDoF, iDIV * iNodesPerElem));  coefficients.get("mEijk").setZero();
		coefficients.put("mWijkl", new IMatrix(iDIV, iDIV * iNodesPerElem)); coefficients.get("mWijkl").setZero();
		coefficients.put("mWeijkl", new IMatrix(iDIV, iDIV * iNodesPerElem)); coefficients.get("mWeijkl").setZero();

		for (int i = 0; i < xsiIntegrationOrder; i++) {			

			for (int j = 0; j < etaIntegrationOrder; j++) {

				double[] naturalGaussCoords = new double[2];

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
				double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

				naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
				double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(c.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());				
				double jac = analysisModel.getDomainCellJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				// compute fundamental solutions
				IMatrix fundEijk = getFundamentalSolution().getEKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
				IMatrix fundWijkl = getFundamentalSolution().getWKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
				IMatrix fundWeijkl = getFundamentalSolution().getWeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

				// Loop over the element nodes
				for (int k = 0; k < iNodesPerElem; k++) {
					IMatrix scaledmQEijk = fundEijk.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.get("mEijk").addMatrix(scaledmQEijk, 0, k * iDIV);
					IMatrix scaledmQWijkl = fundWijkl.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);						
					coefficients.get("mWijkl").addMatrix(scaledmQWijkl, 0, k * iDIV);
					IMatrix scaledmQWeijkl = fundWeijkl.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);						
					coefficients.get("mWeijkl").addMatrix(scaledmQWeijkl, 0, k * iDIV);
				}

			}

		}

	}

	/**
	 * The method responsible to evaluate the singular integrations of 2Dcells.
	 * @param coefficients Matrix that will contain the integration coefficients.
	 * @param c The cell to be integrated.
	 * @param cp The current collocation node.
	 */
	private void integrateSingular2D(HashMap<String, IMatrix> coefficients, BemDomainCell c, BemNode cp) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int xsiIntegrationOrder = 8;
		int etaIntegrationOrder = 8;

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = c.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) c.getAnalysisModel();
		Shape shape = c.getShape();
		double[] lb = c.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = c.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF and DIV (dual internal variables)
		int iNodesPerElem = shape.getNumberOfNodes();
		int iDoF = cp.getNumberOfDegreesOfFreedom();
		int iDIV = c.getAnalysisModel().getNumberOfDualInternalVariables();

		// Displacement, Stress and Strain BIEs cells coefficients
		coefficients.put("mEijk", new IMatrix(iDoF, iDIV * iNodesPerElem));  coefficients.get("mEijk").setZero();
		coefficients.put("mWijkl", new IMatrix(iDIV, iDIV * iNodesPerElem)); coefficients.get("mWijkl").setZero();
		coefficients.put("mWeijkl", new IMatrix(iDIV, iDIV * iNodesPerElem)); coefficients.get("mWeijkl").setZero();

		// check which node coincides with the collocation point
		int iSingularNode = c.whichNode(cp);
		IVector vKroneckerDelta = new IVector(iNodesPerElem);
		vKroneckerDelta.setElement(iSingularNode, 1);

		// Evaluation of the mEijk and mWijkl subcell terms.
		ArrayList<BemAuxiliarySubElement> subCellsList = c.getSubCells(cp);
		ListIterator<BemAuxiliarySubElement> subCells = subCellsList.listIterator();
		while (subCells.hasNext()) {

			BemAuxiliarySubElement cSubCell = subCells.next();

			for (int i = 0; i < xsiIntegrationOrder; i++) {

				for (int j = 0; j < etaIntegrationOrder; j++) {

					double[] naturalGaussCoords = new double[2];

					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
					double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

					naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
					double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

					// get the modified coordinates
					double[] modifiedNaturalCoords = cSubCell.getTransformedCoordinates(naturalGaussCoords);

					// mapping function values
					IVector shapeFunctionS = c.getSInterpolation(modifiedNaturalCoords);					

					// jacobian
					IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
					double dModifiedJacobian = analysisModel.getDomainCellJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
					double dJacobian = cSubCell.getJacobian(naturalGaussCoords);
					double jac = dModifiedJacobian * dJacobian;

					IPoint3d cartesianGaussPoint = new IPoint3d(c.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

					// compute fundamental solution
					IMatrix fundEijk = getFundamentalSolution().getEKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
					IMatrix fundWijkl = getFundamentalSolution().getWKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
					IMatrix fundWeijkl = getFundamentalSolution().getWeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

					// Loop over the element nodes
					for (int k = 0; k < iNodesPerElem; k++) {
						IMatrix scaledmQEijk = fundEijk.scaleMatrix(shapeFunctionS.getElement(k) * jac * xsiWeight * etaWeight);
						coefficients.get("mEijk").addMatrix(scaledmQEijk, 0, k * iDIV);
						IMatrix scaledmQWijkl = fundWijkl.scaleMatrix((shapeFunctionS.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight);						
						coefficients.get("mWijkl").addMatrix(scaledmQWijkl, 0, k * iDIV);
						IMatrix scaledmQWeijkl = fundWeijkl.scaleMatrix((shapeFunctionS.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight);						
						coefficients.get("mWeijkl").addMatrix(scaledmQWeijkl, 0, k * iDIV);
					}					
				}
			}
		}

		// Evaluation of the mWijkl outer boundary terms.
		ArrayList<BemAuxiliaryOuterBoundary> outerBoundariesList = c.getOuterBoundaries(cp);
		ListIterator<BemAuxiliaryOuterBoundary> outerBoundaries = outerBoundariesList.listIterator();
		while (outerBoundaries.hasNext()) {

			BemAuxiliaryOuterBoundary cOuterBoundary = outerBoundaries.next();

			for (int i = 0; i < xsiIntegrationOrder; i++) {	

				double[] naturalGaussCoords = new double[1];

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
				double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

				int iFaceNumber = 0;
				IVector vNormal = cOuterBoundary.getNormalVector(naturalGaussCoords, iFaceNumber);
				double jac = cOuterBoundary.getJacobian(naturalGaussCoords);

				IPoint3d cartesianGaussPoint = new IPoint3d(cOuterBoundary.getCartesianCoords(naturalGaussCoords));

				// compute fundamental solution
				IMatrix fundWijkl = getFundamentalSolution().getWKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
				IMatrix fundWeijkl = getFundamentalSolution().getWeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

				IVector vDistanceVector = new IVector(2);
				double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
				vDistanceVector.scale(dR);

				double dot = vDistanceVector.dot(vNormal);

				double clog = Math.log(dR);

				IMatrix scaledmQWijkl = fundWijkl.scaleMatrix(jac * xsiWeight * dot * clog);						
				coefficients.get("mWijkl").addMatrix(scaledmQWijkl, 0, iSingularNode * iDIV);
				IMatrix scaledmQWeijkl = fundWeijkl.scaleMatrix(jac * xsiWeight * dot * clog);						
				coefficients.get("mWeijkl").addMatrix(scaledmQWeijkl, 0, iSingularNode * iDIV);

			}
		}
	}

	/**
	 * The method responsible to evaluate the regular integrations of 3Dcells.
	 * @param coefficients Matrix that will contain the integration coefficients.
	 * @param c The cell to be integrated.
	 * @param cp The current collocation node.
	 * @param xsiIntegrationOrder The first direction integration order to be used in the regular integration
	 * @param etaIntegrationOrder The second direction integration order to be used in the regular integration
	 * @param zetaIntegrationOrder The third direction integration order to be used in the regular integration
	 */
	private void integrateRegular3D(HashMap<String, IMatrix> coefficients, BemDomainCell c, BemNode cp, int xsiIntegrationOrder, int etaIntegrationOrder, int zetaIntegrationOrder) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = c.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) c.getAnalysisModel();
		Shape shape = c.getShape();
		double[] lb = c.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = c.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF and DIV (dual internal variables)
		int iNodesPerElem = shape.getNumberOfNodes();
		int iDoF = cp.getNumberOfDegreesOfFreedom();
		int iDIV = c.getAnalysisModel().getNumberOfDualInternalVariables();

		// Displacement, Stress and Strain BIEs cells coefficients
		coefficients.put("mEijk", new IMatrix(iDoF, iDIV * iNodesPerElem));  coefficients.get("mEijk").setZero();
		coefficients.put("mWijkl", new IMatrix(iDIV, iDIV * iNodesPerElem)); coefficients.get("mWijkl").setZero();
		coefficients.put("mWeijkl", new IMatrix(iDIV, iDIV * iNodesPerElem)); coefficients.get("mWeijkl").setZero();

		for (int i = 0; i < xsiIntegrationOrder; i++) {			

			for (int j = 0; j < etaIntegrationOrder; j++) {

				for (int z = 0; z < etaIntegrationOrder; z++) {

					double[] naturalGaussCoords = new double[3];

					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
					double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

					naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);					
					double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

					naturalGaussCoords [2] = iGaussIntegrationPoints.getCoord(zetaIntegrationOrder - 1, z);				
					double zetaWeight = iGaussIntegrationPoints.getWeight(zetaIntegrationOrder - 1, z);

					IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
					IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
					IPoint3d cartesianGaussPoint = new IPoint3d(c.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());				
					double jac = analysisModel.getDomainCellJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

					// compute fundamental solutions
					IMatrix fundEijk = getFundamentalSolution().getEKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
					IMatrix fundWijkl = getFundamentalSolution().getWKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
					IMatrix fundWeijkl = getFundamentalSolution().getWeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

					// Loop over the element nodes
					for (int k = 0; k < iNodesPerElem; k++) {
						IMatrix scaledmQEijk = fundEijk.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight * zetaWeight);
						coefficients.get("mEijk").addMatrix(scaledmQEijk, 0, k * iDIV);
						IMatrix scaledmQWijkl = fundWijkl.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight * zetaWeight);						
						coefficients.get("mWijkl").addMatrix(scaledmQWijkl, 0, k * iDIV);
						IMatrix scaledmQWeijkl = fundWeijkl.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight * zetaWeight);				
						coefficients.get("mWeijkl").addMatrix(scaledmQWeijkl, 0, k * iDIV);
					}

				}

			}

		}

	}

	/**
	 * The method responsible to evaluate the singular integrations of 3Dcells.
	 * @param coefficients Matrix that will contain the integration coefficients.
	 * @param c The cell to be integrated.
	 * @param cp The current collocation node.
	 */
	private void integrateSingular3D(HashMap<String, IMatrix> coefficients, BemDomainCell c, BemNode cp) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int xsiIntegrationOrder = 8;
		int etaIntegrationOrder = 8;
		int zetaIntegrationOrder = 8;

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = c.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) c.getAnalysisModel();
		Shape shape = c.getShape();
		double[] lb = c.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = c.getLocalCartesianNodalCoordsMatrix();

		// OBS. Considering that all nodes in the element has the same number of DoF and DIV (dual internal variables)
		int iNodesPerElem = shape.getNumberOfNodes();
		int iDoF = cp.getNumberOfDegreesOfFreedom();
		int iDIV = c.getAnalysisModel().getNumberOfDualInternalVariables();

		// Displacement, Stress and Strain BIEs cells coefficients
		coefficients.put("mEijk", new IMatrix(iDoF, iDIV * iNodesPerElem));  coefficients.get("mEijk").setZero();
		coefficients.put("mWijkl", new IMatrix(iDIV, iDIV * iNodesPerElem)); coefficients.get("mWijkl").setZero();
		coefficients.put("mWeijkl", new IMatrix(iDIV, iDIV * iNodesPerElem)); coefficients.get("mWeijkl").setZero();

		// check which node coincides with the collocation point
		int iSingularNode = c.whichNode(cp);
		IVector vKroneckerDelta = new IVector(iNodesPerElem);
		vKroneckerDelta.setElement(iSingularNode, 1);

		// Evaluation of the mEijk and mWijkl subcell terms.
		ArrayList<BemAuxiliarySubElement> subCellsList = c.getSubCells(cp);
		ListIterator<BemAuxiliarySubElement> subCells = subCellsList.listIterator();
		while (subCells.hasNext()) {

			BemAuxiliarySubElement cSubCell = subCells.next();

			for (int i = 0; i < xsiIntegrationOrder; i++) {

				for (int j = 0; j < etaIntegrationOrder; j++) {

					for (int z = 0; z < etaIntegrationOrder; z++) {

						double[] naturalGaussCoords = new double[3];

						naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
						double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

						naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
						double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

						naturalGaussCoords [2] = iGaussIntegrationPoints.getCoord(zetaIntegrationOrder - 1, z);				
						double zetaWeight = iGaussIntegrationPoints.getWeight(zetaIntegrationOrder - 1, z);

						// get the modified coordinates
						double[] modifiedNaturalCoords = cSubCell.getTransformedCoordinates(naturalGaussCoords);

						// mapping function values
						IVector shapeFunctionS = c.getSInterpolation(modifiedNaturalCoords);					

						// jacobian
						IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
						double dModifiedJacobian = analysisModel.getDomainCellJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
						double dJacobian = cSubCell.getJacobian(naturalGaussCoords);
						double jac = dModifiedJacobian * dJacobian;

						IPoint3d cartesianGaussPoint = new IPoint3d(c.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

						// compute fundamental solution
						IMatrix fundEijk = getFundamentalSolution().getEKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
						IMatrix fundWijkl = getFundamentalSolution().getWKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
						IMatrix fundWeijkl = getFundamentalSolution().getWeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

						// Loop over the element nodes
						for (int k = 0; k < iNodesPerElem; k++) {
							IMatrix scaledmQEijk = fundEijk.scaleMatrix(shapeFunctionS.getElement(k) * jac * xsiWeight * etaWeight * zetaWeight);
							coefficients.get("mEijk").addMatrix(scaledmQEijk, 0, k * iDIV);
							IMatrix scaledmQWijkl = fundWijkl.scaleMatrix((shapeFunctionS.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight * zetaWeight);						
							coefficients.get("mWijkl").addMatrix(scaledmQWijkl, 0, k * iDIV);
							IMatrix scaledmQWeijkl = fundWeijkl.scaleMatrix((shapeFunctionS.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight * zetaWeight);				
							coefficients.get("mWeijkl").addMatrix(scaledmQWeijkl, 0, k * iDIV); 
						}					
					}
				}				
			}
		}

		// Evaluation of the mWijkl outer boundary terms.
		ArrayList<BemAuxiliaryOuterBoundary> outerBoundariesList = c.getOuterBoundaries(cp);
		ListIterator<BemAuxiliaryOuterBoundary> outerBoundaries = outerBoundariesList.listIterator();
		while (outerBoundaries.hasNext()) {

			BemAuxiliaryOuterBoundary cOuterBoundary = outerBoundaries.next();

			for (int i = 0; i < xsiIntegrationOrder; i++) {	

				for (int j = 0; j < etaIntegrationOrder; j++) {

					double[] naturalGaussCoords = new double[2];

					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
					double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

					naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
					double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

					int iFaceNumber = 0;
					IVector vNormal = cOuterBoundary.getNormalVector(naturalGaussCoords, iFaceNumber);
					double jac = cOuterBoundary.getJacobian(naturalGaussCoords);

					IPoint3d cartesianGaussPoint = new IPoint3d(cOuterBoundary.getCartesianCoords(naturalGaussCoords));

					// compute fundamental solution
					IMatrix fundWijkl = getFundamentalSolution().getWKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);
					IMatrix fundWeijkl = getFundamentalSolution().getWeKernel(cp.getPoint(), cartesianGaussPoint, materialvalues);

					IVector vDistanceVector = new IVector(3);
					double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
					vDistanceVector.scale(dR);

					double dot = vDistanceVector.dot(vNormal);

					double clog = Math.log(dR);

					IMatrix scaledmQWijkl = fundWijkl.scaleMatrix(jac * xsiWeight * etaWeight * dot * clog);						
					coefficients.get("mWijkl").addMatrix(scaledmQWijkl, 0, iSingularNode * iDIV);
					IMatrix scaledmQWeijkl = fundWeijkl.scaleMatrix(jac * xsiWeight * etaWeight * dot * clog);					
					coefficients.get("mWeijkl").addMatrix(scaledmQWeijkl, 0, iSingularNode * iDIV);

				}
			}
		}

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
