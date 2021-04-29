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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.HashMap;

/**
 * A class representing an implicit assembler for a getModel().
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */
public class BemImplicitFlameMatrix extends BemImplicit {


  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  @Override
  public HashMap<String, IMatrix> initMatrices() {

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

    System.out.println("Inside BemImplicitFlameMatrix::prepareMatrices()");
    System.out.flush();
    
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

    final IMatrix mAdisp = matrices.get(this.mAdisp);
    
    // Auxiliary variables m: # rows / n: # columns
    final int md = mAdisp.getNumRow();
    final int mi = mBidisp.getNumRow();
    final int ms = mQs.getNumRow();
    final int nd = mAdisp.getNumCol();
    final int ni = mBdisp.getNumCol();
    final int ns = mQdisp.getNumCol();
        
    startSecondTimer("Inverting matrix Adisp  " + "|" + md + " x " + nd + "|...");
    final IMatrix ai = new FlameMatrix(getiSizeEqBoundaryDoF(), getiSizeEqBoundaryDoF());  
    final int err = insaneflame.FlameJni.flameLUinv(((FlameMatrix) mAdisp).getFlameVector(), ((FlameMatrix) ai).getFlameVector(), md);
    if (err == -2) {
      System.out.println(" *** Error in flameLUinv ***");
    }
    else {
      System.out.println(" *** ok in flameLUinv ***");
    }
    endSecondTimer();
    
    setmAinv(ai);

    startSecondTimer("Allocating boundary values' Nx matrix  ");
    print("|" + md + " x " + ni +"|...");
    IMatrix mNx = new FlameMatrix(md, ni);
    insaneflame.FlameJni.flameGemm(((FlameMatrix) ai).getFlameVector(), ((FlameMatrix) mBdisp).getFlameVector(), ((FlameMatrix) mNx).getFlameVector(), md, nd, ni);
    setmNx(mNx);
    endSecondTimer();

    startSecondTimer("Allocating boundary values' Mx matrix...");
    IMatrix mMx = new FlameMatrix(md, ns);
    insaneflame.FlameJni.flameGemm(((FlameMatrix) ai).getFlameVector(), ((FlameMatrix) mQdisp).getFlameVector(), ((FlameMatrix) mMx).getFlameVector(), md, nd, ns);
    setmMx(mMx);
    endSecondTimer();

    startSecondTimer("Allocating internal displacements' Nui matrix...");
    IMatrix mAux = new FlameMatrix(mi, nd);
    insaneflame.FlameJni.flameGemm(((FlameMatrix) mAidisp).getFlameVector(), ((FlameMatrix) ai).getFlameVector(), ((FlameMatrix) mAux).getFlameVector(), mi, nd, nd);
    IMatrix mNui = new FlameMatrix(mBidisp);
    insaneflame.FlameJni.flameGemm(((FlameMatrix) mAux).getFlameVector(), ((FlameMatrix) mBdisp).getFlameVector(), ((FlameMatrix) mNui).getFlameVector(), mi, nd, ni);
    setmNui(mNui);
    endSecondTimer();

    startSecondTimer("Allocating internal displacements' Mui matrix...");
    IMatrix mMui = new FlameMatrix(mQidisp);
    insaneflame.FlameJni.flameGemm(((FlameMatrix) mAux).getFlameVector(), ((FlameMatrix) mQdisp).getFlameVector(), ((FlameMatrix) mMui).getFlameVector(), mi, nd, ns);
    setmMui(mMui);
    endSecondTimer();
    mAux = null;
    
    startSecondTimer("Allocating second BIE variables' Ns matrix...");
    mAux = new FlameMatrix(ms, nd);
    insaneflame.FlameJni.flameGemm(((FlameMatrix) mAs).getFlameVector(), ((FlameMatrix) ai).getFlameVector(), ((FlameMatrix) mAux).getFlameVector(), ms, nd, nd);
    IMatrix mNs = new FlameMatrix(mBs);
    insaneflame.FlameJni.flameGemm(((FlameMatrix) mAux).getFlameVector(), ((FlameMatrix) mBdisp).getFlameVector(), ((FlameMatrix) mNs).getFlameVector(), ms, nd, ni);
    setmNs(mNs);
    endSecondTimer();

    startSecondTimer("Allocating second BIE variables' Ms matrix...");
    IMatrix mMs = new FlameMatrix(mQs);
    insaneflame.FlameJni.flameGemm(((FlameMatrix) mAux).getFlameVector(), ((FlameMatrix) mQdisp).getFlameVector(), ((FlameMatrix) mMs).getFlameVector(), ms, nd, ns);
    setmMs(mMs);
    endSecondTimer();
    mAux = null;
    
    startSecondTimer("Evaluating [mMsinv] matrix... ");
    IMatrix mMsinv = new FlameMatrix(mMs.getNumRow(), mMs.getNumCol());
    int[] nullRows = mMs.searchForNullRows();
    int[] nullCols = mMs.searchForNullCols();
    //double det = mMs.determinantLU();
    //print("\n\n Determinant of [mMs] = " + det);
    if (nullRows.length != 0 || nullCols.length != 0) {
      double det = mMs.determinantLu();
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
      insaneflame.FlameJni.flameLUinv(((FlameMatrix) mMs).getFlameVector(), ((FlameMatrix) mMsinv).getFlameVector(), ms);
    }
    endSecondTimer();

    IMatrix mMxmMsinv = new FlameMatrix(new FlameMatrix(ms, ns));
    insaneflame.FlameJni.flameGemm(((FlameMatrix) mMx).getFlameVector(), ((FlameMatrix) mMsinv).getFlameVector(), ((FlameMatrix) mMxmMsinv).getFlameVector(), ms, ns, ns);
    setmMxmMsinv(mMxmMsinv);
    
    IMatrix mMuimMsinv = new FlameMatrix(mMui);
    insaneflame.FlameJni.flameGemm(((FlameMatrix) mMui).getFlameVector(), ((FlameMatrix) mMsinv).getFlameVector(), ((FlameMatrix) mMuimMsinv).getFlameVector(), ms, ns, ns);
    setmMuimMsinv(mMuimMsinv);

    if (((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel() != null && ((BemProblemDriver) getModel().getProblemDriver()).getInitialFieldLabel().equals(Degeneration.IVAR)) {

      print("\n");

      startSecondTimer("Evaluating [C-1] matrix... (IVAR as initial field)");
      IMatrix ic = new FlameMatrix(ms, ns);
      insaneflame.FlameJni.flameLUinv(((FlameMatrix) getmC()).getFlameVector(), ((FlameMatrix) ic).getFlameVector(), ms);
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
      getmMxmMsinv().mulInMultipleThreads(ic);
      endSecondTimer();

      startSecondTimer("Evaluating [mMui.mMs-1.C-1] matrix... (IVAR as initial field)");
      getmMuimMsinv().mulInMultipleThreads(ic);
      endSecondTimer();

    }

    print("\n");

  }

  /**
   * getmC.
   * @return mC Matrix.
   */
  @Override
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

}