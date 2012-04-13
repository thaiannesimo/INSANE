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

package br.ufmg.dees.insane.model.bemModel.element;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing a BEM element.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */

public class BemBoundaryElement extends BemElement {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IVector getCartesianPointCoords(double[] point) {		
		double[] lb = this.getShiftLambda();		
		IMatrix matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix(), lb));
		IVector pointCoords = new IVector(matrixN.getNumRow());
		pointCoords.mul(matrixN, this.getCartesianNodalCoordsVector());
		return pointCoords;
	}
	
	/**
	 * Evaluate the ENF (equivalent nodal forces) matrix of the corresponding element.
	 * @return The ENF matrix of the corresponding element. 
	 */ 
	public IMatrix evaluateENFMatrix() {		
		// Exclusive ProblemDriver: Cast BemProblemDriver		
		return ((BemProblemDriver) this.getProblemDriver()).getENFMatrix(this);
	
	}
	
	/**
	 * Get the value of the outward normal of the boundary of the corresponding BemNode considering this element.
	 * @param n A BemNode
	 * @return A IVector containing the values of the outward normal. 
	 */ 
	public IVector getNodeNormal(BemNode n) {		
		
		IMatrix nodalnaturalCoords = this.getShape().getNaturalNodalCoords();
		int loc = whichNode(n);
		
		double[] naturalCoords = new double[1];
		
		naturalCoords [0] = nodalnaturalCoords.getElement(0, loc);	
		
		double[] lb = this.getShiftLambda();
		
		IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
		IMatrix derivedShapeFunction = this.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, lb);
		
		return ((BemAnalysisModel) this.getAnalysisModel()).getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
		
	}
	
	/**
	 * Get the value of the displacement gradient Aklr matrix of the corresponding BemNode considering this element.
	 * @param n A BemNode
	 * @return A IMatrix containing the values of the displacement gradient Aklr matrix. 
	 */ 
	public IMatrix getDisplacementGradientAkmrMatrix(BemNode n) {
		
		BemAnalysisModel analysisModel = (BemAnalysisModel) this.getAnalysisModel();
		HashMap<String, Double> matValues = this.getDegenerations().listIterator().next().getMaterial().getMaterialValues();
		
		IMatrix nodalnaturalCoords = this.getShape().getNaturalNodalCoords();
		int loc = whichNode(n);
		
		double[] naturalCoords = new double[1];		
		naturalCoords [0] = nodalnaturalCoords.getElement(0, loc);
		
		double[] lb = this.getShiftLambda();
		
		IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
		IMatrix derivedShapeFunction = this.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, lb);
		
		IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
		
		IMatrix mAklr = analysisModel.getDisplacementGradientMatrixAklr(vNormal, matValues);
		
		return mAklr;
		
	}
	
	/**
	 * Get the value of the displacement gradient Bklr matrices of the corresponding BemNode considering this element.
	 * @param n A BemNode
	 * @return A IMatrix containing the values of the displacement gradient Bklr matrices. 
	 */ 
	public IMatrix getDisplacementGradientBkmriMatrices(BemNode n) {
		
		BemAnalysisModel analysisModel = (BemAnalysisModel) this.getAnalysisModel();
		HashMap<String, Double> matValues = this.getDegenerations().listIterator().next().getMaterial().getMaterialValues();
		
		IMatrix nodalnaturalCoords = this.getShape().getNaturalNodalCoords();
		int iNodesPerElem = this.getShape().getNumberOfNodes();
		int loc = whichNode(n);
		
		double[] naturalCoords = new double[1];		
		naturalCoords [0] = nodalnaturalCoords.getElement(0, loc);
		
		double[] lb = this.getShiftLambda();
		
		IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
		IMatrix derivedShapeFunction = this.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, lb);
		double jac = analysisModel.getBoundaryElementJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
		
		IVector vNormal = analysisModel.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
		
		IMatrix mBklr = analysisModel.getDisplacementGradientMatrixBklr(jac, vNormal, matValues);
		
		IMatrix mNsBklr = new IMatrix(mBklr.getNumRow(), mBklr.getNumCol() * iNodesPerElem);
		mNsBklr.setZero();
		
		for (int i = 0; i < iNodesPerElem; i++) {
			
			IMatrix scaledmBklr = mBklr.scaleMatrix(derivedShapeFunction.getElement(0, i));
			mNsBklr.addMatrix(scaledmBklr, 0, i * mBklr.getNumCol());		
		
		}	
		
		return mNsBklr;
		
	}
	
	/**
	 * Get the value of the tractions of the boundary of the corresponding BemNode considering this element.
	 * @param n A BemNode
	 * @return A IVector containing the values of the tractions. 
	 */
	public IVector getNodeTraction(BemNode n) {		
		int iDoF = n.getNumberOfDegreesOfFreedom();
		int loc = whichNode(n);		
		IVector vTractions = new IVector(iDoF);				
				for (int i = 0; i < iDoF; i++) {					
					vTractions.setElement(i, this.getIncidence().get(loc).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(i));					
				}			
		
		return vTractions;

	}

}
