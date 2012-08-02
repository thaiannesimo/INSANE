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
 * @since May 2012 */
public class BemWeaklySingularIntegrator {

	/** The method responsible to evaluate the weakly singular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key. */
	public static IMatrix integrateShapeFundSol1D(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

		// (*  Q. Huang and T. A. Cruse. Some notes on singular integral techniques in boundary
		// element analysis.  International Journal for Numerical Methods in Engineering, 1993. *)

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		IntegrationPoint iLogarithmicIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.LOGARITHMIC);

		int iIntegrationOrder = 8;

		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();		
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		int iNodesPerElem = shape.getNumberOfNodes();
		double[] lb = e.getShiftLambda();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		int iSingularNode = e.whichNode(cp);		

		switch (iSingularNode) {

		case 0:
			// (* First Node Singular. *)
			for (int k = 0; k < iIntegrationOrder; k++) {

				// (* Evaluation of the regular part of the integrand using Gauss standard quadrature. *)

				double[] naturalGaussCoords = new double[1];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);

				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				IVector vgx = new IVector(2);
				vgx.setElement(0, cartesianGaussPoint.getX() - e.getIncidence().get(0).getX());
				vgx.setElement(1, cartesianGaussPoint.getY() - e.getIncidence().get(0).getY());				
				vgx.scale(2 / (naturalGaussCoords[0] + 1));				
				vgx.setElement(0, Math.pow(vgx.getElement(0), 2));
				vgx.setElement(1, Math.pow(vgx.getElement(1), 2));

				double dNonSing = -0.5 * Math.log(vgx.getElement(0) + vgx.getElement(1));				
				IMatrix regKernel = fs.getKernelRegularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPoint, materialvalues, dNonSing);

				// (* Evaluation of the singular part of the integrand using Gauss logarithmic quadrature. *)

				double[] logNaturalGaussCoords = new double[1];
				logNaturalGaussCoords[0] = iLogarithmicIntegrationPoints.getCoord(iIntegrationOrder - 1, k);

				logNaturalGaussCoords[0] = 2 * logNaturalGaussCoords[0] - 1;

				IVector logShapeFunction = shape.getShapeFunction(logNaturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix logDerivedShapeFunction = shape.getDerivedShapeFunction(logNaturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				double logWeight = iLogarithmicIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double logJac = analysisModel.getBoundaryElementJacobianTransformation(logDerivedShapeFunction, cartesianNodalCoordsMatrix);

				IMatrix singKernel = fs.getKernelSingularPartFor1DWeaklyIntegration(key, materialvalues);				
				
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledRegKernel = regKernel.scaleMatrix(shapeFunction.getElement(i) * jac * weight);					
					IMatrix scaledSingKernel = singKernel.scaleMatrix(logShapeFunction.getElement(i) * logJac * logWeight);						
					coefficients.addMatrix(scaledRegKernel, 0, i * numCol);
					coefficients.addMatrix(scaledSingKernel, 0, i * numCol);
				}
			}
			break;

		case 1:        	
			// (* Second Node Singular. *)
			for (int k = 0; k < iIntegrationOrder; k++) {

				// (* Evaluation of the regular part of the integrand using Gauss standard quadrature. *)

				double[] naturalGaussCoords = new double[1];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);

				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				IVector vgx = new IVector(2);
				vgx.setElement(0, cartesianGaussPoint.getX() - e.getIncidence().get(1).getX());
				vgx.setElement(1, cartesianGaussPoint.getY() - e.getIncidence().get(1).getY());				
				vgx.scale(2 / (-naturalGaussCoords[0] + 1));				
				vgx.setElement(0, Math.pow(vgx.getElement(0), 2));
				vgx.setElement(1, Math.pow(vgx.getElement(1), 2));

				double dNonSing = -0.5 * Math.log(vgx.getElement(0) + vgx.getElement(1));				
				IMatrix regKernel = fs.getKernelRegularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPoint, materialvalues, dNonSing);

				// (* Evaluation of the singular part of the integrand using Gauss logarithmic quadrature. *)

				double[] logNaturalGaussCoords = new double[1];
				logNaturalGaussCoords[0] = iLogarithmicIntegrationPoints.getCoord(iIntegrationOrder - 1, k);

				logNaturalGaussCoords[0] = 1 - 2 * logNaturalGaussCoords[0];

				IVector logShapeFunction = shape.getShapeFunction(logNaturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix logDerivedShapeFunction = shape.getDerivedShapeFunction(logNaturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				double logWeight = iLogarithmicIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double logJac = analysisModel.getBoundaryElementJacobianTransformation(logDerivedShapeFunction, cartesianNodalCoordsMatrix);

				IMatrix singKernel = fs.getKernelSingularPartFor1DWeaklyIntegration(key, materialvalues);				
				
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledRegKernel = regKernel.scaleMatrix(shapeFunction.getElement(i) * jac * weight);					
					IMatrix scaledSingKernel = singKernel.scaleMatrix(logShapeFunction.getElement(i) * logJac * logWeight);						
					coefficients.addMatrix(scaledRegKernel, 0, i * numCol);
					coefficients.addMatrix(scaledSingKernel, 0, i * numCol);
				}
			}
			break;

		case 2:
			// (* Third Node Singular. *)
			for (int k = 0; k < iIntegrationOrder; k++) {

				// (* Evaluation of the regular part of the integrand using Gauss standard quadrature. *)

				double[] naturalGaussCoords = new double[1];
				naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, k);

				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				IVector vgx = new IVector(2);
				vgx.setElement(0, cartesianGaussPoint.getX() - e.getIncidence().get(2).getX());
				vgx.setElement(1, cartesianGaussPoint.getY() - e.getIncidence().get(2).getY());				
				vgx.scale(1 / naturalGaussCoords[0]);				
				vgx.setElement(0, Math.pow(vgx.getElement(0), 2));
				vgx.setElement(1, Math.pow(vgx.getElement(1), 2));

				double dNonSing = -0.5 * Math.log(vgx.getElement(0) + vgx.getElement(1));
				IMatrix regKernel = fs.getKernelRegularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPoint, materialvalues, dNonSing);

				// (* Evaluation of the singular part of the integrand using Gauss logarithmic quadrature. *)
				
				double[] logNaturalGaussCoords = new double[1];
				logNaturalGaussCoords[0] = iLogarithmicIntegrationPoints.getCoord(iIntegrationOrder - 1, k);

				double[] intrinsicNewGaussCoords1 = new double[1];
				double[] intrinsicNewGaussCoords2 = new double[1];
				intrinsicNewGaussCoords1[0] = logNaturalGaussCoords[0];
				intrinsicNewGaussCoords2[0] = -logNaturalGaussCoords[0];

				IVector logShapeFunction1 = shape.getShapeFunction(intrinsicNewGaussCoords1, cartesianNodalCoordsMatrix, lb);
				IVector logShapeFunction2 = shape.getShapeFunction(intrinsicNewGaussCoords2, cartesianNodalCoordsMatrix, lb);
				IMatrix logDerivedShapeFunction1 = shape.getDerivedShapeFunction(intrinsicNewGaussCoords1, cartesianNodalCoordsMatrix, lb);
				IMatrix logDerivedShapeFunction2 = shape.getDerivedShapeFunction(intrinsicNewGaussCoords2, cartesianNodalCoordsMatrix, lb);
				double logWeights = iLogarithmicIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double logJac1 = analysisModel.getBoundaryElementJacobianTransformation(logDerivedShapeFunction1, cartesianNodalCoordsMatrix);
				double logJac2 = analysisModel.getBoundaryElementJacobianTransformation(logDerivedShapeFunction2, cartesianNodalCoordsMatrix);

				IMatrix singKernel = fs.getKernelSingularPartFor1DWeaklyIntegration(key, materialvalues);

				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledRegKernel = regKernel.scaleMatrix(shapeFunction.getElement(i) * jac * weight);
					IMatrix scaledSingKernel = singKernel.scaleMatrix((logShapeFunction1.getElement(i) * logJac1 + logShapeFunction2.getElement(i) * logJac2) * logWeights * 0.5);						
					coefficients.addMatrix(scaledRegKernel, 0, i * numCol);
					coefficients.addMatrix(scaledSingKernel, 0, i * numCol);
				}

			}

			break;

		default:
			throw new UnsupportedOperationException("Operation not supported");
		}
		
		return coefficients;

	}

	/** The method responsible to evaluate the weakly singular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key. */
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

	/** The method responsible to evaluate the weakly singular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key. */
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
