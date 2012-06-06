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

	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol1D(String key, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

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

		int iNodesPerElem = shape.getNumberOfNodes();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * iNodesPerElem);

		for (int i = 0; i < iIntegrationOrder; i++) {

			double[] naturalGaussCoords = new double[1];
			naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);			
			IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());			
			double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
			double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

			// compute fundamental solution
			IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
			for (int k = 0; k < iNodesPerElem; k++) {
				IMatrix scaledKernel = kernel.scaleMatrix(shapeFunction.getElement(k) * jac * weight);
				coefficients.addMatrix(scaledKernel, 0, numCol * k);
			}

		}

		return coefficients;

	}

	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateFundSol1D(String key, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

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

		IMatrix coefficients = fs.getKernelSize(key);

		for (int i = 0; i < iIntegrationOrder; i++) {

			double[] naturalGaussCoords = new double[1];
			naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());			
			double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
			double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

			// compute fundamental solution
			IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
			IMatrix scaledKernel = kernel.scaleMatrix(jac * weight);
			coefficients.add(scaledKernel);
		}

		return coefficients;

	}

	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateCoordinateFundSol1D(String key, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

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

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * numCol);

		for (int i = 0; i < iIntegrationOrder; i++) {

			double[] naturalGaussCoords = new double[1];
			naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());			
			double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
			double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

			// compute fundamental solution
			IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
			for (int k = 0; k < numCol; k++) {				
				IMatrix scaledKernel = kernel.scaleMatrix(cartesianGaussPoint.getCoords()[k] * jac * weight);
				coefficients.addMatrix(scaledKernel, 0, numCol * k);
			}

		}

		return coefficients;

	}

	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateNormalFundSol1D(String key, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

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

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * numCol);

		for (int i = 0; i < iIntegrationOrder; i++) {

			double[] naturalGaussCoords = new double[1];
			naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
			IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());			
			double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
			double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

			// compute fundamental solutions
			IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
			for (int k = 0; k < numCol; k++) {				
				IMatrix scaledKernel = kernel.scaleMatrix(vNormal.getElement(k) * jac * weight);
				coefficients.addMatrix(scaledKernel, 0, numCol * k);
			}

		}

		return coefficients;

	}

	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol2D(String key, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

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

		for (int i = 0; i < io; i++) {			

			for (int j = 0; j < io; j++) {

				double[] naturalGaussCoords = new double[2];

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(io - 1, i);
				double xsiWeight = iGaussIntegrationPoints.getWeight(io - 1, i);

				naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(io - 1, j);				
				double etaWeight = iGaussIntegrationPoints.getWeight(io - 1, j);

				IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());				
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
				IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
				
				// compute fundamental solution
				IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				for (int k = 0; k < iNodesPerElem; k++) {
					IMatrix scaledKernel = kernel.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.addMatrix(scaledKernel, 0, numCol * k);
				}

			}

		}
		
		return coefficients;

	}
	
	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateFundSol2D(String key, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		IMatrix coefficients = fs.getKernelSize(key);

		for (int i = 0; i < io; i++) {			

			for (int j = 0; j < io; j++) {

				double[] naturalGaussCoords = new double[2];

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(io - 1, i);
				double xsiWeight = iGaussIntegrationPoints.getWeight(io - 1, i);

				naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(io - 1, j);				
				double etaWeight = iGaussIntegrationPoints.getWeight(io - 1, j);

				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());				
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
				IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
				
				// compute fundamental solution
				IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				IMatrix scaledKernel = kernel.scaleMatrix(jac * xsiWeight * etaWeight);
				coefficients.add(scaledKernel);

			}

		}
		
		return coefficients;

	}
	
	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateCoordinateFundSol2D(String key, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * numCol);

		for (int i = 0; i < io; i++) {			

			for (int j = 0; j < io; j++) {

				double[] naturalGaussCoords = new double[2];

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(io - 1, i);
				double xsiWeight = iGaussIntegrationPoints.getWeight(io - 1, i);

				naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(io - 1, j);				
				double etaWeight = iGaussIntegrationPoints.getWeight(io - 1, j);

				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());				
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
				IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

				// compute fundamental solution
				IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				for (int k = 0; k < numCol; k++) {				
					IMatrix scaledKernel = kernel.scaleMatrix(cartesianGaussPoint.getCoords()[k] * jac * xsiWeight * etaWeight);
					coefficients.addMatrix(scaledKernel, 0, numCol * k);
				}

			}

		}
		
		return coefficients;

	}
	
	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateNormalFundSol2D(String key, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

		// OBS. Each boundary element has only one degeneration which holds the element material.
		Degeneration degeneration = e.getDegenerations().listIterator().next();
		HashMap<String, Double> materialvalues = degeneration.getMaterial().getMaterialValues();

		BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
		Shape shape = e.getShape();
		double[] lb = e.getShiftLambda();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

		IMatrix coefficients = fs.getKernelSize(key);
		int numRow = coefficients.getNumRow();
		int numCol = coefficients.getNumCol();
		coefficients.setSize(numRow, numCol * numCol);

		for (int i = 0; i < io; i++) {			

			for (int j = 0; j < io; j++) {

				double[] naturalGaussCoords = new double[2];

				naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(io - 1, i);
				double xsiWeight = iGaussIntegrationPoints.getWeight(io - 1, i);

				naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(io - 1, j);				
				double etaWeight = iGaussIntegrationPoints.getWeight(io - 1, j);

				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
				IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());				
				double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
				IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

				// compute fundamental solutions
				IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
				for (int k = 0; k < numCol; k++) {				
					IMatrix scaledKernel = kernel.scaleMatrix(vNormal.getElement(k) * jac * xsiWeight * etaWeight);
					coefficients.addMatrix(scaledKernel, 0, numCol * k);
				}

			}

		}
		
		return coefficients;

	}
	
	/**
	 * The method responsible to evaluate the regular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The current collocation node.
	 * @param io The integration order to be used in the regular integration.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp and key.
	 */
	public static IMatrix integrateShapeFundSol3D(String key, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

		IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);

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

		double[] naturalGaussCoords = new double[e.getAnalysisModel().getDominion()];

		for (int i = 0; i < io; i++) {			

			for (int j = 0; j < io; j++) {

				for (int z = 0; z < io; z++) {

					naturalGaussCoords [0] = iGaussIntegrationPoints.getCoord(io - 1, i);
					double xsiWeight = iGaussIntegrationPoints.getWeight(io - 1, i);

					naturalGaussCoords [1] = iGaussIntegrationPoints.getCoord(io - 1, j);					
					double etaWeight = iGaussIntegrationPoints.getWeight(io - 1, j);

					naturalGaussCoords [2] = iGaussIntegrationPoints.getCoord(io - 1, z);				
					double zetaWeight = iGaussIntegrationPoints.getWeight(io - 1, z);

					IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
					IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
					IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());				
					double jac = e.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
					IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

					// compute fundamental solution
					IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
					for (int k = 0; k < iNodesPerElem; k++) {
						IMatrix scaledKernel = kernel.scaleMatrix(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight * zetaWeight);
						coefficients.addMatrix(scaledKernel, 0, numCol * k);
					}
					

				}

			}

		}
		
		return coefficients;		

	}

}
