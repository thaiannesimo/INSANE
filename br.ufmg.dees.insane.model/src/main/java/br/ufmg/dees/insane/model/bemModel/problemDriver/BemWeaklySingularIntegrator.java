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

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/** A class which responsible for the weakly singular integration.
 * @author Filipe Emanuel
 * @since May 2012
 */
public class BemWeaklySingularIntegrator {

	/**
	 * The method responsible to evaluate the weakly singular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol1D(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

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

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------
		// INTEGRATION OF THE SINGULAR LOW KERNEL
		// -------------------------------------------------------------------------------
		// -------------------------------------------------------------------------------		

		// check which node coincides with the collocation point
		int iNodeLocId = e.whichNode(cp);

		//yet to find a better way to identify this kernel parts while calling.
		double c1 = fs.getKernelPart(key + 101, materialvalues);
		double c2 = fs.getKernelPart(key + 102, materialvalues);

		IVector vG1x = new IVector(2);

		switch (iNodeLocId) {

		case 0:

			// -------------------------------------------------------------------------------
			// FIRST NODE SINGULAR
			// -------------------------------------------------------------------------------		

			for (int k = 0; k < iIntegrationOrder; k++) {

				// evaluation of the regular part of the integrand using GAUSS QUADRATURE
				double[] naturalGaussCoords = new double[1];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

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

				// computation of the non-singular part
				IMatrix kernel = new IMatrix(numRow, numCol);

				if (numRow == 1) {
					kernel.setElement(0, 0, c2 * dNonSing);
				}				

				if (numRow == 2) {
					IVector vDrDx = new IVector(2);
					cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDrDx);
					kernel.setElement(0, 0, c2 * (dNonSing + vDrDx.getElement(0) * vDrDx.getElement(0)));
					kernel.setElement(0, 1, c2 * vDrDx.getElement(0) * vDrDx.getElement(1));
					kernel.setElement(1, 0, kernel.getElement(0, 1));
					kernel.setElement(1, 1, c2 * (dNonSing + vDrDx.getElement(1) * vDrDx.getElement(1)));					
				}

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledKernel = kernel.scaleMatrix(shapeFunction.getElement(i) * jac * weight);						
					coefficients.addMatrix(scaledKernel, 0, i * numCol);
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

				// computation of the singular part		

				for (int i = 0; i < numRow; i++) {					
					for (int j = 0; j < numCol; j++) {						
						if (i == j) {							
							kernel.setElement(i, j, 2 * c1 * c2);						
						} else {						
							kernel.setElement(i, j, 0);						
						}								
					}					
				}

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledKernel = kernel.scaleMatrix(shapeFunctionNew1.getElement(i) * jacNew * weight);						
					coefficients.addMatrix(scaledKernel, 0, i * numCol);
				}

			}

			break;

		case 1:        	
			// -------------------------------------------------------------------------------
			// SECOND NODE SINGULAR
			// -------------------------------------------------------------------------------

			for (int k = 0; k < iIntegrationOrder; k++) {

				// evaluation of the regular part of the integrand using GAUSS QUADRATURE
				double[] naturalGaussCoords = new double[1];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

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

				// computation of the non-singular part
				IMatrix kernel = new IMatrix(numRow, numCol);

				if (numRow == 1) {
					kernel.setElement(0, 0, c2 * dNonSing);
				}				

				if (numRow == 2) {
					IVector vDrDx = new IVector(2);
					cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDrDx);
					kernel.setElement(0, 0, c2 * (dNonSing + vDrDx.getElement(0) * vDrDx.getElement(0)));
					kernel.setElement(0, 1, c2 * vDrDx.getElement(0) * vDrDx.getElement(1));
					kernel.setElement(1, 0, kernel.getElement(0, 1));
					kernel.setElement(1, 1, c2 * (dNonSing + vDrDx.getElement(1) * vDrDx.getElement(1)));					
				}				

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledKernel = kernel.scaleMatrix(shapeFunction.getElement(i) * jac * weight);						
					coefficients.addMatrix(scaledKernel, 0, i * numCol);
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

				// computation of the singular part

				for (int i = 0; i < numRow; i++) {					
					for (int j = 0; j < numCol; j++) {						
						if (i == j) {							
							kernel.setElement(i, j, 2 * c1 * c2);						
						} else {						
							kernel.setElement(i, j, 0);					
						}								
					}					
				}

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledKernel = kernel.scaleMatrix(shapeFunctionNew1.getElement(i) * jacNew * weight);						
					coefficients.addMatrix(scaledKernel, 0, i * numCol);
				}		

			}

			break;

		case 2:
			// -------------------------------------------------------------------------------
			// THIRD NODE SINGULAR
			// -------------------------------------------------------------------------------	

			for (int k = 0; k < iIntegrationOrder; k++) {

				// evaluation of the regular part of the integrand using GAUSS QUADRATURE
				double[] naturalGaussCoords = new double[1];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);
				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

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

				// computation of the non-singular part
				IMatrix kernel = new IMatrix(numRow, numCol);

				if (numRow == 1) {
					kernel.setElement(0, 0, c2 * dNonSing);
				}				

				if (numRow == 2) {
					IVector vDrDx = new IVector(2);
					cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDrDx);
					kernel.setElement(0, 0, c2 * (dNonSing + vDrDx.getElement(0) * vDrDx.getElement(0)));
					kernel.setElement(0, 1, c2 * vDrDx.getElement(0) * vDrDx.getElement(1));
					kernel.setElement(1, 0, kernel.getElement(0, 1));
					kernel.setElement(1, 1, c2 * (dNonSing + vDrDx.getElement(1) * vDrDx.getElement(1)));					
				}

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledKernel = kernel.scaleMatrix(shapeFunction.getElement(i) * jac * weight);						
					coefficients.addMatrix(scaledKernel, 0, i * numCol);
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

				// computation of the singular part

				for (int i = 0; i < numRow; i++) {					
					for (int j = 0; j < numCol; j++) {						
						if (i == j) {							
							kernel.setElement(i, j, c1 * c2);						
						} else {						
							kernel.setElement(i, j, 0);						
						}								
					}					
				}

				// Loop over the element nodes
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledKernel = kernel.scaleMatrix((shapeFunctionNew1.getElement(i) * jacNew1 + shapeFunctionNew2.getElement(i) * jacNew2) * weight);						
					coefficients.addMatrix(scaledKernel, 0, i * numCol);
				}

			}

			break;

		default:
			break;
		}
		return coefficients;

	}

	/**
	 * The method responsible to evaluate the weakly singular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol2D(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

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

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);	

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
					double dModifiedJacobian = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
					double dJacobian = cSubCell.getJacobian(naturalGaussCoords);
					double jac = dModifiedJacobian * dJacobian;
					IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

					IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

					// compute fundamental solution
					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
					for (int k = 0; k < iNodesPerElem; k++) {
						IMatrix scaledKernel = kernel.scaleMatrix(shapeFunctionS.getElement(k) * jac * xsiWeight * etaWeight);
						coefficients.addMatrix(scaledKernel, 0, numCol * k);
					}
				}
			}
		}

		return coefficients;

	}

	/**
	 * The method responsible to evaluate the weakly singular integrations.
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

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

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
						IVector shapeFunctionS = e.getSInterpolation(modifiedNaturalCoords);					

						// jacobian
						IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
						double dModifiedJacobian = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
						double dJacobian = cSubCell.getJacobian(naturalGaussCoords);
						double jac = dModifiedJacobian * dJacobian;
						IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

						IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

						// compute fundamental solution
						IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
						for (int k = 0; k < iNodesPerElem; k++) {
							IMatrix scaledKernel = kernel.scaleMatrix(shapeFunctionS.getElement(k) * jac * xsiWeight * etaWeight * zetaWeight);
							coefficients.addMatrix(scaledKernel, 0, numCol * k);
						}	
					}
				}				
			}
		}
		return coefficients;
	}

}
