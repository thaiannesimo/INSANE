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
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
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

/** A class representing an assembler BemModel equation Ax" + Bx' + Cx = R - F.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */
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

	/** Indicates if the equation system is singular or not.*/
	private boolean isSingular = false;

	/** The number of EqBoundaryDoF. */
	private int iSizeEqBoundaryDoF = 0;

	/** The number of EqInternalDoF. */
	private int iSizeEqInternalDoF = 0;

	/** The number of ExpEqBoundaryElementNodesDoF. */
	private int iSizeExpEqBoundaryElementNodesDoF = 0;

	/** The number of BoundaryAndInternalDIV. */
	private int iSizeBoundaryAndInternalDIV = 0;	

	/** {@inheritDoc} */
	public void setSingular(boolean a) {
		isSingular = a;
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
		return getiSizeBoundaryAndInternalDIV();
	}

	/** {@inheritDoc} */	
	public void setSizeOfXu(int a) {
		this.setiSizeBoundaryAndInternalDIV(a);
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

	/** @param iSizeBoundaryAndInternalDIV The number of equations.*/
	private void setiSizeBoundaryAndInternalDIV(int iSizeBoundaryAndInternalDIV) {
		this.iSizeBoundaryAndInternalDIV = iSizeBoundaryAndInternalDIV;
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

	/** @return The matrix iSizeBoundaryAndInternalDIV.*/
	public int getiSizeBoundaryAndInternalDIV() {
		return iSizeBoundaryAndInternalDIV;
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
	public IVector getXu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {
		// TODO Auto-generated method stub
	}	

	/** {@inheritDoc}. */
	public IMatrix getIncrementalCuu() throws Exception {

		IMatrix mE = getmE();

		IMatrix mI = new IMatrix(mE.getNumRow(), mE.getNumCol());

		IMatrix mCt = new IMatrix(mE.getNumRow(), mE.getNumCol());
		mCt.set(mE);

		IMatrix mAux1 = new IMatrix(mE.getNumRow(), mE.getNumCol());
		mAux1.set(mE);
		mAux1.sub(this.getmdSde());

		IMatrix mAux2 = new IMatrix(mE.getNumRow(), mE.getNumCol());
		mAux2.set(mMs);
		mAux2.add(mI);
		mAux2.mul(mAux1);

		mCt.sub(mAux2);

		return mCt;
	}

	/** @return The matrix mdSde.of the tangent operator: ( [E] - [Mb] * [ [E] - [dS/de] ] ). 
	 * @throws Exception */
	public IMatrix getmdSde() throws Exception {

		int n = bemModel.getNodesList().size() * bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		IMatrix mdSde = new IMatrix(n, n);

		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node;
			node = (BemNode) nodes.next();			
			IMatrix nodaldSde = node.getDgn().mountCt();
			mdSde.addMatrix(nodaldSde, getNodeDIVEquations(node)[0] - 1, getNodeDIVEquations(node)[0] - 1);
		}
		return mdSde;
	}

	/** This method returns the assembler mE matrix (initial stiffness matrix).
	 * @return mE Matrix. */
	public IMatrix getmE() {

		IMatrix mE = new IMatrix(getiSizeBoundaryAndInternalDIV(), getiSizeBoundaryAndInternalDIV());

		BemNode node;
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {

			node = (BemNode) nodes.next();

			// ----------------------------------------------------------------------
			// following code still specific for elasticity 2D, yet to generalize!
			// GET INITIAL CONSTITUTIVE MATRIX FROM THE CONSTITUTIVE MODEL.

			HashMap<String, Double> matValues = node.getDgn().getMaterial().getMaterialValues();
			double dE = matValues.get("ELASTICITY");
			double dNu = matValues.get("POISSON");
			double c = dE / (1.0 + dNu);
			double lambda = (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));
			double mi = dE / (2.0 * (1.0 + dNu));

			IMatrix initialElastic = new IMatrix(3, 3);
			initialElastic.setZero();

			initialElastic.setElement(0, 0, c + lambda);
			initialElastic.setElement(0, 1, lambda);
			initialElastic.setElement(0, 2, 0);

			initialElastic.setElement(1, 0, lambda);
			initialElastic.setElement(1, 1, c + lambda);
			initialElastic.setElement(1, 2, 0);

			initialElastic.setElement(2, 0, 0);
			initialElastic.setElement(2, 1, 0);
			initialElastic.setElement(2, 2, 2 * mi);

			// ----------------------------------------------------------------------

			mE.addMatrix(initialElastic, getNodeDIVEquations(node)[0] - 1, getNodeDIVEquations(node)[0] - 1);

		}		
		return mE;
	}

	/** This method evaluated the unbalanced elastic stress states given a strain state vector.
	 * @param ve The current strain state vector.
	 * @return The unbalanced stress vector. */
	public IVector getUnbalancedElasticStress(IVector ve) {

		IMatrix mE = getmE();

		IVector vSo = new IVector(getiSizeBoundaryAndInternalDIV());	
		vSo.mul(mE, ve);

		IVector vF = new IVector(getiSizeBoundaryAndInternalDIV());

		vF.mul(mNs, vY);

		vSo.sub(vF);

		return vSo;

	}

	/** This method evaluated the unbalanced tangential stress states given a strain state vector.
	 * @return The unbalanced stress vector. 
	 * @throws Exception */
	public IVector getUnbalancedTangentialStress() throws Exception {

		IVector vSo = new IVector(getiSizeBoundaryAndInternalDIV());

		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node;
			node = (BemNode) nodes.next();

			IVector vInternalVariables =  (IVector) node.getDgn().getRepresentation().getPreviousVariables("STRAINS");
			IVector vTangentialDualInternalVarables =  (IVector) node.getDgn().getRepresentation().getPreviousVariables("STRESSES");

			IMatrix mNodaldCs = node.getDgn().mountCs();			

			IVector vNodaldS = mNodaldCs.mul(vInternalVariables);
			vTangentialDualInternalVarables.sub(vNodaldS);

			vSo.add2(vTangentialDualInternalVarables, getNodeDIVEquations(node)[0] - 1);
		}

		return vSo;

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

		IVector vSo = new IVector(getiSizeBoundaryAndInternalDIV());

		BemNode node;
		int iDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {

			node = (BemNode) nodes.next();			
			IVector nodalResidualDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("INITIALFIELD");

			for (int j = 0; j < iDIV; j++) {

				double dsigma = nodalResidualDualInternalVariables.getElement(j);
				int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j);
				vSo.setElement(tempRow - 1, dsigma);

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


		IMatrix mAdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeEqBoundaryDoF());
		// [A] = (number of boundary nodes)*(DOF per node) x (number of boundary nodes)*(DOF per node)		
		mAdisp.setZero();
		IMatrix mBdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeExpEqBoundaryElementNodesDoF());
		// [B] = (number of boundary nodes)*(DOF per node) x (number of boundary Element-nodes)*(DOF per node)
		mBdisp.setZero();
		IMatrix mQdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeBoundaryAndInternalDIV());
		// [Q] = (number of boundary nodes)*(DOF per node) x (number of boundary and internal nodes)*(NDIV per node)
		mQdisp.setZero();
		IMatrix mAidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeEqBoundaryDoF());
		// [Ai] = (number of internal nodes)*(DOF per node) x (number of boundary nodes)*(DOF per node)
		mAidisp.setZero();
		IMatrix mBidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeExpEqBoundaryElementNodesDoF());
		// [Bi] = (number of internal nodes)*(DOF per node) x (number of boundary Element-nodes)*(DOF per node)
		mBidisp.setZero();
		IMatrix mQidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeBoundaryAndInternalDIV());
		// [Qi] = (number of internal nodes)*(DOF per node) x (number of boundary and internal nodes)*(NDIV per node)
		mQidisp.setZero();
		IMatrix mAs = new IMatrix(getiSizeBoundaryAndInternalDIV(), getiSizeEqBoundaryDoF());
		// [As] = (number of boundary and internal nodes)*(NDIV per node) x (number of boundary nodes)*(DOF per node)
		mAs.setZero();
		IMatrix mBs = new IMatrix(getiSizeBoundaryAndInternalDIV(), getiSizeExpEqBoundaryElementNodesDoF());
		// [Bs] = (number of boundary and internal nodes)*(NDIV per node) x (number of boundary Element-nodes)*(DOF per node)
		mBs.setZero();
		IMatrix mQs = new IMatrix(getiSizeBoundaryAndInternalDIV(), getiSizeBoundaryAndInternalDIV());
		// [Qs] = (number of boundary and internal nodes)*(NDIV per node) x (number of boundary and internal nodes)*(NDIV per node)
		mQs.setZero();

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			//long startTimeCP;
			//long endTimeCP;
			//float secondsCP;
			//startTimeCP = System.currentTimeMillis();

			// ccp = current collocation point
			BemNode ccp = (BemNode) nodeslist.next();			

			// nbn = the nearest boundary node from ccp (if ccp is a boundary node, nbn=ccp)
			BemNode nbn = getNearestBoundaryNode(ccp);

			BemAnalysisModel am = (BemAnalysisModel) bemModel.getGlobalAnalysisModel();

			int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
			int ccpDIV = am.getNumberOfDualInternalVariables();
			int [] ccpEquations = getNodeEquations(ccp);
			int [] ccpDIVEquations = getNodeDIVEquations(ccp);			
			int [] nbnEquations = getNodeEquations(nbn);
			//int [] nbnDIVEquations = getNodeDIVEquations(nbn);

			// nbnElements = a list with the boundary elements that share nbn
			ArrayList<BemBoundaryElement> nbnElements = getBoundaryNodeElements(nbn);

			// For 2D PLANE STRAIN:
			//
			// G = Shear modulus; Nu = Poisson coefficient; C = 2 * G * Nu / (1 - 2 * Nu)
			// 
			//                   | 1 | 0 | 0 | 0 |  0  | 0.5 |
			// transpose[Tikm] = |---------------------------|
			//                   | 0 | 0 | 0 | 1 | 0.5 |  0  |
			//
			//          
			//           |  2 * G + C  |     0    |    0    |     G      |
			//           | --------------------------------------------- |
			//           |      0      |     C    |    G    |     0      |
			// [Tpokm] = | --------------------------------------------- |
			//           |      0      |     G    |    C    |     0      |
			//           | --------------------------------------------- |
			//           |      G      |     0    |    0    | 2 * G + C  |
			//

			IMatrix mTikm = am.getDisplacementGradientReducedSecondBIEVariableRelationMatrix(ccp.getDgn().getMaterial().getMaterialValues(), ((BemProblemDriver) bemModel.getProblemDriver()).getBieChoice());
			IMatrix mTpokm = am.getDisplacementGradientExpandedStressRelationMatrix(ccp.getDgn().getMaterial().getMaterialValues());

			// allocating strain BIE coefficients. Initial strain Free Term contribution.
			IMatrix mFreeTerm = ((BemProblemDriver) bemModel.getProblemDriver()).getFundamentalSolution().getFreeTerm(((BemProblemDriver) bemModel.getProblemDriver()).getFreeTerm(), ccp.getDgn().getMaterial().getMaterialValues());
			for (int i = 0; i < ccpDIV; i++) {
				for (int k = 0; k < ccpDIV; k++) {
					if (ccp.isInternal()) {
						mQs.addElement(ccpDIVEquations[i] - 1, ccpDIVEquations[k] - 1, mFreeTerm.getElement(i, k));	
					} else {
						mQs.addElement(ccpDIVEquations[i] - 1, ccpDIVEquations[k] - 1, (0.5 * mFreeTerm.getElement(i, k)));
					}
				}
			}

			ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
			while (elementslist.hasNext()) {		

				Element element = elementslist.next();

				// Only boundary elements. Not include internal cells in the following:
				if (element instanceof BemBoundaryElement) {

					// bemElement = current boundary element for integration
					BemBoundaryElement bemElement = (BemBoundaryElement) element;
					// elementNodes = number of nodes of the element being integrated
					int elementNodes = bemElement.getIncidence().size();
					// iDoFPerElemNode = number of DOF of first node of the element being integrated
					int iDoFPerElemNode = bemElement.getNode(0).getNumberOfDegreesOfFreedom();
					// sharenbn = true --> the element being integrated contains the regularizing point P of Self-regular formulation
					boolean sharenbn = bemElement.containNode(nbn);

					// Evaluating all coefficients of the current element considering the current collocation point.
					HashMap<String, IMatrix> nodeMapOfCofficients = bemElement.getC(ccp);					
					IMatrix mUij = nodeMapOfCofficients.get(BemBoundaryElement.DISP_BIE_FIRST_KERNEL);
					IMatrix mTij = nodeMapOfCofficients.get(BemBoundaryElement.DISP_BIE_SECOND_KERNEL);
					IMatrix mTijSR = nodeMapOfCofficients.get(BemBoundaryElement.SR_DISP_BIE_SECOND_FUNDSOL);					
					IMatrix mSeij = nodeMapOfCofficients.get(BemBoundaryElement.SECOND_BIE_SECOND_KERNEL);
					IMatrix mDeij = nodeMapOfCofficients.get(BemBoundaryElement.SECOND_BIE_FIRST_KERNEL);
					IMatrix mSeijSR = nodeMapOfCofficients.get(BemBoundaryElement.SR_SECOND_BIE_SECOND_KERNEL);
					IMatrix mxSeijSR = nodeMapOfCofficients.get(BemBoundaryElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL);
					IMatrix mnDeijSR = nodeMapOfCofficients.get(BemBoundaryElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL);

					for (int alpha = 0; alpha < elementNodes; alpha++) {

						// cen = current element node
						ElementNode cen = bemElement.getIncidence().get(alpha);
						int [] cenEquations = getNodeEquations(cen);
						int [] cenExpEquations = getElementNodeExpEquations(cen);

						// allocating displacement BIE coefficients
						if (!ccp.isInternal()) {
							// in this case, the collocation point is a boundary point
							for (int k = 0; k < ccpDoF; k++) {
								for (int r = 0; r < ccpDoF; r++) {
									if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
										// in  this case, displacement is prescribed in the current DOF of field point
										mBdisp.addElement(ccpEquations[k] - 1, cenExpEquations[r] - 1, -mTij.getElement(k, iDoFPerElemNode * alpha + r));
									} else { mAdisp.addElement(ccpEquations[k] - 1, cenEquations[r] - 1, mTij.getElement(k, iDoFPerElemNode * alpha + r)); }
									if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
										// in this case, traction is prescribed in the current DOF of field point
										mBdisp.addElement(ccpEquations[k] - 1, cenExpEquations[r] - 1, mUij.getElement(k, iDoFPerElemNode * alpha + r));
									} else { mAdisp.addElement(ccpEquations[k] - 1, cenEquations[r] - 1, -mUij.getElement(k, iDoFPerElemNode * alpha + r)); }
								}
							}
						} else {
							// in this case, the collocation point is an internal point
							for (int k = 0; k < ccpDoF; k++) {
								for (int r = 0; r < ccpDoF; r++) {
									if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
										// in  this case, displacement is prescribed in the current DOF of field point
										mBidisp.addElement(ccpEquations[k] - 1, cenExpEquations[r] - 1, -mTij.getElement(k, iDoFPerElemNode * alpha + r));
									} else { mAidisp.addElement(ccpEquations[k] - 1, cenEquations[r] - 1, -mTij.getElement(k, iDoFPerElemNode * alpha + r)); }
									if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
										// in this case, traction is prescribed in the current DOF of field point
										mBidisp.addElement(ccpEquations[k] - 1, cenExpEquations[r] - 1, mUij.getElement(k, iDoFPerElemNode * alpha + r));
									} else { mAidisp.addElement(ccpEquations[k] - 1, cenEquations[r] - 1, mUij.getElement(k, iDoFPerElemNode * alpha + r)); }
								}
							}
						}

						// allocating strain BIE coefficients
						for (int i = 0; i < ccpDIV; i++) {
							for (int r = 0; r < ccpDoF; r++) {
								if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
									// in  this case, displacement is prescribed in the current DOF of field point
									mBs.addElement(ccpDIVEquations[i] - 1, cenExpEquations[r] - 1, -mSeij.getElement(i, iDoFPerElemNode * alpha + r));
								} else { mAs.addElement(ccpDIVEquations[i] - 1, cenEquations[r] - 1, -mSeij.getElement(i, iDoFPerElemNode * alpha + r)); }

								if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
									// in this case, traction is prescribed in the current DOF of field point
									mBs.addElement(ccpDIVEquations[i] - 1, cenExpEquations[r] - 1, mDeij.getElement(i, iDoFPerElemNode * alpha + r));								
								} else { mAs.addElement(ccpDIVEquations[i] - 1, cenEquations[r] - 1, mDeij.getElement(i, iDoFPerElemNode * alpha + r)); }
							}
						}

						// end line of alpha (number of element nodes) loop.
					}

					// -----------------------------------------
					// Self regular formulation terms.
					// -----------------------------------------

					for (int r = 0; r < ccpDoF; r++) {
						if (nbn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
							// in this case, displacement is prescribed in the current DOF of the regularizing boundary point P of self-regular formulation
							for (int t = 0; t < nbnElements.size(); t++) {
								// loop t on boundary elements that share P
								// nearestBoundaryElementNode = P
								ElementNode nearestBoundaryElementNode = nbnElements.get(t).getIncidence().get(nbnElements.get(t).whichNode(nbn));
								int [] nbenExpEquations = getElementNodeExpEquations(nearestBoundaryElementNode);

								// allocating displacement SR BIE coefficients
								for (int k = 0; k < ccpDoF; k++) {								
									double coefficient = mTijSR.getElement(k, r);
									if (ccp.isInternal()) {
										// in this case, the collocation point is an internal point
										IMatrix mAux = new IMatrix(ccpDoF, ccpDoF);
										mAux.scale(1.0 / bemModel.getElementsListSize());
										// [nAux] = [I] / (Total number of boundary elements)
										coefficient = coefficient + mAux.getElement(k, r);
										// coefficient --> u(P) + u(P) * Sum (Tij)e
										mBidisp.addElement(ccpEquations[k] - 1, nbenExpEquations[r] - 1, coefficient / nbnElements.size());
									} else {
										// in this case, the collocation point is a boundary point
										mBdisp.addElement(ccpEquations[k] - 1, nbenExpEquations[r] - 1, -coefficient / nbnElements.size());												
									}											
								}

								// allocating strain SR BIE coefficients
								for (int k = 0; k < ccpDIV; k++) {
									double coefficient = mSeijSR.getElement(k, r);
									mBs.addElement(ccpDIVEquations[k] - 1, nbenExpEquations[r] - 1, coefficient / nbnElements.size());
								}
							}
						} else {
							// in this case, traction is prescribed in the current DOF of the regularizing boundary point P of self-regular formulation

							// allocating displacement SR BIE coefficients
							for (int k = 0; k < ccpDoF; k++) {
								double coefficient = mTijSR.getElement(k, r);
								if (ccp.isInternal()) {
									// in this case, the collocation point is an internal point
									IMatrix mAux = new IMatrix(ccpDoF, ccpDoF);
									mAux.scale(1.0 / bemModel.getElementsListSize());
									coefficient = coefficient + mAux.getElement(k, r);											
									mAidisp.addElement(ccpEquations[k] - 1, nbnEquations[r] - 1, coefficient);
								} else {
									// in this case, the collocation point is a boundary point
									mAdisp.addElement(ccpEquations[k] - 1, nbnEquations[r] - 1, -coefficient);
								}
							}

							// allocating stress SR BIE coefficients
							for (int i = 0; i < ccpDIV; i++) {
								mAs.addElement(ccpDIVEquations[i] - 1, nbnEquations[r] - 1, mSeijSR.getElement(i, r));
							}
						}
						// end line of r (DoF) loop.
					}

					// Auxiliary list of elements which share the nearest boundary for the displacement gradient evaluation. 
					ArrayList<BemBoundaryElement> auxUkmNbnElements = new ArrayList<BemBoundaryElement>();
					if (sharenbn) { auxUkmNbnElements.add(bemElement);
					} else { auxUkmNbnElements = nbnElements; }

					// allocating strain SR BIE coefficients
					for (int nbes = 0; nbes < auxUkmNbnElements.size(); nbes++) {
						// loop nbes on boundary elements  that share regularizing point P
						BemBoundaryElement be = auxUkmNbnElements.get(nbes);										
						ElementNode nearestBoundaryElementNode = be.getIncidence().get(auxUkmNbnElements.get(nbes).whichNode(nbn));
						int [] nbeEqs = getNodeEquations(nearestBoundaryElementNode);
						int [] nbeExpEqs = getElementNodeExpEquations(nearestBoundaryElementNode);

						HashMap<String, IMatrix> displacementGradientMatrices = be.getDisplacementGradientMatrices(nbn);
						IMatrix mAkmr = displacementGradientMatrices.get(BemBoundaryElement.GRADIENT_A);
						IMatrix mBkmri = displacementGradientMatrices.get(BemBoundaryElement.GRADIENT_B);

						for (int i = 0; i < ccpDIV; i++) {
							for (int k = 0; k < ccpDoF; k++) {
								for (int m = 0; m < ccpDoF; m++) {

									double dSeikSR = mSeijSR.getElement(i, k); // Seijk * J
									// in the following line ccpDoF was introduced in place of "2" of original Filipe's code (R. Peixoto, 06/25/2012)
									double dxSeijSR = mxSeijSR.getElement(i, ccpDoF * m + k); // Seijk * J * Xm(E)
									double dxPm = nbn.getPoint().getCoords()[m]; // Xm(P)
									double dTikm = mTikm.getElement(ccpDoF * i + k, m);	
									double coefficient = -dxPm * dSeikSR + dxSeijSR;

									for (int o = 0; o < ccpDoF; o++) {
										for (int p = 0; p < ccpDoF; p++) {
											double dnDipoSR = mnDeijSR.getElement(i, ccpDoF * o + p);
											double dTpokm = mTpokm.getElement(ccpDoF * p + k, ccpDoF * o + m);									
											coefficient = coefficient - dnDipoSR * dTpokm;
										}
									}

									coefficient = coefficient / auxUkmNbnElements.size();

									for (int alpha = 0; alpha < be.getIncidence().size(); alpha++) {											
										ElementNode nbenalpha = be.getIncidence().get(alpha);
										int [] nbenalphaEqs = getNodeEquations(nbenalpha);
										int [] nbenalphaExpEqs = getElementNodeExpEquations(nbenalpha);

										for (int r = 0; r < ccpDoF; r++) {
											double dBkmri = mBkmri.getElement(ccpDoF * k + m, ccpDoF * alpha + r);
											if (nbenalpha.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
												mBs.addElement(ccpDIVEquations[i] - 1, nbenalphaExpEqs[r] - 1, coefficient * dBkmri);												
											} else { mAs.addElement(ccpDIVEquations[i] - 1, nbenalphaEqs[r] - 1, coefficient * dBkmri); }

											// allocating strain recovery coefficients
											if (sharenbn) {
												if (nbenalpha.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {											
													mBs.addElement(ccpDIVEquations[i] - 1, nbenalphaExpEqs[r] - 1, (dBkmri * dTikm) / nbnElements.size());
												} else { mAs.addElement(ccpDIVEquations[i] - 1, nbenalphaEqs[r] - 1, (dBkmri * dTikm) / nbnElements.size()); }
											}
										}
									}

									for (int r = 0; r < ccpDoF; r++) {
										double dAkmr = mAkmr.getElement(ccpDoF * k + m, r);
										if (nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
											mBs.addElement(ccpDIVEquations[i] - 1, nbeExpEqs[r] - 1, coefficient * dAkmr);
										} else { mAs.addElement(ccpDIVEquations[i] - 1, nbeEqs[r] - 1, coefficient * dAkmr); }

										// allocating strain recovery coefficients
										if (sharenbn) {
											if (nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
												mBs.addElement(ccpDIVEquations[i] - 1, nbeExpEqs[r] - 1, (dAkmr  * dTikm) / nbnElements.size()); 
											} else { mAs.addElement(ccpDIVEquations[i] - 1, nbeEqs[r] - 1, (dAkmr  * dTikm) / nbnElements.size()); }
										}
									}
								}
							}
						}						
					}

					// end if BemElement.
				}



				// Only internal cells. Not include boundary elements in the following:
				if (element instanceof BemDomainCell) {
					BemDomainCell bemCell = (BemDomainCell) element;
					int cellNodes = bemCell.getIncidence().size();
					int iDIV = bemCell.getAnalysisModel().getNumberOfDualInternalVariables();

					// Evaluating all coefficients of the current cell considering the current the collocation point.		
					HashMap<String, IMatrix> nodeMapOfCofficients = bemCell.getC(ccp);
					IMatrix mRijk = nodeMapOfCofficients.get(BemDomainCell.DISP_BIE_THIRD_KERNEL);
					IMatrix mVeijkl = nodeMapOfCofficients.get(BemDomainCell.SECOND_BIE_THIRD_KERNEL);					

					for (int i = 0; i < cellNodes; i++) {
						// ccn = current cell node
						ElementNode ccn = bemCell.getIncidence().get(i);
						int [] ccnDIVEquations = getNodeDIVEquations(ccn.getNode());

						for (int r = 0; r < iDIV; r++) {
							// allocating displacement BIE coefficients (for internal and boundary collocation points)
							for (int k = 0; k < ccpDoF; k++) {
								if (ccp.isInternal()) {
									mQidisp.addElement(ccpEquations[k] - 1, ccnDIVEquations[r] - 1, mRijk.getElement(k, iDIV * i + r));
								} else {									
									mQdisp.addElement(ccpEquations[k] - 1, ccnDIVEquations[r] - 1, mRijk.getElement(k, iDIV * i + r));
								}
							}
							// allocating stress BIE coefficients
							for (int k = 0; k < ccpDIV; k++) {	
								mQs.addElement(ccpDIVEquations[k] - 1, ccnDIVEquations[r] - 1, mVeijkl.getElement(k, iDIV * i + r));								
							}
						}
					}
					// end if BemCell.
				}
				// end line of current element/cell loop.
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
		bemModel.init();
		numberEquations();
		assembleMatrices();
	}

	/** {@inheritDoc} */
	public void numberEquations() {

		BemNode node;
		ElementNode elmnode;
		Element element;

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
			element = elements.next();
			if (element instanceof BemBoundaryElement) {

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
		setSizeOfXu(nunBoundaryAndInternalDIV);

	}

	/** @param n A node
	 * @return An array with n's equations numbers  */
	private int[] getNodeEquations(Node n) {

		int nDOF = n.getNumberOfDegreesOfFreedom();
		int[] equations = new int[nDOF];
		for (int j = 0; j < nDOF; j++) {
			equations[j] = n.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
		}
		return equations;

	}

	/** @param n A node
	 * @return An array with n's DIVequations numbers  */
	private int[] getNodeDIVEquations(Node n) {

		int nDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		int[] divEquations = new int[nDIV];
		for (int j = 0; j < nDIV; j++) {
			divEquations[j] = n.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j);
		}
		return divEquations;

	}

	/** @param en An Element Node
	 * @return An array with en's expanded equations numbers  */
	private int[] getElementNodeExpEquations(ElementNode en) {

		int sizes = en.getElementNodeValues(ElementNode.EQUATIONS).getSize();
		int[] expequations = new int[sizes];
		for (int j = 0; j < sizes; j++) {
			expequations[j] = en.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
		}
		return expequations;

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
	private ArrayList<BemBoundaryElement> getBoundaryNodeElements(BemNode boundaryNode) {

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

	/** {@inheritDoc} */	
	public IVector setProportionalLoad() throws Exception {
		this.assembleMatrices();
		return this.setProportionalLoad(0.0);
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