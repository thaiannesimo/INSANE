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
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryOuterBoundary;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/** A class which responsible for the strongly singular integration.
 * @author Filipe Emanuel
 * @since May 2012
 */
public class BemStronglySingularIntegrator {

	/**
	 * The method responsible to evaluate the weakly singular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol2D(String key, BemElement e, BemNode cp, FundamentalSolution fs) {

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
						IMatrix scaledKernel = kernel.scaleMatrix((shapeFunctionS.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight);
						coefficients.addMatrix(scaledKernel, 0, numCol * k);
					}					
				}
			}
		}

		// Evaluation of the mWijkl outer boundary terms.
		ArrayList<BemAuxiliaryOuterBoundary> outerBoundariesList = e.getOuterBoundaries(cp);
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

				IVector vDistanceVector = new IVector(2);
				double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
				vDistanceVector.scale(dR);

				double dot = vDistanceVector.dot(vNormal);
				double clog = Math.log(dR);

				// compute fundamental solution
				IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);				
				IMatrix scaledKernel = kernel.scaleMatrix(jac * xsiWeight * dot * clog);
				coefficients.addMatrix(scaledKernel, 0, numCol * iSingularNode);
				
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
	public static IMatrix integrateShapeFundSol3D(String key, BemElement e, BemNode cp, FundamentalSolution fs) {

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
							IMatrix scaledKernel = kernel.scaleMatrix((shapeFunctionS.getElement(k) - vKroneckerDelta.getElement(k)) * jac * xsiWeight * etaWeight * zetaWeight);
							coefficients.addMatrix(scaledKernel, 0, numCol * k);
						}	
					}
				}				
			}
		}

		// Evaluation of the mWijkl outer boundary terms.
		ArrayList<BemAuxiliaryOuterBoundary> outerBoundariesList = e.getOuterBoundaries(cp);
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

					IVector vDistanceVector = new IVector(3);
					double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
					vDistanceVector.scale(dR);

					double dot = vDistanceVector.dot(vNormal);
					double clog = Math.log(dR);
					
					// compute fundamental solution
					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);				
					IMatrix scaledKernel = kernel.scaleMatrix(jac * xsiWeight * etaWeight * dot * clog);
					coefficients.addMatrix(scaledKernel, 0, numCol * iSingularNode);

				}
			}
		}
		
		return coefficients;

	}

}
