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

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/** A class which responsible for the regular integration.
 * @author Filipe Emanuel
 * @since August 2012 */
public abstract class BemRegularIntegrator {

	// Types of regular integrals available.

	public static final int KERNEL = 0;
	public static final int SHAPE_KERNEL = 1;
	public static final int NORMAL_KERNEL = 2;
	public static final int COORDINATE_KERNEL = 3;

	/** Method responsible to evaluate BEM regular integrations.
	 * @param coefficientsMap A hash map to hold the integration coefficients.
	 * @param integrations A hash map containing various id key tags to identify: what to integrate, which type of regular integration to perform, and where to store on the coefficientsMap.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution. */
	public static void integrate(HashMap<String, IMatrix> coefficientsMap, HashMap<String, int[]> integrations, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

		ArrayList<double[]> gaussPoints = new ArrayList<double[]>();
		ArrayList<Double> gaussWeights = new ArrayList<Double>();
		
		initGaussPoints(e, io, gaussPoints, gaussWeights);
		initMatrices(coefficientsMap, integrations, e, fs);

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

		for (int i = 0; i < gaussPoints.size(); i++) {

			double[] gaussPoint = gaussPoints.get(i);
			double gaussWeight = gaussWeights.get(i);

			IVector shapeFunction = shape.getShapeFunction(gaussPoint, cartesianNodalCoordsMatrix, lb);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(gaussPoint, cartesianNodalCoordsMatrix, lb);
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(gaussPoint).toDoubleArray());

			for (int r = 0; r < integrations.size(); r++) {

				int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
				int typekey = integrations.get(integrations.keySet().toArray()[r])[1];
				IMatrix coefficients = coefficientsMap.get(integrations.keySet().toArray()[r].toString());

				IMatrix kernel = fs.getKernel(kernelkey, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				kernel.scale(jac * gaussWeight);

				integrateRegularType(typekey, coefficients, kernel, shapeFunction, vNormal, cartesianGaussPoint);

			}
		}
	}	

	/** Initiates the integration matrices setting the size of each one.
	 * @param e The boundary element or cell to be integrated.
	 * @param io The integration order to be used in the regular integration.
	 * @param gaussPoints An arraylist with the Gauss points. 
	 * @param gaussWeights An arraylist with the Gauss weights. */
	private static void initGaussPoints(BemElement e, int io, ArrayList<double[]> gaussPoints, ArrayList<Double> gaussWeights) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		int iNaturalCoords = e.getShape().getNumberOfNaturalCoords();

		switch (iNaturalCoords) {

		case 1:
			for (int i = 0; i < io; i++) {

				double[] point = new double[iNaturalCoords];
				point[0] = iGaussIntegrationPoints.getCoord(io - 1, i);
				gaussPoints.add(point);

				double weight = iGaussIntegrationPoints.getWeight(io - 1, i);
				gaussWeights.add(weight);

			}
			break;
			
		case 2:
			for (int i = 0; i < io; i++) {
				for (int j = 0; j < io; j++) {

					double[] point = new double[iNaturalCoords];
					point[0] = iGaussIntegrationPoints.getCoord(io - 1, i);
					point[1] = iGaussIntegrationPoints.getCoord(io - 1, j);
					gaussPoints.add(point);

					double weight = iGaussIntegrationPoints.getWeight(io - 1, i) * iGaussIntegrationPoints.getWeight(io - 1, j);
					gaussWeights.add(weight);

				}
			}
			break;
			
		case 3:
			for (int i = 0; i < io; i++) {
				for (int j = 0; j < io; j++) {
					for (int z = 0; z < io; z++) {

						double[] point = new double[iNaturalCoords];
						point[0] = iGaussIntegrationPoints.getCoord(io - 1, i);
						point[1] = iGaussIntegrationPoints.getCoord(io - 1, j);
						point[2] = iGaussIntegrationPoints.getCoord(io - 1, z);
						gaussPoints.add(point);

						double weight = iGaussIntegrationPoints.getWeight(io - 1, i) * iGaussIntegrationPoints.getWeight(io - 1, j) * iGaussIntegrationPoints.getWeight(io - 1, z);
						gaussWeights.add(weight);

					}
				}
			}		
			break;
			
		default:
			throw new UnsupportedOperationException("Regular integration not supported!!");
		}	

	}	

	/** Initiates the integration matrices setting the size of each one. 
	 * @param coefficients A hash map which will hold the integration coefficients.
	 * @param integrations A hash map containing various id key tags to identify: what to integrate, which type of regular integration to perform, and where to store.
	 * @param e The boundary element or cell to be integrated.
	 * @param fs The fundamental solution. */
	private static void initMatrices(HashMap<String, IMatrix> coefficients, HashMap<String, int[]> integrations, BemElement e, FundamentalSolution fs) {

		for (int r = 0; r < integrations.size(); r++) {			

			int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
			int typekey = integrations.get(integrations.keySet().toArray()[r])[1];
			int iDoF = e.getAnalysisModel().getDOFLabels().getSize();
			int iNodesPerElem = e.getIncidence().size();

			IMatrix aux = fs.getKernelSize(kernelkey);			

			switch (typekey) {

			case BemRegularIntegrator.KERNEL:	
				break;

			case BemRegularIntegrator.SHAPE_KERNEL:
				aux.setSize(aux.getNumRow(), aux.getNumCol() * iNodesPerElem);				
				break;

			case BemRegularIntegrator.NORMAL_KERNEL:
				aux.setSize(aux.getNumRow(), aux.getNumCol() * iDoF);			
				break;

			case BemRegularIntegrator.COORDINATE_KERNEL:
				aux.setSize(aux.getNumRow(), aux.getNumCol() * iDoF);				
				break;

			default:
				throw new UnsupportedOperationException("Regular integration type undefined!!");
			}

			coefficients.put(integrations.keySet().toArray()[r].toString(), aux);

		}		

	}

	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param typekey An id key tag for which type of regular integration to perform (see class defined static int's).
	 * @param coefficients A IMatrix to hold the integration coefficients.
	 * @param kernel The fundamental solution kernel as a IMatrix.
	 * @param shapeFunction The integration point shape function values as a IVector.
	 * @param vNormal The integration point outward normal as a IVector.
	 * @param cartesianGaussPoint The integration point Cartesian coordinates as a IPoint3d.
	 * @return A matrix with the integration coefficients. */
	private static IMatrix integrateRegularType(int typekey, IMatrix coefficients, IMatrix kernel, IVector shapeFunction, IVector vNormal, IPoint3d cartesianGaussPoint) {

		switch (typekey) {

		case BemRegularIntegrator.KERNEL:
			coefficients.add(kernel, 0, 0);
			break;

		case BemRegularIntegrator.SHAPE_KERNEL:
			for (int k = 0; k < shapeFunction.getSize(); k++) {
				coefficients.add(kernel.scale2(shapeFunction.getElement(k)), 0, kernel.getNumCol() * k);
			}
			break;

		case BemRegularIntegrator.NORMAL_KERNEL:
			for (int k = 0; k < vNormal.getSize(); k++) {
				coefficients.add(kernel.scale2(vNormal.getElement(k)), 0, kernel.getNumCol() * k);
			}
			break;

		case BemRegularIntegrator.COORDINATE_KERNEL:
			for (int k = 0; k < vNormal.getSize(); k++) {
				coefficients.add(kernel.scale2(cartesianGaussPoint.getCoords()[k]), 0, kernel.getNumCol() * k);
			}
			break;

		default:
			throw new UnsupportedOperationException("Regular integration type undefined!!");
		}

		return coefficients;

	}

}
