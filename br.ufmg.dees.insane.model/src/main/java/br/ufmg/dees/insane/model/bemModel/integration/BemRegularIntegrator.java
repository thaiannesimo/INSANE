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
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/** A class which responsible for the regular integration.
 * @author Filipe Emanuel
 * @since May 2012
 */
public class BemRegularIntegrator {

	// Types of regular integrals available.
	public static final int KERNEL = 0;
	public static final int SHAPE_KERNEL = 1;
	public static final int NORMAL_KERNEL = 2;
	public static final int COORDINATE_KERNEL = 3;

	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param typekey An id key tag for which type of regular integration to perform (see class defined static int's).
	 * @param coefficients A IMatrix to hold the integration coefficients.
	 * @param kernel The fundamental solution kernel as a IMatrix.
	 * @param shapeFunction The integration point shape function values as a IVector.
	 * @param vNormal The integration point outward normal as a IVector.
	 * @param cartesianGaussPoint The integration point Cartesian coordinates as a IPoint3d.
	 * @param jac The integration point jacobian as a double.
	 * @param weight The Gauss quadrature weights as a IVector.
	 * @return A matrix with the integration coefficients. */
	public static IMatrix integrateRegularType(int typekey, IMatrix coefficients, IMatrix kernel, IVector shapeFunction, IVector vNormal, IPoint3d cartesianGaussPoint, double jac, IVector weight) {

		switch (typekey) {

		case BemRegularIntegrator.KERNEL:			
			coefficients.addMatrix(kernel, 0, 0);
			break;

		case BemRegularIntegrator.SHAPE_KERNEL:
			for (int k = 0; k < shapeFunction.getSize(); k++) {
				coefficients.addMatrix(kernel.scaleMatrix(shapeFunction.getElement(k)), 0, kernel.getNumCol() * k);
			}
			break;

		case BemRegularIntegrator.NORMAL_KERNEL:
			for (int k = 0; k < vNormal.getSize(); k++) {
				coefficients.addMatrix(kernel.scaleMatrix(vNormal.getElement(k)), 0, kernel.getNumCol() * k);
			}
			break;

		case BemRegularIntegrator.COORDINATE_KERNEL:
			for (int k = 0; k < vNormal.getSize(); k++) {
				coefficients.addMatrix(kernel.scaleMatrix(cartesianGaussPoint.getCoords()[k]), 0, kernel.getNumCol() * k);
			}
			break;

		default:
			throw new UnsupportedOperationException("Regular integration type undefined!!");
		}

		return coefficients;

	}


	/**
	 * The method responsible to evaluate the 1D regular integrations.
	 * @param coefficients A hash map to hold the integration coefficients.
	 * @param integrations A hash map containing various id key tags to identify: what to integrate, which type of regular integration to perform, and where to store.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution. */
	public static void integrate1D(HashMap<String, IMatrix> coefficients, HashMap<String, int[]> integrations, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		double[] naturalGaussCoords = new double[1];
		IVector weight = new IVector(1);

		for (int i = 0; i < io; i++) {

			naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(io - 1, i);
			weight.setElement(0, iGaussIntegrationPoints.getWeight(io - 1, i));

			IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
			
			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());

			for (int r = 0; r < integrations.size(); r++) {

				int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
				int typekey = integrations.get(integrations.keySet().toArray()[r])[1];
				IMatrix aux = coefficients.get(integrations.keySet().toArray()[r].toString());

				IMatrix kernel = fs.getKernel(kernelkey, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

				IMatrix scaledKernel = kernel.scaleMatrix(jac);
				for (int t = 0; t < weight.getSize(); t++) {
					scaledKernel = scaledKernel.scaleMatrix(weight.getElement(t));
				}	

				integrateRegularType(typekey, aux, scaledKernel, shapeFunction, vNormal, cartesianGaussPoint, jac, weight);

			}
		}
	}

	/**
	 * The method responsible to evaluate the 2D regular integrations.
	 * @param coefficients A hash map to hold the integration coefficients.
	 * @param integrations A hash map containing various id key tags to identify: what to integrate, which type of regular integration to perform, and where to store.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution. */
	public static void integrate2D(HashMap<String, IMatrix> coefficients, HashMap<String, int[]> integrations, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		
		double[] naturalGaussCoords = new double[2];
		IVector weight = new IVector(2);

		for (int i = 0; i < io; i++) {
			for (int j = 0; j < io; j++) {

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(io - 1, i);
				naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(io - 1, j);				

				weight.setElement(0, iGaussIntegrationPoints.getWeight(io - 1, i));
				weight.setElement(1, iGaussIntegrationPoints.getWeight(io - 1, j));

				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);								
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
				IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
				
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());

				for (int r = 0; r < integrations.size(); r++) {

					int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
					int typekey = integrations.get(integrations.keySet().toArray()[r])[1];
					IMatrix aux = coefficients.get(integrations.keySet().toArray()[r].toString());

					IMatrix kernel = fs.getKernel(kernelkey, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

					IMatrix scaledKernel = kernel.scaleMatrix(jac);
					for (int t = 0; t < weight.getSize(); t++) {
						scaledKernel = scaledKernel.scaleMatrix(weight.getElement(t));
					}	

					integrateRegularType(typekey, aux, scaledKernel, shapeFunction, vNormal, cartesianGaussPoint, jac, weight);

				}
			}
		}
	}
	
	/**
	 * The method responsible to evaluate the 3D regular integrations.
	 * @param coefficients A hash map to hold the integration coefficients.
	 * @param integrations A hash map containing various id key tags to identify: what to integrate, which type of regular integration to perform, and where to store.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution. */
	public static void integrate3D(HashMap<String, IMatrix> coefficients, HashMap<String, int[]> integrations, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		double[] naturalGaussCoords = new double[3];
		IVector weight = new IVector(3);

		for (int i = 0; i < io; i++) {
			for (int j = 0; j < io; j++) {
				for (int z = 0; z < io; z++) {

					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(io - 1, i);
					naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(io - 1, j);
					naturalGaussCoords [2] = iGaussIntegrationPoints.getCoord(io - 1, z);					

					weight.setElement(0, iGaussIntegrationPoints.getWeight(io - 1, i));
					weight.setElement(1, iGaussIntegrationPoints.getWeight(io - 1, j));
					weight.setElement(2, iGaussIntegrationPoints.getWeight(io - 1, z));

					IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
					IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
					double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
					IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
					
					IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());

					for (int r = 0; r < integrations.size(); r++) {

						int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
						int typekey = integrations.get(integrations.keySet().toArray()[r])[1];
						IMatrix aux = coefficients.get(integrations.keySet().toArray()[r].toString());

						IMatrix kernel = fs.getKernel(kernelkey, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

						IMatrix scaledKernel = kernel.scaleMatrix(jac);
						for (int t = 0; t < weight.getSize(); t++) {
							scaledKernel = scaledKernel.scaleMatrix(weight.getElement(t));
						}	

						integrateRegularType(typekey, aux, scaledKernel, shapeFunction, vNormal, cartesianGaussPoint, jac, weight);

					}
				}
			}
		}
	}
	
	/** Initiates the integration matrices setting the size of each one. 
	 * @param coefficients A hash map which will hold the integration coefficients.
	 * @param integrations A hash map containing various id key tags to identify: what to integrate, which type of regular integration to perform, and where to store.
	 * @param be The boundary element or cell to be integrated.
	 * @param fs The fundamental solution. */
	public static void initMatrices(HashMap<String, IMatrix> coefficients, HashMap<String, int[]> integrations, BemElement be, FundamentalSolution fs) {
		
		for (int r = 0; r < integrations.size(); r++) {			
			
			int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
			int typekey = integrations.get(integrations.keySet().toArray()[r])[1];
			int iDoF = be.getAnalysisModel().getNumberOfDOF(1);
			int iNodesPerElem = be.getIncidence().size();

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
				throw new UnsupportedOperationException("Integration type undefined!!");
			}
			
			coefficients.put(integrations.keySet().toArray()[r].toString(), aux);

		}		
		
	}

}
