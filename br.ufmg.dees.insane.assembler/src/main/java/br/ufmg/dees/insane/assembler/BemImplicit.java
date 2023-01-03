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

import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapter;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapterStandard;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.Bem3dCellWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * A class representing an implicit assembler for a getModel().
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011, last modified December 2020
 */
public class BemImplicit extends BemAssembler {

  protected final String mAdisp = "mAdisp";
  protected final String mBdisp = "mBdisp";
  protected final String mQdisp = "mQdisp";

  protected final String mAidisp = "mAidisp";
  protected final String mBidisp = "mBidisp";
  protected final String mQidisp = "mQidisp";

  protected final String mAs = "mAs";
  protected final String mBs = "mBs";
  protected final String mQs = "mQs";

  /** The size of the vector S. */
  private int sizeOfS;

  /** The additional size of the vector S. */
  private int iAddsizeOfS;

  /** The additional number of internal DOF equations. */
  private int iAddNumOfEqInternalDoF;

  /** The additional number of expanded element nodes DOF equations. */
  private int iAddNumExpEqElementNodesDoF;

  /** Represents the current vector of initial stress. */
  private IVector vInitStress;

  /** Represents the inverse of the elastic constitutive matrix of the system. */
  private IMatrix mCinv;

  /**
   * Represents the matrix Nx in the equation: {X} = [Nx]{y} + [Mx]{So}, derived from the state variable boundary
   * integral equation.
   */
  private IMatrix mNx;

  /**
   * Represents the matrix Mx in the equation: {X} = [Nx]{y} + [Mx]{So}, derived from the state variable boundary
   * integral equation.
   */
  private IMatrix mMx;

  /**
   * Represents the matrix Nid in the equation: {iD} = [Nid]{y} + [Mid]{So}, derived from the state variable boundary
   * integral equation.
   */
  private IMatrix mNui;

  /**
   * Represents the matrix Mid in the equation: {iD} = [Nid]{y} + [Mid]{So}, derived from the state variable boundary
   * integral equation.
   */
  private IMatrix mMui;

  /**
   * Represents the matrix Ns in the equation: {S} = [Ns]{y} + [Ms]{So}, derived from second boundary integral equation
   * used for implicit formulation.
   */
  private IMatrix mNs;

  /**
   * Represents the matrix Ms in the equation: {S} = [Ns]{y} + [Ms]{So}, derived from second boundary integral equation
   * used for implicit formulation.
   */
  private IMatrix mMs;

  /**
   * Represents the inverse of matrix A in the equation [A]{x} = [B]{y} + [Q]{So}, the state variable boundary integral
   * equation.
   */
  private IMatrix mAinv;

  /**
   * Represents the matrix B in the equation [A]{x} = [B]{y} + [Q]{So}, the state variable boundary integral equation.
   */
  private IMatrix mB;

  /**
   * Represents the matrix Q in the equation [A]{x} = [B]{y} + [Q]{So}, the state variable boundary integral equation.
   */
  private IMatrix mQ;

  /**
   * Represents the matrix Au in the equation {iD} = [Au]{x} + [Bu]{y} + [Qu]{So}, the internal state variable boundary
   * integral equation (Somigliana's identity).
   */
  private IMatrix mAu;

  /**
   * Represents the matrix Bu in the equation {iD} = [Au]{x} + [Bu]{y} + [Qu]{So}, the internal state variable boundary
   * integral equation (Somigliana's identity).
   */
  private IMatrix mBu;

  /**
   * Represents the matrix Qu in the equation {iD} = [Au]{x} + [Bu]{y} + [Qu]{So}, the internal state variable boundary
   * integral equation (Somigliana's identity).
   */
  private IMatrix mQu;

  /**
   * Represents the matrix As in the equation {S} = [As]{x} + [Bs]{y} + [Qs]{So}, the second boundary integral equation
   * used for implicit formulation.
   */
  private IMatrix mAif;

  /**
   * Represents the matrix Bs in the equation {S} = [As]{x} + [Bs]{y} + [Qs]{So}, the second boundary integral equation
   * used for implicit formulation.
   */
  private IMatrix mBif;

  /**
   * Represents the matrix Qs in the equation {S} = [As]{x} + [Bs]{y} + [Qs]{So}, the second boundary integral equation
   * used for implicit formulation.
   */
  private IMatrix mQif;

  private IMatrix mMxmMsinv;

  private IMatrix mMuimMsinv;
  
  private int counter;

  private BemImplicitAdapter iAdapter;
  
  /** The standard BemImplicit constructor. */
  public BemImplicit() {
    iAdapter =  new BemImplicitAdapterStandard();
  }

  /**
   * A BemImplicit constructor which defines the BemImplicitAdapter to be used.
   * @param a The BemImplicitAdapter to be used.
   */
  public BemImplicit(BemImplicitAdapter a) {
    iAdapter = a;
  }

  /**
   * getSizeOfS.
   * @return The sizeOfS.
   */
  public int getSizeOfS() {
    return sizeOfS;
  }

  /**
   * getiAddsizeOfS.
   * @return The iAddsizeOfS.
   */
  public int getiAddsizeOfS() {
    return iAddsizeOfS;
  }

  /**
   * getiAddNumOfEqInternalDoF.
   * @return The iAddNumOfEqInternalDoF.
   */
  public int getiAddNumOfEqInternalDoF() {
    return iAddNumOfEqInternalDoF;
  }

  /**
   * getiAddNumExpEqElementNodesDoF.
   * @return The iAddNumExpEqElementNodesDoF.
   */
  public int getiAddNumExpEqElementNodesDoF() {
    return iAddNumExpEqElementNodesDoF;
  }

  /**
   * getvInitialStress.
   * @return The vector vInitStress.
   */
  public IVector getvInitialStress() {
    return vInitStress;
  }

  /**
   * getmCinv.
   * @return The matrix mCinv.
   */
  public IMatrix getmCinv() {
    return mCinv;
  }

  /**
   * getmNx.
   * @return The matrix mNx.
   */
  public IMatrix getmNx() {
    return mNx;
  }

  /**
   * getmMx.
   * @return The matrix mMx.
   */
  public IMatrix getmMx() {
    return mMx;
  }

  /**
   * getmNui.
   * @return The matrix mNui.
   */
  public IMatrix getmNui() {
    return mNui;
  }

  /**
   * getmMui.
   * @return The matrix mMui.
   */
  public IMatrix getmMui() {
    return mMui;
  }

  /**
   * getmNs.
   * @return The matrix mNs.
   */
  public IMatrix getmNs() {
    return mNs;
  }

  /**
   * getmMs.
   * @return The matrix mMs.
   */
  public IMatrix getmMs() {
    return mMs;
  }

  /**
   * getmAinv.
   * @return The matrix mAinv.
   */
  public IMatrix getmAinv() {
    return mAinv;
  }

  /**
   * getmB.
   * @return The matrix mB.
   */
  public IMatrix getmB() {
    return mB;
  }

  /**
   * getmQ.
   * @return The matrix mQ.
   */
  public IMatrix getmQ() {
    return mQ;
  }

  /**
   * getmAu.
   * @return The matrix mAu.
   */
  public IMatrix getmAu() {
    return mAu;
  }

  /**
   * getmBu.
   * @return The matrix mBu.
   */
  public IMatrix getmBu() {
    return mBu;
  }

  /**
   * getmQu.
   * @return The matrix mQu.
   */
  public IMatrix getmQu() {
    return mQu;
  }

  /**
   * getmAif.
   * @return The matrix mAif.
   */
  public IMatrix getmAif() {
    return mAif;
  }

  /**
   * getmBif.
   * @return The matrix mBif.
   */
  public IMatrix getmBif() {
    return mBif;
  }

  /**
   * getmQif.
   * @return The matrix mQif.
   */
  public IMatrix getmQif() {
    return mQif;
  }

  /**
   * setSizeOfS.
   * @param sizeOfS A int.
   */
  public void setSizeOfS(int sizeOfS) {
    this.sizeOfS = sizeOfS;
  }

  /**
   * iAddsizeOfS.
   * @param iAddsizeOfS A int.
   */
  public void setiAddsizeOfS(int iAddsizeOfS) {
    this.iAddsizeOfS = iAddsizeOfS;
  }

  /**
   * setiAddNumOfEqInternalDoF.
   * @param iAddNumOfEqInternalDoF A int.
   */
  public void setiAddNumOfEqInternalDoF(int iAddNumOfEqInternalDoF) {
    this.iAddNumOfEqInternalDoF = iAddNumOfEqInternalDoF;
  }

  /**
   * setiAddNumExpEqElementNodesDoF.
   * @param iAddNumExpEqElementNodesDoF A int.
   */
  public void setiAddNumExpEqElementNodesDoF(int iAddNumExpEqElementNodesDoF) {
    this.iAddNumExpEqElementNodesDoF = iAddNumExpEqElementNodesDoF;
  }

  /**
   * setvInitialstress.
   * @param vInitialStress A vector.
   */
  public void setvInitialstress(IVector vInitialStress) {
    this.vInitStress = vInitialStress;
  }

  /**
   * setmCinv.
   * @param mCinv A matrix.
   */
  public void setmCinv(IMatrix mCinv) {
    this.mCinv = mCinv;
  }

  /**
   * setmNx.
   * @param mNx A matrix.
   */
  public void setmNx(IMatrix mNx) {
    this.mNx = mNx;
  }

  /**
   * setmMx.
   * @param mMx A matrix.
   */
  public void setmMx(IMatrix mMx) {
    this.mMx = mMx;
  }

  /**
   * setmNui.
   * @param mNui A matrix.
   */
  public void setmNui(IMatrix mNui) {
    this.mNui = mNui;
  }

  /**
   * setmMui.
   * @param mMui A matrix.
   */
  public void setmMui(IMatrix mMui) {
    this.mMui = mMui;
  }

  /**
   * setmNs.
   * @param mNs A matrix.
   */
  public void setmNs(IMatrix mNs) {
    this.mNs = mNs;
  }

  /**
   * setmMs.
   * @param mMs A matrix.
   */
  public void setmMs(IMatrix mMs) {
    this.mMs = mMs;
  }

  /**
   * setmAinv.
   * @param mAinv A matrix.
   */
  public void setmAinv(IMatrix mAinv) {
    this.mAinv = mAinv;
  }

  /**
   * setmB.
   * @param mB A matrix.
   */
  public void setmB(IMatrix mB) {
    this.mB = mB;
  }

  /**
   * setmQ.
   * @param mQ A matrix.
   */
  public void setmQ(IMatrix mQ) {
    this.mQ = mQ;
  }

  /**
   * setmAu.
   * @param mAu A matrix.
   */
  public void setmAu(IMatrix mAu) {
    this.mAu = mAu;
  }

  /**
   * setmBu.
   * @param mBu A matrix.
   */
  public void setmBu(IMatrix mBu) {
    this.mBu = mBu;
  }

  /**
   * setmQu.
   * @param mQu A matrix.
   */
  public void setmQu(IMatrix mQu) {
    this.mQu = mQu;
  }

  /**
   * setmAif.
   * @param mAif A matrix.
   */
  public void setmAif(IMatrix mAif) {
    this.mAif = mAif;
  }

  /**
   * setmBif.
   * @param mBif A matrix.
   */
  public void setmBif(IMatrix mBif) {
    this.mBif = mBif;
  }

  /**
   * setmQif.
   * @param mQif A matrix.
   */
  public void setmQif(IMatrix mQif) {
    this.mQif = mQif;
  }

  @Override
  public IMatrix getCuu() {

    // TODO
    // For now, only used for linear analysis.

    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());
    String secondBie = pd.getSecondBieKey();

    IMatrix mCuu = null;

    if (secondBie.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
      mCuu = new IMatrix(getSizeOfS(), getSizeOfS());
      mCuu.setIdentity();
    }

    if (secondBie.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
      mCuu = getmC();
    }

    return mCuu;

  }

  @Override
  public IMatrix getCup() {

    // TODO
    // For now, only used for linear analysis.

    return mNs;

  }

  @Override
  public void evaluateVariables(double f1, double f2) {

    // TODO
    // For now, only used for linear analysis.

    BemModel model = ((BemModel) getModel());

    model.setBoundarySolutionOnNodes(this.evaluateSolutionVector(mNx, getXp().scale2(f1)));
    model.setInternalDisplacementSolutionOnNodes(this.evaluateSolutionVector(mNui, getXp().scale2(f1)));

    model.evaluateThirdBieUsingElasticRelationship(BemProblemDriver.INTERNAL_VARIABLE);

  }

  @Override
  public IVector getXu() {

    // TODO
    // For now only used for non-linear analysis. (?)

    return getDisplacementSolutionVector();

  }

  @Override
  public void setXu(IVector vXu) {

    // TODO
    // For now only used for linear analysis.
    // See better way to differentiate, or make differentiation unneeded.

    if (vXu.getSize() == getSizeOfS()) {

      BemModel model = ((BemModel) getModel());
      model.setSecondVariableSolutionOnNodes(vXu, Degeneration.IVAR);

    }

  }

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  /**
   * setBemImplicitAdapter.
   * @param a A BemImplicitAdapter.
   */
  public void setBemImplicitAdapter(BemImplicitAdapter a) {
    iAdapter = a;
  }

  /**
   * BemImplicitAdapter.
   * @return A BemImplicitAdapter.
   */
  public BemImplicitAdapter getBemImplicitAdapter() {
    return iAdapter;
  }

  /**
   * setBoundarySolutionOnNodes.
   * @param x A IVector.
   */
  public void setBoundarySolutionOnNodes(IVector x) {
    ((BemModel) getModel()).setBoundarySolutionOnNodes(x);
  }

  /**
   * setInternalDisplacementSolutionOnNodes.
   * @param u A IVector.
   */
  public void setInternalDisplacementSolutionOnNodes(IVector u) {
    ((BemModel) getModel()).setInternalDisplacementSolutionOnNodes(u);
  }

  /**
   * setStrainSolutionOnNodes.
   * @param e A IVector.
   */
  public void setStrainSolutionOnNodes(IVector e) {
    ((BemModel) getModel()).setSecondVariableSolutionOnNodes(e, Degeneration.IVAR);
  }

  /**
   * getBoundarySolutionVector.
   * @return A IVector.
   */
  public IVector getBoundarySolutionVector() {
    return ((BemModel) getModel()).getBoundarySolutionFromNodesAsVector();
  }

  /**
   * getInternalDisplacementSolutionVector.
   * @return A IVector.
   */
  public IVector getInternalDisplacementSolutionVector() {
    return ((BemModel) getModel()).getInternalDisplacementSolutionFromNodesAsVector();
  }

  /**
   * getBoundaryDisplacementSolutionVector.
   * @return A IVector.
   */
  public IVector getBoundaryDisplacementSolutionVector() {
    return ((BemModel) getModel()).getBoundaryDisplacementFromNodes();
  }

  /**
   * getDisplacementSolutionVector.
   * @return A IVector.
   */
  public IVector getDisplacementSolutionVector() {
    return ((BemModel) getModel()).getDisplacementSolutionFromNodesAsVector();
  }

  /**
   * getStrainSolutionVector.
   * @return A IVector.
   */
  public IVector getStrainSolutionVector() {
    return ((BemModel) getModel()).getSecondVariableFromActiveInitialFieldNodes(Degeneration.IVAR);
  }

  /**
   * collectBoundaryDisplacementSolutionVector.
   * @param boundarySolution A IVector.
   * @return A IVector.
   */
  public IVector collectBoundaryDisplacementSolutionVector(IVector boundarySolution) {
    return ((BemModel) getModel()).collectBoundaryDisplacementFromVectorAndFromNodes(boundarySolution);
  }

  /**
   * collectDisplacementSolutionVector.
   * @param boundarySolution A IVector.
   * @param internalSolution A IVector.
   * @return A IVector.
   */
  public IVector collectDisplacementSolutionVector(IVector boundarySolution, IVector internalSolution) {
    return ((BemModel) getModel()).collectDisplacementSolutionFromNodesAsVector(boundarySolution, internalSolution);
  }

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  /**
   * Evaluate the result vector for the given matrix system.
   * @param mN Matrix mN.
   * @param vY Prescribed values.
   * @param mM Matrix mM.
   * @param vS Initial field values.
   * @return A vector with the solution.
   */
  public IVector evaluateSolutionVector(IMatrix mN, IVector vY, IMatrix mM, IVector vS) {

    IVector vSol = new IVector(mN.getNumRow());

    // print(" - Evaluating {mN * vY} vector. \n");
    vSol.add(this.evaluateSolutionVector(mN, vY));

    // print(" - Evaluating {mM * vS} vector. \n");
    vSol.add(this.evaluateSolutionVector(mM, vS));

    return vSol;

  }

  /**
   * evaluateSolutionVector.
   * @param m A coefficient matrix.
   * @param v A vector with field values.
   * @return A vector with the solution.
   */
  public IVector evaluateSolutionVector(IMatrix m, IVector v) {
    return m.mul(v);
  }

  /**
   * normalizeSecondVariable.
   * @param var String.
   * @param tol A double.
   */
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

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  @Override
  public IMatrix getIncrementalCuu() {

    BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

    // print(" - Getting [C - dS/dE] matrix. \n");
    IMatrix mCdSdE = getmCdSde();

    // print(" - Getting [Ms] matrix. \n");
    IMatrix mMs = new IMatrix(getmMs());

    if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

      // print(" - DIVAR Preparing [IncrementalCuu] matrix (pI, ");
      // IMatrix aux = mMs.mul2(mCdSdE);
      IMatrix aux = specialMatrixReducedMultiplicationFullByDiagonal(mMs, mCdSdE, getModel().getGlobalAnalysisModel().getNumberOfInternalVariables());

      // print("pII). \n");
      IMatrix c = getmC().sub2(aux);

      return c;

    } else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

      // print(" - IVAR Preparing [IncrementalCuu] matrix (pI, ");
      // IMatrix aux = mMs.mul2(mCdSdE);
      IMatrix aux = specialMatrixReducedMultiplicationFullByDiagonal(mMs, mCdSdE, getModel().getGlobalAnalysisModel().getNumberOfInternalVariables());

      // print("pII, ");
      // IMatrix mI = new IMatrix(aux.getNumRow(), aux.getNumCol());
      IMatrix mI = new FlameMatrix(aux.getNumRow(), aux.getNumCol());
      mI.setIdentity();

      // print("pIII). \n");
      IMatrix c = mI.sub2(aux);

      return c;

    }

    return null;

  }

  @Override
  public IVector getFp() throws Exception {

    BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

    // ----------------------
    // ATTENTION! YET TO CLARIFY NEED FOR THIS. //TODO
    // normalizeSecondVariable(Degeneration.IVAR, 1E-4);
    // ----------------------

    // print(" - Getting [Enn] vector. \n");
    IVector vEnn = getStrainSolutionVector();

    // print(" - Getting {So} vector (may use a return algorithm). \n");
    IVector vSo = getSo();

    setvInitialstress(vSo);

    // print(" - Getting [Ms] matrix. \n");
    IMatrix mMs = new IMatrix(getmMs());

    if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

      // print(" - DIVAR Preparing {fp} vector. \n");
      IVector fp = (getmC().mul(vEnn)).sub2(mMs.mul(vSo));
      return fp;

    } else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

      // print(" - IVAR Preparing {fp} vector. \n");
      IVector fp = (vEnn).sub2(mMs.mul(vSo));
      return fp;

    }

    return null;

  }

  /**
   * getSo.
   * @return vSo A IVector.
   */
  public IVector getSo() {

    BemModel model = ((BemModel) getModel());
    model.setNewCellDiscontActivated(false);
    IVector vSo = new IVector(getSizeOfS());

    try {

      ArrayList<BemNode> functionalNodesList = new ArrayList<BemNode>();
      
      for (int j = model.getNumberOfActiveBoundaryNodes(); j < model.getNodesList().size(); j++) {
        if (((BemNode) model.getNodesList().get(j)).isActive()) {
          functionalNodesList.add((BemNode) model.getNodesList().get(j));
        }
      }
//      for (Node n : getModel().getNodesList()) {
//        if (model.nodeActiveInitialField((BemNode) n)) {
//          functionalNodesList.add((BemNode)n);
//        }
//      }
      int numberOfThreads = this.getNumberOfThreads();

//      if (numberOfThreads >= functionalNodesList.size()) {
      if (numberOfThreads == 1) {
        // processamento em 1 thread-------------------------------------------------
        for (BemNode bn : functionalNodesList) {
          IMatrix nodalC = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
          IVector nodalE = new IVector((IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
          IVector nodalS = new IVector(bn.getDgn().mountDualInternalVariableVector(nodalE));

          //*************** Temporary control
          if (((BemDegenerationForCsda) bn.getDgn()).getMaximumNumberOfIterations() == 20001) {
            System.out.print("   .... for Cell = " +  bn.getLabel() + "\n" );
            counter++;
            if (counter > 20) {
              System.out.print("\n\n >>>>>> PROCESS STOPPED for multiple non-convergence jump!!!.\n" );
              System.exit(1);
            }
            ((BemDegenerationForCsda) bn.getDgn()).setMaximumNumberOfIterations(20000);
          }
          //*********************************
          ArrayList<BemElement> nodeElements = model.getNodeElements(bn);
//          Boolean activable = false;
//          if (model.getActivableCellsDiscont().contains(nodeElements.get(0))) {
//            activable = true;
//          }
                   
          if ((nodeElements.size() == 1 && nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())
              || (nodeElements.size() == 1 && nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())) {
//          if ((nodeElements.size() == 1 && nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())
//              || (activable && nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())) {

            ((BemDegenerationForCsda) bn.getDgn()).checkAndActivateDiscontinuity();
            
            // De-activate discontinuity for cells neighboring the activated cell
//            if (model.getAlwaysInactiveCellsList().contains(nodeElements.get(0))) {
//              ((BemDegenerationForCsda) nodeElements.get(0).getDegenerations().get(0)).setDiscontActiveStatus(false);
//            }
            
            if (((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus()) {
              model.setNewCellDiscontActivated(true);
              System.out.println(" *** DISCONTINUITY ACTIVATED IN ELEMENT " + nodeElements.get(0).getLabel() + " *** (singleThread)");

//              if (bn.getLabel().equals("NC132")) {
//                System.in.read();
//              }
              
              if (nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont) {
                ((BemElementWithEmbeddedDiscont) nodeElements.get(0)).trackDiscontinuity(((BemDegenerationForCsda) bn.getDgn()).getDiscontinuityNormalVector());
                ((BemDegenerationForCsda) bn.getDgn()).setGeometricGradientVector(((BemElementWithEmbeddedDiscont) nodeElements.get(0)).getGradPhiVector());
              } else if (nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont) {
                
                if (!model.isImposeDiscontSurfaceDirections()) {
                  ((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).trackDiscontinuity(((BemDegenerationForCsda) bn.getDgn()).getDiscontinuityNormalVector());
                } else {
                  ((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).imposeDiscontinuitySurface();
                }
                ((BemDegenerationForCsda) bn.getDgn()).setGeometricGradientVector(((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).getGradPhiVector());
//                setNeighborCellsList(model, nodeElements.get(0));   //põe na lista as células vizinhas à que foi ativada
//                ((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).includeActivableCell(model);  
              }
            }
          }
          // ------------------
          vSo.add2((nodalC.mul(nodalE)).sub2(nodalS), bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
        } //. end loop for
      } //. one thread
      
//      if (numberOfThreads < functionalNodesList.size()) {
//        // processamento para multiplas threads---------------------------------------------
//        int nodesPerThread = functionalNodesList.size() / this.getNumberOfThreads();
//        int remainder = functionalNodesList.size() % this.getNumberOfThreads();
//
//        Thread[] threads = new Thread[numberOfThreads];
//        for (int n = 0; n < numberOfThreads; n++) {
//          final int bLimit = n * nodesPerThread;
//          final int uLimit;
//          if (n == numberOfThreads - 1) {
//            uLimit = bLimit + nodesPerThread + remainder - 1;
//          } else {
//            uLimit = bLimit + nodesPerThread - 1;
//          }
//          
//          threads[n] = new Thread() {
//            public void run() {
//              int check = 0;
//              int iter = 1;
//              for (BemNode bn : functionalNodesList) {
//                
//                if (bLimit <= check && check <= uLimit) {
//                  IMatrix nodalC = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
//                  IVector nodalE = new IVector((IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
//                  IVector nodalS = nodalE; //. inicializa
//                  try {
//                    nodalS = (bn.getDgn().mountDualInternalVariableVector(nodalE));
//                  } catch (Exception e1) {
//                    // TODO Auto-generated catch block
//                    e1.printStackTrace();
//                  }
//
//                  // ------------------
//                  ArrayList<BemElement> nodeElements = model.getNodeElements(bn);
//                  if ((nodeElements.size() == 1 && nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())
//                      || (nodeElements.size() == 1 && nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())) {
//                    try {
//                      ((BemDegenerationForCsda) bn.getDgn()).checkAndActivateDiscontinuity();
//                    } catch (Exception e) {
//                      // TODO Auto-generated catch block
//                      e.printStackTrace();
//                    }
//                    if (((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus()) {
//                      System.out.println(" *** DISCONTINUITY ACTIVATED IN ELEMENT " + nodeElements.get(0).getLabel() + " *-* (multiThread)");
//                      model.setNewCellDiscontActivated(true);
//                      if (nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont) {
//                        ((BemElementWithEmbeddedDiscont) nodeElements.get(0)).trackDiscontinuity(((BemDegenerationForCsda) bn.getDgn()).getDiscontinuityNormalVector());
//                        ((BemDegenerationForCsda) bn.getDgn()).setGeometricGradientVector(((BemElementWithEmbeddedDiscont) nodeElements.get(0)).getGradPhiVector());
//                      } else if (nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont) {
//                        ((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).trackDiscontinuity(((BemDegenerationForCsda) bn.getDgn()).getDiscontinuityNormalVector());
//                        ((BemDegenerationForCsda) bn.getDgn()).setGeometricGradientVector(((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).getGradPhiVector());
//                      }
//                    }
//                  }
//                  // ------------------
//                  vSo.add2((nodalC.mul(nodalE)).sub2(nodalS), bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
//                }          
//                check++;
//                iter++;
//              } //. end loop for
//            } //. end run
//          }; //. new Thread
//        } //. end loop for numberOfThreads
//        try {
//          for (int i = 0; i < numberOfThreads; i++) {
//            threads[i].start();
//          }
//          for (int i = 0; i < numberOfThreads; i++) {
//            threads[i].join();
//          }
//        } catch (Exception e) {
//          e.printStackTrace();
//        }
//
//      } //.  end if multiple-thread
      
      
      if (numberOfThreads > 1) {
        // processamento para multiplas threads---------------------------------------------

        int nodesPerThread = 1;
        int remainder = 0;
        if (numberOfThreads >= functionalNodesList.size()) {
           numberOfThreads = functionalNodesList.size();
        } else if (numberOfThreads < functionalNodesList.size()) {
          nodesPerThread = functionalNodesList.size() / this.getNumberOfThreads();
          remainder = functionalNodesList.size() % this.getNumberOfThreads();
        }     
                
//        int nodesPerThread = functionalNodesList.size() / this.getNumberOfThreads();
//        int remainder = functionalNodesList.size() % this.getNumberOfThreads();

        Thread[] threads = new Thread[numberOfThreads];
        for (int n = 0; n < numberOfThreads; n++) {
          final int bLimit = n * nodesPerThread;
          final int uLimit;
          if (n == numberOfThreads - 1) {
            uLimit = bLimit + nodesPerThread + remainder;
          } else {
            uLimit = bLimit + nodesPerThread;
          }
          
          threads[n] = new Thread() {
            public void run() {
              //int check = 0;
              //int iter = 1;
              for (int i = bLimit; i < uLimit; i++) {
              //for (BemNode bn : functionalNodesList) {
                BemNode bn = functionalNodesList.get(i);
                //if (bLimit <= check && check <= uLimit) {
                  IMatrix nodalC = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
                  IVector nodalE = new IVector((IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
                  IVector nodalS = nodalE; //. inicializa
                  try {
                    nodalS = (bn.getDgn().mountDualInternalVariableVector(nodalE));

                    //*************** Temporary control
                    if (((BemDegenerationForCsda) bn.getDgn()).getMaximumNumberOfIterations() == 20001) {
                      System.out.print("   .... for Cell = " +  bn.getLabel() + "\n" );
                      counter++;
                      if (counter > 20) {
                        System.out.print("\n\n >>>>>> PROCESS STOPPED for multiple non-convergence jump!!!.\n" );
                        System.exit(1);
                      }
                      ((BemDegenerationForCsda) bn.getDgn()).setMaximumNumberOfIterations(20000);
                    }
                    //*********************************
                  } catch (Exception e1) {
                    // TODO Auto-generated catch block
                    e1.printStackTrace();
                  }
                  // ------------------
                  ArrayList<BemElement> nodeElements = model.getNodeElements(bn);
//                  Boolean activable = false;
//                  if (model.getActivableCellsDiscont().contains(nodeElements.get(0))) {
//                    activable = true;
//                  }
                  if ((nodeElements.size() == 1 && nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())
                      || (nodeElements.size() == 1 && nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())) {
//                  if ((nodeElements.size() == 1 && nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())
//                      || (activable && nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())) {
                    try {
                      ((BemDegenerationForCsda) bn.getDgn()).checkAndActivateDiscontinuity();
                    } catch (Exception e) {
                      // TODO Auto-generated catch block
                      e.printStackTrace();
                    }
                    if (((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus()) {
                      System.out.println(" *** DISCONTINUITY ACTIVATED IN ELEMENT " + nodeElements.get(0).getLabel() + " *-* (multiThread)");
                      model.setNewCellDiscontActivated(true);
                      if (nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont) {
                        ((BemElementWithEmbeddedDiscont) nodeElements.get(0)).trackDiscontinuity(((BemDegenerationForCsda) bn.getDgn()).getDiscontinuityNormalVector());
                        ((BemDegenerationForCsda) bn.getDgn()).setGeometricGradientVector(((BemElementWithEmbeddedDiscont) nodeElements.get(0)).getGradPhiVector());
                      } else if (nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont) {

                        if (!model.isImposeDiscontSurfaceDirections()) {
                          ((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).trackDiscontinuity(((BemDegenerationForCsda) bn.getDgn()).getDiscontinuityNormalVector());
                        } else {
                          ((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).imposeDiscontinuitySurface();
                        }
                        ((BemDegenerationForCsda) bn.getDgn()).setGeometricGradientVector(((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).getGradPhiVector());
//                        setNeighborCellsList(model, nodeElements.get(0));   //põe na lista as células vizinhas à que foi ativada
//                        ((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).includeActivableCell(model);
                      }
                    }
                  }
                  // ------------------
                  vSo.add2((nodalC.mul(nodalE)).sub2(nodalS), bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
//                } // end if (bLimit <= check && check <= uLimit)         
//                check++;
//                iter++;
              } //. end loop for
            } //. end run
          }; //. new Thread
        } //. end loop for numberOfThreads
        try {
          for (int i = 0; i < numberOfThreads; i++) {
            threads[i].start();
          }
          for (int i = 0; i < numberOfThreads; i++) {
            threads[i].join();
          }
        } catch (Exception e) {
          e.printStackTrace();
        }

      } //.  end if multiple-thread
      
      
    } catch (Exception excep) {
      excep.printStackTrace();
    }

    return vSo;

  }

  /**
   * getmCdSde.
   * @return The matrix (mC - mdSde). The elastic matrix minus the tangent operator matrix.
   */
  public IMatrix getmCdSde() {

    BemModel model = ((BemModel) getModel());

    IMatrix mCdSde = new IMatrix(getSizeOfS(), getSizeOfS());
    // IMatrix mCdSde = new FlameMatrix(getSizeOfS(), getSizeOfS());

    try {

      for (int j = model.getNumberOfActiveBoundaryNodes(); j < model.getNodesList().size(); j++) {
        BemNode bn = (BemNode) model.getNodesList().get(j);
        if (model.nodeActiveInitialField(bn)) {
          IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
//          IMatrix initialElastic = model.getInitialElastic();
          IMatrix nodaldSde = bn.getDgn().mountCt();
          mCdSde.add(initialElastic.sub2(nodaldSde), bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
        }
      }
      
//      for (Node n : getModel().getNodesList()) {
//        BemNode bn = (BemNode) n;
//        if (model.nodeActiveInitialField(bn)) {
//
//          IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
//          IMatrix nodaldSde = bn.getDgn().mountCt();
//          mCdSde.add(initialElastic.sub2(nodaldSde), bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
//
//        }
//      }

    } catch (Exception excep) {
      excep.printStackTrace();
    }

    return mCdSde;

  }

  /**
   * getmC.
   * @return mC Matrix.
   */
  public IMatrix getmC() {

    BemModel model = ((BemModel) getModel());

    IMatrix mC = new FlameMatrix(getSizeOfS(), getSizeOfS());

    for (Node n : getModel().getNodesList()) {
      BemNode bn = (BemNode) n;
      if (model.nodeActiveInitialField(bn)) {

        IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
        mC.add(initialElastic, bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);

      }
    }

    return mC;

  }

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  /**
   * evaluateBoundarySolutionVectorDueToQ.
   * @param deq A IVector.
   * @return A IVector.
   */
  public IVector evaluateBoundarySolutionVectorDueToQ(IVector deq) {
    // print(" - Evaluating {mM * vS} vector. \n");
    return this.evaluateSolutionVector(getmMxmMsinv(), getmC().mul(deq));
    // return this.evaluateSolutionVector(mMx, getmC().mul(deq));
    // return this.evaluateSolutionVector(mMx.mul2(getmCdSde()), deq);
  }

  /**
   * evaluateInternalDisplacementSolutionVectorDueToQ.
   * @param deq A IVector.
   * @return A IVector.
   */
  public IVector evaluateInternalDisplacementSolutionVectorDueToQ(IVector deq) {
    // print(" - Evaluating {mM * vS} vector. \n");
    return this.evaluateSolutionVector(getmMuimMsinv(), getmC().mul(deq));
    // return this.evaluateSolutionVector(mMui, getmC().mul(deq));
    // return this.evaluateSolutionVector(mMui.mul2(getmCdSde()), deq);
  }
  
  /**
   * evaluateBoundarySolutionVectorDueToP.
   * @param iCuu A IMatrix.
   * @param ep A IVector.
   * @return A IVector.
   */  
  public IVector evaluateBoundarySolutionVectorDueToP(IMatrix iCuu, IVector ep) {
  return this.evaluateSolutionVector(mNx, getXp(), getmMxmMsinv(), getInitalStressDueToP(iCuu, ep));
  // return this.evaluateSolutionVector(mNx, getXp(), mMx, getInitalStressDueToP(iCuu, ep));
  // return this.evaluateSolutionVector(mNx, getXp(), mMx.mul2(getmCdSde()), ep);
}

  public IVector evaluateBoundarySolutionVectorDueToP(IMatrix iCuu, IVector ep, IVector vecXp) {
    return this.evaluateSolutionVector(mNx, vecXp, getmMxmMsinv(), getInitalStressDueToP(iCuu, ep));
  }

  
  /**
   * evaluateInternalDisplacementSolutionVectorDueToP.
   * @param iCuu A IMatrix.
   * @param ep A IVector.
   * @param vecXp 
   * @return A IVector.
   */
  public IVector evaluateInternalDisplacementSolutionVectorDueToP(IMatrix iCuu, IVector ep) {
    return this.evaluateSolutionVector(mNui, getXp(), getmMuimMsinv(), getInitalStressDueToP(iCuu, ep));
    // return this.evaluateSolutionVector(mNui, getXp(), mMui, getInitalStressDueToP(iCuu, ep));
    // return this.evaluateSolutionVector(mNui, getXp(), mMui.mul2(getmCdSde()), ep);
  }

  public IVector evaluateInternalDisplacementSolutionVectorDueToP(IMatrix iCuu, IVector ep, IVector vecXp) {
  return this.evaluateSolutionVector(mNui, vecXp, getmMuimMsinv(), getInitalStressDueToP(iCuu, ep));
}

  /**
   * getInitalStressDueToP.
   * @param iCuu A IMatrix.
   * @param ep A IVector.
   * @return A IVector.
   */
  public IVector getInitalStressDueToP(IMatrix iCuu, IVector ep) {
    return iAdapter.getInitalStressDueToP(this, iCuu, ep);
  }

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  @Override
  public IVector setProportionalLoad() throws Exception {

    IVector p = new IVector(getSizeOfS());
    p = getmNs().mul(getXp());
    return p;

  }

  @Override
  public IVector setProportionalLoad(double time) throws Exception {

    IVector efv = new IVector(getSizeOfS());
    efv.zero();
    efv.mul(getmNs(), getXp());
    return efv;

  }

  @Override
  public IVector setConstantLoad() throws Exception {
    return this.setConstantLoad(0.0);
  }

  @Override
  public IVector setConstantLoad(double time) throws Exception {
    IVector efv = new IVector(getSizeOfS());
    efv.zero();
    return efv;
  }

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  @Override
  public HashMap<String, IMatrix> initMatrices() {

    print("\nMatrices sizes: A [" + getiSizeEqBoundaryDoF() + " x " + getiSizeEqBoundaryDoF() + "] ;"
        + "  B [" + getiSizeEqBoundaryDoF() + " x " + getiSizeExpEqElementNodesDoF() + "] ;"
        + "  Q [" + getiSizeEqBoundaryDoF() + " x " + getSizeOfS() + "] \n");

    print("Matrices sizes: Ai [" + getiSizeEqInternalDoF() + " x " + getiSizeEqBoundaryDoF() + "] ;"
        + "  Bi [" + getiSizeEqInternalDoF() + " x " + getiSizeExpEqElementNodesDoF() + "] ;"
        + "  Qi [" + getiSizeEqInternalDoF() + " x " + getSizeOfS() + "] \n");
    
    print("Matrices sizes: As [" + getSizeOfS() + " x " + getiSizeEqBoundaryDoF() + "] ;"
        + "  Bs [" + getSizeOfS() + " x " + getiSizeExpEqElementNodesDoF() + "] ;"
        + "  Qs [" + getSizeOfS() + " x " + getSizeOfS() + "] \n");
    
    double numCol = getiSizeEqBoundaryDoF() + getiSizeExpEqElementNodesDoF() + getSizeOfS();
    double numRow = getiSizeEqBoundaryDoF() + getiSizeEqInternalDoF() + getSizeOfS();
    double sum = numRow * numCol * 8 / 1024 / 1024;
    if (sum > 1024) {
      print("\n*** Storage for matrices = " + sum/1024 + " GB ***\n\n");
    } else {
      print("\n*** Storage for matrices = " + sum + " MB ***\n\n");
    }
    System.out.flush();

    HashMap<String, IMatrix> matrices = new HashMap<String, IMatrix>();

    matrices.put(mAdisp, new FlameMatrix(getiSizeEqBoundaryDoF(), getiSizeEqBoundaryDoF()));
    matrices.put(mBdisp, new FlameMatrix(getiSizeEqBoundaryDoF(), getiSizeExpEqElementNodesDoF()));
    matrices.put(mQdisp, new FlameMatrix(getiSizeEqBoundaryDoF(), getSizeOfS()));

    matrices.put(mAidisp, new FlameMatrix(getiSizeEqInternalDoF(), getiSizeEqBoundaryDoF()));
    matrices.put(mBidisp, new FlameMatrix(getiSizeEqInternalDoF(), getiSizeExpEqElementNodesDoF()));
    matrices.put(mQidisp, new FlameMatrix(getiSizeEqInternalDoF(), getSizeOfS()));

    matrices.put(mAs, new FlameMatrix(getSizeOfS(), getiSizeEqBoundaryDoF()));
    matrices.put(mBs, new FlameMatrix(getSizeOfS(), getiSizeExpEqElementNodesDoF()));
    matrices.put(mQs, new FlameMatrix(getSizeOfS(), getSizeOfS()));

    return matrices;

  }

  @Override
  public void prepareMatrices(HashMap<String, IMatrix> matrices) {

    print("\nMatrices sizes: A [" + getiSizeEqBoundaryDoF() + " x " + getiSizeEqBoundaryDoF() + "] ;"
        + "  B [" + getiSizeEqBoundaryDoF() + " x " + getiSizeExpEqElementNodesDoF() + "] ;"
        + "  Q [" + getiSizeEqBoundaryDoF() + " x " + getSizeOfS() + "] \n");
    
    print("Matrices sizes: Ai [" + getiSizeEqInternalDoF() + " x " + getiSizeEqBoundaryDoF() + "] ;"
        + "  Bi [" + getiSizeEqInternalDoF() + " x " + getiSizeExpEqElementNodesDoF() + "] ;"
        + "  Qi [" + getiSizeEqInternalDoF() + " x " + getSizeOfS() + "] \n");
    
    print("Matrices sizes: As [" + getSizeOfS() + " x " + getiSizeEqBoundaryDoF() + "] ;"
        + "  Bs [" + getSizeOfS() + " x " + getiSizeExpEqElementNodesDoF() + "] ;"
        + "  Qs [" + getSizeOfS() + " x " + getSizeOfS() + "] \n");

    double numCol = getiSizeEqBoundaryDoF() + getiSizeExpEqElementNodesDoF() + getSizeOfS();
    double numRow = getiSizeEqBoundaryDoF() + getiSizeEqInternalDoF() + getSizeOfS();
    double sum = numRow * numCol * 8 / 1024 / 1024;
    if (sum > 1024) {
      print("\n*** Storage for matrices = " + sum/1024 + " GB ***\n\n");
    } else {
      print("\n*** Storage for matrices = " + sum + " MB ***\n\n");
    }
    System.out.flush();
    
    final IMatrix mAdisp = matrices.get(this.mAdisp);
    final IMatrix mBdisp = matrices.get(this.mBdisp);
    final IMatrix mQdisp = matrices.get(this.mQdisp);
    final IMatrix mAidisp = matrices.get(this.mAidisp);
    final IMatrix mBidisp = matrices.get(this.mBidisp);
    final IMatrix mQidisp = matrices.get(this.mQidisp);
    final IMatrix mAs = matrices.get(this.mAs);
    final IMatrix mBs = matrices.get(this.mBs);
    final IMatrix mQs = matrices.get(this.mQs);

    setmB(mBdisp);
    setmQ(mQdisp);
    setmAu(mAidisp);
    setmBu(mBidisp);
    setmQu(mQidisp);
    setmAif(mAs);
    setmBif(mBs);
    setmQif(mQs);
     
    startSecondTimer("Inverting matrix Adisp  " + "|" + mAdisp.getNumRow() + " x " + mAdisp.getNumCol() + "|...");
    final IMatrix ai = mAdisp.inverse();
    setmAinv(ai);
    endSecondTimer();

    startSecondTimer("Allocating boundary values' Nx matrix ");
    print("|" + ai.getNumRow() + " x " + mBdisp.getNumCol() + "|...");
    setmNx(ai.mul2(mBdisp));
    endSecondTimer();

    startSecondTimer("Allocating boundary values' Mx matrix...");
    setmMx(ai.mul2(mQdisp));
    endSecondTimer();

    startSecondTimer("Allocating internal displacements' Nui matrix...");
    IMatrix mAux = mAidisp.mul2(ai);
    IMatrix mNui = mAux.mul2(mBdisp);
    mNui.add(mBidisp);
    setmNui(mNui);
    endSecondTimer();

    startSecondTimer("Allocating internal displacements' Mui matrix...");
    IMatrix mMui = mAux.mul2(mQdisp);
    mMui.add(mQidisp);
    setmMui(mMui);
    endSecondTimer();

    startSecondTimer("Allocating second BIE variables' Ns matrix...");
    mAux = mAs.mul2(ai);
    IMatrix mNs = mAux.mul2(mBdisp);
    mNs.add(mBs);
    setmNs(mNs);
    endSecondTimer();

    startSecondTimer("Allocating second BIE variables' Ms matrix...");
    IMatrix mMs = mAux.mul2(mQdisp);
    mMs.add(mQs);
    setmMs(mMs);
    endSecondTimer();
    
    startSecondTimer("Evaluating [mMsinv] matrix... ");
    IMatrix mMsinv = new FlameMatrix(mMs.getNumRow(), mMs.getNumCol());
    int[] nullRows = mMs.searchForNullRows();
    int[] nullCols = mMs.searchForNullCols();
    //double det = mMs.determinantLU();
    //print("\n\n Determinant of [mMs] = " + det);
    if (nullRows.length != 0 || nullCols.length != 0) {
      double det = mMs.determinantLu(); // TODO -rps
      print("\n\n ***** MATRIX [mMs] IS SINGULAR ***** \n\n"
          + "       Its inverse was setted as identity (det = " + det + ").\n"
          + "       Displacement results should not be considered. \n\n");
      print("       Null rows:\n"
          + "       ");
      for (int i = 0; i < nullRows.length; i++) {
        print(nullRows[i] + " ");
      }
      print("\n       Null columns:\n"
          + "       ");
      for (int i = 0; i < nullCols.length; i++) {
        print(nullCols[i] + " ");
      }
      print("\n\n");
      mMsinv.setIdentity();
    } else {
      mMsinv = mMs.inverse();
    }
    endSecondTimer();

    startSecondTimer("Evaluating [mMx.mMsinv] matrix... ");
    setmMxmMsinv(getmMx().mul2(mMsinv));
    endSecondTimer();

    startSecondTimer("Evaluating [mMui.mMsinv] matrix... ");
    setmMuimMsinv(getmMui().mul2(mMsinv));
    endSecondTimer();

    if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null && ((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)) {

      print("\n");

      startSecondTimer("Evaluating [C-1] matrix... (IVAR as initial field)");
      IMatrix ic = getmC().inverse();
      endSecondTimer();
      setmCinv(ic);

      startSecondTimer("Evaluating [Mx.C-1] matrix... (IVAR as initial field)");
      setmMx(getmMx().mul2(ic));
      endSecondTimer();

      startSecondTimer("Evaluating [Mui.C-1] matrix... (IVAR as initial field)");
      setmMui(getmMui().mul2(ic));
      endSecondTimer();

      startSecondTimer("Evaluating [Ms.C-1] matrix... (IVAR as initial field)");
      setmMs(getmMs().mul2(ic));
      endSecondTimer();

      startSecondTimer("Evaluating [mMx.mMs-1.C-1] matrix... (IVAR as initial field)");
      setmMxmMsinv(getmMxmMsinv().mul2(ic));
      endSecondTimer();

      startSecondTimer("Evaluating [mMui.mMs-1.C-1] matrix... (IVAR as initial field)");
      setmMuimMsinv(getmMuimMsinv().mul2(ic));
      endSecondTimer();

    }

    print("\n");

  }

  @Override
  public int getNumberOfCollocationNodes() {
    return ((BemModel) getModel()).getNumberOfActiveNodes();
  }

  @Override
  public boolean getCollocationPointCondition(BemNode ccp) {
    return (ccp.isActive());
  }

  @Override
  public void assembleMatricesRowsForGivenNode(HashMap<String, IMatrix> matrices, BemNode ccp) {

    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);   //@ get boundary el. which share the given node

    assembleFirstBieFreeTerms(matrices, ccp, ccpElements);
    assembleSecondBieFreeTerms(matrices, ccp, ccpElements, pd.getSecondBieFormulationKey(ccp));

    for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
      BemElement element = (BemElement) el.next();
      if (element.isActive()) {

        HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
        element.getC(ccp, coefficients, BemElement.FIRST_BIE + BemElement.SECOND_BIE);

        assembleFirstBie(matrices, ccp, element, ccpElements, coefficients);
        assembleSecondBie(matrices, ccp, element, ccpElements, coefficients, pd.getSecondBieFormulationKey(ccp));

      }
    }

  }

  /** Assemble the matrix system of the first BIE for the boundary nodes.
   * @param matrices A map with the system matrices.
   * @param ccp Current collocation point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param coefficients A matrix which holds the coefficients with the collocation point at cp. */
  public void assembleFirstBie(HashMap<String, IMatrix> matrices, BemNode ccp, BemElement element,
      ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients) {

    if (!ccp.isInternal()) {
      getFirstBieFormulation(ccp).contributionForDiagonalTerms((BemModel) getModel(), matrices.get(mAdisp), matrices.get(mBdisp), ccp, element, coefficients);
      assembleBieClassicTerms(BemElement.FIRST_BIE, Node.EQUATIONS, matrices.get(mAdisp),matrices.get(mBdisp), matrices.get(mQdisp), ccp, element, ccpElements, coefficients, 1.0);
    } else {
      getFirstBieFormulation(ccp).contributionForDiagonalTerms((BemModel) getModel(), matrices.get(mAidisp), matrices.get(mBidisp), ccp, element, coefficients);
      assembleBieClassicTerms(BemElement.FIRST_BIE, Node.EQUATIONS, matrices.get(mAidisp),matrices.get(mBidisp), matrices.get(mQidisp), ccp, element, ccpElements, coefficients, -1.0);
    }

  }

  /** Adds the contribution of the free terms of the first BIE.
   * @param matrices A map with the system matrices.
   * @param ccp A BemNode.
   * @param ccpElements An ArrayList with BemElements. */
  public void assembleFirstBieFreeTerms(HashMap<String, IMatrix> matrices, BemNode ccp, ArrayList<BemElement> ccpElements) {

    if (!ccp.isInternal()) {

      getFirstBieFormulation(ccp).contributionForBoundaryDiagonalClassicalFreeTerm(matrices.get(mAdisp), matrices.get(mBdisp), ccp, ccpElements);
      getFirstBieFormulation(ccp).contributionForBoundaryDiagonalInfiniteDomain((BemModel) getModel(), matrices.get(mAdisp), matrices.get(mBdisp), ccp, ccpElements);

    }

  }

  /**
   * Assemble the matrix system of the second BIE. As:
   *
   * <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param matrices A map with the system matrices.
   * @param ccp Current collocation point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param coefficients A matrix which holds the coefficients with the collocation point at cp.
   * @param formulation A string.
   */
  public void assembleSecondBie(HashMap<String, IMatrix> matrices, BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients, String formulation) {

    if (formulation.equals(BemProblemDriver.CLASSICAL) || formulation.equals(BemProblemDriver.SELFREGULAR)) {
      assembleBieClassicTerms(BemElement.SECOND_BIE, Node.DIVEQUATIONS, matrices.get(mAs), matrices.get(mBs), matrices.get(mQs), ccp, element, ccpElements, coefficients, -1.0);
    }

    if (formulation.equals(BemProblemDriver.SELFREGULAR)) {
      assembleSecondBieBSelfRegularTerms(matrices.get(mAs), matrices.get(mBs), ccp, element, ccpElements, coefficients);
    }

  }

  /**
   * Assemble the matrix system of the second BIE. As:
   *
   * <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param matrices A map with the system matrices.
   * @param ccp Current collocation point.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param formulation A string.
   */
  public void assembleSecondBieFreeTerms(HashMap<String, IMatrix> matrices, BemNode ccp, ArrayList<BemElement> ccpElements, String formulation) {

    if (formulation.equals(BemProblemDriver.CLASSICAL) || formulation.equals(BemProblemDriver.SELFREGULAR)) {
      assembleSecondBieClassicalFreeTerms(matrices.get(mBs), matrices.get(mQs), ccp);
    }

    if (formulation.equals(BemProblemDriver.BOUNDARY_RECOVERY) || formulation.equals(BemProblemDriver.SELFREGULAR)) {
      assembleSecondBieBoundaryRecoveryTerms(matrices.get(mAs), matrices.get(mBs), ccp);
    }

    if (formulation.equals(BemProblemDriver.BOUNDARY_RECOVERY)) {
      assembleSecondBieDomainRecoveryTerms(matrices.get(mAs), matrices.get(mBs), matrices.get(mQs), ccp, ccpElements);
    }

  }

  /**
   * Assemble the matrix system of the second BIE. As:
   *
   * <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param mAs A IMatrix.
   * @param mBs A IMatrix.
   * @param ccp Current collocation point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param coefficients A matrix which holds the coefficients with the collocation point at cp.
   */
  public void assembleSecondBieBSelfRegularTerms(IMatrix mAs, IMatrix mBs, BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients) {

    // ---------------------------------------------------------
    // ---------------------------------------------------------
    // SELF-REGULAR FORMULATION BOUNDARY INTEGRATION TERMS
    // ---------------------------------------------------------
    // ---------------------------------------------------------

    ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();
    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    // (* 'nbn' = the nearest boundary node from 'ccp'.
    // If 'ccp' is a boundary node, 'nbn' = 'ccp'.*)
    BemNode nbn = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
    ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

    BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();
    int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
    int ccpDiv = am.getNumberOfDualInternalVariables();

    // (* 'nbnElements' = a list with all the boundary elements which share nbn. *)
    ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nbn);

    // (*Referencing transformation matrices of the displacement gradient.
    // See AnalysisModel classes.*)
    IMatrix matT = am.getDisplacementGradientTStressMatrix(ccp.getDgn().getMaterial().getMaterialValues());

    if (!element.isInternal()) {

      IMatrix matS = coefficients.get(BemElement.SR_SECOND_BIE_SECOND_KERNEL);
      IMatrix matSx = coefficients.get(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL);
      IMatrix matDn = coefficients.get(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL);

      // (* 'sharenbn' = a boolean which informs if the element being integrated contains
      // the 'nbn' ( = true) or not ( = false). as an incidence*)
      boolean sharenbn = element.containNodeAsIncidence(nbn);

      // (* Allocating second integral equation self-regular formulation boundary coefficients. *)
      // (* For boundary and internal collocation points. *)
      for (int r = 0; r < ccpEquations.size(); r++) {

        // -----------------------------------------------------------------------------------
        // (* Checking if the nearest boundary node is restrained in the "r" DOF direction. *)
        // -----------------------------------------------------------------------------------
        if (nbn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
          // >> (* DISPLACEMENT PRESCRIBED. *)
          for (int t = 0; t < nbnElements.size(); t++) {
            ElementNode nearestBoundaryElementNode = nbnElements.get(t).getIncidence().get(nbnElements.get(t).coincidesWithWhichIncidence(nbn));
            ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
            for (int i = 0; i < ccpDivEquations.size(); i++) {
              mBs.addElement(ccpDivEquations.get(i) - 1, nbnExpEquations.get(r) - 1, matS.getElement(i, r) / nbnElements.size());
            }
          }
        } else {
          // >> (* DISPLACEMENT NOT PRESCRIBED. *)
          for (int i = 0; i < ccpDivEquations.size(); i++) {
            mAs.addElement(ccpDivEquations.get(i) - 1, nbnEquations.get(r) - 1, matS.getElement(i, r));
          }
        }
      }

      // (* 'auxUkmNbnElements' = auxiliary list of elements which share the nearest boundary
      // for the displacement gradient evaluation. *)

      ArrayList<BemElement> auxUkmNbnElements = new ArrayList<BemElement>();
      if (sharenbn) {
        auxUkmNbnElements.add(element);
      } else {
        auxUkmNbnElements = nbnElements;
      }

      // (* Allocating all second integral equation self-regular formulation displacement
      // gradient related coefficients. *)
      // (* For boundary and internal collocation points. *)
      // (* Loop on boundary elements which share regularizing point P. *)

      for (int nbes = 0; nbes < auxUkmNbnElements.size(); nbes++) {

        BemElement be = auxUkmNbnElements.get(nbes);
        ElementNode nearestBoundaryElementNode = be.getIncidence().get(be.coincidesWithWhichIncidence(nbn));
        ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

        HashMap<String, IMatrix> displacementGradientMatrices = be.getDisplacementGradientMatrices(nbn);
        IMatrix matA = displacementGradientMatrices.get(BemElement.GRADIENT_A);
        IMatrix matB = displacementGradientMatrices.get(BemElement.GRADIENT_B);

        IMatrix matXp = am.getDisplacementGradientXMatrix(nbn.getPoint().getCoords());

        IMatrix matSxpA = (matS.mul2(matXp)).mul2(matA);
        IMatrix matSxxiA = matSx.mul2(matA);
        IMatrix matDnta = (matDn.mul2(matT)).mul2(matA);

        // (* Allocating second integral equation boundary coefficients. *)
        // (* For boundary and internal collocation points. *)
        for (int i = 0; i < ccpDivEquations.size(); i++) {
          for (int r = 0; r < ccpDoF; r++) {

            double coefficient = matSxxiA.getElement(i, r) - matSxpA.getElement(i, r) - matDnta.getElement(i, r);
            coefficient = coefficient / auxUkmNbnElements.size();

            // ------------------------------------------------------------------
            // (* Checking if the element node "alpha" has
            // tractions prescribed in the "r" DOF direction. *)
            // ------------------------------------------------------------------

            // >> (* TRACTION PRESCRIBED. *)
            if (nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
              if (!nearestBoundaryElementNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
                mBs.addElement(ccpDivEquations.get(i) - 1, nbnExpEquations.get(r) - 1, coefficient);
              }
            }

            // >> (* TRACTION NOT PRESCRIBED. *)
            if (!nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
              mAs.addElement(ccpDivEquations.get(i) - 1, nbnEquations.get(r) - 1, coefficient);
            }
          }
        }

        for (int alpha = 0; alpha < be.getIncidence().size(); alpha++) {
          ElementNode nbenalpha = be.getIncidence().get(alpha);
          ArrayList<Integer> nbenalphaEqs = nbenalpha.getNodeValues(Node.EQUATIONS).getIntPointValue();
          ArrayList<Integer> nbenalphaExpEqs = nbenalpha.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

          IMatrix matBalpha = new IMatrix(ccpDoF * ccpDoF, ccpDoF);
          matB.copySubMatrix(0, alpha * ccpDoF, matBalpha.getNumRow(), matBalpha.getNumCol(), 0, 0, matBalpha);

          IMatrix matSxpB = (matS.mul2(matXp)).mul2(matBalpha);
          IMatrix matSxxiB = matSx.mul2(matBalpha);
          IMatrix matDntb = (matDn.mul2(matT)).mul2(matBalpha);

          // (* Allocating second integral equation boundary coefficients. *)
          // (* For boundary and internal collocation points. *)
          for (int i = 0; i < ccpDiv; i++) {
            for (int r = 0; r < ccpDoF; r++) {

              double coefficient = matSxxiB.getElement(i, r) - matSxpB.getElement(i, r) - matDntb.getElement(i, r);
              coefficient = coefficient / auxUkmNbnElements.size();

              // -----------------------------------------------------------------
              // (* Checking if the element node "alpha"'s node
              // is restrained in the "r" DOF direction. *)
              // -----------------------------------------------------------------
              if (nbenalpha.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
                // >> (* DISPLACEMENT PRESCRIBED. *)
                mBs.addElement(ccpDivEquations.get(i) - 1, nbenalphaExpEqs.get(r) - 1, coefficient);
              } else {
                // >> (* DISPLACEMENT NOT PRESCRIBED. *)
                mAs.addElement(ccpDivEquations.get(i) - 1, nbenalphaEqs.get(r) - 1, coefficient);
              }
            }
          }
        }
      }
    }

  }

  /**
   * Assemble the matrix system of the second BIE. As:
   *
   * <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param mAs A IMatrix.
   * @param mBs A IMatrix.
   * @param ccp Current collocation point.
   */
  public void assembleSecondBieBoundaryRecoveryTerms(IMatrix mAs, IMatrix mBs, BemNode ccp) {

    // ---------------------------------------------------------
    // ---------------------------------------------------------
    // BOUNDARY RECOVERY
    // ---------------------------------------------------------
    // ---------------------------------------------------------

    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    // (* 'nbn' = the nearest boundary node from 'ccp'.
    // If 'ccp' is a boundary node, 'nbn' = 'ccp'. *)
    BemNode nbn = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
    ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

    BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();
    int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
    int ccpDiv = am.getNumberOfDualInternalVariables();

    // (* 'nbnElements' = a list with all the boundary elements which share nbn. *)
    ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nbn);

    IMatrix matRecoveryT = ((BemProblemDriver) getModel().getProblemDriver()).getDisplacementGradientSecondBieTMatrix(nbn, am);

    for (int nbes = 0; nbes < nbnElements.size(); nbes++) {

      BemElement be = nbnElements.get(nbes);
      ElementNode nearestBoundaryElementNode = be.getIncidence().get(be.coincidesWithWhichIncidence(nbn));
      ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

      HashMap<String, IMatrix> displacementGradientMatrices = be.getDisplacementGradientMatrices(nbn);
      IMatrix matA = displacementGradientMatrices.get(BemElement.GRADIENT_A);
      IMatrix matB = displacementGradientMatrices.get(BemElement.GRADIENT_B);

      IMatrix matRecoveryTa = matRecoveryT.mul2(matA);

      // (* Allocating second integral equation boundary coefficients. *)
      // (* For boundary and internal collocation points. *)
      for (int i = 0; i < ccpDivEquations.size(); i++) {
        for (int r = 0; r < ccpDoF; r++) {

          double coefficient = matRecoveryTa.getElement(i, r) / nbnElements.size();

          // ---------------------------------------------------------------------
          // (* Checking if the element node "alpha" has tractions
          // prescribed in the "r" DOF direction. *)
          // ---------------------------------------------------------------------

          // >> (* TRACTION PRESCRIBED. *)
          if (nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
            if (!nearestBoundaryElementNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
              mBs.addElement(ccpDivEquations.get(i) - 1, nbnExpEquations.get(r) - 1, coefficient);
            }
          }

          // >> (* TRACTION NOT PRESCRIBED. *)
          if (!nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
            mAs.addElement(ccpDivEquations.get(i) - 1, nbnEquations.get(r) - 1, coefficient);
          }
        }
      }

      for (int alpha = 0; alpha < be.getIncidence().size(); alpha++) {
        ElementNode nbenalpha = be.getIncidence().get(alpha);
        ArrayList<Integer> nbenalphaEqs = nbenalpha.getNodeValues(Node.EQUATIONS).getIntPointValue();
        ArrayList<Integer> nbenalphaExpEqs = nbenalpha.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

        IMatrix matBalpha = new IMatrix(ccpDoF * ccpDoF, ccpDoF);
        matB.copySubMatrix(0, alpha * ccpDoF, matBalpha.getNumRow(), matBalpha.getNumCol(), 0, 0, matBalpha);

        IMatrix matRecoveryTb = matRecoveryT.mul2(matBalpha);

        // (* Allocating second integral equation boundary coefficients. *)
        // (* For boundary and internal collocation points. *)
        for (int i = 0; i < ccpDiv; i++) {
          for (int r = 0; r < ccpDoF; r++) {

            double coefficient = matRecoveryTb.getElement(i, r) / nbnElements.size();

            // -----------------------------------------------------------------------
            // (* Checking if the element node "alpha"'s node is
            // restrained in the "r" DOF direction. *)
            // -----------------------------------------------------------------------
            if (nbenalpha.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
              // >> (* DISPLACEMENT PRESCRIBED. *)
              mBs.addElement(ccpDivEquations.get(i) - 1, nbenalphaExpEqs.get(r) - 1, coefficient);
            } else {
              // >> (* DISPLACEMENT NOT PRESCRIBED. *)
              mAs.addElement(ccpDivEquations.get(i) - 1, nbenalphaEqs.get(r) - 1, coefficient);
            }
          }
        }
      }

    }

  }

  /**
   * Assemble the matrix system of the second BIE. As:
   *
   * <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param mAs A IMatrix.
   * @param mBs A IMatrix.
   * @param mQs A IMatrix.
   * @param ccp Current collocation point.
   * @param ccpElements A list with all the boundary elements which share ccp.
   */
  public void assembleSecondBieDomainRecoveryTerms(IMatrix mAs, IMatrix mBs, IMatrix mQs, BemNode ccp, ArrayList<BemElement> ccpElements) {

    // ---------------------------------------------------------
    // ---------------------------------------------------------
    // DOMAIN FIELD RECOVERY
    // ---------------------------------------------------------
    // ---------------------------------------------------------

    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    ArrayList<BemElement> ccpDomainElements = ((BemModel) getModel()).getNodeInternalElements(ccp);

    // ---------------------------------------------------------

    for (int eln = 0; eln < ccpDomainElements.size(); eln++) {
      BemElement be = ccpDomainElements.get(eln);
      if (be.isActive()) {

        for (int j = 0; j < ccpElements.size(); j++) {

          IMatrix matCmn = be.getInternalElementContributionToRecoveryDueToInitialFieldTerms(ccp, ccpElements.get(j).getNodeNormal(ccp));

          // ------------------------------------------

          if (((BemProblemDriver) be.getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
            if (matCmn.getNumRow() == matCmn.getNumCol()) {
              if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
                  || (be.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.DIVAR))) {
                for (int q = 0; q < matCmn.getNumRow(); q++) {
                  matCmn.addElement(q, q, 1.0);
                }
              }
              if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
                  || ((be.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)))) {
                IMatrix matE = be.getAnalysisModel().getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
                matCmn.add(matE);
              }
            }
          }

          // ------------------------------------------

          matCmn.scale(1.0 / ccpElements.size());

          for (int i = 0; i < ccpDivEquations.size(); i++) {

            // ------------------------------------------------------------------------------
            // (* Adding contribution to the Bs matrix. *)

            if (be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

              ElementNode ccpElementNode = new ElementNode();
              if (be instanceof BemConstantElement) {
                ccpElementNode = be.getIncidence().get(0);
              } else {
                ccpElementNode = be.getIncidence().get(be.coincidesWithWhichIncidence(ccp));
              }
              ArrayList<Integer> ccpExpEquations = ccpElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
              for (int k = 0; k < ccpExpEquations.size(); k++) {
                mBs.addElement(ccpDivEquations.get(i) - 1, ccpExpEquations.get(k) - 1, matCmn.getElement(i, k) / ccpDomainElements.size());
              }

            }

            // ------------------------------------------------------------------------------
            // (* Adding contribution to the Qs matrix. *)

            if (be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

              for (int k = 0; k < ccpDivEquations.size(); k++) {
                mQs.addElement(ccpDivEquations.get(i) - 1, ccpDivEquations.get(k) - 1, matCmn.getElement(i, k) / ccpDomainElements.size());
              }

            }
          }
        }
      }
    }
  }

  /**
   * Adds the contribution of the free terms of the second BIE.
   * @param mBs A IMatrix.
   * @param mQs A IMatrix.
   * @param ccp Current collocation point.
   */
  public void assembleSecondBieClassicalFreeTerms(IMatrix mBs, IMatrix mQs, BemNode ccp) {

    // ---------------------------------------------------------
    // ---------------------------------------------------------
    // NON-LINEAR CLASSICAL FORMULATION FREE TERM
    // ---------------------------------------------------------
    // ---------------------------------------------------------

    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    ArrayList<BemElement> cppInternalElements = ((BemModel) getModel()).getNodeInternalElements(ccp);
    for (int j = 0; j < cppInternalElements.size(); j++) {

      BemElement be = cppInternalElements.get(j);

      if (be.isActive()) {

        double aux = 0.0;
        if (ccp.isInternal()) {
          aux = 1.0;
        } else {
          aux = 0.5;
        }

        ElementNode cen = cppInternalElements.get(j).getIncidence().get(cppInternalElements.get(j).coincidesWithWhichIncidence(ccp));

        FundamentalSolution fs = ((BemProblemDriver) getModel().getProblemDriver()).getFundamentalSolution();
        IMatrix matFreeTerm = fs.getSecondBieFreeTerm(be.getSecondBieInternalElementFreeTerm(), ccp.getDgn().getMaterial().getMaterialValues());

        // ------------------------------------------

        if (((BemProblemDriver) be.getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
          if (matFreeTerm.getNumRow() == matFreeTerm.getNumCol()) {
            if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
                || (be.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.DIVAR))) {
              for (int q = 0; q < matFreeTerm.getNumRow(); q++) {
                matFreeTerm.addElement(q, q, 1.0);
              }
            }
            if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
                || ((be.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)))) {
              IMatrix matE = be.getAnalysisModel().getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
              matFreeTerm.add(matE);
            }
          }
        }

        // ------------------------------------------

        for (int i = 0; i < ccpDivEquations.size(); i++) {

          // -----------------------------------------------------------------------------
          // (* Adding contribution of second integral equation free-term
          // (when approximating stress or strain) on the B matrices. *)

          if (be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

            ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
            for (int k = 0; k < cenExpEquations.size(); k++) {

              mBs.addElement(ccpDivEquations.get(i) - 1, cenExpEquations.get(k) - 1, aux * matFreeTerm.getElement(i, k) / cppInternalElements.size());

            }

          }

          // -----------------------------------------------------------------------------
          // (* Adding contribution of second integral equation free-term
          // (when approximating a initial field) on the B matrices. *)

          if (be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

            ArrayList<Integer> cenDivEquations = cen.getNodeValues(ElementNode.DIVEQUATIONS).getIntPointValue();
            for (int k = 0; k < cenDivEquations.size(); k++) {

              mQs.addElement(ccpDivEquations.get(i) - 1, cenDivEquations.get(k) - 1, aux * matFreeTerm.getElement(i, k) / cppInternalElements.size());

            }

          }

        }
      }
    }
  }

  @Override
  public void numberEquations() {

    BemModel model = ((BemModel) getModel());

    int nunEqBoundaryDoF = 0;
    int nunExpEqElementNodesDoF = 0;

    int nunEqInternalDoF = 0;
    int nunBoundaryAndInternalDiv = 0;
    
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

        if (model.nodeActiveInitialField(bn)) {   //@ verifies if the second variable field is to be controlled in the given node
          for (int j = 0; j < bn.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
            nunBoundaryAndInternalDiv++;
            bn.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDiv);
          }
        }

      } //. end if active node
    } //. each node from model

    boolean boundaryTractionDiscont = this.checkUseOfBoundaryTractionDiscontinuity(model);      //. avalia se há BE com descontinuidade

    boolean simpleTractionDiscontinuity = false;              //. avalia se elementos convencionais com descontinuidade só nas tractions
//    for (int j = 0; j < getModel().getElementsList().size(); j++) {
    for (int j = 0; j < model.getActiveElementsList().size(); j++) {
      BemElement element = model.getActiveElementsList().get(j);
      double[] lb = element.getShiftLambda();
      for (int i = 0; i < lb.length; i++) {
        if (lb[i] != 1.0) {
          simpleTractionDiscontinuity = true;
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
            if (!boundaryTractionDiscont ) {                                    //. if imposed traction continuity ...
              for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
                nunExpEqElementNodesDoF++;
                elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
              }
            }
            if (boundaryTractionDiscont && !simpleTractionDiscontinuity) {      //. else, if model with elements discontinuity ...
              ArrayList<BemElement> elemSharingNode = getListOfElementsWhichShareANode(elmnode, model);   
              if (elemSharingNode.size() == 1) {                                         //. if moved discontinyuity node
                for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {   //. each DoF direction
                  nunExpEqElementNodesDoF++;
                  elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
                }
              }
              if (elemSharingNode.size() > 1) {                                          //. else, if node shared by multiple elements
                
                int numE = -1;
                int numN = -1;
                for (int j = 0; j < elemSharingNode.size(); j++) {             //. test if elmnode have equation numbers
                  for (int l = 0; l < elemSharingNode.get(j).getIncidence().size(); l++) {
                    ElementNode elemShNode = elemSharingNode.get(j).getIncidence().get(l);
                    if (elmnode.getLabel().equals(elemShNode.getNode().getLabel())) {
                      if (elemShNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(0) != 0) { 
                        numE = j;
                        numN = l;
                      }
                    }
                  }
                } //. end test if elmnode have equation numbers
                if (numE < 0) {         //. if elmnode without equation numbers
                  for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {   //. each DoF direction
                    nunExpEqElementNodesDoF++;
                    elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
                  }
                }
                if (numE >= 0) {        //. if elmnode already with an eq. number numE from the list os shared elements
                  ElementNode elemShNode = elemSharingNode.get(numE).getIncidence().get(numN);
                  for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {   //. each DoF direction
                    int num = elemShNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
                    elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, num);
                  }
                }
              } //. end if a common node
            } //. end if model with element discontinuity
            
            if (boundaryTractionDiscont && simpleTractionDiscontinuity) {        //. else 2: model with simple traction discontinuity, conventional BE ...
              double[] lb = element.getShiftLambda();
              
              if (lb[i] == 0.0) {                                       //. node with traction discontinuity => new eq. numbers
                for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {   //. each DoF direction
                  nunExpEqElementNodesDoF++;
                  elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
                }
              } else {                                                  //. node without traction discontinuity
                ArrayList<BemElement> elemSharingNode = getListOfElementsWhichShareANode(elmnode, model);
                int numE = -1;
                int numN = -1;
                for (int j = 0; j < elemSharingNode.size(); j++) {           //. test if elmnode have equation numbers
                  for (int l = 0; l < elemSharingNode.get(j).getIncidence().size(); l++) {
                    ElementNode elemShNode = elemSharingNode.get(j).getIncidence().get(l);
                    if (elmnode.getLabel().equals(elemShNode.getNode().getLabel())) {
                      if (elemShNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(0) != 0) { 
                        numE = j;
                        numN = l;
                      }
                    }
                  }
                } //. end test if elmnode have equation numbers
                if (numE < 0) {                                              //. if elmnode without equation numbers
                  for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {   //. each DoF direction
                    nunExpEqElementNodesDoF++;
                    elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
                  }
                }
                if (numE >= 0) {                                            //. if elmnode with an eq. number numE from the list os shared elements
                  ElementNode elemShNode = elemSharingNode.get(numE).getIncidence().get(numN);
                  for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {   //. each DoF direction
                    int num = elemShNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
                    elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, num);
                  }
                }
              } //. end else :  node without traction discontinuity
            } //. end if model with traction discontinuity and conventional boundary element
            
            
// alternativa para numeração convencional, em que matriz [A] fica do mesmo tamanho da matriz [B]              
//              for (int j = 0; j < elmnode.getNodeValues(Node.EQUATIONS).getSize(); j++) {
//                BemNode currentNode = (BemNode) elmnode.getNode(); 
//                nunExpEqElementNodesDoF = currentNode.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
//                elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
//              }
//            }
//          }
          } //. end if not internal element

          if (element.isInternal() && !element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {
            for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
              nunExpEqElementNodesDoF++;
              elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
            }
          }  //. if internal element
          
        }   //. each node from element incidence
      }   // . if active 
    }   //. each element of the model
//    if (boundaryTractionDiscont) {
//      nunExpEqElementNodesDoF = nunEqBoundaryDoF;
//    }
    if (simpleTractionDiscontinuity) {
      for (int i = 0; i < model.getActiveElementsList().size(); i++) {
//      for (int i = 0; i < model.getElementsList().size(); i++) {
        model.getActiveElementsList().get(i).setUnitaryLambdaValues();
      }
    }

    //---------------------------------------------------------------------------------------

    setSizeOfXu(nunEqBoundaryDoF);

    setiSizeEqBoundaryDoF(nunEqBoundaryDoF);
    setiSizeEqInternalDoF(nunEqInternalDoF);
    setSizeOfS(nunBoundaryAndInternalDiv);
//    if (!boundaryTractionDiscont ) {
      setiSizeExpEqElementNodesDoF(nunExpEqElementNodesDoF);
//    } else {
//      setiSizeExpEqElementNodesDoF(nunEqBoundaryDoF);
//    }

  }
  
  @Override
  public IVector getNu() {

    IVector vectorNu = new IVector(getSizeOfS());

    // TODO
    // (* Apparently the best way is to implement appropriate fundamental solution. *)

    return vectorNu;

  }

  @Override
  public void update() throws Exception {

    // -------------------------------------------------------------------------
    // (* Extrapolating and setting on model the internal and
    // dual internal variable for boundary. *)
    // (* This method is only called if the second BIE boundary formulation
    // is equal to NONE. *)

    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

//    if (pd.getSecondBieKey() != BemProblemDriver.NONE
//        && pd.getSecondBieBoundaryFormulationKey() == BemProblemDriver.NONE) {
      model.extrapolateToBoundaryNodesSecondAndThirdBie();
//    }

    if (model.getGeometricNodesList().size() != 0) {
      model.extrapolateToGeometricNodesSecondAndThirdBie();
      model.extrapolateToGeometricNodesStateVariables();
    }

    // -------------------------------------------------------------------------

    getModel().update();

  }

  /**
   * Update this assembler for new nodes given as a list.
   * @param model A BemModel.
   * @param factor A double.
   * @return updated A boolean.
   */
  public boolean updateAssemblerForNewInternalElements(BemModel model, double factor) {

    boolean updated = false;

    if (model.getCellGenCrit() != null) {

      ArrayList<BemElement> newbes = model.getCellGenCrit().check(model);

      if (newbes.size() != 0) {
        ((BemModel) getModel()).activateGivenInternalElements(newbes);
        numberEquationsForNewNodes(newbes);
        assembleMatricesForNewNodes(newbes);
        setInternalDisplacementSolutionOnNewNodes(newbes, factor);
        setStrainSolutionOnNewNodes(newbes, factor);
        updated = true;
      }

    }

    return updated;

  }

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  /**
   * Initiate and set equations numbers for new nodes.
   * @param newbes An ArrayList of BemElements.
   */
  public void numberEquationsForNewNodes(ArrayList<BemElement> newbes) {

    setiAddsizeOfS(0);
    setiAddNumOfEqInternalDoF(0);
    setiAddNumExpEqElementNodesDoF(0);

    BemModel model = (BemModel) getModel();

    int nunExpEqElementNodesDoF = getiSizeExpEqElementNodesDoF();
    int nunEqInternalDoF = getiSizeEqInternalDoF();
    int nunBoundaryAndInternalDiv = getSizeOfS();

    for (BemElement be : newbes) {

      be.init();

      for (ElementNode en : be.getIncidence()) {

        if (be.isInternal() && !be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {
          for (int j = 0; j < en.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
            nunExpEqElementNodesDoF++;
            setiAddNumExpEqElementNodesDoF(getiAddNumExpEqElementNodesDoF() + 1);
            en.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
          }
        }

        BemNode bn = (BemNode) en.getNode();

        if (bn.isInternal() && bn.getNodeValues(Node.EQUATIONS).getIntPointValue(0) == 0 && model.nodeActiveInitialField(bn)) {

          // bn.init(model.getGlobalAnalysisModel(), model.getMaterialsList()
          // .get(0), model.getConstitutiveModelsList().get(0));

          for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
            nunEqInternalDoF++;
            setiAddNumOfEqInternalDoF(getiAddNumOfEqInternalDoF() + 1);
            bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalDoF);
          }

          for (int j = 0; j < bn.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
            nunBoundaryAndInternalDiv++;
            setiAddsizeOfS(getiAddsizeOfS() + 1);
            bn.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDiv);
          }

        }

      }

    }

    setiSizeEqInternalDoF(nunEqInternalDoF);
    setSizeOfS(nunBoundaryAndInternalDiv);
    setiSizeExpEqElementNodesDoF(nunExpEqElementNodesDoF);

  }

  /**
   * Verifies if the given node is new for the model.
   * @param newbes The list of new elements.
   * @param node The given node.
   * @return A boolean.
   */
  public boolean isNewNode(ArrayList<BemElement> newbes, BemNode node) {

    BemModel model = ((BemModel) getModel());

    ArrayList<BemElement> ne = model.getNodeElements(node);

    for (BemElement be : ne) {
      if (be.isActive() && !newbes.contains(be)) {
        return false;
      }
    }

    return true;

  }

  /**
   * Assemble matrices for new nodes.
   * @param newbes An ArrayList of BemElements.
   */
  public void assembleMatricesForNewNodes(ArrayList<BemElement> newbes) {

    final HashMap<String, IMatrix> matrices = expandMatricesSizesForNewNodes();

    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      final BemNode ccp = (BemNode) nl.next();
      if (getCollocationPointCondition(ccp)) {

        ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

        if (pd.getSecondBieFormulationKey(ccp).equals(BemProblemDriver.BOUNDARY_RECOVERY)) {
          assembleSecondBieDomainRecoveryTermsForNewNodes(matrices.get(mBs), matrices.get(mQs), ccp, ccpElements, newbes);
        }

        if (pd.getSecondBieFormulationKey(ccp).equals(BemProblemDriver.CLASSICAL) || pd.getSecondBieFormulationKey(ccp).equals(BemProblemDriver.SELFREGULAR)) {
          assembleSecondBieClassicalFreeTermsForNewNodes(matrices.get(mBs), matrices.get(mQs), ccp, newbes);
        }

        assembleNewElementsForGivenOldOrNewNode(matrices, ccp, newbes);

        if (isNewNode(newbes, ccp)) {
          assembleOldElementsForGivenNewNode(matrices, ccp, newbes);
        }

      }
    }

    updateMatrices(matrices);

  }

  /**
   * A method to assemble new elements.
   * @param matrices A HashMap of IMatrices.
   * @param ccp A BemNode.
   * @param newbes A list of new BemElements.
   */
  public void assembleNewElementsForGivenOldOrNewNode(HashMap<String, IMatrix> matrices, BemNode ccp, ArrayList<BemElement> newbes) {

    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

    for (Iterator<BemElement> el = newbes.iterator(); el.hasNext();) {
      BemElement element = el.next();
      if (element.isActive()) {
        
        HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
        element.getC(ccp, coefficients, BemElement.FIRST_BIE + BemElement.SECOND_BIE);

        assembleFirstBie(matrices, ccp, element, ccpElements, coefficients);
        assembleSecondBie(matrices, ccp, element, ccpElements, coefficients, pd.getSecondBieFormulationKey(ccp));

      }
    }

  }

  /**
   * A method to assemble old elements for a given new node.
   * @param matrices A HashMap of IMatrices.
   * @param ccp A BemNode.
   * @param newbes A list of new BemElements.
   */
  public void assembleOldElementsForGivenNewNode(HashMap<String, IMatrix> matrices, BemNode ccp, ArrayList<BemElement> newbes) {

    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);
    
    for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
      BemElement element = (BemElement) el.next();
      if (element.isActive() && !newbes.contains(element)) {

        HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
        element.getC(ccp, coefficients, BemElement.FIRST_BIE + BemElement.SECOND_BIE);

        assembleFirstBie(matrices, ccp, element, ccpElements, coefficients);
        assembleSecondBie(matrices, ccp, element, ccpElements, coefficients, pd.getSecondBieFormulationKey(ccp));

      }
    }

  }

  /**
   * Expand matrices for new nodes.
   * @return matrices A HashMap of IMatrix.
   */
  public HashMap<String, IMatrix> expandMatricesSizesForNewNodes() {

    if (getiAddNumExpEqElementNodesDoF() != 0) {
      mB.followedByAtRight(new FlameMatrix(mB.getNumRow(), getiAddNumExpEqElementNodesDoF()));    
    }

    if (getiAddNumOfEqInternalDoF() != 0) {
      mAu.followedByBottom(new FlameMatrix(getiAddNumOfEqInternalDoF(), mAu.getNumCol()));
      mBu.followedByBottom(new FlameMatrix(getiAddNumOfEqInternalDoF(), mBu.getNumCol()));
      mQu.followedByBottom(new FlameMatrix(getiAddNumOfEqInternalDoF(), mQu.getNumCol()));
    }

    if (getiAddsizeOfS() != 0) {
      mQu.followedByAtRight(new FlameMatrix(mQu.getNumRow(), getiAddsizeOfS()));
      mQ.followedByAtRight(new FlameMatrix(mQ.getNumRow(), getiAddsizeOfS()));
      mAif.followedByBottom(new FlameMatrix(getiAddsizeOfS(), mAif.getNumCol()));
      mBif.followedByBottom(new FlameMatrix(getiAddsizeOfS(), mBif.getNumCol()));
      mQif.followedByBottom(new FlameMatrix(getiAddsizeOfS(), mQif.getNumCol()));
      mQif.followedByAtRight(new FlameMatrix(mQif.getNumRow(), getiAddsizeOfS()));
    }

    HashMap<String, IMatrix> matrices = new HashMap<String, IMatrix>();

    matrices.put(mBdisp, mB);
    matrices.put(mQdisp, mQ);
    matrices.put(mAidisp, mAu);
    matrices.put(mBidisp, mBu);
    matrices.put(mQidisp, mQu);
    matrices.put(mAs, mAif);
    matrices.put(mBs, mBif);
    matrices.put(mQs, mQif);

    return matrices;

  }

  /**
   * A method to updade matrices for new cells.
   * @param matrices The HashMap of IMatrix.
   */
  public void updateMatrices(HashMap<String, IMatrix> matrices) {

    boolean isStrainInitialField = false;
    IMatrix iSubCnodesNew = null;
    IMatrix iSubCnodesOld = null;
    
    if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null && ((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)) {

      isStrainInitialField = true;

      IMatrix c = getmC();

      iSubCnodesOld = getmCinv();
      IMatrix subCnodesNew = c.getMatrix(getSizeOfS() - getiAddsizeOfS(), getSizeOfS() - getiAddsizeOfS(), getSizeOfS(), getSizeOfS());
      startSecondTimer("\n\nEvaluating [C-1] submatrix for new nodes... (IVAR as initial field)");
      iSubCnodesNew = subCnodesNew.inverse();
      endSecondTimer();

      IMatrix ic = new FlameMatrix(iSubCnodesOld);
      IMatrix zeroRows = new FlameMatrix(getiAddsizeOfS(), iSubCnodesOld.getNumCol());
      IMatrix zeroCols = new FlameMatrix(iSubCnodesOld.getNumRow(), getiAddsizeOfS());
      zeroCols.followedByBottom(iSubCnodesNew);
      ic.followedByBottom(zeroRows);
      ic.followedByAtRight(zeroCols);
      setmCinv(ic);

    }

    final IMatrix ai = getmAinv();
    final IMatrix mBdisp = matrices.get(this.mBdisp);
    final IMatrix mQdisp = matrices.get(this.mQdisp);
    final IMatrix mAidisp = matrices.get(this.mAidisp);
    final IMatrix mBidisp = matrices.get(this.mBidisp);
    final IMatrix mQidisp = matrices.get(this.mQidisp);
    final IMatrix mAs = matrices.get(this.mAs);
    final IMatrix mBs = matrices.get(this.mBs);
    final IMatrix mQs = matrices.get(this.mQs);

    setmB(mBdisp);
    setmQ(mQdisp);
    setmAu(mAidisp);
    setmBu(mBidisp);
    setmQu(mQidisp);
    setmAif(mAs);
    setmBif(mBs);
    setmQif(mQs);

    if (getiAddNumExpEqElementNodesDoF() != 0) {

      startSecondTimer("\nUpdating boundary values' Nx matrix...");
      int bInitCol = mBdisp.getNumCol() - getiAddNumExpEqElementNodesDoF();
      IMatrix b = mBdisp.getMatrix(0, bInitCol, mBdisp.getNumRow(), mBdisp.getNumCol());
      IMatrix mNx = getmNx();
      mNx.followedByAtRight(ai.mul2(b));
      setmNx(mNx);
      endSecondTimer();

    }

    startSecondTimer("Updating second BIE variables' Ns matrix...");
    int asInitRow = mAs.getNumRow() - getiAddsizeOfS();
    IMatrix as = mAs.getMatrix(asInitRow, 0, mAs.getNumRow(), mAs.getNumCol());
    IMatrix mAux = as.mul2(ai);
    IMatrix ns = mAux.mul2(mBdisp);
    int bsInitRow = mBs.getNumRow() - getiAddsizeOfS();
    ns.add(mBs.getMatrix(bsInitRow, 0, mBs.getNumRow(), mBs.getNumCol()));
    IMatrix mNs = getmNs();
    mNs.followedByBottom(ns);
    setmNs(mNs);
    endSecondTimer();
    
    startSecondTimer("Updating second BIE variables' Ms matrix...");
    int qInitCol = mQdisp.getNumCol() - getiAddsizeOfS();
    IMatrix mQdispOld = mQdisp.getMatrix(0, 0, mQdisp.getNumRow(), qInitCol);
    IMatrix msR = mAux.mul2(mQdispOld);
    int qsRInitRow = mQs.getNumRow() - getiAddsizeOfS();
    int qsCInitCol = mQs.getNumCol() - getiAddsizeOfS();
    msR.add(mQs.getMatrix(qsRInitRow, 0, mQs.getNumRow(), qsCInitCol)); 
    IMatrix mAsOld = mAs.getMatrix(0, 0, asInitRow, mAs.getNumCol());
    IMatrix mAux2 = mAsOld.mul2(ai);
    IMatrix q = mQdisp.getMatrix(0, qInitCol, mQdisp.getNumRow(), mQdisp.getNumCol());
    IMatrix msC = mAux2.mul2(q);
    msC.add(mQs.getMatrix(0, qsCInitCol, qsRInitRow, mQs.getNumCol())); 
    IMatrix msRc = mAux.mul2(q);
    msRc.add(mQs.getMatrix(qsRInitRow, qsCInitCol, mQs.getNumRow(), mQs.getNumCol())); 
    IMatrix mMs = mAux2.mul2(mQdispOld);
    mMs.add(mQs.getMatrix(0, 0, qsRInitRow, qsCInitCol));
    setmMs(mMs);
    // --------------
    IMatrix mMsLocal = new FlameMatrix(mMs);
    IMatrix msCLocal = new FlameMatrix(msC);
    mMsLocal.followedByBottom(msR);
    msCLocal.followedByBottom(msRc);
    mMsLocal.followedByAtRight(msCLocal);

    IMatrix mMsinv = new FlameMatrix(mMsLocal.getNumRow(), mMsLocal.getNumCol());
    int[] nullRows = mMs.searchForNullRows();
    int[] nullCols = mMs.searchForNullCols();
    //double det = mMs.determinantLU();
    //print("\n\n Determinant of [mMs] = " + det);
    if (nullRows.length != 0 || nullCols.length != 0) {
      double det = mMs.determinantLu();  // TODO -rps
      print("\n\n ***** MATRIX [mMs] IS SINGULAR ***** \n\n"
          + "       Its inverse was setted as identity (det = " + det + ").\n"
          + "       Displacement results should not be considered. \n\n");
      print("       Null rows:\n"
          + "       ");
      for (int i = 0; i < nullRows.length; i++) {
        print(nullRows[i] + " ");
      }
      print("\n       Null columns:\n"
          + "       ");
      for (int i = 0; i < nullCols.length; i++) {
        print(nullCols[i] + " ");
      }
      print("\n\n");
      mMsinv.setIdentity();
    } else {
      mMsinv = mMsLocal.inverse();
    }
    // --------------
    if (isStrainInitialField) {
      msR.mul(iSubCnodesOld);
      msC.mul(iSubCnodesNew);
      msRc.mul(iSubCnodesNew);
      mMs.mul(iSubCnodesOld);
    }
    mMs.followedByBottom(msR);
    msC.followedByBottom(msRc);
    mMs.followedByAtRight(msC);
    setmMs(mMs);
    endSecondTimer();

    startSecondTimer("\nUpdating boundary values' Mx matrix...");
    IMatrix mx = ai.mul2(q);
    IMatrix mMx = ai.mul2(mQdispOld);
    // --------------
    mMxmMsinv = new FlameMatrix(mMx);
    mMxmMsinv.followedByAtRight(mx);
    mMxmMsinv.mul(mMsinv);
    // -------------- 
    if (isStrainInitialField) {
      mx.mul(iSubCnodesNew);
      mMx.mul(iSubCnodesOld);
      mMxmMsinv.mul(getmCinv());
    }
    mMx.followedByAtRight(mx);
    setmMx(mMx);
    endSecondTimer();

    startSecondTimer("Updating internal displacements' Nui matrix...");
    int auInitRow = mAidisp.getNumRow() - getiAddNumOfEqInternalDoF();
    IMatrix au = mAidisp.getMatrix(auInitRow, 0, mAidisp.getNumRow(), mAidisp.getNumCol());
    mAux = au.mul2(ai);
    IMatrix nui = mAux.mul2(mBdisp);
    int buInitRow = mBidisp.getNumRow() - getiAddNumOfEqInternalDoF();
    nui.add(mBidisp.getMatrix(buInitRow, 0, mBidisp.getNumRow(), mBidisp.getNumCol()));
    IMatrix mNui = getmNui();
    mNui.followedByBottom(nui);
    setmNui(mNui);
    endSecondTimer();

    startSecondTimer("Updating internal displacements' Mui matrix...");
    IMatrix muiR = mAux.mul2(mQdispOld);
    int quRInitRow = mQidisp.getNumRow() - getiAddNumOfEqInternalDoF();
    int quCInitCol = mQidisp.getNumCol() - getiAddsizeOfS();
    muiR.add(mQidisp.getMatrix(quRInitRow, 0, mQidisp.getNumRow(), quCInitCol));   
    IMatrix mAidispOld = mAidisp.getMatrix(0, 0, auInitRow, mAidisp.getNumCol());
    mAux2 = mAidispOld.mul2(ai); 
    IMatrix muiC = mAux2.mul2(q);
    muiC.add(mQidisp.getMatrix(0, quCInitCol, quRInitRow, mQidisp.getNumCol())); 
    IMatrix muiRc = mAux.mul2(q);
    muiRc.add(mQidisp.getMatrix(quRInitRow, quCInitCol, mQidisp.getNumRow(), mQidisp.getNumCol()));    
    mMui = mAux2.mul2(mQdispOld);
    mMui.add(mQidisp.getMatrix(0, 0, quRInitRow, quCInitCol));
    // --------------
    mMuimMsinv = new FlameMatrix(mMui);
    mMuimMsinv.followedByBottom(muiR);
    IMatrix muiCLocal = new FlameMatrix(muiC);
    muiCLocal.followedByBottom(muiRc);
    mMuimMsinv.followedByAtRight(muiCLocal);
    mMuimMsinv.mul(mMsinv);
    // --------------
    if (isStrainInitialField) {
      muiR.mul(iSubCnodesOld);
      muiC.mul(iSubCnodesNew);
      muiRc.mul(iSubCnodesNew);
      mMui.mul(iSubCnodesOld);
      mMuimMsinv.mul(getmCinv());
    }
    mMui.followedByBottom(muiR);
    muiC.followedByBottom(muiRc);
    mMui.followedByAtRight(muiC);
    setmMui(mMui);
    endSecondTimer();

    print("\n");

  }

  /**
   * Returns a list of new nodes.
   * @param newbes A list of new elements.
   * @return newNodes A list of new nodes.
   */
  public ArrayList<BemNode> getNewNodesList(ArrayList<BemElement> newbes) {

    ArrayList<BemNode> newNodes = new ArrayList<BemNode>();

    BemModel model = ((BemModel) getModel());

    for (Node n : model.getNodesList()) {
      BemNode bn = (BemNode) n;
      if (isNewNode(newbes, bn)) {
        newNodes.add(bn);
      }
    }

    return newNodes;

  }

  /**
   * Set displacements values on new nodes.
   * @param factor A double.
   * @param newbes The list of new elements.
   */
  public void setInternalDisplacementSolutionOnNewNodes(ArrayList<BemElement> newbes, double factor) {

    IVector vectorDisp = getInternalDisplacementSolutionVector();

    IMatrix matNu = getmNui();
    IMatrix matMu = getmMui();

    IVector vectorY = getXp();
    IVector vectorSo = getvInitialStress();

    IMatrix nu = matNu.getMatrix(matNu.getNumRow() - getiAddNumOfEqInternalDoF(), 0, matNu.getNumRow(), matNu.getNumCol());
    IMatrix muR = matMu.getMatrix(matMu.getNumRow() - getiAddNumOfEqInternalDoF(), 0, matMu.getNumRow(), matMu.getNumCol() - getiAddsizeOfS());

    nu.scale(factor);

    IVector vectorNewDisp = evaluateSolutionVector(nu, vectorY, muR, vectorSo);

    int difSize = vectorDisp.getSize() - vectorNewDisp.getSize();

    for (int i = difSize; i < vectorDisp.getSize(); i++) {
      vectorDisp.setElement(i, vectorNewDisp.getElement(i - difSize));
    }

    ArrayList<BemNode> newNodes = getNewNodesList(newbes);

    ((BemModel) getModel()).setInternalDisplacementSolutionOnNewNodes(vectorDisp, newNodes);

  }

  /**
   * Set strain values on new nodes.
   * @param factor A double.
   * @param newbes The list of new elements.
   */
  public void setStrainSolutionOnNewNodes(ArrayList<BemElement> newbes, double factor) {

    IVector vectorEnn = getStrainSolutionVector();

    IMatrix matNs = getmNs();
    IMatrix matMs = getmMs();

    IVector vectorY = getXp();
    IVector vectorSo = getvInitialStress();

    IMatrix ns = matNs.getMatrix(matNs.getNumRow() - getiAddsizeOfS(), 0, matNs.getNumRow(), matNs.getNumCol());
    IMatrix msR = matMs.getMatrix(matMs.getNumRow() - getiAddsizeOfS(), 0, matMs.getNumRow(), matMs.getNumCol() - getiAddsizeOfS());

    ns.scale(factor);

    IVector vectorNewEnn = evaluateSolutionVector(ns, vectorY, msR, vectorSo);

    int difSize = vectorEnn.getSize() - vectorNewEnn.getSize();

    for (int i = difSize; i < vectorEnn.getSize(); i++) {
      vectorEnn.setElement(i, vectorNewEnn.getElement(i - difSize));
    }

    ArrayList<BemNode> newNodes = getNewNodesList(newbes);

    ((BemModel) getModel()).setSecondVariableSolutionOnNewNodes(vectorEnn, Degeneration.IVAR, newNodes);

  }

  /**
   * Assemble the matrix system of the second BIE for new nodes. As:
   *
   * <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param mBs A IMatrix.
   * @param mQs A IMatrix.
   * @param ccp Current collocation point.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param newbes A list with the new internal elements.
   */
  public void assembleSecondBieDomainRecoveryTermsForNewNodes(IMatrix mBs, IMatrix mQs, BemNode ccp, ArrayList<BemElement> ccpElements, ArrayList<BemElement> newbes) {

    // ---------------------------------------------------------
    // ---------------------------------------------------------
    // DOMAIN FIELD RECOVERY FOR NEW NODES
    // ---------------------------------------------------------
    // ---------------------------------------------------------

    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    ArrayList<BemElement> ccpDomainActiveElements = ((BemModel) getModel()).getNodeActiveInternalElements(ccp);

    // ---------------------------------------------------------
    // (* The list of old active internal elements sharing ccp. *)

    ArrayList<BemElement> ccpOldDomainActiveElements = new ArrayList<BemElement>();

    for (BemElement be : ccpDomainActiveElements) {
      if (!newbes.contains(be)) {
        ccpOldDomainActiveElements.add(be);
      }
    }

    // ---------------------------------------------------------

    for (int eln = 0; eln < ccpDomainActiveElements.size(); eln++) {
      BemElement be = ccpDomainActiveElements.get(eln);
      if (be.isActive()) {

        for (int j = 0; j < ccpElements.size(); j++) {

          IMatrix matCmn = be.getInternalElementContributionToRecoveryDueToInitialFieldTerms(ccp, ccpElements.get(j).getNodeNormal(ccp));

          // ------------------------------------------

          if (((BemProblemDriver) be.getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
            if (matCmn.getNumRow() == matCmn.getNumCol()) {
              if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
                  || (be.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.DIVAR))) {
                for (int q = 0; q < matCmn.getNumRow(); q++) {
                  matCmn.addElement(q, q, 1.0);
                }
              }
              if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
                  || ((be.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)))) {
                IMatrix matE = be.getAnalysisModel().getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
                matCmn.add(matE);
              }
            }
          }

          // ------------------------------------------

          matCmn.scale(1.0 / ccpElements.size());

          for (int i = 0; i < ccpDivEquations.size(); i++) {

            // ----------------------------------------------------
            // (* Adding contribution to the Bs matrix. *)

            if (be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

              ElementNode ccpElementNode = new ElementNode();
              if (be instanceof BemConstantElement) {
                ccpElementNode = be.getIncidence().get(0);
              } else {
                ccpElementNode = be.getIncidence().get(be.coincidesWithWhichIncidence(ccp));
              }
              ArrayList<Integer> ccpExpEquations = ccpElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
              for (int k = 0; k < ccpExpEquations.size(); k++) {
                if (ccpOldDomainActiveElements.contains(be)) {
                  mBs.addElement(ccpDivEquations.get(i) - 1, ccpExpEquations.get(k) - 1, (-1.0 * matCmn.getElement(i, k)) / ccpOldDomainActiveElements.size());
                }
                mBs.addElement(ccpDivEquations.get(i) - 1, ccpExpEquations.get(k) - 1, matCmn.getElement(i, k) / ccpDomainActiveElements.size());
              }

            }

            // ----------------------------------------------------
            // (* Adding contribution to the Qs matrix. *)

            if (be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

              for (int k = 0; k < ccpDivEquations.size(); k++) {
                if (ccpOldDomainActiveElements.contains(be)) {
                  mQs.addElement(ccpDivEquations.get(i) - 1, ccpDivEquations.get(k) - 1, (-1.0 * matCmn.getElement(i, k)) / ccpOldDomainActiveElements.size());
                }
                mQs.addElement(ccpDivEquations.get(i) - 1, ccpDivEquations.get(k) - 1, matCmn.getElement(i, k) / ccpDomainActiveElements.size());
              }

            }
          }
        }
      }
    }
  }

  /**
   * Adds the contribution of the free terms of the second BIE for new nodes.
   * @param mBs A IMatrix.
   * @param mQs A IMatrix.
   * @param ccp Current collocation point.
   * @param newbes A list of new elements.
   */
  public void assembleSecondBieClassicalFreeTermsForNewNodes(IMatrix mBs, IMatrix mQs, BemNode ccp, ArrayList<BemElement> newbes) {

    // -----------------------------------------------------------
    // -----------------------------------------------------------
    // NON-LINEAR CLASSICAL FORMULATION FREE TERM FOR NEW NODES
    // -----------------------------------------------------------
    // -----------------------------------------------------------

    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    ArrayList<BemElement> ccpDomainActiveElements = ((BemModel) getModel()).getNodeActiveInternalElements(ccp);

    // ---------------------------------------------------------
    // (* The list of old active internal elements sharing ccp. *)

    ArrayList<BemElement> ccpOldDomainActiveElements = new ArrayList<BemElement>();

    for (BemElement be : ccpDomainActiveElements) {
      if (!newbes.contains(be)) {
        ccpOldDomainActiveElements.add(be);
      }
    }

    // ---------------------------------------------------------

    for (int j = 0; j < ccpDomainActiveElements.size(); j++) {

      BemElement be = ccpDomainActiveElements.get(j);

      if (be.isActive()) {

        double aux = 0.0;
        if (ccp.isInternal()) {
          aux = 1.0;
        } else {
          aux = 0.5;
        }

        ElementNode cen = ccpDomainActiveElements.get(j).getIncidence().get(ccpDomainActiveElements.get(j).coincidesWithWhichIncidence(ccp));

        FundamentalSolution fs = ((BemProblemDriver) getModel().getProblemDriver()).getFundamentalSolution();
        IMatrix matFreeTerm = fs.getSecondBieFreeTerm(be.getSecondBieInternalElementFreeTerm(), ccp.getDgn().getMaterial().getMaterialValues());

        // ------------------------------------------

        if (((BemProblemDriver) be.getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
          if (matFreeTerm.getNumRow() == matFreeTerm.getNumCol()) {
            if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
                || (be.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.DIVAR))) {
              for (int q = 0; q < matFreeTerm.getNumRow(); q++) {
                matFreeTerm.addElement(q, q, 1.0);
              }
            }
            if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
                || ((be.getFieldLabel().equals(BemElement.INITIAL_FIELD) && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)))) {
              IMatrix matE = be.getAnalysisModel().getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
              matFreeTerm.add(matE);
            }
          }
        }

        // ------------------------------------------

        for (int i = 0; i < ccpDivEquations.size(); i++) {

          // --------------------------------------------------------------
          // (* Adding contribution of second integral equation free-term
          // (when approximating stress or strain) on the B matrices. *)

          if (be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

            ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
            for (int k = 0; k < cenExpEquations.size(); k++) {

              if (ccpOldDomainActiveElements.contains(be)) {
                mBs.addElement(ccpDivEquations.get(i) - 1, cenExpEquations.get(k) - 1, (-1.0 * aux * matFreeTerm.getElement(i, k)) / ccpOldDomainActiveElements.size());
              }
              mBs.addElement(ccpDivEquations.get(i) - 1, cenExpEquations.get(k) - 1, (aux * matFreeTerm.getElement(i, k)) / ccpDomainActiveElements.size());

            }

          }

          // --------------------------------------------------------------
          // (* Adding contribution of second integral equation free-term
          // (when approximating a initial field) on the B matrices. *)

          if (be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

            ArrayList<Integer> cenDivEquations = cen.getNodeValues(ElementNode.DIVEQUATIONS).getIntPointValue();
            for (int k = 0; k < cenDivEquations.size(); k++) {

              if (ccpOldDomainActiveElements.contains(be)) {
                mQs.addElement(ccpDivEquations.get(i) - 1, cenDivEquations.get(k) - 1, (-1.0 * aux * matFreeTerm.getElement(i, k)) / ccpOldDomainActiveElements.size());
              }
              mQs.addElement(ccpDivEquations.get(i) - 1, cenDivEquations.get(k) - 1, (aux * matFreeTerm.getElement(i, k)) / ccpDomainActiveElements.size());

            }

          }

        }
      }
    }
  }

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  /**
   * New matrix which is the multiplication of the two given matrices. The first matrix is considered to be full, the
   * second matrix is considered to be composed by blocks in the diagonal.
   * @param full A IMatrix.
   * @param diagonal A IMatrix.
   * @param blockSize An int.
   * @return A matrix.
   */
  public IMatrix specialMatrixReducedMultiplicationFullByDiagonal(IMatrix full, IMatrix diagonal, int blockSize) {

    IMatrix toReturn = new IMatrix(full.getNumRow(), diagonal.getNumCol());
    // IMatrix toReturn = new FlameMatrix(full.getNumRow(), diagonal.getNumCol());  

    for (int i1 = 0; i1 < full.getNumRow(); i1++) {
      for (int n = 0; n < diagonal.getNumRow() / blockSize; n++) {
        for (int i = 0; i < blockSize; i++) {
          for (int j = 0; j < blockSize; j++) {

            toReturn.getMatrix()[i1][n * blockSize + j] += full.getMatrix()[i1][n * blockSize + i] * diagonal.getMatrix()[n * blockSize + i][n * blockSize + j];

          }
        }
      }
    }

    return new FlameMatrix(toReturn);
    // return toReturn;
  }

  /**
   * .
   * @return the mMxmMsinv
   */
  public IMatrix getmMxmMsinv() {
    return mMxmMsinv;
  }

  /**
   * .
   * @param mMxmMsinv the mMuimMsinv to set
   */
  public void setmMxmMsinv(IMatrix mMxmMsinv) {
    this.mMxmMsinv = mMxmMsinv;
  }

  /**
   * .
   * @return the mMuimMsinv
   */
  public IMatrix getmMuimMsinv() {
    return mMuimMsinv;
  }

  /**
   * .
   * @param mMuimMsinv the mMuimMsinv to set
   */
  public void setmMuimMsinv(IMatrix mMuimMsinv) {
    this.mMuimMsinv = mMuimMsinv;
  }

  
  /**
   * Return on whether the model use of boundary traction discontinuity
   * @param model A BemModel
   * @return A boolean
   */
  public boolean checkUseOfBoundaryTractionDiscontinuity(BemModel model) {
    boolean discont = false;
    
//    for (Element e : model.getActiveElementsList()) {
//      BemElement be = (BemElement) e;
//      if (!be.isInternal()) {
//        discont = false;
//        double[] lb = be.getShiftLambda();
//        for (int i = 0; i < lb.length; i++) {
//          if (lb[i] != 1.0) {
//            return true;
//          }
//        }   //. each lb[i] value
//      }   //. if boundary element 
//    }   //. each active element
    
    
    for (Element e : model.getActiveElementsList()) {
      BemElement be = (BemElement) e;
      if (!be.isInternal()) {
        if (be.isTractionDiscontinBE()) {
          discont = true;
        }
      }
    }
    
    
    return discont;
  } //. end checkUseOfBoundaryTractionDiscontinuity
  
  
  /**
   * Returns the list of nodes generated from the same discontinuous node
   * @param bn A BemNode
   * @param model A BemModel
   * @return An ArrayList of BemNode
   */
  public ArrayList<BemNode> getListOfDiscontinuousBrothersNodes(BemNode bn, BemModel model) {

    ArrayList<BemNode> brothersNodes = new ArrayList<BemNode>();
    String bnLabel = bn.getLabel();
    String originalbn = null;
    int pos = bnLabel.indexOf('E');
    if (pos >= 0) {
      originalbn = bnLabel.substring(0, pos);
      for (Node n : model.getNodesList()) {
        BemNode node = (BemNode) n;
        if (!node.isInternal()) {
          int pos2 = node.getLabel().indexOf('E');
          if (pos2 >= 0) {
            String originalnode = node.getLabel().substring(0, pos2);
            if (originalbn.equals(originalnode)) {
              brothersNodes.add(node);
            }
          }
        }
      }
    }

    return brothersNodes;
  }   //. end getListOfDiscontinuousBrothersNodes
  
  
  /**
   * Returns a list of elements from model which share a given node
   * @param elmnode An ElementNode
   * @param model A BemModel
   * @return  An ArrayList of BemElement
   */
  public ArrayList<BemElement> getListOfElementsWhichShareANode(ElementNode elmnode, BemModel model) {
    ArrayList<BemElement> elemSharingNode = new ArrayList<BemElement>();
    String elmLabel = elmnode.getLabel();
    for (Element e : model.getElementsList()) {
      BemElement elem = (BemElement) e;
      if (!elem.isInternal()) {
        for (int i = 0; i < elem.getIncidence().size(); i++) {
          if (elmLabel == (elem.getIncidence().get(i).getLabel())) {
            elemSharingNode.add(elem);
            i = elem.getIncidence().size();
          }
        } //. each incidence node of elem. model
      }
    } //. each element from model
    
    return elemSharingNode;
  }

  
  
  /**
   * Set in a list a cell which is neighboring a cell with activated discontinuity
   * @param model
   * @param bemElement
   */
  private void setNeighborCellsList(BemModel model, BemElement bemElement) {
    Bem3dCellWithEmbeddedDiscont be = (Bem3dCellWithEmbeddedDiscont) bemElement;
    Bem3dCellWithEmbeddedDiscont be2 = (Bem3dCellWithEmbeddedDiscont) bemElement;
    ArrayList<BemElement> listOfSearchedCells = new ArrayList<BemElement>();
    ArrayList<ElementNode> affectedByDispJump = new ArrayList<ElementNode>();
    ArrayList<ElementNode> nonAffectedByDispJump = new ArrayList<ElementNode>();
    BemElement aCell1 = new BemElement();
    BemElement aCell2 = new BemElement();
    boolean stopCheck = false;
    
    ArrayList<ElementNode> listTemp = new ArrayList<ElementNode>();
    stopCheck = false;
    affectedByDispJump = be.getGeomIncAffectedByDispJump();
    for (int i = 0; i < 8; i++) {
      ElementNode elNode = be.getGeometricIncidences().get(i);
      if (!affectedByDispJump.contains(elNode)) {
        nonAffectedByDispJump.add(elNode);
      }
    }
        
    while (!stopCheck) {
      stopCheck = true;
      int numNodes1 = 0;
      int numNodes2 = 0;
      
      for (BemElement aCell : model.getCellsList()) {
        numNodes1 = 0;
        numNodes2 = 0;
        for (int i = 0; i < 8; i++) {  // only the 8 vertex nodes of an hexahedron
          for (int j = 0; j < affectedByDispJump.size(); j++) {
            if (((Bem3dCellWithEmbeddedDiscont) aCell).getGeometricIncidences().get(i).getNode().getLabel() == affectedByDispJump.get(j).getNode().getLabel()) {
              numNodes1++;
            }
          }
          for (int j = 0; j < nonAffectedByDispJump.size(); j++) {
            if (((Bem3dCellWithEmbeddedDiscont) aCell).getGeometricIncidences().get(i).getNode().getLabel() == nonAffectedByDispJump.get(j).getNode().getLabel()) {
              numNodes2++;
            }
          }
        }
        
        if (numNodes1 == 4 && numNodes2 == 0) {
          listOfSearchedCells.add(aCell);
          stopCheck = false;
          aCell1 = aCell;
        } else  if (numNodes1 == 0 && numNodes2 == 4) {
          listOfSearchedCells.add(aCell);
          stopCheck = false;
          aCell2 = aCell;
        }
        
      }
      if (!stopCheck) {
        for (int i = 0; i < 8; i++) {
          ElementNode elNode = ((BemConstantElement) aCell1).getGeometricIncidences().get(i);
          if (!affectedByDispJump.contains(elNode)) {
            listTemp.add(elNode);
          }
        }
        affectedByDispJump.clear();
        affectedByDispJump.addAll(listTemp);
        listTemp.clear();
      } 
      if (!stopCheck) {
        for (int i = 0; i < 8; i++) {
          ElementNode elNode = ((BemConstantElement) aCell2).getGeometricIncidences().get(i);
          if (!nonAffectedByDispJump.contains(elNode)) {
            listTemp.add(elNode);
          }
        }
        nonAffectedByDispJump.clear();
        nonAffectedByDispJump.addAll(listTemp);
        listTemp.clear();
      }
    } // loop while 
        
    for (int i = 0; i < listOfSearchedCells.size(); i++) {
      if (!model.getAlwaysInactiveCellsList().contains(listOfSearchedCells.get(i)) && be.getGeomIncAffectedByDispJump().size() != 0 
          && !((BemDegenerationForCsda) listOfSearchedCells.get(0).getDegenerations().get(0)).getDiscontActiveStatus()) {
        model.getAlwaysInactiveCellsList().add(listOfSearchedCells.get(i));
      }
    }
  }
  
  
  
  @Override
  public List<IVector> getS() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getCohesiveFp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCohesiveIncrementalCuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }
  
}   // end BemImplicit.java 
    
  




// tentativa de utilizar processamento multiThread. Configuração original, lin. 888:
//try {
//
//  for (Node n : getModel().getNodesList()) {
//    BemNode bn = (BemNode) n;
//    if (model.nodeActiveInitialField(bn)) {
//
//      IMatrix nodalC = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
//      IVector nodalE = new IVector((IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
//      IVector nodalS = new IVector(bn.getDgn().mountDualInternalVariableVector(nodalE));
//
//      // ------------------
//
//      ArrayList<BemElement> nodeElements = model.getNodeElements(bn);
//
//      if ((nodeElements.size() == 1 && nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())
//          || (nodeElements.size() == 1 && nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont && !((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus())) {
//
//        ((BemDegenerationForCsda) bn.getDgn()).checkAndActivateDiscontinuity();
//
//        if (((BemDegenerationForCsda) bn.getDgn()).getDiscontActiveStatus()) {
//
//          System.out.println("\n *** DISCONTINUITY ACTIVATED IN ELEMENT " + nodeElements.get(0).getLabel() + " ***");
//
//          if (nodeElements.get(0) instanceof BemElementWithEmbeddedDiscont) {
//
//            ((BemElementWithEmbeddedDiscont) nodeElements.get(0)).trackDiscontinuity(((BemDegenerationForCsda) bn.getDgn()).getDiscontinuityNormalVector());
//            ((BemDegenerationForCsda) bn.getDgn()).setGeometricGradientVector(((BemElementWithEmbeddedDiscont) nodeElements.get(0)).getGradPhiVector());
//
//
//          } else if (nodeElements.get(0) instanceof Bem3dCellWithEmbeddedDiscont) {
//
//            ((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).trackDiscontinuity(((BemDegenerationForCsda) bn.getDgn()).getDiscontinuityNormalVector());
//            ((BemDegenerationForCsda) bn.getDgn()).setGeometricGradientVector(((Bem3dCellWithEmbeddedDiscont) nodeElements.get(0)).getGradPhiVector());
//
//          }
//
//        }
//
//      }
//
//      // ------------------
//
//      vSo.add2((nodalC.mul(nodalE)).sub2(nodalS), bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
//
//    }
//
//  }
//
//} catch (Exception excep)







//    @Override
//    public void numberEquations() {

//      BemModel model = ((BemModel) getModel());
//
//      int nunEqBoundaryDoF = 0;
//      int nunExpEqElementNodesDoF = 0;
//
//      int nunEqInternalDoF = 0;
//      int nunBoundaryAndInternalDiv = 0;
//
//      for (Node n : model.getNodesList()) {
//        BemNode bn = (BemNode) n;
//
//        if (bn.isActive()) {
//
//          if (!bn.isInternal()) {
//            for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
//              nunEqBoundaryDoF++;
//              bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
//            }
//          }
//
//          if (bn.isInternal()) {
//            for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
//              nunEqInternalDoF++;
//              bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalDoF);
//            }
//          }
//
//          if (model.nodeActiveInitialField(bn)) {
//            for (int j = 0; j < bn.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
//              nunBoundaryAndInternalDiv++;
//              bn.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDiv);
//            }
//          }
//
//        }
//      }
//
//      ListIterator<Element> elements = getModel().getElementsList().listIterator();
//      while (elements.hasNext()) {
//        BemElement element = (BemElement) elements.next();
//
//        if (element.isActive()) {
//
//          for (int i = 0; i < element.getIncidence().size(); i++) {
//            ElementNode elmnode = element.getIncidence().get(i);
//
//            if (!element.isInternal()) {
//              for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
//                nunExpEqElementNodesDoF++;
//                elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
//              }
//            }
//
//            if (element.isInternal() && !element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {
//              for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
//                nunExpEqElementNodesDoF++;
//                elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
//              }
//            }
//          }
//        }
//      }
//
//      setSizeOfXu(nunEqBoundaryDoF);
//
//      setiSizeEqBoundaryDoF(nunEqBoundaryDoF);
//      setiSizeEqInternalDoF(nunEqInternalDoF);
//      setSizeOfS(nunBoundaryAndInternalDiv);
//
//      setiSizeExpEqElementNodesDoF(nunExpEqElementNodesDoF);
//
//    }


// versão que considera uma unica equação para nós duplicados, ao se percorrer os nós, i.e. para numEqBoundaryDoF
//................................................................................................................
//@Override
//public void numberEquations() {
//
//  BemModel model = ((BemModel) getModel());
//
//  int nunEqBoundaryDoF = 0;
//  int nunExpEqElementNodesDoF = 0;
//
//  int nunEqInternalDoF = 0;
//  int nunBoundaryAndInternalDiv = 0;
//
//  boolean boundaryTractionDiscont = this.checkUseOfBoundaryTractionDiscontinuity(model);      //. avalia se há BE com descontinuidade
//  
//  for (Node n : model.getNodesList()) {
//    BemNode bn = (BemNode) n;
//
//    if (bn.isActive()) {
//
//      if (!bn.isInternal()) {
//        if (!boundaryTractionDiscont ) {                                    //..................... se não tem BE com descont.
//          for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
//            nunEqBoundaryDoF++;
//            bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
//          }
//        } else {                                                            //..................... se tem BE com descont.  
//          ArrayList<BemNode> brothersNodes = getListOfDiscontinuousBrothersNodes(bn, model);   
//          if (brothersNodes.size() == 0) {                                                   
//            for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
//              nunEqBoundaryDoF++;
//              bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
//            }
//          } else {                                                                                             
//            int sum = 0;
//            for (int i = 0; i < brothersNodes.size(); i++) {
//              for (int j = 0; j < brothersNodes.get(i).getNodeValues(Node.EQUATIONS).getIntPointValue().size(); j++) {
//                sum = sum + brothersNodes.get(i).getNodeValues(Node.EQUATIONS).getIntPointValue(j);
//              }
//            }
//            if (sum == 0) {
//              for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
//                nunEqBoundaryDoF++;
//                bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
//              }
//            } else {
//              for (int i = 0; i < brothersNodes.size(); i++) {
//                for (int j = 0; j < bn.getNodeValues(Node.EQUATIONS).getSize(); j++) {
//                  if (!(brothersNodes.get(i).getNodeValues(Node.EQUATIONS).getIntPointValue(j) == 0)) {
//                    int neq = brothersNodes.get(i).getNodeValues(Node.EQUATIONS).getIntPointValue(j);
//                    bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(j, neq);
//                  }
//                } //. each NodeValue
//              } //. each brotherNode
//            } //. if-else -> some brother node with Equations numbers
//          }  //. end if-else (null brotherNodes)
//        }  //. end if-else (null BE traction discontinuity)
//      }  //. if is a boundary node (not internal)
//
//      if (bn.isInternal()) {
//        for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
//          nunEqInternalDoF++;
//          bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalDoF);
//        }
//      }
//
//      if (model.nodeActiveInitialField(bn)) {   //@ verifies if the second variable field is to be controlled in the given node
//        for (int j = 0; j < bn.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
//          nunBoundaryAndInternalDiv++;
//          bn.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDiv);
//        }
//      }
//
//    } //. end if active node
//  } //. each node from model
