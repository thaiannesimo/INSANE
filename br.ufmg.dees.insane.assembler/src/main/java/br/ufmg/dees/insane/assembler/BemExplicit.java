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
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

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
	public void setXp(IVector vXp) { this.vXp = vXp; }

	/** {@inheritDoc}. */
	public void setCuu(IMatrix mCuu) { this.mCuu = mCuu; }

	/** {@inheritDoc}. */
	public void setCup(IMatrix mCup) { this.mCup = mCup; }



	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {
		
		String variable = ((BemProblemDriver) getModel().getProblemDriver()).getSecondBIEVariableLabel();
		((BemModel) getModel()).setBoundarySolutionOnNodes(vXu);		
		((BemModel) getModel()).setInternalDisplacementSolutionOnNodes(evaluateInternalDisplacements());
		((BemModel) getModel()).setSecondVariableSolutionOnNodes(evaluateSecondBIE(), variable);
		//getModel().setSecondVariableSolutionOnNodes(evaluateSecondBIEviaLocalRecovery(), variable);
		((BemModel) getModel()).evaluateThirdBIEUsingElasticRelationship();
		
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

			if (ccp.isInternal() && ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());

				IVector localVector = evaluateInternalDisplacements(ccp);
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
	public IVector evaluateInternalDisplacements(BemNode ccp) {

		int iDoF = ccp.getNumberOfDegreesOfFreedom();			

		IVector vInternalDisplacements = new IVector(iDoF);

		BemNode nearestBoundaryNode = ((BemModel) getModel()).getNearestBoundaryNode(ccp);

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

	/** Gets the contribution of this (internal) element for the given set:.
	 * @param cp The collocation node.
	 * @param e The internal element to be integrated.
	 * @return The contribution of this (internal) element. */
	public IVector getInternalElementContribution(BemNode cp, BemElement e) {

		IMatrix m = e.getInternalElementContribution(cp);
		IVector v = new IVector(m.getNumRow());

		for (int j = 0; j < e.getIncidence().size(); j++) {
			ArrayList<Double> dpv = e.getElementNodeInternalElementField(e.getIncidence().get(j));
			if (dpv != null) {
				for (int k = 0; k < dpv.size(); k++) {					
					for (int i = 0; i < m.getNumRow(); i++) {
						double ds = dpv.get(k);
						double dEijk = m.getElement(i, (dpv.size() * j) + k);
						v.addElement(i, ds * dEijk);
					}
				}
			}
		}

		return v;

	}


	/** Evaluate the requested variable at all nodes.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIE() {

		startFirstTimer();

		int iDIV = getModel().getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		int nNodes = ((BemModel) getModel()).getNumberOfActiveNodes();
		IVector globalVector = new IVector(iDIV * nNodes);	

		ListIterator<Node> nodeslist = getModel().getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());

				IVector localVector = evaluateSecondBIE(ccp);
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
	public IVector evaluateSecondBIE(BemNode ccp) {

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

			if (ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());

				IVector localVector = new IVector(iDIV);

				if (!ccp.isInternal()) { localVector = evaluateSecondBIEviaLocalRecovery(ccp); }
				if (ccp.isInternal()) {	localVector = evaluateSecondBIE(ccp); }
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
	public IVector evaluateSecondBIEviaLocalRecovery(BemNode ccp) {

		// ATTENTION! NOT WORKING.
		// NEED TO FIX:
		// " RECOVERY SELF-REGULAR FREE TERM - SECOND VARIABLE CONTRIBUTION " 
		// BELOW.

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

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {

			BemElement element = (BemElement) elements.next();

			if (element.isActive()) {

				if (!element.isInternal()) {

					for (int i = 0; i < element.getIncidence().size(); i++) {

						ElementNode elmnode = element.getIncidence().get(i);
						BemNode node = (BemNode) elmnode.getNode();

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
					
					
					/** YET TO DEFINE BEST WAY! Where to store? */
					element.setInternalElementPrescribedConditionOnMap();

					for (int i = 0; i < element.getIncidence().size(); i++) {
						ElementNode elmnode = element.getIncidence().get(i);				
						ArrayList<Double> dpv = element.getElementNodeInternalElementField(elmnode);
						if (dpv != null) {
							for (int j = 0; j < dpv.size(); j++) {
								int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
								vXp.setElement(tempRow - 1, dpv.get(j));
							}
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

		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

		if (!element.isInternal()) {

			// (* Elements *)
			// (* Evaluating the boundary coefficients of the first integral equation. *)
			HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
			element.getFirstBIEBoundaryCoefficients(ccp, coefficients);

			getDiagonalTerms().contributionForBoundaryDiagonalTerms(mCuu, mCup, ccp, element, coefficients, ccpElements);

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
			element.setCurrentBIE(BemElement.FIRST_BIE_CONTRIBUTION);
			IMatrix mEijk = element.getInternalElementContribution(ccp);

			for (int i = 0; i < element.getIncidence().size(); i++) {

				// (* 'ccn' = current cell node *)
				ElementNode ccn = element.getIncidence().get(i);
				ArrayList<Integer> ccnExpEquations = ccn.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

				for (int j = 0; j < ccnExpEquations.size(); j++) {
					for (int k = 0; k < mEijk.getNumRow(); k++) {
						double coefficient = mEijk.getElement(k, ccnExpEquations.size() * i + j);
						mCup.addElement(ccpEquations.get(k) - 1, ccnExpEquations.get(j) - 1, -coefficient);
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
		int nunBoundaryAndInternalDIV = 0;

		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {

			node = (BemNode) nodes.next();

			if (node.isActive()) {				

				IntPointValues equations = new IntPointValues();
				IntPointValues divEquations = new IntPointValues();

				if (!node.isInternal())  {
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						nunEqBoundaryNodes++;
						equations.addPointValue(nunEqBoundaryNodes);
					}
				}

				if (node.isInternal()) {
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						nunEqInternalNodes++;
						equations.addPointValue(nunEqInternalNodes);
					}
				}

				for (int j = 0; j < node.getDgn().getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(); j++) {
					nunBoundaryAndInternalDIV++;					
					divEquations.addPointValue(nunBoundaryAndInternalDIV);
				}

				node.getNodeValues().put(Node.EQUATIONS, equations);
				node.getNodeValues().put(Node.DIVEQUATIONS, divEquations);

			}
		}

		int nunExpEqElementNodes = 0;

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {

			element = (BemElement) elements.next();

			if (element.isActive()) {

				for (int i = 0; i < element.getIncidence().size(); i++) {
					elmnode = element.getIncidence().get(i);

					for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
						nunExpEqElementNodes++;
						elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodes);
					}

				}
			}
		}		

		IMatrix mCuu = new IMatrix(nunEqBoundaryNodes, nunEqBoundaryNodes);		
		this.mCuu = mCuu;	

		IMatrix mCup = new IMatrix(nunEqBoundaryNodes, nunExpEqElementNodes);		
		this.mCup = mCup;

		IVector vXu = new IVector(nunEqBoundaryNodes);
		this.vXu = vXu;

		IVector vXp = new IVector(nunExpEqElementNodes);		
		this.vXp = vXp;

		this.setSizeOfXu(nunEqBoundaryNodes);

		this.setSizeOfXp(nunExpEqElementNodes);


	}
}
