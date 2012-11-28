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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/** A class representing an implicit assembler for a getModel().
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011 */
public class BemImplicit extends BemAssembler {

	/** Represents the matrix Nx in the equation: {X} = [Nx]{y} + [Mx]{So}, derived from the state variable boundary integral equation. */
	private IMatrix mNx;

	/** Represents the matrix Mx in the equation: {X} = [Nx]{y} + [Mx]{So}, derived from the state variable boundary integral equation. */
	private IMatrix mMx;

	/** Represents the matrix Nid in the equation: {iD} = [Nid]{y} + [Mid]{So}, derived from the state variable boundary integral equation. */
	private IMatrix mNui;

	/** Represents the matrix Mid in the equation: {iD} = [Nid]{y} + [Mid]{So}, derived from the state variable boundary integral equation. */
	private IMatrix mMui;

	/** Represents the matrix Ns in the equation: {S} = [Ns]{y} + [Ms]{So}, derived from second boundary integral equation used for implicit formulation. */
	private IMatrix mNs;

	/** Represents the matrix Ms in the equation: {S} = [Ns]{y} + [Ms]{So}, derived from second boundary integral equation used for implicit formulation. */
	private IMatrix mMs;

	/** Represents the vector So in the previous (above) equations. */
	private IVector vSo;

	/** @return The matrix mNx.*/
	public IMatrix getmNx() { return mNx; }

	/** @return The matrix mMx.*/
	public IMatrix getmMx() { return mMx; }	

	/** @return The matrix mNui.*/
	public IMatrix getmNui() { return mNui; }

	/** @return The matrix mMui.*/
	public IMatrix getmMui() { return mMui; }

	/** @return The matrix mNs.*/
	public IMatrix getmNs() { return mNs; }

	/** @return The matrix mMs.*/
	public IMatrix getmMs() { return mMs; }

	/** @param mNx A matrix.*/
	public void setmNx(IMatrix mNx) { this.mNx = mNx; }

	/** @param mMx A matrix.*/
	public void setmMx(IMatrix mMx) { this.mMx = mMx; }

	/** @param mNui A matrix.*/
	public void setmNui(IMatrix mNui) { this.mNui = mNui; }

	/** @param mMui A matrix.*/
	public void setmMui(IMatrix mMui) { this.mMui = mMui; }

	/** @param mNs A matrix.*/
	public void setmNs(IMatrix mNs) { this.mNs = mNs; }

	/** @param mMs A matrix.*/
	public void setmMs(IMatrix mMs) { this.mMs = mMs; }

	/** @param vSo A vector.*/
	public void setvSo(IVector vSo) { this.vSo = vSo; }

	/** {@inheritDoc}. */
	public IMatrix getCuu() {

		BemModel model = ((BemModel) this.getModel());
		BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());
		String secondBIEvariable = pd.getSecondBIEVariableLabel();

		IMatrix mCuu = null;

		if (secondBIEvariable.equals(Degeneration.IVAR)) {
			mCuu = new IMatrix(getSizeOfXu(), getSizeOfXu());
			mCuu.setIdentity();
		}

		if (secondBIEvariable.equals(Degeneration.DIVAR)) {
			mCuu = getmC();
		}

		return mCuu;
	}

	/** {@inheritDoc}. */
	public IMatrix getCup() { return mNs; }


	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {

		BemModel model = ((BemModel) this.getModel());

		if ((this.vSo == null)) {
			model.setSecondVariableSolutionOnNodes(vXu, Degeneration.IVAR);
		} else {
			model.addIncrementalStrainSolutionToCM(vXu);
		}

	}	

	@Override
	public void evaluateVariables(double f) {

		BemModel model = ((BemModel) this.getModel());

		model.setBoundarySolutionOnNodes(evaluateSolutionVector(mNx, getXp().scale2(f), mMx, vSo));
		model.setInternalDisplacementSolutionOnNodes(evaluateSolutionVector(mNui, getXp().scale2(f), mMui, vSo));

		if (this.vSo == null) {
			model.evaluateThirdBIEUsingElasticRelationship(Degeneration.IVAR);
		}

	}

	/** Evaluate the result vector for the given matrix system.
	 * @param mN Matrix mN.
	 * @param vY Prescribed values.
	 * @param mM Matrix mM.
	 * @param vSo Prescribed values.
	 * @return A vector with the solution. */
	public IVector evaluateSolutionVector(IMatrix mN, IVector vY, IMatrix mM, IVector vSo) {

		IVector vSol = new IVector(mN.getNumRow());

		IVector p1 = new IVector(mN.getNumRow());
		p1.mul(mN, vY);
		vSol.add(p1);

		if (this.vSo != null) {
			IVector p2 = new IVector(mM.getNumRow());
			p2.mul(mM, vSo);
			vSol.add(p2);
		}

		return vSol;
	}

	/** For non-linear analysis.
	 * @return A IVector. */
	public IVector getXu() {

		IVector vXu = new IVector(getSizeOfXu());

		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive()) {

				IVector nodalEn = (IVector) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
				vXu.add2(nodalEn,  node.getNodeValues(Node.EQUATIONS).getIntPointValue().get(0) - 1);

			}
		}

		return vXu;

	}

	/** @return A IMatrix.
	 * @throws Exception */
	public IMatrix getIncrementalCuu() throws Exception {

		BemProblemDriver pd = ((BemProblemDriver) this.getModel().getProblemDriver());

		if (pd.getSecondBIEVariableLabel().equals(Degeneration.DIVAR)) {

			IMatrix mC = getmC();

			IMatrix mDSDE = getmdSde();

			IMatrix mMs = getmMs();

			IMatrix c = mC.sub2(mMs.mul2(mC.sub2(mDSDE)));

			return c.scale2(-1.0);

		} else if (pd.getSecondBIEVariableLabel().equals(Degeneration.IVAR)) {

			// strain 2ndBIE Mukherjee (22) (there with initial stress)

			IMatrix mC = getmC();

			IMatrix mDSDE = getmdSde();

			IMatrix mMs = getmMs();

			IMatrix mI = new IMatrix(getSizeOfXu(), getSizeOfXu());
			mI.setIdentity();

			IMatrix auxI = mC.sub2(mDSDE);

			IMatrix auxII = mMs.mul2(auxI);

			IMatrix c = auxII.sub2(mI);

			return c;

		}

		return null;

	}

	/** @return The matrix mdSde.of the tangent operator. 
	 * @throws Exception */
	public IMatrix getmdSde() throws Exception {

		IMatrix mdSde = new IMatrix(getSizeOfXu(), getSizeOfXu());
		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node;
			node = (BemNode) nodes.next();
			IMatrix nodaldSde = node.getDgn().mountCt();
			mdSde.add(nodaldSde, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return mdSde;
	}

	/** This method returns the assembler mE matrix (initial stiffness matrix).
	 * @return mE Matrix. */
	public IMatrix getmC() {

		IMatrix mC = new IMatrix(getSizeOfXu(), getSizeOfXu());
		BemNode node;
		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = (BemNode) nodes.next();
			IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(node.getDgn().getMaterial().getPs());
			mC.add(initialElastic, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return mC;

	}

	/**@return A IVector.
	 * @throws Exception */
	public IVector getFp() throws Exception {

		BemProblemDriver pd = ((BemProblemDriver) this.getModel().getProblemDriver());

		if (pd.getSecondBIEVariableLabel().equals(Degeneration.DIVAR)) {

			IMatrix mC = getmC();

			IVector vDEn = getDEn();

			IVector vSo = getSo();

			IMatrix mMs = getmMs();

			IVector fp = (mMs.mul(vSo)).add2(mC.mul(vDEn));

			fp.scale(-1.0);

			return fp;

		} else if (pd.getSecondBIEVariableLabel().equals(Degeneration.IVAR)) {

			// strain 2ndBIE Mukherjee (22) (there with initial stress)

			IVector vDEn = getDEn();

			IVector vSo = getSo();

			IMatrix mMs = getmMs();

			IVector fp = (mMs.mul(vSo)).add2(vDEn);

			fp.scale(-1.0);

			return fp;

		}

		return null;

	}

	/**@return A IVector.
	 * @throws Exception */
	public IVector getSo() throws Exception {

		IVector vSo = new IVector(getSizeOfXu());

		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive()) {

				// (* Attention! If the field value is not in the ElementNode map, the same field is searched in the BemNode map.
				// So mind to erased unwanted fields in the BemNode map. *)

				IVector nodalEnn = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
				IVector nodalEn = (IVector) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
				IVector nodalDEn = nodalEnn.sub2(nodalEn);

				IMatrix nodalC = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(node.getDgn().getMaterial().getPs());

				IVector nodalSnn = (IVector) node.getDgn().mountDualInternalVariableVector(nodalEnn);

				IVector nodalSn = ((BemAnalysisModel) getModel().getGlobalAnalysisModel()).reduceToVector((Tensor) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.STRESS_TENSOR));
				IVector nodalDSn = nodalSnn.sub2(nodalSn);

				IVector nodalSo = nodalDSn.sub2(nodalC.mul(nodalDEn));

				vSo.add2(nodalSo , node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);

				node.getDgn().getRepresentation().getPreviousVariables().put(Degeneration.DIVAR, nodalSnn);
				node.getDgn().getRepresentation().getPreviousVariables().put(Degeneration.IVAR, nodalEnn);

			}

		}

		this.vSo = vSo;

		return this.vSo;

	}

	/**@return A IVector. */
	public IVector getDEn() {
		IVector vDEn = new IVector(getSizeOfXu());
		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			IVector nodalEnn = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
			IVector nodalEn = (IVector) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
			IVector nodalDEn = nodalEnn.sub2(nodalEn);
			vDEn.add2(nodalDEn , node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return vDEn;
	}



	/** Assemble the matrix system. As:
	<p> [Adisp]{X} = [Bdisp]{Y} + [Qdisp]{So}
	<p> {Int.Disp} = [Aidisp]{X} + [Bidisp]{Y} + [Qidisp]{So}
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So} */
	public void assembleMatrices() {

		startFirstTimer();

		// -----------------------------------------------------------------------------------
		// (* Creating first level matrices [A, B and Q] for the implicit formulation. *)
		// -----------------------------------------------------------------------------------		

		IMatrix mAdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeEqBoundaryDoF());		
		IMatrix mBdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeExpEqElementNodes());		
		IMatrix mQdisp = new IMatrix(getiSizeEqBoundaryDoF(), getSizeOfXu());

		IMatrix mAidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeEqBoundaryDoF());				
		IMatrix mBidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeExpEqElementNodes());		
		IMatrix mQidisp = new IMatrix(getiSizeEqInternalDoF(), getSizeOfXu());

		IMatrix mAs = new IMatrix(getSizeOfXu(), getiSizeEqBoundaryDoF());
		IMatrix mBs = new IMatrix(getSizeOfXu(), getiSizeExpEqElementNodes());
		IMatrix mQs = new IMatrix(getSizeOfXu(), getSizeOfXu());

		BemModel model = ((BemModel) this.getModel());
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();

		ListIterator<Node> nodeslist = model.getNodesList().listIterator();
		while (nodeslist.hasNext()) {
			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());
				ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

				assembleFirstBIEFreeTermInMatrices(mAdisp, mBdisp, ccp, ccpElements);

				if (pd.getSecondBieChoice().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE_BIE)
						|| pd.getSecondBieChoice().equals(BemProblemDriver.INTERNAL_VARIABLE_BIE)
						|| ccp.isInternal()) {
					assembleSecondBIEFreeTermInMatrices(ccp, mBs, mQs);
				} else {
					assembleLocalrecoveryTermsForSecondBIEInMatrices(ccp, ccpElements, mAs, mBs, mQs);
				}

				ListIterator<Element> elementslist = model.getElementsList().listIterator();
				while (elementslist.hasNext()) {				
					BemElement element = (BemElement) elementslist.next();

					if (element.isActive()) {

						if (!ccp.isInternal()) {
							assembleFirstBIETermsInMatricesForBoundaryNodes(ccp, element, ccpElements, mAdisp, mBdisp, mQdisp);
						} else {
							assembleFirstBIETermsInMatricesForDomainNodes(ccp, element, ccpElements, mAidisp, mBidisp, mQidisp);
						}						

						if (pd.getSecondBieChoice().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE_BIE)
								|| pd.getSecondBieChoice().equals(BemProblemDriver.INTERNAL_VARIABLE_BIE)
								|| ccp.isInternal()) {
							assembleSecondBIETermsInMatrices(ccp, element, ccpElements, mAs, mBs, mQs);
						}
					}
				}

				endSecondTimer();
			}
		}

		endFirstTimer("Assembled in ");

		setmNsAndmMs(mAdisp, mBdisp, mQdisp, mAidisp, mBidisp, mQidisp, mAs, mBs, mQs);

	}



	/** Assemble the matrix system of the first BIE for the boundary nodes. As:
	<p> [Adisp]{X} = [Bdisp]{Y} + [Qdisp]{So}
	 * @param ccp Current collocation point.
	 * @param element Current integration element.
	 * @param ccpElements A list with all the boundary elements which share ccp.
	 * @param mAdisp A IMatrix.
	 * @param mBdisp A IMatrix.
	 * @param mQdisp A IMatrix. */
	public void assembleFirstBIETermsInMatricesForBoundaryNodes(BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements, IMatrix mAdisp, IMatrix mBdisp, IMatrix mQdisp) {


		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

		// (* 'nbn' = the nearest boundary node from 'ccp'. If 'ccp' is a boundary node, 'nbn' = 'ccp'. *)
		BemNode nbn = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
		ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nbn);

		if (!element.isInternal()) {

			// (* BOUNDARY CONTRIBUTION *)
			// (* Evaluating the boundary coefficients of the first and second integral equations. *)

			HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
			element.getFirstBIEBoundaryCoefficients(ccp, coefficients);

			getDiagonalTerms().contributionForDiagonalTermsImplicitBoundaryNodes((BemModel) getModel(), mAdisp, mBdisp, ccp, nbn, element, coefficients, nbnElements);

			IMatrix mUij = coefficients.get(BemElement.FIRST_BIE_FIRST_KERNEL);
			IMatrix mTij = coefficients.get(BemElement.FIRST_BIE_SECOND_KERNEL);

			for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {

				// (* 'cen' = current element node. *)
				ElementNode cen = element.getIncidence().get(alpha);

				ArrayList<Integer> cenEquations = cen.getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
				ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

				for (int k = 0; k < ccpEquations.size(); k++) {
					for (int r = 0; r < cenExpEquations.size(); r++) {

						// ----------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
						// ----------------------------------------------------------------------------------------------

						// >> (* DISPLACEMENT PRESCRIBED. *)
						if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
							mBdisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, -mTij.getElement(k, cenExpEquations.size() * alpha + r));
						}

						// >> (* DISPLACEMENT NOT PRESCRIBED. *)
						if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {							
							mAdisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, mTij.getElement(k, cenExpEquations.size() * alpha + r));
						}

						// --------------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
						// --------------------------------------------------------------------------------------------------

						// >> (* TRACTION PRESCRIBED. *)
						if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
								mBdisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mUij.getElement(k, cenExpEquations.size() * alpha + r));
							}
						}

						// >> (* TRACTION NOT PRESCRIBED. *)
						if (!cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							mAdisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, -mUij.getElement(k, cenExpEquations.size() * alpha + r));
						}
					}								
				}
			}

		} else {

			// (* DOMAIN CONTRIBUTION *)
			// (* Evaluating the domain coefficients of the first and second integral equations. *)

			element.setCurrentBIE(BemElement.FIRST_BIE_CONTRIBUTION);
			IMatrix mRijk = element.getInternalElementContribution(ccp);

			// ---------------------------------------------------------------------------------------------------------------
			// (* Adding contribution of internal elements which approximate prescribed conditions on the B matrices. *)
			// ---------------------------------------------------------------------------------------------------------------

			if (!element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

				for (int i = 0; i < element.getIncidence().size(); i++) {

					ElementNode cen = element.getIncidence().get(i);
					ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

					for (int r = 0; r < cenExpEquations.size(); r++) {

						for (int k = 0; k < ccpEquations.size(); k++) {
							mBdisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mRijk.getElement(k, cenExpEquations.size() * i + r));
						}
					}
				}
			}

			// ---------------------------------------------------------------------------------------------------------------
			// (* Adding contribution of internal elements which approximate a initial field on the Q matrices. *)
			// ---------------------------------------------------------------------------------------------------------------

			if (element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

				for (int i = 0; i < element.getIncidence().size(); i++) {

					ElementNode cen = element.getIncidence().get(i);
					ArrayList<Integer> cenDIVEquations = cen.getNodeValues(ElementNode.DIVEQUATIONS).getIntPointValue();

					for (int r = 0; r < cenDIVEquations.size(); r++) {

						for (int k = 0; k < ccpEquations.size(); k++) {
							mQdisp.addElement(ccpEquations.get(k) - 1, cenDIVEquations.get(r) - 1, -mRijk.getElement(k, cenDIVEquations.size() * i + r));
						}
					}
				}
			}

		}
	}

	/** Adds the contribution of the free term Cij to the matrix diagonal.
	 * @param mAdisp A IMatrix.
	 * @param mBdisp A IMatrix.
	 * @param ccp A BemNode.
	 * @param ccpElements An ArrayList with BemElements. */
	public void assembleFirstBIEFreeTermInMatrices(IMatrix mAdisp, IMatrix mBdisp, BemNode ccp, ArrayList<BemElement> ccpElements) {

		BemProblemDriver pd = ((BemProblemDriver) this.getModel().getProblemDriver());
		if (pd.getSecondBieChoice().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE_BIE)
				|| pd.getSecondBieChoice().equals(BemProblemDriver.INTERNAL_VARIABLE_BIE)) {
			getDiagonalTerms().contributionForBoundaryDiagonalClassicalFreeTermImplicit(mAdisp, mBdisp, ccp, ccpElements);
		}

	}


	/** Assemble the matrix system of the first BIE for the domain nodes. As:
	<p> {Int.Disp} = [Aidisp]{X} + [Bidisp]{Y} + [Qidisp]{So}
	 * @param ccp Current collocation point.
	 * @param element Current integration element.
	 * @param ccpElements A list with all the boundary elements which share ccp.
	 * @param mAidisp A IMatrix.
	 * @param mBidisp A IMatrix.
	 * @param mQidisp A IMatrix. */
	public void assembleFirstBIETermsInMatricesForDomainNodes(BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements, IMatrix mAidisp, IMatrix mBidisp, IMatrix mQidisp) {

		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();
		ArrayList<Integer> ccpDIVEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

		// (* 'nbn' = the nearest boundary node from 'ccp'. If 'ccp' is a boundary node, 'nbn' = 'ccp'. *)
		BemNode nbn = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
		ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nbn);

		if (!element.isInternal()) {

			// (* BOUNDARY CONTRIBUTION *)

			HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
			element.getFirstBIEBoundaryCoefficients(ccp, coefficients);

			getDiagonalTerms().contributionForDiagonalTermsImplicitInternalNodes((BemModel) getModel(), mAidisp, mBidisp, ccp, nbn, element, coefficients, nbnElements);

			IMatrix mUij = coefficients.get(BemElement.FIRST_BIE_FIRST_KERNEL);
			IMatrix mTij = coefficients.get(BemElement.FIRST_BIE_SECOND_KERNEL);

			for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {

				// (* 'cen' = current element node. *)
				ElementNode cen = element.getIncidence().get(alpha);

				ArrayList<Integer> cenEquations = cen.getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
				ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

				// (* The 'ccp' is a internal point. *)
				for (int k = 0; k < ccpEquations.size(); k++) {
					for (int r = 0; r < cenExpEquations.size(); r++) {

						// ----------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
						// ----------------------------------------------------------------------------------------------

						// >> (* DISPLACEMENT PRESCRIBED. *)
						if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
							mBidisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, -mTij.getElement(k, cenExpEquations.size() * alpha + r));
						}

						// >> (* DISPLACEMENT NOT PRESCRIBED. *)
						if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {							
							mAidisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, -mTij.getElement(k, cenExpEquations.size() * alpha + r));
						}

						// --------------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
						// --------------------------------------------------------------------------------------------------

						// >> (* TRACTION PRESCRIBED. *)
						if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
								mBidisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mUij.getElement(k, cenExpEquations.size() * alpha + r));
							}
						}

						// >> (* TRACTION NOT PRESCRIBED. *)
						if (!cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							mAidisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, mUij.getElement(k, cenExpEquations.size() * alpha + r));
						}
					}
				}
			}


		} else {

			// (* DOMAIN CONTRIBUTION *)

			element.setCurrentBIE(BemElement.FIRST_BIE_CONTRIBUTION);
			IMatrix mRijk = element.getInternalElementContribution(ccp);

			// ---------------------------------------------------------------------------------------------------------------
			// (* Adding contribution of internal elements which approximate prescribed conditions on the B matrices. *)
			// ---------------------------------------------------------------------------------------------------------------

			if (!element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

				for (int i = 0; i < element.getIncidence().size(); i++) {

					ElementNode cen = element.getIncidence().get(i);
					ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

					for (int r = 0; r < cenExpEquations.size(); r++) {

						for (int k = 0; k < ccpEquations.size(); k++) {
							mBidisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mRijk.getElement(k, cenExpEquations.size() * i + r));
						}
					}
				}
			}

			// ---------------------------------------------------------------------------------------------------------------
			// (* Adding contribution of internal elements which approximate a initial field on the Q matrices. *)
			// ---------------------------------------------------------------------------------------------------------------

			if (element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

				for (int i = 0; i < element.getIncidence().size(); i++) {

					for (int r = 0; r < ccpDIVEquations.size(); r++) {
						for (int k = 0; k < ccpEquations.size(); k++) {
							mQidisp.addElement(ccpEquations.get(k) - 1, ccpDIVEquations.get(r) - 1, mRijk.getElement(k, ccpDIVEquations.size() * i + r));
						}

					}
				}
			}

		}
	}

	/** Assemble the matrix system of the second BIE. As:
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
	 * @param ccp Current collocation point.
	 * @param element Current integration element.
	 * @param ccpElements A list with all the boundary elements which share ccp.
	 * @param mAs A IMatrix.
	 * @param mBs A IMatrix.
	 * @param mQs A IMatrix. */
	public void assembleSecondBIETermsInMatrices(BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements, IMatrix mAs, IMatrix mBs, IMatrix mQs) {

		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();
		ArrayList<Integer> ccpDIVEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

		// (* 'nbn' = the nearest boundary node from 'ccp'. If 'ccp' is a boundary node, 'nbn' = 'ccp'. *)
		BemNode nbn = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
		ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

		BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();
		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
		int ccpDIV = am.getNumberOfDualInternalVariables();

		// (* 'nbnElements' = a list with all the boundary elements which share nbn. *)
		ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nbn);

		// (* Referencing transformation matrices of the displacement gradient. See AnalysisModel classes. *)
		IMatrix mT = am.getDisplacementGradientTStressMatrix(ccp.getDgn().getMaterial().getMaterialValues());
		IMatrix mRecoveryT = ((BemProblemDriver) getModel().getProblemDriver()).getDisplacementGradientSecondBIETMatrix(nbn, am);


		if (!element.isInternal()) {

			// (* BOUNDARY CONTRIBUTION *)

			HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
			element.getSecondBIEBoundaryCoefficients(ccp, coefficients);

			IMatrix mSij = coefficients.get(BemElement.SECOND_BIE_SECOND_KERNEL);
			IMatrix mDij = coefficients.get(BemElement.SECOND_BIE_FIRST_KERNEL);
			IMatrix mS = coefficients.get(BemElement.SR_SECOND_BIE_SECOND_KERNEL);
			IMatrix mSX = coefficients.get(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL);
			IMatrix mDN = coefficients.get(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL);

			// (* 'sharenbn' = a boolean which informs if the element being integrated contains the 'nbn' ( = true) or not ( = false). *)
			boolean sharenbn = element.containNode(nbn);

			for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {

				// (* 'cen' = current element node. *)
				ElementNode cen = element.getIncidence().get(alpha);

				ArrayList<Integer> cenEquations = cen.getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
				ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

				// (* Allocating second integral equation boundary coefficients. *)
				// (* For boundary and internal collocation points. *)
				for (int i = 0; i < ccpDIVEquations.size(); i++) {
					for (int r = 0; r < cenExpEquations.size(); r++) {

						// ----------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
						// ----------------------------------------------------------------------------------------------


						// >> (* DISPLACEMENT PRESCRIBED. *)
						if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
							mBs.addElement(ccpDIVEquations.get(i) - 1, cenExpEquations.get(r) - 1, -mSij.getElement(i, cenExpEquations.size() * alpha + r));
						}

						// >> (* DISPLACEMENT NOT PRESCRIBED. *)
						if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {							
							mAs.addElement(ccpDIVEquations.get(i) - 1, cenEquations.get(r) - 1, -mSij.getElement(i, cenExpEquations.size() * alpha + r));
						}

						// --------------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
						// --------------------------------------------------------------------------------------------------

						// >> (* TRACTION PRESCRIBED. *)
						if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
								mBs.addElement(ccpDIVEquations.get(i) - 1, cenExpEquations.get(r) - 1, mDij.getElement(i, cenExpEquations.size() * alpha + r));
							}
						}

						// >> (* TRACTION NOT PRESCRIBED. *)
						if (!cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							mAs.addElement(ccpDIVEquations.get(i) - 1, cenEquations.get(r) - 1, mDij.getElement(i, cenExpEquations.size() * alpha + r));
						}
					}
				}
			}

			// (* Allocating second integral equation self-regular formulation boundary coefficients. *)
			// (* For boundary and internal collocation points. *)
			for (int r = 0; r < ccpEquations.size(); r++) {

				// ----------------------------------------------------------------------------------------------
				// (* Checking if the nearest boundary node is restrained in the "r" DOF direction. *)
				// ----------------------------------------------------------------------------------------------						
				if (nbn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
					// >> (* DISPLACEMENT PRESCRIBED. *)
					for (int t = 0; t < nbnElements.size(); t++) {
						ElementNode nearestBoundaryElementNode = nbnElements.get(t).getIncidence().get(nbnElements.get(t).whichNode(nbn));
						ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
						for (int i = 0; i < ccpDIVEquations.size(); i++) {
							mBs.addElement(ccpDIVEquations.get(i) - 1, nbnExpEquations.get(r) - 1, mS.getElement(i, r) / nbnElements.size());
						}
					}
				} else {
					// >> (* DISPLACEMENT NOT PRESCRIBED. *)
					for (int i = 0; i < ccpDIVEquations.size(); i++) {
						mAs.addElement(ccpDIVEquations.get(i) - 1, nbnEquations.get(r) - 1, mS.getElement(i, r));
					}
				}
			}				 

			// (* 'auxUkmNbnElements' = auxiliary list of elements which share the nearest boundary for the displacement gradient evaluation. *)

			ArrayList<BemElement> auxUkmNbnElements = new ArrayList<BemElement>();
			if (sharenbn) {
				auxUkmNbnElements.add(element);
			} else {
				auxUkmNbnElements = nbnElements;
			}

			// (* Allocating all second integral equation self-regular formulation displacement gradient related coefficients. *)
			// (* For boundary and internal collocation points. *) 
			// (* Loop on boundary elements which share regularizing point P. *)

			for (int nbes = 0; nbes < auxUkmNbnElements.size(); nbes++) {

				BemElement be = auxUkmNbnElements.get(nbes);										
				ElementNode nearestBoundaryElementNode = be.getIncidence().get(be.whichNode(nbn));						
				ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

				HashMap<String, IMatrix> displacementGradientMatrices = be.getDisplacementGradientMatrices(nbn);
				IMatrix mA = displacementGradientMatrices.get(BemElement.GRADIENT_A);
				IMatrix mB = displacementGradientMatrices.get(BemElement.GRADIENT_B);

				IMatrix mXP = am.getDisplacementGradientXMatrix(nbn.getPoint().getCoords());

				IMatrix mSXpA = (mS.mul2(mXP)).mul2(mA);
				IMatrix mSXxiA = mSX.mul2(mA);
				IMatrix mDNTA = (mDN.mul2(mT)).mul2(mA);
				IMatrix mRecoveryTA = mRecoveryT.mul2(mA);

				// (* Allocating second integral equation boundary coefficients. *)
				// (* For boundary and internal collocation points. *)
				for (int i = 0; i < ccpDIVEquations.size(); i++) {
					for (int r = 0; r < ccpDoF; r++) {

						double coefficient = mSXxiA.getElement(i, r) - mSXpA.getElement(i, r) - mDNTA.getElement(i, r);								
						coefficient = coefficient / auxUkmNbnElements.size();

						if (sharenbn) {	coefficient += mRecoveryTA.getElement(i, r) / nbnElements.size(); }

						// --------------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
						// --------------------------------------------------------------------------------------------------

						// >> (* TRACTION PRESCRIBED. *)
						if (nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							if (!nearestBoundaryElementNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
								mBs.addElement(ccpDIVEquations.get(i) - 1, nbnExpEquations.get(r) - 1, coefficient);
							}
						}

						// >> (* TRACTION NOT PRESCRIBED. *)
						if (!nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
							mAs.addElement(ccpDIVEquations.get(i) - 1, nbnEquations.get(r) - 1, coefficient);
						}
					}
				}

				for (int alpha = 0; alpha < be.getIncidence().size(); alpha++) {
					ElementNode nbenalpha = be.getIncidence().get(alpha);
					ArrayList<Integer> nbenalphaEqs = nbenalpha.getNodeValues(Node.EQUATIONS).getIntPointValue();
					ArrayList<Integer> nbenalphaExpEqs = nbenalpha.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

					IMatrix mBalpha = new IMatrix(ccpDoF * ccpDoF, ccpDoF);
					mB.copySubMatrix(0, alpha * ccpDoF, mBalpha.getNumRow(), mBalpha.getNumCol(), 0, 0, mBalpha);							

					IMatrix mSXpB = (mS.mul2(mXP)).mul2(mBalpha);
					IMatrix mSXxiB = mSX.mul2(mBalpha);
					IMatrix mDNTB = (mDN.mul2(mT)).mul2(mBalpha);
					IMatrix mRecoveryTB = mRecoveryT.mul2(mBalpha);

					// (* Allocating second integral equation boundary coefficients. *)
					// (* For boundary and internal collocation points. *)
					for (int i = 0; i < ccpDIV; i++) {
						for (int r = 0; r < ccpDoF; r++) {

							double coefficient = mSXxiB.getElement(i, r) - mSXpB.getElement(i, r) - mDNTB.getElement(i, r);									
							coefficient = coefficient / auxUkmNbnElements.size();

							if (sharenbn) { coefficient = coefficient + mRecoveryTB.getElement(i, r) / nbnElements.size(); }

							// ----------------------------------------------------------------------------------------------
							// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
							// ----------------------------------------------------------------------------------------------
							if (nbenalpha.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
								// >> (* DISPLACEMENT PRESCRIBED. *)
								mBs.addElement(ccpDIVEquations.get(i) - 1, nbenalphaExpEqs.get(r) - 1, coefficient);
							} else {
								// >> (* DISPLACEMENT NOT PRESCRIBED. *)
								mAs.addElement(ccpDIVEquations.get(i) - 1, nbenalphaEqs.get(r) - 1, coefficient);
							}
						}
					}
				}
			}

		} else {

			// (* DOMAIN CONTRIBUTION *)

			element.setCurrentBIE(BemElement.SECOND_BIE_CONTRIBUTION);
			IMatrix mVeijkl = element.getInternalElementContribution(ccp);

			// ---------------------------------------------------------------------------------------------------------------
			// (* Adding contribution of internal elements which approximate prescribed conditions on the B matrices. *)
			// ---------------------------------------------------------------------------------------------------------------

			if (!element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

				for (int i = 0; i < element.getIncidence().size(); i++) {

					ElementNode cen = element.getIncidence().get(i);
					ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

					for (int r = 0; r < cenExpEquations.size(); r++) {
						for (int k = 0; k < ccpDIVEquations.size(); k++) {
							mBs.addElement(ccpDIVEquations.get(k) - 1, cenExpEquations.get(r) - 1, mVeijkl.getElement(k, cenExpEquations.size() * i + r));								
						}
					}
				}
			}

			// ---------------------------------------------------------------------------------------------------------------
			// (* Adding contribution of internal elements which approximate a initial field on the Q matrices. *)
			// ---------------------------------------------------------------------------------------------------------------

			if (element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

				for (int i = 0; i < element.getIncidence().size(); i++) {

					for (int r = 0; r < ccpDIVEquations.size(); r++) {
						for (int k = 0; k < ccpDIVEquations.size(); k++) {
							mQs.addElement(ccpDIVEquations.get(k) - 1, ccpDIVEquations.get(r) - 1, mVeijkl.getElement(k, ccpDIVEquations.size() * i + r));								
						}
					}
				}
			}

		}

	}



	/** Assemble the matrix system of the second BIE. As:
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
	 * @param ccp Current collocation point.
	 * @param ccpElements A list with all the boundary elements which share ccp.
	 * @param mAs A IMatrix.
	 * @param mBs A IMatrix.
	 * @param mQs A IMatrix. */
	public void assembleLocalrecoveryTermsForSecondBIEInMatrices(BemNode ccp, ArrayList<BemElement> ccpElements, IMatrix mAs, IMatrix mBs, IMatrix mQs) {

		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();
		ArrayList<Integer> ccpDIVEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

		BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();
		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
		int ccpDIV = am.getNumberOfDualInternalVariables();

		// (* Referencing transformation matrices of the displacement gradient. See AnalysisModel classes. *)
		IMatrix mRecoveryT = ((BemProblemDriver) getModel().getProblemDriver()).getDisplacementGradientSecondBIETMatrix(ccp, am);

		for (int nbes = 0; nbes < ccpElements.size(); nbes++) {

			BemElement be = ccpElements.get(nbes);										
			ElementNode ccpElementNode = be.getIncidence().get(be.whichNode(ccp));						
			ArrayList<Integer> ccpExpEquations = ccpElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

			HashMap<String, IMatrix> displacementGradientMatrices = be.getDisplacementGradientMatrices(ccp);
			IMatrix mA = displacementGradientMatrices.get(BemElement.GRADIENT_A);
			IMatrix mB = displacementGradientMatrices.get(BemElement.GRADIENT_B);

			IMatrix mRecoveryTA = mRecoveryT.mul2(mA);

			// (* Allocating second integral equation boundary coefficients. *)
			// (* For boundary and internal collocation points. *)
			for (int i = 0; i < ccpDIVEquations.size(); i++) {
				for (int r = 0; r < ccpDoF; r++) {

					double coefficient = mRecoveryTA.getElement(i, r) / ccpElements.size();

					// --------------------------------------------------------------------------------------------------
					// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
					// --------------------------------------------------------------------------------------------------

					// >> (* TRACTION PRESCRIBED. *)
					if (ccpElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
						if (!ccpElementNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
							mBs.addElement(ccpDIVEquations.get(i) - 1, ccpExpEquations.get(r) - 1, coefficient);
						}
					}

					// >> (* TRACTION NOT PRESCRIBED. *)
					if (!ccpElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
						mAs.addElement(ccpDIVEquations.get(i) - 1, ccpEquations.get(r) - 1, coefficient);
					}
				}
			}

			for (int alpha = 0; alpha < be.getIncidence().size(); alpha++) {
				ElementNode nbenalpha = be.getIncidence().get(alpha);
				ArrayList<Integer> nbenalphaEqs = nbenalpha.getNodeValues(Node.EQUATIONS).getIntPointValue();
				ArrayList<Integer> nbenalphaExpEqs = nbenalpha.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

				IMatrix mBalpha = new IMatrix(ccpDoF * ccpDoF, ccpDoF);
				mB.copySubMatrix(0, alpha * ccpDoF, mBalpha.getNumRow(), mBalpha.getNumCol(), 0, 0, mBalpha);							

				IMatrix mRecoveryTB = mRecoveryT.mul2(mBalpha);

				// (* Allocating second integral equation boundary coefficients. *)
				// (* For boundary and internal collocation points. *)
				for (int i = 0; i < ccpDIV; i++) {
					for (int r = 0; r < ccpDoF; r++) {

						double coefficient = mRecoveryTB.getElement(i, r) / ccpElements.size();

						// ----------------------------------------------------------------------------------------------
						// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
						// ----------------------------------------------------------------------------------------------
						if (nbenalpha.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
							// >> (* DISPLACEMENT PRESCRIBED. *)
							mBs.addElement(ccpDIVEquations.get(i) - 1, nbenalphaExpEqs.get(r) - 1, coefficient);
						} else {
							// >> (* DISPLACEMENT NOT PRESCRIBED. *)
							mAs.addElement(ccpDIVEquations.get(i) - 1, nbenalphaEqs.get(r) - 1, coefficient);
						}
					}
				}
			}
		}

		// -------------------------------------------------------------
		// RECOVERY DUE PRESCRIBED FIELD
		// -------------------------------------------------------------

		IVector vNormal = new IVector(ccpDoF);
		for (int i = 0; i < ccpElements.size(); i++) {
			vNormal.add(ccpElements.get(i).getNodeNormal(ccp));
		}
		vNormal.scale(1.0 / vNormal.norm());

		ArrayList<BemElement> ccpDomainElements = ((BemModel) getModel()).getNodeInternalElements(ccp);
		for (int eln = 0; eln < ccpDomainElements.size(); eln++) {
			BemElement element = ccpDomainElements.get(eln);
			if (element.isActive()) {

				if (element.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || element.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

					IMatrix mCmn = element.getInternalElementContributionToRecoveryDueToInitialFieldTerms(ccp, vNormal);

					ElementNode ccpElementNode = element.getIncidence().get(element.whichNode(ccp));
					ArrayList<Integer> ccpExpEquations = ccpElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

					for (int r = 0; r < ccpExpEquations.size(); r++) {
						for (int k = 0; k < ccpDIVEquations.size(); k++) {
							mBs.addElement(ccpDIVEquations.get(k) - 1, ccpExpEquations.get(r) - 1, mCmn.getElement(k, r) / ccpDomainElements.size());								
						}
					}
				}


				if (element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

					IMatrix mCmn = element.getInternalElementContributionToRecoveryDueToInitialFieldTerms(ccp, vNormal);

					for (int r = 0; r < ccpDIVEquations.size(); r++) {
						for (int k = 0; k < ccpDIVEquations.size(); k++) {
							mQs.addElement(ccpDIVEquations.get(k) - 1, ccpDIVEquations.get(r) - 1, mCmn.getElement(k, r) / ccpDomainElements.size());								
						}
					}

				}
			}
		}

	}




	/** Assemble the matrix system of the second BIE. As:
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
	 * @param ccp Current collocation point.
	 * @param mBs A IMatrix.
	 * @param mQs A IMatrix. */
	public void assembleSecondBIEFreeTermInMatrices(BemNode ccp, IMatrix mBs, IMatrix mQs) {

		ArrayList<Integer> ccpDIVEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

		ArrayList<BemElement> cppInternalElements = ((BemModel) getModel()).getNodeInternalElements(ccp);
		for (int j = 0; j < cppInternalElements.size(); j++) {

			BemElement e = cppInternalElements.get(j);

			if (e.isActive()) {

				// -------------------------------------------------------------------------------------------------------------------------
				// (* Adding contribution of second integral equation free-term (when approximating stress or strain) on the B matrices. *)
				// -------------------------------------------------------------------------------------------------------------------------

				if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

					double aux = 0.0;
					if (ccp.isInternal()) { aux = 1.0; } else { aux = 0.5; }

					ElementNode cen = cppInternalElements.get(j).getIncidence().get(cppInternalElements.get(j).whichNode(ccp));
					ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

					FundamentalSolution fs = ((BemProblemDriver) getModel().getProblemDriver()).getFundamentalSolution();
					IMatrix mFreeTerm = fs.getSecondBIEFreeTerm(e.getInternalElementContributionFreeTermForSecondBIEKey(), ccp.getDgn().getMaterial().getMaterialValues());

					for (int i = 0; i < ccpDIVEquations.size(); i++) {
						for (int k = 0; k < cenExpEquations.size(); k++) {
							mBs.addElement(ccpDIVEquations.get(i) - 1, cenExpEquations.get(k) - 1, aux * mFreeTerm.getElement(i, k) / cppInternalElements.size());
						}
					}
				}


				// -------------------------------------------------------------------------------------------------------------------------
				// (* Adding contribution of second integral equation free-term (when approximating a initial field) on the B matrices. *)
				// -------------------------------------------------------------------------------------------------------------------------

				if (e.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

					double aux = 0.0;
					if (ccp.isInternal()) { aux = 1.0; } else { aux = 0.5; }

					ElementNode cen = cppInternalElements.get(j).getIncidence().get(cppInternalElements.get(j).whichNode(ccp));
					ArrayList<Integer> cenDIVEquations = cen.getNodeValues(ElementNode.DIVEQUATIONS).getIntPointValue();

					FundamentalSolution fs = ((BemProblemDriver) getModel().getProblemDriver()).getFundamentalSolution();
					IMatrix mFreeTerm = fs.getSecondBIEFreeTerm(e.getInternalElementContributionFreeTermForSecondBIEKey(), ccp.getDgn().getMaterial().getMaterialValues());

					for (int i = 0; i < ccpDIVEquations.size(); i++) {
						for (int k = 0; k < cenDIVEquations.size(); k++) {
							mQs.addElement(ccpDIVEquations.get(i) - 1, cenDIVEquations.get(k) - 1, aux * mFreeTerm.getElement(i, k) / cppInternalElements.size());
						}
					}
				}
			}
		}

	}


	/** This method sets up the assembler mNs and mMs matrices.
	 * @param mAdisp The displacement BIE A matrix for the boundary unknowns.
	 * @param mBdisp The displacement BIE B matrix for the boundary unknowns.
	 * @param mQdisp The displacement BIE Q matrix for the boundary unknowns.
	 * @param mAidisp The displacement BIE A matrix for the internal points.
	 * @param mBidisp The displacement BIE B matrix for the internal points.
	 * @param mQidisp The displacement BIE Q matrix for the internal points.
	 * @param mAs The second BIE A matrix for the boundary and internal points.
	 * @param mBs The second BIE B matrix for the boundary and internal points.
	 * @param mQs The second BIE Q matrix for the boundary and internal points.
	 */
	public void setmNsAndmMs(IMatrix mAdisp, IMatrix mBdisp, IMatrix mQdisp,
			IMatrix mAidisp, IMatrix mBidisp, IMatrix mQidisp,
			IMatrix mAs, IMatrix mBs, IMatrix mQs) {

		startSecondTimer("Inverting matrix A...");
		IMatrix ai = mAdisp.inverse();
		endSecondTimer();

		startSecondTimer("Allocating boundary values' N matrix...");
		IMatrix mNx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mNx.set(ai);
		mNx.mul(mBdisp);
		setmNx(mNx);
		endSecondTimer();

		startSecondTimer("Allocating boundary values' M matrix...");
		IMatrix mMx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mMx.set(ai);
		mMx.mul(mQdisp);
		setmMx(mMx);
		endSecondTimer();

		startSecondTimer("Allocating internal displacements' N matrix...");
		IMatrix mNui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mNui.set(mAidisp);
		mNui.mul(ai);
		mNui.mul(mBdisp);
		mNui.add(mBidisp);
		setmNui(mNui);
		endSecondTimer();

		startSecondTimer("Allocating internal displacements' M matrix...");
		IMatrix mMui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mMui.set(mAidisp);
		mMui.mul(ai);
		mMui.mul(mQdisp);
		mMui.add(mQidisp);
		setmMui(mMui);
		endSecondTimer();

		startSecondTimer("Allocating second BIE variables' N matrices...");
		IMatrix mNs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mNs.set(mAs);
		mNs.mul(ai);
		mNs.mul(mBdisp);
		mNs.add(mBs);
		setmNs(mNs);
		endSecondTimer();

		startSecondTimer("Allocating second BIE variables' M matrices...");
		IMatrix mMs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mMs.set(mAs);
		mMs.mul(ai);
		mMs.mul(mQdisp);
		mMs.add(mQs);		
		setmMs(mMs);
		endSecondTimer();

		//		int iDIV = getModel().getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		//		int mReducedSize = ((BemModel) getModel()).getNumberOfActiveNodesWhichBelongToAInternalElement() * iDIV;
		//		startSecondTimer("Allocating reduced BIE variables' in Mreduced matrix...");
		//		IMatrix mMreduced = new IMatrix(mReducedSize, mReducedSize);
		//		reducedMallocation(mMreduced, mMs);

	}

	//	private void reducedMallocation(IMatrix mMreduced, IMatrix mMs) {		
	//
	//		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
	//		while (nodes.hasNext()) {
	//			BemNode node = (BemNode) nodes.next();
	//
	//			if (node.isActive()) {
	//
	//				if (node.getNodeValues().containsKey(BemNode.NonLinearFieldEquations)) {			
	//
	//					ArrayList<Integer> nodeNonLinearFieldEq = node.getNodeValues(BemNode.NonLinearFieldEquations).getIntPointValue();
	//					
	//					ArrayList<Integer> nEquations = node.getNodeValues(Node.EQUATIONS).getIntPointValue();
	//					
	//					ArrayList<BemElement> nElements = ((BemModel) getModel()).getNodeInternalElements(node);
	//					
	//					ArrayList<Integer> ccnDIVEquations = ccn.getElementNodeValues(Node.DIVEQUATIONS).getIntPointValue();
	//
	//
	//
	//				}
	//			}
	//		}
	//	}

	/** {@inheritDoc} */
	public void numberEquations() {

		int nunEqBoundaryDoF = 0;
		int nunExpEqElementNodesDoF = 0;

		int nunBoundaryAndInternalDIV = 0;

		int nunEqInternalDoF = 0;

		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();

			if (node.isActive()) {

				if (!node.isInternal()) {
					for (int i = 0; i < node.getNodeValues(Node.EQUATIONS).getSize(); i++) {
						nunEqBoundaryDoF++;
						node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
					}
				}

				if (node.isInternal()) {
					for (int i = 0; i < node.getNodeValues(Node.EQUATIONS).getSize(); i++) {
						nunEqInternalDoF++;
						node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalDoF);
					}
				}

				for (int j = 0; j < node.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
					nunBoundaryAndInternalDIV++;
					node.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDIV);
				}
			}
		}

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {
			BemElement element = (BemElement) elements.next();

			if (element.isActive()) {

				for (int i = 0; i < element.getIncidence().size(); i++) {
					ElementNode elmnode = element.getIncidence().get(i);

					if (!element.isInternal()) {
						for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
							nunExpEqElementNodesDoF++;
							elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
						}
					}

					if (element.isInternal() && !element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {
						for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
							nunExpEqElementNodesDoF++;
							elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
						}
					}
				}
			}
		}

		setiSizeEqBoundaryDoF(nunEqBoundaryDoF);
		setiSizeEqInternalDoF(nunEqInternalDoF);				

		setSizeOfXu(nunBoundaryAndInternalDIV);

		setiSizeExpEqElementNodesDoF(nunExpEqElementNodesDoF);

	}

	/** {@inheritDoc} */
	public IVector setProportionalLoad() throws Exception {

		IVector p = new IVector(getSizeOfXu());

		p = getmNs().mul(getXp());

		p.scale(-1.0);

		return p;

	}

	/** {@inheritDoc} */	
	public IVector setProportionalLoad(double time) throws Exception {
		IVector efv = new IVector(this.getSizeOfXu());
		efv.zero();
		efv.mul(this.getmNs(), this.getXp());
		return efv;
	}

	/** {@inheritDoc} */	
	public IVector setConstantLoad() throws Exception {
		return this.setConstantLoad(0.0);
	}

	/** {@inheritDoc} */	
	public IVector setConstantLoad(double time) throws Exception {
		IVector efv = new IVector(this.getSizeOfXu());
		efv.zero();
		return efv;
	}

}