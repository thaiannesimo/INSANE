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
import br.ufmg.dees.insane.model.femModel.shape.SubElementable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/** A class which is responsible for 2D and 3D strongly singular integrations.
 * @author Filipe Emanuel
 * @since August 2012 */
public class Strongly2D3DGaoDavies extends BemSingularIntegrator {

	/** {@inheritDoc} */
	public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {
		
		int nNCoords = e.getShape().getNumberOfNaturalCoords();

		ArrayList<double[]> gaussPoints = new ArrayList<double[]>();
		ArrayList<Double> gaussWeights = new ArrayList<Double>();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();
		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		int iSingularNode = e.whichNode(cp);
		
		boolean bNormal = true;
		IVector vNormal = null;
		if (nNCoords == 0 || nNCoords == 3) {
			bNormal = false;
			vNormal = new IVector(analysisModel.getDominion());
		}
		
		IVector vKroneckerDelta = new IVector(iNodesPerElem);
		vKroneckerDelta.setElement(iSingularNode, 1);

		// (* Evaluation for each sub element. *)
		
		int subElementShapeNumberOfNaturalCoords = ((SubElementable) e.getShape()).getSubElementShape().getNumberOfNaturalCoords();
		IntegrationPoint.fillArrayWithIntegrationPoints(subElementShapeNumberOfNaturalCoords, 8, IntegrationPoint.GAUSS, gaussPoints, gaussWeights);
		
		ArrayList<BemElement> subElementsArray = e.instanciateSubElements(iSingularNode, shape.getNaturalNodalCoords());
		ListIterator<BemElement> subElementsIterator = subElementsArray.listIterator();
		while (subElementsIterator.hasNext()) {

			BemElement subElement = subElementsIterator.next();
			Shape subShape = subElement.getShape();
			IMatrix subCartesianNodalCoordsMatrix = subElement.getCartesianNodalCoordsMatrix();			

			for (int i = 0; i < gaussPoints.size(); i++) {

				double[] gaussPoint = gaussPoints.get(i);
				double gaussWeight = gaussWeights.get(i);

				IMatrix subDerivedShapeFunction = subShape.getDerivedShapeFunction(gaussPoint, subCartesianNodalCoordsMatrix, lb);
				double subElementJacobian = analysisModel.getJacobianTransformation(subDerivedShapeFunction, subCartesianNodalCoordsMatrix);

				double[] modifiedNaturalCoords = subElement.getCartesianPointCoords(gaussPoint).toDoubleArray();

				IVector shapeFunction = shape.getShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
				if (bNormal) { vNormal = shape.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix); }
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());
				double elementJacobian = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);

				double jac = elementJacobian * subElementJacobian;

				IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				for (int k = 0; k < iNodesPerElem; k++) {
					IMatrix scaledKernel = kernel.scale2((shapeFunction.getElement(k) - vKroneckerDelta.getElement(k)) * jac * gaussWeight);
					coefficients.add(scaledKernel, 0, numCol * k);
				}
			}
		}
		
		// (* Evaluation of each outer boundary. *)
		
		int outerBoundaryShapeNumberOfNaturalCoords = ((SubElementable) e.getShape()).getBoundaryShape().getNumberOfNaturalCoords();
		IntegrationPoint.fillArrayWithIntegrationPoints(outerBoundaryShapeNumberOfNaturalCoords, 8, IntegrationPoint.GAUSS, gaussPoints, gaussWeights);

		ArrayList<BemElement> outerBoundariesList = e.instanciateElementBoundaries();
		ListIterator<BemElement> outerBoundaries = outerBoundariesList.listIterator();
		while (outerBoundaries.hasNext()) {

			BemElement cOuterBoundary = outerBoundaries.next();

			if (!cOuterBoundary.containNode(cp)) {

				Shape outerShape = cOuterBoundary.getShape();
				IMatrix outerCartesianNodalCoordsMatrix = cOuterBoundary.getCartesianNodalCoordsMatrix();

				for (int i = 0; i < gaussPoints.size(); i++) {

					double[] gaussPoint = gaussPoints.get(i);
					double gaussWeight = gaussWeights.get(i);

					IMatrix outerDerivedShapeFunction = outerShape.getDerivedShapeFunction(gaussPoint, outerCartesianNodalCoordsMatrix, lb);
					double jac = analysisModel.getJacobianTransformation(outerDerivedShapeFunction, outerCartesianNodalCoordsMatrix);
					IVector outerNormal = outerShape.getNormal(outerDerivedShapeFunction, outerCartesianNodalCoordsMatrix);

					IPoint3d cartesianGaussPoint = new IPoint3d(cOuterBoundary.getCartesianPointCoords(gaussPoint).toDoubleArray());	

					IVector vDistanceVector = new IVector(analysisModel.getDominion());
					double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
					vDistanceVector.scale(dR);

					double dot = vDistanceVector.dot(outerNormal);
					double clog = Math.log(dR);

					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, outerNormal, materialvalues);				
					IMatrix scaledKernel = kernel.scale2(jac * gaussWeight * dot * clog);
					coefficients.add(scaledKernel, 0, numCol * iSingularNode);

				}
			}
		}

		return coefficients;

	}

}
