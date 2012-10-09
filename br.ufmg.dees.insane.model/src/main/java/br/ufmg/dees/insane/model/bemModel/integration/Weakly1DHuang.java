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

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/** A class which is responsible for 1D weakly singular integrations.
 * @author Filipe Emanuel
 * @since August 2012 */
public class Weakly1DHuang extends BemSingularIntegrator {	
	
	@Override
	public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

		// (*  Q. Huang and T. A. Cruse. Some notes on singular integral techniques in boundary
		// element analysis.  International Journal for Numerical Methods in Engineering, 1993. *)

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
		IntegrationPoint iLogarithmicIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.LOGARITHMIC);
		int iIntegrationOrder = 8;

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
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords, lb).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
				IVector vNormal = shape.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

				IVector vgx = new IVector(2);
				vgx.setElement(0, cartesianGaussPoint.getX() - e.getIncidence().get(0).getX());
				vgx.setElement(1, cartesianGaussPoint.getY() - e.getIncidence().get(0).getY());				
				vgx.scale(2 / (naturalGaussCoords[0] + 1));				
				vgx.setElement(0, Math.pow(vgx.getElement(0), 2));
				vgx.setElement(1, Math.pow(vgx.getElement(1), 2));

				double dNonSing = -0.5 * Math.log(vgx.getElement(0) + vgx.getElement(1));				
				IMatrix regKernel = fs.getKernelRegularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues, dNonSing);

				// (* Evaluation of the singular part of the integrand using Gauss logarithmic quadrature. *)

				double[] logNaturalGaussCoords = new double[1];
				logNaturalGaussCoords[0] = iLogarithmicIntegrationPoints.getCoord(iIntegrationOrder - 1, k);

				logNaturalGaussCoords[0] = 2 * logNaturalGaussCoords[0] - 1;

				IVector logShapeFunction = shape.getShapeFunction(logNaturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix logDerivedShapeFunction = shape.getDerivedShapeFunction(logNaturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				double logWeight = iLogarithmicIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double logJac = analysisModel.getJacobianTransformation(logDerivedShapeFunction, cartesianNodalCoordsMatrix);

				IMatrix singKernel = fs.getKernelSingularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);				
				
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledRegKernel = regKernel.scale2(shapeFunction.getElement(i) * jac * weight);					
					IMatrix scaledSingKernel = singKernel.scale2(logShapeFunction.getElement(i) * logJac * logWeight);						
					coefficients.add(scaledRegKernel, 0, i * numCol);
					coefficients.add(scaledSingKernel, 0, i * numCol);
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
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords, lb).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
				IVector vNormal = shape.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

				IVector vgx = new IVector(2);
				vgx.setElement(0, cartesianGaussPoint.getX() - e.getIncidence().get(1).getX());
				vgx.setElement(1, cartesianGaussPoint.getY() - e.getIncidence().get(1).getY());				
				vgx.scale(2 / (-naturalGaussCoords[0] + 1));				
				vgx.setElement(0, Math.pow(vgx.getElement(0), 2));
				vgx.setElement(1, Math.pow(vgx.getElement(1), 2));

				double dNonSing = -0.5 * Math.log(vgx.getElement(0) + vgx.getElement(1));				
				IMatrix regKernel = fs.getKernelRegularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues, dNonSing);

				// (* Evaluation of the singular part of the integrand using Gauss logarithmic quadrature. *)

				double[] logNaturalGaussCoords = new double[1];
				logNaturalGaussCoords[0] = iLogarithmicIntegrationPoints.getCoord(iIntegrationOrder - 1, k);

				logNaturalGaussCoords[0] = 1 - 2 * logNaturalGaussCoords[0];

				IVector logShapeFunction = shape.getShapeFunction(logNaturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix logDerivedShapeFunction = shape.getDerivedShapeFunction(logNaturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				double logWeight = iLogarithmicIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double logJac = analysisModel.getJacobianTransformation(logDerivedShapeFunction, cartesianNodalCoordsMatrix);

				IMatrix singKernel = fs.getKernelSingularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);				
				
				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledRegKernel = regKernel.scale2(shapeFunction.getElement(i) * jac * weight);					
					IMatrix scaledSingKernel = singKernel.scale2(logShapeFunction.getElement(i) * logJac * logWeight);						
					coefficients.add(scaledRegKernel, 0, i * numCol);
					coefficients.add(scaledSingKernel, 0, i * numCol);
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
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords, lb).toDoubleArray());
				double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, k);
				double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
				IVector vNormal = shape.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

				IVector vgx = new IVector(2);
				vgx.setElement(0, cartesianGaussPoint.getX() - e.getIncidence().get(2).getX());
				vgx.setElement(1, cartesianGaussPoint.getY() - e.getIncidence().get(2).getY());				
				vgx.scale(1 / naturalGaussCoords[0]);				
				vgx.setElement(0, Math.pow(vgx.getElement(0), 2));
				vgx.setElement(1, Math.pow(vgx.getElement(1), 2));

				double dNonSing = -0.5 * Math.log(vgx.getElement(0) + vgx.getElement(1));
				IMatrix regKernel = fs.getKernelRegularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues, dNonSing);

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
				double logJac1 = analysisModel.getJacobianTransformation(logDerivedShapeFunction1, cartesianNodalCoordsMatrix);
				double logJac2 = analysisModel.getJacobianTransformation(logDerivedShapeFunction2, cartesianNodalCoordsMatrix);

				IMatrix singKernel = fs.getKernelSingularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

				for (int i = 0; i < iNodesPerElem; i++) {
					IMatrix scaledRegKernel = regKernel.scale2(shapeFunction.getElement(i) * jac * weight);
					IMatrix scaledSingKernel = singKernel.scale2((logShapeFunction1.getElement(i) * logJac1 + logShapeFunction2.getElement(i) * logJac2) * logWeights * 0.5);						
					coefficients.add(scaledRegKernel, 0, i * numCol);
					coefficients.add(scaledSingKernel, 0, i * numCol);
				}

			}

			break;

		default:
			throw new UnsupportedOperationException("Operation not supported");
		}
		
		return coefficients;

	}

}
