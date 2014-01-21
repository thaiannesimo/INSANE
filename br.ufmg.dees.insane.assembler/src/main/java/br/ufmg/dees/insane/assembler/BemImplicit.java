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

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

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

	/** The size of the vector S. */
	private int sizeOfS;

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

	/** @return The sizeOfS.*/
	public int getSizeOfS() { return sizeOfS; }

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

	/** @param sizeOfS A int.*/
	public void setSizeOfS(int sizeOfS) { this.sizeOfS = sizeOfS; }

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

	/** {@inheritDoc} */
	public IMatrix getCuu() {

		//TODO
		// For now, only used for linear analysis.

		BemModel model = ((BemModel) getModel());
		BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());
		String secondBIE = pd.getSecondBieKey();

		IMatrix mCuu = null;

		if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
			mCuu = new IMatrix(getSizeOfS(), getSizeOfS());
			mCuu.setIdentity();
		}

		if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
			mCuu = getmC();
		}

		return mCuu;

	}

	/** {@inheritDoc} */
	public IMatrix getCup() {

		//TODO
		// For now, only used for linear analysis.

		return mNs;

	}


	/** {@inheritDoc} */
	public void evaluateVariables(double f1, double f2) {

		//TODO
		// For now, only used for linear analysis.

		BemModel model = ((BemModel) getModel());

		model.setBoundarySolutionOnNodes(this.evaluateSolutionVector(mNx, getXp().scale2(f1)));
		model.setInternalDisplacementSolutionOnNodes(this.evaluateSolutionVector(mNui, getXp().scale2(f1)));

		model.evaluateThirdBIEUsingElasticRelationship(BemProblemDriver.INTERNAL_VARIABLE);

	}

	/** {@inheritDoc} */
	public IVector getXu() {

		//TODO
		// For now only used for non-linear analysis. (?)

		return getBoundaryDisplacementSolutionVector();
	}

	/** {@inheritDoc} */
	public void setXu(IVector vXu) {

		//TODO
		// For now only used for linear analysis.
		// See better way to differentiate, or make differentiation unneeded.

		if (vXu.getSize() == getSizeOfS()) {

			BemModel model = ((BemModel) getModel());
			model.setSecondVariableSolutionOnNodes(vXu, Degeneration.IVAR);

		}

	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/**@param x A IVector. */
	public void setBoundarySolutionOnNodes(IVector x) {
		((BemModel) getModel()).setBoundarySolutionOnNodes(x);
	}

	/**@param u A IVector. */
	public void setInternalDisplacementSolutionOnNodes(IVector u) {
		((BemModel) getModel()).setInternalDisplacementSolutionOnNodes(u);
	}

	/**@param e A IVector. */
	public void setStrainSolutionOnNodes(IVector e) {
		((BemModel) getModel()).setSecondVariableSolutionOnNodes(e, Degeneration.IVAR);
	}

	/**@return A IVector. */
	public IVector getBoundarySolutionVector() {
		return ((BemModel) getModel()).getBoundarySolutionFromNodesAsVector();
	}

	/**@return A IVector. */
	public IVector getInternalDisplacementSolutionVector() {
		return ((BemModel) getModel()).getInternalDisplacementSolutionFromNodesAsVector();
	}

	/**@return A IVector. */
	public IVector getBoundaryDisplacementSolutionVector() {
		return ((BemModel) getModel()).getBoundaryDisplacementSolutionFromNodesAsVector();
	}

	/**@return A IVector. */
	public IVector getStrainSolutionVector() {
		return ((BemModel) getModel()).getSecondVariableSolutionFromNodesAsVector(Degeneration.IVAR);
	}

	/**@param boundarySolution A IVector.
	 * @return A IVector. */
	public IVector collectBoundaryDisplacementSolutionVector(IVector boundarySolution) {
		return ((BemModel) getModel()).collectBoundaryDisplacementSolutionFromNodesAsVector(boundarySolution);
	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** Evaluate the result vector for the given matrix system.
	 * @param mN Matrix mN.
	 * @param vY Prescribed values.
	 * @param mM Matrix mM.
	 * @param vS Initial field values.
	 * @return A vector with the solution. */
	public IVector evaluateSolutionVector(IMatrix mN, IVector vY, IMatrix mM, IVector vS) {

		IVector vSol = new IVector(mN.getNumRow());

		//print("         - Evaluating {mN * vY} vector. \n");
		vSol.add(this.evaluateSolutionVector(mN, vY));

		//print("         - Evaluating {mM * vS} vector. \n");
		vSol.add(this.evaluateSolutionVector(mM, vS));

		return vSol;

	}

	/**@param m A coefficient matrix.
	 * @param v A vector with field values.
	 * @return A vector with the solution. */
	public IVector evaluateSolutionVector(IMatrix m, IVector v) {
		return m.mul(v);
	}

	/**@param var String.
	 * @param tol A double. */
	public void normalizeSecondVariable(String var, double tol) {
		
		BemModel model = ((BemModel) getModel());

		IVector v = new IVector(getModel().getGlobalAnalysisModel().getNumberOfInternalVariables());
		Integer in = 0;

		for (Node n : getModel().getNodesList()) {
			BemNode bn = (BemNode) n;
			if (model.nodeActiveInitialField(bn)) {				
				
				IVector nodalv = new IVector((IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(var));
				v.add(nodalv);
				in++;
				
			}
		}

		v.scale(1 / in.doubleValue());

		for (Node n : getModel().getNodesList()) {
			BemNode bn = (BemNode) n;
			if (model.nodeActiveInitialField(bn)) {
				
				IVector nodalv = new IVector((IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(var));
				for (int i = 0; i < v.getSize(); i++) {
					double dif = Math.abs((nodalv.getElement(i) - v.getElement(i)) / v.getElement(i));
					if (dif < tol) {
						nodalv.setElement(i, v.getElement(i));
					}
				}
				
				bn.getDgn().getRepresentation().setConstitutiveVariables(var, new IVector(nodalv));
				
			}
		}
	}



	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	
	/** {@inheritDoc} */
	public IMatrix getIncrementalCuu() {

		BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

//		print("     - Getting [C - dS/dE] matrix. \n");
		IMatrix mCdSdE = getmCdSde();

//		print("     - Getting [Ms] matrix. \n");
		IMatrix mMs = new IMatrix(getmMs());

		if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

//			print("     - DIVAR Preparing [IncrementalCuu] matrix (pI, ");
			//IMatrix aux = mMs.mul2(mCdSdE);
			IMatrix aux = specialMatrixReducedMultiplicationFullByDiagonal(mMs, mCdSdE, getModel().getGlobalAnalysisModel().getNumberOfInternalVariables());

//			print("pII). \n");
			IMatrix c = getmC().sub2(aux);

			return c;

		} else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

//			print("     - IVAR Preparing [IncrementalCuu] matrix (pI, ");
//			IMatrix aux = mMs.mul2(mCdSdE);
			IMatrix aux = specialMatrixReducedMultiplicationFullByDiagonal(mMs, mCdSdE, getModel().getGlobalAnalysisModel().getNumberOfInternalVariables());

//			print("pII, ");
			IMatrix mI = new IMatrix(aux.getNumRow(), aux.getNumCol());
			mI.setIdentity();

//			print("pIII). \n");
			IMatrix c = mI.sub2(aux);

			return c;

		}

		return null;

	}

	/** {@inheritDoc} */
	public IVector getFp() {

		BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

		// ----------------------
		// ATTENTION! YET TO CLARIFY NEED FOR THIS. //TODO
		normalizeSecondVariable(Degeneration.IVAR, 1E-4);
		// ----------------------

//		print("     - Getting [Enn] vector. \n");
		IVector vEnn = getStrainSolutionVector();

//		print("     - Getting {So} vector (may use a return algorithm). \n");
		IVector vSo = getSo();

//		print("     - Getting [Ms] matrix. \n");
		IMatrix mMs = new IMatrix(getmMs());

		if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

//			print("     - DIVAR Preparing {fp} vector. \n");
			IVector fp = (getmC().mul(vEnn)).sub2(mMs.mul(vSo));
			return fp;

		} else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

//			print("     - IVAR Preparing {fp} vector. \n");
			IVector fp = (vEnn).sub2(mMs.mul(vSo));
			return fp;

		}

		return null;

	}

	/**@return A IVector. */
	public IVector getSo() {
		
		BemModel model = ((BemModel) getModel());

		IVector vSo = new IVector(getSizeOfS());

		try {

			for (Node n : getModel().getNodesList()) {
				BemNode bn = (BemNode) n;
				if (model.nodeActiveInitialField(bn)) {	

					IMatrix nodalC = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
					IVector nodalE = new IVector((IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
					IVector nodalS =  new IVector(bn.getDgn().mountDualInternalVariableVector(nodalE));

					// ------------------

					vSo.add2((nodalC.mul(nodalE)).sub2(nodalS) , bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);

				}

			}

		} catch (Exception e) { e.printStackTrace(); }

		return vSo;

	}
	
	/** @return The matrix (mC - mdSde). The elastic matrix minus the tangent operator matrix. */
	public IMatrix getmCdSde() {
		
		BemModel model = ((BemModel) getModel());

		IMatrix mCdSde = new IMatrix(getSizeOfS(), getSizeOfS());

		try {

			for (Node n : getModel().getNodesList()) {
				BemNode bn = (BemNode) n;
				if (model.nodeActiveInitialField(bn)) {					
				
					IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
					IMatrix nodaldSde = bn.getDgn().mountCt();
					mCdSde.add(initialElastic.sub2(nodaldSde), bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
				
				}
			}

		} catch (Exception e) { e.printStackTrace(); }

		return mCdSde;
	}

	/** 
	 * This method returns the assembler mC matrix (initial stiffness matrix).
	 * @return mC Matrix. */
	public IMatrix getmC() {
		
		BemModel model = ((BemModel) getModel());

		IMatrix mC = new IMatrix(getSizeOfS(), getSizeOfS());
		
		for (Node n : getModel().getNodesList()) {
			BemNode bn = (BemNode) n;
			if (model.nodeActiveInitialField(bn)) {				
			
			IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
			mC.add(initialElastic, bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
			
			}
		}
		return mC;

	}
		
	/** 
	 * This method returns an array of integers containing the DIVEQUATIONS numbers corresponding to elastic nodes.
	 * @return eqNumE An array with DIVEQUATIONS numbers of elastic nodes.
	 */
	public int[] getElasticDIVEqNum() {
		
		BemModel model = ((BemModel) getModel());

		int[] equations = new int[getSizeOfS()];
		
		int size = 0;
		
		try {

			for (Node n : getModel().getNodesList()) {
				BemNode bn = (BemNode) n;
				if (model.nodeActiveInitialField(bn)) {
					
				IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
				IMatrix nodaldSde = bn.getDgn().mountCt();
				int divSize = bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().size();
				if (initialElastic.equals(nodaldSde)) {
					size = size + divSize;
					for (int i = 0; i < divSize; i++) {
						equations[size - divSize + i] = bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(i);
					}
				}
				}
			}
			
			int[] eqNumE = new int[size];
			
			for (int i = 0; i < size; i++) {
				eqNumE[i] = equations [i];
			}
			
			return eqNumE;

		} catch (Exception e) { e.printStackTrace(); }

		return null;

	}
	
	/**
	 * This method returns an array of integers containing the DIVEQUATIONS numbers corresponding to non-elastic nodes.
	 * @return eqNumI An array with DIVEQUATIONS numbers of elastic nodes.
	 */
	public int[] getInelasticDIVEqNum() {
		
		BemModel model = ((BemModel) getModel());

		int[] equations = new int[getSizeOfS()];
		
		int size = 0;
		
		try {

			for (Node n : model.getNodesList()) {
				BemNode bn = (BemNode) n;
				if (model.nodeActiveInitialField(bn)) {					
				
				IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
				IMatrix nodaldSde = bn.getDgn().mountCt();
				int divSize = bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().size();
				if (!initialElastic.equals(nodaldSde)) {
					size = size + divSize;
					for (int i = 0; i < divSize; i++) {
						equations[size - divSize + i] = bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(i);
					}
				}
				
				}
			}
			
			int[] eqNumI = new int[size];
			
			for (int i = 0; i < size; i++) {
				eqNumI[i] = equations [i];
			}
			
			return eqNumI;

		} catch (Exception e) { e.printStackTrace(); }

		return null;

	}
	
	/** 
	 * This method returns a square sub-matrix of an DIV-based square matrix, which rows and columns corresponds to the same set nodes.
	 * @param iCuu The DIV-based square matrix, e.g., IncrementalCuu.
	 * @param eqNum An array of integers with DIV-equation numbers of the set of nodes, e.g., elastic nodes or non-elastic nodes.
	 * @return mDxx The sub-matrix.
	 */
	public IMatrix getD(IMatrix iCuu, int[] eqNum){
		
		IMatrix mDxx = new IMatrix(eqNum.length, eqNum.length);
		
		for (int i = 0; i < eqNum.length; i++) {
			for (int j = 0; j < eqNum.length; j++){
				mDxx.setElement(i, j, iCuu.getElement(eqNum[i] - 1, eqNum[j] - 1));
			}
		}
		
		return mDxx;
		
	}
	
	/** 
	 * This method returns a square sub-matrix of an DIV-based square matrix, which rows and columns corresponds to different set nodes.
	 * @param iCuu The DIV-based square matrix, e.g., IncrementalCuu.
	 * @param eqNumE An array of integers with DIV-equation numbers of the row's set of nodes.
	 * @param eqNumI An array of integers with DIV-equation numbers of the columns's set of nodes.
	 * @return mDei The sub-matrix.
	 */
	public IMatrix getDei(IMatrix iCuu, int[] eqNumE, int[] eqNumI){
		
		IMatrix mDei = new IMatrix(eqNumE.length, eqNumI.length);
		
		for (int i = 0; i < eqNumE.length; i++) {
			for (int j = 0; j < eqNumI.length; j++){
				mDei.setElement(i, j, iCuu.getElement(eqNumE[i] - 1, eqNumI[j] - 1));
			}
		}
		
		return mDei;
		
	}

	
	/**
	 * This method returns an array of two vectors which represents the elastic and the non-elastic parts of a DIV-based vector.
	 * @param div An IVector with complete set of Dual Internal Variables.
	 * @param eqNumE An array of integers with DIV-equation numbers of elastic nodes.
	 * @param eqNumI An array of integers with DIV-equation numbers of non-elastic nodes.
	 * @return p An IVector[] with the non-elastic, p[0], and the elastic, p[1], parts of div. */
	public IVector[] getInelasticAndElasticVectorsOfDIV(IVector div, int[] eqNumE, int[] eqNumI) {
		
		IVector[] p = new IVector[2];

		p[0] = new IVector(eqNumI.length);
		p[1] = new IVector(eqNumE.length);
		
		for (int i = 0; i < eqNumI.length; i++) {
			p[0].setElement(i, div.getElement(eqNumI[i] - 1));
		}
		
		for (int j = 0; j < eqNumE.length; j++) {
			p[1].setElement(j, div.getElement(eqNumE[j] - 1));
		}	
		
		return p;

	}
	
	/**
	 * This method returns a complete DIV vector from its elastic and non-elastic parts
	 * @param pi An IVector with the non-elastic part of DIV vector.
	 * @param pe An IVector with the elastic part of DIV vector.
	 * @param eqNumE An array of integers with DIV-equation numbers of elastic nodes.
	 * @param eqNumI An array of integers with DIV-equation numbers of non-elastic nodes.
	 * @return div The complete DIV vector. */
	public IVector getDIVFromElasticAndInelasticParts(IVector pi, IVector pe, int[] eqNumE, int[] eqNumI) {
		
		IVector div = new IVector(getSizeOfS());
		
		for (int i = 0; i < pi.getSize(); i++) {
			div.setElement(eqNumI[i] - 1, pi.getElement(i));
		}
		
		for (int j = 0; j < pe.getSize(); j++) {
			div.setElement(eqNumE[j] - 1, pe.getElement(j));
		}
		
		return div;

	}
	
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/**@param deq A IVector.
	 * @return A IVector. */
	public IVector evaluateBoundarySolutionVectorDueToQ(IVector deq) {
		//print("         - Evaluating {mM * vS} vector. \n");
		return this.evaluateSolutionVector(mMx, getmC().mul(deq));
	}

	/**@param deq A IVector.
	 * @return A IVector. */
	public IVector evaluateInternalDisplacementSolutionVectorDueToQ(IVector deq) {
		//print("         - Evaluating {mM * vS} vector. \n");
		return this.evaluateSolutionVector(mMui, getmC().mul(deq));
	}

	/**@param iCuu A IMatrix.
	 * @param ep A IVector.
	 * @return A IVector. */
	public IVector evaluateBoundarySolutionVectorDueToP(IMatrix iCuu, IVector ep) {
		return this.evaluateSolutionVector(mNx, getXp(), mMx, getInitalStressDueToP(iCuu, ep));
	}

	/**@param iCuu A IMatrix.
	 * @param ep A IVector.
	 * @return A IVector. */
	public IVector evaluateInternalDisplacementSolutionVectorDueToP(IMatrix iCuu, IVector ep) {
		return this.evaluateSolutionVector(mNui, getXp(), mMui, getInitalStressDueToP(iCuu, ep));
	}

	/**@param iCuu A IMatrix.
	 * @param ep A IVector.
	 * @return A IVector. */
	public IVector getInitalStressDueToP(IMatrix iCuu, IVector ep) {

		BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

		IMatrix c = getmC();

		if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

			//print("         - DIVAR Evaluating [c] matrix. \n");
			c.sub(iCuu);

		} else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

			//print("         - IVAR Evaluating [c] matrix. \n");
			int[] eqNumE = this.getElasticDIVEqNum();
			int[] eqNumI = this.getInelasticDIVEqNum();
			if (eqNumE.length == 0 || eqNumI.length == 0) {
				IMatrix mI = new IMatrix(getSizeOfS(), getSizeOfS());
				mI.setIdentity();
				c.mulInMultipleThreads(mI.sub2(iCuu));
			} else {
				IVector[] decomposedEp = this.getInelasticAndElasticVectorsOfDIV(ep, eqNumE, eqNumI);
				IMatrix mDii = this.getD(iCuu, eqNumI);
				IMatrix mDei = this.getDei(iCuu, eqNumE, eqNumI);
				IMatrix ci = this.getD(c, eqNumI);
				IMatrix ce = this.getD(c, eqNumE);
				IMatrix mI = new IMatrix(eqNumI.length, eqNumI.length);
				mI.setIdentity();
				ci.mulInMultipleThreads(mI.sub2(mDii));
				IVector spi = ci.mul(decomposedEp[0]);
				ce.scale(-1.0);
				ce.mul(mDei);
				IVector spe = ce.mul(decomposedEp[0]);
				return this.getDIVFromElasticAndInelasticParts(spi, spe, eqNumE, eqNumI);				
			}

		}

		//print("         - IVAR Evaluating [vSo] vector. \n");
		return c.mul(ep);

	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** {@inheritDoc} */
	public IVector setProportionalLoad() throws Exception {

		IVector p = new IVector(getSizeOfS());
		p = getmNs().mul(getXp());
		return p;

	}

	/** {@inheritDoc} */
	public IVector setProportionalLoad(double time) throws Exception {

		IVector efv = new IVector(getSizeOfS());
		efv.zero();
		efv.mul(getmNs(), getXp());
		return efv;

	}

	/** {@inheritDoc} */
	public IVector setConstantLoad() throws Exception {
		return this.setConstantLoad(0.0);
	}

	/** {@inheritDoc} */
	public IVector setConstantLoad(double time) throws Exception {
		IVector efv = new IVector(getSizeOfS());
		efv.zero();
		return efv;
	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** {@inheritDoc} */
	public HashMap<String, IMatrix> initMatrices() {

		HashMap<String, IMatrix> matrices = new HashMap<String, IMatrix>();

		matrices.put(mAdisp, new IMatrix(getiSizeEqBoundaryDoF(), getiSizeEqBoundaryDoF()));
		matrices.put(mBdisp, new IMatrix(getiSizeEqBoundaryDoF(), getiSizeExpEqElementNodes()));
		matrices.put(mQdisp, new IMatrix(getiSizeEqBoundaryDoF(), getSizeOfS()));

		matrices.put(mAidisp, new IMatrix(getiSizeEqInternalDoF(), getiSizeEqBoundaryDoF()));
		matrices.put(mBidisp, new IMatrix(getiSizeEqInternalDoF(), getiSizeExpEqElementNodes()));
		matrices.put(mQidisp, new IMatrix(getiSizeEqInternalDoF(), getSizeOfS()));

		matrices.put(mAs, new IMatrix(getSizeOfS(), getiSizeEqBoundaryDoF()));
		matrices.put(mBs, new IMatrix(getSizeOfS(), getiSizeExpEqElementNodes()));
		matrices.put(mQs, new IMatrix(getSizeOfS(), getSizeOfS()));

		return matrices;

	}

	/** {@inheritDoc} */
	public void prepareMatrices(HashMap<String, IMatrix> matrices) {

		IMatrix mAdisp = matrices.get(this.mAdisp);
		final IMatrix mBdisp = matrices.get(this.mBdisp);
		final IMatrix mQdisp = matrices.get(this.mQdisp);
		final IMatrix mAidisp = matrices.get(this.mAidisp);
		final IMatrix mBidisp = matrices.get(this.mBidisp);
		final IMatrix mQidisp = matrices.get(this.mQidisp);
		final IMatrix mAs = matrices.get(this.mAs);
		final IMatrix mBs = matrices.get(this.mBs);
		final IMatrix mQs = matrices.get(this.mQs);

		startSecondTimer("Inverting matrix Adisp...");
		final IMatrix ai = mAdisp.inverse();
		endSecondTimer();

		startSecondTimer("Allocating boundary values' Nx matrix...");
		IMatrix mNx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mNx.set(ai);
		mNx.mulInMultipleThreads(mBdisp);
		setmNx(mNx);
		endSecondTimer();

		startSecondTimer("Allocating boundary values' Mx matrix...");
		IMatrix mMx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mMx.set(ai);
		mMx.mulInMultipleThreads(mQdisp);
		setmMx(mMx);
		endSecondTimer();

		startSecondTimer("Allocating internal displacements' Nui matrix...");
		IMatrix mNui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mNui.set(mAidisp);
		mNui.mulInMultipleThreads(ai);
		mNui.mulInMultipleThreads(mBdisp);
		mNui.add(mBidisp);
		setmNui(mNui);
		endSecondTimer();

		startSecondTimer("Allocating internal displacements' Mui matrix...");
		IMatrix mMui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mMui.set(mAidisp);
		mMui.mulInMultipleThreads(ai);
		mMui.mulInMultipleThreads(mQdisp);
		mMui.add(mQidisp);
		setmMui(mMui);
		endSecondTimer();

		startSecondTimer("Allocating second BIE variables' Ns matrix...");
		IMatrix mNs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mNs.set(mAs);
		mNs.mulInMultipleThreads(ai);
		mNs.mulInMultipleThreads(mBdisp);
		mNs.add(mBs);
		setmNs(mNs);
		endSecondTimer();

		startSecondTimer("Allocating second BIE variables' Ms matrix...");
		IMatrix mMs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mMs.set(mAs);
		mMs.mulInMultipleThreads(ai);
		mMs.mulInMultipleThreads(mQdisp);
		mMs.add(mQs);
		setmMs(mMs);
		endSecondTimer();

		if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null
				&& ((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)) {

			print("\n");

			startSecondTimer("Evaluating [C-1] matrix... (IVAR as initial field)");
			IMatrix ic = getmC().inverse();
			endSecondTimer();

			startSecondTimer("Evaluating [Mx.C-1] matrix... (IVAR as initial field)");
			mMx.mulInMultipleThreads(ic);
			endSecondTimer();

			startSecondTimer("Evaluating [Mui.C-1] matrix... (IVAR as initial field)");
			mMui.mulInMultipleThreads(ic);
			endSecondTimer();

			startSecondTimer("Evaluating [Ms.C-1] matrix... (IVAR as initial field)");
			mMs.mulInMultipleThreads(ic);
			endSecondTimer();

		}

		print("\n");

	}

	/** {@inheritDoc} */
	public int getNumberOfCollocationNodes() {
		return ((BemModel) getModel()).getNumberOfActiveNodes();
	}

	/** {@inheritDoc} */
	public boolean getCollocationPointCondition(BemNode ccp) {
		return (ccp.isActive());
	}

	/** {@inheritDoc} */
	public void assembleMatricesRowsForGivenNode(HashMap<String, IMatrix> matrices, BemNode ccp) {

		BemModel model = ((BemModel) getModel());
		BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

		ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

		assembleFirstBIEFreeTerms(matrices, ccp, ccpElements);
		assembleSecondBIEFreeTerms(matrices, ccp, ccpElements, pd.getSecondBIEFormulationKey(ccp));

		for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
			BemElement element = (BemElement) el.next();
			if (element.isActive()) {

				HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
				element.getC(ccp, coefficients, BemElement.FIRST_BIE + BemElement.SECOND_BIE);

				assembleFirstBIE(matrices, ccp, element, ccpElements, coefficients);
				assembleSecondBIE(matrices, ccp, element, ccpElements, coefficients, pd.getSecondBIEFormulationKey(ccp));

			}
		}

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
			getFirstBIEFormulation(ccp).contributionForBoundaryDiagonalInfiniteDomain((BemModel) getModel(), matrices.get(mAdisp), matrices.get(mBdisp), ccp, ccpElements);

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

			// (* 'sharenbn' = a boolean which informs if the element being integrated contains the 'nbn' ( = true) or not ( = false). as an incidence*)
			boolean sharenbn = element.containNodeAsIncidence(nbn);

			// (* Allocating second integral equation self-regular formulation boundary coefficients. *)
			// (* For boundary and internal collocation points. *)
			for (int r = 0; r < ccpEquations.size(); r++) {

				// ----------------------------------------------------------------------------------------------
				// (* Checking if the nearest boundary node is restrained in the "r" DOF direction. *)
				// ----------------------------------------------------------------------------------------------
				if (nbn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
					// >> (* DISPLACEMENT PRESCRIBED. *)
					for (int t = 0; t < nbnElements.size(); t++) {
						ElementNode nearestBoundaryElementNode = nbnElements.get(t).getIncidence().get(nbnElements.get(t).coincidesWithWhichIncidence(nbn));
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
				ElementNode nearestBoundaryElementNode = be.getIncidence().get(be.coincidesWithWhichIncidence(nbn));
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
			ElementNode nearestBoundaryElementNode = be.getIncidence().get(be.coincidesWithWhichIncidence(nbn));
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

		//---------------------------------------------------------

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

							ElementNode ccpElementNode = new ElementNode();
							if (e instanceof BemConstantElement) {
								ccpElementNode = e.getIncidence().get(0);
							} else {
								ccpElementNode = e.getIncidence().get(e.coincidesWithWhichIncidence(ccp));
							}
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

				ElementNode cen = cppInternalElements.get(j).getIncidence().get(cppInternalElements.get(j).coincidesWithWhichIncidence(ccp));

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

	/** {@inheritDoc} */
	public void numberEquations() {
		
		BemModel model = ((BemModel) getModel());

		int nunEqBoundaryDoF = 0;
		int nunExpEqElementNodesDoF = 0;

		int nunBoundaryAndInternalDIV = 0;

		int nunEqInternalDoF = 0;

		for (Node n : model.getNodesList()) {
			BemNode bn = (BemNode) n;

			if (bn.isActive()) {

				if (!bn.isInternal()) {
					for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
						nunEqBoundaryDoF++;
						bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
					}
				}

				if (bn.isInternal()) {
					for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
						nunEqInternalDoF++;
						bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalDoF);
					}
				}

				
					if (model.nodeActiveInitialField(bn)) {	
				
				for (int j = 0; j < bn.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
					nunBoundaryAndInternalDIV++;
					bn.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDIV);
					}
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

		setSizeOfXu(nunEqBoundaryDoF);

		setiSizeEqBoundaryDoF(nunEqBoundaryDoF);
		setiSizeEqInternalDoF(nunEqInternalDoF);
		setSizeOfS(nunBoundaryAndInternalDIV);

		setiSizeExpEqElementNodesDoF(nunExpEqElementNodesDoF);

	}

	/** {@inheritDoc} */
	public IVector getNu() {

		IVector vNu = new IVector(getSizeOfS());

		//TODO
		// (* Apparently the best way is to implement appropriate fundamental solution. *)

		return vNu;

	}
	
	/** {@inheritDoc} */
	public void update() throws Exception {

		// ---------------------------------------------------------------------------------------------
		// (* Extrapolating and setting on model the internal and dual internal variable for boundary. *)
		// (* This method is only called if the second BIE boundary formulation is equal to NONE.  *)

		BemModel model = ((BemModel) getModel());
		BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

		if (pd.getSecondBieKey() != BemProblemDriver.NONE && pd.getSecondBIEBoundaryFormulationKey() == BemProblemDriver.NONE) {
			model.extrapolateToBoundaryNodesSecondAndThirdBIE();
		}

		// ---------------------------------------------------------------------------------------------

		getModel().update();

	}

	/**This method returns a new matrix which is the multiplication of the two given matrices.
	 * The first matrix is considered to be full, the second matrix is considered to be composed by blocks in the diagonal.
	 * @param full A IMatrix.
	 * @param diagonal A IMatrix.
	 * @param blockSize An int.
	 * @return A matrix. */
	public IMatrix specialMatrixReducedMultiplicationFullByDiagonal(IMatrix full, IMatrix diagonal, int blockSize) {

		IMatrix toReturn = new IMatrix(full.getNumRow(), diagonal.getNumCol());

		for (int i1 = 0; i1 < full.getNumRow(); i1++) {
			for (int n = 0; n < diagonal.getNumRow() / blockSize; n++) {
				for (int i = 0; i < blockSize; i++) {
					for (int j = 0; j < blockSize; j++) {

						toReturn.getMatrix()[i1][n * blockSize + j]
								+= full.getMatrix()[i1][n * blockSize + i]
										* diagonal.getMatrix()[n * blockSize + i][n * blockSize + j];

					}
				}
			}
		}

		return toReturn;
	}

}