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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMVonMises;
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
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** A class representing an implicit assembler for a BemModel.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011 */
public class BemImplicitAssembler implements Assembler {

	/**The BemModel of this Assembler.*/
	private BemModel bemModel;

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

	/** Represents the vector Y in the equation: [A]{X} = [B]{Y} + [Q]{So}, derived from the state variable boundary integral equation. */
	private IVector vY;

	/** Represents the initial field vector So in the equation: [A]{X} = [B]{Y} + [Q]{So}, derived from the state variable boundary integral equation. */
	private IVector vSo;

	/** The number of EqBoundaryDoF. */
	private int iSizeEqBoundaryDoF = 0;

	/** The number of EqInternalDoF. */
	private int iSizeEqInternalDoF = 0;

	/** The number of ExpEqBoundaryElementNodesDoF. */
	private int iSizeExpEqBoundaryElementNodesDoF = 0;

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

	/** @return The matrix mNx.*/
	public IMatrix getmNx() {
		return mNx;
	}

	/** @param mNx A matrix.*/
	public void setmNx(IMatrix mNx) {
		this.mNx = mNx;
	}

	/** @return The matrix mMx.*/
	public IMatrix getmMx() {
		return mMx;
	}

	/** @param mMx A matrix.*/
	public void setmMx(IMatrix mMx) {
		this.mMx = mMx;
	}

	/** @return The matrix mNui.*/
	public IMatrix getmNui() {
		return mNui;
	}

	/** @param mNui A matrix.*/
	public void setmNui(IMatrix mNui) {
		this.mNui = mNui;
	}

	/** @return The matrix mMui.*/
	public IMatrix getmMui() {
		return mMui;
	}

	/** @param mMui A matrix.*/
	public void setmMui(IMatrix mMui) {
		this.mMui = mMui;
	}

	/** @return The matrix mNs.*/
	public IMatrix getmNs() {
		return mNs;
	}

	/** @param mNs A matrix.*/
	public void setmNs(IMatrix mNs) {
		this.mNs = mNs;
	}

	/** @return The matrix mMs.*/
	public IMatrix getmMs() {
		return mMs;
	}

	/** @param mMs A matrix.*/
	public void setmMs(IMatrix mMs) {
		this.mMs = mMs;
	}

	/** {@inheritDoc} */	
	public int getSizeOfXu() {
		return bemModel.getNodesList().size() * bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
	}

	/** {@inheritDoc} */	
	public void setSizeOfXu(int a) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/** {@inheritDoc} */
	public int getSizeOfX() {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public void setSizeOfX(int a) {
		// TODO Auto-generated method stub
	}	

	/** @param iSizeEqBoundaryDoF The number of equations.*/
	private void setiSizeEqBoundaryDoF(int iSizeEqBoundaryDoF) {
		this.iSizeEqBoundaryDoF = iSizeEqBoundaryDoF;
	}	

	/** @param iSizeEqInternalDoF The number of equations.*/
	private void setiSizeEqInternalDoF(int iSizeEqInternalDoF) {
		this.iSizeEqInternalDoF = iSizeEqInternalDoF;
	}

	/** @param iSizeExpEqBoundaryElementNodesDoF The number of equations.*/
	private void setiSizeExpEqBoundaryElementNodesDoF(int iSizeExpEqBoundaryElementNodesDoF) {
		this.iSizeExpEqBoundaryElementNodesDoF = iSizeExpEqBoundaryElementNodesDoF;
	}

	/** @return The matrix iSizeEqBoundaryDoF.*/
	public int getiSizeEqBoundaryDoF() {
		return iSizeEqBoundaryDoF;
	}

	/** @return The matrix iSizeEqInternalDoF.*/
	public int getiSizeEqInternalDoF() {
		return iSizeEqInternalDoF;
	}

	/** @return The matrix iSizeExpEqBoundaryElementNodesDoF.*/
	public int getiSizeExpEqBoundaryElementNodesDoF() {
		return iSizeExpEqBoundaryElementNodesDoF;
	}

	/** {@inheritDoc} */
	public boolean isSingular() {
		return isSingular;
	}

	/** {@inheritDoc} */
	public int getSizeOfXp() {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public void setSizeOfXp(int a) {
		// TODO Auto-generated method stub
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
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public void setCuu(IMatrix mCuu) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public IMatrix getCup() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public void setCup(IMatrix mCup) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public IMatrix getCpu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public void setCpu(IMatrix mCpu) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public IMatrix getCpp() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public void setCpp(IMatrix mCpp) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public IVector getNp() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public IVector getNu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setNu(IVector vNu) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public IVector getEp() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getEu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public IVector getXp() {
		// TODO Auto-generated method stub
		return null;
	}
	/** {@inheritDoc}. */
	public void setXp(IVector vXp) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void setXp() {
		// TODO Auto-generated method stub
	}
	
	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {
		// TODO Auto-generated method stub
	}

	/** This method erases the accumulated Xu of the last step. */
	public void zeroXu() {
		BemNode node;
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = (BemNode) nodes.next();
			node.getDgn().getRepresentation().setConstitutiveVariables("VAR", new IVector(bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables()));
		}
	}

	/** {@inheritDoc}. */
	public void update() throws Exception {
		this.bemModel.update();
		zeroXu();
	}

	/** {@inheritDoc}. */
	public IVector getXu() {

		IVector vXu = new IVector(getSizeOfXu());

		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node;
			node = (BemNode) nodes.next();
			IVector nodalEn = (IVector) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
			vXu.add(nodalEn,  node.getNodeValues(Node.EQUATIONS).getIntPointValue().get(0) - 1);

		}
		
		return vXu;

	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCuu() throws Exception {

		// strain 2ndBIE with initial stress Mukherjee (22) 		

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

	/** {@inheritDoc} */
	public IVector getFp() throws Exception {

		// strain 2ndBIE with initial stress Mukherjee (22) 

		IVector vDEn = getDEn();

		IMatrix mC = getmC();

		IVector vDSn = getDSn();

		IMatrix mMs = getmMs();

		IVector auxI = mC.mul(vDEn);

		IVector auxII = vDSn.sub2(auxI);

		IVector auxIII = mMs.mul(auxII);

		IVector fp = auxIII.add2(vDEn);

		fp.scale(-1.0);

		return fp;
	}

	/** {@inheritDoc} */
	public IVector getDEn() throws Exception {
		IVector vDEn = new IVector(getSizeOfXu());
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node;
			node = (BemNode) nodes.next();
			IVector nodalDEn = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables("VAR");
			vDEn.add(nodalDEn , node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return vDEn;
	}

	/** {@inheritDoc} */
	public IVector getDSn() throws Exception {
		IVector vDSn = new IVector(getSizeOfXu());
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node;
			node = (BemNode) nodes.next();
			IVector nodalEn = (IVector) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
			IVector nodalDEn = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables("VAR");
			IVector nodalEnn = nodalEn.add2(nodalDEn);
			IVector nodalSnn = (IVector) node.getDgn().mountDualInternalVariableVector(nodalEnn);
			IVector nodalSn = ((BemAnalysisModel) bemModel.getGlobalAnalysisModel()).reduceToVector((Tensor) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.STRESS_TENSOR));
			IVector nodalDSn = nodalSnn.sub2(nodalSn);
			vDSn.add(nodalDSn , node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return vDSn;
	}

	/** @return The matrix mdSde.of the tangent operator. 
	 * @throws Exception */
	public IMatrix getmdSde() throws Exception {

		IMatrix mdSde = new IMatrix(getSizeOfXu(), getSizeOfXu());
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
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
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = (BemNode) nodes.next();
			IMatrix initialElastic = bemModel.getGlobalAnalysisModel().getDualInternalVariablesOperator(node.getDgn().getMaterial().getPs());
			mC.add(initialElastic, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return mC;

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

	/**  This method sets up the assembler mNs and mMs matrices.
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

		//		long startTime;
		//		long endTime;
		//		float seconds;

		//		startTime = System.currentTimeMillis();
		//		System.out.print("\n\nInverting matrix A...");		
		IMatrix ai = mAdisp.inverse();
		//		endTime = System.currentTimeMillis();
		//		seconds = (endTime - startTime) / 1000F;
		//		System.out.println(" [" + Float.toString(seconds) + " seconds]");

		//		startTime = System.currentTimeMillis();
		//		System.out.print("Allocating boundary values' N matrix...");
		IMatrix mNx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mNx.set(ai);
		mNx.mul(mBdisp);
		setmNx(mNx);
		//		endTime = System.currentTimeMillis();
		//		seconds = (endTime - startTime) / 1000F;
		//		System.out.println(" [" + Float.toString(seconds) + " seconds]");

		//		startTime = System.currentTimeMillis();
		//		System.out.print("Allocating boundary values' M matrix...");
		IMatrix mMx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mMx.set(ai);
		mMx.mul(mQdisp);
		setmMx(mMx);
		//		endTime = System.currentTimeMillis();
		//		seconds = (endTime - startTime) / 1000F;
		//		System.out.println(" [" + Float.toString(seconds) + " seconds]");

		//		startTime = System.currentTimeMillis();
		//		System.out.print("Allocating internal displacements' N matrix...");		
		IMatrix mNui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mNui.set(mAidisp);
		mNui.mul(ai);
		mNui.mul(mBdisp);
		mNui.add(mBidisp);
		setmNui(mNui);
		//		endTime = System.currentTimeMillis();
		//		seconds = (endTime - startTime) / 1000F;
		//		System.out.println(" [" + Float.toString(seconds) + " seconds]");

		//		startTime = System.currentTimeMillis();
		//		System.out.print("Allocating internal displacements' M matrix...");
		IMatrix mMui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mMui.set(mAidisp);
		mMui.mul(ai);
		mMui.mul(mQdisp);
		mMui.add(mQidisp);
		setmMui(mMui);
		//		endTime = System.currentTimeMillis();
		//		seconds = (endTime - startTime) / 1000F;
		//		System.out.println(" [" + Float.toString(seconds) + " seconds]");

		//		startTime = System.currentTimeMillis();
		//		System.out.print("Allocating second BIE variables' N matrices...");
		IMatrix mNs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mNs.set(mAs);
		mNs.mul(ai);
		mNs.mul(mBdisp);
		mNs.add(mBs);
		setmNs(mNs);
		//		endTime = System.currentTimeMillis();
		//		seconds = (endTime - startTime) / 1000F;
		//		System.out.println(" [" + Float.toString(seconds) + " seconds]");

		//		startTime = System.currentTimeMillis();
		//		System.out.print("Allocating second BIE variables' M matrices...");
		IMatrix mMs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mMs.set(mAs);
		mMs.mul(ai);
		mMs.mul(mQdisp);
		mMs.add(mQs);		
		setmMs(mMs);
		//		endTime = System.currentTimeMillis();
		//		seconds = (endTime - startTime) / 1000F;
		//		System.out.print(" [" + Float.toString(seconds) + " seconds]");

	}

	/** @return The vector vSo.*/
	public IVector getvSo() {
		this.setvSo();
		return vSo;
	}

	/** @param vSo A vector.*/
	public void setvSo(IVector vSo) {
		this.vSo = vSo;
	}

	/** This method sets up the assembler vSo vector (initial field vector) using the information stored in the "PreviousVariables"
    map of each cell's element nodes with the key "INITIALFIELD". */
	public void setvSo() {

		IVector vSo = new IVector(getSizeOfXu());

		BemNode node;
		int iDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {

			node = (BemNode) nodes.next();

			if (node.getDgn().getRepresentation().getPreviousVariables().containsKey("INITIALFIELD")) {
				IVector nodalResidualDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("INITIALFIELD");

				for (int j = 0; j < iDIV; j++) {

					double dsigma = nodalResidualDualInternalVariables.getElement(j);
					int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j);
					vSo.setElement(tempRow - 1, dsigma);

				}		
			}
		}

		setvSo(vSo);

	}

	/** @return The vector vY.*/
	public IVector getvY() {
		this.setvY();
		return vY;
	}

	/** @param vY A vector.*/
	public void setvY(IVector vY) {
		this.vY = vY;
	}

	/** This method sets up the assembler vY vector.
	 <p> Also sets up:
	 <p> - the prescribed displacements values in the correspondent NODE'S map with the key "STATE VARIABLE".
	 <p> - the prescribed tractions values in the correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
	 <p> OBS. this procedure is done for the model unknowns values in the sister method setXu(), after the solving of the system. */
	public void setvY() {

		IVector vY = new IVector(getiSizeExpEqBoundaryElementNodesDoF());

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
							vY.setElement(tempRow - 1, dt);

						} else {

							if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

								double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);

								int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
								vY.setElement(tempRow - 1, du);
							}
						}
					}
				}
			}		
		}

		setvY(vY);	

	}

	/** Assemble the matrix system.
	<p> [Adisp]{X} = [Bdisp]{Y} + [Qdisp]{So}
	<p> {Int.Disp} = [Aidisp]{X} + [Bidisp]{Y} + [Qidisp]{So}
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So} */
	public void assembleMatrices() {

		//long startTime;
		//long endTime;
		//float seconds;
		//startTime = System.currentTimeMillis();

		// -----------------------------------------------------------------------------------
		// (* Creating first level matrices [A, B and Q] for the implicit formulation. *)
		// -----------------------------------------------------------------------------------		

		// [A] = (number of boundary nodes)*(DOF per node) x (number of boundary nodes)*(DOF per node)
		IMatrix mAdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeEqBoundaryDoF());		
		// [B] = (number of boundary nodes)*(DOF per node) x (number of boundary Element-nodes)*(DOF per node)
		IMatrix mBdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeExpEqBoundaryElementNodesDoF());		
		// [Q] = (number of boundary nodes)*(DOF per node) x (number of boundary and internal nodes)*(NDIV per node)
		IMatrix mQdisp = new IMatrix(getiSizeEqBoundaryDoF(), getSizeOfXu());		
		// [Ai] = (number of internal nodes)*(DOF per node) x (number of boundary nodes)*(DOF per node)
		IMatrix mAidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeEqBoundaryDoF());				
		// [Bi] = (number of internal nodes)*(DOF per node) x (number of boundary Element-nodes)*(DOF per node)
		IMatrix mBidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeExpEqBoundaryElementNodesDoF());		
		// [Qi] = (number of internal nodes)*(DOF per node) x (number of boundary and internal nodes)*(NDIV per node)
		IMatrix mQidisp = new IMatrix(getiSizeEqInternalDoF(), getSizeOfXu());		
		// [As] = (number of boundary and internal nodes)*(NDIV per node) x (number of boundary nodes)*(DOF per node)
		IMatrix mAs = new IMatrix(getSizeOfXu(), getiSizeEqBoundaryDoF());		
		// [Bs] = (number of boundary and internal nodes)*(NDIV per node) x (number of boundary Element-nodes)*(DOF per node)
		IMatrix mBs = new IMatrix(getSizeOfXu(), getiSizeExpEqBoundaryElementNodesDoF());		
		// [Qs] = (number of boundary and internal nodes)*(NDIV per node) x (number of boundary and internal nodes)*(NDIV per node)
		IMatrix mQs = new IMatrix(getSizeOfXu(), getSizeOfXu());

		// (* Loop over all nodes, collocation points. Boundary and internal. *).
		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			//long startTimeCP;
			//long endTimeCP;
			//float secondsCP;
			//startTimeCP = System.currentTimeMillis();

			// (* 'ccp' = current collocation point. *)			
			BemNode ccp = (BemNode) nodeslist.next();
			ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();			
			ArrayList<Integer> ccpDIVEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();


			// (* 'nbn' = the nearest boundary node from 'ccp'. If 'ccp' is a boundary node, 'nbn' = 'ccp'. *)
			BemNode nbn = getNearestBoundaryNode(ccp);			
			ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

			BemAnalysisModel am = (BemAnalysisModel) bemModel.getGlobalAnalysisModel();
			int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
			int ccpDIV = am.getNumberOfDualInternalVariables();			

			// (* 'nbnElements' = a list with all the boundary elements which share nbn. *)
			ArrayList<BemElement> nbnElements = getBoundaryNodeElements(nbn);

			diagonalTerms.contributionForBoundaryDiagonalClassicalFreeTermImplicit(mAdisp, mBdisp, ccp, nbnElements);

			// (* Referencing transformation matrices of the displacement gradient. See AnalysisModel classes. *)
			IMatrix mT = am.getDisplacementGradientTStressMatrix(ccp.getDgn().getMaterial().getMaterialValues());
			IMatrix mRecoveryT = ((BemProblemDriver) bemModel.getProblemDriver()).getDisplacementGradientSecondBIETMatrix(ccp, am);

			// (* Allocating second integral equation initial field free-term coefficients. *).			
			IMatrix mFreeTerm = ((BemProblemDriver) bemModel.getProblemDriver()).getFundamentalSolution().getSecondBIEFreeTerm(((BemProblemDriver) bemModel.getProblemDriver()).getSecondBIEFreeTerm(), ccp.getDgn().getMaterial().getMaterialValues());
			double aux = 0.0;
			if (ccp.isInternal()) { aux = 1.0; } else { aux = 0.5; }
			for (int i = 0; i < ccpDIV; i++) {
				for (int k = 0; k < ccpDIV; k++) {
					mQs.addElement(ccpDIVEquations.get(i) - 1, ccpDIVEquations.get(k) - 1, aux * mFreeTerm.getElement(i, k));
				}
			}

			// (* Loop over elements. Boundary and internal elements, cells. *).
			ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
			while (elementslist.hasNext()) {		

				BemElement element = (BemElement) elementslist.next();

				if (!element.isInternal()) {

					// (* Elements *)
					// (* Evaluating the boundary coefficients of the first and second integral equations. *)
					HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
					element.getFirstBIEBoundaryCoefficients(ccp, coefficients);
					element.getSecondBIEBoundaryCoefficients(ccp, coefficients);

					diagonalTerms.contributionForDiagonalTermsImplicit(mAdisp, mBdisp, mAidisp, mBidisp, ccp, nbn, element, coefficients, nbnElements, bemModel.getNumberOfBoundaryElements());

					IMatrix mUij = coefficients.get(BemElement.FIRST_BIE_FIRST_KERNEL);
					IMatrix mTij = coefficients.get(BemElement.FIRST_BIE_SECOND_KERNEL);				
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
						int cenDoF = cen.getNumberOfDegreesOfFreedom();

						ArrayList<Integer> cenEquations = cen.getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
						ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

						// (*Allocating first integral equation boundary coefficients. *)
						if (!ccp.isInternal()) {

							// (* The 'ccp' is a boundary point. *)
							for (int k = 0; k < ccpDoF; k++) {
								for (int r = 0; r < cenDoF; r++) {

									// ----------------------------------------------------------------------------------------------
									// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
									// ----------------------------------------------------------------------------------------------
									if (cen.getNode().getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
										// >> (* DISPLACEMENT PRESCRIBED. *)
										mBdisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, -mTij.getElement(k, cenDoF * alpha + r));
									} else {
										// >> (* DISPLACEMENT NOT PRESCRIBED. *)
										mAdisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, mTij.getElement(k, cenDoF * alpha + r));
									}

									// --------------------------------------------------------------------------------------------------
									// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
									// --------------------------------------------------------------------------------------------------
									if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
										// >> (* TRACTION PRESCRIBED. *)
										mBdisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mUij.getElement(k, cenDoF * alpha + r));
									} else {
										// >> (* TRACTION NOT PRESCRIBED. *)
										mAdisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, -mUij.getElement(k, cenDoF * alpha + r));
									}
								}								
							}			

						} else {

							// (* The 'ccp' is a internal point. *)
							for (int k = 0; k < ccpDoF; k++) {
								for (int r = 0; r < cenDoF; r++) {

									// ----------------------------------------------------------------------------------------------
									// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
									// ----------------------------------------------------------------------------------------------
									if (cen.getNode().getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
										// >> (* DISPLACEMENT PRESCRIBED. *)
										mBidisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, -mTij.getElement(k, cenDoF * alpha + r));
									} else {
										// >> (* DISPLACEMENT NOT PRESCRIBED. *)
										mAidisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, -mTij.getElement(k, cenDoF * alpha + r));
									}

									// --------------------------------------------------------------------------------------------------
									// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
									// --------------------------------------------------------------------------------------------------
									if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
										// >> (* TRACTION PRESCRIBED. *)
										mBidisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mUij.getElement(k, cenDoF * alpha + r));
									} else {
										// >> (* TRACTION NOT PRESCRIBED. *)
										mAidisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, mUij.getElement(k, cenDoF * alpha + r));
									}
								}
							}
						}

						// (* Allocating second integral equation boundary coefficients. *)
						// (* For boundary and internal collocation points. *)
						for (int i = 0; i < ccpDIV; i++) {
							for (int r = 0; r < cenDoF; r++) {

								// ----------------------------------------------------------------------------------------------
								// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
								// ----------------------------------------------------------------------------------------------
								if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
									// >> (* DISPLACEMENT PRESCRIBED. *)
									mBs.addElement(ccpDIVEquations.get(i) - 1, cenExpEquations.get(r) - 1, -mSij.getElement(i, cenDoF * alpha + r));
								} else {
									// >> (* DISPLACEMENT NOT PRESCRIBED. *)
									mAs.addElement(ccpDIVEquations.get(i) - 1, cenEquations.get(r) - 1, -mSij.getElement(i, cenDoF * alpha + r));
								}

								// --------------------------------------------------------------------------------------------------
								// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
								// --------------------------------------------------------------------------------------------------
								if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
									// >> (* TRACTION PRESCRIBED. *)
									mBs.addElement(ccpDIVEquations.get(i) - 1, cenExpEquations.get(r) - 1, mDij.getElement(i, cenDoF * alpha + r));								
								} else {
									// >> (* TRACTION NOT PRESCRIBED. *)
									mAs.addElement(ccpDIVEquations.get(i) - 1, cenEquations.get(r) - 1, mDij.getElement(i, cenDoF * alpha + r));
								}
							}
						}
					}

					// (* Allocating second integral equation self-regular formulation boundary coefficients. *)
					// (* For boundary and internal collocation points. *)
					for (int r = 0; r < ccpDoF; r++) {

						// ----------------------------------------------------------------------------------------------
						// (* Checking if the nearest boundary node is restrained in the "r" DOF direction. *)
						// ----------------------------------------------------------------------------------------------						
						if (nbn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
							// >> (* DISPLACEMENT PRESCRIBED. *)
							for (int t = 0; t < nbnElements.size(); t++) {
								ElementNode nearestBoundaryElementNode = nbnElements.get(t).getIncidence().get(nbnElements.get(t).whichNode(nbn));
								ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
								for (int k = 0; k < ccpDIV; k++) {
									double coefficient = mS.getElement(k, r);
									mBs.addElement(ccpDIVEquations.get(k) - 1, nbnExpEquations.get(r) - 1, coefficient / nbnElements.size());
								}
							}
						} else {
							// >> (* DISPLACEMENT NOT PRESCRIBED. *)
							for (int i = 0; i < ccpDIV; i++) {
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
						for (int i = 0; i < ccpDIV; i++) {
							for (int r = 0; r < ccpDoF; r++) {

								double coefficient = mSXxiA.getElement(i, r) - mSXpA.getElement(i, r) - mDNTA.getElement(i, r);								
								coefficient = coefficient / auxUkmNbnElements.size();
								
								if (sharenbn) {	coefficient = coefficient + mRecoveryTA.getElement(i, r) / nbnElements.size(); }

								// --------------------------------------------------------------------------------------------------
								// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
								// --------------------------------------------------------------------------------------------------
								if (nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
									// >> (* TRACTION PRESCRIBED. *)
									mBs.addElement(ccpDIVEquations.get(i) - 1, nbnExpEquations.get(r) - 1, coefficient);								
								} else {
									// >> (* TRACTION NOT PRESCRIBED. *)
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

					// (* Cells *)
					// (* Evaluating the domain coefficients of the first and second integral equations. *)					
					HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
					element.getFirstBIEDomainCoefficients(ccp, coefficients);
					element.getSecondBIEDomainCoefficients(ccp, coefficients);
					IMatrix mRijk = coefficients.get(BemElement.FIRST_BIE_THIRD_KERNEL);
					IMatrix mVeijkl = coefficients.get(BemElement.SECOND_BIE_THIRD_KERNEL);

					int iDIV = element.getAnalysisModel().getNumberOfDualInternalVariables();

					for (int i = 0; i < element.getIncidence().size(); i++) {

						// (* 'ccn' = current cell node. *)
						ElementNode ccn = element.getIncidence().get(i);
						ArrayList<Integer> ccnDIVEquations = ccn.getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

						for (int r = 0; r < iDIV; r++) {

							// (* Allocating first integral equation domain coefficients. For boundary and internal collocation points. *)							
							for (int k = 0; k < ccpDoF; k++) {
								if (ccp.isInternal()) {
									mQidisp.addElement(ccpEquations.get(k) - 1, ccnDIVEquations.get(r) - 1, mRijk.getElement(k, iDIV * i + r));
								} else {									
									mQdisp.addElement(ccpEquations.get(k) - 1, ccnDIVEquations.get(r) - 1, mRijk.getElement(k, iDIV * i + r));
								}
							}

							// (* Allocating second integral equation domain coefficients. For boundary and internal collocation points. *)							
							for (int k = 0; k < ccpDIV; k++) {	
								mQs.addElement(ccpDIVEquations.get(k) - 1, ccnDIVEquations.get(r) - 1, mVeijkl.getElement(k, iDIV * i + r));								
							}
						}
					}
				}
			}

			//endTimeCP = System.currentTimeMillis();
			//secondsCP = (endTimeCP - startTimeCP) / 1000F;			
			//System.out.println("CP: " + ccp.getLabel() + " [" + Float.toString(secondsCP) + " seconds]");

		}

		//endTime = System.currentTimeMillis();
		//seconds = (endTime - startTime) / 1000F;
		//System.out.println("Assembled in " + Float.toString(seconds) + " seconds.\n");

		setmNsAndmMs(mAdisp, mBdisp, mQdisp, mAidisp, mBidisp, mQidisp, mAs, mBs, mQs);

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

		int nunEqBoundaryDoF = 0;
		int nunExpEqBoundaryElementNodesDoF = 0;
		int nunEqInternalDoF = 0;		
		int nunBoundaryAndInternalDIV = 0;

		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {			
			node = (BemNode) nodes.next();

			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				if (node.isInternal()) {
					nunEqInternalDoF++;
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalDoF);
				} else {
					nunEqBoundaryDoF++;					
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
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
						nunExpEqBoundaryElementNodesDoF++;					
						elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqBoundaryElementNodesDoF);
					}
				}
			}
		}

		setiSizeEqBoundaryDoF(nunEqBoundaryDoF);
		setiSizeEqInternalDoF(nunEqInternalDoF);
		setiSizeExpEqBoundaryElementNodesDoF(nunExpEqBoundaryElementNodesDoF);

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

	/** {@inheritDoc} */	
	public IVector setProportionalLoad() throws Exception {

		IVector p = new IVector(getSizeOfXu());

		p = getmNs().mul(getvY());

		p.scale(-1.0);

		return p;

	}

	/** {@inheritDoc} */	
	public IVector setProportionalLoad(double time) throws Exception {
		IVector efv = new IVector(this.getSizeOfXu());
		efv.zero();
		efv.mul(this.getmNs(), this.getvY());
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

	/** {@inheritDoc}. */
	public void addLoading(LoadCombination lc) {
		addLoading(lc, 0.0);
	}

	/** {@inheritDoc} */
	public void assignInitialState() {
		// TODO Auto-generated method stub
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