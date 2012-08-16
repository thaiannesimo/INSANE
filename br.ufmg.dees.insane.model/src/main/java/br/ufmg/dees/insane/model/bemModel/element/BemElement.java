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

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.H20type2;
import br.ufmg.dees.insane.model.femModel.shape.H8;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Q8type2;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing a BEM elements (Domain or boundary).
 * @author Filipe Emanuel
 * @since April 2012 */
public class BemElement extends ParametricElement {

	private static final long serialVersionUID = 1L;	
	private boolean internal = false;
	
	// (* The possible keys for the matrix HashMaps. *)
	// (* SR implies terms used for the SELF REGULAR formulation. *)
	
	public static final String FIRST_BIE_FIRST_KERNEL = "FIRST_BIE_FIRST_KERNEL";
	public static final String FIRST_BIE_SECOND_KERNEL = "FIRST_BIE_SECOND_KERNEL";
	public static final String FIRST_BIE_THIRD_KERNEL = "FIRST_BIE_THIRD_KERNEL";
	
	public static final String SECOND_BIE_FIRST_KERNEL = "SECOND_BIE_FIRST_KERNEL";
	public static final String SECOND_BIE_SECOND_KERNEL = "SECOND_BIE_SECOND_KERNEL";
	public static final String SECOND_BIE_THIRD_KERNEL = "SECOND_BIE_THIRD_KERNEL";
	
	public static final String SR_FIRST_BIE_SECOND_KERNEL = "SR_FIRST_BIE_SECOND_KERNEL";
	public static final String SR_SECOND_BIE_SECOND_KERNEL = "SR_SECOND_BIE_SECOND_KERNEL";
	public static final String SR_NORMAL_SECOND_BIE_FIRST_KERNEL = "SR_NORMAL_SECOND_BIE_FIRST_KERNEL";
	public static final String SR_COORDINATE_SECOND_BIE_SECOND_KERNEL = "SR_COORDINATE_SECOND_BIE_SECOND_KERNEL";	
	
	// (* Displacement gradient matrices. *)
	
	public static final String GRADIENT_A = "GRADIENT_A";
	public static final String GRADIENT_B = "GRADIENT_B";	

	/** Get the element's shift lambda.
	 * @return The element's shift lambda. */
	public double[] getShiftLambda() {
		double[] lb = new double[0];
		if (this.getElementValues().containsKey(Element.LAMBDA)) {
			lb = (double []) this.getElementValues(Element.LAMBDA);
		}
		return lb;
	}

	/** Check if the sent node is one of this element ElementNodes.
	 * @param n A node.
	 * @return If this element has it as a ElementNode or no. */
	public boolean containNode(Node n) {
		for (int i = 0; i < this.getIncidence().size(); i++) {			
			if (n.equals(this.getIncidence().get(i).getNode())) {
				return true;
			}
		}
		return false;
	}

	/** Check in which natural location the sent node is on this element ElementNodes.
	 * @param n A node.
	 * @return In which the sent node is. */
	public int whichNode(BemNode n) {		
		int iNodeLocId = 0;		
		for (int i = 0; i < this.getIncidence().size(); i++) {			
			if (n.getPoint().equals(this.getNode(i).getPoint())) {
				iNodeLocId = i;
			}			
		}
		return iNodeLocId;
	}

	/** Evaluate the minimum distance between this element and the given node. 
	 * @param node A node.
	 * @return The smallest distance between this element and the given node. */
	public double getMinDistance(Node node) {

		// Yet to search for a reasonable way to get the intrinsic dimension iDim directly from the Shape class.
		int iDim = 0;		
		if (this.getShape() instanceof L2 || this.getShape() instanceof L3type2) {			
			iDim = 1;			
		} else if (this.getShape() instanceof Q4 || this.getShape() instanceof Q8type2) {			
			iDim = 2;		
		} else if (this.getShape() instanceof H8 || this.getShape() instanceof H20type2) {			
			iDim = 3;		
		} else {			
			System.out.print("\n Unindentified shape function!");
		}

		double[] naturalGaussCoords = new double[iDim];		
		IPoint3d cartesianGaussPoint = new IPoint3d(this.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());

		double dR1 = node.getPoint().distance(cartesianGaussPoint);
		IVector dL = getElementLength();

		int ratio = 0;

		for (int i = 0; i < dL.getSize(); i++) {
			double aux = (dR1 - dL.getElement(i) / 2) / dL.getElement(i);
			if (aux > 4.0) {
				ratio++;
			}
		}

		if (ratio == dL.getSize()) {
			//System.out.print("\n" + node.getLabel() + "-" + this.getLabel() + "It.NOT.needed");
			return (dR1 - dL.getElement(0) / 2);			
		} else {
			//System.out.print("\n" + node.getLabel() + "-" + this.getLabel() + "It.needed");
			return 0.0;
		}	

	}
	
	/** Get the Cartesian Coordinates of the point defined by the given natural coords.
	 * @param point the given natural coords.
	 * @return A IVector containing the respective Cartesian coordinates. */ 
	public IVector getCartesianPointCoords(double[] point) {		
		double[] lb = this.getShiftLambda();		
		IMatrix matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix(), lb));
		IVector pointCoords = new IVector(matrixN.getNumRow());
		pointCoords.mul(matrixN, this.getCartesianNodalCoordsVector());
		return pointCoords;
	}

	/** Get the value of the outward normal of the boundary of the corresponding BemNode considering this element.
	 * @param n A BemNode
	 * @return A IVector containing the values of the outward normal. */ 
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
		IMatrix mArsj = displacementGradientMatrices.get(BemElement.GRADIENT_A);
		IMatrix mBrsja = displacementGradientMatrices.get(BemElement.GRADIENT_B);

		IMatrix mdurs = new IMatrix(iDoF, iDoF);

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

		IMatrix mArsj = new IMatrix(mAkmi.getNumRow(), mAkmi.getNumCol());
		IMatrix mNsBrsj = new IMatrix(mBkmia.getNumRow(), mBkmia.getNumCol());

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
		displacementGradientMatrices.put(BemElement.GRADIENT_A, mArsj);
		displacementGradientMatrices.put(BemElement.GRADIENT_B, mNsBrsj);

		return displacementGradientMatrices;

	}

	/** Get the value of the tractions of the boundary of the corresponding BemNode considering this element.
	 * @param n A BemNode
	 * @return A IVector containing the values of the tractions. */
	public IVector getNodeTraction(BemNode n) {		
		int iDoF = n.getNumberOfDegreesOfFreedom();
		int loc = whichNode(n);		
		IVector vTractions = new IVector(iDoF);				
		for (int i = 0; i < iDoF; i++) {					
			vTractions.setElement(i, this.getIncidence().get(loc).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(i));					
		}			

		return vTractions;

	}

	/** Evaluate the length of this element.
	 * @return The length of this element. */
	public IVector getElementLength() {		

		if (this.getShape() instanceof L2) {

			IVector vLength = new IVector(1);
			double distance = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			vLength.setElement(0, distance);
			return vLength;

		} else if (this.getShape() instanceof L3type2) {

			IVector vLength = new IVector(1);
			double distance = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint()) + getIncidence().get(2).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			vLength.setElement(0, distance);
			return vLength;

		} else if (this.getShape() instanceof Q4) {

			double distance1 = 0;
			double distance2 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			distance1 = getIncidence().get(3).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(0, distance1);
			} else {
				vLength.setElement(0, distance2);
			}

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(3).getNode().getPoint());
			distance1 = getIncidence().get(1).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(1, distance1);
			} else {
				vLength.setElement(1, distance2);
			}

			return vLength;

		} else if (this.getShape() instanceof Q8type2) {			

			double distance1 = 0;
			double distance2 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(4).getNode().getPoint()) + getIncidence().get(4).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			distance1 = getIncidence().get(3).getNode().getPoint().distance(getIncidence().get(6).getNode().getPoint()) + getIncidence().get(6).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(0, distance1);
			} else {
				vLength.setElement(0, distance2);
			}

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(7).getNode().getPoint()) + getIncidence().get(7).getNode().getPoint().distance(getIncidence().get(3).getNode().getPoint());
			distance1 = getIncidence().get(1).getNode().getPoint().distance(getIncidence().get(5).getNode().getPoint()) + getIncidence().get(5).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(1, distance1);
			} else {
				vLength.setElement(1, distance2);
			}

			return vLength;

		} else {

			return null;
		}

	}

	/** {@inheritDoc} */
	public IMatrix getNodalPointInternalVariables() {

		int iNoDIV = this.getAnalysisModel().getNumberOfDualInternalVariables();
		int iNoInc = this.getIncidence().size();		

		IMatrix nodalInternalVar = new IMatrix(iNoDIV, iNoInc);

		for (int i = 0; i < iNoInc; i++) {

			ElementNode elementNode = this.getIncidence().get(i);
			BemNode node = (BemNode) elementNode.getNode();

			IVector nodalInternalVariables = new IVector(iNoDIV);
			if (node.getDgn().getRepresentation().getPreviousVariables().containsKey(Degeneration.IVAR)) {
				nodalInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.IVAR);
			}

			for (int j = 0; j < iNoDIV; j++) {
				double value = nodalInternalVariables.getElement(j);
				nodalInternalVar.setElement(j, i, value);				
			}
		}

		return nodalInternalVar;

	}

	/** {@inheritDoc} */
	public IMatrix getNodalPointDualInternalVariables() throws Exception {

		int iNoDIV = this.getAnalysisModel().getNumberOfDualInternalVariables();
		int iNoInc = this.getIncidence().size();		

		IMatrix nodalDualInternalVar = new IMatrix(iNoDIV, iNoInc);

		for (int i = 0; i < iNoInc; i++) {

			ElementNode elementNode = this.getIncidence().get(i);
			BemNode node = (BemNode) elementNode.getNode();

			IVector nodalDualInternalVariables = new IVector(iNoDIV);
			if (node.getDgn().getRepresentation().getPreviousVariables().containsKey(Degeneration.DIVAR)) {
				nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.DIVAR);
			}

			for (int j = 0; j < iNoDIV; j++) {
				double value = nodalDualInternalVariables.getElement(j);
				nodalDualInternalVar.setElement(j, i, value);				
			}
		}

		return nodalDualInternalVar;
	}

	/** Return the subcells used in the singular integration of this element/cell considering the respective collocation point. 
	 * @param cp The current collocation point.
	 * @return An array of subcells. */
	public ArrayList<BemAuxiliarySubElement> getSubCells(BemNode cp) {

		if (this.getShape() instanceof Q4) {			
			return BemAuxiliaryForShapeQ4.getSubCells(cp, this);			
		} else if (this.getShape() instanceof Q8type2) {			
			return BemAuxiliaryForShapeQ8Type2.getSubCells(cp, this);			
		} else if (this.getShape() instanceof H8) {			
			return BemAuxiliaryForShapeH8.getSubCells(cp, this);			
		} else if (this.getShape() instanceof H20type2) {			
			return BemAuxiliaryForShapeH20Type2.getSubCells(cp, this);			
		} else {			
			return null;
		}		
	}

	/** Get the S interpolation at a given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return The S interpolation values. */
	public IVector getSInterpolation(double[] rIntrCoords) {

		if (this.getShape() instanceof Q4) {			
			return BemAuxiliaryForShapeQ4.getSInterpolation(rIntrCoords);			
		} else if (this.getShape() instanceof Q8type2) {			
			return BemAuxiliaryForShapeQ8Type2.getSInterpolation(rIntrCoords);			
		} else if (this.getShape() instanceof H8) {			
			return BemAuxiliaryForShapeH8.getSInterpolation(rIntrCoords);			
		} else if (this.getShape() instanceof H20type2) {			
			return BemAuxiliaryForShapeH20Type2.getSInterpolation(rIntrCoords);			
		} else {			
			return null;
		}
	}

	/** Return the outer boundaries used in the singular integration of this element/cell considering the respective collocation point. 
	 * @param cp The current collocation point.
	 * @return An array of outer boundaries. */
	public ArrayList<BemAuxiliaryOuterBoundary> getOuterBoundaries(BemNode cp) {

		if (this.getShape() instanceof Q4) {			
			return BemAuxiliaryForShapeQ4.getOuterBoundaries(cp, this);			
		} else if (this.getShape() instanceof Q8type2) {			
			return BemAuxiliaryForShapeQ8Type2.getOuterBoundaries(cp, this);			
		} else if (this.getShape() instanceof H8) {			
			return BemAuxiliaryForShapeH8.getOuterBoundaries(cp, this);			
		} else if (this.getShape() instanceof H20type2) {			
			return BemAuxiliaryForShapeH20Type2.getOuterBoundaries(cp, this);			
		} else {			
			return null;
		}
	}

	/** Get the first BIE boundary coefficients of this element.
	 * @param cp The current collocation node.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getFirstBIEBoundaryCoefficients(BemNode cp, HashMap<String, IMatrix> coefficients) {
		((BemProblemDriver) this.getProblemDriver()).getFirstBIEBoundaryCoefficients(this, cp, coefficients);
	}
	
	/** Get the first BIE domain coefficients of this element.
	 * @param cp The current collocation node.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getFirstBIEDomainCoefficients(BemNode cp, HashMap<String, IMatrix> coefficients) {
		((BemProblemDriver) this.getProblemDriver()).getFirstBIEDomainCoefficients(this, cp, coefficients);
	}

	/** Get the second BIE boundary coefficients of this element.
	 * @param cp The current collocation node.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getSecondBIEBoundaryCoefficients(BemNode cp, HashMap<String, IMatrix> coefficients) {
		((BemProblemDriver) this.getProblemDriver()).getSecondBIEBoundaryCoefficients(this, cp, coefficients);
	}
	
	/** Get the second BIE domain coefficients of this element.
	 * @param cp The current collocation node.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getSecondBIEDomainCoefficients(BemNode cp, HashMap<String, IMatrix> coefficients) {
		((BemProblemDriver) this.getProblemDriver()).getSecondBIEDomainCoefficients(this, cp, coefficients);
	}
	
	/** Returns the jacobian transformation according to analysis model type.
	 * @param dl The matrix containing local derivatives of shape functions.
	 * @param cN The matrix containing the nodal coordinates in Cartesian system.
	 * @return The jacobian transformation according to analysis model type. */	
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {		
		if (!internal) { return ((BemAnalysisModel) this.getAnalysisModel()).getBoundaryElementJacobianTransformation(dl, cN);
		} else { return ((BemAnalysisModel) this.getAnalysisModel()).getDomainCellJacobianTransformation(dl, cN); }		
	}

	/** Get if this element is internal or not.
	 *  @return This element internal status (true/false). */	
	public boolean isInternal() {
		return internal;
	}

	/** Set this element internal status (true/false).
	 *  @param internal The boolean value to be set. */	
	public void setInternal(boolean internal) {
		this.internal = internal;
	}

	/** {@inheritDoc} */
	public void addDegeneration(Degeneration dg) {
		this.getDegenerations().add(dg);		
	}

	/** {@inheritDoc} */
	public void initDegenerations() {
		// TODO Auto-generated method stub		
	}

	/** {@inheritDoc} */
	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public double getElmCoefficient() {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel a) {
		// TODO Auto-generated method stub
		return false;
	}

}
