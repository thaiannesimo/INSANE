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
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.DirectCPVDiagonalTerms;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.DiagonalTerms;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.IndirectCPVDiagonalTerms;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.SelfRegularDiagonalTerms;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.DirectCPVBem;
import br.ufmg.dees.insane.model.bemModel.problemDriver.IndirectCPVBem;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegularBem;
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
public class BemAssembler implements Assembler {

	/**The BemModel of this Assembler.*/
	private BemModel bemModel;	

	/** Represents the matrix Cuu in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the UNKNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes.
	 * */

	private IMatrix mCuu;

	/** Represents the matrix Cup in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the KNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes.
	 * */

	private IMatrix mCup;

	/** Represents the matrix Cuu in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the UNKNOWN state variable and dual variable at the boundary of the model
	 * for the domain (internal) nodes.
	 * */

	private IMatrix mCpu;

	/** Represents the matrix Cup in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the KNOWN state variable and dual variable at the boundary of the model
	 * for the domain (internal) nodes.
	 * */

	private IMatrix mCpp;

	/** TEMPORARY - Holds the equations numbers of vXu.	
	 * */
	private IVector vXuEquations;

	/** Represents the vector Xu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. May hold the values of the UNKNOWN boundary values after the solution
	 * of this assembler for the state variable and dual variable at the boundary of the model.
	 * */

	private IVector vXu;

	/** Represents the vector Xp in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the KNOWN boundary values of this assembler for
	 * the state variable and dual variable at the boundary of the model.
	 * */
	private IVector vXp;

	/** Represents the vector Ep in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the KNOWN boundary coefficients * values of this assembler for
	 * the self-regular integral term for boundary collocation points.
	 * */
	private IVector vEp;

	/** Represents the vector Eu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. Currently holds nothing.
	 * */
	private IVector vEu;

	/** Represents the vector Np in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Currently holds nothing. */
	private IVector vNp;

	/** Represents the vector Nu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. Holds the evaluated displacements at internal nodes. */
	private IVector vNu;	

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
		return vNp;
	}
	/** {@inheritDoc}. */
	public void setNp(IVector vNp) {
		this.vNp = vNp;
	}


	/** {@inheritDoc}. */
	public IVector getNu() {
		return vNu;
	}

	/** This method sets up the assembler Nu vector and also sets up:
	 - the calculated internal displacements values in the correspondent internal NODE'S map with the key "STATE VARIABLE".
	 @param vNu The vector vNu. 
	 */

	public void setNu(IVector vNu) {
		this.vNu = vNu;
	}


	/** {@inheritDoc} */
	public IVector getEp() {
		return vEp;
	}
	/** {@inheritDoc}. */
	public void setEp(IVector vEp) {
		this.vEp = vEp;
	}

	/** {@inheritDoc} */
	public IVector getEu() {
		return vEu;
	}
	/** {@inheritDoc}. */
	public void setEu(IVector vEu) {
		this.vEu = vEu;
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

	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {
		String variable = ((BemProblemDriver) bemModel.getProblemDriver()).getSecondBIEVariableLabel();
		bemModel.setBoundarySolutionOnNodes(vXu);		
		bemModel.setInternalDisplacementSolutionOnNodes(evaluateInternalDisplacements());
		bemModel.setSecondVariableSolutionOnNodes(evaluateSecondBIE(), variable);
		evaluateSecondBIE();		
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

				IVector localVector = evaluateNodalDisplacement(ccp);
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
	public IVector evaluateNodalDisplacement(BemNode ccp) {

		int iDoF = ccp.getNumberOfDegreesOfFreedom();
		int iDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();					

		IVector vInternalDisplacements = new IVector(iDoF);

		BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);

		//----------------------------------------------------------------------------------
		// CLASSIC AND SELF-REG FORMULATION TERMS
		//----------------------------------------------------------------------------------		

		ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
		while (elementslist.hasNext()) {
			Element element = elementslist.next();

			if (element instanceof BemBoundaryElement) {
				BemBoundaryElement bemElement = (BemBoundaryElement) element;							
				int elementNodes = bemElement.getIncidence().size();

				// integration matrices
				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				bemElement.getFirstBIECoefficients(ccp, coefficients);
				IMatrix mUij = coefficients.get(BemBoundaryElement.FIRST_BIE_FIRST_KERNEL);
				IMatrix mTij = coefficients.get(BemBoundaryElement.FIRST_BIE_SECOND_KERNEL);

				// EVALUATION OF - Uk(Q) Tik(p,Q) + Tk(Q) Uik(p,Q) INTEGRAL TERMS
				for (int i = 0; i < iDoF; i++) {
					for (int j = 0; j < elementNodes; j++) {
						ElementNode cen = bemElement.getIncidence().get(j);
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

				diagonalTerms.contributionForInternalDisplacementsSelfRegular(vInternalDisplacements, ccp, nearestBoundaryNode, coefficients);				

			}

			if (element instanceof BemDomainCell) {
				BemDomainCell bemCell = (BemDomainCell) element;							
				int nCellNodes = bemCell.getIncidence().size();

				// integration matrix

				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				bemCell.getFirstBIECoefficients(ccp, coefficients);
				IMatrix mEijk = coefficients.get(BemDomainCell.FIRST_BIE_THIRD_KERNEL);				

				// EVALUATION OF + Sojk(Q) Eijk(p,Q) INTEGRAL TERM
				for (int i = 0; i < iDoF; i++) {
					for (int j = 0; j < nCellNodes; j++) {
						ElementNode ccn = bemCell.getIncidence().get(j);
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

		diagonalTerms.contributionForInternalDisplacementsSelfRegularFreeTerm(vInternalDisplacements, nearestBoundaryNode);		

		return vInternalDisplacements;

	}

	/** Evaluate the requested variable at all nodes.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIE() {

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
		//System.out.println(variable + " evaluated in " + Float.toString(seconds) + " seconds.\n");

		return globalVector;

	}

	/** Evaluate the requested variable at given node.
	 * @param ccp A node.
	 * @return A vector with the requested variable evaluated.*/
	public IVector evaluateSecondBIEForGivenNode(BemNode ccp) {

		BemAnalysisModel am = (BemAnalysisModel) bemModel.getGlobalAnalysisModel();		
		int iDoF = am.getDOFLabels().getSize();		
		int iDIV = am.getNumberOfDualInternalVariables();

		IVector nodalValue = new IVector(iDIV);

		IMatrix mFijkl = ((BemProblemDriver) bemModel.getProblemDriver()).getFundamentalSolution().getSecondBIEFreeTerm(((BemProblemDriver) bemModel.getProblemDriver()).getSecondBIEFreeTerm(), ccp.getDgn().getMaterial().getMaterialValues());

		// -----------------------------------------
		// self-regular and stress recovery BIEs needed information
		// -----------------------------------------

		BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);
		ArrayList<BemBoundaryElement> nbnElements = getBoundaryNodeElements(nearestBoundaryNode);

		HashMap<String, IVector> boundaryNormal = new HashMap<String, IVector>();
		IVector vNormal = new IVector(iDoF);
		HashMap<String, IMatrix> nodalDisplacementGradient = new HashMap<String, IMatrix>();
		IMatrix mUkm = new IMatrix(iDoF, iDoF);		
		for (int i = 0; i < nbnElements.size(); i++) {

			BemBoundaryElement be = nbnElements.get(i);
			String eLabel = be.getLabel();

			boundaryNormal.put(eLabel, be.getNodeNormal(nearestBoundaryNode));				
			vNormal.add(boundaryNormal.get(eLabel));

			nodalDisplacementGradient.put(eLabel, be.getDisplacementGradient(nearestBoundaryNode));
			mUkm.add(nodalDisplacementGradient.get(eLabel));


		}

		vNormal.scale(1.0 / vNormal.norm());			
		boundaryNormal.put("AVERAGE", vNormal);
		mUkm.scale(1.0 / nbnElements.size());
		nodalDisplacementGradient.put("AVERAGE", mUkm);

		// auxiliary material constants (find a better place to put - now elasticity specific)
		Degeneration degeneration = nbnElements.get(0).getDegenerations().listIterator().next();
		HashMap<String, Double> matValues = degeneration.getMaterial().getMaterialValues();
		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG	= dE / (2.0 * (1.0 + dNu));	
		double dmc = (2.0 * dG * dNu) / (1.0 - 2.0 * dNu);	

		//-----------------------------------------------------------------------------------
		// ----------------------------------------------------------------------------------
		// RECOVERY FORMULATION TERMS
		// ----------------------------------------------------------------------------------
		//-----------------------------------------------------------------------------------	

		IVector recovered  = new IVector(iDIV);

		IMatrix mTikm = ((BemProblemDriver) bemModel.getProblemDriver()).getDisplacementGradientReducedSecondBIEVariableRelationMatrix(ccp, am);
		for (int i = 0; i < iDIV; i++) {
			for (int k = 0; k < iDoF; k++) {
				for (int m = 0; m < iDoF; m++) {
					recovered.addElement(i, mTikm.getElement(iDoF * i + k, m) * mUkm.getElement(k, m));
				}
			}
		}

		//-----------------------------------------------------------------------------------

		IVector classic = new IVector(iDIV);
		IVector selfreg = new IVector(iDIV);

		for (int i = 0; i < iDIV; i++) {

			ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
			while (elementslist.hasNext()) {
				Element element = elementslist.next();

				if (element instanceof BemBoundaryElement) {
					BemBoundaryElement bemElement = (BemBoundaryElement) element;
					String eLabel = bemElement.getLabel();
					int elementNodes = bemElement.getIncidence().size();

					// integration matrices
					HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
					bemElement.getSecondBIECoefficients(ccp, coefficients);
					IMatrix mSij = coefficients.get(BemBoundaryElement.SECOND_BIE_SECOND_KERNEL);
					IMatrix mDij = coefficients.get(BemBoundaryElement.SECOND_BIE_FIRST_KERNEL);
					IMatrix mSijSR = coefficients.get(BemBoundaryElement.SR_SECOND_BIE_SECOND_KERNEL);
					IMatrix mxSijSR = coefficients.get(BemBoundaryElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL);
					IMatrix mnDijSR = coefficients.get(BemBoundaryElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL);

					//----------------------------------------------------------------------------------
					//----------------------------------------------------------------------------------
					// CLASSIC FORMULATION TERMS - BOUNDARY
					//----------------------------------------------------------------------------------
					//----------------------------------------------------------------------------------

					// EVALUATION OF - Uk(Q) Sik(p,Q) + Tk(Q) Dik(p,Q) INTEGRAL TERMS
					for (int j = 0; j < elementNodes; j++) {

						// cen = current element node
						ElementNode cen = bemElement.getIncidence().get(j);
						int cenDoF = cen.getNumberOfDegreesOfFreedom();						

						for (int k = 0; k < cenDoF; k++) {

							double du =  cen.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
							double dSik = mSij.getElement(i, (cenDoF * j) + k);
							double dt =  cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(k);
							double dDik = mDij.getElement(i, (cenDoF * j) + k);
							classic.addElement(i, -du * dSik + dt * dDik);

						}
					}

					//----------------------------------------------------------------------------------
					//----------------------------------------------------------------------------------
					// SELF-REGULAR FORMULATION TERMS
					//----------------------------------------------------------------------------------
					//----------------------------------------------------------------------------------

					boolean currentElement = false;
					for (int j = 0; j < nbnElements.size(); j++) {
						BemBoundaryElement be = nbnElements.get(j);
						if (be.getLabel().equals(eLabel)) {
							mUkm = nodalDisplacementGradient.get(eLabel);
							currentElement = true;							
						} else {
							if (!currentElement) {
								mUkm = nodalDisplacementGradient.get("AVERAGE");
							}
						}
					}

					for (int k = 0; k < iDoF; k++) {				

						double dSikSR = mSijSR.getElement(i, k);

						// EVALUATION OF + Uk(P) SikSR(p,Q) INTEGRAL TERM													
						double duPk = nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
						selfreg.addElement(i, duPk * dSikSR);

						// EVALUATION OF - Uk,m(P) Xm(P) SikSR(p,Q) INTEGRAL TERM
						for (int m = 0; m < iDoF; m++) {
							double dukm = mUkm.getElement(k, m);
							double dxPm = nearestBoundaryNode.getPoint().getCoords()[m];						
							selfreg.addElement(i, -dukm * dxPm * dSikSR);
						}

						// EVALUATION OF + Uk,m(P) Xm(Q) SikSR(p,Q) INTEGRAL TERM
						for (int m = 0; m < iDoF; m++) {
							double dukm = mUkm.getElement(k, m);
							double dxSijSR = mxSijSR.getElement(i, iDoF * m + k);
							selfreg.addElement(i, dukm * dxSijSR);
						}

						// EVALUATION OF - G (Um,k(P) + Uk,m(P)) Nm(Q) DikSR(p,Q) INTEGRAL TERMS
						// EVALUATION OF - dmc Ul,l(P) Dmk Nm(Q) DikSR(p,Q) INTEGRAL TERMS
						for (int m = 0; m < iDoF; m++) {
							double dumk = mUkm.getElement(m, k);
							double dukm = mUkm.getElement(k, m);
							double dnDijSR = mnDijSR.getElement(i, iDoF * m + k);

							selfreg.addElement(i, -dG * (dumk + dukm) * dnDijSR);								
							if (m == k) { 
								for (int l = 0; l < iDoF; l++) {									
									double dull =  mUkm.getElement(l, l);
									selfreg.addElement(i, -dmc * dull * dnDijSR);									
								}
							}								
						}
					}						
				}



				if (element instanceof BemDomainCell) {
					BemDomainCell bemCell = (BemDomainCell) element;
					int nCellNodes = bemCell.getIncidence().size();				

					// integration matrix
					HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
					bemCell.getSecondBIECoefficients(ccp, coefficients);
					IMatrix mWijkl = coefficients.get(BemDomainCell.SECOND_BIE_THIRD_KERNEL);	

					//----------------------------------------------------------------------------------
					// CLASSIC FORMULATION TERMS - DOMAIN
					//----------------------------------------------------------------------------------

					for (int j = 0; j < nCellNodes; j++) {
						// ccn = current cell node
						ElementNode ccn = bemCell.getIncidence().get(j);
						IVector ccnNodalResidualDualInternalVariables = (IVector) ((BemNode) ccn.getNode()).getDgn().getRepresentation().getPreviousVariables("INITIALFIELD");
						for (int k = 0; k < iDIV; k++) {
							double ds = ccnNodalResidualDualInternalVariables.getElement(k);
							double dWijkl = mWijkl.getElement(i, (iDIV * j) + k);
							classic.addElement(i, ds * dWijkl);
						}
					}
				}

			}

			for (int k = 0; k < iDIV; k++) {
				double ds = ((IVector) ccp.getDgn().getRepresentation().getPreviousVariables("INITIALFIELD")).getElement(k);					
				double dFijkl = mFijkl.getElement(i, k);
				classic.addElement(i, ds * dFijkl);
			}

		}

		nodalValue.add(recovered);
		nodalValue.add(classic);			
		nodalValue.add(selfreg);

		return nodalValue;

	}

	/** Evaluate the requested variable at all nodes.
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

			if (!ccp.isInternal()) { localVector = evaluateSecondBIEforBoundaryNodeviaLocalRecovery(ccp); }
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
	public IVector evaluateSecondBIEforBoundaryNodeviaLocalRecovery(BemNode ccp) {

		BemAnalysisModel am = (BemAnalysisModel) bemModel.getGlobalAnalysisModel();		
		int iDoF = am.getDOFLabels().getSize();		
		int iDIV = am.getNumberOfDualInternalVariables();

		IVector nodalValue = new IVector(iDIV);

		ArrayList<BemBoundaryElement> nbnElements = getBoundaryNodeElements(ccp);

		HashMap<String, IMatrix> nodalDisplacementGradient = new HashMap<String, IMatrix>();
		IMatrix mUkm = new IMatrix(iDoF, iDoF);		
		for (int i = 0; i < nbnElements.size(); i++) {

			BemBoundaryElement be = nbnElements.get(i);
			String eLabel = be.getLabel();

			nodalDisplacementGradient.put(eLabel, be.getDisplacementGradient(ccp));
			mUkm.add(nodalDisplacementGradient.get(eLabel));

		}

		mUkm.scale(1.0 / nbnElements.size());
		nodalDisplacementGradient.put("AVERAGE", mUkm);

		IVector recovered  = new IVector(iDIV);

		IMatrix mTikm = ((BemProblemDriver) bemModel.getProblemDriver()).getDisplacementGradientReducedSecondBIEVariableRelationMatrix(ccp, am);
		for (int i = 0; i < iDIV; i++) {
			for (int k = 0; k < iDoF; k++) {
				for (int m = 0; m < iDoF; m++) {
					recovered.addElement(i, mTikm.getElement(iDoF * i + k, m) * mUkm.getElement(k, m));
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
		ElementNode elmnode;
		Element element;
		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
		while (elements.hasNext()) {

			element = elements.next();

			if (element instanceof BemBoundaryElement) {

				BemBoundaryElement bemElement = (BemBoundaryElement) element;

				for (int i = 0; i < bemElement.getIncidence().size(); i++) {

					elmnode = bemElement.getIncidence().get(i);
					node = (BemNode) elmnode.getNode();

					for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {

						if (elmnode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {

							double dt = 0;

							if (bemElement.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE))	{
								@SuppressWarnings("unchecked")
								ElementLoad eload = ((ArrayList<ElementLoad>) bemElement.getElementValues().get(Element.LINE_DUAL_VARIABLE)).get(0);
								PointLoad pload = eload.getPointLoadsList().get(i);
								dt = pload.getLoad(j);
							}
							if (bemElement.getElementValues().containsKey(Element.AREA_DUAL_VARIABLE))	{
								@SuppressWarnings("unchecked")
								ElementLoad eload = ((ArrayList<ElementLoad>) bemElement.getElementValues().get(Element.AREA_DUAL_VARIABLE)).get(0);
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
			}

			// find a better way to add initial/residual stresses to the vector vXp;
			if (element instanceof BemDomainCell) {

				BemDomainCell bemCell = (BemDomainCell) element;
				int cellNodes = bemCell.getIncidence().size();
				int iDIV = bemCell.getAnalysisModel().getNumberOfDualInternalVariables();

				for (int i = 0; i < cellNodes; i++) {
					elmnode = bemCell.getIncidence().get(i);
					node = (BemNode) elmnode.getNode();

					IVector nodalResidualDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("INITIALFIELD");

					for (int j = 0; j < iDIV; j++) {

						double dsigma = nodalResidualDualInternalVariables.getElement(j);
						int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
						vXp.setElement(tempRow - 1, dsigma);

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

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			// ccp = current collocation point
			BemNode ccp = (BemNode) nodeslist.next();


			// allocating displacement BIE coefficients
			if (!ccp.isInternal()) {

				//long startTimeCP;
				//long endTimeCP;
				//float secondsCP;
				//startTimeCP = System.currentTimeMillis();

				ArrayList<BemBoundaryElement> nbnElements = this.getBoundaryNodeElements(ccp);
				int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
				ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

				diagonalTerms.contributionForBoundaryDiagonalClassicalFreeTerm(mCuu, mCup, ccp, nbnElements);

				ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
				while (elementslist.hasNext()) {				

					Element element = elementslist.next();

					if (element instanceof BemBoundaryElement) {

						BemBoundaryElement bemElement = (BemBoundaryElement) element;			

						int elementNodes = bemElement.getIncidence().size();
						int iDoFPerElemNode = bemElement.getNode(0).getNumberOfDegreesOfFreedom();

						HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
						bemElement.getFirstBIECoefficients(ccp, coefficients);
						IMatrix mUij = coefficients.get(BemBoundaryElement.FIRST_BIE_FIRST_KERNEL);
						IMatrix mTij = coefficients.get(BemBoundaryElement.FIRST_BIE_SECOND_KERNEL);

						for (int i = 0; i < elementNodes; i++) {

							// cen = current element node
							ElementNode cen = bemElement.getIncidence().get(i);
							int cenDoF = cen.getNumberOfDegreesOfFreedom();
							ArrayList<Integer> cenEquations = cen.getNodeValues(Node.EQUATIONS).getIntPointValue();
							ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

							for (int j = 0; j < cenDoF; j++) {

								for (int k = 0; k < ccpDoF; k++) {

									// -------------------------------------------------------------
									// checking node i if it is restrained in the j direction.
									// -------------------------------------------------------------
									if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
										// >> DISPLACEMENT PRESCRIBED
										double coefficient = mTij.getElement(k, iDoFPerElemNode * i + j);
										mCup.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(j) - 1, coefficient);
									} else {
										// >> DISPLACEMENT NOT PRESCRIBED
										double coefficient = mTij.getElement(k, iDoFPerElemNode * i + j);
										mCuu.addElement(ccpEquations.get(k) - 1, cenEquations.get(j) - 1, coefficient);
									}

									// -------------------------------------------------------------------------------
									// checking element node if it has tractions prescribed in direction j.
									// -------------------------------------------------------------------------------
									if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {
										// >> TRACTION PRESCRIBED						
										double coefficient = mUij.getElement(k, iDoFPerElemNode * i + j);
										mCup.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(j) - 1, -coefficient);
									} else {
										// >> TRACTION NOT PRESCRIBED					
										double coefficient = mUij.getElement(k, iDoFPerElemNode * i + j);
										mCuu.addElement(ccpEquations.get(k) - 1, cenEquations.get(j) - 1, -coefficient);
									}
								}
							}
						}						

						diagonalTerms.contributionForBoundaryDiagonalTerms(mCuu, mCup, ccp, bemElement, coefficients, nbnElements);

					}

					if (element instanceof BemDomainCell) {

						BemDomainCell bemCell = (BemDomainCell) element;
						int cellNodes = bemCell.getIncidence().size();
						int iDIV = bemCell.getAnalysisModel().getNumberOfDualInternalVariables();

						HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
						bemCell.getFirstBIECoefficients(ccp, coefficients);
						IMatrix mEijk = coefficients.get(BemDomainCell.FIRST_BIE_THIRD_KERNEL);

						for (int i = 0; i < cellNodes; i++) {

							// ccn = current cell node
							ElementNode ccn = bemCell.getIncidence().get(i);
							ArrayList<Integer> ccnExpEquations = ccn.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

							for (int j = 0; j < iDIV; j++) {
								for (int k = 0; k < ccpDoF; k++) {

									int tempRow = k;
									int tempColumn = iDIV * i + j;
									double coefficient = mEijk.getElement(tempRow, tempColumn);

									tempRow = ccpEquations.get(k) - 1;
									tempColumn = ccnExpEquations.get(j) - 1;
									mCup.addElement(tempRow, tempColumn, -coefficient);

								}
							}
						}				
					}
				}

				//endTimeCP = System.currentTimeMillis();
				//secondsCP = (endTimeCP - startTimeCP) / 1000F;			
				//System.out.println("CP: " + ccp.getLabel() + " [" + Float.toString(secondsCP) + " seconds]");

			}
		}

		//endTime = System.currentTimeMillis();
		//seconds = (endTime - startTime) / 1000F;
		//System.out.println("Assembled in " + Float.toString(seconds) + " seconds.\n");

	}

	/** {@inheritDoc}. */
	public void init() {

		if (bemModel.getProblemDriver() instanceof SelfRegularBem) { diagonalTerms = new SelfRegularDiagonalTerms(); }
		if (bemModel.getProblemDriver() instanceof DirectCPVBem) { diagonalTerms = new DirectCPVDiagonalTerms(); }
		if (bemModel.getProblemDriver() instanceof IndirectCPVBem) { diagonalTerms = new IndirectCPVDiagonalTerms(); }

		bemModel.init();		
		numberEquations();
		assembleMatrices();
	}

	/** {@inheritDoc} */
	public void numberEquations() {

		BemNode node;
		ElementNode elmnode;
		Element element;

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

			element = elements.next();

			if (element instanceof BemBoundaryElement) {

				for (int i = 0; i < element.getIncidence().size(); i++) {
					elmnode = element.getIncidence().get(i);
					for (int j = 0; j < elmnode.getNumberOfDegreesOfFreedom(); j++) {
						nunExpEqBoundaryElementNodes++;					
						elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqBoundaryElementNodes);
					}
				}
			}

			if (element instanceof BemDomainCell) {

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

		IMatrix mCpu = new IMatrix(nunEqInternalNodes, nunEqBoundaryNodes);		
		setCpu(mCpu);	

		IMatrix mCpp = new IMatrix(nunEqInternalNodes, nunExpEqBoundaryElementNodes);		
		setCpp(mCpp);

		IVector vXu = new IVector(nunEqBoundaryNodes);		
		//temporary method to avoid unneeded loop.
		zeroXu(vXu);

		IVector vXp = new IVector(nunExpEqBoundaryElementNodes);		
		setXp(vXp);

		IVector vNp = new IVector(nunEqBoundaryNodes);		
		setNp(vNp);

		IVector vNu = new IVector(nunEqInternalNodes);		
		setNu(vNu);

		IVector vEp = new IVector(nunEqBoundaryNodes);		
		setEp(vEp);

		IVector vEu = new IVector(nunEqInternalNodes);		
		setEu(vEu);

		this.setSizeOfXu(nunEqBoundaryNodes);
		this.setiSizeEqBoundaryDoF(nunEqBoundaryNodes);
		this.setiSizeEqInternalDoF(nunEqInternalNodes);
		this.setSizeOfXp(nunExpEqBoundaryElementNodes);

	}

	/** {@inheritDoc} */

	public void initEquations() {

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

	public ArrayList<BemBoundaryElement> getBoundaryNodeElements(BemNode boundaryNode) {

		ArrayList<BemBoundaryElement> bes = new ArrayList<BemBoundaryElement>();

		ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
		while (elementslist.hasNext()) {

			Element element = elementslist.next();

			if (element instanceof BemBoundaryElement) {

				BemBoundaryElement bemElement = (BemBoundaryElement) element;

				if (bemElement.containNode(boundaryNode)) {
					bes.add(bemElement);
				}
			}
		}
		return bes;
	}

	/** {@inheritDoc}. */
	public void update() throws Exception {
		this.bemModel.update();		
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
