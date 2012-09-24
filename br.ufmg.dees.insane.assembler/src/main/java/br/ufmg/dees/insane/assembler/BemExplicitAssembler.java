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
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Set;

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.DiagonalTerms;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.DirectCPVDiagonalTerms;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.IndirectCPVDiagonalTerms;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.SelfRegularDiagonalTerms;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** A class representing an explicit assembler for a BemModel.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011 */
public class BemExplicitAssembler implements Assembler {

	/**The BemModel of this Assembler.*/
	private BemModel bemModel;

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

	/** Represents the matrix Cuu in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the UNKNOWN state variable and dual variable at the boundary of the model
	 * for the domain (internal) nodes. */
	private IMatrix mCpu;

	/** Represents the matrix Cup in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the KNOWN state variable and dual variable at the boundary of the model
	 * for the domain (internal) nodes. */
	private IMatrix mCpp;

	/** Holds the equations numbers of vXu. */
	private IVector vXuEquations;

	/** Represents the vector Xu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. May hold the values of the UNKNOWN boundary values after the solution
	 * of this assembler for the state variable and dual variable at the boundary of the model. */
	private IVector vXu;

	/** Represents the vector Xp in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the KNOWN boundary values of this assembler for
	 * the state variable and dual variable at the boundary of the model. */
	private IVector vXp;

	/** The number of EqBoundaryDoF. */
	private int iSizeEqBoundaryDoF = 0;

	/** The number of EqInternalDoF. */
	private int iSizeEqInternalDoF = 0;

	/** The size of the vector Xu 
	 * It is the same of the number of unknown degrees of freedom of the BemModel. */
	private int sizeOfXu;

	/** The size of the vector Xp
	 * It is the same of the number of prescribed degrees of freedom of the BemModel. */
	private int sizeOfXp;

	/** The size of the vector X 
	 * It is the same of the number of total degrees of freedom of the BemModel. */
	private int sizeOfX;

	/** Indicates if the equation system is singular or not.*/
	private boolean isSingular = false;

	/**For the diagonal terms evaluation. It is defined and set in init() method.*/
	private DiagonalTerms diagonalTerms;

	/** {@inheritDoc} */
	public void setSingular(boolean a) {
		isSingular = a;
	}

	/** @return The diagonalTerms attribute.*/	
	public DiagonalTerms getDiagonalTerms() {
		return diagonalTerms;
	}

	/** @param diagonalTerms The diagonalTerms to be set as attribute.*/
	public void setDiagonalTerms(DiagonalTerms diagonalTerms) {
		this.diagonalTerms = diagonalTerms;
	}

	/** {@inheritDoc} */
	public Model getModel() {
		return this.bemModel;
	}

	/** {@inheritDoc} */
	public void setModel(Model a) {
		this.bemModel = (BemModel) a;
	}

	/** {@inheritDoc} */
	public int getSizeOfX() {
		return this.sizeOfX;
	}
	/** {@inheritDoc} */
	public void setSizeOfX(int a) {
		this.sizeOfX = a;
	}

	/** {@inheritDoc} */
	public int getSizeOfXu() {
		return this.sizeOfXu;
	}
	/** {@inheritDoc} */
	public void setSizeOfXu(int a) {
		this.sizeOfXu = a;
	}

	/** {@inheritDoc} */
	public int getSizeOfXp() {
		return this.sizeOfXp;
	}
	/** {@inheritDoc} */
	public void setSizeOfXp(int a) {
		this.sizeOfXp = a;
	}

	/** @return The matrix iSizeEqBoundaryDoF.*/
	public int getiSizeEqBoundaryDoF() {
		return iSizeEqBoundaryDoF;
	}

	/** @param iSizeEqBoundaryDoF The number of equations.*/
	public void setiSizeEqBoundaryDoF(int iSizeEqBoundaryDoF) {
		this.iSizeEqBoundaryDoF = iSizeEqBoundaryDoF;
	}

	/** @return The matrix iSizeEqInternalDoF.*/
	public int getiSizeEqInternalDoF() {
		return iSizeEqInternalDoF;
	}

	/** @param iSizeEqInternalDoF The number of equations.*/
	public void setiSizeEqInternalDoF(int iSizeEqInternalDoF) {
		this.iSizeEqInternalDoF = iSizeEqInternalDoF;
	}
	
	/** {@inheritDoc}. */
	public IMatrix getCuu() {
		return mCuu;
	}
	/** {@inheritDoc}. */
	public void setCuu(IMatrix mCuu) {
		this.mCuu = mCuu;
	}

	/** {@inheritDoc}. */
	public IMatrix getCup() {
		return mCup;
	}
	/** {@inheritDoc}. */
	public void setCup(IMatrix mCup) {
		this.mCup = mCup;
	}

	/** {@inheritDoc}. */
	public IMatrix getCpu() {
		return mCpu;
	}
	/** {@inheritDoc}. */
	public void setCpu(IMatrix mCpu) {
		this.mCpu = mCpu;
	}

	/** {@inheritDoc}. */
	public IMatrix getCpp() {
		return mCpp;
	}
	/** {@inheritDoc}. */
	public void setCpp(IMatrix mCpp) {
		this.mCpp = mCpp;
	}

	/** {@inheritDoc}. */
	public IVector getNp() {
		return new IVector(getSizeOfXu());
	}

	/** {@inheritDoc} */
	public IVector getEp() {
		return new IVector(getSizeOfXu());
	}

	/** {@inheritDoc}. */
	public IVector getXu() {
		return vXu;
	}

	/** {@inheritDoc}. */
	//temporary method.
	public void zeroXu(IVector vXu) {
		this.vXu = vXu;
	}

	/** {@inheritDoc} */
	public boolean isSingular() {
		return isSingular;
	}

	/** {@inheritDoc} */
	public IVector getvXuEquations() {
		return vXuEquations;
	}

	/** {@inheritDoc} */
	public void setvXuEquations(IVector vXuEquations) {
		this.vXuEquations = vXuEquations;
	}

	/** {@inheritDoc} */
	public IMatrix getA() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getApu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getAup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getApp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getAuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getB() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getBpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getBup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getBpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getBuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public IMatrix getC() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc}. */
	public void setNu(IVector ru) {
		// TODO Auto-generated method stub		
	}

	/** {@inheritDoc}. */
	public IVector getNu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public IVector getEu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {
		String variable = ((BemProblemDriver) bemModel.getProblemDriver()).getSecondBIEVariableLabel();
		bemModel.setBoundarySolutionOnNodes(vXu);		
		bemModel.setInternalDisplacementSolutionOnNodes(evaluateInternalDisplacements());
		bemModel.setSecondVariableSolutionOnNodes(evaluateSecondBIE(), variable);
		//bemModel.setSecondVariableSolutionOnNodes(evaluateSecondBIEviaLocalRecovery(), variable);
		this.vXu = vXu;
	}

	/** Evaluate the displacements at internal nodes.
	 * @return A vector with the displacements at internal nodes.*/
	public IVector evaluateInternalDisplacements() {

		//long startTime;
		//long endTime;
		//float seconds;		
		//startTime = System.currentTimeMillis();

		int iDoF = bemModel.getGlobalAnalysisModel().getDOFLabels().getSize();
		int nNodes = bemModel.getNumberOfInternalNodes();
		IVector globalVector = new IVector(iDoF * nNodes);

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isInternal()) {

				//long startTimeCP;
				//long endTimeCP;
				//float secondsCP;			
				//startTimeCP = System.currentTimeMillis();			

				IVector localVector = evaluateInternalDisplacementsForGivenNode(ccp);
				for (int j = 0; j < iDoF; j++) {
					int tempRow = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
					double ds = localVector.getElement(j);
					globalVector.setElement(tempRow, ds);		
				}

				//endTimeCP = System.currentTimeMillis();
				//secondsCP = (endTimeCP - startTimeCP) / 1000F;			
				//System.out.print("CP: " + ccp.getLabel() + " [" + Float.toString(secondsCP) + " seconds]\n");
			}

		}

		//endTime = System.currentTimeMillis();
		//seconds = (endTime - startTime) / 1000F;		
		//System.out.println("Internal displacements evaluated in " + Float.toString(seconds) + " seconds.\n");

		return globalVector;

	}

	/** @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateInternalDisplacementsForGivenNode(BemNode ccp) {

		int iDoF = ccp.getNumberOfDegreesOfFreedom();
		int iDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();					

		IVector vInternalDisplacements = new IVector(iDoF);

		BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);

		//----------------------------------------------------------------------------------
		// CLASSIC AND SELF-REG FORMULATION TERMS
		//----------------------------------------------------------------------------------		

		ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
		while (elementslist.hasNext()) {
			BemElement element = (BemElement) elementslist.next();

			if (!element.isInternal()) {

				// (* Elements *)

				int elementNodes = element.getIncidence().size();

				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				element.getFirstBIEBoundaryCoefficients(ccp, coefficients);

				diagonalTerms.contributionForInternalDisplacements(vInternalDisplacements, ccp, element, nearestBoundaryNode, coefficients);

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

		diagonalTerms.contributionForInternalDisplacementsFreeTerm(vInternalDisplacements, nearestBoundaryNode);		

		return vInternalDisplacements;

	}

	/** Evaluate the requested variable at all nodes.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIE() {

		//long startTime;
		//long endTime;
		//float seconds;		
		//startTime = System.currentTimeMillis();
		//System.out.println();

		int iDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		int nNodes = bemModel.getNumberOfNodes();		
		IVector globalVector = new IVector(iDIV * nNodes);	

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			//long startTimeCP;
			//long endTimeCP;
			//float secondsCP;			
			//startTimeCP = System.currentTimeMillis();

			IVector localVector = evaluateSecondBIEForGivenNode(ccp);
			for (int j = 0; j < iDIV; j++) {
				int tempRow = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
				double ds = localVector.getElement(j);
				globalVector.setElement(tempRow, ds);		
			}

			//endTimeCP = System.currentTimeMillis();
			//secondsCP = (endTimeCP - startTimeCP) / 1000F;			
			//System.out.print("CP: " + ccp.getLabel() + " [" + Float.toString(secondsCP) + " seconds]\n");

		}

		//endTime = System.currentTimeMillis();
		//seconds = (endTime - startTime) / 1000F;
		//System.out.println("SecondBIE evaluated in " + Float.toString(seconds) + " seconds.\n");

		return globalVector;

	}

	/** Evaluate the requested variable at given node.
	 * @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIEForGivenNode(BemNode ccp) {

		BemAnalysisModel am = (BemAnalysisModel) bemModel.getGlobalAnalysisModel();		

		// (* nSBVar - number of second BIE variables. *)		
		int nSBVar = am.getNumberOfDualInternalVariables();		
		int nDoF = am.getDOFLabels().getSize();

		IVector nodalValue = new IVector(nSBVar);

		BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);
		ArrayList<BemElement> nbnElements = getBoundaryNodeElements(nearestBoundaryNode);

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
		IMatrix mRecoveryT = ((BemProblemDriver) bemModel.getProblemDriver()).getDisplacementGradientSecondBIETMatrix(ccp, am);
		recovered.add(mRecoveryT.mul(dGrad));

		//---------------------------------------------------
		// NON-LINEAR FORMULATION FREE TERM
		//---------------------------------------------------

		IVector freeterm = new IVector(nSBVar);

		if (ccp.getDgn().getRepresentation().getPreviousVariables().containsKey("INITIALFIELD")) {
			IMatrix mFreeTerm = ((BemProblemDriver) bemModel.getProblemDriver()).getFundamentalSolution().getSecondBIEFreeTerm(((BemProblemDriver) bemModel.getProblemDriver()).getSecondBIEFreeTerm(), ccp.getDgn().getMaterial().getMaterialValues());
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

		ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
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

		//long startTime;
		//long endTime;
		//float seconds;		
		//startTime = System.currentTimeMillis();

		int iDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		int nNodes = bemModel.getNumberOfNodes();		
		IVector globalVector = new IVector(iDIV * nNodes);		

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			//long startTimeCP;
			//long endTimeCP;
			//float secondsCP;			
			//startTimeCP = System.currentTimeMillis();

			IVector localVector = new IVector(iDIV);

			if (!ccp.isInternal()) { localVector = evaluateSecondBIEviaLocalRecoveryForGivenNode(ccp); }
			if (ccp.isInternal()) {	localVector = evaluateSecondBIEForGivenNode(ccp); }
			for (int j = 0; j < iDIV; j++) {
				int tempRow = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
				double ds = localVector.getElement(j);
				globalVector.setElement(tempRow, ds);		
			}

			//endTimeCP = System.currentTimeMillis();
			//secondsCP = (endTimeCP - startTimeCP) / 1000F;			
			//System.out.print("CP: " + ccp.getLabel() + " [" + Float.toString(secondsCP) + " seconds]\n");
		}


		//endTime = System.currentTimeMillis();
		//seconds = (endTime - startTime) / 1000F;
		//System.out.println(variable + " evaluated in " + Float.toString(seconds) + " seconds.\n");

		return globalVector;

	}

	/** Evaluate the requested variable at given node.
	 * @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIEviaLocalRecoveryForGivenNode(BemNode ccp) {

		BemAnalysisModel am = (BemAnalysisModel) bemModel.getGlobalAnalysisModel();		

		// (* nSBVar - number of second BIE variables. *)		
		int nSBVar = am.getNumberOfDualInternalVariables();		
		int nDoF = am.getDOFLabels().getSize();

		IVector nodalValue = new IVector(nSBVar);

		BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);
		ArrayList<BemElement> nbnElements = getBoundaryNodeElements(nearestBoundaryNode);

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
			IMatrix mCmn = ((BemProblemDriver) bemModel.getProblemDriver()).getRecoveryDueInitialFieldTerms(ccp, vNormal, am);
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
	/** {@inheritDoc}. */
	public void setXp(IVector vXp) {
		this.vXp = vXp;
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

		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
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


	/** {@inheritDoc}. */
	public IVector getX() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getDerivedX() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setDerivedXu(IVector xu) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public IVector getDerivedXu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setDerivedXp() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public IVector getDerivedXp() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getSecondDerivedX() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setSecondDerivedXu(IVector xu) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public IVector getSecondDerivedXu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setSecondDerivedXp() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public IVector getSecondDerivedXp() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getN() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getE() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getFp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalC() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalC() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalCpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalCup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalCpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalCuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalA() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalApu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalAup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalApp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalAuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalA() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalApu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalAup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalApp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalAuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalB() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalBpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalBup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalBpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalBuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalB() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalBpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalBup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalBpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalBuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** Assemble the system matrices. As:
	 * 
	 * |  Cuu  |  Cup  | |Xu|   |--|
	 * |-------|-------| |--| = |--| 
	 * |  ---  |  ---  | |Xp|   |--|
	 * 
	 * */	
	public void assembleMatrices() {

		//long startTime;
		//long endTime;
		//float seconds;
		//startTime = System.currentTimeMillis();
		//System.out.println();

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			// (* 'ccp' = current collocation point. *)		
			BemNode ccp = (BemNode) nodeslist.next();

			if (!ccp.isInternal()) {

				//long startTimeCP;
				//long endTimeCP;
				//float secondsCP;
				//startTimeCP = System.currentTimeMillis();

				assembleMatricesForGivenNode(ccp);

				//endTimeCP = System.currentTimeMillis();
				//secondsCP = (endTimeCP - startTimeCP) / 1000F;			
				//System.out.println("CP: " + ccp.getLabel() + " [" + Float.toString(secondsCP) + " seconds]");

			}
		}

		//endTime = System.currentTimeMillis();
		//seconds = (endTime - startTime) / 1000F;
		//System.out.println("Assembled in " + Float.toString(seconds) + " seconds.\n");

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
		ArrayList<BemElement> nbnElements = this.getBoundaryNodeElements(ccp);

		// (* Allocating first integral equation Cij free-term coefficients. *).				
		diagonalTerms.contributionForBoundaryDiagonalClassicalFreeTerm(mCuu, mCup, ccp, nbnElements);

		// (* Loop over elements. Boundary and internal elements, cells. *).
		ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
		while (elementslist.hasNext()) {				

			BemElement element = (BemElement) elementslist.next();

			if (!element.isInternal()) {

				// (* Elements *)
				// (* Evaluating the boundary coefficients of the first integral equation. *)
				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				element.getFirstBIEBoundaryCoefficients(ccp, coefficients);

				diagonalTerms.contributionForBoundaryDiagonalTerms(mCuu, mCup, ccp, element, coefficients, nbnElements);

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

	/** {@inheritDoc}. */
	public void init() {

		if (((BemProblemDriver) bemModel.getProblemDriver()).getFormulation().equals(BemProblemDriver.DIRECTCPV)) { diagonalTerms = new DirectCPVDiagonalTerms(); }
		if (((BemProblemDriver) bemModel.getProblemDriver()).getFormulation().equals(BemProblemDriver.INDIRECTCPV)) { diagonalTerms = new IndirectCPVDiagonalTerms(); }
		if (((BemProblemDriver) bemModel.getProblemDriver()).getFormulation().equals(BemProblemDriver.SELFREGULAR)) { diagonalTerms = new SelfRegularDiagonalTerms(); }

		bemModel.init();
		numberEquations();
		assembleMatrices();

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

		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = (BemNode) nodes.next();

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

		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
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

	/** @param n A Node
	 * @return The nearest boundary node (self-regular BIEs)  */
	private BemNode getNearestBoundaryNode(BemNode n) {
		if (!n.isInternal()) {
			return n;
		} else {
			BemNode nearestBoundaryNode = null;
			boolean firstcheck = false; 
			double distance = 0.0;
			ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
			while (nodeslist.hasNext()) {
				BemNode tempNode = (BemNode) nodeslist.next();
				if (!tempNode.isInternal()) {
					double tempDistance = n.getPoint().distance(tempNode.getPoint());			
					if (distance > tempDistance || !firstcheck) {
						nearestBoundaryNode = tempNode;
						distance = tempDistance;
						firstcheck = true;
					}
				}
			}		
			return nearestBoundaryNode;
		}
	}

	/** @param boundaryNode A BemNode
	 * @return The boundary node's boundary elements  */
	public ArrayList<BemElement> getBoundaryNodeElements(BemNode boundaryNode) {

		ArrayList<BemElement> bes = new ArrayList<BemElement>();
		ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
		while (elementslist.hasNext()) {
			BemElement element = (BemElement) elementslist.next();
			if (!element.isInternal()) {
				if (element.containNode(boundaryNode)) {
					bes.add(element);
				}
			}
		}
		return bes;

	}
	
	/** {@inheritDoc}. */
	public void update() throws Exception {		
		this.bemModel.update();
	}
	
	/** {@inheritDoc} */
	public void initEquations() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void init(Node node) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void init(ArrayList<Node> nodesList) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void numberEquations(Node node) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void numberEquations(ArrayList<Node> nodesList) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void assignInitialState() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public IVector setProportionalLoad(double time) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public IVector setConstantLoad(double time) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}	

	/** {@inheritDoc}. */
	public void clean() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void setIterationEnd() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public IVector setProportionalLoad() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public IVector setConstantLoad() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public void addLoading(LoadCombination lc) {
		addLoading(lc, 0.0);
	}

	/** {@inheritDoc}. */
	public void addLoading(LoadCombination lc, double time) {

		this.initLoading();

		Iterator<LoadCase> iterator = lc.getLoadCasesList().iterator();
		while (iterator.hasNext()) {
			LoadCase lcase = iterator.next();

			//Setting element line loads
			HashMap<Element, ArrayList<ElementLoad>> elmap = this.getModel().getLoading(lcase.getLabel()).getElmLineLoads();
			Set<Element> elmLineKeys = elmap.keySet();
			Iterator<Element> elmLineIter = elmLineKeys.iterator();
			while (elmLineIter.hasNext()) {
				Element elm = elmLineIter.next();
				ArrayList<ElementLoad> elList = elmap.get(elm);
				ListIterator<ElementLoad> elIter = elList.listIterator();
				ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
				while (elIter.hasNext()) {
					ElementLineLoad el = new ElementLineLoad(elIter.next());
					el.scale(lcase.getValue(time));
					elLineList.add(el);
				}
				elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
			}

			//Setting element area loads
			HashMap<Element, ArrayList<ElementLoad>> eamap = this.getModel().getLoading(lcase.getLabel()).getElmAreaLoads();
			Set<Element> elmAreaKeys = eamap.keySet();
			Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
			while (elmAreaIter.hasNext()) {
				Element elm = elmAreaIter.next();
				ArrayList<ElementLoad> elList = eamap.get(elm);
				ListIterator<ElementLoad> elIter = elList.listIterator();
				ArrayList<ElementLoad> elAreaList = new ArrayList<ElementLoad>();
				while (elIter.hasNext()) {
					ElementAreaLoad el = new ElementAreaLoad(elIter.next());
					el.scale(lcase.getValue(time));
					elAreaList.add(el);
				}
				elm.getElementValues().put(Element.AREA_DUAL_VARIABLE, elAreaList);
			}


		}

	}

	/** {@inheritDoc}. */
	public void setLoading(LoadCase lcase) {
		setLoading(lcase, 0.0);
	}

	/** {@inheritDoc} */
	public void setLoading(LoadCase lcase, double time) {

		this.initLoading();

		//Setting element line loads
		HashMap<Element, ArrayList<ElementLoad>> elmap = this.getModel().getLoading(lcase.getLabel()).getElmLineLoads();
		Set<Element> elmLineKeys = elmap.keySet();
		Iterator<Element> elmLineIter = elmLineKeys.iterator();
		while (elmLineIter.hasNext()) {
			Element elm = elmLineIter.next();
			ArrayList<ElementLoad> elList = elmap.get(elm);
			ListIterator<ElementLoad> elIter = elList.listIterator();
			ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
			while (elIter.hasNext()) {
				ElementLineLoad el = new ElementLineLoad(elIter.next());
				//el.setShape(this.getLineLoadFunction(el.getNumberOfLoads()));
				el.scale(lcase.getValue(time));
				elLineList.add(el);
			}
			elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
		}

		//Setting element area loads
		HashMap<Element, ArrayList<ElementLoad>> eamap = this.getModel().getLoading(lcase.getLabel()).getElmAreaLoads();
		Set<Element> elmAreaKeys = eamap.keySet();
		Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
		while (elmAreaIter.hasNext()) {
			Element elm = elmAreaIter.next();
			ArrayList<ElementLoad> elList = eamap.get(elm);
			ListIterator<ElementLoad> elIter = elList.listIterator();
			ArrayList<ElementLoad> elAreaList = new ArrayList<ElementLoad>();
			while (elIter.hasNext()) {
				ElementAreaLoad el = new ElementAreaLoad(elIter.next());
				//el.setShape(this.getAreaLoadFunction(el.getNumberOfLoads()));
				el.scale(lcase.getValue(time));
				elAreaList.add(el);
			}
			elm.getElementValues().put(Element.AREA_DUAL_VARIABLE, elAreaList);
		}

	}

	/** {@inheritDoc} */
	public void initLoading() {
		Iterator<Node> iterator = this.getModel().getNodesList().iterator();
		while (iterator.hasNext()) {
			Node node = iterator.next();
			DoublePointValues dualVar = new DoublePointValues();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				dualVar.addPointValue(0.0);
			}
			node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
		}

		Iterator<Element> iteratorElm = this.getModel().getElementsList().iterator();
		while (iteratorElm.hasNext()) {
			Element elm = iteratorElm.next();
			elm.getElementValues().remove(Element.POINT_DUAL_VARIABLE);
			elm.getElementValues().remove(Element.LINE_DUAL_VARIABLE);
			elm.getElementValues().remove(Element.AREA_DUAL_VARIABLE);
		}
	}

}
