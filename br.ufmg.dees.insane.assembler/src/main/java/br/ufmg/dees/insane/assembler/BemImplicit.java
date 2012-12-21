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

	private final String mAdisp = "mAdisp";
	private final String mBdisp = "mBdisp";
	private final String mQdisp = "mQdisp";

	private final String mAidisp = "mAidisp";
	private final String mBidisp = "mBidisp";
	private final String mQidisp = "mQidisp";

	private final String mAs = "mAs";
	private final String mBs = "mBs";
	private final String mQs = "mQs";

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

	/** Represents the the vector So in the previous equations. */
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


	/** {@inheritDoc}. */
	public void update() throws Exception {

		getModel().update();

	}

	/** {@inheritDoc}. */
	public IMatrix getCuu() {

		BemModel model = ((BemModel) this.getModel());
		BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());
		String secondBIE = pd.getSecondBieKey();

		IMatrix mCuu = null;

		if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
			mCuu = new IMatrix(getSizeOfXu(), getSizeOfXu());
			mCuu.setIdentity();
		}

		if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
			mCuu = getmC();
		}

		return mCuu;

	}

	/** {@inheritDoc}. */
	public IMatrix getCup() { return mNs; }

	@Override
	public void evaluateVariables(double f1, double f2) {

		BemModel model = ((BemModel) this.getModel());

		if (this.vSo == null) {

			model.addBoundarySolutionOnNodes(evaluateSolutionVector(mNx, getXp().scale2(f1)));
			model.addInternalDisplacementSolutionOnNodes(evaluateSolutionVector(mNui, getXp().scale2(f1)));

			model.evaluateThirdBIEUsingElasticRelationship(BemProblemDriver.INTERNAL_VARIABLE);

		} else {

			IVector vdSo = getdSo();
			
			model.addBoundarySolutionOnNodes(evaluateSolutionVector(mNx, getXp().scale2(f1)));
			model.addBoundarySolutionOnNodes(evaluateSolutionVector(mMx, vdSo.scale2(f2)));
			model.addInternalDisplacementSolutionOnNodes(evaluateSolutionVector(mNui, getXp().scale2(f1)));
			model.addInternalDisplacementSolutionOnNodes(evaluateSolutionVector(mMui, vdSo.scale2(f2)));

		}

	}

	/** Evaluate the result vector for the given matrix system.
	 * @param mN Matrix mN.
	 * @param vY Prescribed values.
	 * @return A vector with the solution. */
	public IVector evaluateSolutionVector(IMatrix mN, IVector vY) {

		IVector vSol = new IVector(mN.getNumRow());

		IVector p1 = new IVector(mN.getNumRow());
		p1.mul(mN, vY);
		vSol.add(p1);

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

	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {

		BemModel model = ((BemModel) this.getModel());

		if ((this.vSo == null)) {
			model.setSecondVariableSolutionOnNodes(vXu, Degeneration.IVAR);
		} else {
			model.addIncrementalStrainSolutionToCM(vXu);
		}

	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** @return A IMatrix. */
	public IMatrix getIncrementalCuu() {

		BemProblemDriver pd = ((BemProblemDriver) this.getModel().getProblemDriver());
		
		print("     - Getting [dS/dE] matrix. \n");
		IMatrix mCdSdE = getmCdSde();
		
		print("     - Getting [Ms] matrix. \n");
		IMatrix mMs = new IMatrix(getmMs());

		if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

			print("     - DIVAR Preparing [IncrementalCuu] matrix (pI, ");
			IMatrix aux = mMs.mul2(mCdSdE);

			print("pII, ");
			IMatrix c = getmC().sub2(aux);

			print("pIII). \n");
			c.scale(-1.0);

			return c;

		} else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

			print("     - IVAR Preparing [IncrementalCuu] matrix (pI, ");
			IMatrix mI = new IMatrix(getSizeOfXu(), getSizeOfXu());
			mI.setIdentity();

			print("pII, ");
			IMatrix aux = mMs.mul2(mCdSdE);

			print("pIII). \n");
			IMatrix c = aux.sub2(mI);

			return c;

		}

		return null;

	}

	/**@return A IVector. */
	public IVector getFp() {

		BemProblemDriver pd = ((BemProblemDriver) this.getModel().getProblemDriver());
		
		print("     - Getting [DEn] vector. \n");
		IVector vDEn = getDEn();
		
		print("     - Getting {So} vector (may use a return algorithm). \n");
		IVector vSo = getSo();
		
		print("     - Getting [Ms] matrix. \n");
		IMatrix mMs = new IMatrix(getmMs());
		
		if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

			print("     - DIVAR Preparing {fp} vector. \n");
			IVector fp = (mMs.mul(vSo)).add2(getmC().mul(vDEn));
			fp.scale(-1.0);			
			return fp;

		} else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

			print("     - IVAR Preparing {fp} vector. \n");
			IVector fp = (mMs.mul(vSo)).add2(vDEn);
			fp.scale(-1.0);
			return fp;

		}

		return null;

	}

	/**@return A IVector. */
	public IVector getSo() {	

		IVector vSoii = new IVector(getSizeOfXu());

		try {

			ListIterator<Node> nodes = getModel().getNodesList().listIterator();
			while (nodes.hasNext()) {

				BemNode node = (BemNode) nodes.next();

				if (node.isActive()) {

					// (* Attention! If the field value is not in the ElementNode map, the same field is searched in the BemNode map.
					// So mind to erased unwanted fields in the BemNode map. *)

					IVector nodalEnn = new IVector((IVector) node.getDgn().getRepresentation().getConstitutiveVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR));
					IVector nodalEn = new IVector((IVector) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR));
					IVector nodalDEn = nodalEnn.sub2(nodalEn);

					IMatrix nodalC = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(node.getDgn().getMaterial().getPs());

					IVector nodalSnn =  new IVector((IVector) node.getDgn().mountDualInternalVariableVector(nodalEnn));
					IVector nodalSn =  new IVector(((BemAnalysisModel) getModel().getGlobalAnalysisModel()).reduceToVector((Tensor) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.STRESS_TENSOR)));
					IVector nodalDSn = nodalSnn.sub2(nodalSn);
					
					IVector nodalSoi = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(BemNode.DSOI);
					IVector nodalSoii = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(BemNode.DSOII);
					
					if (nodalSoii == null) { nodalSoii = new IVector(nodalDSn.getSize()); }
					
					nodalSoi = new IVector(nodalSoii);
					nodalSoii = nodalDSn.sub2(nodalC.mul(nodalDEn));
					
					node.getDgn().getRepresentation().setConstitutiveVariables(BemNode.DSOI, nodalSoi);
					node.getDgn().getRepresentation().setConstitutiveVariables(BemNode.DSOII, nodalSoii);

					vSoii.add2(nodalSoii , node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);

				}

			}

		} catch (Exception e) { e.printStackTrace(); }

		return vSoii;

	}
	
	/**@return A IVector. */
	public IVector getdSo() {

		IVector vdSo = new IVector(getSizeOfXu());
		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			IVector nodalSoii = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(BemNode.DSOII);
			IVector nodalSoi = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(BemNode.DSOI);
			IVector nodaldSo = nodalSoii.sub2(nodalSoi);
			vdSo.add2(nodaldSo , node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return vdSo;

	}

	/** @return The matrix (mC - mdSde). The elastic matrix minus the tangent operator matrix. */
	public IMatrix getmCdSde() {

		IMatrix mCdSde = new IMatrix(getSizeOfXu(), getSizeOfXu());

		try { 

			ListIterator<Node> nodes = getModel().getNodesList().listIterator();
			while (nodes.hasNext()) {
				BemNode node;
				node = (BemNode) nodes.next();
				IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(node.getDgn().getMaterial().getPs());
				IMatrix nodaldSde = node.getDgn().mountCt();
				mCdSde.add(initialElastic.sub2(nodaldSde), node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
			}

		} catch (Exception e) { e.printStackTrace(); }

		return mCdSde;
	}

	/** This method returns the assembler mC matrix (initial stiffness matrix).
	 * @return mC Matrix. */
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

	/** This method returns the assembler mdSde matrix (tangent operator matrix).
	 * @return mdSde Matrix. */
	public IMatrix getmdSdE() {

		IMatrix mdSdE = new IMatrix(getSizeOfXu(), getSizeOfXu());

		try {

			BemNode node;
			ListIterator<Node> nodes = getModel().getNodesList().listIterator();
			while (nodes.hasNext()) {
				node = (BemNode) nodes.next();
				IMatrix nodaldSde = node.getDgn().mountCt();
				mdSdE.add(nodaldSde, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
			}

		} catch (Exception e) { e.printStackTrace(); }

		return mdSdE;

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

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** Assemble the matrix system. As:
	<p> [Adisp]{X} = [Bdisp]{Y} + [Qdisp]{So}
	<p> {Int.Disp} = [Aidisp]{X} + [Bidisp]{Y} + [Qidisp]{So}
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So} */
	public void assembleMatrices() {

		startFirstTimer();

		HashMap<String, IMatrix> matrices = new HashMap<String, IMatrix>();

		matrices.put(mAdisp, new IMatrix(getiSizeEqBoundaryDoF(), getiSizeEqBoundaryDoF()));
		matrices.put(mBdisp, new IMatrix(getiSizeEqBoundaryDoF(), getiSizeExpEqElementNodes()));
		matrices.put(mQdisp, new IMatrix(getiSizeEqBoundaryDoF(), getSizeOfXu()));

		matrices.put(mAidisp, new IMatrix(getiSizeEqInternalDoF(), getiSizeEqBoundaryDoF()));
		matrices.put(mBidisp, new IMatrix(getiSizeEqInternalDoF(), getiSizeExpEqElementNodes()));
		matrices.put(mQidisp, new IMatrix(getiSizeEqInternalDoF(), getSizeOfXu()));

		matrices.put(mAs, new IMatrix(getSizeOfXu(), getiSizeEqBoundaryDoF()));
		matrices.put(mBs, new IMatrix(getSizeOfXu(), getiSizeExpEqElementNodes()));
		matrices.put(mQs, new IMatrix(getSizeOfXu(), getSizeOfXu()));

		BemModel model = ((BemModel) this.getModel());
		BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

		ListIterator<Node> nodeslist = model.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());

				ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

				assembleFirstBIEFreeTerms(matrices, ccp, ccpElements);
				assembleSecondBIEFreeTerms(matrices, ccp, ccpElements, pd.getSecondBIEFormulationKey(ccp));

				ListIterator<Element> elementslist = model.getElementsList().listIterator();
				while (elementslist.hasNext()) {
					BemElement element = (BemElement) elementslist.next();
					if (element.isActive()) {

						HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
						element.getC(ccp, coefficients, BemElement.FIRST_BIE + BemElement.SECOND_BIE);

						assembleFirstBIE(matrices, ccp, element, ccpElements, coefficients);
						assembleSecondBIE(matrices, ccp, element, ccpElements, coefficients, pd.getSecondBIEFormulationKey(ccp));

					}
				}

				endSecondTimer();

			}
		}

		endFirstTimer("Assembled in ");

		setmNsAndmMs(matrices);

	}

	/** Assemble the matrix system of the first BIE for the boundary nodes.
	 * @param matrices A map with the system matrices.
	 * @param ccp Current collocation point.
	 * @param element Current integration element.
	 * @param ccpElements A list with all the boundary elements which share ccp.
	 * @param coefficients A matrix which holds the coefficients with the collocation point at cp. */
	public void assembleFirstBIE(HashMap<String, IMatrix> matrices, BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients) {

		if (!ccp.isInternal()) {
			getFirstBIEFormulation(ccp).contributionForDiagonalTerms((BemModel) getModel(), matrices.get(mAdisp), matrices.get(mBdisp), ccp, element, coefficients);
			assembleBIEClassicTerms(BemElement.FIRST_BIE, Node.EQUATIONS, matrices.get(mAdisp), matrices.get(mBdisp), matrices.get(mQdisp), ccp, element, ccpElements, coefficients, 1.0);
		} else {
			getFirstBIEFormulation(ccp).contributionForDiagonalTerms((BemModel) getModel(), matrices.get(mAidisp), matrices.get(mBidisp), ccp, element, coefficients);
			assembleBIEClassicTerms(BemElement.FIRST_BIE, Node.EQUATIONS, matrices.get(mAidisp), matrices.get(mBidisp), matrices.get(mQidisp), ccp, element, ccpElements, coefficients, -1.0);
		}

	}


	/** Adds the contribution of the free terms of the first BIE.
	 * @param matrices A map with the system matrices.
	 * @param ccp A BemNode.
	 * @param ccpElements An ArrayList with BemElements. */
	public void assembleFirstBIEFreeTerms(HashMap<String, IMatrix> matrices, BemNode ccp, ArrayList<BemElement> ccpElements) {

		if (!ccp.isInternal()) {

			getFirstBIEFormulation(ccp).contributionForBoundaryDiagonalClassicalFreeTerm(matrices.get(mAdisp), matrices.get(mBdisp), ccp, ccpElements);
			getFirstBIEFormulation(ccp).contributionForBoundaryDiagonalInfiniteDomain((BemModel) this.getModel(), matrices.get(mAdisp), matrices.get(mBdisp), ccp, ccpElements);

		}

	}

	/** Assemble the matrix system of the second BIE. As:
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
	 * @param matrices A map with the system matrices.
	 * @param ccp Current collocation point.
	 * @param element Current integration element.
	 * @param ccpElements A list with all the boundary elements which share ccp.
	 * @param coefficients A matrix which holds the coefficients with the collocation point at cp.
	 * @param formulation A string. */
	public void assembleSecondBIE(HashMap<String, IMatrix> matrices, BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients, String formulation) {

		if (formulation.equals(BemProblemDriver.CLASSICAL) || formulation.equals(BemProblemDriver.SELFREGULAR)) {
			assembleBIEClassicTerms(BemElement.SECOND_BIE, Node.DIVEQUATIONS, matrices.get(mAs), matrices.get(mBs), matrices.get(mQs), ccp, element, ccpElements, coefficients, -1.0);
		}

		if (formulation.equals(BemProblemDriver.SELFREGULAR)) {
			assembleSecondBIEBSelfRegularTerms(matrices.get(mAs), matrices.get(mBs), ccp, element, ccpElements, coefficients);
		}

	}

	/** Assemble the matrix system of the second BIE. As:
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
	 * @param matrices A map with the system matrices.
	 * @param ccp Current collocation point.
	 * @param ccpElements A list with all the boundary elements which share ccp.
	 * @param formulation A string. */
	public void assembleSecondBIEFreeTerms(HashMap<String, IMatrix> matrices, BemNode ccp, ArrayList<BemElement> ccpElements, String formulation) {

		if (formulation.equals(BemProblemDriver.CLASSICAL) || formulation.equals(BemProblemDriver.SELFREGULAR)) {
			assembleSecondBIEClassicalFreeTerms(matrices.get(mBs), matrices.get(mQs), ccp);
		}

		if (formulation.equals(BemProblemDriver.BOUNDARY_RECOVERY) || formulation.equals(BemProblemDriver.SELFREGULAR)) {
			assembleSecondBIEBoundaryRecoveryTerms(matrices.get(mAs), matrices.get(mBs), ccp);
		}

		if (formulation.equals(BemProblemDriver.BOUNDARY_RECOVERY)) {
			assembleSecondBIEDomainRecoveryTerms(matrices.get(mAs), matrices.get(mBs), matrices.get(mQs), ccp, ccpElements);
		}

	}

	/** Assemble the matrix system of the second BIE. As:
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
	 * @param mAs A IMatrix.
	 * @param mBs A IMatrix.
	 * @param ccp Current collocation point.
	 * @param element Current integration element.
	 * @param ccpElements A list with all the boundary elements which share ccp.
	 * @param coefficients A matrix which holds the coefficients with the collocation point at cp. */
	public void assembleSecondBIEBSelfRegularTerms(IMatrix mAs, IMatrix mBs, BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients) {

		//---------------------------------------------------------
		//---------------------------------------------------------
		// SELF-REGULAR FORMULATION BOUNDARY INTEGRATION TERMS
		//---------------------------------------------------------
		//---------------------------------------------------------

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

		if (!element.isInternal()) {

			IMatrix mS = coefficients.get(BemElement.SR_SECOND_BIE_SECOND_KERNEL);
			IMatrix mSX = coefficients.get(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL);
			IMatrix mDN = coefficients.get(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL);

			// (* 'sharenbn' = a boolean which informs if the element being integrated contains the 'nbn' ( = true) or not ( = false). *)
			boolean sharenbn = element.containNode(nbn);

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

				// (* Allocating second integral equation boundary coefficients. *)
				// (* For boundary and internal collocation points. *)
				for (int i = 0; i < ccpDIVEquations.size(); i++) {
					for (int r = 0; r < ccpDoF; r++) {

						double coefficient = mSXxiA.getElement(i, r) - mSXpA.getElement(i, r) - mDNTA.getElement(i, r);								
						coefficient = coefficient / auxUkmNbnElements.size();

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

					// (* Allocating second integral equation boundary coefficients. *)
					// (* For boundary and internal collocation points. *)
					for (int i = 0; i < ccpDIV; i++) {
						for (int r = 0; r < ccpDoF; r++) {

							double coefficient = mSXxiB.getElement(i, r) - mSXpB.getElement(i, r) - mDNTB.getElement(i, r);									
							coefficient = coefficient / auxUkmNbnElements.size();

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
		}

	}

	/** Assemble the matrix system of the second BIE. As:
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
	 * @param mAs A IMatrix.
	 * @param mBs A IMatrix.
	 * @param ccp Current collocation point.*/
	public void assembleSecondBIEBoundaryRecoveryTerms(IMatrix mAs, IMatrix mBs, BemNode ccp) {

		//---------------------------------------------------------
		//---------------------------------------------------------
		// BOUNDARY RECOVERY
		//---------------------------------------------------------
		//---------------------------------------------------------

		ArrayList<Integer> ccpDIVEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

		// (* 'nbn' = the nearest boundary node from 'ccp'. If 'ccp' is a boundary node, 'nbn' = 'ccp'. *)
		BemNode nbn = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
		ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

		BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();
		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
		int ccpDIV = am.getNumberOfDualInternalVariables();

		// (* 'nbnElements' = a list with all the boundary elements which share nbn. *)
		ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nbn);

		IMatrix mRecoveryT = ((BemProblemDriver) getModel().getProblemDriver()).getDisplacementGradientSecondBIETMatrix(nbn, am);

		for (int nbes = 0; nbes < nbnElements.size(); nbes++) {

			BemElement be = nbnElements.get(nbes);										
			ElementNode nearestBoundaryElementNode = be.getIncidence().get(be.whichNode(nbn));						
			ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

			HashMap<String, IMatrix> displacementGradientMatrices = be.getDisplacementGradientMatrices(nbn);
			IMatrix mA = displacementGradientMatrices.get(BemElement.GRADIENT_A);
			IMatrix mB = displacementGradientMatrices.get(BemElement.GRADIENT_B);

			IMatrix mRecoveryTA = mRecoveryT.mul2(mA);

			// (* Allocating second integral equation boundary coefficients. *)
			// (* For boundary and internal collocation points. *)
			for (int i = 0; i < ccpDIVEquations.size(); i++) {
				for (int r = 0; r < ccpDoF; r++) {

					double coefficient = mRecoveryTA.getElement(i, r) / nbnElements.size();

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

				IMatrix mRecoveryTB = mRecoveryT.mul2(mBalpha);

				// (* Allocating second integral equation boundary coefficients. *)
				// (* For boundary and internal collocation points. *)
				for (int i = 0; i < ccpDIV; i++) {
					for (int r = 0; r < ccpDoF; r++) {

						double coefficient = mRecoveryTB.getElement(i, r) / nbnElements.size();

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


	}

	/** Assemble the matrix system of the second BIE. As:
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
	 * @param mAs A IMatrix.
	 * @param mBs A IMatrix.
	 * @param mQs A IMatrix. 
	 * @param ccp Current collocation point.
	 * @param ccpElements A list with all the boundary elements which share ccp.*/
	public void assembleSecondBIEDomainRecoveryTerms(IMatrix mAs, IMatrix mBs, IMatrix mQs, BemNode ccp, ArrayList<BemElement> ccpElements) {

		//---------------------------------------------------------
		//---------------------------------------------------------
		// DOMAIN FIELD RECOVERY
		//---------------------------------------------------------
		//---------------------------------------------------------

		ArrayList<Integer> ccpDIVEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

		ArrayList<BemElement> ccpDomainElements = ((BemModel) getModel()).getNodeInternalElements(ccp);
		for (int eln = 0; eln < ccpDomainElements.size(); eln++) {
			BemElement e = ccpDomainElements.get(eln);
			if (e.isActive()) {

				for (int j = 0; j < ccpElements.size(); j++) {

					IMatrix mCmn = e.getInternalElementContributionToRecoveryDueToInitialFieldTerms(ccp, ccpElements.get(j).getNodeNormal(ccp));

					// ------------------------------------------

					if (((BemProblemDriver) e.getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {							
						if (mCmn.getNumRow() == mCmn.getNumCol()) {									
							if ((e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
									|| (e.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) e.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.DIVAR))) {
								for (int q = 0; q < mCmn.getNumRow(); q++) {
									mCmn.addElement(q, q, 1.0);
								}
							}									
							if ((e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
									|| ((e.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) e.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)))) {
								IMatrix mE = e.getAnalysisModel().getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
								mCmn.add(mE);
							}									
						}
					}

					// ------------------------------------------

					mCmn.scale(1.0 / ccpElements.size());

					for (int i = 0; i < ccpDIVEquations.size(); i++) {

						// ---------------------------------------------------------------------------------------------------------------
						// (* Adding contribution to the Bs matrix. *)

						if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

							ElementNode ccpElementNode = e.getIncidence().get(e.whichNode(ccp));
							ArrayList<Integer> ccpExpEquations = ccpElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
							for (int k = 0; k < ccpExpEquations.size(); k++) {								
								mBs.addElement(ccpDIVEquations.get(i) - 1, ccpExpEquations.get(k) - 1, mCmn.getElement(i, k) / ccpDomainElements.size());
							}

						}

						// ---------------------------------------------------------------------------------------------------------------
						// (* Adding contribution to the Qs matrix. *)

						if (e.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

							for (int k = 0; k < ccpDIVEquations.size(); k++) {								
								mQs.addElement(ccpDIVEquations.get(i) - 1, ccpDIVEquations.get(k) - 1, mCmn.getElement(i, k) / ccpDomainElements.size());								
							}

						}
					}
				}
			}
		}
	}

	/** Adds the contribution of the free terms of the second BIE.
	 * @param mBs A IMatrix.
	 * @param mQs A IMatrix.
	 * @param ccp Current collocation point. */
	public void assembleSecondBIEClassicalFreeTerms(IMatrix mBs, IMatrix mQs, BemNode ccp) {

		//---------------------------------------------------------		
		//---------------------------------------------------------
		// NON-LINEAR CLASSICAL FORMULATION FREE TERM
		//---------------------------------------------------------
		//---------------------------------------------------------

		ArrayList<Integer> ccpDIVEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

		ArrayList<BemElement> cppInternalElements = ((BemModel) getModel()).getNodeInternalElements(ccp);
		for (int j = 0; j < cppInternalElements.size(); j++) {

			BemElement e = cppInternalElements.get(j);

			if (e.isActive()) {

				double aux = 0.0;
				if (ccp.isInternal()) { aux = 1.0; } else { aux = 0.5; }

				ElementNode cen = cppInternalElements.get(j).getIncidence().get(cppInternalElements.get(j).whichNode(ccp));

				FundamentalSolution fs = ((BemProblemDriver) getModel().getProblemDriver()).getFundamentalSolution();
				IMatrix mFreeTerm = fs.getSecondBIEFreeTerm(e.getSecondBIEInternalElementFreeTerm(), ccp.getDgn().getMaterial().getMaterialValues());

				// ------------------------------------------

				if (((BemProblemDriver) e.getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {							
					if (mFreeTerm.getNumRow() == mFreeTerm.getNumCol()) {									
						if ((e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
								|| (e.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) e.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.DIVAR))) {
							for (int q = 0; q < mFreeTerm.getNumRow(); q++) {
								mFreeTerm.addElement(q, q, 1.0);
							}
						}									
						if ((e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
								|| ((e.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) e.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)))) {
							IMatrix mE = e.getAnalysisModel().getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
							mFreeTerm.add(mE);
						}									
					}
				}

				// ------------------------------------------

				for (int i = 0; i < ccpDIVEquations.size(); i++) {

					// -------------------------------------------------------------------------------------------------------------------------
					// (* Adding contribution of second integral equation free-term (when approximating stress or strain) on the B matrices. *)

					if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

						ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
						for (int k = 0; k < cenExpEquations.size(); k++) {

							mBs.addElement(ccpDIVEquations.get(i) - 1, cenExpEquations.get(k) - 1, aux * mFreeTerm.getElement(i, k) / cppInternalElements.size());

						}

					}

					// -------------------------------------------------------------------------------------------------------------------------
					// (* Adding contribution of second integral equation free-term (when approximating a initial field) on the B matrices. *)

					if (e.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

						ArrayList<Integer> cenDIVEquations = cen.getNodeValues(ElementNode.DIVEQUATIONS).getIntPointValue();
						for (int k = 0; k < cenDIVEquations.size(); k++) {

							mQs.addElement(ccpDIVEquations.get(i) - 1, cenDIVEquations.get(k) - 1, aux * mFreeTerm.getElement(i, k) / cppInternalElements.size());

						}

					}

				}
			}
		}
	}


	/** This method sets up the assembler mNs and mMs matrices.
	 * @param matrices A map with the system matrices. */
	public void setmNsAndmMs(HashMap<String, IMatrix> matrices) {

		IMatrix mAdisp = matrices.get(this.mAdisp);
		IMatrix mBdisp = matrices.get(this.mBdisp);
		IMatrix mQdisp = matrices.get(this.mQdisp);
		IMatrix mAidisp = matrices.get(this.mAidisp);
		IMatrix mBidisp = matrices.get(this.mBidisp);
		IMatrix mQidisp = matrices.get(this.mQidisp);
		IMatrix mAs = matrices.get(this.mAs);
		IMatrix mBs = matrices.get(this.mBs);
		IMatrix mQs = matrices.get(this.mQs);

		startSecondTimer("Inverting matrix Adisp...");
		IMatrix ai = mAdisp.inverse();
		endSecondTimer();

		startSecondTimer("Allocating boundary values' Nx matrix...");
		IMatrix mNx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mNx.set(ai);
		mNx.mul(mBdisp);
		setmNx(mNx);
		endSecondTimer();

		startSecondTimer("Allocating boundary values' Mx matrix...");
		IMatrix mMx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mMx.set(ai);
		mMx.mul(mQdisp);
		setmMx(mMx);
		endSecondTimer();

		startSecondTimer("Allocating internal displacements' Nui matrix...");
		IMatrix mNui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mNui.set(mAidisp);
		mNui.mul(ai);
		mNui.mul(mBdisp);
		mNui.add(mBidisp);
		setmNui(mNui);
		endSecondTimer();

		startSecondTimer("Allocating internal displacements' Mui matrix...");
		IMatrix mMui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mMui.set(mAidisp);
		mMui.mul(ai);
		mMui.mul(mQdisp);
		mMui.add(mQidisp);
		setmMui(mMui);
		endSecondTimer();

		startSecondTimer("Allocating second BIE variables' Ns matrix...");
		IMatrix mNs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mNs.set(mAs);
		mNs.mul(ai);
		mNs.mul(mBdisp);
		mNs.add(mBs);
		setmNs(mNs);
		endSecondTimer();

		startSecondTimer("Allocating second BIE variables' Ms matrix...");
		IMatrix mMs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mMs.set(mAs);
		mMs.mul(ai);
		mMs.mul(mQdisp);
		mMs.add(mQs);		
		setmMs(mMs);
		endSecondTimer();
		
		if (((BemProblemDriver) this.getModel().getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)) {
			
			startSecondTimer("Evaluating [C-1] matrix...");
			IMatrix ic = getmC().inverse();
			endSecondTimer();
			
			startSecondTimer("Evaluating [Mx.C-1] matrix...");
			mMx.mul(ic);
			endSecondTimer();
			
			startSecondTimer("Evaluating [Mui.C-1] matrix...");
			mMui.mul(ic);
			endSecondTimer();
			
			startSecondTimer("Evaluating [Ms.C-1] matrix...");
			mMs.mul(ic);
			endSecondTimer();
			
		}
		
		vSo = new IVector(0);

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