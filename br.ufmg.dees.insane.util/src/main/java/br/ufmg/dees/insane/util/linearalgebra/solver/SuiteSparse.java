package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

import insaneumfpack.UmfpackJni;


public class SuiteSparse extends Solver {

  @Override
  public IVector solveX() {
    
    double[] w = new double[this.b.getSize()];
//    SparseMatrix a = (SparseMatrix) this.a;
    SparseMatrix a = new SparseMatrix((SparseMatrix) this.a);
    UmfpackJni.solver(a.getAp(), a.getAi(), a.getAx(), this.b.getVector(), w);
    this.x = new IVector(w);
    return this.x;
  }

}
