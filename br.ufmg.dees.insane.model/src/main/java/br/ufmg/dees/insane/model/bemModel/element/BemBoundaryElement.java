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
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing a BEM element.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */

public class BemBoundaryElement extends BemElement {

	private static final long serialVersionUID = 1L;

	/* The possible keys for the boundary element matrix HashMaps. */

	// displacement gradient matrices.
	public static final String GRADIENT_A = "GRADIENT_A";
	public static final String GRADIENT_B = "GRADIENT_B";

	// displacement BIE coefficients (SR = SELF-REG).
	public static final String U = "U";
	public static final String T = "T";
	public static final String SR_T = "SR_T";

	// stress BIE coefficients (SR = SELF-REG).
	public static final String S = "S";
	public static final String D = "D";
	public static final String SR_COORDINATE_S = "SR_COORDINATE_S";	
	public static final String SR_NORMAL_D = "SR_NORMAL_D";	
	public static final String SR_S = "SR_S";

	// strain BIE coefficients (SR = SELF-REG).
	public static final String SE = "SE";	
	public static final String DE = "DE";	
	public static final String SR_COORDINATE_SE = "SR_COORDINATE_SE";
	public static final String SR_NORMAL_DE = "SR_NORMAL_DE";
	public static final String SR_SE = "SR_SE";

	// Second BIE coefficients (SR = SELF-REG).	
	public static final String DISP_BIE_FIRST_KERNEL = "DISP_BIE_FIRST_KERNEL";
	public static final String DISP_BIE_SECOND_KERNEL = "DISP_BIE_SECOND_KERNEL";
	public static final String SR_DISP_BIE_SECOND_FUNDSOL = "SR_DISP_BIE_SECOND_FUNDSOL";
	public static final String SECOND_BIE_FIRST_KERNEL = "SECOND_BIE_FIRST_KERNEL";
	public static final String SECOND_BIE_SECOND_KERNEL = "SECOND_BIE_SECOND_KERNEL";
	public static final String SR_SECOND_BIE_SECOND_KERNEL = "SR_SECOND_BIE_SECOND_KERNEL";
	public static final String SR_NORMAL_SECOND_BIE_FIRST_KERNEL = "SR_NORMAL_SECOND_BIE_FIRST_KERNEL";
	public static final String SR_COORDINATE_SECOND_BIE_SECOND_KERNEL = "SR_COORDINATE_SECOND_BIE_SECOND_KERNEL";


	/** {@inheritDoc} */
	@Override
	public HashMap<String, IMatrix> getC(BemNode cp) {
		return ((BemProblemDriver) this.getProblemDriver()).getC(this, cp);
	}

	/** {@inheritDoc} */
	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemNode cp) {
		return ((BemProblemDriver) this.getProblemDriver()).getDualInternalVariableBIECoefficients(this, cp);
	}

	/** {@inheritDoc} */
	@Override
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemNode cp) {
		return ((BemProblemDriver) this.getProblemDriver()).getInternalVariableBIECoefficients(this, cp);
	}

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
	 * Get the value of the outward normal of the boundary of the corresponding BemNode considering this element.
	 * @param n A BemNode
	 * @return A IVector containing the values of the outward normal. 
	 */ 
	public IVector getNodeNormal(BemNode n) {		

		int loc = whichNode(n);

		IMatrix nodalnaturalCoords = this.getShape().getNaturalNodalCoords();		
		double[] naturalCoords = new double[nodalnaturalCoords.getNumRow()];		
		for (int i = 0; i < naturalCoords.length; i++) {
			naturalCoords [i] = nodalnaturalCoords.getElement(i, loc);
		}	

		double[] lb = this.getShiftLambda();

		IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
		IMatrix derivedShapeFunction = this.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, lb);

		return ((BemAnalysisModel) this.getAnalysisModel()).getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

	}

	/** Evaluate the displacement gradient at given boundary node.
	 * @param nbn A boundary node.
	 * @return A IMatrix containing the displacement gradient values.*/
	public IMatrix getDisplacementGradient(BemNode nbn) {

		int iDoF = nbn.getNumberOfDegreesOfFreedom();
		int loc = this.whichNode(nbn);
		ElementNode nbnElementNode = this.getIncidence().get(loc);
		int iNodesPerElem = this.getShape().getNumberOfNodes();

		HashMap<String, IMatrix> displacementGradientMatrices = this.getDisplacementGradientMatrices(nbn);
		IMatrix mArsj = displacementGradientMatrices.get(BemBoundaryElement.GRADIENT_A);
		IMatrix mBrsja = displacementGradientMatrices.get(BemBoundaryElement.GRADIENT_B);

		IMatrix mdurs = new IMatrix(iDoF, iDoF);
		mdurs.setZero();

		for (int r = 0; r < iDoF; r++) {
			for (int s = 0; s < iDoF; s++) {
				for (int j = 0; j < iDoF; j++) {

					double dtj =  nbnElementNode.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(j);
					double dAkmr = mArsj.getElement(iDoF * r + s, j);
					mdurs.addElement(r, s, dAkmr * dtj);

					for (int alpha = 0; alpha < iNodesPerElem; alpha++) {

						double duja = this.getIncidence().get(alpha).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
						double dBkmralpha = mBrsja.getElement(iDoF * r + s, iDoF * alpha + j);
						mdurs.addElement(r, s, dBkmralpha * duja);	

					}
				}
			}
		}

		return mdurs;

	}

	/** Evaluate the displacement gradient at given boundary node.
	 * @param nbn A boundary node.
	 * @return A IMatrix containing the gradient values.*/
	public HashMap<String, IMatrix> getDisplacementGradientMatrices(BemNode nbn) {

		int iDoF = nbn.getNumberOfDegreesOfFreedom();
		int loc = this.whichNode(nbn);
		int iNodesPerElem = this.getShape().getNumberOfNodes();

		BemAnalysisModel analysisModel = (BemAnalysisModel) this.getAnalysisModel();
		HashMap<String, Double> matValues = this.getDegenerations().listIterator().next().getMaterial().getMaterialValues();

		IMatrix nodalnaturalCoords = this.getShape().getNaturalNodalCoords();		
		double[] naturalCoords = new double[nodalnaturalCoords.getNumRow()];		
		for (int i = 0; i < naturalCoords.length; i++) {
			naturalCoords [i] = nodalnaturalCoords.getElement(i, loc);
		}	

		double[] lb = this.getShiftLambda();		
		IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
		IMatrix derivedShapeFunction = this.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, lb);

		IMatrix mAkmi = analysisModel.getDisplacementGradientMatrixAkmi(matValues);		
		IMatrix mBkmia = analysisModel.getDisplacementGradientMatrixBkmia(matValues, derivedShapeFunction, cartesianNodalCoordsMatrix);

		IMatrix mLij = analysisModel.getRotationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);

		IMatrix mArsj = new IMatrix(mAkmi.getNumRow(), mAkmi.getNumCol()); mArsj.setZero();
		IMatrix mNsBrsj = new IMatrix(mBkmia.getNumRow(), mBkmia.getNumCol()); mNsBrsj.setZero();

		for (int r = 0; r < iDoF; r++) {
			for (int s = 0; s < iDoF; s++) {
				for (int k = 0; k < iDoF; k++) {
					for (int m = 0; m < iDoF; m++) {
						for (int i = 0; i < iDoF; i++) {
							for (int j = 0; j < iDoF; j++) {

								double dLkr = mLij.getElement(k, r);
								double dLms = mLij.getElement(m, s);
								double dLij = mLij.getElement(i, j);
								double dAkmi = mAkmi.getElement(iDoF * k + m, i);
								mArsj.addElement(iDoF * r + s, j, dLkr * dLms * dAkmi * dLij);

								for (int alpha = 0; alpha < iNodesPerElem; alpha++) {
									double dBkmia = mBkmia.getElement(iDoF * k + m, iDoF * alpha + i);
									mNsBrsj.addElement(iDoF * r + s, iDoF * alpha + j, dLkr * dLms * dBkmia * dLij);
								}

							}
						}
					}
				}
			}
		}

		HashMap<String, IMatrix> displacementGradientMatrices = new HashMap<String, IMatrix>();
		displacementGradientMatrices.put(BemBoundaryElement.GRADIENT_A, mArsj);
		displacementGradientMatrices.put(BemBoundaryElement.GRADIENT_B, mNsBrsj);

		return displacementGradientMatrices;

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

	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		return ((BemAnalysisModel) this.getAnalysisModel()).getBoundaryElementJacobianTransformation(dl, cN);
	}



}
