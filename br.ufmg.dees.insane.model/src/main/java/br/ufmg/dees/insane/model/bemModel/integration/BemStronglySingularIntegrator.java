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

package br.ufmg.dees.insane.model.bemModel.integration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryShapePolarTriangle;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/** A class which responsible for the strongly singular integration.
 * @author Filipe Emanuel
 * @since May 2012 */
public class BemStronglySingularIntegrator {

	/** The method responsible to evaluate the strongly singular 1D integration.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key. */
	public static IMatrix integrateShapeFundSol1D(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

		//-----------------------------------------------------
		// compute C.P.V. by the Guiggiani-Casalini procedure
		//-----------------------------------------------------

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int iIntegrationOrder = 10;

		HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();		
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		int iNodesPerElem = shape.getNumberOfNodes();
		double[] lb = e.getShiftLambda();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		// (* Initialization of some terms for the CPV evaluation. *)

		double[] intrinsicPtA = new double[1]; intrinsicPtA[0] = -1;
		double[] intrinsicPtB = new double[1]; intrinsicPtB[0] = 1;		
		IMatrix derivedShapeFunctionPtA = shape.getDerivedShapeFunction(intrinsicPtA, cartesianNodalCoordsMatrix);
		IMatrix derivedShapeFunctionPtB = shape.getDerivedShapeFunction(intrinsicPtB, cartesianNodalCoordsMatrix);
		double jacPtA = analysisModel.getJacobianTransformation(derivedShapeFunctionPtA, cartesianNodalCoordsMatrix);
		double jacPtB = analysisModel.getJacobianTransformation(derivedShapeFunctionPtB, cartesianNodalCoordsMatrix);

		IMatrix mH = fs.getKernelPartFor1DStronglyIntegration(key, materialvalues);

		// (* Evaluation of the number of sub-regions due to the location of the singular node. *)

		int iSingularNode = e.whichNode(cp);
		int	iNumSubReg = 0;

		if (iSingularNode == 2) {
			iNumSubReg = 2;
		} else {
			iNumSubReg = 1;
		}

		for (int k = 0; k < iNodesPerElem; k++) {

			if (k == iSingularNode) {

				// (* Singular node. Evaluation using sub-element coordinate transformation.*)

				for (int n = 0; n < iNumSubReg; n++) {

					for (int i = 0; i < iIntegrationOrder; i++) {

						double dXdXb = 0.0;
						double dTransformedGaussCoord = 0.0;
						double currentXsiGaussPoint = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);						

						if (iSingularNode == 0 || iSingularNode == 1) {
							dXdXb = 1.0;
							dTransformedGaussCoord  = currentXsiGaussPoint;
						} else if (iSingularNode == 2) {
							dXdXb = 0.5;
							if (n == 1) { dTransformedGaussCoord  = (currentXsiGaussPoint - 1.0) * 0.5;
							} else { dTransformedGaussCoord  = (currentXsiGaussPoint + 1.0) * 0.5; }
						}

						double[] naturalGaussCoords = new double[1];
						naturalGaussCoords[0] = dTransformedGaussCoord;

						IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
						IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
						IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
						double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
						double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
						IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

						IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

						IMatrix scaledKernel = kernel.scale2(shapeFunction.getElement(k) * jac * weight * dXdXb);
						coefficients.add(scaledKernel, 0, k * numCol);

						if (iSingularNode == 0) {
							IMatrix scaledmHb = mH.scale2(weight * (1 / (-dTransformedGaussCoord + 1.0)));
							coefficients.add(scaledmHb, 0, k * numCol);						
							if (i == 0) {
								scaledmHb = mH.scale2(Math.log(jacPtB));
								coefficients.add(scaledmHb, 0, k * numCol);
							}		
						} else if (iSingularNode == 1) {
							IMatrix scaledmHa = mH.scale2(weight * (1 / (-dTransformedGaussCoord - 1.0)));
							coefficients.add(scaledmHa, 0, k * numCol);						
							if (i == 0) {
								scaledmHa = mH.scale2(-Math.log(jacPtA));
								coefficients.add(scaledmHa, 0, k * numCol);							
							}			
						}						
					}
				}

			} else {

				// (* Not the singular node. Evaluation using Gauss standard quadrature.*)

				for (int i = 0; i < iIntegrationOrder; ++i) {

					double[] naturalGaussCoords = new double[2];
					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);			
					IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix);
					IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);								
					IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
					double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
					double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
					IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
					IMatrix scaledKernel = kernel.scale2(shapeFunction.getElement(k) * jac * weight);
					coefficients.add(scaledKernel, 0, k * numCol);

				}
			}
		}

		return coefficients;

	}

	/** The method responsible to evaluate the strongly singular 2D integration.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key. */
	public static IMatrix integrateShapeFundSol2D(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int xsiIntegrationOrder = 8;
		int etaIntegrationOrder = 8;

		HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		int iSingularNode = e.whichNode(cp);
		IVector vKroneckerDelta = new IVector(iNodesPerElem);
		vKroneckerDelta.setElement(iSingularNode, 1);

		// (* Evaluation of the outer boundary. *)
		ArrayList<BemElement> subElementsArray = e.instanciateSubElements(iSingularNode, shape.getNaturalNodalCoords());
		ListIterator<BemElement> subElementsIterator = subElementsArray.listIterator();
		while (subElementsIterator.hasNext()) {

			BemElement subElement = subElementsIterator.next();
			subElement.setAnalysisModel(analysisModel);
			Shape subShape = subElement.getShape();
			IMatrix subCartesianNodalCoordsMatrix = subElement.getCartesianNodalCoordsMatrix();

			for (int i = 0; i < xsiIntegrationOrder; i++) {
				for (int j = 0; j < etaIntegrationOrder; j++) {

					double[] naturalGaussCoords = new double[2];
					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
					naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);				
					double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);
					double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

					IMatrix subDerivedShapeFunction = subShape.getDerivedShapeFunction(naturalGaussCoords, subCartesianNodalCoordsMatrix, lb);					
					double subElementJacobian = analysisModel.getJacobianTransformation(subDerivedShapeFunction, subCartesianNodalCoordsMatrix);

					double[] modifiedNaturalCoords = subElement.getCartesianPointCoords(naturalGaussCoords).toDoubleArray();

					IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
					double elementJacobian = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

					double jac = elementJacobian * subElementJacobian;
					IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

					IVector shapeFunction = shape.getShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix);
					IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
					for (int k = 0; k < iNodesPerElem; k++) {
						IMatrix scaledKernel = kernel.scale2((shapeFunction.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight);
						coefficients.add(scaledKernel, 0, numCol * k);
					}
				}
			}
		}

		// (* Evaluation of the outer boundary. *)
		ArrayList<BemElement> outerBoundariesList = e.instanciateElementBoundaries();
		ListIterator<BemElement> outerBoundaries = outerBoundariesList.listIterator();
		while (outerBoundaries.hasNext()) {

			BemElement cOuterBoundary = outerBoundaries.next();

			if (!cOuterBoundary.containNode(cp)) {

				cOuterBoundary.setAnalysisModel(analysisModel);
				Shape outerShape = cOuterBoundary.getShape();
				IMatrix outerCartesianNodalCoordsMatrix = cOuterBoundary.getCartesianNodalCoordsMatrix();

				for (int i = 0; i < xsiIntegrationOrder; i++) {

					double[] naturalGaussCoords = new double[1];
					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
					double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

					IMatrix outerDerivedShapeFunction = outerShape.getDerivedShapeFunction(naturalGaussCoords, outerCartesianNodalCoordsMatrix, lb);
					double jac = analysisModel.getJacobianTransformation(outerDerivedShapeFunction, outerCartesianNodalCoordsMatrix);
					IVector outerNormal = analysisModel.getNormal(outerDerivedShapeFunction, outerCartesianNodalCoordsMatrix);

					IPoint3d cartesianGaussPoint = new IPoint3d(cOuterBoundary.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());	

					IVector vDistanceVector = new IVector(2);
					double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
					vDistanceVector.scale(dR);

					double dot = vDistanceVector.dot(outerNormal);
					double clog = Math.log(dR);

					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, outerNormal, materialvalues);				
					IMatrix scaledKernel = kernel.scale2(jac * xsiWeight * dot * clog);
					coefficients.add(scaledKernel, 0, numCol * iSingularNode);

				}
			}
		}

		return coefficients;

	}

	/** The method responsible to evaluate the strongly singular 2D (3D problems) integration.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key. */
	public static IMatrix integrateShapeFundSol2DBoundaryElements(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int xsiIntegrationOrder = 8;
		int etaIntegrationOrder = 8;
		int rhoIntegrationOrder = 6;
		int thetaIntegrationOrder = 4;

		HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		// check which node coincides with the collocation point and defining number of sub-regions; 
		int iSingularNode = e.whichNode(cp);
		int iNumSubregions = 2;
		if (iSingularNode > 3) { iNumSubregions = 3; }

		// loop over the element node
		for (int k = 0; k < iNodesPerElem; k++) {

			if (k == iSingularNode) {

				//-------------------------------------------------------
				//-------------------------------------------------------
				// nodes coincide - strongly singular integration
				//-------------------------------------------------------
				//-------------------------------------------------------
				//-----------------------------------------------------
				// compute C.P.V. by the Guiggiani-Gigante procedure
				//-----------------------------------------------------

				// intrinsic coordinate, mapping function derivatives and normal at singular point
				double[] intrPt = new double[2];
				shape.getNaturalNodalCoords().getColumn(iSingularNode, intrPt);
				IMatrix singDerivedShapeFunction = shape.getDerivedShapeFunction(intrPt, cartesianNodalCoordsMatrix, lb);
				IVector singNormal = analysisModel.getNormal(singDerivedShapeFunction, cartesianNodalCoordsMatrix);
				double singJac = analysisModel.getJacobianTransformation(singDerivedShapeFunction, cartesianNodalCoordsMatrix);

				IVector vAngles = new IVector(2);
				IVector vA = new IVector(3);							
				IMatrix mfFunc = new IMatrix(3, 3);
				IMatrix mTmp = new IMatrix(3, 3);

				// basis for A-Matrix
				IMatrix mABar = new IMatrix(singDerivedShapeFunction.getNumRow(), cartesianNodalCoordsMatrix.getNumCol());
				mABar.mul(singDerivedShapeFunction, cartesianNodalCoordsMatrix);
				mABar.transpose();

				// (* Loop over triangles. *)
				for (int s = 0; s < iNumSubregions; ++s) {

					BemAuxiliaryShapePolarTriangle triangle = new BemAuxiliaryShapePolarTriangle(iSingularNode, s + 1);
					double dJacTheta = 0.5 * triangle.getIntegrationAngle();

					for (int t = 0; t < thetaIntegrationOrder; ++t) {

						double dTheta = dJacTheta * (1.0 +  iGaussIntegrationPoints.getCoord(thetaIntegrationOrder - 1, t));
						double thetaWeight = iGaussIntegrationPoints.getWeight(thetaIntegrationOrder - 1, t);
						double dGlobalTheta = triangle.getGlobalTheta(dTheta);

						vAngles.setElement(0, Math.cos(dGlobalTheta));
						vAngles.setElement(1, Math.sin(dGlobalTheta));
						vA = mABar.mul(vAngles);

						//----------------------------------------------------

						double dNu = materialvalues.get(Material.POISSON);
						double dC = (1. - 2. * dNu)	/ (8. * Math.PI * (1. - dNu));						

						for (int i = 0; i < 3; ++i) {
							for (int j = 0; j < 3; ++j) {
								mfFunc.setElement(i, j, singNormal.getElement(j) * vA.getElement(i) - singNormal.getElement(i) * vA.getElement(j));
							}
						}

						mfFunc.scale(singJac * dC);
						double div = Math.pow(vA.norm(), 3);
						mfFunc.scale(1 / div);

						//----------------------------------------------------

						double dRhoBar = triangle.getRhoBar(dTheta);
						double dJacRho = 0.5 * dRhoBar;

						mTmp.add(mfFunc.scale2(thetaWeight * Math.log(dRhoBar * vA.norm()) * dJacTheta));														

						for (int r = 0; r < rhoIntegrationOrder; ++r) {
							double dRho = dJacRho * (1.0 +  iGaussIntegrationPoints.getCoord(rhoIntegrationOrder - 1, r));
							double rhoWeight = iGaussIntegrationPoints.getWeight(rhoIntegrationOrder - 1, r);

							// (* Evaluating for polar natural coordinates: mapping function, derived shape functions, jacobian, normal and respective Cartesian coordinates values. *)
							intrPt = triangle.getIntrPtByPolar(dRho, dTheta);
							IVector shapeFunction = shape.getShapeFunction(intrPt, cartesianNodalCoordsMatrix, lb);			
							IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(intrPt, cartesianNodalCoordsMatrix, lb);
							double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
							IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

							IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(intrPt).toDoubleArray());							

							// (* Computing the fundamental solution. *)
							IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);							

							double aux =  dJacRho * dJacTheta * thetaWeight * rhoWeight;
							IMatrix auxI = kernel.scale2(aux * shapeFunction.getElement(k) * jac * dRho);
							IMatrix auxII = mfFunc.scale2(-aux / dRho);
							auxI.add(auxII);
							mTmp.add(auxI);							

						}
					}
				}

				coefficients.add(mTmp, 0, k * numCol);	

			} else {

				double[] naturalGaussCoords = new double[2];

				for (int s = 0; s < iNumSubregions; ++s) {
					BemAuxiliaryShapePolarTriangle triangle = new BemAuxiliaryShapePolarTriangle(iSingularNode, s + 1);

					for (int i = 0; i < xsiIntegrationOrder; ++i) {
						naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
						double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

						for (int j = 0; j < etaIntegrationOrder; ++j) {
							naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);							
							double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

							// (* Evaluating the modified: natural coordinates, mapping function, derived shape functions, jacobian, normal and respective Cartesian coordinates values. *)
							double [] modifiedNaturalCoords = triangle.getIntrPtByDegenTriangle(naturalGaussCoords);
							IVector shapeFunction = shape.getShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);			
							IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
							double dModifiedJacobian = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
							double dJacobian = triangle.getJacobian(naturalGaussCoords);
							double jac = dModifiedJacobian * dJacobian;
							IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

							IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

							// (* Computing the fundamental solution. *)
							IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
							IMatrix scaledKernel = kernel.scale2(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
							coefficients.add(scaledKernel, 0, k * numCol);									
						}
					}
				}
			}
		}	

		return coefficients;

	}

	/**
	 * The method responsible to evaluate the strongly singular 3D integration.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol3D(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		int xsiIntegrationOrder = 8;
		int etaIntegrationOrder = 8;
		int zetaIntegrationOrder = 8;

		HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		int iSingularNode = e.whichNode(cp);
		IVector vKroneckerDelta = new IVector(iNodesPerElem);
		vKroneckerDelta.setElement(iSingularNode, 1);

		// (* Evaluation of the outer boundary. *)
		ArrayList<BemElement> subElementsArray = e.instanciateSubElements(iSingularNode, shape.getNaturalNodalCoords());
		ListIterator<BemElement> subElementsIterator = subElementsArray.listIterator();
		while (subElementsIterator.hasNext()) {

			BemElement subElement = subElementsIterator.next();
			subElement.setAnalysisModel(analysisModel);
			Shape subShape = subElement.getShape();
			IMatrix subCartesianNodalCoordsMatrix = subElement.getCartesianNodalCoordsMatrix();

			for (int i = 0; i < xsiIntegrationOrder; i++) {
				for (int j = 0; j < etaIntegrationOrder; j++) {
					for (int z = 0; z < etaIntegrationOrder; z++) {

						double[] naturalGaussCoords = new double[3];
						naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
						naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);
						naturalGaussCoords [2] = iGaussIntegrationPoints.getCoord(zetaIntegrationOrder - 1, z);
						double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);										
						double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);										
						double zetaWeight = iGaussIntegrationPoints.getWeight(zetaIntegrationOrder - 1, z);

						IMatrix subDerivedShapeFunction = subShape.getDerivedShapeFunction(naturalGaussCoords, subCartesianNodalCoordsMatrix, lb);					
						double subElementJacobian = analysisModel.getJacobianTransformation(subDerivedShapeFunction, subCartesianNodalCoordsMatrix);

						double[] modifiedNaturalCoords = subElement.getCartesianPointCoords(naturalGaussCoords).toDoubleArray();

						IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
						double elementJacobian = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

						double jac = elementJacobian * subElementJacobian;
						IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

						IVector shapeFunction = shape.getShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix);
						IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

						IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
						for (int k = 0; k < iNodesPerElem; k++) {
							IMatrix scaledKernel = kernel.scale2((shapeFunction.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight * zetaWeight);
							coefficients.add(scaledKernel, 0, numCol * k);
						}	
					}
				}				
			}
		}

		// (* Evaluation of the outer boundary. *)
		ArrayList<BemElement> outerBoundariesList = e.instanciateElementBoundaries();
		ListIterator<BemElement> outerBoundaries = outerBoundariesList.listIterator();
		while (outerBoundaries.hasNext()) {

			BemElement cOuterBoundary = outerBoundaries.next();

			if (!cOuterBoundary.containNode(cp)) {

				cOuterBoundary.setAnalysisModel(analysisModel);
				Shape outerShape = cOuterBoundary.getShape();
				IMatrix outerCartesianNodalCoordsMatrix = cOuterBoundary.getCartesianNodalCoordsMatrix();

				for (int i = 0; i < xsiIntegrationOrder; i++) {
					for (int j = 0; j < etaIntegrationOrder; j++) {

						double[] naturalGaussCoords = new double[2];
						naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
						naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);									
						double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);
						double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

						IMatrix outerDerivedShapeFunction = outerShape.getDerivedShapeFunction(naturalGaussCoords, outerCartesianNodalCoordsMatrix, lb);
						double jac = analysisModel.getJacobianTransformation(outerDerivedShapeFunction, outerCartesianNodalCoordsMatrix);
						IVector outerNormal = analysisModel.getNormal(outerDerivedShapeFunction, outerCartesianNodalCoordsMatrix);

						IPoint3d cartesianGaussPoint = new IPoint3d(cOuterBoundary.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());	

						IVector vDistanceVector = new IVector(3);
						double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
						vDistanceVector.scale(dR);

						double dot = vDistanceVector.dot(outerNormal);
						double clog = Math.log(dR);

						IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, outerNormal, materialvalues);				
						IMatrix scaledKernel = kernel.scale2(jac * xsiWeight * etaWeight * dot * clog);
						coefficients.add(scaledKernel, 0, numCol * iSingularNode);
					}
				}
			}
		}

		return coefficients;

	}

}
