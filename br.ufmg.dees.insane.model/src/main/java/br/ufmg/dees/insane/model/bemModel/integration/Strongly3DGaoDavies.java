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
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/** A class which responsible for the 3D strongly singular integration.
 * @author Filipe Emanuel
 * @since August 2012 */
public class Strongly3DGaoDavies implements BemSingularIntegrator {

	/** {@inheritDoc} */
	public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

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

						IVector vDistanceVector = new IVector(analysisModel.getDominion());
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
