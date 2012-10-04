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
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

/** A class representing an explicit assembler for a getModel().
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011 */
public class BemExplicit extends BemAssembler {

	/** Represents the matrix Cuu in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the UNKNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes. */
	private IMatrix mCuu;

	/** Represents the matrix Cup in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the KNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes. */
	private IMatrix mCup;

	/** Represents the vector Xu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. May hold the values of the UNKNOWN boundary values after the solution
	 * of this assembler for the state variable and dual variable at the boundary of the model. */
	private IVector vXu;

	/** Represents the vector Xp in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the KNOWN boundary values of this assembler for
	 * the state variable and dual variable at the boundary of the model. */
	private IVector vXp;

	/** {@inheritDoc}. */
	public IMatrix getCpu() { return new IMatrix(getSizeOfXu(), getSizeOfXu()); }

	/** {@inheritDoc}. */
	public IMatrix getCpp() { return new IMatrix(getSizeOfXu(), getSizeOfXp()); }

	/** {@inheritDoc}. */
	public IVector getNp() { return new IVector(getSizeOfXu()); }

	/** {@inheritDoc} */
	public IVector getEp() { return new IVector(getSizeOfXu()); }

	/** {@inheritDoc}. */
	public IVector getEu() { return new IVector(getSizeOfXu()); }

	/** {@inheritDoc}. */
	public IVector getNu() { return new IVector(getSizeOfXu()); }

	/** {@inheritDoc}. */
	public IVector getXu() { return vXu; }

	/** {@inheritDoc}. */
	public IMatrix getCuu() { return mCuu; }

	/** {@inheritDoc}. */
	public IMatrix getCup() { return mCup; }

	/** {@inheritDoc}. */
	public void setCuu(IMatrix mCuu) { this.mCuu = mCuu; }

	/** {@inheritDoc}. */
	public void setCup(IMatrix mCup) { this.mCup = mCup; }

	/** {@inheritDoc}. */
	public void setXp(IVector vXp) { this.vXp = vXp; }

	/** {@inheritDoc}. */
	public void zeroXu(IVector vXu) { this.vXu = vXu; }

	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {
		String variable = ((BemProblemDriver) getModel().getProblemDriver()).getSecondBIEVariableLabel();
		((BemModel) getModel()).setBoundarySolutionOnNodes(vXu);		
		((BemModel) getModel()).setInternalDisplacementSolutionOnNodes(evaluateInternalDisplacements());
		((BemModel) getModel()).setSecondVariableSolutionOnNodes(evaluateSecondBIE(), variable);
		//getModel().setSecondVariableSolutionOnNodes(evaluateSecondBIEviaLocalRecovery(), variable);
		this.vXu = vXu;
	}

	/** Evaluate the displacements at internal nodes.
	 * @return A vector with the displacements at internal nodes.*/
	public IVector evaluateInternalDisplacements() {

		startFirstTimer();

		int iDoF = getModel().getGlobalAnalysisModel().getDOFLabels().getSize();
		int nNodes = ((BemModel) getModel()).getNumberOfActiveInternalNodes();
		IVector globalVector = new IVector(iDoF * nNodes);

		ListIterator<Node> nodeslist = getModel().getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isInternal() && ccp.isActiveAsCP()) {

				startSecondTimer("CP: " + ccp.getLabel());

				IVector localVector = evaluateInternalDisplacementsForGivenNode(ccp);
				for (int j = 0; j < iDoF; j++) {
					int tempRow = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
					double ds = localVector.getElement(j);
					globalVector.setElement(tempRow, ds);		
				}

				endSecondTimer();

			}

		}

		endFirstTimer("Internal displacements evaluated in ");

		return globalVector;

	}

	/** @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateInternalDisplacementsForGivenNode(BemNode ccp) {

		int iDoF = ccp.getNumberOfDegreesOfFreedom();
		int iDIV = getModel().getGlobalAnalysisModel().getNumberOfDualInternalVariables();					

		IVector vInternalDisplacements = new IVector(iDoF);

		BemNode nearestBoundaryNode = ((BemModel) getModel()).getNearestBoundaryNode(ccp);

		//----------------------------------------------------------------------------------
		// CLASSIC AND SELF-REG FORMULATION TERMS
		//----------------------------------------------------------------------------------		

		ListIterator<Element> elementslist = getModel().getElementsList().listIterator();
		while (elementslist.hasNext()) {
			BemElement element = (BemElement) elementslist.next();

			if (!element.isInternal()) {

				// (* Elements *)

				int elementNodes = element.getIncidence().size();

				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				element.getFirstBIEBoundaryCoefficients(ccp, coefficients);

				getDiagonalTerms().contributionForInternalDisplacements(vInternalDisplacements, ccp, element, nearestBoundaryNode, coefficients);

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

			} else {

				// (* Cells *)

				int nCellNodes = element.getIncidence().size();

				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				element.getFirstBIEDomainCoefficients(ccp, coefficients);
				IMatrix mEijk = coefficients.get(BemElement.FIRST_BIE_THIRD_KERNEL);				

				// Evaluation of: Sjk(Q) Eijk(p,Q)
				for (int i = 0; i < iDoF; i++) {
					for (int j = 0; j < nCellNodes; j++) {
						ElementNode ccn = element.getIncidence().get(j);
						if (((BemNode) ccn.getNode()).getDgn().getRepresentation().getPreviousVariables().containsKey("INITIALFIELD")) {
							IVector ccnNodalResidualDualInternalVariables = (IVector) ((BemNode) ccn.getNode()).getDgn().getRepresentation().getPreviousVariables("INITIALFIELD");
							for (int k = 0; k < iDIV; k++) {
								double ds = ccnNodalResidualDualInternalVariables.getElement(k);
								double dEijk = mEijk.getElement(i, (iDIV * j) + k);
								vInternalDisplacements.addElement(i, ds * dEijk);
							}
						}
					}
				}
			}
		}

		getDiagonalTerms().contributionForInternalDisplacementsFreeTerm(vInternalDisplacements, nearestBoundaryNode);		

		return vInternalDisplacements;

	}

	/** Evaluate the requested variable at all nodes.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIE() {

		startFirstTimer();

		int iDIV = getModel().getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		int nNodes = getModel().getNumberOfNodes();		
		IVector globalVector = new IVector(iDIV * nNodes);	

		ListIterator<Node> nodeslist = getModel().getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isActiveAsCP()) {

				startSecondTimer("CP: " + ccp.getLabel());

				IVector localVector = evaluateSecondBIEForGivenNode(ccp);
				for (int j = 0; j < iDIV; j++) {
					int tempRow = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
					double ds = localVector.getElement(j);
					globalVector.setElement(tempRow, ds);		
				}

				endSecondTimer();

			}

		}

		endFirstTimer("SecondBIE evaluated in ");

		return globalVector;

	}

	/** Evaluate the requested variable at given node.
	 * @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIEForGivenNode(BemNode ccp) {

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

		if (ccp.getDgn().getRepresentation().getPreviousVariables().containsKey("INITIALFIELD")) {
			IMatrix mFreeTerm = ((BemProblemDriver) getModel().getProblemDriver()).getFundamentalSolution().getSecondBIEFreeTerm(((BemProblemDriver) getModel().getProblemDriver()).getSecondBIEFreeTerm(), ccp.getDgn().getMaterial().getMaterialValues());
			double aux = 0.0;
			if (ccp.isInternal()) { aux = 1.0; } else { aux = 0.5; }
			for (int i = 0; i < nSBVar; i++) {
				for (int k = 0; k < nSBVar; k++) {
					double ds = ((IVector) ccp.getDgn().getRepresentation().getPreviousVariables("INITIALFIELD")).getElement(k);					
					double dFijkl = aux * mFreeTerm.getElement(i, k);
					freeterm.addElement(i, ds * dFijkl);
				}
			}
		}

		//-----------------------------------------------------------------------------------

		IVector classic = new IVector(nSBVar);
		IVector selfreg = new IVector(nSBVar);

		ListIterator<Element> elementslist = getModel().getElementsList().listIterator();
		while (elementslist.hasNext()) {

			BemElement element = (BemElement) elementslist.next();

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

			} else {

				// (* Cells *)

				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				element.getSecondBIEDomainCoefficients(ccp, coefficients);
				IMatrix mWijkl = coefficients.get(BemElement.SECOND_BIE_THIRD_KERNEL);	

				//---------------------------------------------------
				// CLASSIC FORMULATION DOMAIN INTEGRATION TERMS
				//---------------------------------------------------

				for (int j = 0; j < element.getIncidence().size(); j++) {
					ElementNode ccn = element.getIncidence().get(j);
					if (((BemNode) ccn.getNode()).getDgn().getRepresentation().getPreviousVariables().containsKey("INITIALFIELD")) {
						IVector ccnNodalResidualDualInternalVariables = (IVector) ((BemNode) ccn.getNode()).getDgn().getRepresentation().getPreviousVariables("INITIALFIELD");
						for (int k = 0; k < nSBVar; k++) {
							for (int i = 0; i < nSBVar; i++) {
								double ds = ccnNodalResidualDualInternalVariables.getElement(k);
								double dWijkl = mWijkl.getElement(i, (nSBVar * j) + k);
								classic.addElement(i, ds * dWijkl);
							}
						}
					}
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

	/** Evaluate the requested variable at all nodes.
	 * For boundary nodes via recovery.
	 * For domain nodes via second BIE.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIEviaLocalRecovery() {

		startFirstTimer();

		int iDIV = getModel().getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		int nNodes = getModel().getNumberOfNodes();		
		IVector globalVector = new IVector(iDIV * nNodes);		

		ListIterator<Node> nodeslist = getModel().getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isActiveAsCP()) {

				startSecondTimer("CP: " + ccp.getLabel());

				IVector localVector = new IVector(iDIV);

				if (!ccp.isInternal()) { localVector = evaluateSecondBIEviaLocalRecoveryForGivenNode(ccp); }
				if (ccp.isInternal()) {	localVector = evaluateSecondBIEForGivenNode(ccp); }
				for (int j = 0; j < iDIV; j++) {
					int tempRow = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
					double ds = localVector.getElement(j);
					globalVector.setElement(tempRow, ds);		
				}

				endSecondTimer();

			}
		}

		endFirstTimer("SecondBIE evaluated in ");

		return globalVector;

	}

	/** Evaluate the requested variable at given node.
	 * @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIEviaLocalRecoveryForGivenNode(BemNode ccp) {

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

		IMatrix mT = am.getDisplacementGradientTStressMatrix(ccp.getDgn().getMaterial().getMaterialValues());

		recovered.add(mT.mul(dGrad));

		// -------------------------------------------------------------
		// RECOVERY SELF-REGULAR FREE TERM - SECOND VARIABLE CONTRIBUTION
		// -------------------------------------------------------------

		if (ccp.getDgn().getRepresentation().getPreviousVariables().containsKey("INITIALFIELD")) {
			IMatrix mCmn = ((BemProblemDriver) getModel().getProblemDriver()).getRecoveryDueInitialFieldTerms(ccp, vNormal, am);
			for (int i = 0; i < nSBVar; i++) {
				for (int k = 0; k < nSBVar; k++) {
					double ds = ((IVector) ccp.getDgn().getRepresentation().getPreviousVariables("INITIALFIELD")).getElement(k);					
					double dCmn = mCmn.getElement(i, k);
					recovered.addElement(i, ds * dCmn);
				}
			}
		}

		nodalValue.add(recovered);

		return nodalValue;

	}

	/** {@inheritDoc}. */
	public IVector getXp() {
		setXp();
		return vXp;
	}

	/**  This method sets up the assembler Xp vector and also sets up:
		 - the prescribed displacements values in the correspondent NODE'S map with the key "STATE VARIABLE".
		 - the prescribed tractions values in the correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
		 OBS. this procedure is done for the model unknowns values in the sister method setXu(),
		 after the solving of the system. */
	public void setXp() {

		IVector vXp = new IVector(getSizeOfXp());

		BemNode node;
		BemElement element;
		ElementNode elmnode;

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {

			element = (BemElement) elements.next();

			if (!element.isInternal()) {

				// (* Elements *)

				for (int i = 0; i < element.getIncidence().size(); i++) {

					elmnode = element.getIncidence().get(i);
					node = (BemNode) elmnode.getNode();

					for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {

						if (elmnode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {

							double dt = 0;

							if (element.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE))	{
								@SuppressWarnings("unchecked")
								ElementLoad eload = ((ArrayList<ElementLoad>) element.getElementValues().get(Element.LINE_DUAL_VARIABLE)).get(0);
								PointLoad pload = eload.getPointLoadsList().get(i);
								dt = pload.getLoad(j);
							}
							if (element.getElementValues().containsKey(Element.AREA_DUAL_VARIABLE))	{
								@SuppressWarnings("unchecked")
								ElementLoad eload = ((ArrayList<ElementLoad>) element.getElementValues().get(Element.AREA_DUAL_VARIABLE)).get(0);
								PointLoad pload = eload.getPointLoadsList().get(i);
								dt = pload.getLoad(j);
							}

							elmnode.getElementNodeValues(ElementNode.DUAL_VARIABLE).setPointValueAsDouble(j, dt);

							int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);						
							vXp.setElement(tempRow - 1, dt);

						} else {

							if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

								double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);

								int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
								vXp.setElement(tempRow - 1, du);
							}
						}
					}
				}
			} else {

				// (* Cells *)

				int cellNodes = element.getIncidence().size();
				int iDIV = element.getAnalysisModel().getNumberOfDualInternalVariables();

				for (int i = 0; i < cellNodes; i++) {
					elmnode = element.getIncidence().get(i);
					node = (BemNode) elmnode.getNode();

					if (node.getDgn().getRepresentation().getPreviousVariables().containsKey("INITIALFIELD")) {

						IVector nodalResidualDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("INITIALFIELD");

						for (int j = 0; j < iDIV; j++) {

							double dsigma = nodalResidualDualInternalVariables.getElement(j);
							int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
							vXp.setElement(tempRow - 1, dsigma);

						}
					}
				}
			}
		}

		setXp(vXp);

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

			// (* 'ccp' = current collocation point. *)		
			BemNode ccp = (BemNode) nodeslist.next();

			if (!ccp.isInternal() && ccp.isActiveAsCP()) {

				startSecondTimer("CP: " + ccp.getLabel());

				assembleMatricesForGivenNode(ccp);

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
	 * */	
	private void assembleMatricesForGivenNode(BemNode ccp) {

		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

		// (* 'nbnElements' = a list with all the boundary elements which share nbn. *)
		ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(ccp);

		// (* Allocating first integral equation Cij free-term coefficients. *).				
		getDiagonalTerms().contributionForBoundaryDiagonalClassicalFreeTerm(mCuu, mCup, ccp, nbnElements);

		// (* Loop over elements. Boundary and internal elements, cells. *).
		ListIterator<Element> elementslist = getModel().getElementsList().listIterator();
		while (elementslist.hasNext()) {				

			BemElement element = (BemElement) elementslist.next();

			if (!element.isInternal()) {

				// (* Elements *)
				// (* Evaluating the boundary coefficients of the first integral equation. *)
				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				element.getFirstBIEBoundaryCoefficients(ccp, coefficients);

				getDiagonalTerms().contributionForBoundaryDiagonalTerms(mCuu, mCup, ccp, element, coefficients, nbnElements);

				IMatrix mUij = coefficients.get(BemElement.FIRST_BIE_FIRST_KERNEL);
				IMatrix mTij = coefficients.get(BemElement.FIRST_BIE_SECOND_KERNEL);

				for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {

					// (* 'cen' = current element node. *)
					ElementNode cen = element.getIncidence().get(alpha);
					int cenDoF = cen.getNumberOfDegreesOfFreedom();
					ArrayList<Integer> cenEquations = cen.getNodeValues(Node.EQUATIONS).getIntPointValue();
					ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

					for (int k = 0; k < ccpDoF; k++) {
						for (int r = 0; r < cenDoF; r++) {

							// ----------------------------------------------------------------------------------------------
							// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
							// ----------------------------------------------------------------------------------------------
							if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
								// >> (* DISPLACEMENT PRESCRIBED. *)
								mCup.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mTij.getElement(k, cenDoF * alpha + r));
							} else if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
								// >> (* DISPLACEMENT NOT PRESCRIBED. *)
								mCuu.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, mTij.getElement(k, cenDoF * alpha + r));
							}

							// --------------------------------------------------------------------------------------------------
							// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
							// --------------------------------------------------------------------------------------------------
							if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
								// >> (* TRACTION PRESCRIBED. *)
								mCup.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, -mUij.getElement(k, cenDoF * alpha + r));
							} else if (!cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
								// >> (* TRACTION NOT PRESCRIBED. *)
								mCuu.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, -mUij.getElement(k, cenDoF * alpha + r));
							}
						}
					}
				}

			} else {

				// (* Cells *)
				// (* Evaluating the domain coefficients of the first integral equation. *)
				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				element.getFirstBIEDomainCoefficients(ccp, coefficients);
				IMatrix mEijk = coefficients.get(BemElement.FIRST_BIE_THIRD_KERNEL);

				int iDIV = element.getAnalysisModel().getNumberOfDualInternalVariables();

				for (int i = 0; i < element.getIncidence().size(); i++) {

					// (* 'ccn' = current cell node *)
					ElementNode ccn = element.getIncidence().get(i);
					ArrayList<Integer> ccnExpEquations = ccn.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

					// (* Allocating first integral equation domain coefficients. *)

					for (int j = 0; j < iDIV; j++) {
						for (int k = 0; k < ccpDoF; k++) {
							double coefficient = mEijk.getElement(k, iDIV * i + j);
							mCup.addElement(ccpEquations.get(k) - 1, ccnExpEquations.get(j) - 1, -coefficient);
						}
					}
				}				
			}
		}
	}	

	/** {@inheritDoc} */
	public void numberEquations() {

		BemNode node;
		BemElement element;
		ElementNode elmnode;		

		int nunEqBoundaryNodes = 0;
		int nunEqInternalNodes = 0;
		int nunExpEqBoundaryElementNodes = 0;		
		int nunBoundaryAndInternalDIV = 0;

		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {

			node = (BemNode) nodes.next();

			if (node.isActiveAsCP()) {

				if (!node.isInternal())  {
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						nunEqBoundaryNodes++;					
						node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryNodes);
					}
				}

				if (node.isInternal()) {
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						nunEqInternalNodes++;
						node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalNodes);
					}
				}

				for (int j = 0; j < node.getDgn().getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(); j++) {
					nunBoundaryAndInternalDIV++;					
					node.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDIV);
				}

			}

		}

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {

			element = (BemElement) elements.next();

			if (!element.isInternal()) {				
				// (* Elements *)
				for (int i = 0; i < element.getIncidence().size(); i++) {
					elmnode = element.getIncidence().get(i);
					for (int j = 0; j < elmnode.getNumberOfDegreesOfFreedom(); j++) {
						nunExpEqBoundaryElementNodes++;					
						elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqBoundaryElementNodes);
					}
				}				
			} else {				
				// (* Cells *)
				for (int i = 0; i < element.getIncidence().size(); i++) {
					elmnode = element.getIncidence().get(i);
					for (int j = 0; j < element.getAnalysisModel().getNumberOfDualInternalVariables(); j++) {
						nunExpEqBoundaryElementNodes++;					
						elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqBoundaryElementNodes);
					}
				}				
			}
		}		

		IMatrix mCuu = new IMatrix(nunEqBoundaryNodes, nunEqBoundaryNodes);		
		setCuu(mCuu);	

		IMatrix mCup = new IMatrix(nunEqBoundaryNodes, nunExpEqBoundaryElementNodes);		
		setCup(mCup);

		IVector vXu = new IVector(nunEqBoundaryNodes);		
		//temporary method to avoid unneeded loop.
		zeroXu(vXu);

		IVector vXp = new IVector(nunExpEqBoundaryElementNodes);		
		setXp(vXp);

		this.setSizeOfXu(nunEqBoundaryNodes);
		this.setiSizeEqBoundaryDoF(nunEqBoundaryNodes);
		this.setiSizeEqInternalDoF(nunEqInternalNodes);
		this.setSizeOfXp(nunExpEqBoundaryElementNodes);

	}

}
