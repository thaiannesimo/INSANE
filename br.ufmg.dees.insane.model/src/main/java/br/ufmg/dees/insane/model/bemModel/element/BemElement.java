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
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.integration.BemSingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly1DGuiggianiCasalini;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly2D3DGaoDavies;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly2DGuiggianiGigante;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly1DHuang;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly2D3DLachatWatson;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BH20;
import br.ufmg.dees.insane.model.femModel.shape.BH8;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
import br.ufmg.dees.insane.model.femModel.shape.BL3D;
import br.ufmg.dees.insane.model.femModel.shape.BQ4;
import br.ufmg.dees.insane.model.femModel.shape.BQ8;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.femModel.shape.SubElementable;
import br.ufmg.dees.insane.model.femModel.shape.T3;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

/** A class representing a BEM elements (Domain or boundary).
 * @author Filipe Emanuel
 * @since April 2012 */
public class BemElement extends ParametricElement {

	private static final long serialVersionUID = 1L;	

	// (* The possible keys for (HashMap) matrices. *)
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

	// (* This element singular integrations techniques. *)

	private BemSingularIntegrator intWeaklySingular;
	private BemSingularIntegrator intStronglySingular;

	// (* Key to identify if its a 'domain cell' or an 'boundary element'. *)

	private boolean internal = false;

	// --------------------------------------------------------------------


	/** {@inheritDoc} */
	public void init() {

		Shape shape = this.getShape();
		int sizes = 0;

		int dominion = this.getAnalysisModel().getDominion();

		// Yet to see a nice place to put this initialization!!		
		BemSingularIntegrator w1D = new Weakly1DHuang();
		BemSingularIntegrator w2D3D = new Weakly2D3DLachatWatson();
		BemSingularIntegrator s1D = new Strongly1DGuiggianiCasalini();
		BemSingularIntegrator s2D = new Strongly2DGuiggianiGigante();
		BemSingularIntegrator s2D3D = new Strongly2D3DGaoDavies();
		if (!this.isInternal()) {
			sizes = this.getAnalysisModel().getNumberOfDOF(1);				
			if (shape instanceof L2 || shape instanceof BL3 || shape instanceof BL3D) {
				this.setIntWeaklySingular(w1D);
				this.setIntStronglySingular(s1D);
			} else if (shape instanceof BQ4 || shape instanceof BQ8 || shape instanceof T3) {
				this.setIntWeaklySingular(w2D3D);
				this.setIntStronglySingular(s2D);
			} else {
				throw new UnsupportedOperationException("Could not instantiate integration technique!");
			}
		} else {
			sizes = this.getAnalysisModel().getNumberOfDualInternalVariables();
			if (shape instanceof BQ4 || shape instanceof BQ8) {
				this.setIntWeaklySingular(w2D3D);
				this.setIntStronglySingular(s2D3D);
			} else if (shape instanceof BH8 || shape instanceof BH20) {
				this.setIntWeaklySingular(w2D3D);
				this.setIntStronglySingular(s2D3D);
			} else {
				throw new UnsupportedOperationException("Could not instantiate integration technique!");
			}
		}

		//---------------------------------------------------------------------

		// initiating the two ELEMENTNODE needed keys for BEM analysis technique.
		for (int n = 0; n < this.getIncidence().size(); n++) {
			ElementNode elmnode = this.getIncidence().get(n);
			DoublePointValues dualVar = new DoublePointValues();
			IntPointValues  equations = new IntPointValues();

			for (int k = 0; k < sizes; k++) {
				dualVar.addPointValue(0.0);
				equations.addPointValue(0);					
			}
			elmnode.getElementNodeValues().put(ElementNode.EQUATIONS, equations);
			elmnode.getElementNodeValues().put(ElementNode.DUAL_VARIABLE, dualVar);			

		}

		for (int n = 0; n < this.getIncidence().size(); n++) {

			BemNode node = (BemNode) this.getIncidence().get(n).getNode();

			this.addDegeneration(node.getDgn());

			DoublePointValues dpv = new DoublePointValues();
			double[] coords = node.getCoords();
			for (int i = 0; i < dominion; i++) {
				dpv.addPointValue(coords[i]);
			}

			node.setNodeValues(BemNode.GEOMETRIC_COORDS, dpv);

		}			

		if (this.getElementValues().containsKey(Element.LAMBDA)) {

			IMatrix cartesianNodalCoordsMatrix = this.getCartesianNodalCoordsMatrix();

			// Still specific for L3Discontinuous.

			double[] lb = this.getShiftLambda();

			double[] firstNaturalCoords = new double[1];
			firstNaturalCoords[0] = -lb[0];

			IVector firstShapeFunction = shape.getShapeFunction(firstNaturalCoords, cartesianNodalCoordsMatrix);

			IVector firstNewCoord = new IVector(dominion);

			for (int j = 0; j < cartesianNodalCoordsMatrix.getNumCol(); j++) {
				for (int i = 0; i < firstShapeFunction.getSize(); i++) {
					firstNewCoord.addElement(j, firstShapeFunction.getElement(i) * cartesianNodalCoordsMatrix.getElement(i, j));
				}
			}

			this.getIncidence().get(0).getNode().getPoint().setX(firstNewCoord.getElement(0));
			this.getIncidence().get(0).getNode().getPoint().setY(firstNewCoord.getElement(1));				

			double[] secondNaturalCoords = new double[1];
			secondNaturalCoords[0] = lb[1];

			IVector secondShapeFunction = shape.getShapeFunction(secondNaturalCoords, cartesianNodalCoordsMatrix);

			IVector secondNewCoord = new IVector(dominion);

			for (int i = 0; i < secondShapeFunction.getSize(); i++) {
				for (int j = 0; j < cartesianNodalCoordsMatrix.getNumCol(); j++) {
					secondNewCoord.addElement(j, secondShapeFunction.getElement(i) * cartesianNodalCoordsMatrix.getElement(i, j));
				}
			}

			this.getIncidence().get(1).getNode().getPoint().setX(secondNewCoord.getElement(0));
			this.getIncidence().get(1).getNode().getPoint().setY(secondNewCoord.getElement(1));				

		}

	}


	/** Get the element's shift lambda.
	 * @return The element's shift lambda. */
	public double[] getShiftLambda() {
		double[] lb = null;
		if (this.getElementValues().containsKey(Element.LAMBDA)) {
			lb = (double []) this.getElementValues(Element.LAMBDA);
		}
		return lb;
	}

	/** Returns the 'geometric' Cartesian nodal coordinates matrix of this Element.
	 * @return The 'geometric' Cartesian nodal coordinates matrix. */
	public IMatrix getGeometricCartesianNodalCoordsMatrix() {
		IMatrix cN = new IMatrix(this.getIncidence().size(), this.getAnalysisModel().getDominion());
		ListIterator<ElementNode> nds = this.getIncidence().listIterator();
		int position = 0;
		while (nds.hasNext()) {
			Node node = nds.next();
			for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
				//cN.setElement((position), i, node.getCoords()[i]);
				cN.setElement((position), i, node.getNodeValues(BemNode.GEOMETRIC_COORDS).getDoublePointValue(i));
			}
			position++;
		}
		return (cN);
	}

	/** Evaluate the minimum distance between this element and the given node. 
	 * @param node A node.
	 * @return The smallest distance between this element and the given node. */
	public double getMinDistance(Node node) {

		int iDim = this.getShape().getNumberOfNaturalCoords();

		//System.out.println("\n\n" + node.getLabel() + "-" + this.getLabel());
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
	 * @return A IVector containing the displacement gradient values.*/
	public IVector getDisplacementGradient(BemNode nbn) {

		int iDoF = nbn.getNumberOfDegreesOfFreedom();
		ElementNode nbnElementNode = this.getIncidence().get(this.whichNode(nbn));

		HashMap<String, IMatrix> displacementGradientMatrices = this.getDisplacementGradientMatrices(nbn);
		IMatrix mAij = displacementGradientMatrices.get(BemElement.GRADIENT_A);
		IMatrix mBija = displacementGradientMatrices.get(BemElement.GRADIENT_B);

		IVector dGrad = new IVector(iDoF * iDoF);

		for (int i = 0; i < iDoF * iDoF; i++) {
			for (int j = 0; j < iDoF; j++) {

				double dAij = mAij.getElement(i, j);
				double dtj = nbnElementNode.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(j);
				dGrad.addElement(i, dAij * dtj);

				for (int alpha = 0; alpha < this.getShape().getNumberOfNodes(); alpha++) {

					double dBija = mBija.getElement(i, iDoF * alpha + j);
					double duja = this.getIncidence().get(alpha).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
					dGrad.addElement(i, dBija * duja);	

				}
			}
		}

		return dGrad;

	}

	/** Evaluate the displacement gradient at given boundary node.
	 * @param nbn A boundary node.
	 * @return A IMatrix containing the gradient values.*/
	public HashMap<String, IMatrix> getDisplacementGradientMatrices(BemNode nbn) {

		int iDoF = nbn.getNumberOfDegreesOfFreedom();
		int loc = this.whichNode(nbn);
		int iNodesPerElem = this.getShape().getNumberOfNodes();

		BemAnalysisModel analysisModel = (BemAnalysisModel) this.getAnalysisModel();
		HashMap<String, Double> matValues = nbn.getDgn().getMaterial().getMaterialValues();

		IMatrix nodalnaturalCoords = this.getShape().getNaturalNodalCoords();		
		double[] naturalCoords = new double[nodalnaturalCoords.getNumRow()];		
		for (int i = 0; i < naturalCoords.length; i++) {
			naturalCoords [i] = nodalnaturalCoords.getElement(i, loc);
		}	

		double[] lb = this.getShiftLambda();		
		IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
		IMatrix derivedShapeFunction = this.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, lb);

		IMatrix mAkmi = analysisModel.getDisplacementGradientAMatrix(matValues);		
		IMatrix mBkmia = analysisModel.getDisplacementGradientBMatrix(matValues, derivedShapeFunction, cartesianNodalCoordsMatrix);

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

		} else if (this.getShape() instanceof BL3 || this.getShape() instanceof BL3D) {

			IVector vLength = new IVector(1);
			double distance = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint()) + getIncidence().get(2).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			vLength.setElement(0, distance);
			return vLength;

		} else if (this.getShape() instanceof BQ4) {

			double distance1 = 0;
			double distance2 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			distance2 = getIncidence().get(3).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(0, distance1);
			} else {
				vLength.setElement(0, distance2);
			}

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(3).getNode().getPoint());
			distance2 = getIncidence().get(1).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(1, distance1);
			} else {
				vLength.setElement(1, distance2);
			}

			return vLength;

		} else if (this.getShape() instanceof T3) {

			double distance1 = 0;
			double distance2 = 0;
			double distance3 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			distance2 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());
			distance3 = getIncidence().get(1).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				if (distance1 > distance3) {
					vLength.setElement(0, distance1);
				} else {
					vLength.setElement(0, distance3);
				}
			} else {
				if (distance2 > distance3) {
					vLength.setElement(0, distance2);
				} else {
					vLength.setElement(0, distance3);
				}
			}

			return vLength;

		} else if (this.getShape() instanceof BQ8) {			

			double distance1 = 0;
			double distance2 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(4).getNode().getPoint()) + getIncidence().get(4).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			distance2 = getIncidence().get(3).getNode().getPoint().distance(getIncidence().get(6).getNode().getPoint()) + getIncidence().get(6).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(0, distance1);
			} else {
				vLength.setElement(0, distance2);
			}

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(7).getNode().getPoint()) + getIncidence().get(7).getNode().getPoint().distance(getIncidence().get(3).getNode().getPoint());
			distance2 = getIncidence().get(1).getNode().getPoint().distance(getIncidence().get(5).getNode().getPoint()) + getIncidence().get(5).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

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

	/** Instantiate an array of elements corresponding to the boundaries of this element.
	 * @return An array list of elements. */
	public ArrayList<BemElement> instanciateElementBoundaries() {

		ArrayList<BemElement> eBoundaries = new ArrayList<BemElement>();		

		assert (this.getShape() instanceof SubElementable);
		ArrayList<ArrayList<Integer>> nodesCoords = ((SubElementable) this.getShape()).getBoundariesNodesNumbers();

		ListIterator<ArrayList<Integer>> nodesIterator = nodesCoords.listIterator();
		while (nodesIterator.hasNext()) {					

			ArrayList<Integer> nodes = nodesIterator.next();
			BemElement be = new BemElement();
			be.setShape(((SubElementable) this.getShape()).getBoundaryShape());			

			for (int i = 0; i < nodes.size(); i++) {
				be.addNode(this.getIncidence().get(nodes.get(i) - 1).getNode());
			}

			eBoundaries.add(be);

		}

		return eBoundaries;

	}

	/** Instantiate an array of sub-elements corresponding to the incidence given.
	 * @param n The reference incidence.
	 * @param coords A IMatrix with the original coordinates (Cartesian or Natural).
	 * @return An array list of sub-elements. */
	public ArrayList<BemElement> instanciateSubElements(int n, IMatrix coords) {

		ArrayList<BemElement> eSubElements = new ArrayList<BemElement>();		

		assert (this.getShape() instanceof SubElementable);
		ArrayList<ArrayList<Integer>> nodesCoords = ((SubElementable) this.getShape()).getSubElementsNodesNumbers(n + 1);

		ListIterator<ArrayList<Integer>> nodesIterator = nodesCoords.listIterator();
		while (nodesIterator.hasNext()) {					

			ArrayList<Integer> nodes = nodesIterator.next();
			BemElement be = new BemElement();
			be.setShape(((SubElementable) this.getShape()).getSubElementShape());						

			for (int i = 0; i < nodes.size(); i++) {
				be.addNode(new Node(new IPoint3d(coords.getColumn(nodes.get(i) - 1).toDoubleArray())));
			}

			eSubElements.add(be);

		}

		return eSubElements;

	}

	/** Get the element's BemSingularIntegrator responsible for the weakly singular integration.
	 * @return The element's BemRegularIntegrator. */
	public BemSingularIntegrator getIntWeaklySingular() {
		return intWeaklySingular;
	}

	/** Sets the element's BemSingularIntegrator responsible for the weakly singular integration.
	 * @param intWeaklySingular The BemRegularIntegrator to be set. */
	public void setIntWeaklySingular(BemSingularIntegrator intWeaklySingular) {
		this.intWeaklySingular = intWeaklySingular;
	}

	/** Get the element's BemSingularIntegrator responsible for the strongly singular integration.
	 * @return The element's BemSingularIntegrator. */
	public BemSingularIntegrator getIntStronglySingular() {
		return intStronglySingular;
	}

	/** Sets the element's BemSingularIntegrator responsible for the strongly singular integration.
	 * @param intStronglySingular The BemSingularIntegrator to be set. */
	public void setIntStronglySingular(BemSingularIntegrator intStronglySingular) {
		this.intStronglySingular = intStronglySingular;
	}

}
