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

package br.ufmg.dees.insane.assembler.bemdiagonalevaluation;

import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver;

/**
 * A BemImplicitAdapter.
 * @since January 2014
 */
public class BemImplicitAdapterMukherjee extends BemImplicitAdapter {

  @Override
  public IVector evaluateStrainSolutionVectorDueToP(BemImplicit assembler, IMatrix c, IVector p) {

    int[] eqNumE = getElasticDivEqNum(assembler);
    int[] eqNumI = getInelasticDivEqNum(assembler);
    LinearEquationSystems sel = new LinearEquationSystems(Solver.SolverType.Crout); //crout solver
    
    if (eqNumE.length == 0 || eqNumI.length == 0) {
      
      sel.setSystem(c, p);
      sel.solveEquations();
      return sel.getXVector();
      //return (new LinearEquationSystems()).croutSolver(c, p);

    } else {
      
      IMatrix mDii = getD(c, eqNumI);
      IMatrix mDei = getDei(c, eqNumE, eqNumI);
      IVector[] decomposedP = getInelasticAndElasticVectorsOfDiv(p, eqNumE, eqNumI);
      sel.setSystem(mDii, decomposedP[0]);
      sel.solveEquations();
      IVector epi = sel.getXVector();
      //IVector epi = (new LinearEquationSystems()).croutSolver(mDii, decomposedP[0]);
      IVector vDeiEpi = mDei.mul(epi);
      IVector epe = decomposedP[1].sub2(vDeiEpi);
      if (((BemProblemDriver) assembler.getModel().getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
        IMatrix mDee = getD(c, eqNumE);
        sel.setSystem(mDee, epe);
        sel.solveEquations();
        IVector aux = sel.getXVector();
        //IVector aux = (new LinearEquationSystems()).croutSolver(mDee, epe);
        epe.set(aux);
      }

      return getDivFromElasticAndInelasticParts(assembler, epi, epe, eqNumE, eqNumI);
    }

  }

  @Override
  public IVector evaluateStrainSolutionVectorDueToQ(BemImplicit assembler, IMatrix c, IVector q) {

    int[] eqNumE = getElasticDivEqNum(assembler);
    int[] eqNumI = getInelasticDivEqNum(assembler);
    LinearEquationSystems sel = new LinearEquationSystems(Solver.SolverType.Crout);
    
    if (eqNumE.length == 0 || eqNumI.length == 0) {
      sel.setAMatrix(c);
      sel.setBVector(q);
      sel.solveEquations();
      return sel.getXVector();
      //return (new LinearEquationSystems()).croutSolver(c, q);

    } else {

      IMatrix mDii = getD(c, eqNumI);
      IMatrix mDei = getDei(c, eqNumE, eqNumI);
      IVector[] decomposedQ = getInelasticAndElasticVectorsOfDiv(q, eqNumE, eqNumI);
      sel.setSystem(mDii, decomposedQ[0]);
      sel.solveEquations();
      IVector deqi = sel.getXVector();
      //IVector deqi = (new LinearEquationSystems()).croutSolver(mDii, decomposedQ[0]);
      IVector vDeidEqi = mDei.mul(deqi);
      IVector deqe = decomposedQ[1].sub2(vDeidEqi);
      if (((BemProblemDriver) assembler.getModel().getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
        IMatrix mDee = getD(c, eqNumE);
        sel.setSystem(mDee, deqe);
        sel.solveEquations();
        IVector aux = sel.getXVector();
        //IVector aux = (new LinearEquationSystems()).croutSolver(mDee, deqe);
        deqe.set(aux);
      }
      return getDivFromElasticAndInelasticParts(assembler, deqi, deqe, eqNumE, eqNumI);
    }

  }

  @Override
  public IVector getInitalStressDueToP(BemImplicit assembler, IMatrix iCuu, IVector ep) {

    BemProblemDriver pd = ((BemProblemDriver) assembler.getModel().getProblemDriver());

    IMatrix c = assembler.getmC();

    if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

      // print(" - DIVAR Evaluating [c] matrix. \n");
      c.sub(iCuu);

    } else if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {

      // print(" - IVAR Evaluating [c] matrix. \n");
      int[] eqNumE = getElasticDivEqNum(assembler);
      int[] eqNumI = getInelasticDivEqNum(assembler);

      if (eqNumE.length == 0 || eqNumI.length == 0) {

        IMatrix mI = new IMatrix(assembler.getSizeOfS(), assembler.getSizeOfS());
        mI.setIdentity();
        c.mulInMultipleThreads(mI.sub2(iCuu));

      } else {

        IVector[] decomposedEp = this.getInelasticAndElasticVectorsOfDiv(ep, eqNumE, eqNumI);
        IMatrix mDii = this.getD(iCuu, eqNumI);
        IMatrix ci = this.getD(c, eqNumI);
        IMatrix ce = this.getD(c, eqNumE);
        IMatrix mI = new IMatrix(eqNumI.length, eqNumI.length);
        mI.setIdentity();
        ci.mulInMultipleThreads(mI.sub2(mDii));
        IVector spi = ci.mul(decomposedEp[0]);
        ce.scale(-1.0);

        IMatrix mDei = this.getDei(iCuu, eqNumE, eqNumI);
        ce.mul(mDei);
        IVector spe = ce.mul(decomposedEp[0]);
        return getDivFromElasticAndInelasticParts(assembler, spi, spe, eqNumE, eqNumI);

      }

    }

    // print(" - IVAR Evaluating [vSo] vector. \n");
    return c.mul(ep);

  }

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * Returns an array of integers containing the DIVEQUATIONS numbers corresponding to elastic nodes.
   * @param assembler A BemImplicit.
   * @return eqNumE An array with DIVEQUATIONS numbers of elastic nodes.
   */
  public int[] getElasticDivEqNum(BemImplicit assembler) {

    BemModel model = ((BemModel) assembler.getModel());

    int[] equations = new int[assembler.getSizeOfS()];

    int size = 0;

    try {

      for (Node n : model.getNodesList()) {
        BemNode bn = (BemNode) n;
        if (model.nodeActiveInitialField(bn)) {

          IMatrix initialElastic = model.getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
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
        eqNumE[i] = equations[i];
      }

      return eqNumE;

    } catch (Exception e) {
      e.printStackTrace();
    }

    return null;

  }

  /**
   * Returns an array of integers containing the DIVEQUATIONS numbers corresponding to non-elastic nodes.
   * @param assembler A BemImplicit.
   * @return eqNumI An array with DIVEQUATIONS numbers of elastic nodes.
   */
  public int[] getInelasticDivEqNum(BemImplicit assembler) {

    BemModel model = ((BemModel) assembler.getModel());

    int[] equations = new int[assembler.getSizeOfS()];

    int size = 0;

    try {

      for (Node n : model.getNodesList()) {
        BemNode bn = (BemNode) n;
        if (model.nodeActiveInitialField(bn)) {

          IMatrix initialElastic = model.getGlobalAnalysisModel().getDualInternalVariablesOperator(bn.getDgn().getMaterial().getPs());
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
        eqNumI[i] = equations[i];
      }

      return eqNumI;

    } catch (Exception e) {
      e.printStackTrace();
    }

    return null;

  }

  /**
   * Returns a square sub-matrix of an DIV-based square matrix, which rows and columns corresponds to the
   * same set nodes.
   * @param iCuu The DIV-based square matrix, e.g., IncrementalCuu.
   * @param eqNum An array of integers with DIV-equation numbers of the set of nodes, e.g., elastic nodes or non-elastic
   *          nodes.
   * @return mDxx The sub-matrix.
   */
  public IMatrix getD(IMatrix iCuu, int[] eqNum) {

    IMatrix mDxx = new IMatrix(eqNum.length, eqNum.length);

    for (int i = 0; i < eqNum.length; i++) {
      for (int j = 0; j < eqNum.length; j++) {
        mDxx.setElement(i, j, iCuu.getElement(eqNum[i] - 1, eqNum[j] - 1));
      }
    }

    return mDxx;

  }

  /**
   * Returns a square sub-matrix of an DIV-based square matrix, which rows and columns corresponds to
   * different set nodes.
   * @param iCuu The DIV-based square matrix, e.g., IncrementalCuu.
   * @param eqNumE An array of integers with DIV-equation numbers of the row's set of nodes.
   * @param eqNumI An array of integers with DIV-equation numbers of the columns's set of nodes.
   * @return mDei The sub-matrix.
   */
  public IMatrix getDei(IMatrix iCuu, int[] eqNumE, int[] eqNumI) {

    IMatrix mDei = new IMatrix(eqNumE.length, eqNumI.length);

    for (int i = 0; i < eqNumE.length; i++) {
      for (int j = 0; j < eqNumI.length; j++) {
        mDei.setElement(i, j, iCuu.getElement(eqNumE[i] - 1, eqNumI[j] - 1));
      }
    }

    return mDei;

  }

  /**
   * Returns an array of two vectors which represents the elastic and the non-elastic parts of a DIV-based
   * vector.
   * @param div An IVector with complete set of Dual Internal Variables.
   * @param eqNumE An array of integers with DIV-equation numbers of elastic nodes.
   * @param eqNumI An array of integers with DIV-equation numbers of non-elastic nodes.
   * @return p An IVector[] with the non-elastic, p[0], and the elastic, p[1], parts of div.
   */
  public IVector[] getInelasticAndElasticVectorsOfDiv(IVector div, int[] eqNumE, int[] eqNumI) {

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
   * Returns a complete DIV vector from its elastic and non-elastic parts.
   * @param assembler A BemImplicit.
   * @param pi An IVector with the non-elastic part of DIV vector.
   * @param pe An IVector with the elastic part of DIV vector.
   * @param eqNumE An array of integers with DIV-equation numbers of elastic nodes.
   * @param eqNumI An array of integers with DIV-equation numbers of non-elastic nodes.
   * @return div The complete DIV vector.
   */
  public IVector getDivFromElasticAndInelasticParts(BemImplicit assembler, IVector pi, IVector pe, int[] eqNumE, int[] eqNumI) {

    IVector div = new IVector(assembler.getSizeOfS());

    for (int i = 0; i < pi.getSize(); i++) {
      div.setElement(eqNumI[i] - 1, pi.getElement(i));
    }

    for (int j = 0; j < pe.getSize(); j++) {
      div.setElement(eqNumE[j] - 1, pe.getElement(j));
    }

    return div;

  }

}
