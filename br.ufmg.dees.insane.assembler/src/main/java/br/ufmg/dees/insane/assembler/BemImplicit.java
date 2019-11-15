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

import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapter;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapterMukherjee;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsdaLinearCell;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscontLinearDisplacements;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscontLinearCell;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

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

  /** Represents the matrix Nx in the equation: {X} = [Nx]{y} + [Mx]{So}, 
   * derived from the state variable boundary integral equation. */
  private IMatrix mNx;

  /** Represents the matrix Mx in the equation: {X} = [Nx]{y} + [Mx]{So}, 
   * derived from the state variable boundary integral equation. */
  private IMatrix mMx;

  /** Represents the matrix Nid in the equation: {iD} = [Nid]{y} + [Mid]{So}, 
   * derived from the state variable boundary integral equation. */
  private IMatrix mNui;

  /** Represents the matrix Mid in the equation: {iD} = [Nid]{y} + [Mid]{So}, 
   * derived from the state variable boundary integral equation. */
  private IMatrix mMui;

  /** Represents the matrix Ns in the equation: {S} = [Ns]{y} + [Ms]{So}, 
   * derived from second boundary integral equation used for implicit formulation. */
  private IMatrix mNs;

  /** Represents the matrix Ms in the equation: {S} = [Ns]{y} + [Ms]{So}, 
   * derived from second boundary integral equation used for implicit formulation. */
  private IMatrix mMs;

  /** Represents the inverse of matrix A in the equation [A]{x} = [B]{y} + [Q]{So}, 
   * the state variable boundary integral equation. */
  private IMatrix mAinv;

  /** Represents the matrix B in the equation [A]{x} = [B]{y} + [Q]{So}, 
   * the state variable boundary integral equation. */
  private IMatrix mB;

  /** Represents the matrix Q in the equation [A]{x} = [B]{y} + [Q]{So}, 
   * the state variable boundary integral equation. */
  private IMatrix mQ;

  /** Represents the matrix Au in the equation {iD} = [Au]{x} + [Bu]{y} + [Qu]{So}, 
   * the internal state variable boundary integral equation (Somigliana's identity). */
  private IMatrix mAu;

  /** Represents the matrix Bu in the equation {iD} = [Au]{x} + [Bu]{y} + [Qu]{So}, 
   *  the internal state variable boundary integral equation (Somigliana's identity). */
  private IMatrix mBu;

  /** Represents the matrix Qu in the equation {iD} = [Au]{x} + [Bu]{y} + [Qu]{So},
   *  the internal state variable boundary integral equation (Somigliana's identity). */
  private IMatrix mQu;

  /** Represents the matrix As in the equation {S} = [As]{x} + [Bs]{y} + [Qs]{So}, 
   * the second boundary integral equation used for implicit formulation. */
  private IMatrix mAif;

  /** Represents the matrix Bs in the equation {S} = [As]{x} + [Bs]{y} + [Qs]{So}, 
   * the second boundary integral equation used for implicit formulation. */
  private IMatrix mBif;

  /** Represents the matrix Qs in the equation {S} = [As]{x} + [Bs]{y} + [Qs]{So}, 
   * the second boundary integral equation used for implicit formulation. */
  private IMatrix mQif;

  private IMatrix mMxmMsinv;

  private IMatrix mMuimMsinv;

  private BemImplicitAdapter iAdapter;
  
  /** The standard BemImplicit constructor. */
  public BemImplicit() {
    iAdapter =  new BemImplicitAdapterMukherjee();
  }

  /** A BemImplicit constructor which defines the BemImplicitAdapter to be used.
   * @param a The BemImplicitAdapter to be used. */
  public BemImplicit(BemImplicitAdapter a) {
    iAdapter = a;
  }
  
  /**
   *  @return The sizeOfS.
   */
  public int getSizeOfS() {
    return sizeOfS;
  }

  /**
   * @return The iAddsizeOfS.
   */
  public int getiAddsizeOfS() {
    return iAddsizeOfS;
  }

  /**
   * @return The iAddNumOfEqInternalDoF.
   */
  public int getiAddNumOfEqInternalDoF() {
    return iAddNumOfEqInternalDoF;
  }

  /**
   * @return The iAddNumExpEqElementNodesDoF.
   */
  public int getiAddNumExpEqElementNodesDoF() {
    return iAddNumExpEqElementNodesDoF;
  }

  /**
   * @return The vector vInitStress.
   */
  public IVector getvInitialStress() {
    return vInitStress;
  }

  /**
   * @return The matrix mCinv.
   */
  public IMatrix getmCinv() {
    return mCinv;
  }

  /**
   * @return The matrix mNx.
   */
  public IMatrix getmNx() {
    return mNx;
  }

  /**
   * @return The matrix mMx.
   */
  public IMatrix getmMx() {
    return mMx;
  }

  /**
   * @return The matrix mNui.
   */
  public IMatrix getmNui() {
    return mNui;
  }

  /** 
   * @return The matrix mMui.
   */
  public IMatrix getmMui() { 
    return mMui;
  }

  /** 
   * @return The matrix mNs.
   */
  public IMatrix getmNs() {
    return mNs;
  }

  /** 
   * @return The matrix mMs.
   */
  public IMatrix getmMs() {
    return mMs;
  }

  /** 
   * @return The matrix mAinv.
   */
  public IMatrix getmAinv() {
    return mAinv;
  }

  /** 
   * @return The matrix mB.
   */
  public IMatrix getmB() {
    return mB;
  }

  /** 
   * @return The matrix mQ.
   */
  public IMatrix getmQ() {
    return mQ;
  }

  /**
   * @return The matrix mAu.
   */
  public IMatrix getmAu() {
    return mAu;
  }

  /**
   * @return The matrix mBu.
   */
  public IMatrix getmBu() {
    return mBu;
  }

  /** 
   * @return The matrix mQu.
   */
  public IMatrix getmQu() {
    return mQu;
  }

  /**
   * @return The matrix mAif.
   */
  public IMatrix getmAif() {
    return mAif;
  }

  /** 
   * @return The matrix mBif.
   */
  public IMatrix getmBif() {
    return mBif;
  }

  /** 
   * @return The matrix mQif.
   */
  public IMatrix getmQif() {
    return mQif;
  }

  /**
   * @param sizeOfS A int.
   */
  public void setSizeOfS(int sizeOfS) {
    this.sizeOfS = sizeOfS;
  }

  /** 
   * @param iAddsizeOfS A int.
   */
  public void setiAddsizeOfS(int iAddsizeOfS) {
    this.iAddsizeOfS = iAddsizeOfS;
  }

  /** 
   * @param iAddNumOfEqInternalDoF A int.
   */
  public void setiAddNumOfEqInternalDoF(int iAddNumOfEqInternalDoF) {
    this.iAddNumOfEqInternalDoF = iAddNumOfEqInternalDoF;
  }

  /**
   * @param iAddNumExpEqElementNodesDoF A int.
   */
  public void setiAddNumExpEqElementNodesDoF(int iAddNumExpEqElementNodesDoF) {
    this.iAddNumExpEqElementNodesDoF = iAddNumExpEqElementNodesDoF;
  }

  /** 
   * @param vInitialStress A vector.
   */
  public void setvInitialstress(IVector vInitialStress) {
    this.vInitStress = vInitialStress;
  }

  /**
   * @param mCinv A matrix.
   */
  public void setmCinv(IMatrix mCinv) {
    this.mCinv = mCinv;
  }

  /** 
   * @param mNx A matrix.
   */
  public void setmNx(IMatrix mNx) {
    this.mNx = mNx;
  }

  /** 
   * @param mMx A matrix.
   */
  public void setmMx(IMatrix mMx) {
    this.mMx = mMx;
  }

  /** 
   * @param mNui A matrix.
   */
  public void setmNui(IMatrix mNui) {
    this.mNui = mNui;
  }

  /** 
   * @param mMui A matrix.
   */
  public void setmMui(IMatrix mMui) {
    this.mMui = mMui;
  }

  /** 
   * @param mNs A matrix.
   */
  public void setmNs(IMatrix mNs) {
    this.mNs = mNs;
  }

  /** 
   * @param mMs A matrix.
   */
  public void setmMs(IMatrix mMs) {
    this.mMs = mMs;
  }

  /** 
   * @param mAinv A matrix.
   */
  public void setmAinv(IMatrix mAinv) {
    this.mAinv = mAinv;
  }

  /** 
   * @param mB A matrix.
   */
  public void setmB(IMatrix mB) {
    this.mB = mB;
  }

  /** 
   * @param mQ A matrix.
   */
  public void setmQ(IMatrix mQ) {
    this.mQ = mQ;
  }

  /** 
   * @param mAu A matrix.
   */
  public void setmAu(IMatrix mAu) {
    this.mAu = mAu;
  }

  /** 
   * @param mBu A matrix.
   */
  public void setmBu(IMatrix mBu) {
    this.mBu = mBu;
  }

  /** 
   * @param mQu A matrix.
   */
  public void setmQu(IMatrix mQu) {
    this.mQu = mQu;
  }

  /** 
   * @param mAif A matrix.
   */
  public void setmAif(IMatrix mAif) {
    this.mAif = mAif;
  }

  /** 
   * @param mBif A matrix.
   */
  public void setmBif(IMatrix mBif) {
    this.mBif = mBif;
  }

  /** 
   * @param mQif A matrix.
   */
  public void setmQif(IMatrix mQif) {
    this.mQif = mQif;
  }

  @Override
  public IMatrix getCuu() {

    //TODO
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

    //TODO
    // For now, only used for linear analysis.

    return mNs;

  }


  @Override
  public void evaluateVariables(double f1, double f2) {

    //TODO
    // For now, only used for linear analysis.

    BemModel model = ((BemModel) getModel());

    model.setBoundarySolutionOnNodes(this.evaluateSolutionVector(mNx, getXp().scale2(f1)));
    model.setInternalDisplacementSolutionOnNodes(this
        .evaluateSolutionVector(mNui, getXp().scale2(f1)));

    model.evaluateThirdBIEUsingElasticRelationship(BemProblemDriver.INTERNAL_VARIABLE);

  }

  @Override
  public IVector getXu() {

    //TODO
    // For now only used for non-linear analysis. (?)

    return getDisplacementSolutionVector();

  }

  @Override
  public void setXu(IVector vXu) {

    //TODO
    // For now only used for linear analysis.
    // See better way to differentiate, or make differentiation unneeded.

    if (vXu.getSize() == getSizeOfS()) {

      BemModel model = ((BemModel) getModel());
      model.setSecondVariableSolutionOnNodes(vXu, Degeneration.IVAR);

    }

  }

  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------

  /**
   * @param a A BemImplicitAdapter.
   */
  public void setBemImplicitAdapter(BemImplicitAdapter a) {
    iAdapter = a;
  }

  /**
   * @return A BemImplicitAdapter.
   */
  public BemImplicitAdapter getBemImplicitAdapter() {
    return iAdapter;
  }

  /**
   * @param x A IVector.
   */
  public void setBoundarySolutionOnNodes(IVector x) {
    ((BemModel) getModel()).setBoundarySolutionOnNodes(x);
  }

  /**
   * @param u A IVector.
   */
  public void setInternalDisplacementSolutionOnNodes(IVector u) {
    ((BemModel) getModel()).setInternalDisplacementSolutionOnNodes(u);
  }

  /**
   * @param e A IVector.
   */
  public void setStrainSolutionOnNodes(IVector e) {
    ((BemModel) getModel()).setSecondVariableSolutionOnNodes(e, Degeneration.IVAR);
  }

  /**
   * @return A IVector.
   */
  public IVector getBoundarySolutionVector() {
    return ((BemModel) getModel()).getBoundarySolutionFromNodesAsVector();
  }

  /**
   * @return A IVector.
   */
  public IVector getInternalDisplacementSolutionVector() {
    return ((BemModel) getModel()).getInternalDisplacementSolutionFromNodesAsVector();
  }

  /**
   * @return A IVector.
   */
  public IVector getBoundaryDisplacementSolutionVector() {
    return ((BemModel) getModel()).getBoundaryDisplacementFromNodes();
  }

  /**
   * @return A IVector.
   */
  public IVector getDisplacementSolutionVector() {
    return ((BemModel) getModel()).getDisplacementSolutionFromNodesAsVector();
  }

  /**
   * @return A IVector.
   */
  public IVector getStrainSolutionVector() {
    return ((BemModel) getModel()).getSecondVariableFromActiveInitialFieldNodes(Degeneration.IVAR);
  }

  /**
   * @param boundarySolution A IVector.
   * @return A IVector.
   */
  public IVector collectBoundaryDisplacementSolutionVector(IVector boundarySolution) {
    return ((BemModel) getModel())
        .collectBoundaryDisplacementFromVectorAndFromNodes(boundarySolution);
  }

  /**@param boundarySolution A IVector.
   * @param internalSolution A IVector.
   * @return A IVector.
   */
  public IVector collectDisplacementSolutionVector(IVector boundarySolution, 
      IVector internalSolution) {
    return ((BemModel) getModel())
        .collectDisplacementSolutionFromNodesAsVector(boundarySolution, internalSolution);
  }

  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------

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

        IVector nodalv = new IVector((IVector) bn.getDgn()
            .getRepresentation().getConstitutiveVariables(var));
        v.add(nodalv);
        in++;

      }
    }

    v.scale(1 / in.doubleValue());

    for (Node n : getModel().getNodesList()) {
      BemNode bn = (BemNode) n;
      if (model.nodeActiveInitialField(bn)) {

        IVector nodalv = new IVector((IVector) bn.getDgn()
            .getRepresentation().getConstitutiveVariables(var));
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

  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------

  @Override
  public IMatrix getIncrementalCuu() {

    BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

    // print("     - Getting [C - dS/dE] matrix. \n");
    IMatrix mCdSdE = getmCdSde();

    // print("     - Getting [Ms] matrix. \n");
    IMatrix mMs = new IMatrix(getmMs());

    if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

      // print("     - DIVAR Preparing [IncrementalCuu] matrix (pI, ");
      // IMatrix aux = mMs.mul2(mCdSdE);
      IMatrix aux = specialMatrixReducedMultiplicationFullByDiagonal(mMs, mCdSdE, 
          getModel().getGlobalAnalysisModel().getNumberOfInternalVariables());

      // print("pII). \n");
      IMatrix c = getmC().sub2(aux);

      return c;

    } else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

      // print("     - IVAR Preparing [IncrementalCuu] matrix (pI, ");
      // IMatrix aux = mMs.mul2(mCdSdE);
      IMatrix aux = specialMatrixReducedMultiplicationFullByDiagonal(mMs, mCdSdE, 
          getModel().getGlobalAnalysisModel().getNumberOfInternalVariables());

      // print("pII, ");
      IMatrix mI = new IMatrix(aux.getNumRow(), aux.getNumCol());
      mI.setIdentity();

      // print("pIII). \n");
      IMatrix c = mI.sub2(aux);

      return c;

    }

    return null;

  }

  @Override
  public IVector getFp() {

    BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

    // ----------------------
    // ATTENTION! YET TO CLARIFY NEED FOR THIS. //TODO
    // normalizeSecondVariable(Degeneration.IVAR, 1E-4);
    // ----------------------

    // print("     - Getting [Enn] vector. \n");
    IVector vEnn = getStrainSolutionVector();

    // print("     - Getting {So} vector (may use a return algorithm). \n");
    IVector vSo = getSo();

    setvInitialstress(vSo);

    // print("     - Getting [Ms] matrix. \n");
    IMatrix mMs = new IMatrix(getmMs());

    if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

      // print("     - DIVAR Preparing {fp} vector. \n");
      IVector fp = (getmC().mul(vEnn)).sub2(mMs.mul(vSo));
      return fp;

    } else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

      // print("     - IVAR Preparing {fp} vector. \n");
      IVector fp = (vEnn).sub2(mMs.mul(vSo));
      return fp;

    }

    return null;

  }
  
//  /**
//   * @return vSo A IVector.
//   */
//  public IVector getSo() {
//
//    BemModel model = ((BemModel) getModel());
//
//    IVector vSo = new IVector(getSizeOfS());
//
//    try {
//
//      for(Element e : getModel().getElementsList()){
//
//        BemElement be = (BemElement) e;
//
//        if(be instanceof BemElementWithEmbeddedDiscontLinearCell){
//          
//          if(((BemElementWithEmbeddedDiscontLinearCell) be).getDiscontActive()){
//            
//            int aux1 = 0;
//            int incidenceNumber = -1; 
//            IVector ujump = null;
//
//            for(int j = 0; j < be.getIncidence().size(); j++){
//              
//              ElementNode n = be.getIncidence().get(j);
//
//              BemNode bn = (BemNode) n.getNode();
//              
//              aux1 += 1;
//              incidenceNumber += 1;
//              
//              if(aux1 == 1){
//                
//                ((BemElementWithEmbeddedDiscontLinearCell) be).updateDisplacementJump();
//                ujump = ((BemElementWithEmbeddedDiscontLinearCell) be).getDisplacementJumpVector();
//              }
//
//              ((BemDegenerationForCsdaLinearCell) bn.getDgn()).setIncidenceNumber(incidenceNumber);
//              ((BemDegenerationForCsdaLinearCell) bn.getDgn()).setDisplacementJumpVector(ujump);
//            }
//
//            //((BemElementWithEmbeddedDiscontLinearDisplacements) be).updateBandwidthFromInelasticLaw(bn);
//
//            //((BemDegenerationForCsda) bn.getDgn()).setDiscontinuityBandwidth(((BemElementWithEmbeddedDiscontLinearDisplacements) be).getDiscontinuityBandwidth());
//
//
//          }
//
//          for(int i = 0; i < be.getIncidence().size(); i++){
//
//            ElementNode n = be.getIncidence().get(i);
//
//            BemNode bn = (BemNode) n.getNode();
//
//            IMatrix nodalC = getModel().getGlobalAnalysisModel()
//                .getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
//            IVector nodalE = new IVector((IVector) bn.getDgn()
//                .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
//            IVector nodalS =  new IVector(bn.getDgn().mountDualInternalVariableVector(nodalE));
//
//            // ------------------
//
//            if ((!((BemElementWithEmbeddedDiscontLinearCell) be).getDiscontActive())) {
//
//              ((BemElementWithEmbeddedDiscontLinearCell) be).checkAndActivateDiscontinuity(bn);
//
//              if ((((BemElementWithEmbeddedDiscontLinearCell) be).getDiscontActive())) {
//
//                System.out.println("\n *** DISCONTINUITY ACTIVATED IN ELEMENT "  
//                    + be.getLabel() + " ***");
//
//                ((BemElementWithEmbeddedDiscontLinearCell) be).trackDiscontinuity(model);
//                //((BemElementWithEmbeddedDiscontLinearDisplacements) be).initDiscontParametersOfNewIncidences();
//                
//              }
//
//            }
//
//            // ------------------
//
//            vSo.add2((nodalC.mul(nodalE)).sub2(nodalS), 
//                bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
//
//          }
//
//        }
//
//      }
//
//    } catch (Exception excep) {
//      excep.printStackTrace();
//    }
//
//    return vSo;
//
//  }

  /**
   * @return vSo A IVector.
   */
  public IVector getSo() {

    BemModel model = ((BemModel) getModel());

    IVector vSo = new IVector(getSizeOfS());

    try {

      for(int i = 0; i < getModel().getElementsList().size(); i++){

        BemElement be = (BemElement) getModel().getElementsList().get(i);

        if(be instanceof BemElementWithEmbeddedDiscontLinearDisplacements){

          for(int j = 0; j < be.getIncidence().size(); j++){

            ElementNode n = be.getIncidence().get(j);

            BemNode bn = (BemNode) n.getNode();
            
            IMatrix nodalC = getModel().getGlobalAnalysisModel()
                .getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
            IVector nodalE = new IVector((IVector) bn.getDgn()
                .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
            
            if(((BemElementWithEmbeddedDiscontLinearDisplacements) be).getDiscontActive()){

              if(j == 0){

                ((BemElementWithEmbeddedDiscontLinearDisplacements) be).updateDisplacementJump();

              }

              ((BemDegenerationForCsda) bn.getDgn()).setDisplacementJumpVector(((
                  BemElementWithEmbeddedDiscontLinearDisplacements) be).getDisplacementJumpVector());

            }
            
            IVector nodalS =  new IVector(bn.getDgn().mountDualInternalVariableVector(nodalE));

            // ------------------

            if ((!((BemElementWithEmbeddedDiscontLinearDisplacements) be).getDiscontActive())) {

              ((BemElementWithEmbeddedDiscontLinearDisplacements) be).checkAndActivateDiscontinuity(bn);

              if ((((BemElementWithEmbeddedDiscontLinearDisplacements) be).getDiscontActive())) {

                System.out.println("\n *** DISCONTINUITY ACTIVATED IN ELEMENT "  
                    + be.getLabel() + " ***");

                ((BemElementWithEmbeddedDiscontLinearDisplacements) be).trackDiscontinuity(model);
                
              }

            }

            // ------------------

            vSo.add2((nodalC.mul(nodalE)).sub2(nodalS), 
                bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);

          }

        }

      }

    } catch (Exception excep) {
      excep.printStackTrace();
    }

    return vSo;

  }
  
//  /** 
//  * @return The matrix (mC - mdSde). The elastic matrix minus the tangent operator matrix.
//  */
// public IMatrix getmCdSde() {
//
//   BemModel model = ((BemModel) getModel());
//
//   IMatrix mCdSde = new IMatrix(getSizeOfS(), getSizeOfS());
//
//   try {
//
//     for (Node n : getModel().getNodesList()) {
//       BemNode bn = (BemNode) n;
//       if (model.nodeActiveInitialField(bn)) {
//
//         IMatrix initialElastic = getModel().getGlobalAnalysisModel()
//             .getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
//
//         ArrayList<BemElement> nodeElements = model.getNodeElements(bn);
//
//         if(((BemElementWithEmbeddedDiscontLinearCell) nodeElements.get(0)).getDiscontActive()){
//
//           double discontBandwidth = ((BemElementWithEmbeddedDiscontLinearCell) nodeElements.get(0)).getDiscontinuityBandwidth();
//           ((BemDegenerationForCsdaLinearCell) bn.getDgn()).setDiscontinuityBandwidth(discontBandwidth); 
//
//           //-------------------------------------------------------------------------------------------------------------------------------------------------
//
//           //if(((BemElementWithEmbeddedDiscontLinearDisplacements) nodeElements.get(0)).getIncidence().size() == 2) {
//                 
////             IMatrix dFdU = ((BemElementWithEmbeddedDiscontLinearDisplacements) nodeElements.get(0)).getTangOpForInterfaceEquilibriumEqEvaluation((BemDegenerationForCsda) bn.getDgn());
////             ((BemDegenerationForCsda) bn.getDgn()).setDfDuMatrix(dFdU);
////-------------------------------------------------------------------------------------------------------------------------------------------------------------------
///*              ArrayList<IMatrix> mInterfaceEtList = new ArrayList<IMatrix>();
//             
//             for(int i = 0; i< ((BemElementWithEmbeddedDiscontLinearDisplacements) nodeElements.get(0)).getIncidence().size(); i++){
//               ElementNode en = ((BemElementWithEmbeddedDiscontLinearDisplacements) nodeElements.get(0)).getIncidence().get(i);
//               BemNode bnEn = (BemNode) en.getNode();
//               IMatrix mInterfaceEt = bnEn.getDgn().getRepresentation().getCm().mountCt(bnEn.getDgn().getRepresentation().getAnalysisModel(), bnEn.getDgn().getMaterial(), bnEn.getDgn().getRepresentation().getConstitutiveVariables());
//               mInterfaceEt = bnEn.getDgn().getRepresentation().getAnalysisModel().modifyDualInternalVariablesOperator(mInterfaceEt, bnEn.getDgn().getGeometricProperties());
//               mInterfaceEtList.add(mInterfaceEt);
//
//             }
//             
//             ((BemDegenerationForCsda) bn.getDgn())
//             .setMinterfaceEtList(mInterfaceEtList);*/
//                           
////-------------------------------------------------------------------------------------------------------------------------------------------------------------------
//
///*              for(int i = 0; i< ((BemElementWithEmbeddedDiscontLinearDisplacements) nodeElements.get(0)).getIncidence().size(); i++){
//               ElementNode en = ((BemElementWithEmbeddedDiscontLinearDisplacements) nodeElements.get(0)).getIncidence().get(i);
//               BemNode bnEn = (BemNode) en.getNode();
//               IMatrix mInterfaceEt = bnEn.getDgn().getRepresentation().getCm().mountCt(bnEn.getDgn().getRepresentation().getAnalysisModel(), bnEn.getDgn().getMaterial(), bnEn.getDgn().getRepresentation().getConstitutiveVariables());
//               mInterfaceEt = bnEn.getDgn().getRepresentation().getAnalysisModel().modifyDualInternalVariablesOperator(mInterfaceEt, bnEn.getDgn().getGeometricProperties());
//
//               if(i == 0){
//                 ((BemDegenerationForCsda) bn.getDgn()).setMinterfaceEt1matrix(mInterfaceEt);
//               }else{
//                 ((BemDegenerationForCsda) bn.getDgn()).setMinterfaceEt2matrix(mInterfaceEt);
//               }
//
//             }*/
//           //}
//           
//           //-------------------------------------------------------------------------------------------------------------------------------------------------
//
//         }
//
//         IMatrix nodaldSde = bn.getDgn().mountCt();
//
//         mCdSde.add(initialElastic.sub2(nodaldSde), 
//             bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, 
//             bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
//
//       }
//     }
//
//   } catch (Exception excep) { 
//     excep.printStackTrace(); 
//   }
//
//   return mCdSde;
//
// }

   /** 
   * @return The matrix (mC - mdSde). The elastic matrix minus the tangent operator matrix.
   */
  public IMatrix getmCdSde() {

    IMatrix mCdSde = new IMatrix(getSizeOfS(), getSizeOfS());

    try {
      
      for(int i = 0; i < getModel().getElementsList().size(); i++){

        BemElement be = (BemElement) getModel().getElementsList().get(i);

        if(be instanceof BemElementWithEmbeddedDiscontLinearDisplacements){

          for(int j = 0; j < be.getIncidence().size(); j++){
            
            ElementNode n = be.getIncidence().get(j);

            BemNode bn = (BemNode) n.getNode();
            
            if(((BemElementWithEmbeddedDiscontLinearDisplacements) be).getDiscontActive()){
              
              ((BemDegenerationForCsda) bn.getDgn()).setDiscontinuityBandwidth((
                  (BemElementWithEmbeddedDiscontLinearDisplacements) be).getDiscontinuityBandwidth()); 
              
            }
            
            IMatrix initialElastic = getModel().getGlobalAnalysisModel()
                .getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
            IMatrix nodaldSde = bn.getDgn().mountCt();
            mCdSde.add(initialElastic.sub2(nodaldSde), 
                bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, 
                bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
            
          }
        }
      }

    } catch (Exception excep) { 
      excep.printStackTrace(); 
    }

    return mCdSde;

  }

  /**
   * @return mC Matrix.
   */
  public IMatrix getmC() {

    BemModel model = ((BemModel) getModel());

    IMatrix mC = new IMatrix(getSizeOfS(), getSizeOfS());

    for (Node n : getModel().getNodesList()) {
      BemNode bn = (BemNode) n;
      if (model.nodeActiveInitialField(bn)) {

        IMatrix initialElastic = getModel().getGlobalAnalysisModel()
            .getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
        mC.add(initialElastic, 
            bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, 
            bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);

      }
    }
    
    return mC;

  }

  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------

  /**@param deq A IVector.
   * @return A IVector. */
  public IVector evaluateBoundarySolutionVectorDueToQ(IVector deq) {
    //print("         - Evaluating {mM * vS} vector. \n");
    return this.evaluateSolutionVector(mMxmMsinv, getmC().mul(deq));
    //return this.evaluateSolutionVector(mMx, getmC().mul(deq));
    //return this.evaluateSolutionVector(mMx.mul2(getmCdSde()), deq);
  }

  /**@param deq A IVector.
   * @return A IVector. */
  public IVector evaluateInternalDisplacementSolutionVectorDueToQ(IVector deq) {
    //print("         - Evaluating {mM * vS} vector. \n");
    return this.evaluateSolutionVector(mMuimMsinv, getmC().mul(deq));
    //return this.evaluateSolutionVector(mMui, getmC().mul(deq));
    //return this.evaluateSolutionVector(mMui.mul2(getmCdSde()), deq);
  }

  /**@param iCuu A IMatrix.
   * @param ep A IVector.
   * @return A IVector. */
  public IVector evaluateBoundarySolutionVectorDueToP(IMatrix iCuu, IVector ep) {
    return this.evaluateSolutionVector(mNx, getXp(), mMxmMsinv, getInitalStressDueToP(iCuu, ep));
    //return this.evaluateSolutionVector(mNx, getXp(), mMx, getInitalStressDueToP(iCuu, ep));
    //return this.evaluateSolutionVector(mNx, getXp(), mMx.mul2(getmCdSde()), ep);
  }

  /**@param iCuu A IMatrix.
   * @param ep A IVector.
   * @return A IVector. */
  public IVector evaluateInternalDisplacementSolutionVectorDueToP(IMatrix iCuu, IVector ep) {
    return this.evaluateSolutionVector(mNui, getXp(), mMuimMsinv, getInitalStressDueToP(iCuu, ep));
    //return this.evaluateSolutionVector(mNui, getXp(), mMui, getInitalStressDueToP(iCuu, ep));
    //return this.evaluateSolutionVector(mNui, getXp(), mMui.mul2(getmCdSde()), ep);
  }

  /**@param iCuu A IMatrix.
   * @param ep A IVector.
   * @return A IVector. */
  public IVector getInitalStressDueToP(IMatrix iCuu, IVector ep) {
    return iAdapter.getInitalStressDueToP(this, iCuu, ep);
  }

  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------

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

  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  
  @Override
  public HashMap<String, IMatrix> initMatrices() {

    HashMap<String, IMatrix> matrices = new HashMap<String, IMatrix>();

    matrices.put(mAdisp, new IMatrix(getiSizeEqBoundaryDoF(), getiSizeEqBoundaryDoF()));
    matrices.put(mBdisp, new IMatrix(getiSizeEqBoundaryDoF(), getiSizeExpEqElementNodesDoF()));
    matrices.put(mQdisp, new IMatrix(getiSizeEqBoundaryDoF(), getSizeOfS()));

    matrices.put(mAidisp, new IMatrix(getiSizeEqInternalDoF(), getiSizeEqBoundaryDoF()));
    matrices.put(mBidisp, new IMatrix(getiSizeEqInternalDoF(), getiSizeExpEqElementNodesDoF()));
    matrices.put(mQidisp, new IMatrix(getiSizeEqInternalDoF(), getSizeOfS()));

    matrices.put(mAs, new IMatrix(getSizeOfS(), getiSizeEqBoundaryDoF()));
    matrices.put(mBs, new IMatrix(getSizeOfS(), getiSizeExpEqElementNodesDoF()));
    matrices.put(mQs, new IMatrix(getSizeOfS(), getSizeOfS()));

    return matrices;

  }

  @Override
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

    setmB(mBdisp);
    setmQ(mQdisp);
    setmAu(mAidisp);
    setmBu(mBidisp);
    setmQu(mQidisp);
    setmAif(mAs);
    setmBif(mBs);
    setmQif(mQs);

    startSecondTimer("Inverting matrix Adisp...");
    final IMatrix ai = mAdisp.inverse();
    endSecondTimer();

    setmAinv(ai);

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

    startSecondTimer("Evaluating [mEeoinv] matrix... ");
    IMatrix mMsinv = mMs.inverse();
    endSecondTimer();

    mMxmMsinv = new IMatrix(mMx);
    mMxmMsinv.mulInMultipleThreads(mMsinv);

    mMuimMsinv = new IMatrix(mMui);
    mMuimMsinv.mulInMultipleThreads(mMsinv);

    if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null 
        && ((BemProblemDriver) getModel().getProblemDriver())
          .getInitialFieldLabel().equals(Degeneration.IVAR)) {

      print("\n");

      startSecondTimer("Evaluating [C-1] matrix... (IVAR as initial field)");
      IMatrix ic = getmC().inverse();
      endSecondTimer();

      setmCinv(ic);

      startSecondTimer("Evaluating [Mx.C-1] matrix... (IVAR as initial field)");
      mMx.mulInMultipleThreads(ic);
      endSecondTimer();

      startSecondTimer("Evaluating [Mui.C-1] matrix... (IVAR as initial field)");
      mMui.mulInMultipleThreads(ic);
      endSecondTimer();

      startSecondTimer("Evaluating [Ms.C-1] matrix... (IVAR as initial field)");
      mMs.mulInMultipleThreads(ic);
      endSecondTimer();

      startSecondTimer("Evaluating [mMx.mMs-1.C-1] matrix... (IVAR as initial field)");
      mMxmMsinv.mulInMultipleThreads(ic);
      endSecondTimer();

      startSecondTimer("Evaluating [mMui.mMs-1.C-1] matrix... (IVAR as initial field)");
      mMuimMsinv.mulInMultipleThreads(ic);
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

    ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

    assembleFirstBieFreeTerms(matrices, ccp, ccpElements);
    assembleSecondBieFreeTerms(matrices, ccp, ccpElements, pd.getSecondBIEFormulationKey(ccp));

    for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
      BemElement element = (BemElement) el.next();
      if (element.isActive()) {

        HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
        element.getC(ccp, coefficients, BemElement.FIRST_BIE + BemElement.SECOND_BIE);

        assembleFirstBie(matrices, ccp, element, ccpElements, coefficients);
        assembleSecondBie(matrices, ccp, element, ccpElements, 
            coefficients, pd.getSecondBIEFormulationKey(ccp));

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
      getFirstBIEFormulation(ccp).contributionForDiagonalTerms((BemModel) getModel(), 
          matrices.get(mAdisp), matrices.get(mBdisp), ccp, element, coefficients);
      assembleBIEClassicTerms(BemElement.FIRST_BIE, Node.EQUATIONS, matrices.get(mAdisp), 
          matrices.get(mBdisp), matrices.get(mQdisp), ccp, element, ccpElements, coefficients, 1.0);
    } else {
      getFirstBIEFormulation(ccp).contributionForDiagonalTerms((BemModel) getModel(), 
          matrices.get(mAidisp), matrices.get(mBidisp), ccp, element, coefficients);
      assembleBIEClassicTerms(BemElement.FIRST_BIE, Node.EQUATIONS, matrices.get(mAidisp), 
          matrices.get(mBidisp), matrices.get(mQidisp), 
          ccp, element, ccpElements, coefficients, -1.0);
    }

  }


  /** Adds the contribution of the free terms of the first BIE.
   * @param matrices A map with the system matrices.
   * @param ccp A BemNode.
   * @param ccpElements An ArrayList with BemElements. */
  public void assembleFirstBieFreeTerms(HashMap<String, IMatrix> matrices, BemNode ccp, 
      ArrayList<BemElement> ccpElements) {

    if (!ccp.isInternal()) {

      getFirstBIEFormulation(ccp).contributionForBoundaryDiagonalClassicalFreeTerm(
          matrices.get(mAdisp), matrices.get(mBdisp), ccp, ccpElements);
      getFirstBIEFormulation(ccp).contributionForBoundaryDiagonalInfiniteDomain(
          (BemModel) getModel(), matrices.get(mAdisp), matrices.get(mBdisp), ccp, ccpElements);

    }

  }

  /** Assemble the matrix system of the second BIE. As:
   * 
  <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param matrices A map with the system matrices.
   * @param ccp Current collocation point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param coefficients A matrix which holds the coefficients with the collocation point at cp.
   * @param formulation A string. */
  public void assembleSecondBie(HashMap<String, IMatrix> matrices, BemNode ccp, BemElement element, 
      ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients, 
      String formulation) {

    if (formulation.equals(BemProblemDriver.CLASSICAL) 
        || formulation.equals(BemProblemDriver.SELFREGULAR)) {
      assembleBIEClassicTerms(BemElement.SECOND_BIE, Node.DIVEQUATIONS, 
          matrices.get(mAs), matrices.get(mBs), matrices.get(mQs), 
          ccp, element, ccpElements, coefficients, -1.0);
    }

    if (formulation.equals(BemProblemDriver.SELFREGULAR)) {
      assembleSecondBieBSelfRegularTerms(matrices.get(mAs), 
          matrices.get(mBs), ccp, element, ccpElements, coefficients);
    }

  }

  /** Assemble the matrix system of the second BIE. As:
   * 
  <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param matrices A map with the system matrices.
   * @param ccp Current collocation point.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param formulation A string. */
  public void assembleSecondBieFreeTerms(HashMap<String, IMatrix> matrices, BemNode ccp, 
      ArrayList<BemElement> ccpElements, String formulation) {

    if (formulation.equals(BemProblemDriver.CLASSICAL) 
        || formulation.equals(BemProblemDriver.SELFREGULAR)) {
      assembleSecondBieClassicalFreeTerms(matrices.get(mBs), matrices.get(mQs), ccp);
    }

    if (formulation.equals(BemProblemDriver.BOUNDARY_RECOVERY) 
        || formulation.equals(BemProblemDriver.SELFREGULAR)) {
      assembleSecondBieBoundaryRecoveryTerms(matrices.get(mAs), matrices.get(mBs), ccp);
    }

    if (formulation.equals(BemProblemDriver.BOUNDARY_RECOVERY)) {
      assembleSecondBieDomainRecoveryTerms(matrices.get(mAs), 
          matrices.get(mBs), matrices.get(mQs), ccp, ccpElements);
    }

  }

  /** Assemble the matrix system of the second BIE. As:
   * 
  <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param mAs A IMatrix.
   * @param mBs A IMatrix.
   * @param ccp Current collocation point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param coefficients A matrix which holds the coefficients with the collocation point at cp. */
  public void assembleSecondBieBSelfRegularTerms(IMatrix mAs, IMatrix mBs, BemNode ccp, 
      BemElement element, ArrayList<BemElement> ccpElements, 
      HashMap<String, IMatrix> coefficients) {

    //---------------------------------------------------------
    //---------------------------------------------------------
    // SELF-REGULAR FORMULATION BOUNDARY INTEGRATION TERMS
    //---------------------------------------------------------
    //---------------------------------------------------------

    ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();
    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    // (* 'nbn' = the nearest boundary node from 'ccp'. 
    //    If 'ccp' is a boundary node, 'nbn' = 'ccp'.*)
    BemNode nbn = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
    ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

    BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();
    int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
    int ccpDiv = am.getNumberOfDualInternalVariables();

    // (* 'nbnElements' = a list with all the boundary elements which share nbn. *)
    ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nbn);

    // (*Referencing transformation matrices of the displacement gradient. 
    //   See AnalysisModel classes.*)
    IMatrix matT = am.getDisplacementGradientTStressMatrix(
        ccp.getDgn().getMaterial().getMaterialValues());

    if (!element.isInternal()) {

      IMatrix matS = coefficients.get(BemElement.SR_SECOND_BIE_SECOND_KERNEL);
      IMatrix matSx = coefficients.get(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL);
      IMatrix matDn = coefficients.get(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL);

      // (* 'sharenbn' = a boolean which informs if the element being integrated contains 
      //    the 'nbn' ( = true) or not ( = false). as an incidence*)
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
            ElementNode nearestBoundaryElementNode = nbnElements.get(t).getIncidence()
                .get(nbnElements.get(t).coincidesWithWhichIncidence(nbn));
            ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode
                .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
            for (int i = 0; i < ccpDivEquations.size(); i++) {
              mBs.addElement(ccpDivEquations.get(i) - 1, nbnExpEquations.get(r) - 1, 
                  matS.getElement(i, r) / nbnElements.size());
            }
          }
        } else {
          // >> (* DISPLACEMENT NOT PRESCRIBED. *)
          for (int i = 0; i < ccpDivEquations.size(); i++) {
            mAs.addElement(ccpDivEquations.get(i) - 1, nbnEquations.get(r) - 1, 
                matS.getElement(i, r));
          }
        }
      }

      // (* 'auxUkmNbnElements' = auxiliary list of elements which share the nearest boundary 
      //    for the displacement gradient evaluation. *)

      ArrayList<BemElement> auxUkmNbnElements = new ArrayList<BemElement>();
      if (sharenbn) {
        auxUkmNbnElements.add(element);
      } else {
        auxUkmNbnElements = nbnElements;
      }

      // (* Allocating all second integral equation self-regular formulation displacement 
      //    gradient related coefficients. *)
      // (* For boundary and internal collocation points. *)
      // (* Loop on boundary elements which share regularizing point P. *)

      for (int nbes = 0; nbes < auxUkmNbnElements.size(); nbes++) {

        BemElement be = auxUkmNbnElements.get(nbes);
        ElementNode nearestBoundaryElementNode = be.getIncidence()
            .get(be.coincidesWithWhichIncidence(nbn));
        ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode
            .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

        HashMap<String, IMatrix> displacementGradientMatrices = be
            .getDisplacementGradientMatrices(nbn);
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

            double coefficient = matSxxiA.getElement(i, r) 
                - matSxpA.getElement(i, r) - matDnta.getElement(i, r);
            coefficient = coefficient / auxUkmNbnElements.size();

            // ------------------------------------------------------------------
            // (* Checking if the element node "alpha" has 
            //    tractions prescribed in the "r" DOF direction. *)
            // ------------------------------------------------------------------

            // >> (* TRACTION PRESCRIBED. *)
            if (nearestBoundaryElementNode
                .getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
              if (!nearestBoundaryElementNode
                  .getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
                mBs.addElement(ccpDivEquations.get(i) - 1, nbnExpEquations.get(r) - 1, coefficient);
              }
            }

            // >> (* TRACTION NOT PRESCRIBED. *)
            if (!nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED)
                .getBooleanPointValue(r)) {
              mAs.addElement(ccpDivEquations.get(i) - 1, nbnEquations.get(r) - 1, coefficient);
            }
          }
        }

        for (int alpha = 0; alpha < be.getIncidence().size(); alpha++) {
          ElementNode nbenalpha = be.getIncidence().get(alpha);
          ArrayList<Integer> nbenalphaEqs = nbenalpha
              .getNodeValues(Node.EQUATIONS).getIntPointValue();
          ArrayList<Integer> nbenalphaExpEqs = nbenalpha
              .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

          IMatrix matBalpha = new IMatrix(ccpDoF * ccpDoF, ccpDoF);
          matB.copySubMatrix(0, alpha * ccpDoF, matBalpha.getNumRow(), 
              matBalpha.getNumCol(), 0, 0, matBalpha);

          IMatrix matSxpB = (matS.mul2(matXp)).mul2(matBalpha);
          IMatrix matSxxiB = matSx.mul2(matBalpha);
          IMatrix matDntb = (matDn.mul2(matT)).mul2(matBalpha);

          // (* Allocating second integral equation boundary coefficients. *)
          // (* For boundary and internal collocation points. *)
          for (int i = 0; i < ccpDiv; i++) {
            for (int r = 0; r < ccpDoF; r++) {

              double coefficient = matSxxiB.getElement(i, r) 
                  - matSxpB.getElement(i, r) - matDntb.getElement(i, r);
              coefficient = coefficient / auxUkmNbnElements.size();

              // -----------------------------------------------------------------
              // (* Checking if the element node "alpha"'s node 
              //    is restrained in the "r" DOF direction. *)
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

  /** Assemble the matrix system of the second BIE. As:
   *   
  <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param mAs A IMatrix.
   * @param mBs A IMatrix.
   * @param ccp Current collocation point.*/
  public void assembleSecondBieBoundaryRecoveryTerms(IMatrix mAs, IMatrix mBs, BemNode ccp) {

    //---------------------------------------------------------
    //---------------------------------------------------------
    // BOUNDARY RECOVERY
    //---------------------------------------------------------
    //---------------------------------------------------------

    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    // (* 'nbn' = the nearest boundary node from 'ccp'. 
    //    If 'ccp' is a boundary node, 'nbn' = 'ccp'. *)
    BemNode nbn = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
    ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

    BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();
    int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
    int ccpDiv = am.getNumberOfDualInternalVariables();

    // (* 'nbnElements' = a list with all the boundary elements which share nbn. *)
    ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nbn);

    IMatrix matRecoveryT = ((BemProblemDriver) getModel().getProblemDriver())
        .getDisplacementGradientSecondBIETMatrix(nbn, am);

    for (int nbes = 0; nbes < nbnElements.size(); nbes++) {

      BemElement be = nbnElements.get(nbes);
      ElementNode nearestBoundaryElementNode = be.getIncidence()
          .get(be.coincidesWithWhichIncidence(nbn));
      ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode
          .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

      HashMap<String, IMatrix> displacementGradientMatrices = be
          .getDisplacementGradientMatrices(nbn);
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
          //    prescribed in the "r" DOF direction. *)
          // ---------------------------------------------------------------------

          // >> (* TRACTION PRESCRIBED. *)
          if (nearestBoundaryElementNode
              .getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
            if (!nearestBoundaryElementNode
                .getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
              mBs.addElement(ccpDivEquations.get(i) - 1, nbnExpEquations.get(r) - 1, coefficient);
            }
          }

          // >> (* TRACTION NOT PRESCRIBED. *)
          if (!nearestBoundaryElementNode
              .getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
            mAs.addElement(ccpDivEquations.get(i) - 1, nbnEquations.get(r) - 1, coefficient);
          }
        }
      }

      for (int alpha = 0; alpha < be.getIncidence().size(); alpha++) {
        ElementNode nbenalpha = be.getIncidence().get(alpha);
        ArrayList<Integer> nbenalphaEqs = nbenalpha
            .getNodeValues(Node.EQUATIONS).getIntPointValue();
        ArrayList<Integer> nbenalphaExpEqs = nbenalpha
            .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

        IMatrix matBalpha = new IMatrix(ccpDoF * ccpDoF, ccpDoF);
        matB.copySubMatrix(0, alpha * ccpDoF, matBalpha.getNumRow(), 
            matBalpha.getNumCol(), 0, 0, matBalpha);

        IMatrix matRecoveryTb = matRecoveryT.mul2(matBalpha);

        // (* Allocating second integral equation boundary coefficients. *)
        // (* For boundary and internal collocation points. *)
        for (int i = 0; i < ccpDiv; i++) {
          for (int r = 0; r < ccpDoF; r++) {

            double coefficient = matRecoveryTb.getElement(i, r) / nbnElements.size();

            // -----------------------------------------------------------------------
            // (* Checking if the element node "alpha"'s node is 
            //    restrained in the "r" DOF direction. *)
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

  /** Assemble the matrix system of the second BIE. As:
   * 
  <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param mAs A IMatrix.
   * @param mBs A IMatrix.
   * @param mQs A IMatrix.
   * @param ccp Current collocation point.
   * @param ccpElements A list with all the boundary elements which share ccp.*/
  public void assembleSecondBieDomainRecoveryTerms(IMatrix mAs, IMatrix mBs, IMatrix mQs, 
      BemNode ccp, ArrayList<BemElement> ccpElements) {

    //---------------------------------------------------------
    //---------------------------------------------------------
    // DOMAIN FIELD RECOVERY
    //---------------------------------------------------------
    //---------------------------------------------------------

    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    ArrayList<BemElement> ccpDomainElements = ((BemModel) getModel()).getNodeInternalElements(ccp);

    //---------------------------------------------------------

    for (int eln = 0; eln < ccpDomainElements.size(); eln++) {
      BemElement be = ccpDomainElements.get(eln);
      if (be.isActive()) {

        for (int j = 0; j < ccpElements.size(); j++) {

          IMatrix matCmn = be.getInternalElementContributionToRecoveryDueToInitialFieldTerms(ccp, 
              ccpElements.get(j).getNodeNormal(ccp));

          // ------------------------------------------

          if (((BemProblemDriver) be.getProblemDriver()).getSecondBieKey()
              .equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
            if (matCmn.getNumRow() == matCmn.getNumCol()) {
              if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
                  || (be.getFieldLabel().equals(BemElement.INITIAL_FIELD) 
                      && ((BemProblemDriver) be.getProblemDriver())
                        .getInitialFieldLabel().equals(Degeneration.DIVAR))) {
                for (int q = 0; q < matCmn.getNumRow(); q++) {
                  matCmn.addElement(q, q, 1.0);
                }
              }
              if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
                  || ((be.getFieldLabel().equals(BemElement.INITIAL_FIELD) 
                      && ((BemProblemDriver) be.getProblemDriver())
                        .getInitialFieldLabel().equals(Degeneration.IVAR)))) {
                IMatrix matE = be.getAnalysisModel()
                    .getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
                matCmn.add(matE);
              }
            }
          }

          // ------------------------------------------

          matCmn.scale(1.0 / ccpElements.size());

          for (int i = 0; i < ccpDivEquations.size(); i++) {

            // ------------------------------------------------------------------------------
            // (* Adding contribution to the Bs matrix. *)

            if (be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) 
                || be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

              ElementNode ccpElementNode = new ElementNode();
              if (be instanceof BemConstantElement) {
                ccpElementNode = be.getIncidence().get(0);
              } else {
                ccpElementNode = be.getIncidence().get(be.coincidesWithWhichIncidence(ccp));
              }
              ArrayList<Integer> ccpExpEquations = ccpElementNode
                  .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
              for (int k = 0; k < ccpExpEquations.size(); k++) {
                mBs.addElement(ccpDivEquations.get(i) - 1, 
                    ccpExpEquations.get(k) - 1, matCmn.getElement(i, k) / ccpDomainElements.size());
              }

            }

            // ------------------------------------------------------------------------------
            // (* Adding contribution to the Qs matrix. *)

            if (be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

              for (int k = 0; k < ccpDivEquations.size(); k++) {
                mQs.addElement(ccpDivEquations.get(i) - 1, 
                    ccpDivEquations.get(k) - 1, matCmn.getElement(i, k) / ccpDomainElements.size());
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
  public void assembleSecondBieClassicalFreeTerms(IMatrix mBs, IMatrix mQs, BemNode ccp) {

    //---------------------------------------------------------
    //---------------------------------------------------------
    // NON-LINEAR CLASSICAL FORMULATION FREE TERM
    //---------------------------------------------------------
    //---------------------------------------------------------

    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    ArrayList<BemElement> cppInternalElements = ((BemModel) getModel())
        .getNodeInternalElements(ccp);
    for (int j = 0; j < cppInternalElements.size(); j++) {

      BemElement be = cppInternalElements.get(j);

      if (be.isActive()) {

        double aux = 0.0;
        if (ccp.isInternal()) {
          aux = 1.0;
        } else {
          aux = 0.5;
        }

        ElementNode cen = cppInternalElements.get(j).getIncidence()
            .get(cppInternalElements.get(j).coincidesWithWhichIncidence(ccp));

        FundamentalSolution fs = ((BemProblemDriver) getModel().getProblemDriver())
            .getFundamentalSolution();
        IMatrix matFreeTerm = fs.getSecondBieFreeTerm(be.getSecondBIEInternalElementFreeTerm(), 
            ccp.getDgn().getMaterial().getMaterialValues());

        // ------------------------------------------

        if (((BemProblemDriver) be.getProblemDriver()).getSecondBieKey()
            .equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
          if (matFreeTerm.getNumRow() == matFreeTerm.getNumCol()) {
            if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
                || (be.getFieldLabel().equals(BemElement.INITIAL_FIELD) 
                    && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel()
                    .equals(Degeneration.DIVAR))) {
              for (int q = 0; q < matFreeTerm.getNumRow(); q++) {
                matFreeTerm.addElement(q, q, 1.0);
              }
            }
            if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
                || ((be.getFieldLabel().equals(BemElement.INITIAL_FIELD) 
                    && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel()
                    .equals(Degeneration.IVAR)))) {
              IMatrix matE = be.getAnalysisModel()
                  .getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
              matFreeTerm.add(matE);
            }
          }
        }

        // ------------------------------------------

        for (int i = 0; i < ccpDivEquations.size(); i++) {

          // -----------------------------------------------------------------------------
          // (* Adding contribution of second integral equation free-term 
          //    (when approximating stress or strain) on the B matrices. *)

          if (be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) 
              || be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

            ArrayList<Integer> cenExpEquations = cen
                .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
            for (int k = 0; k < cenExpEquations.size(); k++) {

              mBs.addElement(ccpDivEquations.get(i) - 1, cenExpEquations.get(k) - 1, 
                  aux * matFreeTerm.getElement(i, k) / cppInternalElements.size());

            }

          }

          // -----------------------------------------------------------------------------
          // (* Adding contribution of second integral equation free-term 
          //    (when approximating a initial field) on the B matrices. *)

          if (be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

            ArrayList<Integer> cenDivEquations = cen
                .getNodeValues(ElementNode.DIVEQUATIONS).getIntPointValue();
            for (int k = 0; k < cenDivEquations.size(); k++) {

              mQs.addElement(ccpDivEquations.get(i) - 1, cenDivEquations.get(k) - 1, 
                  aux * matFreeTerm.getElement(i, k) / cppInternalElements.size());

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

        if (model.nodeActiveInitialField(bn)) {
          for (int j = 0; j < bn.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
            nunBoundaryAndInternalDiv++;
            bn.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDiv);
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
            for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS)
                .getSize(); j++) {
              nunExpEqElementNodesDoF++;
              elmnode.getElementNodeValues(ElementNode.EQUATIONS)
                .setPointValueAsInt(j, nunExpEqElementNodesDoF);
            }
          }

          if (element.isInternal() && !element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {
            for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS)
                .getSize(); j++) {
              nunExpEqElementNodesDoF++;
              elmnode.getElementNodeValues(ElementNode.EQUATIONS)
                .setPointValueAsInt(j, nunExpEqElementNodesDoF);
            }
          }
        }
      }
    }

    setSizeOfXu(nunEqBoundaryDoF);

    setiSizeEqBoundaryDoF(nunEqBoundaryDoF);
    setiSizeEqInternalDoF(nunEqInternalDoF);
    setSizeOfS(nunBoundaryAndInternalDiv);

    setiSizeExpEqElementNodesDoF(nunExpEqElementNodesDoF);

  }

  @Override
  public IVector getNu() {

    IVector vectorNu = new IVector(getSizeOfS());

    //TODO
    // (* Apparently the best way is to implement appropriate fundamental solution. *)

    return vectorNu;

  }

  @Override
  public void update() throws Exception {

    // -------------------------------------------------------------------------
    // (* Extrapolating and setting on model the internal and 
    //    dual internal variable for boundary. *)
    // (* This method is only called if the second BIE boundary formulation 
    //    is equal to NONE.  *)

    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

    if (pd.getSecondBieKey() != BemProblemDriver.NONE 
        && pd.getSecondBIEBoundaryFormulationKey() == BemProblemDriver.NONE) {
      model.extrapolateToBoundaryNodesSecondAndThirdBIE();
    }

    if (model.getGeometricNodesList().size() != 0) {
      model.extrapolateToGeometricNodesSecondAndThirdBIE();
      model.extrapolateToGeometricNodesStateVariables();
    }

    // -------------------------------------------------------------------------

    getModel().update();

  }

  /** Update this assembler for new nodes given as a list.
   * 
   * @param model A BemModel.
   * @param factor A double.
   * @return updated A boolean.
   */
  public boolean updateAssemblerForNewInternalElements(BemModel model, double factor) {

    boolean updated = false;

    //ArrayList<BemElement> newbes = CellActivatorCriteria.check(model);
    if (model.getCellGC() != null) {

      ArrayList<BemElement> newbes = model.getCellGC().check(model);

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
  
  //------------------------------------------------------------------------------------------------------------------- Insertion by Tiago 14/01/2019
  
  
  /** Update this assembler for new nodes given as a list.
   * 
   * @param model A BemModel.
   * @param factor A double.
   * @return updated A boolean.
   */
  public boolean updateAssemblerForNewInternalCellIncidencesForConstantCell(BemModel model, double factor) {
    
    boolean updated = false;

    //ArrayList<BemElement> newbes = CellActivatorCriteria.check(model);
    if (model.getCellNewIncidenceGCForConstantCell() != null) {

      ArrayList<BemElement> newbes = model.getCellNewIncidenceGCForConstantCell().check(model);
      
      if (newbes.size() != 0) {
        
        ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).setFillAssemblerForNewIncidences(true);
        
        ((BemModel) getModel()).activateGivenInternalElements(newbes); // Ok
        numberEquationsForNewIncidenceForConstantCell(newbes);
        assembleMatricesForNewIncidenceForConstantCell(newbes);
        setInternalDisplacementSolutionOnNewIncidenceForConstantCell(newbes, factor);
        setStrainSolutionOnNewIncidenceForConstantCell(newbes, factor);
        
        ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).setFillAssemblerForNewIncidences(false);
        
        //((BemDegenerationForCsda) ((BemNode) ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getIncidence().get(0).getNode()).getDgn()).setIsNewNode(false);
        //((BemDegenerationForCsda) ((BemNode) ((BemElementWithEmbeddedDiscontLinearDisplacements) newbes.get(0)).getIncidence().get(1).getNode()).getDgn()).setIsNewNode(false);
        
        updated = true;
      }

    }

    return updated;

  }
  
  /** Update this assembler for new nodes given as a list.
   * 
   * @param model A BemModel.
   * @param factor A double.
   * @return updated A boolean.
   */
  public boolean verifyDiscontInLastElement(BemModel model, double factor) {
    
    boolean updated = false;
    
    int modelSize = model.getElementsList().size();
    
    int incidenceSize = ((BemElementWithEmbeddedDiscontLinearDisplacements) model.getElementsList().get(modelSize-1)).getIncidence().size();
    
    boolean discontActive = ((BemElementWithEmbeddedDiscontLinearDisplacements) model.getElementsList().get(modelSize-1)).getDiscontActive();
    
    if((incidenceSize == 1) && (discontActive == true)) {
      
      updated = true;
          
    }

    return updated;

  }
  
  /** Update this assembler for new nodes given as a list.
   * 
   * @param model A BemModel.
   * @param factor A double.
   * @return updated A boolean.
   */
  public boolean updateAssemblerForNewInternalCellIncidences(BemModel model, double factor) {

    boolean updated = false;

    if (model.getCellNewIncidencesGC() != null) {

      BemElementWithEmbeddedDiscontLinearDisplacements element = null;
      
      ArrayList<BemElement> newbes = new ArrayList();

      for(int i=0; i<model.getElementsList().size(); i++){

        if(model.getElementsList().get(i) instanceof BemElementWithEmbeddedDiscontLinearDisplacements &&
            ((BemElementWithEmbeddedDiscontLinearDisplacements) model.getElementsList().get(i)).getDiscontActive() == true 
            && ((BemElementWithEmbeddedDiscontLinearDisplacements) model.getElementsList().get(i)).getIncidence().size() == 1){

          element = (BemElementWithEmbeddedDiscontLinearDisplacements) model.getElementsList().get(i);
          
          model.getCellNewIncidencesGC().check(model, element);
          
          newbes.add(element); 

        }

      }

      if (newbes.size() != 0) {
        
        for (BemElement elementAux: newbes) {
          
          ((BemElementWithEmbeddedDiscontLinearDisplacements) elementAux).setFillAssemblerForNewIncidences(true);
          
        }

        ((BemModel) getModel()).activateGivenInternalElements(newbes); // Ok
        numberEquationsForNewIncidences(newbes);
        assembleMatricesForNewIncidences(newbes);
        setInternalDisplacementSolutionOnNewIncidences(newbes, factor);
        setStrainSolutionOnNewIncidences(newbes, factor);

        for (BemElement elementAux: newbes) {
          
          ((BemElementWithEmbeddedDiscontLinearDisplacements) elementAux).setFillAssemblerForNewIncidences(false);
          
        }

        updated = true;
      }

    }

    return updated;

  }
  
  public void fillMqMatrices(HashMap<String, IMatrix> matrices, ArrayList<BemElement> newbes) { // inserted by Tiago
    
    IMatrix mAidisp = matrices.get("mAidisp");
    IMatrix mBidisp = matrices.get("mBidisp");
    IMatrix mQidisp = matrices.get("mQidisp");

    IMatrix mQdisp = matrices.get("mQdisp");

    IMatrix mAs = matrices.get("mAs");
    IMatrix mBs = matrices.get("mBs");    
    IMatrix mQs = matrices.get("mQs");
    
    int numberOfElements = newbes.size();

    for(BemElement element : newbes){

      fillmAidispMatrix(mAidisp, element); // OK
      fillmBidispMatrix(mBidisp, element); // OK
      fillmQidispMatrix(mQidisp, element, numberOfElements); // OK

      fillmQdispMatrix(mQdisp, element); // OK

      fillmAsMatrix(mAs, element); // OK
      fillmBsMatrix(mBs, element); // OK
      fillmQsMatrix(mQs, element, numberOfElements); // OK

    }

    /*    fillmQidispMatrixOther(mQidisp, element);
    fillmQdispMatrixOther(mQdisp, element);
    fillmQsMatrixOther(mQs, element);*/

  }
  
  public void fillmAsMatrix(IMatrix mAs, BemElement element) { // inserted by Tiago
    
    ArrayList<Integer> cenDIVEquations = element.getIncidence().get(0).getNode()
        .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    for (int k = 0; k < mAs.getNumCol(); k++) {

      for (int r = 0; r < cenDIVEquations.size(); r++) {
        
        mAs.setElement(cenDIVEquations.get(r) - 1, k, 0.0);
        
      }

    }
    
  }
  
  public void fillmBsMatrix(IMatrix mBs, BemElement element) { // inserted by Tiago
    
    ArrayList<Integer> cenDIVEquations = element.getIncidence().get(0).getNode()
        .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    for (int k = 0; k < mBs.getNumCol(); k++) {


      for (int r = 0; r < cenDIVEquations.size(); r++) {
        
        mBs.setElement(cenDIVEquations.get(r) - 1, k, 0.0);
        
      }

    }
    
  }
  
  public void fillmAidispMatrix(IMatrix mAidisp, BemElement element) { // inserted by Tiago

    for (int k = 0; k < mAidisp.getNumCol(); k++) {

      ArrayList<Integer> cenEquations = element.getIncidence().get(0).getNode()
          .getNodeValues(Node.EQUATIONS).getIntPointValue();
      for (int r = 0; r < cenEquations.size(); r++) {
        mAidisp.setElement(cenEquations.get(r) - 1, k, 0.0);
      }

    }
    
  }
  
  public void fillmBidispMatrix(IMatrix mBidisp, BemElement element) { // inserted by Tiago

    for (int k = 0; k < mBidisp.getNumCol(); k++) {

      ArrayList<Integer> cenEquations = element.getIncidence().get(0).getNode()
          .getNodeValues(Node.EQUATIONS).getIntPointValue();
      for (int r = 0; r < cenEquations.size(); r++) {
        mBidisp.setElement(cenEquations.get(r) - 1, k, 0.0);
      }

    }
    
  }
  
  public void fillmQdispMatrixOther(IMatrix mQdisp, BemElement element) { // inserted by Tiago

    for (int k = 0; k < mQdisp.getNumRow(); k++) {

      ArrayList<Integer> cenDIVEquations = element.getIncidence().get(0).getNode()
          .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
      for (int r = 0; r < cenDIVEquations.size(); r++) {
        mQdisp.setElement(k, cenDIVEquations.get(r) - 1, 0.0);
      }

    }
    
  }
  
  public void fillmQidispMatrixOther(IMatrix mQidisp, BemElement element) { // inserted by Tiago
    
    ArrayList<Integer> cenDIVEquations = element.getIncidence().get(0).getNode()
        .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
    
    ArrayList<Integer> cenEquations = element.getIncidence().get(0).getNode()
        .getNodeValues(Node.EQUATIONS).getIntPointValue();
    
/*    for (int k = 0; k < cenEquations.size(); k++) {

      for (int r = 0; r < cenDIVEquations.get(2); r++) {
        mQidisp.setElement(cenEquations.get(k) - 1, r, 0.0);
      }

    }*/
    
    for (int k = 0; k < cenEquations.get(1); k++) {

      for (int r = 0; r < cenDIVEquations.size(); r++) {
        mQidisp.setElement(k, cenDIVEquations.get(r) - 1, 0.0);
      }

    }

  }
  
  public void fillmQsMatrixOther(IMatrix mQs, BemElement element) { // inserted by Tiago
    
    ArrayList<Integer> cenDIVEquations = element.getIncidence().get(0).getNode()
        .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
    
/*    for (int k = 0; k < cenDIVEquations.size(); k++) {

      for (int r = 0; r < cenDIVEquations.get(2); r++) {
        mQs.setElement(cenDIVEquations.get(k) - 1, r, 0.0);
      }

    }*/
    
    for (int k = 0; k < cenDIVEquations.get(2); k++) {

      for (int r = 0; r < cenDIVEquations.size(); r++) {
        mQs.setElement(k, cenDIVEquations.get(r) - 1, 0.0);
      }

    }
    
  }
  
  public void fillmQdispMatrix(IMatrix mQdisp, BemElement element) { // inserted by Tiago
    
    ArrayList<Integer> cenDIVEquations = element.getIncidence().get(0).getNode()
        .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    for (int k = 0; k < mQdisp.getNumRow(); k++) {

      for (int r = 0; r < cenDIVEquations.size(); r++) {
        
        mQdisp.setElement(k, cenDIVEquations.get(r) - 1, 0.0);
        
      }

    }
    
  }
  
  public void fillmQidispMatrix(IMatrix mQidisp, BemElement element, int numberOfElements) { // inserted by Tiago
    
    ArrayList<Integer> cenDIVEquations = element.getIncidence().get(0).getNode()
        .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
    
    ArrayList<Integer> cenEquations = element.getIncidence().get(0).getNode()
        .getNodeValues(Node.EQUATIONS).getIntPointValue();
    
    for(int k = 0; k < cenEquations.size(); k++){
      
      for(int r = 0; r < mQidisp.getNumCol() - (3*numberOfElements); r++){
        
        mQidisp.setElement(cenEquations.get(k) - 1, r, 0.0);
        
      }
      
    }
    
    for(int k = 0; k < cenDIVEquations.size(); k++){
      
      for(int r = cenEquations.get(1); r < mQidisp.getNumRow() - (2*numberOfElements); r++){
        
        mQidisp.setElement(r, cenDIVEquations.get(k) - 1, 0.0);
        
      }
      
    }
    
    
    
    
//    for (int k = 0; k < cenEquations.size(); k++) {
//
//      for (int r = 0; r < cenDIVEquations.get(2); r++) {
//        mQidisp.setElement(cenEquations.get(k) - 1, r, 0.0);
//      }
//
//    }
    
//    for (int k = 0; k < cenEquations.get(1); k++) {
//
//      for (int r = 0; r < cenDIVEquations.size(); r++) {
//        mQidisp.setElement(k, cenDIVEquations.get(r) - 1, 0.0);
//      }
//
//    }

  }
  
  public void fillmQsMatrix(IMatrix mQs, BemElement element, int numberOfElements) { // inserted by Tiago
    
    ArrayList<Integer> cenDIVEquations = element.getIncidence().get(0).getNode()
        .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
    
    for(int k = 0; k < cenDIVEquations.size(); k++){
      
      for(int r = 0; r < mQs.getNumCol() - (3*numberOfElements); r++){
        
        mQs.setElement(cenDIVEquations.get(k) - 1, r, 0.0);
        
      }
      
    }
    
    for(int k = 0; k < cenDIVEquations.size(); k++){
      
      for(int r = cenDIVEquations.get(2); r < mQs.getNumRow() - (3*numberOfElements); r++){
        
        mQs.setElement(r, cenDIVEquations.get(k) - 1, 0.0);
        
      }
      
    }
    
//    for (int k = 0; k < cenDIVEquations.size(); k++) {
//
//      for (int r = 0; r < cenDIVEquations.get(2); r++) {
//        mQs.setElement(cenDIVEquations.get(k) - 1, r, 0.0);
//      }
//
//    }
//    
//    for (int k = 0; k < cenDIVEquations.get(2); k++) {
//
//      for (int r = 0; r < cenDIVEquations.size(); r++) {
//        mQs.setElement(k, cenDIVEquations.get(r) - 1, 0.0);
//      }
//
//    }
    
  }
  
  /** Initiate and set equations numbers for new nodes.
   * 
   *  @param newbes An ArrayList of BemElements.
   */
  public void numberEquationsForNewIncidenceForConstantCell(ArrayList<BemElement> newbes) {

    setiAddsizeOfS(0);
    setiAddNumOfEqInternalDoF(0);
    setiAddNumExpEqElementNodesDoF(0);
    
    this.setSizeOfS(getSizeOfS()-3);
    this.setiSizeEqInternalDoF(getiSizeEqInternalDoF()-2);

    BemModel model = (BemModel) getModel();

    int nunExpEqElementNodesDoF = getiSizeExpEqElementNodesDoF();
    int nunEqInternalDoF = getiSizeEqInternalDoF();
    int nunBoundaryAndInternalDiv = getSizeOfS();

    for (BemElement be : newbes) {

      for (ElementNode en : be.getIncidence()) {

        if (be.isInternal() && !be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {
          for (int j = 0; j < en.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
            nunExpEqElementNodesDoF++;
            setiAddNumExpEqElementNodesDoF(getiAddNumExpEqElementNodesDoF() + 1);
            en.getElementNodeValues(ElementNode.EQUATIONS)
              .setPointValueAsInt(j, nunExpEqElementNodesDoF);
          }
        }

        BemNode bn = (BemNode) en.getNode();

        if (bn.isInternal() 
            && bn.getNodeValues(Node.EQUATIONS).getIntPointValue(0) == 0 
            && model.nodeActiveInitialField(bn)) {

          //bn.init(model.getGlobalAnalysisModel(), model.getMaterialsList()
          //  .get(0), model.getConstitutiveModelsList().get(0));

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
  
  /** Initiate and set equations numbers for new nodes.
   * 
   *  @param newbes An ArrayList of BemElements.
   */
  public void numberEquationsForNewIncidences(ArrayList<BemElement> newbes) {

    setiAddsizeOfS(0);
    setiAddNumOfEqInternalDoF(0);
    setiAddNumExpEqElementNodesDoF(0);
    
    int nunExpEqElementNodesDoF = 0;
    int nunEqInternalDoF = 0;
    int nunBoundaryAndInternalDiv = 0;

    for(BemElement element : newbes){
      
      this.setSizeOfS(getSizeOfS()-3);
      this.setiSizeEqInternalDoF(getiSizeEqInternalDoF()-2);

      nunExpEqElementNodesDoF = getiSizeExpEqElementNodesDoF();
      nunEqInternalDoF = getiSizeEqInternalDoF();
      nunBoundaryAndInternalDiv = getSizeOfS();

      for (int k=0; k<element.getIncidence().size(); k++) {

        ElementNode en = element.getIncidence().get(k);

        BemNode bn = (BemNode) en.getNode();

        if(k==0){

          ArrayList<Integer> auxDoF = 
              ((BemElementWithEmbeddedDiscontLinearDisplacements) element).getNunEqInternalDoF();

          ArrayList<Integer> auxDiv = 
              ((BemElementWithEmbeddedDiscontLinearDisplacements) element).getNunBoundaryAndInternalDiv();

          int aux;

          for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
            aux = auxDoF.get(i);
            nunEqInternalDoF++;
            setiAddNumOfEqInternalDoF(getiAddNumOfEqInternalDoF() + 1);
            bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, aux);
          }

          for (int j = 0; j < bn.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
            aux = auxDiv.get(j);
            nunBoundaryAndInternalDiv++;
            setiAddsizeOfS(getiAddsizeOfS() + 1);
            bn.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, aux);
          }

        }else{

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
      
      setiSizeEqInternalDoF(nunEqInternalDoF);
      setSizeOfS(nunBoundaryAndInternalDiv);
      setiSizeExpEqElementNodesDoF(nunExpEqElementNodesDoF);

    }

  }
  
  /** Assemble matrices for new nodes.
   * 
   * @param newbes An ArrayList of BemElements.
   */
  public void assembleMatricesForNewIncidenceForConstantCell(ArrayList<BemElement> newbes) {

    final HashMap<String, IMatrix> matrices = expandMatricesSizesForNewIncidenceForConstantCell(newbes);
    
    fillMqMatrices(matrices, newbes);
    
    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      final BemNode ccp = (BemNode) nl.next();
      if (getCollocationPointCondition(ccp)) {

        ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

        if (pd.getSecondBIEFormulationKey(ccp).equals(BemProblemDriver.BOUNDARY_RECOVERY)) {
          assembleSecondBieDomainRecoveryTermsForNewNodes(matrices.get(mBs), 
              matrices.get(mQs), ccp, ccpElements, newbes);
        }

        if (pd.getSecondBIEFormulationKey(ccp).equals(BemProblemDriver.CLASSICAL) 
            || pd.getSecondBIEFormulationKey(ccp).equals(BemProblemDriver.SELFREGULAR)) {
          assembleSecondBieClassicalFreeTermsForNewNodes(matrices.get(mBs), 
              matrices.get(mQs), ccp, newbes);
        }

        assembleNewElementsForGivenOldOrNewNode(matrices, ccp, newbes);
        
        if (isNewNode(newbes, ccp) && ((BemDegenerationForCsda) ccp.getDgn()).getIsNewNode()) { // Inserted - Tiago 16-01-2019
          assembleOldElementsForGivenNewNode(matrices, ccp, newbes); // Inserted - Tiago 16-01-2019
        } // Inserted - Tiago 16-01-2019

/*        if (isNewNode(newbes, ccp)) {
          assembleOldElementsForGivenNewNode(matrices, ccp, newbes);
        }*/

      }
    }
    
    //updateMatricesForNewIncidences(matrices); Oriinal - 2 Points
    
    updateMatricesForNewIncidenceForConstantCell(matrices);

  }
  
  /** Assemble matrices for new nodes.
   * 
   * @param newbes An ArrayList of BemElements.
   */
  public void assembleMatricesForNewIncidences(ArrayList<BemElement> newbes) {

    final HashMap<String, IMatrix> matrices = expandMatricesSizesForNewIncidences(newbes); // Até aqui OK!!!
    
    fillMqMatrices(matrices, newbes);
    
    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      final BemNode ccp = (BemNode) nl.next();
      if (getCollocationPointCondition(ccp)) {

        ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

        if (pd.getSecondBIEFormulationKey(ccp).equals(BemProblemDriver.BOUNDARY_RECOVERY)) {
          assembleSecondBieDomainRecoveryTermsForNewNodes(matrices.get(mBs), 
              matrices.get(mQs), ccp, ccpElements, newbes);
        }

        if (pd.getSecondBIEFormulationKey(ccp).equals(BemProblemDriver.CLASSICAL) 
            || pd.getSecondBIEFormulationKey(ccp).equals(BemProblemDriver.SELFREGULAR)) {
          assembleSecondBieClassicalFreeTermsForNewNodes(matrices.get(mBs), 
              matrices.get(mQs), ccp, newbes);
        }

        assembleNewElementsForGivenOldOrNewNode(matrices, ccp, newbes);
        
        if (isNewNode(newbes, ccp) && ((BemDegenerationForCsda) ccp.getDgn()).getIsNewNode()) { // Inserted - Tiago 16-01-2019
          assembleOldElementsForGivenNewNode(matrices, ccp, newbes); // Inserted - Tiago 16-01-2019
        } // Inserted - Tiago 16-01-2019

/*        if (isNewNode(newbes, ccp)) {
          assembleOldElementsForGivenNewNode(matrices, ccp, newbes);
        }*/

      }
    }
    
    //updateMatrices(matrices);
    updateMatricesForNewIncidences(matrices, newbes);

  }
  
  /**
   * Expand matrices for new nodes.
   * @return matrices A HashMap of IMatrix.
   */
  public HashMap<String, IMatrix> expandMatricesSizesForNewIncidenceForConstantCell(ArrayList<BemElement> newbes) {
    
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
   * Expand matrices for new nodes.
   * @return matrices A HashMap of IMatrix.
   */
  public HashMap<String, IMatrix> expandMatricesSizesForNewIncidences(ArrayList<BemElement> newbes) {
    
    int numberOfElements = newbes.size();
    
    setiAddsizeOfS(3*numberOfElements);
    setiAddNumOfEqInternalDoF(2*numberOfElements);
    setiAddNumExpEqElementNodesDoF(0);
    
    if (getiAddNumExpEqElementNodesDoF() != 0) {

      IMatrix b = new IMatrix(mB.getNumRow(), getiAddNumExpEqElementNodesDoF());
      mB.followedByAtRight(b);

    }

    if (getiAddNumOfEqInternalDoF() != 0) {

      IMatrix au = new IMatrix(getiAddNumOfEqInternalDoF(), mAu.getNumCol());
      mAu.followedByBottom(au);

      IMatrix bu = new IMatrix(getiAddNumOfEqInternalDoF(), mBu.getNumCol());
      mBu.followedByBottom(bu);

      IMatrix quR = new IMatrix(getiAddNumOfEqInternalDoF(), mQu.getNumCol());
      mQu.followedByBottom(quR);

    }

    if (getiAddsizeOfS() != 0) {

      IMatrix quC = new IMatrix(mQu.getNumRow(), getiAddsizeOfS());
      mQu.followedByAtRight(quC);

      IMatrix q = new IMatrix(mQ.getNumRow(), getiAddsizeOfS());
      mQ.followedByAtRight(q);

      IMatrix aif = new IMatrix(getiAddsizeOfS(), mAif.getNumCol());
      mAif.followedByBottom(aif);

      IMatrix bif = new IMatrix(getiAddsizeOfS(), mBif.getNumCol());
      mBif.followedByBottom(bif);

      IMatrix qifR = new IMatrix(getiAddsizeOfS(), mQif.getNumCol());
      mQif.followedByBottom(qifR);
      IMatrix qifC = new IMatrix(mQif.getNumRow(), getiAddsizeOfS());
      mQif.followedByAtRight(qifC);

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
  
  /** Set displacements values on new nodes.
   * 
   * @param factor A double.
   * @param newbes The list of new elements.
   */
  public void setInternalDisplacementSolutionOnNewIncidenceForConstantCell(ArrayList<BemElement> newbes, 
      double factor) {
    
/*    setiAddsizeOfS(+6);
    setiAddNumOfEqInternalDoF(+4);
    setiAddNumExpEqElementNodesDoF(0);*/

    IVector vectorDisp = getInternalDisplacementSolutionVector();

    IMatrix matNu = getmNui();
    IMatrix matMu = getmMui();

    IVector vectorY = getXp();
    IVector vectorSo = getvInitialStress();
    
    vectorSo = vectorSo.getVector(0, vectorSo.getSize()-3);
    this.setvInitialstress(vectorSo);

    IMatrix nu = matNu.getMatrix(matNu.getNumRow() - getiAddNumOfEqInternalDoF(), 
        0, matNu.getNumRow(), matNu.getNumCol());
    IMatrix muR = matMu.getMatrix(matMu.getNumRow() - getiAddNumOfEqInternalDoF(), 
        0, matMu.getNumRow(), matMu.getNumCol() - getiAddsizeOfS());

    nu.scale(factor);

    IVector vectorNewDisp = evaluateSolutionVector(nu, vectorY, muR, vectorSo);

    int difSize = vectorDisp.getSize() - vectorNewDisp.getSize(); 

    for (int i = difSize; i < vectorDisp.getSize(); i++) { 
      vectorDisp.setElement(i, vectorNewDisp.getElement(i - difSize));
    }

    ArrayList<BemNode> newNodes = getNewNodesList(newbes);

    ((BemModel) getModel()).setInternalDisplacementSolutionOnNewNodes(vectorDisp, newNodes);

  }
  
  /** Set displacements values on new nodes.
   * 
   * @param factor A double.
   * @param newbes The list of new elements.
   */
  public void setInternalDisplacementSolutionOnNewIncidences(ArrayList<BemElement> newbes, 
      double factor) {
    
    ArrayList<Integer> nunEqInternalDoFElement1Node1, nunEqInternalDoFElement2Node1 = null;
    
    ArrayList<Integer> nunEqInternalDoFElement1Node2, nunEqInternalDoFElement2Node2 = null;

    ArrayList<Integer> nunBoundaryAndInternalDivElement1Node1, nunBoundaryAndInternalDivElement2Node1 = null;

    nunEqInternalDoFElement1Node1 = newbes.get(0).getIncidence().get(0).getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
    
    nunEqInternalDoFElement1Node2 = newbes.get(0).getIncidence().get(1).getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();

    nunBoundaryAndInternalDivElement1Node1 = newbes.get(0).getIncidence().get(0).getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    if(newbes.size() == 2){

      nunEqInternalDoFElement2Node1 = newbes.get(1).getIncidence().get(0).getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
      
      nunEqInternalDoFElement2Node2 = newbes.get(1).getIncidence().get(1).getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();

      nunBoundaryAndInternalDivElement2Node1 = newbes.get(1).getIncidence().get(0).getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    }

    IVector vectorDisp = getInternalDisplacementSolutionVector();

    IMatrix matNu = getmNui();
    IMatrix matMu = getmMui();

    IVector vectorY = getXp();
    IVector vectorSo = getvInitialStress();
    
    vectorSo.setElement(nunBoundaryAndInternalDivElement1Node1.get(0)-1, 0.0);
    vectorSo.setElement(nunBoundaryAndInternalDivElement1Node1.get(1)-1, 0.0);
    vectorSo.setElement(nunBoundaryAndInternalDivElement1Node1.get(2)-1, 0.0);
    vectorSo.followedByBottom(new IVector(3));
    
    if(newbes.size() == 2){
      
      vectorSo.setElement(nunBoundaryAndInternalDivElement2Node1.get(0)-1, 0.0);
      vectorSo.setElement(nunBoundaryAndInternalDivElement2Node1.get(1)-1, 0.0);
      vectorSo.setElement(nunBoundaryAndInternalDivElement2Node1.get(2)-1, 0.0);
      vectorSo.followedByBottom(new IVector(3));
      
    }
    
    this.setvInitialstress(vectorSo);

    IMatrix nu = matNu.getMatrix(nunEqInternalDoFElement1Node1.get(0) - 1, 
        0, matNu.getNumRow(), matNu.getNumCol());
    IMatrix muR = matMu.getMatrix(nunEqInternalDoFElement1Node1.get(0) - 1, 
        0, matMu.getNumRow(), matMu.getNumCol());

    nu.scale(factor);

    IVector vectorNewDisp = evaluateSolutionVector(nu, vectorY, muR, vectorSo);
     
    vectorDisp.setElement(nunEqInternalDoFElement1Node1.get(0)-1, vectorNewDisp.getElement(nunEqInternalDoFElement1Node1.get(0)-1));
    vectorDisp.setElement(nunEqInternalDoFElement1Node1.get(1)-1, vectorNewDisp.getElement(nunEqInternalDoFElement1Node1.get(1)-1));
    
    vectorDisp.setElement(nunEqInternalDoFElement1Node2.get(0)-1, vectorNewDisp.getElement(nunEqInternalDoFElement1Node2.get(0)-1));
    vectorDisp.setElement(nunEqInternalDoFElement1Node2.get(1)-1, vectorNewDisp.getElement(nunEqInternalDoFElement1Node2.get(1)-1));

    if(newbes.size() == 2){
      
      vectorDisp.setElement(nunEqInternalDoFElement2Node1.get(0)-1, vectorNewDisp.getElement(nunEqInternalDoFElement2Node1.get(0)-1));
      vectorDisp.setElement(nunEqInternalDoFElement2Node1.get(1)-1, vectorNewDisp.getElement(nunEqInternalDoFElement2Node1.get(1)-1));
      
      vectorDisp.setElement(nunEqInternalDoFElement2Node2.get(0)-1, vectorNewDisp.getElement(nunEqInternalDoFElement2Node2.get(0)-1));
      vectorDisp.setElement(nunEqInternalDoFElement2Node2.get(1)-1, vectorNewDisp.getElement(nunEqInternalDoFElement2Node2.get(1)-1));
      
    }

    ArrayList<BemNode> newNodes = getNewNodesList(newbes);

    ((BemModel) getModel()).setInternalDisplacementSolutionOnNewNodes(vectorDisp, newNodes);

  }
  
  /** Set strain values on new nodes.
   * 
   * @param factor A double.
   * @param newbes The list of new elements.
   */
  public void setStrainSolutionOnNewIncidenceForConstantCell(ArrayList<BemElement> newbes, double factor) {
    
    IVector vectorEnn = getStrainSolutionVector();
    
    IMatrix matNs = getmNs();
    IMatrix matMs = getmMs();

    IVector vectorY = getXp();
    IVector vectorSo = getvInitialStress();
    
    //this.setvInitialstress(vectorSo);

    IMatrix ns = matNs.getMatrix(matNs.getNumRow() - getiAddsizeOfS(), 
        0, matNs.getNumRow(), matNs.getNumCol());
    IMatrix msR = matMs.getMatrix(matMs.getNumRow() - getiAddsizeOfS(), 
        0, matMs.getNumRow(), matMs.getNumCol() - getiAddsizeOfS());

    ns.scale(factor);

    IVector vectorNewEnn = evaluateSolutionVector(ns, vectorY, msR, vectorSo);

    int difSize = vectorEnn.getSize() - vectorNewEnn.getSize();

    for (int i = difSize; i < vectorEnn.getSize(); i++) {
      vectorEnn.setElement(i, vectorNewEnn.getElement(i - difSize));
    }

    ArrayList<BemNode> newNodes = getNewNodesList(newbes);

    ((BemModel) getModel()).setSecondVariableSolutionOnNewNodes(vectorEnn, 
        Degeneration.IVAR, newNodes);

  }
  
  /** Set strain values on new nodes.
   * 
   * @param factor A double.
   * @param newbes The list of new elements.
   */
  public void setStrainSolutionOnNewIncidences(ArrayList<BemElement> newbes, double factor) {
    
    ArrayList<Integer> nunEqInternalDoFElement1Node1, nunEqInternalDoFElement2Node1 = null;
    
    ArrayList<Integer> nunEqInternalDoFElement1Node2, nunEqInternalDoFElement2Node2 = null;

    ArrayList<Integer> nunBoundaryAndInternalDivElement1Node1, nunBoundaryAndInternalDivElement2Node1 = null;
    
    ArrayList<Integer> nunBoundaryAndInternalDivElement1Node2, nunBoundaryAndInternalDivElement2Node2 = null;

    nunEqInternalDoFElement1Node1 = newbes.get(0).getIncidence().get(0).getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
    
    nunEqInternalDoFElement1Node2 = newbes.get(0).getIncidence().get(1).getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();

    nunBoundaryAndInternalDivElement1Node1 = newbes.get(0).getIncidence().get(0).getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
    
    nunBoundaryAndInternalDivElement1Node2 = newbes.get(0).getIncidence().get(1).getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    if(newbes.size() == 2){

      nunEqInternalDoFElement2Node1 = newbes.get(1).getIncidence().get(0).getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
      
      nunEqInternalDoFElement2Node2 = newbes.get(1).getIncidence().get(1).getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();

      nunBoundaryAndInternalDivElement2Node1 = newbes.get(1).getIncidence().get(0).getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
      
      nunBoundaryAndInternalDivElement2Node2 = newbes.get(1).getIncidence().get(1).getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    }
    
    IVector vectorEnn = getStrainSolutionVector();
    
    IMatrix matNs = getmNs();
    IMatrix matMs = getmMs();

    IVector vectorY = getXp();
    IVector vectorSo = getvInitialStress();
    
    IMatrix ns = matNs.getMatrix(nunBoundaryAndInternalDivElement1Node1.get(0) - 1, 
        0, matNs.getNumRow(), matNs.getNumCol());
    IMatrix msR = matMs.getMatrix(nunBoundaryAndInternalDivElement1Node1.get(0) - 1, 
        0, matMs.getNumRow(), matMs.getNumCol());

    ns.scale(factor);

    IVector vectorNewEnn = evaluateSolutionVector(ns, vectorY, msR, vectorSo);
    
    vectorEnn.setElement(nunBoundaryAndInternalDivElement1Node1.get(0)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement1Node1.get(0)-1));
    vectorEnn.setElement(nunBoundaryAndInternalDivElement1Node1.get(1)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement1Node1.get(1)-1));
    vectorEnn.setElement(nunBoundaryAndInternalDivElement1Node1.get(2)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement1Node1.get(2)-1));
    
    vectorEnn.setElement(nunBoundaryAndInternalDivElement1Node2.get(0)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement1Node2.get(0)-1));
    vectorEnn.setElement(nunBoundaryAndInternalDivElement1Node2.get(1)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement1Node2.get(1)-1));
    vectorEnn.setElement(nunBoundaryAndInternalDivElement1Node2.get(2)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement1Node2.get(2)-1));

    if(newbes.size() == 2){
      
      vectorEnn.setElement(nunBoundaryAndInternalDivElement2Node1.get(0)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement2Node1.get(0)-1));
      vectorEnn.setElement(nunBoundaryAndInternalDivElement2Node1.get(1)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement2Node1.get(1)-1));
      vectorEnn.setElement(nunBoundaryAndInternalDivElement2Node1.get(2)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement2Node1.get(2)-1));
      
      vectorEnn.setElement(nunBoundaryAndInternalDivElement2Node2.get(0)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement2Node2.get(0)-1));
      vectorEnn.setElement(nunBoundaryAndInternalDivElement2Node2.get(1)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement2Node2.get(1)-1));
      vectorEnn.setElement(nunBoundaryAndInternalDivElement2Node2.get(2)-1, vectorNewEnn.getElement(nunBoundaryAndInternalDivElement2Node2.get(2)-1));
      
    }

    ArrayList<BemNode> newNodes = getNewNodesList(newbes);

    ((BemModel) getModel()).setSecondVariableSolutionOnNewNodes(vectorEnn, 
        Degeneration.IVAR, newNodes);

  }
  

  public void prepareMatricesForNewIncidences(HashMap<String, IMatrix> matrices) {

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

    startSecondTimer("Inverting matrix Adisp...");
    
    //--------------------------------------------------------------------
    final IMatrix ai = this.getmAinv();
    //--------------------------------------------------------------------
    
    //final IMatrix ai = mAdisp.inverse();
    endSecondTimer();

    //setmAinv(ai);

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

    startSecondTimer("Evaluating [mEeoinv] matrix... ");
    IMatrix mMsinv = mMs.inverse();
    endSecondTimer();

    mMxmMsinv = new IMatrix(mMx);
    mMxmMsinv.mulInMultipleThreads(mMsinv);

    mMuimMsinv = new IMatrix(mMui);
    mMuimMsinv.mulInMultipleThreads(mMsinv);

    if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null 
        && ((BemProblemDriver) getModel().getProblemDriver())
          .getInitialFieldLabel().equals(Degeneration.IVAR)) {

      print("\n");

      startSecondTimer("Evaluating [C-1] matrix... (IVAR as initial field)");
      IMatrix ic = getmC().inverse();
      endSecondTimer();

      setmCinv(ic);

      startSecondTimer("Evaluating [Mx.C-1] matrix... (IVAR as initial field)");
      mMx.mulInMultipleThreads(ic);
      endSecondTimer();

      startSecondTimer("Evaluating [Mui.C-1] matrix... (IVAR as initial field)");
      mMui.mulInMultipleThreads(ic);
      endSecondTimer();

      startSecondTimer("Evaluating [Ms.C-1] matrix... (IVAR as initial field)");
      mMs.mulInMultipleThreads(ic);
      endSecondTimer();

      startSecondTimer("Evaluating [mMx.mMs-1.C-1] matrix... (IVAR as initial field)");
      mMxmMsinv.mulInMultipleThreads(ic);
      endSecondTimer();

      startSecondTimer("Evaluating [mMui.mMs-1.C-1] matrix... (IVAR as initial field)");
      mMuimMsinv.mulInMultipleThreads(ic);
      endSecondTimer();

    }

    print("\n");

  }
  
  /**
   * A method to update matrices for new cells.
   * @param matrices The HashMap of IMatrix.
   */
  public void updateMatricesForNewIncidenceForConstantCell(HashMap<String, IMatrix> matrices) {
    
    int aux = 0;
    
    for(Node node : ((BemModel) this.getModel()).getNodesList()) {
      
      if(((BemNode) node).isInternal()) {
        
        aux+=1;
        
      }
      
    }
    
    if(aux == 1){
      
      boolean isStrainInitialField = false;

      if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null
          && ((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel()
          .equals(Degeneration.IVAR)) {

        isStrainInitialField = true;

        IMatrix c = getmC();

        startSecondTimer("\n\nEvaluating [C-1] submatrix for new nodes... (IVAR as initial field)");
        IMatrix cInv = c.inverse();
        endSecondTimer();

        setmCinv(cInv);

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

        int bInitCol = mBdisp.getNumCol() - getiAddNumExpEqElementNodesDoF();

        IMatrix b = mBdisp.getMatrix(0, bInitCol, mBdisp.getNumRow(), mBdisp.getNumCol());

        startSecondTimer("\nUpdating boundary values' Nx matrix...");
        IMatrix nx = new IMatrix(ai.getNumRow(), ai.getNumCol());
        nx.set(ai);
        nx.mulInMultipleThreads(b);
        IMatrix mNx = getmNx();
        mNx.followedByAtRight(nx);
        setmNx(mNx);
        endSecondTimer();

      }

      startSecondTimer("Updating second BIE variables' Ns matrix...");
      IMatrix mNs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
      mNs.set(mAs);
      mNs.mulInMultipleThreads(ai);
      mNs.mulInMultipleThreads(mBdisp);
      mNs.add(mBs);
      setmNs(mNs);
      endSecondTimer();
      
      startSecondTimer("Updating second BIE variables' Ms matrix...");
      IMatrix mMs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
      mMs.set(mAs);
      mMs.mulInMultipleThreads(ai);
      mMs.mulInMultipleThreads(mQdisp);
      mMs.add(mQs);
      IMatrix mMsinv = mMs.inverse();
      // --------------
      if (isStrainInitialField) {
        mMs.mulInMultipleThreads(getmCinv());
      }
      setmMs(mMs);
      endSecondTimer();

      startSecondTimer("\nUpdating boundary values' Mx matrix...");
      
      IMatrix mMx = new IMatrix(ai.getNumRow(), ai.getNumCol());
      mMx.set(ai);
      mMx.mulInMultipleThreads(mQdisp);
      
      // --------------
      mMxmMsinv = new IMatrix(mMx);
      mMxmMsinv.mulInMultipleThreads(mMsinv);
      // --------------
      if (isStrainInitialField) {
        mMx.mulInMultipleThreads(getmCinv());
        mMxmMsinv.mulInMultipleThreads(getmCinv());
      }
      setmMx(mMx);
      endSecondTimer();

      startSecondTimer("Updating internal displacements' Nui matrix...");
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

      // --------------
      mMuimMsinv = new IMatrix(mMui);
      mMuimMsinv.mulInMultipleThreads(mMsinv);
      // --------------
      if (isStrainInitialField) {
        mMui.mulInMultipleThreads(this.getmCinv());
        mMuimMsinv.mulInMultipleThreads(getmCinv());
      }
      setmMui(mMui);
      endSecondTimer();

      print("\n");

    } else {
      
      //-----------------------------------------------------------------------------------------
      //setiAddsizeOfS(+6);
      //setiAddNumOfEqInternalDoF(+4);
      ///setiAddNumExpEqElementNodesDoF(0);
      //-----------------------------------------------------------------------------------------

      boolean isStrainInitialField = false;

      IMatrix iSubCnodesNew = null;
      IMatrix iSubCnodesOld = null;

      if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null
          && ((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel()
          .equals(Degeneration.IVAR)) {

        isStrainInitialField = true;

        IMatrix c = getmC();

        iSubCnodesOld = getmCinv().getMatrix(0, 0, getmCinv().getNumRow() - 3, getmCinv().getNumCol() - 3);
        IMatrix subCnodesNew = c.getMatrix(getSizeOfS() - getiAddsizeOfS(), 
            getSizeOfS() - getiAddsizeOfS(), getSizeOfS(), getSizeOfS());
        startSecondTimer("\n\nEvaluating [C-1] submatrix for new nodes... (IVAR as initial field)");
        iSubCnodesNew = subCnodesNew.inverse();
        endSecondTimer();

        IMatrix ic = new IMatrix(iSubCnodesOld.getNumRow(), iSubCnodesOld.getNumRow());
        ic.set(iSubCnodesOld);
        IMatrix zeroRows = new IMatrix(getiAddsizeOfS(), iSubCnodesOld.getNumCol());
        IMatrix zeroCols = new IMatrix(iSubCnodesOld.getNumRow(), getiAddsizeOfS());
        zeroCols.followedByBottom(iSubCnodesNew);
        ic.followedByBottom(zeroRows);
        ic.followedByAtRight(zeroCols);
        //-------------------------------------------------------------------------------------------------------
        //setmCinv(c);
        //-------------------------------------------------------------------------------------------------------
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

        int bInitCol = mBdisp.getNumCol() - getiAddNumExpEqElementNodesDoF();

        IMatrix b = mBdisp.getMatrix(0, bInitCol, mBdisp.getNumRow(), mBdisp.getNumCol());

        startSecondTimer("\nUpdating boundary values' Nx matrix...");
        IMatrix nx = new IMatrix(ai.getNumRow(), ai.getNumCol());
        nx.set(ai);
        nx.mulInMultipleThreads(b);
        IMatrix mNx = getmNx();
        mNx.followedByAtRight(nx);
        setmNx(mNx);
        endSecondTimer();

      }

      int qInitCol = mQdisp.getNumCol() - getiAddsizeOfS();

      int auInitRow = mAidisp.getNumRow() - getiAddNumOfEqInternalDoF();
      int buInitRow = mBidisp.getNumRow() - getiAddNumOfEqInternalDoF();
      int quRInitRow = mQidisp.getNumRow() - getiAddNumOfEqInternalDoF();
      int quCInitCol = mQidisp.getNumCol() - getiAddsizeOfS();

      int asInitRow = mAs.getNumRow() - getiAddsizeOfS();
      int bsInitRow = mBs.getNumRow() - getiAddsizeOfS();
      int qsRInitRow = mQs.getNumRow() - getiAddsizeOfS();
      int qsCInitCol = mQs.getNumCol() - getiAddsizeOfS();

      IMatrix mQdispOld = mQdisp.getMatrix(0, 0, mQdisp.getNumRow(), qInitCol);
      IMatrix q = mQdisp.getMatrix(0, qInitCol, mQdisp.getNumRow(), mQdisp.getNumCol());

      IMatrix mAidispOld = mAidisp.getMatrix(0, 0, auInitRow, mAidisp.getNumCol());
      IMatrix au = mAidisp.getMatrix(auInitRow, 0, mAidisp.getNumRow(), mAidisp.getNumCol());
      IMatrix bu = mBidisp.getMatrix(buInitRow, 0, mBidisp.getNumRow(), mBidisp.getNumCol());

      IMatrix mQuOld = mQidisp.getMatrix(0, 0, quRInitRow, quCInitCol);
      IMatrix quR = mQidisp.getMatrix(quRInitRow, 0, mQidisp.getNumRow(), quCInitCol);
      IMatrix quC = mQidisp.getMatrix(0, quCInitCol, quRInitRow, mQidisp.getNumCol());
      IMatrix quRC = mQidisp.getMatrix(quRInitRow, quCInitCol, mQidisp.getNumRow(), mQidisp.getNumCol());

      IMatrix mAsOld = mAs.getMatrix(0, 0, asInitRow, mAs.getNumCol());
      IMatrix as = mAs.getMatrix(asInitRow, 0, mAs.getNumRow(), mAs.getNumCol());
      IMatrix bs = mBs.getMatrix(bsInitRow, 0, mBs.getNumRow(), mBs.getNumCol());

      IMatrix mQsOld = mQs.getMatrix(0, 0, qsRInitRow, qsCInitCol);
      IMatrix qsR = mQs.getMatrix(qsRInitRow, 0, mQs.getNumRow(), qsCInitCol);
      IMatrix qsC = mQs.getMatrix(0, qsCInitCol, qsRInitRow, mQs.getNumCol());
      IMatrix qsRC = mQs.getMatrix(qsRInitRow, qsCInitCol, mQs.getNumRow(), mQs.getNumCol());

      startSecondTimer("Updating second BIE variables' Ns matrix...");
      IMatrix ns = new IMatrix(as.getNumRow(), as.getNumCol());
      ns.set(as);
      ns.mulInMultipleThreads(ai);
      ns.mulInMultipleThreads(mBdisp);
      ns.add(bs);
      IMatrix mNs = getmNs().getMatrix(0, 0, getmNs().getNumRow() - 3, getmNs().getNumCol());

      mNs.followedByBottom(ns);
      setmNs(mNs);
      endSecondTimer();

      startSecondTimer("Updating second BIE variables' Ms matrix...");
      IMatrix msR = new IMatrix(as.getNumRow(), as.getNumCol());
      msR.set(as);
      msR.mulInMultipleThreads(ai);
      msR.mulInMultipleThreads(mQdispOld);
      msR.add(qsR);
      IMatrix msC = new IMatrix(mAsOld.getNumRow(), mAsOld.getNumCol());
      msC.set(mAsOld);
      msC.mulInMultipleThreads(ai);
      msC.mulInMultipleThreads(q);
      msC.add(qsC);
      IMatrix msRC = new IMatrix(as.getNumRow(), as.getNumCol());
      msRC.set(as);
      msRC.mulInMultipleThreads(ai);
      msRC.mulInMultipleThreads(q);
      msRC.add(qsRC);
      IMatrix mMs = new IMatrix(mAsOld.getNumRow(), mAsOld.getNumCol());
      mMs.set(mAsOld);
      mMs.mulInMultipleThreads(ai);
      mMs.mulInMultipleThreads(mQdispOld);
      mMs.add(mQsOld);
      // --------------
      IMatrix mMsLocal = new IMatrix(mMs);
      IMatrix msCLocal = new IMatrix(msC);
      mMsLocal.followedByBottom(msR);
      msCLocal.followedByBottom(msRC);
      mMsLocal.followedByAtRight(msCLocal);
      IMatrix mMsinv = mMsLocal.inverse();
      // --------------
      if (isStrainInitialField) {
        msR.mulInMultipleThreads(iSubCnodesOld);
        msC.mulInMultipleThreads(iSubCnodesNew);
        msRC.mulInMultipleThreads(iSubCnodesNew);
        mMs.mulInMultipleThreads(iSubCnodesOld);
      }
      mMs.followedByBottom(msR);
      msC.followedByBottom(msRC);
      mMs.followedByAtRight(msC);
      setmMs(mMs);
      endSecondTimer();

      startSecondTimer("\nUpdating boundary values' Mx matrix...");
      IMatrix mx = new IMatrix(ai.getNumRow(), ai.getNumCol());
      mx.set(ai);
      mx.mulInMultipleThreads(q);
      IMatrix mMx = new IMatrix(ai.getNumRow(), ai.getNumCol());
      mMx.set(ai);
      mMx.mulInMultipleThreads(mQdispOld);
      // --------------
      mMxmMsinv = new IMatrix(mMx);
      mMxmMsinv.followedByAtRight(mx);
      mMxmMsinv.mulInMultipleThreads(mMsinv);
      // --------------
      if (isStrainInitialField) {
        mx.mulInMultipleThreads(iSubCnodesNew);
        mMx.mulInMultipleThreads(iSubCnodesOld);
        mMxmMsinv.mulInMultipleThreads(getmCinv());
      }
      mMx.followedByAtRight(mx);
      setmMx(mMx);
      endSecondTimer();

      startSecondTimer("Updating internal displacements' Nui matrix...");
      IMatrix nui = new IMatrix(au.getNumRow(), au.getNumCol());
      nui.set(au);
      nui.mulInMultipleThreads(ai);
      nui.mulInMultipleThreads(mBdisp);
      nui.add(bu);
      IMatrix mNui = getmNui().getMatrix(0, 0, getmNui().getNumRow() - 2, getmNui().getNumCol());
      mNui.followedByBottom(nui);
      setmNui(mNui);
      endSecondTimer();

      startSecondTimer("Updating internal displacements' Mui matrix...");
      IMatrix muiR = new IMatrix(au.getNumRow(), au.getNumCol());
      muiR.set(au);
      muiR.mulInMultipleThreads(ai);
      muiR.mulInMultipleThreads(mQdispOld);
      muiR.add(quR);
      IMatrix muiC = new IMatrix(mAidispOld.getNumRow(), mAidispOld.getNumCol());
      muiC.set(mAidispOld);
      muiC.mulInMultipleThreads(ai);
      muiC.mulInMultipleThreads(q);
      muiC.add(quC);
      IMatrix muiRC = new IMatrix(au.getNumRow(), au.getNumCol());
      muiRC.set(au);
      muiRC.mulInMultipleThreads(ai);
      muiRC.mulInMultipleThreads(q);
      muiRC.add(quRC);
      IMatrix mMui = new IMatrix(mAidispOld.getNumRow(), mAidispOld.getNumCol());
      mMui.set(mAidispOld);
      mMui.mulInMultipleThreads(ai);
      mMui.mulInMultipleThreads(mQdispOld);
      mMui.add(mQuOld);
      // --------------
      mMuimMsinv = new IMatrix(mMui);
      mMuimMsinv.followedByBottom(muiR);
      IMatrix muiCLocal = new IMatrix(muiC);
      muiCLocal.followedByBottom(muiRC);
      mMuimMsinv.followedByAtRight(muiCLocal);
      mMuimMsinv.mulInMultipleThreads(mMsinv);
      // --------------
      if (isStrainInitialField) {
        muiR.mulInMultipleThreads(iSubCnodesOld);
        muiC.mulInMultipleThreads(iSubCnodesNew);
        muiRC.mulInMultipleThreads(iSubCnodesNew);
        mMui.mulInMultipleThreads(iSubCnodesOld);
        mMuimMsinv.mulInMultipleThreads(getmCinv());
      }
      mMui.followedByBottom(muiR);
      muiC.followedByBottom(muiRC);
      mMui.followedByAtRight(muiC);
      setmMui(mMui);
      endSecondTimer();

      print("\n");
    
    }

  }
  
  /**
   * A method to update matrices for new cells.
   * @param matrices The HashMap of IMatrix.
   */
  public void updateMatricesForNewIncidences(HashMap<String, IMatrix> matrices, ArrayList<BemElement> newbes) {
    
    ArrayList<Integer> nunEqInternalDoF = null;

    ArrayList<Integer> nunBoundaryAndInternalDiv = null;
    
    if(newbes.size() == 1){
      
      nunEqInternalDoF = newbes.get(0).getIncidence().get(0).
          getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();

      nunBoundaryAndInternalDiv = 
          newbes.get(0).getIncidence().get(0).
          getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
      
    }else{
      
      ArrayList<Integer> nunEqInternalDoF1 = newbes.get(0).getIncidence().get(0).
          getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
      
      ArrayList<Integer> nunEqInternalDoF2 = newbes.get(1).getIncidence().get(0).
          getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();

      
      if(nunEqInternalDoF1.get(0) < nunEqInternalDoF2.get(0)){
        
        nunEqInternalDoF = newbes.get(0).getIncidence().get(0).
            getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();

        nunBoundaryAndInternalDiv = 
            newbes.get(0).getIncidence().get(0).
            getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
        
      }else{
        
        nunEqInternalDoF = newbes.get(1).getIncidence().get(0).
            getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();

        nunBoundaryAndInternalDiv = 
            newbes.get(1).getIncidence().get(0).
            getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
        
      }
      
    }


    //-----------------------------------------------------------------------------------------
    setiAddsizeOfS(+6);
    setiAddNumOfEqInternalDoF(+4);
    setiAddNumExpEqElementNodesDoF(0);
    //-----------------------------------------------------------------------------------------

    boolean isStrainInitialField = false;

    IMatrix iSubCnodesNew = null;
    IMatrix iSubCnodesOld = null;

    if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null
        && ((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel()
        .equals(Degeneration.IVAR)) {

      isStrainInitialField = true;

      IMatrix c = getmC();

      iSubCnodesOld = getmCinv().getMatrix(0, 0, nunBoundaryAndInternalDiv.get(0) - 1, nunBoundaryAndInternalDiv.get(0) - 1);
      IMatrix subCnodesNew = c.getMatrix(nunBoundaryAndInternalDiv.get(0) - 1, 
          nunBoundaryAndInternalDiv.get(0) - 1, getSizeOfS(), getSizeOfS());
      startSecondTimer("\n\nEvaluating [C-1] submatrix for new nodes... (IVAR as initial field)");
      iSubCnodesNew = subCnodesNew.inverse();
      endSecondTimer();

      IMatrix ic = new IMatrix(iSubCnodesOld.getNumRow(), iSubCnodesOld.getNumRow());
      ic.set(iSubCnodesOld);
      IMatrix zeroRows = new IMatrix(iSubCnodesNew.getNumRow(), iSubCnodesOld.getNumCol());
      IMatrix zeroCols = new IMatrix(iSubCnodesOld.getNumRow(), iSubCnodesNew.getNumCol());
      zeroCols.followedByBottom(iSubCnodesNew);
      ic.followedByBottom(zeroRows);
      ic.followedByAtRight(zeroCols);
      //-------------------------------------------------------------------------------------------------------
      //setmCinv(c);
      //-------------------------------------------------------------------------------------------------------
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

      int bInitCol = mBdisp.getNumCol() - getiAddNumExpEqElementNodesDoF();

      IMatrix b = mBdisp.getMatrix(0, bInitCol, mBdisp.getNumRow(), mBdisp.getNumCol());

      startSecondTimer("\nUpdating boundary values' Nx matrix...");
      IMatrix nx = new IMatrix(ai.getNumRow(), ai.getNumCol());
      nx.set(ai);
      nx.mulInMultipleThreads(b);
      IMatrix mNx = getmNx();
      mNx.followedByAtRight(nx);
      setmNx(mNx);
      endSecondTimer();

    }

    int qInitCol = nunBoundaryAndInternalDiv.get(0) - 1;

    int auInitRow = nunEqInternalDoF.get(0) - 1;
    int buInitRow = nunEqInternalDoF.get(0) - 1;
    int quRInitRow = nunEqInternalDoF.get(0) - 1;
    int quCInitCol = nunBoundaryAndInternalDiv.get(0) - 1;

    int asInitRow = nunBoundaryAndInternalDiv.get(0) - 1;
    int bsInitRow = nunBoundaryAndInternalDiv.get(0) - 1;
    int qsRInitRow = nunBoundaryAndInternalDiv.get(0) - 1;
    int qsCInitCol = nunBoundaryAndInternalDiv.get(0) - 1;

    IMatrix mQdispOld = mQdisp.getMatrix(0, 0, mQdisp.getNumRow(), qInitCol);
    IMatrix q = mQdisp.getMatrix(0, qInitCol, mQdisp.getNumRow(), mQdisp.getNumCol());

    IMatrix mAidispOld = mAidisp.getMatrix(0, 0, auInitRow, mAidisp.getNumCol());
    IMatrix au = mAidisp.getMatrix(auInitRow, 0, mAidisp.getNumRow(), mAidisp.getNumCol());
    IMatrix bu = mBidisp.getMatrix(buInitRow, 0, mBidisp.getNumRow(), mBidisp.getNumCol());

    IMatrix mQuOld = mQidisp.getMatrix(0, 0, quRInitRow, quCInitCol);
    IMatrix quR = mQidisp.getMatrix(quRInitRow, 0, mQidisp.getNumRow(), quCInitCol);
    IMatrix quC = mQidisp.getMatrix(0, quCInitCol, quRInitRow, mQidisp.getNumCol());
    IMatrix quRC = mQidisp.getMatrix(quRInitRow, quCInitCol, mQidisp.getNumRow(), mQidisp.getNumCol());

    IMatrix mAsOld = mAs.getMatrix(0, 0, asInitRow, mAs.getNumCol());
    IMatrix as = mAs.getMatrix(asInitRow, 0, mAs.getNumRow(), mAs.getNumCol());
    IMatrix bs = mBs.getMatrix(bsInitRow, 0, mBs.getNumRow(), mBs.getNumCol());

    IMatrix mQsOld = mQs.getMatrix(0, 0, qsRInitRow, qsCInitCol);
    IMatrix qsR = mQs.getMatrix(qsRInitRow, 0, mQs.getNumRow(), qsCInitCol);
    IMatrix qsC = mQs.getMatrix(0, qsCInitCol, qsRInitRow, mQs.getNumCol());
    IMatrix qsRC = mQs.getMatrix(qsRInitRow, qsCInitCol, mQs.getNumRow(), mQs.getNumCol());

    startSecondTimer("Updating second BIE variables' Ns matrix...");
    IMatrix ns = new IMatrix(as.getNumRow(), as.getNumCol());
    ns.set(as);
    ns.mulInMultipleThreads(ai);
    ns.mulInMultipleThreads(mBdisp);
    ns.add(bs);
    IMatrix mNs = getmNs().getMatrix(0, 0, nunBoundaryAndInternalDiv.get(0) - 1, getmNs().getNumCol());

    mNs.followedByBottom(ns);
    setmNs(mNs);
    endSecondTimer();

    startSecondTimer("Updating second BIE variables' Ms matrix...");
    IMatrix msR = new IMatrix(as.getNumRow(), as.getNumCol());
    msR.set(as);
    msR.mulInMultipleThreads(ai);
    msR.mulInMultipleThreads(mQdispOld);
    msR.add(qsR);
    IMatrix msC = new IMatrix(mAsOld.getNumRow(), mAsOld.getNumCol());
    msC.set(mAsOld);
    msC.mulInMultipleThreads(ai);
    msC.mulInMultipleThreads(q);
    msC.add(qsC);
    IMatrix msRC = new IMatrix(as.getNumRow(), as.getNumCol());
    msRC.set(as);
    msRC.mulInMultipleThreads(ai);
    msRC.mulInMultipleThreads(q);
    msRC.add(qsRC);
    IMatrix mMs = new IMatrix(mAsOld.getNumRow(), mAsOld.getNumCol());
    mMs.set(mAsOld);
    mMs.mulInMultipleThreads(ai);
    mMs.mulInMultipleThreads(mQdispOld);
    mMs.add(mQsOld);
    // --------------
    IMatrix mMsLocal = new IMatrix(mMs);
    IMatrix msCLocal = new IMatrix(msC);
    mMsLocal.followedByBottom(msR);
    msCLocal.followedByBottom(msRC);
    mMsLocal.followedByAtRight(msCLocal);
    IMatrix mMsinv = mMsLocal.inverse();
    // --------------
    if (isStrainInitialField) {
      msR.mulInMultipleThreads(iSubCnodesOld);
      msC.mulInMultipleThreads(iSubCnodesNew);
      msRC.mulInMultipleThreads(iSubCnodesNew);
      mMs.mulInMultipleThreads(iSubCnodesOld);
    }
    mMs.followedByBottom(msR);
    msC.followedByBottom(msRC);
    mMs.followedByAtRight(msC);
    setmMs(mMs);
    endSecondTimer();

    startSecondTimer("\nUpdating boundary values' Mx matrix...");
    IMatrix mx = new IMatrix(ai.getNumRow(), ai.getNumCol());
    mx.set(ai);
    mx.mulInMultipleThreads(q);
    IMatrix mMx = new IMatrix(ai.getNumRow(), ai.getNumCol());
    mMx.set(ai);
    mMx.mulInMultipleThreads(mQdispOld);
    // --------------
    mMxmMsinv = new IMatrix(mMx);
    mMxmMsinv.followedByAtRight(mx);
    mMxmMsinv.mulInMultipleThreads(mMsinv);
    // --------------
    if (isStrainInitialField) {
      mx.mulInMultipleThreads(iSubCnodesNew);
      mMx.mulInMultipleThreads(iSubCnodesOld);
      mMxmMsinv.mulInMultipleThreads(getmCinv());
    }
    mMx.followedByAtRight(mx);
    setmMx(mMx);
    endSecondTimer();

    startSecondTimer("Updating internal displacements' Nui matrix...");
    IMatrix nui = new IMatrix(au.getNumRow(), au.getNumCol());
    nui.set(au);
    nui.mulInMultipleThreads(ai);
    nui.mulInMultipleThreads(mBdisp);
    nui.add(bu);
    IMatrix mNui = getmNui().getMatrix(0, 0, nunEqInternalDoF.get(0) - 1, getmNui().getNumCol());
    mNui.followedByBottom(nui);
    setmNui(mNui);
    endSecondTimer();

    startSecondTimer("Updating internal displacements' Mui matrix...");
    IMatrix muiR = new IMatrix(au.getNumRow(), au.getNumCol());
    muiR.set(au);
    muiR.mulInMultipleThreads(ai);
    muiR.mulInMultipleThreads(mQdispOld);
    muiR.add(quR);
    IMatrix muiC = new IMatrix(mAidispOld.getNumRow(), mAidispOld.getNumCol());
    muiC.set(mAidispOld);
    muiC.mulInMultipleThreads(ai);
    muiC.mulInMultipleThreads(q);
    muiC.add(quC);
    IMatrix muiRC = new IMatrix(au.getNumRow(), au.getNumCol());
    muiRC.set(au);
    muiRC.mulInMultipleThreads(ai);
    muiRC.mulInMultipleThreads(q);
    muiRC.add(quRC);
    IMatrix mMui = new IMatrix(mAidispOld.getNumRow(), mAidispOld.getNumCol());
    mMui.set(mAidispOld);
    mMui.mulInMultipleThreads(ai);
    mMui.mulInMultipleThreads(mQdispOld);
    mMui.add(mQuOld);
    // --------------
    mMuimMsinv = new IMatrix(mMui);
    mMuimMsinv.followedByBottom(muiR);
    IMatrix muiCLocal = new IMatrix(muiC);
    muiCLocal.followedByBottom(muiRC);
    mMuimMsinv.followedByAtRight(muiCLocal);
    mMuimMsinv.mulInMultipleThreads(mMsinv);
    // --------------
    if (isStrainInitialField) {
      muiR.mulInMultipleThreads(iSubCnodesOld);
      muiC.mulInMultipleThreads(iSubCnodesNew);
      muiRC.mulInMultipleThreads(iSubCnodesNew);
      mMui.mulInMultipleThreads(iSubCnodesOld);
      mMuimMsinv.mulInMultipleThreads(getmCinv());
    }
    mMui.followedByBottom(muiR);
    muiC.followedByBottom(muiRC);
    mMui.followedByAtRight(muiC);
    setmMui(mMui);
    endSecondTimer();

    print("\n");

  }

  //------------------------------------------------------------------------------------------------------------------- Insertion by Tiago 14/01/2019
  
  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  
  /** Initiate and set equations numbers for new nodes.
   * 
   *  @param newbes An ArrayList of BemElements.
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
            en.getElementNodeValues(ElementNode.EQUATIONS)
              .setPointValueAsInt(j, nunExpEqElementNodesDoF);
          }
        }

        BemNode bn = (BemNode) en.getNode();

        if (bn.isInternal() 
            && bn.getNodeValues(Node.EQUATIONS).getIntPointValue(0) == 0 
            && model.nodeActiveInitialField(bn)) {

          //bn.init(model.getGlobalAnalysisModel(), model.getMaterialsList()
          //  .get(0), model.getConstitutiveModelsList().get(0));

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

  /** Verifies if the given node is new for the model.
   * 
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

  /** Assemble matrices for new nodes.
   * 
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

        if (pd.getSecondBIEFormulationKey(ccp).equals(BemProblemDriver.BOUNDARY_RECOVERY)) {
          assembleSecondBieDomainRecoveryTermsForNewNodes(matrices.get(mBs), 
              matrices.get(mQs), ccp, ccpElements, newbes);
        }

        if (pd.getSecondBIEFormulationKey(ccp).equals(BemProblemDriver.CLASSICAL) 
            || pd.getSecondBIEFormulationKey(ccp).equals(BemProblemDriver.SELFREGULAR)) {
          assembleSecondBieClassicalFreeTermsForNewNodes(matrices.get(mBs), 
              matrices.get(mQs), ccp, newbes);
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
  public void assembleNewElementsForGivenOldOrNewNode(HashMap<String, IMatrix> matrices, 
      BemNode ccp, ArrayList<BemElement> newbes) {

    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

    for (Iterator<BemElement> el = newbes.iterator(); el.hasNext();) {
      BemElement element = el.next();
      if (element.isActive()) {

        HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
        element.getC(ccp, coefficients, BemElement.FIRST_BIE + BemElement.SECOND_BIE);

        assembleFirstBie(matrices, ccp, element, ccpElements, coefficients);
        assembleSecondBie(matrices, ccp, element, ccpElements, coefficients, 
            pd.getSecondBIEFormulationKey(ccp));

      }
    }

  }

  /**
   * A method to assemble old elements for a given new node.
   * @param matrices A HashMap of IMatrices.
   * @param ccp A BemNode.
   * @param newbes A list of new BemElements.
   */
  public void assembleOldElementsForGivenNewNode(HashMap<String, IMatrix> matrices, 
      BemNode ccp, ArrayList<BemElement> newbes) {

    BemModel model = ((BemModel) getModel());
    BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

    for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
      BemElement element = (BemElement) el.next();
      if (element.isActive() && !newbes.contains(element)) {

        HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
        element.getC(ccp, coefficients, BemElement.FIRST_BIE + BemElement.SECOND_BIE);

        assembleFirstBie(matrices, ccp, element, ccpElements, coefficients);
        assembleSecondBie(matrices, ccp, element, ccpElements, coefficients, 
            pd.getSecondBIEFormulationKey(ccp));

      }
    }

  }

  /**
   * Expand matrices for new nodes.
   * @return matrices A HashMap of IMatrix.
   */
  public HashMap<String, IMatrix> expandMatricesSizesForNewNodes() {

    if (getiAddNumExpEqElementNodesDoF() != 0) {

      IMatrix b = new IMatrix(mB.getNumRow(), getiAddNumExpEqElementNodesDoF());
      mB.followedByAtRight(b);

    }

    if (getiAddNumOfEqInternalDoF() != 0) {

      IMatrix au = new IMatrix(getiAddNumOfEqInternalDoF(), mAu.getNumCol());
      mAu.followedByBottom(au);

      IMatrix bu = new IMatrix(getiAddNumOfEqInternalDoF(), mBu.getNumCol());
      mBu.followedByBottom(bu);

      IMatrix quR = new IMatrix(getiAddNumOfEqInternalDoF(), mQu.getNumCol());
      mQu.followedByBottom(quR);

    }

    if (getiAddsizeOfS() != 0) {

      IMatrix quC = new IMatrix(mQu.getNumRow(), getiAddsizeOfS());
      mQu.followedByAtRight(quC);

      IMatrix q = new IMatrix(mQ.getNumRow(), getiAddsizeOfS());
      mQ.followedByAtRight(q);

      IMatrix aif = new IMatrix(getiAddsizeOfS(), mAif.getNumCol());
      mAif.followedByBottom(aif);

      IMatrix bif = new IMatrix(getiAddsizeOfS(), mBif.getNumCol());
      mBif.followedByBottom(bif);

      IMatrix qifR = new IMatrix(getiAddsizeOfS(), mQif.getNumCol());
      mQif.followedByBottom(qifR);
      IMatrix qifC = new IMatrix(mQif.getNumRow(), getiAddsizeOfS());
      mQif.followedByAtRight(qifC);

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

    if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null
        && ((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel()
        .equals(Degeneration.IVAR)) {

      isStrainInitialField = true;

      IMatrix c = getmC();

      iSubCnodesOld = getmCinv();
      IMatrix subCnodesNew = c.getMatrix(getSizeOfS() - getiAddsizeOfS(), 
          getSizeOfS() - getiAddsizeOfS(), getSizeOfS(), getSizeOfS());
      startSecondTimer("\n\nEvaluating [C-1] submatrix for new nodes... (IVAR as initial field)");
      iSubCnodesNew = subCnodesNew.inverse();
      endSecondTimer();

      IMatrix ic = new IMatrix(iSubCnodesOld.getNumRow(), iSubCnodesOld.getNumRow());
      ic.set(iSubCnodesOld);
      IMatrix zeroRows = new IMatrix(getiAddsizeOfS(), iSubCnodesOld.getNumCol());
      IMatrix zeroCols = new IMatrix(iSubCnodesOld.getNumRow(), getiAddsizeOfS());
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

      int bInitCol = mBdisp.getNumCol() - getiAddNumExpEqElementNodesDoF();

      IMatrix b = mBdisp.getMatrix(0, bInitCol, mBdisp.getNumRow(), mBdisp.getNumCol());

      startSecondTimer("\nUpdating boundary values' Nx matrix...");
      IMatrix nx = new IMatrix(ai.getNumRow(), ai.getNumCol());
      nx.set(ai);
      nx.mulInMultipleThreads(b);
      IMatrix mNx = getmNx();
      mNx.followedByAtRight(nx);
      setmNx(mNx);
      endSecondTimer();

    }

    int qInitCol = mQdisp.getNumCol() - getiAddsizeOfS();

    int auInitRow = mAidisp.getNumRow() - getiAddNumOfEqInternalDoF();
    int buInitRow = mBidisp.getNumRow() - getiAddNumOfEqInternalDoF();
    int quRInitRow = mQidisp.getNumRow() - getiAddNumOfEqInternalDoF();
    int quCInitCol = mQidisp.getNumCol() - getiAddsizeOfS();
    
    int asInitRow = mAs.getNumRow() - getiAddsizeOfS();
    int bsInitRow = mBs.getNumRow() - getiAddsizeOfS();
    int qsRInitRow = mQs.getNumRow() - getiAddsizeOfS();
    int qsCInitCol = mQs.getNumCol() - getiAddsizeOfS();

    IMatrix mQdispOld = mQdisp.getMatrix(0, 0, mQdisp.getNumRow(), qInitCol);
    IMatrix q = mQdisp.getMatrix(0, qInitCol, mQdisp.getNumRow(), mQdisp.getNumCol());

    IMatrix mAidispOld = mAidisp.getMatrix(0, 0, auInitRow, mAidisp.getNumCol());
    IMatrix au = mAidisp.getMatrix(auInitRow, 0, mAidisp.getNumRow(), mAidisp.getNumCol());
    IMatrix bu = mBidisp.getMatrix(buInitRow, 0, mBidisp.getNumRow(), mBidisp.getNumCol());
    
    IMatrix mQuOld = mQidisp.getMatrix(0, 0, quRInitRow, quCInitCol);
    IMatrix quR = mQidisp.getMatrix(quRInitRow, 0, mQidisp.getNumRow(), quCInitCol);
    IMatrix quC = mQidisp.getMatrix(0, quCInitCol, quRInitRow, mQidisp.getNumCol());
    IMatrix quRC = mQidisp.getMatrix(quRInitRow, quCInitCol, mQidisp.getNumRow(), mQidisp.getNumCol());

    IMatrix mAsOld = mAs.getMatrix(0, 0, asInitRow, mAs.getNumCol());
    IMatrix as = mAs.getMatrix(asInitRow, 0, mAs.getNumRow(), mAs.getNumCol());
    IMatrix bs = mBs.getMatrix(bsInitRow, 0, mBs.getNumRow(), mBs.getNumCol());

    IMatrix mQsOld = mQs.getMatrix(0, 0, qsRInitRow, qsCInitCol);
    IMatrix qsR = mQs.getMatrix(qsRInitRow, 0, mQs.getNumRow(), qsCInitCol);
    IMatrix qsC = mQs.getMatrix(0, qsCInitCol, qsRInitRow, mQs.getNumCol());
    IMatrix qsRC = mQs.getMatrix(qsRInitRow, qsCInitCol, mQs.getNumRow(), mQs.getNumCol());

    startSecondTimer("Updating second BIE variables' Ns matrix...");
    IMatrix ns = new IMatrix(as.getNumRow(), as.getNumCol());
    ns.set(as);
    ns.mulInMultipleThreads(ai);
    ns.mulInMultipleThreads(mBdisp);
    ns.add(bs);
    IMatrix mNs = getmNs();
    mNs.followedByBottom(ns);
    setmNs(mNs);
    endSecondTimer();

    startSecondTimer("Updating second BIE variables' Ms matrix...");
    IMatrix msR = new IMatrix(as.getNumRow(), as.getNumCol());
    msR.set(as);
    msR.mulInMultipleThreads(ai);
    msR.mulInMultipleThreads(mQdispOld);
    msR.add(qsR);
    IMatrix msC = new IMatrix(mAsOld.getNumRow(), mAsOld.getNumCol());
    msC.set(mAsOld);
    msC.mulInMultipleThreads(ai);
    msC.mulInMultipleThreads(q);
    msC.add(qsC);
    IMatrix msRC = new IMatrix(as.getNumRow(), as.getNumCol());
    msRC.set(as);
    msRC.mulInMultipleThreads(ai);
    msRC.mulInMultipleThreads(q);
    msRC.add(qsRC);
    IMatrix mMs = new IMatrix(mAsOld.getNumRow(), mAsOld.getNumCol());
    mMs.set(mAsOld);
    mMs.mulInMultipleThreads(ai);
    mMs.mulInMultipleThreads(mQdispOld);
    mMs.add(mQsOld);
    // --------------
    IMatrix mMsLocal = new IMatrix(mMs);
    IMatrix msCLocal = new IMatrix(msC);
    mMsLocal.followedByBottom(msR);
    msCLocal.followedByBottom(msRC);
    mMsLocal.followedByAtRight(msCLocal);
    IMatrix mMsinv = mMsLocal.inverse();
    // --------------
    if (isStrainInitialField) {
      msR.mulInMultipleThreads(iSubCnodesOld);
      msC.mulInMultipleThreads(iSubCnodesNew);
      msRC.mulInMultipleThreads(iSubCnodesNew);
      mMs.mulInMultipleThreads(iSubCnodesOld);
    }
    mMs.followedByBottom(msR);
    msC.followedByBottom(msRC);
    mMs.followedByAtRight(msC);
    setmMs(mMs);
    endSecondTimer();

    startSecondTimer("\nUpdating boundary values' Mx matrix...");
    IMatrix mx = new IMatrix(ai.getNumRow(), ai.getNumCol());
    mx.set(ai);
    mx.mulInMultipleThreads(q);
    IMatrix mMx = new IMatrix(ai.getNumRow(), ai.getNumCol());
    mMx.set(ai);
    mMx.mulInMultipleThreads(mQdispOld);
    // --------------
    mMxmMsinv = new IMatrix(mMx);
    mMxmMsinv.followedByAtRight(mx);
    mMxmMsinv.mulInMultipleThreads(mMsinv);
    // --------------
    if (isStrainInitialField) {
      mx.mulInMultipleThreads(iSubCnodesNew);
      mMx.mulInMultipleThreads(iSubCnodesOld);
      mMxmMsinv.mulInMultipleThreads(getmCinv());
    }
    mMx.followedByAtRight(mx);
    setmMx(mMx);
    endSecondTimer();

    startSecondTimer("Updating internal displacements' Nui matrix...");
    IMatrix nui = new IMatrix(au.getNumRow(), au.getNumCol());
    nui.set(au);
    nui.mulInMultipleThreads(ai);
    nui.mulInMultipleThreads(mBdisp);
    nui.add(bu);
    IMatrix mNui = getmNui();
    mNui.followedByBottom(nui);
    setmNui(mNui);
    endSecondTimer();

    startSecondTimer("Updating internal displacements' Mui matrix...");
    IMatrix muiR = new IMatrix(au.getNumRow(), au.getNumCol());
    muiR.set(au);
    muiR.mulInMultipleThreads(ai);
    muiR.mulInMultipleThreads(mQdispOld);
    muiR.add(quR);
    IMatrix muiC = new IMatrix(mAidispOld.getNumRow(), mAidispOld.getNumCol());
    muiC.set(mAidispOld);
    muiC.mulInMultipleThreads(ai);
    muiC.mulInMultipleThreads(q);
    muiC.add(quC);
    IMatrix muiRC = new IMatrix(au.getNumRow(), au.getNumCol());
    muiRC.set(au);
    muiRC.mulInMultipleThreads(ai);
    muiRC.mulInMultipleThreads(q);
    muiRC.add(quRC);
    IMatrix mMui = new IMatrix(mAidispOld.getNumRow(), mAidispOld.getNumCol());
    mMui.set(mAidispOld);
    mMui.mulInMultipleThreads(ai);
    mMui.mulInMultipleThreads(mQdispOld);
    mMui.add(mQuOld);
    // --------------
    mMuimMsinv = new IMatrix(mMui);
    mMuimMsinv.followedByBottom(muiR);
    IMatrix muiCLocal = new IMatrix(muiC);
    muiCLocal.followedByBottom(muiRC);
    mMuimMsinv.followedByAtRight(muiCLocal);
    mMuimMsinv.mulInMultipleThreads(mMsinv);
    // --------------
    if (isStrainInitialField) {
      muiR.mulInMultipleThreads(iSubCnodesOld);
      muiC.mulInMultipleThreads(iSubCnodesNew);
      muiRC.mulInMultipleThreads(iSubCnodesNew);
      mMui.mulInMultipleThreads(iSubCnodesOld);
      mMuimMsinv.mulInMultipleThreads(getmCinv());
    }
    mMui.followedByBottom(muiR);
    muiC.followedByBottom(muiRC);
    mMui.followedByAtRight(muiC);
    setmMui(mMui);
    endSecondTimer();

    print("\n");

  }

  /** Returns a list of new nodes.
   * 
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

  /** Set displacements values on new nodes.
   * 
   * @param factor A double.
   * @param newbes The list of new elements.
   */
  public void setInternalDisplacementSolutionOnNewNodes(ArrayList<BemElement> newbes, 
      double factor) {

    IVector vectorDisp = getInternalDisplacementSolutionVector();

    IMatrix matNu = getmNui();
    IMatrix matMu = getmMui();

    IVector vectorY = getXp();
    IVector vectorSo = getvInitialStress();

    IMatrix nu = matNu.getMatrix(matNu.getNumRow() - getiAddNumOfEqInternalDoF(), 
        0, matNu.getNumRow(), matNu.getNumCol());
    IMatrix muR = matMu.getMatrix(matMu.getNumRow() - getiAddNumOfEqInternalDoF(), 
        0, matMu.getNumRow(), matMu.getNumCol() - getiAddsizeOfS());

    nu.scale(factor);

    IVector vectorNewDisp = evaluateSolutionVector(nu, vectorY, muR, vectorSo);

    int difSize = vectorDisp.getSize() - vectorNewDisp.getSize();

    for (int i = difSize; i < vectorDisp.getSize(); i++) {
      vectorDisp.setElement(i, vectorNewDisp.getElement(i - difSize));
    }

    ArrayList<BemNode> newNodes = getNewNodesList(newbes);

    ((BemModel) getModel()).setInternalDisplacementSolutionOnNewNodes(vectorDisp, newNodes);

  }

  /** Set strain values on new nodes.
   * 
   * @param factor A double.
   * @param newbes The list of new elements.
   */
  public void setStrainSolutionOnNewNodes(ArrayList<BemElement> newbes, double factor) {
    
    IVector vectorEnn = getStrainSolutionVector();
    
    IMatrix matNs = getmNs();
    IMatrix matMs = getmMs();

    IVector vectorY = getXp();
    IVector vectorSo = getvInitialStress();

    IMatrix ns = matNs.getMatrix(matNs.getNumRow() - getiAddsizeOfS(), 
        0, matNs.getNumRow(), matNs.getNumCol());
    IMatrix msR = matMs.getMatrix(matMs.getNumRow() - getiAddsizeOfS(), 
        0, matMs.getNumRow(), matMs.getNumCol() - getiAddsizeOfS());

    ns.scale(factor);

    IVector vectorNewEnn = evaluateSolutionVector(ns, vectorY, msR, vectorSo);

    int difSize = vectorEnn.getSize() - vectorNewEnn.getSize();

    for (int i = difSize; i < vectorEnn.getSize(); i++) {
      vectorEnn.setElement(i, vectorNewEnn.getElement(i - difSize));
    }

    ArrayList<BemNode> newNodes = getNewNodesList(newbes);

    ((BemModel) getModel()).setSecondVariableSolutionOnNewNodes(vectorEnn, 
        Degeneration.IVAR, newNodes);

  }

  /** Assemble the matrix system of the second BIE for new nodes. As:
   * 
  <p>{Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So}
   * @param mBs A IMatrix.
   * @param mQs A IMatrix.
   * @param ccp Current collocation point.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param newbes A list with the new internal elements.*/
  public void assembleSecondBieDomainRecoveryTermsForNewNodes(IMatrix mBs, 
        IMatrix mQs, BemNode ccp, ArrayList<BemElement> ccpElements, 
        ArrayList<BemElement> newbes) {

    //---------------------------------------------------------
    //---------------------------------------------------------
    // DOMAIN FIELD RECOVERY FOR NEW NODES
    //---------------------------------------------------------
    //---------------------------------------------------------
      
    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    ArrayList<BemElement> ccpDomainActiveElements = ((BemModel) getModel())
        .getNodeActiveInternalElements(ccp);

    //---------------------------------------------------------
    // (* The list of old active internal elements sharing ccp. *)

    ArrayList<BemElement> ccpOldDomainActiveElements = new ArrayList<BemElement>();

    for (BemElement be : ccpDomainActiveElements) {
      if (!newbes.contains(be)) {
        ccpOldDomainActiveElements.add(be);
      }
    }

    //---------------------------------------------------------

    for (int eln = 0; eln < ccpDomainActiveElements.size(); eln++) {
      BemElement be = ccpDomainActiveElements.get(eln);
      if (be.isActive()) {

        for (int j = 0; j < ccpElements.size(); j++) {

          IMatrix matCmn = be.getInternalElementContributionToRecoveryDueToInitialFieldTerms(ccp, 
              ccpElements.get(j).getNodeNormal(ccp));

          // ------------------------------------------

          if (((BemProblemDriver) be.getProblemDriver()).getSecondBieKey()
              .equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
            if (matCmn.getNumRow() == matCmn.getNumCol()) {
              if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
                  || (be.getFieldLabel().equals(BemElement.INITIAL_FIELD) 
                      && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel()
                        .equals(Degeneration.DIVAR))) {
                for (int q = 0; q < matCmn.getNumRow(); q++) {
                  matCmn.addElement(q, q, 1.0);
                }
              }
              if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
                  || ((be.getFieldLabel().equals(BemElement.INITIAL_FIELD) 
                      && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel()
                        .equals(Degeneration.IVAR)))) {
                IMatrix matE = be.getAnalysisModel()
                    .getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
                matCmn.add(matE);
              }
            }
          }

          // ------------------------------------------

          matCmn.scale(1.0 / ccpElements.size());

          for (int i = 0; i < ccpDivEquations.size(); i++) {

            // ----------------------------------------------------
            // (* Adding contribution to the Bs matrix. *)

            if (be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) 
                || be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

              ElementNode ccpElementNode = new ElementNode();
              if (be instanceof BemConstantElement) {
                ccpElementNode = be.getIncidence().get(0);
              } else {
                ccpElementNode = be.getIncidence().get(be.coincidesWithWhichIncidence(ccp));
              }
              ArrayList<Integer> ccpExpEquations = ccpElementNode
                  .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
              for (int k = 0; k < ccpExpEquations.size(); k++) {
                if (ccpOldDomainActiveElements.contains(be)) {
                  mBs.addElement(ccpDivEquations.get(i) - 1, ccpExpEquations.get(k) - 1, 
                      (-1.0 * matCmn.getElement(i, k)) / ccpOldDomainActiveElements.size());
                }
                mBs.addElement(ccpDivEquations.get(i) - 1, ccpExpEquations.get(k) - 1, 
                    matCmn.getElement(i, k) / ccpDomainActiveElements.size());
              }

            }

            // ----------------------------------------------------
            // (* Adding contribution to the Qs matrix. *)

            if (be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

              for (int k = 0; k < ccpDivEquations.size(); k++) {
                if (ccpOldDomainActiveElements.contains(be)) {
                  mQs.addElement(ccpDivEquations.get(i) - 1, ccpDivEquations.get(k) - 1, 
                      (-1.0 * matCmn.getElement(i, k)) / ccpOldDomainActiveElements.size());
                }
                mQs.addElement(ccpDivEquations.get(i) - 1, ccpDivEquations.get(k) - 1, 
                    matCmn.getElement(i, k) / ccpDomainActiveElements.size());
              }

            }
          }
        }
      }
    }
  
  }

  /** Adds the contribution of the free terms of the second BIE for new nodes.
   * @param mBs A IMatrix.
   * @param mQs A IMatrix.
   * @param ccp Current collocation point.
   * @param newbes A list of new elements.
   */
  public void assembleSecondBieClassicalFreeTermsForNewNodes(IMatrix mBs, IMatrix mQs, 
      BemNode ccp, ArrayList<BemElement> newbes) {

    //-----------------------------------------------------------
    //-----------------------------------------------------------
    // NON-LINEAR CLASSICAL FORMULATION FREE TERM FOR NEW NODES
    //-----------------------------------------------------------
    //-----------------------------------------------------------

    ArrayList<Integer> ccpDivEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();

    ArrayList<BemElement> ccpDomainActiveElements = ((BemModel) getModel())
        .getNodeActiveInternalElements(ccp);

    //---------------------------------------------------------
    // (* The list of old active internal elements sharing ccp. *)

    ArrayList<BemElement> ccpOldDomainActiveElements = new ArrayList<BemElement>();

    for (BemElement be : ccpDomainActiveElements) {
      if (!newbes.contains(be)) {
        ccpOldDomainActiveElements.add(be);
      }
    }

    //---------------------------------------------------------

    for (int j = 0; j < ccpDomainActiveElements.size(); j++) {

      BemElement be = ccpDomainActiveElements.get(j);

      if (be.isActive()) {

        double aux = 0.0;
        if (ccp.isInternal()) {
          aux = 1.0;
        } else {
          aux = 0.5;
        }

        ElementNode cen = ccpDomainActiveElements.get(j).getIncidence()
            .get(ccpDomainActiveElements.get(j).coincidesWithWhichIncidence(ccp));

        FundamentalSolution fs = ((BemProblemDriver) getModel()
            .getProblemDriver()).getFundamentalSolution();
        IMatrix matFreeTerm = fs.getSecondBieFreeTerm(be.getSecondBIEInternalElementFreeTerm(), 
            ccp.getDgn().getMaterial().getMaterialValues());

        // ------------------------------------------

        if (((BemProblemDriver) be.getProblemDriver()).getSecondBieKey()
            .equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
          if (matFreeTerm.getNumRow() == matFreeTerm.getNumCol()) {
            if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
                || (be.getFieldLabel().equals(BemElement.INITIAL_FIELD) 
                    && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel()
                      .equals(Degeneration.DIVAR))) {
              for (int q = 0; q < matFreeTerm.getNumRow(); q++) {
                matFreeTerm.addElement(q, q, 1.0);
              }
            }
            if ((be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
                || ((be.getFieldLabel().equals(BemElement.INITIAL_FIELD) 
                    && ((BemProblemDriver) be.getProblemDriver()).getInitialFieldLabel()
                      .equals(Degeneration.IVAR)))) {
              IMatrix matE = be.getAnalysisModel()
                  .getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
              matFreeTerm.add(matE);
            }
          }
        }

        // ------------------------------------------

        for (int i = 0; i < ccpDivEquations.size(); i++) {

          // --------------------------------------------------------------
          // (* Adding contribution of second integral equation free-term 
          //    (when approximating stress or strain) on the B matrices. *)

          if (be.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) 
              || be.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

            ArrayList<Integer> cenExpEquations = cen
                .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
            for (int k = 0; k < cenExpEquations.size(); k++) {

              if (ccpOldDomainActiveElements.contains(be)) {
                mBs.addElement(ccpDivEquations.get(i) - 1, cenExpEquations.get(k) - 1, 
                    (-1.0 * aux * matFreeTerm.getElement(i, k)) 
                      / ccpOldDomainActiveElements.size());
              }
              mBs.addElement(ccpDivEquations.get(i) - 1, cenExpEquations.get(k) - 1, 
                  (aux * matFreeTerm.getElement(i, k)) / ccpDomainActiveElements.size());

            }

          }

          // --------------------------------------------------------------
          // (* Adding contribution of second integral equation free-term 
          //    (when approximating a initial field) on the B matrices. *)

          if (be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

            ArrayList<Integer> cenDivEquations = cen.getNodeValues(ElementNode.DIVEQUATIONS)
                .getIntPointValue();
            for (int k = 0; k < cenDivEquations.size(); k++) {

              if (ccpOldDomainActiveElements.contains(be)) {
                mQs.addElement(ccpDivEquations.get(i) - 1, cenDivEquations.get(k) - 1, 
                    (-1.0 * aux * matFreeTerm.getElement(i, k)) 
                      / ccpOldDomainActiveElements.size());
              }
              mQs.addElement(ccpDivEquations.get(i) - 1, cenDivEquations.get(k) - 1, 
                  (aux * matFreeTerm.getElement(i, k)) / ccpDomainActiveElements.size());

            }

          }

        }
      }
    }
    
  }

  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------
  //-------------------------------------------------------------------------------

  /** New matrix which is the multiplication of the two given matrices.
   * The first matrix is considered to be full, the second matrix is 
   * considered to be composed by blocks in the diagonal.
   * @param full A IMatrix.
   * @param diagonal A IMatrix.
   * @param blockSize An int.
   * @return A matrix. */
  public IMatrix specialMatrixReducedMultiplicationFullByDiagonal(IMatrix full, 
      IMatrix diagonal, int blockSize) {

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