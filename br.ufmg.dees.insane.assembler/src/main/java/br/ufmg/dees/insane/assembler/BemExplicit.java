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

package br.ufmg.dees.insane.assembler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing an explicit assembler for a getModel().
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011 */
public class BemExplicit extends BemAssembler {

	/** Represents the matrix Cuu in the smaller equation: CuuXu + CupXp = 0, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the UNKNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes. */
	private IMatrix mCuu;

	/** Represents the matrix Cup in the smaller equation: CuuXu + CupXp = 0, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the KNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes. */
	private IMatrix mCup;

	/** Represents the vector Xu in the smaller equation: CpuXu + CppXp = 0, derived from the state
	 * variable boundary integral equation. May hold the values of the UNKNOWN boundary values after the solution
	 * of this assembler for the state variable and dual variable at the boundary of the model. */
	private IVector vXu;

	/** {@inheritDoc}. */
	public IMatrix getCuu() { return mCuu; }

	/** {@inheritDoc}. */
	public IMatrix getCup() { return mCup; }
	
	/** {@inheritDoc}. */
	public IVector getXp() { return super.getvY(); }
	
	/** {@inheritDoc}. */
	public IVector getXu() { return vXu; }

	/** {@inheritDoc}. */
	public void setCuu(IMatrix mCuu) { this.mCuu = mCuu; }

	/** {@inheritDoc}. */
	public void setCup(IMatrix mCup) { this.mCup = mCup; }
	
	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {

		BemModel model = ((BemModel) this.getModel());

		// --------------------------------------------------------------------------------
		// (* Setting on model the boundary solution (unknown state and dual variable). *)
		// --------------------------------------------------------------------------------

		model.setBoundarySolutionOnNodes(vXu);
		this.vXu = vXu;

		// --------------------------------------------------------------------------------
		// (* Evaluating and setting on model the state variable at all internal nodes. *)
		// --------------------------------------------------------------------------------

		if (model.getNumberOfActiveInternalNodes() != 0) {
			evaluateInternalDisplacements();
		}

		// ---------------------------------------------------------------------------------------------
		// (* Evaluating and setting on model the internal and dual internal variable for all nodes. *)
		// ---------------------------------------------------------------------------------------------

		BemProblemDriver pd = ((BemProblemDriver) this.getModel().getProblemDriver());

		if (pd.getSecondBieChoice() != BemProblemDriver.NONE) {

			if (pd.getSecondBieChoice().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE_BIE)
					|| pd.getSecondBieChoice().equals(BemProblemDriver.INTERNAL_VARIABLE_BIE)) {

				evaluateSecondBIE();

			} else if (pd.getSecondBieChoice().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE_BOUNDARY_RECOVERY)
					|| pd.getSecondBieChoice().equals(BemProblemDriver.INTERNAL_VARIABLE_BOUNDARY_RECOVERY)) {

				evaluateSecondBIEviaLocalRecovery();

			}

			model.evaluateThirdBIEUsingElasticRelationship();

		}

	}


	/** Evaluate the displacements at internal nodes. */
	public void evaluateInternalDisplacements() {

		startFirstTimer();

		BemModel model = ((BemModel) getModel());

		ListIterator<Node> nodeslist = getModel().getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isInternal() && ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());

				model.setSolutionOnNode(ccp, evaluateInternalDisplacements(ccp), Node.STATE_VARIABLE);

				endSecondTimer();

			}
		}

		endFirstTimer("Internal displacements evaluated in ");

	}

	/** @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	private IVector evaluateInternalDisplacements(BemNode ccp) {

		int iDoF = ccp.getNumberOfDegreesOfFreedom();			

		IVector vInternalDisplacements = new IVector(iDoF);

		BemNode nearestBoundaryNode = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
		ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nearestBoundaryNode);

		//----------------------------------------------------------------------------------
		// CLASSIC AND SELF-REG FORMULATION TERMS
		//----------------------------------------------------------------------------------		

		ListIterator<Element> elementslist = getModel().getElementsList().listIterator();
		while (elementslist.hasNext()) {
			BemElement element = (BemElement) elementslist.next();

			if (element.isActive()) {

				if (!element.isInternal()) {

					// (* Elements *)

					int elementNodes = element.getIncidence().size();

					HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
					element.getFirstBIEBoundaryCoefficients(ccp, coefficients);

					getDiagonalTerms().contributionForInternalDisplacements((BemModel) getModel(), vInternalDisplacements, ccp, element, nearestBoundaryNode, coefficients, nbnElements);

					IMatrix mUij = coefficients.get(BemElement.FIRST_BIE_FIRST_KERNEL);
					IMatrix mTij = coefficients.get(BemElement.FIRST_BIE_SECOND_KERNEL);

					// (* Evaluation of: - Uk(Q) Tik(p,Q) + Tk(Q) Uik(p,Q)
					for (int i = 0; i < iDoF; i++) {
						for (int j = 0; j < elementNodes; j++) {
							ElementNode cen = element.getIncidence().get(j);
							int cenDoF = cen.getNumberOfDegreesOfFreedom();
							for (int k = 0; k < cenDoF; k++) {
								double du =  cen.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
								double dTik = mTij.getElement(i, (cenDoF * j) + k);
								double dt =  cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(k);
								double dUik = mUij.getElement(i, (cenDoF * j) + k);
								vInternalDisplacements.addElement(i, -du * dTik + dt * dUik);
							}
						}
					}
				}				

				//---------------------------------------------------
				// CLASSIC FORMULATION DOMAIN INTEGRATION TERMS
				//---------------------------------------------------

				if (element.isInternal()) {

					element.setCurrentBIE(BemElement.FIRST_BIE_CONTRIBUTION);
					vInternalDisplacements.add(getInternalElementContribution(ccp, element));

				}

			}
		}

		getDiagonalTerms().contributionForInternalDisplacementsFreeTerm(vInternalDisplacements, nearestBoundaryNode);		

		return vInternalDisplacements;

	}

	/** Evaluate the second variable at all nodes through the use of the respective integral equation. */
	public void evaluateSecondBIE() {

		startFirstTimer();

		BemModel model = ((BemModel) getModel());
		String variable = ((BemProblemDriver) this.getModel().getProblemDriver()).getSecondBIEVariableLabel();

		ListIterator<Node> nodeslist = getModel().getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());

				model.setSolutionOnNodeDegenerationPreviousVariables(ccp, evaluateSecondBIE(ccp), variable);

				endSecondTimer();

			}
		}

		endFirstTimer("SecondBIE evaluated in ");

	}

	/** Evaluate the requested variable at given node.
	 * @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	private IVector evaluateSecondBIE(BemNode ccp) {

		BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();		

		// (* nSBVar - number of second BIE variables. *)		
		int nSBVar = am.getNumberOfDualInternalVariables();		
		int nDoF = am.getDOFLabels().getSize();

		IVector nodalValue = new IVector(nSBVar);

		BemNode nearestBoundaryNode = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
		ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nearestBoundaryNode);

		HashMap<String, IVector> boundaryNormal = new HashMap<String, IVector>();
		IVector vNormal = new IVector(nDoF);
		HashMap<String, IVector> nodalDisplacementGradient = new HashMap<String, IVector>();
		IVector dGrad = new IVector(nDoF * nDoF);

		for (int i = 0; i < nbnElements.size(); i++) {
			String eLabel = nbnElements.get(i).getLabel();

			boundaryNormal.put(eLabel, nbnElements.get(i).getNodeNormal(nearestBoundaryNode));				
			vNormal.add(boundaryNormal.get(eLabel));

			nodalDisplacementGradient.put(eLabel, nbnElements.get(i).getDisplacementGradient(nearestBoundaryNode));
			dGrad.add(nodalDisplacementGradient.get(eLabel));
		}

		vNormal.scale(1.0 / vNormal.norm());
		boundaryNormal.put("AVERAGE", vNormal);
		dGrad.scale(1.0 / nbnElements.size());
		nodalDisplacementGradient.put("AVERAGE", dGrad);

		IMatrix mT = am.getDisplacementGradientTStressMatrix(ccp.getDgn().getMaterial().getMaterialValues());

		// --------------------------------------------------
		// RECOVERY SELF-REGULAR FREE TERM
		// --------------------------------------------------

		IVector recovered  = new IVector(nSBVar);
		IMatrix mRecoveryT = ((BemProblemDriver) getModel().getProblemDriver()).getDisplacementGradientSecondBIETMatrix(ccp, am);
		recovered.add(mRecoveryT.mul(dGrad));

		//---------------------------------------------------
		// NON-LINEAR FORMULATION FREE TERM
		//---------------------------------------------------

		IVector freeterm = new IVector(nSBVar);

		ArrayList<BemElement> cppInternalElements = ((BemModel) getModel()).getNodeInternalElements(ccp);
		for (int j = 0; j < cppInternalElements.size(); j++) {			
			BemElement e = cppInternalElements.get(j);

			if (e.isActive()) {

				if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

					double aux = 0.0;
					if (ccp.isInternal()) { aux = 1.0; } else { aux = 0.5; }

					ElementNode elmNode = e.getIncidence().get(e.whichNode(ccp));
					ArrayList<Double> dpv = e.getElementNodeInternalElementField(elmNode);

					if (dpv != null) {
						FundamentalSolution fs = ((BemProblemDriver) getModel().getProblemDriver()).getFundamentalSolution();
						IMatrix mFreeTerm = fs.getSecondBIEFreeTerm(e.getInternalElementContributionFreeTermForSecondBIEKey(), ccp.getDgn().getMaterial().getMaterialValues());
						for (int k = 0; k < dpv.size(); k++) {							
							for (int i = 0; i < mFreeTerm.getNumRow(); i++) {
								double ds = dpv.get(k);
								double dFijkl = aux * mFreeTerm.getElement(i, k);
								freeterm.addElement(i, ds * dFijkl / cppInternalElements.size());
							}
						}
					}
				}

			}
		}

		//-----------------------------------------------------------------------------------

		IVector classic = new IVector(nSBVar);
		IVector selfreg = new IVector(nSBVar);

		ListIterator<Element> elementslist = getModel().getElementsList().listIterator();
		while (elementslist.hasNext()) {

			BemElement element = (BemElement) elementslist.next();

			if (element.isActive()) {

				if (!element.isInternal()) {

					// (* Elements *)

					HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
					element.getSecondBIEBoundaryCoefficients(ccp, coefficients);
					IMatrix mSij = coefficients.get(BemElement.SECOND_BIE_SECOND_KERNEL);
					IMatrix mDij = coefficients.get(BemElement.SECOND_BIE_FIRST_KERNEL);
					IMatrix mS = coefficients.get(BemElement.SR_SECOND_BIE_SECOND_KERNEL);
					IMatrix mSX = coefficients.get(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL);
					IMatrix mDN = coefficients.get(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL);

					//-----------------------------------------------------
					// CLASSIC FORMULATION BOUNDARY INTEGRATION TERMS
					//-----------------------------------------------------

					// EVALUATION OF - Uk(Q) Sik(p,Q) + Tk(Q) Dik(p,Q)
					for (int j = 0; j < element.getIncidence().size(); j++) {

						ElementNode cen = element.getIncidence().get(j);
						int cenDoF = cen.getNumberOfDegreesOfFreedom();				

						for (int k = 0; k < cenDoF; k++) {
							for (int i = 0; i < nSBVar; i++) {
								double du = cen.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
								double dSik = mSij.getElement(i, (cenDoF * j) + k);
								double dt = cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(k);
								if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(k)) {
									//dt = 0; System.out.print(cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(k));
								}
								double dDik = mDij.getElement(i, (cenDoF * j) + k);
								classic.addElement(i, -du * dSik + dt * dDik);
							}
						}						

					}

					//---------------------------------------------------------
					// SELF-REGULAR FORMULATION BOUNDARY INTEGRATION TERMS
					//---------------------------------------------------------

					dGrad = checkWhichDisplacementGradient(element, nbnElements, nodalDisplacementGradient);	

					// EVALUATION OF - tkL(P,xi) DikSR(p,xi)
					selfreg.sub((mDN.mul2(mT)).mul(dGrad));

					// EVALUATION OF + Uk,m(P) Xm(xi) SikSR(p,xi)
					selfreg.add(mSX.mul(dGrad));

					// EVALUATION OF - Uk,m(P) Xm(P) SikSR(p,xi)
					IMatrix mXp = am.getDisplacementGradientXMatrix(nearestBoundaryNode.getPoint().getCoords());
					selfreg.sub((mS.mul2(mXp)).mul(dGrad));

					// EVALUATION OF + Uk(P) SikSR(p, xi)
					for (int i = 0; i < nSBVar; i++) {
						for (int k = 0; k < nDoF; k++) {
							double duPk = nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
							selfreg.addElement(i, duPk * mS.getElement(i, k));
						}
					}

				}

				//---------------------------------------------------
				// CLASSIC FORMULATION DOMAIN INTEGRATION TERMS
				//---------------------------------------------------

				if (element.isInternal()) {

					element.setCurrentBIE(BemElement.SECOND_BIE_CONTRIBUTION);					
					classic.add(getInternalElementContribution(ccp, element));

				}
			}
		}

		nodalValue.add(classic);		
		nodalValue.add(selfreg);
		nodalValue.add(freeterm);
		nodalValue.add(recovered);

		return nodalValue;

	}

	/** Evaluate the requested variable at all nodes.
	 * @param element A BemElement that is being integrated.
	 * @param nbnElements An ArrayList with all the elements which share the current collocation point.
	 * @param nodalDisplacementGradient A HashMap with the displacement gradient evaluated for each element which share the current collocation point and also the average.
	 * @return A vector with the correct displacement gradient to be considered.*/
	private IVector checkWhichDisplacementGradient(BemElement element, ArrayList<BemElement> nbnElements, HashMap<String, IVector> nodalDisplacementGradient) {		
		IVector dGrad = null;
		boolean currentElement = false;
		for (int j = 0; j < nbnElements.size(); j++) {
			if (nbnElements.get(j).getLabel().equals(element.getLabel())) {
				dGrad = nodalDisplacementGradient.get(element.getLabel());
				currentElement = true;							
			} else { if (!currentElement) {
				dGrad = nodalDisplacementGradient.get("AVERAGE");
			}
			}
		}		
		return dGrad;		
	}

	/** /** Evaluate the second variable at all nodes through the use of:
	 * Local recovery for boundary nodes.
	 * The second BIE for domain nodes. */
	public void evaluateSecondBIEviaLocalRecovery() {

		startFirstTimer();

		BemModel model = ((BemModel) getModel());
		String variable = ((BemProblemDriver) this.getModel().getProblemDriver()).getSecondBIEVariableLabel();

		ListIterator<Node> nodeslist = getModel().getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());

				if (!ccp.isInternal()) {
					model.setSolutionOnNodeDegenerationPreviousVariables(ccp, evaluateSecondBIEviaLocalRecovery(ccp), variable);
				}

				if (ccp.isInternal()) {
					model.setSolutionOnNodeDegenerationPreviousVariables(ccp, evaluateSecondBIE(ccp), variable);
				}

				endSecondTimer();

			}
		}

		endFirstTimer("SecondBIE evaluated in ");

	}

	/** Evaluate the requested variable at given node.
	 * @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	private IVector evaluateSecondBIEviaLocalRecovery(BemNode ccp) {

		BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();		

		// (* nSBVar - number of second BIE variables. *)		
		int nSBVar = am.getNumberOfDualInternalVariables();		
		int nDoF = am.getDOFLabels().getSize();

		IVector nodalValue = new IVector(nSBVar);

		BemNode nearestBoundaryNode = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
		ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nearestBoundaryNode);

		HashMap<String, IVector> boundaryNormal = new HashMap<String, IVector>();
		IVector vNormal = new IVector(nDoF);
		HashMap<String, IVector> nodalDisplacementGradient = new HashMap<String, IVector>();
		IVector dGrad = new IVector(nDoF * nDoF);

		for (int i = 0; i < nbnElements.size(); i++) {
			String eLabel = nbnElements.get(i).getLabel();

			boundaryNormal.put(eLabel, nbnElements.get(i).getNodeNormal(nearestBoundaryNode));				
			vNormal.add(boundaryNormal.get(eLabel));

			nodalDisplacementGradient.put(eLabel, nbnElements.get(i).getDisplacementGradient(nearestBoundaryNode));
			dGrad.add(nodalDisplacementGradient.get(eLabel));
		}

		vNormal.scale(1.0 / vNormal.norm());
		boundaryNormal.put("AVERAGE", vNormal);
		dGrad.scale(1.0 / nbnElements.size());
		nodalDisplacementGradient.put("AVERAGE", dGrad);

		// -------------------------------------------------------------
		// RECOVERY SELF-REGULAR FREE TERM - BOUNDARY FIELDS CONTRIBUTION
		// -------------------------------------------------------------

		IVector recovered  = new IVector(nSBVar);
		IMatrix mRecoveryT = ((BemProblemDriver) getModel().getProblemDriver()).getDisplacementGradientSecondBIETMatrix(ccp, am);
		recovered.add(mRecoveryT.mul(dGrad));

		// ATTENTION! RECOVERY STILL NOT WORKING WITH INITIAL FIELDS.
		// NEED TO FIX:
		// " RECOVERY SELF-REGULAR FREE TERM - SECOND VARIABLE CONTRIBUTION " 
		// BELOW.

		// -------------------------------------------------------------
		// RECOVERY SELF-REGULAR FREE TERM - SECOND VARIABLE CONTRIBUTION
		// -------------------------------------------------------------

		//		if (ccp.getNodeValues().containsKey(BemElement.INITIAL_FIELD)) {
		//			ArrayList<Double> dpv = ccp.getNodeValues(BemElement.INITIAL_FIELD).getDoublePointValue();
		//			IMatrix mCmn = ((BemProblemDriver) getModel().getProblemDriver()).getRecoveryDueInitialFieldTerms(ccp, vNormal, am);
		//			for (int k = 0; k < dpv.size(); k++) {								
		//				for (int i = 0; i < nSBVar; i++) {
		//					double ds = dpv.get(k);
		//					double dCmn = mCmn.getElement(i, k);
		//					recovered.addElement(i, ds * dCmn);
		//				}
		//			}
		//		}

		nodalValue.add(recovered);

		return nodalValue;

	}




	/** Assemble the system matrices. As:
	 * 
	 * |  Cuu  |  Cup  | |Xu|   |--|
	 * |-------|-------| |--| = |--| 
	 * |  ---  |  ---  | |Xp|   |--|
	 * 
	 * */	
	public void assembleMatrices() {

		startFirstTimer();

		ListIterator<Node> nodeslist = getModel().getNodesList().listIterator();
		while (nodeslist.hasNext()) {
			BemNode ccp = (BemNode) nodeslist.next();

			if (!ccp.isInternal() && ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());				
				ArrayList<BemElement> ccpElements = ((BemModel) getModel()).getNodeBoundaryElements(ccp);
				getDiagonalTerms().contributionForBoundaryDiagonalClassicalFreeTerm(mCuu, mCup, ccp, ccpElements);

				ListIterator<Element> elementslist = getModel().getElementsList().listIterator();
				while (elementslist.hasNext()) {					
					BemElement element = (BemElement) elementslist.next();

					if (element.isActive()) {

						assembleMatrices(ccp, element, ccpElements);

					}					
				}				
				endSecondTimer();				
			}			
		}
		endFirstTimer("Assembled in ");
	}

	/** Assemble the system matrices. As:
	 * 
	 * |  Cuu  |  Cup  | |Xu|   |--|
	 * |-------|-------| |--| = |--| 
	 * |  ---  |  ---  | |Xp|   |--|
	 * 
	 * @param ccp Current collocation point.
	 * @param element Current integration element.
	 * @param ccpElements A list with all the boundary elements which share ccp.
	 * */	
	private void assembleMatrices(BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements) {

		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

		if (!element.isInternal()) {

			// (* Elements *)
			// (* Evaluating the boundary coefficients of the first integral equation. *)

			HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
			element.getFirstBIEBoundaryCoefficients(ccp, coefficients);

			getDiagonalTerms().contributionForBoundaryDiagonalTerms((BemModel) getModel(), mCuu, mCup, ccp, element, coefficients, ccpElements);

			IMatrix mUij = coefficients.get(BemElement.FIRST_BIE_FIRST_KERNEL);
			IMatrix mTij = coefficients.get(BemElement.FIRST_BIE_SECOND_KERNEL);

			for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {

				// (* 'cen' = current element node. *)
				ElementNode cen = element.getIncidence().get(alpha);
				ArrayList<Integer> cenEquations = cen.getNodeValues(Node.EQUATIONS).getIntPointValue();
				ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

				for (int k = 0; k < ccpEquations.size(); k++) {
					for (int r = 0; r < cenExpEquations.size(); r++) {

						// ----------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
						// ----------------------------------------------------------------------------------------------

						// >> (* DISPLACEMENT PRESCRIBED. *)
						if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
							mCup.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mTij.getElement(k, cenExpEquations.size() * alpha + r));
						}

						// >> (* DISPLACEMENT NOT PRESCRIBED. *)
						if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {							
							mCuu.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, mTij.getElement(k, cenExpEquations.size() * alpha + r));
						}

						// --------------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
						// --------------------------------------------------------------------------------------------------

						// >> (* TRACTION PRESCRIBED. *)
						if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
								mCup.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, -mUij.getElement(k, cenExpEquations.size() * alpha + r));
							}
						}

						// >> (* TRACTION NOT PRESCRIBED. *)
						if (!cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							mCuu.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, -mUij.getElement(k, cenExpEquations.size() * alpha + r));
						}
					}
				}
			}

		} else {

			// (* Cells *)
			// (* Evaluating the domain coefficients of the first integral equation. *)

			element.setCurrentBIE(BemElement.FIRST_BIE_CONTRIBUTION);
			IMatrix mEijk = element.getInternalElementContribution(ccp);

			for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {

				// (* 'cen' = current element node. *)
				ElementNode cen = element.getIncidence().get(alpha);
				ArrayList<Integer> ccnExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

				for (int k = 0; k < ccpEquations.size(); k++) {
					for (int r = 0; r < ccnExpEquations.size(); r++) {
						mCup.addElement(ccpEquations.get(k) - 1, ccnExpEquations.get(r) - 1, -mEijk.getElement(k, ccnExpEquations.size() * alpha + r));
					}
				}
			}				
		}

	}	

	/** Gets the contribution of this (internal) element for the given set:.
	 * @param cp The collocation node.
	 * @param e The internal element to be integrated.
	 * @return The contribution of this (internal) element. */
	private IVector getInternalElementContribution(BemNode cp, BemElement e) {

		IMatrix m = e.getInternalElementContribution(cp);
		IVector v = new IVector(m.getNumRow());

		for (int j = 0; j < e.getIncidence().size(); j++) {
			ArrayList<Double> dpv = e.getElementNodeInternalElementField(e.getIncidence().get(j));
			if (dpv != null) {
				for (int k = 0; k < dpv.size(); k++) {					
					for (int i = 0; i < m.getNumRow(); i++) {
						double ds = dpv.get(k);
						double dFS = m.getElement(i, (dpv.size() * j) + k);
						v.addElement(i, ds * dFS);
					}
				}
			}
		}

		return v;

	}

	/** {@inheritDoc} */
	public void numberEquations() {

		int nunEqBoundaryDoF = 0;
		int nunExpEqElementNodes = 0;

		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive() && !node.isInternal()) {
				
				for (int i = 0; i < node.getNodeValues(Node.EQUATIONS).getSize(); i++) {
					nunEqBoundaryDoF++;
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
				}				
			}
		}		

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {

			BemElement element = (BemElement) elements.next();

			if (element.isActive()) {
				
				for (int i = 0; i < element.getIncidence().size(); i++) {
					
					ElementNode elmnode = element.getIncidence().get(i);
					
					for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
						nunExpEqElementNodes++;
						elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodes);			
					}					
				}				
			}
		}		

		IMatrix mCuu = new IMatrix(nunEqBoundaryDoF, nunEqBoundaryDoF);
		this.mCuu = mCuu;
		
		IMatrix mCup = new IMatrix(nunEqBoundaryDoF, nunExpEqElementNodes);
		this.mCup = mCup;
		
		IVector vXu = new IVector(nunEqBoundaryDoF);
		this.vXu = vXu;

		this.setSizeOfXu(nunEqBoundaryDoF);

		this.setiSizeExpEqElementNodesDoF(nunExpEqElementNodes);

	}
}
